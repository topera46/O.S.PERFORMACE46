package br.com.osstore.performace46.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Colors = darkColorScheme(
    primary = Color(0xFF62D99A),
    background = Color(0xFF0D1117),
    surface = Color(0xFF161D27),
    onPrimary = Color(0xFF0D1117),
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun OSPerformanceTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, content = content)
}
