# Architecture & Implemented Feature Inventory

This document describes the actual implemented architecture of **REN AI** based directly on the project's Kotlin source files.

---

## 1. Architectural Pattern

REN AI follows a **single-activity MVVM architecture** with unidirectional state flow:

- **Entry Point (`MainActivity.kt`)**: Extends `FragmentActivity` (required for `BiometricPrompt`), initializes Firebase App Check **before** any UI or Gemini operations (`configureAppCheck(this, intent)`), ensures notification channels exist, enables edge-to-edge rendering with dynamic light/dark system bar icon contrast, and hosts `RenAiApp`.
- **State Coordinator (`MainViewModel.kt`)**: Exposes immutable `StateFlow` streams collected via `collectAsStateWithLifecycle()`. Coordinates `VoiceManager`, `GeminiAgentClient`, `DeviceActionExecutor`, `RenAiRepository`, and `WorkflowScheduler`. Cleans up coroutine jobs, cached bitmaps, voice resources, and hardware `TorchCallback` registration in `onCleared()`.
- **UI Layer (`ui/screens/`, `ui/components/`, `ui/theme/`)**: 10 Jetpack Compose screens built with Material 3, dynamic light/dark themes, custom `AiVoiceOrb`, `VoiceWaveform`, `ApprovalDialog`, and bundled `Noto Sans Malayalam`, `Space Grotesk`, and `Plus Jakarta Sans` typefaces.
- **Navigation (`RenAiApp.kt` & `HubScreen.kt`)**: Bottom navigation across primary destinations (`Assistant`, `Device Control`, `Career`, `Studio`, `Hub`) with `BackHandler` support across Hub sub-screens (`Automation`, `Productivity`, `Files & Vision`, `AI Memory`, `Task History`, `Settings`) and Android 13+ predictive back enabled in the manifest.

---

## 2. AI Agent Engine (`GeminiAgentClient.kt` + `ToolRegistry.kt`)

### Model Strategy & Resilience
- **Primary Model**: `gemini-4-hydrogen` (`ThinkingLevel.LOW`, `25s` timeout)
- **Fallback Model**: `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`, `35s` timeout)
- **Lazy Initialization**: Models are created via `by lazy` so cold app startup stays fast and avoids blocking before App Check finishes initializing.
- **Streaming + Structured JSON Output**: Uses `generateContentStream` constrained by `Schema.obj(...)` (`intent`, `replyText`, `planSteps`, `toolName`, `arg1Key..arg4Value`, `needsClarification`, `riskNote`).
- **Safe Error Classification**: Falls back only on transient failures (`RequestTimeoutException`, `QuotaExceededException`, `TimeoutCancellationException`, HTTP `429`/`503`/`504`, overload messages). Non-transient errors (`400`/`401`/`403`, App Check rejections) propagate cleanly without wasted retries, and coroutine `CancellationException` is always rethrown.
- **Offline Fast-Fail**: `MainViewModel.checkApiLimit()` checks `ConnectivityManager` / `NetworkCapabilities` validation before invoking Gemini.

### End-to-End Execution Pipeline
```text
User Voice / Text Command
  -> Hard Safety Block Check (ToolRegistry.isBlockedSensitiveCommand)
  -> Connectivity & Daily API Quota Check (DataStore)
  -> Context Assembly (Settings + Approved Memory + Local CV Summary + Recent 6 Messages + Untrusted Attachment)
  -> Structured Plan Generation (GeminiAgentClient)
  -> Tool Lookup & Mode Gate (ASSISTANT mode suppresses device actions)
  -> Permission Validation (e.g., READ_CONTACTS runtime check)
  -> Confirmation Dialog (for tools marked requiresConfirmation = true)
  -> Execution via DeviceActionExecutor / RenAiRepository / WorkflowScheduler
  -> Task History Audit Log + Chat Reply + Optional TTS Playback
```

### Complete Typed Tool Registry (22 Tools)

| # | Tool Name | Risk Level | Confirmation Required | Permission / Notes |
|---|---|---|---|---|
| 1 | `open_app` | LOW | No | Launches via `<queries>` & launcher intents |
| 2 | `open_app_settings` | MEDIUM | No | Opens Android App Details settings |
| 3 | `open_device_settings` | LOW | No | Android 10+ panels for Wi-Fi & mobile data |
| 4 | `search_contacts` | MEDIUM | No | Requires runtime `READ_CONTACTS` |
| 5 | `open_dialer` | MEDIUM | **Yes** | Uses `ACTION_DIAL` (never auto-places calls) |
| 6 | `prepare_message` | HIGH | **Yes** | Opens WhatsApp / SMS draft for manual send |
| 7 | `draft_email` | HIGH | **Yes** | Opens `mailto:` chooser for manual send |
| 8 | `set_alarm` | LOW | No | `AlarmClock.ACTION_SET_ALARM` (`EXTRA_SKIP_UI = false`) |
| 9 | `set_timer` | LOW | No | `AlarmClock.ACTION_SET_TIMER` (`EXTRA_SKIP_UI = false`) |
| 10 | `create_reminder` | LOW | No | Stores in Room + schedules WorkManager notification |
| 11 | `create_note` | LOW | No | Stores locally in Room |
| 12 | `create_calendar_event` | MEDIUM | **Yes** | Opens Calendar `ACTION_INSERT` draft |
| 13 | `control_flashlight` | LOW | No | `CameraManager.setTorchMode` + `TorchCallback` sync |
| 14 | `adjust_volume` | LOW | No | `AudioManager.setStreamVolume` (handles DND errors) |
| 15 | `get_battery_info` | LOW | No | Reads `ACTION_BATTERY_CHANGED` telemetry |
| 16 | `summarize_notifications` | MEDIUM | No | Uses privacy-filtered `NotificationBuffer` |
| 17 | `search_web` | LOW | No | Opens Google Search URL in browser |
| 18 | `search_jobs` | LOW | No | Builds verified regional URLs for 6 job portals |
| 19 | `prepare_job_application` | HIGH | **Yes** | Adds lead to tracker (never auto-submits) |
| 20 | `save_memory` | MEDIUM | **Yes** | Blocked if credential regex matches |
| 21 | `execute_approved_workflow` | MEDIUM | **Yes** | Runs an existing user-approved workflow |
| 22 | `open_camera` | LOW | No | Launches `INTENT_ACTION_STILL_IMAGE_CAMERA` |

---

## 3. Local Data Architecture (`Room` + `DataStore`)

### Room Database (`ren_ai_local.db`, version 1)
8 local SQLite tables (excluded from Android cloud backup and device transfer):

| Entity | Table | Purpose |
|---|---|---|
| `ChatMessageEntity` | `chat_messages` | Conversation history, tool badges, execution plans, error flags |
| `MemoryItemEntity` | `memory_items` | Categorized local memories (`PROFILE`, `PREFERENCE`, `CAREER`, `ROUTINE`, `INSTRUCTION`, `APP`) with approval flag |
| `ReminderEntity` | `reminders` | Due timestamps, repeat rule (`NONE`, `DAILY`, `WEEKLY`), completion state |
| `NoteEntity` | `notes` | Local user notes and categories |
| `JobApplicationEntity` | `job_applications` | Tracked job leads, match %, status (`SAVED`, `PREPARED`, `APPLIED`, `INTERVIEW`), URLs, drafts |
| `WorkflowEntity` | `workflows` | Automation templates (`DAILY_TIME`, `MANUAL`, `REMINDER`, `NOTIFICATION`), paused/enabled flags |
| `TaskHistoryEntity` | `task_history` | Audit trail of executed/rejected/failed actions with risk level (latest 200 displayed) |
| `ContentDraftEntity` | `content_drafts` | Saved Malayalam/English Studio scripts, captions, posts, and prompts |

### DataStore Preferences (`ren_ai_prefs`)
Stores assistant name, owner name (defaults to `"Owner"` in source), primary language, personality, response style, voice output toggle & rate, dark theme flag, operating mode (`ASSISTANT`, `ACTION`, `AUTOMATION`), daily API quota & count (reset by IST date), biometric lock toggle, uploaded CV filename/summary, and last daily briefing.

---

## 4. Document & Image Processing (`DocumentHelper.kt`)
- Uses **zero-permission** Android Photo Picker (`PickVisualMedia`) and Storage Access Framework (`OpenDocument`).
- **TXT / MD / CSV**: Bounded UTF-8 read (up to 12,000 characters).
- **DOCX**: Unzips `word/document.xml` with a **2 MB expansion cap** (zip-bomb protection), strips tags, and decodes standard XML entities (`&amp;`, `&lt;`, `&gt;`, `&quot;`, `&apos;`, `&#160;`).
- **PDF**: Queries file size via `OpenableColumns.SIZE` and performs a bounded 200 KB ASCII text scan (clearly advising users to attach DOCX/TXT or a clear screenshot for scanned/compressed PDFs).
- **Images**: Subsamples to max `1024px` using `Bitmap.Config.RGB_565` to cut RAM usage in half during multimodal Gemini analysis.

---

## 5. Complete Feature Status Matrix

| Module | Feature | Status |
|---|---|---|
| **Assistant** | Streaming Malayalam/English/Manglish planning & chat | Implemented (live AI needs configured Firebase) |
| **Assistant** | Confirmation modal for medium/high-risk tools | Implemented |
| **Assistant** | Hard block for financial/OTP/password/shell commands | Implemented & Unit Tested |
| **Voice** | `SpeechRecognizer` (`ml-IN`/`en-IN`) + `TextToSpeech` | Implemented (Untested on physical hardware) |
| **Device Control** | Flashlight toggle + `TorchCallback` sync | Implemented (Untested on physical hardware) |
| **Device Control** | Volume sliders, battery card, Settings panels, app launcher | Implemented (Untested on physical hardware) |
| **Device Control** | Contacts search with runtime permission & empty state | Implemented (Untested on physical hardware) |
| **Notifications** | Word-boundary OTP/banking/PIN filter + `bigText`/`subText` scan | Implemented & Unit Tested |
| **Job Search Agent** | CV upload & analysis (DOCX/TXT best, PDF best-effort) | Implemented |
| **Job Search Agent** | Verified portal URL routing (6 portals × 4 regions) | Implemented & Robolectric Tested |
| **Job Search Agent** | ATS cover letter / recruiter note / referral drafting | Implemented |
| **Job Search Agent** | Tracker CRUD + case-insensitive duplicate detection | Implemented & Robolectric Tested |
| **Content Studio** | Malayalam/English scripts, captions, posts, hashtags, prompts | Implemented (media *prompts* only, not video/image rendering) |
| **Productivity** | Reminders (`Once`/`Daily`/`Weekly`), notes, calendar draft, daily briefing | Implemented (DB tested; WorkManager timing device-only) |
| **Automation** | Workflow builder, create/edit/pause/toggle, Battery Optimization shortcut | Implemented |
| **Memory & History** | View/add/edit/approve/delete/clear memory; credential blocking; audit log | Implemented & Tested |
| **Security** | Optional BiometricPrompt lock for Settings (checks hardware support) | Implemented (Untested on physical hardware) |
| **Cloud Sync** | Google Sign-In, Cloud Firestore sync, Gmail/Drive OAuth | **Planned / Not Implemented** |
| **Live Media** | Gemini Live real-time audio stream, `MediaProjection` screen capture | **Planned / Not Implemented** |
