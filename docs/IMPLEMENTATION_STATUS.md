# NEXUS Implementation Status

## Implemented in repository
- Android Kotlin / Jetpack Compose application scaffold.
- Deep-space visual direction and a first dashboard.
- Bottom navigation for Home, Plan, Words, Mistakes, and Memory.
- Room database with tables and DAOs for study tasks, vocabulary, mistakes, learning memory, and vocabulary review logs.
- Home dashboard task creation and completion backed by Room; task records are now persisted locally.
- Initial SM-2-inspired vocabulary scheduling calculation.
- GitHub Actions workflow for debug APK builds and artifact upload.
- Initial public API profiles documented for TeleAI / 天翼星辰, Zhipu GLM, and DeepSeek V4.1.
- Provider catalog code with official endpoint presets and selectable model IDs.
- Android Keystore-backed AES-GCM vault for per-provider personal API keys (storage primitive only; no key-entry screen yet).

## Not yet implemented
- Full weekly plan editor, task time editing, and task deletion UI.
- Vocabulary import, cards, practice UI, and review flow connected to Room.
- Mistake capture/edit screens, image attachment workflow, OCR, and knowledge-point links.
- Learning memory create/edit/search UI.
- AI provider settings UI, credential entry/deletion screens, connection tests, streaming chat, and configurable relay routing.
- Scheduled notifications and permission onboarding.
- Export/import and backup.

## Validation
- Debug APK build #5 succeeded for the original Compose scaffold (commit `f91dbc9`).
- GitHub Actions run #14 succeeded with the Room database and persistent task create/complete flow (commit `20a31f2`); artifact `nexus-debug-apk` was uploaded.
- Later additions (task time picker, provider catalog, Android Keystore credential vault, and vocabulary review screen) are newer than run #14 and still need their own successful CI verification.
- HarmonyOS device install and runtime compatibility are not yet tested.
