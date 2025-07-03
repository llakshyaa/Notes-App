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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.notesapp.R
import com.example.notesapp.ui.theme.colorBlack
import kotlinx.coroutines.delay

@Composable
//@Preview(showBackground = true)
fun SplashScreen(modifier: Modifier = Modifier,navController: NavHostController) {
    Scaffold { innerPadding ->
        Box(
            modifier = modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(color = colorBlack)
        ) {
            Image(
                painter = painterResource(id = R.drawable.flashscreen2),
                contentDescription = null ,
                modifier = Modifier.size(150.dp)
                    .align(Alignment.Center)
            )
        }
    }
    LaunchedEffect(Unit) {
        delay(2500)
        navController.navigate("home_screen"){
            popUpTo("splash"){
                inclusive=true
            }
        }
    }
}
