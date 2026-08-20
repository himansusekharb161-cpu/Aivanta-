package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.example.ui.theme.PunsuCyan
import com.example.ui.theme.PunsuMagenta
import com.example.ui.theme.PunsuPurple
import kotlin.math.sin

@Composable
fun VoiceVisualizer(
    isListening: Boolean,
    isSpeaking: Boolean,
    amplitude: Float,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale1 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse1"
    )
    val pulseScale2 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse2"
    )
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(280.dp)
    ) {
        // Outer pulsing ring 2
        if (isListening || isSpeaking) {
            Box(
                modifier = Modifier
                    .size((180 * pulseScale2).dp)
                    .clip(CircleShape)
                    .border(
                        1.5.dp,
                        Brush.radialGradient(
                            listOf(PunsuMagenta.copy(alpha = 0.4f), Color.Transparent)
                        ),
                        CircleShape
                    )
            )

            // Outer pulsing ring 1
            Box(
                modifier = Modifier
                    .size((150 * pulseScale1).dp)
                    .clip(CircleShape)
                    .border(
                        2.dp,
                        Brush.radialGradient(
                            listOf(PunsuPurple.copy(alpha = 0.6f), Color.Transparent)
                        ),
                        CircleShape
                    )
            )
        }

        // Horizontal audio waveform Canvas
        Canvas(
            modifier = Modifier.size(width = 260.dp, height = 90.dp)
        ) {
            val barCount = 36
            val barWidth = size.width / (barCount * 1.8f)
            val centerY = size.height / 2f
            val baseAmp = if (isListening || isSpeaking) (amplitude.coerceIn(0.2f, 1f)) else 0.1f

            for (i in 0 until barCount) {
                val x = i * (size.width / barCount) + barWidth
                val distFromCenter = kotlin.math.abs(i - barCount / 2f) / (barCount / 2f)
                val curveWeight = (1f - distFromCenter * 0.7f).coerceIn(0.2f, 1f)
                val waveFactor = sin(i * 0.4f + waveOffset) * 0.35f + 0.65f
                val barHeight = (size.height * 0.7f * baseAmp * curveWeight * waveFactor).coerceIn(4f, size.height * 0.85f)

                val barColor = if (i % 2 == 0) {
                    PunsuPurple
                } else {
                    PunsuCyan
                }

                drawLine(
                    color = barColor.copy(alpha = 0.85f),
                    start = Offset(x, centerY - barHeight / 2f),
                    end = Offset(x, centerY + barHeight / 2f),
                    strokeWidth = barWidth,
                    cap = StrokeCap.Round
                )
            }
        }

        // Center Glowing Orb
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            PunsuPurple,
                            PunsuMagenta.copy(alpha = 0.8f),
                            Color(0xFF2A1556)
                        )
                    )
                )
                .border(2.dp, PunsuCyan.copy(alpha = 0.8f), CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "Voice Indicator",
                tint = Color.White,
                modifier = Modifier.size(44.dp)
            )
        }
    }
}
