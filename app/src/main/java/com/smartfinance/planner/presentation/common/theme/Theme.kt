package com.smartfinance.planner.presentation.common.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF2563EB),
    primaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF16A34A),
    secondaryContainer = Color(0xFFDCFCE7),
    tertiary = Color(0xFFEA580C),
    tertiaryContainer = Color(0xFFFFEDD5),
    surface = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFFF1F5F9),
    error = Color(0xFFDC2626),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onSurface = Color(0xFF0F172A),
    outline = Color(0xFF94A3B8)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF7DD3FC),
    primaryContainer = Color(0xFF1E40AF),
    secondary = Color(0xFF4ADE80),
    secondaryContainer = Color(0xFF14532D),
    tertiary = Color(0xFFFB923C),
    tertiaryContainer = Color(0xFF9A3412),
    surface = Color(0xFF1E293B),
    surfaceContainerHighest = Color(0xFF334155),
    error = Color(0xFFF87171),
    onPrimary = Color(0xFF0F172A),
    onSecondary = Color(0xFF0F172A),
    onTertiary = Color(0xFF0F172A),
    onSurface = Color(0xFFF8FAFC),
    outline = Color(0xFF64748B)
)

@Composable
fun SmartFinanceTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}