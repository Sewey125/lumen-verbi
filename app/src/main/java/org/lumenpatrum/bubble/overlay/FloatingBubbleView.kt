package org.lumenpatrum.bubble.overlay

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import kotlin.math.min

/**
 * Custom Canvas view representing the luminous floating pearl bubble on screen.
 * Designed with subtle iridescent depth, warm sanctuary gold halo, and a quiet
 * breathing glow so it sits gently on any screen without visual clutter.
 */
class FloatingBubbleView(context: Context) : View(context) {

    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val spherePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val innerRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val specularPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(215, 255, 255, 255)
    }
    private val crossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        color = Color.argb(230, 30, 42, 68)
    }
    private val gleamDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(190, 223, 181, 106)
    }

    private val ovalRect = RectF()
    private var breathPhase: Float = 0f
    private var baseOpacity: Float = 0.92f
    private var lastRadius: Float = -1f
    private var lastCx: Float = -1f
    private var lastCy: Float = -1f

    private var breathAnimator: ValueAnimator? = null

    init {
        isClickable = true
        isFocusable = true
        contentDescription = "Lumen Verbi floating pearl. Touch to open the Catholic Bible, CCC, and Church Fathers."
    }

    fun setBubbleOpacity(opacity: Float) {
        baseOpacity = opacity.coerceIn(0.45f, 1.0f)
        alpha = baseOpacity
        invalidate()
    }

    fun setPressedVisual(pressed: Boolean) {
        val target = if (pressed) 0.90f else 1.0f
        animate()
            .scaleX(target)
            .scaleY(target)
            .setDuration(if (pressed) 90L else 180L)
            .start()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        startBreathing()
    }

    override fun onDetachedFromWindow() {
        breathAnimator?.cancel()
        breathAnimator = null
        super.onDetachedFromWindow()
    }

    private fun startBreathing() {
        if (breathAnimator != null) return
        breathAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 3800L
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener { anim ->
                breathPhase = anim.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width * 0.5f
        val cy = height * 0.5f
        val maxR = min(width, height) * 0.5f
        val sphereR = maxR * 0.72f
        val haloR = sphereR + maxR * (0.14f + 0.10f * breathPhase)

        // Rebuild shaders only when geometry changes to avoid per-frame allocations
        if (sphereR != lastRadius || cx != lastCx || cy != lastCy) {
            lastRadius = sphereR
            lastCx = cx
            lastCy = cy

            spherePaint.shader = RadialGradient(
                cx - sphereR * 0.28f,
                cy - sphereR * 0.30f,
                sphereR * 1.38f,
                intArrayOf(
                    Color.argb(248, 255, 253, 248),
                    Color.argb(232, 246, 234, 208),
                    Color.argb(226, 208, 187, 152),
                    Color.argb(228, 146, 134, 156)
                ),
                floatArrayOf(0f, 0.45f, 0.80f, 1f),
                Shader.TileMode.CLAMP
            )

            shadowPaint.shader = RadialGradient(
                cx,
                cy + sphereR * 0.12f,
                sphereR * 1.24f,
                intArrayOf(
                    Color.argb(95, 14, 19, 32),
                    Color.argb(40, 14, 19, 32),
                    Color.argb(0, 14, 19, 32)
                ),
                floatArrayOf(0f, 0.65f, 1f),
                Shader.TileMode.CLAMP
            )
        }

        // Soft grounding shadow
        canvas.drawCircle(cx, cy + sphereR * 0.08f, sphereR * 1.22f, shadowPaint)

        // Breathing luminous golden halo
        haloPaint.shader = RadialGradient(
            cx,
            cy,
            haloR,
            intArrayOf(
                Color.argb((75 + 45 * breathPhase).toInt(), 223, 181, 106),
                Color.argb((26 + 22 * breathPhase).toInt(), 255, 247, 224),
                Color.argb(0, 223, 181, 106)
            ),
            floatArrayOf(0.45f, 0.78f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, haloR, haloPaint)

        // Main pearl glass sphere
        canvas.drawCircle(cx, cy, sphereR, spherePaint)

        // Delicate gold rim
        rimPaint.strokeWidth = maxOf(1.6f, sphereR * 0.055f)
        rimPaint.color = Color.argb((170 + 45 * breathPhase).toInt(), 198, 151, 73)
        canvas.drawCircle(cx, cy, sphereR - rimPaint.strokeWidth * 0.5f, rimPaint)

        // Subtle inner pearl horizon ring (hinting at layers inside!)
        innerRingPaint.strokeWidth = maxOf(1.0f, sphereR * 0.03f)
        innerRingPaint.color = Color.argb(90, 255, 255, 255)
        canvas.drawCircle(cx, cy, sphereR * 0.80f, innerRingPaint)

        // Tiny delicate cross emblem at the heart of the pearl
        val crossStroke = maxOf(2.4f, sphereR * 0.082f)
        crossPaint.strokeWidth = crossStroke
        val crossTop = cy - sphereR * 0.36f
        val crossBottom = cy + sphereR * 0.38f
        val crossArmY = cy - sphereR * 0.10f
        val crossHalfArm = sphereR * 0.24f
        canvas.drawLine(cx, crossTop, cx, crossBottom, crossPaint)
        canvas.drawLine(cx - crossHalfArm, crossArmY, cx + crossHalfArm, crossArmY, crossPaint)

        // Subtle gold star-dot at the upper highlight
        canvas.drawCircle(
            cx + sphereR * 0.36f,
            cy - sphereR * 0.34f,
            sphereR * (0.055f + 0.02f * breathPhase),
            gleamDotPaint
        )

        // Soft curved glass specular reflection
        canvas.save()
        canvas.rotate(-32f, cx - sphereR * 0.32f, cy - sphereR * 0.38f)
        ovalRect.set(
            cx - sphereR * 0.54f,
            cy - sphereR * 0.50f,
            cx - sphereR * 0.10f,
            cy - sphereR * 0.26f
        )
        canvas.drawOval(ovalRect, specularPaint)
        canvas.restore()
    }
}
