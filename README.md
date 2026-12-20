# REN AI — Personal Intelligent Mobile Agent

> A native Android personal AI agent built with **Kotlin**, **Jetpack Compose (Material 3)**, **Firebase AI Logic (Gemini)**, **Room**, **DataStore**, and **WorkManager** — designed for natural **Malayalam, English, and Manglish** voice/text interaction with safety-first device automation.

**Author / Product Lead**: Renjith Somasundaran  
**Development Approach**: AI-assisted software engineering (architecture, feature design, security auditing, QA verification, and technical documentation)  
**Version**: `1.0.0` (first stable personal Android release) · **Timezone**: `Asia/Kolkata (IST)`  
**Application ID**: `com.aistudio.renai.kxmpzq` · **Target Platform**: Android (`minSdk 24`, `targetSdk 37`, optimized for Android 13+)

---

## Project Overview

**REN AI** is an action-oriented Android assistant rather than a plain chat wrapper. It translates natural-language voice and text commands into validated, risk-classified tool executions using Android's official APIs and Intents—while keeping sensitive operations behind explicit user confirmation.

Core capabilities include:
- **Bilingual Voice & Text Agent**: Understands Malayalam (`ml-IN`), English (`en-IN`), and mixed-language/Manglish commands with animated voice orb feedback and spoken Text-to-Speech replies.
- **Controlled Device Actions**: Launches installed apps, prepares WhatsApp/SMS/email drafts, opens the dialer, creates alarms/timers/calendar drafts, toggles the camera flashlight (with live hardware sync), adjusts volume, inspects battery telemetry, opens Android 10+ Settings panels, and searches contacts (with runtime permission).
- **22-Tool Typed Agent Engine**: Uses structured JSON planning (`gemini-4-hydrogen` with automatic fallback to `gemini-3.5-flash-lite`) mapped to a typed registry (`ToolRegistry.kt`) with risk levels (`LOW`, `MEDIUM`, `HIGH`), permission checks, and confirmation dialogs for sensitive tools.
- **Personal Job Search Agent**: Analyzes uploaded CVs (PDF/DOCX/TXT), opens verified search queries across **LinkedIn, Naukri, Indeed, Bayt, GulfTalent, and NaukriGulf** for **Kerala, All India, Dubai, and UAE**, drafts ATS-friendly cover letters and recruiter notes, and tracks applications locally with case-insensitive duplicate detection.
- **Content Creator Studio & Productivity**: Generates Malayalam/English YouTube scripts, Instagram captions, LinkedIn posts, emails, hashtags, and image/video *prompts*, plus local reminders (`Once`, `Daily`, `Weekly`), notes, daily AI briefings, and WorkManager workflow scheduling.
- **Privacy-First Local Memory**: All conversations, approved memories, reminders, notes, drafts, tracked jobs, and audit logs live strictly on-device in Room + DataStore, excluded from Android cloud backups.

---

## Implementation Status Summary

To keep this portfolio transparent, features are separated by actual verification status:

| Status Category | Examples |
|---|---|
| **Implemented & Unit/Robolectric Verified** | Activity startup & navigation smoke test (`StartupDiagnosticTest`, fixing the Android 13+ `fragment:1.2.5` crash via `fragment:1.8.6`), multilingual command guardrails (`ToolRegistry`), sensitive-credential filtering for memory, word-boundary notification privacy filter, DOCX XML entity decoding, safe `http`/`https` URL validation, regional job-portal URL builder, `app_name` resource check, and Room DB CRUD + duplicate detection (`11/11` tests passing). |
| **Implemented (Requires Physical Device Verification)** | Live Malayalam/English `SpeechRecognizer` & `TextToSpeech`, live Firebase App Check / Gemini API connectivity, hardware flashlight torch toggle + callback, `READ_CONTACTS` runtime query, `NotificationListenerService` toggle, `BiometricPrompt` lock, WorkManager delivery timing under OEM battery managers, and launching third-party apps/intents. |
| **Implemented with Technical Constraints** | Best-effort ASCII text extraction for compressed/scanned PDFs (DOCX/TXT or screenshot Vision recommended); Content Studio outputs image/video *prompts* rather than rendering media files (runtime media generation requires a paid Firebase Blaze plan). |
| **Planned / Optional (Not Implemented)** | Google Sign-In & Cloud Firestore sync, Gmail/Calendar/Drive OAuth API inbox integration, Gemini Live bidirectional audio streaming, `MediaProjection` live screen capture, and Play Store R8 obfuscated release build. |

---

## Technology Stack

| Layer | Technology / Library (exact project versions) |
|---|---|
| **Language & Build** | Kotlin `2.4.21`, AGP `9.1.1`, Gradle Kotlin DSL, KSP `2.3.14` |
| **UI & Design System** | Jetpack Compose (BOM `2026.06.01`), Material 3, dynamic light/dark themes, edge-to-edge, predictive back (`enableOnBackInvokedCallback`), bundled `Space Grotesk`, `Plus Jakarta Sans`, and `Noto Sans Malayalam` fonts |
| **AI & Attestation** | Firebase BoM `35.1.0`, Firebase AI Logic (`firebase-ai`: `gemini-4-hydrogen` primary, `gemini-3.5-flash-lite` fallback), Firebase App Check (`debug` & `recaptcha` providers) |
| **Local Persistence** | Room `2.7.0` (8 SQLite entities + Coroutines `Flow`), Jetpack DataStore Preferences `1.1.7` |
| **Background & Security** | WorkManager `2.10.0`, AndroidX Biometric `1.1.0`, Android `NotificationListenerService`, Secrets Gradle Plugin `2.0.1` |
| **Device & Voice APIs** | Android `SpeechRecognizer`, `TextToSpeech`, `CameraManager.TorchCallback`, `AudioManager`, `BatteryManager`, `ConnectivityManager`, Photo Picker (`PickVisualMedia`), Storage Access Framework (`OpenDocument`), standard Intents |
| **Testing** | JUnit `4.13.2`, Robolectric `4.16.1` (`@Config(sdk = [36])`), `kotlinx-coroutines-test` `1.10.2`, AndroidX Test Core `1.6.1` |

---

## System Architecture

```mermaid
flowchart TD
    UI[Jetpack Compose UI - Material 3<br/>Assistant, Device Control, Career, Studio, Hub] --> VM[MainViewModel<br/>StateFlow + Coroutine Jobs]
    VM --> VOICE[VoiceManager<br/>SpeechRecognizer ml-IN/en-IN + TTS]
    VM --> AI[GeminiAgentClient<br/>Firebase AI Logic + Structured JSON Schema]
    AI --> REG[ToolRegistry<br/>22 Typed Tools + Risk Levels + Safety Guards]
    REG -->|Confirmation Gate for MEDIUM/HIGH| VM
    VM --> EXEC[DeviceActionExecutor<br/>Official Android APIs & Intents]
    VM --> REPO[RenAiRepository]
    REPO --> ROOM[(Room DB: 8 Entities)]
    REPO --> DS[(DataStore Preferences)]
    VM --> WORK[WorkflowScheduler / WorkManager]
    NOTIF[RenNotificationListenerService<br/>Word-Boundary OTP/Bank Filter] --> VM
    DOC[DocumentHelper<br/>Bounded DOCX/PDF/TXT + RGB_565 Bitmap] --> VM
    APPCHECK[AppCheckHelper<br/>Debug / reCAPTCHA Provider] --> AI
```

---

## Repository Structure

```text
.
├── .env.example                                  # Secret-management template (no real keys)
├── .gitignore                                    # Blocks keystores, .env, local Firebase configs & DBs
├── .github/workflows/
│   └── android-debug-apk.yml                     # CI workflow: tests + downloadable debug APK artifact
├── docs/
│   ├── RELEASE_NOTES_v1.0.0.md                   # v1.0.0 changelog, fixes, limits & verification summary
│   ├── ARCHITECTURE_AND_FEATURES.md              # Architecture, schema, AI pipeline & feature matrix
│   ├── VOICE_AND_AUTOMATION.md                   # Malayalam/English voice design & business use cases
│   ├── SECURITY_AND_PRIVACY.md                   # Security audit, secret checks, roadmap & limitations
│   ├── TESTING.md                                # Actual unit/Robolectric results & device QA checklist
│   └── CAREER_PORTFOLIO.md                       # Resume summary, interview Q&A & 3-min demo script
├── app/
│   ├── build.gradle.kts                          # App config, Firebase, Room, WorkManager, Secrets plugin
│   ├── google-services.json.example              # Sanitized Firebase Android config template
│   ├── firebase_applet_config.xml.example        # Sanitized reCAPTCHA App Check site key template
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml               # Least-privilege permissions & package <queries>
│       │   ├── java/com/example/
│       │   │   ├── MainActivity.kt               # FragmentActivity, edge-to-edge, BiometricPrompt
│       │   │   ├── AppCheckHelper.kt             # Firebase App Check init (debug vs release)
│       │   │   ├── agent/                        # Agent engine, Gemini client, tools, voice, worker, docs
│       │   │   ├── data/                         # Room entities, DAO, DB, DataStore prefs, repository
│       │   │   └── ui/                           # MainViewModel, theme, reusable components, 10 screens
│       │   └── res/                              # Fonts, custom adaptive icon, notification icon, backup rules
│       └── test/java/com/example/                # Unit & Robolectric test suites (11 tests)
└── gradle/libs.versions.toml                     # Centralized dependency version catalog
```

---

## Android Installation & Configuration Guide

### Prerequisites
- **Android Studio** (latest stable supporting AGP `9.1.1` / JDK 17+)
- **Android device or emulator** running Android 7.0+ (`minSdk 24`); **Android 13+** recommended for predictive back, Photo Picker, and notification runtime permissions
- A **free-tier Firebase project** with **Firebase AI Logic** enabled (no paid Blaze plan required for text/vision planning or prompt generation)

### Setup Steps
1. **Clone the repository**
   ```bash
   git clone <your-repo-url>
   cd <repo-folder>
   ```
2. **Add Firebase configuration files (kept gitignored)**
   - Download `google-services.json` for package `com.aistudio.renai.kxmpzq` (or update `applicationId` in `app/build.gradle.kts` to match your own Firebase project) and place it at `app/google-services.json`. A sanitized reference is provided in `app/google-services.json.example`.
   - For release builds using reCAPTCHA App Check, copy `app/firebase_applet_config.xml.example` to `app/src/main/res/values/firebase_applet_config.xml` and insert your reCAPTCHA Enterprise **site key**.
3. **Register your App Check debug token (debug builds only)**
   - Enable Firebase App Check for your Android app in the Firebase Console and register your debug token (or pass `FIREBASE_APPCHECK_DEBUG_TOKEN` via launch Intent extras in development; never commit it to Git).
4. **Configure optional environment variables**
   - Review `.env.example`. **No `GEMINI_API_KEY` is needed** because Firebase AI Logic authenticates through App Check.
   - For signed release builds, set `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` as environment variables (do not commit keystores or passwords).
5. **Build & run automated tests**
   ```bash
   ./gradlew :app:assembleDebug
   ./gradlew :app:testDebugUnitTest
   ```
6. **Install on a physical device**
   - Open the project in Android Studio and click **Run**, or install the debug APK:
     ```bash
     adb install -r app/build/outputs/apk/debug/app-debug.apk
     ```
   - On Android, optionally install the **Malayalam (India)** offline speech pack in *Settings → System → Languages / Speech Services* for reliable voice input.

---

### Install REN AI v1.0.0 on Your Personal Android Phone (Via GitHub Actions APK)
1. Push/sync this project to a **private** GitHub repository.
2. *(Optional)* In GitHub **Settings → Secrets and variables → Actions**, add:
   - `DEBUG_KEYSTORE_BASE64`: base64-encoded `debug.keystore` so every CI run uses the same signing certificate (avoids certificate mismatch errors on reinstall/update).
   - `GOOGLE_SERVICES_JSON_BASE64`: base64-encoded contents of your `app/google-services.json` (for live Gemini AI).
   - `FIREBASE_RECAPTCHA_SITE_KEY`: optional reCAPTCHA Enterprise site key for App Check.
3. Open the **Actions** tab → **Build REN AI Debug APK** → open the latest successful run (or click **Run workflow**).
4. Scroll to **Artifacts** and download **`REN-AI-v1.0.0-debug-apk`**. Extract the `.zip` on your phone (or transfer `REN-AI-v1.0.0-universal-debug.apk` via USB/Drive) and optionally compare its SHA-256 against `SHA256SUMS.txt`.
5. Tap `REN-AI-v1.0.0-universal-debug.apk` to install. If prompted, allow **Install unknown apps** for your browser or file manager.
6. If Samsung My Files still displays *"App not installed"*, check **Secure Folder / Work Profile / Dual Messenger** for any earlier copy, ensure at least **500 MB** of free storage, or connect via USB and run `adb install -r REN-AI-v1.0.0-universal-debug.apk` to see the exact system `INSTALL_FAILED_*` reason code (keep Google Play Protect enabled).
7. Launch **REN AI**, grant optional Microphone/Notifications/Contacts permissions when prompted, and install the **Malayalam (India)** offline speech pack in *Settings → System → Languages / Speech Services* for best voice input.
8. To uninstall at any time, long-press the **REN AI** icon → **Uninstall** (all local data is removed automatically).

---

## Detailed Documentation

- **[Release Notes v1.0.0](docs/RELEASE_NOTES_v1.0.0.md)** — Highlights, startup crash fix, battery/storage optimizations, and verification status.
- **[Architecture & Feature Inventory](docs/ARCHITECTURE_AND_FEATURES.md)** — MVVM data flow, 8-entity Room schema, 22-tool catalog, Gemini fallback logic, and full feature status matrix.
- **[Voice Interaction & Business Automation](docs/VOICE_AND_AUTOMATION.md)** — Malayalam/English/Manglish voice pipeline, error handling, and real-world personal/business automation workflows.
- **[Security, Privacy & Roadmap](docs/SECURITY_AND_PRIVACY.md)** — Threat-model safeguards, Play Policy compliance, pre-GitHub secret & Git-history audit results, limitations, and future roadmap.
- **[Testing Checklist & Verified Results](docs/TESTING.md)** — Exact recorded JVM/Robolectric test outputs (`11/11` passing) and manual hardware QA checklist.
- **[Career Portfolio Pack](docs/CAREER_PORTFOLIO.md)** — ATS-ready resume description, technical interview Q&A grounded in the actual codebase, and a 3-minute demo video script.
