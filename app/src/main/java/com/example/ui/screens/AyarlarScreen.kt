package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppAccentColor
import com.example.data.model.AppBackgroundTheme
import com.example.data.model.Habit
import com.example.data.model.HabitFrequency
import com.example.data.model.MetricGroup
import com.example.ui.components.HabitatCard
import com.example.ui.components.HabitatDialog
import com.example.ui.components.HabitatPillButton
import com.example.ui.components.HabitatTextField
import com.example.ui.theme.LocalHabitatColors
import com.example.ui.theme.previewSwatchColor
import com.example.ui.viewmodel.HabitatUiState
import com.example.util.DateUtils
import com.example.util.toTurkishUpper

@Composable
fun AyarlarScreen(
    state: HabitatUiState,
    onSetBackgroundTheme: (AppBackgroundTheme) -> Unit,
    onSetAccentColor: (AppAccentColor) -> Unit,
    onAddHabit: (String, HabitFrequency, String, Int, String, MetricGroup, Int?) -> Unit,
    onUpdateHabit: (Habit) -> Unit,
    onArchiveHabit: (Habit) -> Unit,
    onRestoreHabit: (Habit) -> Unit,
    onMoveHabit: (Habit, Boolean) -> Unit,
    onTriggerExportJson: () -> Unit,
    onTriggerImportJson: () -> Unit,
    onConfirmImport: () -> Unit,
    onCancelImport: () -> Unit,
    onLoadDemoData: () -> Unit,
    onClearOrResetAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    var showCreateHabit by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }
    var showDemoConfirm by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    val activeDaily = remember(state.habits) {
        state.habits.filter { !it.archived && it.frequency == HabitFrequency.DAILY }.sortedBy { it.sortOrder }
    }
    val activeWeekly = remember(state.habits) {
        state.habits.filter { !it.archived && it.frequency == HabitFrequency.WEEKLY }.sortedBy { it.sortOrder }
    }
    val archivedHabits = remember(state.habits) {
        state.habits.filter { it.archived }.sortedByDescending { it.archivedAt.orEmpty() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "AYARLAR",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            ),
            color = c.textPrimary
        )

        // 0. Appearance & Theme System (3 Background Themes + 5 Accent Colors — placed in Ayarlar per user request)
        HabitatCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
            Text(
                text = "GÖRÜNÜM VE TEMA",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = c.textPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Arka plan temasını ve vurgu rengini seçin; tüm sekmeler ve grafikler anında güncellenir.",
                style = MaterialTheme.typography.labelSmall,
                color = c.textMuted
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = "ARKA PLAN TEMASI",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = c.textSecondary
            )
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppBackgroundTheme.entries.forEach { theme ->
                    val selected = state.uiPrefs.backgroundTheme == theme
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSetBackgroundTheme(theme) }
                            .testTag("theme_bg_${theme.name.lowercase()}"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) c.accentTint else c.bgCardSubtle,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) c.accent else c.border
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(theme.previewSwatchColor())
                                    .border(1.dp, c.borderStrong, CircleShape)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = theme.labelTr,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) c.accent else c.textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "VURGU RENGİ",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = c.textSecondary
            )
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AppAccentColor.entries.forEach { accentOption ->
                    val selected = state.uiPrefs.accentColor == accentOption
                    val swatch = accentOption.previewSwatchColor()
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSetAccentColor(accentOption) }
                            .testTag("theme_accent_${accentOption.name.lowercase()}")
                            .padding(vertical = 6.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) c.textPrimary else c.borderStrong,
                                    shape = CircleShape
                                )
                                .padding(4.dp)
                                .clip(CircleShape)
                                .background(swatch),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = accentOption.labelTr,
                                    tint = if (accentOption == AppAccentColor.RUBY || accentOption == AppAccentColor.PURPLE) Color.White else Color.Black,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = accentOption.labelTr,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (selected) c.accent else c.textSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 1. Habit Management
        HabitatCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ALIŞKANLIK YÖNETİMİ",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = c.textPrimary
                    )
                    Text(
                        text = "Ekle, düzenle, sırala veya geçmişi bozmadan arşivle.",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.textMuted
                    )
                }
                HabitatPillButton(
                    text = "Yeni Ekle",
                    solidAccent = true,
                    onClick = { showCreateHabit = true },
                    modifier = Modifier.testTag("settings_add_habit_button"),
                    leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, tint = c.onAccent, modifier = Modifier.size(16.dp)) }
                )
            }

            Spacer(Modifier.height(14.dp))
            Text("GÜNLÜK (${activeDaily.size})", style = MaterialTheme.typography.labelMedium, color = c.accent)
            Spacer(Modifier.height(6.dp))

            if (activeDaily.isEmpty()) {
                Text("Aktif günlük alışkanlık yok.", style = MaterialTheme.typography.bodySmall, color = c.textMuted)
            } else {
                activeDaily.forEachIndexed { idx, habit ->
                    HabitManageRow(
                        habit = habit,
                        canMoveUp = idx > 0,
                        canMoveDown = idx < activeDaily.lastIndex,
                        onMoveUp = { onMoveHabit(habit, true) },
                        onMoveDown = { onMoveHabit(habit, false) },
                        onEdit = { editingHabit = habit },
                        onArchive = { onArchiveHabit(habit) }
                    )
                    if (idx < activeDaily.lastIndex) HorizontalDivider(color = c.border)
                }
            }

            Spacer(Modifier.height(14.dp))
            Text("HAFTALIK (${activeWeekly.size})", style = MaterialTheme.typography.labelMedium, color = c.accent)
            Spacer(Modifier.height(6.dp))

            if (activeWeekly.isEmpty()) {
                Text("Aktif haftalık alışkanlık yok.", style = MaterialTheme.typography.bodySmall, color = c.textMuted)
            } else {
                activeWeekly.forEachIndexed { idx, habit ->
                    HabitManageRow(
                        habit = habit,
                        canMoveUp = idx > 0,
                        canMoveDown = idx < activeWeekly.lastIndex,
                        onMoveUp = { onMoveHabit(habit, true) },
                        onMoveDown = { onMoveHabit(habit, false) },
                        onEdit = { editingHabit = habit },
                        onArchive = { onArchiveHabit(habit) }
                    )
                    if (idx < activeWeekly.lastIndex) HorizontalDivider(color = c.border)
                }
            }

            if (archivedHabits.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = c.border)
                Spacer(Modifier.height(12.dp))
                Text("ARŞİVLENENLER (${archivedHabits.size})", style = MaterialTheme.typography.labelMedium, color = c.textMuted)
                Spacer(Modifier.height(6.dp))
                archivedHabits.forEach { habit ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(habit.title, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                            Text(
                                text = "Arşivlendi: ${habit.archivedAt ?: "-"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.textMuted
                            )
                        }
                        HabitatPillButton(
                            text = "Geri Yükle",
                            onClick = { onRestoreHabit(habit) },
                            leadingIcon = { Icon(Icons.Outlined.Restore, contentDescription = null, tint = c.textSecondary, modifier = Modifier.size(15.dp)) }
                        )
                    }
                }
            }
        }

        // 2. Data Safety (JSON Backup & Restore + Double-Protected Reset)
        HabitatCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
            Text(
                text = "VERİ GÜVENLİĞİ (YEDEKLEME)",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = c.textPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = state.uiPrefs.lastBackupAt?.let { "Son yedekleme: ${DateUtils.formatTimestampTr(it)}" }
                    ?: "Henüz yedekleme alınmadı • Profil, ölçümler, kültür arşivi, tema ve alışkanlıklar JSON dosyasına yedeklenir.",
                style = MaterialTheme.typography.labelSmall,
                color = c.textMuted
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HabitatPillButton(
                    text = "JSON Yedek İndir",
                    accentStyle = true,
                    onClick = onTriggerExportJson,
                    modifier = Modifier.weight(1f).testTag("export_json_button"),
                    leadingIcon = { Icon(Icons.Outlined.Download, contentDescription = null, tint = c.accent, modifier = Modifier.size(16.dp)) }
                )
                HabitatPillButton(
                    text = "JSON Yedek Yükle",
                    onClick = onTriggerImportJson,
                    modifier = Modifier.weight(1f).testTag("import_json_button"),
                    leadingIcon = { Icon(Icons.Outlined.Upload, contentDescription = null, tint = c.textSecondary, modifier = Modifier.size(16.dp)) }
                )
            }

            Spacer(Modifier.height(10.dp))

            HabitatPillButton(
                text = "Tüm Verileri Sıfırla",
                onClick = { showResetDialog = true },
                modifier = Modifier.fillMaxWidth().testTag("reset_all_data_button")
            )
        }

        // 3. Preview / Demo Helpers
        HabitatCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
            Text(
                text = "TEST / ÖNİZLEME YARDIMCILARI",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = c.textPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Profil ölçümlerini, kitap/film rafını, başarımları, grafikleri ve ısı haritasını örnek kayıtlarla doldurup test edebilirsiniz.",
                style = MaterialTheme.typography.labelSmall,
                color = c.textMuted
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HabitatPillButton(
                    text = "Demo Verisi Yükle",
                    accentStyle = true,
                    onClick = {
                        if (state.hasMeaningfulUserData && !state.uiPrefs.isDemoLoaded) {
                            showDemoConfirm = true
                        } else {
                            onLoadDemoData()
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("load_demo_data_button")
                )
                HabitatPillButton(
                    text = "Demo Verisini Temizle",
                    onClick = onClearOrResetAll,
                    modifier = Modifier.weight(1f).testTag("clear_demo_data_button")
                )
            }
        }

        // 4. Local App Info Footer
        HabitatCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HABBİTS • Çevrimdışı • Lokal",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.accent
                )
                Text(
                    text = DateUtils.formatFullDateTr(state.todayKey),
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textMuted
                )
            }
        }

        Spacer(Modifier.height(12.dp))
    }

    if (showCreateHabit || editingHabit != null) {
        HabitFormDialog(
            initial = editingHabit,
            onDismiss = {
                showCreateHabit = false
                editingHabit = null
            },
            onSave = { title, freq, subLabel, countPerTick, unit, metricGroup, targetMinutes ->
                val target = editingHabit
                if (target == null) {
                    onAddHabit(title, freq, subLabel, countPerTick, unit, metricGroup, targetMinutes)
                } else {
                    onUpdateHabit(
                        target.copy(
                            title = title.trim(),
                            frequency = freq,
                            subLabel = subLabel.trim(),
                            countPerTick = countPerTick.coerceAtLeast(0),
                            unit = unit.trim(),
                            metricGroup = metricGroup,
                            targetMinutes = targetMinutes?.takeIf { it > 0 }?.coerceIn(1, 240)
                        )
                    )
                }
            }
        )
    }

    if (showDemoConfirm) {
        HabitatDialog(
            title = "Mevcut Verilerin Üzerine Yazılsın mı?",
            subtitle = "Demo verisi yüklendiğinde mevcut kayıtlarınız silinir.",
            onDismiss = { showDemoConfirm = false }
        ) {
            Text(
                text = "Devam etmeden önce JSON yedek almanız önerilir.",
                style = MaterialTheme.typography.bodySmall,
                color = c.textSecondary
            )
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                HabitatPillButton(text = "İptal", onClick = { showDemoConfirm = false })
                Spacer(Modifier.width(8.dp))
                HabitatPillButton(
                    text = "Demo Yükle",
                    solidAccent = true,
                    onClick = {
                        showDemoConfirm = false
                        onLoadDemoData()
                    }
                )
            }
        }
    }

    state.pendingImportSnapshot?.let { snap ->
        HabitatDialog(
            title = "JSON Yedek Geri Yüklensin mi?",
            subtitle = "Şema v${snap.schemaVersion} • ${snap.habits.size} alışkanlık, ${snap.logs.size} kayıt",
            onDismiss = onCancelImport
        ) {
            Text(
                text = "Yedek dosyasını yüklemek mevcut tüm verilerinizin yerine geçecektir. Onaylıyor musunuz?",
                style = MaterialTheme.typography.bodySmall,
                color = c.textSecondary
            )
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                HabitatPillButton(text = "Vazgeç", onClick = onCancelImport)
                Spacer(Modifier.width(8.dp))
                HabitatPillButton(
                    text = "Yedeği Yükle",
                    solidAccent = true,
                    onClick = onConfirmImport
                )
            }
        }
    }

    if (showResetDialog) {
        var confirmInput by remember { mutableStateOf("") }
        val matches = confirmInput.trim().toTurkishUpper() == "SIFIRLA"

        HabitatDialog(
            title = "Tüm Verileri Sıfırla",
            subtitle = "Bu işlem tüm tikleri, günlükleri, ölçümleri, arşivi ve planları temizler.",
            onDismiss = { showResetDialog = false }
        ) {
            Text(
                text = "Onaylamak için aşağıdaki alana SIFIRLA yazın:",
                style = MaterialTheme.typography.bodySmall,
                color = c.textSecondary
            )
            Spacer(Modifier.height(10.dp))
            HabitatTextField(
                value = confirmInput,
                onValueChange = { confirmInput = it },
                label = "Onay Kodu",
                placeholder = "SIFIRLA"
            )
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                HabitatPillButton(text = "İptal", onClick = { showResetDialog = false })
                Spacer(Modifier.width(8.dp))
                HabitatPillButton(
                    text = "Sıfırla",
                    solidAccent = matches,
                    enabled = matches,
                    onClick = {
                        showResetDialog = false
                        onClearOrResetAll()
                    }
                )
            }
        }
    }
}

@Composable
private fun HabitManageRow(
    habit: Habit,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onEdit: () -> Unit,
    onArchive: () -> Unit
) {
    val c = LocalHabitatColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(habit.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = c.textPrimary)
            val meta = buildList {
                if (habit.subLabel.isNotBlank()) add("Etiket: ${habit.subLabel}")
                if (habit.countPerTick > 0 && habit.unit.isNotBlank()) add("+${habit.countPerTick} ${habit.unit}")
                habit.targetMinutes?.let { mins -> add("Odak: $mins dk") }
                if (habit.metricGroup != MetricGroup.NONE) add(habit.metricGroup.labelTr)
            }.joinToString(" • ")
            if (meta.isNotEmpty()) {
                Text(meta, style = MaterialTheme.typography.labelSmall, color = c.textMuted)
            }
        }
        IconButton(onClick = onMoveUp, enabled = canMoveUp) {
            Icon(
                Icons.Default.ArrowUpward,
                contentDescription = "Yukarı taşı",
                tint = if (canMoveUp) c.textSecondary else c.textMuted.copy(alpha = 0.25f),
                modifier = Modifier.size(17.dp)
            )
        }
        IconButton(onClick = onMoveDown, enabled = canMoveDown) {
            Icon(
                Icons.Default.ArrowDownward,
                contentDescription = "Aşağı taşı",
                tint = if (canMoveDown) c.textSecondary else c.textMuted.copy(alpha = 0.25f),
                modifier = Modifier.size(17.dp)
            )
        }
        IconButton(onClick = onEdit) {
            Icon(Icons.Outlined.Edit, contentDescription = "Düzenle", tint = c.textSecondary, modifier = Modifier.size(18.dp))
        }
        IconButton(onClick = onArchive) {
            Icon(Icons.Outlined.Archive, contentDescription = "Arşivle", tint = c.textMuted, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun HabitFormDialog(
    initial: Habit?,
    onDismiss: () -> Unit,
    onSave: (String, HabitFrequency, String, Int, String, MetricGroup, Int?) -> Unit
) {
    val c = LocalHabitatColors.current
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var frequency by remember { mutableStateOf(initial?.frequency ?: HabitFrequency.DAILY) }
    var subLabel by remember { mutableStateOf(initial?.subLabel.orEmpty()) }
    var countPerTick by remember { mutableStateOf(initial?.countPerTick?.takeIf { it > 0 }?.toString().orEmpty()) }
    var unit by remember { mutableStateOf(initial?.unit.orEmpty()) }
    var targetMinutes by remember { mutableStateOf(initial?.targetMinutes?.takeIf { it > 0 }?.toString().orEmpty()) }
    var metricGroup by remember { mutableStateOf(initial?.metricGroup ?: MetricGroup.NONE) }

    HabitatDialog(
        title = if (initial == null) "Yeni Alışkanlık" else "Alışkanlığı Düzenle",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HabitatTextField(value = title, onValueChange = { title = it }, label = "Alışkanlık Başlığı *")

            Text("Sıklık", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HabitatPillButton(
                    text = "Günlük",
                    selected = frequency == HabitFrequency.DAILY,
                    onClick = { frequency = HabitFrequency.DAILY },
                    modifier = Modifier.weight(1f)
                )
                HabitatPillButton(
                    text = "Haftalık",
                    selected = frequency == HabitFrequency.WEEKLY,
                    onClick = { frequency = HabitFrequency.WEEKLY },
                    modifier = Modifier.weight(1f)
                )
            }

            HabitatTextField(
                value = subLabel,
                onValueChange = { subLabel = it },
                label = "Opsiyonel Saat / Alt Etiket (örn. 07:00)"
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HabitatTextField(
                    value = countPerTick,
                    onValueChange = { countPerTick = it.filter(Char::isDigit) },
                    label = "Tik Başı Değer",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                HabitatTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = "Birim (örn. Sayfa)",
                    modifier = Modifier.weight(1f)
                )
            }

            if (frequency == HabitFrequency.DAILY) {
                HabitatTextField(
                    value = targetMinutes,
                    onValueChange = { targetMinutes = it.filter(Char::isDigit).take(3) },
                    label = "Varsayılan Odak Süresi (dk, opsiyonel)",
                    placeholder = "Örn: 30, 45, 60",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            Text("Yıllık İstatistik Grubu", style = MaterialTheme.typography.labelMedium, color = c.textSecondary)
            val groups = MetricGroup.entries.chunked(3)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                groups.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { g ->
                            HabitatPillButton(
                                text = g.labelTr,
                                selected = metricGroup == g,
                                onClick = {
                                    metricGroup = g
                                    if (unit.isBlank() && g.defaultUnit.isNotEmpty()) {
                                        unit = g.defaultUnit
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                HabitatPillButton(text = "İptal", onClick = onDismiss)
                Spacer(Modifier.width(8.dp))
                HabitatPillButton(
                    text = "Kaydet",
                    solidAccent = true,
                    enabled = title.isNotBlank(),
                    onClick = {
                        onSave(
                            title,
                            frequency,
                            subLabel,
                            countPerTick.toIntOrNull() ?: 0,
                            unit,
                            metricGroup,
                            if (frequency == HabitFrequency.DAILY) targetMinutes.toIntOrNull() else null
                        )
                        onDismiss()
                    }
                )
            }
        }
    }
}
