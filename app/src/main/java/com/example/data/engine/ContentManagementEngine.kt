package com.example.data.engine

import com.example.data.Exam
import com.example.data.Lesson
import com.example.data.LibraryItem
import com.example.data.MediaUrlHelper

/**
 * Full content lifecycle management statuses supported by the Content Management Engine.
 */
enum class ContentLifecycleStatus(val labelAr: String) {
    DRAFT("مسودة"),
    SCHEDULED("مجدول للنشر"),
    PUBLISHED("منشور"),
    HIDDEN("مخفي"),
    ARCHIVED("مؤرشف"),
    ;

    fun isVisibleToStudent(publishAtMs: Long? = null, nowMs: Long = System.currentTimeMillis()): Boolean =
        when (this) {
            PUBLISHED -> publishAtMs == null || publishAtMs <= nowMs
            SCHEDULED -> publishAtMs != null && publishAtMs <= nowMs
            DRAFT, HIDDEN, ARCHIVED -> false
        }

    companion object {
        fun safeParse(raw: String?): ContentLifecycleStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PUBLISHED
    }
}

/**
 * Structured linked curriculum hierarchy:
 * System -> Grade -> Track -> Subject -> Unit -> Lesson -> (Files + Exams)
 */
data class ContentGraphNode(
    val lesson: Lesson,
    val relatedFiles: List<LibraryItem>,
    val relatedExams: List<Exam>,
    val lifecycle: ContentLifecycleStatus,
    val version: Int = 1,
)

data class UnitGraphNode(
    val unitName: String,
    val lessons: List<ContentGraphNode>,
)

data class SubjectGraphNode(
    val subjectName: String,
    val units: List<UnitGraphNode>,
    val totalLessons: Int,
    val totalFiles: Int,
    val totalExams: Int,
    val countsInTotal: Boolean,
    val maxScore: Int,
)

data class ContentValidationIssue(
    val entityType: String,
    val entityId: String,
    val title: String,
    val severity: Severity,
    val messageAr: String,
) {
    enum class Severity(val labelAr: String) {
        ERROR("حرج"),
        WARNING("تحذير"),
    }
}

data class DuplicateContentGroup(
    val entityType: String,
    val normalizedSignature: String,
    val ids: List<String>,
    val sampleTitle: String,
)

data class ContentHealthReport(
    val totalLessons: Int,
    val publishedLessons: Int,
    val archivedOrHiddenLessons: Int,
    val totalExams: Int,
    val totalLibraryItems: Int,
    val completenessScorePercent: Int,
    val issues: List<ContentValidationIssue>,
    val duplicates: List<DuplicateContentGroup>,
)

/**
 * Central Content Management Engine linking every learning entity inside a single
 * versioned, validated curriculum graph with duplicate detection and lifecycle filtering.
 */
object ContentManagementEngine {

    /**
     * Filters and builds a student-safe curriculum tree strictly scoped to [profile].
     */
    fun buildStudentCurriculumTree(
        rawProfile: AcademicProfile,
        lessons: List<Lesson>,
        exams: List<Exam>,
        libraryItems: List<LibraryItem>,
        nowMs: Long = System.currentTimeMillis(),
    ): List<SubjectGraphNode> {
        val profile = EducationalIdentityEngine.normalizeProfile(rawProfile)
        val specs = EducationalIdentityEngine.officialSubjectsFor(profile)

        val visibleLessons = lessons.filter { lesson ->
            val status = ContentLifecycleStatus.safeParse(lesson.visibility)
            status.isVisibleToStudent(nowMs = nowMs) &&
                EducationalIdentityEngine.isContentAllowed(
                    rawProfile = profile,
                    contentGrade = lesson.grade,
                    contentTrack = lesson.track,
                    contentSubject = lesson.subject,
                )
        }

        val visibleExams = exams.filter { exam ->
            val status = ContentLifecycleStatus.safeParse(exam.visibility)
            status.isVisibleToStudent(nowMs = nowMs) &&
                EducationalIdentityEngine.isContentAllowed(
                    rawProfile = profile,
                    contentGrade = exam.grade,
                    contentTrack = exam.track,
                    contentSubject = exam.subject,
                )
        }

        val visibleLibrary = libraryItems.filter { item ->
            val status = ContentLifecycleStatus.safeParse(item.visibility)
            status.isVisibleToStudent(nowMs = nowMs) &&
                EducationalIdentityEngine.isContentAllowed(
                    rawProfile = profile,
                    contentGrade = item.grade,
                    contentSubject = item.subject,
                )
        }

        // Group lessons by canonical subject name so aliases merge cleanly.
        val canonicalMap = visibleLessons.groupBy { lesson ->
            specs.firstOrNull { spec ->
                EducationalIdentityEngine.subjectAliases(spec.name).any { alias ->
                    EducationalIdentityEngine.normalizeArabicBasic(alias) ==
                        EducationalIdentityEngine.normalizeArabicBasic(lesson.subject)
                }
            }?.name ?: lesson.subject.ifBlank { "عام" }
        }

        return canonicalMap.entries.map { (subjectName, subjectLessons) ->
            val spec = specs.firstOrNull { it.name == subjectName }
            val units = subjectLessons
                .sortedWith(compareBy<Lesson> { it.orderIndex }.thenBy { it.title })
                .groupBy { it.unitName.ifBlank { "الوحدة الأساسية" } }
                .entries
                .map { (unitName, unitLessons) ->
                    val nodes = unitLessons.map { lesson ->
                        val normLessonSubject = EducationalIdentityEngine.normalizeArabicBasic(lesson.subject)
                        val normLessonTitle = EducationalIdentityEngine.normalizeArabicBasic(lesson.title)
                        val relatedFiles = visibleLibrary.filter { file ->
                            EducationalIdentityEngine.normalizeArabicBasic(file.subject) == normLessonSubject &&
                                (file.title.contains(lesson.unitName.take(8)) ||
                                    EducationalIdentityEngine.normalizeArabicBasic(file.title).contains(normLessonTitle.take(10)) ||
                                    file.teacherName.equals(lesson.teacherName, ignoreCase = true))
                        }
                        val relatedExams = visibleExams.filter { exam ->
                            EducationalIdentityEngine.normalizeArabicBasic(exam.subject) == normLessonSubject
                        }
                        ContentGraphNode(
                            lesson = lesson,
                            relatedFiles = relatedFiles,
                            relatedExams = relatedExams,
                            lifecycle = ContentLifecycleStatus.safeParse(lesson.visibility),
                        )
                    }
                    UnitGraphNode(unitName = unitName, lessons = nodes)
                }

            SubjectGraphNode(
                subjectName = subjectName,
                units = units,
                totalLessons = subjectLessons.size,
                totalFiles = visibleLibrary.count {
                    EducationalIdentityEngine.normalizeArabicBasic(it.subject) ==
                        EducationalIdentityEngine.normalizeArabicBasic(subjectName) ||
                        EducationalIdentityEngine.subjectAliases(subjectName).any { alias ->
                            EducationalIdentityEngine.normalizeArabicBasic(alias) ==
                                EducationalIdentityEngine.normalizeArabicBasic(it.subject)
                        }
                },
                totalExams = visibleExams.count {
                    EducationalIdentityEngine.normalizeArabicBasic(it.subject) ==
                        EducationalIdentityEngine.normalizeArabicBasic(subjectName) ||
                        EducationalIdentityEngine.subjectAliases(subjectName).any { alias ->
                            EducationalIdentityEngine.normalizeArabicBasic(alias) ==
                                EducationalIdentityEngine.normalizeArabicBasic(it.subject)
                        }
                },
                countsInTotal = spec?.countsInTotal ?: true,
                maxScore = spec?.maxScore ?: 0,
            )
        }.sortedByDescending { it.countsInTotal }
    }

    /**
     * Validates a single lesson for metadata completeness before publishing.
     */
    fun validateLesson(lesson: Lesson): List<ContentValidationIssue> = buildList {
        if (lesson.title.trim().length < 4) {
            add(ContentValidationIssue("درس", lesson.id, lesson.title, ContentValidationIssue.Severity.ERROR, "عنوان الدرس قصير جداً أو مفقود."))
        }
        if (lesson.subject.isBlank()) {
            add(ContentValidationIssue("درس", lesson.id, lesson.title, ContentValidationIssue.Severity.ERROR, "الدرس غير مرتبط بمادة دراسية."))
        }
        if (lesson.unitName.isBlank()) {
            add(ContentValidationIssue("درس", lesson.id, lesson.title, ContentValidationIssue.Severity.WARNING, "يفضّل ربط الدرس بوحدة تعليمية محددة."))
        }
        if (lesson.teacherName.isBlank()) {
            add(ContentValidationIssue("درس", lesson.id, lesson.title, ContentValidationIssue.Severity.WARNING, "اسم المدرس غير محدد."))
        }
        if (lesson.videoUrl.isBlank()) {
            add(ContentValidationIssue("درس", lesson.id, lesson.title, ContentValidationIssue.Severity.ERROR, "رابط الفيديو مفقود."))
        } else if (!MediaUrlHelper.isSafeHttpsUrl(lesson.videoUrl)) {
            add(ContentValidationIssue("درس", lesson.id, lesson.title, ContentValidationIssue.Severity.ERROR, "رابط الفيديو يجب أن يبدأ بـ https://."))
        }
        if (lesson.summary.trim().length < 10) {
            add(ContentValidationIssue("درس", lesson.id, lesson.title, ContentValidationIssue.Severity.WARNING, "ملخص الدرس قصير (مهم لمحرك البحث ومساعد نبراس RAG)."))
        }
    }

    fun validateExam(exam: Exam): List<ContentValidationIssue> = buildList {
        if (exam.title.trim().length < 4) {
            add(ContentValidationIssue("امتحان", exam.id, exam.title, ContentValidationIssue.Severity.ERROR, "عنوان الامتحان مفقود."))
        }
        if (exam.subject.isBlank()) {
            add(ContentValidationIssue("امتحان", exam.id, exam.title, ContentValidationIssue.Severity.ERROR, "الامتحان غير مرتبط بمادة."))
        }
        if (exam.questions.isEmpty()) {
            add(ContentValidationIssue("امتحان", exam.id, exam.title, ContentValidationIssue.Severity.ERROR, "الامتحان لا يحتوي على أي أسئلة."))
        }
        exam.questions.forEachIndexed { idx, q ->
            if (q.options.size < 2 || q.correctIndex !in q.options.indices) {
                add(
                    ContentValidationIssue(
                        "امتحان",
                        exam.id,
                        exam.title,
                        ContentValidationIssue.Severity.ERROR,
                        "السؤال رقم ${idx + 1} يحتوي على خيارات ناقصة أو إجابة صحيحة غير صالحة."
                    )
                )
            }
            if (q.explanation.isBlank()) {
                add(
                    ContentValidationIssue(
                        "امتحان",
                        exam.id,
                        exam.title,
                        ContentValidationIssue.Severity.WARNING,
                        "السؤال رقم ${idx + 1} بدون شرح/تفسير بعد الحل."
                    )
                )
            }
        }
    }

    fun validateLibraryItem(item: LibraryItem): List<ContentValidationIssue> = buildList {
        if (item.title.trim().length < 3) {
            add(ContentValidationIssue("ملف", item.id, item.title, ContentValidationIssue.Severity.ERROR, "عنوان الملف مفقود."))
        }
        if (item.subject.isBlank()) {
            add(ContentValidationIssue("ملف", item.id, item.title, ContentValidationIssue.Severity.ERROR, "الملف غير مرتبط بمادة."))
        }
        if (item.pdfUrl.isBlank() || !MediaUrlHelper.isSafeHttpsUrl(item.pdfUrl)) {
            add(ContentValidationIssue("ملف", item.id, item.title, ContentValidationIssue.Severity.ERROR, "رابط PDF مفقود أو غير آمن."))
        }
    }

    /**
     * Detects duplicate lessons, exams, or library files using normalized Arabic signatures.
     */
    fun detectDuplicates(
        lessons: List<Lesson>,
        exams: List<Exam>,
        libraryItems: List<LibraryItem>,
    ): List<DuplicateContentGroup> = buildList {
        lessons.groupBy {
            "${EducationalIdentityEngine.normalizeArabicBasic(it.title)}|${it.grade}|${EducationalIdentityEngine.normalizeArabicBasic(it.subject)}"
        }.forEach { (sig, group) ->
            if (group.size > 1) {
                add(DuplicateContentGroup("درس", sig, group.map { it.id }, group.first().title))
            }
        }

        exams.groupBy {
            "${EducationalIdentityEngine.normalizeArabicBasic(it.title)}|${it.grade}|${EducationalIdentityEngine.normalizeArabicBasic(it.subject)}"
        }.forEach { (sig, group) ->
            if (group.size > 1) {
                add(DuplicateContentGroup("امتحان", sig, group.map { it.id }, group.first().title))
            }
        }

        libraryItems.groupBy {
            "${EducationalIdentityEngine.normalizeArabicBasic(it.title)}|${it.grade}|${EducationalIdentityEngine.normalizeArabicBasic(it.subject)}"
        }.forEach { (sig, group) ->
            if (group.size > 1) {
                add(DuplicateContentGroup("ملف مكتبة", sig, group.map { it.id }, group.first().title))
            }
        }
    }

    /**
     * Generates a full content quality report for the Owner Dashboard.
     */
    fun auditCatalog(
        lessons: List<Lesson>,
        exams: List<Exam>,
        libraryItems: List<LibraryItem>,
    ): ContentHealthReport {
        val issues = buildList {
            lessons.forEach { addAll(validateLesson(it)) }
            exams.forEach { addAll(validateExam(it)) }
            libraryItems.forEach { addAll(validateLibraryItem(it)) }
        }
        val duplicates = detectDuplicates(lessons, exams, libraryItems)
        val totalItems = (lessons.size + exams.size + libraryItems.size).coerceAtLeast(1)
        val itemsWithErrors = issues
            .filter { it.severity == ContentValidationIssue.Severity.ERROR }
            .map { "${it.entityType}:${it.entityId}" }
            .distinct()
            .size
        val completeness = (((totalItems - itemsWithErrors).coerceAtLeast(0)) * 100) / totalItems
        val published = lessons.count { ContentLifecycleStatus.safeParse(it.visibility) == ContentLifecycleStatus.PUBLISHED }
        val hiddenOrArchived = lessons.size - published

        return ContentHealthReport(
            totalLessons = lessons.size,
            publishedLessons = published,
            archivedOrHiddenLessons = hiddenOrArchived,
            totalExams = exams.size,
            totalLibraryItems = libraryItems.size,
            completenessScorePercent = completeness,
            issues = issues,
            duplicates = duplicates,
        )
    }
}
