
package com.example.notesapp.Screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.notesapp.R
import com.example.notesapp.ui.theme.colorBlack
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController
) {

    Scaffold { innerPadding ->

        Box(
            modifier = modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(color = colorBlack)
        ) {

            Image(
                painter = painterResource(id = R.drawable.flashscreen2),
                contentDescription = null,
                modifier = Modifier
                    .size(150.dp)
                    .align(Alignment.Center)
            )
        }
    }

    LaunchedEffect(Unit) {

        // Preserve your existing splash duration
        delay(2500)

        // Check Firebase authentication
        val currentUser = FirebaseAuth.getInstance().currentUser

        if (currentUser != null) {

            // User already logged in
            navController.navigate("home_screen") {
                popUpTo("splash") {
                    inclusive = true
                }
            }

        } else {

            // User needs to log in
            navController.navigate("login") {
                popUpTo("splash") {
                    inclusive = true
                }
            }
        }
    }
}
