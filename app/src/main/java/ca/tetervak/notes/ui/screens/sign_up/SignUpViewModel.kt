package ca.tetervak.notes.ui.screens.sign_up

import ca.tetervak.notes.model.service.AccountService
import ca.tetervak.notes.ui.screens.NotesAppViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

sealed class SignUpNavEvent {
    object NavigateToNotesList : SignUpNavEvent()
}

@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val accountService: AccountService
) : NotesAppViewModel() {
    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _confirmPassword = MutableStateFlow("")
    val confirmPassword: StateFlow<String> = _confirmPassword.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<SignUpNavEvent>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    fun updateEmail(newEmail: String) {
        _email.value = newEmail
    }

    fun updatePassword(newPassword: String) {
        _password.value = newPassword
    }

    fun updateConfirmPassword(newConfirmPassword: String) {
        _confirmPassword.value = newConfirmPassword
    }

    fun onSignUpClick() {
        launchCatching {
            if (!_email.value.isValidEmail()) {
                throw kotlin.IllegalArgumentException("Invalid email format")
            }

            if (!_password.value.isValidPassword()) {
                throw kotlin.IllegalArgumentException("Invalid password format")
            }

            if (_password.value != _confirmPassword.value) {
                throw kotlin.IllegalArgumentException("Passwords do not match")
            }

            accountService.linkAccount(_email.value, _password.value)
            _navigationEvent.emit(SignUpNavEvent.NavigateToNotesList)
        }
    }
}
