package org.lumenpatrum.bubble.overlay

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.lumenpatrum.bubble.BubbleRevealActivity
import org.lumenpatrum.bubble.MainActivity
import org.lumenpatrum.bubble.R
import org.lumenpatrum.bubble.data.BubblePreferences
import kotlin.math.hypot

/**
 * Foreground overlay service that floats the pearl comfort bubble on screen.
 * - Single tap: opens BubbleRevealActivity expanding from the bubble's coordinates.
 * - Drag: moves smoothly across the screen and snaps softly to left/right edges.
 * - Drag to bottom X halo: dismisses and stops the floating bubble.
 * - Long press: opens the full Lumen Verbi sanctuary home screen.
 */
class FloatingBubbleService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var prefs: BubblePreferences
    private lateinit var bubbleView: FloatingBubbleView
    private lateinit var bubbleParams: WindowManager.LayoutParams

    private var dismissView: DismissTargetView? = null
    private var dismissParams: WindowManager.LayoutParams? = null
    private var bubbleAdded = false
    private var dismissAdded = false

    private var snapAnimator: ValueAnimator? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var longPressRunnable: Runnable? = null

    private var touchSlop = 0
    private var bubblePx = 0
    private var dismissPx = 0
    private var marginPx = 0

    private var screenW = 0
    private var screenH = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        prefs = BubblePreferences(this)
        touchSlop = ViewConfiguration.get(this).scaledTouchSlop
        marginPx = dpToPx(6)
        dismissPx = dpToPx(78)

        createNotificationChannel()
        startForegroundSafely()

        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }

        updateScreenMetrics()
        bubblePx = calculateBubbleWindowPx()
        addBubbleWindow()
        _isRunning.value = true
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_REFRESH_APPEARANCE -> {
                applyAppearance()
                return START_STICKY
            }
            else -> {
                if (!Settings.canDrawOverlays(this)) {
                    stopSelf()
                    return START_NOT_STICKY
                }
                if (!bubbleAdded) {
                    updateScreenMetrics()
                    bubblePx = calculateBubbleWindowPx()
                    addBubbleWindow()
                }
                _isRunning.value = true
            }
        }
        return START_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (!bubbleAdded) return
        updateScreenMetrics()
        val snappedX = if (prefs.isBubbleOnRight()) {
            screenW - bubblePx - marginPx
        } else {
            marginPx
        }
        bubbleParams.x = snappedX
        bubbleParams.y = bubbleParams.y.coerceIn(dpToPx(64), (screenH - bubblePx - dpToPx(80)).coerceAtLeast(dpToPx(64)))
        runCatching { windowManager.updateViewLayout(bubbleView, bubbleParams) }
        prefs.saveBubblePosition(bubbleParams.x, bubbleParams.y, prefs.isBubbleOnRight())
    }

    override fun onDestroy() {
        cancelLongPress()
        snapAnimator?.cancel()
        removeDismissWindow()
        if (bubbleAdded) {
            runCatching { windowManager.removeView(bubbleView) }
            bubbleAdded = false
        }
        _isRunning.value = false
        super.onDestroy()
    }

    private fun startForegroundSafely() {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun createNotificationChannel() {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notif_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.notif_channel_desc)
            setShowBadge(false)
            enableLights(false)
            enableVibration(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPi = PendingIntent.getActivity(
            this,
            10,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, FloatingBubbleService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPi = PendingIntent.getService(
            this,
            11,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notif_pearl)
            .setContentTitle(getString(R.string.notif_title))
            .setContentText(getString(R.string.notif_text))
            .setContentIntent(openPi)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(0, getString(R.string.notif_action_open), openPi)
            .addAction(0, getString(R.string.notif_action_hide), stopPi)
            .build()
    }

    private fun calculateBubbleWindowPx(): Int {
        // Extra halo breathing margin around the core sphere
        return dpToPx(prefs.getBubbleSize().dp + 24)
    }

    @Suppress("DEPRECATION")
    private fun updateScreenMetrics() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = windowManager.currentWindowMetrics.bounds
            screenW = bounds.width()
            screenH = bounds.height()
        } else {
            val metrics = DisplayMetrics()
            windowManager.defaultDisplay.getRealMetrics(metrics)
            screenW = metrics.widthPixels
            screenH = metrics.heightPixels
        }
    }

    private fun addBubbleWindow() {
        bubbleView = FloatingBubbleView(this)
        bubbleView.setBubbleOpacity(prefs.getBubbleOpacity())

        val onRight = prefs.isBubbleOnRight()
        val initialX = if (onRight) screenW - bubblePx - marginPx else marginPx
        val defaultY = (screenH * 0.34f).toInt()
        val initialY = prefs.getBubbleY(defaultY)
            .coerceIn(dpToPx(64), (screenH - bubblePx - dpToPx(90)).coerceAtLeast(dpToPx(64)))

        bubbleParams = WindowManager.LayoutParams(
            bubblePx,
            bubblePx,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = initialX
            y = initialY
        }

        attachTouchHandler()
        windowManager.addView(bubbleView, bubbleParams)
        bubbleAdded = true
    }

    private fun applyAppearance() {
        if (!bubbleAdded) return
        updateScreenMetrics()
        bubblePx = calculateBubbleWindowPx()
        bubbleParams.width = bubblePx
        bubbleParams.height = bubblePx
        bubbleParams.x = if (prefs.isBubbleOnRight()) {
            screenW - bubblePx - marginPx
        } else {
            marginPx
        }
        bubbleParams.y = bubbleParams.y.coerceIn(dpToPx(64), (screenH - bubblePx - dpToPx(90)).coerceAtLeast(dpToPx(64)))
        bubbleView.setBubbleOpacity(prefs.getBubbleOpacity())
        runCatching { windowManager.updateViewLayout(bubbleView, bubbleParams) }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun attachTouchHandler() {
        var initialX = 0
        var initialY = 0
        var downRawX = 0f
        var downRawY = 0f
        var dragging = false
        var longPressed = false
        var overDismiss = false

        bubbleView.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    snapAnimator?.cancel()
                    initialX = bubbleParams.x
                    initialY = bubbleParams.y
                    downRawX = event.rawX
                    downRawY = event.rawY
                    dragging = false
                    longPressed = false
                    overDismiss = false
                    bubbleView.setPressedVisual(true)

                    longPressRunnable = Runnable {
                        if (!dragging) {
                            longPressed = true
                            bubbleView.setPressedVisual(false)
                            gentleHaptic(strong = true)
                            openSanctuaryHome()
                        }
                    }
                    mainHandler.postDelayed(longPressRunnable!!, ViewConfiguration.getLongPressTimeout().toLong())
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - downRawX
                    val dy = event.rawY - downRawY
                    if (!dragging && hypot(dx, dy) > touchSlop) {
                        dragging = true
                        cancelLongPress()
                        showDismissWindow()
                    }
                    if (dragging) {
                        val minY = dpToPx(44)
                        val maxY = (screenH - bubblePx - dpToPx(36)).coerceAtLeast(minY)
                        bubbleParams.x = (initialX + dx.toInt()).coerceIn(-bubblePx / 4, screenW - bubblePx * 3 / 4)
                        bubbleParams.y = (initialY + dy.toInt()).coerceIn(minY, maxY)
                        runCatching { windowManager.updateViewLayout(bubbleView, bubbleParams) }

                        val insideDismiss = isOverDismissZone(
                            bubbleParams.x + bubblePx / 2f,
                            bubbleParams.y + bubblePx / 2f
                        )
                        if (insideDismiss != overDismiss) {
                            overDismiss = insideDismiss
                            dismissView?.setEngaged(overDismiss)
                            if (overDismiss) gentleHaptic(strong = false)
                        }
                    }
                    true
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    cancelLongPress()
                    bubbleView.setPressedVisual(false)
                    if (dragging) {
                        val shouldDismiss = overDismiss
                        removeDismissWindow()
                        if (shouldDismiss) {
                            gentleHaptic(strong = true)
                            stopSelf()
                        } else {
                            snapToNearestEdge()
                        }
                    } else if (!longPressed && event.actionMasked == MotionEvent.ACTION_UP) {
                        gentleHaptic(strong = false)
                        openBubbleReveal()
                    }
                    true
                }

                else -> false
            }
        }
    }

    private fun cancelLongPress() {
        longPressRunnable?.let { mainHandler.removeCallbacks(it) }
        longPressRunnable = null
    }

    private fun showDismissWindow() {
        if (dismissAdded) return
        val target = DismissTargetView(this)
        val params = WindowManager.LayoutParams(
            dismissPx,
            dismissPx,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = (screenW - dismissPx) / 2
            y = screenH - dismissPx - dpToPx(64)
        }
        dismissView = target
        dismissParams = params
        target.alpha = 0f
        windowManager.addView(target, params)
        target.animate().alpha(1f).setDuration(150L).start()
        dismissAdded = true
    }

    private fun removeDismissWindow() {
        if (!dismissAdded) return
        val view = dismissView
        dismissView = null
        dismissParams = null
        dismissAdded = false
        if (view != null) {
            runCatching { windowManager.removeView(view) }
        }
    }

    private fun isOverDismissZone(bubbleCenterX: Float, bubbleCenterY: Float): Boolean {
        val params = dismissParams ?: return false
        val dismissCenterX = params.x + dismissPx * 0.5f
        val dismissCenterY = params.y + dismissPx * 0.5f
        val radius = dpToPx(68).toFloat()
        return hypot(bubbleCenterX - dismissCenterX, bubbleCenterY - dismissCenterY) <= radius
    }

    private fun snapToNearestEdge() {
        val startX = bubbleParams.x
        val centerX = startX + bubblePx * 0.5f
        val onRight = centerX >= screenW * 0.5f
        val endX = if (onRight) screenW - bubblePx - marginPx else marginPx

        prefs.saveBubblePosition(endX, bubbleParams.y, onRight)

        snapAnimator?.cancel()
        snapAnimator = ValueAnimator.ofInt(startX, endX).apply {
            duration = 230L
            interpolator = DecelerateInterpolator()
            addUpdateListener { anim ->
                if (!bubbleAdded) return@addUpdateListener
                bubbleParams.x = anim.animatedValue as Int
                runCatching { windowManager.updateViewLayout(bubbleView, bubbleParams) }
            }
            start()
        }
    }

    private fun openBubbleReveal() {
        val centerX = bubbleParams.x + bubblePx * 0.5f
        val centerY = bubbleParams.y + bubblePx * 0.5f
        val intent = Intent(this, BubbleRevealActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(BubbleRevealActivity.EXTRA_ORIGIN_X, centerX)
            putExtra(BubbleRevealActivity.EXTRA_ORIGIN_Y, centerY)
            putExtra(BubbleRevealActivity.EXTRA_SCREEN_W, screenW.toFloat())
            putExtra(BubbleRevealActivity.EXTRA_SCREEN_H, screenH.toFloat())
        }
        runCatching { startActivity(intent) }
    }

    private fun openSanctuaryHome() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        runCatching { startActivity(intent) }
    }

    @Suppress("DEPRECATION")
    private fun gentleHaptic(strong: Boolean) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            vibrator?.vibrate(
                VibrationEffect.createOneShot(
                    if (strong) 28L else 14L,
                    if (strong) 120 else 75
                )
            )
        }
    }

    private fun dpToPx(dp: Int): Int =
        (dp * resources.displayMetrics.density + 0.5f).toInt()

    companion object {
        const val ACTION_START = "org.lumenpatrum.bubble.action.START"
        const val ACTION_STOP = "org.lumenpatrum.bubble.action.STOP"
        const val ACTION_REFRESH_APPEARANCE = "org.lumenpatrum.bubble.action.REFRESH_APPEARANCE"

        private const val CHANNEL_ID = "lumen_patrum_bubble_channel"
        private const val NOTIFICATION_ID = 407

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        fun start(context: Context) {
            val intent = Intent(context, FloatingBubbleService::class.java).apply {
                action = ACTION_START
            }
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, FloatingBubbleService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }

        fun refreshAppearance(context: Context) {
            if (!_isRunning.value) return
            val intent = Intent(context, FloatingBubbleService::class.java).apply {
                action = ACTION_REFRESH_APPEARANCE
            }
            context.startService(intent)
        }
    }
}
