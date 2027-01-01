package com.example

import com.example.data.backup.HabitatBackupSerializer
import com.example.data.demo.DemoDataGenerator
import com.example.data.model.AppAccentColor
import com.example.data.model.AppBackgroundTheme
import com.example.data.model.HabitFrequency
import com.example.data.model.HabitLog
import com.example.data.model.MediaStatus
import com.example.data.model.MovieItem
import com.example.data.model.TimeCapsuleItem
import com.example.data.model.UiPrefs
import com.example.data.model.WeeklyGoalEntry
import com.example.data.model.WeeklyPlanItem
import com.example.data.offline.OfflineStripContent
import com.example.data.stats.GamificationCalculator
import com.example.data.stats.StatsCalculator
import com.example.util.DateUtils
import com.example.util.toTurkishUpper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HabitatLogicTest {

    @Test
    fun `turkish uppercase converts dotted i correctly`() {
        assertEquals("İSTATİSTİKLER", "istatistikler".toTurkishUpper())
        assertEquals("İNGİLİZCE", "ingilizce".toTurkishUpper())
        assertEquals("ARŞİV", "arşiv".toTurkishUpper())
    }

    @Test
    fun `one day edit lock only allows today and yesterday`() {
        val today = "2026-05-10"
        val yesterday = "2026-05-09"
        val twoDaysAgo = "2026-05-08"

        assertTrue(DateUtils.isEditableDate(today, today))
        assertTrue(DateUtils.isEditableDate(yesterday, today))
        assertFalse(DateUtils.isEditableDate(twoDaysAgo, today))
    }

    @Test
    fun `iso week runs monday to sunday`() {
        val sundayWeek = DateUtils.getIsoWeekKey("2026-05-10")
        val mondayWeek = DateUtils.getIsoWeekKey("2026-05-11")
        assertNotEquals(sundayWeek, mondayWeek)
        assertTrue(DateUtils.isEditableWeek(sundayWeek, "2026-05-11"))
        assertTrue(DateUtils.isEditableWeek(mondayWeek, "2026-05-11"))
    }

    @Test
    fun `year boundary iso week 2026-W53 overlaps 2027 and counts in 2027 stats and trends`() {
        val jan1 = "2027-01-01"
        val weekKey = DateUtils.getIsoWeekKey(jan1)
        assertEquals("2026-W53", weekKey)
        assertTrue(DateUtils.isoWeekOverlapsYear(weekKey, 2027))
        assertTrue(DateUtils.isoWeekOverlapsYear(weekKey, 2026))
        assertFalse(DateUtils.isoWeekOverlapsYear(weekKey, 2025))
        assertTrue(DateUtils.getAllIsoWeeksInYear(2027).contains("2026-W53"))

        val habits = DemoDataGenerator.defaultHabits("2027-01-01")
        val filmHabit = habits.first { it.frequency == HabitFrequency.WEEKLY && it.title.contains("film", ignoreCase = true) }
        val dailyIds = habits.filter { it.frequency == HabitFrequency.DAILY }.map { it.id }

        val logs = dailyIds.map { HabitLog(jan1, it, true) } + HabitLog(weekKey, filmHabit.id, true)
        val logSet = StatsCalculator.buildLogSet(logs)

        val yearly = StatsCalculator.computeYearlyStats(
            year = 2027,
            todayKey = jan1,
            habits = habits,
            logs = logs,
            journals = emptyList(),
            latinTerms = emptyList(),
            movies = emptyList()
        )
        assertEquals(1, yearly.totalMovies)

        val trends = StatsCalculator.computeWeeklyTrendsForYear(
            year = 2027,
            todayKey = jan1,
            habits = habits,
            logSet = logSet
        )
        assertEquals(1, trends.size)
        assertEquals("2026-W53", trends.first().weekKey)
        assertEquals(1, trends.first().weeklyHabitsDone)
        assertEquals(2, trends.first().weeklyHabitsTotal)
        assertFalse(trends.first().isFullyCompleted)
    }

    @Test
    fun `watched movies sync weekly habit ticks and finished archive movies without double counting`() {
        val today = "2027-01-10"
        val weekKey = DateUtils.getIsoWeekKey(today)
        val habits = DemoDataGenerator.defaultHabits("2027-01-01")
        val filmHabit = habits.first { it.frequency == HabitFrequency.WEEKLY && it.title.contains("film", ignoreCase = true) }

        val weeklyTickOnly = listOf(HabitLog(weekKey, filmHabit.id, true))
        val oneArchiveMovie = listOf(
            MovieItem(id = "m1", title = "Memento", watchedDate = today, status = MediaStatus.FINISHED)
        )
        val twoArchiveMovies = oneArchiveMovie + MovieItem(
            id = "m2",
            title = "Dune",
            watchedDate = "2027-01-08",
            status = MediaStatus.FINISHED
        )

        // 1 weekly tick + 1 finished archive movie -> 1 (no double counting!)
        val syncedSame = StatsCalculator.computeYearlyStats(
            year = 2027,
            todayKey = today,
            habits = habits,
            logs = weeklyTickOnly,
            journals = emptyList(),
            latinTerms = emptyList(),
            movies = oneArchiveMovie
        )
        assertEquals(1, syncedSame.totalMovies)

        // 1 weekly tick + 2 finished archive movies -> 2
        val syncedArchiveHigher = StatsCalculator.computeYearlyStats(
            year = 2027,
            todayKey = today,
            habits = habits,
            logs = weeklyTickOnly,
            journals = emptyList(),
            latinTerms = emptyList(),
            movies = twoArchiveMovies
        )
        assertEquals(2, syncedArchiveHigher.totalMovies)
    }

    @Test
    fun `completed week requires all 7 days elapsed at 100 percent plus all weekly habits done`() {
        val weekKey = "2027-W02" // Mon 2027-01-11 .. Sun 2027-01-17
        val days = DateUtils.getDateKeysInIsoWeek(weekKey)
        assertEquals(7, days.size)

        val habits = DemoDataGenerator.defaultHabits("2027-01-01")
        val dailyIds = habits.filter { it.frequency == HabitFrequency.DAILY }.map { it.id }
        val weeklyIds = habits.filter { it.frequency == HabitFrequency.WEEKLY }.map { it.id }

        val allDailyLogs = days.flatMap { day -> dailyIds.map { HabitLog(day, it, true) } }
        val allWeeklyLogs = weeklyIds.map { HabitLog(weekKey, it, true) }

        // Mid-week (Wednesday): not fully completed yet even though elapsed days & weekly habits are done
        val midWeekLogs = StatsCalculator.buildLogSet(allDailyLogs + allWeeklyLogs)
        val midWeekTrend = StatsCalculator.computeWeeklyTrendsForYear(
            year = 2027,
            todayKey = days[2],
            habits = habits,
            logSet = midWeekLogs
        ).first { it.weekKey == weekKey }
        assertFalse(midWeekTrend.isFullyCompleted)

        // End of week (Sunday) but missing one weekly habit -> NOT fully completed
        val missingWeeklyLogSet = StatsCalculator.buildLogSet(allDailyLogs + allWeeklyLogs.drop(1))
        val missingWeeklyTrend = StatsCalculator.computeWeeklyTrendsForYear(
            year = 2027,
            todayKey = days.last(),
            habits = habits,
            logSet = missingWeeklyLogSet
        ).first { it.weekKey == weekKey }
        assertFalse(missingWeeklyTrend.isFullyCompleted)

        // End of week (Sunday) with all 7 days 100% AND all weekly habits done -> fully completed!
        val fullTrend = StatsCalculator.computeWeeklyTrendsForYear(
            year = 2027,
            todayKey = days.last(),
            habits = habits,
            logSet = midWeekLogs
        ).first { it.weekKey == weekKey }
        assertTrue(fullTrend.isFullyCompleted)
        assertEquals(100, fullTrend.averagePercent)
    }

    @Test
    fun `empty habits never divide by zero`() {
        val progress = StatsCalculator.computeDayProgress(emptyList(), emptySet(), "2026-05-10")
        assertEquals(0, progress.percentage)
        assertEquals(0, progress.totalCount)
    }

    @Test
    fun `streak strictly requires 100 percent daily completion`() {
        val today = "2026-05-10"
        val yesterday = "2026-05-09"
        val twoDaysAgo = "2026-05-08"
        val habits = DemoDataGenerator.defaultHabits("2026-05-01")
        val dailyIds = habits.filter { it.frequency == HabitFrequency.DAILY }.map { it.id }

        // Partial day (missing 1 habit) does not increment streak
        val partialToday = dailyIds.drop(1).map { HabitLog(today, it, true) }
        assertEquals(0, StatsCalculator.computeCurrentStreak(habits, StatsCalculator.buildLogSet(partialToday), today))

        val logsBeforeToday = buildList {
            dailyIds.forEach { add(HabitLog(twoDaysAgo, it, true)) }
            dailyIds.forEach { add(HabitLog(yesterday, it, true)) }
        }
        val logSetBefore = StatsCalculator.buildLogSet(logsBeforeToday)
        assertEquals(2, StatsCalculator.computeCurrentStreak(habits, logSetBefore, today))

        val logsWithToday = logsBeforeToday + dailyIds.map { HabitLog(today, it, true) }
        val logSetWithToday = StatsCalculator.buildLogSet(logsWithToday)
        assertEquals(3, StatsCalculator.computeCurrentStreak(habits, logSetWithToday, today))
    }

    @Test
    fun `soft delete preserves historical completion percentage`() {
        val today = "2026-05-10"
        val yesterday = "2026-05-09"
        val habits = DemoDataGenerator.defaultHabits("2026-05-01").mapIndexed { idx, h ->
            if (idx == 0) h.copy(archived = true, archivedAt = today) else h
        }
        val dailyIds = habits.filter { it.frequency == HabitFrequency.DAILY }.map { it.id }
        val logs = dailyIds.map { HabitLog(yesterday, it, true) }
        val logSet = StatsCalculator.buildLogSet(logs)

        val yesterdayProgress = StatsCalculator.computeDayProgress(habits, logSet, yesterday)
        assertEquals(5, yesterdayProgress.totalCount)
        assertEquals(100, yesterdayProgress.percentage)

        val todayProgress = StatsCalculator.computeDayProgress(habits, logSet, today)
        assertEquals(4, todayProgress.totalCount)
    }

    @Test
    fun `backup json v3 round trip preserves capsules, custom weekly goals, and flashcard XP`() {
        val customPrefs = UiPrefs(
            sidebarCollapsed = true,
            backgroundTheme = AppBackgroundTheme.CRIMSON,
            accentColor = AppAccentColor.BLUE,
            flashcardBonusXp = 45
        )
        val demo = DemoDataGenerator.generateDemoSnapshot("2026-05-10", currentPrefs = customPrefs).copy(
            weeklyPlans = listOf(
                WeeklyPlanItem(
                    weekKey = "2026-W19",
                    customGoals = listOf(
                        WeeklyGoalEntry("g1", "Odak", "Anatomi tekrarı", completed = true)
                    )
                )
            ),
            timeCapsules = listOf(
                TimeCapsuleItem(
                    id = "cap1",
                    title = "Geleceğe Not",
                    content = "Devam et!",
                    createdDateKey = "2026-05-10",
                    unlockDateKey = "2026-08-10"
                )
            )
        )
        val json = HabitatBackupSerializer.toJson(demo)
        val parsed = HabitatBackupSerializer.parseAndValidate(json)
        assertTrue(parsed.isSuccess)
        val restored = parsed.getOrThrow()
        assertEquals(demo.habits.size, restored.habits.size)
        assertEquals(demo.measurements.size, restored.measurements.size)
        assertEquals(1, restored.timeCapsules.size)
        assertEquals("Geleceğe Not", restored.timeCapsules.first().title)
        assertEquals(45, restored.uiPrefs.flashcardBonusXp)
        assertEquals(1, restored.weeklyPlans.first().resolvedGoals().size)
        assertTrue(restored.weeklyPlans.first().resolvedGoals().first().completed)
        assertEquals("Sinan K.", restored.profile.name)
        assertEquals(AppBackgroundTheme.CRIMSON, restored.uiPrefs.backgroundTheme)
        assertEquals(AppAccentColor.BLUE, restored.uiPrefs.accentColor)

        assertTrue(HabitatBackupSerializer.parseAndValidate("not-valid-json").isFailure)
    }

    @Test
    fun `v1 backup json imports cleanly with v3 defaults`() {
        val legacyV1Json = """
            {
              "schemaVersion": 1,
              "exportedAt": 1700000000000,
              "habits": [
                {
                  "id": "h1",
                  "title": "Kitap oku",
                  "frequency": "DAILY",
                  "createdAt": "2026-01-01"
                }
              ],
              "logs": [
                { "periodKey": "2026-05-10", "habitId": "h1", "completed": true }
              ]
            }
        """.trimIndent()
        val parsed = HabitatBackupSerializer.parseAndValidate(legacyV1Json)
        assertTrue(parsed.isSuccess)
        val snap = parsed.getOrThrow()
        assertEquals(1, snap.habits.size)
        assertEquals("Sinan K.", snap.profile.name)
        assertEquals(AppBackgroundTheme.DARK, snap.uiPrefs.backgroundTheme)
        assertEquals(AppAccentColor.LIME, snap.uiPrefs.accentColor)
        assertTrue(snap.timeCapsules.isEmpty())
        assertEquals(0, snap.uiPrefs.flashcardBonusXp)
    }

    @Test
    fun `gamification computes 3-tier badges, MAX tier, flashcard XP, and levels accurately`() {
        val empty = GamificationCalculator.compute(
            emptyList(), emptyList(), emptyList(), emptyList(), emptyList(),
            emptyList(), emptyList(), emptyList(), emptyList()
        )
        assertEquals(0, empty.levelProgress.totalXp)
        assertEquals(1, empty.levelProgress.level)
        assertEquals("Başlangıç", empty.levelProgress.title)
        assertEquals(10, empty.badges.size)
        assertTrue(empty.badges.none { it.unlocked })
        assertTrue(empty.badges.none { it.isMaxTier })

        val capsules = (1..10).map { i ->
            TimeCapsuleItem(
                id = "c$i",
                title = "Kapsül $i",
                content = "Not",
                createdDateKey = "2026-05-01",
                unlockDateKey = "2026-06-01"
            )
        }
        val demo = DemoDataGenerator.generateDemoSnapshot("2026-05-10", UiPrefs())
        val computed = GamificationCalculator.compute(
            habits = demo.habits,
            logs = demo.logs,
            journals = demo.journals,
            books = demo.books,
            movies = demo.movies,
            words = demo.words,
            latinTerms = demo.latinTerms,
            weeklyPlans = demo.weeklyPlans,
            measurements = demo.measurements,
            timeCapsules = capsules,
            flashcardBonusXp = 30
        )
        assertEquals(30, computed.flashcardXp)
        assertTrue(computed.levelProgress.totalXp >= 30)
        assertTrue(computed.levelProgress.level >= 2)
        assertTrue(computed.badges.any { it.unlocked })

        val timeTraveler = computed.badges.first { it.id == "time_traveler" }
        assertEquals(3, timeTraveler.tier)
        assertEquals(3, timeTraveler.maxTier)
        assertTrue(timeTraveler.isMaxTier)

        val firstStep = computed.badges.first { it.id == "first_step" }
        assertTrue(firstStep.isMaxTier)
    }

    @Test
    fun `offline strip library exceeds minimum sizes and does not repeat consecutive days`() {
        assertTrue(OfflineStripContent.proverbs.size >= 120)
        assertTrue(OfflineStripContent.historicalEvents.size >= 120)
        assertTrue(OfflineStripContent.quotes.size >= 80)

        val d1 = "2027-01-01"
        val d2 = "2027-01-02"
        val p1 = OfflineStripContent.proverbForDate(d1, 0)
        val p1Same = OfflineStripContent.proverbForDate(d1, 0)
        val p1Refresh = OfflineStripContent.proverbForDate(d1, 1)
        val p2 = OfflineStripContent.proverbForDate(d2, 0)
        assertEquals(p1, p1Same)
        assertNotEquals(p1, p1Refresh)
        assertNotEquals(p1, p2)

        val q1 = OfflineStripContent.quoteForDate(d1, 0)
        val q2 = OfflineStripContent.quoteForDate(d2, 0)
        assertNotEquals(q1, q2)
        assertTrue(OfflineStripContent.historicalEventForDate(d1, 0).description.isNotBlank())
    }
}
