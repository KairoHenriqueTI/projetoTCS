package com.senac.travelapp.ui.Splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color


// Desenha o fundo visual da tela de splash.
@Composable
fun SkyBackground() {

    val transition = rememberInfiniteTransition(label = "")

    val alpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                1800,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = ""
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        SplashColors.BlueMiddle,
                        SplashColors.DarkBlue,
                        SplashColors.Bottom
                    )
                )
            )
    ) {

        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {

            val stars = listOf(

                Offset(60f,120f),
                Offset(170f,240f),
                Offset(330f,180f),
                Offset(500f,300f),
                Offset(700f,120f),
                Offset(850f,240f),
                Offset(1000f,170f),
                Offset(1200f,320f),
                Offset(200f,450f),
                Offset(600f,520f),
                Offset(980f,430f),
                Offset(1280f,620f)

            )

            stars.forEach {

                drawCircle(

                    color = SplashColors.Trail.copy(alpha = alpha * 0.65f),

                    radius = 3f,

                    center = it

                )

            }

        }

    }

}
