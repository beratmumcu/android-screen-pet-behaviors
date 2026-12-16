package dev.samples.pet

import dev.beratmumcu.duo.*
import org.junit.Assert.*
import org.junit.Test

class DuoTimelineTest {
    @Test fun ballAndLeafReachTheReceiverBeforeTheCatch() {
        for ((prop, ms) in listOf(Prop.BALL to 750L, Prop.LEAF to 1100L)) {
            val stage = DuoTimeline()
            stage.play(prop, false)
            stage.advance(450 + ms / 2)
            assertEquals(.5f, stage.position, .001f)
            assertTrue(stage.lift > 0)
            assertEquals(Move.READY, stage.second)
            stage.advance(ms / 2)
            assertEquals(Move.CATCH, stage.second)
            assertEquals(.64f, stage.position, .001f)
            stage.advance(350 + ms)
            assertEquals(Move.CATCH, stage.first)
            stage.advance(600)
            assertFalse(stage.running)
            assertEquals(Prop.NONE, stage.prop)
        }
    }

    @Test fun cushionRestsInPlaceAndCanBeCancelled() {
        val stage = DuoTimeline()
        stage.play(Prop.CUSHION, false)
        stage.advance(850)
        assertEquals(Move.REST, stage.first)
        assertEquals(Move.REST, stage.second)
        assertEquals(.5f, stage.position, .001f)
        stage.stop()
        stage.advance(5000)
        assertEquals(Prop.NONE, stage.prop)
    }

    @Test fun reducedReplayDropsOldFlight() {
        val stage = DuoTimeline()
        stage.play(Prop.LEAF, false)
        stage.advance(900)
        stage.play(Prop.BALL, true)
        assertEquals(Prop.NONE, stage.prop)
        assertEquals(Move.GREET, stage.first)
        stage.advance(1200)
        assertFalse(stage.running)
    }
}
