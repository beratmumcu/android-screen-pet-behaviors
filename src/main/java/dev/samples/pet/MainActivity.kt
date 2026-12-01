package dev.samples.pet

import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import kotlin.math.sin

class MainActivity : Activity() {
    private lateinit var stage: Stage
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        stage = Stage(this)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        layout.addView(stage, LinearLayout.LayoutParams(-1, 0, 1f))
        for ((label, state) in listOf("Dance" to Behavior.DANCE, "Sleep" to Behavior.SLEEP, "Wake" to Behavior.GREET)) {
            layout.addView(Button(this).apply {
                text = label
                setOnClickListener { stage.motion.enter(state); stage.restartClock() }
            })
        }
        setContentView(layout)
    }
    override fun onResume() { super.onResume(); stage.restartClock() }
}

private class Stage(context: Context) : View(context) {
    val motion = PetMotion()
    private val pen = Paint(Paint.ANTI_ALIAS_FLAG)
    private val density = resources.displayMetrics.density
    private var previous = 0L

    fun restartClock() {
        previous = SystemClock.uptimeMillis()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val now = SystemClock.uptimeMillis()
        motion.advance(((now - previous) / 1000f).coerceIn(0f, 0.08f))
        previous = now
        val radius = 20f * density
        val x = radius + motion.position * (width - 2 * radius).coerceAtLeast(0f)
        val bounce = if (motion.state == Behavior.DANCE) sin(now / 100.0).toFloat() * radius else 0f
        val y = height * 0.55f + bounce
        pen.color = 0xff265b67.toInt()
        canvas.drawCircle(x, y, radius, pen)
        pen.color = -1
        canvas.drawCircle(x + motion.direction * radius * 0.45f, y - radius * 0.25f, radius * 0.12f, pen)
        pen.color = 0xff202020.toInt()
        pen.textSize = 18f * density
        canvas.drawText(motion.state.name, 16f * density, height * 0.25f, pen)
        if (motion.state != Behavior.SLEEP) postInvalidateOnAnimation()
    }
}
