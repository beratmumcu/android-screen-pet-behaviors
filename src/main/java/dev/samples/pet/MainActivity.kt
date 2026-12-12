package dev.samples.pet

import android.animation.ValueAnimator
import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.view.MotionEvent
import android.view.ViewConfiguration
import kotlin.math.abs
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
        for ((label, state) in listOf("Play" to Behavior.PLAY, "Dance" to Behavior.DANCE, "Sleep" to Behavior.SLEEP, "Wake" to Behavior.GREET)) {
            layout.addView(Button(this).apply {
                text = label
                setOnClickListener { stage.enter(state) }
            })
        }
        layout.addView(Button(this).apply {
            text = "Play together"
            setOnClickListener { stage.playTogether() }
        })
        setContentView(layout)
    }
    override fun onResume() {
        super.onResume()
        stage.restartClock()
    }

    override fun onPause() {
        stage.cancelTogether()
        super.onPause()
    }
}

private class Stage(context: Context) : View(context) {
    private val motion = PetMotion()
    private var sharedScene: SharedBallScene? = null

    fun enter(behavior: Behavior) {
        sharedScene = null
        motion.enter(behavior)
        restartClock()
    }

    fun playTogether() {
        val reduceMotion = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !ValueAnimator.areAnimatorsEnabled()
        sharedScene = SharedBallScene(reduceMotion)
        restartClock()
    }

    fun cancelTogether() {
        if (sharedScene != null) enter(Behavior.IDLE)
    }
    private val pen = Paint(Paint.ANTI_ALIAS_FLAG)
    private val density = resources.displayMetrics.density
    private var previous = 0L
    private val radius get() = 20f * density
    private val travel get() = (width - 2 * radius).coerceAtLeast(1f)
    private var downX = 0f
    private var downPosition = 0f
    private var dragging = false
    private var touching = false
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop

    init { isClickable = true }

    override fun performClick(): Boolean {
        super.performClick()
        if (sharedScene != null) cancelTogether() else enter(Behavior.TAP)
        return true
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (sharedScene != null) {
            if (event.actionMasked == MotionEvent.ACTION_UP) performClick()
            return true
        }
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val x = radius + motion.position * travel
                if (abs(event.x - x) > radius * 2 || abs(event.y - height * 0.55f) > radius * 2) return false
                downX = event.x
                downPosition = motion.position
                dragging = false
                touching = true
            }
            MotionEvent.ACTION_MOVE -> {
                val delta = event.x - downX
                if (dragging || abs(delta) > touchSlop) {
                    dragging = true
                    motion.enter(Behavior.DRAG)
                    motion.moveTo(downPosition + delta / travel)
                    invalidate()
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                touching = false
                if (event.actionMasked == MotionEvent.ACTION_UP && !dragging) {
                    return performClick()
                }
                motion.enter(if (dragging) Behavior.DROP else Behavior.IDLE)
                restartClock()
            }
        }
        return true
    }

    fun restartClock() {
        previous = SystemClock.uptimeMillis()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val now = SystemClock.uptimeMillis()
        val seconds = ((now - previous) / 1000f).coerceIn(0f, 0.08f)
        previous = now
        val scene = sharedScene
        if (scene != null) {
            val frame = scene.advance(seconds)
            if (frame != null) {
                drawTogether(canvas, frame)
                postInvalidateOnAnimation()
                return
            }
            sharedScene = null
            motion.enter(Behavior.IDLE)
        }
        if (!touching) motion.advance(seconds)
        val x = radius + motion.position * travel
        val wave = sin(now / 100.0).toFloat()
        val bounce = when (motion.state) {
            Behavior.DANCE, Behavior.PLAY -> wave * radius
            Behavior.DROP, Behavior.TAP -> -radius * 0.45f
            Behavior.DRAG -> -radius * 0.65f
            else -> 0f
        }
        val scaleY = if (motion.state == Behavior.ROUTINE) 0.8f + wave * 0.15f else 1f
        val y = height * 0.55f + bounce
        pen.color = 0xff265b67.toInt()
        canvas.save()
        canvas.scale(1f, scaleY, x, y)
        canvas.drawCircle(x, y, radius, pen)
        pen.color = -1
        canvas.drawCircle(x + motion.direction * radius * 0.45f, y - radius * 0.25f, radius * 0.12f, pen)
        canvas.restore()
        if (motion.state == Behavior.PLAY) {
            pen.color = 0xffbf571a.toInt()
            val toyX = (x + radius * (1.6f + wave)).coerceIn(radius, radius + travel)
            canvas.drawCircle(toyX, y + radius * 0.65f, radius * 0.28f, pen)
        }
        pen.color = 0xff202020.toInt()
        pen.textSize = 18f * density
        canvas.drawText(motion.state.name, 16f * density, height * 0.25f, pen)
        if (!touching && motion.state != Behavior.SLEEP) postInvalidateOnAnimation()
    }

    private fun drawTogether(canvas: Canvas, frame: PassFrame) {
        val ground = height * .55f
        val firstX = radius + travel * .26f
        val secondX = radius + travel * .74f
        val firstLift = if (frame.phase == PassPhase.OUTBOUND || frame.phase == PassPhase.GREET) radius * .22f else 0f
        val secondLift = if (frame.phase == PassPhase.RECEIVE || frame.phase == PassPhase.RETURN) radius * .22f else 0f
        drawActor(canvas, firstX, ground - firstLift, 1, 0xff265b67.toInt())
        drawActor(canvas, secondX, ground - secondLift, -1, 0xff674d87.toInt())
        frame.ballX?.let { position ->
            pen.color = 0xffbf571a.toInt()
            canvas.drawCircle(radius + travel * position, ground + radius * (.65f - frame.ballLift), radius * .28f, pen)
        }
        val caption = when (frame.phase) {
            PassPhase.PREPARE -> "Ready"
            PassPhase.OUTBOUND -> "Pass"
            PassPhase.RECEIVE -> "Receive"
            PassPhase.RETURN -> "Return"
            PassPhase.FINISH -> "Done"
            PassPhase.GREET -> "Greeting"
        }
        pen.color = 0xff202020.toInt()
        pen.textSize = 18f * density
        canvas.drawText(caption, 16f * density, height * .25f, pen)
    }

    private fun drawActor(canvas: Canvas, x: Float, y: Float, direction: Int, color: Int) {
        pen.color = color
        canvas.drawCircle(x, y, radius, pen)
        pen.color = -1
        canvas.drawCircle(x + direction * radius * .45f, y - radius * .25f, radius * .12f, pen)
    }

}
