package com.music.spotui.data.api

import com.music.spotui.data.entity.Lyrics
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.xmlpull.v1.XmlPullParser

/** What the sources give besides the words: translations, romanizations, who sings, backing vocals. */
class LyricsSourcesParseTest {
    // A real pull parser needs kxml2 (android.jar only has stubs): without it these tests are skipped.
    private fun ttml(xml: String): Lyrics? {
        val parser = runCatching { Class.forName("org.kxml2.io.KXmlParser").getDeclaredConstructor().newInstance() as XmlPullParser }.getOrNull()
        assumeTrue("kxml2 is not on the test classpath", parser != null)
        return LyricsApi.parseTtml(xml) { parser!! }
    }

    private val head = """<tt xmlns="http://www.w3.org/ns/ttml" xmlns:lrc="http://lrc.red/lyric-ttml-internal" xmlns:ttm="http://www.w3.org/ns/ttml#metadata">"""

    @Test fun headTranslationAndTransliterationAreAttachedByLineKey() {
        val l = ttml("""$head<head><metadata><ttm:agent type="person" xml:id="v1"/>
            <sourceMetadata><translations><translation xml:lang="en-US"><text for="L1">If it were a dream</text><text for="L2">Still now</text></translation></translations>
            <transliterations><transliteration xml:lang="ja-Latn"><text for="L1"><span begin="0.0" end="1.0">yume</span> <span begin="1.0" end="2.0">naraba</span><span ttm:role="x-bg"><span begin="2.0" end="3.0">(ah)</span></span></text></transliteration></transliterations>
            </sourceMetadata></metadata></head>
            <body><div><p begin="0:01.000" end="0:03.000" lrc:key="L1" ttm:agent="v1"><span begin="0:01.000" end="0:02.000">夢</span><span begin="0:02.000" end="0:03.000">ならば</span></p>
            <p begin="0:04.000" end="0:06.000" lrc:key="L2" ttm:agent="v2"><span begin="0:04.000" end="0:06.000">今でも</span></p></div></body></tt>""")!!
        assertEquals(2, l.lines.size)
        assertEquals("夢ならば", l.lines[0].text)
        assertEquals("If it were a dream", l.lines[0].translation)
        assertEquals("yume naraba", l.lines[0].romanization)
        assertEquals("Still now", l.lines[1].translation)
        assertNull(l.lines[1].romanization)
        assertEquals("en-US", l.translationLanguage)
        assertEquals(listOf(1, 2), l.lines.map { it.voice })
        assertTrue(l.hasDuet)
        assertEquals(1000L, l.lines[0].timeMs)
    }

    @Test fun backingVocalsAreKeptApartFromTheLine() {
        val l = ttml("""$head<body><div><p begin="1.000" end="4.000" ttm:agent="v1"><span begin="1.000" end="2.000">I'm</span> <span begin="2.000" end="3.000">ready</span> <span ttm:role="x-bg"><span begin="3.000" end="3.500">(Woo-</span><span begin="3.500" end="4.000">hoo)</span></span></p></div></body></tt>""")!!
        val line = l.lines.single()
        assertEquals("I'm ready", line.text)
        assertEquals(listOf("I'm ", "ready "), line.words!!.map { it.text }.map { it.trimEnd() + " " })
        assertEquals("Woo-hoo", line.background)
        assertEquals(listOf(3000L to 3500L, 3500L to 4000L), line.backgroundWords!!.map { it.startMs to it.endMs })
        assertNull(l.translationLanguage)
    }

    @Test fun inlineTranslationAndRomanSpansAreTaken() {
        val l = ttml("""$head<body><div><p begin="1.0" end="3.0"><span begin="1.0" end="3.0">안녕</span><span ttm:role="x-translation" xml:lang="en">Hello</span><span ttm:role="x-roman">annyeong</span></p></div></body></tt>""")!!
        assertEquals("안녕", l.lines[0].text)
        assertEquals("Hello", l.lines[0].translation)
        assertEquals("annyeong", l.lines[0].romanization)
        assertEquals("en", l.translationLanguage)
    }

    @Test fun aTransliterationThatIsTheLineItselfIsDropped() {
        val l = ttml("""$head<head><metadata><transliterations><transliteration xml:lang="ko-Latn"><text for="L1"><span begin="0" end="1">Hello there</span></text></transliteration></transliterations></metadata></head>
            <body><div><p begin="1.0" end="3.0" lrc:key="L1"><span begin="1.0" end="3.0">Hello there</span></p></div></body></tt>""")!!
        assertNull(l.lines[0].romanization)
    }

    @Test fun lyricsPlusKeepsBackingVocalsVoicesAndTranslations() {
        val o = JSONObject("""{"metadata":{"source":"qApple","language":"ja"},"lyrics":[
            {"time":1000,"duration":2000,"text":"I'm ready (Woo-hoo)","syllabus":[{"time":1000,"duration":500,"text":"I'm "},{"time":1500,"duration":500,"text":"ready "},{"time":2000,"duration":300,"text":"(Woo-","isBackground":true},{"time":2300,"duration":300,"text":"hoo)","isBackground":true}],
             "element":{"singer":"v2"},"translation":{"text":"Je suis prêt","lang":"fr"},"transliteration":{"text":"aimu redi"}},
            {"time":5000,"duration":1000,"text":"(Ooh)","syllabus":[{"time":5000,"duration":1000,"text":"(Ooh)","isBackground":true}],"element":{"singer":"v1000"}}]}""")
        val l = LyricsApi.lyricsPlusLines(o)!!
        val a = l.lines[0]
        assertEquals("I'm ready", a.text)
        assertEquals(2, a.words!!.size)
        assertEquals("Woo-hoo", a.background)
        assertEquals(2, a.voice)
        assertEquals("Je suis prêt", a.translation)
        assertEquals("aimu redi", a.romanization)
        assertEquals("fr", l.translationLanguage)
        // A line of backing vocals only is a line of its own, sung by everyone.
        val b = l.lines[1]
        assertEquals("(Ooh)", b.text)
        assertNull(b.background)
        assertEquals(0, b.voice)
        assertEquals("Apple Music · LyricsPlus", l.provider)
    }

    @Test fun lyricsPlusWithoutExtrasIsAsBefore() {
        val l = LyricsApi.lyricsPlusLines(JSONObject("""{"lyrics":[{"time":0,"duration":1000,"text":"a b","syllabus":[{"time":0,"duration":500,"text":"a "},{"time":500,"duration":500,"text":"b"}]}]}"""))!!
        val line = l.lines.single()
        assertEquals("a b", line.text)
        assertNull(line.translation); assertNull(line.voice); assertNull(line.background)
        assertNull(l.translationLanguage)
    }

    @Test fun voiceNames() {
        assertEquals(1, LyricsApi.voiceOf("v1")); assertEquals(0, LyricsApi.voiceOf("v1000"))
        assertNull(LyricsApi.voiceOf("narrator")); assertNull(LyricsApi.voiceOf(null))
    }

    @Test fun neteaseYrcGivesWordTimedLinesAndLeavesCreditsOut() {
        val yrc = """{"t":0,"c":[{"tx":"作词: "},{"tx":"Someone"}]}
            |[1000,2000](1000,500,0)One (1500,500,0)more (2000,1000,0)time
            |[4000,1000](4000,1000,0)Music
            |[5000,500](5000,500,0)作词 : Someone""".trimMargin()
        val l = LyricsApi.parseYrc(yrc)
        assertEquals(2, l.size)
        assertEquals("One more time", l[0].text)
        assertEquals(1000L, l[0].timeMs)
        assertEquals(listOf(1000L, 1500L, 2000L), l[0].words!!.map { it.startMs })
        assertEquals(3000L, l[0].words!!.last().endMs)
        assertEquals("Music", l[1].text)
    }

    @Test
    fun betterLyricsJsonParsesWordSyncedTtml() {
        val ttml = """<tt xmlns="http://www.w3.org/ns/ttml" itunes:timing="Word"><body><div>
            |<p begin="00:01.000" end="00:03.000"><span begin="00:01.000" end="00:01.800">Hello </span><span begin="00:01.800" end="00:03.000">world</span></p>
            |</div></body></tt>""".trimMargin()
        val body = org.json.JSONObject().put("ttml", ttml).toString()
        val parsed = LyricsApi.parseBetterLyricsJson(body) { org.kxml2.io.KXmlParser() }
        assertNotNull(parsed)
        assertEquals("BetterLyrics", parsed!!.provider)
        assertEquals("betterlyrics", LyricsApi.sourceOf(parsed))
        assertEquals(1, parsed.lines.size)
        assertEquals("Hello world", parsed.lines[0].text)
        assertEquals(2, parsed.lines[0].words?.size)
        assertEquals(1000L, parsed.lines[0].words!![0].startMs)
        assertEquals(3000L, parsed.lines[0].words!![1].endMs)
        assertNull(LyricsApi.parseBetterLyricsJson("{}") { org.kxml2.io.KXmlParser() })
    }

    @Test
    fun spicySyllablesBecomeWordsWithBackingVocalsVoicesAndTranslations() {
        val body = """
            {"Status":200,"Body":{"source":"apple","Content":[
              {"Type":"Vocal","Agent":"v1","Lead":{"StartTime":1.0,"EndTime":2.0,"TranslatedText":"Halo dunia","Syllables":[
                  {"Text":"Hel","StartTime":1.0,"EndTime":1.2,"IsPartOfWord":true,"TransliteratedText":"Hel"},
                  {"Text":"lo","StartTime":1.2,"EndTime":1.6,"IsPartOfWord":false,"TransliteratedText":"lo"},
                  {"Text":"world","StartTime":1.6,"EndTime":2.0,"TransliteratedText":"world"}]},
               "Background":[{"Syllables":[{"Text":"(woo","StartTime":1.6,"EndTime":1.8,"IsPartOfWord":true},{"Text":"hoo)","StartTime":1.8,"EndTime":2.0}]}]},
              {"Type":"Interlude"},
              {"Type":"Vocal","Agent":"v1000","Lead":{"Syllables":[
                  {"Text":"All","StartTime":4.0,"EndTime":4.4},{"Text":"together","StartTime":4.4,"EndTime":5.0}]}}]}}
        """.trimIndent()
        val l = LyricsApi.parseSpicy(body)!!
        assertEquals("Spicy Lyrics", l.provider)
        assertEquals("spicy", LyricsApi.sourceOf(l))
        assertTrue(l.synced)
        // The interlude is not a line.
        assertEquals(2, l.lines.size)
        val a = l.lines[0]
        assertEquals("Hello world", a.text)
        assertEquals(1000L, a.timeMs)
        assertEquals(listOf(1000L, 1200L, 1600L), a.words!!.map { it.startMs })
        assertEquals(listOf(1200L, 1600L, 2000L), a.words!!.map { it.endMs })
        // A syllable marked IsPartOfWord joins the next one; backing vocals stay on their own line.
        assertEquals("woohoo", a.background)
        assertEquals(2, a.backgroundWords!!.size)
        assertEquals("Halo dunia", a.translation)
        assertEquals("Hello world", a.romanization)
        assertEquals(1, a.voice)
        val b = l.lines[1]
        assertEquals("All together", b.text)
        assertEquals(4000L, b.timeMs)
        assertEquals(0, b.voice)
        assertEquals("spicy", LyricsApi.sourceOf(l))
    }

    @Test
    fun spicyLinesOnlyIsLineSyncedAndStaticLinesArePlain() {
        val synced = LyricsApi.parseSpicy("""{"Status":200,"Body":{"Lines":[{"Text":"one","StartTime":1.5,"EndTime":2.0},{"Text":"two","StartTime":3.0}]}}""")!!
        assertTrue(synced.synced)
        assertEquals(2, synced.lines.size)
        assertEquals(1500L, synced.lines[0].timeMs)
        assertEquals("two", synced.lines[1].text)
        assertNull(synced.lines[1].words)

        val plain = LyricsApi.parseSpicy("""{"Status":200,"Body":{"Lines":[{"Text":"a"},{"Text":"b"}]}}""")!!
        assertFalse(plain.synced)
        assertEquals(2, plain.lines.size)
        assertEquals(0L, plain.lines[0].timeMs)
    }

    @Test
    fun spicyBodiesWithoutWordsAreNotLyrics() {
        // A refusal (no key, no match), a body with nothing usable, and something that is not JSON.
        assertNull(LyricsApi.parseSpicy("""{"Status":401,"Body":{"message":"no key"}}"""))
        assertNull(LyricsApi.parseSpicy("{}"))
        assertNull(LyricsApi.parseSpicy("not json"))
        assertNull(LyricsApi.parseSpicy("""{"Status":200,"Body":{"Content":[{"Type":"Interlude"}]}}"""))
    }

    @Test
    fun appleRelayTakesTheSameRecordingAndItsSpicyTtml() {
        val search = """{"resultCount":3,"results":[
            {"trackId":1,"trackName":"Never Gonna Give You Up","artistName":"Rick Astley","trackTimeMillis":213573},
            {"trackId":2,"trackName":"Never Gonna Give You Up (Live)","artistName":"Rick Astley","trackTimeMillis":190000},
            {"trackId":3,"trackName":"Never Gonna Give You Up","artistName":"Somebody Else","trackTimeMillis":213000}]}"""
        // The same recording: same title and artist, length near the song's; another artist, or another title, never is.
        assertEquals("1", LyricsApi.appleIdOf(search, "Never Gonna Give You Up", "Rick Astley", 213))
        assertNull(LyricsApi.appleIdOf(search, "Never Gonna Give You Up", "Weird Al Yankovic", 213))
        assertNull(LyricsApi.appleIdOf(search, "A Song Nobody Has", "Rick Astley", 213))

        val body = """{"hasLyrics":true,"lyricsProviderSource":"spicy_lyrics",
            "ttml":"<tt xmlns=\"http://www.w3.org/ns/ttml\"><body><div><p begin=\"00:18.810\" end=\"00:22.840\"><span begin=\"00:18.810\" end=\"00:22.840\">We're no strangers to love</span></p></div></body></tt>"}"""
        val l = LyricsApi.parseAppleRelay(body) { org.kxml2.io.KXmlParser() }!!
        assertEquals("Spicy Lyrics", l.provider)
        assertEquals("spicy", LyricsApi.sourceOf(l))
        assertTrue(l.synced)
        assertEquals(1, l.lines.size)
        assertEquals(18810L, l.lines[0].timeMs)
    }

    @Test
    fun appleRelayFallsBackToItsLrcAndItsPlainText() {
        val lrc = LyricsApi.parseAppleRelay("""{"hasLyrics":true,"syncedLyrics":"[00:18.81]one\n[00:22.84]two"}""") { org.kxml2.io.KXmlParser() }!!
        assertEquals("Apple Music", lrc.provider)
        assertEquals(2, lrc.lines.size)
        assertEquals(18810L, lrc.lines[0].timeMs)
        assertTrue(lrc.synced)

        val plain = LyricsApi.parseAppleRelay("""{"hasLyrics":true,"lineLyrics":"a\nb"}""") { org.kxml2.io.KXmlParser() }!!
        assertFalse(plain.synced)
        assertEquals(2, plain.lines.size)
        assertNull(LyricsApi.parseAppleRelay("""{"hasLyrics":false}""") { org.kxml2.io.KXmlParser() })
        assertNull(LyricsApi.parseAppleRelay("{}") { org.kxml2.io.KXmlParser() })
    }
}
