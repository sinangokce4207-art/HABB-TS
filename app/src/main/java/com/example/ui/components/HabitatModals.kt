package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.EnglishWordItem
import com.example.data.model.LatinTermItem
import com.example.data.model.WeeklyGoalEntry
import com.example.data.model.WeeklyPlanItem
import com.example.data.stats.StatsCalculator
import com.example.ui.theme.LocalHabitatColors
import com.example.ui.viewmodel.ArchiveTab
import com.example.ui.viewmodel.ConceptsSubMode
import com.example.ui.viewmodel.HabitatUiState
import com.example.ui.viewmodel.StatModalMetric
import com.example.util.DateUtils
import java.util.Locale
import java.util.UUID

@Composable
fun WordDetailModal(
    item: EnglishWordItem,
    onDismiss: () -> Unit,
    onOpenArchive: () -> Unit
) {
    val c = LocalHabitatColors.current
    HabitatDialog(
        title = item.word,
        subtitle = "İngilizce Kelime • ${DateUtils.formatFullDateTr(item.dateKey)}",
        onDismiss = onDismiss
    ) {
        Text("Türkçe Anlamı", style = MaterialTheme.typography.labelMedium, color = c.textMuted)
        Spacer(Modifier.height(4.dp))
        Text(item.meaning, style = MaterialTheme.typography.titleMedium, color = c.accent)
        if (item.exampleSentence.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Text("Örnek Cümle", style = MaterialTheme.typography.labelMedium, color = c.textMuted)
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(c.bgInput)
                    .border(1.dp, c.border, RoundedCornerShape(8.dp))
                    .padding(10.dp)
            ) {
                Text(item.exampleSentence, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            HabitatPillButton(text = "Arşivde Aç", accentStyle = true, onClick = {
                onDismiss()
                onOpenArchive()
            })
        }
    }
}

@Composable
fun LatinTermDetailModal(
    item: LatinTermItem,
    onDismiss: () -> Unit,
    onOpenArchive: () -> Unit
) {
    val c = LocalHabitatColors.current
    HabitatDialog(
        title = item.term,
        subtitle = buildString {
            append("Latince Terim")
            if (item.category.isNotBlank()) append(" • ${item.category}")
            append(" • ${DateUtils.formatFullDateTr(item.dateKey)}")
        },
        onDismiss = onDismiss
    ) {
        Text("Türkçe Anlamı", style = MaterialTheme.typography.labelMedium, color = c.textMuted)
        Spacer(Modifier.height(4.dp))
        Text(item.meaning, style = MaterialTheme.typography.titleMedium, color = c.accent)
        if (item.category.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text("Ders / Sistem: ${item.category}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        }
        if (item.note.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Text("Not", style = MaterialTheme.typography.labelMedium, color = c.textMuted)
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(c.bgInput)
                    .border(1.dp, c.border, RoundedCornerShape(8.dp))
                    .padding(10.dp)
            ) {
                Text(item.note, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            HabitatPillButton(text = "Arşivde Aç", accentStyle = true, onClick = {
                onDismiss()
                onOpenArchive()
            })
        }
    }
}

@Composable
fun DayDetailModal(
    dateKey: String,
    state: HabitatUiState,
    onToggleDailyHabit: (String, String) -> Unit,
    onSaveJournal: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalHabitatColors.current
    val editable = DateUtils.isEditableDate(dateKey, state.todayKey)
    val dailyHabits = remember(state.habits, state.logSet, dateKey) {
        StatsCalculator.activeDailyHabitsForDate(state.habits, dateKey, state.logSet)
    }
    val progress = remember(state.habits, state.logSet, dateKey) {
        StatsCalculator.computeDayProgress(state.habits, state.logSet, dateKey)
    }
    val existingJournal = remember(state.journals, dateKey) {
        state.journals.find { it.dateKey == dateKey }?.content.orEmpty()
    }
    var journalDraft by remember(dateKey, existingJournal) { mutableStateOf(existingJournal) }

    HabitatDialog(
        title = DateUtils.formatFullDateTr(dateKey),
        subtitle = if (editable) {
            "%${progress.percentage} (${progress.completedCount}/${progress.totalCount}) • Düzenlenebilir"
        } else {
            "%${progress.percentage} (${progress.completedCount}/${progress.totalCount}) • Salt okunur geçmiş gün"
        },
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 460.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("GÜNLÜK ALIŞKANLIKLAR", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
            Spacer(Modifier.height(8.dp))

            if (dailyHabits.isEmpty()) {
                Text("Bu tarih için tanımlı alışkanlık bulunmuyor.", style = MaterialTheme.typography.bodySmall, color = c.textMuted)
            } else {
                dailyHabits.forEach { habit ->
                    val checked = StatsCalculator.isCompleted(state.logSet, dateKey, habit.id)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = editable) { onToggleDailyHabit(dateKey, habit.id) }
                            .padding(vertical = 10.dp, horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HabitatCheckbox(checked = checked, enabled = editable)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = habit.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (checked) c.textPrimary else c.textSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        if (habit.subLabel.isNotBlank()) {
                            Text(habit.subLabel, style = MaterialTheme.typography.labelMedium.tabular(), color = c.textMuted)
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = c.border)
            Spacer(Modifier.height(12.dp))

            Text("GÜNLÜK NOTU", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
            Spacer(Modifier.height(8.dp))

            if (editable) {
                HabitatTextField(
                    value = journalDraft,
                    onValueChange = { journalDraft = it },
                    label = "",
                    placeholder = "Bugün için not yaz...",
                    singleLine = false,
                    minLines = 3,
                    maxLines = 5
                )
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    HabitatPillButton(
                        text = "Kaydet",
                        solidAccent = true,
                        onClick = { onSaveJournal(dateKey, journalDraft) },
                        leadingIcon = {
                            Icon(Icons.Default.Check, contentDescription = null, tint = c.onAccent, modifier = Modifier.size(16.dp))
                        }
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(c.bgInput)
                        .border(1.dp, c.border, RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = existingJournal.ifBlank { "Bu gün için günlük kaydı yok." },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (existingJournal.isBlank()) c.textMuted else c.textPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun WeeklyGoalsEditorModal(
    weekKey: String,
    initialPlan: WeeklyPlanItem?,
    onDismiss: () -> Unit,
    onSaveGoals: (String, List<WeeklyGoalEntry>) -> Unit
) {
    val c = LocalHabitatColors.current
    val editableGoals = remember(weekKey, initialPlan) {
        val existing = initialPlan?.resolvedGoals().orEmpty()
        mutableStateListOf<WeeklyGoalEntry>().apply {
            if (existing.isEmpty()) {
                add(WeeklyGoalEntry(id = "goal_${UUID.randomUUID().toString().take(8)}", label = "Ders", value = ""))
            } else {
                addAll(existing)
            }
        }
    }

    HabitatDialog(
        title = "Haftanın Amacı",
        subtitle = "${DateUtils.getIsoWeekRangeLabel(weekKey)} • İstediğin kadar hedef ekle, düzenle veya sil",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 460.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            editableGoals.forEachIndexed { idx, entry ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(c.bgCardSubtle)
                        .border(1.dp, c.border, RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    editableGoals[idx] = entry.copy(completed = !entry.completed)
                                }
                                .padding(4.dp)
                        ) {
                            HabitatCheckbox(checked = entry.completed, enabled = true)
                        }
                        HabitatTextField(
                            value = entry.label,
                            onValueChange = { newLabel -> editableGoals[idx] = entry.copy(label = newLabel) },
                            label = "Kategori / Başlık",
                            placeholder = "Örn: Ders, Kitap, Proje...",
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { editableGoals.removeAt(idx) }) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Amacı sil",
                                tint = c.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    HabitatTextField(
                        value = entry.value,
                        onValueChange = { newVal -> editableGoals[idx] = entry.copy(value = newVal) },
                        label = "Amaç / Detay",
                        placeholder = "Bu hafta neyi tamamlamak istiyorsun?",
                        singleLine = false,
                        minLines = 1,
                        maxLines = 3
                    )
                }
            }

            HabitatPillButton(
                text = "Yeni Amaç Ekle",
                accentStyle = true,
                onClick = {
                    editableGoals.add(
                        WeeklyGoalEntry(
                            id = "goal_${UUID.randomUUID().toString().take(8)}",
                            label = "",
                            value = ""
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_weekly_goal_row_button"),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        tint = c.accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )

            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                HabitatPillButton(text = "İptal", onClick = onDismiss)
                Spacer(Modifier.width(8.dp))
                HabitatPillButton(
                    text = "Kaydet",
                    solidAccent = true,
                    onClick = {
                        onSaveGoals(weekKey, editableGoals.toList())
                        onDismiss()
                    },
                    modifier = Modifier.testTag("save_weekly_goals_button")
                )
            }
        }
    }
}

@Composable
fun YearlyStatDetailModal(
    metric: StatModalMetric,
    year: Int,
    state: HabitatUiState,
    onDismiss: () -> Unit,
    onNavigateArchive: (ArchiveTab, ConceptsSubMode?) -> Unit
) {
    val c = LocalHabitatColors.current
    val summary = remember(year, state.todayKey, state.habits, state.logs, state.journals, state.latinTerms, state.movies) {
        StatsCalculator.computeYearlyStats(
            year = year,
            todayKey = state.todayKey,
            habits = state.habits,
            logs = state.logs,
            journals = state.journals,
            latinTerms = state.latinTerms,
            movies = state.movies
        )
    }

    val totalDisplay = when (metric) {
        StatModalMetric.PAGES -> "${summary.totalPages} Sayfa"
        StatModalMetric.WORDS -> "${summary.totalWords} Kelime"
        StatModalMetric.STUDY -> "${summary.totalStudyHours} Saat Ders"
        StatModalMetric.MOVIES -> "${summary.totalMovies} Film"
        StatModalMetric.WORKOUT -> "${summary.totalWorkoutMinutes} Dk Spor"
        StatModalMetric.LATIN -> "${summary.recordedLatinTerms} Terim"
        StatModalMetric.JOURNALS -> "${summary.journalDaysCount} Gün"
    }

    val targetNav: Pair<ArchiveTab, ConceptsSubMode?>? = when (metric) {
        StatModalMetric.PAGES -> ArchiveTab.BOOKS to null
        StatModalMetric.WORDS -> ArchiveTab.CONCEPTS to ConceptsSubMode.ENGLISH_WORDS
        StatModalMetric.STUDY -> ArchiveTab.WEEKLY_PLAN to null
        StatModalMetric.MOVIES -> ArchiveTab.MOVIES to null
        StatModalMetric.WORKOUT -> null
        StatModalMetric.LATIN -> ArchiveTab.CONCEPTS to ConceptsSubMode.LATIN_TERMS
        StatModalMetric.JOURNALS -> ArchiveTab.JOURNAL to null
    }

    HabitatDialog(
        title = "${metric.titleTr} ($year)",
        subtitle = "Yıllık alışkanlık tik toplamı ve arşiv özeti",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 420.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(c.bgCardSubtle)
                    .border(1.dp, c.border, RoundedCornerShape(10.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Text(
                        text = if (metric == StatModalMetric.LATIN || metric == StatModalMetric.JOURNALS) {
                            "$year Yılı Arşiv Toplamı"
                        } else {
                            "$year Yılı Alışkanlık Tik Toplamı"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = c.textSecondary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(totalDisplay, style = MaterialTheme.typography.headlineSmall.tabular(), color = c.accent)
                }
            }

            Spacer(Modifier.height(14.dp))

            when (metric) {
                StatModalMetric.PAGES -> {
                    Text("ARŞİVDEKİ KİTAPLAR (${state.books.size})", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
                    Spacer(Modifier.height(8.dp))
                    if (state.books.isEmpty()) {
                        Text("Henüz kitap kaydı eklenmedi.", style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                    } else {
                        state.books.forEach { book ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(book.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = c.textPrimary)
                                    if (book.author.isNotBlank()) {
                                        Text(book.author, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                                    }
                                }
                                Text(
                                    text = "${book.readPages}/${book.totalPages} • ${book.status.labelTr}",
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    color = c.accent
                                )
                            }
                            HorizontalDivider(color = c.border)
                        }
                    }
                }
                StatModalMetric.WORDS -> {
                    Text("ARŞİVDEKİ KELİMELER (${state.words.size})", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
                    Spacer(Modifier.height(8.dp))
                    if (state.words.isEmpty()) {
                        Text("Henüz İngilizce kelime eklenmedi.", style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                    } else {
                        state.words.take(20).forEach { w ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(w.word, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = c.accent)
                                Spacer(Modifier.width(8.dp))
                                Text(w.meaning, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
                            }
                            HorizontalDivider(color = c.border)
                        }
                    }
                }
                StatModalMetric.MOVIES -> {
                    Text("ARŞİVDEKİ FİLMLER & DİZİLER (${state.movies.size})", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
                    Spacer(Modifier.height(8.dp))
                    if (state.movies.isEmpty()) {
                        Text("Henüz film/dizi kaydı eklenmedi.", style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                    } else {
                        state.movies.forEach { m ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(m.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = c.textPrimary)
                                    Text("${m.mediaType.labelTr} • ${DateUtils.formatShortDateTr(m.watchedDate)}", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                                }
                                m.effectiveStarRating?.let { stars ->
                                    Text("★ ${String.format(Locale.US, "%.1f", stars)}", style = MaterialTheme.typography.labelMedium.tabular(), color = c.accent)
                                }
                            }
                            HorizontalDivider(color = c.border)
                        }
                    }
                }
                StatModalMetric.LATIN -> {
                    Text("KAYITLI LATİNCE TERİMLER (${state.latinTerms.size})", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
                    Spacer(Modifier.height(8.dp))
                    if (state.latinTerms.isEmpty()) {
                        Text("Henüz Latince terim eklenmedi.", style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                    } else {
                        state.latinTerms.take(20).forEach { t ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(t.term, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = c.accent)
                                Spacer(Modifier.width(8.dp))
                                Text(t.meaning, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
                            }
                            HorizontalDivider(color = c.border)
                        }
                    }
                }
                StatModalMetric.STUDY -> {
                    Text("HAFTALIK DERS PLANLARI", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
                    Spacer(Modifier.height(8.dp))
                    val studyPlans = state.weeklyPlans.filter { it.studyFocus.isNotBlank() }
                    if (studyPlans.isEmpty()) {
                        Text("Henüz haftalık ders planı kaydedilmedi.", style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                    } else {
                        studyPlans.take(12).forEach { p ->
                            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                                Text(DateUtils.getIsoWeekRangeLabel(p.weekKey), style = MaterialTheme.typography.labelSmall, color = c.accent)
                                Text(p.studyFocus, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
                            }
                            HorizontalDivider(color = c.border)
                        }
                    }
                }
                StatModalMetric.WORKOUT -> {
                    Text(
                        text = "Toplam spor süresi doğrudan günlük spor alışkanlığı tiklerinizden hesaplanır.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary
                    )
                }
                StatModalMetric.JOURNALS -> {
                    val yearJournals = state.journals.filter { it.dateKey.startsWith("$year-") && it.content.isNotBlank() }
                    Text("GÜNLÜK KAYITLARI (${yearJournals.size})", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
                    Spacer(Modifier.height(8.dp))
                    if (yearJournals.isEmpty()) {
                        Text("Bu yıl henüz günlük yazılmadı.", style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                    } else {
                        yearJournals.take(15).forEach { j ->
                            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                                Text(DateUtils.formatFullDateTr(j.dateKey), style = MaterialTheme.typography.labelSmall, color = c.accent)
                                Text(j.content, style = MaterialTheme.typography.bodySmall, color = c.textPrimary, maxLines = 2)
                            }
                            HorizontalDivider(color = c.border)
                        }
                    }
                }
            }

            if (targetNav != null) {
                Spacer(Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    HabitatPillButton(
                        text = "Arşiv > ${targetNav.first.labelTr}",
                        accentStyle = true,
                        onClick = {
                            onDismiss()
                            onNavigateArchive(targetNav.first, targetNav.second)
                        }
                    )
                }
            }
        }
    }
}
