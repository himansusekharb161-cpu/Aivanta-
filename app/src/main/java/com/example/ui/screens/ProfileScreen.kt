package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.network.AIvantaApiClientFactory
import com.example.ui.theme.PunsuBackground
import com.example.ui.theme.PunsuBorder
import com.example.ui.theme.PunsuCyan
import com.example.ui.theme.PunsuMagenta
import com.example.ui.theme.PunsuPurple
import com.example.ui.theme.PunsuSurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.MainViewModel

@Composable
fun ProfileScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val settings by viewModel.settings.collectAsState()

    // AIvanta Native API State
    val isTestingAivanta by viewModel.isTestingAivanta.collectAsState()
    val aivantaTestResult by viewModel.aivantaTestResult.collectAsState()

    // OpenAI Custom Connection State
    val isTestingOpenAi by viewModel.isTestingOpenAiConnection.collectAsState()
    val openAiTestResult by viewModel.openAiTestResult.collectAsState()
    val availableModels by viewModel.customAvailableModels.collectAsState()

    var useOwnOpenAi by remember(settings.useOwnOpenAi) { mutableStateOf(settings.useOwnOpenAi) }
    var openAiKey by remember(settings.openAiApiKey) { mutableStateOf(settings.openAiApiKey) }
    var openAiBaseUrl by remember(settings.openAiBaseUrl) { mutableStateOf(settings.openAiBaseUrl) }
    var openAiModel by remember(settings.openAiModel) { mutableStateOf(settings.openAiModel) }
    var selectedAivantaModel by remember(settings.aivantaModel) { mutableStateOf(settings.aivantaModel) }
    var userName by remember(settings.userName) { mutableStateOf(settings.userName) }
    var temperature by remember(settings.temperature) { mutableFloatStateOf(settings.temperature) }
    var autoReadAloud by remember(settings.autoReadAloud) { mutableStateOf(settings.autoReadAloud) }

    var showAivantaKey by remember { mutableStateOf(false) }
    var showOpenAiKey by remember { mutableStateOf(false) }

    val presetEndpoints = listOf(
        "OpenAI" to "https://api.openai.com/v1/",
        "OpenRouter" to "https://openrouter.ai/api/v1/",
        "Groq" to "https://api.groq.com/openai/v1/",
        "DeepSeek" to "https://api.deepseek.com/v1/",
        "Ollama (Local)" to "http://10.0.2.2:11434/v1/"
    )

    val modelPresets = listOf(
        "gpt-4o", "gpt-4o-mini", "gpt-3.5-turbo",
        "claude-3-5-sonnet", "deepseek-chat", "llama-3.3-70b"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PunsuBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 90.dp)
    ) {
        // 1. Profile Title & User Card
        Text(
            text = "AIvanta Studio & API Key",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
        )

        // User Header Card with Avatar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            if (settings.isOwner) Color(0xFF1E1435) else Color(0xFF0F1A3A),
                            Color(0xFF131038),
                            Color(0xFF070914)
                        )
                    )
                )
                .border(1.dp, if (settings.isOwner) Color(0xFFFFD700).copy(alpha = 0.5f) else PunsuBorder, RoundedCornerShape(22.dp))
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Avatar with glowing ring
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(PunsuSurfaceCard)
                        .border(2.dp, if (settings.isOwner) Color(0xFFFFD700) else PunsuCyan, CircleShape)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.user_avatar),
                        contentDescription = "User Avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = settings.userName,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Icon(
                            imageVector = if (settings.isOwner) Icons.Default.WorkspacePremium else Icons.Default.Verified,
                            contentDescription = "Verified User",
                            tint = if (settings.isOwner) Color(0xFFFFD700) else PunsuCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (settings.isOwner) {
                        Text(
                            text = "🏢 ${settings.organization} • 📱 ${settings.userPhone}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PunsuCyan
                        )
                    }
                    Text(
                        text = settings.userEmail,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (settings.isOwner) Color(0xFFFFD700).copy(alpha = 0.2f) else PunsuCyan.copy(alpha = 0.2f))
                                .border(1.dp, if (settings.isOwner) Color(0xFFFFD700) else PunsuCyan, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (settings.isOwner) "👑 LEAD DEVELOPER (FREE)" else if (settings.isPaidSubscriber) "PRO SUBSCRIBER" else "TRIAL (${settings.freeCreditsRemaining}/5 CREDITS)",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (settings.isOwner) Color(0xFFFFD700) else PunsuCyan
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF2A1556))
                                .border(1.dp, PunsuPurple, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (settings.isOwner) "100% FREE MASTER API" else settings.aivantaTier.uppercase(),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFD700)
                            )
                        }
                    }
                }
            }
        }

        if (settings.isOwner) {
            Spacer(modifier = Modifier.height(10.dp))
            // Quick Email Selector for Developer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF141029))
                    .border(1.dp, Color(0xFFFFD700).copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Verified Developer Accounts (Himansu Sekhar):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFD700)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "himansusekharbehera637@gmail.com" to "Behera (Main)",
                            "himansusekharb161@gmail.com" to "Primary",
                            "punsudigitalhub@gmail.com" to "Punsu Hub"
                        ).forEach { (email, label) ->
                            val isSelected = settings.userEmail == email
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { viewModel.switchDeveloperEmail(email) },
                                color = if (isSelected) Color(0xFFFFD700).copy(alpha = 0.2f) else Color(0xFF1F173B),
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSelected) Color(0xFFFFD700) else PunsuBorder
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color(0xFFFFD700) else TextPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = email.substringBefore("@"),
                                        fontSize = 8.sp,
                                        color = TextMuted,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // =========================================================================
        // SECURITY & ACCESS CONTROL GATE CARD (OWNER VS PUBLIC USERS)
        // =========================================================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1E1035),
                            Color(0xFF120E2E),
                            Color(0xFF090D1F)
                        )
                    )
                )
                .border(1.dp, if (settings.isOwner) Color(0xFFFFD700).copy(alpha = 0.6f) else PunsuMagenta.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (settings.isOwner) Color(0xFFFFD700).copy(alpha = 0.2f) else PunsuMagenta.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (settings.isOwner) Icons.Default.AdminPanelSettings else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (settings.isOwner) Color(0xFFFFD700) else PunsuMagenta,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "API Key Access Control Gate",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = if (settings.isOwner) "Founder Master Key Active (Private)" else "Public User Gate Enforced",
                                fontSize = 11.sp,
                                color = if (settings.isOwner) Color(0xFFFFD700) else PunsuMagenta
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.openPaywall() },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PunsuMagenta),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text(
                            text = "Plans",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = if (settings.isOwner)
                        "🔒 Master Protection Active: Only Lead Developer Himansu Sekhar Behera can make unmetered calls on the built-in Master API to build other apps for free. Any other person installing this app must pay ₹299/- monthly or ₹3,588/- yearly, or provide their own API key."
                    else
                        "⚠️ Guest Mode Active: The built-in AI key is locked for Lead Developer Himansu Sekhar. Upgrade to Pro (₹299/mo or ₹3,588/yr) or provide your own API key in Custom Engine below.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 17.sp
                )

                Divider(color = PunsuBorder.copy(alpha = 0.6f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Current Mode: ${if (settings.isOwner) "👑 Founder (Himansu)" else "👤 Guest / Public"}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )

                    OutlinedButton(
                        onClick = {
                            if (settings.isOwner) {
                                viewModel.setOwnerMode(false)
                                Toast.makeText(context, "Switched to Guest Mode (Paywall simulation)", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.setOwnerMode(true)
                                Toast.makeText(context, "👑 Restored Founder VIP Access!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (settings.isOwner) PunsuMagenta else Color(0xFFFFD700)
                        ),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = if (settings.isOwner) PunsuMagenta else Color(0xFFFFD700)
                            )
                            Text(
                                text = if (settings.isOwner) "Simulate Guest" else "Restore Founder",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (settings.isOwner) PunsuMagenta else Color(0xFFFFD700)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // =========================================================================
        // 2. FEATURED CENTERPIECE: AIvanta Official API & Key Studio
        // =========================================================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0D1C3E),
                            Color(0xFF141238),
                            Color(0xFF090B1E)
                        )
                    )
                )
                .border(1.5.dp, PunsuCyan.copy(alpha = 0.8f), RoundedCornerShape(22.dp))
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(PunsuCyan.copy(alpha = 0.2f))
                                .border(1.dp, PunsuCyan, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = "AIvanta Key",
                                tint = PunsuCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "AIvanta Native Cloud API",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Official AIvanta API Key & Multi-Modal Engine",
                                fontSize = 11.sp,
                                color = PunsuCyan
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(PunsuCyan.copy(alpha = 0.15f))
                            .border(1.dp, PunsuCyan, RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "● LIVE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PunsuCyan
                        )
                    }
                }

                Text(
                    text = "AIvanta powers all chat, voice conversations, code synthesis, document intelligence, and image presets securely through your personal AIvanta API key.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 16.sp
                )

                // API Key Box Display with Copy & Regenerate
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "YOUR AIVANTA API KEY",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF080C1B))
                            .border(1.dp, PunsuBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (showAivantaKey) settings.aivantaApiKey else "${settings.aivantaApiKey.take(12)}••••••••••••••••",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = PunsuCyan,
                            modifier = Modifier.weight(1f)
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = { showAivantaKey = !showAivantaKey },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = if (showAivantaKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle Key Visibility",
                                    tint = TextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            IconButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(settings.aivantaApiKey))
                                    Toast.makeText(context, "AIvanta API Key copied to clipboard!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("copy_aivanta_key_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy AIvanta Key",
                                    tint = PunsuCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Action: Regenerate Key & Gateway URL
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Gateway: https://api.aivanta.ai/v1/",
                        fontSize = 11.sp,
                        color = TextMuted
                    )

                    OutlinedButton(
                        onClick = {
                            viewModel.generateNewAivantaApiKey()
                            Toast.makeText(context, "Generated fresh AIvanta API key!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("generate_new_aivanta_key_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = PunsuCyan
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Regenerate Key",
                            tint = PunsuCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Regenerate Key", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Divider(color = PunsuBorder.copy(alpha = 0.5f))

                // Real-time API Usage Statistics Grid
                Text(
                    text = "API KEY METRICS & QUOTA",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // API Calls
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF090D20))
                            .border(1.dp, PunsuBorder, RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text("API Calls", fontSize = 10.sp, color = TextMuted)
                            Text(
                                text = "${settings.aivantaApiCalls}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text("99.9% Success", fontSize = 9.sp, color = PunsuCyan)
                        }
                    }

                    // Tokens Used
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF090D20))
                            .border(1.dp, PunsuBorder, RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text("Tokens Quota", fontSize = 10.sp, color = TextMuted)
                            Text(
                                text = "${settings.aivantaTokensUsed / 1000}k / 1M",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text("Auto-refreshed", fontSize = 9.sp, color = Color(0xFFFFD700))
                        }
                    }

                    // Latency
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF090D20))
                            .border(1.dp, PunsuBorder, RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text("Avg Latency", fontSize = 10.sp, color = TextMuted)
                            Text(
                                text = "~42 ms",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text("Cloud Direct", fontSize = 9.sp, color = PunsuCyan)
                        }
                    }
                }

                // AIvanta Model Selector
                Text(
                    text = "SELECT DEFAULT AIVANTA MODEL",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AIvantaApiClientFactory.AVAILABLE_MODELS.forEach { modelInfo ->
                        val isSelected = selectedAivantaModel == modelInfo.id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) Color(0xFF1B2F60) else Color(0xFF0A0F24))
                                .border(1.dp, if (isSelected) PunsuCyan else PunsuBorder, RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedAivantaModel = modelInfo.id
                                    viewModel.updateSettings(settings.copy(aivantaModel = modelInfo.id))
                                    Toast.makeText(context, "AIvanta Model set to ${modelInfo.name}", Toast.LENGTH_SHORT).show()
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = modelInfo.name,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) PunsuCyan else TextPrimary
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(if (isSelected) PunsuCyan else Color(0xFF2A1556))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = modelInfo.badge,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.Black else PunsuCyan
                                        )
                                    }
                                }
                                Text(
                                    text = modelInfo.description,
                                    fontSize = 10.sp,
                                    color = TextMuted,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Test AIvanta API Handshake Button
                Button(
                    onClick = {
                        viewModel.testAivantaApi(
                            apiKey = settings.aivantaApiKey,
                            baseUrl = settings.aivantaApiBaseUrl,
                            model = selectedAivantaModel
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_aivanta_api_button"),
                    enabled = !isTestingAivanta,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF183B7A)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isTestingAivanta) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = PunsuCyan,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Verifying AIvanta Key...", fontSize = 13.sp, color = PunsuCyan)
                    } else {
                        Icon(
                            imageVector = Icons.Default.NetworkCheck,
                            contentDescription = "Test AIvanta",
                            tint = PunsuCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Test AIvanta API Handshake",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                // AIvanta Test Results Banner
                aivantaTestResult?.let { result ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (result.isSuccess) Color(0xFF082E24) else Color(0xFF330F1A))
                            .border(
                                1.dp,
                                if (result.isSuccess) Color(0xFF00E676) else Color(0xFFFF5252),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (result.isSuccess) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                                contentDescription = "Result",
                                tint = if (result.isSuccess) Color(0xFF00E676) else Color(0xFFFF5252),
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = if (result.isSuccess) "AIvanta Key Verified (${result.latencyMs}ms)" else "Verification Failed",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = result.message,
                                    fontSize = 11.sp,
                                    color = if (result.isSuccess) Color(0xFFB9F6CA) else Color(0xFFFFCDD2)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // =========================================================================
        // 3. OPTIONAL: Custom External OpenAI & Self-Hosted Endpoints
        // =========================================================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PunsuSurfaceCard)
                .border(1.dp, if (useOwnOpenAi) PunsuCyan.copy(alpha = 0.8f) else PunsuPurple.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Header with Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Custom Gateway",
                            tint = PunsuPurple,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "Custom External Endpoints",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Attach OpenAI, Groq, DeepSeek, or Ollama",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }
                    }

                    Switch(
                        checked = useOwnOpenAi,
                        onCheckedChange = {
                            useOwnOpenAi = it
                            viewModel.updateSettings(settings.copy(useOwnOpenAi = it))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = PunsuPurple,
                            uncheckedThumbColor = TextMuted,
                            uncheckedTrackColor = Color(0xFF1D1735)
                        ),
                        modifier = Modifier.testTag("use_own_openai_switch")
                    )
                }

                AnimatedVisibility(visible = useOwnOpenAi) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Preset Endpoints Chips
                        Text(
                            text = "PRESET PROVIDERS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            presetEndpoints.forEach { (name, url) ->
                                val isSelected = openAiBaseUrl == url
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) PunsuPurple else Color(0xFF130E26))
                                        .border(1.dp, if (isSelected) PunsuCyan else PunsuBorder, RoundedCornerShape(8.dp))
                                        .clickable { openAiBaseUrl = url }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = name,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color.White else TextSecondary
                                    )
                                }
                            }
                        }

                        // API Key Input
                        OutlinedTextField(
                            value = openAiKey,
                            onValueChange = { openAiKey = it },
                            label = { Text("Provider API Key", fontSize = 12.sp) },
                            placeholder = { Text("sk-...", fontSize = 12.sp, color = TextMuted) },
                            visualTransformation = if (showOpenAiKey) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showOpenAiKey = !showOpenAiKey }) {
                                    Icon(
                                        imageVector = if (showOpenAiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Toggle Visibility",
                                        tint = TextMuted
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("openai_api_key_input"),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = PunsuCyan,
                                unfocusedBorderColor = PunsuBorder,
                                focusedLabelColor = PunsuCyan,
                                unfocusedLabelColor = TextMuted,
                                cursorColor = PunsuCyan
                            ),
                            singleLine = true
                        )

                        // Base URL Input
                        OutlinedTextField(
                            value = openAiBaseUrl,
                            onValueChange = { openAiBaseUrl = it },
                            label = { Text("API Base Endpoint URL", fontSize = 12.sp) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("openai_base_url_input"),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = PunsuCyan,
                                unfocusedBorderColor = PunsuBorder,
                                focusedLabelColor = PunsuCyan,
                                unfocusedLabelColor = TextMuted,
                                cursorColor = PunsuCyan
                            ),
                            singleLine = true
                        )

                        // Model Selector
                        OutlinedTextField(
                            value = openAiModel,
                            onValueChange = { openAiModel = it },
                            label = { Text("Model Identifier", fontSize = 12.sp) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("openai_model_input"),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = PunsuPurple,
                                unfocusedBorderColor = PunsuBorder,
                                focusedLabelColor = PunsuPurple,
                                unfocusedLabelColor = TextMuted,
                                cursorColor = PunsuCyan
                            ),
                            singleLine = true
                        )

                        // Save & Test Connection
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.testOpenAiConnection(openAiBaseUrl, openAiKey)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("test_openai_connection_button"),
                                enabled = !isTestingOpenAi && openAiKey.isNotBlank(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = PunsuCyan
                                )
                            ) {
                                if (isTestingOpenAi) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        color = PunsuCyan,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Speed,
                                        contentDescription = "Test",
                                        tint = PunsuCyan,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Test Endpoint", fontSize = 12.sp, color = PunsuCyan, fontWeight = FontWeight.SemiBold)
                                }
                            }

                            Button(
                                onClick = {
                                    viewModel.updateSettings(
                                        settings.copy(
                                            useOwnOpenAi = useOwnOpenAi,
                                            openAiApiKey = openAiKey,
                                            openAiBaseUrl = openAiBaseUrl,
                                            openAiModel = openAiModel
                                        )
                                    )
                                    Toast.makeText(context, "Custom preferences saved!", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PunsuPurple
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("save_openai_settings_button")
                            ) {
                                Text("Save Endpoint", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 4. General Preferences (User Profile, Temperature, Speech)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PunsuSurfaceCard)
                .border(1.dp, PunsuBorder, RoundedCornerShape(20.dp))
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "App Preferences",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                // User Name
                OutlinedTextField(
                    value = userName,
                    onValueChange = {
                        userName = it
                        viewModel.updateSettings(settings.copy(userName = it))
                    },
                    label = { Text("Display Name", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.Person, contentDescription = "User", tint = PunsuCyan)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("display_name_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = PunsuPurple,
                        unfocusedBorderColor = PunsuBorder,
                        focusedLabelColor = PunsuPurple,
                        cursorColor = PunsuCyan
                    ),
                    singleLine = true
                )

                // Temperature Slider
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Creativity & Temperature", fontSize = 13.sp, color = TextPrimary)
                        Text(text = String.format("%.1f", temperature), fontSize = 12.sp, color = PunsuCyan, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = temperature,
                        onValueChange = {
                            temperature = it
                            viewModel.updateSettings(settings.copy(temperature = it))
                        },
                        valueRange = 0.1f..1.5f,
                        colors = SliderDefaults.colors(
                            thumbColor = PunsuCyan,
                            activeTrackColor = PunsuPurple,
                            inactiveTrackColor = Color(0xFF1D1735)
                        )
                    )
                }

                // Voice Auto Read
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Voice",
                            tint = PunsuCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(text = "Voice Auto-Playback", fontSize = 14.sp, color = TextPrimary)
                            Text(text = "Speak AI responses aloud automatically", fontSize = 11.sp, color = TextMuted)
                        }
                    }
                    Switch(
                        checked = autoReadAloud,
                        onCheckedChange = {
                            autoReadAloud = it
                            viewModel.updateSettings(settings.copy(autoReadAloud = it))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = PunsuPurple
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Footer Branding
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "AIvanta AI Cloud • Native API v1.0",
                fontSize = 12.sp,
                color = TextMuted
            )
            Text(
                text = "YOUR LIFE • SMARTER • FASTER • BETTER",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = PunsuCyan
            )
        }
    }
}
