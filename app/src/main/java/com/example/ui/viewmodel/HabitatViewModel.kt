package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.backup.HabitatBackupSerializer
import com.example.data.demo.DemoDataGenerator
import com.example.data.local.HabitatDatabase
import com.example.data.model.AppAccentColor
import com.example.data.model.AppBackgroundTheme
import com.example.data.model.BodyMeasurement
import com.example.data.model.BookItem
import com.example.data.model.BookStatus
import com.example.data.model.BottomStripModule
import com.example.data.model.EnglishWordItem
import com.example.data.model.Habit
import com.example.data.model.HabitFrequency
import com.example.data.model.HabitLog
import com.example.data.model.HabitatSnapshot
import com.example.data.model.JournalEntry
import com.example.data.model.LatinTermItem
import com.example.data.model.MediaStatus
import com.example.data.model.MediaType
import com.example.data.model.MetricGroup
import com.example.data.model.MovieItem
import com.example.data.model.ProductivityTag
import com.example.data.model.TimeCapsuleItem
import com.example.data.model.UiPrefs
import com.example.data.model.UserProfile
import com.example.data.model.WeeklyGoalEntry
import com.example.data.model.WeeklyPlanItem
import com.example.data.repository.HabitatRepository
import com.example.data.stats.GamificationCalculator
import com.example.data.stats.GamificationState
import com.example.data.stats.StatsCalculator
import com.example.util.DateUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.ceil

enum class MainTab(val labelTr: String, val compactLabelTr: String) {
    PANEL("Panel", "Panel"),
    ANALIZ("Analiz", "Analiz"),
    ARSIV("Arşiv & Kültür", "Arşiv"),
    PROFIL("Profil & Ölçüler", "Profil"),
    BASARIMLAR("Başarımlar", "Rozet"),
    AYARLAR("Ayarlar", "Ayarlar")
}

enum class ArchiveTab(val labelTr: String) {
    BOOKS("Kitaplar"),
    MOVIES("Filmler & Diziler"),
    CONCEPTS("Kelimeler & Terimler"),
    WEEKLY_PLAN("Haftalık Plan Arşivi"),
    JOURNAL("Günlük Arşivi"),
    TIME_CAPSULE("Zaman Kapsülü")
}

enum class ConceptsSubMode(val labelTr: String) {
    ENGLISH_WORDS("İngilizce Kelimeler"),
    LATIN_TERMS("Latince Terimler")
}

enum class PanelDayMode {
    TODAY,
    YESTERDAY
}

enum class StatModalMetric(val titleTr: String) {
    PAGES("Okunan Kitap (Sayfa)"),
    WORDS("İngilizce Kelime"),
    STUDY("Ders Çalışma (Saat)"),
    MOVIES("İzlenen Film"),
    WORKOUT("Spor / Yürüyüş (Dk)"),
    LATIN("Latince Terimler"),
    JOURNALS("Günlük Kayıtları")
}

data class FocusTimerState(
    val habitId: String? = null,
    val habitTitle: String = "",
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val isOpen: Boolean = false,
    val isMinimized: Boolean = false,
    val autoCheckHabit: Boolean = true,
    val completedBanner: Boolean = false,
    val endTimeMillis: Long? = null
) {
    val progressFraction: Float
        get() = if (totalSeconds <= 0) 0f else (1f - (remainingSeconds.toFloat() / totalSeconds.toFloat())).coerceIn(0f, 1f)
}

data class HabitatUiState(
    val todayKey: String = DateUtils.todayKey(),
    val activeTab: MainTab = MainTab.PANEL,
    val archiveTab: ArchiveTab = ArchiveTab.BOOKS,
    val conceptsSubMode: ConceptsSubMode = ConceptsSubMode.ENGLISH_WORDS,
    val panelDayMode: PanelDayMode = PanelDayMode.TODAY,
    val journalDateKey: String = DateUtils.todayKey(),
    val selectedAnalizYear: Int = DateUtils.currentYear(),
    val selectedAnalizMonth: Int = DateUtils.currentMonth1Based(),
    val selectedPlanWeekKey: String = DateUtils.getIsoWeekKey(DateUtils.todayKey()),
    val animationReplayKey: Int = 1,
    val habits: List<Habit> = emptyList(),
    val logs: List<HabitLog> = emptyList(),
    val logSet: Set<String> = emptySet(),
    val journals: List<JournalEntry> = emptyList(),
    val books: List<BookItem> = emptyList(),
    val movies: List<MovieItem> = emptyList(),
    val words: List<EnglishWordItem> = emptyList(),
    val latinTerms: List<LatinTermItem> = emptyList(),
    val weeklyPlans: List<WeeklyPlanItem> = emptyList(),
    val timeCapsules: List<TimeCapsuleItem> = emptyList(),
    val profile: UserProfile = DemoDataGenerator.defaultProfile(),
    val measurements: List<BodyMeasurement> = emptyList(),
    val uiPrefs: UiPrefs = UiPrefs(),
    val gamification: GamificationState = GamificationCalculator.compute(
        emptyList(), emptyList(), emptyList(), emptyList(), emptyList(),
        emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), 0
    ),
    val toastMessage: String? = null,
    val pendingImportSnapshot: HabitatSnapshot? = null
) {
    val activePanelDateKey: String
        get() = if (panelDayMode == PanelDayMode.TODAY) todayKey else DateUtils.yesterdayKey(todayKey)

    val activePanelWeekKey: String
        get() = DateUtils.getIsoWeekKey(activePanelDateKey)

    val currentWeekKey: String
        get() = DateUtils.getIsoWeekKey(todayKey)

    val hasMeaningfulUserData: Boolean
        get() = logs.isNotEmpty() ||
            journals.isNotEmpty() ||
            books.isNotEmpty() ||
            movies.isNotEmpty() ||
            words.isNotEmpty() ||
            latinTerms.isNotEmpty() ||
            timeCapsules.isNotEmpty() ||
            measurements.isNotEmpty() ||
            weeklyPlans.any { !it.isEmpty || it.hasSundayReview }
}

private data class NavUiSlice(
    val todayKey: String = DateUtils.todayKey(),
    val activeTab: MainTab = MainTab.PANEL,
    val archiveTab: ArchiveTab = ArchiveTab.BOOKS,
    val conceptsSubMode: ConceptsSubMode = ConceptsSubMode.ENGLISH_WORDS,
    val panelDayMode: PanelDayMode = PanelDayMode.TODAY,
    val journalDateKey: String = DateUtils.todayKey(),
    val selectedAnalizYear: Int = DateUtils.currentYear(),
    val selectedAnalizMonth: Int = DateUtils.currentMonth1Based(),
    val selectedPlanWeekKey: String = DateUtils.getIsoWeekKey(DateUtils.todayKey()),
    val animationReplayKey: Int = 1,
    val toastMessage: String? = null,
    val pendingImportSnapshot: HabitatSnapshot? = null
)

private data class CoreDataSlice(
    val habits: List<Habit>,
    val logs: List<HabitLog>,
    val journals: List<JournalEntry>,
    val weeklyPlans: List<WeeklyPlanItem>,
    val uiPrefs: UiPrefs
)

private data class ArchiveDataSlice(
    val books: List<BookItem>,
    val movies: List<MovieItem>,
    val words: List<EnglishWordItem>,
    val latinTerms: List<LatinTermItem>,
    val timeCapsules: List<TimeCapsuleItem>
)

private data class ProfileDataSlice(
    val profile: UserProfile,
    val measurements: List<BodyMeasurement>
)

class HabitatViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = HabitatRepository(HabitatDatabase.getInstance(application).habitatDao())
    private val navState = MutableStateFlow(NavUiSlice())

    private val _focusTimer = MutableStateFlow(FocusTimerState())
    val focusTimer: StateFlow<FocusTimerState> = _focusTimer.asStateFlow()
    private var focusTimerJob: Job? = null

    private val coreFlow = combine(
        repository.habits,
        repository.logs,
        repository.journals,
        repository.weeklyPlans,
        repository.uiPrefs
    ) { habits, logs, journals, plans, prefs ->
        CoreDataSlice(habits, logs, journals, plans, prefs)
    }

    private val archiveFlow = combine(
        repository.books,
        repository.movies,
        repository.words,
        repository.latinTerms,
        repository.timeCapsules
    ) { books, movies, words, latinTerms, timeCapsules ->
        ArchiveDataSlice(books, movies, words, latinTerms, timeCapsules)
    }

    private val profileFlow = combine(
        repository.profile,
        repository.measurements
    ) { profile, measurements ->
        ProfileDataSlice(profile, measurements)
    }

    val uiState: StateFlow<HabitatUiState> = combine(
        navState,
        coreFlow,
        archiveFlow,
        profileFlow
    ) { nav, core, archive, prof ->
        val gamification = GamificationCalculator.compute(
            habits = core.habits,
            logs = core.logs,
            journals = core.journals,
            books = archive.books,
            movies = archive.movies,
            words = archive.words,
            latinTerms = archive.latinTerms,
            weeklyPlans = core.weeklyPlans,
            measurements = prof.measurements,
            timeCapsules = archive.timeCapsules,
            flashcardBonusXp = core.uiPrefs.flashcardBonusXp
        )
        HabitatUiState(
            todayKey = nav.todayKey,
            activeTab = nav.activeTab,
            archiveTab = nav.archiveTab,
            conceptsSubMode = nav.conceptsSubMode,
            panelDayMode = nav.panelDayMode,
            journalDateKey = nav.journalDateKey,
            selectedAnalizYear = nav.selectedAnalizYear,
            selectedAnalizMonth = nav.selectedAnalizMonth,
            selectedPlanWeekKey = nav.selectedPlanWeekKey,
            animationReplayKey = nav.animationReplayKey,
            habits = core.habits,
            logs = core.logs,
            logSet = StatsCalculator.buildLogSet(core.logs),
            journals = core.journals,
            books = archive.books,
            movies = archive.movies,
            words = archive.words,
            latinTerms = archive.latinTerms,
            weeklyPlans = core.weeklyPlans,
            timeCapsules = archive.timeCapsules,
            profile = prof.profile,
            measurements = prof.measurements,
            uiPrefs = core.uiPrefs,
            gamification = gamification,
            toastMessage = nav.toastMessage,
            pendingImportSnapshot = nav.pendingImportSnapshot
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HabitatUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized(DateUtils.todayKey())
        }
        viewModelScope.launch {
            while (isActive) {
                delay(30_000L)
                refreshCurrentDateIfChanged()
            }
        }
    }

    fun refreshCurrentDateIfChanged() {
        val nowKey = DateUtils.todayKey()
        navState.update { current ->
            if (current.todayKey == nowKey) {
                current
            } else {
                val oldToday = current.todayKey
                val newJournalDate = if (current.journalDateKey == oldToday) nowKey else current.journalDateKey
                val newPlanWeek = if (current.selectedPlanWeekKey == DateUtils.getIsoWeekKey(oldToday)) {
                    DateUtils.getIsoWeekKey(nowKey)
                } else {
                    current.selectedPlanWeekKey
                }
                current.copy(
                    todayKey = nowKey,
                    journalDateKey = newJournalDate,
                    selectedPlanWeekKey = newPlanWeek,
                    selectedAnalizYear = DateUtils.currentYear(nowKey),
                    selectedAnalizMonth = DateUtils.currentMonth1Based(nowKey)
                )
            }
        }
    }

    fun selectTab(tab: MainTab) {
        navState.update { current ->
            val shouldReplay = tab == MainTab.PANEL || tab == MainTab.ANALIZ
            current.copy(
                activeTab = tab,
                animationReplayKey = if (shouldReplay) current.animationReplayKey + 1 else current.animationReplayKey
            )
        }
    }

    fun navigateToArchive(subTab: ArchiveTab, conceptsMode: ConceptsSubMode? = null) {
        navState.update { current ->
            current.copy(
                activeTab = MainTab.ARSIV,
                archiveTab = subTab,
                conceptsSubMode = conceptsMode ?: current.conceptsSubMode
            )
        }
    }

    fun selectArchiveTab(subTab: ArchiveTab) {
        navState.update { it.copy(archiveTab = subTab) }
    }

    fun selectConceptsSubMode(mode: ConceptsSubMode) {
        navState.update { it.copy(conceptsSubMode = mode) }
    }

    fun replayAnimations() {
        navState.update { it.copy(animationReplayKey = it.animationReplayKey + 1) }
    }

    fun toggleSidebarCollapsed() {
        val current = uiState.value.uiPrefs.sidebarCollapsed
        viewModelScope.launch { repository.setSidebarCollapsed(!current) }
    }

    fun setBackgroundTheme(theme: AppBackgroundTheme) {
        viewModelScope.launch { repository.setBackgroundTheme(theme) }
    }

    fun setAccentColor(accent: AppAccentColor) {
        viewModelScope.launch { repository.setAccentColor(accent) }
    }

    fun setStripModule(isLeft: Boolean, module: BottomStripModule) {
        viewModelScope.launch { repository.setStripModule(isLeft, module) }
    }

    fun saveQuickNote(isLeft: Boolean, text: String) {
        viewModelScope.launch {
            repository.setQuickNote(isLeft, text.trim())
            showToast("Hızlı not kaydedildi")
        }
    }

    fun saveYearlyCultureGoals(bookGoal: Int, movieGoal: Int) {
        viewModelScope.launch {
            repository.setYearlyCultureGoals(bookGoal, movieGoal)
            showToast("Yıllık hedefler güncellendi")
        }
    }

    fun setPanelDayMode(mode: PanelDayMode) {
        navState.update { it.copy(panelDayMode = mode) }
    }

    fun setJournalDateKey(dateKey: String) {
        val today = navState.value.todayKey
        val clamped = if (dateKey > today) today else dateKey
        navState.update { it.copy(journalDateKey = clamped) }
    }

    fun shiftJournalDate(deltaDays: Int) {
        val next = DateUtils.addDays(navState.value.journalDateKey, deltaDays)
        setJournalDateKey(next)
    }

    fun selectAnalizYear(year: Int) {
        navState.update { it.copy(selectedAnalizYear = year, animationReplayKey = it.animationReplayKey + 1) }
    }

    fun selectAnalizMonth(month1Based: Int) {
        navState.update {
            it.copy(
                selectedAnalizMonth = month1Based.coerceIn(1, 12),
                animationReplayKey = it.animationReplayKey + 1
            )
        }
    }

    fun selectPlanWeekKey(weekKey: String) {
        navState.update { it.copy(selectedPlanWeekKey = weekKey) }
    }

    fun clearToast() {
        navState.update { it.copy(toastMessage = null) }
    }

    private fun showToast(message: String) {
        navState.update { it.copy(toastMessage = message) }
    }

    // --- Focus Timer (Drift-Free Timestamp Countdown) ---
    fun openFocusTimer(habit: Habit) {
        val current = _focusTimer.value
        if (current.habitId == habit.id && (current.isRunning || current.isMinimized)) {
            _focusTimer.update { it.copy(isOpen = true, isMinimized = false) }
            return
        }
        focusTimerJob?.cancel()
        val defaultMin = (habit.targetMinutes ?: inferDefaultFocusMinutes(habit)).coerceIn(1, 240)
        val totalSec = defaultMin * 60
        _focusTimer.value = FocusTimerState(
            habitId = habit.id,
            habitTitle = habit.title,
            totalSeconds = totalSec,
            remainingSeconds = totalSec,
            isRunning = false,
            isOpen = true,
            isMinimized = false,
            autoCheckHabit = true,
            completedBanner = false,
            endTimeMillis = null
        )
    }

    private fun inferDefaultFocusMinutes(habit: Habit): Int {
        return when (habit.metricGroup) {
            MetricGroup.STUDY -> (habit.countPerTick.coerceAtLeast(1) * 60).coerceAtMost(90)
            MetricGroup.WORKOUT -> habit.countPerTick.coerceIn(15, 90)
            MetricGroup.PAGES -> 25
            MetricGroup.WORDS -> 15
            else -> 25
        }
    }

    fun setFocusTimerMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(1, 240)
        focusTimerJob?.cancel()
        val totalSec = clamped * 60
        _focusTimer.update {
            it.copy(
                totalSeconds = totalSec,
                remainingSeconds = totalSec,
                isRunning = false,
                completedBanner = false,
                endTimeMillis = null
            )
        }
    }

    fun toggleFocusTimerRunning() {
        val cur = _focusTimer.value
        if (cur.isRunning) {
            // Pause: capture exact remaining seconds
            focusTimerJob?.cancel()
            val rem = cur.endTimeMillis?.let { end ->
                ceil(((end - System.currentTimeMillis()).coerceAtLeast(0L)) / 1000.0).toInt()
            } ?: cur.remainingSeconds
            _focusTimer.update {
                it.copy(
                    isRunning = false,
                    remainingSeconds = rem,
                    endTimeMillis = null
                )
            }
        } else {
            val startRem = if (cur.remainingSeconds <= 0) cur.totalSeconds else cur.remainingSeconds
            val endAt = System.currentTimeMillis() + startRem * 1000L
            _focusTimer.update {
                it.copy(
                    isRunning = true,
                    remainingSeconds = startRem,
                    completedBanner = false,
                    endTimeMillis = endAt
                )
            }
            startFocusTicker()
        }
    }

    private fun startFocusTicker() {
        focusTimerJob?.cancel()
        focusTimerJob = viewModelScope.launch {
            while (isActive) {
                val cur = _focusTimer.value
                val endAt = cur.endTimeMillis
                if (!cur.isRunning || endAt == null) break
                val remMillis = endAt - System.currentTimeMillis()
                if (remMillis <= 0L) {
                    _focusTimer.update {
                        it.copy(
                            remainingSeconds = 0,
                            isRunning = false,
                            endTimeMillis = null,
                            completedBanner = true,
                            isOpen = true,
                            isMinimized = false
                        )
                    }
                    onFocusTimerFinished(cur.habitId, cur.habitTitle, cur.autoCheckHabit)
                    break
                } else {
                    val remSec = ceil(remMillis / 1000.0).toInt()
                    if (remSec != cur.remainingSeconds) {
                        _focusTimer.update { it.copy(remainingSeconds = remSec) }
                    }
                }
                delay(250L)
            }
        }
    }

    private fun onFocusTimerFinished(habitId: String?, habitTitle: String, autoCheck: Boolean) {
        if (autoCheck && habitId != null) {
            val today = uiState.value.todayKey
            viewModelScope.launch {
                repository.markHabitCompleted(today, habitId)
                showToast("Odak tamamlandı! \"$habitTitle\" işaretlendi")
            }
        } else {
            showToast("Odak süresi tamamlandı!")
        }
    }

    fun resetFocusTimer() {
        focusTimerJob?.cancel()
        _focusTimer.update {
            it.copy(
                remainingSeconds = it.totalSeconds,
                isRunning = false,
                completedBanner = false,
                endTimeMillis = null
            )
        }
    }

    fun setFocusAutoCheck(enabled: Boolean) {
        _focusTimer.update { it.copy(autoCheckHabit = enabled) }
    }

    fun minimizeFocusTimer() {
        _focusTimer.update { it.copy(isOpen = false, isMinimized = true) }
    }

    fun expandFocusTimer() {
        _focusTimer.update { it.copy(isOpen = true, isMinimized = false) }
    }

    fun closeFocusTimer() {
        focusTimerJob?.cancel()
        _focusTimer.value = FocusTimerState()
    }

    // --- Habit Logs (Enforces 1-day history lock strictly) ---
    fun toggleDailyHabit(dateKey: String, habitId: String) {
        val state = uiState.value
        if (!DateUtils.isEditableDate(dateKey, state.todayKey)) {
            showToast("Geçmiş günler salt okunurdur")
            return
        }
        val currentlyCompleted = StatsCalculator.isCompleted(state.logSet, dateKey, habitId)
        viewModelScope.launch {
            repository.toggleHabitLog(dateKey, habitId, currentlyCompleted)
        }
    }

    fun toggleWeeklyHabit(weekKey: String, habitId: String) {
        val state = uiState.value
        if (!DateUtils.isEditableWeek(weekKey, state.todayKey)) {
            showToast("Geçmiş haftalar salt okunurdur")
            return
        }
        val currentlyCompleted = StatsCalculator.isCompleted(state.logSet, weekKey, habitId)
        viewModelScope.launch {
            repository.toggleHabitLog(weekKey, habitId, currentlyCompleted)
        }
    }

    // --- Journal (Enforces 1-day history lock strictly) ---
    fun saveJournal(dateKey: String, content: String) {
        val today = uiState.value.todayKey
        if (!DateUtils.isEditableDate(dateKey, today)) {
            showToast("Geçmiş günler salt okunurdur")
            return
        }
        viewModelScope.launch {
            repository.saveJournal(dateKey, content)
            showToast("Günlük kaydedildi")
        }
    }

    // --- Habit Management ---
    fun addHabit(
        title: String,
        frequency: HabitFrequency,
        subLabel: String,
        countPerTick: Int,
        unit: String,
        metricGroup: MetricGroup,
        targetMinutes: Int? = null
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val state = uiState.value
        val maxOrder = state.habits.maxOfOrNull { it.sortOrder } ?: -1
        val newHabit = Habit(
            id = "habit_${UUID.randomUUID().toString().take(8)}",
            title = cleanTitle,
            frequency = frequency,
            subLabel = subLabel.trim(),
            countPerTick = countPerTick.coerceAtLeast(0),
            unit = unit.trim(),
            metricGroup = metricGroup,
            sortOrder = maxOrder + 1,
            createdAt = state.todayKey,
            archived = false,
            archivedAt = null,
            targetMinutes = targetMinutes?.takeIf { it > 0 }?.coerceIn(1, 240)
        )
        viewModelScope.launch {
            repository.upsertHabit(newHabit)
            showToast("Alışkanlık eklendi")
        }
    }

    fun updateHabit(habit: Habit) {
        viewModelScope.launch {
            repository.upsertHabit(habit)
            showToast("Alışkanlık güncellendi")
        }
    }

    fun archiveHabit(habit: Habit) {
        val today = uiState.value.todayKey
        viewModelScope.launch {
            repository.upsertHabit(habit.copy(archived = true, archivedAt = today))
            showToast("Alışkanlık arşivlendi")
        }
    }

    fun restoreHabit(habit: Habit) {
        viewModelScope.launch {
            repository.upsertHabit(habit.copy(archived = false, archivedAt = null))
            showToast("Alışkanlık geri yüklendi")
        }
    }

    fun moveHabitOrder(habit: Habit, moveUp: Boolean) {
        val sameFreqActive = uiState.value.habits
            .filter { !it.archived && it.frequency == habit.frequency }
            .sortedBy { it.sortOrder }
        val index = sameFreqActive.indexOfFirst { it.id == habit.id }
        if (index == -1) return
        val targetIndex = if (moveUp) index - 1 else index + 1
        if (targetIndex !in sameFreqActive.indices) return

        val reordered = sameFreqActive.toMutableList()
        val item = reordered.removeAt(index)
        reordered.add(targetIndex, item)
        val baseOffset = if (habit.frequency == HabitFrequency.DAILY) 0 else 100
        val updated = reordered.mapIndexed { idx, h -> h.copy(sortOrder = baseOffset + idx) }
        viewModelScope.launch { repository.upsertHabits(updated) }
    }

    // --- Profile & Body Measurements ---
    fun saveProfile(
        name: String,
        age: Int?,
        heightCm: Int?,
        currentWeightKg: Float?,
        targetWeightKg: Float?,
        motto: String
    ) {
        val current = uiState.value.profile
        val updated = current.copy(
            name = name.trim().ifBlank { "Sinan K." },
            age = age?.coerceIn(5, 120),
            heightCm = heightCm?.coerceIn(80, 250),
            currentWeightKg = currentWeightKg?.coerceIn(20f, 350f),
            targetWeightKg = targetWeightKg?.coerceIn(20f, 350f),
            motto = motto.trim()
        )
        viewModelScope.launch {
            repository.upsertProfile(updated)
            showToast("Profil güncellendi")
        }
    }

    fun updateProfileAvatar(base64: String) {
        val current = uiState.value.profile
        viewModelScope.launch {
            repository.upsertProfile(current.copy(avatarBase64 = base64))
            showToast(if (base64.isEmpty()) "Profil fotoğrafı kaldırıldı" else "Profil fotoğrafı güncellendi")
        }
    }

    fun saveBodyMeasurement(
        existingId: String?,
        dateKey: String,
        weightKg: Float?,
        waistCm: Float?,
        leftArmCm: Float?,
        rightArmCm: Float?,
        chestCm: Float?,
        hipCm: Float?,
        bodyFatPercent: Float?,
        note: String
    ) {
        val existing = existingId?.let { id -> uiState.value.measurements.find { it.id == id } }
        val item = BodyMeasurement(
            id = existing?.id ?: "meas_${UUID.randomUUID().toString().take(8)}",
            dateKey = dateKey.ifBlank { uiState.value.todayKey },
            weightKg = weightKg,
            waistCm = waistCm,
            leftArmCm = leftArmCm,
            rightArmCm = rightArmCm,
            chestCm = chestCm,
            hipCm = hipCm,
            bodyFatPercent = bodyFatPercent,
            note = note.trim(),
            createdAt = existing?.createdAt ?: System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.upsertMeasurement(item)
            showToast(if (existing == null) "Ölçüm eklendi" else "Ölçüm güncellendi")
        }
    }

    fun deleteBodyMeasurement(id: String) {
        viewModelScope.launch {
            repository.deleteMeasurement(id)
            showToast("Ölçüm silindi")
        }
    }

    // --- Archive & Culture CRUD ---
    fun saveBook(
        existingId: String?,
        title: String,
        author: String,
        totalPages: Int,
        readPages: Int,
        status: BookStatus,
        note: String,
        rating: Float? = null,
        genre: String = "",
        finishedDate: String = "",
        coverBase64: String = ""
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val existing = existingId?.let { id -> uiState.value.books.find { it.id == id } }
        val resolvedFinishedDate = when {
            finishedDate.isNotBlank() -> finishedDate.trim()
            status == BookStatus.FINISHED -> uiState.value.todayKey
            else -> ""
        }
        val item = BookItem(
            id = existing?.id ?: "book_${UUID.randomUUID().toString().take(8)}",
            title = cleanTitle,
            author = author.trim(),
            totalPages = totalPages.coerceAtLeast(0),
            readPages = if (status == BookStatus.FINISHED && totalPages > 0) totalPages else readPages.coerceAtLeast(0),
            status = status,
            note = note.trim(),
            rating = rating?.coerceIn(0.5f, 5.0f),
            genre = genre.trim(),
            finishedDate = resolvedFinishedDate,
            coverBase64 = coverBase64,
            createdAt = existing?.createdAt ?: System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.upsertBook(item)
            showToast(if (existing == null) "Kitap eklendi" else "Kitap güncellendi")
        }
    }

    fun deleteBook(id: String) {
        viewModelScope.launch {
            repository.deleteBook(id)
            showToast("Kitap silindi")
        }
    }

    fun saveMovie(
        existingId: String?,
        title: String,
        director: String,
        mediaType: MediaType,
        status: MediaStatus,
        watchedDate: String,
        ratingOutOf5: Float?,
        genre: String,
        note: String,
        coverBase64: String
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val existing = existingId?.let { id -> uiState.value.movies.find { it.id == id } }
        val item = MovieItem(
            id = existing?.id ?: "movie_${UUID.randomUUID().toString().take(8)}",
            title = cleanTitle,
            watchedDate = watchedDate.ifBlank { uiState.value.todayKey },
            rating = ratingOutOf5?.let { (it * 2f).toInt().coerceIn(1, 10) },
            note = note.trim(),
            director = director.trim(),
            mediaType = mediaType,
            status = status,
            ratingOutOf5 = ratingOutOf5?.coerceIn(0.5f, 5.0f),
            genre = genre.trim(),
            coverBase64 = coverBase64,
            createdAt = existing?.createdAt ?: System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.upsertMovie(item)
            showToast(if (existing == null) "Kayıt eklendi" else "Kayıt güncellendi")
        }
    }

    fun deleteMovie(id: String) {
        viewModelScope.launch {
            repository.deleteMovie(id)
            showToast("Kayıt silindi")
        }
    }

    fun saveEnglishWord(
        existingId: String?,
        word: String,
        meaning: String,
        exampleSentence: String,
        dateKey: String
    ) {
        val cleanWord = word.trim()
        val cleanMeaning = meaning.trim()
        if (cleanWord.isEmpty() || cleanMeaning.isEmpty()) return
        val existing = existingId?.let { id -> uiState.value.words.find { it.id == id } }
        val item = EnglishWordItem(
            id = existing?.id ?: "word_${UUID.randomUUID().toString().take(8)}",
            word = cleanWord,
            meaning = cleanMeaning,
            exampleSentence = exampleSentence.trim(),
            dateKey = dateKey.ifBlank { uiState.value.todayKey },
            createdAt = existing?.createdAt ?: System.currentTimeMillis(),
            masteryLevel = existing?.masteryLevel ?: 0,
            lastReviewedAt = existing?.lastReviewedAt ?: 0L
        )
        viewModelScope.launch {
            repository.upsertWord(item)
            showToast(if (existing == null) "Kelime eklendi" else "Kelime güncellendi")
        }
    }

    fun deleteEnglishWord(id: String) {
        viewModelScope.launch {
            repository.deleteWord(id)
            showToast("Kelime silindi")
        }
    }

    fun saveLatinTerm(
        existingId: String?,
        term: String,
        meaning: String,
        category: String,
        note: String,
        dateKey: String
    ) {
        val cleanTerm = term.trim()
        val cleanMeaning = meaning.trim()
        if (cleanTerm.isEmpty() || cleanMeaning.isEmpty()) return
        val existing = existingId?.let { id -> uiState.value.latinTerms.find { it.id == id } }
        val item = LatinTermItem(
            id = existing?.id ?: "latin_${UUID.randomUUID().toString().take(8)}",
            term = cleanTerm,
            meaning = cleanMeaning,
            category = category.trim(),
            note = note.trim(),
            dateKey = dateKey.ifBlank { uiState.value.todayKey },
            createdAt = existing?.createdAt ?: System.currentTimeMillis(),
            masteryLevel = existing?.masteryLevel ?: 0,
            lastReviewedAt = existing?.lastReviewedAt ?: 0L
        )
        viewModelScope.launch {
            repository.upsertLatinTerm(item)
            showToast(if (existing == null) "Terim eklendi" else "Terim güncellendi")
        }
    }

    fun deleteLatinTerm(id: String) {
        viewModelScope.launch {
            repository.deleteLatinTerm(id)
            showToast("Terim silindi")
        }
    }

    // --- Flashcard Spaced-Repetition Persistence & XP ---
    fun recordFlashcardReview(isEnglish: Boolean, itemId: String, known: Boolean) {
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            if (isEnglish) {
                val item = uiState.value.words.find { it.id == itemId } ?: return@launch
                val nextLevel = if (known) (item.masteryLevel + 1).coerceAtMost(5) else (item.masteryLevel - 1).coerceAtLeast(0)
                repository.upsertWord(item.copy(masteryLevel = nextLevel, lastReviewedAt = now))
            } else {
                val item = uiState.value.latinTerms.find { it.id == itemId } ?: return@launch
                val nextLevel = if (known) (item.masteryLevel + 1).coerceAtMost(5) else (item.masteryLevel - 1).coerceAtLeast(0)
                repository.upsertLatinTerm(item.copy(masteryLevel = nextLevel, lastReviewedAt = now))
            }
        }
    }

    fun completeFlashcardSession(studiedCount: Int, knownCount: Int) {
        if (studiedCount <= 0) return
        viewModelScope.launch {
            repository.addFlashcardBonusXp(15)
            showToast("Oturum tamamlandı! $studiedCount kart • $knownCount bilindi (+15 XP)")
        }
    }

    // --- Customizable Weekly Goals ---
    fun saveWeeklyCustomGoals(weekKey: String, goals: List<WeeklyGoalEntry>) {
        val existing = uiState.value.weeklyPlans.find { it.weekKey == weekKey }
        val cleaned = goals
            .map {
                it.copy(
                    id = it.id.ifBlank { "goal_${UUID.randomUUID().toString().take(8)}" },
                    label = it.label.trim(),
                    value = it.value.trim()
                )
            }
            .filter { it.label.isNotBlank() || it.value.isNotBlank() }

        val updated = (existing ?: WeeklyPlanItem(weekKey = weekKey)).copy(
            customGoals = cleaned,
            // Clear legacy shadow fields when saving customGoals so deletion stays permanent
            studyFocus = "",
            movieToWatch = "",
            bookToRead = "",
            generalNotes = "",
            updatedAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.upsertWeeklyPlan(updated)
            showToast("Haftanın amacı kaydedildi")
        }
    }

    fun toggleWeeklyGoalCompleted(weekKey: String, goalId: String) {
        val existing = uiState.value.weeklyPlans.find { it.weekKey == weekKey } ?: return
        val resolved = existing.resolvedGoals()
        val updatedGoals = resolved.map { g ->
            if (g.id == goalId) g.copy(completed = !g.completed) else g
        }
        val updated = existing.copy(
            customGoals = updatedGoals,
            studyFocus = "",
            movieToWatch = "",
            bookToRead = "",
            generalNotes = "",
            updatedAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.upsertWeeklyPlan(updated)
        }
    }

    fun saveWeeklyPlan(
        weekKey: String,
        studyFocus: String,
        movieToWatch: String,
        bookToRead: String,
        generalNotes: String,
        productivityTag: ProductivityTag,
        sundayReviewNote: String,
        sundayCompleted: Boolean
    ) {
        val existing = uiState.value.weeklyPlans.find { it.weekKey == weekKey }
        val plan = WeeklyPlanItem(
            weekKey = weekKey,
            studyFocus = studyFocus.trim(),
            movieToWatch = movieToWatch.trim(),
            bookToRead = bookToRead.trim(),
            generalNotes = generalNotes.trim(),
            productivityTag = productivityTag,
            sundayReviewNote = sundayReviewNote.trim(),
            sundayCompleted = sundayCompleted || productivityTag != ProductivityTag.NONE || sundayReviewNote.isNotBlank(),
            customGoals = existing?.customGoals ?: emptyList(),
            updatedAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.upsertWeeklyPlan(plan)
            showToast("Haftalık plan kaydedildi")
        }
    }

    // --- Time Capsules ---
    fun saveTimeCapsule(
        existingId: String?,
        title: String,
        content: String,
        unlockDateKey: String
    ) {
        val cleanTitle = title.trim()
        val cleanContent = content.trim()
        if (cleanTitle.isEmpty() || cleanContent.isEmpty()) return
        val today = uiState.value.todayKey
        val safeUnlock = if (DateUtils.parseDateKey(unlockDateKey) != null) unlockDateKey else DateUtils.addMonths(today, 3)
        val existing = existingId?.let { id -> uiState.value.timeCapsules.find { it.id == id } }
        val item = TimeCapsuleItem(
            id = existing?.id ?: "capsule_${UUID.randomUUID().toString().take(8)}",
            title = cleanTitle,
            content = cleanContent,
            createdDateKey = existing?.createdDateKey ?: today,
            unlockDateKey = safeUnlock,
            opened = existing?.opened ?: false,
            openedAt = existing?.openedAt,
            createdAt = existing?.createdAt ?: System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.upsertTimeCapsule(item)
            showToast(if (existing == null) "Zaman kapsülü mühürlendi" else "Zaman kapsülü güncellendi")
        }
    }

    fun openTimeCapsule(id: String) {
        val existing = uiState.value.timeCapsules.find { it.id == id } ?: return
        val today = uiState.value.todayKey
        if (today < existing.unlockDateKey) {
            showToast("Bu kapsülün açılış tarihi henüz gelmedi")
            return
        }
        if (existing.opened) return
        viewModelScope.launch {
            repository.upsertTimeCapsule(
                existing.copy(opened = true, openedAt = System.currentTimeMillis())
            )
            showToast("Zaman kapsülü açıldı!")
        }
    }

    fun deleteTimeCapsule(id: String) {
        viewModelScope.launch {
            repository.deleteTimeCapsule(id)
            showToast("Zaman kapsülü silindi")
        }
    }

    // --- Backup, Demo, Reset ---
    suspend fun exportBackupJson(): String {
        val json = repository.exportJson()
        showToast("JSON yedek indirildi")
        return json
    }

    fun prepareImportBackupJson(rawJson: String) {
        val result = HabitatBackupSerializer.parseAndValidate(rawJson)
        result.fold(
            onSuccess = { snapshot ->
                navState.update { it.copy(pendingImportSnapshot = snapshot) }
            },
            onFailure = { err ->
                showToast(err.message ?: "Yedek dosyası okunamadı")
            }
        )
    }

    fun cancelPendingImport() {
        navState.update { it.copy(pendingImportSnapshot = null) }
    }

    fun confirmPendingImport() {
        val snapshot = navState.value.pendingImportSnapshot ?: return
        viewModelScope.launch {
            repository.importSnapshot(snapshot)
            navState.update {
                it.copy(
                    pendingImportSnapshot = null,
                    animationReplayKey = it.animationReplayKey + 1,
                    toastMessage = "Yedek başarıyla yüklendi"
                )
            }
        }
    }

    fun loadDemoData() {
        val today = uiState.value.todayKey
        viewModelScope.launch {
            repository.loadDemoData(today)
            navState.update {
                it.copy(
                    animationReplayKey = it.animationReplayKey + 1,
                    toastMessage = "Demo verisi yüklendi"
                )
            }
        }
    }

    fun clearDemoOrResetAll() {
        val today = uiState.value.todayKey
        viewModelScope.launch {
            repository.resetToCleanState(today)
            navState.update {
                it.copy(
                    panelDayMode = PanelDayMode.TODAY,
                    journalDateKey = today,
                    animationReplayKey = it.animationReplayKey + 1,
                    toastMessage = "Veriler temizlendi"
                )
            }
        }
    }
}
