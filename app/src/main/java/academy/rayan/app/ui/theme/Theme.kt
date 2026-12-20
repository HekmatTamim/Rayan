package academy.rayan.app.ui.theme

import academy.rayan.app.R
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

// رنگ‌های الهام‌گرفته از ویندوز ۱۱
val Accent = Color(0xFF6CB8FF)
val AccentDeep = Color(0xFF3D8BFF)
val Violet = Color(0xFF9C8CFF)
val Ink = Color(0xFFFFFFFF)
val InkSoft = Color(0xB3FFFFFF)
val InkFaint = Color(0x80FFFFFF)
val BgBase = Color(0xFF070A12)

val Vazirmatn = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
)

private fun Typography.withFont(f: FontFamily) = Typography(
    displayLarge = displayLarge.copy(fontFamily = f),
    displayMedium = displayMedium.copy(fontFamily = f),
    displaySmall = displaySmall.copy(fontFamily = f),
    headlineLarge = headlineLarge.copy(fontFamily = f),
    headlineMedium = headlineMedium.copy(fontFamily = f),
    headlineSmall = headlineSmall.copy(fontFamily = f),
    titleLarge = titleLarge.copy(fontFamily = f),
    titleMedium = titleMedium.copy(fontFamily = f),
    titleSmall = titleSmall.copy(fontFamily = f),
    bodyLarge = bodyLarge.copy(fontFamily = f),
    bodyMedium = bodyMedium.copy(fontFamily = f),
    bodySmall = bodySmall.copy(fontFamily = f),
    labelLarge = labelLarge.copy(fontFamily = f),
    labelMedium = labelMedium.copy(fontFamily = f),
    labelSmall = labelSmall.copy(fontFamily = f),
)

@Composable
fun RayanTheme(content: @Composable () -> Unit) {
    val scheme = darkColorScheme(
        primary = Accent,
        onPrimary = Color(0xFF00212F),
        secondary = Violet,
        background = BgBase,
        onBackground = Ink,
        surface = Color(0xFF101528),
        onSurface = Ink,
    )
    MaterialTheme(
        colorScheme = scheme,
        typography = Typography().withFont(Vazirmatn),
        content = content,
    )
}
