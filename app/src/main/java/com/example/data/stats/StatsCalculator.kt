package com.example.data.stats

import com.example.data.model.Habit
import com.example.data.model.HabitFrequency
import com.example.data.model.HabitLog
import com.example.data.model.JournalEntry
import com.example.data.model.LatinTermItem
import com.example.data.model.MediaStatus
import com.example.data.model.MetricGroup
import com.example.data.model.MovieItem
import com.example.util.DateUtils
import kotlin.math.roundToInt

data class DayProgress(
    val dateKey: String,
    val completedCount: Int,
    val totalCount: Int,
    val percentage: Int
)

data class WeekTrendPoint(
    val weekKey: String,
    val weekNumber: Int,
    val averagePercent: Int,
    val weeklyHabitsDone: Int,
    val weeklyHabitsTotal: Int,
    val dailyPerfectDays: Int = 0,
    val dailyElapsedDays: Int = 0,
    val isFullyCompleted: Boolean = false
)

data class YearlyStatsSummary(
    val year: Int,
    val totalPages: Int,
    val totalWords: Int,
    val totalStudyHours: Int,
    val totalWorkoutMinutes: Int,
    val totalMovies: Int,
    val recordedLatinTerms: Int,
    val journalDaysCount: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val yearlyAveragePercent: Int
)

object StatsCalculator {

    /**
     * Build a fast lookup set of "periodKey|habitId" for completed ticks.
     */
    fun buildLogSet(logs: List<HabitLog>): Set<String> {
        val set = HashSet<String>(logs.size * 2)
        for (log in logs) {
            if (log.completed) {
                set.add("${log.periodKey}|${log.habitId}")
            }
        }
        return set
    }

    fun isCompleted(logSet: Set<String>, periodKey: String, habitId: String): Boolean {
        return logSet.contains("$periodKey|$habitId")
    }

    /**
     * Soft-delete aware active daily habits on a given historical or current date.
     */
    fun activeDailyHabitsForDate(
        habits: List<Habit>,
        dateKey: String,
        logSet: Set<String>
    ): List<Habit> {
        return habits.filter { habit ->
            if (habit.frequency != HabitFrequency.DAILY) return@filter false
            val wasLogged = isCompleted(logSet, dateKey, habit.id)
            if (wasLogged) return@filter true
            val createdOk = habit.createdAt <= dateKey
            val notArchivedYet = !habit.archived || habit.archivedAt == null || habit.archivedAt > dateKey
            createdOk && notArchivedYet
        }.sortedBy { it.sortOrder }
    }

    fun activeWeeklyHabitsForWeek(
        habits: List<Habit>,
        weekKey: String,
        logSet: Set<String>
    ): List<Habit> {
        val mondayCal = DateUtils.parseIsoWeekMonday(weekKey)
        val sundayKey = if (mondayCal != null) {
            DateUtils.addDays(DateUtils.getLocalDateKey(mondayCal), 6)
        } else {
            DateUtils.todayKey()
        }
        val mondayKey = if (mondayCal != null) DateUtils.getLocalDateKey(mondayCal) else sundayKey

        return habits.filter { habit ->
            if (habit.frequency != HabitFrequency.WEEKLY) return@filter false
            val wasLogged = isCompleted(logSet, weekKey, habit.id)
            if (wasLogged) return@filter true
            val createdOk = habit.createdAt <= sundayKey
            val notArchivedYet = !habit.archived || habit.archivedAt == null || habit.archivedAt > mondayKey
            createdOk && notArchivedYet
        }.sortedBy { it.sortOrder }
    }

    fun computeDayProgress(
        habits: List<Habit>,
        logSet: Set<String>,
        dateKey: String
    ): DayProgress {
        val active = activeDailyHabitsForDate(habits, dateKey, logSet)
        val total = active.size
        if (total == 0) {
            return DayProgress(dateKey = dateKey, completedCount = 0, totalCount = 0, percentage = 0)
        }
        val completed = active.count { isCompleted(logSet, dateKey, it.id) }
        val pct = ((completed.toFloat() / total.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
        return DayProgress(
            dateKey = dateKey,
            completedCount = completed,
            totalCount = total,
            percentage = pct
        )
    }

    /**
     * Current consecutive 100% daily streak.
     * Strictly requires 100% of daily habits to be completed for a day to count.
     * If today is not yet 100%, streak stays unbroken from yesterday; once today hits 100%, it increments by +1.
     */
    fun computeCurrentStreak(
        habits: List<Habit>,
        logSet: Set<String>,
        todayKey: String
    ): Int {
        val todayProgress = computeDayProgress(habits, logSet, todayKey)
        val todayFull = todayProgress.totalCount > 0 && todayProgress.completedCount == todayProgress.totalCount

        var streak = if (todayFull) 1 else 0
        var cursor = DateUtils.yesterdayKey(todayKey)

        // Cap lookback to 5 years (1826 days) for guaranteed safety
        for (i in 0 until 1826) {
            val progress = computeDayProgress(habits, logSet, cursor)
            if (progress.totalCount > 0 && progress.completedCount == progress.totalCount) {
                streak++
                cursor = DateUtils.addDays(cursor, -1)
            } else {
                break
            }
        }
        return streak
    }

    fun computeLongestStreakInYear(
        habits: List<Habit>,
        logSet: Set<String>,
        year: Int,
        todayKey: String
    ): Int {
        var best = 0
        var current = 0
        val days = DateUtils.getAllDateKeysInYear(year)
        for (day in days) {
            if (day > todayKey) break
            val progress = computeDayProgress(habits, logSet, day)
            if (progress.totalCount > 0 && progress.completedCount == progress.totalCount) {
                current++
                if (current > best) best = current
            } else {
                current = 0
            }
        }
        return best
    }

    /**
     * Calculates all yearly stats.
     * - Year-boundary ISO weeks (e.g., 2026-W53 overlapping Jan 1-3, 2027) are properly matched to the selected year.
     * - Watched movies synchronize weekly film habit ticks and finished archive movies via maxOf(...) to avoid double counting.
     */
    fun computeYearlyStats(
        year: Int,
        todayKey: String,
        habits: List<Habit>,
        logs: List<HabitLog>,
        journals: List<JournalEntry>,
        latinTerms: List<LatinTermItem>,
        movies: List<MovieItem> = emptyList()
    ): YearlyStatsSummary {
        val habitById = habits.associateBy { it.id }
        val logSet = buildLogSet(logs)
        val yearPrefix = "$year-"

        var totalPages = 0
        var totalWords = 0
        var totalStudyHours = 0
        var totalWorkoutMinutes = 0
        var weeklyMovieTicks = 0

        for (log in logs) {
            if (!log.completed) continue
            val habit = habitById[log.habitId] ?: continue
            val matchesYear = when (habit.frequency) {
                HabitFrequency.DAILY -> log.periodKey.startsWith(yearPrefix)
                HabitFrequency.WEEKLY -> DateUtils.isoWeekOverlapsYear(log.periodKey, year)
            }
            if (!matchesYear) continue

            val delta = habit.countPerTick.coerceAtLeast(0)
            when (habit.metricGroup) {
                MetricGroup.PAGES -> totalPages += delta
                MetricGroup.WORDS -> totalWords += delta
                MetricGroup.STUDY -> totalStudyHours += delta
                MetricGroup.WORKOUT -> totalWorkoutMinutes += delta
                MetricGroup.MOVIES -> weeklyMovieTicks += delta
                MetricGroup.NONE -> Unit
            }
        }

        val finishedArchiveMoviesInYear = movies.count {
            it.status == MediaStatus.FINISHED && it.watchedDate.startsWith(yearPrefix)
        }
        val syncedTotalMovies = maxOf(weeklyMovieTicks, finishedArchiveMoviesInYear)

        val recordedLatinTerms = latinTerms.count { it.dateKey.startsWith(yearPrefix) }
        val journalDaysCount = journals.count { it.dateKey.startsWith(yearPrefix) && it.content.isNotBlank() }

        // Yearly average completion rate across days in the year that have at least one active habit up to today
        val daysInYear = DateUtils.getAllDateKeysInYear(year).filter { it <= todayKey }
        var sumPct = 0
        var validDays = 0
        for (day in daysInYear) {
            val p = computeDayProgress(habits, logSet, day)
            if (p.totalCount > 0) {
                sumPct += p.percentage
                validDays++
            }
        }
        val avgPct = if (validDays > 0) (sumPct.toFloat() / validDays.toFloat()).roundToInt() else 0

        return YearlyStatsSummary(
            year = year,
            totalPages = totalPages,
            totalWords = totalWords,
            totalStudyHours = totalStudyHours,
            totalWorkoutMinutes = totalWorkoutMinutes,
            totalMovies = syncedTotalMovies,
            recordedLatinTerms = recordedLatinTerms,
            journalDaysCount = journalDaysCount,
            currentStreak = computeCurrentStreak(habits, logSet, todayKey),
            longestStreak = computeLongestStreakInYear(habits, logSet, year, todayKey),
            yearlyAveragePercent = avgPct
        )
    }

    /**
     * Weekly trend for all ISO weeks overlapping [year] up to [todayKey].
     * - Bar height reflects live composite progress (daily + weekly habits combined).
     * - [WeekTrendPoint.isFullyCompleted] is true ONLY when all 7 days of the week have elapsed,
     *   all 7 days reached 100% daily completion, AND all active weekly habits for that week are 100% done.
     */
    fun computeWeeklyTrendsForYear(
        year: Int,
        todayKey: String,
        habits: List<Habit>,
        logSet: Set<String>
    ): List<WeekTrendPoint> {
        val weeks = DateUtils.getAllIsoWeeksInYear(year)
        val yearPrefix = "$year-"
        val result = ArrayList<WeekTrendPoint>(weeks.size)

        for (wk in weeks) {
            val days = DateUtils.getDateKeysInIsoWeek(wk)
            if (days.size != 7) continue

            // Include week only if at least one day of this week inside [year] is <= todayKey
            if (days.none { it <= todayKey && it.startsWith(yearPrefix) }) continue

            var dailyDoneTicks = 0
            var dailyExpectedTicks = 0
            var perfectDays = 0
            var elapsedDays = 0

            for (dayKey in days) {
                if (dayKey > todayKey) break
                elapsedDays++
                val p = computeDayProgress(habits, logSet, dayKey)
                dailyDoneTicks += p.completedCount
                dailyExpectedTicks += p.totalCount
                if (p.totalCount > 0 && p.completedCount == p.totalCount) {
                    perfectDays++
                }
            }

            val weeklyHabits = activeWeeklyHabitsForWeek(habits, wk, logSet)
            val weeklyDone = weeklyHabits.count { isCompleted(logSet, wk, it.id) }

            val totalUnits = dailyExpectedTicks + weeklyHabits.size
            val doneUnits = dailyDoneTicks + weeklyDone
            val compositePercent = if (totalUnits > 0) {
                ((doneUnits.toFloat() / totalUnits.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
            } else {
                0
            }

            val all7DaysElapsed = days.last() <= todayKey
            val weeklyAllDone = weeklyDone == weeklyHabits.size
            val isFullyCompleted = all7DaysElapsed && perfectDays == 7 && weeklyAllDone

            result.add(
                WeekTrendPoint(
                    weekKey = wk,
                    weekNumber = DateUtils.getIsoWeekNumber(wk),
                    averagePercent = compositePercent,
                    weeklyHabitsDone = weeklyDone,
                    weeklyHabitsTotal = weeklyHabits.size,
                    dailyPerfectDays = perfectDays,
                    dailyElapsedDays = elapsedDays,
                    isFullyCompleted = isFullyCompleted
                )
            )
        }
        return result
    }
}
