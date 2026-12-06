# NEXUS English Learning System

Last updated: 2026-12-06

## Product position

NEXUS English is a personal learning archive and review system that supports the student's existing weekly, self-directed Gaokao question-type training. It is not intended to replace the student's exercise books, teacher assignments, or independent practice with an app-managed question treadmill.

The student's existing workflow remains primary:

1. Choose one weekly focus (for example cloze, grammar cloze, sentence insertion / 七选五, reading, listening, practical writing, or continuation writing).
2. Complete self-selected school exercises, mock papers, and past-paper practice.
3. Review mistakes and mark unfamiliar words, useful chunks, and sentences.
4. Ask an AI assistant to extract and organize candidate high-value language from the actual material.
5. Review the candidates, correct them, and copy selected items into the student's paper notebook if desired.
6. Revisit the confirmed items through spaced review and active recall.

NEXUS records and strengthens this workflow; it must not impose a fixed daily question-type schedule.

## Main areas

### 1. Weekly Focus

A weekly focus is a lightweight study record, not a rigid timetable.

Fields:
- focus type: listening, reading, cloze, grammar cloze, sentence insertion, practical writing, continuation writing, or custom
- week start and end
- optional personal goal
- optional notes
- training sessions and source materials
- status: planned, active, completed

The student can change focus each week. Historical records remain searchable and are not overwritten.

### 2. Training Log

Each practice session can record:
- date
- question type
- source: school worksheet, mock paper, past paper, listening material, or custom
- source title / paper name / passage identifier
- optional score, correct count, time spent
- self-diagnosed error categories
- notes and linked captures

Error categories should be useful and compact:
- vocabulary / word sense
- collocation or phrase
- grammar / word form
- sentence structure
- discourse logic / cohesion
- inference / evidence location
- listening recognition / distractor
- writing organization / task fulfillment
- writing accuracy / naturalness

These are diagnostic tags, not labels of ability.

### 3. Vocabulary Rounds

Preserve the existing vocabulary table and its review history. Add round-based progress as a separate concept rather than conflating a whole-book round with spaced-repetition intervals.

Two independent dimensions:
- book/list round: the student's progress through their own collected vocabulary list
- memory state: current recall strength and next review time

A word may be in round 2 and still be due for review. A word should not be marked mastered merely because the student has seen it once.

Recommended recall actions:
- couldn't recall
- recognized with effort
- recalled confidently
- spelling / form correct (separate check)

The student can review in list order, due-first mode, or weak-word mode. Avoid automatically hiding mastered words; allow occasional checks.

### 4. Language Capture Inbox

The inbox accepts:
- manually typed entries
- pasted AI output
- OCR text from photos of paper notes
- selected words / phrases / sentences from reading material

Every capture should preserve provenance:
- source type
- source title or paper
- question type
- date captured
- original sentence or surrounding context
- original image URI when available
- extraction method (manual, OCR, AI-assisted)
- confirmation state (unreviewed, edited, confirmed, rejected)

AI output must remain a draft until the student confirms it. OCR results must be editable. Keep the original image so the student can verify recognition.

### 5. Chunks

Store useful multi-word units rather than isolated impressive-looking phrases.

Fields:
- expression
- meaning / usage note
- pattern and required preposition / complement
- example sentence
- topic tags
- linked vocabulary
- source and context
- priority: high, medium, reference
- recall state and next review time

### 6. Sentences

Store complete sentences with:
- original sentence
- context and source
- translation or meaning note
- sentence structure / grammar point
- useful reusable chunk(s)
- possible writing function
- optional student imitation / rewrite
- recall state

Do not label a sentence "high-value" solely because it looks advanced. Prefer clear, natural, reusable expressions that fit Gaokao tasks.

### 7. Writing Lab

Support both practical writing (应用文) and continuation writing (读后续写).

Organize by:
- topic (education, technology, environment, culture, growth, relationships, volunteering, society, etc.)
- communicative function (inviting, thanking, apologizing, recommending, describing, persuading, narrating, emotion, action, transition, ending)
- item type (idea, evidence, example, sentence, paragraph pattern, transition, narrative detail)
- source and applicability notes

Keep practical-writing conventions separate from continuation-writing narrative language. Avoid encouraging memorized paragraphs that do not answer the prompt.

### 8. Reading and Listening Records

Reading records:
- source and passage
- topic and genre
- completion date
- difficult words and chunks
- sentence captures
- main idea / structure notes
- question types and error notes

Listening records:
- source and audio title
- date and optional duration
- first-pass result and difficult segment timestamps
- missed words / connected speech / distractors
- transcript notes when available
- replay and review notes

Listening should not be reduced to vocabulary memorization. Track sound recognition and listening-specific issues separately.

## AI extraction and prioritization

AI should analyze only the material the student chooses to provide. It should return structured candidate items with:
- exact source excerpt
- candidate word / chunk / sentence
- meaning in this context
- why it may be useful
- likely skill or question-type relevance
- confidence and any ambiguity

Priority should combine:
1. relevance to the student's current training focus
2. whether it blocks comprehension
3. usefulness across multiple contexts
4. usefulness for writing output
5. the student's own recall errors and repeated encounters

Do not claim general corpus frequency from one worksheet or passage. Frequency claims require a defined corpus and actual counts. For one source, describe an item as useful in this context, not statistically high-frequency.

AI suggestions are never silently saved. The student confirms, edits, or rejects them. Sending notebook images or learning records to a provider requires explicit user action and should be limited to the selected material.

## Suggested implementation sequence

1. English workflow and data model: weekly focus, practice-session provenance, and capture inbox.
2. Vocabulary round management, bulk import, active recall, and spelling checks.
3. Chunk and sentence libraries with links to words and source sessions.
4. Photo capture and OCR for handwritten / printed notes, with editable recognition results.
5. Writing Lab for practical writing and continuation writing.
6. Reading and listening logs with skill-specific review.
7. AI-assisted extraction and feedback, after provider adapters and explicit context-sharing controls are reliable.

## UX principles

- Local-first by default.
- Fast manual capture; no mandatory AI call.
- Keep original paper-note images and source context.
- The student owns weekly focus and training volume.
- AI suggestions are drafts, not authority.
- Separate recognition, meaning recall, spelling, and productive use.
- Show progress without turning every activity into a streak or pressure metric.
