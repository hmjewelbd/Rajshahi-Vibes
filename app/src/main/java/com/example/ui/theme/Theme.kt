package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = PrimaryEmerald,
    onPrimary = SurfaceWhite,
    primaryContainer = PrimaryEmeraldContainer,
    onPrimaryContainer = OnPrimaryEmeraldContainer,
    secondary = AccentGold,
    onSecondary = OnAccentGoldContainer,
    secondaryContainer = AccentGoldContainer,
    onSecondaryContainer = OnAccentGoldContainer,
    tertiary = TerracottaWarm,
    onTertiary = SurfaceWhite,
    tertiaryContainer = TerracottaContainer,
    onTertiaryContainer = OnTerracottaContainer,
    background = BackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceWhite,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = ErrorCrimson,
    onError = SurfaceWhite,
    errorContainer = ErrorContainerLight,
    surfaceContainerLowest = SurfaceWhite,
    surfaceContainerLow = ColorCompat.SurfaceLowLight,
    surfaceContainer = ColorCompat.SurfaceMidLight,
    surfaceContainerHigh = SurfaceVariantLight,
)

private val DarkColors = darkColorScheme(
    primary = PrimaryEmeraldDarkTheme,
    onPrimary = OnPrimaryEmeraldDarkTheme,
    primaryContainer = PrimaryEmeraldContainerDark,
    onPrimaryContainer = OnPrimaryEmeraldContainerDark,
    secondary = AccentGoldDarkTheme,
    onSecondary = OnAccentGoldDarkTheme,
    secondaryContainer = AccentGoldContainerDark,
    onSecondaryContainer = OnAccentGoldContainerDark,
    tertiary = TerracottaWarm,
    onTertiary = SurfaceWhite,
    tertiaryContainer = ColorCompat.TerracottaContainerDark,
    onTertiaryContainer = ColorCompat.OnTerracottaContainerDark,
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = ColorCompat.ErrorDark,
    onError = ColorCompat.OnErrorDark,
    errorContainer = ErrorContainerDark,
    surfaceContainerLowest = BackgroundDark,
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceVariantDark,
    surfaceContainerHigh = ColorCompat.SurfaceHighDark,
)

private object ColorCompat {
    val SurfaceLowLight = androidx.compose.ui.graphics.Color(0xFFF9FAF7)
    val SurfaceMidLight = androidx.compose.ui.graphics.Color(0xFFF0F3EE)
    val SurfaceHighDark = androidx.compose.ui.graphics.Color(0xFF263830)
    val TerracottaContainerDark = androidx.compose.ui.graphics.Color(0xFF5A2715)
    val OnTerracottaContainerDark = androidx.compose.ui.graphics.Color(0xFFFFDBD0)
    val ErrorDark = androidx.compose.ui.graphics.Color(0xFFFFB4AB)
    val OnErrorDark = androidx.compose.ui.graphics.Color(0xFF690005)
}

val RajshahiShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun RajshahiVibesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    useBengaliFont: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = buildRajshahiTypography(useBengaliFont = useBengaliFont),
        shapes = RajshahiShapes,
        content = content
    )
}
