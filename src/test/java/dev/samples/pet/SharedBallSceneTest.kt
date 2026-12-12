package dev.samples.pet

import org.junit.Assert.*
import org.junit.Test

class SharedBallSceneTest {
    @Test fun passesOneBallOutAndBack() {
        val scene = SharedBallScene(false)
        assertEquals(PassPhase.PREPARE, scene.advance(0f)?.phase)
        val pass = requireNotNull(scene.advance(.8f))
        assertEquals(PassPhase.OUTBOUND, pass.phase)
        assertTrue(pass.ballX!! in .34f..0.66f)
        assertTrue(pass.ballLift > 0f)
        val receive = requireNotNull(scene.advance(.5f))
        assertEquals(PassPhase.RECEIVE, receive.phase)
        assertEquals(.66f, receive.ballX!!, .001f)
        val returned = requireNotNull(scene.advance(.6f))
        assertEquals(PassPhase.RETURN, returned.phase)
        assertTrue(returned.ballX!! < receive.ballX!!)
        assertNull(requireNotNull(scene.advance(.55f)).ballX)
        assertNull(scene.advance(.5f))
    }

    @Test fun reducedMotionGreetsWithoutShowingTheBall() {
        val scene = SharedBallScene(true)
        assertEquals(PassFrame(PassPhase.GREET, null), scene.advance(0f))
        assertNull(scene.advance(1.1f))
    }
}
