# NEXUS Product Specification

## Goal
A local-first personal learning system for weekly planning, daily execution, vocabulary retention, mistake analysis, and structured learning memory.

## Main workflow
1. On Sunday, enter or import the coming week's plan.
2. Review a proposed daily breakdown and adjust it.
3. Follow a daily timeline and record completion.
4. Review vocabulary due today and revisit mistakes.
5. Complete an evening review.
6. Use actual execution data to inform the next plan.

## Modules
- **Planning:** weekly plans, daily time blocks, priorities, estimated duration, task states (planned, in progress, completed, partial, postponed, cancelled), execution logs, approved rescheduling, daily/weekly summaries.
- **Vocabulary:** manual/imported word lists, meanings, pronunciation, examples, tags, English-to-Chinese, Chinese-to-English, spelling recall, cloze, confusing-word practice, review history and adaptive due dates.
- **Spaced repetition:** begin with an SM-2-inspired scheduler. Track interval, ease-like factor, repetition count, due date, and each review result. Recognition, active recall, and spelling are distinct practice modes.
- **Mistakes:** question image, extracted text, subject, topic, answer, solution, personal explanation, error category, knowledge-point links, and review history.
- **Knowledge and memory:** student profile, subject goals, knowledge points, recurring errors, plan history, and editable memory entries with source, timestamp, and confidence. AI-generated memories require student approval.
- **AI advisor:** optional provider adapters for DeepSeek, GLM, and compatible APIs. AI can propose analysis and plan changes but cannot silently mutate records. AI solving is not a core dependency.
- **Reminders:** task start, task check-in, vocabulary review, and evening review notifications; configurable snooze and repeat-until-acknowledged where Android permits.
- **Data portability:** local-first records, export and backup.

## Accountability boundaries
Reminders may be persistent and configurable, but Android and device settings control notification delivery and dismissal. NEXUS cannot guarantee an un-dismissable alert, force task completion, block device use, or use coercive mechanisms. A missed task prompts reflection and a rescheduling proposal, not punishment.

## Non-functional requirements
Offline access to core records, reliable persistence, exportability, readable typography, accessible contrast, large tap targets, low background battery use, and clear privacy controls.

## Visual direction
Deep-space navy and blue-black surfaces, ice-blue accent, restrained mint and lavender status colors, elegant cards, subtle gradients, high legibility, and restrained orbital motifs. Avoid excessive pink and guilt-driven gamification.

## Security
Never commit API keys. Local encrypted storage is planned. Keys embedded in a client APK can be extracted; a private proxy is a safer future option.
