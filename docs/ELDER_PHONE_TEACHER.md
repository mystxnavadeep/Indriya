# INDRIYA Elder Phone Teacher — agent build spec

Owner decision, 2026-12-26 (Day 2 of the Sarvam Year-End Hackathon). This is the product direction every agent should build toward today. Read [AGENTS.md](../AGENTS.md) and [HANDOFF.md](../HANDOFF.md) first. Repository docs stay in English. Screens and text shown to the owner use English/Roman script, never Telugu script. Spoken guidance uses the elder's chosen language.

## The product in one line

INDRIYA is a phone teacher for elders (Amma/Nanna) in their own language: it guides them on the real screen of any app, one highlighted step at a time, by voice — until they can do it themselves.

Tagline stays **See. Hear. Remember.** Positioning: "A phone teacher for Amma and Nanna, in their language."

## Core rule — guide only, never click

This rule overrides convenience:

- INDRIYA **never taps, types, scrolls, sends or installs** on the elder's behalf. Every tap is theirs. That is how they learn and stay in control.
- INDRIYA highlights the real button on the real app screen (dim everything else, violet ring, touch-through) and speaks one step at a time.
- Correct tap: detect the screen change, praise briefly in voice, highlight the next step automatically.
- Wrong tap: never scold. Calm voice, e.g. "No problem, that was Sita. Tap Back, we will go back." Highlight Back; the elder taps it; re-highlight the correct target and continue the same step. Progress is not lost.
- Stuck twice on one step: simplify the words, enlarge the highlight, offer "Shall I call family?" Still no auto-click.
- Dangerous actions (send, delete, install, pay): voice confirmation before the elder taps, e.g. "Send this photo to Ravi?" Guide stops completely on OTP, banking and payment screens with a warning to call family. Never read, ask for, or guide entering an OTP.

## What exists today vs what is planned

Implemented (Android 0.2): Vision screenshot OCR, Listen dictation, Recall encrypted local memories, Sarvam 105B Ask / Mayura Translate / Bulbul read-aloud / Saaras clip transcription via the private Worker. See HANDOFF.md.

Planned (not implemented yet — never claim otherwise in posts, README or demo): Elder Mode home, overlay guide, accessibility-based step detection, wrong-tap recovery, learning levels, family progress. Do not claim continuous screen guidance, environmental sound detection or semantic memory search.

## Today's build order (2026-12-26)

Build in this order; stop at the first item that is not working on a physical phone rather than adding more flows.

1. **Elder Mode home** — one huge mic button, "Hello, Amma / What do you want to do?", three large options: Make a call, Read a message, Remember this. English UI text, large type, midnight black `#080611`, panel `#1A1627`, lavender `#C5ABFF`, electric violet `#7C3AED` only for the primary button, solid colours, original logo. No token field, no typing, no bottom navigation in Elder Mode.
2. **Permissions setup (family does this once)** — a setup screen that explains and deep-links to: Display over other apps (overlay highlight) and Accessibility Service (find the target button, detect taps/screen changes). Guide only starts when the elder asks. Visible STOP button and floating INDRIYA bubble whenever the guide is active, even after INDRIYA is minimised/closed (foreground service).
3. **WhatsApp call flow** — elder says "Call my son" → family-configured contact mapping (e.g. son = Ravi) → open WhatsApp → highlight Ravi → elder taps → highlight the green call button → elder taps → "Call started. Red button ends it." State machine with expected-screen checks after every step.
4. **Wrong-tap recovery** — if the screen after a tap is not the expected screen, speak the calm correction, highlight Back, wait for the elder's Back tap, then resume the same step.
5. **Only if 1–4 work on a real phone:** WhatsApp photo send (confirm recipient by voice before Send) and brightness setting flow. YouTube voice search ("old Telugu songs" → search → play/pause/full-screen/volume) is next after that.

Learning levels: implement Level 1 only today (full highlight + voice), but store a per-task success count so fading help can be added: Level 1 full highlight + voice → Level 2 small ring + voice → Level 3 voice only ("What is the next step?") → Level 4 independent. Three correct completions move up; a wrong tap returns to fuller help for that step.

## Complete phone teacher curriculum (roadmap, not today's claim)

Each task is a guided flow on the real screen with fading help, tracked per task:

1. Daily — call/video call, brightness, volume, torch, Wi-Fi on/off.
2. WhatsApp — read message aloud, voice reply, send photo/video (confirm recipient first).
3. Apps — install only from Play Store from a family-approved list (warn on look-alike apps), open any app, ChatGPT/AI voice ask with the answer read aloud.
4. Media — take a photo, YouTube search by voice, play/pause/full-screen/volume, send a video to family.
5. Settings — font size, ring volume, mobile data on/off; one setting per flow, show before/after.
6. Safety — OTP and fake-link warnings, stop and call family; never guide payments, banking, deletions or unknown installs.

Unknown apps: use the accessibility tree first. If elements are missing, ask permission before any screenshot and use Vision to locate the button, or say plainly that INDRIYA cannot guide that screen yet. Never guess a tap target.

## Architecture notes for agents

- Suggested split: `ElderHome` UI in Compose; `GuideService` (accessibility service, read-only: find target bounds, observe click/window-change events); `OverlayController` (dim layer + touch-through highlight ring + bubble + STOP); `FlowEngine` (step state machine, expected-screen checks, wrong-tap recovery, success counts). Keep existing Vision/Listen/Recall/Assistant code and data untouched unless a task says otherwise.
- Voice: Saaras listens, Sarvam 105B plans/explains, Bulbul speaks one step at a time, Mayura translates when needed — all through the existing Worker. Provider keys stay in Worker secrets; never put a key or demo token in the app, repo, logs or screenshots.
- Privacy: process the accessibility tree on-device; send only the elder's spoken intent and the minimum sanitised step context to the planner. Strip password fields and mask phone numbers, emails, UPI IDs and OTP-like text before anything leaves the phone. No screenshot upload by default. Sensitive screens (OTP/banking/payment) stop the guide.
- Deterministic first: known flows (WhatsApp call, brightness) should work with a local step engine and no network; use the Sarvam planner for intent understanding and unknown screens, with a clear fallback message when offline or unsure.
- Accessibility permission is sensitive: explain it in plain words during family setup, use it only during an active guide the elder started, and keep the STOP control always visible.

## Market honesty

Similar helpers exist — BIG Launcher (big buttons, not a teacher), DigitalSobat (animated lessons, not live guidance), Show Me (voice + highlight ring, paid, English-focused), and open-source/hackathon overlay guides. Never pitch "nothing like this exists." The gap INDRIYA owns: an Indian-language live voice teacher on the real screen, with fading help so elders become independent, a complete-phone curriculum, family progress, and India pricing paid by children for their parents.

## Acceptance checks before saying it works

- Physical Android phone, real WhatsApp: elder completes the call flow tapping every step themselves; INDRIYA never taps.
- Wrong tap on purpose (open the wrong chat): calm correction, Back highlighted, resume works.
- STOP ends the guide from any app; guide survives minimising INDRIYA; no guide activity when not started.
- OTP/payment-like screen: guide stops with the family warning.
- Existing checks still pass: `bash gradlew testDebugUnitTest assembleDebug` and `node --test worker/test.mjs`. Record device, Android version and results in HANDOFF.md without personal data.

## Owner communication

Short updates in casual Telugu + English (Roman script). Repository documentation in English. Approval before publishing any post; only publish on the platform the owner approves, then return the public permalink. Mandatory launch tags: @SarvamAI, @SarvamForDevs, #SarvamYearEndHackathon.
