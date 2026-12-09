package com.music.spotui.data.preferences

import org.junit.Assert.assertEquals
import org.junit.Test

/** The Spotify songs' fade: they cannot be mixed, so the length setting decides it. */
class TransitionPrefTest {
    @Test fun spotifyFadeFollowsTheCrossfadeLength() {
        // Nothing set: 6 s rather than the fixed 3 s it was, so the change of song is not abrupt.
        assertEquals(6, TransitionPref.spotifyFadeSeconds(0, autoMix = true))
        // The listener's length, up to the slider's end.
        assertEquals(9, TransitionPref.spotifyFadeSeconds(9, autoMix = true))
        assertEquals(12, TransitionPref.spotifyFadeSeconds(12, autoMix = true))
    }

    @Test fun autoMixOffKeepsTheCrossfadeAsItWas() {
        // No AutoMix: the crossfade is the whole transition, so 0 stays off.
        assertEquals(0, TransitionPref.spotifyFadeSeconds(0, autoMix = false))
        assertEquals(9, TransitionPref.spotifyFadeSeconds(9, autoMix = false))
    }

    @Test fun neverOverTheSlidersEnd() {
        assertEquals(12, TransitionPref.spotifyFadeSeconds(90, autoMix = true))
    }
}
