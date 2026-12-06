# Reminders and Spaced Repetition

## Accountability reminders
- Task-start notification
- Task-end check-in
- Vocabulary review due notification
- Evening review reminder
- Optional snooze and repeat-until-acknowledged behavior where supported

Android and device manufacturers control notification delivery and dismissal. Users can revoke permission, enable quiet modes, or apply battery restrictions. NEXUS cannot guarantee an un-dismissable alert, force task completion, or block device use.

Use WorkManager for most scheduled work. Consider exact alarms only when justified, permission-gated, and explained. Test delivery on the target phone.

## Vocabulary scheduler
Start with an SM-2-inspired scheduler:
- Each card stores an interval, ease-like factor, repetition count, and next due timestamp.
- Successful recall increases the interval.
- Difficult recall shortens the interval.
- Failed recall returns the card to a short relearning interval.
- Every review event is stored, so scheduler versions can be recalibrated without losing history.

Distinguish recognition, active recall, and spelling because they measure different skills.
