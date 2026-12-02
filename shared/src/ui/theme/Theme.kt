package com.example.seasalemobile.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object SeaMobileColors {
    val Primary = Color(0xFF00288E)
    val OnPrimary = Color(0xFFFFFFFF)
    val PrimaryContainer = Color(0xFF1E40AF)
    val OnPrimaryContainer = Color(0xFFA8B8FF)
    val PrimaryFixed = Color(0xFFDDE1FF)
    val PrimaryFixedDim = Color(0xFFB8C4FF)
    val OnPrimaryFixed = Color(0xFF001453)
    val OnPrimaryFixedVariant = Color(0xFF173BAB)

    val Secondary = Color(0xFF006398)
    val SecondaryAccent = Color(0xFF0284C7)
    val OnSecondary = Color(0xFFFFFFFF)
    val SecondaryContainer = Color(0xFF5BB8FE)
    val OnSecondaryContainer = Color(0xFF00476E)
    val SecondaryFixed = Color(0xFFCCE5FF)
    val OnSecondaryFixedVariant = Color(0xFF004B73)

    val Tertiary = Color(0xFF2D3449)
    val OnTertiary = Color(0xFFFFFFFF)

    val Background = Color(0xFFF8F9FF)
    val OnBackground = Color(0xFF0B1C30)
    val Surface = Color(0xFFF8F9FF)
    val OnSurface = Color(0xFF0B1C30)
    val OnSurfaceVariant = Color(0xFF444653)

    val SurfaceContainerLowest = Color(0xFFFFFFFF)
    val SurfaceContainerLow = Color(0xFFEFF4FF)
    val SurfaceContainer = Color(0xFFE5EEFF)
    val SurfaceContainerHigh = Color(0xFFDCE9FF)
    val SurfaceContainerHighest = Color(0xFFD3E4FE)
    val SurfaceVariant = Color(0xFFD3E4FE)

    val Outline = Color(0xFF757684)
    val OutlineVariant = Color(0xFFC4C5D5)
    val HairlineBorder = Color(0xFFE2E8F0)

    val Error = Color(0xFFBA1A1A)
    val OnError = Color(0xFFFFFFFF)
    val ErrorContainer = Color(0xFFFFDAD6)
    val OnErrorContainer = Color(0xFF93000A)

    // ERP & Inventory Semantic States
    val Emerald50 = Color(0xFFECFDF5)
    val Emerald400 = Color(0xFF34D399)
    val Emerald500 = Color(0xFF10B981)
    val Emerald600 = Color(0xFF059669)
    val Emerald700 = Color(0xFF047857)
    val EmeraldBorder = Color(0xFFA7F3D0)

    val Amber50 = Color(0xFFFFFBEB)
    val Amber600 = Color(0xFFD97706)
    val Amber700 = Color(0xFFB45309)
    val AmberBorder = Color(0xFFFDE68A)

    val Rose50 = Color(0xFFFFF1F2)
    val Rose600 = Color(0xFFE11D48)
    val Rose700 = Color(0xFFBE123C)
    val RoseBorder = Color(0xFFFECDD3)
}

private val LightColorScheme = lightColorScheme(
    primary = SeaMobileColors.Primary,
    onPrimary = SeaMobileColors.OnPrimary,
    primaryContainer = SeaMobileColors.PrimaryContainer,
    onPrimaryContainer = SeaMobileColors.OnPrimaryContainer,
    secondary = SeaMobileColors.Secondary,
    onSecondary = SeaMobileColors.OnSecondary,
    secondaryContainer = SeaMobileColors.SecondaryContainer,
    onSecondaryContainer = SeaMobileColors.OnSecondaryContainer,
    tertiary = SeaMobileColors.Tertiary,
    onTertiary = SeaMobileColors.OnTertiary,
    background = SeaMobileColors.Background,
    onBackground = SeaMobileColors.OnBackground,
    surface = SeaMobileColors.Surface,
    onSurface = SeaMobileColors.OnSurface,
    surfaceVariant = SeaMobileColors.SurfaceVariant,
    onSurfaceVariant = SeaMobileColors.OnSurfaceVariant,
    surfaceContainerLowest = SeaMobileColors.SurfaceContainerLowest,
    surfaceContainerLow = SeaMobileColors.SurfaceContainerLow,
    surfaceContainer = SeaMobileColors.SurfaceContainer,
    surfaceContainerHigh = SeaMobileColors.SurfaceContainerHigh,
    surfaceContainerHighest = SeaMobileColors.SurfaceContainerHighest,
    outline = SeaMobileColors.Outline,
    outlineVariant = SeaMobileColors.OutlineVariant,
    error = SeaMobileColors.Error,
    onError = SeaMobileColors.OnError,
    errorContainer = SeaMobileColors.ErrorContainer,
    onErrorContainer = SeaMobileColors.OnErrorContainer,
)

private val SeaMobileTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.3).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.2).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 14.sp,
    ),
)

private val SeaMobileShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun SeaMobileTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = SeaMobileTypography,
        shapes = SeaMobileShapes,
        content = content,
    )
}
