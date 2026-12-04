package com.example.shelfandroid.ui.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.shelfandroid.model.BookFormInput
import com.example.shelfandroid.model.validateBookForm
import com.example.shelfandroid.ui.theme.ShelfAndroidTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditBookScreen(
    heading: String,
    initial: BookFormInput,
    pagesAlreadyRead: Int,
    onSave: (BookFormInput) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var title by rememberSaveable { mutableStateOf(initial.title) }
    var author by rememberSaveable { mutableStateOf(initial.author) }
    var pages by rememberSaveable { mutableStateOf(initial.totalPages) }
    var showErrors by rememberSaveable { mutableStateOf(false) }

    val input = BookFormInput(title, author, pages)
    val errors = validateBookForm(input, pagesAlreadyRead)

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(heading) },
                navigationIcon = { TextButton(onClick = onBack) { Text("Cancel") } },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                isError = showErrors && errors.title != null,
                supportingText = { if (showErrors) errors.title?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = author,
                onValueChange = { author = it },
                label = { Text("Author") },
                isError = showErrors && errors.author != null,
                supportingText = { if (showErrors) errors.author?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = pages,
                onValueChange = { pages = it },
                label = { Text("Number of pages") },
                isError = showErrors && errors.totalPages != null,
                supportingText = { if (showErrors) errors.totalPages?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = {
                    showErrors = true
                    if (!errors.hasErrors) onSave(input)
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Save")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EditBookPreview() {
    ShelfAndroidTheme {
        EditBookScreen(
            heading = "Add a book",
            initial = BookFormInput(),
            pagesAlreadyRead = 0,
            onSave = {},
            onBack = {},
        )
    }
}
