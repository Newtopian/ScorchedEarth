# Scorched Earth

Project documentation vault. Open this `docs/` folder directly as an Obsidian vault.

Despite the name/package (`dev.daigno.scorched`), this project is a **pottery logbook app** — see [[Spec - Pottery Logbook]] for what it actually is. The name is a holdover from early scaffolding; see [[Decisions]] (2026-12-01).

## Index

- [[Spec - Pottery Logbook]] — what the app does, MVP scope, data model
- [[Build Environment]] — dev shell, SDK, Gradle setup
- [[Architecture]] — app structure and design
- [[Decisions]] — decision log
- [[Issues]] — lightweight issue tracker (see `../CLAUDE.md` for the format)

## Status

Environment scaffolding complete. MVP implemented and verified on-device (Fairphone 6, wireless debugging): Room schema, all MVP screens, Gallery Grid/Browse modes, series-wide photo browsing, manual cover photos, and delete for pieces/series. See [[Decisions]] for the running history, [[Issues]] for known gaps (e.g. destructive schema migrations).
