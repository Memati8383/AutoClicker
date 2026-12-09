package com.example.autoclicker

import android.app.*
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.*
import android.widget.*
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService

class FloatingOverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var params: WindowManager.LayoutParams? = null
    private var rootView: ViewGroup? = null
    private val targetMarkers = mutableListOf<View>()
    private var modalActive = false
    private var dragStartX = 0f
    private var dragStartY = 0f
    private var dragStartParamsX = 0
    private var dragStartParamsY = 0
    private var panelDraggable = true
    private var targetCountText: TextView? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startTime: Int): Int {
        if (rootView == null) showOverlay()
        AppState.isOverlayActive = true
        AutoClickerViewModel._isOverlayActive.value = true
        startForeground(1, buildNotification())
        return START_STICKY
    }

    override fun onDestroy() {
        removeAllTargetMarkers()
        rootView?.let { try { windowManager.removeView(it) } catch (_: Exception) {} }
        AppState.isOverlayActive = false
        AutoClickerViewModel._isOverlayActive.value = false
        super.onDestroy()
    }

    // ──────────────────────────────────────────────
    //  Main overlay layout
    // ──────────────────────────────────────────────

    private val graphite = c(0x17, 0x1C, 0x20, 246)
    private val graphiteHi = c(0x21, 0x27, 0x2C)
    private val hairline = c(0x2A, 0x31, 0x38)
    private val volt = c(0xC9, 0xF5, 0x5C)
    private val onVolt = c(0x10, 0x14, 0x0F)
    private val ink = c(0xE8, 0xEC, 0xE6)
    private val mute = c(0x8D, 0x9A, 0x95)
    private val alarmFg = c(0xF2, 0xA0, 0xA0)
    private val amber = c(0xE8, 0xB4, 0x5C)

    private fun showOverlay() {
        rootView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(6), dp(7), dp(6), dp(9))
            gravity = Gravity.CENTER_HORIZONTAL
            background = surfaceBg(graphite, dp(24), hairline)
            elevation = dp(10).toFloat()
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        rootView!!.addView(createHandle())

        val startBtn = iconBtn(R.drawable.ic_play, onVolt, volt, 52, 26, Lang.get("start"))
        startBtn.setOnClickListener {
            val s = AutoClickerAccessibilityService.instance
            if (s == null) {
                Toast.makeText(this, Lang.get("service_disconnected"), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (AutoClickerAccessibilityService.isRunning) {
                s.stopClicking()
                AppState.isClicking = false
                panelDraggable = true
                showTargetMarkers()
                Toast.makeText(this, Lang.get("service_stopped"), Toast.LENGTH_SHORT).show()
            } else {
                val raw = AppState.intervalValue
                val unit = AppState.intervalUnit
                AutoClickerAccessibilityService.clickIntervalMs = when (unit) {
                    TimeUnit.MILLISECONDS -> raw
                    TimeUnit.SECONDS -> raw * 1000
                    TimeUnit.MINUTES -> raw * 60000
                }
                AutoClickerAccessibilityService.isMultiTarget = AppState.isMultiTarget
                AutoClickerAccessibilityService.targets = AppState.targets.toMutableList()
                AutoClickerAccessibilityService.stopCondition = AppState.stopCondition
                AutoClickerAccessibilityService.stopValue = AppState.stopValue
                AutoClickerAccessibilityService.stopUnit = AppState.stopUnit
                panelDraggable = false
                removeAllTargetMarkers()
                Toast.makeText(this, Lang.get("service_started"), Toast.LENGTH_SHORT).show()
                s.startClicking()
                AppState.isClicking = true
            }
        }
        rootView!!.addView(startBtn)

        // Multi-target buttons - add/remove targets
        val addBtn = iconBtn(R.drawable.ic_add, ink, graphiteHi, 40, 20, Lang.get("add_target")) {
            AutoClickerViewModel.addTarget()
            showTargetMarkers()
            updateTargetCount()
        }
        val removeBtn = iconBtn(R.drawable.ic_remove, mute, graphiteHi, 40, 20, Lang.get("remove_target")) {
            AutoClickerViewModel.removeLastTarget()
            showTargetMarkers()
            updateTargetCount()
        }
        // Dynamic visibility based on mode
        fun updateMultiBtns() {
            val multi = AppState.isMultiTarget
            addBtn.visibility = if (multi) View.VISIBLE else View.GONE
            removeBtn.visibility = if (multi) View.VISIBLE else View.GONE
            targetCountText?.visibility = if (multi) View.VISIBLE else View.GONE
        }
        rootView!!.addView(addBtn)
        rootView!!.addView(removeBtn)
        updateMultiBtns()

        rootView!!.addView(iconBtn(R.drawable.ic_settings, ink, graphiteHi, 44, 22, Lang.get("settings")) { enterSettingsMode() })
        rootView!!.addView(iconBtn(R.drawable.ic_close, mute, graphiteHi, 44, 22, Lang.get("close")) { stopSelf() })

        // Status row - click count + remaining info
        val statusRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(3) }
            gravity = Gravity.CENTER_HORIZONTAL
        }
        val clickCountText = TextView(this).apply {
            text = Lang.clickCount(0)
            setTextColor(mute)
            textSize = 10f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.CENTER
        }
        statusRow.addView(clickCountText)
        val remainingText = TextView(this).apply {
            text = ""
            setTextColor(amber)
            textSize = 10f
            typeface = Typeface.MONOSPACE
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { leftMargin = dp(6) }
        }
        statusRow.addView(remainingText)
        rootView!!.addView(statusRow)

        targetCountText = TextView(this).apply {
            text = Lang.targetCount(AppState.targets.size)
            setTextColor(mute)
            textSize = 10f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(2) }
        }
        rootView!!.addView(targetCountText)
        targetCountText?.visibility = if (AppState.isMultiTarget) View.VISIBLE else View.GONE

        rootView!!.isClickable = true

        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else WindowManager.LayoutParams.TYPE_SYSTEM_ALERT

        params = WindowManager.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            x = dp(10); y = dp(132)
            gravity = Gravity.TOP or Gravity.LEFT
        }

        windowManager.addView(rootView, params)

        // Persistent target markers
        showTargetMarkers()

        startBtn.post(object : Runnable {
            override fun run() {
                val running = AutoClickerAccessibilityService.isRunning
                if (running) {
                    styleIconBtn(startBtn, R.drawable.ic_stop, onVolt, alarmFg, 26)
                    startBtn.contentDescription = Lang.get("stop")
                    val count = AutoClickerAccessibilityService.clickCount
                    clickCountText.text = Lang.clickCount(count)
                    // Show remaining info
                    when (AppState.stopCondition) {
                        StopCondition.TIME -> {
                            val elapsed = System.currentTimeMillis() - AutoClickerAccessibilityService.startTime
                            val total = AutoClickerAccessibilityService.stopTime - AutoClickerAccessibilityService.startTime
                            val remaining = (total - elapsed).coerceAtLeast(0)
                            remainingText.text = Lang.remainingTimeDisplay(remaining)
                        }
                        StopCondition.COUNT -> {
                            val rem = (AppState.stopValue - count).coerceAtLeast(0)
                            remainingText.text = Lang.remainingClicksDisplay(rem)
                        }
                        StopCondition.INDEFINITE -> {
                            remainingText.text = ""
                        }
                    }
                } else {
                    styleIconBtn(startBtn, R.drawable.ic_play, onVolt, volt, 26)
                    startBtn.contentDescription = Lang.get("start")
                    clickCountText.text = Lang.clickCount(AutoClickerAccessibilityService.clickCount)
                    remainingText.text = ""
                }
                startBtn.postDelayed(this, 500)
            }
        })
    }

    // ──────────────────────────────────────────────
    //  Target markers — one per target, always visible
    // ──────────────────────────────────────────────

    private fun createMarker(target: ClickTarget, index: Int): View {
        val d = resources.displayMetrics.density
        val viewSize = dp(48)
        val half = viewSize / 2f

        val accentColors = listOf(
            c(0xC9, 0xF5, 0x5C),  // volt
            c(0x8B, 0xE0, 0xB0),  // mint
            c(0xE8, 0xB4, 0x5C),  // amber
            c(0x8E, 0xC5, 0xF5),  // sky
            c(0xF2, 0xA0, 0xA0),  // coral
        )
        val accent = accentColors[index % accentColors.size]

        val marker = object : View(this@FloatingOverlayService) {
            val bgFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL; color = Color.argb(20, 255, 255, 255)
            }
            val outerStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; color = Color.argb(180, 255, 255, 255); strokeWidth = 1.5f * d
            }
            val crossStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; color = Color.argb(100, 255, 255, 255); strokeWidth = 1f * d
            }
            val innerRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; color = accent; strokeWidth = 2.5f * d
            }
            val dotFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL; color = accent
            }
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE; textSize = 11f * d; textAlign = Paint.Align.CENTER
            }

            override fun onDraw(canvas: Canvas) {
                val cx = width / 2f; val cy = height / 2f
                val r = half - 4f * d

                // Hafif parıltı
                canvas.drawCircle(cx, cy, r, bgFill)
                // Dış halka
                canvas.drawCircle(cx, cy, r, outerStroke)
                // Nişangah çizgileri
                canvas.drawLine(cx - r, cy, cx + r, cy, crossStroke)
                canvas.drawLine(cx, cy - r, cx, cy + r, crossStroke)
                // İç renkli halka
                canvas.drawCircle(cx, cy, 8f * d, innerRing)
                // Merkez nokta
                canvas.drawCircle(cx, cy, 2.5f * d, dotFill)
                // Sıra numarası (üstte)
                canvas.drawText("${index + 1}", cx, cy - r + 14f * d, textPaint)
            }
        }

        marker.layoutParams = ViewGroup.LayoutParams(viewSize, viewSize)

        marker.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    dragStartX = event.rawX
                    dragStartY = event.rawY
                    val lp = marker.layoutParams as? WindowManager.LayoutParams
                    dragStartParamsX = lp?.x ?: 0
                    dragStartParamsY = lp?.y ?: 0
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - dragStartX).toInt()
                    val dy = (event.rawY - dragStartY).toInt()
                    val newX = dragStartParamsX + dx
                    val newY = dragStartParamsY + dy
                    val lp = marker.layoutParams as? WindowManager.LayoutParams
                    if (lp != null) {
                        lp.x = newX; lp.y = newY
                        windowManager.updateViewLayout(marker, lp)
                    }
                    val cx = newX + half; val cy = newY + half
                    if (AppState.isMultiTarget) {
                        val list = AppState.targets.toMutableList()
                        if (index < list.size) {
                            list[index] = ClickTarget(cx.toFloat(), cy.toFloat())
                            AppState.targets = list
                            AutoClickerAccessibilityService.targets = list
                        }
                    } else {
                        AutoClickerAccessibilityService.clickX = cx.toFloat()
                        AutoClickerAccessibilityService.clickY = cy.toFloat()
                        AppState.clickX = cx.toString()
                        AppState.clickY = cy.toString()
                    }
                    true
                }
                MotionEvent.ACTION_UP -> true
                else -> false
            }
        }

        return marker
    }

    private fun showTargetMarkers() {
        removeAllTargetMarkers()

        val isMulti = AppState.isMultiTarget
        val targets = if (isMulti) AppState.targets
        else listOf(ClickTarget(
            AutoClickerAccessibilityService.clickX, AutoClickerAccessibilityService.clickY
        ))

        val size = dp(48)
        val half = size / 2
        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else WindowManager.LayoutParams.TYPE_SYSTEM_ALERT

        targets.forEachIndexed { idx, t ->
            val marker = createMarker(t, idx)
            targetMarkers.add(marker)

            val markerParams = WindowManager.LayoutParams(
                size, size,
                layoutFlag,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
            ).apply {
                x = t.x.toInt() - half
                y = t.y.toInt() - half
                gravity = Gravity.TOP or Gravity.LEFT
            }

            windowManager.addView(marker, markerParams)
        }
    }

    private fun removeAllTargetMarkers() {
        targetMarkers.forEach { try { windowManager.removeView(it) } catch (_: Exception) {} }
        targetMarkers.clear()
    }

    private fun updateTargetCount() {
        targetCountText?.text = Lang.targetCount(AppState.targets.size)
    }

    // ──────────────────────────────────────────────
    //  Settings modal (full‑screen, toggled by the gear button)
    // ──────────────────────────────────────────────

    private fun enterSettingsMode() {
        if (modalActive) return
        modalActive = true
        rootView?.visibility = View.GONE

        val ctx = this
        val isMulti = AppState.isMultiTarget
        val screenW = resources.displayMetrics.widthPixels
        val cardW = minOf(dp(340), (screenW * 0.85f).toInt())

        // ── Backdrop + card container ──
        val modalRoot = FrameLayout(ctx).apply {
            setBackgroundColor(Color.argb(200, 6, 8, 10))
            setOnClickListener { dismissModal(this) }
            isFocusable = true
            isFocusableInTouchMode = true
        }

        // ── Card ──
        val card = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            background = surfaceBg(graphite, dp(24), hairline)
            setPadding(dp(20), dp(20), dp(20), dp(20))
            setClipToOutline(true)
            elevation = dp(14).toFloat()
        }

        // Scrollable content inside card
        val scrollContent = ScrollView(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            isFillViewport = false
        }
        val content = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
        }

        // ── Header ──
        val header = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(20) }
        }
        header.addView(TextView(ctx).apply {
            text = Lang.get("settings")
            setTextColor(ink); textSize = 19f; typeface = Typeface.DEFAULT_BOLD
            letterSpacing = 0.01f
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        header.addView(ImageView(ctx).apply {
            setImageResource(R.drawable.ic_close)
            setColorFilter(mute)
            setPadding(dp(6), dp(6), dp(6), dp(6))
            background = pillBg(graphiteHi, dp(18), null)
            contentDescription = Lang.get("close")
            setOnClickListener { dismissModal(modalRoot) }
        })
        content.addView(header)

        // ── Tıklama Aralığı ──
        content.addView(settingsLabel(Lang.get("settings_interval")))
        val intervalCard = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            background = pillBg(graphiteHi, dp(14), null)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(16) }
            setPadding(dp(14), dp(10), dp(14), dp(10))
        }
        val intervalEt = EditText(ctx).apply {
            setText(AppState.intervalValue.toString())
            setTextColor(ink); textSize = 15f
            typeface = Typeface.MONOSPACE
            inputType = InputType.TYPE_CLASS_NUMBER
            background = null
            layoutParams = LinearLayout.LayoutParams(0, dp(38), 1f)
            gravity = Gravity.CENTER_VERTICAL
            setHintTextColor(mute)
            hint = Lang.get("hint_value")
        }
        intervalCard.addView(intervalEt)
        intervalCard.addView(unitToggleBtn(
            when (AppState.intervalUnit) {
                TimeUnit.MILLISECONDS -> "ms"; TimeUnit.SECONDS -> "sn"; TimeUnit.MINUTES -> "dk"
            }
        ) {
            val cur = AppState.intervalUnit
            val next = when (cur) {
                TimeUnit.MILLISECONDS -> TimeUnit.SECONDS; TimeUnit.SECONDS -> TimeUnit.MINUTES; TimeUnit.MINUTES -> TimeUnit.MILLISECONDS
            }
            AutoClickerViewModel.setIntervalUnit(next)
            it.text = when (next) { TimeUnit.MILLISECONDS -> "ms"; TimeUnit.SECONDS -> "sn"; TimeUnit.MINUTES -> "dk" }
        })
        content.addView(intervalCard)

        // ── Interval Presets ──
        val presets = listOf(
            100L to Lang.get("preset_100ms"),
            500L to Lang.get("preset_500ms"),
            1000L to Lang.get("preset_1s"),
            2000L to Lang.get("preset_2s"),
            5000L to Lang.get("preset_5s")
        )
        val presetRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(16) }
        }
        presets.forEach { (ms, label) ->
            presetRow.addView(TextView(ctx).apply {
                text = label; setTextColor(ink); textSize = 12f; gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, dp(32), 1f).apply { rightMargin = dp(4) }
                background = pillBg(graphiteHi, dp(10), hairline)
                setOnClickListener {
                    AutoClickerViewModel.setIntervalValue(ms)
                    AutoClickerViewModel.setIntervalUnit(TimeUnit.MILLISECONDS)
                    intervalEt.setText(ms.toString())
                }
            })
        }
        content.addView(presetRow)

        intervalEt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable?) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { s.toString().toLongOrNull()?.let { AutoClickerViewModel.setIntervalValue(it) } }
        })

        // ── Durdurma ──
        content.addView(settingsLabel(Lang.get("settings_stop")))

        val stopCard = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            background = pillBg(graphiteHi, dp(14), null)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(16) }
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }

        // ── Stop rows ──
        fun refreshStopCard() {
            var idx = 0
            for (i in 0 until stopCard.childCount) {
                val row = stopCard.getChildAt(i) as? LinearLayout ?: continue
                val rb = row.getChildAt(0) as? RadioButton ?: continue
                rb.isChecked = when (idx) { 0 -> AppState.stopCondition == StopCondition.INDEFINITE; 1 -> AppState.stopCondition == StopCondition.TIME; 2 -> AppState.stopCondition == StopCondition.COUNT; else -> false }
                row.background = if (rb.isChecked) pillBg(c(0xC9, 0xF5, 0x5C, 30), dp(12), null) else null
                idx++
            }
        }

        // Indefinite
        stopCard.addView(stopRow(Lang.get("settings_indefinite"), AppState.stopCondition == StopCondition.INDEFINITE) {
            AutoClickerViewModel.setStopCondition(StopCondition.INDEFINITE); refreshStopCard()
        })

        // Time
        val timeRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setPadding(dp(10), dp(10), dp(10), dp(10))
            setOnClickListener { AutoClickerViewModel.setStopCondition(StopCondition.TIME); refreshStopCard() }
        }
        timeRow.addView(RadioButton(ctx).apply { isChecked = AppState.stopCondition == StopCondition.TIME; isEnabled = false; buttonTintList = ColorStateList.valueOf(volt) })
        timeRow.addView(TextView(ctx).apply { text = "${Lang.get("settings_time")}: "; setTextColor(ink); textSize = 14f; gravity = Gravity.CENTER_VERTICAL })
        val timeEt = numberEditText(AppState.stopValue.toString(), dp(64))
        timeEt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable?) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { s.toString().toLongOrNull()?.let { AutoClickerViewModel.setStopValue(it) } }
        })
        timeRow.addView(timeEt)
        timeRow.addView(unitToggleBtn(
            when (AppState.stopUnit) { TimeUnit.MILLISECONDS -> "ms"; TimeUnit.SECONDS -> "sn"; TimeUnit.MINUTES -> "dk" }
        ) {
            val cur = AppState.stopUnit
            val next = when (cur) { TimeUnit.MILLISECONDS -> TimeUnit.SECONDS; TimeUnit.SECONDS -> TimeUnit.MINUTES; TimeUnit.MINUTES -> TimeUnit.MILLISECONDS }
            AutoClickerViewModel.setStopUnit(next); it.text = when (next) { TimeUnit.MILLISECONDS -> "ms"; TimeUnit.SECONDS -> "sn"; TimeUnit.MINUTES -> "dk" }
            AutoClickerViewModel.setStopCondition(StopCondition.TIME); refreshStopCard()
        })
        if (AppState.stopCondition == StopCondition.TIME) timeRow.background = pillBg(c(0xC9, 0xF5, 0x5C, 30), dp(12), null)
        stopCard.addView(timeRow)

        // Count
        val countRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setPadding(dp(10), dp(10), dp(10), dp(10))
            setOnClickListener { AutoClickerViewModel.setStopCondition(StopCondition.COUNT); refreshStopCard() }
        }
        countRow.addView(RadioButton(ctx).apply { isChecked = AppState.stopCondition == StopCondition.COUNT; isEnabled = false; buttonTintList = ColorStateList.valueOf(volt) })
        countRow.addView(TextView(ctx).apply { text = "${Lang.get("settings_clicks")}: "; setTextColor(ink); textSize = 14f; gravity = Gravity.CENTER_VERTICAL })
        val countEt = numberEditText(AppState.stopValue.toString(), dp(72))
        countEt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable?) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { s.toString().toLongOrNull()?.let { AutoClickerViewModel.setStopValue(it) } }
        })
        countRow.addView(countEt)
        if (AppState.stopCondition == StopCondition.COUNT) countRow.background = pillBg(c(0xC9, 0xF5, 0x5C, 30), dp(12), null)
        stopCard.addView(countRow)

        content.addView(stopCard)

        // ── Pozisyon (single target only) ──
        if (!isMulti) {
            content.addView(settingsLabel(Lang.get("settings_position")))
            val posCard = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                background = pillBg(graphiteHi, dp(14), null)
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(16) }
                setPadding(dp(14), dp(12), dp(14), dp(12))
            }
            val posRow = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(6) }
            }
            posRow.addView(TextView(ctx).apply { text = "X"; setTextColor(mute); textSize = 13f; gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { rightMargin = dp(8) } })
            val xEt = numberEditText(AppState.clickX, dp(80))
            posRow.addView(xEt)
            posRow.addView(TextView(ctx).apply { text = "Y"; setTextColor(mute); textSize = 13f; gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { leftMargin = dp(14); rightMargin = dp(8) } })
            val yEt = numberEditText(AppState.clickY, dp(80))
            posRow.addView(yEt)
            posCard.addView(posRow)
            xEt.setOnEditorActionListener { _, _, _ -> xEt.text.toString().toFloatOrNull()?.let { AutoClickerAccessibilityService.clickX = it; AppState.clickX = xEt.text.toString() }; false }
            yEt.setOnEditorActionListener { _, _, _ -> yEt.text.toString().toFloatOrNull()?.let { AutoClickerAccessibilityService.clickY = it; AppState.clickY = yEt.text.toString() }; false }
            posCard.addView(TextView(ctx).apply {
                text = Lang.get("settings_drag")
                setTextColor(mute); textSize = 11f
            })
            content.addView(posCard)
        }

        scrollContent.addView(content)
        card.addView(scrollContent)

        // Swipe-to-dismiss on card
        card.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    dragStartX = event.rawX
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - dragStartX
                    if (dx > 0) card.translationX = dx * 0.5f
                    true
                }
                MotionEvent.ACTION_UP -> {
                    val dx = event.rawX - dragStartX
                    if (dx > dp(80).toFloat()) {
                        card.animate().translationX(card.width.toFloat()).alpha(0f).setDuration(200)
                            .withEndAction { dismissModal(modalRoot) }.start()
                    } else {
                        card.animate().translationX(0f).alpha(1f).setDuration(200).start()
                    }
                    true
                }
                else -> false
            }
        }

        // Center card in backdrop
        val cardLp = FrameLayout.LayoutParams(cardW, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.CENTER
        }
        modalRoot.addView(card, cardLp)

        // ── Window params ──
        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else WindowManager.LayoutParams.TYPE_SYSTEM_ALERT

        val modalParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            x = 0; y = 0
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        }

        windowManager.addView(modalRoot, modalParams)

        // ── Entry animation ──
        card.alpha = 0f; card.scaleX = 0.92f; card.scaleY = 0.92f
        card.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(200).start()
    }

    private fun dismissModal(view: ViewGroup) {
        modalActive = false
        try { windowManager.removeView(view) } catch (_: Exception) {}
        rootView?.visibility = View.VISIBLE
    }

    // ── Settings helpers ──

    private fun settingsLabel(text: String): TextView = TextView(this).apply {
        this.text = text.uppercase()
        setTextColor(mute); textSize = 10f; typeface = Typeface.DEFAULT_BOLD
        letterSpacing = 0.16f
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(8) }
    }

    private fun stopRow(label: String, checked: Boolean, onClick: () -> Unit): LinearLayout {
        val ctx = this
        return LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setPadding(dp(8), dp(10), dp(8), dp(10))
            if (checked) background = pillBg(c(0xC9, 0xF5, 0x5C, 30), dp(12), null)
            setOnClickListener { onClick() }
            addView(RadioButton(ctx).apply {
                isChecked = checked
                isEnabled = false
                buttonTintList = ColorStateList.valueOf(volt)
            })
            addView(TextView(ctx).apply { text = label; setTextColor(ink); textSize = 14f; gravity = Gravity.CENTER_VERTICAL })
        }
    }

    private fun unitToggleBtn(text: String, onClick: (TextView) -> Unit): TextView = TextView(this).apply {
        this.text = text
        setTextColor(onVolt); textSize = 13f; gravity = Gravity.CENTER
        typeface = Typeface.DEFAULT_BOLD
        layoutParams = LinearLayout.LayoutParams(dp(42), dp(34))
        background = pillBg(volt, dp(10), null)
        setOnClickListener { onClick(this) }
    }

    private fun numberEditText(default: String, width: Int): EditText = EditText(this).apply {
        setText(default)
        setTextColor(ink); textSize = 15f; gravity = Gravity.CENTER
        typeface = Typeface.MONOSPACE
        inputType = InputType.TYPE_CLASS_NUMBER
        background = pillBg(graphiteHi, dp(10), hairline)
        layoutParams = LinearLayout.LayoutParams(width, dp(38)).apply { rightMargin = dp(4); gravity = Gravity.CENTER_VERTICAL }
    }

    // ──────────────────────────────────────────────
    //  View builders
    // ──────────────────────────────────────────────

    private fun createHandle(): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(40), dp(16)).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                topMargin = dp(4)
                bottomMargin = dp(6)
            }
            background = roundedBg(c(0x4A, 0x52, 0x58, 140), dp(8))
            setOnTouchListener { _, event ->
                if (!panelDraggable) return@setOnTouchListener false
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        dragStartX = event.rawX.toInt().toFloat(); dragStartY = event.rawY.toInt().toFloat()
                        dragStartParamsX = params?.x ?: 0; dragStartParamsY = params?.y ?: 0
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = (event.rawX - dragStartX).toInt()
                        val dy = (event.rawY - dragStartY).toInt()
                        params?.let { p ->
                            p.x = (dragStartParamsX + dx).coerceAtLeast(0)
                            p.y = (dragStartParamsY + dy).coerceAtLeast(0)
                            windowManager.updateViewLayout(rootView, p)
                        }
                        true
                    }
                    MotionEvent.ACTION_UP -> true
                    else -> false
                }
            }
        }
    }

    private fun iconBtn(
        iconRes: Int,
        tint: Int,
        bgColor: Int,
        size: Int,
        radius: Int,
        desc: String,
        onClick: (() -> Unit)? = null,
    ): ImageView {
        return ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(size), dp(size)).apply {
                bottomMargin = dp(7); gravity = Gravity.CENTER_HORIZONTAL
            }
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setImageResource(iconRes)
            setColorFilter(tint)
            background = pillBg(bgColor, dp(radius), null)
            contentDescription = desc
            isClickable = true
            isFocusable = true
            if (onClick != null) setOnClickListener {
                performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                onClick()
            }
            setOnTouchListener { _, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> animate().scaleX(0.86f).scaleY(0.86f).setDuration(80).start()
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        animate().scaleX(1f).scaleY(1f).setDuration(120).start()
                    }
                }
                false
            }
        }
    }

    private fun styleIconBtn(btn: ImageView, iconRes: Int, tint: Int, bgColor: Int, radius: Int) {
        btn.setImageResource(iconRes)
        btn.setColorFilter(tint)
        btn.background = pillBg(bgColor, dp(radius), null)
    }

    // ──────────────────────────────────────────────
    //  Misc helpers
    // ──────────────────────────────────────────────

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun roundedBg(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply { setColor(color); setCornerRadius(radius.toFloat()) }
    }

    private fun pillBg(color: Int, radius: Int, stroke: Int?): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
            if (stroke != null) setStroke(dp(1), stroke)
        }
    }

    private fun surfaceBg(color: Int, radius: Int, stroke: Int): GradientDrawable =
        pillBg(color, radius, stroke)

    private fun c(r: Int, g: Int, b: Int, a: Int = 255): Int = Color.argb(a, r, g, b)

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel("overlay_channel", Lang.get("notif_channel"), NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, "overlay_channel")
            .setContentTitle(Lang.get("notif_channel"))
            .setContentText(Lang.get("notif_text"))
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .build()
    }
}
