package com.example.data.engine

import android.content.Context
import com.example.data.Community
import com.example.data.Exam
import com.example.data.Lesson
import com.example.data.LibraryItem
import com.example.data.MistakeEntry
import com.example.data.StudyShort
import org.json.JSONArray

enum class SearchContentType(val labelAr: String) {
    ALL("الكل"),
    LESSON("دروس وفيديوهات"),
    EXAM("امتحانات"),
    LIBRARY("ملفات ومذكرات"),
    SHORT("مقاطع سريعة"),
    TEACHER("مدرسون"),
    SUBJECT("مواد دراسية"),
    COMMUNITY("مجتمعات"),
    QUESTION("أسئلة وبنك الأخطاء"),
}

data class SearchResultItem(
    val id: String,
    val type: SearchContentType,
    val title: String,
    val subtitle: String,
    val subject: String,
    val teacherName: String = "",
    val score: Int,
    val targetId: String,
)

data class SearchFilters(
    val type: SearchContentType = SearchContentType.ALL,
    val subject: String = "",
    val teacher: String = "",
)

/**
 * Unified Arabic-aware Global Search Engine strictly scoped to the student's
 * AcademicProfile. Supports diacritic/hamza/ta-marbuta normalization, live suggestions,
 * multi-facet filtering, relevance ranking, and persistent recent searches.
 */
object GlobalSearchEngine {
    private const val PREFS_NAME = "alqimma_global_search_v1"
    private const val MAX_HISTORY = 12

    /** Full Arabic search normalization handling Egyptian spelling variations. */
    fun normalizeArabic(raw: String): String {
        val base = EducationalIdentityEngine.normalizeArabicBasic(raw)
        return base
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    /** Removes leading Arabic definite article ("ال") for fuzzy token matching. */
    fun stemArabicToken(token: String): String =
        if (token.length >= 4 && token.startsWith("ال")) token.removePrefix("ال") else token

    fun matchScore(queryNorm: String, title: String, subject: String, teacher: String, body: String): Int {
        if (queryNorm.isBlank()) return 0
        val titleNorm = normalizeArabic(title)
        val subjNorm = normalizeArabic(subject)
        val teacherNorm = normalizeArabic(teacher)
        val bodyNorm = normalizeArabic(body)
        val tokens = queryNorm.split(" ").filter { it.isNotBlank() }
        if (tokens.isEmpty()) return 0

        var score = 0
        if (titleNorm == queryNorm) score += 120
        else if (titleNorm.startsWith(queryNorm)) score += 90
        else if (titleNorm.contains(queryNorm)) score += 70

        if (subjNorm == queryNorm) score += 65
        else if (subjNorm.contains(queryNorm)) score += 45

        if (teacherNorm.contains(queryNorm)) score += 55
        if (bodyNorm.contains(queryNorm)) score += 25

        var tokenMatches = 0
        tokens.forEach { tok ->
            val stemmed = stemArabicToken(tok)
            val matched = titleNorm.contains(tok) || titleNorm.contains(stemmed) ||
                subjNorm.contains(tok) || subjNorm.contains(stemmed) ||
                teacherNorm.contains(tok) || teacherNorm.contains(stemmed) ||
                bodyNorm.contains(tok) || bodyNorm.contains(stemmed)
            if (matched) {
                tokenMatches += 1
                if (titleNorm.contains(tok) || titleNorm.contains(stemmed)) score += 18
                else score += 10
            }
        }
        return if (tokenMatches == tokens.size || score >= 45) score else 0
    }

    fun search(
        query: String,
        rawProfile: AcademicProfile,
        filters: SearchFilters = SearchFilters(),
        lessons: List<Lesson>,
        exams: List<Exam>,
        libraryItems: List<LibraryItem>,
        shorts: List<StudyShort>,
        communities: List<Community>,
        mistakes: List<MistakeEntry> = emptyList(),
        limit: Int = 40,
    ): List<SearchResultItem> {
        val profile = EducationalIdentityEngine.normalizeProfile(rawProfile)
        val qNorm = normalizeArabic(query)
        val results = mutableListOf<SearchResultItem>()

        // Strictly pre-filter every source to student's authorized profile
        val allowedLessons = lessons.filter {
            ContentLifecycleStatus.safeParse(it.visibility).isVisibleToStudent() &&
                EducationalIdentityEngine.isContentAllowed(profile, it.grade, it.track, it.subject)
        }
        val allowedExams = exams.filter {
            ContentLifecycleStatus.safeParse(it.visibility).isVisibleToStudent() &&
                EducationalIdentityEngine.isContentAllowed(profile, it.grade, it.track, it.subject)
        }
        val allowedLibrary = libraryItems.filter {
            ContentLifecycleStatus.safeParse(it.visibility).isVisibleToStudent() &&
                EducationalIdentityEngine.isContentAllowed(profile, it.grade, contentSubject = it.subject)
        }
        val allowedShorts = shorts.filter {
            ContentLifecycleStatus.safeParse(it.visibility).isVisibleToStudent() &&
                EducationalIdentityEngine.isContentAllowed(profile, it.grade, contentSubject = it.subject)
        }
        val allowedCommunities = communities.filter {
            EducationalIdentityEngine.isContentAllowed(profile, it.grade, contentSubject = it.subject)
        }
        val allowedMistakes = mistakes.filter {
            EducationalIdentityEngine.isSubjectMatch(profile, it.subject)
        }

        val teachers = (allowedLessons.map { it.teacherName } +
            allowedLibrary.map { it.teacherName } +
            allowedShorts.map { it.teacherName })
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()

        val subjects = EducationalIdentityEngine.officialSubjectsFor(profile).map { it.name }

        if (filters.type == SearchContentType.ALL || filters.type == SearchContentType.SUBJECT) {
            subjects.forEach { subj ->
                val s = if (qNorm.isBlank()) 40 else matchScore(qNorm, subj, subj, "", "")
                if (s > 0 && matchesFacets(filters, subj, "")) {
                    results += SearchResultItem(
                        id = "subj_$subj",
                        type = SearchContentType.SUBJECT,
                        title = subj,
                        subtitle = "مادة ضمن ${profile.effectiveTrackLabel}",
                        subject = subj,
                        score = s,
                        targetId = subj,
                    )
                }
            }
        }

        if (filters.type == SearchContentType.ALL || filters.type == SearchContentType.TEACHER) {
            teachers.forEach { teacher ->
                val teacherSubj = allowedLessons.firstOrNull { it.teacherName == teacher }?.subject.orEmpty()
                val s = if (qNorm.isBlank()) 35 else matchScore(qNorm, teacher, teacherSubj, teacher, "")
                if (s > 0 && matchesFacets(filters, teacherSubj, teacher)) {
                    results += SearchResultItem(
                        id = "teacher_$teacher",
                        type = SearchContentType.TEACHER,
                        title = teacher,
                        subtitle = if (teacherSubj.isNotBlank()) "مدرس $teacherSubj" else "مدرس على القمة",
                        subject = teacherSubj,
                        teacherName = teacher,
                        score = s,
                        targetId = teacher,
                    )
                }
            }
        }

        if (filters.type == SearchContentType.ALL || filters.type == SearchContentType.LESSON) {
            allowedLessons.forEach { lesson ->
                val s = if (qNorm.isBlank()) 30 else matchScore(
                    qNorm, lesson.title, lesson.subject, lesson.teacherName, "${lesson.unitName} ${lesson.summary}"
                )
                if (s > 0 && matchesFacets(filters, lesson.subject, lesson.teacherName)) {
                    results += SearchResultItem(
                        id = "lesson_${lesson.id}",
                        type = SearchContentType.LESSON,
                        title = lesson.title,
                        subtitle = "${lesson.subject} • ${lesson.teacherName.ifBlank { "القمة" }} • ${lesson.durationMinutes} د",
                        subject = lesson.subject,
                        teacherName = lesson.teacherName,
                        score = s + 6,
                        targetId = lesson.id,
                    )
                }
            }
        }

        if (filters.type == SearchContentType.ALL || filters.type == SearchContentType.EXAM) {
            allowedExams.forEach { exam ->
                val s = if (qNorm.isBlank()) 28 else matchScore(
                    qNorm, exam.title, exam.subject, "", exam.questions.joinToString(" ") { it.text }
                )
                if (s > 0 && matchesFacets(filters, exam.subject, "")) {
                    results += SearchResultItem(
                        id = "exam_${exam.id}",
                        type = SearchContentType.EXAM,
                        title = exam.title,
                        subtitle = "${exam.subject} • ${exam.questions.size} سؤال • ${exam.durationMinutes} د",
                        subject = exam.subject,
                        score = s + 4,
                        targetId = exam.id,
                    )
                }
            }
        }

        if (filters.type == SearchContentType.ALL || filters.type == SearchContentType.LIBRARY) {
            allowedLibrary.forEach { item ->
                val s = if (qNorm.isBlank()) 26 else matchScore(
                    qNorm, item.title, item.subject, item.teacherName, item.description
                )
                if (s > 0 && matchesFacets(filters, item.subject, item.teacherName)) {
                    results += SearchResultItem(
                        id = "lib_${item.id}",
                        type = SearchContentType.LIBRARY,
                        title = item.title,
                        subtitle = "${item.subject} • ${item.pagesCount} صفحة",
                        subject = item.subject,
                        teacherName = item.teacherName,
                        score = s + 3,
                        targetId = item.id,
                    )
                }
            }
        }

        if (filters.type == SearchContentType.ALL || filters.type == SearchContentType.SHORT) {
            allowedShorts.forEach { short ->
                val s = if (qNorm.isBlank()) 22 else matchScore(
                    qNorm, short.title, short.subject, short.teacherName, short.keyTakeaway
                )
                if (s > 0 && matchesFacets(filters, short.subject, short.teacherName)) {
                    results += SearchResultItem(
                        id = "short_${short.id}",
                        type = SearchContentType.SHORT,
                        title = short.title,
                        subtitle = "${short.subject} • مقطع ${short.durationSec} ث",
                        subject = short.subject,
                        teacherName = short.teacherName,
                        score = s,
                        targetId = short.id,
                    )
                }
            }
        }

        if (filters.type == SearchContentType.ALL || filters.type == SearchContentType.COMMUNITY) {
            allowedCommunities.forEach { comm ->
                val s = if (qNorm.isBlank()) 18 else matchScore(
                    qNorm, comm.name, comm.subject, "", comm.description
                )
                if (s > 0 && matchesFacets(filters, comm.subject, "")) {
                    results += SearchResultItem(
                        id = "comm_${comm.id}",
                        type = SearchContentType.COMMUNITY,
                        title = comm.name,
                        subtitle = "${comm.typeEnum.labelAr} • ${comm.subject}",
                        subject = comm.subject,
                        score = s,
                        targetId = comm.id,
                    )
                }
            }
        }

        if (filters.type == SearchContentType.ALL || filters.type == SearchContentType.QUESTION) {
            allowedMistakes.forEach { m ->
                val s = if (qNorm.isBlank()) 15 else matchScore(
                    qNorm, m.questionText, m.subject, "", "${m.examTitle} ${m.explanation}"
                )
                if (s > 0 && matchesFacets(filters, m.subject, "")) {
                    results += SearchResultItem(
                        id = "q_${m.id}",
                        type = SearchContentType.QUESTION,
                        title = m.questionText.take(80),
                        subtitle = "بنك الأخطاء • ${m.subject}",
                        subject = m.subject,
                        score = s,
                        targetId = m.id,
                    )
                }
            }
        }

        return results.sortedByDescending { it.score }.take(limit)
    }

    /** Generates live autocomplete suggestions from authorized student content only. */
    fun suggestions(
        query: String,
        rawProfile: AcademicProfile,
        lessons: List<Lesson>,
        exams: List<Exam>,
        libraryItems: List<LibraryItem>,
        limit: Int = 6,
    ): List<String> {
        val profile = EducationalIdentityEngine.normalizeProfile(rawProfile)
        val qNorm = normalizeArabic(query)
        val pool = buildList {
            EducationalIdentityEngine.officialSubjectsFor(profile).forEach { add(it.name) }
            lessons.filter {
                EducationalIdentityEngine.isContentAllowed(profile, it.grade, it.track, it.subject)
            }.forEach {
                add(it.title)
                if (it.teacherName.isNotBlank()) add(it.teacherName)
            }
            exams.filter {
                EducationalIdentityEngine.isContentAllowed(profile, it.grade, it.track, it.subject)
            }.forEach { add(it.title) }
            libraryItems.filter {
                EducationalIdentityEngine.isContentAllowed(profile, it.grade, contentSubject = it.subject)
            }.forEach { add(it.title) }
        }.map { it.trim() }.filter { it.isNotBlank() }.distinct()

        return if (qNorm.isBlank()) {
            pool.take(limit)
        } else {
            pool.filter { normalizeArabic(it).contains(qNorm) }.take(limit)
        }
    }

    private fun matchesFacets(filters: SearchFilters, subject: String, teacher: String): Boolean {
        if (filters.subject.isNotBlank() &&
            !StudentIntelligenceEngine.sameSubject(filters.subject, subject)
        ) {
            return false
        }
        if (filters.teacher.isNotBlank() &&
            !normalizeArabic(teacher).contains(normalizeArabic(filters.teacher))
        ) {
            return false
        }
        return true
    }

    // ---- Persistent Recent Search History ----

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun historyKey(accountKey: String) =
        "hist_${accountKey.trim().ifBlank { "default" }.replace(Regex("[^A-Za-z0-9_-]"), "_")}"

    fun loadRecentSearches(context: Context, accountKey: String): List<String> {
        val raw = prefs(context).getString(historyKey(accountKey), null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList { for (i in 0 until arr.length()) add(arr.optString(i)) }
                .filter { it.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    fun recordSearch(context: Context, accountKey: String, query: String): List<String> {
        val clean = query.trim()
        if (clean.length < 2) return loadRecentSearches(context, accountKey)
        val updated = (listOf(clean) + loadRecentSearches(context, accountKey)
            .filterNot { normalizeArabic(it) == normalizeArabic(clean) })
            .take(MAX_HISTORY)
        prefs(context).edit().putString(historyKey(accountKey), JSONArray(updated).toString()).apply()
        return updated
    }

    fun clearRecentSearches(context: Context, accountKey: String) {
        prefs(context).edit().remove(historyKey(accountKey)).apply()
    }
}
