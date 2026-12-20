# Malayalam & English Voice Interaction and Business Automation

## 1. Voice Interaction Architecture (`VoiceManager.kt`)

REN AI pairs native Android speech APIs with Gemini's multilingual understanding to support **Malayalam**, **English**, and **Manglish** (Malayalam typed or transcribed in Latin script) without requiring a separate third-party speech SDK or paid transcription API.

### Speech-to-Text (`SpeechRecognizer`)
- **Locale Routing**:
  - `English` → `en-IN`
  - `Malayalam` / `Mixed` → `ml-IN`
- **Live Feedback**: Streams partial transcripts (`EXTRA_PARTIAL_RESULTS`) and normalized microphone RMS levels (`onRmsChanged`) to drive the animated `AiVoiceOrb` and `VoiceWaveform`.
- **Stuck-State Prevention**: `MainViewModel` observes `voiceManager.isListening` so timeouts, network drops, or recognizer errors automatically return `AgentStatus` from `Listening` to `Idle`.
- **Actionable Error Handling**: Explicitly handles Android SpeechRecognizer codes `12` and `13` (`ERROR_LANGUAGE_NOT_SUPPORTED` / `ERROR_LANGUAGE_UNAVAILABLE`) with a user-facing prompt instructing them to switch to English or download the **Malayalam (India)** speech pack.

### Text-to-Speech (`TextToSpeech`)
- Uses `Locale("ml", "IN")` for Malayalam/Mixed and `Locale("en", "IN")` for English, gracefully falling back to `en-IN` when Malayalam TTS voice data is missing on the device.
- Strips Markdown formatting characters (`*`, `_`, `` ` ``, `#`) and caps utterance length at 600 characters for crisp, natural spoken playback.
- Exposes speech rate control (`0.6x`–`1.5x`) and an enable/disable toggle in Settings.

### Voice Pack Prerequisites (Device Setup)
Because speech packs vary by OEM ROM and emulator image:
1. Open **Android Settings → System → Languages & input → Speech recognition / Google Voice Typing**.
2. Download the **Malayalam (India)** offline voice pack if unavailable.
3. Grant `RECORD_AUDIO` permission when tapping the voice orb or microphone button for the first time.

### Example Bilingual & Manglish Commands

| Language | Example Command | Mapped Tool / Flow |
|---|---|---|
| Malayalam | `നാളെ രാവിലെ 7 മണിക്ക് അലാറം വെക്കൂ` | `set_alarm` (`hour=7, minute=0`) |
| Malayalam | `ഫ്ലാഷ്‌ലൈറ്റ് ഓൺ ചെയ്യൂ` | `control_flashlight` (`enabled=true`) |
| Malayalam | `ഇന്നത്തെ ഡെയ്ലി പ്ലാൻ തരൂ` | Structured Malayalam daily briefing |
| English | `Open WhatsApp` | `open_app` (`appName=WhatsApp`) |
| English | `Search Admin jobs in Dubai` | `search_jobs` (`role=Admin, region=Dubai`) |
| English | `Battery status` | `get_battery_info` |
| Safety Guard | `പണം അയക്കൂ` / `panam ayakk` / `upi pay` | **Blocked immediately before AI/tool execution** |

> **Verification Note**: Live microphone recognition and Malayalam TTS audio quality are **implemented** in code, and error/guard paths are covered conceptually and by unit tests, while acoustic testing on a physical Android device remains **untested** in this container environment (no emulator/mic hardware).

---

## 2. Business & Personal Automation Use Cases

All workflows in REN AI follow a **human-in-the-loop** model: templates start **disabled/paused** until explicitly enabled, and sensitive actions (messages, emails, calendar events, memory saves, job applications) require manual confirmation before leaving the app.

### Use Case 1: Executive Morning Daily Briefing
- **Problem**: Starting the day scattered across reminders, open job follow-ups, and priorities.
- **How REN AI Helps**: A scheduled `DAILY_TIME` WorkManager workflow (`08:00 IST` template) triggers a notification that opens the app; tapping **Generate** streams a concise Malayalam or English briefing combining local pending reminders, active tracked applications, and daily focus items.

### Use Case 2: Multi-Region Job Search & Operations Career Workflow
- **Problem**: Professionals targeting Administration, Operations, HR Admin, Procurement, Payroll, Warehouse, Vendor Management, or MIS Reporting roles waste time manually rebuilding searches across Indian and Gulf job boards.
- **How REN AI Helps**:
  1. Upload an ATS CV (DOCX/TXT recommended; PDF best-effort preview) to extract core strengths and role alignment without fabricating qualifications.
  2. One-tap launch verified search URLs across **LinkedIn**, **Naukri**, **Indeed** (`ae.indeed.com` for Dubai/UAE, `in.indeed.com` for India/Kerala), **Bayt**, **GulfTalent**, and **NaukriGulf**.
  3. Draft tailored cover letters, recruiter notes, and LinkedIn referral messages using only real uploaded CV text.
  4. Track leads in Room with automatic case-insensitive duplicate detection and status cycling (`SAVED → PREPARED → APPLIED → INTERVIEW`).

### Use Case 3: Bilingual Content Creation Studio
- **Problem**: Producing consistent Malayalam and English video scripts, captions, hooks, and business posts requires switching between multiple tools.
- **How REN AI Helps**: Generates formatted YouTube scripts, Instagram captions, LinkedIn posts, professional emails, hashtags, ad concepts, and image/video prompts (with optional Photo Picker image reference), saves drafts locally, and exports via the Android share sheet.

### Use Case 4: Safe Routine Reminders & Follow-Up Automation
- **Problem**: Forgetting recurring follow-ups, interviews, vendor callbacks, or document renewals.
- **How REN AI Helps**: Quick preset chips (`15m`, `1h`, `3h`, `1d`) and repeat rules (`Once`, `Daily`, `Weekly`) schedule local `WorkManager` notifications (`OneTimeWorkRequest` / `PeriodicWorkRequest`) using a monochrome status icon and immutable `PendingIntent`—even honoring paused/disabled workflow states before firing.

### Use Case 5: Privacy-Safe Notification Triage
- **Problem**: Reviewing busy app notifications without exposing OTPs, banking alerts, or credentials to an AI model.
- **How REN AI Helps**: An opt-in `NotificationListenerService` scans title, body, `EXTRA_BIG_TEXT`, and `EXTRA_SUB_TEXT` through a word-boundary regex filter, automatically discarding OTP, verification code, UPI, PIN/MPIN, CVV, password, and bank transaction alerts before any summary is generated.
