package app.myspoti.spotify

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * The native engine's fade: the page's own ramp moves the page element, which is not where the sound
 * is when the engine plays. These are the levels that ramp walks instead.
 */
class EngineFadeTest {
    @Test fun outsideTheWindowTheLevelIsFull() {
        assertEquals(1.0, SpotifyPlayer.engineFadeGain(30_000, 6_000), 1e-9)
        assertEquals(1.0, SpotifyPlayer.engineFadeGain(6_000, 6_000), 1e-9)
        assertEquals(1.0, SpotifyPlayer.engineFadeGain(1_000, 0), 1e-9)
    }

    @Test fun theLastStepIsSilence() {
        assertEquals(0.0, SpotifyPlayer.engineFadeGain(0, 6_000), 1e-9)
    }

    @Test fun itFallsAtEveryStep() {
        val window = 6_000L
        var previous = 1.0
        for (left in window downTo 0 step 250) {
            val gain = SpotifyPlayer.engineFadeGain(left, window)
            assertTrue(gain <= previous + 1e-9, "the gain rose ${left}ms from the end: $gain after $previous")
            previous = gain
        }
        assertEquals(0.0, previous, 1e-9)
    }
}
