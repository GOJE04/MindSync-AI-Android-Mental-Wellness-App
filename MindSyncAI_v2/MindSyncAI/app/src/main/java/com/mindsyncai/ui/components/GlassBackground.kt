package com.mindsyncai.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.mindsyncai.ui.theme.*
import kotlin.math.sin

@Composable
fun MindSyncBackground(content: @Composable () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "orbs")

    val orb1Offset by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(12_000, easing = LinearEasing), RepeatMode.Restart),
        label = "orb1"
    )
    val orb2Offset by infiniteTransition.animateFloat(
        initialValue = 0.33f, targetValue = 1.33f,
        animationSpec = infiniteRepeatable(tween(15_000, easing = LinearEasing), RepeatMode.Restart),
        label = "orb2"
    )
    val orb3Offset by infiniteTransition.animateFloat(
        initialValue = 0.66f, targetValue = 1.66f,
        animationSpec = infiniteRepeatable(tween(18_000, easing = LinearEasing), RepeatMode.Restart),
        label = "orb3"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DeepSpace, VoidBlack)))
            .drawBehind {
                // Orb 1 — Teal top-left drift
                val x1 = size.width * (0.1f + 0.25f * sin(orb1Offset * 2 * Math.PI.toFloat()))
                val y1 = size.height * (0.1f + 0.20f * sin(orb1Offset * 2 * Math.PI.toFloat() * 0.7f))
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(OrbTeal.copy(alpha = 0.35f), Color.Transparent),
                        center = Offset(x1, y1), radius = size.minDimension * 0.45f
                    ), radius = size.minDimension * 0.45f, center = Offset(x1, y1)
                )
                // Orb 2 — Purple centre-right
                val x2 = size.width * (0.7f + 0.15f * sin(orb2Offset * 2 * Math.PI.toFloat()))
                val y2 = size.height * (0.35f + 0.25f * sin(orb2Offset * 2 * Math.PI.toFloat() * 0.8f))
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(OrbPurple.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(x2, y2), radius = size.minDimension * 0.4f
                    ), radius = size.minDimension * 0.4f, center = Offset(x2, y2)
                )
                // Orb 3 — Pink bottom
                val x3 = size.width * (0.35f + 0.20f * sin(orb3Offset * 2 * Math.PI.toFloat()))
                val y3 = size.height * (0.75f + 0.15f * sin(orb3Offset * 2 * Math.PI.toFloat() * 0.9f))
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(OrbPink.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(x3, y3), radius = size.minDimension * 0.35f
                    ), radius = size.minDimension * 0.35f, center = Offset(x3, y3)
                )
            }
    ) {
        content()
    }
}
