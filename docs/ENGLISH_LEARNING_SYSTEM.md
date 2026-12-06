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


## 9. Daily Recitation and Retrieval Check

Daily verification is a core workflow, not an optional extra. The student currently studies from paper notes and wants a quick way to verify recall without repeatedly handwriting Chinese translations.

The daily session contains three fixed sections:
- Vocabulary
- Chunks
- Sentences

The exact daily counts should be configurable. Initial suggested defaults for a first prototype are 20 words, 8 chunks, and 3 sentences; these are starting settings, not mandatory targets. The student can change counts or shorten a session on a busy day.

### Vocabulary test modes
- English prompt -> recall Chinese meaning (tap to reveal or select/type a concise meaning).
- Chinese meaning -> type the English word.
- Spelling check for words that need productive recall.
- Context / familiar-word-new-meaning check when the entry contains multiple senses.

Do not require the student to type or copy the Chinese translation when it is already stored. Show the expected meaning after the answer, allow a quick self-rating where exact semantic matching is difficult, and record spelling separately from meaning.

### Chunk test modes
- Chinese or usage prompt -> recall the English chunk.
- Cloze deletion: hide the key phrase inside its original sentence.
- Complete the collocation / preposition pattern.
- Optional sentence-level typing for chunks marked as productive-writing targets.

Preserve the source sentence so a chunk is tested in context rather than as a disconnected string.

### Sentence test modes
- Cloze: hide one or more meaningful segments.
- Keyword cue -> reconstruct the target sentence or its key structure.
- Chinese cue -> produce the English sentence when the student marks it as a productive target.
- Meaning / structure recognition for sentences that are important for reading but not intended for verbatim memorization.

Do not require verbatim reproduction for every sentence. The student can classify a sentence as recognition, structure imitation, or full productive recall.

### Result and review behavior
- Record each attempt by item, mode, correctness, response, timestamp, and optional self-rating.
- Distinguish meaning recall, spelling accuracy, phrase accuracy, and sentence structure.
- Incorrect or uncertain items return to a short retry queue after feedback and are scheduled sooner for later review.
- Confident correct items are spaced out, but remain eligible for cumulative sampling.
- Each daily session mixes due items with a small sample of recently learned and older items.
- Show a concise end summary: tested, correct, needs review, spelling issues, and items promoted / returned to the weak list.
- Avoid punitive streaks, public rankings, or rigid daily quotas. The goal is useful feedback, not pressure.

### Efficiency requirements
- No handwriting or retyping Chinese definitions already stored in the app.
- Prefer tap-to-reveal, multiple choice, typed English recall, cloze, and quick self-rating.
- Accept reasonable meaning variants; do not rely on brittle exact-string matching for Chinese explanations.
- For English typed answers, normalize case and surrounding whitespace; handle punctuation carefully. Do not silently accept materially incorrect spelling.
- Keep a manual override so the student can correct an imperfect automatic judgment.

### Daily dashboard
The Home / English dashboard should show:
- today's vocabulary, chunk, and sentence checks
- estimated session size / progress
- due review versus new material
- a clear "start today's check" action
- a short result summary after completion

The daily check should work offline for locally stored material. AI may generate optional cloze prompts or explain mistakes, but the core test must not depend on a network request.


## 10. Confirmed Daily Targets for the 180-Day Exam Countdown

The student's requested default daily retrieval targets are:
- 30 vocabulary items
- 20 chunks / multi-word expressions
- 5 reading-focused sentences
- 3 productive writing sentences

This is 58 item checks per day, not 58 newly added items. The daily queue should combine due reviews, recent learning, and cumulative sampling. New-item intake must remain separate from the number of daily checks, and the student can adjust the targets on unusually busy days.

At these targets, 180 days represents up to 5,400 vocabulary checks, 3,600 chunk checks, 900 reading-sentence checks, and 540 writing-sentence checks. These are practice exposures, not unique-item quotas or guaranteed score outcomes.

The dashboard must distinguish:
- new items introduced
- due items reviewed
- cumulative items sampled
- items answered correctly
- items returned to the weak queue

## 11. Two Distinct Sentence Tracks

The daily sentence target is eight total sentences, split by purpose:
- 5 reading sentences: comprehension, contextual meaning, syntax, reference, clause relationships, and phrase recognition. Most should be tested through meaning, structure recognition, or selective cloze; verbatim translation is not always required.
- 3 writing sentences: productive recall, controlled transformation, imitation, and adaptation to a prompt. These should be tested by producing English, rebuilding a sentence from cues, or adapting a useful structure to a new topic.

Do not turn all reading sentences into memorized model compositions. Do not assume a sentence is useful for writing merely because it is difficult or sophisticated.

## 12. Corpus-Aware Phrase and Chunk Intelligence

A core AI capability is to identify useful recurring expressions for BOTH reading comprehension and writing, not merely collect "advanced composition phrases".

### Phrase taxonomy

Every candidate should be classified where applicable:
- lexical collocation (e.g. adjective-noun, verb-noun, adverb-adjective)
- phrasal verb / verb-preposition pattern
- fixed or semi-fixed expression
- lexical bundle / recurring word sequence
- discourse organizer / connective
- stance or evaluation expression
- reference expression
- grammatical frame / sentence builder
- idiom or non-compositional expression

### Skill orientation

Each item must receive independent skill tags:
- reading recognition
- listening recognition
- productive writing
- general / cross-skill

A phrase may be high-value for reading even if it is not a phrase the student should force into an essay. For example, expressions with figurative or context-dependent meanings, dense noun phrases, reference patterns, and common verb-preposition combinations can be important for comprehension without being writing templates.

Writing-oriented expressions should be natural, accurate, flexible, and appropriate to the task. Distinguish practical-writing functions from continuation-writing narrative functions.

### Evidence and frequency method

The AI must not infer statistical frequency from a single worksheet or from its own language-model intuition.

Use a tiered evidence model:
1. **Personal corpus frequency:** count occurrences across the student's imported reading passages, mock papers, school exercises, listening transcripts, and confirmed notes. Show number of documents containing the expression, total occurrences, and source types.
2. **Exam-domain evidence:** where a reliable, legally usable corpus of Gaokao / provincial mock / school assessment texts is available, calculate frequency and document dispersion within that corpus. Clearly label region, exam years, section, and corpus size.
3. **General reference evidence:** optionally compare against named, documented general English written or spoken corpora. Keep spoken and written registers separate.
4. **Single-source evidence:** if only one passage is available, label it "useful in this passage" or "new encounter", never "high-frequency".

For quantitative comparison:
- report raw occurrences and normalized frequency (for example, occurrences per million words) only when corpus size is known
- report document dispersion / range, not frequency alone
- normalize case, whitespace, punctuation, and inflectional variants carefully while preserving meaningful differences
- distinguish exact n-gram recurrence from grammatical patterns with variable slots
- use collocation association measures (such as MI or logDice) only with a defined corpus and adequate counts; do not treat association strength as the same thing as overall frequency
- preserve the original concordance lines and source links / IDs so the student can inspect context
- never combine listening, reading, and writing frequencies into one unlabeled score

### Ranking dimensions

Rank candidate expressions using separate, explainable dimensions:
- frequency and dispersion in the relevant corpus
- relevance to Gaokao reading / listening / writing domains
- comprehension importance (whether it blocks or changes interpretation)
- semantic opacity or non-obvious usage
- usefulness across different contexts
- personal recurrence and prior recall errors
- productive usefulness, only when natural and task-appropriate

Show why an item was selected. Avoid a single opaque "AI high-frequency score". Keep frequency, exam relevance, and personal priority separately visible.

### Example AI output

For each extracted expression, return:
- expression and variants
- contextual meaning
- grammatical / collocational pattern
- original sentence and surrounding context
- phrase type
- reading / listening / writing tags
- personal-corpus count and document dispersion, if measurable
- external corpus name, register, count, and normalized frequency, if available
- exam-domain evidence, if available
- confidence and uncertainty
- reason for prioritization
- suggested retrieval mode

AI suggestions remain drafts until the student reviews and confirms them.

## 13. Learning Goal: Qualitative Change, Not Just More Entries

The intended progression over the countdown is:
1. recognize more words and phrases in context
2. retrieve common meanings and patterns faster
3. distinguish literal, figurative, and context-specific meanings
4. notice phrase boundaries and sentence structure while reading and listening
5. select natural chunks for practical writing and continuation writing
6. adapt learned expressions to new contexts instead of copying fixed templates

Progress indicators should therefore include contextual recognition, recall speed where measurable, spelling, collocation accuracy, sentence comprehension, and successful transfer to a new writing prompt. Raw collection size alone is not a success metric.
