# Nurrels — The Backwards Speech Party Game

A native Android party game (Kotlin + Jetpack Compose) built around speaking words in reverse, flipping them forwards for your team to guess, and laughing at the raw backwards recording afterward.

## Modes
- **Competitive Match**: 2–4 customizable teams, First to 3 / First to 5 / Endless, swipe-up **Topic Ticker Wheel**, physical **Shake-to-Roll Word-Count Dice**, on-device **AI Voice** (forwards + reverse), backwards mic recording, team **Voice Guessing**, **Comedy Raw Slur Replay** (with clip sharing), and **Victory Podium**.
- **Free-For-All**: Speak or type anything you want, with **Mimic & Flip** (full backwards-speech loop) or **Instant Reverse** (play straight in reverse for the room to guess).

## Building the APK
```bash
gradle testDebugUnitTest assembleDebug
```
The installable APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.
