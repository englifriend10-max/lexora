package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LexoraColorScheme = lightColorScheme(
    primary = LexoraPrimaryPurple,
    onPrimary = LexoraWhite,
    primaryContainer = LexoraLavender,
    onPrimaryContainer = LexoraInk,
    secondary = LexoraSecondaryPurple,
    onSecondary = LexoraWhite,
    secondaryContainer = LexoraLavender,
    onSecondaryContainer = LexoraInk,
    tertiary = LexoraAccentLavender,
    onTertiary = LexoraInk,
    background = LexoraWhite,
    onBackground = LexoraInk,
    surface = LexoraWhite,
    onSurface = LexoraInk,
    surfaceVariant = LexoraSoftGrey,
    onSurfaceVariant = LexoraInkMuted,
    outline = LexoraBorder,
    outlineVariant = LexoraBorderLavender,
    error = StatusRedText,
    onError = LexoraWhite,
    errorContainer = StatusRedBg,
    onErrorContainer = StatusRedText
)

val LexoraShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LexoraTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LexoraColorScheme,
        typography = LexoraTypography,
        shapes = LexoraShapes,
        content = content
    )
}
