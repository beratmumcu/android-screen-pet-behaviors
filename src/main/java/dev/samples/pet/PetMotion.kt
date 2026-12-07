package dev.samples.pet

enum class Behavior { GREET, IDLE, WALK, BUMP, DANCE, SLEEP, TAP, DRAG, DROP, ROUTINE, PLAY }

class PetMotion {
    var state = Behavior.GREET
        private set
    var position = 0.5f
        private set
    var direction = 1
        private set
    private var elapsed = 0f

    fun enter(next: Behavior) {
        state = next
        elapsed = 0f
    }

    private var idleVisits = 0

    fun moveTo(normalizedX: Float) {
        position = normalizedX.coerceIn(0f, 1f)
    }

    fun advance(seconds: Float) {
        elapsed += seconds
        when (state) {
            Behavior.GREET -> if (elapsed >= 1.5f) enter(Behavior.IDLE)
            Behavior.IDLE -> if (elapsed >= 0.8f) {
                idleVisits++
                enter(if (idleVisits % 3 == 0) Behavior.ROUTINE else Behavior.WALK)
            }
            Behavior.WALK -> {
                position = (position + direction * 0.30f * seconds).coerceIn(0f, 1f)
                if (position == 0f || position == 1f) {
                    direction = -direction
                    enter(Behavior.BUMP)
                }
            }
            Behavior.BUMP -> if (elapsed >= 0.8f) enter(Behavior.IDLE)
            Behavior.DANCE -> if (elapsed >= 5f) enter(Behavior.IDLE)
            Behavior.TAP -> if (elapsed >= 0.55f) enter(Behavior.IDLE)
            Behavior.DROP -> if (elapsed >= 0.35f) enter(Behavior.IDLE)
            Behavior.ROUTINE -> if (elapsed >= 1.2f) enter(Behavior.IDLE)
            Behavior.PLAY -> if (elapsed >= 1.8f) enter(Behavior.IDLE)
            Behavior.SLEEP, Behavior.DRAG -> Unit
        }
    }
}
