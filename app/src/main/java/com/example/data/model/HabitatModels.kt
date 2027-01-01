package com.example.data.model

import com.squareup.moshi.JsonClass

enum class HabitFrequency {
    DAILY,
    WEEKLY
}

enum class MetricGroup(val labelTr: String, val defaultUnit: String) {
    NONE("Yok", ""),
    PAGES("Okunan Kitap", "Sayfa"),
    WORDS("İngilizce Kelime", "Kelime"),
    WORKOUT("Spor / Yürüyüş", "Dk"),
    STUDY("Ders Çalışma", "Saat"),
    MOVIES("İzlenen Film", "Film")
}

enum class BookStatus(val labelTr: String) {
    READING("Okunuyor"),
    FINISHED("Bitti")
}

enum class MediaStatus(val labelTr: String) {
    WATCHING("İzleniyor"),
    FINISHED("Bitti")
}

enum class MediaType(val labelTr: String) {
    MOVIE("Film"),
    SERIES("Dizi")
}

enum class AppBackgroundTheme(val labelTr: String) {
    DARK("Koyu"),
    CRIMSON("Kızıl"),
    LIGHT("Beyaz")
}

enum class AppAccentColor(val labelTr: String) {
    LIME("Limon Yeşili"),
    BLUE("Elektrik Mavisi"),
    RUBY("Yakut"),
    GOLD("Altın"),
    PURPLE("Mor")
}

enum class BottomStripModule(val titleTr: String, val shortLabelTr: String) {
    RECENT_WORDS("SON İNGİLİZCE KELİMELER", "İngilizce Kelimeler"),
    LATIN_TERMS("LATİNCE TERİMLER", "Latince Terimler"),
    DAILY_PROVERB("GÜNÜN ATASÖZÜ / DEYİMİ", "Günün Atasözü"),
    ON_THIS_DAY("TARİHTE BUGÜN", "Tarihte Bugün"),
    DAILY_QUOTE("GÜNÜN SÖZÜ", "Günün Sözü"),
    QUICK_NOTES("HIZLI NOTLAR", "Hızlı Notlar")
}

enum class ProductivityTag(val labelTr: String) {
    NONE("Seçilmedi"),
    VERIMLI("Verimli"),
    DENGELI("Dengeli"),
    YORGUN("Yorgun"),
    GELISMELI("Gelişmeli")
}

@JsonClass(generateAdapter = true)
data class Habit(
    val id: String,
    val title: String,
    val frequency: HabitFrequency,
    val subLabel: String = "",
    val countPerTick: Int = 0,
    val unit: String = "",
    val metricGroup: MetricGroup = MetricGroup.NONE,
    val sortOrder: Int = 0,
    val createdAt: String,
    val archived: Boolean = false,
    val archivedAt: String? = null,
    val targetMinutes: Int? = null
)

@JsonClass(generateAdapter = true)
data class HabitLog(
    val periodKey: String,
    val habitId: String,
    val completed: Boolean = true
)

@JsonClass(generateAdapter = true)
data class JournalEntry(
    val dateKey: String,
    val content: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class BookItem(
    val id: String,
    val title: String,
    val author: String = "",
    val totalPages: Int = 0,
    val readPages: Int = 0,
    val status: BookStatus = BookStatus.READING,
    val note: String = "",
    val rating: Float? = null,
    val genre: String = "",
    val finishedDate: String = "",
    val coverBase64: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class MovieItem(
    val id: String,
    val title: String,
    val watchedDate: String,
    val rating: Int? = null,
    val note: String = "",
    val director: String = "",
    val mediaType: MediaType = MediaType.MOVIE,
    val status: MediaStatus = MediaStatus.FINISHED,
    val ratingOutOf5: Float? = null,
    val genre: String = "",
    val coverBase64: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    /**
     * Backward-compatible 1.0–5.0 star rating (converts legacy 1–10 scores if present).
     */
    val effectiveStarRating: Float?
        get() = ratingOutOf5 ?: rating?.let { (it / 2f).coerceIn(0.5f, 5f) }
}

@JsonClass(generateAdapter = true)
data class EnglishWordItem(
    val id: String,
    val word: String,
    val meaning: String,
    val exampleSentence: String = "",
    val dateKey: String,
    val createdAt: Long = System.currentTimeMillis(),
    val masteryLevel: Int = 0,
    val lastReviewedAt: Long = 0L
)

@JsonClass(generateAdapter = true)
data class LatinTermItem(
    val id: String,
    val term: String,
    val meaning: String,
    val category: String = "",
    val note: String = "",
    val dateKey: String,
    val createdAt: Long = System.currentTimeMillis(),
    val masteryLevel: Int = 0,
    val lastReviewedAt: Long = 0L
)

@JsonClass(generateAdapter = true)
data class WeeklyGoalEntry(
    val id: String,
    val label: String,
    val value: String,
    val completed: Boolean = false
)

@JsonClass(generateAdapter = true)
data class WeeklyPlanItem(
    val weekKey: String,
    val studyFocus: String = "",
    val movieToWatch: String = "",
    val bookToRead: String = "",
    val generalNotes: String = "",
    val productivityTag: ProductivityTag = ProductivityTag.NONE,
    val sundayReviewNote: String = "",
    val sundayCompleted: Boolean = false,
    val customGoals: List<WeeklyGoalEntry> = emptyList(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * Returns user's customizable goals list, automatically bridging legacy fixed fields if customGoals is empty.
     */
    fun resolvedGoals(): List<WeeklyGoalEntry> {
        if (customGoals.isNotEmpty()) return customGoals
        return buildList {
            if (studyFocus.isNotBlank()) add(WeeklyGoalEntry("legacy_study", "Ders", studyFocus))
            if (bookToRead.isNotBlank()) add(WeeklyGoalEntry("legacy_book", "Kitap", bookToRead))
            if (movieToWatch.isNotBlank()) add(WeeklyGoalEntry("legacy_movie", "Film", movieToWatch))
            if (generalNotes.isNotBlank()) add(WeeklyGoalEntry("legacy_notes", "Not", generalNotes))
        }
    }

    val isEmpty: Boolean
        get() = resolvedGoals().isEmpty()

    val hasSundayReview: Boolean
        get() = sundayCompleted ||
            productivityTag != ProductivityTag.NONE ||
            sundayReviewNote.isNotBlank()
}

@JsonClass(generateAdapter = true)
data class TimeCapsuleItem(
    val id: String,
    val title: String,
    val content: String,
    val createdDateKey: String,
    val unlockDateKey: String,
    val opened: Boolean = false,
    val openedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class UserProfile(
    val name: String = "Sinan K.",
    val age: Int? = null,
    val heightCm: Int? = null,
    val currentWeightKg: Float? = null,
    val targetWeightKg: Float? = null,
    val motto: String = "",
    val avatarBase64: String = ""
) {
    val initials: String
        get() {
            val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            return when {
                parts.isEmpty() -> "SK"
                parts.size == 1 -> parts[0].take(2).uppercase()
                else -> "${parts.first().first()}${parts.last().first()}".uppercase()
            }
        }
}

@JsonClass(generateAdapter = true)
data class BodyMeasurement(
    val id: String,
    val dateKey: String,
    val weightKg: Float? = null,
    val waistCm: Float? = null,
    val leftArmCm: Float? = null,
    val rightArmCm: Float? = null,
    val chestCm: Float? = null,
    val hipCm: Float? = null,
    val bodyFatPercent: Float? = null,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class UiPrefs(
    val sidebarCollapsed: Boolean = false,
    val lastBackupAt: Long? = null,
    val isDemoLoaded: Boolean = false,
    val initialized: Boolean = true,
    val backgroundTheme: AppBackgroundTheme = AppBackgroundTheme.DARK,
    val accentColor: AppAccentColor = AppAccentColor.LIME,
    val leftStripModule: BottomStripModule = BottomStripModule.RECENT_WORDS,
    val rightStripModule: BottomStripModule = BottomStripModule.LATIN_TERMS,
    val quickNotesLeft: String = "",
    val quickNotesRight: String = "",
    val yearlyBookGoal: Int = 12,
    val yearlyMovieGoal: Int = 24,
    val flashcardBonusXp: Int = 0
)

@JsonClass(generateAdapter = true)
data class HabitatSnapshot(
    val schemaVersion: Int = 3,
    val exportedAt: Long = System.currentTimeMillis(),
    val habits: List<Habit> = emptyList(),
    val logs: List<HabitLog> = emptyList(),
    val journals: List<JournalEntry> = emptyList(),
    val books: List<BookItem> = emptyList(),
    val movies: List<MovieItem> = emptyList(),
    val words: List<EnglishWordItem> = emptyList(),
    val latinTerms: List<LatinTermItem> = emptyList(),
    val weeklyPlans: List<WeeklyPlanItem> = emptyList(),
    val timeCapsules: List<TimeCapsuleItem> = emptyList(),
    val profile: UserProfile = UserProfile(),
    val measurements: List<BodyMeasurement> = emptyList(),
    val uiPrefs: UiPrefs = UiPrefs()
)
