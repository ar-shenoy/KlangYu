package app.klangyu.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = Zinnober,
    onPrimary = Papier,
    secondary = Nebelblau,
    onSecondary = Papier,
    tertiary = Messing,
    onTertiary = Tinte,
    background = Papier,
    onBackground = Tinte,
    surface = Papier,
    onSurface = Tinte,
    surfaceVariant = PapierDark,
    onSurfaceVariant = TinteLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = Zinnober,
    onPrimary = Papier,
    secondary = Nebelblau,
    onSecondary = Papier,
    tertiary = Messing,
    onTertiary = Tinte,
    background = Tinte,
    onBackground = Papier,
    surface = Tinte,
    onSurface = Papier,
    surfaceVariant = TinteLight,
    onSurfaceVariant = PapierDark,
)

/**
 * Klangyu Material 3 theme (SPEC 9.1).
 * Dynamic colour on Android 12+ by default; brand fallback otherwise.
 * AMOLED black and custom palettes arrive with Settings (M4).
 */
@Composable
fun KlangyuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = KlangyuTypography,
        content = content,
    )
}
