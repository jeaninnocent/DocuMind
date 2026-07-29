package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DocuMindColorScheme = lightColorScheme(
    primary = DocuPrimary,
    onPrimary = DocuOnPrimary,
    primaryContainer = DocuPrimaryContainer,
    onPrimaryContainer = DocuOnPrimaryContainer,
    secondary = DocuSecondary,
    onSecondary = DocuOnSecondary,
    tertiary = DocuSuccess,
    background = DocuBackground,
    onBackground = DocuOnBackground,
    surface = DocuSurface,
    onSurface = DocuOnSurface,
    surfaceVariant = DocuSurfaceVariant,
    onSurfaceVariant = DocuOnSurfaceVariant,
    outline = DocuOutline,
    error = DocuError
)

val DocuMindShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DocuMindTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DocuMindColorScheme,
        typography = Typography,
        shapes = DocuMindShapes,
        content = content
    )
}

// Backward compatibility alias for template
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    DocuMindTheme(content = content)
}

