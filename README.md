# NEXUS

**Personal AI Learning System**  
*To the deeper universe.*

NEXUS is a local-first native Android learning companion for weekly planning, daily execution, vocabulary retention, spaced repetition, mistake analysis, and long-term learning memory.

## Product principles
- **Student-owned data:** learning records are stored locally. Export/backup is still under development.
- **AI as an assistant, not the source of truth:** the student reviews suggestions before they change learning records.
- **Provider-independent:** initial providers are China Telecom TeleAI / 天翼星辰, Zhipu GLM, and DeepSeek V4.1.
- **Useful offline:** study tasks, vocabulary records, mistakes, and learning memories are local-first.
- **Supportive accountability:** reminders can be configurable, but the app never blocks device use or claims it can force a person to study.

## Current modules
- Home dashboard with task creation, date/time scheduling, completion, and daily progress.
- Plan screen grouping persisted tasks by date.
- WorkManager task reminders, cancelled when a task is completed.
- Vocabulary cards with due review and an SM-2-inspired schedule.
- Mistake notebook for question text and written analysis.
- Learning memory notes with categories.
- AI provider setup for model ID, custom HTTPS endpoint, personal API-key storage, and an explicit minimal connection test.

## AI providers
The first supported configurations are TeleAI / 天翼星辰, Zhipu GLM, and DeepSeek V4.1. Provider keys are personal and stored locally using Android Keystore-backed encryption. Do not add keys to GitHub or send them in chat. Custom relay endpoints are optional; use only an HTTPS relay you control or trust. A connection test sends a fixed short prompt only after explicit confirmation. Full AI chat/streaming integration is still in development.

See [AI provider integration](docs/AI_PROVIDER_INTEGRATION.md) for public endpoint details and current model IDs.

## Technology
- Kotlin
- Android Jetpack Compose
- Room database
- Gradle Kotlin DSL
- WorkManager for task reminders
- GitHub Actions for debug APK builds

## Build
Open **Actions**, select the Android debug APK workflow, and download the `nexus-debug-apk` artifact from a successful run. Debug APKs are for testing, not production distribution.

## Validation
- Latest verified GitHub Actions build: **#45**, successful on 2026-12-06 (commit `533ff2643ce61dcd1d646186e2d2eefb3c74fee5`).
- Build #45 compiled the WorkManager reminder integration and uploaded the `nexus-debug-apk` artifact.
- Earlier successful milestones include builds #5, #14, #21, #26, and #27.
- CI success confirms compilation and artifact upload; notification delivery and HarmonyOS runtime compatibility still require target-device testing.
- Android cloud backup is currently disabled until NEXUS adds a safe export/backup flow for encrypted credentials and learning data.

See [implementation status](docs/IMPLEMENTATION_STATUS.md) and [roadmap](docs/ROADMAP.md) for the current feature checklist.
