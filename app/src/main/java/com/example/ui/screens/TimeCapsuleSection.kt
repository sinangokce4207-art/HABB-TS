package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.TimeCapsuleItem
import com.example.ui.components.HabitatCard
import com.example.ui.components.HabitatDialog
import com.example.ui.components.HabitatPillButton
import com.example.ui.components.HabitatTextField
import com.example.ui.components.tabular
import com.example.ui.theme.LocalHabitatColors
import com.example.util.DateUtils

/**
 * Time Capsule sub-tab inside Arşiv & Kültür.
 * Users can seal notes to their future self with an unlock date.
 * Content remains hidden until [todayKey] >= unlockDateKey.
 */
@Composable
fun TimeCapsuleSection(
    capsules: List<TimeCapsuleItem>,
    todayKey: String,
    onCreateNew: () -> Unit,
    onOpenCapsule: (TimeCapsuleItem) -> Unit,
    onDeleteCapsule: (String) -> Unit
) {
    val c = LocalHabitatColors.current
    var viewingCapsule by remember { mutableStateOf<TimeCapsuleItem?>(null) }

    val readyCapsules = remember(capsules, todayKey) {
        capsules.filter { !it.opened && todayKey >= it.unlockDateKey }.sortedBy { it.unlockDateKey }
    }
    val lockedCapsules = remember(capsules, todayKey) {
        capsules.filter { !it.opened && todayKey < it.unlockDateKey }.sortedBy { it.unlockDateKey }
    }
    val openedCapsules = remember(capsules) {
        capsules.filter { it.opened }.sortedByDescending { it.openedAt ?: it.createdAt }
    }

    // Summary counters
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CapsuleMiniStat("Kilitli", lockedCapsules.size.toString(), false, Modifier.weight(1f))
        CapsuleMiniStat("Açılmaya Hazır", readyCapsules.size.toString(), readyCapsules.isNotEmpty(), Modifier.weight(1f))
        CapsuleMiniStat("Açılan", openedCapsules.size.toString(), false, Modifier.weight(1f))
    }

    Spacer(Modifier.height(14.dp))

    if (capsules.isEmpty()) {
        HabitatCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Outlined.HourglassTop,
                    contentDescription = null,
                    tint = c.accent,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Geleceğe ilk zaman kapsülünü bırak",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = c.textPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Kendine yazdığın notlar seçtiğin tarihe kadar mühürlü kalır; vakti geldiğinde açılıp arşivinde saklanır.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary
                )
                Spacer(Modifier.height(14.dp))
                HabitatPillButton(
                    text = "Yeni Kapsül Mühürle",
                    solidAccent = true,
                    onClick = onCreateNew,
                    modifier = Modifier.testTag("empty_create_capsule_btn"),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = c.onAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }
    } else {
        // 1. Ready to unlock section
        if (readyCapsules.isNotEmpty()) {
            Text(
                text = "AÇILMAYA HAZIR (${readyCapsules.size})",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = c.accent
            )
            Spacer(Modifier.height(8.dp))
            readyCapsules.forEach { cap ->
                HabitatCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .testTag("capsule_ready_${cap.id}"),
                    containerColor = c.accentTint,
                    borderColor = c.accent,
                    onClick = {
                        onOpenCapsule(cap)
                        viewingCapsule = cap.copy(opened = true)
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(c.accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LockOpen,
                                    contentDescription = null,
                                    tint = c.onAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = cap.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = c.textPrimary
                                )
                                Text(
                                    text = "Mühürlendi: ${DateUtils.formatShortDateTr(cap.createdDateKey)} • Açılış: ${DateUtils.formatShortDateTr(cap.unlockDateKey)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.textSecondary
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        HabitatPillButton(
                            text = "Kapsülü Aç",
                            solidAccent = true,
                            onClick = {
                                onOpenCapsule(cap)
                                viewingCapsule = cap.copy(opened = true)
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        // 2. Locked capsules
        if (lockedCapsules.isNotEmpty()) {
            Text(
                text = "KİLİTLİ KAPSÜLLER (${lockedCapsules.size})",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = c.textSecondary
            )
            Spacer(Modifier.height(8.dp))
            lockedCapsules.forEach { cap ->
                val remainingDays = DateUtils.daysBetween(todayKey, cap.unlockDateKey).coerceAtLeast(1)
                HabitatCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .testTag("capsule_locked_${cap.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(c.bgElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = "Kilitli",
                                    tint = c.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cap.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = c.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Açılış tarihi: ${DateUtils.formatFullDateTr(cap.unlockDateKey)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.textSecondary
                                )
                                Text(
                                    text = "İçerik açılış gününe kadar gizlidir",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.textMuted
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = c.bgElevated,
                                border = BorderStroke(1.dp, c.borderStrong)
                            ) {
                                Text(
                                    text = "$remainingDays gün kaldı",
                                    style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.Bold),
                                    color = c.accent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            IconButton(onClick = { onDeleteCapsule(cap.id) }) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = "Kapsülü sil",
                                    tint = c.textMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        // 3. Opened capsules archive
        if (openedCapsules.isNotEmpty()) {
            Text(
                text = "AÇILAN KAPSÜLLER (${openedCapsules.size})",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = c.textSecondary
            )
            Spacer(Modifier.height(8.dp))
            openedCapsules.forEach { cap ->
                HabitatCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .testTag("capsule_opened_${cap.id}"),
                    onClick = { viewingCapsule = cap }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MarkEmailRead,
                                contentDescription = null,
                                tint = c.accent,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cap.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = c.textPrimary
                                )
                                Text(
                                    text = "${DateUtils.formatShortDateTr(cap.createdDateKey)} → ${DateUtils.formatShortDateTr(cap.unlockDateKey)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.accent
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = cap.content,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.textSecondary,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(onClick = { onDeleteCapsule(cap.id) }) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Kapsülü sil",
                                tint = c.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    viewingCapsule?.let { cap ->
        HabitatDialog(
            title = cap.title,
            subtitle = "Yazıldığı tarih: ${DateUtils.formatFullDateTr(cap.createdDateKey)} • Açılış: ${DateUtils.formatFullDateTr(cap.unlockDateKey)}",
            onDismiss = { viewingCapsule = null }
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = c.bgCardSubtle,
                border = BorderStroke(1.dp, c.accent.copy(alpha = 0.5f))
            ) {
                Text(
                    text = cap.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textPrimary,
                    modifier = Modifier.padding(14.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                HabitatPillButton(
                    text = "Kapat",
                    solidAccent = true,
                    onClick = { viewingCapsule = null }
                )
            }
        }
    }
}

@Composable
private fun CapsuleMiniStat(
    label: String,
    value: String,
    highlight: Boolean,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    HabitatCard(
        modifier = modifier,
        borderColor = if (highlight) c.accent else c.border,
        containerColor = if (highlight) c.accentTint else c.bgCard,
        contentPadding = PaddingValues(12.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.tabular().copy(fontWeight = FontWeight.Bold),
            color = if (highlight) c.accent else c.textPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = c.textSecondary
        )
    }
}

@Composable
fun CreateTimeCapsuleDialog(
    todayKey: String,
    onDismiss: () -> Unit,
    onSave: (title: String, content: String, unlockDateKey: String) -> Unit
) {
    val c = LocalHabitatColors.current
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var unlockDateKey by remember { mutableStateOf(DateUtils.addMonths(todayKey, 3)) }

    val presets = listOf(
        "1 Ay" to DateUtils.addMonths(todayKey, 1),
        "3 Ay" to DateUtils.addMonths(todayKey, 3),
        "6 Ay" to DateUtils.addMonths(todayKey, 6),
        "1 Yıl" to DateUtils.addMonths(todayKey, 12)
    )
    val isValidDate = DateUtils.parseDateKey(unlockDateKey) != null

    HabitatDialog(
        title = "Yeni Zaman Kapsülü",
        subtitle = "Gelecekteki kendine mühürlü bir not bırak",
        onDismiss = onDismiss
    ) {
        HabitatTextField(
            value = title,
            onValueChange = { title = it },
            label = "Başlık",
            placeholder = "Örn: 6 Ay Sonraki Ben'e Mektup"
        )
        Spacer(Modifier.height(10.dp))
        HabitatTextField(
            value = content,
            onValueChange = { content = it },
            label = "Not İçeriği",
            placeholder = "Şu anki hedeflerini, hislerini veya hatırlamak istediğin şeyleri yaz...",
            singleLine = false,
            minLines = 4,
            maxLines = 7
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "AÇILIŞ TARİHİ",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = c.textSecondary
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            presets.forEach { (label, targetDate) ->
                HabitatPillButton(
                    text = label,
                    selected = unlockDateKey == targetDate,
                    onClick = { unlockDateKey = targetDate },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        HabitatTextField(
            value = unlockDateKey,
            onValueChange = { unlockDateKey = it.trim() },
            label = "Özel Tarih (YYYY-AA-GG)",
            placeholder = "2027-07-01"
        )
        if (!isValidDate) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Geçerli bir tarih formatı girin (YYYY-AA-GG).",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            HabitatPillButton(text = "İptal", onClick = onDismiss)
            Spacer(Modifier.width(8.dp))
            HabitatPillButton(
                text = "Kapsülü Mühürle",
                solidAccent = true,
                enabled = title.isNotBlank() && content.isNotBlank() && isValidDate,
                onClick = {
                    onSave(title, content, unlockDateKey)
                    onDismiss()
                },
                modifier = Modifier.testTag("save_time_capsule_button")
            )
        }
    }
}
