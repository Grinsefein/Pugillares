# Pugillares — Backend & Offline-First Architecture

Pugillares is designed as an **offline-first** Android app with a cleanly separated `data/` layer and a minimal, self-hostable `POST /sync` contract.

---

## 1. Android Client Layout (`app/src/main/java/com/example/data/`)

```text
data/
├── model/
│   ├── DomainModels.kt        # Immutable UI/domain models (NoteItem, ChecklistItem, LabelItem)
│   └── Enums.kt               # NoteType, NoteColorKey, NotePalettePreset, SortMode, ViewMode
├── local/
│   ├── Entities.kt            # Room tables (notes, checklist_items, labels, note_labels, notes_fts)
│   ├── PugillaresDao.kt       # Queries, @Upsert writes, revision-guarded sync ACKs, FTS4 search
│   └── PugillaresDatabase.kt  # Room database schema & singleton provider
├── prefs/
│   └── SyncPreferences.kt     # DataStore preferences (serverUrl, authToken, cursor, palette, viewMode)
├── remote/
│   ├── PugillaresApi.kt       # Retrofit interface (GET /health, POST /sync) + OkHttp ApiFactory
│   └── SyncDtos.kt            # Moshi wire DTOs matching the self-hosted server contract
├── sync/
│   ├── SyncEngine.kt          # Mutex-guarded delta push/pull with revision safety
│   └── SyncWorker.kt          # WorkManager background worker (network-constrained)
└── repository/
    └── NotesRepository.kt     # Single source of truth for UI ViewModels
```

---

## 2. Recommended Self-Hosted Server Layout

Any backend implementing `GET /health` and `POST /sync` works out of the box (e.g., Go, Kotlin/Ktor, FastAPI, or Node.js/Fastify):

```text
server/
├── src/
│   ├── routes/
│   │   ├── health.ts          # GET /health (readiness + protocolVersion)
│   │   └── sync.ts            # POST /sync (delta push & cursor-based pull)
│   ├── middleware/
│   │   └── auth.ts            # Optional Bearer token check
│   ├── db/
│   │   ├── schema.sql         # Relational tables + monotonic server_version sequence
│   │   └── repository.ts      # Transactional upsert & cursor queries
│   └── index.ts               # Server entry point
├── migrations/
└── docker-compose.yml
```

---

## 3. REST Contract

All requests send `Accept: application/json` and optionally `Authorization: Bearer <token>`.

### `GET /health`
Response (`200 OK`):
```json
{
  "status": "ok",
  "protocolVersion": 1
}
```

### `POST /sync`
Request body:
```json
{
  "cursor": 42,
  "changes": {
    "notes": [],
    "checklistItems": [],
    "labels": [],
    "noteLabels": []
  }
}
```

Response (`200 OK`):
```json
{
  "newCursor": 45,
  "appliedIds": ["01941234-..."],
  "changes": {
    "notes": [],
    "checklistItems": [],
    "labels": [],
    "noteLabels": []
  }
}
```

---

## 4. Relational Schema Reference (`schema.sql`)

```sql
CREATE SEQUENCE sync_cursor_seq START 1;

CREATE TABLE notes (
  id             TEXT PRIMARY KEY,          -- UUIDv7
  title          TEXT NOT NULL DEFAULT '',
  content        TEXT NOT NULL DEFAULT '',
  note_type      TEXT NOT NULL,             -- 'TEXT' | 'CHECKLIST'
  color_key      TEXT NOT NULL,             -- semantic enum key
  is_pinned      BOOLEAN NOT NULL DEFAULT FALSE,
  sort_order     DOUBLE PRECISION NOT NULL,
  created_at     BIGINT NOT NULL,
  updated_at     BIGINT NOT NULL,
  trashed_at     BIGINT,                    -- Trash (7-day recovery)
  deleted_at     BIGINT,                    -- Permanent tombstone for sync
  server_version BIGINT NOT NULL DEFAULT nextval('sync_cursor_seq')
);

CREATE TABLE checklist_items (
  id             TEXT PRIMARY KEY,          -- UUIDv7
  note_id        TEXT NOT NULL REFERENCES notes(id),
  text           TEXT NOT NULL,
  is_checked     BOOLEAN NOT NULL DEFAULT FALSE,
  sort_order     DOUBLE PRECISION NOT NULL,
  updated_at     BIGINT NOT NULL,
  deleted_at     BIGINT,
  server_version BIGINT NOT NULL DEFAULT nextval('sync_cursor_seq')
);

CREATE TABLE labels (
  id             TEXT PRIMARY KEY,          -- UUIDv7
  name           TEXT NOT NULL,
  updated_at     BIGINT NOT NULL,
  deleted_at     BIGINT,
  server_version BIGINT NOT NULL DEFAULT nextval('sync_cursor_seq')
);

CREATE TABLE note_labels (
  note_id        TEXT NOT NULL REFERENCES notes(id),
  label_id       TEXT NOT NULL REFERENCES labels(id),
  updated_at     BIGINT NOT NULL,
  deleted_at     BIGINT,
  server_version BIGINT NOT NULL DEFAULT nextval('sync_cursor_seq'),
  PRIMARY KEY (note_id, label_id)
);

CREATE INDEX idx_notes_version      ON notes(server_version);
CREATE INDEX idx_items_version      ON checklist_items(server_version);
CREATE INDEX idx_labels_version     ON labels(server_version);
CREATE INDEX idx_note_labels_ver    ON note_labels(server_version);
```

---

## 5. Sync Guarantees

1. **UUIDv7 Primary Keys:** Time-ordered, collision-free IDs generated offline on device.
2. **Revision Guard (`localRevision == sentRevision`):** Client captures each row's `localRevision` before upload and only marks it synced if the user did not edit it while the request was in flight.
3. **Trash vs. Tombstone:** Moving a note to Trash sets `trashedAt`; deleting permanently sets `deletedAt` so other devices remove it cleanly during delta sync.
4. **Fractional `sortOrder`:** Double-precision ordering with automatic rebalancing whenever adjacent spacing drops below `1e-6`.
5. **Single-User Delta Cursor:** Clients send their last acknowledged `cursor` and receive every row with `server_version > cursor` alongside `newCursor`.
