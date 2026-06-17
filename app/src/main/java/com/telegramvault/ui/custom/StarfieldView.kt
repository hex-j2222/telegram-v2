package com.telegramvault.ui.custom

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Custom animated starfield background.
 * Draws layers of twinkling stars over a deep-space gradient.
 * Low overhead — uses only Canvas.drawCircle.
 */
class StarfieldView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    data class Star(
        var x: Float,
        var y: Float,
        val radius: Float,
        val baseAlpha: Int,
        var currentAlpha: Float,
        val twinkleDelta: Float,   // speed of brightness oscillation
        var twinkleOffset: Float,  // phase offset
        val layer: Int             // 0=far, 1=mid, 2=near
    )

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    // Star colors: mostly white, some blue-white, rare gold
    private val starColors = intArrayOf(
        0xFFFFFFFF.toInt(),
        0xFFD0E8FF.toInt(),
        0xFFA0C4FF.toInt(),
        0xFFFFEE88.toInt()   // rare gold star
    )

    private val stars = mutableListOf<Star>()
    private var initialized = false

    // Drift — very subtle parallax feel
    private var driftAngle = 0f
    private val driftSpeed = 0.0003f

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w > 0 && h > 0) generateStars(w, h)
    }

    private fun generateStars(w: Int, h: Int) {
        stars.clear()
        val rng = Random.Default

        // Layer 0 — distant, tiny, slow twinkle (120 stars)
        repeat(120) {
            stars += Star(
                x            = rng.nextFloat() * w,
                y            = rng.nextFloat() * h,
                radius       = rng.nextFloat() * 1.0f + 0.4f,
                baseAlpha    = rng.nextInt(80, 140),
                currentAlpha = rng.nextFloat(),
                twinkleDelta = rng.nextFloat() * 0.008f + 0.002f,
                twinkleOffset= rng.nextFloat() * 360f,
                layer        = 0
            )
        }
        // Layer 1 — mid-field, medium (60 stars)
        repeat(60) {
            stars += Star(
                x            = rng.nextFloat() * w,
                y            = rng.nextFloat() * h,
                radius       = rng.nextFloat() * 1.5f + 0.8f,
                baseAlpha    = rng.nextInt(100, 200),
                currentAlpha = rng.nextFloat(),
                twinkleDelta = rng.nextFloat() * 0.012f + 0.004f,
                twinkleOffset= rng.nextFloat() * 360f,
                layer        = 1
            )
        }
        // Layer 2 — bright foreground stars with glow (20 stars)
        repeat(20) {
            stars += Star(
                x            = rng.nextFloat() * w,
                y            = rng.nextFloat() * h,
                radius       = rng.nextFloat() * 2.0f + 1.2f,
                baseAlpha    = rng.nextInt(160, 255),
                currentAlpha = rng.nextFloat(),
                twinkleDelta = rng.nextFloat() * 0.016f + 0.006f,
                twinkleOffset= rng.nextFloat() * 360f,
                layer        = 2
            )
        }
        initialized = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!initialized) return

        driftAngle += driftSpeed

        for (star in stars) {
            // Oscillate alpha for twinkle effect
            star.twinkleOffset += star.twinkleDelta * 360f
            val twinkle = (sin(Math.toRadians(star.twinkleOffset.toDouble())) * 0.5 + 0.5).toFloat()
            val alpha = (star.baseAlpha * (0.5f + 0.5f * twinkle)).toInt().coerceIn(0, 255)

            // Subtle drift offset per layer
            val driftFactor = (star.layer + 1) * 0.5f
            val driftX = cos(driftAngle.toDouble()).toFloat() * driftFactor
            val driftY = sin(driftAngle.toDouble()).toFloat() * driftFactor

            val color = starColors[
                when (star.layer) {
                    2    -> if (star.radius > 2.5f) 3 else 0   // rare gold on big bright stars
                    1    -> if (star.x.toInt() % 5 == 0) 2 else 0
                    else -> 0
                }
            ]

            paint.color = (color and 0x00FFFFFF) or (alpha shl 24)

            // For bright foreground stars, draw a soft glow halo
            if (star.layer == 2 && alpha > 160) {
                paint.alpha = alpha / 6
                canvas.drawCircle(
                    star.x + driftX, star.y + driftY,
                    star.radius * 3f, paint
                )
                paint.alpha = alpha / 3
                canvas.drawCircle(
                    star.x + driftX, star.y + driftY,
                    star.radius * 2f, paint
                )
            }

            paint.alpha = alpha
            canvas.drawCircle(star.x + driftX, star.y + driftY, star.radius, paint)
        }

        // Keep animating
        postInvalidateOnAnimation()
    }
}
