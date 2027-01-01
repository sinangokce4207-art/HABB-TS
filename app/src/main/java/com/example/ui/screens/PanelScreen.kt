package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.LocalMovies
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BottomStripModule
import com.example.data.model.EnglishWordItem
import com.example.data.model.Habit
import com.example.data.model.LatinTermItem
import com.example.data.model.WeeklyGoalEntry
import com.example.data.model.WeeklyPlanItem
import com.example.data.stats.StatsCalculator
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.CustomizablePanelBottomStrip
import com.example.ui.components.DayDetailModal
import com.example.ui.components.HabitatCard
import com.example.ui.components.HabitatCheckbox
import com.example.ui.components.Last7DaysBarChart
import com.example.ui.components.LatinTermDetailModal
import com.example.ui.components.WeeklyGoalsEditorModal
import com.example.ui.components.WordDetailModal
import com.example.ui.components.YearlyStatDetailModal
import com.example.ui.components.rememberAnimatedCounter
import com.example.ui.components.tabular
import com.example.ui.theme.LocalHabitatColors
import com.example.ui.viewmodel.ArchiveTab
import com.example.ui.viewmodel.ConceptsSubMode
import com.example.ui.viewmodel.HabitatUiState
import com.example.ui.viewmodel.PanelDayMode
import com.example.ui.viewmodel.StatModalMetric
import com.example.util.DateUtils

/**
 * HABBİTS PanelScreen:
 * - Col 1 (Left): GÜNLÜK AKIŞ with embedded Focus Timer (▶) triggers on daily habits
 * - Col 2 (Middle): Top GÜNLÜK (with Time Capsule quick icon) + Bottom customizable HAFTANIN AMACI
 * - Col 3 (Right): İSTATİSTİKLER (YILLIK) + BUGÜNKÜ DURUM + Full-height SON 7 GÜN chart
 * - Bottom Strip: Customizable 50/50 offline strip (exclusively on Panel).
 */
@Composable
fun PanelScreen(
    state: HabitatUiState,
    onSetDayMode: (PanelDayMode) -> Unit,
    onToggleDailyHabit: (String, String) -> Unit,
    onToggleWeeklyHabit: (String, String) -> Unit,
    onOpenFocusTimer: (Habit) -> Unit,
    onSelectJournalDate: (String) -> Unit,
    onShiftJournalDate: (Int) -> Unit,
    onSaveJournal: (String, String) -> Unit,
    onSaveWeeklyGoals: (String, List<WeeklyGoalEntry>) -> Unit,
    onToggleWeeklyGoal: (String, String) -> Unit,
    onCreateTimeCapsule: (String, String, String) -> Unit,
    onSelectStripModule: (Boolean, BottomStripModule) -> Unit,
    onSaveQuickNote: (Boolean, String) -> Unit,
    onNavigateArchive: (ArchiveTab, ConceptsSubMode?) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDayModalKey by remember { mutableStateOf<String?>(null) }
    var selectedStatModal by remember { mutableStateOf<StatModalMetric?>(null) }
    var selectedWordModal by remember { mutableStateOf<EnglishWordItem?>(null) }
    var selectedLatinModal by remember { mutableStateOf<LatinTermItem?>(null) }
    var showWeeklyGoalModal by remember { mutableStateOf(false) }
    var showCreateCapsuleModal by remember { mutableStateOf(false) }

    val currentYear = remember(state.todayKey) { DateUtils.currentYear(state.todayKey) }
    val activeDateKey = state.activePanelDateKey
    val activeWeekKey = state.activePanelWeekKey

    val dayProgress = remember(state.habits, state.logSet, activeDateKey) {
        StatsCalculator.computeDayProgress(state.habits, state.logSet, activeDateKey)
    }
    val currentStreak = remember(state.habits, state.logSet, state.todayKey) {
        StatsCalculator.computeCurrentStreak(state.habits, state.logSet, state.todayKey)
    }
    val last7Days = remember(state.habits, state.logSet, state.todayKey) {
        DateUtils.last7DateKeys(state.todayKey).map { dKey ->
            StatsCalculator.computeDayProgress(state.habits, state.logSet, dKey)
        }
    }
    val yearlyStats = remember(currentYear, state.todayKey, state.habits, state.logs, state.journals, state.latinTerms, state.movies) {
        StatsCalculator.computeYearlyStats(
            year = currentYear,
            todayKey = state.todayKey,
            habits = state.habits,
            logs = state.logs,
            journals = state.journals,
            latinTerms = state.latinTerms,
            movies = state.movies
        )
    }
    val activeDailyHabits = remember(state.habits, state.logSet, activeDateKey) {
        StatsCalculator.activeDailyHabitsForDate(state.habits, activeDateKey, state.logSet)
    }
    val activeWeeklyHabits = remember(state.habits, state.logSet, activeWeekKey) {
        StatsCalculator.activeWeeklyHabitsForWeek(state.habits, activeWeekKey, state.logSet)
    }
    val currentWeekPlan = remember(state.weeklyPlans, state.currentWeekKey) {
        state.weeklyPlans.find { it.weekKey == state.currentWeekKey }
    }
    val readyCapsuleCount = remember(state.timeCapsules, state.todayKey) {
        state.timeCapsules.count { !it.opened && state.todayKey >= it.unlockDateKey }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        val isWideTablet = maxWidth >= 820.dp
        val fitsSingleViewport = isWideTablet && maxHeight >= 540.dp

        if (isWideTablet) {
            val containerModifier = if (fitsSingleViewport) {
                Modifier.fillMaxSize()
            } else {
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            }

            Column(
                modifier = containerModifier,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = if (fitsSingleViewport) {
                        Modifier.fillMaxWidth().weight(1f)
                    } else {
                        Modifier.fillMaxWidth().height(580.dp)
                    },
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // COLUMN 1 (LEFT) — GÜNLÜK AKIŞ
                    DailyFlowCard(
                        dayMode = state.panelDayMode,
                        activeDateKey = activeDateKey,
                        activeWeekKey = activeWeekKey,
                        dailyHabits = activeDailyHabits,
                        weeklyHabits = activeWeeklyHabits,
                        logSet = state.logSet,
                        onSetDayMode = onSetDayMode,
                        onToggleDaily = { habitId -> onToggleDailyHabit(activeDateKey, habitId) },
                        onToggleWeekly = { habitId -> onToggleWeeklyHabit(activeWeekKey, habitId) },
                        onOpenFocusTimer = onOpenFocusTimer,
                        compactScrollable = true,
                        modifier = Modifier
                            .weight(0.96f)
                            .fillMaxHeight()
                    )

                    // COLUMN 2 (MIDDLE) — Top GÜNLÜK + Bottom customizable HAFTANIN AMACI
                    Column(
                        modifier = Modifier
                            .weight(1.16f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        JournalPanelCard(
                            state = state,
                            readyCapsuleCount = readyCapsuleCount,
                            onSelectDate = onSelectJournalDate,
                            onShiftDate = onShiftJournalDate,
                            onSave = onSaveJournal,
                            onOpenCreateCapsule = { showCreateCapsuleModal = true },
                            onOpenCapsuleArchive = { onNavigateArchive(ArchiveTab.TIME_CAPSULE, null) },
                            compactScrollable = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.62f)
                        )
                        WeeklyGoalsCard(
                            plan = currentWeekPlan,
                            onToggleGoal = { goalId -> onToggleWeeklyGoal(state.currentWeekKey, goalId) },
                            onOpenEditModal = { showWeeklyGoalModal = true },
                            compactScrollable = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.38f)
                        )
                    }

                    // COLUMN 3 (RIGHT) — İSTATİSTİKLER (YILLIK) + BUGÜNKÜ DURUM + Full-height SON 7 GÜN
                    Column(
                        modifier = Modifier
                            .weight(0.96f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        YearlyStatsCompactCard(
                            pages = yearlyStats.totalPages,
                            words = yearlyStats.totalWords,
                            studyHours = yearlyStats.totalStudyHours,
                            movies = yearlyStats.totalMovies,
                            replayKey = state.animationReplayKey,
                            onMetricClick = { selectedStatModal = it },
                            modifier = Modifier.fillMaxWidth()
                        )
                        StatusRingCard(
                            title = if (state.panelDayMode == PanelDayMode.TODAY) "BUGÜNKÜ DURUM" else "DÜNKÜ DURUM",
                            percentage = dayProgress.percentage,
                            completedCount = dayProgress.completedCount,
                            totalCount = dayProgress.totalCount,
                            currentStreak = currentStreak,
                            replayKey = state.animationReplayKey,
                            compact = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Last7DaysCard(
                            days = last7Days,
                            replayKey = state.animationReplayKey,
                            onDayClick = { selectedDayModalKey = it.dateKey },
                            chartHeight = 140.dp,
                            fillHeight = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }

                // Customizable 50/50 Bottom Strip (exclusively on Panel!)
                CustomizablePanelBottomStrip(
                    state = state,
                    isWide = true,
                    onSelectModule = onSelectStripModule,
                    onSaveQuickNote = onSaveQuickNote,
                    onNavigateArchive = onNavigateArchive,
                    onWordClick = { selectedWordModal = it },
                    onLatinClick = { selectedLatinModal = it },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            // Phone / Portrait single-column smooth scroll
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DailyFlowCard(
                    dayMode = state.panelDayMode,
                    activeDateKey = activeDateKey,
                    activeWeekKey = activeWeekKey,
                    dailyHabits = activeDailyHabits,
                    weeklyHabits = activeWeeklyHabits,
                    logSet = state.logSet,
                    onSetDayMode = onSetDayMode,
                    onToggleDaily = { habitId -> onToggleDailyHabit(activeDateKey, habitId) },
                    onToggleWeekly = { habitId -> onToggleWeeklyHabit(activeWeekKey, habitId) },
                    onOpenFocusTimer = onOpenFocusTimer,
                    compactScrollable = false,
                    modifier = Modifier.fillMaxWidth()
                )

                StatusRingCard(
                    title = if (state.panelDayMode == PanelDayMode.TODAY) "BUGÜNKÜ DURUM" else "DÜNKÜ DURUM",
                    percentage = dayProgress.percentage,
                    completedCount = dayProgress.completedCount,
                    totalCount = dayProgress.totalCount,
                    currentStreak = currentStreak,
                    replayKey = state.animationReplayKey,
                    compact = false,
                    modifier = Modifier.fillMaxWidth()
                )

                JournalPanelCard(
                    state = state,
                    readyCapsuleCount = readyCapsuleCount,
                    onSelectDate = onSelectJournalDate,
                    onShiftDate = onShiftJournalDate,
                    onSave = onSaveJournal,
                    onOpenCreateCapsule = { showCreateCapsuleModal = true },
                    onOpenCapsuleArchive = { onNavigateArchive(ArchiveTab.TIME_CAPSULE, null) },
                    compactScrollable = false,
                    modifier = Modifier.fillMaxWidth()
                )

                WeeklyGoalsCard(
                    plan = currentWeekPlan,
                    onToggleGoal = { goalId -> onToggleWeeklyGoal(state.currentWeekKey, goalId) },
                    onOpenEditModal = { showWeeklyGoalModal = true },
                    compactScrollable = false,
                    modifier = Modifier.fillMaxWidth()
                )

                Last7DaysCard(
                    days = last7Days,
                    replayKey = state.animationReplayKey,
                    onDayClick = { selectedDayModalKey = it.dateKey },
                    chartHeight = 148.dp,
                    fillHeight = false,
                    modifier = Modifier.fillMaxWidth()
                )

                YearlyStatsCompactCard(
                    pages = yearlyStats.totalPages,
                    words = yearlyStats.totalWords,
                    studyHours = yearlyStats.totalStudyHours,
                    movies = yearlyStats.totalMovies,
                    replayKey = state.animationReplayKey,
                    onMetricClick = { selectedStatModal = it },
                    modifier = Modifier.fillMaxWidth()
                )

                CustomizablePanelBottomStrip(
                    state = state,
                    isWide = false,
                    onSelectModule = onSelectStripModule,
                    onSaveQuickNote = onSaveQuickNote,
                    onNavigateArchive = onNavigateArchive,
                    onWordClick = { selectedWordModal = it },
                    onLatinClick = { selectedLatinModal = it },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))
            }
        }
    }

    // Modals
    if (showWeeklyGoalModal) {
        WeeklyGoalsEditorModal(
            weekKey = state.currentWeekKey,
            initialPlan = currentWeekPlan,
            onDismiss = { showWeeklyGoalModal = false },
            onSaveGoals = onSaveWeeklyGoals
        )
    }

    if (showCreateCapsuleModal) {
        CreateTimeCapsuleDialog(
            todayKey = state.todayKey,
            onDismiss = { showCreateCapsuleModal = false },
            onSave = onCreateTimeCapsule
        )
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
            year = currentYear,
            state = state,
            onDismiss = { selectedStatModal = null },
            onNavigateArchive = onNavigateArchive
        )
    }
    selectedWordModal?.let { word ->
        WordDetailModal(
            item = word,
            onDismiss = { selectedWordModal = null },
            onOpenArchive = { onNavigateArchive(ArchiveTab.CONCEPTS, ConceptsSubMode.ENGLISH_WORDS) }
        )
    }
    selectedLatinModal?.let { term ->
        LatinTermDetailModal(
            item = term,
            onDismiss = { selectedLatinModal = null },
            onOpenArchive = { onNavigateArchive(ArchiveTab.CONCEPTS, ConceptsSubMode.LATIN_TERMS) }
        )
    }
}

@Composable
private fun StatusRingCard(
    title: String,
    percentage: Int,
    completedCount: Int,
    totalCount: Int,
    currentStreak: Int,
    replayKey: Int,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    val animatedStreak = rememberAnimatedCounter(currentStreak, replayKey)

    HabitatCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
            color = c.textPrimary
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressRing(
                    percentage = percentage,
                    replayKey = replayKey,
                    ringSize = if (compact) 84.dp else 108.dp,
                    strokeWidth = if (compact) 8.dp else 10.dp
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "$completedCount / $totalCount tamamlandı",
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = c.textMuted
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Outlined.LocalFireDepartment,
                    contentDescription = "Mevcut Seri",
                    tint = c.accent,
                    modifier = Modifier.size(if (compact) 28.dp else 34.dp)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "$animatedStreak Gün Seri",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 15.sp else 17.sp
                    ).tabular(),
                    color = c.textPrimary
                )
                Text(
                    text = "Mevcut Seri",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textMuted
                )
            }
        }
    }
}

@Composable
private fun Last7DaysCard(
    days: List<com.example.data.stats.DayProgress>,
    replayKey: Int,
    onDayClick: (com.example.data.stats.DayProgress) -> Unit,
    chartHeight: androidx.compose.ui.unit.Dp,
    fillHeight: Boolean,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    HabitatCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Text(
            text = "SON 7 GÜN",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
            color = c.textPrimary
        )
        Spacer(Modifier.height(8.dp))
        Last7DaysBarChart(
            days = days,
            replayKey = replayKey,
            chartHeight = chartHeight,
            fillHeight = fillHeight,
            onDayClick = onDayClick,
            modifier = if (fillHeight) Modifier.fillMaxWidth().weight(1f) else Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun DailyFlowCard(
    dayMode: PanelDayMode,
    activeDateKey: String,
    activeWeekKey: String,
    dailyHabits: List<Habit>,
    weeklyHabits: List<Habit>,
    logSet: Set<String>,
    onSetDayMode: (PanelDayMode) -> Unit,
    onToggleDaily: (String) -> Unit,
    onToggleWeekly: (String) -> Unit,
    onOpenFocusTimer: (Habit) -> Unit,
    compactScrollable: Boolean,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    HabitatCard(modifier = modifier, contentPadding = PaddingValues(16.dp)) {
        Text(
            text = "GÜNLÜK AKIŞ",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
            color = c.textPrimary
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "${dailyHabits.size} Günlük • ${weeklyHabits.size} Haftalık",
            style = MaterialTheme.typography.bodySmall.tabular(),
            color = c.textMuted
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(c.bgCardSubtle)
                .border(1.dp, c.border, RoundedCornerShape(24.dp))
                .padding(3.dp)
        ) {
            DaySwitchPill(
                label = "Bugün",
                selected = dayMode == PanelDayMode.TODAY,
                onClick = { onSetDayMode(PanelDayMode.TODAY) },
                modifier = Modifier.weight(1f).testTag("day_switch_today")
            )
            DaySwitchPill(
                label = "Dün",
                selected = dayMode == PanelDayMode.YESTERDAY,
                onClick = { onSetDayMode(PanelDayMode.YESTERDAY) },
                modifier = Modifier.weight(1f).testTag("day_switch_yesterday")
            )
        }

        Spacer(Modifier.height(10.dp))

        val listModifier = if (compactScrollable) {
            Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())
        } else {
            Modifier.fillMaxWidth()
        }

        Column(modifier = listModifier) {
            if (dailyHabits.isEmpty()) {
                Text(
                    text = "Aktif günlük alışkanlık yok. Ayarlar'dan ekleyebilirsiniz.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                    modifier = Modifier.padding(vertical = 10.dp)
                )
            } else {
                dailyHabits.forEach { habit ->
                    val checked = StatsCalculator.isCompleted(logSet, activeDateKey, habit.id)
                    val subtitleDisplay = buildList {
                        if (habit.subLabel.isNotBlank()) add(habit.subLabel)
                        habit.targetMinutes?.let { mins ->
                            if (!habit.subLabel.contains("$mins")) add("$mins dk odak")
                        }
                    }.joinToString(" • ")

                    HabitCheckRow(
                        title = habit.title,
                        subLabel = subtitleDisplay,
                        checked = checked,
                        onClick = { onToggleDaily(habit.id) },
                        onFocusClick = { onOpenFocusTimer(habit) },
                        testTag = "habit_row_${habit.id}"
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = c.border)
            Spacer(Modifier.height(10.dp))

            Text(
                text = "HAFTALIK",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp),
                color = c.textSecondary
            )
            Spacer(Modifier.height(6.dp))

            if (weeklyHabits.isEmpty()) {
                Text(
                    text = "Aktif haftalık alışkanlık yok.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            } else {
                weeklyHabits.forEach { habit ->
                    val checked = StatsCalculator.isCompleted(logSet, activeWeekKey, habit.id)
                    HabitCheckRow(
                        title = habit.title,
                        subLabel = habit.subLabel,
                        checked = checked,
                        onClick = { onToggleWeekly(habit.id) },
                        onFocusClick = null,
                        testTag = "weekly_habit_row_${habit.id}"
                    )
                }
            }
        }
    }
}

@Composable
private fun DaySwitchPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .heightIn(min = 40.dp)
            .clip(shape)
            .background(if (selected) c.bgElevated else c.bgCardSubtle)
            .then(if (selected) Modifier.border(1.2.dp, c.accent, shape) else Modifier)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = c.accent.copy(alpha = 0.2f)),
                onClick = onClick
            )
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = if (selected) c.textPrimary else c.textSecondary
        )
    }
}

@Composable
private fun HabitCheckRow(
    title: String,
    subLabel: String,
    checked: Boolean,
    onClick: () -> Unit,
    onFocusClick: (() -> Unit)?,
    testTag: String
) {
    val c = LocalHabitatColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = c.accent.copy(alpha = 0.16f)),
                onClick = onClick
            )
            .testTag(testTag)
            .padding(start = 4.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HabitatCheckbox(checked = checked, enabled = true)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = if (checked) c.textPrimary else c.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subLabel.isNotBlank()) {
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = c.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (onFocusClick != null) {
            IconButton(
                onClick = onFocusClick,
                modifier = Modifier.testTag("focus_trigger_$testTag")
            ) {
                Icon(
                    imageVector = Icons.Outlined.PlayCircle,
                    contentDescription = "$title odak sayacını aç",
                    tint = if (checked) c.textMuted else c.accent.copy(alpha = 0.85f),
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun YearlyStatsCompactCard(
    pages: Int,
    words: Int,
    studyHours: Int,
    movies: Int,
    replayKey: Int,
    onMetricClick: (StatModalMetric) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    val animPages = rememberAnimatedCounter(pages, replayKey)
    val animWords = rememberAnimatedCounter(words, replayKey)
    val animStudy = rememberAnimatedCounter(studyHours, replayKey)
    val animMovies = rememberAnimatedCounter(movies, replayKey)

    HabitatCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Text(
            text = "İSTATİSTİKLER (YILLIK)",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
            color = c.textPrimary
        )
        Spacer(Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatMiniTile(
                icon = Icons.Outlined.MenuBook,
                valueText = "$animPages Sayfa",
                label = "Okunan Kitap",
                onClick = { onMetricClick(StatModalMetric.PAGES) },
                modifier = Modifier.weight(1f).testTag("stat_pages")
            )
            StatMiniTile(
                icon = Icons.Outlined.Translate,
                valueText = "$animWords Kelime",
                label = "İngilizce Kelime",
                onClick = { onMetricClick(StatModalMetric.WORDS) },
                modifier = Modifier.weight(1f).testTag("stat_words")
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatMiniTile(
                icon = Icons.Outlined.Schedule,
                valueText = "$animStudy Saat Ders",
                label = "Ders Çalışma",
                onClick = { onMetricClick(StatModalMetric.STUDY) },
                modifier = Modifier.weight(1f).testTag("stat_study")
            )
            StatMiniTile(
                icon = Icons.Outlined.LocalMovies,
                valueText = "$animMovies Film",
                label = "İzlenen Film",
                onClick = { onMetricClick(StatModalMetric.MOVIES) },
                modifier = Modifier.weight(1f).testTag("stat_movies")
            )
        }
    }
}

@Composable
private fun StatMiniTile(
    icon: ImageVector,
    valueText: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    Surface(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = c.accent.copy(alpha = 0.2f)),
                onClick = onClick
            ),
        shape = RoundedCornerShape(8.dp),
        color = c.bgCardSubtle,
        border = BorderStroke(1.dp, c.border)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = c.accent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.height(4.dp))
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold).tabular(),
                color = c.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = c.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Freely customizable HAFTANIN AMACI card (Pazar Değerlendirmesi removed per user request).
 * Users can check off goals inline or open the modal to add/edit/delete unlimited custom items.
 */
@Composable
private fun WeeklyGoalsCard(
    plan: WeeklyPlanItem?,
    onToggleGoal: (String) -> Unit,
    onOpenEditModal: () -> Unit,
    compactScrollable: Boolean = false,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    val goals = remember(plan) { plan?.resolvedGoals().orEmpty() }
    val doneCount = goals.count { it.completed }

    HabitatCard(
        modifier = modifier.testTag("weekly_goals_card"),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onOpenEditModal)
                    .padding(vertical = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.PushPin,
                    contentDescription = null,
                    tint = c.accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "HAFTANIN AMACI",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                    color = c.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (goals.isNotEmpty()) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "$doneCount/${goals.size}",
                        style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.SemiBold),
                        color = c.accent
                    )
                }
            }
            IconButton(
                onClick = onOpenEditModal,
                modifier = Modifier.testTag("edit_weekly_goals_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Haftanın amacını özelleştir",
                    tint = c.textSecondary,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        val listModifier = if (compactScrollable) {
            Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
        } else {
            Modifier.fillMaxWidth()
        }

        Column(
            modifier = listModifier,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (goals.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(c.bgCardSubtle)
                        .border(1.dp, c.border, RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenEditModal)
                        .padding(horizontal = 12.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "Bu hafta için henüz amaç eklenmedi. Kendi hedeflerini eklemek için dokun...",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted
                    )
                }
            } else {
                goals.forEach { goal ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (goal.completed) c.accentTint.copy(alpha = 0.45f) else c.bgCardSubtle)
                            .border(1.dp, if (goal.completed) c.accent.copy(alpha = 0.4f) else c.border, RoundedCornerShape(8.dp))
                            .clickable { onToggleGoal(goal.id) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HabitatCheckbox(checked = goal.completed, enabled = true)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = buildAnnotatedString {
                                if (goal.label.isNotBlank()) {
                                    withStyle(
                                        SpanStyle(
                                            color = if (goal.completed) c.textMuted else c.accent,
                                            fontWeight = FontWeight.SemiBold,
                                            textDecoration = if (goal.completed) TextDecoration.LineThrough else null
                                        )
                                    ) {
                                        append("${goal.label}: ")
                                    }
                                }
                                withStyle(
                                    SpanStyle(
                                        color = if (goal.completed) c.textMuted else c.textPrimary,
                                        textDecoration = if (goal.completed) TextDecoration.LineThrough else null
                                    )
                                ) {
                                    append(goal.value.ifBlank { goal.label })
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JournalPanelCard(
    state: HabitatUiState,
    readyCapsuleCount: Int,
    onSelectDate: (String) -> Unit,
    onShiftDate: (Int) -> Unit,
    onSave: (String, String) -> Unit,
    onOpenCreateCapsule: () -> Unit,
    onOpenCapsuleArchive: () -> Unit,
    compactScrollable: Boolean = false,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    val selectedDate = state.journalDateKey
    val todayKey = state.todayKey
    val yesterdayKey = remember(todayKey) { DateUtils.yesterdayKey(todayKey) }
    val isEditable = DateUtils.isEditableDate(selectedDate, todayKey)

    val journalMap = remember(state.journals) { state.journals.associateBy { it.dateKey } }
    val savedText = journalMap[selectedDate]?.content.orEmpty()
    val hasTodayJournal = !journalMap[todayKey]?.content.isNullOrBlank()
    val hasYesterdayJournal = !journalMap[yesterdayKey]?.content.isNullOrBlank()

    var draft by remember(selectedDate, savedText) { mutableStateOf(savedText) }
    var isEditing by remember(selectedDate) { mutableStateOf(false) }

    LaunchedEffect(selectedDate, savedText) {
        draft = savedText
        if (!isEditable) isEditing = false
    }

    HabitatCard(modifier = modifier, contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Edit, contentDescription = null, tint = c.accent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "GÜNLÜK",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                    color = c.textPrimary
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (readyCapsuleCount > 0) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onOpenCapsuleArchive),
                        shape = RoundedCornerShape(999.dp),
                        color = c.accentTint,
                        border = BorderStroke(1.dp, c.accent)
                    ) {
                        Text(
                            text = "$readyCapsuleCount Kapsül Hazır",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = c.accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                }
                IconButton(
                    onClick = onOpenCreateCapsule,
                    modifier = Modifier.testTag("panel_quick_capsule_btn")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.HourglassTop,
                        contentDescription = "Geleceğe Zaman Kapsülü Bırak",
                        tint = c.accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SmallNavIconBox(
                icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Önceki gün",
                enabled = true,
                onClick = { onShiftDate(-1) },
                modifier = Modifier.testTag("journal_prev_day")
            )

            if (selectedDate != todayKey && selectedDate != yesterdayKey) {
                val hasHistEntry = !journalMap[selectedDate]?.content.isNullOrBlank()
                JournalDateChip(
                    label = DateUtils.formatShortDateTr(selectedDate),
                    selected = true,
                    hasEntryDot = hasHistEntry,
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )
                JournalDateChip(
                    label = "Bugün",
                    selected = false,
                    hasEntryDot = hasTodayJournal,
                    onClick = { onSelectDate(todayKey) },
                    modifier = Modifier.weight(0.75f)
                )
            } else {
                JournalDateChip(
                    label = "${DateUtils.formatShortDateTr(yesterdayKey)} (Dün)",
                    selected = selectedDate == yesterdayKey,
                    hasEntryDot = hasYesterdayJournal,
                    onClick = { onSelectDate(yesterdayKey) },
                    modifier = Modifier.weight(1f).testTag("journal_chip_yesterday")
                )
                JournalDateChip(
                    label = "${DateUtils.formatShortDateTr(todayKey)} (Bugün)",
                    selected = selectedDate == todayKey,
                    hasEntryDot = hasTodayJournal,
                    onClick = { onSelectDate(todayKey) },
                    modifier = Modifier.weight(1f).testTag("journal_chip_today")
                )
            }

            SmallNavIconBox(
                icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Sonraki gün",
                enabled = selectedDate < todayKey,
                onClick = { onShiftDate(1) },
                modifier = Modifier.testTag("journal_next_day")
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(if (isEditable) c.accent else c.textMuted)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (isEditable) {
                    "Dün ve bugün düzenlenebilir • Geçmiş günler salt okunur"
                } else {
                    "Salt okunur geçmiş kayıt (${DateUtils.formatFullDateTr(selectedDate)})"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = c.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.height(10.dp))

        val boxSizeModifier = if (compactScrollable) {
            Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp)
                .weight(1f, fill = false)
        } else {
            Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp)
        }

        Box(
            modifier = boxSizeModifier
                .clip(RoundedCornerShape(10.dp))
                .background(c.bgInput)
                .border(1.dp, if (isEditing && isEditable) c.accent else c.border, RoundedCornerShape(10.dp))
                .clickable(enabled = isEditable && !isEditing) { isEditing = true }
                .padding(12.dp)
        ) {
            if (isEditable && isEditing) {
                BasicTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = c.textPrimary,
                        lineHeight = 20.sp
                    ),
                    cursorBrush = SolidColor(c.accent),
                    modifier = Modifier.fillMaxWidth().testTag("journal_input"),
                    decorationBox = { innerTextField ->
                        if (draft.isEmpty()) {
                            Text("Günün özetini yaz...", style = MaterialTheme.typography.bodyMedium, color = c.textMuted)
                        }
                        innerTextField()
                    }
                )
            } else {
                Text(
                    text = draft.ifBlank {
                        if (isEditable) "Henüz not eklenmedi. Düzenle butonuna basarak yazabilirsiniz."
                        else "Bu tarih için günlük yazısı bulunmuyor."
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                    color = if (draft.isBlank()) c.textMuted else c.textPrimary,
                    modifier = if (compactScrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier
                )
            }
        }

        if (isEditable) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { isEditing = !isEditing }
                        .testTag("journal_edit_button"),
                    shape = RoundedCornerShape(8.dp),
                    color = c.bgCardSubtle,
                    border = BorderStroke(1.dp, if (isEditing) c.borderStrong else c.border)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = null, tint = c.accent, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isEditing) "İptal" else "Düzenle", style = MaterialTheme.typography.labelMedium, color = c.textPrimary)
                    }
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            onSave(selectedDate, draft)
                            isEditing = false
                        }
                        .testTag("journal_save_button"),
                    shape = RoundedCornerShape(8.dp),
                    color = c.accent
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = c.onAccent, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Kaydet",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = c.onAccent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallNavIconBox(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(34.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(c.bgCardSubtle)
            .border(1.dp, c.border, RoundedCornerShape(7.dp))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) c.textSecondary else c.textMuted.copy(alpha = 0.35f),
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun JournalDateChip(
    label: String,
    selected: Boolean,
    hasEntryDot: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    val shape = RoundedCornerShape(7.dp)
    Box(
        modifier = modifier
            .heightIn(min = 34.dp)
            .clip(shape)
            .background(if (selected) c.bgElevated else c.bgCardSubtle)
            .border(1.dp, if (selected) c.borderStrong else c.border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize = 11.sp
                ).tabular(),
                color = if (selected) c.textPrimary else c.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (hasEntryDot) {
                Spacer(Modifier.width(5.dp))
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(c.accent))
            }
        }
    }
}
