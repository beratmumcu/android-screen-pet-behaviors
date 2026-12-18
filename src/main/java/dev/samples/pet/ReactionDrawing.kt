package dev.samples.pet

import android.graphics.Canvas
import android.graphics.Paint
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

internal fun drawReaction(canvas: Canvas, pen: Paint, emotion: Reaction, progress: Float, reducedMotion: Boolean) {
    val t = progress.coerceIn(0f, 1f)
    val alpha = if (t <= 0.70f) 255 else ((1f - (t - 0.70f) / 0.30f) * 255f).roundToInt().coerceIn(0, 255)
    if (alpha <= 0) return

    val previousColor = pen.color
    val prevAlpha = pen.alpha
    val ox = if (reducedMotion) 46f else 46f + 1.5f * sin(t * 2f * PI).toFloat()
    val oy = if (reducedMotion) 14f else 14f - 9f * t

    fun px(dx: Float, dy: Float, w: Float, h: Float, color: Int) {
        pen.color = color
        pen.alpha = alpha
        canvas.drawRect(ox + dx, oy + dy, ox + dx + w, oy + dy + h, pen)
    }

    val ink = 0xff392e38.toInt()
    when (emotion) {
        Reaction.HEART -> {
            val rose = 0xffef5d7a.toInt()
            val shine = 0xffffb8c8.toInt()
            px(1f, 0f, 2f, 1f, ink)
            px(5f, 0f, 2f, 1f, ink)
            px(0f, 1f, 8f, 3f, ink)
            px(1f, 4f, 6f, 2f, ink)
            px(2f, 6f, 4f, 1f, ink)
            px(3f, 7f, 2f, 1f, ink)
            px(1f, 1f, 2f, 3f, rose)
            px(5f, 1f, 2f, 3f, rose)
            px(3f, 2f, 2f, 3f, rose)
            px(2f, 4f, 4f, 2f, rose)
            px(3f, 6f, 2f, 1f, rose)
            px(2f, 1f, 1f, 1f, shine)
        }
        Reaction.MUSIC -> {
            val note = 0xff5a6ce6.toInt()
            val hi = 0xffb7c8ff.toInt()
            px(4f, 0f, 6f, 2f, ink)
            px(4f, 2f, 2f, 6f, ink)
            px(8f, 1f, 2f, 6f, ink)
            px(1f, 6f, 4f, 3f, ink)
            px(6f, 5f, 4f, 3f, ink)
            px(5f, 0f, 4f, 1f, note)
            px(4f, 1f, 1f, 6f, note)
            px(8f, 1f, 1f, 5f, note)
            px(2f, 7f, 2f, 1f, hi)
            px(7f, 6f, 2f, 1f, hi)
        }
        Reaction.SLEEP -> {
            val blue = 0xff7da4d8.toInt()
            val pale = 0xffd5e7ff.toInt()
            px(0f, 4f, 5f, 1f, blue)
            px(3f, 5f, 1f, 1f, blue)
            px(2f, 6f, 1f, 1f, blue)
            px(1f, 7f, 1f, 1f, blue)
            px(0f, 8f, 5f, 1f, blue)
            px(5f, 0f, 6f, 1f, pale)
            px(9f, 1f, 1f, 1f, pale)
            px(8f, 2f, 1f, 1f, pale)
            px(7f, 3f, 1f, 1f, pale)
            px(6f, 4f, 1f, 1f, pale)
            px(5f, 5f, 6f, 1f, pale)
        }
        Reaction.SPARKLE -> {
            val gold = 0xfff5cb4c.toInt()
            val cream = 0xfffff6cc.toInt()
            px(4f, 0f, 2f, 9f, gold)
            px(0f, 4f, 10f, 2f, gold)
            px(3f, 3f, 4f, 4f, gold)
            px(4f, 4f, 2f, 2f, cream)
            px(9f, 0f, 1f, 3f, cream)
            px(8f, 1f, 3f, 1f, cream)
        }
        Reaction.ALERT -> {
            val amber = 0xfff29d38.toInt()
            val bright = 0xffffdf8a.toInt()
            px(2f, 0f, 4f, 6f, ink)
            px(3f, 1f, 2f, 4f, amber)
            px(3f, 1f, 1f, 2f, bright)
            px(2f, 7f, 4f, 3f, ink)
            px(3f, 8f, 2f, 1f, amber)
        }
    }
    pen.color = previousColor
    pen.alpha = prevAlpha
}
