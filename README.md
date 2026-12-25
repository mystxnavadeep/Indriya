# INDRIYA by Mystx
**See. Hear. Remember.** · Android 10+ · Kotlin and Jetpack Compose

<img src="app/src/main/res/drawable-nodpi/indriya.jpg" alt="Indriya" width="180">

## Try a 60-second demo

1. Take a screenshot of a sample message such as “Physics class moved to Room 218”.
2. Tap Vision and pick the image. Correct any errors in the extracted text. The bundled ML Kit model reads Latin script.
3. Select Telugu and tap Listen. Dictate “రేపు పరీక్ష” or type it into the note. Speech depends on the Android speech service and installed languages.
4. Optionally send this draft to your configured Sarvam demo using the controls below Save. Try asking “దీన్ని తెలుగులో చెప్పు”. The answer is temporary.
5. Save to Recall. Search for “218 రేపు” to match both fields, then delete the memory and confirm.

## Build and test

Install JDK 17, Android SDK platform 35 and build tools 35.0.0. Set ANDROID_HOME. Open the root folder in Android Studio or run:

```sh
bash gradlew testDebugUnitTest assembleDebug
node --test worker/test.mjs
```

Find the APK in app/build/outputs/apk/debug/. The included GitHub Actions workflow runs both checks and uploads the APK. Use Node 20+ for Worker tests. The debug signing identity is local to each build environment. Uninstalling to change signing identities deletes existing memories.

## Optional private Sarvam demo

The Android app works without this server. In worker/ use the authenticated Wrangler CLI on a new, unused Worker name. Check wrangler.toml before deploying. Set SARVAM_API_KEY and DEMO_TOKEN with separate `wrangler secret put` commands, and deploy with `wrangler deploy`. Use a strong random demo token distinct from the provider key. An unconfigured Worker rejects requests. In Ask Sarvam enter only the host (for example indriya-demo.example.workers.dev) and the demo token. Never put the provider key on the phone. Rotate or remove the token after the demo. Add individual authentication, rate limits and a spend cap before public use.

## Boundaries

- Capture is manual. The app stores only saved text, encrypted with an Android Keystore key. Timestamps are visible in app-private preferences. No raw image or audio is stored by the app. Drafts and demo credentials are held in memory and may be lost on rotation or restart.
- Dictation may send audio to the phone's speech provider. Get consent, use sample material, and omit secrets. Send draft explicitly shares the visible note and scan with the configured Worker and Sarvam. Review the host before sending.
- Recall uses all-word substring matching. Continuous screen guidance, sound classification, semantic search and Sarvam voice synthesis are future work. The demo is not a safety alert system.
