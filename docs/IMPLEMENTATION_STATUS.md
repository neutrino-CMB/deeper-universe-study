# NEXUS Implementation Status

## Implemented in repository
- Android Kotlin / Jetpack Compose application scaffold.
- Deep-space visual direction and a first dashboard.
- Bottom navigation for Home, Plan, Words, Mistakes, and Memory.
- In-memory task completion interaction on the home prototype.
- Initial SM-2-inspired vocabulary scheduling calculation.
- GitHub Actions workflow definition for debug APK artifact generation.

## Not yet implemented
- Room-backed persistent records.
- Real weekly plan editor and task CRUD.
- Vocabulary import, cards, practice UI, and persisted review history.
- Mistake image capture, OCR, and knowledge-point links.
- AI provider settings and live API calls.
- Scheduled notifications and permission onboarding.
- Export/import and backup.

## Validation
A source commit is not proof of a successful Android build. The GitHub Actions run and an install test on the target HarmonyOS device must be checked before calling an APK build verified.
