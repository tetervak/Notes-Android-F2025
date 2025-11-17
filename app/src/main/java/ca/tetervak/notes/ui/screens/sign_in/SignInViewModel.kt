package ca.tetervak.notes.ui.screens.sign_in


import ca.tetervak.notes.model.service.AccountService
import ca.tetervak.notes.ui.screens.NotesAppViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

sealed class SignInNavEvent {
    object NavigateToNotesList : SignInNavEvent()
}

@HiltViewModel
class SignInViewModel @Inject constructor(
    private val accountService: AccountService
) : NotesAppViewModel() {
    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<SignInNavEvent>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    fun updateEmail(newEmail: String) {
        _email.value = newEmail
    }

    fun updatePassword(newPassword: String) {
        _password.value = newPassword
    }

    fun onSignInClick() {
        launchCatching {
            accountService.signIn(_email.value, _password.value)
            _navigationEvent.emit(SignInNavEvent.NavigateToNotesList)
        }
    }
}
