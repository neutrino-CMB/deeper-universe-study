# NEXUS Architecture

## Initial approach
Begin with one Android application module. Separate packages by responsibility and split Gradle modules only when justified.

- `ui/`: Compose screens and reusable components
- `domain/`: domain models and use cases
- `data/`: Room database, DAOs, repositories, backup
- `ai/`: provider adapters, prompt templates, structured analysis
- `reminders/`: notification channels and scheduling
- `core/`: navigation, design system, security utilities

## Data flow
Compose UI -> ViewModel/use case -> Repository -> Room / app file storage.

Room is the source of truth for schedules, tasks, vocabulary, review logs, mistakes, knowledge points, and memory. Images are app-managed files referenced by database metadata.

AI is optional and sits at the edge. It receives only relevant context and returns structured suggestions. The student approves changes to plans, memory, and records.

## Provider abstraction
Provider-specific request/response formats stay inside adapters. Implement DeepSeek, GLM, and other compatible APIs independently. Keep protocol, endpoint, model ID, region/workspace, and capability metadata configurable. A relay/proxy route is optional and user-configured, never silently hardcoded. Never hardcode keys or commit local secrets. Do not embed a shared API key in the APK; use a backend relay for shared credentials, or clearly warn users about the risks of client-side keys. See [AI provider integration notes](AI_PROVIDER_INTEGRATION.md) for verified GLM and Xing/星辰 endpoints and unresolved provider identity.

## Reminders
Use Android notification channels and WorkManager for battery-conscious scheduling. Exact alarms are optional and permission-gated only if a later feature genuinely requires precise delivery. OEM power management can delay notifications; validate on target hardware.

## Build
GitHub Actions builds a debug APK on pushes and manual dispatch. Debug artifacts are for testing, not production distribution. Signing and release builds are separate later work.
