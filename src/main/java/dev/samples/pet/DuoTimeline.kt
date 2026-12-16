package dev.samples.pet

import dev.beratmumcu.duo.*
import kotlin.math.sin

/** Canvas adapter. The engine owns the script; this class interpolates one step at a time. */
internal class DuoTimeline : Stage {
    private val player = DuoPlayer(this)
    val running get() = player.running
    var prop = Prop.NONE
        private set
    var first = Move.READY
        private set
    var second = Move.READY
        private set
    var reduced = false
        private set
    var progress = 0f
        private set
    private var start = .5f
    private var end = .5f
    private var remaining = 0L
    private var duration = 1L
    private var callback: (() -> Unit)? = null
    val position get() = start + (end - start) * progress
    val lift get() = if (start == end) 0f else {
        val arc = sin(progress * Math.PI).toFloat()
        if (prop == Prop.LEAF) arc * (1.6f + .25f * sin(progress * 12f)) else arc
    }

    fun play(item: Prop, reduceMotion: Boolean) {
        val scene = if (item.travels) Scene.exchange(item) else Scene.rest().copy(prop = item)
        reduced = reduceMotion
        player.play(scene, reducedMotion = reduced)
    }

    fun stop() = player.stop()

    private fun at(slot: Slot?) = when (slot) {
        Slot.FIRST -> .36f
        Slot.SECOND -> .64f
        null -> .5f
    }

    override fun show(prop: Prop, owner: Slot?): Boolean {
        this.prop = prop
        end = at(owner)
        return true
    }

    override fun pose(slot: Slot, move: Move) {
        if (slot == Slot.FIRST) first = move else second = move
    }

    override fun waitFor(ms: Long, done: () -> Unit) {
        start = end
        progress = 0f
        duration = ms
        remaining = ms
        callback = done
    }

    override fun flyTo(target: Slot, ms: Long, arrived: () -> Unit) {
        waitFor(ms, arrived)
        end = at(target)
    }

    fun advance(ms: Long) {
        var left = ms
        while (left > 0 && running) {
            val elapsed = minOf(left, remaining)
            remaining -= elapsed
            left -= elapsed
            progress = 1f - remaining.toFloat() / duration
            if (remaining == 0L) {
                val complete = checkNotNull(callback)
                callback = null
                complete()
            }
        }
    }

    override fun clear() {
        callback = null
        prop = Prop.NONE
        start = .5f
        end = .5f
    }
}
