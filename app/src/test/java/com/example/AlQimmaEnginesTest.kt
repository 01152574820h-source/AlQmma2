package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.BaccalaureateTrack
import com.example.data.Community
import com.example.data.EducationSystem
import com.example.data.Exam
import com.example.data.ExamAttempt
import com.example.data.ExamQuestion
import com.example.data.Grade
import com.example.data.Lesson
import com.example.data.LibraryItem
import com.example.data.MediaUrlHelper
import com.example.data.MistakeEntry
import com.example.data.PlanTier
import com.example.data.ReelSourceType
import com.example.data.StudyShort
import com.example.data.StudyTask
import com.example.data.Track
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.data.WatchAndDownloadStore
import com.example.data.engine.AcademicProfile
import com.example.data.engine.AssessmentEngine
import com.example.data.engine.ContentLifecycleStatus
import com.example.data.engine.ContentManagementEngine
import com.example.data.engine.DigitalLibraryAndMediaEngine
import com.example.data.engine.EducationalIdentityEngine
import com.example.data.engine.ExamDraftState
import com.example.data.engine.GlobalSearchEngine
import com.example.data.engine.LibraryItemCategory
import com.example.data.engine.NetworkStatusKind
import com.example.data.engine.NextStepKind
import com.example.data.engine.NibrasRagEngine
import com.example.data.engine.OfflineSyncEngine
import com.example.data.engine.RecommendationEngine
import com.example.data.engine.RecommendationType
import com.example.data.engine.SearchContentType
import com.example.data.engine.SearchFilters
import com.example.data.engine.StudentIntelligenceEngine
import com.example.data.engine.SyncOperationType
import com.example.data.engine.SyncQueueItem
import com.example.data.engine.VideoQualityPref
import com.example.data.engine.VideoTelemetryEvent
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.Date

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AlQimmaEnginesTest {

    private fun appContext(): Context = ApplicationProvider.getApplicationContext()

    private val physicsThirdProfile = AcademicProfile(
        accountKey = "acc_sci_3",
        system = EducationSystem.THANAWEya,
        grade = Grade.THIRD,
        track = Track.SCIENCE,
    )

    private val literaryFirstProfile = AcademicProfile(
        accountKey = "acc_lit_1",
        system = EducationSystem.THANAWEya,
        grade = Grade.FIRST,
        track = Track.GENERAL,
    )

    private val sampleLessons = listOf(
        Lesson(
            id = "l_phys_1",
            title = "قانون أوم للدائرة المغلقة",
            subject = "الفيزياء",
            unitName = "الكهربية التيارية",
            teacherName = "أ. كريم حسن",
            grade = Grade.THIRD.name,
            track = Track.SCIENCE.name,
            durationMinutes = 40L,
            videoUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            summary = "شرح مفصل للعلاقة بين شدة التيار والمقاومة الداخلية والقوة الدافعة الكهربية.",
            visibility = "PUBLISHED",
            orderIndex = 1L,
        ),
        Lesson(
            id = "l_phys_2",
            title = "قانون أوم للدائره المغلقه", // duplicate after Arabic normalization
            subject = "الفيزياء",
            unitName = "الكهربية التيارية",
            teacherName = "أ. كريم حسن",
            grade = Grade.THIRD.name,
            track = Track.SCIENCE.name,
            durationMinutes = 35L,
            videoUrl = "http://insecure.example.com/bad.mp4", // insecure URL error
            summary = "قصير", // warning
            visibility = "PUBLISHED",
            orderIndex = 2L,
        ),
        Lesson(
            id = "l_hidden",
            title = "درس مخفي للمراجعة",
            subject = "الفيزياء",
            unitName = "الكهربية",
            teacherName = "أ. كريم حسن",
            grade = Grade.THIRD.name,
            track = Track.SCIENCE.name,
            durationMinutes = 20L,
            videoUrl = "https://www.youtube.com/watch?v=abc123def45",
            summary = "محتوى قيد الإعداد ولا يجب أن يظهر للطالب.",
            visibility = "HIDDEN",
            orderIndex = 3L,
        ),
        Lesson(
            id = "l_hist_lit",
            title = "الحملة الفرنسية على مصر",
            subject = "التاريخ",
            unitName = "التاريخ الحديث",
            teacherName = "أ. سامح علي",
            grade = Grade.THIRD.name,
            track = Track.LITERARY.name,
            durationMinutes = 45L,
            videoUrl = "https://www.youtube.com/watch?v=xyz987uvw12",
            summary = "أسباب الحملة الفرنسية ونتائجها على المجتمع المصري.",
            visibility = "PUBLISHED",
            orderIndex = 1L,
        ),
        Lesson(
            id = "l_g1_sci",
            title = "العلوم المتكاملة والطاقة",
            subject = "العلوم المتكاملة",
            unitName = "البيئة والطاقة",
            teacherName = "أ. منى سعيد",
            grade = Grade.FIRST.name,
            track = Track.GENERAL.name,
            durationMinutes = 30L,
            videoUrl = "https://www.youtube.com/watch?v=sci12345678",
            summary = "أساسيات تكامل الفيزياء والكيمياء والأحياء للصف الأول.",
            visibility = "PUBLISHED",
            orderIndex = 1L,
        ),
    )

    private val sampleExams = listOf(
        Exam(
            id = "ex_phys_1",
            title = "امتحان التيار والمقاومة",
            subject = "الفيزياء",
            grade = Grade.THIRD.name,
            track = Track.SCIENCE.name,
            durationMinutes = 20L,
            passPercent = 60L,
            visibility = "PUBLISHED",
            questions = listOf(
                ExamQuestion(
                    text = "احسب شدة التيار المار عند مضاعفة المقاومة الكلية في الدائرة المغلقة؟",
                    options = listOf("تزداد للضعف", "تقل للنصف", "تظل ثابتة", "تنعدم"),
                    correctIndex = 1L,
                    explanation = "وفقاً لقانون أوم العلاقة عكسية بين التيار والمقاومة.",
                ),
                ExamQuestion(
                    text = "وحدة قياس المقاومة الكهربية هي؟",
                    options = listOf("أمبير", "فولت", "أوم", "كولوم"),
                    correctIndex = 2L,
                    explanation = "تُقاس المقاومة بالأوم (Ω).",
                ),
            ),
        ),
        Exam(
            id = "ex_hist_lit",
            title = "اختبار الحملة الفرنسية",
            subject = "التاريخ",
            grade = Grade.THIRD.name,
            track = Track.LITERARY.name,
            durationMinutes = 15L,
            passPercent = 50L,
            visibility = "PUBLISHED",
            questions = listOf(
                ExamQuestion(
                    text = "متى وصلت الحملة الفرنسية إلى الإسكندرية؟",
                    options = listOf("1798", "1801", "1805", "1882"),
                    correctIndex = 0L,
                    explanation = "وصلت في يوليو 1798.",
                )
            ),
        ),
    )

    private val sampleLibrary = listOf(
        LibraryItem(
            id = "lib_phys_1",
            title = "مذكرة قوانين الكهربية التيارية",
            subject = "الفيزياء",
            grade = Grade.THIRD.name,
            teacherName = "أ. كريم حسن",
            description = "ملخص شامل لكل قوانين ومسائل قانون أوم للدائرة المغلقة.",
            pagesCount = 28L,
            pdfUrl = "https://example.com/physics.pdf",
            visibility = "PUBLISHED",
        ),
        LibraryItem(
            id = "lib_hist_1",
            title = "كتاب التاريخ الحديث",
            subject = "التاريخ",
            grade = Grade.THIRD.name,
            teacherName = "أ. سامح علي",
            description = "ملخص أحداث الحملة الفرنسية.",
            pagesCount = 50L,
            pdfUrl = "https://example.com/history.pdf",
            visibility = "PUBLISHED",
        ),
    )

    @Test
    fun educationalIdentity_enforcesOfficialScoresAndStrictIsolation() {
        // Thanaweya Amma Grade 3 total must equal 320 across all 3 tracks
        listOf(Track.SCIENCE, Track.MATH, Track.LITERARY).forEach { track ->
            val profile = AcademicProfile(
                system = EducationSystem.THANAWEya,
                grade = Grade.THIRD,
                track = track,
            )
            assertEquals(320, EducationalIdentityEngine.maxTotalScore(profile))
        }

        // Baccalaureate Grade 1 is foundation (0 in final total) and has no specialized tracks
        val bacG1 = AcademicProfile(system = EducationSystem.BACCALAUREATE, grade = Grade.FIRST)
        assertEquals(0, EducationalIdentityEngine.maxTotalScore(bacG1))
        assertTrue(EducationalIdentityEngine.availableBaccalaureateTracks(Grade.FIRST).isEmpty())

        // Baccalaureate Grade 2 auto-normalizes elective & exposes all 4 tracks
        assertEquals(4, EducationalIdentityEngine.availableBaccalaureateTracks(Grade.SECOND).size)
        val bacG2 = EducationalIdentityEngine.normalizeProfile(
            AcademicProfile(
                system = EducationSystem.BACCALAUREATE,
                grade = Grade.SECOND,
                bacTrack = BaccalaureateTrack.MEDICINE_LIFE,
                bacElective = "INVALID_ELECTIVE",
            )
        )
        assertTrue(bacG2.bacElective in BaccalaureateTrack.MEDICINE_LIFE.electiveChoices)

        // Zero cross-track or cross-grade leakage
        assertTrue(
            EducationalIdentityEngine.isContentAllowed(
                physicsThirdProfile, Grade.THIRD.name, Track.SCIENCE.name, "الفيزياء"
            )
        )
        assertFalse(
            EducationalIdentityEngine.isContentAllowed(
                physicsThirdProfile, Grade.THIRD.name, Track.LITERARY.name, "التاريخ"
            )
        )
        assertFalse(
            EducationalIdentityEngine.isContentAllowed(
                physicsThirdProfile, Grade.FIRST.name, Track.GENERAL.name, "العلوم المتكاملة"
            )
        )
        assertFalse(
            EducationalIdentityEngine.isContentAllowed(
                physicsThirdProfile, Grade.THIRD.name, Track.SCIENCE.name, "الفيزياء", contentSystemTag = "BACCALAUREATE"
            )
        )

        // Student promotion archives progress snapshot cleanly
        val promoted = EducationalIdentityEngine.promoteStudent(
            current = AcademicProfile(system = EducationSystem.THANAWEya, grade = Grade.SECOND, track = Track.SCIENCE),
            targetGrade = Grade.THIRD,
            targetTrack = Track.MATH,
            completedLessons = 18,
            examsTaken = 7,
            averageExamPercent = 88,
            xpEarned = 1450L,
        )
        assertEquals(Grade.THIRD, promoted.grade)
        assertEquals(Track.MATH, promoted.track)
        assertEquals("2027-2028", promoted.academicYear)
        assertEquals(1, promoted.archiveHistory.size)
        assertEquals(Grade.SECOND, promoted.archiveHistory.first().grade)
        assertEquals(18, promoted.archiveHistory.first().completedLessons)

        // Account-scoped persistence
        val ctx = appContext()
        EducationalIdentityEngine.saveProfile(ctx, physicsThirdProfile)
        EducationalIdentityEngine.saveProfile(ctx, literaryFirstProfile)
        assertEquals(Grade.THIRD, EducationalIdentityEngine.loadProfile(ctx, "acc_sci_3").grade)
        assertEquals(Grade.FIRST, EducationalIdentityEngine.loadProfile(ctx, "acc_lit_1").grade)
    }

    @Test
    fun contentManagement_handlesLifecycleDuplicatesAndValidation() {
        val now = 1_000_000L
        assertTrue(ContentLifecycleStatus.PUBLISHED.isVisibleToStudent(nowMs = now))
        assertFalse(ContentLifecycleStatus.DRAFT.isVisibleToStudent(nowMs = now))
        assertFalse(ContentLifecycleStatus.HIDDEN.isVisibleToStudent(nowMs = now))
        assertFalse(ContentLifecycleStatus.ARCHIVED.isVisibleToStudent(nowMs = now))
        assertFalse(ContentLifecycleStatus.SCHEDULED.isVisibleToStudent(publishAtMs = now + 5_000L, nowMs = now))
        assertTrue(ContentLifecycleStatus.SCHEDULED.isVisibleToStudent(publishAtMs = now - 1_000L, nowMs = now))

        val report = ContentManagementEngine.auditCatalog(sampleLessons, sampleExams, sampleLibrary)
        assertEquals(1, report.duplicates.size)
        assertEquals("درس", report.duplicates.first().entityType)
        assertTrue(report.issues.any { it.messageAr.contains("https://") })

        val tree = ContentManagementEngine.buildStudentCurriculumTree(
            rawProfile = physicsThirdProfile,
            lessons = sampleLessons,
            exams = sampleExams,
            libraryItems = sampleLibrary,
        )
        // Must contain Physics only — never History (Literary), Grade 1, or Hidden lessons
        assertEquals(listOf("الفيزياء"), tree.map { it.subjectName })
        val allVisibleIds = tree.flatMap { it.units }.flatMap { it.lessons }.map { it.lesson.id }
        assertFalse("l_hidden" in allVisibleIds)
        assertFalse("l_hist_lit" in allVisibleIds)
        assertFalse("l_g1_sci" in allVisibleIds)
    }

    @Test
    fun intelligenceAndRecommendations_areDataDrivenAndRespectOptOut() {
        val now = System.currentTimeMillis()
        val attempts = listOf(
            ExamAttempt(
                id = "a1", examId = "ex_phys_1", examTitle = "امتحان 2", subject = "الفيزياء",
                score = 5, totalQuestions = 10, percent = 50, passed = false,
                createdAt = Timestamp(Date(now - 1_000L)),
            ),
            ExamAttempt(
                id = "a2", examId = "ex_phys_1", examTitle = "امتحان 1", subject = "الفيزياء",
                score = 8, totalQuestions = 10, percent = 80, passed = true,
                createdAt = Timestamp(Date(now - 86_400_000L)),
            ),
        )
        val mistakes = listOf(
            MistakeEntry(id = "m1", subject = "الفيزياء", questionText = "سؤال مقاومة 1", mastered = false),
            MistakeEntry(id = "m2", subject = "الفيزياء", questionText = "سؤال مقاومة 2", mastered = false),
        )
        val snapshot = StudentIntelligenceEngine.analyze(
            rawProfile = physicsThirdProfile,
            lessons = sampleLessons,
            watchedLessonIds = setOf("l_phys_1"),
            attempts = attempts,
            mistakes = mistakes,
            tasks = listOf(StudyTask(id = "t1", title = "مراجعة كيرشوف", subject = "الفيزياء")),
            nowMs = now,
        )

        val phys = snapshot.subjects.first { it.subject == "الفيزياء" }
        assertTrue(phys.needsReview)
        assertEquals(-30, phys.trendDeltaPercent)
        assertEquals(65, phys.averageExamPercent)
        assertEquals(NextStepKind.REVIEW_MISTAKES, snapshot.nextStep.kind)
        assertTrue(snapshot.hasEnoughData)

        val recs = RecommendationEngine.generate(
            rawProfile = physicsThirdProfile,
            intelligence = snapshot,
            lessons = sampleLessons,
            watchedLessonIds = setOf("l_phys_1"),
            exams = sampleExams,
            libraryItems = sampleLibrary,
            shorts = listOf(StudyShort(id = "s1", title = "حيلة أوم", subject = "الفيزياء", grade = Grade.THIRD.name)),
            mistakes = mistakes,
        )
        assertTrue(recs.isNotEmpty())
        assertEquals(RecommendationType.ERROR_REVIEW, recs.first().type)
        assertTrue(recs.none { it.subject == "التاريخ" })

        // Opt-out disables personalized recommendations completely
        val optedOut = physicsThirdProfile.copy(personalRecommendationsEnabled = false)
        assertTrue(
            RecommendationEngine.generate(
                rawProfile = optedOut,
                intelligence = snapshot,
                lessons = sampleLessons,
                watchedLessonIds = emptySet(),
                exams = sampleExams,
                libraryItems = sampleLibrary,
                shorts = emptyList(),
                mistakes = mistakes,
            ).isEmpty()
        )
    }

    @Test
    fun globalSearch_normalizesArabicIsolatesProfileAndPersistsHistory() {
        val ctx = appContext()
        val norm = GlobalSearchEngine.normalizeArabic("قَانُونُ أُومَ للدائرةِ المُغلقةِ")
        assertEquals("قانون اوم للدايره المغلقه", norm)

        // Query with different hamza/ta-marbuta spelling still matches physics lesson
        val results = GlobalSearchEngine.search(
            query = "اوم المغلقه",
            rawProfile = physicsThirdProfile,
            filters = SearchFilters(type = SearchContentType.ALL),
            lessons = sampleLessons,
            exams = sampleExams,
            libraryItems = sampleLibrary,
            shorts = emptyList(),
            communities = listOf(
                Community(id = "c_hist", name = "مجموعة التاريخ", grade = Grade.THIRD.name, subject = "التاريخ")
            ),
        )
        assertTrue(results.any { it.type == SearchContentType.LESSON && it.targetId == "l_phys_1" })
        assertTrue(results.none { it.subject == "التاريخ" })

        // Literary History search returns zero items for Science student
        val leaked = GlobalSearchEngine.search(
            query = "الحملة الفرنسية",
            rawProfile = physicsThirdProfile,
            lessons = sampleLessons,
            exams = sampleExams,
            libraryItems = sampleLibrary,
            shorts = emptyList(),
            communities = emptyList(),
        )
        assertTrue(leaked.isEmpty())

        // Recent search history persistence + dedup
        GlobalSearchEngine.clearRecentSearches(ctx, "acc_sci_3")
        GlobalSearchEngine.recordSearch(ctx, "acc_sci_3", "أوم")
        GlobalSearchEngine.recordSearch(ctx, "acc_sci_3", "الكهربية")
        val hist = GlobalSearchEngine.recordSearch(ctx, "acc_sci_3", "اوم")
        assertEquals(2, hist.size)
        assertEquals("اوم", hist.first())
    }

    @Test
    fun assessmentEngine_separatesAnswerKeyPersistsDraftAndComputesDelta() {
        val ctx = appContext()
        val exam = sampleExams.first()
        val (payload, answerKey) = AssessmentEngine.splitExam(exam)

        // Verify PublicExamQuestionPayload has zero answer-key leakage fields
        val fieldNames = payload.questions.first().javaClass.declaredFields.map { it.name }.toSet()
        assertFalse("correctIndex" in fieldNames)
        assertFalse("explanation" in fieldNames)

        // Draft recovery round-trip
        val draft = ExamDraftState(
            examId = exam.id,
            answers = mapOf(0 to 1),
            currentQuestionIndex = 1,
            remainingSeconds = 950,
        )
        AssessmentEngine.saveDraft(ctx, "acc_sci_3", draft)
        val loaded = AssessmentEngine.loadDraft(ctx, "acc_sci_3", exam.id)
        assertNotNull(loaded)
        assertEquals(1, loaded?.answers?.get(0))
        assertEquals(950, loaded?.remainingSeconds)
        AssessmentEngine.clearDraft(ctx, "acc_sci_3", exam.id)
        assertNull(AssessmentEngine.loadDraft(ctx, "acc_sci_3", exam.id))

        // Grading + delta comparison against previous 50% attempt
        val report = AssessmentEngine.evaluateSubmission(
            payload = payload,
            answerKey = answerKey,
            selectedAnswers = mapOf(0 to 1, 1 to 2),
            previousAttempts = listOf(ExamAttempt(id = "prev", examId = exam.id, subject = "الفيزياء", percent = 50)),
        )
        assertEquals(2, report.score)
        assertEquals(100, report.percent)
        assertTrue(report.passed)
        assertEquals(50, report.deltaFromPrevious)
        assertTrue(report.weakTopics.isEmpty())
    }

    @Test
    fun libraryAndMediaEngine_handlesFavoritesPdfIntegrityAndVideoHealth() {
        val ctx = appContext()
        assertEquals(LibraryItemCategory.BOOK, DigitalLibraryAndMediaEngine.classifyLibraryTitle("كتاب الامتحان فيزياء"))
        assertEquals(LibraryItemCategory.SUMMARY, DigitalLibraryAndMediaEngine.classifyLibraryTitle("ملخص قوانين أوم"))

        assertTrue("lib_1" in DigitalLibraryAndMediaEngine.toggleFavoriteFile(ctx, "u1", "lib_1"))
        assertFalse("lib_1" in DigitalLibraryAndMediaEngine.toggleFavoriteFile(ctx, "u1", "lib_1"))

        DigitalLibraryAndMediaEngine.recordRecentFile(ctx, "u1", "f1")
        DigitalLibraryAndMediaEngine.recordRecentFile(ctx, "u1", "f2")
        val recents = DigitalLibraryAndMediaEngine.recordRecentFile(ctx, "u1", "f1")
        assertEquals(listOf("f1", "f2"), recents)

        DigitalLibraryAndMediaEngine.saveLastReadPage(ctx, "u1", "f1", 42)
        assertEquals(42, DigitalLibraryAndMediaEngine.loadLastReadPage(ctx, "u1", "f1"))

        // PDF integrity detection
        val corrupt = File(ctx.cacheDir, "corrupt.pdf").apply { writeText("<html>not a pdf</html>") }
        val valid = File(ctx.cacheDir, "valid.pdf").apply {
            writeBytes("%PDF-1.7\n".toByteArray(Charsets.US_ASCII) + ByteArray(128))
        }
        assertFalse(DigitalLibraryAndMediaEngine.isDownloadedPdfHealthy(corrupt))
        assertTrue(DigitalLibraryAndMediaEngine.isDownloadedPdfHealthy(valid))

        // Video prefs + telemetry health diagnosis
        DigitalLibraryAndMediaEngine.savePreferredQuality(ctx, "u1", VideoQualityPref.LOW_DATA_360P)
        assertEquals(VideoQualityPref.LOW_DATA_360P, DigitalLibraryAndMediaEngine.loadPreferredQuality(ctx, "u1"))
        DigitalLibraryAndMediaEngine.savePlaybackSpeed(ctx, "u1", 1.5f)
        assertEquals(1.5f, DigitalLibraryAndMediaEngine.loadPlaybackSpeed(ctx, "u1"), 0.01f)
        DigitalLibraryAndMediaEngine.saveLessonResumePositionSec(ctx, "u1", "l_phys_1", 185L)
        assertEquals(185L, DigitalLibraryAndMediaEngine.loadLessonResumePositionSec(ctx, "u1", "l_phys_1"))
        assertTrue("l_phys_1" in DigitalLibraryAndMediaEngine.toggleWatchLater(ctx, "u1", "l_phys_1"))

        val health = DigitalLibraryAndMediaEngine.summarizeVideoHealth(
            events = listOf(
                VideoTelemetryEvent("l1", "CELLULAR_METERED", "BUFFERING"),
                VideoTelemetryEvent("l1", "CELLULAR_METERED", "BUFFERING"),
                VideoTelemetryEvent("l1", "CELLULAR_METERED", "BUFFERING"),
            ),
            currentNetwork = NetworkStatusKind.CELLULAR_METERED,
        )
        assertEquals(VideoQualityPref.LOW_DATA_360P, health.recommendedQuality)
        assertEquals(3, health.bufferingCount)
    }

    @Test
    fun offlineSync_resolvesConflictsAndEnforcesSubscriptionExpiry() {
        val ctx = appContext()
        val older = SyncQueueItem(
            id = "op1",
            accountKey = "sync_u1",
            type = SyncOperationType.TASK_TOGGLED,
            entityId = "task_1",
            payloadJson = "{\"done\":false}",
            clientTimestampMs = 100L,
        )
        val newer = SyncQueueItem(
            id = "op2",
            accountKey = "sync_u1",
            type = SyncOperationType.TASK_TOGGLED,
            entityId = "task_1",
            payloadJson = "{\"done\":true}",
            clientTimestampMs = 200L,
        )
        OfflineSyncEngine.enqueueOperation(ctx, older)
        val queue = OfflineSyncEngine.enqueueOperation(ctx, newer)
        assertEquals(1, queue.size)
        assertEquals("op2", queue.first().id)
        assertTrue(OfflineSyncEngine.resolveConflict(newer, remoteTimestampMs = 150L))
        assertFalse(OfflineSyncEngine.resolveConflict(older, remoteTimestampMs = 150L))

        val completion = older.copy(type = SyncOperationType.LESSON_COMPLETED)
        assertTrue(OfflineSyncEngine.resolveConflict(completion, remoteTimestampMs = 999_999L))

        // Subscription expiry enforcement offline
        val now = 10_000L
        val expiredPro = UserProfile(
            role = UserRole.STUDENT.name,
            planTier = PlanTier.MONTHLY.name,
            subscriptionExpiresAt = Timestamp(Date(now - 5_000L)),
        )
        val activePro = UserProfile(
            role = UserRole.STUDENT.name,
            planTier = PlanTier.TERM.name,
            subscriptionExpiresAt = Timestamp(Date(now + 60_000L)),
        )
        assertFalse(OfflineSyncEngine.canAccessCachedProContent(expiredPro, nowMs = now))
        assertTrue(OfflineSyncEngine.canAccessCachedProContent(activePro, nowMs = now))
        assertTrue(OfflineSyncEngine.CAPABILITY_MATRIX.any { !it.worksOffline })
    }

    @Test
    fun nibrasRag_retrievesOnlyAuthorizedSourcesWithCitations() {
        val bundle = NibrasRagEngine.retrieve(
            query = "اشرح قانون أوم والمقاومة",
            rawProfile = physicsThirdProfile,
            lessons = sampleLessons,
            libraryItems = sampleLibrary,
            mistakes = listOf(
                MistakeEntry(
                    id = "m_phys",
                    subject = "الفيزياء",
                    questionText = "ماذا يحدث عند زيادة المقاومة في قانون أوم؟",
                    explanation = "يقل التيار الكهربي.",
                ),
                MistakeEntry(
                    id = "m_hist",
                    subject = "التاريخ",
                    questionText = "سؤال قانون أوم تاريخي خاطئ",
                    explanation = "غير مسموح لعلمي علوم.",
                ),
            ),
            weakSubjects = listOf("الفيزياء"),
        )
        assertTrue(bundle.citations.isNotEmpty())
        assertTrue(bundle.citations.none { it.subject == "التاريخ" })
        assertTrue(bundle.citations.none { it.targetId == "l_hidden" })
        val promptCtx = bundle.toPromptContext()
        assertTrue(promptCtx.contains("لا تخلط مناهج أخرى"))
        assertTrue(promptCtx.contains("قانون أوم"))
    }

    @Test
    fun mediaUrlHelper_andWatchStore_handleTikTokYouTubeResumeAndCommunities() {
        // YouTube live & normal parsing
        assertEquals("dQw4w9WgXcQ", MediaUrlHelper.extractYouTubeVideoId("https://www.youtube.com/live/dQw4w9WgXcQ?feature=share"))
        assertEquals(ReelSourceType.YOUTUBE, MediaUrlHelper.detectReelSource("https://www.youtube.com/shorts/dQw4w9WgXcQ"))
        assertEquals("يوتيوب (مدمج)", MediaUrlHelper.sourceLabelAr("https://youtu.be/dQw4w9WgXcQ"))

        // TikTok standard, item_id & short redirect detection
        assertEquals("7312345678901234567", MediaUrlHelper.extractTikTokVideoId("https://www.tiktok.com/@teacher/video/7312345678901234567"))
        assertEquals("7312345678901234567", MediaUrlHelper.extractTikTokVideoId("https://www.tiktok.com/share?item_id=7312345678901234567"))
        assertTrue(MediaUrlHelper.isTikTokShortUrl("https://vm.tiktok.com/ZM6abc123/"))
        assertTrue(MediaUrlHelper.isTikTokShortUrl("https://vt.tiktok.com/ZS8xyz999/"))
        assertEquals(ReelSourceType.TIKTOK, MediaUrlHelper.detectReelSource("https://vm.tiktok.com/ZM6abc123/"))
        assertEquals("تيك توك (مدمج)", MediaUrlHelper.sourceLabelAr("https://vt.tiktok.com/ZS8xyz999/"))

        // Direct MP4 & insecure HTTP rejection
        assertEquals(ReelSourceType.DIRECT_VIDEO, MediaUrlHelper.detectReelSource("https://cdn.example.com/lesson.mp4"))
        assertEquals(ReelSourceType.UNSUPPORTED, MediaUrlHelper.detectReelSource("http://insecure.example.com/lesson.mp4"))

        // Upgraded YouTube IFrame HTML with resume start & JS API controls
        val ytHtml = MediaUrlHelper.buildYouTubeIframeHtml(
            rawUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            lowData = false,
            startSeconds = 125L,
        )
        assertNotNull(ytHtml)
        assertTrue(ytHtml!!.contains("start=125"))
        assertTrue(ytHtml.contains("vq=hd720"))
        assertTrue(ytHtml.contains("qimmaSetRate"))
        assertTrue(ytHtml.contains("qimmaSetQuality"))
        assertTrue(ytHtml.contains("qimmaGetState"))

        // TikTok embed v2 HTML with resolved video ID from short link
        val ttHtml = MediaUrlHelper.buildTikTokIframeHtml(
            rawUrl = "https://vm.tiktok.com/ZM6abc123/",
            resolvedVideoId = "7312345678901234567",
        )
        assertNotNull(ttHtml)
        assertTrue(ttHtml!!.contains("https://www.tiktok.com/embed/v2/7312345678901234567"))

        // Persistent resume seconds & community join state
        val ctx = appContext()
        WatchAndDownloadStore.saveLessonResumeSeconds(ctx, "lesson_phy_1", 240L, "u_test")
        assertEquals(240L, WatchAndDownloadStore.getLessonResumeSeconds(ctx, "lesson_phy_1", "u_test"))
        assertEquals("lesson_phy_1", WatchAndDownloadStore.getLastWatchedLessonId(ctx, "u_test"))

        assertFalse(WatchAndDownloadStore.isCommunityJoined(ctx, "grp_phys_3", "u_test"))
        WatchAndDownloadStore.markCommunityJoined(ctx, "grp_phys_3", "u_test")
        assertTrue(WatchAndDownloadStore.isCommunityJoined(ctx, "grp_phys_3", "u_test"))
    }

    @Test
    fun academicBadge_linkGuard_andExplicitYouTubeQuality_workAccurately() {
        // Baccalaureate Grade 2 MUST reflect real system, track & elective — never "علمي علوم"
        val bacG2Eng = AcademicProfile(
            system = EducationSystem.BACCALAUREATE,
            grade = Grade.SECOND,
            bacTrack = BaccalaureateTrack.ENGINEERING_CS,
            bacElective = "البرمجة والذكاء الاصطناعي",
        )
        val badge = EducationalIdentityEngine.formatAcademicBadgeAr(bacG2Eng)
        assertTrue(badge.contains("ثانية بكالوريا"))
        assertTrue(badge.contains(BaccalaureateTrack.ENGINEERING_CS.labelAr))
        assertTrue(badge.contains("البرمجة والذكاء الاصطناعي"))
        assertFalse(badge.contains("علمي علوم"))

        val bacG1 = AcademicProfile(system = EducationSystem.BACCALAUREATE, grade = Grade.FIRST)
        assertEquals("أولى بكالوريا (السنة التأسيسية)", EducationalIdentityEngine.formatAcademicBadgeAr(bacG1))

        val thanaweyaG1 = AcademicProfile(system = EducationSystem.THANAWEya, grade = Grade.FIRST)
        assertEquals("أولى ثانوي (عام)", EducationalIdentityEngine.formatAcademicBadgeAr(thanaweyaG1))

        // Anti-link guard blocks links & shorteners while allowing normal Arabic math/page refs
        assertTrue(com.example.data.CommunityLinkGuard.containsExternalLink("شوف ده https://t.me/spamgroup"))
        assertTrue(com.example.data.CommunityLinkGuard.containsExternalLink("http://example.com"))
        assertTrue(com.example.data.CommunityLinkGuard.containsExternalLink("انضم على t.me/abc123"))
        assertTrue(com.example.data.CommunityLinkGuard.containsExternalLink("راسلني wa.me/201000000000"))
        assertTrue(com.example.data.CommunityLinkGuard.containsExternalLink("www.google.com"))
        assertTrue(com.example.data.CommunityLinkGuard.containsExternalLink("افتح موقع spam-site.xyz"))
        assertFalse(com.example.data.CommunityLinkGuard.containsExternalLink("حد حل سؤال ص.25 رقم 3؟"))
        assertFalse(com.example.data.CommunityLinkGuard.containsExternalLink("الناتج يساوي 1.5 + 2.3 = 3.8"))

        // Explicit YouTube quality vq parameter generation
        val url1080 = MediaUrlHelper.extractYouTubeEmbedUrl(
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            qualityVq = VideoQualityPref.FULL_HD_1080P.youtubeVq,
            startSeconds = 90L,
        )
        assertNotNull(url1080)
        assertTrue(url1080!!.contains("vq=hd1080"))
        assertTrue(url1080.contains("start=90"))

        val urlAuto = MediaUrlHelper.extractYouTubeEmbedUrl(
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            qualityVq = VideoQualityPref.AUTO.youtubeVq,
        )
        assertNotNull(urlAuto)
        assertFalse(urlAuto!!.contains("vq="))
    }

    @Test
    fun shortsInterleaving_andModerationReports_workAccurately() {
        val shorts = listOf(
            StudyShort(id = "yt1", title = "YT 1", youtubeUrl = "https://www.youtube.com/shorts/dQw4w9WgXcQ"),
            StudyShort(id = "yt2", title = "YT 2", youtubeUrl = "https://youtu.be/abc12345678"),
            StudyShort(id = "tt1", title = "TT 1", youtubeUrl = "https://www.tiktok.com/@teacher/video/1234567890123456789"),
            StudyShort(id = "tt2", title = "TT 2", youtubeUrl = "https://vm.tiktok.com/ZMabcdefg/"),
        )
        val mixed = com.example.data.CreatorShortsStore.interleaveBySource(shorts)
        assertEquals(listOf("yt1", "tt1", "yt2", "tt2"), mixed.map { it.id })

        val ctx = appContext()
        val badReport = com.example.data.CreatorShortsStore.submitReport(ctx, "yt1", "YT 1", "ali", "لا")
        assertTrue(badReport.isFailure)

        val goodReport = com.example.data.CreatorShortsStore.submitReport(
            ctx,
            "tt1",
            "TT 1",
            "ali",
            "الرابط لا يعمل",
        )
        assertTrue(goodReport.isSuccess)
        val repId = goodReport.getOrThrow().id
        assertTrue(com.example.data.CreatorShortsStore.pendingReportsCount(ctx) >= 1)

        assertTrue(com.example.data.CreatorShortsStore.resolveReport(ctx, repId, hideShortToo = true))
        assertTrue("tt1" in com.example.data.CreatorShortsStore.getHiddenShortIds(ctx))

        com.example.data.CreatorShortsStore.setShortHidden(ctx, "tt1", false)
        assertFalse("tt1" in com.example.data.CreatorShortsStore.getHiddenShortIds(ctx))
    }
}
