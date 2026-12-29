package com.example.data.engine

import com.example.data.Lesson
import com.example.data.LibraryItem
import com.example.data.MistakeEntry

data class RagCitation(
    val sourceType: String, // درس | ملف مكتبة | بنك الأخطاء
    val title: String,
    val subject: String,
    val targetId: String,
    val snippet: String,
)

data class RagContextBundle(
    val profileIdentity: String,
    val allowedSubjects: List<String>,
    val weakSubjects: List<String>,
    val citations: List<RagCitation>,
) {
    fun toPromptContext(): String = buildString {
        appendLine("هوية الطالب التعليمية المعتمدة: $profileIdentity")
        appendLine("المواد المسموح بها فقط (لا تخلط مناهج أخرى): ${allowedSubjects.joinToString("، ")}")
        if (weakSubjects.isNotEmpty()) {
            appendLine("مواد تحتاج مراجعة إضافية وفق بيانات الطالب: ${weakSubjects.joinToString("، ")}")
        }
        if (citations.isNotEmpty()) {
            appendLine("مصادر المنهج المسترجعة المصرح للطالب بالوصول إليها (RAG):")
            citations.forEachIndexed { idx, c ->
                appendLine("${idx + 1}. [${c.sourceType}] ${c.title} (${c.subject}): ${c.snippet}")
            }
            appendLine("اعتمد على هذه المصادر عند الصلة، واذكر اسم الدرس أو المصدر المستخدم في نهاية إجابتك.")
        }
    }
}

/**
 * Authorized-Only Local RAG Retrieval Engine for Nibras AI.
 * Indexes ONLY content permitted by the student's AcademicProfile and NEVER mixes
 * curricula across grades, tracks, or education systems.
 */
object NibrasRagEngine {

    fun retrieve(
        query: String,
        rawProfile: AcademicProfile,
        lessons: List<Lesson>,
        libraryItems: List<LibraryItem>,
        mistakes: List<MistakeEntry>,
        weakSubjects: List<String> = emptyList(),
        topK: Int = 4,
    ): RagContextBundle {
        val profile = EducationalIdentityEngine.normalizeProfile(rawProfile)
        val qNorm = GlobalSearchEngine.normalizeArabic(query)
        val allowedSubjects = EducationalIdentityEngine.officialSubjectsFor(profile).map { it.name }

        data class ScoredCitation(val citation: RagCitation, val score: Int)
        val candidates = mutableListOf<ScoredCitation>()

        lessons.filter {
            ContentLifecycleStatus.safeParse(it.visibility).isVisibleToStudent() &&
                EducationalIdentityEngine.isContentAllowed(profile, it.grade, it.track, it.subject)
        }.forEach { lesson ->
            val score = GlobalSearchEngine.matchScore(
                qNorm, lesson.title, lesson.subject, lesson.teacherName, "${lesson.unitName} ${lesson.summary}"
            )
            if (score > 0) {
                candidates += ScoredCitation(
                    citation = RagCitation(
                        sourceType = "درس",
                        title = lesson.title,
                        subject = lesson.subject,
                        targetId = lesson.id,
                        snippet = lesson.summary.ifBlank { "${lesson.unitName} - ${lesson.teacherName}" }.take(180),
                    ),
                    score = score + 5,
                )
            }
        }

        libraryItems.filter {
            ContentLifecycleStatus.safeParse(it.visibility).isVisibleToStudent() &&
                EducationalIdentityEngine.isContentAllowed(profile, it.grade, contentSubject = it.subject)
        }.forEach { item ->
            val score = GlobalSearchEngine.matchScore(
                qNorm, item.title, item.subject, item.teacherName, item.description
            )
            if (score > 0) {
                candidates += ScoredCitation(
                    citation = RagCitation(
                        sourceType = "ملف مكتبة",
                        title = item.title,
                        subject = item.subject,
                        targetId = item.id,
                        snippet = item.description.ifBlank { "${item.pagesCount} صفحة" }.take(180),
                    ),
                    score = score,
                )
            }
        }

        mistakes.filter {
            !it.mastered && EducationalIdentityEngine.isSubjectMatch(profile, it.subject)
        }.forEach { mistake ->
            val score = GlobalSearchEngine.matchScore(
                qNorm, mistake.questionText, mistake.subject, "", mistake.explanation
            )
            if (score > 0) {
                candidates += ScoredCitation(
                    citation = RagCitation(
                        sourceType = "بنك الأخطاء",
                        title = mistake.questionText.take(60),
                        subject = mistake.subject,
                        targetId = mistake.id,
                        snippet = mistake.explanation.ifBlank { "خطأ مسجل يحتاج مراجعة" }.take(160),
                    ),
                    score = score + 8,
                )
            }
        }

        val topCitations = candidates
            .sortedByDescending { it.score }
            .take(topK)
            .map { it.citation }

        return RagContextBundle(
            profileIdentity = profile.identityBadge,
            allowedSubjects = allowedSubjects,
            weakSubjects = weakSubjects,
            citations = topCitations,
        )
    }
}
