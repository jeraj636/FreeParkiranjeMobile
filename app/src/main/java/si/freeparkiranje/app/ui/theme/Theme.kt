
package si.freeparkiranje.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Blue,
    onPrimary = Black,

    secondary = Slate,
    onSecondary = White,

    tertiary = Light,
    onTertiary = Black,

    background = Black,
    onBackground = Light,

    surface = Navy,
    onSurface = Light,

    surfaceVariant = Slate,
    onSurfaceVariant = Light,

    outline = Slate
)

private val LightColorScheme = lightColorScheme(
    primary = Navy,
    onPrimary = White,

    secondary = Slate,
    onSecondary = White,

    tertiary = Blue,
    onTertiary = Black,

    background = Light,
    onBackground = Black,

    surface = White,
    onSurface = Black,

    surfaceVariant = Light,
    onSurfaceVariant = Navy,

    outline = Slate
)

@Composable
fun FreeParkiranjeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
