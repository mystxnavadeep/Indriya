# INDRIYA by Mystx
**See. Hear. Remember.** · Android 10+ · Kotlin and Jetpack Compose

<img src="app/src/main/res/drawable-nodpi/indriya.jpg" alt="Indriya" width="180">

## Start here for every agent

**Read [AGENTS.md](AGENTS.md) and [HANDOFF.md](HANDOFF.md) before editing.** The handoff contains the current product, decisions, verification, next tasks and the last 15 changes on main. A [workflow](.github/workflows/handoff.yml) refreshes the log after pushes. Human-written context comes from the snapshot and commit trailers. Check the actual diff when a field is missing.

For tools without automatic repository instructions, paste this as the first message.

> Open mystxnavadeep/Indriya. Read AGENTS.md, HANDOFF.md and README.md first. Check the latest main branch and local changes. Summarize what changed, why and what remains. Follow my task, test your changes and leave the next agent an updated handoff using the commit format in AGENTS.md.

## Elder Mode phone check

Launch the debug build on Android 10 or newer. Use sample content only.

1. Check that the greeting, large microphone and three choices are readable at increased font size. Scroll if needed. Select English and tap the microphone. Cancel once to check that recognition stays off.
2. Confirm **Speak now** and say “Remember this”. Check the Listen hint. Return with **Elder Mode** and try **Read a message** for the Vision hint. Both open Capture and wait for your tap. Reading uses a manually selected screenshot with Latin text.
3. Check that **Make a call** explains that guidance is unavailable and places no call. Try an unknown phrase and check that you can retry. Recognition depends on the selected language and the phone speech service, which may process audio online.
4. Open **Capture and Recall** for the original demo below. Type a sample note, return to Elder Mode and reopen Capture to check that the draft survives navigation.

Cross-app teaching and WhatsApp guidance are pending. No overlay or accessibility access is needed for this home screen.

## Try a 60-second demo

1. Take a screenshot of a sample message such as “Physics class moved to Room 218”.
2. Tap Vision and pick the image. Correct any errors in the extracted text. The bundled ML Kit model reads Latin script.
3. Select Telugu and tap Listen. Dictate “రేపు పరీక్ష” or type it into the note. Speech depends on the Android speech service and installed languages.
4. Optionally send this draft to your configured Sarvam demo using the controls below Save. Try asking “దీన్ని తెలుగులో చెప్పు”. Tap Add reply to note to keep the answer with the draft.
5. Save to Recall. Search for “218 రేపు” to match both fields, then delete the memory and confirm.

## Try Choopu guidance

In Capture, close the Sarvam panel if open. Tap **Guide me with Choopu** and confirm **Start guide**. Follow the highlighted Vision control, review **Text from image**, tap **Text checked**, then **Save to Recall**. If a scan already exists, guidance starts at review. Editing the scan returns you to review. The prompts are optional and Save still works directly.

**Stop guide** or Back ends guidance and keeps your draft. This does not cancel an image scan already underway. Saving, switching to Recall or opening Sarvam also ends guidance. While guiding, INDRIYA requests Android screenshot protection for its window. The guide cannot see other apps, inspect the system picker or detect sensitive images. Use only non-sensitive samples.

## Build and test

Install JDK 17, Android SDK platform 35 and build tools 35.0.0. Set ANDROID_HOME. Open the root folder in Android Studio or run:

```sh
bash gradlew testDebugUnitTest assembleDebug
node --test worker/test.mjs
```

Find the APK in app/build/outputs/apk/debug/. The included GitHub Actions workflow runs both checks and uploads the APK. Use Node 20+ for Worker tests. The debug signing identity is local to each build environment. Uninstalling to change signing identities deletes existing memories.

## Optional private Sarvam demo

The Android app works without this server. In worker/ use the authenticated Wrangler CLI on a new, unused Worker name. Check wrangler.toml before deploying. Set SARVAM_API_KEY and DEMO_TOKEN with separate `wrangler secret put` commands, and deploy with `wrangler deploy`. Use a strong random demo token distinct from the provider key. An unconfigured Worker rejects requests. For your own deployment change HOST in Assistant.kt before building. In the Sarvam AI panel enter only the private demo token. Never put the provider key on the phone. Rotate or remove the token after the demo. Add individual authentication, rate limits and a spend cap before public use.

### Test the four routes

Check GET /health first. The configured flag checks only the presence of secrets. It does not test credit balance or credentials. Use a short non-sensitive example and check each result before claiming a working integration.

| Control | Endpoint | Expected result |
| --- | --- | --- |
| Ask Sarvam | POST /ask | Sarvam 105B replies in the selected language |
| Translate | POST /translate | Mayura converts a draft of up to 1,000 characters |
| Read reply aloud | POST /speak | Bulbul v3 reads a reply or draft of up to 2,000 characters |
| Choose audio clip | POST /transcribe | Saaras v3 appends text from a short recording after confirmation |

Select the spoken language before uploading audio. Use WAV, MP3 or M4A up to 30 seconds and 4 MB. Listen still uses the phone's speech service. The Worker tests use mock responses and do not consume credits.

## Boundaries

- Capture is manual. The app stores only saved text, encrypted with an Android Keystore key. Timestamps are visible in app-private preferences. The app does not archive images or audio. Playback uses a temporary cache file. Drafts and demo credentials are held in memory and may be lost on rotation or restart.
- Dictation may send audio to the phone's speech provider. Get consent, use sample material, and omit secrets. Ask and Translate share the draft, Read aloud shares the text to speak, and Send clip shares the selected recording with the configured Worker and Sarvam. Review the host before sending.
- Recall uses all-word substring matching. Continuous screen guidance, sound classification, and semantic search are future work. The demo is not a safety alert system.
