# Career Portfolio Pack — REN AI

> Prepared honestly for **Renjith Somasundaran** as an **AI-assisted software development portfolio project**. All technical claims below map directly to real code inside this repository.

---

## 1. Professional Resume Project Description

### Option A — Concise Resume Entry (ATS-Friendly)
**REN AI — Personal Intelligent Mobile Agent (Android · Kotlin · Gemini AI)** *(AI-Assisted Project)*  
- Architected and delivered a native Android personal assistant in **Kotlin** and **Jetpack Compose (Material 3)** featuring **Malayalam (`ml-IN`), English (`en-IN`), and Manglish** voice/text interaction using Android `SpeechRecognizer` and `TextToSpeech`.
- Integrated **Firebase AI Logic** (Gemini `gemini-4-hydrogen` with automatic timeout/quota fallback to `gemini-3.5-flash-lite`) protected by **Firebase App Check**, using structured JSON schema output mapped to a **22-tool typed registry** with risk tiers (`LOW`/`MEDIUM`/`HIGH`) and human-in-the-loop confirmation gates.
- Built local-first persistence with **Room (8 entities)**, **DataStore**, and **WorkManager** (`Once`/`Daily`/`Weekly` reminders and pausable workflows), plus a multi-region Job Search module (India & UAE portals, DOCX/TXT/PDF parsing, cover letter drafting, duplicate detection).
- Implemented privacy and safety controls including multilingual dangerous-command guards, credential-free memory checks, word-boundary OTP/banking notification filtering, safe `http`/`https` URL validation, cloud-backup exclusion, and Play-policy-compliant permissions; verified core logic with **10 passing JUnit/Robolectric tests**.

### Option B — Short Portfolio Bio Line
> Designed and shipped **REN AI**, a privacy-first native Android AI agent supporting Malayalam/English voice commands, controlled device actions, job-search workflows, and local memory — built via AI-assisted engineering with Kotlin, Jetpack Compose, Firebase AI Logic, Room, and WorkManager.

---

## 2. Technical Interview Questions & Answers (Grounded in This Codebase)

**Q1. How does REN AI prevent the LLM from executing risky or destructive actions?**  
*Answer:* Three layers work together before any tool runs:
1. `ToolRegistry.isBlockedSensitiveCommand()` hard-blocks financial transfers, UPI payments, OTP/password entry, and shell/script patterns across English, Manglish, and Malayalam before the command even reaches Gemini.
2. Gemini returns structured JSON (`Schema.obj`) mapped strictly to a closed catalog of 22 typed tools in `ToolRegistry.kt` — never arbitrary code or shell commands.
3. Sensitive tools (`prepare_message`, `draft_email`, `prepare_job_application`, `open_dialer`, `create_calendar_event`, `save_memory`, `execute_approved_workflow`) set `requiresConfirmation = true`, pausing execution behind `ApprovalDialog` until the user taps approve. In addition, `ASSISTANT` operating mode suppresses all tool selection.

**Q2. Why did you use Firebase AI Logic with App Check instead of putting a `GEMINI_API_KEY` in `BuildConfig`?**  
*Answer:* Any API key embedded in an Android APK (`BuildConfig` or XML strings) can be extracted by decompiling the app. Firebase AI Logic routes calls through Firebase's backend with **App Check** attestation (`DebugAppCheckProviderFactory` in debug builds, `RecaptchaAppCheckProviderFactory` in release builds), eliminating client-side Gemini API keys while enforcing app integrity.

**Q3. How does `GeminiAgentClient` handle model latency, timeouts, and transient failures?**  
*Answer:* Models are lazily initialized (`by lazy`) and invoked via `runWithFallback()`. The primary model (`gemini-4-hydrogen`, `ThinkingLevel.LOW`) gets a 25-second timeout. Only transient failures (`TimeoutCancellationException`, `RequestTimeoutException`, `QuotaExceededException`, HTTP `429`/`503`/`504`, or overload messages) trigger fallback to `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`, 35-second timeout). Non-transient errors (`400`/`401`/`403`, App Check rejections) propagate immediately, and coroutine `CancellationException` is always rethrown to preserve structured concurrency.

**Q4. How do you protect user privacy when summarizing notifications and storing AI memory?**  
*Answer:* `RenNotificationListenerService` passes notification title, body, `EXTRA_BIG_TEXT`, and `EXTRA_SUB_TEXT` through `NotificationBuffer.isSensitive()`, which uses a **word-boundary regex** to drop OTP, verification code, UPI, PIN/MPIN, CVV, password, and banking alerts without causing false positives on ordinary words like *opinion* or *shopping*. On the memory side, `ToolRegistry.containsSensitiveCredential()` blocks passwords, PINs, API keys, bearer tokens, and 16-digit card numbers from being stored in Room, and `ren_ai_local.db` plus `ren_ai_prefs.preferences_pb` are excluded from Android cloud backups and device transfers.

**Q5. How does document parsing avoid out-of-memory crashes and zip-bomb inputs?**  
*Answer:* In `DocumentHelper.kt`, DOCX extraction caps reads of `word/document.xml` at **2 MB**, PDF preview scanning stops at **200 KB**, TXT reads cap at **12,000 characters**, and attached images are downsampled (`inSampleSize`) to max `1024px` using `Bitmap.Config.RGB_565` (halving RAM footprint compared to `ARGB_8888`). File sizes are queried via `OpenableColumns.SIZE` instead of unreliable `InputStream.available()`.

**Q6. What prevents the app from getting stuck in a "Listening" state during voice input?**  
*Answer:* `VoiceManager` publishes `isListening` as a `StateFlow<Boolean>` and clears it on `onError`, `onResults`, and `stopListening()`. `MainViewModel` collects that flow and transitions `AgentStatus.Listening` back to `Idle` automatically. SpeechRecognizer error codes `12` and `13` (`LANGUAGE_NOT_SUPPORTED` / `LANGUAGE_UNAVAILABLE`) surface actionable instructions to switch to English or download the Malayalam speech pack.

**Q7. How does WorkManager avoid firing notifications for paused or disabled workflows?**  
*Answer:* `WorkflowWorker.doWork()` queries Room (`workflowDao().getById(workflowId)`) before posting any notification; if the workflow is disabled or paused (`!wf.isEnabled || wf.isPaused`), it exits early with `Result.success()`. Notifications use a dedicated monochrome icon (`ic_stat_ren_ai`) and an immutable `PendingIntent` launching `MainActivity`.

**Q8. How did you enforce Google Play privacy/permission policies?**  
*Answer:* Zero broad storage permissions (`READ_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`), no `QUERY_ALL_PACKAGES` (instead using targeted `<queries>` entries in `AndroidManifest.xml`), no `AccessibilityService`, no `CALL_PHONE`/`SEND_SMS` (delegating safely to `ACTION_DIAL`, `ACTION_SENDTO`, and WhatsApp URL intents), and zero-permission Photo Picker / SAF for media and document selection.

**Q9. How do you ensure job search URLs and external links are safe?**  
*Answer:* `DeviceActionExecutor.validateSafeWebUrl()` parses links and rejects dangerous schemes (`javascript:`, `data:`, `file:`, `content:`, `intent:`, `vbscript:`, `about:`), requiring an `http`/`https` scheme and a dotted hostname. `buildJobSearchUrl()` encodes query/location parameters and normalizes slugs for region-specific endpoints (`ae.indeed.com` for Dubai/UAE vs. `in.indeed.com` for India/Kerala).

**Q10. What are the honest technical limitations of the current build, and what would you build next for production?**  
*Answer:* First, automated tests run on JVM + Robolectric (`10/10` passing), so physical-device QA is still required for voice acoustics, flashlight hardware, biometrics, and OEM battery managers. Second, compressed/scanned PDFs need OCR (e.g., ML Kit Text Recognition) rather than ASCII scanning. Third, release builds need `isMinifyEnabled = true` with R8 keep rules, CI signing secrets, and optional Cloud Firestore/Auth sync behind Google Sign-In (`CredentialManager`).

---

## 3. 3-Minute Project Demonstration Video Script

**Total Runtime**: ~3:00 (record on a real Android 13+ phone or the Streaming Android Emulator; pause briefly on Malayalam text so viewers can read it.)

| Time | Visual / Screen Action | Narration Script (Plain & Confident) |
|---|---|---|
| **0:00 – 0:25** | App launch showing custom **REN AI** adaptive icon, dark Material 3 UI, glowing `AiVoiceOrb`, and bottom navigation tabs. | *"Hi, I'm Renjith Somasundaran. This is REN AI — a native Android personal AI agent built with Kotlin, Jetpack Compose, Firebase AI Logic, Room, and WorkManager. Unlike a basic chatbot, REN AI turns Malayalam and English commands into real, permission-safe mobile actions."* |
| **0:25 – 0:55** | Tap the Malayalam quick chip (or speak `ഫ്ലാഷ്‌ലൈറ്റ് ഓൺ ചെയ്യൂ` / `Open WhatsApp`) → show execution plan card, tool status badge, and Malayalam reply. | *"Under the hood, every command goes through a safety guardrail check before calling Gemini via Firebase App Check — no API keys are stored in the app. The model returns a structured JSON plan mapped strictly to a closed registry of 22 typed Android tools, with automatic fallback from Gemini 4 Hydrogen to 3.5 Flash-Lite."* |
| **0:55 – 1:25** | Trigger a sensitive command (`Draft a WhatsApp message...`) to show the **Approval Dialog**, then try a blocked command (`panam ayakk` / `upi pay`) to show instant rejection. | *"Safety comes first. High-risk actions like WhatsApp drafts, emails, dialer links, calendar events, and saving memories always pause for manual approval. Financial transfers, UPI payments, OTP entry, and shell commands are hard-blocked across English, Manglish, and Malayalam."* |
| **1:25 – 1:55** | Switch to **Device Control** tab: battery card, volume sliders, Settings panels shortcut, Notification privacy filter note. | *"The Device Control screen wraps official Android APIs — live flashlight sync, battery telemetry, volume controls, Android 10+ connectivity panels, and runtime-permission contacts search. Optional notification summaries automatically filter out OTP, PIN, and banking alerts using word-boundary matching."* |
| **1:55 – 2:25** | Switch to **Career** tab: upload a DOCX CV, show portal buttons (`Dubai` + `Administration` → LinkedIn/Bayt/Indeed), draft a cover letter, tap **Track Job** (tap twice to show duplicate alert). | *"For career workflows, the Job Search Agent analyzes an uploaded CV without inventing fake qualifications, routes directly to verified India and UAE job boards, drafts ATS cover letters, and tracks leads locally in Room with duplicate detection."* |
| **2:25 – 2:45** | Quick tour of **Studio** (Malayalam YouTube script) and **Hub** (Productivity reminders with `Daily`/`Weekly` chips, Automation Builder, Memory editor & Clear All). | *"Content Studio generates Malayalam and English scripts and prompts, while the Hub organizes repeating WorkManager reminders, editable workflows, task audit history, and local-only AI memory — excluded from cloud backups and guarded against storing passwords or card numbers."* |
| **2:45 – 3:00** | Show test pass screenshot / terminal (`./gradlew :app:testDebugUnitTest` — 10/10 passed) + GitHub README. | *"This was built as an AI-assisted engineering project with full documentation, a hardened `.gitignore`, and 10 passing JVM and Robolectric tests covering safety guards, URL validation, notification filtering, and Room CRUD. Thanks for watching — check the README for architecture, interview notes, and setup instructions."* |
