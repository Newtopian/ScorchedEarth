# Spec — Pottery Logbook (MVP)

Goal: a single place to keep photos, video, and process notes for pottery pieces, from a potter's own practice. MVP narrows this to a **picture gallery with notes**; everything else below is explicitly phased.

## Prior art

See [[Decisions]] (2026-12-01 entry) for the competitive scan. Summary: every existing pottery app (Pottery Log, ClayLab, Dasti, Potter's Mud Room, Kiln, Claybook) already covers clay/weight/trim/bisque/glaze/firing fields — that's a validated, copyable field set, not something to redesign from scratch. Gaps worth exploiting: none of them attach **video** to a piece, most are piece-centric with series/collections as a thin bolt-on, and the paid ones gate piece/photo counts.

## Core data model

**Series is the base organizing unit — not Piece.** Rationale: pieces are almost always made in batches (e.g. a glaze test run, a batch of mugs), and only some survive to the end; failures are data too, not just the survivor. A single piece is not a special case in the model, just a series with one member.

- **Series**
  - `id`, `name` (nullable — see implicit series below), `notes`, `createdAt`
- **Piece**
  - `id`, `seriesId` (FK, required), `label` (optional, e.g. "mug 3 of 6"), `outcome` (in-progress / success / failure), `notes`, `createdAt`, `coverMediaId` (nullable FK to Media — manual cover override, see below)
- **Media**
  - `id`, `pieceId` (FK), `uri`, `type` (photo for MVP; `video` reserved, see Phase 2), `stage` (forming / bisque / glazing / finished — see below), `caption` (optional), `sortOrder`
- **Tag**
  - `id`, `name`, `category` (free-form grouping, e.g. technique / glaze / form-type — not a fixed enum, so the user's own vocabulary ("mugs", "bowls", "porcelain", "celadon") grows organically)
- **PieceTag** (join table, many-to-many)

### Implicit series

Logging a single piece must never feel like "creating a series" first. When a piece is added without explicitly picking/creating a series, the app silently creates a `Series` with `name = null` containing just that piece. An unnamed series with exactly one piece renders in the gallery as if it were a standalone piece — no series chrome shown. The moment a second piece is added to it, or the user names it, it becomes a visible series. This is purely a presentation rule over the data above; there is no separate "standalone piece" entity to keep in sync.

### Tags vs. series

Series = "these pieces were made together as one batch/attempt." Tags = cross-cutting, loose categorization (technique, glaze, form type) that groups pieces *across* series/time. Both are needed; they answer different questions ("what came out of this firing/batch" vs. "show me all my celadon mugs").

### Outcome / failure tracking

MVP only needs a 3-state `outcome` on Piece (in-progress / success / failure) — enough to note that a piece didn't survive. Root-cause-of-failure detail (cracked in bisque vs. glaze defect, etc.) is Phase 2+ (see Casualty notes below), matching Potter's Mud Room's "casualty" field but deferred.

### Photos across a piece's lifecycle

A piece is almost never documented in one shot — a potter typically photographs it wet/trimming, again after bisque, maybe mid-glaze, and again finished. So Media's `stage` field (forming / bisque / glazing / finished) tags *when in the process* a photo was taken. This is independent of Piece's `outcome` (did it survive) — a failed piece can still have forming and bisque photos with no finished stage at all, which is in fact the normal case for a casualty.

Consequences for the UI: the piece detail view groups photos by stage, but only renders the stages that actually have photos — a piece that died in bisque simply never shows a "glazing" or "finished" group. The gallery's cover photo prefers the latest `finished` photo; lacking one, it falls back to the most recent photo of any stage, so a failed piece still gets a representative (if sadder) cover image instead of a blank tile. When logging new photos, the add/edit piece screen lets the user tag the batch being added with a stage up front (most photos are taken several at a time, all at the same stage) rather than per-photo.

Because stage lives on Media per-piece, **a series's members don't share a stage any more than they share an outcome** — a batch thrown together routinely has some pieces finished, one still glazing, and another just bisque-fired, all at the same time. The series view shows each member's own stage tag alongside its own outcome ring; the two are independent per piece, and neither rolls up into a single value for the series (see composition bar, below).

### Cover photo

A piece's "facing picture" — shown in the gallery tile, the series member grid, and Browse mode (below) — is automatic by default (prefer the latest `finished`-stage photo, else the most recent photo of any stage), but the potter can override it: long-pressing any thumbnail on the piece detail screen sets `Piece.coverMediaId` and shows a highlighted border on the chosen thumbnail. One resolver function (prefer the manual choice, else fall back to automatic) is used everywhere a cover is picked, so the override is consistent across the gallery, series view, and browse mode rather than being a per-screen concept.

### Representing state: piece vs. series

A Piece genuinely has one `outcome` at a time, so it's always shown as a single status indicator (chip/color). A **Series is not a single state** — a batch routinely ends up with a mix (e.g. 5 success, 1 failure), and collapsing that to one verdict hides the failure. So a series is never shown with a single status chip; instead its UI represents the *distribution* of its members' outcomes — a proportional composition indicator (share of success/failure/in-progress) plus a counts caption (e.g. "5 success · 1 failure"). This applies anywhere a series is summarized at a glance (gallery tile, series view header). See the Gallery and Series view mockups for the composition-bar treatment.

## MVP screens

- **Gallery** — two modes, toggled from the top bar:
  - **Grid** — all pieces as tiles (cover photo per piece/series — see Cover photo below), single-piece series shown flat, multi-piece series shown grouped/badged. Filter/group by series or by tag.
  - **Browse** — full-bleed, swipe piece-by-piece across the whole collection (flattened across all series, one stop per piece showing its cover photo, label, and outcome). Tapping the photo opens that piece's series, not the piece itself — browsing is about flipping through everything made, tapping drills into the batch it came from.
- **Series view** — a swipeable photo browser up top (every photo across every piece in the series, flattened and ordered piece-by-piece/stage-by-stage, each tagged with its piece and stage since swiping crosses piece boundaries), with the grid of member pieces and batch notes below for jumping straight to a specific piece. Series name/notes editable.
- **Piece detail** — photo set grouped by lifecycle stage (only populated stages shown), notes, outcome, tags, parent series link. Overflow menu: delete piece (cascades its photos/tags; if it was the series' last piece, the now-empty series is deleted too).
- **Add/edit piece** — photo capture/picker (tag the batch with a stage), notes, outcome, tags, series picker (defaults to "new implicit series").
- **Add/edit series** — name, notes; also reachable by promoting an implicit series. Overflow menu: delete series (cascades every member piece, their photos, and tags).

## Explicitly out of scope for MVP (Phase 2+)

Ordered roughly by expected value, not commitment:

1. **Process detail fields** — clay type, weight measured, trimming method.
2. **Bisque firing** — temperature, duration.
3. **Glaze detail** — type(s) used, application method, number of coats/layers.
4. **Glaze firing** — temperature, duration, cone, atmosphere.
5. **Video attachments** on Media (`type: video`) — field already reserved in the data model above so this is additive, not a migration.
6. **Firing log** — a Firing entity that many Pieces can link to (kiln load), separate from per-piece glaze-firing numbers.
7. **Casualty detail** — structured failure cause/lessons-learned beyond the `outcome` flag.
8. **Cost/time tracking, export/backup, cloud sync, sharing** — all deferred; see [[Architecture]] for why the local-only MVP storage choice doesn't block these later.

## Non-goals (for now)

- No accounts, no backend, no community/sharing feed (contrast with Dasti/Pottery Log).
- No studio-ops features (kiln scheduling, inventory, bookings — that's Ceramispace/Ceramik territory, a different product).
