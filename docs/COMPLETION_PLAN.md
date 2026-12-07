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
| P0 Build integrity | Validate the latest branch head, fix compiler/test failures, confirm APK artifact | 1–2 h |
| P1 Planning completion | Reorder tasks, free-time/workload checks, approval-based rescheduling, duplicate/recurring task polish, configurable reminder lead time and quiet hours | 4–6 h |
| P2 Exam analysis | Persist exam sessions and per-question outcomes, record subject/topic/question type, score and lost points, classify causes, summarize weak points, link findings to six-week goals and mistake review | 5–8 h |
| P3 Subject workflows | Mathematics error taxonomy and variant practice; physics model/diagram/derivation checks; chemistry reaction/experiment reasoning; biology process/concept/experiment recall; Chinese comprehension response structures | 6–10 h |
| P4 AI study assistant | Streaming provider adapters, safe error/retry handling, opt-in minimal learning context, evidence-backed exam/mistake analysis, student-confirmed plan proposals | 5–8 h |
| P5 Data and quality | Export/import/backup, migration tests, accessibility, privacy review, performance and reminder reliability checks | 3–5 h |
| P6 Device release | Install and smoke-test on HarmonyOS 4.2.0, verify notifications/background behavior, release signing and signed APK pipeline | 2–4 h plus device access |

Estimated remaining engineering effort: **26–43 focused hours**, excluding time waiting for external APIs and physical-device access. A realistic calendar estimate is **about 5–9 focused development days** once active work sessions are available. Do not label the project complete until P0–P5 pass and P6 has either passed on the target device or is explicitly documented as blocked.

## Current implementation snapshot

- Home dashboard, collapsible next-hour preview, embedded AI composer, full weekly timeline and long-term goals are implemented.
- Task creation/edit/delete/postpone, completion states, conflict detection, timer, daily/weekly reviews and due-review queues are implemented.
- A timeline task can now be duplicated to the following day. The duplicate receives a fresh ID, planned state, cleared completion timestamp, and its own reminder.
- English active recall/dictation, Chinese segmented recitation, mistake editing/filtering/deletion and print-ready mistake PDF are implemented.
- Provider catalog, encrypted local API-key storage and a basic request/reply path exist. Full streaming and context-aware study workflows remain incomplete.
- Exam analysis, subject-specific workflows, configurable reminder controls, backup/restore, and target-device validation remain incomplete.

## Execution order

1. Keep the latest branch build green before adding another feature.
2. Finish planning and reminder controls, because all subject workflows depend on a reliable schedule.
3. Build exam analysis as a real persisted workflow, then connect findings to mistakes and six-week goals.
4. Implement subject-specific practice instead of generic task checklists.
5. Finish AI streaming and student-approved study actions.
6. Complete data portability, privacy/accessibility/performance review, and device validation.
