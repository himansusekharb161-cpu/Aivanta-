package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.VoiceVisualizer
import com.example.ui.theme.PunsuBackground
import com.example.ui.theme.PunsuBorder
import com.example.ui.theme.PunsuCyan
import com.example.ui.theme.PunsuMagenta
import com.example.ui.theme.PunsuPurple
import com.example.ui.theme.PunsuSurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.MainViewModel

@Composable
fun VoiceScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val isListening by viewModel.isVoiceListening.collectAsState()
    val isSpeaking by viewModel.isVoiceSpeaking.collectAsState()
    val statusText by viewModel.voiceStatusText.collectAsState()
    val transcript by viewModel.voiceTranscript.collectAsState()
    val responseText by viewModel.voiceResponseText.collectAsState()
    val amplitude by viewModel.voiceRmsAmplitude.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PunsuBackground)
            .statusBarsPadding()
            .padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                viewModel.stopVoiceListening()
                viewModel.stopSpeaking()
                viewModel.navigateTo(AppScreen.HOME)
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }

            Text(
                text = "Voice AI",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        Spacer(modifier = Modifier.weight(0.4f))

        // Large Pulsing Voice Visualizer Canvas
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clickable {
                    viewModel.toggleVoiceListening()
                }
        ) {
            VoiceVisualizer(
                isListening = isListening,
                isSpeaking = isSpeaking,
                amplitude = amplitude
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Status Label & Subtitle
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = statusText,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = if (isListening) "Listening to your voice..." else if (isSpeaking) "AIvanta is answering..." else "Speak anything...",
                fontSize = 14.sp,
                color = TextSecondary
            )
        }

        // Live Voice Transcript & AI Response Card
        if (transcript.isNotBlank() || responseText.isNotBlank()) {
            Spacer(modifier = Modifier.height(20.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PunsuSurfaceCard)
                    .border(1.dp, PunsuBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (transcript.isNotBlank()) {
                    Text(
                        text = "“$transcript”",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = PunsuCyan
                    )
                }
                if (responseText.isNotBlank()) {
                    Text(
                        text = responseText,
                        fontSize = 13.sp,
                        color = TextPrimary,
                        lineHeight = 18.sp,
                        maxLines = 4
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Action Controls (Stop / Mic Start Button)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isListening || isSpeaking) {
                Button(
                    onClick = {
                        viewModel.stopVoiceListening()
                        viewModel.stopSpeaking()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE11D48)
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .padding(horizontal = 16.dp)
                        .testTag("voice_stop_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Stop",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp).padding(end = 6.dp)
                    )
                    Text(
                        text = "Stop",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            } else {
                Button(
                    onClick = { viewModel.startVoiceListening() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PunsuPurple
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .padding(horizontal = 16.dp)
                        .testTag("voice_start_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Start Listening",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp).padding(end = 6.dp)
                    )
                    Text(
                        text = "Start Listening",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
