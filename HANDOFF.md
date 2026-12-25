# INDRIYA shared handoff

Read this before changing the project. [Agent instructions](AGENTS.md) · [Build and demo](README.md) · [GitHub Actions](https://github.com/mystxnavadeep/Indriya/actions)

## Current snapshot

**INDRIYA by Mystx • See. Hear. Remember.** The Android 0.2 MVP helps people combine a screenshot and a voice note, then find the saved text in an Indian language. The first demo is a student looking up a classroom number and a Telugu exam reminder. This snapshot includes the first in-app Choopu guide built on `a069e94`. Check the generated log below for newer changes.

| Area | What works | Boundary |
| --- | --- | --- |
| Vision / Choopu | Optional guidance highlights Vision, Latin OCR review and Save to Recall | No cross-app guidance, continuous screen capture or Telugu OCR |
| Listen / Vini | Phone dictation and optional Saaras clip transcription | No background sound monitoring or live captions |
| Recall / Last Seen | Save encrypted text locally, search across both fields and delete | Keyword matching only. No archive of source images or clips |
| Assistant | Sarvam 105B chat, Mayura translation, Bulbul speech and Saaras transcription via a private Worker | Demo token required. The key stays on the server |
| [Web demo](https://indriya.peedavan630.workers.dev/) | Sample notice, recorded Telugu audio and in-browser search | Separate deployment with prerecorded examples. Its page source is outside this repo |

## Next work

1. Test the latest APK on a physical Android phone. Follow the README demo, verify Telugu playback and transcription, restart the app, search for `218 రేపు` and test deletion. Record device, version, result and failures without personal data.
2. Confirm hackathon progress and submission status with the owner before claiming either was submitted. No submission receipt is recorded here.
3. Verify Choopu on device before expanding it. Check consent cancellation, empty OCR, edits, Stop during OCR, draft retention, TalkBack announcements, and screenshot blocking during guidance. Verify normal screenshot policy returns after Stop and that opening Sarvam ends the guide.
4. Before wider distribution, rotate demo credentials, add per-user access and usage limits, and bring the web demo source under version control.

## How the project got here

| Before | Change and reason | Evidence |
| --- | --- | --- |
| Three independent ideas | Combined Choopu, Vini and Last Seen into one capture and recall flow. The name changed from Trinetra to INDRIYA to represent all three abilities. | Owner's product brief |
| No Android project | Built a separate Kotlin and Compose app to preserve existing Mystx infrastructure. Kept capture manual and encrypted saved text to limit retained data. | [Initial MVP](https://github.com/mystxnavadeep/Indriya/commit/cdd62cca2d7f010002e7d04124bb5999112e9ff8) |
| First CI setup requested a missing legacy Android tools package | Used the runner SDK and installed missing SDK 35 components only when needed. | [Passing build](https://github.com/mystxnavadeep/Indriya/actions/runs/51821413086) |
| Local MVP with optional chat | Added translation, playback and clip transcription through a Worker so the Android client needs no provider key. | [Android 0.2](https://github.com/mystxnavadeep/Indriya/commit/4bf72b2a44ef65227619b42f6beeb3b606bc2479) |
| Live calls failed despite mock tests passing | Switched Worker fetch to manual redirect handling and changed automatic source detection to Mayura. Translation limit is 1,000 characters. | [Fix](https://github.com/mystxnavadeep/Indriya/commit/ed7159b7f57cbccfbdba179e0c5011234f2a74de) |

### Choopu decision

The first guided flow helps a student review a scanned notice before saving. It uses existing Capture controls and requires explicit opt-in. A pinned bar offers Stop while the screen scrolls. `Choopu.kt` tracks the step using only text presence. Edits reset review and late OCR cannot restart a stopped guide. Save remains available without completing the prompts. `MainActivity.kt` applies Android FLAG_SECURE during guidance and restores the previous setting on exit. This protects the app window only. The guide does not classify sensitive content, read other apps, upload drafts or change Vault storage.

## Verification and navigation

- Local Choopu check on JDK 17 and SDK 35 passed. `bash gradlew testDebugUnitTest assembleDebug` ran six tests (three guide transitions and three Recall tests). The debug APK passed `apksigner verify`. All eight mocked Worker tests passed with `node --test worker/test.mjs`. ADB listed no device. UI, screenshot protection, live provider calls and CI remain unverified for this change.

- At the last app handoff, [CI](https://github.com/mystxnavadeep/Indriya/actions/runs/51824962673) passed. The suite included three Android unit tests and eight Worker tests with mocked upstream responses. Live sample calls separately returned a Telugu answer, a translation and a speech-to-transcript round trip. Current service availability and physical-device behavior require fresh checks.
- Kotlin sources are under `app/src/main/java/com/mystx/indriya/`. Start with `MainActivity.kt` for UI, `Assistant.kt` for network calls, `Memory.kt` for search and `Vault.kt` for storage. The API is in `worker/index.mjs`. Changes to the Worker require a separate deployment.
- Human notes above explain intent. GitHub Actions refreshes the last 15 main-branch changes below. Missing details mean the commit did not record them. Check [full history](https://github.com/mystxnavadeep/Indriya/commits/main/) for older work.

<!-- AUTOLOG:START -->
## Recent changes on main

### [10261825](https://github.com/mystxnavadeep/Indriya/commit/1026182506eb76b80e8c828c1de33c49e7b9baf5) · 2026-12-25

`Share project history and automatically refresh the agent handoff`

- Scope — 11 paths · `.agent, .agents, .github, AGENTS.md, CLAUDE.md, GEMINI.md, HANDOFF.md, README.md, scripts`
- Agent — `Codex`
- Before — `The README documented the app but design decisions and remaining work lived in chats.`
- Why — `Agents need a common starting point across tools and accounts.`
- How — `Added root instructions, editor entry points and a main-branch workflow that reads Git trailers.`
- Verified — `Tested handoff generation, missing notes, bot exclusion, repeat runs and invalid markers in an isolated clone.`
- Next — `Test Android 0.2 on a physical device and record the results.`

### [ed7159b7](https://github.com/mystxnavadeep/Indriya/commit/ed7159b7f57cbccfbdba179e0c5011234f2a74de) · 2026-12-25

`Fix Worker fetch redirect handling and use Mayura for automatic source detection`

- Scope — 4 paths · `README.md, app, worker`
- See [project history](#how-the-project-got-here) for context.

### [4bf72b2a](https://github.com/mystxnavadeep/Indriya/commit/4bf72b2a44ef65227619b42f6beeb3b606bc2479) · 2026-12-25

`Connect INDRIYA 0.2 to private Sarvam chat, translation, clip transcription and playback via Worker`

- Scope — 7 paths · `.gitignore, README.md, app, worker`
- See [project history](#how-the-project-got-here) for context.

### [51849ba6](https://github.com/mystxnavadeep/Indriya/commit/51849ba62e98d5706b73a05706da3f65f36ef692) · 2026-12-25

`Use runner SDK directly to avoid missing legacy Android tools package`

- Scope — 1 path · `.github`
- See [project history](#how-the-project-got-here) for context.

### [cdd62cca](https://github.com/mystxnavadeep/Indriya/commit/cdd62cca2d7f010002e7d04124bb5999112e9ff8) · 2026-12-25

`Build INDRIYA Android MVP with Compose, original branding, tests and APK workflow`

- Scope — 21 paths · `.gitattributes, .github, .gitignore, README.md, app, gradle, gradle.properties, gradlew, gradlew.bat, settings.gradle, worker`
- See [project history](#how-the-project-got-here) for context.

### [ce1ccec1](https://github.com/mystxnavadeep/Indriya/commit/ce1ccec1c9445b2f898b1fc2d7e60795ed7a3b56) · 2026-12-25

`Initial commit`

- Scope — 1 path · `README.md`
- See [project history](#how-the-project-got-here) for context.
<!-- AUTOLOG:END -->
