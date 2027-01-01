package com.example.data.stats

import com.example.data.model.BodyMeasurement
import com.example.data.model.BookItem
import com.example.data.model.BookStatus
import com.example.data.model.EnglishWordItem
import com.example.data.model.Habit
import com.example.data.model.HabitFrequency
import com.example.data.model.HabitLog
import com.example.data.model.JournalEntry
import com.example.data.model.LatinTermItem
import com.example.data.model.MediaStatus
import com.example.data.model.MovieItem
import com.example.data.model.TimeCapsuleItem
import com.example.data.model.WeeklyPlanItem
import com.example.util.DateUtils

data class LevelProgress(
    val level: Int,
    val title: String,
    val totalXp: Int,
    val levelStartXp: Int,
    val nextLevelXp: Int
) {
    val progressFraction: Float
        get() {
            val span = (nextLevelXp - levelStartXp).coerceAtLeast(1)
            return ((totalXp - levelStartXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }
}

data class BadgeItem(
    val id: String,
    val title: String,
    val description: String,
    val current: Int,
    val target: Int,
    val tier: Int,
    val maxTier: Int,
    val tierTargets: List<Int>,
    val unlocked: Boolean,
    val isMaxTier: Boolean,
    val unlockedDateKey: String? = null
) {
    val progressFraction: Float
        get() = if (target <= 0) 0f else (current.toFloat() / target.toFloat()).coerceIn(0f, 1f)
}

data class GamificationState(
    val levelProgress: LevelProgress,
    val badges: List<BadgeItem>,
    val dailyTicksXp: Int,
    val fullDaysXp: Int,
    val weeklyTicksXp: Int,
    val journalsXp: Int,
    val cultureXp: Int,
    val measurementsXp: Int,
    val flashcardXp: Int = 0
)

object GamificationCalculator {

    private val levelThresholds = listOf(0, 500, 1200, 2000, 3000, 4500, 6500)

    private fun titleForLevel(level: Int): String = when (level) {
        1 -> "Başlangıç"
        2 -> "Kararlı"
        3 -> "Disiplinli"
        4 -> "İstikrarlı"
        5 -> "Odaklı"
        6 -> "Rutin Ustası"
        else -> "HABBİTS Mimarı"
    }

    fun computeLevel(totalXp: Int): LevelProgress {
        val xp = totalXp.coerceAtLeast(0)
        for (i in 0 until levelThresholds.lastIndex) {
            if (xp < levelThresholds[i + 1]) {
                val lvl = i + 1
                return LevelProgress(
                    level = lvl,
                    title = titleForLevel(lvl),
                    totalXp = xp,
                    levelStartXp = levelThresholds[i],
                    nextLevelXp = levelThresholds[i + 1]
                )
            }
        }
        val extraXp = xp - levelThresholds.last()
        val extraLevels = extraXp / 2500
        val lvl = 7 + extraLevels
        val start = levelThresholds.last() + extraLevels * 2500
        return LevelProgress(
            level = lvl,
            title = titleForLevel(lvl),
            totalXp = xp,
            levelStartXp = start,
            nextLevelXp = start + 2500
        )
    }

    private fun buildTieredBadge(
        id: String,
        title: String,
        value: Int,
        targets: List<Int>,
        unlockDates: List<String?>,
        nextTargetDescription: (Int) -> String,
        maxDescription: String
    ): BadgeItem {
        val tier = targets.count { value >= it }
        val maxTier = targets.size
        val isMaxTier = tier >= maxTier
        val activeTarget = targets.firstOrNull { value < it } ?: targets.last()
        val unlockedDate = if (tier > 0) unlockDates.getOrNull(tier - 1) else null
        return BadgeItem(
            id = id,
            title = title,
            description = if (isMaxTier) maxDescription else nextTargetDescription(activeTarget),
            current = value.coerceAtMost(activeTarget),
            target = activeTarget,
            tier = tier,
            maxTier = maxTier,
            tierTargets = targets,
            unlocked = tier >= 1,
            isMaxTier = isMaxTier,
            unlockedDateKey = unlockedDate
        )
    }

    fun compute(
        habits: List<Habit>,
        logs: List<HabitLog>,
        journals: List<JournalEntry>,
        books: List<BookItem>,
        movies: List<MovieItem>,
        words: List<EnglishWordItem>,
        latinTerms: List<LatinTermItem>,
        weeklyPlans: List<WeeklyPlanItem>,
        measurements: List<BodyMeasurement>,
        timeCapsules: List<TimeCapsuleItem> = emptyList(),
        flashcardBonusXp: Int = 0
    ): GamificationState {
        val habitById = habits.associateBy { it.id }
        val logSet = StatsCalculator.buildLogSet(logs)

        val completedDailyLogs = logs.filter { it.completed && habitById[it.habitId]?.frequency == HabitFrequency.DAILY }
        val completedWeeklyLogs = logs.filter { it.completed && habitById[it.habitId]?.frequency == HabitFrequency.WEEKLY }

        // Evaluate all distinct logged dates for 100% completion and streaks
        val distinctDailyDates = completedDailyLogs.map { it.periodKey }.distinct().sorted()
        val perfectDates = distinctDailyDates.filter { dKey ->
            val p = StatsCalculator.computeDayProgress(habits, logSet, dKey)
            p.totalCount > 0 && p.completedCount == p.totalCount
        }

        // Longest streak across all history + unlock dates for 7 / 30 / 120 day milestones
        var bestStreak = 0
        var run = 0
        var prevDate: String? = null
        var streak7Unlock: String? = null
        var streak30Unlock: String? = null
        var streak120Unlock: String? = null
        for (dKey in perfectDates) {
            if (prevDate != null && DateUtils.addDays(prevDate, 1) == dKey) {
                run++
            } else {
                run = 1
            }
            if (run > bestStreak) bestStreak = run
            if (run >= 7 && streak7Unlock == null) streak7Unlock = dKey
            if (run >= 30 && streak30Unlock == null) streak30Unlock = dKey
            if (run >= 120 && streak120Unlock == null) streak120Unlock = dKey
            prevDate = dKey
        }

        val validJournals = journals.filter { it.content.isNotBlank() }.sortedBy { it.dateKey }
        val finishedBooks = books.filter { it.status == BookStatus.FINISHED }.sortedBy { it.createdAt }
        val finishedMovies = movies.filter { it.status == MediaStatus.FINISHED }.sortedBy { it.watchedDate }
        val sortedWords = words.sortedBy { it.dateKey }
        val sortedLatin = latinTerms.sortedBy { it.dateKey }
        val sortedMeasurements = measurements.sortedBy { it.dateKey }
        val sortedCapsules = timeCapsules.sortedBy { it.createdDateKey }

        // XP breakdown
        val dailyTicksXp = completedDailyLogs.size * 10
        val fullDaysXp = perfectDates.size * 25
        val weeklyTicksXp = completedWeeklyLogs.size * 50
        val journalsXp = validJournals.size * 15
        val cultureXp = (finishedBooks.size + finishedMovies.size) * 100
        val measurementsXp = sortedMeasurements.size * 20
        val safeFlashcardXp = flashcardBonusXp.coerceAtLeast(0)

        val totalXp = dailyTicksXp + fullDaysXp + weeklyTicksXp + journalsXp + cultureXp + measurementsXp + safeFlashcardXp
        val levelProgress = computeLevel(totalXp)

        val totalCompletedTicks = completedDailyLogs.size + completedWeeklyLogs.size
        val allCompletedPeriodKeys = (completedDailyLogs + completedWeeklyLogs).map { it.periodKey }.sorted()
        val firstTickDate = distinctDailyDates.firstOrNull()
            ?: completedWeeklyLogs.map { it.periodKey }.minOrNull()

        val badges = listOf(
            buildTieredBadge(
                id = "first_step",
                title = "İlk Adım",
                value = totalCompletedTicks,
                targets = listOf(1),
                unlockDates = listOf(firstTickDate),
                nextTargetDescription = { "İlk alışkanlığını tamamla" },
                maxDescription = "Yolculuğun ilk adımı tamamlandı"
            ),
            buildTieredBadge(
                id = "streak_master",
                title = "Seri Ustası",
                value = bestStreak,
                targets = listOf(7, 30, 120),
                unlockDates = listOf(streak7Unlock, streak30Unlock, streak120Unlock),
                nextTargetDescription = { "$it gün kesintisiz %100 seri yap" },
                maxDescription = "120 gün kesintisiz %100 seri efsanesi"
            ),
            buildTieredBadge(
                id = "habit_machine",
                title = "Alışkanlık Makinesi",
                value = totalCompletedTicks,
                targets = listOf(50, 250, 1000),
                unlockDates = listOf(
                    allCompletedPeriodKeys.getOrNull(49),
                    allCompletedPeriodKeys.getOrNull(249),
                    allCompletedPeriodKeys.getOrNull(999)
                ),
                nextTargetDescription = { "Toplam $it alışkanlık tiki at" },
                maxDescription = "1000 görevle kırılmaz disiplin ustası"
            ),
            buildTieredBadge(
                id = "word_hunter",
                title = "Kelime Avcısı",
                value = sortedWords.size,
                targets = listOf(25, 100, 300),
                unlockDates = listOf(
                    sortedWords.getOrNull(24)?.dateKey,
                    sortedWords.getOrNull(99)?.dateKey,
                    sortedWords.getOrNull(299)?.dateKey
                ),
                nextTargetDescription = { "$it İngilizce kelime kaydet" },
                maxDescription = "300 İngilizce kelime arşivi tamamlandı"
            ),
            buildTieredBadge(
                id = "latin_explorer",
                title = "Latince Kaşifi",
                value = sortedLatin.size,
                targets = listOf(15, 50, 150),
                unlockDates = listOf(
                    sortedLatin.getOrNull(14)?.dateKey,
                    sortedLatin.getOrNull(49)?.dateKey,
                    sortedLatin.getOrNull(149)?.dateKey
                ),
                nextTargetDescription = { "$it Latince terim kaydet" },
                maxDescription = "150 Latince terimle klasik bilgin"
            ),
            buildTieredBadge(
                id = "bookworm",
                title = "Kitap Kurdu",
                value = finishedBooks.size,
                targets = listOf(3, 12, 30),
                unlockDates = listOf(
                    finishedBooks.getOrNull(2)?.finishedDate?.takeIf { it.isNotBlank() },
                    finishedBooks.getOrNull(11)?.finishedDate?.takeIf { it.isNotBlank() },
                    finishedBooks.getOrNull(29)?.finishedDate?.takeIf { it.isNotBlank() }
                ),
                nextTargetDescription = { "$it kitap bitir" },
                maxDescription = "30 kitap bitirerek kütüphane ustası oldun"
            ),
            buildTieredBadge(
                id = "cinephile",
                title = "Sinefil",
                value = finishedMovies.size,
                targets = listOf(5, 20, 50),
                unlockDates = listOf(
                    finishedMovies.getOrNull(4)?.watchedDate,
                    finishedMovies.getOrNull(19)?.watchedDate,
                    finishedMovies.getOrNull(49)?.watchedDate
                ),
                nextTargetDescription = { "$it film veya dizi bitir" },
                maxDescription = "50 yapımla sinema arşivi ustası"
            ),
            buildTieredBadge(
                id = "thinker",
                title = "Fikir İşçisi",
                value = validJournals.size,
                targets = listOf(15, 60, 180),
                unlockDates = listOf(
                    validJournals.getOrNull(14)?.dateKey,
                    validJournals.getOrNull(59)?.dateKey,
                    validJournals.getOrNull(179)?.dateKey
                ),
                nextTargetDescription = { "$it gün günlük yaz" },
                maxDescription = "180 gün günlük yazarak derin farkındalık"
            ),
            buildTieredBadge(
                id = "body_tracker",
                title = "Formda Takip",
                value = sortedMeasurements.size,
                targets = listOf(5, 15, 36),
                unlockDates = listOf(
                    sortedMeasurements.getOrNull(4)?.dateKey,
                    sortedMeasurements.getOrNull(14)?.dateKey,
                    sortedMeasurements.getOrNull(35)?.dateKey
                ),
                nextTargetDescription = { "$it vücut ölçümü kaydet" },
                maxDescription = "36 ölçümle eksiksiz fiziksel takip"
            ),
            buildTieredBadge(
                id = "time_traveler",
                title = "Zaman Yolcusu",
                value = sortedCapsules.size,
                targets = listOf(1, 3, 10),
                unlockDates = listOf(
                    sortedCapsules.getOrNull(0)?.createdDateKey,
                    sortedCapsules.getOrNull(2)?.createdDateKey,
                    sortedCapsules.getOrNull(9)?.createdDateKey
                ),
                nextTargetDescription = { "$it zaman kapsülü mühürle" },
                maxDescription = "10 zaman kapsülüyle geleceğe imza attın"
            )
        )

        return GamificationState(
            levelProgress = levelProgress,
            badges = badges,
            dailyTicksXp = dailyTicksXp,
            fullDaysXp = fullDaysXp,
            weeklyTicksXp = weeklyTicksXp,
            journalsXp = journalsXp,
            cultureXp = cultureXp,
            measurementsXp = measurementsXp,
            flashcardXp = safeFlashcardXp
        )
    }
}
