package ca.tetervak.notes.ui.screens.account_center

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.*
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ca.tetervak.notes.model.User
import ca.tetervak.notes.R
import ca.tetervak.notes.ui.theme.NotesTheme
import kotlinx.coroutines.flow.collectLatest
import java.util.Locale
import kotlin.text.format
import kotlin.text.replaceFirstChar
import kotlin.text.titlecase

@Composable
@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
fun AccountCenterScreenBody(
    user: User,
    provider: String,
    onUpdateDisplayNameClick: (String) -> Unit,
    onSignOutClick: () -> Unit,
    onDeleteAccountClick: () -> Unit,
    toSignIn: () -> Unit,
    toSignUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopAppBar(title = { Text(stringResource(R.string.account_center)) })

            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            )

            DisplayNameCard(
                displayName = user.displayName,
                onUpdateDisplayNameClick = onUpdateDisplayNameClick,
            )

            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            )

            Card(modifier = Modifier.card()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, start = 16.dp, end = 16.dp)
                ) {
                    if (!user.isAnonymous) {
                        Text(
                            text = String.format(
                                stringResource(R.string.profile_email),
                                user.email
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                        )
                    }

                    // ⚠️This is for demonstration purposes only, it's not a common
                    // practice to show the unique ID or account provider of an account⚠️
                    Text(
                        text = String.format(stringResource(R.string.profile_uid), user.id),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    )

                    Text(
                        text = String.format(stringResource(R.string.profile_provider), provider),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    )
                }
            }

            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            )

            if (user.isAnonymous) {
                AccountCenterCard(
                    stringResource(R.string.sign_in),
                    Icons.Filled.Face,
                    Modifier.card(),
                    onCardClick = toSignIn
                )

                AccountCenterCard(
                    stringResource(R.string.sign_up),
                    Icons.Filled.AccountCircle,
                    Modifier.card(),
                    onCardClick = toSignUp
                )
            } else {
                ExitAppCard(onSignOutClick = onSignOutClick)
                RemoveAccountCard(onRemoveAccountClick = onDeleteAccountClick)
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
fun AccountCenterScreen(
    toSplash: () -> Unit,
    toSignIn: () -> Unit,
    toSignUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AccountCenterViewModel = hiltViewModel()
) {
    val user by viewModel.user.collectAsState(initial = User())
    val provider = user.provider.replaceFirstChar { it.titlecase(Locale.getDefault()) }

    LaunchedEffect(viewModel.navigationEvent) {
        viewModel.navigationEvent.collectLatest { event ->
            if (event is AccountCenterNavEvent.RestartApp) {
                toSplash()
            }
        }
    }

    AccountCenterScreenBody(
        user = user,
        provider = provider,
        onUpdateDisplayNameClick = viewModel::onUpdateDisplayNameClick,
        onSignOutClick = viewModel::onSignOutClick,
        onDeleteAccountClick = viewModel::onDeleteAccountClick,
        toSignIn = toSignIn,
        toSignUp = toSignUp,
        modifier = modifier,
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AccountCenterScreenBodyPreview() {
    NotesTheme {
        AccountCenterScreenBody(
            user = User(
                id = "123456789",
                email = "sample@example.com",
                displayName = "Sample User",
                provider = "whatever some provider",
            ),
            provider = "some provider",
            onUpdateDisplayNameClick = { },
            onSignOutClick = { },
            onDeleteAccountClick = { },
            toSignIn = { },
            toSignUp = { },
        )
    }
}
