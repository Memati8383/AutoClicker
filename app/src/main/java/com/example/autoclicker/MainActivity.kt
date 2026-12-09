package com.example.autoclicker

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.autoclicker.ui.icons.AppIcons
import com.example.autoclicker.ui.components.BrandMark
import com.example.autoclicker.ui.components.StatusPill
import com.example.autoclicker.ui.screens.ConfigScreen
import com.example.autoclicker.ui.screens.ControlScreen
import com.example.autoclicker.ui.screens.CpsTestScreen
import com.example.autoclicker.ui.screens.MoreScreen
import com.example.autoclicker.ui.screens.intervalLabel
import com.example.autoclicker.ui.screens.totalMs
import com.example.autoclicker.ui.theme.AutoclickerTheme
import com.example.autoclicker.ui.theme.EaseInOut
import com.example.autoclicker.ui.theme.EaseOut
import com.example.autoclicker.ui.theme.LocalExtraColors
import com.example.autoclicker.ui.theme.LocalMotion
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AutoClickerViewModel.initTheme(this)
        val dark = AutoClickerViewModel._isDarkTheme.value
        enableEdgeToEdge(
            statusBarStyle = if (dark) {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
            },
            navigationBarStyle = if (dark) {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
            },
        )
        setContent {
            AutoclickerTheme(darkTheme = AutoClickerViewModel._isDarkTheme.value) {
                AutoClickerApp()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        AutoClickerViewModel.checkServiceState(this)
        AutoClickerViewModel.checkOverlayState(this)
    }
}

/* ─────────────────────────────────────────────────────────── */
/*  Root                                                        */
/* ─────────────────────────────────────────────────────────── */

@Composable
fun AutoClickerApp() {
    val context = LocalContext.current
    val vm = remember { AutoClickerViewModel(context) }
    val haptic = LocalHapticFeedback.current

    var tab by rememberSaveable { mutableIntStateOf(0) }
    var showSplash by rememberSaveable { mutableStateOf(true) }
    var showA11yDialog by remember { mutableStateOf(false) }
    var running by remember { mutableStateOf(AutoClickerAccessibilityService.isRunning) }
    var clicks by remember { mutableIntStateOf(AutoClickerAccessibilityService.clickCount) }

    LaunchedEffect(Unit) {
        vm.checkAccessibilityService()
        vm.checkOverlayPermission()
        delay(650)
        showA11yDialog = !vm.isServiceEnabled
        var tick = 0
        while (true) {
            running = AutoClickerAccessibilityService.isRunning
            clicks = AutoClickerAccessibilityService.clickCount
            // Re-read permissions now and then: users often grant them in
            // system settings and come back, and some ROMs revoke silently.
            if (tick++ % 5 == 0) {
                vm.checkAccessibilityService()
                vm.checkOverlayPermission()
            }
            delay(300)
        }
    }

    LaunchedEffect(Unit) {
        delay(1250)
        showSplash = false
    }

    LaunchedEffect(vm.isServiceEnabled) {
        if (vm.isServiceEnabled) showA11yDialog = false
    }

    val onToggleClicking = {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        val service = AutoClickerAccessibilityService.instance
        if (service == null || !vm.isServiceEnabled) {
            vm.openAccessibilitySettings()
        } else if (AutoClickerAccessibilityService.isRunning) {
            service.stopClicking()
            AppState.isClicking = false
            running = false
        } else {
            AutoClickerAccessibilityService.clickIntervalMs =
                totalMs(vm.intervalValue, vm.intervalUnit)
            AutoClickerAccessibilityService.isMultiTarget = vm.isMultiTarget
            AutoClickerAccessibilityService.targets = vm.targets.toMutableList()
            AutoClickerAccessibilityService.stopCondition = vm.stopCondition
            AutoClickerAccessibilityService.stopValue = vm.stopValue
            AutoClickerAccessibilityService.stopUnit = vm.stopUnit
            service.startClicking()
            AppState.isClicking = true
            running = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                    )
                )
        ) {
            AppHeader(
                vm = vm,
                onToggleTheme = { AutoClickerViewModel.toggleTheme(context) },
            )

            val motion = LocalMotion.current
            AnimatedContent(
                targetState = tab,
                transitionSpec = {
                    val direction = if (targetState > initialState) 1 else -1
                    val slide = if (motion.enabled) 1 else 0
                    (
                        fadeIn(tween(if (motion.enabled) 240 else 0, easing = EaseOut)) +
                            slideInHorizontally(
                                animationSpec = tween(if (motion.enabled) 280 else 0, easing = EaseOut),
                                initialOffsetX = { it / 10 * direction * slide },
                            )
                        ) togetherWith (
                        fadeOut(tween(if (motion.enabled) 150 else 0)) +
                            slideOutHorizontally(
                                animationSpec = tween(if (motion.enabled) 200 else 0, easing = EaseOut),
                                targetOffsetX = { -it / 12 * direction * slide },
                            )
                        )
                },
                label = "tabContent",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) { current ->
                when (current) {
                    0 -> ControlScreen(
                        vm = vm,
                        running = running,
                        clicks = clicks,
                        onToggle = onToggleClicking,
                        onOpenConfig = { tab = 1 },
                    )
                    1 -> ConfigScreen(vm = vm)
                    2 -> CpsTestScreen()
                    else -> MoreScreen(vm = vm)
                }
            }
        }

        /* Soft scrim so scrolling content fades out behind the floating dock. */
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(148.dp)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.55f to MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
                        0.78f to MaterialTheme.colorScheme.background,
                        1f to MaterialTheme.colorScheme.background,
                    )
                )
        )

        BottomDock(
            selected = tab,
            onSelect = { tab = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 10.dp),
        )

        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(tween(0)),
            exit = fadeOut(tween(420, easing = EaseInOut)),
            label = "splash",
        ) {
            SplashScreen()
        }

        if (showA11yDialog && !showSplash && !vm.isServiceEnabled && !vm.dismissedA11yDialog) {
            AlertDialog(
                onDismissRequest = {
                    showA11yDialog = false
                    vm.dismissA11yDialog()
                },
                shape = RoundedCornerShape(26.dp),
                containerColor = MaterialTheme.colorScheme.surface,
                icon = {
                    Icon(
                        painter = AppIcons.settings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                },
                title = {
                    Text(
                        text = Lang.get("a11y_title"),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                },
                text = {
                    Text(
                        text = Lang.get("a11y_text"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showA11yDialog = false
                            vm.dismissA11yDialog()
                            vm.openAccessibilitySettings()
                        }
                    ) {
                        Text(Lang.get("a11y_go"), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        showA11yDialog = false
                        vm.dismissA11yDialog()
                    }) {
                        Text(Lang.get("a11y_later"))
                    }
                },
            )
        }
    }
}

/* ─────────────────────────────────────────────────────────── */
/*  Header                                                      */
/* ─────────────────────────────────────────────────────────── */

@Composable
private fun AppHeader(
    vm: AutoClickerViewModel,
    onToggleTheme: () -> Unit,
) {
    val dark = AutoClickerViewModel._isDarkTheme.value
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BrandMark(size = 42.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = Lang.get("app_name"),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(
                text = Lang.get("app_subtitle").uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.0.sp, fontSize = 9.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        StatusPill(
            active = vm.isServiceEnabled,
            text = if (vm.isServiceEnabled) Lang.get("live") else Lang.get("idle"),
        )
        Spacer(Modifier.width(6.dp))
        Surface(
            onClick = onToggleTheme,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(48.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = if (dark) AppIcons.sun else AppIcons.moon,
                    contentDescription = Lang.get("theme"),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/* ─────────────────────────────────────────────────────────── */
/*  Bottom dock                                                 */
/* ─────────────────────────────────────────────────────────── */

@Composable
private fun BottomDock(
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val motion = LocalMotion.current
    val items = listOf(
        Triple(Lang.get("nav_control"), AppIcons.control, 0),
        Triple(Lang.get("nav_config"), AppIcons.sliders, 1),
        Triple(Lang.get("nav_cps"), AppIcons.gauge, 2),
        Triple(Lang.get("nav_more"), AppIcons.info, 3),
    )

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = scheme.surface,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .shadow(18.dp, RoundedCornerShape(26.dp), ambientColor = Color.Black.copy(alpha = 0.35f)),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .padding(6.dp)
        ) {
            val itemWidth = maxWidth / items.size
            val offset by animateDpAsState(
                targetValue = itemWidth * selected,
                animationSpec = if (motion.enabled) {
                    spring(dampingRatio = 0.84f, stiffness = 420f)
                } else {
                    snap()
                },
                label = "dockPill",
            )

            Box(
                modifier = Modifier
                    .offset(x = offset)
                    .width(itemWidth)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(20.dp))
                    .background(scheme.primary)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                items.forEach { (label, icon, index) ->
                    val isSelected = index == selected
                    val foreground by animateColorAsState(
                        targetValue = if (isSelected) scheme.onPrimary else scheme.onSurfaceVariant,
                        animationSpec = tween(if (motion.enabled) motion.fast else 0),
                        label = "dockFg",
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onSelect(index) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            painter = icon,
                            contentDescription = null,
                            tint = foreground,
                            modifier = Modifier.size(21.dp),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                letterSpacing = 0.4.sp,
                            ),
                            color = foreground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/* ─────────────────────────────────────────────────────────── */
/*  Splash                                                      */
/* ─────────────────────────────────────────────────────────── */

@Composable
private fun SplashScreen() {
    val extras = LocalExtraColors.current
    val scheme = MaterialTheme.colorScheme
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }

    val alpha by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(460, easing = EaseOut),
        label = "splashAlpha",
    )
    val scale by animateFloatAsState(
        targetValue = if (started) 1f else 0.86f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 260f),
        label = "splashScale",
    )
    val rise by animateFloatAsState(
        targetValue = if (started) 0f else 14f,
        animationSpec = tween(560, easing = EaseOut),
        label = "splashRise",
    )
    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0.04f,
        animationSpec = tween(1000, easing = EaseInOut),
        label = "splashProgress",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        scheme.primary.copy(alpha = 0.10f),
                        Color.Transparent,
                    ),
                    radius = 1200f,
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                }
            ) {
                BrandMark(size = 96.dp)
            }
            Spacer(Modifier.height(22.dp))
            Text(
                text = Lang.get("app_name"),
                style = MaterialTheme.typography.headlineLarge,
                color = scheme.onBackground.copy(alpha = alpha),
                modifier = Modifier.graphicsLayer {
                    translationY = rise * 2f
                },
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = Lang.get("app_subtitle"),
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant.copy(alpha = alpha),
                letterSpacing = 1.2.sp,
                modifier = Modifier.graphicsLayer {
                    translationY = rise
                },
            )
            Spacer(Modifier.height(34.dp))
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(100))
                    .background(scheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(100))
                        .background(scheme.primary)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = Lang.get("splash_hint"),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                color = extras.faint,
            )
        }
    }
}
