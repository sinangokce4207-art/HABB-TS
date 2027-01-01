package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BodyMeasurement
import com.example.data.model.UserProfile
import com.example.ui.components.HabitatCard
import com.example.ui.components.HabitatDialog
import com.example.ui.components.HabitatPillButton
import com.example.ui.components.HabitatTextField
import com.example.ui.components.MeasurementLineChart
import com.example.ui.components.MeasurementPoint
import com.example.ui.components.ProfileAvatarView
import com.example.ui.components.tabular
import com.example.ui.theme.LocalHabitatColors
import com.example.ui.viewmodel.HabitatUiState
import com.example.util.DateUtils
import com.example.util.ImageUtils
import com.example.util.toTurkishUpper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private enum class SecondaryBodyMetric(val labelTr: String, val chartTitle: String) {
    WAIST("Bel", "Bel Çevresi (cm)"),
    ARM("Kol", "Kol Çevresi Ort. (cm)"),
    CHEST("Göğüs", "Göğüs Çevresi (cm)"),
    HIP("Basen", "Basen Çevresi (cm)")
}

private data class BmiCategory(val value: Float, val labelTr: String, val isHealthy: Boolean)

private fun computeBmi(weightKg: Float?, heightCm: Int?): BmiCategory? {
    if (weightKg == null || heightCm == null || weightKg <= 0f || heightCm <= 0) return null
    val hMeters = heightCm / 100f
    val bmi = weightKg / (hMeters * hMeters)
    return when {
        bmi < 18.5f -> BmiCategory(bmi, "Zayıf", false)
        bmi < 25.0f -> BmiCategory(bmi, "Normal", true)
        bmi < 30.0f -> BmiCategory(bmi, "Fazla Kilolu", false)
        else -> BmiCategory(bmi, "Obez", false)
    }
}

private fun formatDecimal(value: Float?, suffix: String = ""): String {
    if (value == null) return "—"
    val formatted = String.format(Locale.US, "%.1f", value)
    return if (suffix.isEmpty()) formatted else "$formatted $suffix"
}

private fun formatArmPair(left: Float?, right: Float?): String = when {
    left != null && right != null -> "${String.format(Locale.US, "%.1f", left)} / ${String.format(Locale.US, "%.1f", right)} cm"
    left != null -> "${String.format(Locale.US, "%.1f", left)} cm"
    right != null -> "${String.format(Locale.US, "%.1f", right)} cm"
    else -> "—"
}

@Composable
fun ProfilScreen(
    state: HabitatUiState,
    onSaveProfile: (String, Int?, Int?, Float?, Float?, String) -> Unit,
    onUpdateAvatar: (String) -> Unit,
    onSaveMeasurement: (String?, String, Float?, Float?, Float?, Float?, Float?, Float?, Float?, String) -> Unit,
    onDeleteMeasurement: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showProfileDialog by remember { mutableStateOf(false) }
    var editingMeasurement by remember { mutableStateOf<BodyMeasurement?>(null) }
    var showNewMeasurementDialog by remember { mutableStateOf(false) }
    var selectedSecondaryMetric by remember { mutableStateOf(SecondaryBodyMetric.WAIST) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val base64 = withContext(Dispatchers.IO) {
                    ImageUtils.encodeUriToCompressedBase64(context, uri, 300, 300, 72)
                }
                if (!base64.isNullOrBlank()) {
                    onUpdateAvatar(base64)
                }
            }
        }
    }

    val launchAvatarPicker = {
        avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    // Measurements sorted newest first (repository already returns DESC, enforce defensively)
    val sortedNewestFirst = remember(state.measurements) {
        state.measurements.sortedWith(
            compareByDescending<BodyMeasurement> { it.dateKey }.thenByDescending { it.createdAt }
        )
    }
    val sortedChronological = remember(sortedNewestFirst) { sortedNewestFirst.reversed() }
    val latestMeasurement = sortedNewestFirst.firstOrNull()
    val effectiveWeight = latestMeasurement?.weightKg ?: state.profile.currentWeightKg

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        val isWideTablet = maxWidth >= 900.dp && maxHeight >= 520.dp

        Column(modifier = Modifier.fillMaxSize()) {
            // Top Title Header
            Text(
                text = "PROFİL & ÖLÇÜLER",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                ),
                color = c.textPrimary
            )

            Spacer(Modifier.height(12.dp))

            if (isWideTablet) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PersonalInfoCard(
                        profile = state.profile,
                        effectiveWeight = effectiveWeight,
                        levelProgress = state.gamification.levelProgress,
                        onEditProfile = { showProfileDialog = true },
                        onPickAvatar = launchAvatarPicker,
                        modifier = Modifier
                            .weight(0.28f)
                            .fillMaxHeight()
                    )

                    MeasurementsTrackingCard(
                        measurements = sortedNewestFirst,
                        latest = latestMeasurement,
                        onAddClick = { showNewMeasurementDialog = true },
                        onRowClick = { editingMeasurement = it },
                        onDeleteClick = onDeleteMeasurement,
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight()
                    )

                    MeasurementChartsCard(
                        chronological = sortedChronological,
                        targetWeightKg = state.profile.targetWeightKg,
                        selectedMetric = selectedSecondaryMetric,
                        onSelectMetric = { selectedSecondaryMetric = it },
                        modifier = Modifier
                            .weight(0.30f)
                            .fillMaxHeight()
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PersonalInfoCard(
                        profile = state.profile,
                        effectiveWeight = effectiveWeight,
                        levelProgress = state.gamification.levelProgress,
                        onEditProfile = { showProfileDialog = true },
                        onPickAvatar = launchAvatarPicker,
                        scrollable = false,
                        modifier = Modifier.fillMaxWidth()
                    )

                    MeasurementsTrackingCard(
                        measurements = sortedNewestFirst,
                        latest = latestMeasurement,
                        onAddClick = { showNewMeasurementDialog = true },
                        onRowClick = { editingMeasurement = it },
                        onDeleteClick = onDeleteMeasurement,
                        modifier = Modifier.fillMaxWidth(),
                        isCompactScroll = true
                    )

                    MeasurementChartsCard(
                        chronological = sortedChronological,
                        targetWeightKg = state.profile.targetWeightKg,
                        selectedMetric = selectedSecondaryMetric,
                        onSelectMetric = { selectedSecondaryMetric = it },
                        scrollable = false,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }

    if (showProfileDialog) {
        ProfileEditDialog(
            profile = state.profile,
            onDismiss = { showProfileDialog = false },
            onClearAvatar = { onUpdateAvatar("") },
            onSave = { name, age, heightCm, weight, target, motto ->
                onSaveProfile(name, age, heightCm, weight, target, motto)
                showProfileDialog = false
            }
        )
    }

    if (showNewMeasurementDialog || editingMeasurement != null) {
        BodyMeasurementDialog(
            initial = editingMeasurement,
            todayKey = state.todayKey,
            onDismiss = {
                showNewMeasurementDialog = false
                editingMeasurement = null
            },
            onDelete = editingMeasurement?.let { m ->
                {
                    onDeleteMeasurement(m.id)
                    editingMeasurement = null
                }
            },
            onSave = { dateKey, weight, waist, leftArm, rightArm, chest, hip, fat, note ->
                onSaveMeasurement(
                    editingMeasurement?.id,
                    dateKey,
                    weight,
                    waist,
                    leftArm,
                    rightArm,
                    chest,
                    hip,
                    fat,
                    note
                )
                showNewMeasurementDialog = false
                editingMeasurement = null
            }
        )
    }
}

@Composable
private fun PersonalInfoCard(
    profile: UserProfile,
    effectiveWeight: Float?,
    levelProgress: com.example.data.stats.LevelProgress,
    onEditProfile: () -> Unit,
    onPickAvatar: () -> Unit,
    scrollable: Boolean = true,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    val bmi = remember(effectiveWeight, profile.heightCm) { computeBmi(effectiveWeight, profile.heightCm) }

    HabitatCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Column(
            modifier = if (scrollable) {
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            } else {
                Modifier.fillMaxWidth()
            }
        ) {
            Text(
                text = "KİŞİSEL BİLGİLER",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                ),
                color = c.textPrimary
            )

            Spacer(Modifier.height(14.dp))

            // Avatar + pencil badge
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clickable(onClick = onPickAvatar)
                        .testTag("profile_avatar_pick")
                ) {
                    ProfileAvatarView(profile = profile, size = 84.dp, modifier = Modifier.align(Alignment.Center))
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(c.bgElevated)
                            .border(1.dp, c.borderStrong, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Fotoğrafı değiştir",
                            tint = c.textPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = profile.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = c.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Seviye ${levelProgress.level} • ${levelProgress.title} • ${levelProgress.totalXp} / ${levelProgress.nextLevelXp} XP",
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = c.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            // XP progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(c.bgElevated)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(levelProgress.progressFraction.coerceAtLeast(0.02f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(c.accent)
                )
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = c.border)
            Spacer(Modifier.height(10.dp))

            ProfileMetricRow(label = "Yaş", value = profile.age?.toString() ?: "—")
            HorizontalDivider(color = c.border.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 8.dp))

            ProfileMetricRow(label = "Boy", value = profile.heightCm?.let { "$it cm" } ?: "—")
            HorizontalDivider(color = c.border.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text("Güncel Kilo", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    Spacer(Modifier.height(2.dp))
                    Text("Hedef", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatDecimal(effectiveWeight, "kg"),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold).tabular(),
                        color = c.textPrimary
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = formatDecimal(profile.targetWeightKg, "kg"),
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = c.textSecondary
                    )
                }
            }

            HorizontalDivider(color = c.border.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Vücut Kitle Endeksi (VKİ)", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                if (bmi != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = String.format(Locale.US, "%.1f", bmi.value),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold).tabular(),
                            color = c.textPrimary
                        )
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (bmi.isHealthy) c.accentTint else c.bgElevated,
                            border = BorderStroke(1.dp, if (bmi.isHealthy) c.accent.copy(alpha = 0.6f) else c.borderStrong)
                        ) {
                            Text(
                                text = bmi.labelTr,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (bmi.isHealthy) c.accent else c.textSecondary,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                } else {
                    Text("—", style = MaterialTheme.typography.bodyMedium, color = c.textMuted)
                }
            }

            HorizontalDivider(color = c.border.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 8.dp))

            Text("Motto", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (profile.motto.isNotBlank()) "“${profile.motto}”" else "Henüz bir motto eklenmedi.",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                color = if (profile.motto.isNotBlank()) c.textPrimary else c.textMuted,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(14.dp))

            HabitatPillButton(
                text = "Profili Düzenle",
                onClick = onEditProfile,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_edit_button"),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        tint = c.accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )

            Spacer(Modifier.height(8.dp))

            HabitatPillButton(
                text = "Fotoğraf Değiştir",
                onClick = onPickAvatar,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_change_photo_button"),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = null,
                        tint = c.accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )
        }
    }
}

@Composable
private fun ProfileMetricRow(label: String, value: String) {
    val c = LocalHabitatColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold).tabular(),
            color = c.textPrimary
        )
    }
}

@Composable
private fun MeasurementsTrackingCard(
    measurements: List<BodyMeasurement>,
    latest: BodyMeasurement?,
    onAddClick: () -> Unit,
    onRowClick: (BodyMeasurement) -> Unit,
    onDeleteClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    isCompactScroll: Boolean = false
) {
    val c = LocalHabitatColors.current

    HabitatCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Text(
            text = "VÜCUT ÖLÇÜLERİ TAKİBİ",
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            ),
            color = c.textPrimary
        )

        Spacer(Modifier.height(12.dp))

        // Top Summary Strip
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = c.bgCardSubtle,
            border = BorderStroke(1.dp, c.border)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SummaryStatMini("Kilo", formatDecimal(latest?.weightKg, "kg"), Modifier.weight(1f))
                SummaryStatMini("Bel", formatDecimal(latest?.waistCm, "cm"), Modifier.weight(1f))
                SummaryStatMini("Kol (S/S)", formatArmPair(latest?.leftArmCm, latest?.rightArmCm), Modifier.weight(1.2f))
                SummaryStatMini("Göğüs", formatDecimal(latest?.chestCm, "cm"), Modifier.weight(1f))
                SummaryStatMini("Basen", formatDecimal(latest?.hipCm, "cm"), Modifier.weight(1f))
            }
        }

        if (latest?.bodyFatPercent != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Son Yağ Oranı: %${String.format(Locale.US, "%.1f", latest.bodyFatPercent)}",
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = c.accent
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            HabitatPillButton(
                text = "Yeni Ölçüm Ekle",
                solidAccent = true,
                onClick = onAddClick,
                modifier = Modifier.testTag("add_measurement_button"),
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

        Spacer(Modifier.height(10.dp))

        // Table Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(6.dp),
            color = c.bgElevated
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Tarih", style = MaterialTheme.typography.labelSmall, color = c.textSecondary, modifier = Modifier.weight(1.1f))
                Text("Kilo", style = MaterialTheme.typography.labelSmall, color = c.textSecondary, modifier = Modifier.weight(0.85f))
                Text("Bel", style = MaterialTheme.typography.labelSmall, color = c.textSecondary, modifier = Modifier.weight(0.85f))
                Text("Kol (S/S)", style = MaterialTheme.typography.labelSmall, color = c.textSecondary, modifier = Modifier.weight(1.15f))
                Text("Göğüs", style = MaterialTheme.typography.labelSmall, color = c.textSecondary, modifier = Modifier.weight(0.85f))
                Text("Not", style = MaterialTheme.typography.labelSmall, color = c.textSecondary, modifier = Modifier.weight(1.1f))
            }
        }

        Spacer(Modifier.height(6.dp))

        if (measurements.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 28.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Henüz vücut ölçümü kaydedilmedi.\nYeni ölçüm ekleyerek gelişimini grafiklerde takip edebilirsin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                    textAlign = TextAlign.Center
                )
            }
        } else if (isCompactScroll) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                measurements.forEach { m ->
                    MeasurementTableRow(
                        item = m,
                        onClick = { onRowClick(m) },
                        onDelete = { onDeleteClick(m.id) }
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(measurements, key = { it.id }) { m ->
                    MeasurementTableRow(
                        item = m,
                        onClick = { onRowClick(m) },
                        onDelete = { onDeleteClick(m.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryStatMini(label: String, value: String, modifier: Modifier = Modifier) {
    val c = LocalHabitatColors.current
    Column(modifier = modifier.padding(horizontal = 3.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = c.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold).tabular(),
            color = c.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MeasurementTableRow(
    item: BodyMeasurement,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val c = LocalHabitatColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = DateUtils.formatFullDateTr(item.dateKey),
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = c.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1.1f)
            )
            Text(
                text = formatDecimal(item.weightKg, "kg"),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold).tabular(),
                color = c.textPrimary,
                maxLines = 1,
                modifier = Modifier.weight(0.85f)
            )
            Text(
                text = formatDecimal(item.waistCm, "cm"),
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = c.textSecondary,
                maxLines = 1,
                modifier = Modifier.weight(0.85f)
            )
            Text(
                text = formatArmPair(item.leftArmCm, item.rightArmCm).replace(" cm", ""),
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = c.textSecondary,
                maxLines = 1,
                modifier = Modifier.weight(1.15f)
            )
            Text(
                text = item.chestCm?.let { "${it.toInt()} cm" } ?: "—",
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = c.textSecondary,
                maxLines = 1,
                modifier = Modifier.weight(0.85f)
            )
            Row(
                modifier = Modifier.weight(1.1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.note.ifBlank { "—" },
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Ölçümü sil",
                        tint = c.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        HorizontalDivider(color = c.border.copy(alpha = 0.5f))
    }
}

@Composable
private fun MeasurementChartsCard(
    chronological: List<BodyMeasurement>,
    targetWeightKg: Float?,
    selectedMetric: SecondaryBodyMetric,
    onSelectMetric: (SecondaryBodyMetric) -> Unit,
    scrollable: Boolean = true,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current

    val weightPoints = remember(chronological) {
        chronological.mapNotNull { m -> m.weightKg?.let { MeasurementPoint(m.dateKey, it) } }
    }

    val secondaryPoints = remember(chronological, selectedMetric) {
        chronological.mapNotNull { m ->
            val v = when (selectedMetric) {
                SecondaryBodyMetric.WAIST -> m.waistCm
                SecondaryBodyMetric.ARM -> when {
                    m.leftArmCm != null && m.rightArmCm != null -> (m.leftArmCm + m.rightArmCm) / 2f
                    m.leftArmCm != null -> m.leftArmCm
                    else -> m.rightArmCm
                }
                SecondaryBodyMetric.CHEST -> m.chestCm
                SecondaryBodyMetric.HIP -> m.hipCm
            }
            v?.let { MeasurementPoint(m.dateKey, it) }
        }
    }

    val deltaSummary = remember(weightPoints, secondaryPoints, selectedMetric) {
        val parts = mutableListOf<String>()
        if (weightPoints.size >= 2) {
            val diff = weightPoints.last().value - weightPoints.first().value
            val sign = if (diff > 0f) "+" else ""
            parts.add("Kilo Değişimi: $sign${String.format(Locale.US, "%.1f", diff)} kg")
        }
        if (secondaryPoints.size >= 2) {
            val diff = secondaryPoints.last().value - secondaryPoints.first().value
            val sign = if (diff > 0f) "+" else ""
            parts.add("${selectedMetric.labelTr}: $sign${String.format(Locale.US, "%.1f", diff)} cm")
        }
        parts.joinToString("  •  ")
    }

    HabitatCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Column(
            modifier = if (scrollable) {
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            } else {
                Modifier.fillMaxWidth()
            },
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "ÖLÇÜM GELİŞİM GRAFİKLERİ",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                ),
                color = c.textPrimary
            )

            // Weight Chart Sub-Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = c.bgCardSubtle,
                border = BorderStroke(1.dp, c.border)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Kilo Değişimi (kg)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = c.textPrimary
                    )
                    Spacer(Modifier.height(8.dp))
                    MeasurementLineChart(
                        points = weightPoints,
                        unit = "kg",
                        targetValue = targetWeightKg,
                        chartHeight = 124.dp
                    )
                }
            }

            // Secondary Circumference Chart Sub-Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = c.bgCardSubtle,
                border = BorderStroke(1.dp, c.border)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = selectedMetric.chartTitle,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = c.textPrimary
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SecondaryBodyMetric.entries.forEach { metric ->
                            val isSelected = metric == selectedMetric
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onSelectMetric(metric) },
                                shape = RoundedCornerShape(6.dp),
                                color = if (isSelected) c.accentTint else c.bgElevated,
                                border = BorderStroke(1.dp, if (isSelected) c.accent else c.border)
                            ) {
                                Text(
                                    text = metric.labelTr,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                    ),
                                    color = if (isSelected) c.accent else c.textSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 6.dp),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    MeasurementLineChart(
                        points = secondaryPoints,
                        unit = "cm",
                        targetValue = null,
                        chartHeight = 124.dp
                    )
                }
            }

            // Bottom Delta Badge
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = if (deltaSummary.isNotBlank()) c.accentTint else c.bgCardSubtle,
                border = BorderStroke(1.dp, if (deltaSummary.isNotBlank()) c.accent.copy(alpha = 0.55f) else c.border)
            ) {
                Text(
                    text = deltaSummary.ifBlank { "Değişim özeti için en az 2 ölçüm kaydedin" },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold).tabular(),
                    color = if (deltaSummary.isNotBlank()) c.accent else c.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun ProfileEditDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onClearAvatar: () -> Unit,
    onSave: (String, Int?, Int?, Float?, Float?, String) -> Unit
) {
    val c = LocalHabitatColors.current
    var name by remember { mutableStateOf(profile.name) }
    var ageText by remember { mutableStateOf(profile.age?.toString() ?: "") }
    var heightText by remember { mutableStateOf(profile.heightCm?.toString() ?: "") }
    var currentWeightText by remember { mutableStateOf(profile.currentWeightKg?.let { String.format(Locale.US, "%.1f", it) } ?: "") }
    var targetWeightText by remember { mutableStateOf(profile.targetWeightKg?.let { String.format(Locale.US, "%.1f", it) } ?: "") }
    var motto by remember { mutableStateOf(profile.motto) }

    HabitatDialog(
        title = "Profili Düzenle",
        subtitle = "Tüm bilgiler yalnızca bu cihazda yerel olarak saklanır.",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HabitatTextField(value = name, onValueChange = { name = it }, label = "Ad Soyad", placeholder = "Sinan K.")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HabitatTextField(
                    value = ageText,
                    onValueChange = { ageText = it.filter { ch -> ch.isDigit() } },
                    label = "Yaş",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                HabitatTextField(
                    value = heightText,
                    onValueChange = { heightText = it.filter { ch -> ch.isDigit() } },
                    label = "Boy (cm)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HabitatTextField(
                    value = currentWeightText,
                    onValueChange = { currentWeightText = it.replace(',', '.') },
                    label = "Güncel Kilo (kg)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                HabitatTextField(
                    value = targetWeightText,
                    onValueChange = { targetWeightText = it.replace(',', '.') },
                    label = "Hedef Kilo (kg)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
            HabitatTextField(
                value = motto,
                onValueChange = { motto = it },
                label = "Kişisel Motto",
                placeholder = "İstikrar her şeydir. Bugün dünden daha iyi ol.",
                singleLine = false,
                minLines = 2,
                maxLines = 3
            )

            if (profile.avatarBase64.isNotBlank()) {
                HabitatPillButton(
                    text = "Profil Fotoğrafını Kaldır",
                    onClick = onClearAvatar,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                HabitatPillButton(text = "İptal", onClick = onDismiss)
                Spacer(Modifier.width(8.dp))
                HabitatPillButton(
                    text = "Kaydet",
                    solidAccent = true,
                    onClick = {
                        onSave(
                            name,
                            ageText.toIntOrNull(),
                            heightText.toIntOrNull(),
                            currentWeightText.toFloatOrNull(),
                            targetWeightText.toFloatOrNull(),
                            motto
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun BodyMeasurementDialog(
    initial: BodyMeasurement?,
    todayKey: String,
    onDismiss: () -> Unit,
    onDelete: (() -> Unit)?,
    onSave: (String, Float?, Float?, Float?, Float?, Float?, Float?, Float?, String) -> Unit
) {
    var dateKey by remember { mutableStateOf(initial?.dateKey ?: todayKey) }
    var weight by remember { mutableStateOf(initial?.weightKg?.let { String.format(Locale.US, "%.1f", it) } ?: "") }
    var waist by remember { mutableStateOf(initial?.waistCm?.let { String.format(Locale.US, "%.1f", it) } ?: "") }
    var leftArm by remember { mutableStateOf(initial?.leftArmCm?.let { String.format(Locale.US, "%.1f", it) } ?: "") }
    var rightArm by remember { mutableStateOf(initial?.rightArmCm?.let { String.format(Locale.US, "%.1f", it) } ?: "") }
    var chest by remember { mutableStateOf(initial?.chestCm?.let { String.format(Locale.US, "%.1f", it) } ?: "") }
    var hip by remember { mutableStateOf(initial?.hipCm?.let { String.format(Locale.US, "%.1f", it) } ?: "") }
    var bodyFat by remember { mutableStateOf(initial?.bodyFatPercent?.let { String.format(Locale.US, "%.1f", it) } ?: "") }
    var note by remember { mutableStateOf(initial?.note ?: "") }

    HabitatDialog(
        title = if (initial == null) "Yeni Ölçüm Ekle" else "Ölçümü Düzenle",
        subtitle = "İstediğin ölçümleri doldurabilir, diğerlerini boş bırakabilirsin.",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HabitatTextField(
                    value = dateKey,
                    onValueChange = { dateKey = it },
                    label = "Tarih (YYYY-AA-GG)",
                    placeholder = todayKey,
                    modifier = Modifier.weight(1f)
                )
                HabitatTextField(
                    value = weight,
                    onValueChange = { weight = it.replace(',', '.') },
                    label = "Kilo (kg)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HabitatTextField(
                    value = waist,
                    onValueChange = { waist = it.replace(',', '.') },
                    label = "Bel (cm)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                HabitatTextField(
                    value = bodyFat,
                    onValueChange = { bodyFat = it.replace(',', '.') },
                    label = "Yağ Oranı (%)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HabitatTextField(
                    value = leftArm,
                    onValueChange = { leftArm = it.replace(',', '.') },
                    label = "Sol Kol (cm)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                HabitatTextField(
                    value = rightArm,
                    onValueChange = { rightArm = it.replace(',', '.') },
                    label = "Sağ Kol (cm)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HabitatTextField(
                    value = chest,
                    onValueChange = { chest = it.replace(',', '.') },
                    label = "Göğüs (cm)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                HabitatTextField(
                    value = hip,
                    onValueChange = { hip = it.replace(',', '.') },
                    label = "Basen (cm)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
            HabitatTextField(
                value = note,
                onValueChange = { note = it },
                label = "Not",
                placeholder = "Haftalık ölçüm, spora devam..."
            )

            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onDelete != null) {
                    HabitatPillButton(text = "Sil", onClick = onDelete)
                } else {
                    Spacer(Modifier.width(1.dp))
                }
                Row {
                    HabitatPillButton(text = "İptal", onClick = onDismiss)
                    Spacer(Modifier.width(8.dp))
                    HabitatPillButton(
                        text = "Kaydet",
                        solidAccent = true,
                        onClick = {
                            onSave(
                                dateKey.ifBlank { todayKey },
                                weight.toFloatOrNull(),
                                waist.toFloatOrNull(),
                                leftArm.toFloatOrNull(),
                                rightArm.toFloatOrNull(),
                                chest.toFloatOrNull(),
                                hip.toFloatOrNull(),
                                bodyFat.toFloatOrNull(),
                                note
                            )
                        }
                    )
                }
            }
        }
    }
}
