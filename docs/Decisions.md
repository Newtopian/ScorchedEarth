# Decisions

Running log of notable project decisions.

## 2026-12-01 — Pivot to pottery logbook; MVP data model

Project purpose has been decided: this is a **pottery logbook app** — a single place for photos, video, and process notes (clay, weight, trimming, bisque/glaze firing) for pottery pieces. The "Scorched Earth" name/package (`dev.daigno.scorched`) is a holdover from the initial placeholder scaffold and is being **kept as-is for now** — not renamed to match the new purpose (revisit later if it becomes confusing).

**Prior art scan** (so we're not reinventing a solved field set) — all are dedicated potter's-journal apps already covering most of the fields in the pitch:

- [Pottery Log](https://potterylog.com/) — Projects → Collections, freemium (10 free projects)
- [ClayLab](https://apps.apple.com/us/app/claylab/id1455800155) — stage-tracked, firing log
- [Dasti](https://dasti.app/) — stage pipeline, community feed, free
- [The Potter's Mud Room](https://thepottersmudroom.com/) — glaze/clay library, firing logs, casualty tracking, cost tracking; freemium ($6.95/mo paid tier)
- [Kiln: Glaze & Firing Log](https://play.google.com/store/apps/details?id=com.kiln.app) — offline, one-time purchase, glaze/test-tile centric
- [Claybook](https://claybook.studio/) — stage logging + learning content/calculators
- Studio-ops tools (not direct competitors, different product): [Ceramispace](https://apps.apple.com/af/app/ceramispace-ceramics-studio/id1526050930), [KilnTrack](https://kilntrack.com/home), [Ceramik](https://ceramik.app/)

Observations that shaped the MVP decisions below: none of the competitors attach video to a piece; most are piece-centric with series/collections as an afterthought; paid tiers gate piece/photo counts low enough to be annoying.

**MVP data model decision**: Series is the base organizing unit, not Piece — pieces are almost always made in batches and not all survive, so failures need to be logged alongside successes rather than treated as absent pieces. A single piece logged on its own gets an **implicit series** (auto-created, unnamed, rendered as if standalone) so retroactively logging one-off pieces carries no extra burden; it silently becomes a "real" series if a second piece joins it or it's named. Loose cross-cutting categorization (technique, glaze, form type like "mugs"/"bowls") is modeled as free-form **tags**, orthogonal to series. Full rationale and field list: [[Spec - Pottery Logbook]].

**Storage decision**: local-only on-device storage (Room DB + app-private file storage for media) for MVP — no accounts, no backend, no subscription. Matches a gap identified in the competitive scan (free, no-subscription local-first apps like Dasti/Kiln exist and are well received) and avoids building auth/sync before the core logging flow is validated. Revisit if/when cloud sync or cross-device access is needed; see [[Architecture]] for how IDs/repository layering are kept sync-friendly for that later.

## 2026-12-01 — MVP implementation pass

First working pass of the app, per [[Spec - Pottery Logbook]] and [[Architecture]]. Builds via `./gradlew assembleDebug`; not yet run on a device or emulator (Nix devShell has no emulator package, and the only `adb`-visible device was offline) — treat as compiled-but-unverified until clicked through.

Implementation choices not already covered by the spec/architecture docs:

- **No DI framework.** A plain `PotteryLogbookApp : Application` exposes `SeriesRepository`/`MediaRepository`/`TagRepository` as lazily-built singletons; screens pull them via `LocalContext.current.applicationContext`. Revisit if the dependency graph grows past this MVP.
- **Photo picking uses the system Photo Picker** (`ActivityResultContracts.PickMultipleVisualMedia`), not a camera intent. This needs no runtime storage permission on any supported API level, which is why it was picked over a capture-photo flow. Camera capture is deferred, not in the MVP screens list.
- **The photo preview/confirm step lives inside `AddEditPieceScreen`**, not as a separate nav destination — it's a second state of the same screen/ViewModel rather than a route, to avoid passing photo URI lists through Navigation Compose's string-based args. Matches the "leave it as implementation detail" call made when this was designed.
- **Series "rename" is a plain field update**, not a state machine — promoting an implicit series is just giving it a name, exactly as described in the spec; there's no separate "promoted" flag anywhere.

**On-device testing (Fairphone 6, wireless debugging) caught two real bugs**:

1. `AddEditPieceViewModel.save()` discarded the series ID that `savePiece()` resolves for a new implicit series, so `PieceFormState.seriesId` stayed null and the screen's `state.seriesId?.let(onDone)` never fired — Save silently wrote to the DB every tap but never navigated away. Looked like "Save does nothing" to the user, who understandably retried it 8 times, producing 8 duplicate pieces (cleared via `pm clear` once fixed). Fixed by keeping the resolved series ID from `savePiece()`'s return value.
2. Editing an existing piece never loaded its already-saved photos into the form — `PieceFormState` only ever populated `draftPhotos` (newly picked, unsaved), never the piece's existing `Media` rows. The photos weren't actually deleted (still intact in the DB and visible on the piece's detail page), but the edit screen's photo grid looked empty, which read as data loss. Fixed by loading `existing.media` into a new `existingMedia` state field, shown read-only alongside new draft photos (still can't remove an existing photo in this MVP pass - that's a real gap, not yet scheduled).

Also changed: post-save navigation now goes to the saved piece's own detail page, not its (possibly implicit, unnamed) series page - more direct, and avoids landing on a generic "Series" screen for a one-off piece.

## 2026-12-01 — Gallery Browse mode and manual cover photos

Added a second Gallery mode (toggle in the top bar): **Browse** swipes piece-by-piece across the whole collection full-bleed (cover photo, label, outcome per piece), tapping opens the piece's series. This sits alongside the existing **Grid** mode rather than replacing it. See [[Spec - Pottery Logbook]] "Cover photo" and the Gallery screen entry.

Added `Piece.coverMediaId` (nullable) so the potter can manually pick a piece's "facing picture" instead of relying on the automatic rule (latest finished-stage photo, else most recent) — long-press a thumbnail on the piece detail screen, highlighted border shows the current cover. One shared resolver function (`pickCoverMedia`) is used everywhere a cover is picked (gallery tiles, series member grid, browse mode) so the override is consistent rather than a per-screen concept.

**Schema note**: this bumped the Room database version (1 → 2) with `fallbackToDestructiveMigration()` rather than a real migration — deliberate for now, since the app is pre-release and the schema is still moving; each version bump wipes local data. Revisit (write real migrations) before this ships to anyone besides this dev device. Verified on-device (Fairphone 6): mode toggle, browse pager swipe + tap-to-series, long-press cover selection, and the cover propagating to both the gallery tile and series member grid all confirmed working.

## 2026-12-01 — Add GitHub CLI to the dev shell

Added `pkgs.gh` to `flake.nix`'s devShell so `gh` is available without a global install, for working with issues/PRs against the repo directly from the shell. Authentication (`gh auth login`) is a one-time per-machine step, not something the flake can/should track.

## 2026-11-10 — Initial scaffolding

- **Platform**: Android, starting as a self-contained app (`dev.daigno.scorched`).
- **UI toolkit**: Jetpack Compose.
- **Dev environment**: Nix flake devShell (JDK 17 + Android SDK + Gradle), no global installs. See [[Build Environment]].
- **Docs**: plain Markdown under `docs/`, structured as an Obsidian vault.
- **License**: GPLv3.
- **Hosting**: public repo at [github.com/Newtopian/ScorchedEarth](https://github.com/Newtopian/ScorchedEarth).
