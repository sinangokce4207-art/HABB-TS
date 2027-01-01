package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StickyNote2
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BottomStripModule
import com.example.data.model.EnglishWordItem
import com.example.data.model.LatinTermItem
import com.example.data.offline.OfflineStripContent
import com.example.ui.theme.LocalHabitatColors
import com.example.ui.viewmodel.ArchiveTab
import com.example.ui.viewmodel.ConceptsSubMode
import com.example.ui.viewmodel.HabitatUiState
import com.example.util.DateUtils

private fun BottomStripModule.icon(): ImageVector = when (this) {
    BottomStripModule.RECENT_WORDS -> Icons.Outlined.Translate
    BottomStripModule.LATIN_TERMS -> Icons.Outlined.MenuBook
    BottomStripModule.DAILY_PROVERB -> Icons.Outlined.AutoStories
    BottomStripModule.ON_THIS_DAY -> Icons.Outlined.HistoryEdu
    BottomStripModule.DAILY_QUOTE -> Icons.Outlined.FormatQuote
    BottomStripModule.QUICK_NOTES -> Icons.Outlined.StickyNote2
}

/**
 * Customizable 50/50 bottom strip rendered exclusively on Panel (per user instruction).
 * Supports 6 selectable offline modules independently for the left and right slots.
 */
@Composable
fun CustomizablePanelBottomStrip(
    state: HabitatUiState,
    isWide: Boolean,
    onSelectModule: (isLeft: Boolean, module: BottomStripModule) -> Unit,
    onSaveQuickNote: (isLeft: Boolean, note: String) -> Unit,
    onNavigateArchive: (ArchiveTab, ConceptsSubMode?) -> Unit,
    onWordClick: (EnglishWordItem) -> Unit,
    onLatinClick: (LatinTermItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    var customizingLeft by remember { mutableStateOf<Boolean?>(null) }
    var editingQuickNoteLeft by remember { mutableStateOf<Boolean?>(null) }

    HabitatCard(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                StripSlotContent(
                    module = state.uiPrefs.leftStripModule,
                    quickNote = state.uiPrefs.quickNotesLeft,
                    state = state,
                    onOpenPicker = { customizingLeft = true },
                    onEditQuickNote = { editingQuickNoteLeft = true },
                    onNavigateArchive = onNavigateArchive,
                    onWordClick = onWordClick,
                    onLatinClick = onLatinClick,
                    modifier = Modifier.weight(1f).padding(end = 12.dp)
                )
                VerticalDivider(modifier = Modifier.height(68.dp), color = c.border)
                StripSlotContent(
                    module = state.uiPrefs.rightStripModule,
                    quickNote = state.uiPrefs.quickNotesRight,
                    state = state,
                    onOpenPicker = { customizingLeft = false },
                    onEditQuickNote = { editingQuickNoteLeft = false },
                    onNavigateArchive = onNavigateArchive,
                    onWordClick = onWordClick,
                    onLatinClick = onLatinClick,
                    modifier = Modifier.weight(1f).padding(start = 12.dp)
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                StripSlotContent(
                    module = state.uiPrefs.leftStripModule,
                    quickNote = state.uiPrefs.quickNotesLeft,
                    state = state,
                    onOpenPicker = { customizingLeft = true },
                    onEditQuickNote = { editingQuickNoteLeft = true },
                    onNavigateArchive = onNavigateArchive,
                    onWordClick = onWordClick,
                    onLatinClick = onLatinClick,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = c.border)
                Spacer(Modifier.height(10.dp))
                StripSlotContent(
                    module = state.uiPrefs.rightStripModule,
                    quickNote = state.uiPrefs.quickNotesRight,
                    state = state,
                    onOpenPicker = { customizingLeft = false },
                    onEditQuickNote = { editingQuickNoteLeft = false },
                    onNavigateArchive = onNavigateArchive,
                    onWordClick = onWordClick,
                    onLatinClick = onLatinClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    customizingLeft?.let { isLeft ->
        val currentModule = if (isLeft) state.uiPrefs.leftStripModule else state.uiPrefs.rightStripModule
        HabitatDialog(
            title = if (isLeft) "Sol Bölme Modülü" else "Sağ Bölme Modülü",
            subtitle = "Alt şeritte göstermek istediğiniz çevrimdışı modülü seçin",
            onDismiss = { customizingLeft = null }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BottomStripModule.entries.forEach { mod ->
                    HabitatPillButton(
                        text = mod.shortLabelTr,
                        selected = mod == currentModule,
                        onClick = {
                            onSelectModule(isLeft, mod)
                            customizingLeft = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(
                                imageVector = mod.icon(),
                                contentDescription = null,
                                tint = if (mod == currentModule) c.accent else c.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }
        }
    }

    editingQuickNoteLeft?.let { isLeft ->
        val initial = if (isLeft) state.uiPrefs.quickNotesLeft else state.uiPrefs.quickNotesRight
        var draft by remember(initial) { mutableStateOf(initial) }
        HabitatDialog(
            title = "Hızlı Notlar",
            subtitle = "Alt şeride sabitlenecek kısa hatırlatıcılar",
            onDismiss = { editingQuickNoteLeft = null }
        ) {
            HabitatTextField(
                value = draft,
                onValueChange = { draft = it },
                label = "Not",
                placeholder = "Kısa hatırlatıcı notlarınızı yazın...",
                singleLine = false,
                minLines = 3,
                maxLines = 5
            )
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                HabitatPillButton(text = "İptal", onClick = { editingQuickNoteLeft = null })
                Spacer(Modifier.width(8.dp))
                HabitatPillButton(
                    text = "Kaydet",
                    solidAccent = true,
                    onClick = {
                        onSaveQuickNote(isLeft, draft)
                        editingQuickNoteLeft = null
                    }
                )
            }
        }
    }
}

@Composable
private fun StripSlotContent(
    module: BottomStripModule,
    quickNote: String,
    state: HabitatUiState,
    onOpenPicker: () -> Unit,
    onEditQuickNote: () -> Unit,
    onNavigateArchive: (ArchiveTab, ConceptsSubMode?) -> Unit,
    onWordClick: (EnglishWordItem) -> Unit,
    onLatinClick: (LatinTermItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    var manualOffset by remember(module, state.todayKey) { mutableIntStateOf(0) }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onOpenPicker)
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = module.icon(),
                    contentDescription = module.titleTr,
                    tint = c.accent,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = module.titleTr,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.4.sp
                    ),
                    color = c.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Modül değiştir",
                    tint = c.textMuted,
                    modifier = Modifier.size(16.dp)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (module == BottomStripModule.DAILY_PROVERB ||
                    module == BottomStripModule.ON_THIS_DAY ||
                    module == BottomStripModule.DAILY_QUOTE
                ) {
                    IconButton(onClick = { manualOffset++ }) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Yenile",
                            tint = c.textMuted,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                } else if (module == BottomStripModule.QUICK_NOTES) {
                    IconButton(onClick = onEditQuickNote) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Hızlı Notu Düzenle",
                            tint = c.accent,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                IconButton(onClick = onOpenPicker) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Özelleştir",
                        tint = c.textMuted,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        when (module) {
            BottomStripModule.RECENT_WORDS -> {
                val recent = state.words.take(6)
                if (recent.isEmpty()) {
                    Text(
                        text = "Henüz kelime eklenmedi • Arşiv'den ekle",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted,
                        modifier = Modifier
                            .clickable { onNavigateArchive(ArchiveTab.CONCEPTS, ConceptsSubMode.ENGLISH_WORDS) }
                            .padding(vertical = 4.dp)
                    )
                } else {
                    CompactPairGrid(
                        pairs = recent.map { it.word to it.meaning },
                        onItemClick = { idx -> recent.getOrNull(idx)?.let(onWordClick) }
                    )
                }
            }
            BottomStripModule.LATIN_TERMS -> {
                val recent = state.latinTerms.take(6)
                if (recent.isEmpty()) {
                    Text(
                        text = "Henüz terim eklenmedi • Arşiv'den ekle",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted,
                        modifier = Modifier
                            .clickable { onNavigateArchive(ArchiveTab.CONCEPTS, ConceptsSubMode.LATIN_TERMS) }
                            .padding(vertical = 4.dp)
                    )
                } else {
                    CompactPairGrid(
                        pairs = recent.map { it.term to it.meaning },
                        onItemClick = { idx -> recent.getOrNull(idx)?.let(onLatinClick) }
                    )
                }
            }
            BottomStripModule.DAILY_PROVERB -> {
                val proverb = remember(state.todayKey, manualOffset) {
                    OfflineStripContent.proverbForDate(state.todayKey, manualOffset)
                }
                Text(
                    text = proverb.text,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = c.accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = proverb.meaning,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BottomStripModule.ON_THIS_DAY -> {
                val event = remember(state.todayKey, manualOffset) {
                    OfflineStripContent.historicalEventForDate(state.todayKey, manualOffset)
                }
                val dateLabel = "${event.day} ${DateUtils.TURKISH_MONTHS_SHORT[(event.month - 1).coerceIn(0, 11)]} ${event.year}"
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = c.accent, fontWeight = FontWeight.Bold)) {
                            append("$dateLabel — ")
                        }
                        withStyle(SpanStyle(color = c.textPrimary)) {
                            append(event.description)
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BottomStripModule.DAILY_QUOTE -> {
                val quote = remember(state.todayKey, manualOffset) {
                    OfflineStripContent.quoteForDate(state.todayKey, manualOffset)
                }
                Text(
                    text = "“${quote.text}”",
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = c.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "— ${quote.author}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = c.accent
                )
            }
            BottomStripModule.QUICK_NOTES -> {
                Text(
                    text = quickNote.ifBlank { "Kısa not sabitlemek için dokunun..." },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (quickNote.isBlank()) c.textMuted else c.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onEditQuickNote)
                        .padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun CompactPairGrid(
    pairs: List<Pair<String, String>>,
    onItemClick: (Int) -> Unit
) {
    val c = LocalHabitatColors.current
    val rows = pairs.take(6).chunked(3)
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        rows.forEachIndexed { rowIdx, rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (col in 0 until 3) {
                    val pair = rowItems.getOrNull(col)
                    val flatIndex = rowIdx * 3 + col
                    if (pair != null) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = c.accent, fontWeight = FontWeight.SemiBold)) {
                                    append("${pair.first}: ")
                                }
                                withStyle(SpanStyle(color = c.textPrimary)) {
                                    append(pair.second)
                                }
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { onItemClick(flatIndex) }
                                .padding(vertical = 2.dp)
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
