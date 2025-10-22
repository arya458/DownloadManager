package io.github.arya458.downloadmanager.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val RedDarkColorScheme = darkColorScheme(
    primary = RedDarkPrimary,
    onPrimary = RedDarkOnPrimary,
    secondary = RedDarkSecondary
)

private val RedLightColorScheme = lightColorScheme(
    primary = RedLightPrimary,
    onPrimary = RedLightOnPrimary,
    secondary = RedLightSecondary
)

private val BlueDarkColorScheme = darkColorScheme(
    primary = BlueDarkPrimary,
    onPrimary = BlueDarkOnPrimary,
    secondary = BlueDarkSecondary
)

private val BlueLightColorScheme = lightColorScheme(
    primary = BlueLightPrimary,
    onPrimary = BlueLightOnPrimary,
    secondary = BlueLightSecondary
)

private val GreenDarkColorScheme = darkColorScheme(
    primary = GreenDarkPrimary,
    onPrimary = GreenDarkOnPrimary,
    secondary = GreenDarkSecondary
)

private val GreenLightColorScheme = lightColorScheme(
    primary = GreenLightPrimary,
    onPrimary = GreenLightOnPrimary,
    secondary = GreenLightSecondary
)

private val PinkDarkColorScheme = darkColorScheme(
    primary = PinkDarkPrimary,
    onPrimary = PinkDarkOnPrimary,
    secondary = PinkDarkSecondary
)

private val PinkLightColorScheme = lightColorScheme(
    primary = PinkLightPrimary,
    onPrimary = PinkLightOnPrimary,
    secondary = PinkLightSecondary
)

private val DeepPurpleDarkColorScheme = darkColorScheme(
    primary = DeepPurpleDarkPrimary,
    onPrimary = DeepPurpleDarkOnPrimary,
    secondary = DeepPurpleDarkSecondary
)

private val DeepPurpleLightColorScheme = lightColorScheme(
    primary = DeepPurpleLightPrimary,
    onPrimary = DeepPurpleLightOnPrimary,
    secondary = DeepPurpleLightSecondary
)

private val DefaultDarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val DefaultLightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
)

@Composable
fun DownloadManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    theme: Int = 0,
    content: @Composable () -> Unit
) {
    val colorScheme = when (theme) {
        1 -> if (darkTheme) RedDarkColorScheme else RedLightColorScheme
        2 -> if (darkTheme) BlueDarkColorScheme else BlueLightColorScheme
        3 -> if (darkTheme) GreenDarkColorScheme else GreenLightColorScheme
        4 -> if (darkTheme) PinkDarkColorScheme else PinkLightColorScheme
        5 -> if (darkTheme) DeepPurpleDarkColorScheme else DeepPurpleLightColorScheme
        else -> if (darkTheme) DefaultDarkColorScheme else DefaultLightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
