package com.senac.travelapp.ui.Splash

import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay


// Anima um texto no estilo maquina de escrever.
@Composable
fun TypeWriter(
    text: String,
    speed: Long = 90
) {

    var visibleText by remember {

        mutableStateOf("")

    }

    LaunchedEffect(Unit) {

        visibleText = ""

        text.forEach {

            visibleText += it

            delay(speed)

        }

    }

    Text(

        text = visibleText,

        color = Color.White,

        fontSize = 46.sp,

        fontWeight = FontWeight.ExtraBold

    )

}
