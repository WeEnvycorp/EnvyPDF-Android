package com.envycorp.envypdf.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.envycorp.envypdf.extensions.config
import com.envycorp.envypdf.models.AppThemeMode
import com.envycorp.envypdf.models.DocumentViewMode
import org.fossify.commons.compose.lists.SimpleColumnScaffold
import org.fossify.commons.compose.theme.SimpleTheme

@Composable
internal fun EnvyCustomizeScreen(goBack: () -> Unit) {
    val context = LocalContext.current
    val config = remember { context.config }

    val systemDarkNow = androidx.compose.foundation.isSystemInDarkTheme()
    var themeMode by remember { mutableStateOf(config.appThemeMode) }
    var isLightTheme by remember {
        mutableStateOf(
            when (config.appThemeMode) {
                AppThemeMode.LIGHT -> true
                AppThemeMode.DARK -> false
                AppThemeMode.SYSTEM -> !systemDarkNow
            },
        )
    }
    var primaryColor by remember { mutableStateOf(config.primaryColor) }
    var backgroundColor by remember { mutableStateOf(config.backgroundColor) }
    var textColor by remember { mutableStateOf(config.textColor) }
    var viewMode by remember { mutableStateOf(config.documentViewMode) }

    val primaryPalette = remember {
        val ids = context.resources.getIntArray(org.fossify.commons.R.array.md_primary_colors)
        if (ids.isEmpty()) {
            intArrayOf(
                0xFF1565C0.toInt(), 0xFF1976D2.toInt(), 0xFF0D47A1.toInt(),
                0xFF2E7D32.toInt(), 0xFFEF6C00.toInt(), 0xFFC62828.toInt(),
                0xFF6A1B9A.toInt(), 0xFF00897B.toInt(), 0xFF546E7A.toInt(),
            )
        } else {
            ids
        }
    }
    val backgroundPalette = remember {
        listOf(
            0xFFFFFFFF.toInt(), 0xFFF4F7FB.toInt(), 0xFFE9EEF4.toInt(),
            0xFFD6E4F7.toInt(), 0xFF2A2F36.toInt(), 0xFF0F1419.toInt(), 0xFF10233F.toInt(),
        )
    }
    val textPalette = remember {
        listOf(
            0xFF14181D.toInt(), 0xFF3E4A58.toInt(), 0xFF1565C0.toInt(),
            0xFFE3E9F0.toInt(), 0xFFFFFFFF.toInt(),
        )
    }

    SimpleColumnScaffold(title = "Colours & theme", goBack = goBack) {
        EnvySettingsSection(title = "App theme") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EnvyThemeChoice(
                    label = "Light",
                    icon = { tint ->
                        Icon(Icons.Filled.LightMode, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                    },
                    selected = themeMode == AppThemeMode.LIGHT,
                    onClick = {
                        themeMode = AppThemeMode.LIGHT
                        isLightTheme = true
                        config.appThemeMode = AppThemeMode.LIGHT
                        backgroundColor = android.graphics.Color.WHITE
                        textColor = android.graphics.Color.parseColor("#FF14181D")
                        config.backgroundColor = backgroundColor
                        config.customBackgroundColor = backgroundColor
                        config.textColor = textColor
                        config.customTextColor = textColor
                    },
                    modifier = Modifier.weight(1f),
                )
                Box(modifier = Modifier.size(10.dp))
                EnvyThemeChoice(
                    label = "Dark",
                    icon = { tint ->
                        Icon(Icons.Filled.NightlightRound, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                    },
                    selected = themeMode == AppThemeMode.DARK,
                    onClick = {
                        themeMode = AppThemeMode.DARK
                        isLightTheme = false
                        config.appThemeMode = AppThemeMode.DARK
                        backgroundColor = android.graphics.Color.parseColor("#FF0F1419")
                        textColor = android.graphics.Color.parseColor("#FFE3E9F0")
                        config.backgroundColor = backgroundColor
                        config.customBackgroundColor = backgroundColor
                        config.textColor = textColor
                        config.customTextColor = textColor
                    },
                    modifier = Modifier.weight(1f),
                )
                Box(modifier = Modifier.size(10.dp))
                EnvyThemeChoice(
                    label = "System",
                    icon = { tint ->
                        Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                    },
                    selected = themeMode == AppThemeMode.SYSTEM,
                    onClick = {
                        themeMode = AppThemeMode.SYSTEM
                        config.appThemeMode = AppThemeMode.SYSTEM
                        val systemDark = systemDarkNow
                        isLightTheme = !systemDark
                        if (systemDark) {
                            backgroundColor = android.graphics.Color.parseColor("#FF0F1419")
                            textColor = android.graphics.Color.parseColor("#FFE3E9F0")
                        } else {
                            backgroundColor = android.graphics.Color.WHITE
                            textColor = android.graphics.Color.parseColor("#FF14181D")
                        }
                        config.backgroundColor = backgroundColor
                        config.customBackgroundColor = backgroundColor
                        config.textColor = textColor
                        config.customTextColor = textColor
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        EnvySettingsSection(title = "Document layout") {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(
                    text = "How your shelf shows documents",
                    style = SimpleTheme.typography.bodyMedium,
                    color = SimpleTheme.colorScheme.onSurface.copy(alpha = 0.66f),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    EnvyLayoutChoice(
                        label = "List",
                        icon = { tint ->
                            Icon(Icons.AutoMirrored.Filled.ViewList, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                        },
                        selected = viewMode == DocumentViewMode.LIST,
                        onClick = {
                            viewMode = DocumentViewMode.LIST
                            config.documentViewMode = DocumentViewMode.LIST
                        },
                        modifier = Modifier.weight(1f),
                    )
                    Box(modifier = Modifier.size(8.dp))
                    EnvyLayoutChoice(
                        label = "Grid",
                        icon = { tint ->
                            Icon(Icons.Filled.GridView, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                        },
                        selected = viewMode == DocumentViewMode.GRID,
                        onClick = {
                            viewMode = DocumentViewMode.GRID
                            config.documentViewMode = DocumentViewMode.GRID
                        },
                        modifier = Modifier.weight(1f),
                    )
                    Box(modifier = Modifier.size(8.dp))
                    EnvyLayoutChoice(
                        label = "Compact",
                        icon = { tint ->
                            Icon(Icons.Filled.FormatListBulleted, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                        },
                        selected = viewMode == DocumentViewMode.COMPACT,
                        onClick = {
                            viewMode = DocumentViewMode.COMPACT
                            config.documentViewMode = DocumentViewMode.COMPACT
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        EnvySettingsSection(title = "Primary colour") {
            EnvySwatchRow(
                colors = primaryPalette.toList(),
                selected = primaryColor,
                onSelect = { color ->
                    primaryColor = color
                    config.primaryColor = color
                    config.accentColor = color
                    config.customPrimaryColor = color
                    config.customAccentColor = color
                    config.appIconColor = color
                    config.lastIconColor = color
                },
            )
        }

        EnvySettingsSection(title = "Background colour") {
            EnvySwatchRow(
                colors = backgroundPalette,
                selected = backgroundColor,
                onSelect = { color ->
                    backgroundColor = color
                    config.backgroundColor = color
                    config.customBackgroundColor = color
                    isLightTheme = Color(color).luminance() > 0.5f
                    themeMode = if (isLightTheme) AppThemeMode.LIGHT else AppThemeMode.DARK
                    config.appThemeMode = themeMode
                },
            )
        }

        EnvySettingsSection(title = "Text colour") {
            EnvySwatchRow(
                colors = textPalette,
                selected = textColor,
                onSelect = { color ->
                    textColor = color
                    config.textColor = color
                    config.customTextColor = color
                },
            )
        }

        Text(
            text = "Changes apply instantly ✨",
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
private fun EnvyThemeChoice(
    label: String,
    icon: @Composable (Color) -> Unit,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val container = if (selected) {
        SimpleTheme.colorScheme.primaryContainer
    } else {
        SimpleTheme.colorScheme.surface
    }
    val content = if (selected) {
        SimpleTheme.colorScheme.onPrimaryContainer
    } else {
        SimpleTheme.colorScheme.onSurface.copy(alpha = 0.65f)
    }
    Surface(
        onClick = onClick,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        color = container,
        contentColor = content,
        border = if (selected) {
            null
        } else {
            androidx.compose.foundation.BorderStroke(
                1.dp,
                SimpleTheme.colorScheme.outline.copy(alpha = 0.35f),
            )
        },
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            icon(content)
            Text(
                text = label,
                modifier = Modifier.padding(start = 8.dp),
                style = SimpleTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = content,
            )
        }
    }
}

@Composable
private fun EnvyLayoutChoice(
    label: String,
    icon: @Composable (Color) -> Unit,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val container = if (selected) {
        SimpleTheme.colorScheme.primaryContainer
    } else {
        SimpleTheme.colorScheme.surface
    }
    val content = if (selected) {
        SimpleTheme.colorScheme.onPrimaryContainer
    } else {
        SimpleTheme.colorScheme.onSurface.copy(alpha = 0.65f)
    }
    Surface(
        onClick = onClick,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        color = container,
        contentColor = content,
        border = if (selected) {
            null
        } else {
            androidx.compose.foundation.BorderStroke(
                1.dp,
                SimpleTheme.colorScheme.outline.copy(alpha = 0.35f),
            )
        },
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            icon(content)
            Text(
                text = label,
                modifier = Modifier.padding(top = 6.dp),
                style = SimpleTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = content,
            )
        }
    }
}

@Composable
private fun EnvySwatchRow(
    colors: List<Int>,
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        colors.forEach { colorInt ->
            val isSelected = colorInt == selected
            Box(
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(colorInt))
                    .border(
                        width = if (isSelected) 3.dp else 1.dp,
                        color = if (isSelected) {
                            SimpleTheme.colorScheme.primary
                        } else {
                            SimpleTheme.colorScheme.outline.copy(alpha = 0.4f)
                        },
                        shape = CircleShape,
                    )
                    .clickable { onSelect(colorInt) },
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Selected",
                        tint = if (Color(colorInt).luminance() < 0.5f) Color.White else Color.Black,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}
