package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.stats.BadgeItem
import com.example.ui.components.HabitatCard
import com.example.ui.components.tabular
import com.example.ui.theme.LocalHabitatColors
import com.example.ui.viewmodel.HabitatUiState
import com.example.util.DateUtils

private val MaxGold = Color(0xFFFFD54F)
private val MaxGoldRich = Color(0xFFFFB300)
private val MaxHighlight = Color(0xFFFFF8E1)

private fun badgeIcon(id: String): ImageVector = when (id) {
    "first_step" -> Icons.Outlined.CheckCircle
    "streak_master" -> Icons.Outlined.LocalFireDepartment
    "habit_machine" -> Icons.Outlined.WorkspacePremium
    "word_hunter" -> Icons.Outlined.Translate
    "latin_explorer" -> Icons.Outlined.Psychology
    "bookworm" -> Icons.Outlined.AutoStories
    "cinephile" -> Icons.Outlined.Movie
    "thinker" -> Icons.Outlined.EditNote
    "body_tracker" -> Icons.Outlined.FitnessCenter
    "time_traveler" -> Icons.Outlined.HourglassTop
    else -> Icons.Outlined.EmojiEvents
}

@Composable
fun BasarimlarScreen(
    state: HabitatUiState,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    val g = state.gamification
    val lp = g.levelProgress
    val unlockedCount = g.badges.count { it.unlocked }
    val maxTierCount = g.badges.count { it.isMaxTier }
    val remainingXp = (lp.nextLevelXp - lp.totalXp).coerceAtLeast(0)

    // Shared infinite transition powering MAX-tier holographic borders & sparkles smoothly
    val infiniteTransition = rememberInfiniteTransition(label = "max_badge_fx")
    val borderRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "max_border_rotation"
    )
    val sparklePulse by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "max_sparkle_pulse"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        val columns = when {
            maxWidth >= 1060.dp -> 5
            maxWidth >= 780.dp -> 3
            else -> 2
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "BAŞARIMLAR",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    ),
                    color = c.textPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (maxTierCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaxGoldRich.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, MaxGold)
                        ) {
                            Text(
                                text = "★ $maxTierCount MAX",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold).tabular(),
                                color = MaxGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = c.accentTint,
                        border = BorderStroke(1.dp, c.accent.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "$unlockedCount / ${g.badges.size} Rozet",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold).tabular(),
                            color = c.accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Hero Level & XP Card
            HabitatCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gamification_level_card"),
                borderColor = c.accent.copy(alpha = 0.45f),
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(c.accentTint)
                            .border(1.5.dp, c.accent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "SVY",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                color = c.accent
                            )
                            Text(
                                text = "${lp.level}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold).tabular(),
                                color = c.textPrimary
                            )
                        }
                    }

                    Spacer(Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Seviye ${lp.level} • ${lp.title}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = c.textPrimary
                            )
                            Text(
                                text = "${lp.totalXp} XP",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold).tabular(),
                                color = c.accent
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Sonraki seviye için $remainingXp XP kaldı (${lp.totalXp} / ${lp.nextLevelXp} XP)",
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = c.textSecondary
                        )
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(c.bgElevated)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(lp.progressFraction.coerceAtLeast(0.02f))
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(50))
                                    .background(c.accent)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // 7 XP Breakdown Pills (including Flashcard +15 XP)
                val xpSources = listOf(
                    "Günlük (+10)" to g.dailyTicksXp,
                    "Tam Gün (+25)" to g.fullDaysXp,
                    "Haftalık (+50)" to g.weeklyTicksXp,
                    "Günlük Not (+15)" to g.journalsXp,
                    "Kültür (+100)" to g.cultureXp,
                    "Ölçüm (+20)" to g.measurementsXp,
                    "Flashcard (+15)" to g.flashcardXp
                )

                val chunkSize = if (columns >= 3) 4 else 2
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    xpSources.chunked(chunkSize).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { (label, xp) ->
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    color = c.bgCardSubtle,
                                    border = BorderStroke(1.dp, c.border)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = c.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "$xp XP",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold).tabular(),
                                            color = if (xp > 0) c.accent else c.textMuted,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            repeat(chunkSize - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Section Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "KADEMELİ ROZET KOLEKSİYONU",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    ),
                    color = c.textSecondary
                )
                Text(
                    text = "3 Seviye → MAX Prestij",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textMuted
                )
            }

            // Responsive Grid of 10 Tiered Badges
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                g.badges.chunked(columns).forEach { rowBadges ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowBadges.forEach { badge ->
                            BadgeCard(
                                badge = badge,
                                borderRotation = borderRotation,
                                sparklePulse = sparklePulse,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - rowBadges.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun BadgeCard(
    badge: BadgeItem,
    borderRotation: Float,
    sparklePulse: Float,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    val unlockLabel = badge.unlockedDateKey?.let { key ->
        if (key.contains("-W")) key else DateUtils.formatShortDateTr(key)
    }

    val shape = RoundedCornerShape(14.dp)

    if (badge.isMaxTier) {
        // Prestigious animated MAX Tier Card with rotating holographic gold/accent border, halo glow, and sparkles
        Box(
            modifier = modifier
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            c.bgElevated,
                            c.bgCard,
                            MaxGoldRich.copy(alpha = 0.12f)
                        )
                    )
                )
                .drawBehind {
                    val strokePx = 2.2.dp.toPx()
                    val radiusPx = 14.dp.toPx()
                    val sweepBrush = Brush.sweepGradient(
                        colors = listOf(
                            MaxGold,
                            c.accent,
                            MaxHighlight,
                            MaxGoldRich,
                            c.accent,
                            MaxGold
                        ),
                        center = Offset(size.width / 2f, size.height / 2f)
                    )
                    rotate(degrees = borderRotation, pivot = Offset(size.width / 2f, size.height / 2f)) {
                        drawRoundRect(
                            brush = sweepBrush,
                            topLeft = Offset(strokePx / 2f, strokePx / 2f),
                            size = Size(size.width - strokePx, size.height - strokePx),
                            cornerRadius = CornerRadius(radiusPx, radiusPx),
                            style = Stroke(width = strokePx)
                        )
                    }
                }
                .testTag("badge_card_${badge.id}")
        ) {
            // Subtle twinkling 4-point corner sparkles
            Canvas(modifier = Modifier.matchParentSize()) {
                fun drawSparkle(cx: Float, cy: Float, r: Float, color: Color) {
                    val p = Path().apply {
                        moveTo(cx, cy - r)
                        lineTo(cx + r * 0.28f, cy - r * 0.28f)
                        lineTo(cx + r, cy)
                        lineTo(cx + r * 0.28f, cy + r * 0.28f)
                        lineTo(cx, cy + r)
                        lineTo(cx - r * 0.28f, cy + r * 0.28f)
                        lineTo(cx - r, cy)
                        lineTo(cx - r * 0.28f, cy - r * 0.28f)
                        close()
                    }
                    drawPath(p, color = color)
                }
                drawSparkle(size.width - 18.dp.toPx(), 54.dp.toPx(), 5.5.dp.toPx() * sparklePulse, MaxGold.copy(alpha = 0.85f * sparklePulse))
                drawSparkle(size.width - 34.dp.toPx(), 66.dp.toPx(), 3.2.dp.toPx() * (1.55f - sparklePulse), c.accent.copy(alpha = 0.8f))
                drawSparkle(18.dp.toPx(), size.height - 40.dp.toPx(), 3.5.dp.toPx() * sparklePulse, MaxHighlight.copy(alpha = 0.7f * sparklePulse))
            }

            BadgeCardBody(
                badge = badge,
                unlockLabel = unlockLabel,
                isMax = true,
                sparklePulse = sparklePulse
            )
        }
    } else {
        HabitatCard(
            modifier = modifier.testTag("badge_card_${badge.id}"),
            borderColor = if (badge.unlocked) c.accent.copy(alpha = 0.7f) else c.border,
            containerColor = if (badge.unlocked) c.bgCard else c.bgCardSubtle,
            cornerRadius = 14.dp,
            contentPadding = PaddingValues(0.dp)
        ) {
            BadgeCardBody(
                badge = badge,
                unlockLabel = unlockLabel,
                isMax = false,
                sparklePulse = 1f
            )
        }
    }
}

@Composable
private fun BadgeCardBody(
    badge: BadgeItem,
    unlockLabel: String?,
    isMax: Boolean,
    sparklePulse: Float
) {
    val c = LocalHabitatColors.current
    Column(modifier = Modifier.padding(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Emblem with optional MAX radial halo
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .then(
                        if (isMax) {
                            Modifier.drawBehind {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            MaxGold.copy(alpha = 0.48f * sparklePulse),
                                            c.accent.copy(alpha = 0.2f),
                                            Color.Transparent
                                        )
                                    ),
                                    radius = size.minDimension * 0.85f
                                )
                            }
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            when {
                                isMax -> Brush.linearGradient(listOf(MaxGold, MaxGoldRich))
                                badge.unlocked -> Brush.linearGradient(listOf(c.accentTint, c.accentTint))
                                else -> Brush.linearGradient(listOf(c.bgElevated, c.bgElevated))
                            }
                        )
                        .border(
                            width = if (isMax) 1.5.dp else 1.dp,
                            color = when {
                                isMax -> MaxHighlight
                                badge.unlocked -> c.accent
                                else -> c.border
                            },
                            shape = RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = badgeIcon(badge.id),
                        contentDescription = badge.title,
                        tint = when {
                            isMax -> Color.Black
                            badge.unlocked -> c.accent
                            else -> c.textMuted
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Tier Status Pill
            when {
                isMax -> {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaxGold,
                        border = BorderStroke(1.dp, MaxHighlight)
                    ) {
                        Text(
                            text = "★ MAX",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp
                            ),
                            color = Color.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                badge.unlocked -> {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = c.accentTint,
                        border = BorderStroke(1.dp, c.accent.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "Sv. ${badge.tier}/${badge.maxTier}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                            color = c.accent,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                else -> {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = "Kilitli",
                        tint = c.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Tier Stars Row (3 stars for 3-tier badges, 1 gleaming star for single-tier)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            repeat(badge.maxTier) { idx ->
                val earned = idx < badge.tier
                Icon(
                    imageVector = if (earned) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = null,
                    tint = when {
                        isMax -> MaxGold
                        earned -> c.accent
                        else -> c.textMuted.copy(alpha = 0.45f)
                    },
                    modifier = Modifier.size(13.dp)
                )
            }
            if (badge.maxTier > 1) {
                Spacer(Modifier.width(4.dp))
                Text(
                    text = badge.tierTargets.joinToString(" • "),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp).tabular(),
                    color = if (isMax) MaxGold.copy(alpha = 0.85f) else c.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        Text(
            text = badge.title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = when {
                isMax -> MaxGold
                badge.unlocked -> c.textPrimary
                else -> c.textSecondary
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = badge.description,
            style = MaterialTheme.typography.bodySmall,
            color = if (isMax) c.textPrimary.copy(alpha = 0.88f) else c.textMuted,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(10.dp))

        // Progress bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when {
                    isMax && unlockLabel != null -> "MAX • $unlockLabel"
                    isMax -> "MAX Tamamlandı"
                    badge.unlocked && unlockLabel != null -> unlockLabel
                    else -> "Sonraki hedef"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = when {
                    isMax -> MaxGold
                    badge.unlocked -> c.accent
                    else -> c.textMuted
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${badge.current} / ${badge.target}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold).tabular(),
                color = when {
                    isMax -> MaxGold
                    badge.unlocked -> c.accent
                    else -> c.textSecondary
                }
            )
        }

        Spacer(Modifier.height(5.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(50))
                .background(c.bgElevated)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(badge.progressFraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(
                        when {
                            isMax -> Brush.horizontalGradient(listOf(MaxGoldRich, MaxGold, c.accent))
                            badge.unlocked -> Brush.horizontalGradient(listOf(c.accent, c.accent))
                            else -> Brush.horizontalGradient(listOf(c.textMuted.copy(alpha = 0.6f), c.textMuted.copy(alpha = 0.6f)))
                        }
                    )
            )
        }
    }
}
