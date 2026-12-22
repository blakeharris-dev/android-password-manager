package dev.blakeharris.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
internal data class ExtendedColors(val success: Color)

internal val LightExtendedColors = ExtendedColors(
    success = SuccessGreenLight
)

internal val DarkExtendedColors = ExtendedColors(
    success = SuccessGreenDark
)

internal val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

val ColorScheme.success: Color
    @Composable @ReadOnlyComposable
    get() = LocalExtendedColors.current.success
