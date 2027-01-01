package com.example.data.demo

import com.example.data.model.BodyMeasurement
import com.example.data.model.BookItem
import com.example.data.model.BookStatus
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
import com.example.util.DateUtils

object DemoDataGenerator {

    fun defaultProfile(): UserProfile = UserProfile(name = "Sinan K.")

    fun defaultHabits(createdDateKey: String): List<Habit> = listOf(
        Habit(
            id = "habit_wake",
            title = "Aynı saatte kalk",
            frequency = HabitFrequency.DAILY,
            subLabel = "",
            countPerTick = 0,
            unit = "",
            metricGroup = MetricGroup.NONE,
            sortOrder = 0,
            createdAt = createdDateKey
        ),
        Habit(
            id = "habit_book",
            title = "5 sayfa kitap oku",
            frequency = HabitFrequency.DAILY,
            subLabel = "",
            countPerTick = 5,
            unit = "Sayfa",
            metricGroup = MetricGroup.PAGES,
            sortOrder = 1,
            createdAt = createdDateKey,
            targetMinutes = 15
        ),
        Habit(
            id = "habit_word",
            title = "1 İngilizce kelime",
            frequency = HabitFrequency.DAILY,
            subLabel = "",
            countPerTick = 1,
            unit = "Kelime",
            metricGroup = MetricGroup.WORDS,
            sortOrder = 2,
            createdAt = createdDateKey,
            targetMinutes = 10
        ),
        Habit(
            id = "habit_sport",
            title = "20 dk spor / yürüyüş",
            frequency = HabitFrequency.DAILY,
            subLabel = "",
            countPerTick = 20,
            unit = "Dk",
            metricGroup = MetricGroup.WORKOUT,
            sortOrder = 3,
            createdAt = createdDateKey,
            targetMinutes = 20
        ),
        Habit(
            id = "habit_study",
            title = "1 saat ders çalış",
            frequency = HabitFrequency.DAILY,
            subLabel = "",
            countPerTick = 1,
            unit = "Saat",
            metricGroup = MetricGroup.STUDY,
            sortOrder = 4,
            createdAt = createdDateKey,
            targetMinutes = 60
        ),
        Habit(
            id = "habit_movie",
            title = "Haftada 1 film izle",
            frequency = HabitFrequency.WEEKLY,
            subLabel = "",
            countPerTick = 1,
            unit = "Film",
            metricGroup = MetricGroup.MOVIES,
            sortOrder = 5,
            createdAt = createdDateKey
        ),
        Habit(
            id = "habit_plan",
            title = "Pazar haftalık plan",
            frequency = HabitFrequency.WEEKLY,
            subLabel = "",
            countPerTick = 0,
            unit = "",
            metricGroup = MetricGroup.NONE,
            sortOrder = 6,
            createdAt = createdDateKey
        )
    )

    /**
     * Generates a rich optional preview dataset ONLY when explicitly triggered from Ayarlar > Demo Verisi Yükle.
     */
    fun generateDemoSnapshot(todayKey: String, currentPrefs: UiPrefs): HabitatSnapshot {
        val startOfHistory = DateUtils.addDays(todayKey, -90)
        val habits = defaultHabits(startOfHistory).map { habit ->
            if (habit.id == "habit_wake") habit.copy(subLabel = "07:00") else habit
        }

        val dailyIds = habits.filter { it.frequency == HabitFrequency.DAILY }.map { it.id }
        val logs = mutableListOf<HabitLog>()
        val seenWeeks = mutableSetOf<String>()

        for (offset in -59..0) {
            val dKey = DateUtils.addDays(todayKey, offset)
            val weekKey = DateUtils.getIsoWeekKey(dKey)
            seenWeeks.add(weekKey)

            when {
                offset == 0 -> {
                    dailyIds.take(4).forEach { id ->
                        logs.add(HabitLog(periodKey = dKey, habitId = id, completed = true))
                    }
                }
                offset in -14..-1 -> {
                    dailyIds.forEach { id ->
                        logs.add(HabitLog(periodKey = dKey, habitId = id, completed = true))
                    }
                }
                else -> {
                    val hash = ((offset * -37) + 17) % 10
                    val count = when {
                        hash in 0..2 -> 5
                        hash in 3..5 -> 4
                        hash in 6..7 -> 3
                        hash == 8 -> 2
                        else -> 0
                    }
                    dailyIds.take(count).forEach { id ->
                        logs.add(HabitLog(periodKey = dKey, habitId = id, completed = true))
                    }
                }
            }
        }

        val thisWeek = DateUtils.getIsoWeekKey(todayKey)
        seenWeeks.sorted().forEachIndexed { index, wk ->
            if (wk == thisWeek) {
                logs.add(HabitLog(periodKey = wk, habitId = "habit_movie", completed = true))
            } else {
                if (index % 4 != 0) {
                    logs.add(HabitLog(periodKey = wk, habitId = "habit_movie", completed = true))
                }
                if (index % 3 != 0) {
                    logs.add(HabitLog(periodKey = wk, habitId = "habit_plan", completed = true))
                }
            }
        }

        val now = System.currentTimeMillis()
        val journals = listOf(
            JournalEntry(
                dateKey = todayKey,
                content = "Sabah erken kalkıp okuma ve kelime hedeflerini tamamladım. Akşam ders tekrarı ve yürüyüş iyi geldi.",
                updatedAt = now
            ),
            JournalEntry(
                dateKey = DateUtils.addDays(todayKey, -1),
                content = "Dün odaklanma yüksekti, tüm günlük hedefler eksiksiz tamamlandı.",
                updatedAt = now - 86_400_000L
            ),
            JournalEntry(
                dateKey = DateUtils.addDays(todayKey, -3),
                content = "Sinir sistemi notlarını özetledim ve yeni terimleri arşive ekledim.",
                updatedAt = now - 3 * 86_400_000L
            ),
            JournalEntry(
                dateKey = DateUtils.addDays(todayKey, -7),
                content = "Haftalık değerlendirme yapıldı, gelecek hafta için okuma temposu dengelendi.",
                updatedAt = now - 7 * 86_400_000L
            )
        )

        val books = listOf(
            BookItem(
                id = "demo_book_1",
                title = "Atomik Alışkanlıklar",
                author = "James Clear",
                totalPages = 320,
                readPages = 320,
                status = BookStatus.FINISHED,
                rating = 4.8f,
                genre = "Kişisel Gelişim",
                finishedDate = DateUtils.addDays(todayKey, -4),
                note = "Küçük günlük birikimlerin bileşik etkisini net örneklerle anlatıyor.",
                createdAt = now - 10_000L
            ),
            BookItem(
                id = "demo_book_2",
                title = "Derin Çalışma",
                author = "Cal Newport",
                totalPages = 296,
                readPages = 190,
                status = BookStatus.READING,
                rating = 4.5f,
                genre = "Verimlilik",
                note = "Dikkat dağıtmadan blok çalışma prensipleri çok pratik.",
                createdAt = now - 20_000L
            ),
            BookItem(
                id = "demo_book_3",
                title = "İnsanın Anlam Arayışı",
                author = "Viktor E. Frankl",
                totalPages = 168,
                readPages = 168,
                status = BookStatus.FINISHED,
                rating = 5.0f,
                genre = "Felsefe / Psikoloji",
                finishedDate = DateUtils.addDays(todayKey, -18),
                note = "Zorlu koşullarda içsel özgürlük ve amaç üzerine başyapıt.",
                createdAt = now - 30_000L
            ),
            BookItem(
                id = "demo_book_4",
                title = "Kısa Bilim Tarihi",
                author = "William Bynum",
                totalPages = 344,
                readPages = 344,
                status = BookStatus.FINISHED,
                rating = 4.4f,
                genre = "Tarih & Araştırma",
                finishedDate = DateUtils.addDays(todayKey, -36),
                note = "Bilimsel yöntemin gelişimini akıcı şekilde özetliyor.",
                createdAt = now - 40_000L
            )
        )

        val movies = listOf(
            MovieItem(
                id = "demo_movie_1",
                title = "Gattaca",
                director = "Andrew Niccol",
                mediaType = MediaType.MOVIE,
                status = MediaStatus.FINISHED,
                watchedDate = DateUtils.addDays(todayKey, -2),
                ratingOutOf5 = 4.8f,
                genre = "Bilimkurgu",
                note = "Kararlılık ve sınırları aşma üzerine güçlü bir bilim kurgu.",
                createdAt = now - 5_000L
            ),
            MovieItem(
                id = "demo_movie_2",
                title = "Whiplash",
                director = "Damien Chazelle",
                mediaType = MediaType.MOVIE,
                status = MediaStatus.FINISHED,
                watchedDate = DateUtils.addDays(todayKey, -9),
                ratingOutOf5 = 4.9f,
                genre = "Dram",
                note = "Disiplin, tempo ve tutku üzerine yoğun bir anlatım.",
                createdAt = now - 15_000L
            ),
            MovieItem(
                id = "demo_movie_3",
                title = "Arrival",
                director = "Denis Villeneuve",
                mediaType = MediaType.MOVIE,
                status = MediaStatus.FINISHED,
                watchedDate = DateUtils.addDays(todayKey, -16),
                ratingOutOf5 = 4.6f,
                genre = "Bilimkurgu",
                note = "Dil, zaman algısı ve iletişim üzerine etkileyici kurgu.",
                createdAt = now - 25_000L
            ),
            MovieItem(
                id = "demo_movie_4",
                title = "Severance",
                director = "Ben Stiller",
                mediaType = MediaType.SERIES,
                status = MediaStatus.WATCHING,
                watchedDate = todayKey,
                ratingOutOf5 = 4.7f,
                genre = "Gerilim",
                note = "Modern çalışma hayatına çarpıcı bir distopik bakış.",
                createdAt = now - 35_000L
            )
        )

        val words = listOf(
            EnglishWordItem("demo_w_1", "Resilience", "Dayanıklılık", "Daily routines build mental resilience over time.", todayKey, now - 1_000L),
            EnglishWordItem("demo_w_2", "Clarity", "Netlik", "Writing every evening brings clarity to complex goals.", DateUtils.addDays(todayKey, -1), now - 2_000L),
            EnglishWordItem("demo_w_3", "Momentum", "İvme", "Small wins create steady momentum.", DateUtils.addDays(todayKey, -2), now - 3_000L),
            EnglishWordItem("demo_w_4", "Diligent", "Özenli", "She remained diligent throughout the semester.", DateUtils.addDays(todayKey, -3), now - 4_000L),
            EnglishWordItem("demo_w_5", "Refine", "İyileştirmek", "Review notes weekly to refine your understanding.", DateUtils.addDays(todayKey, -4), now - 5_000L),
            EnglishWordItem("demo_w_6", "Endure", "Sürdürmek", "Sustainable habits endure beyond short bursts of motivation.", DateUtils.addDays(todayKey, -5), now - 6_000L),
            EnglishWordItem("demo_w_7", "Insight", "İçgörü", "Tracking patterns reveals practical insight.", DateUtils.addDays(todayKey, -6), now - 7_000L)
        )

        val latinTerms = listOf(
            LatinTermItem("demo_l_1", "Anterior", "Ön taraf", "Anatomi", "Vücudun ön yüzüne yakın konumu belirtir.", todayKey, now - 1_000L),
            LatinTermItem("demo_l_2", "Posterior", "Arka taraf", "Anatomi", "Vücudun arka yüzüne doğru olan yön.", DateUtils.addDays(todayKey, -1), now - 2_000L),
            LatinTermItem("demo_l_3", "Proximalis", "Gövdeye yakın", "Anatomi", "Ekstremitelerde başlangıç noktasına yakınlık.", DateUtils.addDays(todayKey, -2), now - 3_000L),
            LatinTermItem("demo_l_4", "Distalis", "Gövdeden uzak", "Anatomi", "Ekstremitelerde uç kısma yakınlık.", DateUtils.addDays(todayKey, -3), now - 4_000L),
            LatinTermItem("demo_l_5", "Lateralis", "Dış yan", "Anatomi", "Orta hattan uzaklaşan yönelimi ifade eder.", DateUtils.addDays(todayKey, -4), now - 5_000L),
            LatinTermItem("demo_l_6", "Cortex", "Dış kabuk", "Histoloji", "Organların dış tabakasını tanımlar.", DateUtils.addDays(todayKey, -5), now - 6_000L),
            LatinTermItem("demo_l_7", "Homeostasis", "İç denge", "Fizyoloji", "Organizmanın kararlı iç ortamını koruma mekanizması.", DateUtils.addDays(todayKey, -6), now - 7_000L)
        )

        val prevWeek1 = DateUtils.addIsoWeeks(thisWeek, -1)
        val prevWeek2 = DateUtils.addIsoWeeks(thisWeek, -2)

        val weeklyPlans = listOf(
            WeeklyPlanItem(
                weekKey = thisWeek,
                studyFocus = "Fizyoloji Tekrarı ve Sinir İletimi",
                movieToWatch = "Gattaca",
                bookToRead = "Derin Çalışma - Bölüm 3",
                generalNotes = "Sabah bloklarını aksatma",
                customGoals = listOf(
                    WeeklyGoalEntry("g1", "Ders", "Fizyoloji Tekrarı ve Sinir İletimi", completed = false),
                    WeeklyGoalEntry("g2", "Kitap", "Derin Çalışma - Bölüm 3", completed = true),
                    WeeklyGoalEntry("g3", "Film", "Gattaca", completed = true),
                    WeeklyGoalEntry("g4", "Spor", "Haftada 4 gün tempolu yürüyüş", completed = false)
                ),
                updatedAt = now
            ),
            WeeklyPlanItem(
                weekKey = prevWeek1,
                studyFocus = "Anatomi Tekrarı ve Özet Kartları",
                movieToWatch = "Whiplash",
                bookToRead = "Atomik Alışkanlıklar",
                generalNotes = "Sabah rutini eksiksiz oturdu",
                customGoals = listOf(
                    WeeklyGoalEntry("pg1", "Ders", "Anatomi Tekrarı ve Özet Kartları", completed = true),
                    WeeklyGoalEntry("pg2", "Kitap", "Atomik Alışkanlıklar", completed = true)
                ),
                updatedAt = now - 7 * 86_400_000L
            ),
            WeeklyPlanItem(
                weekKey = prevWeek2,
                studyFocus = "Histoloji Doku Tipleri",
                movieToWatch = "Arrival",
                bookToRead = "İnsanın Anlam Arayışı",
                generalNotes = "Yürüyüş süresi artırıldı",
                updatedAt = now - 14 * 86_400_000L
            )
        )

        val timeCapsules = listOf(
            TimeCapsuleItem(
                id = "demo_cap_1",
                title = "6 Ay Sonraki Kendime Mektup",
                content = "Bu notu yazdığımda günlük rutinlerimi yeni oturtuyordum. Umarım 6 ay sonra istikrarın meyvelerini topluyor ve hedeflerine bir adım daha yaklaşmış olursun.",
                createdDateKey = DateUtils.addDays(todayKey, -10),
                unlockDateKey = DateUtils.addDays(todayKey, 180),
                opened = false,
                createdAt = now - 10 * 86_400_000L
            ),
            TimeCapsuleItem(
                id = "demo_cap_2",
                title = "Yeni Dönem Hatırlatması",
                content = "Küçük adımları küçümseme. Her gün %100 disiplin, yıl sonunda bambaşka bir seviye demektir!",
                createdDateKey = DateUtils.addDays(todayKey, -30),
                unlockDateKey = todayKey,
                opened = false,
                createdAt = now - 30 * 86_400_000L
            )
        )

        val profile = UserProfile(
            name = "Sinan K.",
            age = 24,
            heightCm = 182,
            currentWeightKg = 76.5f,
            targetWeightKg = 75.0f,
            motto = "İstikrar her şeydir. Bugün dünden daha iyi ol.",
            avatarBase64 = ""
        )

        val measurements = listOf(
            BodyMeasurement(
                id = "demo_m_5",
                dateKey = todayKey,
                weightKg = 76.5f,
                waistCm = 82.0f,
                leftArmCm = 34.5f,
                rightArmCm = 34.8f,
                chestCm = 102.0f,
                hipCm = 96.0f,
                bodyFatPercent = 15.8f,
                note = "Yeni dönem formu",
                createdAt = now - 1_000L
            ),
            BodyMeasurement(
                id = "demo_m_4",
                dateKey = DateUtils.addDays(todayKey, -7),
                weightKg = 76.8f,
                waistCm = 82.5f,
                leftArmCm = 34.5f,
                rightArmCm = 34.7f,
                chestCm = 102.0f,
                hipCm = 96.5f,
                bodyFatPercent = 16.1f,
                note = "Haftalık rutin",
                createdAt = now - 2_000L
            ),
            BodyMeasurement(
                id = "demo_m_3",
                dateKey = DateUtils.addDays(todayKey, -14),
                weightKg = 77.2f,
                waistCm = 83.0f,
                leftArmCm = 34.4f,
                rightArmCm = 34.6f,
                chestCm = 103.0f,
                hipCm = 97.0f,
                bodyFatPercent = 16.5f,
                note = "Spora devam",
                createdAt = now - 3_000L
            ),
            BodyMeasurement(
                id = "demo_m_2",
                dateKey = DateUtils.addDays(todayKey, -21),
                weightKg = 77.5f,
                waistCm = 83.5f,
                leftArmCm = 34.2f,
                rightArmCm = 34.5f,
                chestCm = 103.0f,
                hipCm = 97.5f,
                bodyFatPercent = 16.9f,
                note = "İkinci ölçüm",
                createdAt = now - 4_000L
            ),
            BodyMeasurement(
                id = "demo_m_1",
                dateKey = DateUtils.addDays(todayKey, -28),
                weightKg = 78.0f,
                waistCm = 84.0f,
                leftArmCm = 34.0f,
                rightArmCm = 34.3f,
                chestCm = 104.0f,
                hipCm = 98.0f,
                bodyFatPercent = 17.4f,
                note = "Başlangıç",
                createdAt = now - 5_000L
            )
        )

        return HabitatSnapshot(
            schemaVersion = 3,
            exportedAt = now,
            habits = habits,
            logs = logs,
            journals = journals,
            books = books,
            movies = movies,
            words = words,
            latinTerms = latinTerms,
            weeklyPlans = weeklyPlans,
            timeCapsules = timeCapsules,
            profile = profile,
            measurements = measurements,
            uiPrefs = currentPrefs.copy(
                isDemoLoaded = true,
                initialized = true,
                yearlyBookGoal = 12,
                yearlyMovieGoal = 24
            )
        )
    }
}
