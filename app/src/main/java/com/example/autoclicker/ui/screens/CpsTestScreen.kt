package com.example.autoclicker.ui.screens

import android.content.Context
import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.autoclicker.Lang
import com.example.autoclicker.ui.components.AppCard
import com.example.autoclicker.ui.components.AppChip
import com.example.autoclicker.ui.components.ScreenHeading
import com.example.autoclicker.ui.components.SectionLabel
import com.example.autoclicker.ui.icons.AppIcons
import com.example.autoclicker.ui.theme.EaseOut
import com.example.autoclicker.ui.theme.LocalExtraColors
import com.example.autoclicker.ui.theme.LocalMotion
import java.util.Locale
import kotlinx.coroutines.delay

private enum class CpsPhase { IDLE, RUNNING, DONE }

private val CpsDurations = listOf(5, 10, 20)

private fun fmt1(value: Float): String = String.format(Locale.US, "%.1f", value)

private fun fmtSec(ms: Long): String = fmt1((ms / 1000f).coerceAtLeast(0f))

@Composable
fun CpsTestScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val prefs = remember {
        context.getSharedPreferences("autoclicker", Context.MODE_PRIVATE)
    }

    var durationSec by rememberSaveable { mutableIntStateOf(5) }
    var phase by remember { mutableStateOf(CpsPhase.IDLE) }
    var taps by remember { mutableIntStateOf(0) }
    var startAt by remember { mutableLongStateOf(0L) }
    var clock by remember { mutableLongStateOf(0L) }
    var lastCps by remember { mutableFloatStateOf(prefs.getFloat("cps_last", 0f)) }
    var bestCps by remember { mutableFloatStateOf(prefs.getFloat("cps_best", 0f)) }
    var lastTaps by remember { mutableIntStateOf(prefs.getInt("cps_last_taps", 0)) }
    var newBest by remember { mutableStateOf(false) }

    val durationMs = durationSec * 1000L
    val elapsedMs = when (phase) {
        CpsPhase.RUNNING -> (clock - startAt).coerceIn(0L, durationMs)
        CpsPhase.DONE -> durationMs
        CpsPhase.IDLE -> 0L
    }
    val remainingMs = durationMs - elapsedMs
    val progress = if (durationMs <= 0L) 0f else elapsedMs.toFloat() / durationMs
    val liveCps = when {
        phase == CpsPhase.RUNNING && elapsedMs >= 200L -> taps * 1000f / elapsedMs
        phase == CpsPhase.RUNNING -> 0f
        phase == CpsPhase.DONE -> lastCps
        else -> 0f
    }

    fun finish() {
        val cps = if (durationMs <= 0L) 0f else taps * 1000f / durationMs
        lastCps = cps
        lastTaps = taps
        newBest = cps > bestCps + 0.05f
        if (newBest) bestCps = cps
        prefs.edit()
            .putFloat("cps_last", lastCps)
            .putFloat("cps_best", bestCps)
            .putInt("cps_last_taps", lastTaps)
            .apply()
        phase = CpsPhase.DONE
    }

    fun registerTap() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        when (phase) {
            CpsPhase.IDLE, CpsPhase.DONE -> {
                taps = 1
                startAt = SystemClock.elapsedRealtime()
                clock = startAt
                newBest = false
                phase = CpsPhase.RUNNING
            }
            CpsPhase.RUNNING -> taps += 1
        }
    }

    LaunchedEffect(phase) {
        if (phase != CpsPhase.RUNNING) return@LaunchedEffect
        while (true) {
            val now = SystemClock.elapsedRealtime()
            clock = now
            if (now - startAt >= durationMs) {
                clock = startAt + durationMs
                finish()
                break
            }
            delay(33)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenHeading(
            title = Lang.get("cps_title"),
            subtitle = Lang.get("cps_subtitle"),
        )

        AppCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    SectionLabel(Lang.get("cps_duration"))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = Lang.get("cps_duration_hint"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val running = phase == CpsPhase.RUNNING
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CpsDurations.forEach { seconds ->
                        AppChip(
                            label = Lang.secondsShort(seconds),
                            selected = durationSec == seconds,
                            onClick = { if (!running) durationSec = seconds },
                        )
                    }
                }
            }
        }

        CpsPad(
            phase = phase,
            taps = taps,
            cps = liveCps,
            remainingMs = remainingMs,
            progress = progress,
            durationSec = durationSec,
            lastTaps = lastTaps,
            newBest = newBest,
            onTap = { registerTap() },
        )

        CpsStats(
            bestCps = bestCps,
            lastCps = lastCps,
            lastTaps = lastTaps,
        )

        Text(
            text = Lang.get("cps_note"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        )
    }
}

/* ─────────────────────────────────────────────────────────── */
/*  Tap pad                                                     */
/* ─────────────────────────────────────────────────────────── */

@Composable
private fun CpsPad(
    phase: CpsPhase,
    taps: Int,
    cps: Float,
    remainingMs: Long,
    progress: Float,
    durationSec: Int,
    lastTaps: Int,
    newBest: Boolean,
    onTap: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current
    val motion = LocalMotion.current
    val currentTap by rememberUpdatedState(onTap)
    var pressed by remember { mutableStateOf(false) }
    val padScale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = tween(if (motion.enabled) 120 else 0, easing = EaseOut),
        label = "cpsPadScale",
    )

    val tierColor = when {
        phase != CpsPhase.DONE -> scheme.primary
        cps >= 10f -> scheme.primary
        cps >= 7f -> extras.success
        cps >= 4f -> extras.warning
        else -> scheme.onSurfaceVariant
    }
    val tierLabel = when {
        cps >= 10f -> Lang.get("cps_tier_lightning")
        cps >= 7f -> Lang.get("cps_tier_fast")
        cps >= 4f -> Lang.get("cps_tier_average")
        else -> Lang.get("cps_tier_slow")
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(328.dp)
            .graphicsLayer {
                scaleX = padScale
                scaleY = padScale
            }
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        scheme.primary.copy(alpha = if (phase == CpsPhase.RUNNING) 0.10f else 0.05f),
                        scheme.surface,
                    ),
                    radius = 900f,
                )
            )
            .border(1.dp, scheme.outlineVariant, RoundedCornerShape(28.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        currentTap()
                        tryAwaitRelease()
                        pressed = false
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize().padding(18.dp)) {
            val stroke = 7.dp.toPx()
            val radius = (size.minDimension / 2f) - stroke
            val center = Offset(size.width / 2f, size.height / 2f)

            drawCircle(
                color = scheme.outlineVariant.copy(alpha = 0.55f),
                radius = radius + stroke / 2f,
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )
            if (progress > 0f) {
                drawArc(
                    color = scheme.primary,
                    startAngle = -90f,
                    sweepAngle = 360f * progress.coerceIn(0f, 1f),
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2f, radius * 2f),
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 46.dp),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = phase,
                transitionSpec = {
                    fadeIn(tween(if (motion.enabled) 220 else 0, easing = EaseOut)) togetherWith
                        fadeOut(tween(if (motion.enabled) 140 else 0))
                },
                label = "cpsPhase",
            ) { state ->
                when (state) {
                    CpsPhase.IDLE -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .clip(CircleShape)
                                .background(scheme.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = AppIcons.play,
                                contentDescription = null,
                                tint = scheme.onPrimary,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                        Spacer(Modifier.height(18.dp))
                        Text(
                            text = Lang.get("cps_start"),
                            style = MaterialTheme.typography.titleLarge,
                            color = scheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = Lang.get("cps_tap_hint"),
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }

                    CpsPhase.RUNNING -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = fmt1(cps),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Medium,
                            ),
                            color = scheme.onSurface,
                        )
                        Text(
                            text = Lang.get("cps_unit"),
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = Lang.clicks(taps),
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                            color = scheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = Lang.get("cps_remaining") + " ",
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${fmtSec(remainingMs)} ${Lang.get("seconds")}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                                color = extras.warning,
                            )
                        }
                    }

                    CpsPhase.DONE -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = fmt1(cps),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Medium,
                            ),
                            color = scheme.onSurface,
                        )
                        Text(
                            text = Lang.get("cps_unit"),
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(100),
                                color = tierColor.copy(alpha = 0.14f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, tierColor.copy(alpha = 0.4f)),
                            ) {
                                Text(
                                    text = tierLabel.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                                    color = tierColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                            if (newBest) {
                                Surface(
                                    shape = RoundedCornerShape(100),
                                    color = scheme.primary,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    ) {
                                        Icon(
                                            painter = AppIcons.bolt,
                                            contentDescription = null,
                                            tint = scheme.onPrimary,
                                            modifier = Modifier.size(12.dp),
                                        )
                                        Text(
                                            text = Lang.get("cps_new_best").uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
                                            color = scheme.onPrimary,
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "${Lang.clicks(lastTaps)} · $durationSec ${Lang.get("seconds")}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = scheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = Lang.get("cps_retry_hint"),
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/* ─────────────────────────────────────────────────────────── */
/*  Stats                                                       */
/* ─────────────────────────────────────────────────────────── */

@Composable
private fun CpsStats(
    bestCps: Float,
    lastCps: Float,
    lastTaps: Int,
) {
    val scheme = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current

    AppCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatCell(
                label = Lang.get("cps_best"),
                value = if (bestCps > 0f) fmt1(bestCps) else "—",
                color = scheme.primary,
                modifier = Modifier.weight(1f),
            )
            StatDivider()
            StatCell(
                label = Lang.get("cps_last"),
                value = if (lastCps > 0f) fmt1(lastCps) else "—",
                color = scheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            StatDivider()
            StatCell(
                label = Lang.get("cps_taps"),
                value = if (lastTaps > 0) lastTaps.toString() else "—",
                color = extras.success,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun StatCell(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
            ),
            color = color,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun StatDivider() {
    Box(
        Modifier
            .width(1.dp)
            .height(30.dp)
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}
