package com.walletapp.finance.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val Navy = Color(0xFF0B1F3A)
val Emerald = Color(0xFF10B981)
val TealSavings = Color(0xFF14B8A6)
val IncomeGreen = Color(0xFF22C55E)
val ExpenseRed = Color(0xFFF26D6D)

/** Semantic finance colors, available via LocalFinanceColors.current. */
data class FinanceColors(val income: Color, val expense: Color, val savings: Color)
val LocalFinanceColors = staticCompositionLocalOf { FinanceColors(IncomeGreen, ExpenseRed, TealSavings) }

private val Light = lightColorScheme(
    primary = Navy, onPrimary = Color.White,
    secondary = Emerald, onSecondary = Color.White,
    tertiary = TealSavings,
    background = Color(0xFFF5F7FA), onBackground = Color(0xFF111827),
    surface = Color.White, onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFE8ECF2), onSurfaceVariant = Color(0xFF475569),
)
private val Dark = darkColorScheme(
    primary = Color(0xFF9DB9E3), onPrimary = Navy,
    secondary = Emerald, onSecondary = Color(0xFF00201A),
    tertiary = TealSavings,
    background = Color(0xFF0A1424), onBackground = Color(0xFFE5E9F0),
    surface = Color(0xFF111D31), onSurface = Color(0xFFE5E9F0),
    surfaceVariant = Color(0xFF1B2A44), onSurfaceVariant = Color(0xFFA9B6CB),
)
private val WalletShapes = Shapes(
    small = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
)

@Composable
fun WalletTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalFinanceColors provides FinanceColors(IncomeGreen, ExpenseRed, TealSavings)) {
        MaterialTheme(colorScheme = if (darkTheme) Dark else Light, shapes = WalletShapes, content = content)
    }
}
