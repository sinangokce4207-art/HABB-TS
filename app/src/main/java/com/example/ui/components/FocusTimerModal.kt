package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.LocalHabitatColors
import com.example.ui.viewmodel.FocusTimerState
import java.util.Locale

fun formatCountdownSeconds(totalSec: Int): String {
    val safe = totalSec.coerceAtLeast(0)
    val hrs = safe / 3600
    val mins = (safe % 3600) / 60
    val secs = safe % 60
    return if (hrs > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }
}

/**
 * Clean, distraction-free Focus Timer modal anchored to a daily habit.
 * Supports quick duration presets, custom minutes, drift-free countdown, minimize to pill,
 * and automatic habit check-off when the countdown hits 00:00.
 */
@Composable
fun FocusTimerModal(
    timer: FocusTimerState,
    onToggleRunning: () -> Unit,
    onReset: () -> Unit,
    onSelectMinutes: (Int) -> Unit,
    onSetAutoCheck: (Boolean) -> Unit,
    onMinimize: () -> Unit,
    onClose: () -> Unit
) {
    val c = LocalHabitatColors.current
    var customMinutesText by remember { mutableStateOf("") }
    val presets = listOf(15, 20, 30, 45, 60)

    val animatedProgress by animateFloatAsState(
        targetValue = timer.progressFraction,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "focus_ring_progress"
    )

    Dialog(
        onDismissRequest = onMinimize,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(16.dp),
            color = c.bgCard,
            border = BorderStroke(1.dp, c.borderStrong)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Timer,
                            contentDescription = null,
                            tint = c.accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Odak Sayacı",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = c.accent
                            )
                            Text(
                                text = timer.habitTitle.ifBlank { "Odak Oturumu" },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = c.textPrimary
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onMinimize,
                            modifier = Modifier.testTag("focus_timer_minimize")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                contentDescription = "Küçült",
                                tint = c.textSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("focus_timer_close")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Kapat",
                                tint = c.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Circular Countdown Ring
                Box(
                    modifier = Modifier.size(210.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(210.dp)) {
                        val strokePx = 14.dp.toPx()
                        val inset = strokePx / 2f
                        val arcSize = Size(size.width - strokePx, size.height - strokePx)
                        drawArc(
                            color = c.bgElevated,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                        val sweep = 360f * animatedProgress.coerceIn(0f, 1f)
                        if (sweep > 0.5f) {
                            drawArc(
                                color = c.accent,
                                startAngle = -90f,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (timer.completedBanner) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = c.accent,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "TAMAMLANDI",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = c.accent
                            )
                        } else {
                            Text(
                                text = formatCountdownSeconds(timer.remainingSeconds),
                                style = MaterialTheme.typography.headlineLarge.tabular().copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 38.sp
                                ),
                                color = c.textPrimary,
                                modifier = Modifier.testTag("focus_timer_clock")
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (timer.isRunning) "Odak sürüyor..." else "Hazır • ${timer.totalSeconds / 60} dk",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (timer.isRunning) c.accent else c.textMuted
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Primary controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HabitatPillButton(
                        text = if (timer.isRunning) "Duraklat" else if (timer.completedBanner) "Tekrar Başlat" else "Başlat",
                        solidAccent = true,
                        onClick = onToggleRunning,
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("focus_timer_start_pause"),
                        leadingIcon = {
                            Icon(
                                imageVector = if (timer.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = c.onAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                    HabitatPillButton(
                        text = "Sıfırla",
                        onClick = onReset,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("focus_timer_reset"),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                tint = c.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Quick Duration Presets
                Text(
                    text = "HIZLI SÜRE SEÇİMİ",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = c.textSecondary,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val currentMinutes = timer.totalSeconds / 60
                    presets.forEach { mins ->
                        HabitatPillButton(
                            text = "$mins dk",
                            selected = !timer.isRunning && currentMinutes == mins,
                            onClick = { onSelectMinutes(mins) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Custom duration input
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HabitatTextField(
                        value = customMinutesText,
                        onValueChange = { raw -> customMinutesText = raw.filter { it.isDigit() }.take(3) },
                        label = "Özel Süre (dk)",
                        placeholder = "Örn: 25",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    HabitatPillButton(
                        text = "Uygula",
                        accentStyle = true,
                        enabled = (customMinutesText.toIntOrNull() ?: 0) > 0,
                        onClick = {
                            customMinutesText.toIntOrNull()?.let { mins ->
                                onSelectMinutes(mins)
                                customMinutesText = ""
                            }
                        }
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Auto-check toggle
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = c.bgCardSubtle,
                    border = BorderStroke(1.dp, c.border)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Süre bitince tiki otomatik at",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = c.textPrimary
                            )
                            Text(
                                text = "Sayaç 00:00 olduğunda bugünün görevini tamamlar",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.textMuted
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = timer.autoCheckHabit,
                            onCheckedChange = onSetAutoCheck,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = c.onAccent,
                                checkedTrackColor = c.accent,
                                uncheckedThumbColor = c.textSecondary,
                                uncheckedTrackColor = c.bgInput
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact floating pill displayed when the user minimizes an active Focus Timer.
 */
@Composable
fun MinimizedFocusTimerBar(
    timer: FocusTimerState,
    onExpand: () -> Unit,
    onToggleRunning: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onExpand)
            .testTag("focus_timer_mini_bar"),
        shape = RoundedCornerShape(999.dp),
        color = c.bgElevated,
        border = BorderStroke(1.2.dp, c.accent),
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (timer.isRunning) c.accent else c.textMuted)
            )
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = formatCountdownSeconds(timer.remainingSeconds),
                    style = MaterialTheme.typography.labelLarge.tabular().copy(fontWeight = FontWeight.Bold),
                    color = c.accent
                )
                Text(
                    text = timer.habitTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textSecondary,
                    maxLines = 1
                )
            }
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = onToggleRunning) {
                Icon(
                    imageVector = if (timer.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (timer.isRunning) "Duraklat" else "Başlat",
                    tint = c.accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Sayacı kapat",
                    tint = c.textMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
