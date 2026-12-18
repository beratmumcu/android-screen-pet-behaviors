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
import dev.beratmumcu.duo.Move
import dev.beratmumcu.duo.Prop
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
        layout.setOnApplyWindowInsetsListener { view, insets ->
            @Suppress("DEPRECATION")
            view.setPadding(insets.systemWindowInsetLeft, insets.systemWindowInsetTop,
                insets.systemWindowInsetRight, insets.systemWindowInsetBottom)
            insets
        }
        fun row(vararg actions: Pair<String, () -> Unit>) {
            val buttons = LinearLayout(this)
            for ((label, action) in actions) {
                buttons.addView(Button(this).apply {
                    text = label
                    isAllCaps = false
                    setOnClickListener { action() }
                }, LinearLayout.LayoutParams(0, -2, 1f))
            }
            layout.addView(buttons)
        }
        row("Play" to { stage.enter(Behavior.PLAY) }, "Dance" to { stage.enter(Behavior.DANCE) },
            "Sleep" to { stage.enter(Behavior.SLEEP) }, "Wake" to { stage.enter(Behavior.GREET) })
        row("Ball" to { stage.playTogether(Prop.BALL) }, "Leaf" to { stage.playTogether(Prop.LEAF) },
            "Cushion" to { stage.playTogether(Prop.CUSHION) })
        setContentView(layout)
    }
    override fun onResume() {
        super.onResume()
        stage.restartClock()
    }

    override fun onPause() {
        stage.pause()
        super.onPause()
    }
}

private class Stage(context: Context) : View(context) {
    private val motion = PetMotion()
    private val duo = DuoTimeline()
    private var reaction: Reaction? = null
    private var reactionStart = 0L

    private fun showReaction(behavior: Behavior, now: Long = SystemClock.uptimeMillis()) {
        reaction = Reaction.forBehavior(behavior)
        reactionStart = now
    }

    fun pause() {
        cancelTogether()
        reaction = null
    }

    private fun reducedMotion() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
        !ValueAnimator.areAnimatorsEnabled()

    fun enter(behavior: Behavior) {
        duo.stop()
        motion.enter(behavior)
        showReaction(behavior)
        restartClock()
    }

    fun playTogether(prop: Prop) {
        val reduceMotion = reducedMotion()
        reaction = null
        touching = false
        dragging = false
        duo.play(prop, reduceMotion)
        restartClock()
    }

    fun cancelTogether() {
        if (duo.running) enter(Behavior.IDLE)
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

    init { isClickable = true; contentDescription = "Pet stage. Tap to hop or cancel a duet." }

    override fun performClick(): Boolean {
        super.performClick()
        if (duo.running) cancelTogether() else enter(Behavior.TAP)
        return true
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (duo.running) {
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
        if (duo.running) {
            duo.advance((seconds * 1000).toLong())
            if (duo.running) {
                drawTogether(canvas)
                postInvalidateOnAnimation()
                return
            }
            motion.enter(Behavior.IDLE)
        }
        val before = motion.state
        if (!touching) motion.advance(seconds)
        if (motion.state != before) showReaction(motion.state, now)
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
        val cue = reaction
        val progress = cue?.let { reactionProgress(it, reactionStart, now) }
        if (cue != null && progress != null && !touching) {
            canvas.save()
            canvas.translate(x - radius, y - 2 * radius)
            canvas.scale(radius / 24f, radius / 24f)
            drawReaction(canvas, pen, cue, progress, reducedMotion())
            canvas.restore()
        }
        if (!touching && (motion.state != Behavior.SLEEP || progress != null)) postInvalidateOnAnimation()
    }

    private fun drawTogether(canvas: Canvas) {
        val ground = height * .55f
        val r = radius
        val x = radius + travel * duo.position
        val y = ground + r * (.65f - duo.lift)
        when (duo.prop) {
            Prop.BALL -> {
                pen.color = 0xffbf571a.toInt()
                canvas.drawCircle(x, y, r * .28f, pen)
            }
            Prop.LEAF -> {
                canvas.save()
                canvas.rotate(-35f + 75f * duo.progress, x, y)
                pen.color = 0xff358453.toInt()
                canvas.drawOval(x - r * .45f, y - r * .2f, x + r * .45f, y + r * .2f, pen)
                pen.color = 0xffd8f2ae.toInt()
                pen.strokeWidth = density
                canvas.drawLine(x - r * .38f, y, x + r * .26f, y, pen)
                canvas.restore()
            }
            Prop.CUSHION -> {
                pen.color = 0xffb24762.toInt()
                canvas.drawRoundRect(width * .15f, ground + r * .55f, width * .85f,
                    ground + r * 1.3f, r, r, pen)
            }
            Prop.NONE -> Unit
        }
        drawActor(canvas, radius + travel * .22f, ground, 1, 0xff265b67.toInt(), duo.first)
        drawActor(canvas, radius + travel * .78f, ground, -1, 0xff674d87.toInt(), duo.second)
        pen.color = 0xff202020.toInt()
        pen.textSize = 16f * density
        canvas.drawText(duo.first.name + "  /  " + duo.second.name, 16f * density, height * .22f, pen)
    }

    private fun drawActor(canvas: Canvas, x: Float, y: Float, direction: Int, color: Int, move: Move) {
        val wave = sin(duo.progress * Math.PI).toFloat()
        val lift = when (move) {
            Move.PASS -> .55f * wave
            Move.CATCH -> .25f * wave
            Move.CELEBRATE -> .65f * wave
            Move.GREET -> if (duo.reduced) 0f else .15f * wave
            else -> 0f
        }
        canvas.save()
        canvas.translate(x, y - lift * radius)
        if (move == Move.REST) canvas.scale(1.1f, .7f)
        pen.color = color
        canvas.drawCircle(0f, 0f, radius, pen)
        pen.color = -1
        val eye = direction * radius * .45f
        if (move == Move.REST) {
            pen.strokeWidth = 2 * density
            canvas.drawLine(eye - radius * .16f, 0f, eye + radius * .16f, 0f, pen)
        } else {
            canvas.drawCircle(eye, -radius * .25f, radius * .12f, pen)
        }
        canvas.restore()
    }
}
