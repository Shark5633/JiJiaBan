package com.jijiaban.overtime.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** 墨色主文字 */
val Ink = Color(0xFF1B1D2B)

/** 次级文字 */
val InkSoft = Color(0xFF6C7087)

/** 弱化文字 */
val InkFaint = Color(0xFF9AA0B4)

/** 品牌主色 */
val Accent = Color(0xFF5B6CF9)
val AccentDeep = Color(0xFF4353E0)
val AccentSoft = Color(0xFFE9EBFF)

/** 类型色 */
val Mint = Color(0xFF4FC3A1)
val Amber = Color(0xFFFFB257)
val Coral = Color(0xFFFF8B8B)
val Violet = Color(0xFF8B7CF6)
val Slate = Color(0xFF8D93A8)

private val LightColors = lightColorScheme(
    primary = Accent,
    onPrimary = Color.White,
    primaryContainer = AccentSoft,
    onPrimaryContainer = AccentDeep,
    secondary = Mint,
    onSecondary = Color.White,
    background = Color(0xFFF4F7FF),
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF0F2FA),
    onSurfaceVariant = InkSoft,
    outline = Color(0x221B1D2B),
    error = Coral,
    onError = Color.White
)

@Composable
fun JiaBanTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}
