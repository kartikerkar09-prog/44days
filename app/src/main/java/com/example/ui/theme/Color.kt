package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Brand Core
val EmeraldBright = Color(0xFF10B981)
val EmeraldDeep = Color(0xFF059669)
val EmeraldContainerDark = Color(0xFF064E3B)
val EmeraldContainerLight = Color(0xFFD1FAE5)

val CyanBright = Color(0xFF06B6D4)
val CyanDeep = Color(0xFF0891B2)
val CyanContainerDark = Color(0xFF164E63)
val CyanContainerLight = Color(0xFFCFFAFE)

val AmberBright = Color(0xFFF59E0B)
val AmberDeep = Color(0xFFD97706)
val AmberContainerDark = Color(0xFF451A03)
val AmberContainerLight = Color(0xFFFEF3C7)

val RoseBright = Color(0xFFF43F5E)
val RoseDeep = Color(0xFFE11D48)
val RoseContainerDark = Color(0xFF4C0519)
val RoseContainerLight = Color(0xFFFFE4E6)

val IndigoAccent = Color(0xFF818CF8)
val VioletAccent = Color(0xFFA78BFA)

// Dark Obsidian Slate Hierarchy
val DarkBackground = Color(0xFF0B1120)
val DarkSurface = Color(0xFF111A2E)
val DarkSurfaceLow = Color(0xFF0E1627)
val DarkSurfaceHigh = Color(0xFF18243E)
val DarkSurfaceHighest = Color(0xFF21304F)
val DarkOutline = Color(0xFF243452)
val DarkOutlineVariant = Color(0xFF1A2742)
val DarkOnSurface = Color(0xFFF1F5F9)
val DarkOnSurfaceMuted = Color(0xFF94A3B8)

// Light Crisp Paper Hierarchy
val LightBackground = Color(0xFFF3F6FA)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceLow = Color(0xFFF8FAFC)
val LightSurfaceHigh = Color(0xFFE8EEF6)
val LightSurfaceHighest = Color(0xFFDDE6F2)
val LightOutline = Color(0xFFCBD5E1)
val LightOutlineVariant = Color(0xFFE2E8F0)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceMuted = Color(0xFF475569)

// Subject signature palette helper
fun subjectColor(subject: String): Color {
    val key = subject.lowercase()
    return when {
        "math" in key -> CyanBright
        "account" in key -> EmeraldBright
        "econ" in key -> IndigoAccent
        "co-op" in key || "coop" in key -> AmberBright
        "hindi" in key -> Color(0xFFFB7185)
        "english" in key -> VioletAccent
        "recall" in key || "checkpoint" in key || "revision" in key -> AmberBright
        else -> CyanBright
    }
}
