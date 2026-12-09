# DanielSpoti

<p align="center">
  <img src="docs/screenshots/banner.jpg" alt="DanielSpoti — the Immersive home and player, the Classic player and an artist page" width="100%">
</p>

<p align="center">
  <b>A personal Spotify player for Android — glass UI, liquid dark theme, word-by-word lyrics, AutoMix.</b><br>
  <sub>Built on <a href="https://github.com/kota-zo/Orpheon">Orpheon</a> / Myspoti and the <a href="https://github.com/caruno-git/Revera">Revera</a> fork. GPL-3.0, credits kept.</sub>
</p>

<p align="center">
  <img alt="Android 10+" src="https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white">
  <img alt="ARM64 + ARMv7" src="https://img.shields.io/badge/ABI-ARM64%20%C2%B7%20ARMv7-6B4FB5">
  <img alt="GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-B44FD6">
  <img alt="Version" src="https://img.shields.io/badge/version-1.1.0--beta.2-1ED760">
</p>

---

## What it is

DanielSpoti is my own build of the Orpheon/Revera player, reshaped around one idea: **the music should look like glass and move like a mix**. The Liquid Glass look is the default, the theme is a dark-violet field with a glass note for an icon, and the transitions between songs are the part I keep tuning.

It plays a Spotify account (free is enough) through Spotify's own Web Player, or the account's audio through the phone's native engine, and draws every screen on top. YouTube Music is there as a second account if you pick it.

> **Not affiliated with or endorsed by Spotify.** Spotify is a trademark of Spotify AB. Blocking ads goes against Spotify's Terms of Use; use it at your own risk. No DRM circumvention, no Spotify audio download.

## What makes this build different

| | |
|---|---|
| 🧊 **Liquid Glass, on by default** | The Immersive look opens on a fresh install: glass tab bar, glass sheets, the cover pulsing with the music. LENS on Android 13+, live blur on 12, frost below. |
| 🎨 **A built-in theme: Liquid Glass** | Field `#121212`, surface `#1C1C1E`, accent `#1ED760`, text white with a 65% secondary. Validated by the app's own theme test (contrast 18.7:1, background luminance 0.006). |
| 💿 **A glass launcher icon** | A glass music note crossed by an orbit ring with sparkles, drawn as an adaptive vector — sharp at every size, with a monochrome layer for Android 13+ themed icons. Four colour variants kept. |
| 🎚️ **AutoMix, on by default** | DJ-style transitions for songs the app has the audio of: beat-matched blend, cut on the downbeat, or a fade, with the bass swap and the mix shown on the seek bar. |
| 🎧 **Spotify fade that actually fades** | Spotify streams can't overlap (one encrypted stream), so they fade — and now the fade reaches the audio whether the Web Player *or* the native engine plays it, 1–12 s, 6 s by default. |
| 🎤 **Spicy Lyrics** | Syllable-timed lyrics with backing vocals and duets, preferred over Spotify's own when it has the words. Its own API with your key, its keyless Apple Music relay without one. |
| 🎵 **Everything the upstream has** | Downloads through extensions, 10-band EQ, podcasts, Spotify Connect, Android Auto, 69 languages, Genius song meanings. |

## Get started

1. **Install** `DanielSpoti-Beta-1.1.0-beta.2-ARMv8.apk` (64-bit) — or `ARMv7` for a 32-bit phone, `universal` if unsure, `TV` for Android TV. Android 10 or later.
2. **Uninstall the old player first** if one is installed: this build is signed with its own key, so Android will not install it over a differently-signed copy.
3. **Sign in** on Spotify's own page and pick a sound quality. You are in.

Builds live in `base/app/build/release-apks/` after `./gradlew :app:assembleRelease :app:collectApks`.

## Screenshots

Two looks, switched in **Settings → Display**.

**Immersive — the default**

| Home | Player |
|:---:|:---:|
| <img src="docs/screenshots/immersive-home.jpg" width="220" alt="Immersive home"> | <img src="docs/screenshots/immersive-player.jpg" width="220" alt="Immersive player"> |

**Classic**

| Home | Player | Artist | Album |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/home.jpg" width="190" alt="Classic home"> | <img src="docs/screenshots/player.jpg" width="190" alt="Classic player"> | <img src="docs/screenshots/artist.jpg" width="190" alt="Artist"> | <img src="docs/screenshots/album.jpg" width="190" alt="Album"> |

## Transitions, honestly

Three choices in **Settings → Playback → Transitions**:

- **Off** — each song ends, then the next starts.
- **Crossfade** — the end of a song fades into the next, over 1–12 s.
- **AutoMix** — DJ mixing: beat-matched blend at the end of a phrase, tempo matched within the range you pick, bass swapped on the downbeat.

What AutoMix can and cannot do is decided by where the audio comes from, not by a setting:

| Audio comes from | What you get |
|---|---|
| Extension stream, download, local file | **Full AutoMix**: analysed once (beats, bars, phrases, key), both songs ramped, bass swap, real overlap. |
| Spotify account (Web Player or native engine) | **A fade only.** Spotify delivers one encrypted stream per song; there is no PCM to analyse and no second stream to overlap. The "Spotify fade" slider sets its length. |

That is why the screen can say *"No mix now: Spotify songs play in Spotify's web player and only fade."* It is the architecture, not a bug.

## Lyrics

Word-by-word when a source has the timing, line by line if you prefer it. Sources, in the order this build prefers them:

**Spotify → Spicy Lyrics → AMLL TTML DB → BetterLyrics → LyricsPlus → lrc.red → NetEase → Kugou → LRCLIB**, plus any extension you install.

Spicy Lyrics comes with a keyless path (an Apple Music relay), so it works without setup; paste a Spicy Lyrics key in **Settings → Lyrics** to use its own API and its fuller catalogue. A song Apple Music does not have cannot be served by it — that is the catalogue, not the app. **⋮ → Try another source** shows who is answering, who has the words, and lets you pick by hand.

## What you get

**Listening** — Home, search, Browse, New releases, Your Library with folders, artist/album/playlist/profile pages. Smart Shuffle, a draggable queue, repeat, sleep timer. A 10-band equalizer, playback speed and skip silence for the songs the app plays itself, with **Stats for nerds** showing codec, sample rate, bit depth, bitrate and output.

**Offline** — with a download-source extension: songs, albums, playlists and Liked Songs, encrypted on the phone, in step with the selected service. Plus your own local files.

**Extensions** — scripts in a sandbox for lyrics, audio sources, downloads, Home sections and tools. You see every action an extension asks for before installing it.

**And also** — podcasts and audiobooks with their own player, Spotify Connect, Bluetooth, lock screen, widget, Android Auto, a recap of your top songs kept on the phone, live radio, 69 languages, data saver, AMOLED black, accent colour.

## For developers

The Android project is in `base/` (16 Gradle modules, Kotlin, Compose).

```
:app           Compose UI, Classic + Immersive looks, settings, the player screens
:api           the contract the UI talks to (player, catalog, library, lyrics, devices…)
:api-spotify   Spotify Web Player bridge + catalog; the account's player state
:api-ytmusic   YouTube Music account, home, mutations, its web player
:engine        the account's own audio (Widevine), common code
:engine-android  Media3 player behind the engine, plus the Rust CDN transport
:automix       analysis (Beat This ONNX), planner, segue engine — pure JVM, benchable
:extensions    the sandbox third-party scripts run in (+ :extensions-cli desktop runner)
:host-android  WebViews, playback service, media session, Android Auto
:host-cdp      the same API on desktop Chrome, for live tests without a phone
```

Requirements: **JDK 21** and the Android SDK (compileSdk 37, minSdk 29).

```bash
cd base
./gradlew :app:assembleRelease :app:collectApks   # ARMv8, ARMv7, universal, TV → base/app/build/release-apks
./gradlew testDebugUnitTest                       # the app's tests
./gradlew :api-spotify:test :engine:jvmTest       # player and engine
./gradlew :automix:test                           # the mixing engine
```

The launcher icon is generated, not hand-edited: `make_icon.py` writes `ic_launcher_foreground*.xml`, the monochrome layer, the background and an SVG preview. Change the geometry there, then rebuild.

The AutoMix bench (`tools/automix/`) runs the phone's own analysis and planning on real songs and renders the transitions to WAV, so a mix can be tuned without a device.

## Credits

This build stands on other people's work, and keeps every notice:

- **[Orpheon](https://github.com/kota-zo/Orpheon) / [Myspoti](https://github.com/kota-zo/myspoti)** — the app itself (GPL-3.0).
- **[Revera](https://github.com/caruno-git/Revera)** by carunodev, Not-a-dude and DgM — the fork this one starts from (GPL-3.0).
- **[BitChord](https://github.com/kushagrasinghx/BitChord)** — the Immersive look, the swept word-by-word lyrics, the glass tab bar and the equalizer's filters (GPL-3.0-or-later).
- **[Spotui](https://github.com/Spotui/Spotui) / [Metrolist](https://github.com/MetrolistGroup/Metrolist)** — UI and the DASH-to-FLAC remux (GPL-3.0).
- **[NewPipeExtractor](https://github.com/TeamNewPipe/NewPipeExtractor)** (GPL-3.0), **[Reorderable](https://github.com/Calvin-LL/Reorderable)** (Apache-2.0), **Material Icons** (Apache-2.0), **Manrope** (SIL OFL 1.1).
- **Lyrics:** [Spicy Lyrics](https://spicylyrics.org), [LRCLIB](https://lrclib.net), LyricsPlus, lrc.red, Kugou, NetEase, AMLL TTML DB. **Song meanings:** [Genius](https://genius.com).

Full notices: [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md). Fork notes: [`FORK.md`](FORK.md).

## License

**GPL-3.0.** If you reuse this code you must credit Myspoti, Orpheon and Revera, keep the license notices, and publish your complete source under GPL-3.0. Closed-source or uncredited copies are violations. See [`LICENSE`](LICENSE) and [`AGENTS.md`](AGENTS.md).
