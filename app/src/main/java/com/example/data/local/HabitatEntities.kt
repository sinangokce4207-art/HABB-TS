package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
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
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object WeeklyGoalCodec {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val listType = Types.newParameterizedType(List::class.java, WeeklyGoalEntry::class.java)
    private val adapter = moshi.adapter<List<WeeklyGoalEntry>>(listType)

    fun encode(goals: List<WeeklyGoalEntry>): String {
        if (goals.isEmpty()) return ""
        return runCatching { adapter.toJson(goals) }.getOrDefault("")
    }

    fun decode(json: String): List<WeeklyGoalEntry> {
        if (json.isBlank()) return emptyList()
        return runCatching { adapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
    }
}

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey val id: String,
    val title: String,
    val frequency: String,
    val subLabel: String,
    val countPerTick: Int,
    val unit: String,
    val metricGroup: String,
    val sortOrder: Int,
    val createdAt: String,
    val archived: Boolean,
    val archivedAt: String?,
    val targetMinutes: Int? = null
)

@Entity(tableName = "habit_logs", primaryKeys = ["periodKey", "habitId"])
data class HabitLogEntity(
    val periodKey: String,
    val habitId: String,
    val completed: Boolean
)

@Entity(tableName = "journals")
data class JournalEntity(
    @PrimaryKey val dateKey: String,
    val content: String,
    val updatedAt: Long
)

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val totalPages: Int,
    val readPages: Int,
    val status: String,
    val note: String,
    val createdAt: Long,
    val rating: Float? = null,
    val genre: String = "",
    val finishedDate: String = "",
    val coverBase64: String = ""
)

@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey val id: String,
    val title: String,
    val watchedDate: String,
    val rating: Int?,
    val note: String,
    val createdAt: Long,
    val director: String = "",
    val mediaType: String = "MOVIE",
    val status: String = "FINISHED",
    val ratingOutOf5: Float? = null,
    val genre: String = "",
    val coverBase64: String = ""
)

@Entity(tableName = "english_words")
data class EnglishWordEntity(
    @PrimaryKey val id: String,
    val word: String,
    val meaning: String,
    val exampleSentence: String,
    val dateKey: String,
    val createdAt: Long,
    val masteryLevel: Int = 0,
    val lastReviewedAt: Long = 0L
)

@Entity(tableName = "latin_terms")
data class LatinTermEntity(
    @PrimaryKey val id: String,
    val term: String,
    val meaning: String,
    val category: String,
    val note: String,
    val dateKey: String,
    val createdAt: Long,
    val masteryLevel: Int = 0,
    val lastReviewedAt: Long = 0L
)

@Entity(tableName = "weekly_plans")
data class WeeklyPlanEntity(
    @PrimaryKey val weekKey: String,
    val studyFocus: String,
    val movieToWatch: String,
    val bookToRead: String,
    val generalNotes: String,
    val updatedAt: Long,
    val productivityTag: String = "NONE",
    val sundayReviewNote: String = "",
    val sundayCompleted: Boolean = false,
    val customGoalsJson: String = ""
)

@Entity(tableName = "time_capsules")
data class TimeCapsuleEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val createdDateKey: String,
    val unlockDateKey: String,
    val opened: Boolean = false,
    val openedAt: Long? = null,
    val createdAt: Long
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Sinan K.",
    val age: Int? = null,
    val heightCm: Int? = null,
    val currentWeightKg: Float? = null,
    val targetWeightKg: Float? = null,
    val motto: String = "",
    val avatarBase64: String = ""
)

@Entity(tableName = "body_measurements")
data class BodyMeasurementEntity(
    @PrimaryKey val id: String,
    val dateKey: String,
    val weightKg: Float?,
    val waistCm: Float?,
    val leftArmCm: Float?,
    val rightArmCm: Float?,
    val chestCm: Float?,
    val hipCm: Float?,
    val bodyFatPercent: Float?,
    val note: String,
    val createdAt: Long
)

@Entity(tableName = "ui_prefs")
data class UiPrefsEntity(
    @PrimaryKey val id: Int = 1,
    val sidebarCollapsed: Boolean = false,
    val lastBackupAt: Long? = null,
    val isDemoLoaded: Boolean = false,
    val initialized: Boolean = false,
    val backgroundTheme: String = "DARK",
    val accentColor: String = "LIME",
    val leftStripModule: String = "RECENT_WORDS",
    val rightStripModule: String = "LATIN_TERMS",
    val quickNotesLeft: String = "",
    val quickNotesRight: String = "",
    val yearlyBookGoal: Int = 12,
    val yearlyMovieGoal: Int = 24,
    val flashcardBonusXp: Int = 0
)

fun HabitEntity.toModel(): Habit = Habit(
    id = id,
    title = title,
    frequency = runCatching { HabitFrequency.valueOf(frequency) }.getOrDefault(HabitFrequency.DAILY),
    subLabel = subLabel,
    countPerTick = countPerTick,
    unit = unit,
    metricGroup = runCatching { MetricGroup.valueOf(metricGroup) }.getOrDefault(MetricGroup.NONE),
    sortOrder = sortOrder,
    createdAt = createdAt,
    archived = archived,
    archivedAt = archivedAt,
    targetMinutes = targetMinutes
)

fun Habit.toEntity(): HabitEntity = HabitEntity(
    id = id,
    title = title,
    frequency = frequency.name,
    subLabel = subLabel,
    countPerTick = countPerTick,
    unit = unit,
    metricGroup = metricGroup.name,
    sortOrder = sortOrder,
    createdAt = createdAt,
    archived = archived,
    archivedAt = archivedAt,
    targetMinutes = targetMinutes
)

fun HabitLogEntity.toModel(): HabitLog = HabitLog(periodKey, habitId, completed)
fun HabitLog.toEntity(): HabitLogEntity = HabitLogEntity(periodKey, habitId, completed)

fun JournalEntity.toModel(): JournalEntry = JournalEntry(dateKey, content, updatedAt)
fun JournalEntry.toEntity(): JournalEntity = JournalEntity(dateKey, content, updatedAt)

fun BookEntity.toModel(): BookItem = BookItem(
    id = id,
    title = title,
    author = author,
    totalPages = totalPages,
    readPages = readPages,
    status = runCatching { BookStatus.valueOf(status) }.getOrDefault(BookStatus.READING),
    note = note,
    rating = rating,
    genre = genre,
    finishedDate = finishedDate,
    coverBase64 = coverBase64,
    createdAt = createdAt
)

fun BookItem.toEntity(): BookEntity = BookEntity(
    id = id,
    title = title,
    author = author,
    totalPages = totalPages,
    readPages = readPages,
    status = status.name,
    note = note,
    createdAt = createdAt,
    rating = rating,
    genre = genre,
    finishedDate = finishedDate,
    coverBase64 = coverBase64
)

fun MovieEntity.toModel(): MovieItem = MovieItem(
    id = id,
    title = title,
    watchedDate = watchedDate,
    rating = rating,
    note = note,
    director = director,
    mediaType = runCatching { MediaType.valueOf(mediaType) }.getOrDefault(MediaType.MOVIE),
    status = runCatching { MediaStatus.valueOf(status) }.getOrDefault(MediaStatus.FINISHED),
    ratingOutOf5 = ratingOutOf5,
    genre = genre,
    coverBase64 = coverBase64,
    createdAt = createdAt
)

fun MovieItem.toEntity(): MovieEntity = MovieEntity(
    id = id,
    title = title,
    watchedDate = watchedDate,
    rating = rating,
    note = note,
    createdAt = createdAt,
    director = director,
    mediaType = mediaType.name,
    status = status.name,
    ratingOutOf5 = ratingOutOf5,
    genre = genre,
    coverBase64 = coverBase64
)

fun EnglishWordEntity.toModel(): EnglishWordItem =
    EnglishWordItem(id, word, meaning, exampleSentence, dateKey, createdAt, masteryLevel, lastReviewedAt)

fun EnglishWordItem.toEntity(): EnglishWordEntity =
    EnglishWordEntity(id, word, meaning, exampleSentence, dateKey, createdAt, masteryLevel, lastReviewedAt)

fun LatinTermEntity.toModel(): LatinTermItem =
    LatinTermItem(id, term, meaning, category, note, dateKey, createdAt, masteryLevel, lastReviewedAt)

fun LatinTermItem.toEntity(): LatinTermEntity =
    LatinTermEntity(id, term, meaning, category, note, dateKey, createdAt, masteryLevel, lastReviewedAt)

fun WeeklyPlanEntity.toModel(): WeeklyPlanItem = WeeklyPlanItem(
    weekKey = weekKey,
    studyFocus = studyFocus,
    movieToWatch = movieToWatch,
    bookToRead = bookToRead,
    generalNotes = generalNotes,
    productivityTag = runCatching { ProductivityTag.valueOf(productivityTag) }.getOrDefault(ProductivityTag.NONE),
    sundayReviewNote = sundayReviewNote,
    sundayCompleted = sundayCompleted,
    customGoals = WeeklyGoalCodec.decode(customGoalsJson),
    updatedAt = updatedAt
)

fun WeeklyPlanItem.toEntity(): WeeklyPlanEntity = WeeklyPlanEntity(
    weekKey = weekKey,
    studyFocus = studyFocus,
    movieToWatch = movieToWatch,
    bookToRead = bookToRead,
    generalNotes = generalNotes,
    updatedAt = updatedAt,
    productivityTag = productivityTag.name,
    sundayReviewNote = sundayReviewNote,
    sundayCompleted = sundayCompleted,
    customGoalsJson = WeeklyGoalCodec.encode(customGoals)
)

fun TimeCapsuleEntity.toModel(): TimeCapsuleItem = TimeCapsuleItem(
    id = id,
    title = title,
    content = content,
    createdDateKey = createdDateKey,
    unlockDateKey = unlockDateKey,
    opened = opened,
    openedAt = openedAt,
    createdAt = createdAt
)

fun TimeCapsuleItem.toEntity(): TimeCapsuleEntity = TimeCapsuleEntity(
    id = id,
    title = title,
    content = content,
    createdDateKey = createdDateKey,
    unlockDateKey = unlockDateKey,
    opened = opened,
    openedAt = openedAt,
    createdAt = createdAt
)

fun UserProfileEntity.toModel(): UserProfile = UserProfile(
    name = name,
    age = age,
    heightCm = heightCm,
    currentWeightKg = currentWeightKg,
    targetWeightKg = targetWeightKg,
    motto = motto,
    avatarBase64 = avatarBase64
)

fun UserProfile.toEntity(): UserProfileEntity = UserProfileEntity(
    id = 1,
    name = name,
    age = age,
    heightCm = heightCm,
    currentWeightKg = currentWeightKg,
    targetWeightKg = targetWeightKg,
    motto = motto,
    avatarBase64 = avatarBase64
)

fun BodyMeasurementEntity.toModel(): BodyMeasurement = BodyMeasurement(
    id = id,
    dateKey = dateKey,
    weightKg = weightKg,
    waistCm = waistCm,
    leftArmCm = leftArmCm,
    rightArmCm = rightArmCm,
    chestCm = chestCm,
    hipCm = hipCm,
    bodyFatPercent = bodyFatPercent,
    note = note,
    createdAt = createdAt
)

fun BodyMeasurement.toEntity(): BodyMeasurementEntity = BodyMeasurementEntity(
    id = id,
    dateKey = dateKey,
    weightKg = weightKg,
    waistCm = waistCm,
    leftArmCm = leftArmCm,
    rightArmCm = rightArmCm,
    chestCm = chestCm,
    hipCm = hipCm,
    bodyFatPercent = bodyFatPercent,
    note = note,
    createdAt = createdAt
)

fun UiPrefsEntity.toModel(): UiPrefs = UiPrefs(
    sidebarCollapsed = sidebarCollapsed,
    lastBackupAt = lastBackupAt,
    isDemoLoaded = isDemoLoaded,
    initialized = initialized,
    backgroundTheme = runCatching { AppBackgroundTheme.valueOf(backgroundTheme) }.getOrDefault(AppBackgroundTheme.DARK),
    accentColor = runCatching { AppAccentColor.valueOf(accentColor) }.getOrDefault(AppAccentColor.LIME),
    leftStripModule = runCatching { BottomStripModule.valueOf(leftStripModule) }.getOrDefault(BottomStripModule.RECENT_WORDS),
    rightStripModule = runCatching { BottomStripModule.valueOf(rightStripModule) }.getOrDefault(BottomStripModule.LATIN_TERMS),
    quickNotesLeft = quickNotesLeft,
    quickNotesRight = quickNotesRight,
    yearlyBookGoal = yearlyBookGoal.coerceAtLeast(1),
    yearlyMovieGoal = yearlyMovieGoal.coerceAtLeast(1),
    flashcardBonusXp = flashcardBonusXp.coerceAtLeast(0)
)

fun UiPrefs.toEntity(): UiPrefsEntity = UiPrefsEntity(
    id = 1,
    sidebarCollapsed = sidebarCollapsed,
    lastBackupAt = lastBackupAt,
    isDemoLoaded = isDemoLoaded,
    initialized = initialized,
    backgroundTheme = backgroundTheme.name,
    accentColor = accentColor.name,
    leftStripModule = leftStripModule.name,
    rightStripModule = rightStripModule.name,
    quickNotesLeft = quickNotesLeft,
    quickNotesRight = quickNotesRight,
    yearlyBookGoal = yearlyBookGoal.coerceAtLeast(1),
    yearlyMovieGoal = yearlyMovieGoal.coerceAtLeast(1),
    flashcardBonusXp = flashcardBonusXp.coerceAtLeast(0)
)
