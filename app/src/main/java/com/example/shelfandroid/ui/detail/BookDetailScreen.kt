package com.example.shelfandroid.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.shelfandroid.data.sampleBooks
import com.example.shelfandroid.model.Book
import com.example.shelfandroid.model.label
import com.example.shelfandroid.ui.theme.ShelfAndroidTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(
    book: Book?,
    onPagesReadChange: (Int) -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    /** The Back button is shown only when this is not null. In the two-pane layout there is none. */
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Book details") },
                navigationIcon = {
                    if (onBack != null) TextButton(onClick = onBack) { Text("Back") }
                },
            )
        },
    ) { innerPadding ->
        if (book == null) {
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
            ) {
                Text("This book no longer exists.")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    book.title,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { heading() },
                )
                Text(book.author, style = MaterialTheme.typography.titleMedium)
                Text("Status: ${book.status.label()}")
                Text("Pages: ${book.pagesRead} of ${book.totalPages} (${book.percentRead}%)")
                LinearProgressIndicator(
                    progress = { book.percentRead / 100f },
                    modifier = Modifier.padding(vertical = 4.dp),
                )
                Text("Update your progress", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = book.pagesRead.toFloat(),
                    onValueChange = { onPagesReadChange(it.toInt()) },
                    valueRange = 0f..book.totalPages.toFloat(),
                    modifier = Modifier.semantics {
                        contentDescription = "Pages read"
                        stateDescription = "${book.pagesRead} of ${book.totalPages} pages"
                    },
                )
                book.rating?.let { Text("Rating: $it of 5") }
                book.isbn?.let { Text("ISBN: $it") }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = onEditClick) { Text("Edit") }
                    OutlinedButton(onClick = onDeleteClick) { Text("Delete") }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BookDetailPreview() {
    ShelfAndroidTheme {
        BookDetailScreen(
            book = sampleBooks()[1],
            onPagesReadChange = {}, onEditClick = {}, onDeleteClick = {}, onBack = {},
        )
    }
}
