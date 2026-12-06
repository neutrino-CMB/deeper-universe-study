# NEXUS Architecture

## Initial approach

Begin with one Android application module. Separate packages by responsibility and split Gradle modules only when justified.

- `ui/`: Compose screens and reusable components
- `domain/`: domain models and use cases
- `data/local/`: Room database, entities, DAOs
- `data/`: repositories, backup, file storage
- `ai/`: provider catalog, provider adapters, prompt templates, structured analysis
- `reminders/`: notification channels and scheduling
- `core/`: navigation, design system, security utilities

## Data flow

Compose UI -> ViewModel/use case -> Repository -> Room / app file storage.

Room is the source of truth for tasks, vocabulary, review logs, mistakes, and learning memory. The current home and feature screens access DAOs directly; introducing repositories/ViewModels is a future cleanup step.

The first Room schema includes:
- study tasks with scheduled timestamps and completion state
- vocabulary cards with spaced-repetition fields
- mistake records with question text, answers, analysis, tags, and optional image URI
- long-term learning-memory entries
- vocabulary review logs linked to cards with cascade deletion

## AI providers and credentials

The initial providers are TeleAI / 天翼星辰, Zhipu GLM, and DeepSeek V4.1. Provider-specific request/response behavior belongs inside adapters. Endpoint, model ID, auth style, and capabilities must remain provider-specific rather than assuming all OpenAI-compatible services behave identically.

- Personal API keys are encrypted at rest using AES-GCM with a key held by Android Keystore.
- Never commit keys or embed shared project credentials in the APK.
- Official endpoints are defaults. Custom HTTPS relay endpoints are optional and user-configured.
- Requests through a custom relay expose the request and credential to that relay operator; the UI discloses this before connection testing.
- The current tester sends a fixed short prompt after explicit confirmation. Full chat and streaming adapters are not yet implemented.
- AI context from tasks, vocabulary, mistakes, and memory must remain opt-in and limited to relevant records.

See [AI provider integration notes](AI_PROVIDER_INTEGRATION.md) for verified endpoints and model IDs.

## Reminders

Use Android notification channels and WorkManager for battery-conscious scheduling. Android 13+ notification permission must be requested at runtime. Exact alarms are optional and permission-gated only if a later feature genuinely requires precise delivery. OEM power management can delay notifications; validate on target hardware.

## Backup

Android cloud backup is currently disabled. Device-bound Keystore credentials cannot simply be restored as encrypted SharedPreferences on another device. Add an app-managed export/import flow with explicit credential exclusion or re-entry before enabling backups.

## Build

GitHub Actions builds debug APKs on pushes and manual dispatch. Debug artifacts are for testing, not production distribution. Signing and release builds are separate later work.
