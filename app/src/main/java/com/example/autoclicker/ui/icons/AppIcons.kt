package com.example.autoclicker.ui.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import com.example.autoclicker.R

/**
 * Graphite & Volt icon set.
 *
 * Source artwork lives in the design/icons folder as individual SVG files.
 * Each entry resolves to the matching VectorDrawable in res/drawable so
 * Compose can tint it like any material icon.
 */
object AppIcons {
    val control: Painter @Composable get() = painterResource(R.drawable.ic_control)
    val sliders: Painter @Composable get() = painterResource(R.drawable.ic_sliders)
    val info: Painter @Composable get() = painterResource(R.drawable.ic_info)
    val play: Painter @Composable get() = painterResource(R.drawable.ic_play)
    val stop: Painter @Composable get() = painterResource(R.drawable.ic_stop)
    val bolt: Painter @Composable get() = painterResource(R.drawable.ic_bolt)
    val check: Painter @Composable get() = painterResource(R.drawable.ic_check)
    val chevronRight: Painter @Composable get() = painterResource(R.drawable.ic_chevron_right)
    val expandMore: Painter @Composable get() = painterResource(R.drawable.ic_expand_more)
    val close: Painter @Composable get() = painterResource(R.drawable.ic_close)
    val shield: Painter @Composable get() = painterResource(R.drawable.ic_shield)
    val overlay: Painter @Composable get() = painterResource(R.drawable.ic_overlay)
    val timer: Painter @Composable get() = painterResource(R.drawable.ic_timer)
    val gauge: Painter @Composable get() = painterResource(R.drawable.ic_gauge)
    val layers: Painter @Composable get() = painterResource(R.drawable.ic_layers)
    val add: Painter @Composable get() = painterResource(R.drawable.ic_add)
    val remove: Painter @Composable get() = painterResource(R.drawable.ic_remove)
    val settings: Painter @Composable get() = painterResource(R.drawable.ic_settings)
    val sun: Painter @Composable get() = painterResource(R.drawable.ic_sun)
    val moon: Painter @Composable get() = painterResource(R.drawable.ic_moon)
    val globe: Painter @Composable get() = painterResource(R.drawable.ic_globe)
    val help: Painter @Composable get() = painterResource(R.drawable.ic_help)
    val feedback: Painter @Composable get() = painterResource(R.drawable.ic_feedback)
    val instagram: Painter @Composable get() = painterResource(R.drawable.ic_instagram)
    val github: Painter @Composable get() = painterResource(R.drawable.ic_github)
    val mail: Painter @Composable get() = painterResource(R.drawable.ic_mail)
    val folder: Painter @Composable get() = painterResource(R.drawable.ic_folder)
    val code: Painter @Composable get() = painterResource(R.drawable.ic_code)
    val share: Painter @Composable get() = painterResource(R.drawable.ic_share)
    val logout: Painter @Composable get() = painterResource(R.drawable.ic_logout)
    val send: Painter @Composable get() = painterResource(R.drawable.ic_send)
}
