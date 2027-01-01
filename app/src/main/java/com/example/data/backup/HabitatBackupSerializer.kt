package com.example.data.backup

import com.example.data.model.HabitatSnapshot
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

/**
 * Safe versioned JSON backup serializer supporting v1, v2, and v3 schemas with full backward compatibility.
 */
object HabitatBackupSerializer {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(HabitatSnapshot::class.java).indent("  ")

    fun toJson(snapshot: HabitatSnapshot): String {
        return adapter.toJson(snapshot)
    }

    fun parseAndValidate(json: String): Result<HabitatSnapshot> {
        return try {
            val trimmed = json.trim()
            if (trimmed.isEmpty() || !trimmed.startsWith("{")) {
                return Result.failure(IllegalArgumentException("Geçersiz JSON dosya formatı."))
            }
            val parsed = adapter.fromJson(trimmed)
                ?: return Result.failure(IllegalArgumentException("Yedek dosyası çözümlenemedi."))
            if (parsed.schemaVersion < 1) {
                return Result.failure(IllegalArgumentException("Desteklenmeyen yedek şema sürümü."))
            }
            val cleanHabits = parsed.habits.filter { it.id.isNotBlank() && it.title.isNotBlank() }
            val cleanLogs = parsed.logs.filter { it.periodKey.isNotBlank() && it.habitId.isNotBlank() }
            val cleanMeasurements = parsed.measurements.filter { it.id.isNotBlank() && it.dateKey.isNotBlank() }
            val cleanCapsules = parsed.timeCapsules.filter { it.id.isNotBlank() && it.title.isNotBlank() }
            val safeProfile = parsed.profile.copy(
                name = parsed.profile.name.ifBlank { "Sinan K." }
            )
            Result.success(
                parsed.copy(
                    schemaVersion = 3,
                    habits = cleanHabits,
                    logs = cleanLogs,
                    measurements = cleanMeasurements,
                    timeCapsules = cleanCapsules,
                    profile = safeProfile,
                    uiPrefs = parsed.uiPrefs.copy(initialized = true)
                )
            )
        } catch (e: Exception) {
            Result.failure(
                IllegalArgumentException("Yedek dosyası bozuk veya uyumsuz: ${e.localizedMessage ?: "Bilinmeyen hata"}")
            )
        }
    }
}
