package space.tablestone.shopkeeper.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Terracotta = Color(0xFFB4532A)
val Sand = Color(0xFFFBF8F3)
val Cocoa = Color(0xFF2B2118)
val Clay = Color(0xFF7A6B5D)

private val Light = lightColorScheme(
    primary = Terracotta, onPrimary = Color.White,
    primaryContainer = Color(0xFFF6E3D3), onPrimaryContainer = Color(0xFF5A2410),
    secondary = Color(0xFF6B5E52), secondaryContainer = Color(0xFFEFE6DA), onSecondaryContainer = Cocoa,
    tertiary = Color(0xFF2F6F4F), tertiaryContainer = Color(0xFFD7ECDF), onTertiaryContainer = Color(0xFF0F3B24),
    background = Sand, onBackground = Cocoa, surface = Sand, onSurface = Cocoa,
    surfaceVariant = Color(0xFFF1E9DE), onSurfaceVariant = Clay,
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFFFFCF8), surfaceContainer = Color(0xFFF7F1E8),
    surfaceContainerHigh = Color(0xFFF2EBE0), outline = Color(0xFFD9CBB8), outlineVariant = Color(0xFFEADFCE),
    error = Color(0xFFB42318),
)
private val Dark = darkColorScheme(
    primary = Color(0xFFF0A27E), onPrimary = Color(0xFF4A1B07),
    primaryContainer = Color(0xFF6B2E14), onPrimaryContainer = Color(0xFFFFDBCB),
    secondaryContainer = Color(0xFF3A3129), tertiary = Color(0xFF8FD3AE), tertiaryContainer = Color(0xFF1D4A33),
    background = Color(0xFF17120E), surface = Color(0xFF17120E), surfaceVariant = Color(0xFF2A221C),
    surfaceContainerLowest = Color(0xFF120E0B), surfaceContainerLow = Color(0xFF1C1612), surfaceContainer = Color(0xFF211A15),
    surfaceContainerHigh = Color(0xFF2B231D), outlineVariant = Color(0xFF3A3129),
)

private val Type = Typography(
    displaySmall = TextStyle(fontSize = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp),
    headlineSmall = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
)

@Composable
fun ShopkeeperTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, typography = Type, content = content)
}
