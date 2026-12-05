package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class CoinwiseThemeMode(val displayName: String, val subtitle: String) {
    COINWISE_BLUE("Coinwise Blue", "Official Cobalt & Cool Alabaster"),
    WHITE("White Mode", "Clean, crisp & minimal"),
    DARK("Dark Mode", "Deep slate comfort at night"),
    GREEN("Green Mode", "Fresh mint & forest tones")
}

// Theme 4: Coinwise Blue (DEFAULT)
val BluePrimary = Color(0xFF2563EB)
val BluePrimaryDark = Color(0xFF1D4ED8)
val BlueSecondary = Color(0xFFDBEAFE)
val BlueBackground = Color(0xFFF8FAFC)
val BlueSurface = Color(0xFFFFFFFF)
val BlueTextPrimary = Color(0xFF0F172A)
val BlueTextSecondary = Color(0xFF64748B)

// Theme 1: White Mode
val WhiteBackground = Color(0xFFF8FAFC)
val WhiteSurface = Color(0xFFFFFFFF)
val WhitePrimary = Color(0xFF2563EB)
val WhiteSecondary = Color(0xFFE2E8F0)
val WhiteTextPrimary = Color(0xFF0F172A)
val WhiteTextSecondary = Color(0xFF64748B)

// Theme 2: Dark Mode
val DarkBackground = Color(0xFF0B1220)
val DarkSurface = Color(0xFF111827)
val DarkPrimary = Color(0xFF3B82F6)
val DarkSecondary = Color(0xFF1E293B)
val DarkTextPrimary = Color(0xFFF8FAFC)
val DarkTextSecondary = Color(0xFF94A3B8)

// Theme 3: Green Mode
val GreenBackground = Color(0xFFF0FDF4)
val GreenSurface = Color(0xFFFFFFFF)
val GreenPrimary = Color(0xFF15803D)
val GreenSecondary = Color(0xFFDCFCE7)
val GreenTextPrimary = Color(0xFF14532D)
val GreenTextSecondary = Color(0xFF64748B)

// Shared Financial Semantic Tokens
val IncomeEmerald = Color(0xFF10B981)
val ExpenseCoral = Color(0xFFEF4444)
val WarningAmber = Color(0xFFF59E0B)
val NeonCyanHighlight = Color(0xFF38BDF8)
val NeonBlueGlow = Color(0xFF60A5FA)

// Chart Category Palette (accessible & distinct)
val ChartPalette = listOf(
    Color(0xFF2563EB),
    Color(0xFF10B981),
    Color(0xFFF59E0B),
    Color(0xFFEF4444),
    Color(0xFF8B5CF6),
    Color(0xFF06B6D4),
    Color(0xFFEC4899),
    Color(0xFF14B8A6),
    Color(0xFFF97316)
)
