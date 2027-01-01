package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        HabitEntity::class,
        HabitLogEntity::class,
        JournalEntity::class,
        BookEntity::class,
        MovieEntity::class,
        EnglishWordEntity::class,
        LatinTermEntity::class,
        WeeklyPlanEntity::class,
        TimeCapsuleEntity::class,
        UserProfileEntity::class,
        BodyMeasurementEntity::class,
        UiPrefsEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class HabitatDatabase : RoomDatabase() {
    abstract fun habitatDao(): HabitatDao

    companion object {
        @Volatile
        private var INSTANCE: HabitatDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE books ADD COLUMN rating REAL")
                db.execSQL("ALTER TABLE books ADD COLUMN genre TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE books ADD COLUMN finishedDate TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE books ADD COLUMN coverBase64 TEXT NOT NULL DEFAULT ''")

                db.execSQL("ALTER TABLE movies ADD COLUMN director TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE movies ADD COLUMN mediaType TEXT NOT NULL DEFAULT 'MOVIE'")
                db.execSQL("ALTER TABLE movies ADD COLUMN status TEXT NOT NULL DEFAULT 'FINISHED'")
                db.execSQL("ALTER TABLE movies ADD COLUMN ratingOutOf5 REAL")
                db.execSQL("ALTER TABLE movies ADD COLUMN genre TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE movies ADD COLUMN coverBase64 TEXT NOT NULL DEFAULT ''")

                db.execSQL("ALTER TABLE weekly_plans ADD COLUMN productivityTag TEXT NOT NULL DEFAULT 'NONE'")
                db.execSQL("ALTER TABLE weekly_plans ADD COLUMN sundayReviewNote TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE weekly_plans ADD COLUMN sundayCompleted INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE ui_prefs ADD COLUMN backgroundTheme TEXT NOT NULL DEFAULT 'DARK'")
                db.execSQL("ALTER TABLE ui_prefs ADD COLUMN accentColor TEXT NOT NULL DEFAULT 'LIME'")
                db.execSQL("ALTER TABLE ui_prefs ADD COLUMN leftStripModule TEXT NOT NULL DEFAULT 'RECENT_WORDS'")
                db.execSQL("ALTER TABLE ui_prefs ADD COLUMN rightStripModule TEXT NOT NULL DEFAULT 'LATIN_TERMS'")
                db.execSQL("ALTER TABLE ui_prefs ADD COLUMN quickNotesLeft TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE ui_prefs ADD COLUMN quickNotesRight TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE ui_prefs ADD COLUMN yearlyBookGoal INTEGER NOT NULL DEFAULT 12")
                db.execSQL("ALTER TABLE ui_prefs ADD COLUMN yearlyMovieGoal INTEGER NOT NULL DEFAULT 24")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS user_profile (
                        id INTEGER NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        age INTEGER,
                        heightCm INTEGER,
                        currentWeightKg REAL,
                        targetWeightKg REAL,
                        motto TEXT NOT NULL,
                        avatarBase64 TEXT NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS body_measurements (
                        id TEXT NOT NULL PRIMARY KEY,
                        dateKey TEXT NOT NULL,
                        weightKg REAL,
                        waistCm REAL,
                        leftArmCm REAL,
                        rightArmCm REAL,
                        chestCm REAL,
                        hipCm REAL,
                        bodyFatPercent REAL,
                        note TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        /**
         * Non-destructive migration from v2 to v3: preserves 100% of existing user habits,
         * logs, journals, profile, measurements, books, movies, words, Latin terms, and plans.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE habits ADD COLUMN targetMinutes INTEGER")
                db.execSQL("ALTER TABLE english_words ADD COLUMN masteryLevel INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE english_words ADD COLUMN lastReviewedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE latin_terms ADD COLUMN masteryLevel INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE latin_terms ADD COLUMN lastReviewedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE weekly_plans ADD COLUMN customGoalsJson TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE ui_prefs ADD COLUMN flashcardBonusXp INTEGER NOT NULL DEFAULT 0")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS time_capsules (
                        id TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        content TEXT NOT NULL,
                        createdDateKey TEXT NOT NULL,
                        unlockDateKey TEXT NOT NULL,
                        opened INTEGER NOT NULL DEFAULT 0,
                        openedAt INTEGER,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): HabitatDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HabitatDatabase::class.java,
                    "habitat_v1.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
