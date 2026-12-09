package com.example.autoclicker.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// ─────────────────────────────────────────────────────────────
//  Palette — "Graphite & Volt"
//  Deep graphite surfaces, a single electric-lime signal color
//  and warm amber / mint for state. No purple, no pure black.
// ─────────────────────────────────────────────────────────────

// Signal
val Volt = Color(0xFFC9F55C)
val VoltDeep = Color(0xFF33510B)
val VoltSoft = Color(0xFF28350B)
val VoltInk = Color(0xFFDDFFA8)

// Neutrals — dark
val Graphite950 = Color(0xFF07090B)
val Graphite900 = Color(0xFF0E1114)
val Graphite850 = Color(0xFF12161A)
val Graphite800 = Color(0xFF171B20)
val Graphite700 = Color(0xFF232A31)
val Graphite600 = Color(0xFF2B3138)
val Mist100 = Color(0xFFF1F4EE)
val Mist400 = Color(0xFF98A29B)
val Mist600 = Color(0xFF6C766E)

// Neutrals — light
val Paper50 = Color(0xFFF4F5EF)
val Paper100 = Color(0xFFFFFFFF)
val Paper200 = Color(0xFFE9ECE2)
val Paper300 = Color(0xFFDDE1D5)
val Ink900 = Color(0xFF12150F)
val Ink600 = Color(0xFF55605A)
val Ink400 = Color(0xFF7A847C)

// State
val Mint = Color(0xFF6EE7A8)
val MintDeep = Color(0xFF1F7A4D)
val Amber = Color(0xFFFFC46B)
val AmberDeep = Color(0xFF8A5200)
val Coral = Color(0xFFFF8A8A)
val CoralDeep = Color(0xFFB3261E)

/** Extra semantic colors that live alongside the Material scheme. */
object ColorTokens {
    val Ink = Color(0xFF0B0F07)
    val Paper = Color(0xFFFFFFFF)
    val Graphite975 = Color(0xFF090C0E)
    val PaperSunken = Color(0xFFEBEEE4)
    val PaperBorder = Color(0xFFE1E5DA)
    val VoltPale = Color(0xFFDDF5A0)
    val VoltInkDeep = Color(0xFF1B2B00)
    val MintSoft = Color(0xFF0F2A22)
    val MintPale = Color(0xFFD6F5E7)
    val AmberSoft = Color(0xFF2E2210)
    val AmberPale = Color(0xFFF8E7C4)
    val CoralSoft = Color(0xFF2E1414)
    val CoralPale = Color(0xFFF8DCDA)
}

@Immutable
data class ExtraColors(
    val success: Color,
    val successSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val sunken: Color,
    val faint: Color,
    val halo: Color,
)
