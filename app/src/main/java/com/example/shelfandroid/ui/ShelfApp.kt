package com.example.shelfandroid.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.shelfandroid.model.BookFormInput
import com.example.shelfandroid.model.toFormInput
import com.example.shelfandroid.ui.adaptive.NoBookSelected
import com.example.shelfandroid.ui.adaptive.TwoPane
import com.example.shelfandroid.ui.adaptive.isWideWindow
import com.example.shelfandroid.ui.detail.BookDetailScreen
import com.example.shelfandroid.ui.edit.EditBookScreen
import com.example.shelfandroid.ui.library.LibraryScreen
import com.example.shelfandroid.ui.search.SearchScreen
import com.example.shelfandroid.ui.search.SearchViewModel
import com.example.shelfandroid.ui.settings.SettingsScreen
import com.example.shelfandroid.ui.settings.SettingsViewModel

@Composable
fun ShelfApp() {
    val backStack = rememberNavBackStack(LibraryKey)
    val viewModel: ShelfViewModel = hiltViewModel()
    val libraryState by viewModel.uiState.collectAsStateWithLifecycle()

    // Never remove the last screen: a fast double tap on a back arrow would otherwise empty the back stack,
    // and NavDisplay refuses to show an empty one (the app crashes).
    val goBack: () -> Unit = { if (backStack.size > 1) backStack.removeLastOrNull() }

    NavDisplay(
        backStack = backStack,
        onBack = goBack,
        entryProvider = entryProvider {
            entry<LibraryKey> {
                val wide = isWideWindow()
                // The book shown in the right pane. It survives rotation, because it is saved.
                var selectedId by rememberSaveable { mutableStateOf<Long?>(null) }

                val library: @Composable () -> Unit = {
                    LibraryScreen(
                        state = libraryState,
                        onQueryChange = viewModel::onQueryChange,
                        onStatusFilterChange = viewModel::onStatusFilterChange,
                        onOrderChange = viewModel::onOrderChange,
                        onBookClick = { id ->
                            if (wide) selectedId = id else backStack.add(DetailKey(id))
                        },
                        onAddClick = { backStack.add(EditKey()) },
                        onSearchClick = { backStack.add(SearchKey) },
                        onSettingsClick = { backStack.add(SettingsKey) },
                        onRetry = viewModel::onRetry,
                    )
                }

                if (wide) {
                    TwoPane(
                        first = library,
                        second = {
                            val id = selectedId
                            if (id == null) {
                                NoBookSelected()
                            } else {
                                BookDetailRoute(
                                    bookId = id,
                                    viewModel = viewModel,
                                    onEditClick = { backStack.add(EditKey(id)) },
                                    onDeleted = { selectedId = null },
                                    onBack = null,
                                )
                            }
                        },
                    )
                } else {
                    library()
                }
            }
            entry<DetailKey> { key ->
                BookDetailRoute(
                    bookId = key.bookId,
                    viewModel = viewModel,
                    onEditClick = { backStack.add(EditKey(key.bookId)) },
                    onDeleted = goBack,
                    onBack = goBack,
                )
            }
            entry<SearchKey> {
                val searchViewModel: SearchViewModel = hiltViewModel()
                val query by searchViewModel.query.collectAsStateWithLifecycle()
                val searchState by searchViewModel.state.collectAsStateWithLifecycle()
                SearchScreen(
                    query = query,
                    state = searchState,
                    onQueryChange = searchViewModel::onQueryChange,
                    onRetry = searchViewModel::onRetry,
                    onResultClick = { result ->
                        backStack.add(
                            EditKey(
                                prefillTitle = result.title,
                                prefillAuthor = result.author,
                                prefillPages = result.pages?.toString().orEmpty(),
                            ),
                        )
                    },
                    onBack = goBack,
                )
            }
            entry<SettingsKey> {
                val settingsViewModel: SettingsViewModel = hiltViewModel()
                val settingsState by settingsViewModel.state.collectAsStateWithLifecycle()
                SettingsScreen(
                    state = settingsState,
                    onWeeklyBackupChange = settingsViewModel::onWeeklyBackupChange,
                    onBackupNow = settingsViewModel::onBackupNow,
                    onBack = goBack,
                )
            }
            entry<EditKey> { key ->
                EditRoute(key = key, viewModel = viewModel, goBack = goBack)
            }
        },
    )
}

@Composable
private fun BookDetailRoute(
    bookId: Long,
    viewModel: ShelfViewModel,
    onEditClick: () -> Unit,
    onDeleted: () -> Unit,
    onBack: (() -> Unit)?,
) {
    val lookup by remember(bookId) { viewModel.observeBook(bookId) }
        .collectAsStateWithLifecycle(initialValue = BookLookup.Loading)
    if (lookup == BookLookup.Loading) {
        Box(modifier = Modifier.fillMaxSize())
    } else {
        BookDetailScreen(
            book = (lookup as? BookLookup.Found)?.book,
            onPagesReadChange = { pages -> viewModel.setPagesRead(bookId, pages) },
            onEditClick = onEditClick,
            onDeleteClick = {
                viewModel.deleteBook(bookId)
                onDeleted()
            },
            onBack = onBack,
        )
    }
}

@Composable
private fun EditRoute(key: EditKey, viewModel: ShelfViewModel, goBack: () -> Unit) {
    if (key.bookId == null) {
        EditBookScreen(
            heading = "Add a book",
            initial = BookFormInput(
                title = key.prefillTitle,
                author = key.prefillAuthor,
                totalPages = key.prefillPages,
            ),
            pagesAlreadyRead = 0,
            onSave = { input ->
                viewModel.saveBook(null, input)
                goBack()
            },
            onBack = goBack,
        )
        return
    }
    val lookup by remember(key.bookId) { viewModel.observeBook(key.bookId) }
        .collectAsStateWithLifecycle(initialValue = BookLookup.Loading)
    when (val current = lookup) {
        BookLookup.Loading -> Box(modifier = Modifier.fillMaxSize())
        BookLookup.NotFound -> LaunchedEffect(Unit) { goBack() }
        is BookLookup.Found -> EditBookScreen(
            heading = "Edit book",
            initial = current.book.toFormInput(),
            pagesAlreadyRead = current.book.pagesRead,
            onSave = { input ->
                viewModel.saveBook(key.bookId, input)
                goBack()
            },
            onBack = goBack,
        )
    }
}
