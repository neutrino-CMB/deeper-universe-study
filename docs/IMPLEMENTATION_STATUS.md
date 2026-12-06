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

## Not yet implemented
- Full weekly plan editor, task time editing, and task deletion UI.
- Vocabulary import, cards, practice UI, and review flow connected to Room.
- Mistake capture/edit screens, image attachment workflow, OCR, and knowledge-point links.
- Learning memory create/edit/search UI.
- AI provider settings, secure API-key storage, connection tests, streaming chat, and configurable relay routing.
- Scheduled notifications and permission onboarding.
- Export/import and backup.

## Validation
- A debug APK build succeeded on GitHub Actions run #5 (commit `f91dbc9`) and uploaded artifact `nexus-debug-apk`.
- The Room-backed task/database changes are newer and must pass a fresh CI build before being called build-verified.
- HarmonyOS device install and runtime compatibility are not yet tested.
