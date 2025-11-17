package ca.tetervak.notes.ui.screens.note

import androidx.lifecycle.SavedStateHandle
import ca.tetervak.notes.model.Note
import ca.tetervak.notes.model.service.AccountService
import ca.tetervak.notes.model.service.StorageService
import ca.tetervak.notes.ui.screens.NOTE_DEFAULT_ID
import ca.tetervak.notes.ui.screens.NotesAppViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject


sealed class NoteNavEvent {
    object RestartApp : NoteNavEvent()
    object PopUpScreen : NoteNavEvent()
}

@HiltViewModel
class NoteViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val accountService: AccountService,
    private val storageService: StorageService
) : NotesAppViewModel() {
    private val _note = MutableStateFlow(DEFAULT_NOTE)
    val note: StateFlow<Note> = _note.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<NoteNavEvent>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    init {
        val noteId = savedStateHandle.get<String>("noteId") ?: NOTE_DEFAULT_ID
        launchCatching {
            _note.value = storageService.readNote(noteId) ?: DEFAULT_NOTE
        }

        observeAuthenticationState()
    }

    private fun observeAuthenticationState() {
        launchCatching {
            accountService.currentUser.collect { user ->
                if (user == null) {
                    _navigationEvent.emit(NoteNavEvent.RestartApp)
                }
            }
        }
    }

    fun updateNote(newText: String) {
        _note.value = _note.value.copy(text = newText)
    }

    fun saveNote() {
        launchCatching {
            if (_note.value.id == NOTE_DEFAULT_ID) {
                storageService.createNote(_note.value)
            } else {
                storageService.updateNote(_note.value)
            }
            _navigationEvent.emit(NoteNavEvent.PopUpScreen)
        }
    }

    fun deleteNote() {
        launchCatching {
            storageService.deleteNote(_note.value.id)
            _navigationEvent.emit(NoteNavEvent.PopUpScreen)
        }
    }

    companion object {
        private val DEFAULT_NOTE = Note(NOTE_DEFAULT_ID, "My Note")
    }
}


