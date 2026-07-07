package com.example.dailylife.ui.theme

import androidx.compose.ui.graphics.Color

// ── Light palette ─────────────────────────────────────────
val Black = Color(0xFF1A1A1A)
val DarkGray = Color(0xFF4A4A4A)
val MediumGray = Color(0xFF757575)
val LightGray = Color(0xFFBDBDBD)
val OutlineGray = Color(0xFFE0E0E0)
val SurfaceGray = Color(0xFFF5F5F5)
val Background = Color(0xFFFAFAFA)
val White = Color(0xFFFFFFFF)

// ── Dark palette ──────────────────────────────────────────
val DarkBackground = Color(0xFF121212)
val DarkSurface = Color(0xFF1E1E1E)
val DarkSurfaceVariant = Color(0xFF2C2C2C)
val DarkOutline = Color(0xFF4A4A4A)
val DarkOnSurface = Color(0xFFE0E0E0)
val DarkOnSurfaceVariant = Color(0xFF9E9E9E)

// Priority accent tints — visually distinct for at-a-glance task triage
val PriorityHigh = Color(0xFFD32F2F)    // red — urgent, same as overdue warnings
val PriorityMedium = Color(0xFFF57C00)  // orange — moderate
val PriorityLow = Color(0xFF90A4AE)     // blue-gray — low

// Mood colors (subtle warm/cool grays for journal moods)
val MoodColors = listOf(
    Color(0xFF9E9E9E), // neutral
    Color(0xFF8BC34A), // happy - muted green
    Color(0xFF4FC3F7), // calm - muted blue
    Color(0xFFFFB74D), // energetic - muted orange
    Color(0xFFEF5350), // sad - muted red
)
