package ca.tetervak.notes.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ca.tetervak.notes.ui.screens.account_center.AccountCenterScreen
import ca.tetervak.notes.ui.screens.note.NoteScreen
import ca.tetervak.notes.ui.screens.note_list.NotesListScreen
import ca.tetervak.notes.ui.screens.sign_in.SignInScreen
import ca.tetervak.notes.ui.screens.sign_up.SignUpScreen
import ca.tetervak.notes.ui.screens.splash.SplashScreen

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun NotesApp() {

    val appState = rememberAppState()

    Scaffold { innerPaddingModifier ->
        NavHost(
            navController = appState.navController,
            startDestination = Splash,
            modifier = Modifier.padding(innerPaddingModifier)
        ) {
            composable<NotesList> {
                NotesListScreen(
                    toSplash = { appState.clearAndNavigate(route = Splash) },
                    toAccountCenter = { appState.navigate(route = AccountCenter) },
                    toNoteDetails = { noteId ->
                        appState.navigate(route = NoteDetails(noteId = noteId))
                    },
                    toAddNote = { appState.navigate(route = NoteDetails(noteId = NOTE_DEFAULT_ID)) }
                )
            }

            composable<NoteDetails> {
                NoteScreen(
                    popUp = { appState.popUp() },
                    toSplash = { appState.clearAndNavigate(route = Splash) }
                )
            }

            composable<SignIn> {
                SignInScreen(
                    toNotesList = {
                        appState.navigateAndPopUp(
                            route = NotesList,
                            popUp = SignIn
                        )
                    },
                    toSignUp = { appState.navigateAndPopUp(route = SignUp, popUp = SignIn) }
                )
            }

            composable<SignUp> {
                SignUpScreen(toNotesList = {
                    appState.navigateAndPopUp(
                        route = NotesList,
                        popUp = SignIn
                    )
                })
            }

            composable<Splash> {
                SplashScreen(
                    toNotesList = {
                        appState.navigateAndPopUp(
                            route = NotesList,
                            popUp = Splash
                        )
                    },
                )
            }

            composable<AccountCenter> {
                AccountCenterScreen(
                    toSplash = { appState.clearAndNavigate(route = Splash) },
                    toSignIn = { appState.navigate(route = SignIn) },
                    toSignUp = { appState.navigate(route = SignUp) }
                )
            }
        }
    }
}

@Composable
fun rememberAppState(navController: NavHostController = rememberNavController()) =
    remember(navController) {
        NotesAppState(navController)
    }


