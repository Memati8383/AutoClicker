package com.example.autoclicker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.autoclicker.AutoClickerViewModel
import com.example.autoclicker.ClickTarget
import com.example.autoclicker.Lang
import com.example.autoclicker.StopCondition
import com.example.autoclicker.TimeUnit
import com.example.autoclicker.ui.icons.AppIcons
import com.example.autoclicker.ui.components.AppCard
import com.example.autoclicker.ui.components.AppChip
import com.example.autoclicker.ui.components.Hairline
import com.example.autoclicker.ui.components.IconBubble
import com.example.autoclicker.ui.components.ScreenHeading
import com.example.autoclicker.ui.components.SectionLabel
import com.example.autoclicker.ui.components.SegmentedControl
import com.example.autoclicker.ui.components.Stepper
import com.example.autoclicker.ui.theme.LocalExtraColors
import com.example.autoclicker.ui.theme.NumericSmall
import kotlin.math.roundToInt

@Composable
fun ConfigScreen(
    vm: AutoClickerViewModel,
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
        ScreenHeading(
            title = Lang.get("config_title"),
            subtitle = Lang.get("config_subtitle"),
        )

        /* ── Mode ─────────────────────────────────────────── */
        AppCard {
            SectionHeader(
                icon = AppIcons.layers,
                title = Lang.get("mode_title"),
                subtitle = Lang.get("mode_subtitle"),
            )
            Spacer(Modifier.height(14.dp))
            SegmentedControl(
                options = listOf(
                    false to Lang.get("mode_single"),
                    true to Lang.get("mode_multi"),
                ),
                selected = vm.isMultiTarget,
                onSelect = { vm.setMode(it) },
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = if (vm.isMultiTarget) Lang.get("mode_multi_hint") else Lang.get("mode_single_hint"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        /* ── Interval ─────────────────────────────────────── */
        IntervalCard(vm)

        /* ── Stop condition ───────────────────────────────── */
        StopCard(vm)

        /* ── Targets ──────────────────────────────────────── */
        if (vm.isMultiTarget) {
            TargetsCard(vm)
        }

        /* ── Floating panel ───────────────────────────────── */
        AppCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBubble(
                    icon = AppIcons.overlay,
                    size = 40.dp,
                    tint = MaterialTheme.colorScheme.tertiary,
                    background = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f),
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = Lang.get("panel_title"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (vm.isOverlayActive) Lang.get("overlay_active_short") else Lang.get("panel_hint"),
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
            Spacer(Modifier.height(14.dp))
            Hairline()
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (vm.isServiceEnabled) extras.success else MaterialTheme.colorScheme.error)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (vm.isServiceEnabled) Lang.get("service_running") else Lang.get("service_off"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                if (!vm.isServiceEnabled) {
                    Text(
                        text = Lang.get("enable"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { vm.openAccessibilitySettings() }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

/* ─────────────────────────────────────────────────────────── */

@Composable
private fun IntervalCard(vm: AutoClickerViewModel) {
    var text by remember { mutableStateOf(vm.intervalValue.toString()) }
    val unit = vm.intervalUnit
    val step = when (unit) {
        TimeUnit.MILLISECONDS -> 100L
        TimeUnit.SECONDS -> 1L
        TimeUnit.MINUTES -> 1L
    }
    val min = when (unit) {
        TimeUnit.MILLISECONDS -> 10L
        else -> 1L
    }

    AppCard {
        SectionHeader(
            icon = AppIcons.gauge,
            title = Lang.get("settings_interval"),
            subtitle = intervalLabel(vm.intervalValue, vm.intervalUnit),
        )
        Spacer(Modifier.height(16.dp))

        Stepper(
            value = text,
            onValueChange = { raw ->
                val clean = raw.filter { it.isDigit() }.take(6)
                text = clean
                clean.toLongOrNull()?.let { if (it > 0) AutoClickerViewModel.setIntervalValue(it) }
            },
            onMinus = {
                val next = (vm.intervalValue - step).coerceAtLeast(min)
                AutoClickerViewModel.setIntervalValue(next)
                text = next.toString()
            },
            onPlus = {
                val next = vm.intervalValue + step
                AutoClickerViewModel.setIntervalValue(next)
                text = next.toString()
            },
            canMinus = vm.intervalValue > min,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(14.dp))

        SegmentedControl(
            options = listOf(
                TimeUnit.MILLISECONDS to "ms",
                TimeUnit.SECONDS to (if (Lang.current == "tr") "sn" else "s"),
                TimeUnit.MINUTES to (if (Lang.current == "tr") "dk" else "min"),
            ),
            selected = unit,
            onSelect = { newUnit ->
                if (newUnit != unit) {
                    val total = totalMs(vm.intervalValue, unit)
                    val converted = when (newUnit) {
                        TimeUnit.MILLISECONDS -> total
                        TimeUnit.SECONDS -> (total / 1000L).coerceAtLeast(1L)
                        TimeUnit.MINUTES -> (total / 60_000L).coerceAtLeast(1L)
                    }
                    AutoClickerViewModel.setIntervalUnit(newUnit)
                    AutoClickerViewModel.setIntervalValue(converted)
                    text = converted.toString()
                }
            },
        )

        Spacer(Modifier.height(16.dp))
        SectionLabel(Lang.get("settings_presets"))
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(100L, 500L, 1000L, 2000L, 5000L).forEach { ms ->
                val label = when (ms) {
                    100L -> "0.1s"
                    500L -> "0.5s"
                    1000L -> "1s"
                    2000L -> "2s"
                    else -> "5s"
                }
                AppChip(
                    label = label,
                    selected = totalMs(vm.intervalValue, vm.intervalUnit) == ms,
                    onClick = {
                        AutoClickerViewModel.setIntervalUnit(TimeUnit.MILLISECONDS)
                        AutoClickerViewModel.setIntervalValue(ms)
                        text = ms.toString()
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/* ─────────────────────────────────────────────────────────── */

@Composable
private fun StopCard(vm: AutoClickerViewModel) {
    var text by remember { mutableStateOf(vm.stopValue.toString()) }

    AppCard {
        SectionHeader(
            icon = AppIcons.timer,
            title = Lang.get("settings_stop"),
            subtitle = stopSummary(vm.stopCondition, vm.stopValue, vm.stopUnit),
        )
        Spacer(Modifier.height(14.dp))

        SegmentedControl(
            options = listOf(
                StopCondition.INDEFINITE to Lang.get("settings_indefinite"),
                StopCondition.TIME to Lang.get("settings_time"),
                StopCondition.COUNT to Lang.get("settings_clicks"),
            ),
            selected = vm.stopCondition,
            onSelect = { AutoClickerViewModel.setStopCondition(it) },
        )

        when (vm.stopCondition) {
            StopCondition.INDEFINITE -> {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = Lang.get("indefinite_hint"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            StopCondition.TIME -> {
                Spacer(Modifier.height(14.dp))
                val unit = vm.stopUnit
                Stepper(
                    value = text,
                    onValueChange = { raw ->
                        val clean = raw.filter { it.isDigit() }.take(5)
                        text = clean
                        clean.toLongOrNull()?.let { if (it > 0) AutoClickerViewModel.setStopValue(it) }
                    },
                    onMinus = {
                        val next = (vm.stopValue - 1L).coerceAtLeast(1L)
                        AutoClickerViewModel.setStopValue(next)
                        text = next.toString()
                    },
                    onPlus = {
                        val next = vm.stopValue + 1L
                        AutoClickerViewModel.setStopValue(next)
                        text = next.toString()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                SegmentedControl(
                    options = listOf(
                        TimeUnit.SECONDS to (if (Lang.current == "tr") "sn" else "s"),
                        TimeUnit.MINUTES to (if (Lang.current == "tr") "dk" else "min"),
                    ),
                    selected = unit,
                    onSelect = { newUnit ->
                        if (newUnit != unit) {
                            val total = totalMs(vm.stopValue, unit)
                            val converted = when (newUnit) {
                                TimeUnit.SECONDS -> (total / 1000L).coerceAtLeast(1L)
                                TimeUnit.MINUTES -> (total / 60_000L).coerceAtLeast(1L)
                                TimeUnit.MILLISECONDS -> total
                            }
                            AutoClickerViewModel.setStopUnit(newUnit)
                            AutoClickerViewModel.setStopValue(converted)
                            text = converted.toString()
                        }
                    },
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = Lang.get("time_hint"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            StopCondition.COUNT -> {
                Spacer(Modifier.height(14.dp))
                Stepper(
                    value = text,
                    onValueChange = { raw ->
                        val clean = raw.filter { it.isDigit() }.take(7)
                        text = clean
                        clean.toLongOrNull()?.let { if (it > 0) AutoClickerViewModel.setStopValue(it) }
                    },
                    onMinus = {
                        val next = (vm.stopValue - 1L).coerceAtLeast(1L)
                        AutoClickerViewModel.setStopValue(next)
                        text = next.toString()
                    },
                    onPlus = {
                        val next = vm.stopValue + 1L
                        AutoClickerViewModel.setStopValue(next)
                        text = next.toString()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = Lang.get("count_hint"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/* ─────────────────────────────────────────────────────────── */

@Composable
private fun TargetsCard(vm: AutoClickerViewModel) {
    val extras = LocalExtraColors.current
    AppCard {
        SectionHeader(
            icon = AppIcons.control,
            title = Lang.get("target_list"),
            subtitle = Lang.targetsShort(vm.targets.size),
        )
        Spacer(Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            vm.targets.forEachIndexed { index, target ->
                TargetRow(index = index, target = target)
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                onClick = { AutoClickerViewModel.addTarget() },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(painter = AppIcons.add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(Lang.get("add_target"), style = MaterialTheme.typography.labelLarge)
                }
            }
            Surface(
                onClick = { AutoClickerViewModel.removeLastTarget() },
                enabled = vm.targets.size > 1,
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(painter = AppIcons.remove, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(Lang.get("remove_target"), style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = Lang.get("target_hint"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TargetRow(index: Int, target: ClickTarget) {
    val extras = LocalExtraColors.current
    val palette = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.tertiary,
        extras.success,
        MaterialTheme.colorScheme.secondary,
    )
    val accent = palette[index % palette.size]
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "${index + 1}",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = "X",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = target.x.roundToInt().toString(),
                style = NumericSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.width(16.dp))
            Text(
                text = "Y",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = target.y.roundToInt().toString(),
                style = NumericSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
        }
    }
}

/* ─────────────────────────────────────────────────────────── */

@Composable
private fun SectionHeader(
    icon: Painter,
    title: String,
    subtitle: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconBubble(icon = icon, size = 38.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 1.dp),
            )
        }
    }
}

private fun stopSummary(condition: StopCondition, value: Long, unit: TimeUnit): String {
    val sec = if (Lang.current == "tr") "sn" else "s"
    val min = if (Lang.current == "tr") "dk" else "min"
    return when (condition) {
        StopCondition.INDEFINITE -> Lang.get("settings_indefinite")
        StopCondition.TIME -> {
            val total = totalMs(value, unit)
            if (total >= 60_000L) {
                val m = total / 60_000L
                val s = (total % 60_000L) / 1000L
                if (s > 0) "$m $min $s $sec" else "$m $min"
            } else {
                "${total / 1000L} $sec"
            }
        }
        StopCondition.COUNT -> "$value ${Lang.get("click")}"
    }
}
