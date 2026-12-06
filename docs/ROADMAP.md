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
- [x] GitHub Actions debug APK workflow
- [ ] Install and smoke-test on the target device, including HarmonyOS compatibility

## M1 — Planning and execution (highest priority)
- [x] Create tasks with date and start time
- [x] Persist estimated duration when creating a task
- [x] Daily completion progress
- [x] WorkManager task reminders and completion cancellation
- [x] Chinese seven-day weekly planner with previous / next week navigation
- [x] Weekly task count, completion ratio, and estimated study time
- [x] Edit task title, subject, estimated duration, date, and time\n- [x] Delete tasks with confirmation\n- [x] Quick reschedule by one day\n- [ ] Duplicate and reorder tasks
- [x] Explicit task states: planned, in progress, partial, postponed, completed
- [x] Start / pause / finish controls and persistent actual time tracking
- [x] Daily and weekly planned-versus-actual time summaries
- [x] Overdue task indicators and explicit deferred / partial states
- [x] Detect overlapping task time windows and flag conflicts\n- [ ] Available-time checks and workload capacity limits
- [ ] Reschedule overdue or unfinished tasks with user approval
- [ ] Weekly goals and subject-level workload view
- [x] Daily reflection based on planned vs actual work and unfinished tasks
- [ ] Weekly review based on planned vs actual work
- [ ] Configurable reminder lead time, quiet hours, and recurring tasks

## M2 — English learning system
- [x] Personal English workflow and corpus-aware phrase specification
- [ ] Vocabulary list import and book-round tracking
- [ ] Separate spaced review and whole-list round progress
- [ ] Daily active recall: 30 words, 20 chunks, 5 reading sentences, 3 writing sentences
- [ ] Separate recognition, meaning recall, spelling, and productive recall
- [ ] Chunks, reading sentences, and writing sentence records with source provenance
- [ ] Paper-note photo capture, OCR, correction, and confirmation inbox
- [ ] Weekly question-type training logs
- [ ] Listening practice and listening phrase recognition
- [ ] AI-assisted phrase extraction with evidence, frequency, dispersion, and skill tags

## M3 — Subject workspaces
- [ ] Mathematics: error taxonomy, knowledge-point links, solution method, and variant practice
- [ ] Physics: model selection, diagram / force analysis, derivation, and condition checks
- [ ] Chemistry: reaction conditions, experiment records, phenomenon-to-conclusion reasoning
- [ ] Biology: process chains, concept relations, experiment reasoning, and terminology recall
- [ ] Chinese and other subjects: reading evidence, response structures, and subject-specific recall

## M4 — AI and personalization
- [x] Provider catalog and encrypted local API-key storage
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
