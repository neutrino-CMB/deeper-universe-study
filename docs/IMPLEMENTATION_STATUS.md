# NEXUS Implementation Status

Last reconciled: 2026-12-06 (GitHub Actions run #45)

## Implemented in repository

- Native Android Kotlin / Jetpack Compose application with a deep-space visual theme.
- Bottom navigation for Home, Plan, Words, Mistakes, and Memory.
- Room database with persisted study tasks, vocabulary, mistakes, learning-memory entries, and vocabulary review logs.
- Home dashboard with task creation, date/time scheduling, completion state, and daily progress.
- Plan screen grouping persisted tasks by scheduled date.
- Vocabulary manual entry, due-review list, three recall grades, adaptive SM-2-inspired review scheduling, and review history.
- Mistake notebook create/list flow for subject, title, question/error notes, and analysis.
- Learning-memory create/list flow with category, title, and content.
- Provider catalog and local settings for TeleAI / 天翼星辰, Zhipu GLM, and DeepSeek V4.1.
- Model ID and optional custom HTTPS endpoint configuration.
- Android Keystore-backed AES-GCM storage for personal provider API keys, including local deletion.
- Explicitly confirmed minimal provider connection test; it does not send learning records.
- WorkManager task reminders scheduled when tasks are created or reopened, and cancelled when tasks are completed.
- Android notification channel creation and Android 13+ runtime notification permission request.
- GitHub Actions debug APK workflow with artifact upload.

## Not yet implemented

- Full task editing/deletion, drag-and-drop ordering, duration tracking, and a richer week calendar.
- Configurable reminder lead time, quiet hours, recurring reminders, and rescheduling UI.
- Vocabulary bulk import, spelling/listening/pronunciation practice, example management, and review analytics.
- Mistake editing/deletion, image capture/attachments, OCR, tag editor, and knowledge-point linking.
- Learning-memory editing, deletion, search, and AI-assisted retrieval.
- Full AI chat/streaming, model-specific reasoning/tool support, and AI study workflows. Provider support currently covers configuration and a minimal connection test only.
- Optional TeleAI `x-api-key` authentication selection; current connection test uses documented Bearer authentication.
- Reminder reliability testing across reboot, battery optimization, and OEM background restrictions.
- App-managed export/import and backup.
- HarmonyOS target-device install and runtime compatibility validation.
- Signed release APK and release distribution.

## Security notes

- Personal API keys are encrypted at rest using an Android Keystore-held AES-GCM key.
- Keys are never stored in source control or hardcoded into the APK.
- Official provider endpoints are the defaults. Custom HTTPS endpoints are optional and explicitly configured.
- A custom relay can see requests and credentials routed through it; only configure a trusted endpoint.
- Android cloud backup remains disabled until an app-managed export flow can handle learning data and device-bound credentials safely.
- AI context sharing must remain opt-in and limited to relevant records.

## Validation

- GitHub Actions run #45 succeeded on 2026-12-06 for commit `533ff2643ce61dcd1d646186e2d2eefb3c74fee5`.
- Run #45 built and uploaded the `nexus-debug-apk` artifact successfully.
- The run includes WorkManager reminder scheduling, completion cancellation, notification-channel support, and Android 13+ permission request code.
- CI success confirms compilation and artifact upload, not runtime notification delivery on every device.
- Earlier successful builds #5, #14, #21, #26, and #27 are historical milestones; run #45 is the latest verified build at this reconciliation.
