# Reminders and Spaced Repetition

## Implemented WorkManager reminders

- Scheduled task-start reminders, refreshed when a task is edited or postponed and cancelled when it is completed, deferred, or deleted.
- Six-week goal mastery-review reminders, scheduled when a goal is created or reviewed and restored from Room at app startup.
- Individual due-item reminders for vocabulary, English active-recall cards, Chinese recitation segments, and mistakes.
- Each review worker re-reads the persisted record before notifying. If the due date changed while WorkManager was waiting, the worker replaces the stale request with the latest due date.
- Tapping a review notification opens NEXUS. Android 13+ notification permission is requested when a user adds a task or learning material.

These are individual notifications, not a daily aggregate digest. Overdue items remain visible in the in-app review queue; startup does not repeatedly notify for every already-overdue item.

## Spaced repetition

### Vocabulary
- Each card stores an interval, ease-like factor, repetition count, and next due timestamp.
- Successful recall increases the interval.
- Difficult recall shortens the interval.
- Failed recall returns the card to a short relearning interval.
- Every review event is stored, so scheduler versions can be recalibrated without losing history.

### English active recall
- Words, chunks, reading sentences, and writing sentences have independent item records and due timestamps.
- The student sees a Chinese cue first, reveals the English expression, then grades recall as not remembered, fuzzy, or fluent.
- Review outcomes update the next due date and schedule the next reminder.

### Chinese recitation
- Passages are divided into student-defined phrase segments.
- Each segment stores attempts, mastery state, last practice time, and next review timestamp.
- New or fuzzy segments return quickly; mastered segments use 3 / 7 / 14-day intervals as successful attempts accumulate.

### Mistakes and six-week goals
- Mistakes return to the queue according to their saved next-review timestamp; review actions schedule the next reminder.
- Six-week goal reviews record mastery level and remaining weak points, then schedule the next review using the recorded outcome.

## Still to implement and validate

- Daily aggregate review digest for all due and overdue queues.
- Reminder lead-time settings, quiet hours, snooze, and recurring task reminders.
- Evening review reminders and task-end check-ins.
- Delivery reliability across reboot, Doze, notification permission changes, and OEM battery restrictions.

Android and device manufacturers control notification delivery and dismissal. WorkManager is inexact; NEXUS cannot guarantee an exact delivery time. Test reminder behavior on the target phone, including HarmonyOS.
