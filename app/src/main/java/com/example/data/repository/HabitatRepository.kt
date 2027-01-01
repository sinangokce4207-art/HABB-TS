package com.example.data.repository

import com.example.data.backup.HabitatBackupSerializer
import com.example.data.demo.DemoDataGenerator
import com.example.data.local.HabitatDao
import com.example.data.local.toEntity
import com.example.data.local.toModel
import com.example.data.model.AppAccentColor
import com.example.data.model.AppBackgroundTheme
import com.example.data.model.BodyMeasurement
import com.example.data.model.BookItem
import com.example.data.model.BottomStripModule
import com.example.data.model.EnglishWordItem
import com.example.data.model.Habit
import com.example.data.model.HabitLog
import com.example.data.model.HabitatSnapshot
import com.example.data.model.JournalEntry
import com.example.data.model.LatinTermItem
import com.example.data.model.MovieItem
import com.example.data.model.TimeCapsuleItem
import com.example.data.model.UiPrefs
import com.example.data.model.UserProfile
import com.example.data.model.WeeklyPlanItem
import com.example.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HabitatRepository(private val dao: HabitatDao) {

    val habits: Flow<List<Habit>> = dao.observeHabits().map { list -> list.map { it.toModel() } }
    val logs: Flow<List<HabitLog>> = dao.observeLogs().map { list -> list.map { it.toModel() } }
    val journals: Flow<List<JournalEntry>> = dao.observeJournals().map { list -> list.map { it.toModel() } }
    val books: Flow<List<BookItem>> = dao.observeBooks().map { list -> list.map { it.toModel() } }
    val movies: Flow<List<MovieItem>> = dao.observeMovies().map { list -> list.map { it.toModel() } }
    val words: Flow<List<EnglishWordItem>> = dao.observeWords().map { list -> list.map { it.toModel() } }
    val latinTerms: Flow<List<LatinTermItem>> = dao.observeLatinTerms().map { list -> list.map { it.toModel() } }
    val weeklyPlans: Flow<List<WeeklyPlanItem>> = dao.observeWeeklyPlans().map { list -> list.map { it.toModel() } }
    val timeCapsules: Flow<List<TimeCapsuleItem>> = dao.observeTimeCapsules().map { list -> list.map { it.toModel() } }
    val profile: Flow<UserProfile> = dao.observeProfile().map { it?.toModel() ?: DemoDataGenerator.defaultProfile() }
    val measurements: Flow<List<BodyMeasurement>> = dao.observeMeasurements().map { list -> list.map { it.toModel() } }
    val uiPrefs: Flow<UiPrefs> = dao.observeUiPrefs().map { it?.toModel() ?: UiPrefs(initialized = false) }

    /**
     * Clean first-launch initialization without ever touching existing user records.
     */
    suspend fun ensureInitialized(todayKey: String) {
        val prefs = dao.getUiPrefsOnce()
        val existingHabits = dao.getAllHabitsOnce()
        if (prefs == null || (!prefs.initialized && existingHabits.isEmpty())) {
            val defaults = DemoDataGenerator.defaultHabits(todayKey).map { it.toEntity() }
            dao.upsertHabits(defaults)
            dao.upsertUiPrefs(
                UiPrefs(
                    sidebarCollapsed = prefs?.sidebarCollapsed ?: false,
                    lastBackupAt = prefs?.lastBackupAt,
                    isDemoLoaded = false,
                    initialized = true
                ).toEntity()
            )
        }
        if (dao.getProfileOnce() == null) {
            dao.upsertProfile(DemoDataGenerator.defaultProfile().toEntity())
        }
    }

    suspend fun toggleHabitLog(periodKey: String, habitId: String, currentlyCompleted: Boolean) {
        if (currentlyCompleted) {
            dao.deleteLog(periodKey, habitId)
        } else {
            dao.upsertLog(HabitLog(periodKey = periodKey, habitId = habitId, completed = true).toEntity())
        }
    }

    suspend fun markHabitCompleted(periodKey: String, habitId: String) {
        dao.upsertLog(HabitLog(periodKey = periodKey, habitId = habitId, completed = true).toEntity())
    }

    suspend fun saveJournal(dateKey: String, content: String) {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) {
            dao.deleteJournal(dateKey)
        } else {
            dao.upsertJournal(
                JournalEntry(
                    dateKey = dateKey,
                    content = trimmed,
                    updatedAt = System.currentTimeMillis()
                ).toEntity()
            )
        }
    }

    suspend fun upsertHabit(habit: Habit) = dao.upsertHabit(habit.toEntity())
    suspend fun upsertHabits(habits: List<Habit>) = dao.upsertHabits(habits.map { it.toEntity() })

    suspend fun upsertBook(book: BookItem) = dao.upsertBook(book.toEntity())
    suspend fun deleteBook(id: String) = dao.deleteBook(id)

    suspend fun upsertMovie(movie: MovieItem) = dao.upsertMovie(movie.toEntity())
    suspend fun deleteMovie(id: String) = dao.deleteMovie(id)

    suspend fun upsertWord(word: EnglishWordItem) = dao.upsertWord(word.toEntity())
    suspend fun deleteWord(id: String) = dao.deleteWord(id)

    suspend fun upsertLatinTerm(term: LatinTermItem) = dao.upsertLatinTerm(term.toEntity())
    suspend fun deleteLatinTerm(id: String) = dao.deleteLatinTerm(id)

    suspend fun upsertWeeklyPlan(plan: WeeklyPlanItem) = dao.upsertWeeklyPlan(plan.toEntity())

    suspend fun upsertTimeCapsule(capsule: TimeCapsuleItem) = dao.upsertTimeCapsule(capsule.toEntity())
    suspend fun deleteTimeCapsule(id: String) = dao.deleteTimeCapsule(id)

    suspend fun upsertProfile(profile: UserProfile) = dao.upsertProfile(profile.toEntity())

    suspend fun upsertMeasurement(measurement: BodyMeasurement) {
        dao.upsertMeasurement(measurement.toEntity())
        val latestWithWeight = dao.getAllMeasurementsOnce()
            .sortedByDescending { it.dateKey }
            .firstOrNull { it.weightKg != null }
        if (latestWithWeight?.weightKg != null) {
            val existingProfile = dao.getProfileOnce()?.toModel() ?: DemoDataGenerator.defaultProfile()
            dao.upsertProfile(existingProfile.copy(currentWeightKg = latestWithWeight.weightKg).toEntity())
        }
    }

    suspend fun deleteMeasurement(id: String) = dao.deleteMeasurement(id)

    private suspend fun updateUiPrefs(transform: (UiPrefs) -> UiPrefs) {
        val current = dao.getUiPrefsOnce()?.toModel() ?: UiPrefs()
        dao.upsertUiPrefs(transform(current).copy(initialized = true).toEntity())
    }

    suspend fun setSidebarCollapsed(collapsed: Boolean) =
        updateUiPrefs { it.copy(sidebarCollapsed = collapsed) }

    suspend fun setBackgroundTheme(theme: AppBackgroundTheme) =
        updateUiPrefs { it.copy(backgroundTheme = theme) }

    suspend fun setAccentColor(accent: AppAccentColor) =
        updateUiPrefs { it.copy(accentColor = accent) }

    suspend fun setStripModule(isLeft: Boolean, module: BottomStripModule) =
        updateUiPrefs {
            if (isLeft) it.copy(leftStripModule = module) else it.copy(rightStripModule = module)
        }

    suspend fun setQuickNote(isLeft: Boolean, text: String) =
        updateUiPrefs {
            if (isLeft) it.copy(quickNotesLeft = text) else it.copy(quickNotesRight = text)
        }

    suspend fun setYearlyCultureGoals(bookGoal: Int, movieGoal: Int) =
        updateUiPrefs {
            it.copy(
                yearlyBookGoal = bookGoal.coerceAtLeast(1),
                yearlyMovieGoal = movieGoal.coerceAtLeast(1)
            )
        }

    suspend fun addFlashcardBonusXp(deltaXp: Int) =
        updateUiPrefs {
            it.copy(flashcardBonusXp = (it.flashcardBonusXp + deltaXp).coerceAtLeast(0))
        }

    suspend fun buildExportSnapshot(): HabitatSnapshot {
        val now = System.currentTimeMillis()
        val currentPrefs = (dao.getUiPrefsOnce()?.toModel() ?: UiPrefs()).copy(
            lastBackupAt = now,
            initialized = true
        )
        dao.upsertUiPrefs(currentPrefs.toEntity())
        return HabitatSnapshot(
            schemaVersion = 3,
            exportedAt = now,
            habits = dao.getAllHabitsOnce().map { it.toModel() },
            logs = dao.getAllLogsOnce().map { it.toModel() },
            journals = dao.getAllJournalsOnce().map { it.toModel() },
            books = dao.getAllBooksOnce().map { it.toModel() },
            movies = dao.getAllMoviesOnce().map { it.toModel() },
            words = dao.getAllWordsOnce().map { it.toModel() },
            latinTerms = dao.getAllLatinTermsOnce().map { it.toModel() },
            weeklyPlans = dao.getAllWeeklyPlansOnce().map { it.toModel() },
            timeCapsules = dao.getAllTimeCapsulesOnce().map { it.toModel() },
            profile = dao.getProfileOnce()?.toModel() ?: DemoDataGenerator.defaultProfile(),
            measurements = dao.getAllMeasurementsOnce().map { it.toModel() },
            uiPrefs = currentPrefs
        )
    }

    suspend fun exportJson(): String = HabitatBackupSerializer.toJson(buildExportSnapshot())

    suspend fun importSnapshot(snapshot: HabitatSnapshot) {
        dao.replaceEntireSnapshot(
            habits = snapshot.habits.map { it.toEntity() },
            logs = snapshot.logs.map { it.toEntity() },
            journals = snapshot.journals.map { it.toEntity() },
            books = snapshot.books.map { it.toEntity() },
            movies = snapshot.movies.map { it.toEntity() },
            words = snapshot.words.map { it.toEntity() },
            latinTerms = snapshot.latinTerms.map { it.toEntity() },
            weeklyPlans = snapshot.weeklyPlans.map { it.toEntity() },
            timeCapsules = snapshot.timeCapsules.map { it.toEntity() },
            profile = snapshot.profile.toEntity(),
            measurements = snapshot.measurements.map { it.toEntity() },
            uiPrefs = snapshot.uiPrefs.copy(initialized = true).toEntity()
        )
    }

    suspend fun loadDemoData(todayKey: String = DateUtils.todayKey()) {
        val current = dao.getUiPrefsOnce()?.toModel() ?: UiPrefs()
        val demo = DemoDataGenerator.generateDemoSnapshot(todayKey = todayKey, currentPrefs = current)
        importSnapshot(demo)
    }

    suspend fun resetToCleanState(todayKey: String = DateUtils.todayKey()) {
        val current = dao.getUiPrefsOnce()?.toModel() ?: UiPrefs()
        val clean = HabitatSnapshot(
            schemaVersion = 3,
            exportedAt = System.currentTimeMillis(),
            habits = DemoDataGenerator.defaultHabits(todayKey),
            logs = emptyList(),
            journals = emptyList(),
            books = emptyList(),
            movies = emptyList(),
            words = emptyList(),
            latinTerms = emptyList(),
            weeklyPlans = emptyList(),
            timeCapsules = emptyList(),
            profile = DemoDataGenerator.defaultProfile(),
            measurements = emptyList(),
            uiPrefs = current.copy(
                lastBackupAt = null,
                isDemoLoaded = false,
                initialized = true,
                quickNotesLeft = "",
                quickNotesRight = "",
                flashcardBonusXp = 0
            )
        )
        importSnapshot(clean)
    }
}
