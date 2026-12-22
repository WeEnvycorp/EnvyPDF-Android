package com.envycorp.envypdf.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.envycorp.envypdf.R
import com.envycorp.envypdf.extensions.config
import com.envycorp.envypdf.ui.theme.SimpleTheme
import com.envycorp.envypdf.ui.theme.isNotLitWell
import com.envycorp.envypdf.ui.theme.isSurfaceLitWell
import kotlin.math.max
import kotlin.math.min

/**
 * EnvyPDF's own top-bar scaffolds, written from scratch for the branded UI.
 *
 * They follow Material 3 edge-to-edge layout: the top bar draws behind the
 * status bar, fades to the user's primary colour while scrolling, and the
 * content is placed beneath the bar.
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleScaffold(
    modifier: Modifier = Modifier,
    darkStatusBarIcons: Boolean = true,
    customTopBar: @Composable (
        scrolledColor: Color,
        navigationInteractionSource: MutableInteractionSource,
        scrollBehavior: TopAppBarScrollBehavior,
        statusBarColor: Int,
        colorTransitionFraction: Float,
        contrastColor: Color,
    ) -> Unit,
    customContent: @Composable (BoxScope.(PaddingValues) -> Unit),
) {
    val context = LocalContext.current
    val statusBarColor = context.config.primaryColor
    val contrastColor = contrastColorFor(statusBarColor)
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    val colorTransitionFraction = scrollBehavior.state.overlappedFraction
    val scrolledColor = scrolledColorFor(
        colorTransitionFraction = colorTransitionFraction,
        contrastColor = contrastColor,
    )
    val interactionSource = remember { MutableInteractionSource() }
    SyncStatusBarIcons(
        scrolledColor = scrolledColor,
        darkStatusBarIcons = darkStatusBarIcons,
    )

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            customTopBar(
                scrolledColor,
                interactionSource,
                scrollBehavior,
                statusBarColor,
                colorTransitionFraction,
                contrastColor,
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SimpleTheme.colorScheme.surface)
                .consumeTopBarPadding(paddingValues),
        ) {
            customContent(paddingValues)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleColumnScaffold(
    title: String,
    goBack: () -> Unit,
    modifier: Modifier = Modifier,
    reverseLayout: Boolean = false,
    verticalArrangement: Arrangement.Vertical =
        if (!reverseLayout) Arrangement.Top else Arrangement.Bottom,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    scrollState: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.(PaddingValues) -> Unit,
) {
    val context = LocalContext.current
    val statusBarColor = context.config.primaryColor
    val contrastColor = contrastColorFor(statusBarColor)
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    val colorTransitionFraction = scrollBehavior.state.overlappedFraction
    val scrolledColor = scrolledColorFor(
        colorTransitionFraction = colorTransitionFraction,
        contrastColor = contrastColor,
    )
    SyncStatusBarIcons(scrolledColor = scrolledColor)

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            ColumnTopBar(
                title = title,
                goBack = goBack,
                scrolledColor = scrolledColor,
                scrollBehavior = scrollBehavior,
                statusBarColor = statusBarColor,
                colorTransitionFraction = colorTransitionFraction,
                contrastColor = contrastColor,
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SimpleTheme.colorScheme.surface)
                .consumeTopBarPadding(paddingValues),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState),
                verticalArrangement = verticalArrangement,
                horizontalAlignment = horizontalAlignment,
            ) {
                content(paddingValues)
                Spacer(modifier = Modifier.padding(bottom = paddingValues.calculateBottomPadding()))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ColumnTopBar(
    title: String,
    goBack: () -> Unit,
    scrolledColor: Color,
    scrollBehavior: TopAppBarScrollBehavior,
    statusBarColor: Int,
    colorTransitionFraction: Float,
    contrastColor: Color,
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                modifier = Modifier.padding(end = 8.dp),
                color = scrolledColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = {
            IconButton(onClick = goBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(id = R.string.back),
                    tint = scrolledColor,
                )
            }
        },
        scrollBehavior = scrollBehavior,
        colors = simpleTopAppBarColors(
            statusBarColor = statusBarColor,
            colorTransitionFraction = colorTransitionFraction,
            contrastColor = contrastColor,
        ),
        modifier = Modifier.topAppBarPaddings(),
        windowInsets = topAppBarInsets(),
    )
}

@Composable
fun simpleTopAppBarColors(
    statusBarColor: Int,
    colorTransitionFraction: Float,
    contrastColor: Color,
) = TopAppBarDefaults.topAppBarColors(
    containerColor = if (colorTransitionFraction == 1f) {
        contrastColor
    } else {
        SimpleTheme.colorScheme.surface
    },
    scrolledContainerColor = Color(statusBarColor),
    navigationIconContentColor = if (colorTransitionFraction == 1f) {
        contrastColor
    } else {
        SimpleTheme.colorScheme.surface
    },
)

@Composable
fun topAppBarInsets(): WindowInsets =
    TopAppBarDefaults.windowInsets.exclude(WindowInsets.navigationBars)

@Composable
fun Modifier.topAppBarPaddings(
    paddingValues: PaddingValues = WindowInsets.navigationBars.asPaddingValues(),
): Modifier {
    val layoutDirection = LocalLayoutDirection.current
    return padding(
        top = paddingValues.calculateTopPadding(),
        start = paddingValues.calculateStartPadding(layoutDirection),
        end = paddingValues.calculateEndPadding(layoutDirection),
    )
}

@Composable
private fun Modifier.consumeTopBarPadding(paddingValues: PaddingValues): Modifier {
    val layoutDirection = LocalLayoutDirection.current
    return padding(
        top = paddingValues.calculateTopPadding(),
        start = paddingValues.calculateStartPadding(layoutDirection),
        end = paddingValues.calculateEndPadding(layoutDirection),
    )
}

@Composable
private fun scrolledColorFor(
    colorTransitionFraction: Float,
    contrastColor: Color,
): Color = lerp(
    start = if (isSurfaceLitWell()) Color.Black else Color.White,
    stop = contrastColor,
    fraction = if (colorTransitionFraction > 0.01f) 1f else 0f,
)

@Composable
private fun SyncStatusBarIcons(
    scrolledColor: Color,
    darkStatusBarIcons: Boolean = true,
) {
    val view = LocalView.current
    val darkIcons = scrolledColor.isNotLitWell() && darkStatusBarIcons
    if (view.isInEditMode) return
    SideEffect {
        val activity = view.context.findActivity() ?: return@SideEffect
        WindowCompat.getInsetsController(activity.window, view)
            .isAppearanceLightStatusBars = darkIcons
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Picks readable icon/text colour (black or white) for a solid background.
 */
internal fun contrastColorFor(background: Int): Color {
    val red = (background shr 16) and 0xFF
    val green = (background shr 8) and 0xFF
    val blue = background and 0xFF
    val brightness = (red * 0.299f + green * 0.587f + blue * 0.114f) / 255f
    return if (brightness > 0.6f) Color.Black else Color.White
}
