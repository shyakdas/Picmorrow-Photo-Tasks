@file:Suppress("MagicNumber")

package com.picmorrow.feature.settings.presentation.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.feature.settings.domain.model.AppThemeMode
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
import com.picmorrow.resources.settings_not_allowed
import com.picmorrow.resources.settings_permission_status
import com.picmorrow.resources.settings_privacy_policy
import com.picmorrow.resources.settings_reminders
import com.picmorrow.resources.settings_storage
import com.picmorrow.resources.settings_storage_body
import com.picmorrow.resources.settings_storage_notice_body
import com.picmorrow.resources.settings_storage_notice_title
import com.picmorrow.resources.settings_theme
import com.picmorrow.resources.settings_theme_dark
import com.picmorrow.resources.settings_theme_light
import com.picmorrow.resources.settings_theme_system
import com.picmorrow.resources.settings_title
import com.picmorrow.ui.preview.PreviewUiMode
import com.picmorrow.ui.theme.DarkBorder
import com.picmorrow.ui.theme.DarkSecondaryText
import com.picmorrow.ui.theme.DarkSurfaceRaised
import com.picmorrow.ui.theme.LightBorder
import com.picmorrow.ui.theme.LightSecondaryText
import com.picmorrow.ui.theme.PicmorrowTheme
import com.picmorrow.ui.theme.isPicmorrowDarkTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeBottomSheet(
    selectedMode: AppThemeMode,
    onDismiss: () -> Unit,
    onSelected: (AppThemeMode) -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        ThemeSheetContent(selectedMode = selectedMode, onSelected = onSelected)
    }
}

@Composable
fun ThemeSheetContent(
    selectedMode: AppThemeMode,
    onSelected: (AppThemeMode) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup()
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, bottom = 20.dp),
    ) {
        Text(
            text = stringResource(Res.string.settings_theme),
            fontSize = 22.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(12.dp))
        ThemeOptions.forEach { mode ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .selectable(
                        selected = selectedMode == mode,
                        onClick = { onSelected(mode) },
                        role = Role.RadioButton,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(mode.labelRes),
                    modifier = Modifier.weight(1f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                )
                if (selectedMode == mode) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

internal val AppThemeMode.labelRes: StringResource
    get() = when (this) {
        AppThemeMode.System -> Res.string.settings_theme_system
        AppThemeMode.Light -> Res.string.settings_theme_light
        AppThemeMode.Dark -> Res.string.settings_theme_dark
    }

private val ThemeOptions = listOf(AppThemeMode.System, AppThemeMode.Dark, AppThemeMode.Light)
