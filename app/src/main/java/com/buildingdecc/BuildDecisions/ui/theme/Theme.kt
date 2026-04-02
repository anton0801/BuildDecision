package com.buildingdecc.BuildDecisions.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush

// ─── Brand Palette ────────────────────────────────────────────────────────────
object BDColors {
    // Primary — deep teal / construction blue
    val Primary = Color(0xFF0D4F6C)
    val PrimaryLight = Color(0xFF1A7FA8)
    val PrimaryDark = Color(0xFF082E3E)

    // Accent — warm amber / golden
    val Accent = Color(0xFFE8A020)
    val AccentLight = Color(0xFFF5C865)
    val AccentDark = Color(0xFFB87A10)

    // Success / Budget
    val Budget = Color(0xFF2ECC71)
    val BudgetBg = Color(0xFFE8F8F0)

    // Standard / Mid
    val Standard = Color(0xFF3498DB)
    val StandardBg = Color(0xFFE8F4FD)

    // Premium
    val Premium = Color(0xFF9B59B6)
    val PremiumBg = Color(0xFFF5EEF8)

    // Neutrals
    val Background = Color(0xFFF5F7FA)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceVariant = Color(0xFFF0F3F7)
    val OnSurface = Color(0xFF1A2332)
    val OnSurfaceVariant = Color(0xFF5A6478)
    val Divider = Color(0xFFE0E5EC)
    val Placeholder = Color(0xFFA8B2C0)

    // Gradients
    val GradientPrimary = Brush.linearGradient(listOf(Color(0xFF0D4F6C), Color(0xFF1A7FA8)))
    val GradientAccent = Brush.linearGradient(listOf(Color(0xFFE8A020), Color(0xFFF5C865)))
    val GradientSplash = Brush.verticalGradient(listOf(Color(0xFF082E3E), Color(0xFF0D4F6C), Color(0xFF1A7FA8)))
    val GradientCard = Brush.linearGradient(listOf(Color(0xFF1A7FA8), Color(0xFF0D4F6C)))
    val GradientWarm = Brush.linearGradient(listOf(Color(0xFFE8A020), Color(0xFFB87A10)))

    // Status
    val Error = Color(0xFFE74C3C)
    val Warning = Color(0xFFF39C12)
    val Info = Color(0xFF2980B9)
}

// ─── Typography ───────────────────────────────────────────────────────────────
val BDTypography = Typography(
    displayLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        letterSpacing = (-0.5).sp,
        color = BDColors.OnSurface
    ),
    displayMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        letterSpacing = (-0.25).sp,
        color = BDColors.OnSurface
    ),
    headlineLarge = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        letterSpacing = 0.sp,
        color = BDColors.OnSurface
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        color = BDColors.OnSurface
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        color = BDColors.OnSurface
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        color = BDColors.OnSurface
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        color = BDColors.OnSurface
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        color = BDColors.OnSurfaceVariant
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = BDColors.OnSurface
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = BDColors.OnSurface
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        color = BDColors.OnSurfaceVariant
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        letterSpacing = 0.5.sp,
        color = BDColors.OnSurface
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 0.5.sp,
        color = BDColors.OnSurfaceVariant
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        letterSpacing = 0.5.sp,
        color = BDColors.OnSurfaceVariant
    )
)

// ─── Color Scheme ─────────────────────────────────────────────────────────────
val BDColorScheme = lightColorScheme(
    primary = BDColors.Primary,
    onPrimary = Color.White,
    primaryContainer = BDColors.PrimaryLight,
    secondary = BDColors.Accent,
    onSecondary = Color.White,
    background = BDColors.Background,
    surface = BDColors.Surface,
    onSurface = BDColors.OnSurface,
    onBackground = BDColors.OnSurface,
    error = BDColors.Error
)

// ─── Shapes ───────────────────────────────────────────────────────────────────
val BDShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

// ─── Theme ────────────────────────────────────────────────────────────────────
@Composable
fun BuildDecisionsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BDColorScheme,
        typography = BDTypography,
        shapes = BDShapes,
        content = content
    )
}
