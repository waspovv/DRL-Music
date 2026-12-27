package com.drl.music.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.random.Random

@Composable
fun AnimatedSpaceBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "space")
    val twinkle by infiniteTransition.animateFloat(
        initialValue = 0.2f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "twinkle"
    )
    val planetFloat by infiniteTransition.animateFloat(
        initialValue = -18f, targetValue = 18f,
        animationSpec = infiniteRepeatable(tween(4500, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "float"
    )
    val cometProgress by infiniteTransition.animateFloat(
        initialValue = -0.2f, targetValue = 1.4f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Restart),
        label = "comet"
    )
    val stars = remember {
        List(75) { Triple(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 3.5f + 1.5f) }
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF05050A), Color(0xFF0E0B1E), Color(0xFF07070C))
            )
        )
        stars.forEachIndexed { idx, (rx, ry, radius) ->
            val alpha = if (idx % 2 == 0) twinkle else (1.2f - twinkle).coerceIn(0.2f, 1f)
            drawCircle(
                color = if (idx % 5 == 0) Color(0xFFF3E5AB) else Color.White,
                radius = radius,
                center = Offset(rx * size.width, ry * size.height),
                alpha = alpha
            )
        }
        val cx = cometProgress * size.width
        val cy = cometProgress * size.height * 0.45f
        drawLine(
            brush = Brush.linearGradient(listOf(Color.Transparent, Color(0xFFD4AF37)), Offset(cx - 140f, cy - 60f), Offset(cx, cy)),
            start = Offset(cx - 140f, cy - 60f),
            end = Offset(cx, cy),
            strokeWidth = 3f
        )
        val saturnCenter = Offset(size.width * 0.78f, size.height * 0.22f + planetFloat)
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFFD56B), Color(0xFFB87333), Color(0xFF3A1F04)), center = saturnCenter, radius = 115f),
            radius = 115f,
            center = saturnCenter
        )
        rotate(degrees = -24f, pivot = saturnCenter) {
            drawOval(
                color = Color(0x99F3E5AB),
                topLeft = Offset(saturnCenter.x - 210f, saturnCenter.y - 38f),
                size = Size(420f, 76f),
                style = Stroke(width = 16f)
            )
        }
    }
}
