package ca.tetervak.notes.ui.screens.note

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ca.tetervak.notes.model.Note
import ca.tetervak.notes.model.getTitle
import ca.tetervak.notes.ui.theme.NotesTheme
import kotlinx.coroutines.flow.collectLatest


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteScreenBody(
    note: Note,
    onUpdateNote: (String) -> Unit,
    onSaveNote: () -> Unit,
    onDeleteNote: () -> Unit,
    modifier: Modifier = Modifier
){

    Column(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight()
    ) {
        TopAppBar(
            title = {
                Text(
                    text = note.getTitle(),
                    overflow = TextOverflow.Ellipsis,
                    softWrap = false,
                    maxLines = 1
                )
            },
            actions = {
                IconButton(onClick = onSaveNote) {
                    Icon(Icons.Filled.Done, "Save note")
                }
                IconButton(onClick = onDeleteNote) {
                    Icon(Icons.Filled.Delete, "Delete note")
                }
            }
        )

        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        )

        Column(
            modifier = modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TextField(
                value = note.text,
                onValueChange = onUpdateNote,
                modifier = modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
        }
    }

}


@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun NoteScreen(
    popUp: () -> Unit,
    toSplash: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NoteViewModel = hiltViewModel()
) {
    val note = viewModel.note.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel.navigationEvent) {
        viewModel.navigationEvent.collectLatest { event ->
            when (event) {
                is NoteNavEvent.PopUpScreen -> popUp()
                is NoteNavEvent.RestartApp -> toSplash()
            }
        }
    }

    NoteScreenBody(
        note = note.value,
        onUpdateNote = viewModel::updateNote,
        onSaveNote = viewModel::saveNote,
        onDeleteNote = viewModel::deleteNote,
        modifier = modifier
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun NotePreview() {
    NotesTheme {
        NoteScreenBody(
            Note("", "Whatever"),
            onUpdateNote = { },
            onSaveNote = { },
            onDeleteNote = { }
        )
    }
}
