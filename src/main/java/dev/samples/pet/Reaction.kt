package dev.samples.pet

internal enum class Reaction(val durationMs: Long) {
    HEART(1000), MUSIC(1400), SLEEP(1400), SPARKLE(1100), ALERT(900);

    companion object {
        fun forBehavior(behavior: Behavior): Reaction? = when (behavior) {
            Behavior.TAP, Behavior.GREET -> HEART
            Behavior.DANCE -> MUSIC
            Behavior.SLEEP -> SLEEP
            Behavior.PLAY, Behavior.ROUTINE -> SPARKLE
            Behavior.BUMP -> ALERT
            else -> null
        }
    }
}

internal fun reactionProgress(reaction: Reaction, startedMs: Long, nowMs: Long): Float? {
    val elapsed = nowMs - startedMs
    return if (elapsed in 0 until reaction.durationMs) elapsed.toFloat() / reaction.durationMs else null
}
