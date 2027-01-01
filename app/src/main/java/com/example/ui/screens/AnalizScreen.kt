package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.stats.StatsCalculator
import com.example.ui.components.DayDetailModal
import com.example.ui.components.HabitatCard
import com.example.ui.components.MonthlyBarChart
import com.example.ui.components.WeeklyTrendChart
import com.example.ui.components.YearlyHeatmapGrid
import com.example.ui.components.YearlyStatDetailModal
import com.example.ui.components.rememberAnimatedCounter
import com.example.ui.components.tabular
import com.example.ui.theme.LocalHabitatColors
import com.example.ui.viewmodel.ArchiveTab
import com.example.ui.viewmodel.ConceptsSubMode
import com.example.ui.viewmodel.HabitatUiState
import com.example.ui.viewmodel.StatModalMetric
import com.example.util.DateUtils

private data class AnalizStatCardSpec(
    val label: String,
    val value: String,
    val metric: StatModalMetric?
)

@Composable
fun AnalizScreen(
    state: HabitatUiState,
    onSelectYear: (Int) -> Unit,
    onSelectMonth: (Int) -> Unit,
    onReplayAnimations: () -> Unit,
    onToggleDailyHabit: (String, String) -> Unit,
    onSaveJournal: (String, String) -> Unit,
    onNavigateArchive: (ArchiveTab, ConceptsSubMode?) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    var selectedDayModalKey by remember { mutableStateOf<String?>(null) }
    var selectedStatModal by remember { mutableStateOf<StatModalMetric?>(null) }

    val year = state.selectedAnalizYear
    val month = state.selectedAnalizMonth

    val yearlyStats = remember(year, state.todayKey, state.habits, state.logs, state.journals, state.latinTerms, state.movies) {
        StatsCalculator.computeYearlyStats(
            year = year,
            todayKey = state.todayKey,
            habits = state.habits,
            logs = state.logs,
            journals = state.journals,
            latinTerms = state.latinTerms,
            movies = state.movies
        )
    }

    val allYearDayProgress = remember(year, state.habits, state.logSet) {
        DateUtils.getAllDateKeysInYear(year).associateWith { dKey ->
            StatsCalculator.computeDayProgress(state.habits, state.logSet, dKey)
        }
    }

    val monthDaysProgress = remember(year, month, allYearDayProgress) {
        DateUtils.getAllDateKeysInMonth(year, month).map { dKey ->
            allYearDayProgress[dKey] ?: StatsCalculator.computeDayProgress(state.habits, state.logSet, dKey)
        }
    }

    val weeklyTrends = remember(year, state.todayKey, state.habits, state.logSet) {
        StatsCalculator.computeWeeklyTrendsForYear(
            year = year,
            todayKey = state.todayKey,
            habits = state.habits,
            logSet = state.logSet
        )
    }

    val totalWeeklyDone = remember(weeklyTrends) { weeklyTrends.sumOf { it.weeklyHabitsDone } }
    val totalWeeklyTarget = remember(weeklyTrends) { weeklyTrends.sumOf { it.weeklyHabitsTotal } }
    val completedWeeksCount = remember(weeklyTrends) { weeklyTrends.count { it.isFullyCompleted } }

    val animPages = rememberAnimatedCounter(yearlyStats.totalPages, state.animationReplayKey)
    val animWords = rememberAnimatedCounter(yearlyStats.totalWords, state.animationReplayKey)
    val animLatin = rememberAnimatedCounter(yearlyStats.recordedLatinTerms, state.animationReplayKey)
    val animStudy = rememberAnimatedCounter(yearlyStats.totalStudyHours, state.animationReplayKey)
    val animWorkout = rememberAnimatedCounter(yearlyStats.totalWorkoutMinutes, state.animationReplayKey)
    val animMovies = rememberAnimatedCounter(yearlyStats.totalMovies, state.animationReplayKey)
    val animJournals = rememberAnimatedCounter(yearlyStats.journalDaysCount, state.animationReplayKey)
    val animCurrentStreak = rememberAnimatedCounter(yearlyStats.currentStreak, state.animationReplayKey)
    val animLongestStreak = rememberAnimatedCounter(yearlyStats.longestStreak, state.animationReplayKey)
    val animAvg = rememberAnimatedCounter(yearlyStats.yearlyAveragePercent, state.animationReplayKey)

    val statSpecs = listOf(
        AnalizStatCardSpec("Toplam Sayfa", "$animPages", StatModalMetric.PAGES),
        AnalizStatCardSpec("Toplam Kelime", "$animWords", StatModalMetric.WORDS),
        AnalizStatCardSpec("Kayıtlı Latince Terim", "$animLatin", StatModalMetric.LATIN),
        AnalizStatCardSpec("Toplam Ders Saati", "$animStudy Saat", StatModalMetric.STUDY),
        AnalizStatCardSpec("Toplam Spor Süresi", "$animWorkout Dk", StatModalMetric.WORKOUT),
        AnalizStatCardSpec("İzlenen Film", "$animMovies", StatModalMetric.MOVIES),
        AnalizStatCardSpec("Günlük Yazılan Gün", "$animJournals Gün", StatModalMetric.JOURNALS),
        AnalizStatCardSpec("Mevcut Seri", "$animCurrentStreak Gün", null),
        AnalizStatCardSpec("En Uzun Seri", "$animLongestStreak Gün", null),
        AnalizStatCardSpec("Yıllık Başarı Ort.", "%$animAvg", null)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Year Selector Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "ANALİZ",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                ),
                color = c.textPrimary
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onReplayAnimations,
                    modifier = Modifier.testTag("analiz_replay_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Animasyonu Tekrar Oynat",
                        tint = c.textSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(Modifier.width(4.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(c.bgCardSubtle)
                        .border(1.dp, c.border, RoundedCornerShape(10.dp)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onSelectYear(year - 1) },
                        modifier = Modifier.testTag("analiz_prev_year")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Önceki yıl",
                            tint = c.textSecondary
                        )
                    }
                    Text(
                        text = "$year",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold).tabular(),
                        color = c.accent,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    IconButton(
                        onClick = { onSelectYear(year + 1) },
                        modifier = Modifier.testTag("analiz_next_year")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Sonraki yıl",
                            tint = c.textSecondary
                        )
                    }
                }
            }
        }

        // 1. Monthly Bar Chart Card
        HabitatCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AYLIK SÜTUN GRAFİĞİ",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = c.textPrimary
                )
                Text(
                    text = "${DateUtils.TURKISH_MONTHS[month - 1]} $year",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.accent
                )
            }
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DateUtils.TURKISH_MONTHS.forEachIndexed { idx, monthName ->
                    val mNum = idx + 1
                    val selected = mNum == month
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) c.bgElevated else c.bgCardSubtle)
                            .border(1.dp, if (selected) c.accent else c.border, RoundedCornerShape(8.dp))
                            .clickable { onSelectMonth(mNum) }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = monthName,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = if (selected) c.textPrimary else c.textSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            MonthlyBarChart(
                days = monthDaysProgress,
                replayKey = state.animationReplayKey,
                onDayClick = { selectedDayModalKey = it.dateKey }
            )

            Spacer(Modifier.height(4.dp))
            Text(
                text = "Detay ve günlük için herhangi bir güne dokunun.",
                style = MaterialTheme.typography.labelSmall,
                color = c.textMuted
            )
        }

        // 2. 365-Day Yearly Heatmap Card
        HabitatCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "YILLIK ISI HARİTASI ($year)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = c.textPrimary
                )
                Text(
                    text = "365 Gün",
                    style = MaterialTheme.typography.labelMedium.tabular(),
                    color = c.textMuted
                )
            }
            Spacer(Modifier.height(12.dp))
            YearlyHeatmapGrid(
                year = year,
                dayProgressByDate = allYearDayProgress,
                onDayClick = { selectedDayModalKey = it }
            )
        }

        // 3. Weekly Trend Card
        HabitatCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HAFTALIK TREND",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = c.textPrimary
                )
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Tamamlanan Hafta: $completedWeeksCount",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold).tabular(),
                        color = c.accent
                    )
                    Text(
                        text = "Haftalık Hedefler: $totalWeeklyDone / $totalWeeklyTarget",
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = c.textSecondary
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Sütunlar günlük ve haftalık hedeflerin birleşik oranını gösterir. Tamamlanan Hafta yalnızca 7 gün %100 ve tüm haftalık görevler bittiğinde artar.",
                style = MaterialTheme.typography.labelSmall,
                color = c.textMuted
            )
            Spacer(Modifier.height(12.dp))
            WeeklyTrendChart(
                weeks = weeklyTrends,
                replayKey = state.animationReplayKey
            )
        }

        // 4. Expanded Clickable Statistics Grid (10 cards)
        Text(
            text = "GENİŞLETİLMİŞ İSTATİSTİKLER ($year)",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = c.textPrimary,
            modifier = Modifier.padding(top = 4.dp)
        )

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val cols = when {
                maxWidth >= 900.dp -> 5
                maxWidth >= 560.dp -> 3
                else -> 2
            }
            val rows = statSpecs.chunked(cols)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { rowSpecs ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowSpecs.forEach { spec ->
                            HabitatCard(
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(14.dp),
                                onClick = spec.metric?.let { m -> { selectedStatModal = m } }
                            ) {
                                Text(
                                    text = spec.value,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    ).tabular(),
                                    color = c.accent
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = spec.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = c.textSecondary
                                )
                            }
                        }
                        repeat(cols - rowSpecs.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }

    selectedDayModalKey?.let { dateKey ->
        DayDetailModal(
            dateKey = dateKey,
            state = state,
            onToggleDailyHabit = onToggleDailyHabit,
            onSaveJournal = onSaveJournal,
            onDismiss = { selectedDayModalKey = null }
        )
    }

    selectedStatModal?.let { metric ->
        YearlyStatDetailModal(
            metric = metric,
            year = year,
            state = state,
            onDismiss = { selectedStatModal = null },
            onNavigateArchive = onNavigateArchive
        )
    }
}
