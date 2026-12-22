package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PugillaresDatabase
import com.example.data.model.NoteType
import com.example.data.model.SyncState
import com.example.data.prefs.SyncPreferences
import com.example.data.remote.ChecklistItemSyncDto
import com.example.data.remote.HealthResponse
import com.example.data.remote.PugillaresApi
import com.example.data.remote.SyncPayloadDto
import com.example.data.remote.SyncRequestDto
import com.example.data.remote.SyncResponseDto
import com.example.data.repository.NotesRepository
import com.example.data.sync.SyncEngine
import com.example.data.sync.SyncResult
import com.example.util.SortOrderHelper
import com.example.util.UuidV7
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import retrofit2.Response
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class PugillaresSyncTest {

    private lateinit var db: PugillaresDatabase
    private lateinit var prefs: SyncPreferences

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        db = PugillaresDatabase.createInMemory(context)
        prefs = SyncPreferences(context)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun uuidV7_generatesValidTimeOrderedIds() {
        val earlier = UuidV7.generate(1_700_000_000_000L)
        val later = UuidV7.generate(1_700_000_005_000L)
        assertEquals(7, UUID.fromString(earlier).version())
        assertEquals(7, UUID.fromString(later).version())
        assertTrue(earlier < later)
    }

    @Test
    fun sortOrderHelper_rebalancesWhenGapCollapses() {
        data class Item(val id: String, val order: Double)

        val collapsed = listOf(
            Item("a", 1000.0),
            Item("b", 1000.0 + 1e-8),
            Item("c", 2000.0)
        )
        assertNull(SortOrderHelper.between(collapsed[0].order, collapsed[1].order))

        val updates = SortOrderHelper.computeMove(
            items = collapsed,
            fromIndex = 2,
            toIndex = 1,
            orderOf = { it.order }
        )
        assertEquals(3, updates.size)
        assertEquals("a", updates[0].first.id)
        assertEquals("c", updates[1].first.id)
        assertEquals("b", updates[2].first.id)
        assertTrue(updates[0].second < updates[1].second)
        assertTrue(updates[1].second < updates[2].second)
    }

    @Test
    fun ftsSearch_indexesChecklistsAndRespectsTombstonesAndTrash() = runTest {
        val engine = SyncEngine(db.dao(), prefs)
        val repo = NotesRepository(db.dao(), prefs, engine)

        val noteId = repo.createNote(type = NoteType.CHECKLIST, title = "Wochenmarkt")
        val milkItemId = repo.addChecklistItem(noteId, "Frische Milch (1,5 L)")
        repo.addChecklistItem(noteId, "Sauerteigbrot")

        assertTrue(repo.searchNoteIdsOnce("Milch").contains(noteId))
        assertTrue(repo.searchNoteIdsOnce("sauer").contains(noteId))

        // Delete checklist item -> creates tombstone and updates FTS4 immediately
        repo.deleteChecklistItem(milkItemId)
        assertFalse(repo.searchNoteIdsOnce("Milch").contains(noteId))
        assertTrue(repo.searchNoteIdsOnce("Sauerteigbrot").contains(noteId))
        assertNotNull(db.dao().getChecklistItemById(milkItemId)?.deletedAt)

        // Move note to trash -> excluded from FTS4
        repo.moveToTrash(listOf(noteId))
        assertFalse(repo.searchNoteIdsOnce("Sauerteigbrot").contains(noteId))

        // Restore note -> back in FTS4
        repo.restoreFromTrash(listOf(noteId))
        assertTrue(repo.searchNoteIdsOnce("Sauerteigbrot").contains(noteId))
    }

    @Test
    fun syncEngine_localRevisionGuardPreventsLostEditsMidFlight() = runTest {
        prefs.saveServerSettings("https://sync.example.test/", "secret-token", autoSyncEnabled = true)

        var serverCursor = 10L
        val fakeApi = object : PugillaresApi {
            override suspend fun health(): Response<HealthResponse> =
                Response.success(HealthResponse(status = "ok", protocolVersion = 1))

            override suspend fun sync(request: SyncRequestDto): Response<SyncResponseDto> {
                serverCursor += 1L
                return Response.success(
                    SyncResponseDto(
                        newCursor = serverCursor,
                        appliedIds = request.changes.notes.map { it.id }
                    )
                )
            }
        }

        val engine = SyncEngine(db.dao(), prefs) { _, _ -> fakeApi }
        val repo = NotesRepository(db.dao(), prefs, engine)

        val noteId = repo.createNote(type = NoteType.TEXT, title = "Entwurf", content = "Erster Satz")
        assertEquals(1L, db.dao().getNoteById(noteId)?.localRevision)

        // Simulate user typing a second sentence while the sync HTTP call is in flight
        val firstResult = engine.syncOnce(overrideBeforeAck = {
            repo.updateNoteText(noteId, "Entwurf", "Erster Satz. Zweiter Satz.")
        })
        assertTrue(firstResult is SyncResult.Success)

        val afterFirstSync = db.dao().getNoteById(noteId)!!
        assertEquals(2L, afterFirstSync.localRevision)
        assertEquals(0L, afterFirstSync.syncedRevision)
        assertTrue("Note must stay dirty after mid-flight edit", afterFirstSync.localRevision > afterFirstSync.syncedRevision)

        // Second sync without concurrent edits marks revision 2 as SYNCED cleanly
        val secondResult = engine.syncOnce()
        assertTrue(secondResult is SyncResult.Success)

        val afterSecondSync = db.dao().getNoteById(noteId)!!
        assertEquals(2L, afterSecondSync.localRevision)
        assertEquals(2L, afterSecondSync.syncedRevision)
        assertEquals(SyncState.SYNCED.name, afterSecondSync.syncState)
        assertEquals(12L, afterSecondSync.serverVersion)
    }

    @Test
    fun syncEngine_itemLevelLwwDoesNotClobberDirtyChecklistItem() = runTest {
        prefs.saveServerSettings("https://sync.example.test/", "", autoSyncEnabled = true)

        val emptyApi = object : PugillaresApi {
            override suspend fun health(): Response<HealthResponse> =
                Response.success(HealthResponse(status = "ok", protocolVersion = 1))
            override suspend fun sync(request: SyncRequestDto): Response<SyncResponseDto> =
                Response.success(SyncResponseDto(newCursor = 5L))
        }

        val initEngine = SyncEngine(db.dao(), prefs) { _, _ -> emptyApi }
        val repo = NotesRepository(db.dao(), prefs, initEngine)

        val noteId = repo.createNote(type = NoteType.CHECKLIST, title = "Liste")
        val itemA = repo.addChecklistItem(noteId, "Milch")
        val itemB = repo.addChecklistItem(noteId, "Brot")
        // Initial sync commits both items
        initEngine.syncOnce()

        // Edit itemA locally (dirty), leave itemB clean
        repo.setChecklistItemChecked(itemA, true)

        val serverNow = System.currentTimeMillis() + 60_000L
        val deltaApi = object : PugillaresApi {
            override suspend fun health(): Response<HealthResponse> =
                Response.success(HealthResponse(status = "ok", protocolVersion = 1))
            override suspend fun sync(request: SyncRequestDto): Response<SyncResponseDto> =
                Response.success(
                    SyncResponseDto(
                        newCursor = 9L,
                        changes = SyncPayloadDto(
                            checklistItems = listOf(
                                ChecklistItemSyncDto(
                                    id = itemA,
                                    noteId = noteId,
                                    text = "Server-Milch",
                                    isChecked = false,
                                    sortOrder = 1000.0,
                                    updatedAt = serverNow,
                                    serverVersion = 9L
                                ),
                                ChecklistItemSyncDto(
                                    id = itemB,
                                    noteId = noteId,
                                    text = "Dinkelbrot",
                                    isChecked = true,
                                    sortOrder = 2000.0,
                                    updatedAt = serverNow,
                                    serverVersion = 9L
                                )
                            )
                        )
                    )
                )
        }

        val deltaEngine = SyncEngine(db.dao(), prefs) { _, _ -> deltaApi }
        // Simulate itemA modified mid-flight so its revision stays unacknowledged & dirty
        deltaEngine.syncOnce(overrideBeforeAck = {
            repo.updateChecklistItemText(itemA, "Lokale Milch")
        })

        val localA = db.dao().getChecklistItemById(itemA)!!
        val localB = db.dao().getChecklistItemById(itemB)!!
        assertEquals("Lokale Milch", localA.text)
        assertTrue(localA.isChecked)
        assertEquals("Dinkelbrot", localB.text)
        assertTrue(localB.isChecked)
    }
}
