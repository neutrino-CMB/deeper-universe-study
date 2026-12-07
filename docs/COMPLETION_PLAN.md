# NEXUS Completion Plan

Last updated: 2026-12-07

This plan defines what "feature-complete for a first usable study build" means. Estimates are engineering effort, not a promise of unattended background execution. Device-only validation requires the target phone.

## Product acceptance criteria

- The student's own weekly and six-week plans remain authoritative. AI may propose changes, but must not silently rewrite tasks or learning records.
- Home opens to a concise next-hour timeline and an embedded AI composer.
- The full weekly timeline, long-term goals, review queues, and exam analysis are separate, reachable workspaces.
- A completed study check-in is never treated as proof of mastery. Dictation, review, and retest outcomes remain separate records.
- Core planning and learning records work offline and survive app restarts and database migrations.

## Work packages and estimates

| Package | Remaining work | Estimate |
|---|---|---:|
| P0 Build integrity | <badge>Green on 2026-12-07</badge> Latest unit tests and Debug APK build passed; artifact uploaded | Complete for current branch head |
| P1 Planning completion | Reorder tasks, free-time/workload checks, approval-based rescheduling, recurring-task polish, configurable reminder lead time and quiet hours. Rolling-study due items now join the unified review queue and WorkManager reminders | 3–5 h |
| P2 Exam analysis | Persistent paper and per-question entry, score/loss summaries, knowledge-point and error-cause aggregation are implemented. Remaining: edit flows, subject-level summaries, and links from findings to six-week goals and mistake review | 2–4 h |
| P3 Subject workflows | Mathematics error taxonomy and variant practice; physics model/diagram/derivation checks; chemistry reaction/experiment reasoning; biology process/concept/experiment recall; Chinese comprehension response structures | 6–10 h |
| P4 AI study assistant | Streaming provider adapters, safe error/retry handling, opt-in minimal learning context, evidence-backed exam/mistake analysis, student-confirmed plan proposals | 5–8 h |
| P5 Data and quality | Export/import/backup, migration tests, accessibility, privacy review, performance and reminder reliability checks | 3–5 h |
| P6 Device release | Install and smoke-test on HarmonyOS 4.2.0, verify notifications/background behavior, release signing and signed APK pipeline | 2–4 h plus device access |

Estimated remaining engineering effort: **21–36 focused hours**, excluding time waiting for external APIs and physical-device access. A realistic calendar estimate is **about 5–9 focused development days** once active work sessions are available. Do not label the project complete until P0–P5 pass and P6 has either passed on the target device or is explicitly documented as blocked.

## Current implementation snapshot

- Home dashboard, collapsible next-hour preview, embedded AI composer, full weekly timeline and long-term goals are implemented.
- Task creation/edit/delete/postpone, completion states, conflict detection, timer, daily/weekly reviews and due-review queues are implemented.
- A timeline task can now be duplicated to the following day. The duplicate receives a fresh ID, planned state, cleared completion timestamp, and its own reminder.
- English active recall/dictation, Chinese segmented recitation, mistake editing/filtering/deletion and print-ready mistake PDF are implemented.
- Provider catalog, encrypted local API-key storage and a basic request/reply path exist. Full streaming and context-aware study workflows remain incomplete.
- Exam analysis now has a persistent workspace for papers and question-level results; linking findings to six-week goals and mistake review, editing polish, and subject-level summaries remain.
- Rolling study now persists its own review history, schedules due reminders, supports pause/resume/mastery reset, and appears in the unified weekly review queue.
- Subject-specific workflows, configurable reminder controls, backup/restore, and target-device validation remain incomplete.

## Execution order

1. Latest branch head `0d90814` passed unit tests and Debug APK build; keep the next feature batch green as well.
2. Finish planning controls and reminder preferences, because all subject workflows depend on a reliable schedule.
3. Build exam analysis as a real persisted workflow, then connect findings to mistakes and six-week goals.
4. Implement subject-specific practice instead of generic task checklists.
5. Finish AI streaming and student-approved study actions.
6. Complete data portability, privacy/accessibility/performance review, and device validation.
