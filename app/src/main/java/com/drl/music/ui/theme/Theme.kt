package com.drl.music.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DrlDarkColorScheme = darkColorScheme(
    primary = LiquidGold,
    onPrimary = ObsidianBlack,
    secondary = ChampagneGold,
    background = ObsidianBlack,
    surface = ObsidianSurface,
    onBackground = PlatinumWhite,
    onSurface = PlatinumWhite,
    surfaceVariant = GlassSurface,
    onSurfaceVariant = MutedSilver
)

@Composable
fun DRLMusicTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = ObsidianBlack.toArgb()
            window.navigationBarColor = ObsidianBlack.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = DrlDarkColorScheme,
        content = content
    )
}
