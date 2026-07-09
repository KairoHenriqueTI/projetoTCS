package com.senac.travelapp.ui.Splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.sin
import androidx.compose.foundation.layout.offset

// Desenha e anima o aviao da tela de splash.
@Composable
fun PlaneAnimation(
    onFinished: () -> Unit
) {

    val planeX = remember { Animatable(-120f) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {

        scope.launch {

            planeX.animateTo(

                targetValue = 1250f,

                animationSpec = tween(

                    durationMillis = 2800,

                    easing = LinearEasing

                )

            )

            onFinished()

        }

    }

    Canvas(
        modifier = Modifier.fillMaxSize()
    ) {

        val y = size.height * 0.35f

        drawLine(

            color = SplashColors.Trail.copy(alpha = 0.62f),

            start = Offset(0f, y),

            end = Offset(planeX.value - 15f, y),

            strokeWidth = 6f,

            pathEffect = PathEffect.dashPathEffect(

                floatArrayOf(22f,14f)

            )

        )

    }

    val yOffset = (sin(planeX.value / 120) * 12).toInt()

    Text(

        text = "✈️",

        fontSize = 40.sp,

        fontWeight = FontWeight.Bold,

        modifier = Modifier.offset {

            IntOffset(

                planeX.value.toInt(),

                220 + yOffset

            )

        }

    )

}
