# REN AI — Release Notes (v1.0.0)

**Version**: `1.0.0` (`versionCode = 1`)  
**Release Type**: First Stable Personal Android Release (Debug APK for personal testing)  
**Application ID**: `com.aistudio.renai.kxmpzq`  
**Compatibility**: Android 7.0+ (`minSdk 24`), `targetSdk 37` (recommended: Android 13+)

---

## Highlights in v1.0.0

### Core Features Included
- **Bilingual AI Mobile Agent**: Natural Malayalam (`ml-IN`), English (`en-IN`), and mixed-language/Manglish voice & text commands with structured JSON planning (`gemini-4-hydrogen` with automatic fallback to `gemini-3.5-flash-lite`) via **Firebase AI Logic** + **App Check**.
- **Voice Interaction**: Animated voice orb using Android `SpeechRecognizer` and spoken responses via `TextToSpeech` with customizable playback speed.
- **Safety-First 22-Tool Execution Engine**: App launching, WhatsApp/SMS/email drafts, dialer, alarms/timers/calendar drafts, flashlight toggle with `TorchCallback` hardware sync, volume controls, battery telemetry, Android 10+ Settings panels, and permission-gated contacts search.
- **Personal Job Search & Career Hub**: CV analysis (PDF/DOCX/TXT), verified job portal links across **Kerala, All India, Dubai, and UAE**, cover letter & recruiter note drafting, and local application tracking with duplicate detection.
- **Content Studio & Productivity**: Malayalam/English scripts, captions, posts, emails, image/video *prompts*, WorkManager reminders (`Once`, `Daily`, `Weekly`), notes, daily AI briefings, and pauseable automation workflows.
- **Privacy-First Local Storage**: On-device Room DB + DataStore Preferences, excluded from cloud backups, plus opt-in `NotificationListenerService` with word-boundary OTP/banking filters and optional `BiometricPrompt` lock for Settings.

### Stability, Crash & Security Fixes
- **Critical Startup Crash Fixed**: Resolved the Android 13+ launch crash (`IllegalArgumentException: Can only use lower 16 bits for requestCode`) caused by `androidx.fragment:fragment:1.2.5` (pulled transitively by `biometric:1.1.0`) by pinning `androidx.fragment:fragment:1.8.6`. Verified with `StartupDiagnosticTest` in Robolectric.
- **Defensive Initialization**: Added null-safety and `try/catch` guards for `AudioManager`, `CameraManager`, `ClipboardManager`, `TextToSpeech`, `BatteryManager`, Room seed callbacks, notification channels, and permission launch flows so missing hardware/services never crash the app.
- **AI Tool Argument Bounds**: Clamped AI-supplied durations for `create_reminder` (`1..525,600` min) and `create_calendar_event` (`0..525,600` min).
- **Honest Runtime Integration Status**: Settings now reflects actual runtime Firebase initialization (`Initialized` vs `Not configured`) and displays `REN AI v1.0.0 (build 1)`.
- **Quick-Settings Error Feedback**: Device Control tiles now surface user-friendly error messages if an Android settings panel or system app cannot be opened.

### Battery, Memory & Storage Optimizations
- **Eliminated Per-Token Disk Writes in Daily Briefing**: Live streamed briefing text is now held in an in-memory `StateFlow` during generation and persisted to DataStore **once** when streaming finishes.
- **Debounced Voice Speed Slider**: TTS speed changes are now persisted to DataStore when the user finishes dragging the slider (`onValueChangeFinished`) rather than on every drag event.
- **Existing Memory/Battery Protections Retained**: Bounded DOCX (`2 MB`), PDF (`200 KB`), TXT (`12,000` chars), `RGB_565` bitmap downsampling (`maxDim = 1024`), `SharingStarted.WhileSubscribed(5000)` flows, and zero persistent foreground services or wake locks.

### Release Engineering & CI
- **GitHub Actions Workflow**: Added `.github/workflows/android-debug-apk.yml` to run `:app:testDebugUnitTest` and build/upload a downloadable `REN-AI-v1.0.0-debug-apk` artifact on push or manual dispatch (supports optional `GOOGLE_SERVICES_JSON_BASE64` and `FIREBASE_RECAPTCHA_SITE_KEY` secrets and generates a temporary debug keystore if absent).
- **Safe Install & Uninstall**: Standard sandboxed Android app with no device-admin, accessibility, or persistent foreground service privileges; uninstalling cleanly removes all local data.

---

## Verification Summary

- **Automated Unit & Robolectric Tests**: `./gradlew :app:testDebugUnitTest` — **11/11 passed**, 0 failed, 0 skipped (including `StartupDiagnosticTest` exercising Activity startup and tab navigation under Android SDK 36).
- **Debug APK Build**: `./gradlew :app:assembleDebug` — built locally; downloadable via AI Studio export or GitHub Actions artifact after syncing.
- **Untested on Physical Hardware**: Live Malayalam/English microphone acoustics, TTS voices, camera flashlight hardware, real Firebase App Check/Gemini network calls, runtime Contacts & Notification Access flows, BiometricPrompt, and WorkManager timing under OEM battery managers (no physical phone or live ADB emulator is available in this build environment).
- **No Paid Services Activated**: No billing enabled, no Google Play publication performed, and repository visibility remains under your control.

---

## Known Limitations
- **Offline / Missing Firebase Config**: If built without `app/google-services.json` (e.g., a fork or CI run without the secret), the app opens safely and offline tools work, while live Gemini AI calls report that Firebase is not configured.
- **PDF Extraction**: Scanned or heavily compressed PDFs fall back to best-effort ASCII extraction; use DOCX/TXT or attach a screenshot for vision analysis.
- **No On-Device Image/Video Rendering**: Content Studio generates prompts rather than media files (media generation requires a paid Firebase Blaze plan).
- **No Direct Cloud Sync / Workspace OAuth**: Firestore sync and Gmail/Calendar/Drive OAuth remain optional future phases; REN AI uses safe native Android intents.
