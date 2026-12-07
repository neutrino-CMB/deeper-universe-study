# NEXUS

**Personal AI Learning System**  
*To the deeper universe.*

NEXUS is an open-source, local-first native Android study companion being built around a six-week exam goal: it should understand the student's targets, break them into modules, track weak points, coordinate daily plans, and guide recurring review. Vocabulary and chat are supporting tools, not the product's center.

## Product principles
- **Student-owned data:** learning records are stored locally. Export/backup is still under development.
- **AI as an assistant, not the source of truth:** the student reviews suggestions before they change learning records.
- **Provider-independent:** initial providers are China Telecom TeleAI / 天翼星辰, Zhipu GLM, and DeepSeek V4.1.
- **Useful offline:** study tasks, vocabulary records, mistakes, and learning memories are local-first.
- **Supportive accountability:** reminders can be configurable, but the app never blocks device use or claims it can force a person to study.

## Current modules
- Home dashboard with task creation, date/time scheduling, completion, and daily progress.
- Plan screen grouping persisted tasks by date.
- Vocabulary cards with due review and an SM-2-inspired schedule.
- Mistake notebook for question text and written analysis.
- Learning memory notes with categories.
- AI provider setup for model ID, custom HTTPS endpoint, personal API-key storage, and an explicit minimal connection test.

## Six-week goals and review loop
The Room v10 data foundation stores subject/module goals, baseline, target, weak points, priority, a 42-day window, and next review timestamps. The goal-entry UI, review outcome workflow, daily weak-point digest, printable mistake papers, and periodic retest loop are still in development. A scheduled task is not proof of mastery: review outcomes must update the record.

## AI providers
The first supported configurations are TeleAI / 天翼星辰, Zhipu GLM, and DeepSeek V4.1. Provider keys are personal and stored locally using Android Keystore-backed encryption. Do not add keys to GitHub or send them in chat. Custom relay endpoints are optional; use only an HTTPS relay you control or trust. A connection test sends a fixed short prompt only after explicit confirmation. Full AI chat/streaming integration is still in development.

See [AI provider integration](docs/AI_PROVIDER_INTEGRATION.md) for public endpoint details and current model IDs.

## Technology
- Kotlin
- Android Jetpack Compose
- Room database
- Gradle Kotlin DSL
- GitHub Actions for debug APK builds

## Build
Open **Actions**, select the Android debug APK workflow, and download the `nexus-debug-apk` artifact from a successful run. Debug APKs are for testing, not production distribution. See [release and update strategy](docs/RELEASES_AND_UPDATES.md) for the planned signed release and in-app update flow.

## License
NEXUS is distributed under the [MIT License](LICENSE).

## Validation
- GitHub Actions builds #5, #14, #21, #26, and #27 succeeded.
- Build #27 includes Room persistence, task scheduling, vocabulary review, mistakes, and learning-memory screens.
- Provider settings and the connection-test UI are newer and still require a successful fresh CI build.
- HarmonyOS device installation and runtime compatibility have not yet been tested.
- Android cloud backup is currently disabled until NEXUS adds a safe export/backup flow for encrypted credentials and learning data.
