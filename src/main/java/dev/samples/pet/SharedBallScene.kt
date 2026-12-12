package dev.samples.pet

import kotlin.math.sin

internal enum class PassPhase { PREPARE, OUTBOUND, RECEIVE, RETURN, FINISH, GREET }
internal data class PassFrame(val phase: PassPhase, val ballX: Float?, val ballLift: Float = 0f)

/** One scene clock drives the shared ball and both actors' reactions. */
internal class SharedBallScene(private val reduceMotion: Boolean) {
    private var elapsed = 0f

    fun advance(seconds: Float): PassFrame? {
        elapsed += seconds.coerceAtLeast(0f)
        if (reduceMotion) return if (elapsed < 1f) PassFrame(PassPhase.GREET, null) else null
        return when {
            elapsed < .45f -> PassFrame(PassPhase.PREPARE, .34f)
            elapsed < 1.2f -> flight(PassPhase.OUTBOUND, (elapsed - .45f) / .75f)
            elapsed < 1.55f -> PassFrame(PassPhase.RECEIVE, .66f)
            elapsed < 2.3f -> flight(PassPhase.RETURN, (elapsed - 1.55f) / .75f)
            elapsed < 2.9f -> PassFrame(PassPhase.FINISH, null)
            else -> null
        }
    }

    private fun flight(phase: PassPhase, progress: Float): PassFrame {
        val t = progress.coerceIn(0f, 1f)
        val x = if (phase == PassPhase.OUTBOUND) .34f + .32f * t else .66f - .32f * t
        return PassFrame(phase, x, sin(t * Math.PI).toFloat())
    }
}
