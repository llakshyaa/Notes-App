
package com.example.notesapp.Navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

import com.example.notesapp.Screen.InsertNoteScreen
import com.example.notesapp.Screen.NoteScreen
import com.example.notesapp.Screen.SplashScreen
import com.example.notesapp.Screen.LoginScreen
import com.example.notesapp.Screen.SignupScreen

@Composable
fun NotesNavigation(navHostController: NavHostController) {

    NavHost(
        navController = navHostController,
        startDestination = "splash"
    ) {

        composable("splash") {
            SplashScreen(
                modifier = Modifier,
                navController = navHostController
            )
        }

        composable("login") {
            LoginScreen(
                navController = navHostController
            )
        }

        composable("signup") {
            SignupScreen(
                navController = navHostController
            )
        }

        composable("home_screen") {
            NoteScreen(navHostController)
        }

        composable("insert_notes/{noteId}") { backStackEntry ->

            val noteId =
                backStackEntry.arguments?.getString("noteId") ?: "new"

            InsertNoteScreen(
                navHostController = navHostController,
                noteId = noteId
            )
        }
    }
}
