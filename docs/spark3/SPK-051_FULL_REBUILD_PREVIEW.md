# SPK-051 — Native rebuild preview

Baseline: `spark3/task-047-premium-experience` (Spark 3 Android, not the old Expo package).

The new visual system follows the approved electric-blue identity: original native spark artwork reserved for launch, onboarding and meaningful moments; quieter surfaces for writing. Today puts one focus-aware action first and reads live counts from Room. Journal search and categories act only on local records. The reflection editor protects an unsaved draft with a discard confirmation and reports a save only after storage succeeds. The progress view derives activity from actual dates; existing privacy, reminders, import/export, mood, photos, and optional resurfacing remain available.

## Release boundaries

- This is a side-by-side preview, not an upgrade to the legacy Expo package or a store release.
- No Room schema, storage location, archive format, network permission, or release keystore changes.
- The new launcher mark is original vector artwork. It does not package the owner's reference image.
- Manual review on the owner's physical device is still separate from software tests and emulator verification.
