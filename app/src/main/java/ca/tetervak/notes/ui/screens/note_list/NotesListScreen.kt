package ca.tetervak.notes.ui.screens.note_list

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ca.tetervak.notes.R
import ca.tetervak.notes.model.Note
import ca.tetervak.notes.model.getTitle
import ca.tetervak.notes.ui.theme.NotesTheme
import ca.tetervak.notes.ui.theme.Purple40
import kotlinx.coroutines.flow.collectLatest


@Composable
@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
fun NotesListScreenBody(
    notes: List<Note>,
    toAccountCenter: () -> Unit,
    toNoteDetails: (String) -> Unit,
    toAddNote: () -> Unit,
    modifier: Modifier = Modifier,
){
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = toAddNote,
                modifier = modifier.padding(16.dp),
                containerColor = Purple40,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Filled.Add, "Add", tint = Color.White)
            }
        }
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
        ) {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = toAccountCenter) {
                        Icon(Icons.Filled.Person, "Account center")
                    }
                }
            )

            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
            ) {
                LazyColumn {
                    items(notes, key = { it.id }) { noteItem ->
                        NoteItem(
                            note = noteItem,
                            onActionClick = { toNoteDetails(noteItem.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
fun NotesListScreen(
    toSplash: () -> Unit,
    toAccountCenter: () -> Unit,
    toNoteDetails: (String) -> Unit,
    toAddNote: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NotesListViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) { viewModel.initialize() }

    LaunchedEffect(viewModel.navigationEvent) {
        viewModel.navigationEvent.collectLatest { event ->
            if (event is NotesListNavEvent.RestartApp) {
                toSplash()
            }
        }
    }

    val notes by viewModel.notes.collectAsState(emptyList())

    NotesListScreenBody(
        notes = notes,
        toAccountCenter = toAccountCenter,
        toNoteDetails = toNoteDetails,
        toAddNote = toAddNote,
        modifier = modifier
    )
}

@Composable
fun NoteItem(
    note: Note,
    onActionClick: () -> Unit
) {
    Card(
        modifier = Modifier.padding(8.dp, 0.dp, 8.dp, 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onActionClick() }
        ) {
            Text(
                text = note.getTitle(),
                modifier = Modifier.padding(12.dp, 12.dp, 12.dp, 12.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun NotesListPreview() {
    NotesTheme {
        NotesListScreenBody(
            notes = listOf(
                Note(
                    id = "1",
                    text = "Note 1"),
                Note(
                    id = "2",
                    text = "Note 2"),
                Note(
                    id = "3",
                    text = "Note 3"),
                Note(
                    id = "4",
                    text = "Note 4"),
            ),
            { }, { }, { })
    }
}
