package app.myspoti.spotify

import app.myspoti.engine.NativeEngine
import app.myspoti.spotify.bridge.AdSchedule
import app.myspoti.spotify.bridge.Bridge
import app.myspoti.spotify.bridge.BridgeHost
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.concurrent.CopyOnWriteArrayList

/**
 * The account's songs while the native engine plays them: the page's own crossfade moves the page
 * element, which is not where the sound is then, so the player fades the engine's gain instead.
 */
class EngineCrossfadeTest {
    private class FakeHost : BridgeHost {
        override val messages = MutableSharedFlow<String>(extraBufferCapacity = 64)
        val calls = CopyOnWriteArrayList<String>()

        override suspend fun evaluate(script: String) {
            val m = Regex("""Myspoti\.call\((\d+), "([^"]+)", (.*)\)\.catch""", RegexOption.DOT_MATCHES_ALL).find(script) ?: return
            val method = m.groupValues[2]
            calls += method
            // The page plays (active, not paused): the engine is not "another device" here.
            val value = if (method == "media.state") """{"paused":false,"muted":false,"level":1,"own":1,"time":10,"active":true}""" else "null"
            messages.emit("""{"type":"result","id":${m.groupValues[1]},"ok":true,"value":$value}""")
        }

        suspend fun post(json: String) = messages.emit(json)
    }

    private class FakeEngine : AccountAudio {
        override var on = true
        override val deviceId = "engine"
        override val now = MutableStateFlow<NativeEngine.Now?>(null)
        override val holdsPlayback get() = now.value != null
        /** Every level the player has asked for, in order. */
        val gains = mutableListOf<Double>()
        override fun setGain(gain: Double) { gains += gain }
        override suspend fun play(contextUri: String, trackUri: String?, index: Int?, positionMs: Long?, order: List<String>?, shuffle: Boolean?) {}
        override suspend fun pause() {}
        override suspend fun resume() {}
        override suspend fun seek(positionMs: Long) {}
        override suspend fun next() {}
        override suspend fun previous() {}
    }

    private val time = VirtualTime()
    private lateinit var host: FakeHost
    private lateinit var bridge: Bridge
    private lateinit var player: SpotifyPlayer
    private lateinit var engine: FakeEngine

    @BeforeEach fun up() {
        AdSchedule.clear()
        host = FakeHost()
        bridge = Bridge(host, time.scope, time::now)
        player = SpotifyPlayer(bridge, time.scope)
        engine = FakeEngine()
        player.audio = engine
    }

    @AfterEach fun down() { AdSchedule.clear(); time.scope.cancel() }

    private fun song(name: String, positionMs: Long, playing: Boolean = true) = NativeEngine.Now(
        uri = "spotify:track:$name", name = name, artists = "Artist $name", album = "Album", imageUrl = null,
        durationMs = 201_000, playing = playing, positionMs = positionMs, atMs = time.now(),
        contextUri = "spotify:playlist:C", authors = emptyList(), albumUri = "spotify:album:Y",
    )

    private suspend fun pagePlaying() {
        host.post("""{"type":"ready"}""")
        time.waitFor("page ready", 2_000) { bridge.ready.value }
        host.post("""{"type":"state","state":{"track":{"kind":"track","uri":"spotify:track:A","uid":"uA","name":"A","durationMs":201000},"contextUri":"spotify:playlist:C","isPaused":false,"isBuffering":false,"positionMs":1000,"timestamp":${time.now()},"restrictions":{}}}""")
        time.waitFor("the page read", 2_000) { host.calls.contains("media.state") }
    }

    /** A few watcher ticks (virtual time), so a fade that should not run has had its chance. */
    private suspend fun aFewTicks() = delay(6_000)

    @Test fun `the engine's last seconds are faded and its level comes back at the next song`() = time.test {
        player.crossfadeSeconds = 6
        pagePlaying()
        // 4 s left of a 201 s song: inside the window.
        engine.now.value = song("A", positionMs = 197_000)
        time.waitFor("the fade to walk down", 8_000) { engine.gains.size >= 2 }
        // The fade itself: under full, falling step by step.
        val fade = engine.gains.takeWhile { it < 1.0 }
        assertTrue(fade.isNotEmpty() && fade.first() < 1.0, "the fade started under full: ${engine.gains.take(3)}")
        assertTrue(fade.zipWithNext().all { (a, b) -> b <= a + 1e-9 }, "it rose: $fade")
        // The song after it: the level is put back (never left down).
        engine.now.value = song("B", positionMs = 100)
        time.waitFor("the level back", 4_000) { engine.gains.last() >= 1.0 }
        assertEquals(1.0, engine.gains.last(), 1e-9)
    }

    @Test fun `the level is put back on the faded engine when it goes away mid-fade`() = time.test {
        player.crossfadeSeconds = 6
        pagePlaying()
        engine.now.value = song("A", positionMs = 197_000)
        time.waitFor("the fade to walk down", 8_000) { engine.gains.size >= 2 }
        // The engine drops out of the player's sight (a dealer drop, a reload, another device): the
        // level must go back on the engine it was moved on, not on whichever one is current.
        engine.now.value = null
        time.waitFor("the level back", 8_000) { engine.gains.last() >= 1.0 }
        assertEquals(1.0, engine.gains.last(), 1e-9)
    }

    @Test fun `outside the last seconds the level is left alone`() = time.test {
        player.crossfadeSeconds = 6
        pagePlaying()
        engine.now.value = song("A", positionMs = 60_000)   // 141 s left
        aFewTicks()
        assertTrue(engine.gains.isEmpty(), "the level was moved outside the window: ${engine.gains.take(3)}")
    }

    @Test fun `no crossfade means no level of the engine is moved`() = time.test {
        player.crossfadeSeconds = 0
        pagePlaying()
        engine.now.value = song("A", positionMs = 199_000)
        aFewTicks()
        assertTrue(engine.gains.isEmpty(), "the level was moved with the crossfade off: ${engine.gains.take(3)}")
    }

    @Test fun `a paused engine song is not faded`() = time.test {
        player.crossfadeSeconds = 6
        pagePlaying()
        engine.now.value = song("A", positionMs = 199_000, playing = false)
        aFewTicks()
        assertTrue(engine.gains.isEmpty(), "a paused engine song was faded: ${engine.gains.take(3)}")
    }
}
