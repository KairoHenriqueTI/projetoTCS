package com.senac.travelapp.ui.Splash

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.delay

// Exibe a tela de abertura antes da navegacao principal.
@Composable
fun SplashScreen(
    navController: NavController
) {

    var planeFinished by remember {
        mutableStateOf(false)
    }

    var showSubtitle by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(planeFinished) {

        if (planeFinished) {

            delay(600)

            showSubtitle = true

            delay(1800)

            navController.navigate("login") {

                popUpTo("splash") {
                    inclusive = true
                }

            }

        }

    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        SkyBackground()

        PlaneAnimation {

            planeFinished = true

        }

        Column(

            modifier = Modifier.fillMaxSize(),

            horizontalAlignment = Alignment.CenterHorizontally,

            verticalArrangement = Arrangement.Center

        ) {

            Spacer(
                modifier = Modifier.height(80.dp)
            )

            TypeWriter(

                text = "vounarea"

            )

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            AnimatedVisibility(

                visible = showSubtitle,

                enter = fadeIn() + scaleIn()

            ) {

                Text(

                    text = "viajando junto com você",

                    color = Color.White.copy(.85f),

                    fontSize = 20.sp,

                    fontStyle = FontStyle.Italic,

                    fontWeight = FontWeight.Medium

                )

            }

        }

        Text(

            text = "Versão 1.0",

            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp),

            color = Color.White.copy(.45f),

            fontSize = 13.sp

        )

    }

}
