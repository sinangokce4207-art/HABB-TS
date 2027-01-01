package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.UserProfile
import com.example.data.stats.LevelProgress
import com.example.ui.theme.LocalHabitatColors
import com.example.ui.viewmodel.MainTab
import com.example.util.DateUtils
import com.example.util.ImageUtils

private fun MainTab.icon(): ImageVector = when (this) {
    MainTab.PANEL -> Icons.Outlined.GridView
    MainTab.ANALIZ -> Icons.Outlined.BarChart
    MainTab.ARSIV -> Icons.Outlined.Inventory2
    MainTab.PROFIL -> Icons.Outlined.Person
    MainTab.BASARIMLAR -> Icons.Outlined.EmojiEvents
    MainTab.AYARLAR -> Icons.Outlined.Settings
}

@Composable
fun HabitatBrandMark(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.habbits_app_icon),
        contentDescription = "HABBİTS logosu",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(28.dp)
            .clip(RoundedCornerShape(7.dp))
    )
}

@Composable
fun ProfileAvatarView(
    profile: UserProfile,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    val bitmap = remember(profile.avatarBase64) {
        ImageUtils.decodeBase64ToBitmap(profile.avatarBase64)?.asImageBitmap()
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(c.accentTint)
            .border(1.2.dp, c.accent.copy(alpha = 0.65f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = profile.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = profile.initials,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.36f).sp
                ),
                color = c.accent
            )
        }
    }
}

/**
 * Collapsible left sidebar with HABİTat brand, Local Profile Card (click -> Profil & Ölçüler),
 * 6 navigation tabs, and minimal offline footer (theme/accent selectors live in Ayarlar per user request).
 */
@Composable
fun HabitatCollapsibleSidebar(
    activeTab: MainTab,
    collapsed: Boolean,
    todayKey: String,
    profile: UserProfile,
    levelProgress: LevelProgress,
    onSelectTab: (MainTab) -> Unit,
    onToggleCollapsed: () -> Unit,
    onReplayAnimations: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    val sidebarWidth by animateDpAsState(
        targetValue = if (collapsed) 68.dp else 212.dp,
        animationSpec = tween(durationMillis = 220),
        label = "sidebar_width"
    )
    var showLocalTooltip by remember { mutableStateOf(false) }

    Row(modifier = modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier
                .width(sidebarWidth)
                .fillMaxHeight()
                .background(c.bgSidebar)
                .statusBarsPadding()
                .padding(vertical = 12.dp),
            horizontalAlignment = if (collapsed) Alignment.CenterHorizontally else Alignment.Start
        ) {
            // Top Brand Row + Collapse Toggle
            if (collapsed) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HabitatBrandMark()
                    Spacer(Modifier.height(8.dp))
                    SidebarCollapseButton(collapsed = true, onClick = onToggleCollapsed)
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HabitatBrandMark()
                        Spacer(Modifier.width(9.dp))
                        Text(
                            text = "HABBİTS",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                letterSpacing = 0.4.sp
                            ),
                            color = c.textPrimary,
                            maxLines = 1
                        )
                    }
                    SidebarCollapseButton(collapsed = false, onClick = onToggleCollapsed)
                }
            }

            Spacer(Modifier.height(14.dp))

            // Local Profile Card directly under logo (tapping opens Profil & Ölçüler)
            if (collapsed) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onSelectTab(MainTab.PROFIL) }
                        .testTag("sidebar_profile_card_collapsed")
                        .padding(4.dp)
                ) {
                    ProfileAvatarView(profile = profile, size = 38.dp)
                }
            } else {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = c.accent.copy(alpha = 0.2f)),
                            onClick = { onSelectTab(MainTab.PROFIL) }
                        )
                        .testTag("sidebar_profile_card"),
                    shape = RoundedCornerShape(10.dp),
                    color = c.bgCard,
                    border = BorderStroke(1.dp, if (activeTab == MainTab.PROFIL) c.accent else c.border)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProfileAvatarView(profile = profile, size = 34.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = c.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Seviye ${levelProgress.level} • ${levelProgress.title}",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // 6 Main Navigation Tabs
            MainTab.entries.forEach { tab ->
                val selected = tab == activeTab
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(if (selected) c.accentTint.copy(alpha = 0.45f) else c.bgSidebar)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = c.accent.copy(alpha = 0.18f)),
                            onClick = { onSelectTab(tab) }
                        )
                        .testTag("sidebar_tab_${tab.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(28.dp)
                            .background(if (selected) c.accent else c.bgSidebar)
                    )
                    if (collapsed) {
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = tab.icon(),
                                contentDescription = tab.labelTr,
                                tint = if (selected) c.accent else c.textMuted,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    } else {
                        Spacer(Modifier.width(14.dp))
                        Icon(
                            imageVector = tab.icon(),
                            contentDescription = tab.labelTr,
                            tint = if (selected) c.accent else c.textMuted,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = tab.labelTr,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                fontSize = 13.5.sp
                            ),
                            color = if (selected) c.accent else c.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            AnimatedVisibility(visible = showLocalTooltip && !collapsed) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = c.bgCard,
                    border = BorderStroke(1.dp, c.borderStrong)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Lokal • Çevrimdışı",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = c.accent
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = DateUtils.formatFullDateTr(todayKey),
                            style = MaterialTheme.typography.labelSmall,
                            color = c.textSecondary
                        )
                    }
                }
            }

            // Minimal Footer: Offline label/icon + Replay Animation icon (no theme/accent controls here)
            if (collapsed) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IconButton(
                        onClick = onReplayAnimations,
                        modifier = Modifier.testTag("sidebar_replay_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Animasyonu Tekrar Oynat",
                            tint = c.textMuted,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(onClick = { showLocalTooltip = !showLocalTooltip }) {
                        Icon(
                            imageVector = Icons.Outlined.AccountCircle,
                            contentDescription = "Lokal • Çevrimdışı",
                            tint = c.textMuted,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { showLocalTooltip = !showLocalTooltip }
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Lokal • Çevrimdışı",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.textMuted
                        )
                    }
                    IconButton(
                        onClick = {
                            showLocalTooltip = true
                            onReplayAnimations()
                        },
                        modifier = Modifier.testTag("sidebar_replay_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Animasyonu Tekrar Oynat",
                            tint = c.textMuted,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        VerticalDivider(color = c.border, thickness = 1.dp)
    }
}

@Composable
private fun SidebarCollapseButton(
    collapsed: Boolean,
    onClick: () -> Unit
) {
    val c = LocalHabitatColors.current
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(26.dp)
            .clip(RoundedCornerShape(6.dp))
            .border(1.dp, c.borderStrong, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .testTag("sidebar_collapse_toggle"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (collapsed) Icons.AutoMirrored.Filled.KeyboardArrowRight else Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = if (collapsed) "Menüyü genişlet" else "Menüyü daralt",
            tint = c.textSecondary,
            modifier = Modifier.size(16.dp)
        )
    }
}

/**
 * Adaptive 6-tab bottom navigation bar for phone / portrait screens.
 */
@Composable
fun HabitatBottomNavigationBar(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalHabitatColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(c.bgSidebar)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        HorizontalDivider(color = c.border, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val selected = tab == activeTab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = c.accent.copy(alpha = 0.2f)),
                            onClick = { onSelectTab(tab) }
                        )
                        .testTag("bottom_tab_${tab.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon(),
                        contentDescription = tab.labelTr,
                        tint = if (selected) c.accent else c.textMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = tab.compactLabelTr,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        ),
                        color = if (selected) c.accent else c.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                }
            }
        }
    }
}
