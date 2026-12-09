package com.example.autoclicker.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.autoclicker.AutoClickerViewModel
import com.example.autoclicker.Lang
import com.example.autoclicker.TimeUnit
import com.example.autoclicker.ui.icons.AppIcons
import com.example.autoclicker.ui.components.AnimatedCount
import com.example.autoclicker.ui.components.AppCard
import com.example.autoclicker.ui.components.AppChip
import com.example.autoclicker.ui.components.Hairline
import com.example.autoclicker.ui.components.IconBubble
import com.example.autoclicker.ui.components.MetaRow
import com.example.autoclicker.ui.components.NumericValue
import com.example.autoclicker.ui.components.SectionLabel
import com.example.autoclicker.ui.components.StatusPill
import com.example.autoclicker.ui.components.pressScale
import com.example.autoclicker.ui.theme.EaseOut
import com.example.autoclicker.ui.theme.LocalExtraColors
import com.example.autoclicker.ui.theme.LocalMotion
import com.example.autoclicker.ui.theme.NumericSmall
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ControlScreen(
    vm: AutoClickerViewModel,
    running: Boolean,
    clicks: Int,
    onToggle: () -> Unit,
    onOpenConfig: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val extras = LocalExtraColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        HeroCard(
            vm = vm,
            running = running,
            clicks = clicks,
            onToggle = onToggle,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PermissionTile(
                icon = AppIcons.shield,
                title = Lang.get("permission_accessibility"),
                active = vm.isServiceEnabled,
                modifier = Modifier.weight(1f),
                onClick = { vm.openAccessibilitySettings() },
            )
            PermissionTile(
                icon = AppIcons.overlay,
                title = Lang.get("permission_overlay"),
                active = vm.hasOverlayPermission,
                modifier = Modifier.weight(1f),
                onClick = { vm.openOverlaySettings() },
            )
        }

        AppCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBubble(icon = AppIcons.overlay, size = 40.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = Lang.get("overlay_panel"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (vm.isOverlayActive) Lang.get("overlay_active_short") else Lang.get("overlay_hint"),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (vm.isOverlayActive) extras.success else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
                Switch(
                    checked = vm.isOverlayActive,
                    onCheckedChange = { vm.toggleOverlay(context) },
                    enabled = vm.hasOverlayPermission && vm.isServiceEnabled,
                )
            }
        }

        AppCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBubble(
                    icon = AppIcons.bolt,
                    size = 40.dp,
                    tint = MaterialTheme.colorScheme.tertiary,
                    background = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f),
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = Lang.get("quick_interval"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = Lang.get("quick_interval_hint"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            val presets = listOf(
                100L to "0.1s",
                500L to "0.5s",
                1000L to "1s",
                2000L to "2s",
                5000L to "5s",
            )
            val total = totalMs(vm.intervalValue, vm.intervalUnit)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                presets.forEach { (ms, label) ->
                    AppChip(
                        label = label,
                        selected = total == ms,
                        onClick = {
                            AutoClickerViewModel.setIntervalUnit(TimeUnit.MILLISECONDS)
                            AutoClickerViewModel.setIntervalValue(ms)
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Hairline()
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenConfig)
                    .padding(vertical = 10.dp, horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = Lang.get("open_all_settings"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    painter = AppIcons.chevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = extras.sunken,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = AppIcons.info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = Lang.get("panel_hint"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/* ─────────────────────────────────────────────────────────── */
/*  Hero                                                        */
/* ─────────────────────────────────────────────────────────── */

@Composable
private fun HeroCard(
    vm: AutoClickerViewModel,
    running: Boolean,
    clicks: Int,
    onToggle: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current
    val ready = vm.isServiceEnabled

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = scheme.surface,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(scheme.primary.copy(alpha = 0.13f), Color.Transparent),
                        center = Offset(size.width * 0.84f, size.height * 0.04f),
                        radius = size.width * 0.75f,
                    ),
                    radius = size.width * 0.75f,
                    center = Offset(size.width * 0.84f, size.height * 0.04f),
                )
            },
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SectionLabel(Lang.get("status"))
                Spacer(Modifier.weight(1f))
                StatusPill(
                    active = ready,
                    text = if (ready) Lang.get("enabled") else Lang.get("disabled"),
                )
            }

            Spacer(Modifier.height(12.dp))

            StartStopOrb(
                running = running,
                ready = ready,
                onClick = {
                    onToggle()
                },
            )

            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                running -> scheme.primary
                                ready -> extras.success
                                else -> scheme.error
                            }
                        )
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when {
                        running -> Lang.get("clicking_active")
                        ready -> Lang.get("clicking_idle")
                        else -> Lang.get("service_required")
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface,
                )
            }

            Spacer(Modifier.height(12.dp))
            Hairline()
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    SectionLabel(Lang.get("clicks"))
                    Spacer(Modifier.height(4.dp))
                    AnimatedCount(
                        value = clicks,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 34.sp,
                            letterSpacing = (-1.2).sp,
                        ),
                        color = if (running) scheme.primary else scheme.onSurface,
                    )
                }
                Column(Modifier.weight(1f)) {
                    SectionLabel(Lang.get("interval"))
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = intervalLabel(vm.intervalValue, vm.intervalUnit),
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace),
                        color = scheme.onSurface,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (vm.isMultiTarget) Lang.targetsShort(vm.targets.size) else Lang.get("mode_single"),
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }

        }
    }
}

@Composable
private fun StartStopOrb(
    running: Boolean,
    ready: Boolean,
    onClick: () -> Unit,
) {
    val motion = LocalMotion.current
    val scheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.955f else 1f,
        animationSpec = com.example.autoclicker.ui.theme.PressSpring,
        label = "orbPress",
    )

    val ringRotation: Float
    val haloPulse: Float
    if (running && motion.enabled) {
        val ring = rememberInfiniteTransition(label = "ring")
        ringRotation = ring.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
            label = "ringRotation",
        ).value
        val pulse = rememberInfiniteTransition(label = "halo")
        haloPulse = pulse.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1600, easing = EaseOut), RepeatMode.Reverse),
            label = "haloPulse",
        ).value
    } else {
        ringRotation = 0f
        haloPulse = 0f
    }

    Box(
        modifier = Modifier.size(204.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f - 6.dp.toPx()
            val center = Offset(size.width / 2f, size.height / 2f)

            if (running) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            scheme.primary.copy(alpha = 0.16f + 0.10f * haloPulse),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = radius * 1.12f,
                    ),
                    radius = radius * 1.12f,
                    center = center,
                )
            }

            drawCircle(
                color = scheme.outlineVariant,
                radius = radius,
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )

            rotate(ringRotation, pivot = center) {
                drawCircle(
                    color = if (running) scheme.primary.copy(alpha = 0.8f) else scheme.outline,
                    radius = radius,
                    center = center,
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(4.dp.toPx(), 10.dp.toPx())
                        ),
                    ),
                )
            }

            // tick marks around the dial
            val tickColor = scheme.onSurfaceVariant.copy(alpha = 0.35f)
            for (i in 0 until 24) {
                val angle = Math.toRadians((i * 15.0) - 90.0)
                val inner = radius - 10.dp.toPx()
                val outer = radius - 15.dp.toPx()
                drawLine(
                    color = tickColor,
                    start = Offset(
                        center.x + (inner * Math.cos(angle)).toFloat(),
                        center.y + (inner * Math.sin(angle)).toFloat(),
                    ),
                    end = Offset(
                        center.x + (outer * Math.cos(angle)).toFloat(),
                        center.y + (outer * Math.sin(angle)).toFloat(),
                    ),
                    strokeWidth = 1.dp.toPx(),
                )
            }
        }

        Surface(
            onClick = onClick,
            interactionSource = interaction,
            shape = CircleShape,
            color = when {
                running -> scheme.error
                ready -> scheme.primary
                else -> scheme.surfaceVariant
            },
            contentColor = when {
                running -> scheme.onError
                ready -> scheme.onPrimary
                else -> scheme.onSurfaceVariant
            },
            shadowElevation = if (running) 0.dp else 10.dp,
            modifier = Modifier
                .size(138.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                },
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize(),
            ) {
                Icon(
                    painter = when {
                        running -> AppIcons.stop
                        ready -> AppIcons.play
                        else -> AppIcons.settings
                    },
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = when {
                        running -> Lang.get("stop")
                        ready -> Lang.get("start")
                        else -> Lang.get("enable")
                    },
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp),
                )
            }
        }
    }
}

/* ─────────────────────────────────────────────────────────── */
/*  Pieces                                                      */
/* ─────────────────────────────────────────────────────────── */

@Composable
private fun PermissionTile(
    icon: Painter,
    title: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = LocalExtraColors.current
    val scheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(20.dp),
        color = scheme.surface,
        border = BorderStroke(
            1.dp,
            if (active) scheme.outlineVariant else extras.warning.copy(alpha = 0.45f),
        ),
        modifier = modifier.pressScale(interaction, 0.975f),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBubble(
                    icon = icon,
                    size = 34.dp,
                    tint = if (active) extras.success else extras.warning,
                    background = if (active) extras.successSoft else extras.warningSoft,
                )
                Spacer(Modifier.weight(1f))
                if (active) {
                    Box(
                        Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(extras.successSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = AppIcons.check,
                            contentDescription = null,
                            tint = extras.success,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                } else {
                    Icon(
                        painter = AppIcons.chevronRight,
                        contentDescription = null,
                        tint = extras.warning,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = scheme.onSurface,
                maxLines = 1,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (active) Lang.get("granted") else Lang.get("tap_to_grant"),
                style = MaterialTheme.typography.bodySmall,
                color = if (active) extras.success else extras.warning,
                maxLines = 1,
            )
        }
    }
}

/* ─────────────────────────────────────────────────────────── */
/*  Formatting                                                  */
/* ─────────────────────────────────────────────────────────── */

fun totalMs(value: Long, unit: TimeUnit): Long = when (unit) {
    TimeUnit.MILLISECONDS -> value
    TimeUnit.SECONDS -> value * 1000L
    TimeUnit.MINUTES -> value * 60_000L
}

fun intervalLabel(value: Long, unit: TimeUnit): String {
    val secShort = if (Lang.current == "tr") "sn" else "s"
    val minShort = if (Lang.current == "tr") "dk" else "m"
    return when (unit) {
        TimeUnit.MILLISECONDS -> {
            if (value >= 1000L) {
                val seconds = value / 1000f
                String.format(Locale.US, "%.1f", (seconds * 10).roundToInt() / 10f) + " $secShort"
            } else {
                "$value ms"
            }
        }
        TimeUnit.SECONDS -> if (value >= 60L) "${value / 60} $minShort" else "$value $secShort"
        TimeUnit.MINUTES -> "$value $minShort"
    }
}
