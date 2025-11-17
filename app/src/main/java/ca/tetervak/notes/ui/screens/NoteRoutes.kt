package ca.tetervak.notes.ui.screens

import kotlinx.serialization.Serializable

@Serializable
sealed interface Routes

@Serializable
object Splash : Routes

@Serializable
object NotesList : Routes

@Serializable
object SignIn : Routes

@Serializable
object SignUp : Routes

@Serializable
object AccountCenter : Routes

@Serializable
data class NoteDetails(val noteId: String) : Routes

const val NOTE_DEFAULT_ID = "-1"


