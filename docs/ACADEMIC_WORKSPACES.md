# NEXUS Academic Workspaces

Last updated: 2026-12-06

## Product rule

NEXUS is one personal learning system with subject-specific workflows. Shared infrastructure should include planning, capture, search, review scheduling, mistake history, attachments, and AI assistance. The learning operation itself must remain subject-aware.

Do not force every subject into a vocabulary-card or generic flashcard workflow.

## Shared foundation

Every subject can use:
- weekly focus and daily study tasks
- source / paper / exercise provenance
- mistake records with images, original question, student attempt, correct reasoning, error category, and next review date
- knowledge cards and searchable tags
- review history and weak-item queue
- optional AI analysis with explicit user confirmation before saving
- local-first storage and offline review

Subject and knowledge-point lists must be editable. Do not assume a fixed Gaokao subject combination.

## Subject workspaces

### English

- 30 vocabulary checks, 20 chunk checks, 5 reading-sentence checks, and 3 productive-writing sentence checks as configurable defaults.
- Separate book/list rounds from spaced repetition.
- Separate reading recognition, listening recognition, and productive writing tags.
- Preserve source sentences and paper-note provenance.
- AI phrase extraction must distinguish collocations, phrasal verbs, lexical bundles, discourse markers, grammatical frames, and idioms.
- Frequency claims require a named corpus, corpus size, occurrence counts, and document dispersion. One passage cannot establish high frequency.
- Writing support covers both practical writing and continuation writing, but does not turn reading phrases into forced essay templates.

### Mathematics

Core objects:
- problem record and source
- topic / subtopic / question type
- student's original solution steps
- first incorrect or missing step
- correct reasoning and alternative method
- conditions and domain restrictions
- reusable method / theorem / formula
- a new variant problem and a later re-test

Review modes:
- identify the next step
- reconstruct a proof or derivation
- choose a method and explain why
- solve a changed-parameter variant
- detect a hidden condition or invalid transformation

Do not judge mathematical mastery from recognizing a formula alone.

### Physics

Core objects:
- physical situation and diagram
- system boundary and idealization
- known / unknown quantities
- force or interaction model
- governing laws and equations
- sign convention, units, and validity conditions
- derivation, result, and reasonableness check

Review modes:
- identify the system and forces
- choose a model / law
- explain assumptions
- reconstruct a derivation
- analyze a changed condition

Do not reduce physics to formula memorization. Prioritize modeling and the chain from situation to equations.

### Chemistry

Core objects:
- concept and reaction
- reaction conditions
- observable phenomenon
- ionic / molecular equation where relevant
- redox or equilibrium reasoning
- experiment setup, variables, controls, and evidence
- common confusion and exception

Review modes:
- predict products or phenomena from stated conditions
- distinguish similar concepts
- complete and explain a reaction
- analyze experimental evidence
- trace a process or calculation

### Biology

Core objects:
- structure and function
- process stages and causal relationships
- regulation / feedback
- experimental design and variables
- evidence, graph, and data interpretation
- terminology and common confusions

Review modes:
- reconstruct a process
- explain a causal chain
- interpret a graph or experiment
- distinguish similar mechanisms
- apply a concept to a new context

### Chinese and humanities

Support:
- text / source excerpts and provenance
- theme, argument, evidence, and structure
- reading-question type and answer framework
- writing material, examples, and argument links
- historical sequence, geography process, or political concept maps where relevant

Review should test retrieval and application, not only recognition of copied notes.

## Cross-subject mistake taxonomy

Allow both a common layer and subject-specific tags:
- concept gap
- condition / scope missed
- reasoning step missing
- method selection
- calculation / execution
- reading / information extraction
- expression / answer structure
- careless execution (only when supported by the student's analysis)

The app should avoid automatically classifying an error as "careless". Ask the student or let AI propose a draft explanation for confirmation.

## Development sequence

1. Implement the daily English retrieval planner and English content records.
2. Add the daily English check UI and persist attempts.
3. Add paper-note capture, OCR correction, and source-linked AI extraction.
4. Add reusable mistake records with subject-specific metadata.
5. Build Mathematics and Physics problem-analysis flows.
6. Add Chemistry, Biology, Chinese, and humanities knowledge workflows.
7. Add cross-subject dashboards that show weak topics and review load without creating punitive streaks.

## Design constraints

- Student controls weekly focus and can skip or adjust a day.
- Configured daily checks are review targets, not new-content quotas.
- Due and weak items take priority, followed by new items and cumulative checks.
- Subject-specific review must remain meaningful and not be reduced to generic flashcards.
- AI outputs are editable proposals; no silent data writes.
- Preserve original images and text for verification.
