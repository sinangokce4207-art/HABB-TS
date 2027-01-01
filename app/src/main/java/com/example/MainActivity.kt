package com.example

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AppBackgroundTheme
import com.example.ui.components.FocusTimerModal
import com.example.ui.components.HabitatBottomNavigationBar
import com.example.ui.components.HabitatCollapsibleSidebar
import com.example.ui.components.MinimizedFocusTimerBar
import com.example.ui.screens.AnalizScreen
import com.example.ui.screens.ArsivScreen
import com.example.ui.screens.AyarlarScreen
import com.example.ui.screens.BasarimlarScreen
import com.example.ui.screens.PanelScreen
import com.example.ui.screens.ProfilScreen
import com.example.ui.theme.HabitatTheme
import com.example.ui.theme.LocalHabitatColors
import com.example.ui.viewmodel.HabitatUiState
import com.example.ui.viewmodel.HabitatViewModel
import com.example.ui.viewmodel.MainTab
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            HabitatAppRoot()
        }
    }
}

@Composable
private fun HabitatAppRoot(
    viewModel: HabitatViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusTimer by viewModel.focusTimer.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    val isLightTheme = state.uiPrefs.backgroundTheme == AppBackgroundTheme.LIGHT

    // Keep system status/nav bar icons readable across Koyu, Kızıl, and Beyaz themes
    SideEffect {
        val window = (context as? Activity)?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = isLightTheme
            controller.isAppearanceLightNavigationBars = isLightTheme
        }
    }

    // Refresh local Today/Yesterday immediately whenever app returns to foreground across midnight
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshCurrentDateIfChanged()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Back press on secondary tabs returns cleanly to Panel
    BackHandler(enabled = state.activeTab != MainTab.PANEL) {
        viewModel.selectTab(MainTab.PANEL)
    }

    // Zero-permission SAF JSON Backup Export
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = viewModel.exportBackupJson()
                withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(json.toByteArray(Charsets.UTF_8))
                        }
                    }
                }
            }
        }
    }

    // Zero-permission SAF JSON Backup Import
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    }.getOrNull()
                }
                if (raw != null) {
                    viewModel.prepareImportBackupJson(raw)
                }
            }
        }
    }

    // Auto-dismiss subtle feedback toast
    LaunchedEffect(state.toastMessage) {
        if (state.toastMessage != null) {
            delay(2_400L)
            viewModel.clearToast()
        }
    }

    HabitatTheme(
        backgroundTheme = state.uiPrefs.backgroundTheme,
        accentColor = state.uiPrefs.accentColor
    ) {
        val c = LocalHabitatColors.current

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(c.bgApp)
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useSidebar = maxWidth >= 820.dp

                if (useSidebar) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        HabitatCollapsibleSidebar(
                            activeTab = state.activeTab,
                            collapsed = state.uiPrefs.sidebarCollapsed,
                            todayKey = state.todayKey,
                            profile = state.profile,
                            levelProgress = state.gamification.levelProgress,
                            onSelectTab = viewModel::selectTab,
                            onToggleCollapsed = viewModel::toggleSidebarCollapsed,
                            onReplayAnimations = viewModel::replayAnimations
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .statusBarsPadding()
                                .navigationBarsPadding()
                        ) {
                            HabitatScreenHost(
                                state = state,
                                viewModel = viewModel,
                                onTriggerExportJson = { exportLauncher.launch("habbits_yedek_${state.todayKey}.json") },
                                onTriggerImportJson = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) }
                            )
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .statusBarsPadding()
                        ) {
                            HabitatScreenHost(
                                state = state,
                                viewModel = viewModel,
                                onTriggerExportJson = { exportLauncher.launch("habbits_yedek_${state.todayKey}.json") },
                                onTriggerImportJson = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) }
                            )
                        }
                        HabitatBottomNavigationBar(
                            activeTab = state.activeTab,
                            onSelectTab = viewModel::selectTab
                        )
                    }
                }
            }

            // Minimized Focus Timer Floating Pill (survives tab switches)
            AnimatedVisibility(
                visible = focusTimer.isMinimized && focusTimer.habitId != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(bottom = 76.dp, end = 16.dp)
            ) {
                MinimizedFocusTimerBar(
                    timer = focusTimer,
                    onExpand = viewModel::expandFocusTimer,
                    onToggleRunning = viewModel::toggleFocusTimerRunning,
                    onClose = viewModel::closeFocusTimer
                )
            }

            // Expanded Focus Timer Modal
            if (focusTimer.isOpen) {
                FocusTimerModal(
                    timer = focusTimer,
                    onToggleRunning = viewModel::toggleFocusTimerRunning,
                    onReset = viewModel::resetFocusTimer,
                    onSelectMinutes = viewModel::setFocusTimerMinutes,
                    onSetAutoCheck = viewModel::setFocusAutoCheck,
                    onMinimize = viewModel::minimizeFocusTimer,
                    onClose = viewModel::closeFocusTimer
                )
            }

            // Subtle Toast Feedback matching active theme & accent
            AnimatedVisibility(
                visible = state.toastMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 72.dp, start = 16.dp, end = 16.dp)
            ) {
                state.toastMessage?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = c.bgCard,
                        border = BorderStroke(1.dp, c.accent.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelLarge,
                            color = c.textPrimary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HabitatScreenHost(
    state: HabitatUiState,
    viewModel: HabitatViewModel,
    onTriggerExportJson: () -> Unit,
    onTriggerImportJson: () -> Unit
) {
    when (state.activeTab) {
        MainTab.PANEL -> PanelScreen(
            state = state,
            onSetDayMode = viewModel::setPanelDayMode,
            onToggleDailyHabit = viewModel::toggleDailyHabit,
            onToggleWeeklyHabit = viewModel::toggleWeeklyHabit,
            onOpenFocusTimer = viewModel::openFocusTimer,
            onSelectJournalDate = viewModel::setJournalDateKey,
            onShiftJournalDate = viewModel::shiftJournalDate,
            onSaveJournal = viewModel::saveJournal,
            onSaveWeeklyGoals = viewModel::saveWeeklyCustomGoals,
            onToggleWeeklyGoal = viewModel::toggleWeeklyGoalCompleted,
            onCreateTimeCapsule = { title, content, unlockDateKey ->
                viewModel.saveTimeCapsule(null, title, content, unlockDateKey)
            },
            onSelectStripModule = viewModel::setStripModule,
            onSaveQuickNote = viewModel::saveQuickNote,
            onNavigateArchive = viewModel::navigateToArchive
        )
        MainTab.ANALIZ -> AnalizScreen(
            state = state,
            onSelectYear = viewModel::selectAnalizYear,
            onSelectMonth = viewModel::selectAnalizMonth,
            onReplayAnimations = viewModel::replayAnimations,
            onToggleDailyHabit = viewModel::toggleDailyHabit,
            onSaveJournal = viewModel::saveJournal,
            onNavigateArchive = viewModel::navigateToArchive
        )
        MainTab.ARSIV -> ArsivScreen(
            state = state,
            onSelectSubTab = viewModel::selectArchiveTab,
            onSelectConceptsSubMode = viewModel::selectConceptsSubMode,
            onSaveBook = viewModel::saveBook,
            onDeleteBook = viewModel::deleteBook,
            onSaveMovie = viewModel::saveMovie,
            onDeleteMovie = viewModel::deleteMovie,
            onSaveWord = viewModel::saveEnglishWord,
            onDeleteWord = viewModel::deleteEnglishWord,
            onSaveLatinTerm = viewModel::saveLatinTerm,
            onDeleteLatinTerm = viewModel::deleteLatinTerm,
            onSelectPlanWeek = viewModel::selectPlanWeekKey,
            onSaveWeeklyPlan = viewModel::saveWeeklyPlan,
            onSaveJournal = viewModel::saveJournal,
            onSaveYearlyGoals = viewModel::saveYearlyCultureGoals,
            onRecordFlashcardReview = viewModel::recordFlashcardReview,
            onCompleteFlashcardSession = viewModel::completeFlashcardSession,
            onSaveTimeCapsule = viewModel::saveTimeCapsule,
            onOpenTimeCapsule = viewModel::openTimeCapsule,
            onDeleteTimeCapsule = viewModel::deleteTimeCapsule
        )
        MainTab.PROFIL -> ProfilScreen(
            state = state,
            onSaveProfile = viewModel::saveProfile,
            onUpdateAvatar = viewModel::updateProfileAvatar,
            onSaveMeasurement = viewModel::saveBodyMeasurement,
            onDeleteMeasurement = viewModel::deleteBodyMeasurement
        )
        MainTab.BASARIMLAR -> BasarimlarScreen(state = state)
        MainTab.AYARLAR -> AyarlarScreen(
            state = state,
            onSetBackgroundTheme = viewModel::setBackgroundTheme,
            onSetAccentColor = viewModel::setAccentColor,
            onAddHabit = viewModel::addHabit,
            onUpdateHabit = viewModel::updateHabit,
            onArchiveHabit = viewModel::archiveHabit,
            onRestoreHabit = viewModel::restoreHabit,
            onMoveHabit = viewModel::moveHabitOrder,
            onTriggerExportJson = onTriggerExportJson,
            onTriggerImportJson = onTriggerImportJson,
            onConfirmImport = viewModel::confirmPendingImport,
            onCancelImport = viewModel::cancelPendingImport,
            onLoadDemoData = viewModel::loadDemoData,
            onClearOrResetAll = viewModel::clearDemoOrResetAll
        )
    }
}
