# INDRIYA shared handoff

Read this before changing the project. [Agent instructions](AGENTS.md) · [Build and demo](README.md) · [GitHub Actions](https://github.com/mystxnavadeep/Indriya/actions)

## Current snapshot

**INDRIYA by Mystx • See. Hear. Remember.** The Android 0.2 MVP helps people combine a screenshot and a voice note, then find the saved text in an Indian language. The first demo is a student looking up a classroom number and a Telugu exam reminder. The current branch adds in-app Choopu guidance and an Elder Mode home to the 0.2 MVP.

**Day 2 direction (owner decision, 2026-12-26): INDRIYA becomes an elder phone teacher.** It guides elders on the real screen of any app, one highlighted step at a time, by voice in their language — WhatsApp, YouTube search, settings, app installs, photos/videos — with help fading as they learn. Core rule: **guide only, never click**; every tap is the elder's, and a wrong tap gets a calm voice correction, a highlighted Back button, and a resume of the same step. Full spec, build order, curriculum, safety and acceptance checks: [docs/ELDER_PHONE_TEACHER.md](docs/ELDER_PHONE_TEACHER.md). Cross-app guidance is planned work; do not claim it works until the acceptance checks pass on a physical phone. Check the generated log below for newer changes.

| Area | What works | Boundary |
| --- | --- | --- |
| Vision / Choopu | Optional guidance highlights Vision, Latin OCR review and Save to Recall | No cross-app guidance, continuous screen capture or Telugu OCR |
| Listen / Vini | Phone dictation and optional Saaras clip transcription | No background sound monitoring or live captions |
| Recall / Last Seen | Save encrypted text locally, search across both fields and delete | Keyword matching only. No archive of source images or clips |
| Assistant | Sarvam 105B chat, Mayura translation, Bulbul speech and Saaras transcription via a private Worker | Demo token required. The key stays on the server |
| Elder phone teacher | Elder Mode home with three large choices and optional phone speech recognition | No call automation, cross-app overlay, wrong-tap recovery or sensitive-screen detection |
| [Web demo](https://indriya.peedavan630.workers.dev/) | Sample notice, recorded Telugu audio and in-browser search | Separate deployment with prerecorded examples. Its page source is outside this repo |

## Next work

1. First verify Elder Mode on a physical phone using the README. Then follow docs/ELDER_PHONE_TEACHER.md in order for family permissions setup (overlay + accessibility), WhatsApp call flow, wrong-tap recovery. Photo send and brightness only after the call flow works on a physical phone.
2. Test on a physical Android phone: elder taps every step themselves, deliberate wrong tap recovers via highlighted Back, STOP works from any app, OTP-like screen stops the guide. Also re-run the README demo (Telugu playback/transcription, restart, Recall search and deletion). Record device, version, result and failures without personal data.
3. Confirm hackathon progress and submission status with the owner before claiming either was submitted. No submission receipt is recorded here. Publish only on platforms the owner approves, with @SarvamAI, @SarvamForDevs and #SarvamYearEndHackathon, and return public permalinks.
4. Before wider distribution, rotate demo credentials, add per-user access and usage limits, and bring the web demo source under version control.
5. Verify Choopu on device before expanding it. Check consent cancellation, empty OCR, edits, Stop during OCR, draft retention, TalkBack announcements, and screenshot blocking during guidance. Verify normal screenshot policy returns after Stop and that opening Sarvam ends the guide.

## How the project got here

| Before | Change and reason | Evidence |
| --- | --- | --- |
| Three independent ideas | Combined Choopu, Vini and Last Seen into one capture and recall flow. The name changed from Trinetra to INDRIYA to represent all three abilities. | Owner's product brief |
| No Android project | Built a separate Kotlin and Compose app to preserve existing Mystx infrastructure. Kept capture manual and encrypted saved text to limit retained data. | [Initial MVP](https://github.com/mystxnavadeep/Indriya/commit/cdd62cca2d7f010002e7d04124bb5999112e9ff8) |
| First CI setup requested a missing legacy Android tools package | Used the runner SDK and installed missing SDK 35 components only when needed. | [Passing build](https://github.com/mystxnavadeep/Indriya/actions/runs/51821413086) |
| Local MVP with optional chat | Added translation, playback and clip transcription through a Worker so the Android client needs no provider key. | [Android 0.2](https://github.com/mystxnavadeep/Indriya/commit/4bf72b2a44ef65227619b42f6beeb3b606bc2479) |
| Screenshot/voice memory MVP only; elders who cannot use a phone were not served | Owner chose the elder phone-teacher direction: real-screen voice guidance, guide only and never click, wrong-tap recovery, fading help, complete-phone curriculum | Owner decision 2026-12-26; spec in docs/ELDER_PHONE_TEACHER.md |
| Live calls failed despite mock tests passing | Switched Worker fetch to manual redirect handling and changed automatic source detection to Mayura. Translation limit is 1,000 characters. | [Fix](https://github.com/mystxnavadeep/Indriya/commit/ed7159b7f57cbccfbdba179e0c5011234f2a74de) |

### Elder Mode home

The previous launch screen required navigating Capture. To give elders a simpler first choice, `ElderHome.kt` opens first with large tap targets. The microphone asks for consent, prefers offline recognition and routes only known phrases locally. The phone speech provider may use the network. No transcript is stored by INDRIYA. Read and Remember open the existing Capture screen with a hint. Call explains its limitation. Back from Capture returns home without clearing the in-memory draft. The earlier Choopu guide remains available in Capture.

### Choopu decision

The first guided flow helps a student review a scanned notice before saving. It uses existing Capture controls and requires explicit opt-in. A pinned bar offers Stop while the screen scrolls. `Choopu.kt` tracks the step using only text presence. Edits reset review and late OCR cannot restart a stopped guide. Save remains available without completing the prompts. `MainActivity.kt` applies Android FLAG_SECURE during guidance and restores the previous setting on exit. This protects the app window only. The guide does not classify sensitive content, read other apps, upload drafts or change Vault storage.

## Verification and navigation

- Elder Mode home on local JDK 17 and SDK 35 passed `bash gradlew testDebugUnitTest assembleDebug` with nine tests, including three for command matching and rejection. APK signature verified. All eight mocked Worker tests passed via `node --test worker/test.mjs`. ADB listed no device. Speech recognition, large text, navigation, live providers and real phone behavior have not been tested. Per the build order, wait for the first phone check before implementing permissions or WhatsApp guidance.

- Local Choopu check on JDK 17 and SDK 35 passed. `bash gradlew testDebugUnitTest assembleDebug` ran six tests (three guide transitions and three Recall tests). The debug APK passed `apksigner verify`. All eight mocked Worker tests passed with `node --test worker/test.mjs`. ADB listed no device. UI, screenshot protection, live provider calls and CI remain unverified for this change.

- At the last app handoff, [CI](https://github.com/mystxnavadeep/Indriya/actions/runs/51824962673) passed. The suite included three Android unit tests and eight Worker tests with mocked upstream responses. Live sample calls separately returned a Telugu answer, a translation and a speech-to-transcript round trip. Current service availability and physical-device behavior require fresh checks.
- Kotlin sources are under `app/src/main/java/com/mystx/indriya/`. Start with `MainActivity.kt` for UI, `Assistant.kt` for network calls, `Memory.kt` for search and `Vault.kt` for storage. The API is in `worker/index.mjs`. Changes to the Worker require a separate deployment.
- Human notes above explain intent. GitHub Actions refreshes the last 15 main-branch changes below. Missing details mean the commit did not record them. Check [full history](https://github.com/mystxnavadeep/Indriya/commits/main/) for older work.

<!-- AUTOLOG:START -->
## Recent changes on main

### [477dc713](https://github.com/mystxnavadeep/Indriya/commit/477dc7130c02dc14d34ca57665545b7d1957bf0e) · 2026-12-26

`Add elder phone teacher spec for all agents`

- Scope — 3 paths · `AGENTS.md, HANDOFF.md, docs`
- Agent — `Muse (MYSTX)`
- Before — `Repo documented a screenshot/voice memory MVP; elder guidance was only a suggested milestone in chats.`
- Why — `Elders who cannot use a phone need a teacher in their language; agents in other tools need the same brief.`
- How — `Added docs/ELDER_PHONE_TEACHER.md (core rule guide only never click, wrong-tap recovery, today build order, curriculum, safety, acceptance checks) and updated HANDOFF.md and AGENTS.md to point every agent to it. Spec only, no app code changed.`
- Verified — `Checked remote head a069e94 before pushing, confirmed the new doc was absent, docs contain no Telugu script or secrets. App tests not run because no code changed.`
- Next — `Build Elder Mode home, permissions setup, WhatsApp call flow and wrong-tap recovery; test on a physical phone.`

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
