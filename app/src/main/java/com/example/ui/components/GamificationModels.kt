package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.ExamAttempt
import com.example.data.StudyTask
import com.example.data.UserProfile
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.QimmaElectric
import com.example.ui.theme.QimmaGold
import com.example.ui.theme.StatusSuccessDark

data class StudentLevelInfo(
    val level: Int,
    val titleAr: String,
    val currentLevelXp: Long,
    val xpForNextLevel: Long,
    val totalXp: Long,
) {
    val progress: Float
        get() = if (xpForNextLevel <= 0L) 0f
        else (currentLevelXp.toFloat() / xpForNextLevel.toFloat()).coerceIn(0f, 1f)

    val xpRemaining: Long
        get() = (xpForNextLevel - currentLevelXp).coerceAtLeast(0L)
}

data class StudentAchievement(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val unlocked: Boolean,
    val progressText: String,
)

private const val XP_PER_LEVEL = 250L

fun computeStudentLevel(xp: Long): StudentLevelInfo {
    val safeXp = xp.coerceAtLeast(0L)
    val level = (safeXp / XP_PER_LEVEL).toInt() + 1
    val currentInLevel = safeXp % XP_PER_LEVEL
    val title = when {
        level >= 10 -> "أسطورة القمة"
        level >= 7 -> "بطل الدفعة"
        level >= 5 -> "متفوق القمة"
        level >= 3 -> "مثابر وطموح"
        level == 2 -> "طالب مجتهد"
        else -> "بداية البطل"
    }
    return StudentLevelInfo(
        level = level,
        titleAr = title,
        currentLevelXp = currentInLevel,
        xpForNextLevel = XP_PER_LEVEL,
        totalXp = safeXp,
    )
}

fun computeAchievements(
    profile: UserProfile?,
    attempts: List<ExamAttempt>,
    tasks: List<StudyTask>,
): List<StudentAchievement> {
    val xp = profile?.xp ?: 0L
    val streak = profile?.streakDays ?: 1L
    val lessonsDone = profile?.lessonsCompleted ?: 0L
    val examsDone = maxOf(profile?.examsTaken ?: 0L, attempts.size.toLong())
    val hasPerfectScore = attempts.any { it.percent >= 100L }
    val completedTasks = tasks.count { it.completed }
    val isVip = profile?.hasProAccess == true

    return listOf(
        StudentAchievement(
            id = "first_lesson",
            title = "أول خطوة",
            subtitle = "أكمل أول درس",
            icon = Icons.AutoMirrored.Rounded.MenuBook,
            accent = AccentCyan,
            unlocked = lessonsDone >= 1L,
            progressText = "${lessonsDone.coerceAtMost(1L)}/1",
        ),
        StudentAchievement(
            id = "five_lessons",
            title = "نجم الدروس",
            subtitle = "أكمل 5 دروس",
            icon = Icons.Rounded.AutoAwesome,
            accent = QimmaElectric,
            unlocked = lessonsDone >= 5L,
            progressText = "${lessonsDone.coerceAtMost(5L)}/5",
        ),
        StudentAchievement(
            id = "first_exam",
            title = "اختبار التحدي",
            subtitle = "حل أول امتحان",
            icon = Icons.Rounded.Quiz,
            accent = AccentViolet,
            unlocked = examsDone >= 1L,
            progressText = "${examsDone.coerceAtMost(1L)}/1",
        ),
        StudentAchievement(
            id = "perfect_exam",
            title = "العلامة الكاملة",
            subtitle = "احصل على 100%",
            icon = Icons.Rounded.EmojiEvents,
            accent = QimmaGold,
            unlocked = hasPerfectScore,
            progressText = if (hasPerfectScore) "✓" else "0/1",
        ),
        StudentAchievement(
            id = "streak_7",
            title = "عزيمة حديدية",
            subtitle = "7 أيام التزام",
            icon = Icons.Rounded.LocalFireDepartment,
            accent = AccentCoral,
            unlocked = streak >= 7L,
            progressText = "${streak.coerceAtMost(7L)}/7",
        ),
        StudentAchievement(
            id = "xp_500",
            title = "صائد النقاط",
            subtitle = "اجمع 500 XP",
            icon = Icons.Rounded.Bolt,
            accent = QimmaGold,
            unlocked = xp >= 500L,
            progressText = "${xp.coerceAtMost(500L)}/500",
        ),
        StudentAchievement(
            id = "tasks_3",
            title = "منظّم الوقت",
            subtitle = "أنهِ 3 مهام مذاكرة",
            icon = Icons.Rounded.TaskAlt,
            accent = AccentEmerald,
            unlocked = completedTasks >= 3,
            progressText = "${completedTasks.coerceAtMost(3)}/3",
        ),
        StudentAchievement(
            id = "vip_member",
            title = "عضوية القمة",
            subtitle = "اشتراك مفعّل",
            icon = Icons.Rounded.WorkspacePremium,
            accent = QimmaGold,
            unlocked = isVip,
            progressText = if (isVip) "VIP" else "مجاني",
        ),
        StudentAchievement(
            id = "xp_1000",
            title = "أسطورة التفوق",
            subtitle = "اجمع 1000 XP",
            icon = Icons.Rounded.MilitaryTech,
            accent = StatusSuccessDark,
            unlocked = xp >= 1000L,
            progressText = "${xp.coerceAtMost(1000L)}/1000",
        ),
    )
}
