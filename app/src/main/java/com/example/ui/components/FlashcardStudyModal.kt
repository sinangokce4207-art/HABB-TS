package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.EnglishWordItem
import com.example.data.model.LatinTermItem
import com.example.ui.theme.LocalHabitatColors

enum class FlashcardSource(val labelTr: String) {
    ENGLISH("İngilizce"),
    LATIN("Latince"),
    MIXED("Karışık")
}

private data class StudyCard(
    val id: String,
    val isEnglish: Boolean,
    val frontText: String,
    val backMeaning: String,
    val extraDetail: String,
    val categoryTag: String,
    val masteryLevel: Int,
    val lastReviewedAt: Long
)

/**
 * Focused 3D-flip spaced-repetition Flashcard study modal for English words and Latin terms.
 * Prioritizes lowest masteryLevel and oldest lastReviewedAt cards, persists review progress,
 * and awards +15 XP upon completing a session.
 */
@Composable
fun FlashcardStudyModal(
    words: List<EnglishWordItem>,
    latinTerms: List<LatinTermItem>,
    initialSource: FlashcardSource = FlashcardSource.MIXED,
    onRecordReview: (isEnglish: Boolean, itemId: String, known: Boolean) -> Unit,
    onCompleteSession: (studiedCount: Int, knownCount: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalHabitatColors.current
    var source by remember { mutableStateOf(initialSource) }
    var sessionSeed by remember { mutableIntStateOf(1) }

    val queue = remember { mutableStateListOf<StudyCard>() }
    var initialDeckSize by remember { mutableIntStateOf(0) }
    var studiedCount by remember { mutableIntStateOf(0) }
    var knownCount by remember { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }
    var xpAwardedForSession by remember { mutableStateOf(false) }

    fun buildDeck(selectedSource: FlashcardSource): List<StudyCard> {
        val englishCards = words.map {
            StudyCard(
                id = it.id,
                isEnglish = true,
                frontText = it.word,
                backMeaning = it.meaning,
                extraDetail = it.exampleSentence,
                categoryTag = "İNGİLİZCE",
                masteryLevel = it.masteryLevel,
                lastReviewedAt = it.lastReviewedAt
            )
        }
        val latinCards = latinTerms.map {
            StudyCard(
                id = it.id,
                isEnglish = false,
                frontText = it.term,
                backMeaning = it.meaning,
                extraDetail = listOf(it.category, it.note).filter { s -> s.isNotBlank() }.joinToString(" • "),
                categoryTag = if (it.category.isNotBlank()) "LATİNCE • ${it.category.uppercase()}" else "LATİNCE",
                masteryLevel = it.masteryLevel,
                lastReviewedAt = it.lastReviewedAt
            )
        }
        val combined = when (selectedSource) {
            FlashcardSource.ENGLISH -> englishCards
            FlashcardSource.LATIN -> latinCards
            FlashcardSource.MIXED -> englishCards + latinCards
        }
        // Spaced-repetition priority: lowest mastery first, then oldest reviewed first
        return combined
            .sortedWith(compareBy<StudyCard> { it.masteryLevel }.thenBy { it.lastReviewedAt })
            .take(20)
    }

    LaunchedEffect(source, sessionSeed) {
        val deck = buildDeck(source)
        queue.clear()
        queue.addAll(deck)
        initialDeckSize = deck.size
        studiedCount = 0
        knownCount = 0
        isFlipped = false
        xpAwardedForSession = false
    }

    val currentCard = queue.firstOrNull()
    val sessionCompleted = initialDeckSize > 0 && currentCard == null

    LaunchedEffect(sessionCompleted) {
        if (sessionCompleted && !xpAwardedForSession && studiedCount > 0) {
            xpAwardedForSession = true
            onCompleteSession(studiedCount, knownCount)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(16.dp),
            color = c.bgCard,
            border = BorderStroke(1.dp, c.borderStrong)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Style,
                            contentDescription = null,
                            tint = c.accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Flashcard ile Çalış",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = c.textPrimary
                            )
                            Text(
                                text = "Aralıklı tekrar • Oturum sonu +15 XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.textSecondary
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Kapat",
                            tint = c.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Source selector chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FlashcardSource.entries.forEach { src ->
                        val count = when (src) {
                            FlashcardSource.ENGLISH -> words.size
                            FlashcardSource.LATIN -> latinTerms.size
                            FlashcardSource.MIXED -> words.size + latinTerms.size
                        }
                        HabitatPillButton(
                            text = "${src.labelTr} ($count)",
                            selected = source == src,
                            onClick = { source = src },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("flashcard_source_${src.name.lowercase()}")
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                when {
                    initialDeckSize == 0 -> {
                        HabitatCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = c.bgCardSubtle,
                            contentPadding = PaddingValues(24.dp)
                        ) {
                            Text(
                                text = "Bu kaynakta henüz çalışılacak kart bulunmuyor.",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = c.textPrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Arşiv > Kelimeler & Terimler bölümünden İngilizce kelime veya Latince terim ekledikten sonra kendini test edebilirsin.",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    sessionCompleted -> {
                        // Completion Summary
                        HabitatCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = c.accentTint,
                            borderColor = c.accent,
                            contentPadding = PaddingValues(22.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(c.accent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.EmojiEvents,
                                        contentDescription = null,
                                        tint = c.onAccent,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = "Oturum Tamamlandı!",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = c.textPrimary
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "$studiedCount kart çalışıldı • $knownCount bilindi",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = c.textSecondary
                                )
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = c.accent
                                ) {
                                    Text(
                                        text = "+15 XP KAZANILDI",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = c.onAccent,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                                Spacer(Modifier.height(16.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    HabitatPillButton(
                                        text = "Tekrar Çalış",
                                        onClick = { sessionSeed++ },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Outlined.Refresh,
                                                contentDescription = null,
                                                tint = c.textSecondary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    )
                                    HabitatPillButton(
                                        text = "Kapat",
                                        solidAccent = true,
                                        onClick = onDismiss
                                    )
                                }
                            }
                        }
                    }

                    currentCard != null -> {
                        // Progress Bar
                        val progress = (knownCount.toFloat() / initialDeckSize.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "İlerleme: $knownCount / $initialDeckSize bilindi",
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = c.textSecondary
                            )
                            Text(
                                text = "Kalan: ${queue.size}",
                                style = MaterialTheme.typography.labelMedium.tabular().copy(fontWeight = FontWeight.SemiBold),
                                color = c.accent
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(99.dp)),
                            color = c.accent,
                            trackColor = c.bgElevated
                        )

                        Spacer(Modifier.height(16.dp))

                        // 3D Flip Card
                        val rotation by animateFloatAsState(
                            targetValue = if (isFlipped) 180f else 0f,
                            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
                            label = "flashcard_flip"
                        )
                        val showBack = rotation > 90f

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(230.dp)
                                .testTag("flashcard_card")
                                .graphicsLayer {
                                    rotationY = rotation
                                    cameraDistance = 12f * density
                                }
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { isFlipped = !isFlipped },
                            shape = RoundedCornerShape(16.dp),
                            color = if (showBack) c.bgElevated else c.bgCardSubtle,
                            border = BorderStroke(1.5.dp, if (showBack) c.accent else c.borderStrong)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                                    .graphicsLayer {
                                        if (showBack) rotationY = 180f
                                    },
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Top bar: category tag + mastery pips
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = c.accentTint,
                                        border = BorderStroke(1.dp, c.accent.copy(alpha = 0.45f))
                                    ) {
                                        Text(
                                            text = currentCard.categoryTag,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = c.accent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Ustalık",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = c.textMuted
                                        )
                                        repeat(5) { idx ->
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (idx < currentCard.masteryLevel) c.accent else c.borderStrong
                                                    )
                                            )
                                        }
                                    }
                                }

                                // Center Content
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (!showBack) {
                                        Text(
                                            text = currentCard.frontText,
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 26.sp
                                            ),
                                            color = c.textPrimary,
                                            textAlign = TextAlign.Center
                                        )
                                    } else {
                                        Text(
                                            text = currentCard.frontText,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = c.textSecondary,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = currentCard.backMeaning,
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                            color = c.accent,
                                            textAlign = TextAlign.Center
                                        )
                                        if (currentCard.extraDetail.isNotBlank()) {
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                text = currentCard.extraDetail,
                                                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                                color = c.textSecondary,
                                                textAlign = TextAlign.Center,
                                                maxLines = 3
                                            )
                                        }
                                    }
                                }

                                // Bottom Hint
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.TouchApp,
                                        contentDescription = null,
                                        tint = c.textMuted,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = if (!showBack) "Anlamı görmek için dokun" else "Ön yüzü görmek için dokun",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = c.textMuted
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        // Action Buttons
                        if (!isFlipped) {
                            HabitatPillButton(
                                text = "Cevabı Göster",
                                accentStyle = true,
                                onClick = { isFlipped = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("flashcard_reveal_button")
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HabitatPillButton(
                                    text = "Tekrar Göster",
                                    onClick = {
                                        val card = queue.removeAt(0)
                                        studiedCount++
                                        onRecordReview(card.isEnglish, card.id, false)
                                        // Re-insert 2-3 positions later so the user practices it again
                                        val insertIdx = (2).coerceAtMost(queue.size)
                                        queue.add(
                                            insertIdx,
                                            card.copy(masteryLevel = (card.masteryLevel - 1).coerceAtLeast(0))
                                        )
                                        isFlipped = false
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("flashcard_again_button"),
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Refresh,
                                            contentDescription = null,
                                            tint = c.textSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                                HabitatPillButton(
                                    text = "Biliyorum",
                                    solidAccent = true,
                                    onClick = {
                                        val card = queue.removeAt(0)
                                        studiedCount++
                                        knownCount++
                                        onRecordReview(card.isEnglish, card.id, true)
                                        isFlipped = false
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("flashcard_know_button"),
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = c.onAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
