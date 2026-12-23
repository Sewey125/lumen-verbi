package org.lumenpatrum.bubble.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import kotlin.math.min

/**
 * Quiet bottom dismiss ring displayed only while the user drags the floating bubble.
 */
class DismissTargetView(context: Context) : View(context) {

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    private val xPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = 5.5f
    }

    private var engaged = false

    fun setEngaged(isEngaged: Boolean) {
        if (engaged == isEngaged) return
        engaged = isEngaged
        val target = if (isEngaged) 1.16f else 1.0f
        animate().scaleX(target).scaleY(target).setDuration(140L).start()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width * 0.5f
        val cy = height * 0.5f
        val r = min(width, height) * 0.36f

        fillPaint.color = if (engaged) {
            Color.argb(225, 126, 50, 60)
        } else {
            Color.argb(175, 22, 29, 46)
        }
        ringPaint.color = if (engaged) {
            Color.argb(255, 223, 181, 106)
        } else {
            Color.argb(180, 235, 226, 206)
        }
        xPaint.color = Color.argb(245, 255, 250, 240)

        canvas.drawCircle(cx, cy, r, fillPaint)
        canvas.drawCircle(cx, cy, r, ringPaint)

        val d = r * 0.34f
        canvas.drawLine(cx - d, cy - d, cx + d, cy + d, xPaint)
        canvas.drawLine(cx + d, cy - d, cx - d, cy + d, xPaint)
    }
}
