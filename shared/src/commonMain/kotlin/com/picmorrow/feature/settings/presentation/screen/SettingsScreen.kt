@file:Suppress("MagicNumber", "LongMethod", "LongParameterList")

package com.picmorrow.feature.settings.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.LogSheetOpened
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.feature.phototasks.presentation.common.model.gradientBrush
import com.picmorrow.feature.settings.domain.model.AppThemeMode
import com.picmorrow.feature.settings.domain.model.DataSharing
import com.picmorrow.feature.settings.presentation.components.ThemeBottomSheet
import com.picmorrow.feature.settings.presentation.components.labelRes
import com.picmorrow.feature.settings.presentation.model.ThemeSettingsUiState
import com.picmorrow.resources.Res
import com.picmorrow.resources.settings_about
import com.picmorrow.resources.settings_about_picmorrow
import com.picmorrow.resources.settings_add_to_home_screen
import com.picmorrow.resources.settings_allowed
import com.picmorrow.resources.settings_appearance
import com.picmorrow.resources.settings_back
import com.picmorrow.resources.settings_camera_shortcut
import com.picmorrow.resources.settings_camera_shortcut_body
import com.picmorrow.resources.settings_crash_reports
import com.picmorrow.resources.settings_crash_reports_body
import com.picmorrow.resources.settings_not_allowed
import com.picmorrow.resources.settings_permission_status
import com.picmorrow.resources.settings_privacy
import com.picmorrow.resources.settings_privacy_policy
import com.picmorrow.resources.settings_reminders
import com.picmorrow.resources.settings_storage
import com.picmorrow.resources.settings_storage_body
import com.picmorrow.resources.settings_storage_notice_body
import com.picmorrow.resources.settings_storage_notice_title
import com.picmorrow.resources.settings_theme
import com.picmorrow.resources.settings_title
import com.picmorrow.resources.settings_usage_data
import com.picmorrow.resources.settings_usage_data_body
import com.picmorrow.resources.welcome_title
import com.picmorrow.ui.accessibility.a11yHeading
import com.picmorrow.ui.motion.glassBackdrop
import com.picmorrow.ui.preview.PreviewUiMode
import com.picmorrow.ui.scroll.collapseFraction
import com.picmorrow.ui.theme.Coral
import com.picmorrow.ui.theme.CoralGradient
import com.picmorrow.ui.theme.DarkBorder
import com.picmorrow.ui.theme.DarkSecondaryText
import com.picmorrow.ui.theme.DarkSurfaceRaised
import com.picmorrow.ui.theme.LightBorder
import com.picmorrow.ui.theme.LightSecondaryText
import com.picmorrow.ui.theme.PicmorrowTheme
import com.picmorrow.ui.theme.isPicmorrowDarkTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun SettingsScreen(
    uiState: ThemeSettingsUiState,
    notificationsAllowed: Boolean,
    isCameraShortcutPinned: Boolean,
    onBackClick: () -> Unit,
    onThemeModeSelected: (AppThemeMode) -> Unit,
    onNotificationClick: () -> Unit,
    onAddCameraShortcutClick: () -> Unit,
    onAboutClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit,
    modifier: Modifier = Modifier,
    showCameraShortcut: Boolean = true,
    dataSharing: DataSharing = DataSharing(),
    onUsageDataChange: (Boolean) -> Unit = {},
    onCrashReportsChange: (Boolean) -> Unit = {},
    darkTheme: Boolean = isPicmorrowDarkTheme(),
) {
    var showThemeSheet by remember { mutableStateOf(false) }
    val colors = settingsColors(darkTheme)
    val scrollState = rememberScrollState()
    val glassRangePx = with(LocalDensity.current) { GLASS_RANGE.toPx() }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = SETTINGS_CONTENT_MAX_WIDTH)
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            ) {
                SettingsTopBar(onBackClick, glass = { scrollState.collapseFraction(glassRangePx) })
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 20.dp),
                ) {
                    // The banner drifts up slower than the page and fades, so scrolling feels layered.
                    SettingsHero(
                        modifier = Modifier.graphicsLayer {
                            translationY = scrollState.value * HERO_PARALLAX
                            alpha = 1f - (scrollState.value / HERO_FADE_DISTANCE).coerceIn(0f, HERO_MAX_FADE)
                        },
                    )
                    Spacer(Modifier.height(26.dp))
                    SettingsSectionLabel(Res.string.settings_appearance, colors.secondaryText)
                    Spacer(Modifier.height(10.dp))
                    SettingsRow(
                        icon = Icons.Rounded.Palette,
                        accent = PhotoTaskCategory.Parking,
                        title = stringResource(Res.string.settings_theme),
                        value = stringResource(uiState.selectedThemeMode.labelRes),
                        colors = colors,
                        onClick = { showThemeSheet = true },
                    )

                    Spacer(Modifier.height(26.dp))
                    SettingsSectionLabel(Res.string.settings_reminders, colors.secondaryText)
                    Spacer(Modifier.height(10.dp))
                    SettingsRow(
                        icon = Icons.Rounded.NotificationsActive,
                        accent = PhotoTaskCategory.Buy,
                        title = stringResource(Res.string.settings_permission_status),
                        value = stringResource(
                            if (notificationsAllowed) Res.string.settings_allowed else Res.string.settings_not_allowed,
                        ),
                        showStatusDot = notificationsAllowed,
                        colors = colors,
                        onClick = onNotificationClick,
                    )

                    if (showCameraShortcut) {
                        Spacer(Modifier.height(26.dp))
                        SettingsSectionLabel(Res.string.settings_camera_shortcut, colors.secondaryText)
                        Spacer(Modifier.height(10.dp))
                        SettingsRow(
                            icon = Icons.Rounded.AddToHomeScreen,
                            accent = PhotoTaskCategory.Collect,
                            title = stringResource(Res.string.settings_add_to_home_screen),
                            subtitle = stringResource(Res.string.settings_camera_shortcut_body),
                            showStatusDot = isCameraShortcutPinned,
                            colors = colors,
                            onClick = onAddCameraShortcutClick,
                        )
                    }

                    Spacer(Modifier.height(26.dp))
                    SettingsSectionLabel(Res.string.settings_storage, colors.secondaryText)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(Res.string.settings_storage_body),
                        color = colors.secondaryText,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                    )
                    Spacer(Modifier.height(12.dp))
                    StorageNotice(colors)

                    Spacer(Modifier.height(26.dp))
                    SettingsSectionLabel(Res.string.settings_privacy, colors.secondaryText)
                    Spacer(Modifier.height(10.dp))
                    SettingsSwitchRow(
                        icon = Icons.Rounded.Insights,
                        accent = PhotoTaskCategory.Parking,
                        title = stringResource(Res.string.settings_usage_data),
                        subtitle = stringResource(Res.string.settings_usage_data_body),
                        checked = dataSharing.usageData,
                        colors = colors,
                        onCheckedChange = onUsageDataChange,
                    )
                    Spacer(Modifier.height(10.dp))
                    SettingsSwitchRow(
                        icon = Icons.Rounded.BugReport,
                        accent = PhotoTaskCategory.Buy,
                        title = stringResource(Res.string.settings_crash_reports),
                        subtitle = stringResource(Res.string.settings_crash_reports_body),
                        checked = dataSharing.crashReports,
                        colors = colors,
                        onCheckedChange = onCrashReportsChange,
                    )

                    Spacer(Modifier.height(26.dp))
                    SettingsSectionLabel(Res.string.settings_about, colors.secondaryText)
                    Spacer(Modifier.height(10.dp))
                    SettingsRow(
                        icon = Icons.Rounded.Info,
                        accent = PhotoTaskCategory.Remember,
                        title = stringResource(Res.string.settings_about_picmorrow),
                        colors = colors,
                        onClick = onAboutClick,
                    )
                    Spacer(Modifier.height(10.dp))
                    SettingsRow(
                        icon = Icons.Rounded.PrivacyTip,
                        accent = PhotoTaskCategory.Remember,
                        title = stringResource(Res.string.settings_privacy_policy),
                        colors = colors,
                        onClick = onPrivacyPolicyClick,
                    )
                    Spacer(Modifier.height(28.dp))
                }
            }
        }
    }

    if (showThemeSheet) {
        LogSheetOpened(AnalyticsEvent.Sheet.Theme)
        ThemeBottomSheet(
            selectedMode = uiState.selectedThemeMode,
            onDismiss = { showThemeSheet = false },
            onSelected = {
                onThemeModeSelected(it)
                showThemeSheet = false
            },
        )
    }
}

@Composable
private fun SettingsTopBar(onBackClick: () -> Unit, glass: () -> Float) {
    val fraction = glass()
    // Drawn above the scrolling page so its glass fade falls over the rows passing beneath.
    Row(
        modifier = Modifier
            .zIndex(1f)
            .fillMaxWidth()
            .glassBackdrop(fraction, MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.outlineVariant)
            .height(lerp(72.dp, 60.dp, fraction))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onClick = onBackClick) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(Res.string.settings_back))
        }
        Text(
            text = stringResource(Res.string.settings_title),
            fontSize = lerp(24.sp, 19.sp, fraction),
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.size(48.dp))
    }
}

/**
 * A coral banner at the top: the camera mark in a frosted circle, the tagline, and a row of the
 * category colors, over soft light circles.
 */
@Composable
private fun SettingsHero(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 124.dp)
            .shadow(16.dp, RoundedCornerShape(24.dp), ambientColor = Coral, spotColor = Coral)
            .background(CoralGradient, RoundedCornerShape(24.dp))
            .drawBehind {
                drawCircle(
                    Color.White.copy(alpha = 0.12f),
                    radius = size.height * 0.75f,
                    center = Offset(size.width, 0f),
                )
                drawCircle(
                    Color.White.copy(alpha = 0.08f),
                    radius = size.height * 0.45f,
                    center = Offset(0f, size.height),
                )
            }
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(Color.White.copy(alpha = 0.22f), CircleShape)
                    .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.PhotoCamera,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp),
                )
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    text = stringResource(Res.string.welcome_title),
                    color = Color.White,
                    fontSize = 22.sp,
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PhotoTaskCategory.entries.forEach { category ->
                        Box(
                            modifier = Modifier
                                .size(width = 22.dp, height = 8.dp)
                                .background(category.gradientBrush, CircleShape)
                                .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionLabel(labelRes: StringResource, color: Color) {
    Text(
        text = stringResource(labelRes),
        modifier = Modifier.a11yHeading(),
        color = color,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    accent: PhotoTaskCategory,
    title: String,
    colors: SettingsColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    value: String? = null,
    subtitle: String? = null,
    showStatusDot: Boolean = false,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.rowBackground,
        border = BorderStroke(1.dp, colors.rowBorder),
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = if (subtitle == null) 60.dp else 84.dp)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Each setting wears its own gradient tile, in the same colors as the categories.
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(accent.gradientBrush, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color.White)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = colors.primaryText,
                    fontSize = 16.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                if (subtitle != null) {
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = subtitle,
                        color = colors.secondaryText,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                    )
                }
            }
            if (showStatusDot) {
                Surface(modifier = Modifier.size(8.dp), shape = RoundedCornerShape(4.dp), color = AllowedGreen) {}
                Spacer(Modifier.width(8.dp))
            }
            if (value != null) {
                Text(text = value, color = colors.secondaryText, fontSize = 14.sp)
                Spacer(Modifier.width(8.dp))
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = colors.chevron,
            )
        }
    }
}

/** A setting that is on or off: tapping anywhere on the row flips the switch. */
@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    accent: PhotoTaskCategory,
    title: String,
    subtitle: String,
    checked: Boolean,
    colors: SettingsColors,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
        shape = RoundedCornerShape(18.dp),
        color = colors.rowBackground,
        border = BorderStroke(1.dp, colors.rowBorder),
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 84.dp)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(accent.gradientBrush, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color.White)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = colors.primaryText,
                    fontSize = 16.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(5.dp))
                Text(text = subtitle, color = colors.secondaryText, fontSize = 13.sp, lineHeight = 18.sp)
            }
            Spacer(Modifier.width(10.dp))
            // The row handles the tap, so the switch itself only shows the state.
            Switch(checked = checked, onCheckedChange = null)
        }
    }
}

@Composable
private fun StorageNotice(colors: SettingsColors) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = colors.noticeBackground,
        border = BorderStroke(1.dp, NoticeBorder),
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = NoticeText,
            )
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = stringResource(Res.string.settings_storage_notice_title),
                    color = NoticeText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(Res.string.settings_storage_notice_body),
                    color = NoticeText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
            }
        }
    }
}

private data class SettingsColors(
    val primaryText: Color,
    val secondaryText: Color,
    val rowBackground: Color,
    val rowBorder: Color,
    val chevron: Color,
    val noticeBackground: Color,
)

@Composable
private fun settingsColors(darkTheme: Boolean): SettingsColors = if (darkTheme) {
    SettingsColors(
        primaryText = MaterialTheme.colorScheme.onBackground,
        secondaryText = DarkSecondaryText,
        rowBackground = DarkSurfaceRaised,
        rowBorder = DarkBorder,
        chevron = DarkSecondaryText,
        noticeBackground = Color(0xFF302A18),
    )
} else {
    SettingsColors(
        primaryText = MaterialTheme.colorScheme.onBackground,
        secondaryText = LightSecondaryText,
        rowBackground = Color.White,
        rowBorder = LightBorder,
        chevron = Color(0xFF9C9894),
        noticeBackground = Color(0xFFFFF8E6),
    )
}

@Preview(name = "Settings - Light", widthDp = 393, heightDp = 852, uiMode = PreviewUiMode.NightNo)
@Preview(name = "Settings - Dark", widthDp = 393, heightDp = 852, uiMode = PreviewUiMode.NightYes)
@Composable
@Suppress("UnusedPrivateMember")
private fun SettingsScreenPreview() {
    val darkTheme = isSystemInDarkTheme()
    PicmorrowTheme(darkTheme) {
        SettingsScreen(
            uiState = ThemeSettingsUiState(),
            notificationsAllowed = true,
            isCameraShortcutPinned = true,
            onBackClick = {},
            onThemeModeSelected = {},
            onNotificationClick = {},
            onAddCameraShortcutClick = {},
            onAboutClick = {},
            onPrivacyPolicyClick = {},
            darkTheme = darkTheme,
        )
    }
}

private val AllowedGreen = Color(0xFF18AF7A)
private val NoticeBorder = Color(0xFFF0B800)
private val NoticeText = Color(0xFFC75A00)
private val SETTINGS_CONTENT_MAX_WIDTH = 720.dp

private val GLASS_RANGE = 48.dp
private const val HERO_PARALLAX = 0.35f
private const val HERO_FADE_DISTANCE = 600f
private const val HERO_MAX_FADE = 0.6f
