@file:Suppress("UnusedPrivateMember")

package com.envycorp.envypdf.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.envycorp.envypdf.R
import com.envycorp.envypdf.extensions.isTiramisuPlus
import com.envycorp.envypdf.ui.components.SimpleColumnScaffold
import com.envycorp.envypdf.ui.theme.DocumentsAppThemeSurface
import com.envycorp.envypdf.ui.theme.SimpleTheme

@Composable
internal fun SettingsScreen(
    displayLanguage: String,
    isUseEnglishEnabled: Boolean,
    isUseEnglishChecked: Boolean,
    isShowingCheckmarksOnSwitches: Boolean,
    rememberPdfPage: Boolean,
    horizontalPdfPaging: Boolean,
    showPdfPageIndicator: Boolean,
    showFileLocations: Boolean,
    darkPages: Boolean,
    autoHideReadingBars: Boolean,
    onUseEnglishPress: (Boolean) -> Unit,
    onSetupLanguagePress: () -> Unit,
    onRememberPdfPageChange: (Boolean) -> Unit,
    onHorizontalPdfPagingChange: (Boolean) -> Unit,
    onPdfPageIndicatorChange: (Boolean) -> Unit,
    onShowFileLocationsChange: (Boolean) -> Unit,
    onDarkPagesChange: (Boolean) -> Unit,
    onAutoHideReadingBarsChange: (Boolean) -> Unit,
    customizeColors: () -> Unit,
    onAbout: () -> Unit,
    goBack: () -> Unit,
) {
    SimpleColumnScaffold(title = stringResource(id = com.envycorp.envypdf.R.string.settings), goBack = goBack) {
        EnvySettingsSection(title = "Appearance") {
            EnvySettingsRow(
                icon = Icons.Filled.Palette,
                iconTint = Color(0xFFE8910C),
                title = "Colours & theme",
                subtitle = "Make EnvyPDF yours",
                onClick = customizeColors,
            ) {
                EnvyChevron()
            }
        }

        EnvySettingsSection(title = "Reading") {
            EnvySettingsRow(
                icon = Icons.Filled.History,
                iconTint = SimpleTheme.colorScheme.primary,
                title = "Remember my page",
                subtitle = "Open exactly where you stopped",
            ) {
                Switch(checked = rememberPdfPage, onCheckedChange = onRememberPdfPageChange)
            }
            EnvyRowDivider()
            EnvySettingsRow(
                icon = Icons.Filled.SwapHoriz,
                iconTint = Color(0xFF0E9594),
                title = "Swipe sideways between pages",
                subtitle = "Off: scroll up and down like a book",
            ) {
                Switch(checked = horizontalPdfPaging, onCheckedChange = onHorizontalPdfPagingChange)
            }
            EnvyRowDivider()
            EnvySettingsRow(
                icon = Icons.Filled.FormatListNumbered,
                iconTint = Color(0xFF5C6BC0),
                title = "Show page numbers",
                subtitle = "See 12 / 300 at the bottom",
            ) {
                Switch(checked = showPdfPageIndicator, onCheckedChange = onPdfPageIndicatorChange)
            }
            EnvyRowDivider()
            EnvySettingsRow(
                icon = Icons.Filled.DarkMode,
                iconTint = Color(0xFF7E57C2),
                title = "Dark pages",
                subtitle = "Easier on the eyes at night",
            ) {
                Switch(checked = darkPages, onCheckedChange = onDarkPagesChange)
            }
            EnvyRowDivider()
            EnvySettingsRow(
                icon = Icons.Filled.VisibilityOff,
                iconTint = Color(0xFF00897B),
                title = "Auto-hide bars while reading",
                subtitle = "Bars fade away while you read. Tap the page to bring them back",
            ) {
                Switch(checked = autoHideReadingBars, onCheckedChange = onAutoHideReadingBarsChange)
            }
        }

        EnvySettingsSection(title = "Library") {
            EnvySettingsRow(
                icon = Icons.Filled.Folder,
                iconTint = Color(0xFFEF6C00),
                title = "See full file paths",
                subtitle = "Folder path under every file name",
            ) {
                Switch(checked = showFileLocations, onCheckedChange = onShowFileLocationsChange)
            }
        }

        if (isUseEnglishEnabled || isTiramisuPlus()) {
            EnvySettingsSection(title = "Language") {
                if (isUseEnglishEnabled) {
                    EnvySettingsRow(
                        icon = Icons.Filled.Language,
                        iconTint = Color(0xFF00897B),
                        title = "Use English only",
                        subtitle = "Off: follow my phone language",
                    ) {
                        Switch(checked = isUseEnglishChecked, onCheckedChange = onUseEnglishPress)
                    }
                }
                if (isTiramisuPlus()) {
                    EnvySettingsRow(
                        icon = Icons.Filled.Language,
                        iconTint = Color(0xFF00897B),
                        title = stringResource(id = com.envycorp.envypdf.R.string.language),
                        subtitle = displayLanguage,
                        onClick = onSetupLanguagePress,
                    ) {
                        EnvyChevron()
                    }
                }
            }
        }

        EnvySettingsSection(title = "About Envy") {
            EnvySettingsRow(
                icon = Icons.Filled.Info,
                iconTint = SimpleTheme.colorScheme.primary,
                title = "About EnvyPDF",
                subtitle = "By Envy Corp • Made with love in Gangarampur",
                onClick = onAbout,
            ) {
                EnvyChevron()
            }
        }

        Text(
            text = "Made with Love By P Sarkar",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 28.dp),
            style = SimpleTheme.typography.bodySmall,
            color = SimpleTheme.colorScheme.onSurface.copy(alpha = 0.55f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

@Composable
internal fun EnvySettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            text = title,
            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp),
            style = SimpleTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = SimpleTheme.colorScheme.onSurface.copy(alpha = 0.72f),
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = SimpleTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            contentColor = SimpleTheme.colorScheme.onSurface,
        ) {
            Column(content = content)
        }
    }
}

@Composable
internal fun EnvySettingsRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = RoundedCornerShape(12.dp),
            color = iconTint.copy(alpha = 0.16f),
            contentColor = iconTint,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(22.dp))
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 14.dp, end = 10.dp),
        ) {
            Text(
                text = title,
                style = SimpleTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = SimpleTheme.colorScheme.onSurface,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    modifier = Modifier.padding(top = 2.dp),
                    style = SimpleTheme.typography.bodySmall,
                    color = SimpleTheme.colorScheme.onSurface.copy(alpha = 0.62f),
                )
            }
        }
        trailing()
    }
}

@Composable
internal fun EnvyRowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 70.dp, end = 16.dp),
        color = SimpleTheme.colorScheme.onSurface.copy(alpha = 0.08f),
    )
}

@Composable
internal fun EnvyChevron() {
    Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = SimpleTheme.colorScheme.onSurface.copy(alpha = 0.45f),
        modifier = Modifier.size(24.dp),
    )
}

@Composable
@Preview(showBackground = true)
private fun SettingsScreenPreview() {
    DocumentsAppThemeSurface {
        SettingsScreen(
            displayLanguage = "English",
            isUseEnglishEnabled = false,
            isUseEnglishChecked = false,
            isShowingCheckmarksOnSwitches = false,
            rememberPdfPage = true,
            horizontalPdfPaging = false,
            showPdfPageIndicator = true,
            showFileLocations = false,
            darkPages = false,
            autoHideReadingBars = true,
            onUseEnglishPress = {},
            onSetupLanguagePress = {},
            onRememberPdfPageChange = {},
            onHorizontalPdfPagingChange = {},
            onPdfPageIndicatorChange = {},
            onShowFileLocationsChange = {},
            onDarkPagesChange = {},
            onAutoHideReadingBarsChange = {},
            customizeColors = {},
            onAbout = {},
            goBack = {},
        )
    }
}
