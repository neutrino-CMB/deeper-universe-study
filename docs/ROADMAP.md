# NEXUS Roadmap

Last updated: 2026-12-06

## Product priorities

1. Planning and daily execution are the system foundation.
2. English learning workflow is the first deep subject workspace.
3. Other subject workspaces follow only after their workflows are specified concretely.
4. AI assistance is opt-in and must not silently change the student's plan or records.

## M0 — Android foundation

- [x] Native Kotlin / Jetpack Compose application
- [x] Room persistence for core learning records
- [x] Home dashboard and bottom navigation
- [x] Home dashboard with collapsible next-hour task preview and embedded AI chat composer
- [x] Full weekly timeline and separate six-week goal workspace
- [x] GitHub Actions debug APK workflow
- [ ] Install and smoke-test on the target device, including HarmonyOS compatibility

## M1 — Planning and execution (highest priority)

- [x] Create tasks with date, start time, and estimated duration
- [x] Daily completion progress and WorkManager reminders
- [x] Chinese Monday-to-Sunday weekly planner with week navigation
- [x] Edit and delete tasks with confirmation
- [x] Quick reschedule by one day and reminder refresh/cancellation
- [x] Explicit states: planned, in progress, partial, postponed, completed
- [x] Persistent start / pause / resume / finish study timer
- [x] Daily and weekly planned-versus-actual time summaries
- [x] Overdue task indicators and unfinished-task visibility
- [x] Detect overlapping task time windows
- [x] Daily reflection with locally persisted notes
- [x] Weekly review with planned/actual summary and persisted reflection
- [x] Duplicate a task into the following day with a fresh planned state and reminder
- [ ] Reorder tasks within a day
- [ ] Available-time checks and workload capacity limits
- [ ] Reschedule overdue or unfinished tasks with user approval
- [x] Six-week goals with subject/module breakdown, baseline, target, weak points, mastery reviews, and editable count targets
- [x] Weekly and six-week count targets with timestamped progress logs and subject-level planned workload view
- [x] Individual due-item reminders for six-week goals, vocabulary, English recall items, Chinese recitation segments, and mistakes
- [x] Daily review digest for due six-week goals, vocabulary, English recall, Chinese recitation, mistakes, and overdue study tasks (default 08:00 local time)
- [ ] Configurable reminder lead time, quiet hours, and recurring tasks
- [ ] Target-device validation, including migration and reminder behavior

## M2 — English learning system
- [x] Basic typed dictation and active recall for words, chunks, reading sentences, and writing sentences
- [x] Per-item mastery state and spaced-review schedule separate from daily completion check-ins
- [ ] Advanced spelling analytics, listening dictation, and full-paragraph writing production


- [x] Personal English workflow and corpus-aware phrase specification
- [x] Daily recall planner with configurable targets (defaults: 30 words, 20 chunks, 5 reading sentences, 3 writing sentences)
- [x] Basic active-recall cards for words, chunks, reading sentences, and writing sentences (Chinese cue → reveal → confidence grade)
- [ ] Vocabulary list import and book-round tracking
- [ ] Separate spaced review and whole-list round progress
- [ ] Persisted language capture inbox with source provenance and confirmation state
- [ ] Chunks, reading sentences, and writing sentence records with source provenance
- [ ] Daily active recall UI: recognition, meaning recall, spelling, and productive recall
- [ ] Weekly question-type training logs
- [ ] Listening practice and listening phrase recognition
- [ ] Paper-note photo capture, OCR, correction, and confirmation inbox
- [ ] AI-assisted phrase extraction with evidence, frequency, dispersion, and skill tags

## M3 — Subject workspaces
- [x] Goal hierarchy: six-week target → weekly allocation → editable progress check-ins, with configurable counts and units
- [x] Progress roll-up: weekly and six-week totals derived from timestamped check-in logs
- [x] Multi-step module checklist for textbook, printed extra practice, and lessons/videos
- [x] Chinese classical-text typed dictation by phrase segments, followed by answer reveal and spaced mastery review
- [x] Cross-week retention queue for previously studied modules and due mastery reviews
- [x] Subject/module weak-point records with mastery outcomes and next review dates
- [x] Generate print-ready mistake practice PDFs with dedicated answer space and a separate reference-answer / analysis section
- [x] Mistake records can be edited, filtered by subject, and deleted with confirmation
- [ ] Classical Chinese comprehension dictation and detailed error analytics


- [ ] Mathematics: error taxonomy, knowledge-point links, solution method, and variant practice
- [ ] Physics: model selection, diagram / force analysis, derivation, and condition checks
- [ ] Chemistry: reaction conditions, experiment records, phenomenon-to-conclusion reasoning
- [ ] Biology: process chains, concept relations, experiment reasoning, and terminology recall
- [ ] Chinese and other subjects: reading evidence, response structures, and subject-specific recall

## M4 — AI and personalization

- [x] Provider catalog and encrypted local API-key storage
- [x] User-confirmed minimal provider connection test
- [ ] Full provider adapters and streaming chat
- [ ] Student-approved plan suggestions and rescheduling
- [ ] AI analysis with source evidence and editable drafts
- [ ] Opt-in and minimal learning-context sharing

## M5 — Reliability and release

- [ ] Export / import and backup
- [ ] Reminder reliability testing across reboot, Doze, and OEM power management
- [ ] Accessibility, privacy, and performance pass
- [ ] HarmonyOS target-device compatibility testing
- [ ] Signed release APK


## Goal tracking semantics
A goal's progress is not a single boolean. Six-week and weekly targets are user-configurable counts with a unit (for example poems, modules, sets, or lessons). Timestamped progress logs support both weekly and six-week rollups. A check-in means the planned learning activity was done; it does not prove mastery. Dictation, comprehension checks, and periodic retests record mastery separately. Prior modules remain in a retention queue after the current weekly focus changes.
