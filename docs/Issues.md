# Issues

Lightweight issue tracker for this project. See [[../CLAUDE.md|CLAUDE.md]] for the format convention (keyword, status, what-not-how description).

## MIGRATIONS — implement real database migrations instead of destructive fallback

**Status**: Open — 2026-12-01

Right now, any change to the local database schema wipes all local data (series, pieces, photos, tags) on the next app update, because schema version bumps are currently handled by a destructive fallback rather than real migrations. That was a fine shortcut for the very first passes, but it directly fights the goal of dogfooding this app while building it: the point of using it as a real logbook during development is to keep what's logged, and every schema change currently throws it all away.

This issue is to make version-to-version upgrades seamless: when the schema changes, existing on-device data should survive an app update without the user losing anything, and ideally without noticing an upgrade happened at all beyond perhaps a brief one-time step.

Scope:
- A real migration path covering every schema version shipped so far, and a way of working going forward that doesn't silently regress to wiping data when the schema changes again.
- Confirming that imported photo files in app-private storage (referenced by path from the database, not stored in it) aren't orphaned or broken by a migration.

Out of scope: changing the schema itself beyond what's already shipped — this is purely about making upgrades non-destructive from here on.
