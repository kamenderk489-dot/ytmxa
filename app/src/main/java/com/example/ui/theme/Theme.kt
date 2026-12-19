package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MaxDarkColorScheme = darkColorScheme(
    primary = MaxPrimaryRed,
    onPrimary = Color.White,
    primaryContainer = MaxCrimson,
    onPrimaryContainer = Color.White,
    secondary = MaxGold,
    onSecondary = Color(0xFF211600),
    secondaryContainer = Color(0xFF3E3006),
    onSecondaryContainer = MaxGoldSoft,
    tertiary = MaxPitchGreen,
    onTertiary = Color(0xFF00210A),
    background = MaxDarkBg,
    onBackground = MaxTextPrimaryDark,
    surface = MaxDarkSurface,
    onSurface = MaxTextPrimaryDark,
    surfaceVariant = MaxDarkElevated,
    onSurfaceVariant = MaxTextSecondaryDark,
    outline = MaxDarkBorder,
    outlineVariant = Color(0xFF232936),
    error = Color(0xFFFF5252),
    onError = Color.White,
)

private val MaxLightColorScheme = lightColorScheme(
    primary = MaxPrimaryRed,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5E5),
    onPrimaryContainer = MaxCrimson,
    secondary = MaxGold,
    onSecondary = Color(0xFF211600),
    secondaryContainer = Color(0xFFFFF3CC),
    onSecondaryContainer = Color(0xFF4C3300),
    tertiary = MaxPitchGreen,
    onTertiary = Color.White,
    background = MaxLightBg,
    onBackground = MaxTextPrimaryLight,
    surface = MaxCardWhite,
    onSurface = MaxTextPrimaryLight,
    surfaceVariant = Color(0xFFECEEF4),
    onSurfaceVariant = MaxTextSecondaryLight,
    outline = MaxCardBorderLight,
    outlineVariant = Color(0xFFD8DCE6),
    error = Color(0xFFC62828),
    onError = Color.White,
)

val MaxShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun MaxSportsTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) MaxDarkColorScheme else MaxLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MaxTypography,
        shapes = MaxShapes,
        content = content,
    )
}
