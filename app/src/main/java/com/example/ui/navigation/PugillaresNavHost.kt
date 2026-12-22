package com.example.ui.navigation

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.PugillaresApp
import com.example.R
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.LabelsScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.SyncSettingsScreen
import com.example.ui.screens.TrashScreen
import com.example.ui.viewmodel.EditorViewModel
import com.example.ui.viewmodel.NotesViewModel
import com.example.ui.viewmodel.SyncViewModel
import kotlinx.coroutines.launch

object Routes {
    const val NOTES = "notes"
    const val EDITOR = "editor/{noteId}"
    const val LABELS = "labels"
    const val TRASH = "trash"
    const val SYNC = "sync"

    fun editor(noteId: String) = "editor/$noteId"
}

@Composable
fun PugillaresNavHost() {
    val context = LocalContext.current
    val app = context.applicationContext as PugillaresApp
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val notesViewModel: NotesViewModel = viewModel(
        factory = NotesViewModel.Factory(app.repository, app.syncPreferences, app.syncEngine)
    )
    val notesState by notesViewModel.uiState.collectAsStateWithLifecycle()
    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStack?.destination?.route ?: Routes.NOTES

    val undoLabel = stringResource(R.string.snackbar_undo)
    val movedToTrashMsg = stringResource(R.string.snackbar_moved_to_trash)
    val restoredMsg = stringResource(R.string.snackbar_restored)
    val deletedForeverMsg = stringResource(R.string.snackbar_deleted_forever)

    val gesturesEnabled = currentRoute == Routes.NOTES

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = gesturesEnabled,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.width(300.dp)
            ) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )

                val itemPadding = NavigationDrawerItemDefaults.ItemPadding
                val itemShape = RoundedCornerShape(16.dp)

                NavigationDrawerItem(
                    label = { Text(stringResource(R.string.nav_notes)) },
                    icon = { Icon(Icons.Outlined.Lightbulb, contentDescription = null) },
                    selected = currentRoute == Routes.NOTES && notesState.selectedLabelId == null,
                    shape = itemShape,
                    onClick = {
                        notesViewModel.selectLabel(null)
                        scope.launch { drawerState.close() }
                        navController.navigate(Routes.NOTES) {
                            popUpTo(Routes.NOTES) { inclusive = true }
                        }
                    },
                    modifier = Modifier
                        .padding(itemPadding)
                        .testTag("drawer_nav_notes")
                )

                NavigationDrawerItem(
                    label = { Text(stringResource(R.string.nav_labels)) },
                    icon = { Icon(Icons.Outlined.Label, contentDescription = null) },
                    selected = currentRoute == Routes.LABELS,
                    shape = itemShape,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(Routes.LABELS) { launchSingleTop = true }
                    },
                    modifier = Modifier
                        .padding(itemPadding)
                        .testTag("drawer_nav_labels")
                )

                if (notesState.labels.isNotEmpty()) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                    notesState.labels.forEach { label ->
                        NavigationDrawerItem(
                            label = { Text(label.name) },
                            icon = { Icon(Icons.Outlined.Label, contentDescription = null) },
                            selected = currentRoute == Routes.NOTES && notesState.selectedLabelId == label.id,
                            shape = itemShape,
                            onClick = {
                                notesViewModel.selectLabel(label.id)
                                scope.launch { drawerState.close() }
                                navController.navigate(Routes.NOTES) {
                                    popUpTo(Routes.NOTES) { inclusive = true }
                                }
                            },
                            modifier = Modifier.padding(itemPadding)
                        )
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                NavigationDrawerItem(
                    label = { Text(stringResource(R.string.nav_trash)) },
                    badge = {
                        if (notesState.trashedNotes.isNotEmpty()) {
                            Text(
                                text = "${notesState.trashedNotes.size}",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    },
                    icon = { Icon(Icons.Outlined.Delete, contentDescription = null) },
                    selected = currentRoute == Routes.TRASH,
                    shape = itemShape,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(Routes.TRASH) { launchSingleTop = true }
                    },
                    modifier = Modifier
                        .padding(itemPadding)
                        .testTag("drawer_nav_trash")
                )

                NavigationDrawerItem(
                    label = { Text(stringResource(R.string.nav_sync)) },
                    badge = {
                        if (notesState.syncStats.totalPending > 0) {
                            Text(
                                text = "${notesState.syncStats.totalPending}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    icon = { Icon(Icons.Outlined.CloudSync, contentDescription = null) },
                    selected = currentRoute == Routes.SYNC,
                    shape = itemShape,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(Routes.SYNC) { launchSingleTop = true }
                    },
                    modifier = Modifier
                        .padding(itemPadding)
                        .testTag("drawer_nav_sync")
                )
            }
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background
        ) { _ ->
            NavHost(
                navController = navController,
                startDestination = Routes.NOTES
            ) {
                composable(Routes.NOTES) {
                    NotesScreen(
                        uiState = notesState,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onOpenSync = { navController.navigate(Routes.SYNC) { launchSingleTop = true } },
                        onOpenNote = { noteId -> navController.navigate(Routes.editor(noteId)) },
                        onCreateNote = { type ->
                            notesViewModel.createNote(type) { newId ->
                                navController.navigate(Routes.editor(newId))
                            }
                        },
                        onSearchQueryChange = notesViewModel::onSearchQueryChange,
                        onSelectFilter = notesViewModel::selectFilter,
                        onSelectLabel = notesViewModel::selectLabel,
                        onToggleViewMode = notesViewModel::toggleViewMode,
                        onToggleSelection = notesViewModel::toggleSelection,
                        onClearSelection = notesViewModel::clearSelection,
                        onToggleSelectedPinned = notesViewModel::toggleSelectedPinned,
                        onColorSelected = notesViewModel::updateSelectedColor,
                        onApplyLabelToSelected = notesViewModel::applyLabelToSelected,
                        onCreateLabelAndApply = { name ->
                            notesViewModel.createLabel(name) { labelId ->
                                if (labelId != null) notesViewModel.applyLabelToSelected(labelId)
                            }
                        },
                        onTrashSelected = {
                            notesViewModel.moveSelectedToTrash { trashedIds ->
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = if (trashedIds.size == 1) movedToTrashMsg
                                        else "${trashedIds.size} Notizen in Papierkorb verschoben",
                                        actionLabel = undoLabel,
                                        duration = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        notesViewModel.restoreNotes(trashedIds)
                                    }
                                }
                            }
                        },
                        onToggleChecklistItem = notesViewModel::toggleChecklistItemFromCard
                    )
                }

                composable(
                    route = Routes.EDITOR,
                    arguments = listOf(navArgument("noteId") { type = NavType.StringType })
                ) { entry ->
                    val noteId = entry.arguments?.getString("noteId") ?: return@composable
                    val editorViewModel: EditorViewModel = viewModel(
                        key = "editor_$noteId",
                        factory = EditorViewModel.Factory(noteId, app.repository)
                    )
                    val editorState by editorViewModel.uiState.collectAsStateWithLifecycle()

                    EditorScreen(
                        uiState = editorState,
                        onBack = { navController.popBackStack() },
                        onTitleChange = editorViewModel::onTitleChange,
                        onContentChange = editorViewModel::onContentChange,
                        onNewItemDraftChange = editorViewModel::onNewChecklistDraftChange,
                        onSubmitNewItem = editorViewModel::submitNewChecklistItem,
                        onUpdateItemText = editorViewModel::updateChecklistItemText,
                        onToggleItemChecked = editorViewModel::toggleChecklistItemChecked,
                        onDeleteItem = editorViewModel::deleteChecklistItem,
                        onMoveItem = editorViewModel::moveChecklistItem,
                        onToggleCheckedSection = editorViewModel::toggleCheckedSection,
                        onTogglePin = editorViewModel::togglePin,
                        onSelectColor = editorViewModel::selectColor,
                        onToggleLabel = editorViewModel::toggleLabel,
                        onCreateAndAttachLabel = editorViewModel::createAndAttachLabel,
                        onToggleNoteType = editorViewModel::toggleNoteType,
                        onDuplicate = {
                            editorViewModel.duplicateNote { duplicatedId ->
                                navController.navigate(Routes.editor(duplicatedId))
                            }
                        },
                        onMoveToTrash = {
                            editorViewModel.moveToTrash {
                                navController.popBackStack()
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = movedToTrashMsg,
                                        actionLabel = undoLabel,
                                        duration = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        notesViewModel.restoreNotes(listOf(noteId))
                                    }
                                }
                            }
                        },
                        onRestore = {
                            editorViewModel.restoreFromTrash()
                            scope.launch { snackbarHostState.showSnackbar(restoredMsg) }
                        },
                        onDeleteForever = {
                            editorViewModel.deleteForever {
                                navController.popBackStack()
                                scope.launch { snackbarHostState.showSnackbar(deletedForeverMsg) }
                            }
                        }
                    )
                }

                composable(Routes.LABELS) {
                    LabelsScreen(
                        labels = notesState.labels,
                        onBack = { navController.popBackStack() },
                        onCreateLabel = { name -> notesViewModel.createLabel(name) },
                        onRenameLabel = notesViewModel::renameLabel,
                        onDeleteLabel = notesViewModel::deleteLabel
                    )
                }

                composable(Routes.TRASH) {
                    TrashScreen(
                        trashedNotes = notesState.trashedNotes,
                        onBack = { navController.popBackStack() },
                        onOpenNote = { noteId -> navController.navigate(Routes.editor(noteId)) },
                        onRestoreNote = { id ->
                            notesViewModel.restoreNotes(listOf(id))
                            scope.launch { snackbarHostState.showSnackbar(restoredMsg) }
                        },
                        onDeleteForever = { id ->
                            notesViewModel.deleteNotesForever(listOf(id))
                            scope.launch { snackbarHostState.showSnackbar(deletedForeverMsg) }
                        },
                        onEmptyTrash = {
                            notesViewModel.emptyTrash()
                            scope.launch { snackbarHostState.showSnackbar(deletedForeverMsg) }
                        }
                    )
                }

                composable(Routes.SYNC) {
                    val syncViewModel: SyncViewModel = viewModel(
                        factory = SyncViewModel.Factory(
                            appContext = app,
                            repository = app.repository,
                            preferences = app.syncPreferences,
                            syncEngine = app.syncEngine
                        )
                    )
                    val syncState by syncViewModel.uiState.collectAsStateWithLifecycle()
                    SyncSettingsScreen(
                        uiState = syncState,
                        onBack = { navController.popBackStack() },
                        onSaveSettings = syncViewModel::saveSettings,
                        onTestHealth = syncViewModel::testHealth,
                        onSyncNow = syncViewModel::syncNow,
                        onInsertDemoNotes = syncViewModel::insertDemoNotes
                    )
                }
            }
        }
    }
}
