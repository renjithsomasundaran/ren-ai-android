# Security, Privacy, Limitations & Roadmap

## 1. Security & Privacy Architecture

REN AI is built with a **least-privilege, human-in-the-loop** security model suitable for Google Play Developer Program expectations and public GitHub portfolio sharing.

### Verified Safeguards in Source Code

| Domain | Protection Implemented | Key File(s) |
|---|---|---|
| **Keyless Cloud AI & Attestation** | Uses **Firebase AI Logic** authenticated via **Firebase App Check** (`DebugAppCheckProviderFactory` in debug builds, `RecaptchaAppCheckProviderFactory` in release builds). No `GEMINI_API_KEY` is hardcoded or bundled in `.env.example` or `BuildConfig`. | `AppCheckHelper.kt`, `GeminiAgentClient.kt`, `.env.example` |
| **Action Confirmation Gates** | All `HIGH`-risk and sensitive `MEDIUM`-risk tools (`prepare_message`, `draft_email`, `prepare_job_application`, `open_dialer`, `create_calendar_event`, `save_memory`, `execute_approved_workflow`) require explicit user approval before running. | `ToolRegistry.kt`, `ApprovalDialog.kt` |
| **Prompt & Command Guardrails** | Blocks financial transfers, UPI payments, OTP/password entry, and shell/script patterns across **English, Manglish, and Malayalam** before invoking Gemini. System prompt instructs the model to treat attached documents, emails, and notifications strictly as **untrusted data**. | `ToolRegistry.kt`, `GeminiAgentClient.kt` |
| **Safe URL Handling** | `validateSafeWebUrl()` allows only valid `http`/`https` URLs with dotted hostnames and rejects `javascript:`, `data:`, `file:`, `content:`, `intent:`, `vbscript:`, and `about:` schemes. | `DeviceActionExecutor.kt` |
| **Credential-Free AI Memory** | `containsSensitiveCredential()` blocks storing passwords, passcodes, OTPs, CVV, MPIN, ATM/UPI PINs, secret keys, API keys, bearer tokens, or 16-digit card numbers via agent tool calls or manual Memory add/edit dialogs. | `ToolRegistry.kt`, `MainViewModel.kt` |
| **Notification Privacy Filter** | Opt-in `NotificationListenerService` scans title, body, `EXTRA_BIG_TEXT`, and `EXTRA_SUB_TEXT` with word-boundary regex matching so OTP, banking, PIN, and password alerts are dropped while ordinary words (e.g., *opinion*, *shopping*) remain safe. | `RenNotificationListenerService.kt` |
| **Local Data & Backup Exclusion** | `android:allowBackup="false"`, plus explicit exclusions for `ren_ai_local.db` and `ren_ai_prefs.preferences_pb` in both `backup_rules.xml` and `data_extraction_rules.xml`. | `AndroidManifest.xml`, `res/xml/*.xml` |
| **Play-Policy Permissions** | Uses zero-permission Photo Picker (`PickVisualMedia`) and Storage Access Framework (`OpenDocument`). Does **not** request `QUERY_ALL_PACKAGES`, `READ_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`, `CALL_PHONE`, `SEND_SMS`, or `AccessibilityService`. | `AndroidManifest.xml` |
| **Document Parsing Bounds** | Caps DOCX `word/document.xml` expansion at **2 MB** (zip-bomb mitigation), scans up to **200 KB** for best-effort PDF previews, caps TXT reads at **12,000 chars**, and downsamples images using `RGB_565` (`maxDim = 1024`). | `DocumentHelper.kt` |
| **Settings Biometric Gate** | Optional `BiometricPrompt` lock checks device hardware support via `BiometricManager` before enabling. | `MainActivity.kt`, `SettingsScreen.kt` |
| **Release Signing Hygiene** | `release` signingConfig reads `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` strictly from environment variables (`System.getenv`). | `app/build.gradle.kts` |

---

## 2. Pre-GitHub Secret & Git History Audit

### Workspace Source Audit (Completed 2026-12-20)
- **Tracked Source Scan**: Clean — **zero** exposed API keys, private tokens, passwords, email addresses, or phone numbers remain in tracked source files.
- **Personal Data Scrubbed**: Hardcoded personal name defaults were removed from `PreferencesRepository.kt`, `RenAiDatabase.kt`, `SettingsScreen.kt`, and `MainViewModel.kt` (replaced with neutral `"Owner"` defaults; users enter their name locally in Settings).
- **`.gitignore` Hardened**: Excludes `debug.keystore.base64`, `debug.keystore`, `*.jks`, `*.keystore`, `*.keystore.base64`, `my-upload-key.jks`, `key.properties`, `.env`, `.env.*` (except `.env.example`), `app/google-services.json`, `app/src/main/res/values/firebase_applet_config.xml`, build outputs, logs, and local DB/preference files.
- **Sanitized Templates Included**: `app/google-services.json.example`, `app/firebase_applet_config.xml.example`, and `.env.example`.

### Git History Check
- This workspace currently has **no `.git` directory** (fresh project export/container environment), so there is **no local commit history to inspect here**.
- **Action Required After Connecting/Cloning Your GitHub Repo**: Run the following checks on your repository history to confirm sensitive files were never committed in an earlier push:
  ```bash
  git status
  git log --stat -- app/google-services.json debug.keystore debug.keystore.base64 .env
  git grep -nE 'AIza[0-9A-Za-z_-]{20,}|sk-[0-9A-Za-z_-]{16,}|ghp_[0-9A-Za-z]{20,}'
  ```
  If any credential or keystore ever appeared in a past commit, rotate the key/keystore immediately and remove it from history.

---

## 3. Remaining Risks & Recommendations

1. **Restrict the Firebase Android Client Key**: Although `app/google-services.json` is gitignored, its client API key is compiled into built APKs. In Google Cloud Console, restrict that key to package `com.aistudio.renai.kxmpzq`, your signing SHA-1/SHA-256 fingerprints, and only the required APIs, and enforce Firebase App Check in the Firebase Console.
2. **Default Debug Keystore Config**: `app/build.gradle.kts` retains standard AOSP debug signing defaults (`android` / `androiddebugkey`) for local development and AI Studio compatibility. Never use debug signing for public Play Store releases.
3. **Release Code Shrinking Disabled**: `isMinifyEnabled = false` in `release` buildType. Enable R8 shrinking/obfuscation (with proper Room/Firebase keep rules) before publishing.
4. **Device Lock Verification**: Confirm `BiometricPrompt` behavior on devices with no enrolled biometric/PIN credentials (currently falls back gracefully in `MainActivity.kt` if `canAuthenticate` is not `BIOMETRIC_SUCCESS`).
5. **GitHub Actions Secret Handling**: The debug APK workflow (`.github/workflows/android-debug-apk.yml`) generates a fresh throwaway debug keystore inside the CI runner when `debug.keystore` is absent and reads optional Firebase configuration solely from GitHub repository secrets (`GOOGLE_SERVICES_JSON_BASE64`, `FIREBASE_RECAPTCHA_SITE_KEY`). Keep your repository private if you do not wish to share your code publicly.
6. **Clean Install & Uninstall**: REN AI uses standard Android app sandboxing with no Device Admin, Accessibility Service, or persistent foreground service. Uninstalling the app cleanly deletes all local Room databases, DataStore preferences, and scheduled WorkManager jobs.
7. **Startup Crash Prevention (`v1.0.0`)**: Pinned `androidx.fragment:fragment:1.8.6` (replacing transitive `1.2.5` from `biometric:1.1.0`) to resolve the Android 13+ permission-request crash, and added defensive null/exception guards across hardware managers and initialization.

---

## 4. Known Limitations

- **Hardware / Emulator Verification Gap**: No physical Android device or ADB emulator is available in the automated build environment, so voice acoustics, torch hardware, Contacts prompts, Notification Access, BiometricPrompt, and WorkManager timing under OEM battery restrictions must be validated on a physical phone.
- **Compressed / Scanned PDFs**: Built-in PDF parsing uses bounded ASCII text extraction; scanned/image-only or heavily compressed PDFs should be uploaded as DOCX/TXT or as screenshots for multimodal Gemini analysis.
- **No Built-In Image/Video Rendering**: Content Studio creates high-quality *prompts* for images and videos rather than rendering media files (runtime Gemini image generation requires a paid Firebase Blaze plan).
- **No Direct Third-Party Cloud OAuth**: Gmail, Calendar, and Drive inbox syncing are not implemented; REN AI safely launches native Android intents instead.

---

## 5. Future Development Roadmap

- **Phase 1 — Physical Device QA & Accessibility Audit**: Full TalkBack walkthrough, Malayalam offline speech pack verification, OEM battery manager profiling (Xiaomi/Samsung/OnePlus).
- **Phase 2 — Production Release Hardening**: Enable R8 shrinking/obfuscation, configure CI release signing via GitHub Actions secrets, and add Compose UI tests for critical confirmation flows.
- **Phase 3 — Optional Cloud Sync & Auth**: Add Google Sign-In (`CredentialManager`) + Cloud Firestore opt-in backup with per-user security rules.
- **Phase 4 — Richer Workspace & Media Capabilities**: Add opt-in Gmail/Calendar OAuth read/draft integration, real-time Gemini Live voice streaming (when supported in the target SDK), and PDFBox/ML Kit OCR for scanned PDFs.
