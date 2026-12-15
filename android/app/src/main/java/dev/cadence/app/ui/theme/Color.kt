package dev.cadence.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Cadence design tokens — light mode.
 * Source: cadence_design_system.md (Cadence Mobile) in the UI/UX proposal.
 * Cool alabaster surfaces (#F5F6FC → #E2E5EF), slate-periwinkle primary
 * (#465D91) and deep ink (#10131B) for high-contrast moments.
 */
val CadencePrimary = Color(0xFF465D91)
val CadenceOnPrimary = Color(0xFFFFFFFF)
val CadencePrimaryContainer = Color(0xFFD9E2FF)
val CadenceOnPrimaryContainer = Color(0xFF001944)
val CadenceSecondary = Color(0xFF586071)
val CadenceOnSecondary = Color(0xFFFFFFFF)
val CadenceSecondaryContainer = Color(0xFFDCE2F3)
val CadenceTertiary = Color(0xFF705A78)
val CadenceOnTertiary = Color(0xFFFFFFFF)
val CadenceTertiaryContainer = Color(0xFFFAD8FF)
val CadenceSurface = Color(0xFFF5F6FC)
val CadenceSurfaceLow = Color(0xFFEEF0F8)
val CadenceSurfaceContainer = Color(0xFFE8EAF3)
val CadenceSurfaceHigh = Color(0xFFE2E5EF)
val CadenceOnSurface = Color(0xFF191B22)
val CadenceOnSurfaceVariant = Color(0xFF444650)
val CadenceOutline = Color(0xFF747783)
val CadenceOutlineVariant = Color(0xFFC4C6D2)
val CadenceInkDeep = Color(0xFF10131B)
val CadenceOnInkDeep = Color(0xFFF5F6FC)
val CadenceSuccess = Color(0xFF2E6B4F)
val CadenceWarning = Color(0xFF8A5A19)

/**
 * Cadence design tokens — dark mode.
 * Deep slate-tinted neutrals (#121317 → #292A2E) with luminous periwinkle
 * (#AFC6FF) accents. Ink-deep inverts so the voice dock and privacy card
 * stay high-contrast in both modes.
 */
val CadenceDarkPrimary = Color(0xFFAFC6FF)
val CadenceDarkOnPrimary = Color(0xFF142F60)
val CadenceDarkPrimaryContainer = Color(0xFF465D91)
val CadenceDarkOnPrimaryContainer = Color(0xFFCAD7FF)
val CadenceDarkSecondary = Color(0xFFBEC6E0)
val CadenceDarkOnSecondary = Color(0xFF283044)
val CadenceDarkSecondaryContainer = Color(0xFF3A4157)
val CadenceDarkTertiary = Color(0xFFD8BFE0)
val CadenceDarkOnTertiary = Color(0xFF3B2A44)
val CadenceDarkTertiaryContainer = Color(0xFF533F5E)
val CadenceDarkSurface = Color(0xFF121317)
val CadenceDarkSurfaceLow = Color(0xFF1A1B1F)
val CadenceDarkSurfaceContainer = Color(0xFF1F1F23)
val CadenceDarkSurfaceHigh = Color(0xFF292A2E)
val CadenceDarkOnSurface = Color(0xFFE3E2E7)
val CadenceDarkOnSurfaceVariant = Color(0xFFC4C6D0)
val CadenceDarkOutline = Color(0xFF8E909A)
val CadenceDarkOutlineVariant = Color(0xFF44464F)
val CadenceDarkInkDeep = Color(0xFFF5F6FC)
val CadenceDarkOnInkDeep = Color(0xFF121317)
/** Lighter success tone derived for dark surfaces; light mode uses [CadenceSuccess]. */
val CadenceDarkSuccess = Color(0xFF8FD0AE)
val CadenceDarkWarning = Color(0xFFE8B86A)
