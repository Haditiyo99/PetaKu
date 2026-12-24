package id.petaku.maps.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Primary,
    secondary = Secondary
)

private val DarkColors = darkColorScheme(
    primary = Primary,
    secondary = Secondary
)

/**
 * Tema aplikasi PetaKu.
 * Mengikuti tema sistem (terang/gelap) dengan warna kustom.
 */
@Composable
fun PetaKuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
