package ca.tetervak.notes.ui.screens.splash

import androidx.lifecycle.viewModelScope
import ca.tetervak.notes.model.service.AccountService
import ca.tetervak.notes.ui.screens.NotesAppViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


sealed class SplashNavEvent {
    object NavigateToNotesList : SplashNavEvent()
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val accountService: AccountService
) : NotesAppViewModel() {

    private val _navigationEvent = MutableSharedFlow<SplashNavEvent>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    fun onAppStart() {
        if (accountService.hasUser()) {
            viewModelScope.launch { _navigationEvent.emit(SplashNavEvent.NavigateToNotesList) }
        } else {
            createAnonymousAccount()
        }
    }

    private fun createAnonymousAccount() {
        launchCatching {
            accountService.createAnonymousAccount()
            _navigationEvent.emit(SplashNavEvent.NavigateToNotesList)
        }
    }
}

