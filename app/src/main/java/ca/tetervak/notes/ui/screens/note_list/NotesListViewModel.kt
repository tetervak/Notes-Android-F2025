package ca.tetervak.notes.ui.screens.note_list

import ca.tetervak.notes.model.service.AccountService
import ca.tetervak.notes.model.service.StorageService
import ca.tetervak.notes.ui.screens.NotesAppViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject

sealed class NotesListNavEvent {
    object RestartApp : NotesListNavEvent()
}

@HiltViewModel
class NotesListViewModel @Inject constructor(
    private val accountService: AccountService,
    storageService: StorageService
) : NotesAppViewModel() {
    val notes = storageService.notes

    private val _navigationEvent = MutableSharedFlow<NotesListNavEvent>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    fun initialize() {
        launchCatching {
            accountService.currentUser.collect { user ->
                if (user == null) {
                    _navigationEvent.emit(NotesListNavEvent.RestartApp)
                }
            }
        }
    }
}


