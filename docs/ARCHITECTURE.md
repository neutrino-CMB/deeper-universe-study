# NEXUS Architecture

## Initial approach
Begin with one Android application module. Separate packages by responsibility and split Gradle modules only when justified.

- `ui/`: Compose screens and reusable components
- `domain/`: domain models and use cases
- `data/local/`: Room database, entities, DAOs
- `data/`: repositories, backup, file storage
- `ai/`: provider adapters, prompt templates, structured analysis
- `reminders/`: notification channels and scheduling
- `core/`: navigation, design system, security utilities

## Data flow
Compose UI -> ViewModel/use case -> Repository -> Room / app file storage.

Room is the source of truth for schedules, tasks, vocabulary, review logs, mistakes, knowledge points, and memory. Images are app-managed files referenced by database metadata.

The first Room schema includes:
- study tasks and completion timestamps
- vocabulary cards and spaced-repetition scheduling fields
- mistake records with answer, analysis, tags, and optional image URI
- long-term learning memory entries
- vocabulary review logs linked to vocabulary cards with cascade deletion

The home dashboard currently writes and observes task records directly through the task DAO. Later screens should use repositories/ViewModels rather than accessing DAOs directly.

AI is optional and sits at the edge. It receives only relevant context and returns structured suggestions. The student approves changes to plans, memory, and records.

## Provider abstraction
Provider-specific request/response formats stay inside adapters. The initial providers are TeleAI / 天翼星辰, Zhipu GLM, and DeepSeek V4.1. Keep protocol, endpoint, model ID, region/workspace, and capability metadata configurable. A relay/proxy route is optional and user-configured, never silently hardcoded. Never hardcode keys or commit local secrets. Personal keys must be stored using Android Keystore-backed encryption; shared API credentials require a backend relay, not an embedded APK key. See [AI provider integration notes](AI_PROVIDER_INTEGRATION.md).

## Reminders
Use Android notification channels and WorkManager for battery-conscious scheduling. Android 13+ notification permission must be requested at runtime. Exact alarms are optional and permission-gated only if a later feature genuinely requires precise delivery. OEM power management can delay notifications; validate on target hardware.

## Build
GitHub Actions builds a debug APK on pushes and manual dispatch. Debug artifacts are for testing, not production distribution. Signing and release builds are separate later work.
