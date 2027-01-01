package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.stats.DayProgress
import com.example.data.stats.WeekTrendPoint
import com.example.ui.theme.HabitatPalette
import com.example.ui.theme.LocalHabitatColors
import com.example.util.DateUtils
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun CircularProgressRing(
    percentage: Int,
    replayKey: Int,
    modifier: Modifier = Modifier,
    ringSize: Dp = 112.dp,
    strokeWidth: Dp = 10.dp
) {
    val c = LocalHabitatColors.current
    var replayFinished by remember(replayKey) { mutableStateOf(false) }
    val replayFactor = remember(replayKey) { Animatable(0f) }

    LaunchedEffect(replayKey) {
        replayFinished = false
        replayFactor.snapTo(0f)
        replayFactor.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
        )
        replayFinished = true
    }

    val liveFraction by animateFloatAsState(
        targetValue = (percentage.coerceIn(0, 100) / 100f),
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "ring_live_fraction"
    )

    val displayFraction = if (!replayFinished) {
        (percentage.coerceIn(0, 100) / 100f) * replayFactor.value
    } else {
        liveFraction
    }
    val displayPercent = (displayFraction * 100f).roundToInt().coerceIn(0, 100)

    Box(
        modifier = modifier.size(ringSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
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

            if (displayFraction > 0.001f) {
                drawArc(
                    color = c.accent,
                    startAngle = -90f,
                    sweepAngle = 360f * displayFraction,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        Text(
            text = "%$displayPercent",
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = if (ringSize >= 104.dp) 24.sp else 19.sp,
                fontWeight = FontWeight.Bold
            ).tabular(),
            color = c.textPrimary,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * Last 7 Days vertical bar chart with single-line non-wrapping 100% / 50% / 0% Y-axis labels.
 */
@Composable
fun Last7DaysBarChart(
    days: List<DayProgress>,
    replayKey: Int,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 112.dp,
    fillHeight: Boolean = false,
    onDayClick: ((DayProgress) -> Unit)? = null
) {
    val c = LocalHabitatColors.current
    val replayAnim = remember(replayKey) { Animatable(0f) }
    LaunchedEffect(replayKey) {
        replayAnim.snapTo(0f)
        replayAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
        )
    }

    val animatedPcts = days.map { day ->
        val live by animateFloatAsState(
            targetValue = day.percentage.coerceIn(0, 100) / 100f,
            animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
            label = "bar_${day.dateKey}"
        )
        live * replayAnim.value
    }

    Column(
        modifier = if (fillHeight) modifier.fillMaxSize() else modifier.fillMaxWidth()
    ) {
        Row(
            modifier = if (fillHeight) {
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
            } else {
                Modifier
                    .fillMaxWidth()
                    .height(chartHeight)
            },
            verticalAlignment = Alignment.Bottom
        ) {
            // Fixed width (42.dp) + softWrap = false guarantees "100%" NEVER breaks into two lines
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(42.dp)
                    .padding(end = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text("100%", style = MaterialTheme.typography.labelSmall.tabular(), color = c.textMuted, maxLines = 1, softWrap = false)
                Text("50%", style = MaterialTheme.typography.labelSmall.tabular(), color = c.textMuted, maxLines = 1, softWrap = false)
                Text("0%", style = MaterialTheme.typography.labelSmall.tabular(), color = c.textMuted, maxLines = 1, softWrap = false)
            }

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Canvas(modifier = Modifier.fillMaxSize().padding(vertical = 6.dp)) {
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                    val guideColor = c.border
                    drawLine(guideColor, Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = 1.dp.toPx(), pathEffect = dashEffect)
                    drawLine(guideColor, Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), strokeWidth = 1.dp.toPx(), pathEffect = dashEffect)
                    drawLine(c.borderStrong, Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = 1.dp.toPx())

                    val count = days.size.coerceAtLeast(1)
                    val slotW = size.width / count
                    val barW = (slotW * 0.52f).coerceIn(10.dp.toPx(), 26.dp.toPx())
                    val radius = CornerRadius(4.dp.toPx(), 4.dp.toPx())

                    days.forEachIndexed { idx, day ->
                        val frac = animatedPcts.getOrElse(idx) { 0f }
                        val x = idx * slotW + (slotW - barW) / 2f
                        if (day.percentage > 0 && frac > 0.005f) {
                            val barH = (size.height * frac).coerceAtLeast(3.dp.toPx())
                            drawRoundRect(
                                color = c.accent,
                                topLeft = Offset(x, size.height - barH),
                                size = Size(barW, barH),
                                cornerRadius = radius
                            )
                        } else {
                            val baseH = 2.dp.toPx()
                            drawRoundRect(
                                color = c.borderStrong,
                                topLeft = Offset(x, size.height - baseH),
                                size = Size(barW, baseH),
                                cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
                            )
                        }
                    }
                }

                if (onDayClick != null) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        days.forEach { day ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable { onDayClick(day) }
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 42.dp)
        ) {
            days.forEach { day ->
                Text(
                    text = DateUtils.getWeekdayShortTr(day.dateKey),
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun MonthlyBarChart(
    days: List<DayProgress>,
    replayKey: Int,
    onDayClick: (DayProgress) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    val replayAnim = remember(replayKey) { Animatable(0f) }
    LaunchedEffect(replayKey) {
        replayAnim.snapTo(0f)
        replayAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
        )
    }

    val scrollState = rememberScrollState()
    val slotWidth = 22.dp

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .padding(bottom = 4.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            days.forEachIndexed { idx, day ->
                val dayNum = idx + 1
                val frac = (day.percentage.coerceIn(0, 100) / 100f) * replayAnim.value
                Column(
                    modifier = Modifier
                        .width(slotWidth)
                        .clickable { onDayClick(day) }
                        .padding(horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(124.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                .background(c.bgElevated)
                        )
                        if (day.percentage > 0) {
                            Box(
                                modifier = Modifier
                                    .width(10.dp)
                                    .fillMaxHeight(frac.coerceAtLeast(0.03f))
                                    .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                    .background(c.accent)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .width(10.dp)
                                    .height(2.dp)
                                    .background(c.borderStrong)
                            )
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = if (dayNum == 1 || dayNum % 5 == 0 || dayNum == days.size) "$dayNum" else "",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp).tabular(),
                        color = c.textMuted,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

fun heatmapColorForPercentage(percentage: Int, palette: HabitatPalette): Color = when {
    percentage <= 0 -> palette.heatmap0
    percentage <= 39 -> palette.heatmap1
    percentage <= 69 -> palette.heatmap2
    percentage <= 99 -> palette.heatmap3
    else -> palette.heatmap4
}

@Composable
fun YearlyHeatmapGrid(
    year: Int,
    dayProgressByDate: Map<String, DayProgress>,
    onDayClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    val allDays = remember(year) { DateUtils.getAllDateKeysInYear(year) }
    val firstDayOffset = remember(allDays) {
        if (allDays.isEmpty()) 0 else DateUtils.getMondayBasedDayOfWeek(allDays.first())
    }

    val columns = remember(allDays, firstDayOffset) {
        val padded = List<String?>(firstDayOffset) { null } + allDays
        padded.chunked(7).map { col ->
            if (col.size < 7) col + List(7 - col.size) { null } else col
        }
    }

    val scrollState = rememberScrollState()
    val cellSize = 13.dp
    val cellGap = 3.dp

    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(top = 18.dp, end = 6.dp),
                verticalArrangement = Arrangement.spacedBy(cellGap)
            ) {
                listOf("Pzt", "", "Çar", "", "Cum", "", "Paz").forEach { lbl ->
                    Box(modifier = Modifier.height(cellSize), contentAlignment = Alignment.CenterEnd) {
                        Text(lbl, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = c.textMuted)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(scrollState),
                horizontalArrangement = Arrangement.spacedBy(cellGap)
            ) {
                var lastShownMonth = -1
                columns.forEach { weekCol ->
                    val firstRealDay = weekCol.firstOrNull { it != null }
                    val monthIdx = firstRealDay?.substring(5, 7)?.toIntOrNull()?.minus(1) ?: -1
                    val monthLabel = if (monthIdx in 0..11 && monthIdx != lastShownMonth) {
                        lastShownMonth = monthIdx
                        DateUtils.TURKISH_MONTHS_SHORT[monthIdx]
                    } else {
                        ""
                    }

                    Column(horizontalAlignment = Alignment.Start) {
                        Box(modifier = Modifier.height(16.dp), contentAlignment = Alignment.BottomStart) {
                            if (monthLabel.isNotEmpty()) {
                                Text(
                                    text = monthLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = c.textSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(cellGap)) {
                            weekCol.forEach { dateKey ->
                                if (dateKey == null) {
                                    Spacer(modifier = Modifier.size(cellSize))
                                } else {
                                    val pct = dayProgressByDate[dateKey]?.percentage ?: 0
                                    val cellColor = heatmapColorForPercentage(pct, c)
                                    Box(
                                        modifier = Modifier
                                            .size(cellSize)
                                            .clip(RoundedCornerShape(2.5.dp))
                                            .background(cellColor)
                                            .border(0.5.dp, c.border, RoundedCornerShape(2.5.dp))
                                            .clickable { onDayClick(dateKey) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Az", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
            Spacer(Modifier.width(6.dp))
            listOf(c.heatmap0, c.heatmap1, c.heatmap2, c.heatmap3, c.heatmap4).forEach { col ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .size(11.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(col)
                        .border(0.5.dp, c.border, RoundedCornerShape(2.dp))
                )
            }
            Spacer(Modifier.width(6.dp))
            Text("%100", style = MaterialTheme.typography.labelSmall.tabular(), color = c.accent)
        }
    }
}

@Composable
fun WeeklyTrendChart(
    weeks: List<WeekTrendPoint>,
    replayKey: Int,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    val replayAnim = remember(replayKey) { Animatable(0f) }
    LaunchedEffect(replayKey) {
        replayAnim.snapTo(0f)
        replayAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
        )
    }

    if (weeks.isEmpty()) {
        Text(
            text = "Bu yıl için henüz haftalık veri oluşmadı.",
            style = MaterialTheme.typography.bodySmall,
            color = c.textMuted
        )
        return
    }

    val scrollState = rememberScrollState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        weeks.forEach { wk ->
            val frac = (wk.averagePercent.coerceIn(0, 100) / 100f) * replayAnim.value
            val weeklyHit = wk.weeklyHabitsTotal > 0 && wk.weeklyHabitsDone == wk.weeklyHabitsTotal
            Column(
                modifier = Modifier.width(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(if (wk.isFullyCompleted) 7.dp else 5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            when {
                                wk.isFullyCompleted -> c.accent
                                weeklyHit -> c.accent.copy(alpha = 0.85f)
                                wk.weeklyHabitsDone > 0 -> c.accentDim
                                else -> c.bgElevated
                            }
                        )
                        .then(
                            if (wk.isFullyCompleted) {
                                Modifier.border(1.dp, c.textPrimary, RoundedCornerShape(50))
                            } else {
                                Modifier
                            }
                        )
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(12.dp)
                        .height(88.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(3.dp))
                            .background(c.bgElevated)
                    )
                    if (wk.averagePercent > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(frac.coerceAtLeast(0.04f))
                                .clip(RoundedCornerShape(3.dp))
                                .background(c.accent)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "H${wk.weekNumber}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = if (wk.isFullyCompleted) FontWeight.Bold else FontWeight.Normal
                    ).tabular(),
                    color = if (wk.isFullyCompleted) c.accent else c.textMuted,
                    maxLines = 1
                )
            }
        }
    }
}

data class MeasurementPoint(
    val dateKey: String,
    val value: Float
)

/**
 * Clean Canvas line chart for Weight (with dashed target reference line) and Waist/Circumference tracking.
 */
@Composable
fun MeasurementLineChart(
    points: List<MeasurementPoint>,
    unit: String,
    targetValue: Float? = null,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 128.dp
) {
    val c = LocalHabitatColors.current
    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(chartHeight),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Grafik için en az 1 ölçüm ekleyin.",
                style = MaterialTheme.typography.bodySmall,
                color = c.textMuted
            )
        }
        return
    }

    val allValues = buildList {
        points.forEach { add(it.value) }
        if (targetValue != null) add(targetValue)
    }
    val rawMin = allValues.minOrNull() ?: 0f
    val rawMax = allValues.maxOrNull() ?: 1f
    val pad = ((rawMax - rawMin) * 0.22f).coerceAtLeast(0.8f)
    val minVal = rawMin - pad
    val maxVal = rawMax + pad
    val span = (maxVal - minVal).coerceAtLeast(0.1f)
    val midVal = (minVal + maxVal) / 2f

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(42.dp)
                    .padding(end = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text(String.format(Locale.US, "%.1f", maxVal), style = MaterialTheme.typography.labelSmall.tabular(), color = c.textMuted, maxLines = 1, softWrap = false)
                Text(String.format(Locale.US, "%.1f", midVal), style = MaterialTheme.typography.labelSmall.tabular(), color = c.textMuted, maxLines = 1, softWrap = false)
                Text(String.format(Locale.US, "%.1f", minVal), style = MaterialTheme.typography.labelSmall.tabular(), color = c.textMuted, maxLines = 1, softWrap = false)
            }

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Canvas(modifier = Modifier.fillMaxSize().padding(vertical = 8.dp, horizontal = 6.dp)) {
                    val h = size.height
                    val w = size.width
                    val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)

                    // Horizontal guides
                    drawLine(c.border, Offset(0f, 0f), Offset(w, 0f), strokeWidth = 1.dp.toPx())
                    drawLine(c.border, Offset(0f, h / 2f), Offset(w, h / 2f), strokeWidth = 1.dp.toPx())
                    drawLine(c.borderStrong, Offset(0f, h), Offset(w, h), strokeWidth = 1.dp.toPx())

                    fun yFor(v: Float): Float = h - ((v - minVal) / span) * h

                    // Target reference dashed line
                    if (targetValue != null) {
                        val ty = yFor(targetValue).coerceIn(0f, h)
                        drawLine(
                            color = c.accent.copy(alpha = 0.65f),
                            start = Offset(0f, ty),
                            end = Offset(w, ty),
                            strokeWidth = 1.3.dp.toPx(),
                            pathEffect = dash
                        )
                    }

                    val coords = points.mapIndexed { idx, pt ->
                        val x = if (points.size == 1) w / 2f else (idx.toFloat() / (points.size - 1).toFloat()) * w
                        Offset(x, yFor(pt.value).coerceIn(0f, h))
                    }

                    if (coords.size >= 2) {
                        val areaPath = Path().apply {
                            moveTo(coords.first().x, h)
                            coords.forEach { lineTo(it.x, it.y) }
                            lineTo(coords.last().x, h)
                            close()
                        }
                        drawPath(
                            path = areaPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(c.accent.copy(alpha = 0.24f), Color.Transparent)
                            )
                        )

                        val linePath = Path().apply {
                            moveTo(coords.first().x, coords.first().y)
                            coords.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(
                            path = linePath,
                            color = c.accent,
                            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }

                    coords.forEach { pt ->
                        drawCircle(color = c.bgCard, radius = 4.5.dp.toPx(), center = pt)
                        drawCircle(color = c.accent, radius = 3.2.dp.toPx(), center = pt)
                    }
                }

                if (targetValue != null) {
                    Text(
                        text = "Hedef: ${String.format(Locale.US, "%.1f", targetValue)} $unit",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp).tabular(),
                        color = c.accent,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 6.dp, bottom = 10.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        // Date labels along X axis (up to 5 evenly spaced)
        val xLabels = remember(points) {
            if (points.size <= 5) {
                points.map { DateUtils.formatShortDateTr(it.dateKey) }
            } else {
                listOf(
                    DateUtils.formatShortDateTr(points.first().dateKey),
                    DateUtils.formatShortDateTr(points[points.size / 3].dateKey),
                    DateUtils.formatShortDateTr(points[(points.size * 2) / 3].dateKey),
                    DateUtils.formatShortDateTr(points.last().dateKey)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 42.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            xLabels.forEach { lbl ->
                Text(
                    text = lbl,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = c.textMuted,
                    maxLines = 1
                )
            }
        }
    }
}
