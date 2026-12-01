# Architecture

App concept: see [[Spec - Pottery Logbook]].

## MVP shape

- **UI**: Jetpack Compose, MVVM. Nav graph: Gallery → Series view / Piece detail → Add/Edit Piece / Add/Edit Series.
- **Persistence**: Room database, local-only (see [[Decisions]], 2026-12-01). Tables mirror the entities in the spec: `Series`, `Piece`, `Media`, `Tag`, `PieceTag`.
- **Media storage**: files live in app-private storage; Room only stores the `uri`/path plus metadata (type, caption, sort order). Keeps the DB small and lets photo/video handling reuse platform pickers (`ActivityResultContracts.PickVisualMedia` / camera intent) without duplicating bytes into the DB.
- **IDs**: use stable UUIDs (not autoincrement ints) for `Series`/`Piece`/`Media`/`Tag` from day one. Costs nothing now; avoids an ID-remapping migration if/when cloud sync (Phase 2+) is added later.
- **Repository layer**: one repository per aggregate (Series+Piece, Media, Tag) sitting between ViewModels and Room/file storage — this is the seam where a future sync layer would plug in without the UI layer changing.

## Deferred (not MVP)

- No network layer, no auth — local-only storage is the explicit MVP decision ([[Decisions]]).
- No background work (firing timers, reminders) yet — Phase 2+ per the spec.
