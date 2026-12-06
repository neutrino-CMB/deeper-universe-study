# NEXUS

**Personal AI Learning System**  
*To the deeper universe.*

NEXUS is a local-first Android learning companion designed around a student's real study workflow: weekly planning, daily execution, vocabulary retention, spaced repetition, mistake analysis, and a structured long-term learning memory.

## Product principles
- **Student-owned data:** core learning records live locally and can be exported.
- **AI as an assistant, not the source of truth:** AI proposes; the student reviews and approves changes.
- **Provider-independent:** DeepSeek, GLM, and other compatible model APIs can be added behind adapters.
- **Useful offline:** schedules, task check-ins, vocabulary review, and mistake records remain available without a network connection.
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
The repository includes a GitHub Actions workflow that builds a debug APK. Open **Actions**, select the Android build workflow, and download the `app-debug` artifact from a successful run.

## Status
Early development scaffold. Features and device compatibility will be validated incrementally, including on the target HarmonyOS device.
