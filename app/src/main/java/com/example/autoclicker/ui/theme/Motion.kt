package com.example.autoclicker.ui.theme

import android.os.Build
import android.animation.ValueAnimator
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/**
 * Shared motion tokens.
 *
 * Rule of thumb used across the app:
 *  - press / toggle feedback : 90–160ms
 *  - content & layout changes: 220–260ms
 *  - screen changes          : 260–320ms
 *  - ambient (running only)  : 1.4–10s loops
 */
@Immutable
data class MotionTokens(
    val enabled: Boolean,
    val fast: Int = 140,
    val base: Int = 240,
    val slow: Int = 420,
) {
    val fastOrZero: Int get() = if (enabled) fast else 0
    val baseOrZero: Int get() = if (enabled) base else 0
    val slowOrZero: Int get() = if (enabled) slow else 0
}

val LocalMotion = staticCompositionLocalOf { MotionTokens(enabled = true) }

/** Strong ease-out for entrances, strong ease-in-out for movement. */
val EaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)
val EaseInOut = CubicBezierEasing(0.77f, 0f, 0.175f, 1f)

val PressSpring = spring<Float>(
    dampingRatio = 0.62f,
    stiffness = Spring.StiffnessHigh,
)
val SoftSpring = spring<Float>(
    dampingRatio = 0.82f,
    stiffness = Spring.StiffnessMediumLow,
)

/** True when the platform is allowed to animate and the user hasn't reduced motion. */
fun systemMotionEnabled(): Boolean = try {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        ValueAnimator.areAnimatorsEnabled()
    } else true
} catch (_: Throwable) {
    true
}

@Composable
fun rememberMotion(): MotionTokens {
    val context = LocalContext.current
    return remember(context) { MotionTokens(enabled = systemMotionEnabled()) }
}
