# NEXUS Roadmap

## M0 — Android foundation
- [x] Product scope and architecture documented
- [x] Compose app shell, deep-space design, and bottom navigation
- [x] Home dashboard and local Room database foundation
- [x] GitHub Actions debug APK build and artifact upload
- [ ] Install and smoke-test on the target device (including HarmonyOS compatibility)

## M1 — Daily execution
- [x] Create study tasks with date/time scheduling
- [x] Daily task progress and completion state
- [x] Plan screen grouped by scheduled date
- [x] WorkManager reminders for scheduled tasks
- [x] Cancel reminders when tasks are completed
- [ ] Edit, delete, reorder, and reschedule tasks
- [ ] Configurable reminder lead time, quiet hours, and recurring rules
- [ ] Weekly timeline and evening review

## M2 — Vocabulary and memory
- [x] Manual vocabulary entry
- [x] Due-review queue and three recall grades
- [x] SM-2-inspired adaptive review intervals and review logs
- [x] Basic editable-by-addition learning-memory notes
- [ ] Bulk vocabulary import (tab-separated and CSV)
- [ ] Spelling and active-recall practice
- [ ] Example sentences, pronunciation, and review analytics
- [ ] Edit, delete, search, and organize memory entries

## M3 — Mistake notebook
- [x] Basic mistake capture and local persistence
- [ ] Edit/delete, image attachment, and OCR-ready workflow
- [ ] Error categories, knowledge-point tags, and search
- [ ] Review history and due dates

## M4 — AI and personalization
- [x] Provider catalog for TeleAI / 天翼星辰, Zhipu GLM, and DeepSeek
- [x] Local provider settings and custom HTTPS endpoint option
- [x] Android Keystore-backed personal API-key storage
- [x] Explicit minimal connection test with sanitized user-facing errors
- [ ] Complete provider adapters and streaming chat
- [ ] Validate provider-specific authentication, model capabilities, and error handling
- [ ] AI-assisted weekly review and mistake analysis
- [ ] Student-approved plan and memory suggestions
- [ ] Opt-in, minimal learning-context sharing

## M5 — Reliability and release
- [ ] Reminder reliability testing across reboot, Doze, and OEM power management
- [ ] App-managed export/import and backup (credentials excluded or re-entered)
- [ ] Accessibility, privacy, and performance pass
- [ ] HarmonyOS target-device compatibility testing
- [ ] Signed release APK

## Next implementation slice

1. Add bulk vocabulary import with preview, duplicate detection, and a clear import summary.
2. Add a focused active-recall / spelling practice mode.
3. Implement complete AI chat and streaming only after the provider adapters and privacy boundaries are tested.
