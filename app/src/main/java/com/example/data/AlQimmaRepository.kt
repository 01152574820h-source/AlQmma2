package com.example.data

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom
import java.util.Date
import java.util.concurrent.TimeUnit

class AlQimmaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val random = SecureRandom()

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول بحساب جوجل أولاً.")

    private fun isOwnerEmail(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email.equals(OWNER_EMAIL, ignoreCase = true) && user.isEmailVerified
    }

    private fun <T> Flow<T>.logAndRethrow(op: OperationType, path: String, uid: String): Flow<T> =
        catch { error ->
            val firestoreErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreErr == null && error is CancellationException) throw error
            val ex = firestoreErr ?: (error as? Exception)
            if (ex != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(ex, op, path)
            }
            throw error
        }

    // --- USER PROFILE & BOOTSTRAP ---
    suspend fun ensureUserProfile(uid: String, defaultName: String): Result<Unit> {
        val docRef = db.collection("users").document(uid)
        return try {
            val snap = docRef.get().await()
            val ownerBootstrap = isOwnerEmail()
            val cleanName = defaultName.trim().take(60).ifBlank { "طالب القمة" }
            if (!snap.exists()) {
                val role = if (ownerBootstrap) UserRole.ADMIN.name else UserRole.STUDENT.name
                val plan = if (ownerBootstrap) PlanTier.YEARLY.name else PlanTier.FREE.name
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "grade" to Grade.THIRD.name,
                    "track" to Track.SCIENCE.name,
                    "school" to "",
                    "role" to role,
                    "planTier" to plan,
                    "accountStatus" to "ACTIVE",
                    "xp" to 0L,
                    "streakDays" to 1L,
                    "lessonsCompleted" to 0L,
                    "examsTaken" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()

                val lbPayload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "grade" to Grade.THIRD.name,
                    "track" to Track.SCIENCE.name,
                    "xp" to 0L,
                    "streakDays" to 1L,
                    "visibility" to "PUBLIC",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                db.collection("leaderboard").document(uid).set(lbPayload).await()
            } else if (ownerBootstrap) {
                val existingRole = snap.getString("role")
                val existingPlan = snap.getString("planTier")
                if (existingRole != UserRole.ADMIN.name || existingPlan != PlanTier.YEARLY.name) {
                    docRef.update(
                        mapOf(
                            "role" to UserRole.ADMIN.name,
                            "planTier" to PlanTier.YEARLY.name,
                            "accountStatus" to "ACTIVE",
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }
            }
            if (ownerBootstrap) {
                runCatching {
                    val adminDoc = db.collection("admins").document(uid)
                    if (!adminDoc.get().await().exists()) {
                        adminDoc.set(
                            mapOf(
                                "userId" to uid,
                                "displayName" to cleanName,
                                "createdAt" to FieldValue.serverTimestamp(),
                            )
                        ).await()
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeProfile(uid: String): Flow<UserProfile?> = flow {
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(OperationType.GET, path, uid)
        )
    }

    suspend fun updateOwnProfile(
        displayName: String,
        grade: Grade,
        track: Track,
        school: String,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val path = "users/$uid"
        return try {
            val cleanName = displayName.trim().take(80).ifBlank { "طالب القمة" }
            val cleanSchool = school.trim().take(120)
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "displayName" to cleanName,
                    "grade" to grade.name,
                    "track" to track.name,
                    "school" to cleanSchool,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.set(
                db.collection("leaderboard").document(uid),
                mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "grade" to grade.name,
                    "track" to track.name,
                    "visibility" to "PUBLIC",
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
                com.google.firebase.firestore.SetOptions.merge()
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markLessonCompleted(lesson: Lesson): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val path = "users/$uid"
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "lessonsCompleted" to FieldValue.increment(1L),
                    "xp" to FieldValue.increment(25L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                db.collection("leaderboard").document(uid),
                mapOf(
                    "xp" to FieldValue.increment(25L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- STUDENT STREAMS ---
    fun observePublishedLessons(uid: String): Flow<List<Lesson>> = flow {
        emitAll(
            db.collection("lessons")
                .whereEqualTo("visibility", "PUBLISHED")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Lesson::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.orderIndex }
                }
                .logAndRethrow(OperationType.LIST, "lessons", uid)
        )
    }

    fun observePublishedExams(uid: String): Flow<List<Exam>> = flow {
        emitAll(
            db.collection("exams")
                .whereEqualTo("visibility", "PUBLISHED")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Exam::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(OperationType.LIST, "exams", uid)
        )
    }

    fun observeAttempts(uid: String): Flow<List<ExamAttempt>> = flow {
        val path = "users/$uid/attempts"
        emitAll(
            db.collection("users").document(uid).collection("attempts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(ExamAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    suspend fun submitExamAttempt(
        exam: Exam,
        score: Int,
        totalQuestions: Int,
    ): Result<ExamAttempt> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val safeTotal = totalQuestions.coerceAtLeast(1)
        val percent = ((score * 100) / safeTotal).coerceIn(0, 100)
        val passed = percent >= exam.passPercent.toInt()
        val xpGain = if (passed) 60L + (percent / 2L) else 15L
        val attemptRef = db.collection("users").document(uid).collection("attempts").document()
        return try {
            val batch = db.batch()
            batch.set(
                attemptRef,
                mapOf(
                    "examId" to exam.id.ifBlank { "custom" },
                    "examTitle" to exam.title.take(140),
                    "subject" to exam.subject.take(80),
                    "score" to score.toLong(),
                    "totalQuestions" to safeTotal.toLong(),
                    "percent" to percent.toLong(),
                    "passed" to passed,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "examsTaken" to FieldValue.increment(1L),
                    "xp" to FieldValue.increment(xpGain),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                db.collection("leaderboard").document(uid),
                mapOf(
                    "xp" to FieldValue.increment(xpGain),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(
                ExamAttempt(
                    id = attemptRef.id,
                    examId = exam.id,
                    examTitle = exam.title,
                    subject = exam.subject,
                    score = score.toLong(),
                    totalQuestions = safeTotal.toLong(),
                    percent = percent.toLong(),
                    passed = passed,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, attemptRef.path)
            Result.failure(e)
        }
    }

    fun observeStudyTasks(uid: String): Flow<List<StudyTask>> = flow {
        val path = "users/$uid/study_tasks"
        emitAll(
            db.collection("users").document(uid).collection("study_tasks")
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudyTask::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.completed }
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    suspend fun addStudyTask(
        title: String,
        subject: String,
        dueLabel: String,
        priority: TaskPriority,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val ref = db.collection("users").document(uid).collection("study_tasks").document()
        return try {
            val cleanTitle = title.trim().take(140)
            require(cleanTitle.isNotEmpty()) { "أدخل عنوان المهمة أولاً" }
            ref.set(
                mapOf(
                    "title" to cleanTitle,
                    "subject" to subject.trim().take(80).ifBlank { "عام" },
                    "dueLabel" to dueLabel.trim().take(60).ifBlank { "اليوم" },
                    "priority" to priority.name,
                    "completed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun toggleStudyTask(taskId: String, completed: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val ref = db.collection("users").document(uid).collection("study_tasks").document(taskId)
        return try {
            ref.update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyTask(taskId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val ref = db.collection("users").document(uid).collection("study_tasks").document(taskId)
        return try {
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, ref.path)
            Result.failure(e)
        }
    }

    fun observeLeaderboard(uid: String): Flow<List<LeaderboardEntry>> = flow {
        emitAll(
            db.collection("leaderboard")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.xp }
                }
                .logAndRethrow(OperationType.LIST, "leaderboard", uid)
        )
    }

    fun observePublicAnnouncements(uid: String): Flow<List<Announcement>> = flow {
        emitAll(
            db.collection("announcements")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(OperationType.LIST, "announcements", uid)
        )
    }

    // --- COMMUNITIES (Groups & Channels) ---
    fun observePublicCommunities(uid: String): Flow<List<Community>> = flow {
        emitAll(
            db.collection("communities")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Community::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.memberCount }
                }
                .logAndRethrow(OperationType.LIST, "communities", uid)
        )
    }

    suspend fun joinCommunity(communityId: String): Result<Unit> {
        val ref = db.collection("communities").document(communityId)
        return try {
            requireUserId()
            ref.update(
                mapOf(
                    "memberCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }

    fun observeCommunityMessages(uid: String, communityId: String): Flow<List<CommunityMessage>> = flow {
        val path = "communities/$communityId/messages"
        emitAll(
            db.collection("communities").document(communityId).collection("messages")
                .whereEqualTo("communityVisibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CommunityMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    suspend fun sendCommunityMessage(
        community: Community,
        authorName: String,
        authorRole: UserRole,
        body: String,
        attachmentLabel: String = "",
        replyToMessageId: String = "",
        replyToAuthorName: String = "",
        replyToBody: String = "",
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val ref = db.collection("communities").document(community.id).collection("messages").document()
        return try {
            val cleanBody = body.trim().take(2000)
            require(cleanBody.isNotEmpty()) { "اكتب نص الرسالة أولاً" }
            if (authorRole != UserRole.ADMIN && !community.allowLinks && CommunityLinkGuard.containsExternalLink(cleanBody)) {
                return Result.failure(IllegalArgumentException("إرسال الروابط موقوف في هذه المجموعة إلا بإذن المالك."))
            }
            val payload = mapOf<String, Any?>(
                "communityId" to community.id,
                "communityType" to community.communityType,
                "communityVisibility" to community.visibility,
                "authorUid" to uid,
                "authorName" to authorName.trim().take(80).ifBlank { "عضو القمة" },
                "authorRole" to authorRole.name,
                "body" to cleanBody,
                "attachmentLabel" to attachmentLabel.trim().take(140).ifBlank { null },
                "replyToMessageId" to replyToMessageId.trim().take(128).ifBlank { null },
                "replyToAuthorName" to replyToAuthorName.trim().take(80).ifBlank { null },
                "replyToBody" to replyToBody.trim().take(200).ifBlank { null },
                "createdAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCommunityMessage(communityId: String, messageId: String): Result<Unit> {
        val ref = db.collection("communities").document(communityId).collection("messages").document(messageId)
        return try {
            requireUserId()
            ref.delete().await()
            writeAuditLog("COMMUNITY_MSG_DELETED", "communities", communityId, "حذف رسالة $messageId")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun updateCommunityAllowLinks(communityId: String, allowLinks: Boolean): Result<Unit> {
        val ref = db.collection("communities").document(communityId)
        return try {
            requireUserId()
            ref.update(
                mapOf(
                    "allowLinks" to allowLinks,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAuditLog(
                action = if (allowLinks) "COMMUNITY_LINKS_ALLOWED" else "COMMUNITY_LINKS_BLOCKED",
                entityType = "communities",
                entityId = communityId,
                summary = if (allowLinks) "السماح بالروابط داخل المجموعة" else "منع الروابط للطلاب داخل المجموعة",
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun updateCommunityPinnedNotice(communityId: String, pinnedNotice: String): Result<Unit> {
        val ref = db.collection("communities").document(communityId)
        return try {
            requireUserId()
            val cleanNotice = pinnedNotice.trim().take(500)
            ref.update(
                mapOf(
                    "pinnedNotice" to cleanNotice,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAuditLog("COMMUNITY_PIN_UPDATED", "communities", communityId, "تحديث الرسالة المثبتة: ${cleanNotice.take(80)}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }

    // --- STUDENT SUBSCRIPTION CODE REDEMPTION (ATOMIC BATCH) ---
    suspend fun redeemSubscriptionCode(
        rawCode: String,
        studentName: String,
    ): Result<SubscriptionCode> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val code = rawCode.trim().uppercase().replace(" ", "")
        if (code.length < 4 || !Regex("^[A-Z0-9_\\-]+$").matches(code)) {
            return Result.failure(IllegalArgumentException("صيغة الكود غير صحيحة."))
        }
        val codeRef = db.collection("subscription_codes").document(code)
        val userRef = db.collection("users").document(uid)
        return try {
            val snap = codeRef.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalArgumentException("هذا الكود غير موجود. تأكد من كتابته بشكل صحيح."))
            }
            val codeObj = snap.toObject(SubscriptionCode::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("تعذر قراءة بيانات الكود."))

            when (codeObj.statusEnum) {
                CodeStatus.USED -> return Result.failure(IllegalStateException("تم استخدام هذا الكود مسبقاً."))
                CodeStatus.REVOKED -> return Result.failure(IllegalStateException("تم إلغاء هذا الكود من قبل الإدارة."))
                CodeStatus.ACTIVE -> Unit
            }

            val expiryMillis = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(codeObj.durationDays.coerceAtLeast(1L))
            val expiryTs = Timestamp(Date(expiryMillis))

            val batch = db.batch()
            batch.update(
                codeRef,
                mapOf(
                    "status" to CodeStatus.USED.name,
                    "usedByUid" to uid,
                    "usedByName" to studentName.trim().take(80).ifBlank { "طالب" },
                    "usedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                userRef,
                mapOf(
                    "planTier" to codeObj.planTier,
                    "lastRedeemedCode" to code,
                    "subscriptionExpiresAt" to expiryTs,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(codeObj)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, codeRef.path)
            Result.failure(e)
        }
    }

    // --- OWNER / ADMIN STREAMS ---
    fun observeAllCodes(uid: String): Flow<List<SubscriptionCode>> = flow {
        emitAll(
            db.collection("subscription_codes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SubscriptionCode::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(OperationType.LIST, "subscription_codes", uid)
        )
    }

    fun observeAllUsers(uid: String): Flow<List<UserProfile>> = flow {
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.xp }
                }
                .logAndRethrow(OperationType.LIST, "users", uid)
        )
    }

    // --- OWNER / ADMIN MUTATIONS ---
    private fun generateSingleCode(prefix: String): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val cleanPrefix = prefix.trim().uppercase().replace(Regex("[^A-Z0-9]"), "").take(6).ifBlank { "QM" }
        val part1 = (0 until 4).map { alphabet[random.nextInt(alphabet.length)] }.joinToString("")
        val part2 = (0 until 4).map { alphabet[random.nextInt(alphabet.length)] }.joinToString("")
        return "$cleanPrefix-$part1-$part2"
    }

    suspend fun generateSubscriptionCodes(
        prefix: String,
        count: Int,
        planTier: PlanTier,
        durationDays: Int,
        gradeScope: GradeScope,
        subjectScope: String,
        batchName: String,
        note: String,
    ): Result<List<String>> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val safeCount = count.coerceIn(1, 50)
        val safeDays = durationDays.coerceIn(1, 3650)
        val generated = mutableListOf<String>()
        return try {
            val batch = db.batch()
            val cleanBatch = batchName.trim().take(80).ifBlank { "دفعة جديدة" }
            val cleanSubject = subjectScope.trim().take(80).ifBlank { "ALL" }
            val cleanNote = note.trim().take(200)
            val uniqueCodes = mutableSetOf<String>()
            while (uniqueCodes.size < safeCount) {
                uniqueCodes.add(generateSingleCode(prefix))
            }
            uniqueCodes.forEach { code ->
                generated.add(code)
                val ref = db.collection("subscription_codes").document(code)
                val payload = mapOf<String, Any?>(
                    "code" to code,
                    "planTier" to planTier.name,
                    "durationDays" to safeDays.toLong(),
                    "subjectScope" to cleanSubject,
                    "gradeScope" to gradeScope.name,
                    "status" to CodeStatus.ACTIVE.name,
                    "batchName" to cleanBatch,
                    "note" to cleanNote.ifBlank { null },
                    "createdByUid" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                batch.set(ref, payload)
            }
            batch.commit().await()
            Result.success(generated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "subscription_codes")
            Result.failure(e)
        }
    }

    suspend fun updateCodeStatus(code: String, status: CodeStatus): Result<Unit> {
        val ref = db.collection("subscription_codes").document(code)
        return try {
            requireUserId()
            ref.update(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCode(code: String): Result<Unit> {
        val ref = db.collection("subscription_codes").document(code)
        return try {
            requireUserId()
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun createLesson(
        title: String,
        subject: String,
        unitName: String,
        teacherName: String,
        grade: Grade,
        track: Track,
        durationMinutes: Int,
        videoUrl: String,
        summary: String,
        accessLevel: AccessLevel,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val ref = db.collection("lessons").document()
        return try {
            val payload = mapOf<String, Any?>(
                "title" to title.trim().take(140),
                "subject" to subject.trim().take(80),
                "unitName" to unitName.trim().take(100).ifBlank { "الوحدة الأولى" },
                "teacherName" to teacherName.trim().take(80).ifBlank { "فريق القمة" },
                "grade" to grade.name,
                "track" to track.name,
                "durationMinutes" to durationMinutes.coerceIn(1, 600).toLong(),
                "videoUrl" to videoUrl.trim().take(500).ifBlank { null },
                "summary" to summary.trim().take(2000).ifBlank { null },
                "accessLevel" to accessLevel.name,
                "visibility" to "PUBLISHED",
                "orderIndex" to (System.currentTimeMillis() % 1000L),
                "createdByUid" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteLesson(lessonId: String): Result<Unit> {
        val ref = db.collection("lessons").document(lessonId)
        return try {
            requireUserId()
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun createExam(
        title: String,
        subject: String,
        grade: Grade,
        track: Track,
        durationMinutes: Int,
        accessLevel: AccessLevel,
        questions: List<ExamQuestion>,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val ref = db.collection("exams").document()
        return try {
            require(questions.isNotEmpty()) { "أضف سؤالاً واحداً على الأقل" }
            val qMaps = questions.take(30).map { q ->
                mapOf(
                    "text" to q.text.trim(),
                    "options" to q.options.map { it.trim() },
                    "correctIndex" to q.correctIndex,
                    "explanation" to q.explanation.trim(),
                )
            }
            ref.set(
                mapOf(
                    "title" to title.trim().take(140),
                    "subject" to subject.trim().take(80),
                    "grade" to grade.name,
                    "track" to track.name,
                    "durationMinutes" to durationMinutes.coerceIn(1, 360).toLong(),
                    "passPercent" to 60L,
                    "accessLevel" to accessLevel.name,
                    "visibility" to "PUBLISHED",
                    "questionCount" to qMaps.size.toLong(),
                    "questions" to qMaps,
                    "createdByUid" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteExam(examId: String): Result<Unit> {
        val ref = db.collection("exams").document(examId)
        return try {
            requireUserId()
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun createCommunity(
        name: String,
        description: String,
        type: CommunityType,
        grade: GradeScope,
        subject: String,
        pinnedNotice: String,
        accessLevel: AccessLevel,
        allowLinks: Boolean = false,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val ref = db.collection("communities").document()
        return try {
            val payload = mapOf<String, Any?>(
                "name" to name.trim().take(100),
                "description" to description.trim().take(500),
                "communityType" to type.name,
                "grade" to grade.name,
                "subject" to subject.trim().take(80).ifBlank { "عام" },
                "pinnedNotice" to pinnedNotice.trim().take(500).ifBlank { null },
                "accessLevel" to accessLevel.name,
                "visibility" to "PUBLIC",
                "memberCount" to 1L,
                "allowLinks" to allowLinks,
                "createdByUid" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCommunity(communityId: String): Result<Unit> {
        val ref = db.collection("communities").document(communityId)
        return try {
            requireUserId()
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun createAnnouncement(
        title: String,
        body: String,
        category: AnnouncementCategory,
        grade: GradeScope,
        linkUrl: String,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val ref = db.collection("announcements").document()
        return try {
            val payload = mapOf<String, Any?>(
                "title" to title.trim().take(140),
                "body" to body.trim().take(1500),
                "category" to category.name,
                "grade" to grade.name,
                "linkUrl" to linkUrl.trim().take(500).ifBlank { null },
                "status" to "ACTIVE",
                "visibility" to "PUBLIC",
                "createdByUid" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncement(id: String): Result<Unit> {
        val ref = db.collection("announcements").document(id)
        return try {
            requireUserId()
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateUserAccess(
        targetUid: String,
        planTier: PlanTier,
        role: UserRole,
        accountStatus: String,
    ): Result<Unit> {
        val ref = db.collection("users").document(targetUid)
        return try {
            val actorUid = requireUserId()
            val batch = db.batch()
            val updates = mutableMapOf<String, Any>(
                "planTier" to planTier.name,
                "role" to role.name,
                "accountStatus" to accountStatus,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (planTier != PlanTier.FREE) {
                updates["subscriptionExpiresAt"] = Timestamp(
                    Date(System.currentTimeMillis() + TimeUnit.DAYS.toMillis(planTier.defaultDays.toLong().coerceAtLeast(30L)))
                )
            }
            batch.update(ref, updates)
            val adminRef = db.collection("admins").document(targetUid)
            if (role == UserRole.ADMIN) {
                batch.set(
                    adminRef,
                    mapOf(
                        "userId" to targetUid,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
            } else if (targetUid != actorUid) {
                batch.delete(adminRef)
            }
            batch.commit().await()
            writeAuditLog(
                action = "USER_ACCESS_UPDATED",
                entityType = "users",
                entityId = targetUid,
                summary = "تحديث صلاحيات المستخدم إلى role=${role.name}, plan=${planTier.name}, status=$accountStatus",
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun seedInitialCurriculum(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        return try {
            val batch = db.batch()
            CurriculumSeed.sampleLessons(uid).forEach { (id, fields) ->
                val map = fields.toMutableMap().filterValues { it != null }.toMutableMap()
                map["createdAt"] = FieldValue.serverTimestamp()
                map["updatedAt"] = FieldValue.serverTimestamp()
                batch.set(db.collection("lessons").document(id), map)
            }
            CurriculumSeed.sampleExams(uid).forEach { (id, fields) ->
                val map = fields.toMutableMap().filterValues { it != null }.toMutableMap()
                map["createdAt"] = FieldValue.serverTimestamp()
                map["updatedAt"] = FieldValue.serverTimestamp()
                batch.set(db.collection("exams").document(id), map)
            }
            CurriculumSeed.sampleCommunities(uid).forEach { (id, fields) ->
                val map = fields.toMutableMap().filterValues { it != null }.toMutableMap()
                map["createdAt"] = FieldValue.serverTimestamp()
                map["updatedAt"] = FieldValue.serverTimestamp()
                batch.set(db.collection("communities").document(id), map)
            }
            CurriculumSeed.sampleAnnouncements(uid).forEach { (id, fields) ->
                val map = fields.toMutableMap().filterValues { it != null }.toMutableMap()
                map["createdAt"] = FieldValue.serverTimestamp()
                map["updatedAt"] = FieldValue.serverTimestamp()
                batch.set(db.collection("announcements").document(id), map)
            }
            CurriculumSeed.sampleLibraryItems(uid).forEach { (id, fields) ->
                val map = fields.toMutableMap().filterValues { it != null }.toMutableMap()
                map["createdAt"] = FieldValue.serverTimestamp()
                map["updatedAt"] = FieldValue.serverTimestamp()
                batch.set(db.collection("library_items").document(id), map)
            }
            CurriculumSeed.sampleShorts(uid).forEach { (id, fields) ->
                val map = fields.toMutableMap().filterValues { it != null }.toMutableMap()
                map["createdAt"] = FieldValue.serverTimestamp()
                map["updatedAt"] = FieldValue.serverTimestamp()
                batch.set(db.collection("shorts").document(id), map)
            }
            CurriculumSeed.sampleCompetitions(uid).forEach { (id, fields) ->
                val map = fields.toMutableMap().filterValues { it != null }.toMutableMap()
                map["createdAt"] = FieldValue.serverTimestamp()
                map["updatedAt"] = FieldValue.serverTimestamp()
                batch.set(db.collection("competitions").document(id), map)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seed")
            Result.failure(e)
        }
    }

    // --- EXAM UPDATE (MULTI-QUESTION EDITOR) ---
    suspend fun updateExam(
        examId: String,
        title: String,
        subject: String,
        grade: Grade,
        track: Track,
        durationMinutes: Int,
        accessLevel: AccessLevel,
        questions: List<ExamQuestion>,
    ): Result<Unit> {
        val ref = db.collection("exams").document(examId)
        return try {
            requireUserId()
            require(questions.isNotEmpty()) { "أضف سؤالاً واحداً على الأقل" }
            val qMaps = questions.take(30).map { q ->
                mapOf(
                    "text" to q.text.trim(),
                    "options" to q.options.map { it.trim() },
                    "correctIndex" to q.correctIndex,
                    "explanation" to q.explanation.trim(),
                )
            }
            ref.update(
                mapOf(
                    "title" to title.trim().take(140),
                    "subject" to subject.trim().take(80),
                    "grade" to grade.name,
                    "track" to track.name,
                    "durationMinutes" to durationMinutes.coerceIn(1, 360).toLong(),
                    "accessLevel" to accessLevel.name,
                    "questionCount" to qMaps.size.toLong(),
                    "questions" to qMaps,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }

    // --- PDF NOTES LIBRARY ---
    fun observeLibraryItems(uid: String): Flow<List<LibraryItem>> = flow {
        emitAll(
            db.collection("library_items")
                .whereEqualTo("visibility", "PUBLISHED")
                .snapshots()
                .map { snap ->
                    snap.toObjects(LibraryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(OperationType.LIST, "library_items", uid)
        )
    }

    suspend fun createLibraryItem(
        title: String,
        subject: String,
        grade: GradeScope,
        teacherName: String,
        description: String,
        pagesCount: Int,
        pdfUrl: String,
        accessLevel: AccessLevel,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val ref = db.collection("library_items").document()
        return try {
            val payload = mapOf<String, Any?>(
                "title" to title.trim().take(140),
                "subject" to subject.trim().take(80),
                "grade" to grade.name,
                "teacherName" to teacherName.trim().take(80).ifBlank { "فريق القمة" },
                "description" to description.trim().take(2000).ifBlank { "ملخص منظم للمراجعة" },
                "pagesCount" to pagesCount.coerceIn(1, 2000).toLong(),
                "pdfUrl" to pdfUrl.trim().take(500).ifBlank { null },
                "accessLevel" to accessLevel.name,
                "visibility" to "PUBLISHED",
                "createdByUid" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteLibraryItem(id: String): Result<Unit> {
        val ref = db.collection("library_items").document(id)
        return try {
            requireUserId()
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, ref.path)
            Result.failure(e)
        }
    }

    // --- AUDIT LOGS (APPEND-ONLY ADMIN) ---
    private suspend fun writeAuditLog(
        action: String,
        entityType: String,
        entityId: String,
        summary: String,
    ) {
        val uid = auth.currentUser?.uid ?: return
        runCatching {
            val payload = mapOf<String, Any?>(
                "actorUid" to uid,
                "action" to action.trim().take(100),
                "entityType" to entityType.trim().take(60),
                "entityId" to entityId.trim().take(128).ifBlank { null },
                "summary" to summary.trim().take(500).ifBlank { null },
                "createdAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            db.collection("auditLogs").document().set(payload).await()
        }
    }

    fun observeAuditLogs(uid: String): Flow<List<AuditLogEntry>> = flow {
        emitAll(
            db.collection("auditLogs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AuditLogEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                        .take(40)
                }
                .logAndRethrow(OperationType.LIST, "auditLogs", uid)
        )
    }

    // --- STUDY SHORTS ---
    fun observeShorts(uid: String, includeHidden: Boolean = false): Flow<List<StudyShort>> = flow {
        val query = if (includeHidden) {
            db.collection("shorts")
        } else {
            db.collection("shorts").whereEqualTo("visibility", "PUBLISHED")
        }
        emitAll(
            query
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudyShort::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.likesCount }
                }
                .logAndRethrow(OperationType.LIST, "shorts", uid)
        )
    }

    suspend fun likeShort(shortId: String): Result<Unit> {
        val ref = db.collection("shorts").document(shortId)
        return try {
            requireUserId()
            ref.update(
                mapOf(
                    "likesCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun createShort(
        title: String,
        subject: String,
        grade: GradeScope,
        teacherName: String,
        durationSec: Int,
        keyTakeaway: String,
        youtubeUrl: String,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val ref = db.collection("shorts").document()
        return try {
            val cleanTitle = title.trim().take(140)
            val payload = mapOf<String, Any?>(
                "title" to cleanTitle,
                "subject" to subject.trim().take(80),
                "grade" to grade.name,
                "teacherName" to teacherName.trim().take(80).ifBlank { "فريق القمة" },
                "durationSec" to durationSec.coerceIn(5, 600).toLong(),
                "keyTakeaway" to keyTakeaway.trim().take(1500),
                "youtubeUrl" to youtubeUrl.trim().take(500).ifBlank { null },
                "likesCount" to 0L,
                "visibility" to "PUBLISHED",
                "createdByUid" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            ref.set(payload).await()
            writeAuditLog("SHORT_CREATED", "shorts", ref.id, "نشر مقطع: $cleanTitle")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun updateShortVisibility(shortId: String, visibility: String): Result<Unit> {
        val cleanVis = visibility.uppercase()
        if (cleanVis !in listOf("PUBLISHED", "DRAFT", "HIDDEN")) {
            return Result.failure(IllegalArgumentException("حالة الظهور غير صالحة"))
        }
        val ref = db.collection("shorts").document(shortId)
        return try {
            requireUserId()
            ref.update(
                mapOf(
                    "visibility" to cleanVis,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            writeAuditLog("SHORT_VISIBILITY_$cleanVis", "shorts", shortId, "تغيير ظهور المقطع إلى $cleanVis")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteShort(id: String): Result<Unit> {
        val ref = db.collection("shorts").document(id)
        return try {
            requireUserId()
            ref.delete().await()
            writeAuditLog("SHORT_DELETED", "shorts", id, "حذف مقطع قصير")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, ref.path)
            Result.failure(e)
        }
    }

    // --- SHORTS MODERATION REPORTS ---
    fun observeShortReports(uid: String): Flow<List<ShortReportDoc>> = flow {
        emitAll(
            db.collection("short_reports")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ShortReportDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .logAndRethrow(OperationType.LIST, "short_reports", uid)
        )
    }

    suspend fun submitShortReport(
        shortId: String,
        shortTitle: String,
        reporterName: String,
        reason: String,
    ): Result<Unit> {
        val cleanReason = reason.trim()
        if (cleanReason.length < 4) {
            return Result.failure(IllegalArgumentException("اكتب سبب البلاغ بوضوح (4 أحرف على الأقل)"))
        }
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("يجب تسجيل الدخول أولاً"))
        val ref = db.collection("short_reports").document()
        return try {
            val payload = mapOf<String, Any?>(
                "shortId" to shortId.trim().take(128).ifBlank { "unknown" },
                "shortTitle" to shortTitle.trim().take(140).ifBlank { "مقطع ريلز" },
                "reporterUid" to uid,
                "reporterName" to reporterName.trim().take(80).ifBlank { null },
                "reason" to cleanReason.take(500),
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun resolveShortReport(
        reportId: String,
        shortId: String,
        hideShortToo: Boolean,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val reportRef = db.collection("short_reports").document(reportId)
        val newStatus = if (hideShortToo) "RESOLVED" else "DISMISSED"
        val actionLabel = if (hideShortToo) "HIDE_SHORT" else "DISMISS"
        return try {
            reportRef.update(
                mapOf(
                    "status" to newStatus,
                    "resolvedByUid" to uid,
                    "resolutionAction" to actionLabel,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            if (hideShortToo && shortId.isNotBlank()) {
                runCatching {
                    db.collection("shorts").document(shortId).update(
                        mapOf(
                            "visibility" to "HIDDEN",
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }
            }
            writeAuditLog(
                action = if (hideShortToo) "SHORT_REPORT_HIDE" else "SHORT_REPORT_DISMISS",
                entityType = "short_reports",
                entityId = reportId,
                summary = if (hideShortToo) "حل البلاغ وإخفاء المقطع $shortId" else "تجاهل وإغلاق البلاغ",
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, reportRef.path)
            Result.failure(e)
        }
    }

    // --- SUBJECT COMPETITIONS ---
    fun observeCompetitions(uid: String): Flow<List<Competition>> = flow {
        emitAll(
            db.collection("competitions")
                .whereEqualTo("visibility", "PUBLISHED")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Competition::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.participantCount }
                }
                .logAndRethrow(OperationType.LIST, "competitions", uid)
        )
    }

    fun observeCompetitionRankings(uid: String, competitionId: String): Flow<List<CompetitionRanking>> = flow {
        val path = "competitions/$competitionId/rankings"
        emitAll(
            db.collection("competitions").document(competitionId).collection("rankings")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CompetitionRanking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareByDescending<CompetitionRanking> { it.pointsEarned }.thenBy { it.timeTakenSec })
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    suspend fun submitCompetitionResult(
        competition: Competition,
        displayName: String,
        grade: Grade,
        score: Int,
        totalQuestions: Int,
        timeTakenSec: Int,
    ): Result<CompetitionRanking> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val safeTotal = totalQuestions.coerceAtLeast(1)
        val safeTime = timeTakenSec.coerceIn(1, 36000)
        val percent = ((score * 100) / safeTotal).coerceIn(0, 100)
        val maxSec = (competition.durationMinutes * 60L).coerceAtLeast(60L)
        val remainingRatio = ((maxSec - safeTime).coerceAtLeast(0L).toFloat() / maxSec.toFloat())
        val speedBonus = if (percent >= 50) (remainingRatio * 100).toLong() else 0L
        val pointsEarned = (score * 40L) + speedBonus + if (percent == 100) 80L else 0L
        val xpGain = (pointsEarned / 2L).coerceIn(20L, 300L)

        val compRef = db.collection("competitions").document(competition.id)
        val rankRef = compRef.collection("rankings").document(uid)
        val userRef = db.collection("users").document(uid)
        val lbRef = db.collection("leaderboard").document(uid)

        return try {
            val existingRank = rankRef.get().await().exists()
            val batch = db.batch()
            batch.set(
                rankRef,
                mapOf(
                    "competitionId" to competition.id,
                    "userId" to uid,
                    "displayName" to displayName.trim().take(80).ifBlank { "بطل القمة" },
                    "grade" to grade.name,
                    "score" to score.toLong(),
                    "totalQuestions" to safeTotal.toLong(),
                    "percent" to percent.toLong(),
                    "timeTakenSec" to safeTime.toLong(),
                    "pointsEarned" to pointsEarned,
                    "visibility" to "PUBLIC",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            if (!existingRank) {
                batch.update(
                    compRef,
                    mapOf(
                        "participantCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.update(
                userRef,
                mapOf(
                    "xp" to FieldValue.increment(xpGain),
                    "examsTaken" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                lbRef,
                mapOf(
                    "xp" to FieldValue.increment(xpGain),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(
                CompetitionRanking(
                    id = uid,
                    competitionId = competition.id,
                    userId = uid,
                    displayName = displayName,
                    grade = grade.name,
                    score = score.toLong(),
                    totalQuestions = safeTotal.toLong(),
                    percent = percent.toLong(),
                    timeTakenSec = safeTime.toLong(),
                    pointsEarned = pointsEarned,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, rankRef.path)
            Result.failure(e)
        }
    }

    suspend fun createCompetition(
        title: String,
        subject: String,
        grade: GradeScope,
        track: Track,
        durationMinutes: Int,
        prizeBadge: String,
        status: CompetitionStatus,
        questions: List<ExamQuestion>,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val ref = db.collection("competitions").document()
        return try {
            require(questions.isNotEmpty()) { "أضف سؤالاً واحداً على الأقل" }
            val qMaps = questions.take(30).map { q ->
                mapOf(
                    "text" to q.text.trim(),
                    "options" to q.options.map { it.trim() },
                    "correctIndex" to q.correctIndex,
                    "explanation" to q.explanation.trim(),
                )
            }
            ref.set(
                mapOf(
                    "title" to title.trim().take(140),
                    "subject" to subject.trim().take(80),
                    "grade" to grade.name,
                    "track" to track.name,
                    "durationMinutes" to durationMinutes.coerceIn(1, 180).toLong(),
                    "prizeBadge" to prizeBadge.trim().take(80).ifBlank { "وسام التفوق 🏆" },
                    "status" to status.name,
                    "participantCount" to 0L,
                    "questionCount" to qMaps.size.toLong(),
                    "questions" to qMaps,
                    "visibility" to "PUBLISHED",
                    "createdByUid" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCompetition(id: String): Result<Unit> {
        val ref = db.collection("competitions").document(id)
        return try {
            requireUserId()
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, ref.path)
            Result.failure(e)
        }
    }

    // --- ASK TEACHER ---
    fun observeMyTeacherQuestions(uid: String): Flow<List<TeacherQuestion>> = flow {
        emitAll(
            db.collection("teacher_questions")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(TeacherQuestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(OperationType.LIST, "teacher_questions", uid)
        )
    }

    fun observeAllTeacherQuestions(uid: String): Flow<List<TeacherQuestion>> = flow {
        emitAll(
            db.collection("teacher_questions")
                .snapshots()
                .map { snap ->
                    snap.toObjects(TeacherQuestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<TeacherQuestion> { it.status == QuestionStatus.ANSWERED.name }.thenByDescending { it.createdAt?.seconds ?: 0L })
                }
                .logAndRethrow(OperationType.LIST, "teacher_questions", uid)
        )
    }

    suspend fun askTeacher(
        studentName: String,
        subject: String,
        grade: Grade,
        questionText: String,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val ref = db.collection("teacher_questions").document()
        return try {
            val clean = questionText.trim().take(1500)
            require(clean.length >= 3) { "اكتب سؤالك بوضوح أولاً" }
            ref.set(
                mapOf(
                    "userId" to uid,
                    "studentName" to studentName.trim().take(80).ifBlank { "طالب القمة" },
                    "subject" to subject.trim().take(80).ifBlank { "عام" },
                    "grade" to grade.name,
                    "questionText" to clean,
                    "status" to QuestionStatus.PENDING.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun answerTeacherQuestion(
        questionId: String,
        answerText: String,
        teacherName: String,
    ): Result<Unit> {
        val ref = db.collection("teacher_questions").document(questionId)
        return try {
            requireUserId()
            ref.update(
                mapOf(
                    "answerText" to answerText.trim().take(2000),
                    "answeredByName" to teacherName.trim().take(80).ifBlank { "إدارة القمة" },
                    "status" to QuestionStatus.ANSWERED.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteTeacherQuestion(id: String): Result<Unit> {
        val ref = db.collection("teacher_questions").document(id)
        return try {
            requireUserId()
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, ref.path)
            Result.failure(e)
        }
    }

    // --- SUPPORT TICKETS ---
    fun observeMySupportTickets(uid: String): Flow<List<SupportTicket>> = flow {
        emitAll(
            db.collection("support_tickets")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(OperationType.LIST, "support_tickets", uid)
        )
    }

    fun observeAllSupportTickets(uid: String): Flow<List<SupportTicket>> = flow {
        emitAll(
            db.collection("support_tickets")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<SupportTicket> { it.status == TicketStatus.RESOLVED.name }.thenByDescending { it.createdAt?.seconds ?: 0L })
                }
                .logAndRethrow(OperationType.LIST, "support_tickets", uid)
        )
    }

    suspend fun submitSupportTicket(
        studentName: String,
        category: TicketCategory,
        subject: String,
        message: String,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        val ref = db.collection("support_tickets").document()
        return try {
            val cleanSubject = subject.trim().take(120)
            val cleanMsg = message.trim().take(2000)
            require(cleanSubject.length >= 2 && cleanMsg.length >= 4) { "أكمل عنوان ووصف التذكرة" }
            ref.set(
                mapOf(
                    "userId" to uid,
                    "studentName" to studentName.trim().take(80).ifBlank { "طالب القمة" },
                    "category" to category.name,
                    "subject" to cleanSubject,
                    "message" to cleanMsg,
                    "status" to TicketStatus.OPEN.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun replySupportTicket(ticketId: String, reply: String, resolve: Boolean): Result<Unit> {
        val ref = db.collection("support_tickets").document(ticketId)
        return try {
            requireUserId()
            ref.update(
                mapOf(
                    "adminReply" to reply.trim().take(2000),
                    "status" to if (resolve) TicketStatus.RESOLVED.name else TicketStatus.OPEN.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteSupportTicket(id: String): Result<Unit> {
        val ref = db.collection("support_tickets").document(id)
        return try {
            requireUserId()
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun applyAiStudyPlan(tasks: List<StudyPlanSuggestion>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("غير مسجل"))
        return try {
            val batch = db.batch()
            tasks.take(10).forEach { item ->
                val ref = db.collection("users").document(uid).collection("study_tasks").document()
                batch.set(
                    ref,
                    mapOf(
                        "title" to item.title.trim().take(140).ifBlank { "مراجعة مركزة" },
                        "subject" to item.subject.trim().take(80).ifBlank { "عام" },
                        "dueLabel" to item.dueLabel.trim().take(60).ifBlank { "اليوم" },
                        "priority" to item.priority.name,
                        "completed" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/study_tasks")
            Result.failure(e)
        }
    }
}
