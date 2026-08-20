package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.ui.components.PaywallDialog
import com.example.ui.components.PunsuBottomNavBar
import com.example.ui.screens.AgentsScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.CodeAIScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ImageAIScreen
import com.example.ui.screens.PdfAIScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.VoiceScreen
import com.example.ui.theme.AIvantaBackground
import com.example.ui.theme.AIvantaTheme
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AIvantaTheme {
                AIvantaApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun AIvantaApp(viewModel: MainViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val showPaywallDialog by viewModel.showPaywallDialog.collectAsState()

    // Handle Android system back press
    BackHandler(enabled = currentScreen != AppScreen.HOME) {
        viewModel.navigateTo(AppScreen.HOME)
    }

    if (showPaywallDialog) {
        PaywallDialog(
            viewModel = viewModel,
            onDismiss = { viewModel.dismissPaywall() },
            onConfigureCustomKey = {
                viewModel.navigateTo(AppScreen.PROFILE)
            }
        )
    }

    Scaffold(
        containerColor = AIvantaBackground,
        bottomBar = {
            // Show bottom bar on primary tab screens
            if (currentScreen in listOf(
                    AppScreen.HOME,
                    AppScreen.AGENTS,
                    AppScreen.CHAT,
                    AppScreen.HISTORY,
                    AppScreen.PROFILE
                )
            ) {
                PunsuBottomNavBar(
                    currentScreen = currentScreen,
                    onScreenSelected = { screen ->
                        viewModel.navigateTo(screen)
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (currentScreen in listOf(
                        AppScreen.HOME,
                        AppScreen.AGENTS,
                        AppScreen.CHAT,
                        AppScreen.HISTORY,
                        AppScreen.PROFILE
                    )) innerPadding.calculateBottomPadding() else androidx.compose.ui.unit.Dp(0f))
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "screen_transition"
            ) { screen ->
                when (screen) {
                    AppScreen.HOME -> HomeScreen(viewModel = viewModel)
                    AppScreen.AGENTS -> AgentsScreen(viewModel = viewModel)
                    AppScreen.CHAT -> ChatScreen(viewModel = viewModel)
                    AppScreen.VOICE -> VoiceScreen(viewModel = viewModel)
                    AppScreen.IMAGE_AI -> ImageAIScreen(viewModel = viewModel)
                    AppScreen.PDF_AI -> PdfAIScreen(viewModel = viewModel)
                    AppScreen.CODE_AI -> CodeAIScreen(viewModel = viewModel)
                    AppScreen.HISTORY -> HistoryScreen(viewModel = viewModel)
                    AppScreen.PROFILE -> ProfileScreen(viewModel = viewModel)
                }
            }
        }
    }
}
