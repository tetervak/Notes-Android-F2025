package ca.tetervak.notes.ui.screens.account_center

import ca.tetervak.notes.model.User
import ca.tetervak.notes.model.service.AccountService
import ca.tetervak.notes.ui.screens.NotesAppViewModel
import ca.tetervak.notes.ui.screens.Routes
import ca.tetervak.notes.ui.screens.Splash
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

sealed class AccountCenterNavEvent {
    object RestartApp: AccountCenterNavEvent()
}

@HiltViewModel
class AccountCenterViewModel @Inject constructor(
    private val accountService: AccountService
) : NotesAppViewModel() {
    private val _user = MutableStateFlow(User())
    val user: StateFlow<User> = _user.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<AccountCenterNavEvent>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    init {
        launchCatching {
            _user.value = accountService.getUserProfile()
        }
    }

    fun onUpdateDisplayNameClick(newDisplayName: String) {
        launchCatching {
            accountService.updateDisplayName(newDisplayName)
            _user.value = accountService.getUserProfile()
        }
    }

    fun onSignOutClick() {
        launchCatching {
            accountService.signOut()
            _navigationEvent.emit(AccountCenterNavEvent.RestartApp)
        }
    }

    fun onDeleteAccountClick() {
        launchCatching {
            accountService.deleteAccount()
            _navigationEvent.emit(AccountCenterNavEvent.RestartApp)
        }
    }
}

