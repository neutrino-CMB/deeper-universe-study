# NEXUS Implementation Status

## Implemented in repository

- Native Android Kotlin / Jetpack Compose application scaffold and deep-space glass design.
- Home dashboard opens on launch, with a collapsible next-hour task preview, daily progress metrics, quick task creation, and an embedded AI message composer.
- Full weekly timeline and six-week goals remain separate workspaces; long-term goals are labeled separately from daily planning.
- Primary bottom navigation for Home, Plan, English, Chinese recitation, and Six-week goals; the Plan screen also provides always-visible shortcuts to Words, Mistakes, Learning Memory, and AI chat.
- Room database with tables and DAOs for study tasks, vocabulary, mistakes, learning memory, and vocabulary review logs.
- Home task creation with date/time selection, persisted completion state, and today's task progress.
- Plan screen grouped by scheduled date, with task completion checkboxes.
- Vocabulary add flow, due-review list, three recall grades, adaptive next-review dates, and persisted review history.
- English active-recall and typed-dictation modes for words, chunks, reading sentences, and writing sentences, with configurable daily targets.
- English materials can be browsed as a full library, edited, and deleted; deleting a record also cancels its scheduled reminder.
- Chinese recitation requires a typed phrase attempt before revealing the original text and recording a mastery grade.
- Chinese recitation passages split into phrase segments, blind recall, mastery grades, and 1 / 3 / 7 / 14-day review intervals.
- Mistake notebook supports create, edit, subject filtering, and confirmed deletion while preserving review history when editing.
- Mistake practice-paper PDF export with one question per page, handwritten answer space, and a separate reference-answer / analysis section; PDF can be shared to a print or file app.
- Learning-memory create/list/edit/delete/search flow with category, title, and content; a persistent quick entry is available from the Plan screen.
- Public API profiles and provider catalog for TeleAI / 天翼星辰, Zhipu GLM, and DeepSeek V4.1.
- Provider settings screen for model IDs and optional HTTPS endpoint overrides.
- Android Keystore-backed AES-GCM storage for personal provider API keys, with local delete action.
- User-confirmed provider connection test that sends a fixed minimal prompt and does not send learning records.
- GitHub Actions workflow builds debug APKs and uploads `nexus-debug-apk` artifacts.

## Not yet implemented

- Duplicate a timeline task into the following day (resets completion state and schedules a new reminder); manual reorder, free-time checks, workload capacity, and approved automatic rescheduling remain outstanding.
- Vocabulary bulk import, spelling/listening/pronunciation practice, example management, and review analytics.
- Mistake image capture/attachments, OCR, advanced tag editor, and knowledge-point linking.
- AI-assisted learning-memory retrieval and context permission controls.
- Full AI chat/streaming, model-specific reasoning/tool support, and AI study workflows. Provider configuration and a minimal connection test exist; the full conversation path still needs end-to-end verification.
- Optional TeleAI `x-api-key` authentication selection; the current connection test uses the documented Bearer method.
- Reminder lead-time settings, quiet hours, snooze, and battery/OEM behavior validation. Daily digest is implemented at 08:00 local time.
- App-managed encrypted export/import and backup.

## Review reminders and goal editing — 2026-12-07

- WorkManager now schedules individual due-item reminders for six-week goal reviews, vocabulary, English active-recall items, Chinese recitation segments, and mistakes.
- Future reminder schedules are restored from Room when the app starts. Each worker re-reads the latest record before notifying and replaces stale schedules if the due date changed.
- Reminder notifications open NEXUS when tapped. Android 13+ notification permission is requested when the user first adds a task or learning material.
- The Plan screen exposes direct shortcuts to Words, Mistakes, Learning Memory, and AI chat even when their due queues are empty.
- Six-week goal cards can edit subject, module, target description, baseline, weak points, priority, progress unit, weekly target, and six-week target without resetting progress history.
- A daily 08:00 local-time digest aggregates due goals, vocabulary, English recall, Chinese recitation, mistakes, and overdue unfinished tasks. Empty queues stay quiet. WorkManager delivery is inexact and still requires target-device testing.

## Security notes

- Personal API keys are encrypted at rest using an Android Keystore-held AES-GCM key.
- Keys are never stored in source control or hardcoded into the APK.
- Custom endpoints are HTTPS-only and are shown as user-configured routes. A custom proxy can see requests and credentials sent through it; only configure a trusted endpoint.
- Android cloud backup is disabled until an app-managed export flow can treat learning data and device-bound keys safely.

## Validation

- GitHub Actions run #5 succeeded for the original Compose scaffold (commit `f91dbc9`).
- Run #14 succeeded with the Room database and persistent task create/complete flow (commit `20a31f2`).
- Run #21 succeeded with vocabulary UI/review, provider catalog, and Keystore credential storage (commit `ce3b789`).
- Run #26 succeeded with mistake and learning-memory screens (commit `1e3643a`).
- Run #27 succeeded with the date/time scheduler and Plan screen (commit `5bace1b`).
- Run #145 succeeded for the recitation due-queue correction (`a757595`).
- Run #146 succeeded for English and Chinese recitation review reminders (`4a0d568`).
- Run #147 succeeded for expanded reminder coverage and Plan-screen tool shortcuts (`b7a1d0b`).
- Six-week goal editing is included in the current follow-up commit and awaits its own CI run.
- Provider settings and minimal connection test are implemented; full chat/streaming remains outstanding.
- HarmonyOS device install and runtime compatibility are not yet tested.


## Planning UI update — 2026-12-06

Implemented on branch `feat/chinese-weekly-planner` (PR #4):
- Main navigation labels and primary learning screens localized to Simplified Chinese.
- Plan screen now displays a Monday-to-Sunday week with previous / next week navigation.
- Weekly summary displays task count, completed count, completion progress, and summed estimated duration.
- New task dialog accepts estimated duration in minutes and persists it to the existing `durationMinutes` field.

Still not implemented:
- Duplicate and reorder tasks.
- Available-time checks, workload capacity, and approved automatic rescheduling.
- Weekly review and target-device runtime validation.

The weekly view is a first functional planning slice, not completion of the full planning system.


## Planning execution slice 2 — 2026-12-06

Additional implementation on `feat/chinese-weekly-planner`:
- Edit task title, subject, estimated duration, date, and time from the weekly plan.
- Delete tasks with a confirmation dialog; the corresponding reminder is cancelled.
- Quick action to postpone a task by one day; reminder schedule is updated.
- Detect overlapping task time windows using each task's estimated duration and flag affected tasks in the weekly view.

Remaining work:
- Duplicate / reorder, workload capacity, free-time planning, and approved rescheduling.
- Weekly review and target-device validation.


## Study session tracking — 2026-12-06

Implemented on `feat/chinese-weekly-planner`:
- Added a persistent `study_sessions` table linked to study tasks, with cascade cleanup when a task is deleted.
- Added Room migration 1 → 2; existing task, vocabulary, mistake, memory, and review-log data are preserved.
- Added start, pause, resume, and finish actions in the weekly planner.
- Elapsed time is accumulated across pauses and the active session is restored from Room after process recreation.
- Finished sessions retain actual elapsed duration for later daily / weekly planned-versus-actual review.

Validation is pending in GitHub Actions. Device-level background / process-death testing remains outstanding.


## Task lifecycle and daily execution review — 2026-12-06

- Room schema version 3 adds a persisted task status field; migration 2 → 3 preserves existing tasks and maps previously completed tasks to `COMPLETED`.
- Tasks can be explicitly classified as planned, in progress, partially completed, deferred, or completed.
- Starting a study session automatically marks its task as in progress.
- Weekly planner summarizes in-progress, partial, deferred, and overdue tasks; each task displays its current state.
- Overdue is derived from scheduled time plus estimated duration and excludes completed/deferred tasks; it is not stored as a permanent state.
- Latest validation is pending in GitHub Actions; device migration and lifecycle testing remain required.


## Daily reflection — 2026-12-06

- Room schema version 4 adds a `daily_reviews` table keyed by local date, with a 3 → 4 migration that preserves existing records.
- Each day in the weekly planner has a reflection editor showing completed / partial / deferred task counts, planned minutes, actual tracked minutes, and unfinished task names.
- The student can save what worked, blockers, and the next adjustment; the reflection is stored locally and can be reopened and edited.
- The review is evidence-led and avoids automatic grades or motivational scoring.


## Weekly planning review — 2026-12-06

Implemented on `feat/chinese-weekly-planner` (PR #4):

- Room schema version 5 adds `weekly_reviews`, keyed by Monday's local date, with a 4 → 5 migration.
- The weekly planner has a review entry point for each displayed week.
- The review summarizes planned tasks, completed tasks, completion rate, estimated minutes, actual tracked minutes, and unfinished task names.
- The student can save and reopen notes about what worked, blockers, and the next week's focus.
- Active-session elapsed time is included once, without double-counting its already accumulated duration.
- Earlier task, session, and daily-review data are preserved by the additive migration.

## Latest validation

- GitHub Actions run #47651165723 succeeded for commit `9ac7407b0d410d69a6095a38971e19918afa5af5`.
- Unit tests, Debug APK build, and APK artifact upload all succeeded.
- Device installation, Room migration on an existing installation, and HarmonyOS runtime behavior remain unverified.


## Six-week goal data foundation — 2026-12-06

- Room schema version 10 adds `six_week_goals` with subject, module, target, baseline, weak points, priority, six-week date range, next review timestamp, last review timestamp, and review note.
- Migration 9 → 10 is additive and preserves existing study records.
- This is a data foundation only: goal-entry UI, review-result workflow, daily review digest notifications, printable mistake-paper generation, and periodic retest scheduling remain to be implemented and validated.


## Home dashboard and mistake notebook update — 2026-12-07

- Home is the fresh launch destination. The dashboard summarizes today's completion and actual study time, then shows a collapsible preview of active tasks and tasks whose time window intersects the next hour.
- A glass-style panel embeds the AI composer directly below the timeline preview. Full-screen chat remains available for longer conversations and provider selection.
- Quick task creation supports title, subject, date, time, and estimated duration.
- The full weekly timeline and six-week goal workspace remain separate destinations.
- Mistake records now support editing, subject filtering, and confirmed deletion. Editing preserves review count and next-review scheduling metadata.
- Latest successful CI before this update: run 47812077639, including unit tests, debug APK build, and artifact upload. The newest mistake-management commit requires its own CI validation.


## Exam analysis foundation — 2026-12-07

- Added a pure Kotlin exam-analysis domain model for per-question score capture.
- Calculates paper score, maximum score, percentage, lost points, and questions needing review.
- Aggregates lost points by question type, knowledge point, and error cause, sorting highest-impact weaknesses first.
- Validates score bounds and duplicate question identifiers.
- Added unit tests for score aggregation, full-score and empty papers, invalid scores, and duplicate identifiers.
- This is a domain foundation, not yet a user-facing exam-entry screen or persistent exam history. Next slice: paper/session entities, question-entry UI, history comparison, and attachment flow.
