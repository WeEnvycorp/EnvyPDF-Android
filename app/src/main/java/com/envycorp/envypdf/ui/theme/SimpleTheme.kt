package com.envycorp.envypdf.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * EnvyPDF's tiny Material3 helper. Mirrors the properties the screens use
 * from the app theme so they stay in one place.
 */
@Immutable
object SimpleTheme {
    val colorScheme: ColorScheme
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme

    val typography: Typography
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.typography

    val shapes: Shapes
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.shapes
}

@Composable
@ReadOnlyComposable
fun isSurfaceNotLitWell(threshold: Float = SURFACE_LUMINANCE_THRESHOLD): Boolean =
    SimpleTheme.colorScheme.surface.luminance() < threshold

@Composable
@ReadOnlyComposable
fun isSurfaceLitWell(threshold: Float = SURFACE_LUMINANCE_THRESHOLD): Boolean =
    SimpleTheme.colorScheme.surface.luminance() > threshold

fun Color.isNotLitWell(threshold: Float = SURFACE_LUMINANCE_THRESHOLD): Boolean =
    luminance() < threshold

private const val SURFACE_LUMINANCE_THRESHOLD = 0.5f
