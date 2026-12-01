package dev.daigno.scorched.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Semantic tokens Material3's ColorScheme has no roles for: outcome colors
 * (success/fail/pending) are deliberately separate from the brand/primary
 * color, which is UI chrome only - see Spec "Representing state: piece vs.
 * series" and the mockup legend ("Primary action... not an outcome").
 */
data class PotteryColors(
    val surfaceRaised: Color,
    val inkMuted: Color,
    val inkFaint: Color,
    val border: Color,
    val brandInk: Color,
    val success: Color,
    val successBg: Color,
    val fail: Color,
    val failBg: Color,
    val pending: Color,
    val pendingBg: Color
)

val LocalPotteryColors = staticCompositionLocalOf {
    PotteryColors(
        surfaceRaised = LightPotteryPalette.surfaceRaised,
        inkMuted = LightPotteryPalette.inkMuted,
        inkFaint = LightPotteryPalette.inkFaint,
        border = LightPotteryPalette.border,
        brandInk = LightPotteryPalette.brandInk,
        success = LightPotteryPalette.success,
        successBg = LightPotteryPalette.successBg,
        fail = LightPotteryPalette.fail,
        failBg = LightPotteryPalette.failBg,
        pending = LightPotteryPalette.pending,
        pendingBg = LightPotteryPalette.pendingBg
    )
}

fun potteryColorsFor(darkTheme: Boolean): PotteryColors = if (darkTheme) {
    PotteryColors(
        surfaceRaised = DarkPotteryPalette.surfaceRaised,
        inkMuted = DarkPotteryPalette.inkMuted,
        inkFaint = DarkPotteryPalette.inkFaint,
        border = DarkPotteryPalette.border,
        brandInk = DarkPotteryPalette.brandInk,
        success = DarkPotteryPalette.success,
        successBg = DarkPotteryPalette.successBg,
        fail = DarkPotteryPalette.fail,
        failBg = DarkPotteryPalette.failBg,
        pending = DarkPotteryPalette.pending,
        pendingBg = DarkPotteryPalette.pendingBg
    )
} else {
    PotteryColors(
        surfaceRaised = LightPotteryPalette.surfaceRaised,
        inkMuted = LightPotteryPalette.inkMuted,
        inkFaint = LightPotteryPalette.inkFaint,
        border = LightPotteryPalette.border,
        brandInk = LightPotteryPalette.brandInk,
        success = LightPotteryPalette.success,
        successBg = LightPotteryPalette.successBg,
        fail = LightPotteryPalette.fail,
        failBg = LightPotteryPalette.failBg,
        pending = LightPotteryPalette.pending,
        pendingBg = LightPotteryPalette.pendingBg
    )
}
