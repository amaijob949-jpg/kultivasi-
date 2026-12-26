package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val XianxiaDarkColorScheme = darkColorScheme(
    primary = JadeGlow,
    onPrimary = ObsidianNight,
    primaryContainer = JadeDeep,
    onPrimaryContainer = ParchmentLight,
    secondary = ImperialGold,
    onSecondary = ObsidianNight,
    secondaryContainer = GoldDim,
    onSecondaryContainer = GoldBright,
    tertiary = QiAzure,
    onTertiary = ObsidianNight,
    background = ObsidianNight,
    onBackground = ParchmentLight,
    surface = InkDeep,
    onSurface = ParchmentLight,
    surfaceVariant = InkSurface,
    onSurfaceVariant = ParchmentMuted,
    outline = InkBorder,
    error = CinnabarRed,
    onError = ParchmentLight,
)

private val XianxiaShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

@Composable
fun XianxiaTheme(
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = XianxiaDarkColorScheme,
        typography = XianxiaTypography,
        shapes = XianxiaShapes,
        content = content,
    )
}
