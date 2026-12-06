# NEXUS

**Personal AI Learning System**  
*To the deeper universe.*

NEXUS is a local-first Android learning companion designed around a student's real study workflow: weekly planning, daily execution, vocabulary retention, spaced repetition, mistake analysis, and a structured long-term learning memory.

## Product principles
- **Student-owned data:** core learning records live locally and can be exported.
- **AI as an assistant, not the source of truth:** AI proposes; the student reviews and approves changes.
- **Provider-independent:** initial AI providers are China Telecom TeleAI / 天翼星辰, Zhipu GLM, and DeepSeek V4.1, behind independent adapters.
- **Useful offline:** schedules, task check-ins, vocabulary review, and mistake records should remain available without a network connection.
- **Supportive accountability:** reminders can be persistent and configurable, but the app never blocks device use or claims it can force a person to study.

## Planned modules
1. Weekly plan and daily time-block schedule
2. Tasks, check-ins, postponement reasons, and daily review
3. Vocabulary notebook, spelling/recall practice, and spaced repetition
4. Mistake notebook with image attachments, tags, and review history
5. Knowledge points and learning progress
6. Structured long-term learning memory
7. Optional AI study advisor and provider settings
8. Local notifications, backup, and export

## Technology
- Kotlin
- Android Jetpack Compose
- Room database
- WorkManager / Android notifications
- Gradle Kotlin DSL
- GitHub Actions for APK builds

## Build
The GitHub Actions workflow builds a debug APK on pushes and manual dispatch. Open **Actions**, select the Android debug APK workflow, and download the `nexus-debug-apk` artifact from a successful run.

## Current status
- A debug APK was successfully produced by GitHub Actions run #5 (commit `f91dbc9`).
- Room-backed tables now exist for tasks, vocabulary, mistakes, learning memory, and vocabulary review history.
- The home screen can create tasks and persist completion state.
- The newer Room-backed change set still needs a fresh CI build and install test on the target HarmonyOS device.
- Detailed provider settings and security requirements are in [AI provider integration](docs/AI_PROVIDER_INTEGRATION.md).
