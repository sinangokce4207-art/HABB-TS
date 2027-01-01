package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitatDao {
    // Habits
    @Query("SELECT * FROM habits ORDER BY sortOrder ASC, createdAt ASC")
    fun observeHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits ORDER BY sortOrder ASC, createdAt ASC")
    suspend fun getAllHabitsOnce(): List<HabitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHabit(habit: HabitEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHabits(habits: List<HabitEntity>)

    @Query("DELETE FROM habits")
    suspend fun clearHabits()

    // Logs
    @Query("SELECT * FROM habit_logs")
    fun observeLogs(): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs")
    suspend fun getAllLogsOnce(): List<HabitLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: HabitLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLogs(logs: List<HabitLogEntity>)

    @Query("DELETE FROM habit_logs WHERE periodKey = :periodKey AND habitId = :habitId")
    suspend fun deleteLog(periodKey: String, habitId: String)

    @Query("DELETE FROM habit_logs")
    suspend fun clearLogs()

    // Journals
    @Query("SELECT * FROM journals ORDER BY dateKey DESC")
    fun observeJournals(): Flow<List<JournalEntity>>

    @Query("SELECT * FROM journals ORDER BY dateKey DESC")
    suspend fun getAllJournalsOnce(): List<JournalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJournal(journal: JournalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJournals(journals: List<JournalEntity>)

    @Query("DELETE FROM journals WHERE dateKey = :dateKey")
    suspend fun deleteJournal(dateKey: String)

    @Query("DELETE FROM journals")
    suspend fun clearJournals()

    // Books
    @Query("SELECT * FROM books ORDER BY createdAt DESC")
    fun observeBooks(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books ORDER BY createdAt DESC")
    suspend fun getAllBooksOnce(): List<BookEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBook(book: BookEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBooks(books: List<BookEntity>)

    @Query("DELETE FROM books WHERE id = :id")
    suspend fun deleteBook(id: String)

    @Query("DELETE FROM books")
    suspend fun clearBooks()

    // Movies & Series
    @Query("SELECT * FROM movies ORDER BY watchedDate DESC, createdAt DESC")
    fun observeMovies(): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies ORDER BY watchedDate DESC, createdAt DESC")
    suspend fun getAllMoviesOnce(): List<MovieEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMovie(movie: MovieEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMovies(movies: List<MovieEntity>)

    @Query("DELETE FROM movies WHERE id = :id")
    suspend fun deleteMovie(id: String)

    @Query("DELETE FROM movies")
    suspend fun clearMovies()

    // English words
    @Query("SELECT * FROM english_words ORDER BY createdAt DESC")
    fun observeWords(): Flow<List<EnglishWordEntity>>

    @Query("SELECT * FROM english_words ORDER BY createdAt DESC")
    suspend fun getAllWordsOnce(): List<EnglishWordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWord(word: EnglishWordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWords(words: List<EnglishWordEntity>)

    @Query("DELETE FROM english_words WHERE id = :id")
    suspend fun deleteWord(id: String)

    @Query("DELETE FROM english_words")
    suspend fun clearWords()

    // Latin terms
    @Query("SELECT * FROM latin_terms ORDER BY createdAt DESC")
    fun observeLatinTerms(): Flow<List<LatinTermEntity>>

    @Query("SELECT * FROM latin_terms ORDER BY createdAt DESC")
    suspend fun getAllLatinTermsOnce(): List<LatinTermEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLatinTerm(term: LatinTermEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLatinTerms(terms: List<LatinTermEntity>)

    @Query("DELETE FROM latin_terms WHERE id = :id")
    suspend fun deleteLatinTerm(id: String)

    @Query("DELETE FROM latin_terms")
    suspend fun clearLatinTerms()

    // Weekly plans
    @Query("SELECT * FROM weekly_plans ORDER BY weekKey DESC")
    fun observeWeeklyPlans(): Flow<List<WeeklyPlanEntity>>

    @Query("SELECT * FROM weekly_plans ORDER BY weekKey DESC")
    suspend fun getAllWeeklyPlansOnce(): List<WeeklyPlanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeeklyPlan(plan: WeeklyPlanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeeklyPlans(plans: List<WeeklyPlanEntity>)

    @Query("DELETE FROM weekly_plans")
    suspend fun clearWeeklyPlans()

    // Time Capsules
    @Query("SELECT * FROM time_capsules ORDER BY unlockDateKey ASC, createdAt DESC")
    fun observeTimeCapsules(): Flow<List<TimeCapsuleEntity>>

    @Query("SELECT * FROM time_capsules ORDER BY unlockDateKey ASC, createdAt DESC")
    suspend fun getAllTimeCapsulesOnce(): List<TimeCapsuleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTimeCapsule(capsule: TimeCapsuleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTimeCapsules(capsules: List<TimeCapsuleEntity>)

    @Query("DELETE FROM time_capsules WHERE id = :id")
    suspend fun deleteTimeCapsule(id: String)

    @Query("DELETE FROM time_capsules")
    suspend fun clearTimeCapsules()

    // Profile
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    // Body measurements
    @Query("SELECT * FROM body_measurements ORDER BY dateKey DESC, createdAt DESC")
    fun observeMeasurements(): Flow<List<BodyMeasurementEntity>>

    @Query("SELECT * FROM body_measurements ORDER BY dateKey DESC, createdAt DESC")
    suspend fun getAllMeasurementsOnce(): List<BodyMeasurementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeasurement(measurement: BodyMeasurementEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeasurements(measurements: List<BodyMeasurementEntity>)

    @Query("DELETE FROM body_measurements WHERE id = :id")
    suspend fun deleteMeasurement(id: String)

    @Query("DELETE FROM body_measurements")
    suspend fun clearMeasurements()

    // UI Prefs
    @Query("SELECT * FROM ui_prefs WHERE id = 1")
    fun observeUiPrefs(): Flow<UiPrefsEntity?>

    @Query("SELECT * FROM ui_prefs WHERE id = 1")
    suspend fun getUiPrefsOnce(): UiPrefsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUiPrefs(prefs: UiPrefsEntity)

    @Transaction
    suspend fun replaceEntireSnapshot(
        habits: List<HabitEntity>,
        logs: List<HabitLogEntity>,
        journals: List<JournalEntity>,
        books: List<BookEntity>,
        movies: List<MovieEntity>,
        words: List<EnglishWordEntity>,
        latinTerms: List<LatinTermEntity>,
        weeklyPlans: List<WeeklyPlanEntity>,
        timeCapsules: List<TimeCapsuleEntity>,
        profile: UserProfileEntity,
        measurements: List<BodyMeasurementEntity>,
        uiPrefs: UiPrefsEntity
    ) {
        clearHabits()
        clearLogs()
        clearJournals()
        clearBooks()
        clearMovies()
        clearWords()
        clearLatinTerms()
        clearWeeklyPlans()
        clearTimeCapsules()
        clearMeasurements()

        upsertHabits(habits)
        upsertLogs(logs)
        upsertJournals(journals)
        upsertBooks(books)
        upsertMovies(movies)
        upsertWords(words)
        upsertLatinTerms(latinTerms)
        upsertWeeklyPlans(weeklyPlans)
        upsertTimeCapsules(timeCapsules)
        upsertProfile(profile)
        upsertMeasurements(measurements)
        upsertUiPrefs(uiPrefs)
    }
}
