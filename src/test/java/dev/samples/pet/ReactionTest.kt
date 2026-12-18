package dev.samples.pet

import org.junit.Assert.*
import org.junit.Test

class ReactionTest {
    @Test fun reactionsTrackExposedBehaviors() {
        assertEquals(Reaction.HEART, Reaction.forBehavior(Behavior.TAP))
        assertEquals(Reaction.MUSIC, Reaction.forBehavior(Behavior.DANCE))
        assertEquals(Reaction.SLEEP, Reaction.forBehavior(Behavior.SLEEP))
        assertEquals(Reaction.SPARKLE, Reaction.forBehavior(Behavior.PLAY))
        assertEquals(Reaction.ALERT, Reaction.forBehavior(Behavior.BUMP))
        assertNull(Reaction.forBehavior(Behavior.WALK))
    }

    @Test fun expiredReactionsDoNotKeepTheAnimatorAlive() {
        assertNull(reactionProgress(Reaction.SLEEP, 10, 9))
        assertEquals(0f, reactionProgress(Reaction.SLEEP, 10, 10)!!, 0f)
        assertEquals(0.5f, reactionProgress(Reaction.SLEEP, 10, 710)!!, 0f)
        assertNull(reactionProgress(Reaction.SLEEP, 10, 1410))
    }
}
