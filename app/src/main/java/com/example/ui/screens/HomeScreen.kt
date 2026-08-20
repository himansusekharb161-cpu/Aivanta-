package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AIAgent
import com.example.data.model.ChatSession
import com.example.ui.theme.CardGlowGradient
import com.example.ui.theme.PunsuBackground
import com.example.ui.theme.PunsuBorder
import com.example.ui.theme.PunsuCyan
import com.example.ui.theme.PunsuMagenta
import com.example.ui.theme.PunsuPurple
import com.example.ui.theme.PunsuSky
import com.example.ui.theme.PunsuSurface
import com.example.ui.theme.PunsuSurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.MainViewModel

data class QuickTool(
    val title: String,
    val icon: ImageVector,
    val screen: AppScreen,
    val color: Color
)

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    var searchInput by remember { mutableStateOf("") }

    val quickTools = listOf(
        QuickTool("AI Chat", Icons.Default.ChatBubble, AppScreen.CHAT, Color(0xFF8B5CF6)),
        QuickTool("Voice Agent", Icons.Default.Mic, AppScreen.VOICE, Color(0xFFEC4899)),
        QuickTool("AI Agents", Icons.Default.SmartToy, AppScreen.AGENTS, Color(0xFF06B6D4)),
        QuickTool("Image AI", Icons.Default.Image, AppScreen.IMAGE_AI, Color(0xFFF59E0B)),
        QuickTool("PDF AI", Icons.Default.Description, AppScreen.PDF_AI, Color(0xFF10B981)),
        QuickTool("Code AI", Icons.Default.Code, AppScreen.CODE_AI, Color(0xFF6366F1)),
        QuickTool("Web AI", Icons.Default.Language, AppScreen.CHAT, Color(0xFF38BDF8)),
        QuickTool("More", Icons.Default.MoreHoriz, AppScreen.AGENTS, Color(0xFF94A3B8))
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PunsuBackground)
            .statusBarsPadding()
            .padding(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Top Header: User Greeting & Avatar & AIvanta Badge
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.aivanta_logo),
                            contentDescription = "AIvanta Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, PunsuCyan, CircleShape)
                        )
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "AIVANTA",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp,
                                    color = TextPrimary
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(PunsuCyan.copy(alpha = 0.2f))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "AI",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PunsuCyan
                                    )
                                }
                            }
                            Text(
                                text = "YOUR LIFE • SMARTER • FASTER • BETTER",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp,
                                color = PunsuSky
                            )
                        }
                    }

                    // User Avatar with glowing border
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(PunsuSurfaceCard)
                            .border(1.5.dp, PunsuPurple, CircleShape)
                            .clickable { viewModel.navigateTo(AppScreen.PROFILE) }
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.user_avatar),
                            contentDescription = "User Profile Avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        // 2. Main Hero Prompt Card ("How can I help you today?")
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF16234A),
                                Color(0xFF101733),
                                Color(0xFF0A0F24)
                            )
                        )
                    )
                    .border(1.dp, PunsuCyan.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
                    .padding(18.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "How can AIvanta help you today?",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "● AIvanta API Active",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PunsuCyan
                                )
                                Text(
                                    text = "• ${settings.aivantaModel}",
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                            }
                        }
                    }

                    // Prompt Input Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF090D1C))
                            .border(1.dp, Color(0xFF1E2D4E), RoundedCornerShape(16.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        OutlinedTextField(
                            value = searchInput,
                            onValueChange = { searchInput = it },
                            placeholder = {
                                Text(
                                    "Ask anything to AIvanta...",
                                    fontSize = 14.sp,
                                    color = TextMuted
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                cursorColor = PunsuCyan
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = {
                                if (searchInput.isNotBlank()) {
                                    viewModel.sendMessage(searchInput)
                                    searchInput = ""
                                    viewModel.navigateTo(AppScreen.CHAT)
                                }
                            }),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_search_input")
                        )

                        // Mic button
                        IconButton(
                            onClick = { viewModel.navigateTo(AppScreen.VOICE) },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Voice Input",
                                tint = PunsuPurple
                            )
                        }

                        // Send button
                        IconButton(
                            onClick = {
                                if (searchInput.isNotBlank()) {
                                    viewModel.sendMessage(searchInput)
                                    searchInput = ""
                                    viewModel.navigateTo(AppScreen.CHAT)
                                }
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(PunsuPurple)
                                .testTag("home_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Quick Tools Horizontal Row / Grid
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "AI Services",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )

                // 2 Rows of 4 tools
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        quickTools.take(4).forEach { tool ->
                            QuickToolItem(tool = tool) {
                                viewModel.navigateTo(tool.screen)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        quickTools.drop(4).take(4).forEach { tool ->
                            QuickToolItem(tool = tool) {
                                viewModel.navigateTo(tool.screen)
                            }
                        }
                    }
                }
            }
        }

        // 4. Popular Agents Carousel
        item {
            Column(
                modifier = Modifier.padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Popular Agents",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "See All",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = PunsuCyan,
                        modifier = Modifier
                            .clickable { viewModel.navigateTo(AppScreen.AGENTS) }
                            .padding(4.dp)
                    )
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(horizontal = 20.dp)
                ) {
                    items(viewModel.agentsList.take(5)) { agent ->
                        PopularAgentCard(agent = agent) {
                            viewModel.startChatWithAgent(agent)
                        }
                    }
                }
            }
        }

        // 5. Recent Chats Section
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Chats",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "See All",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = PunsuCyan,
                        modifier = Modifier
                            .clickable { viewModel.navigateTo(AppScreen.HISTORY) }
                            .padding(4.dp)
                    )
                }

                if (sessions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(PunsuSurfaceCard)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No recent chats. Start a new conversation above!",
                            fontSize = 13.sp,
                            color = TextMuted
                        )
                    }
                } else {
                    sessions.take(4).forEach { session ->
                        RecentChatItem(session = session) {
                            viewModel.openSession(session)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickToolItem(
    tool: QuickTool,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clickable(onClick = onClick)
            .width(72.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF16122C))
                .border(1.dp, tool.color.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
        ) {
            Icon(
                imageVector = tool.icon,
                contentDescription = tool.title,
                tint = tool.color,
                modifier = Modifier.size(26.dp)
            )
        }
        Text(
            text = tool.title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = TextSecondary,
            maxLines = 1
        )
    }
}

@Composable
fun PopularAgentCard(
    agent: AIAgent,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(135.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(PunsuSurfaceCard)
            .border(1.dp, PunsuBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(agent.accentColor.copy(alpha = 0.2f))
                    .border(1.dp, agent.accentColor.copy(alpha = 0.6f), CircleShape)
            ) {
                val icon = when (agent.iconName) {
                    "school" -> Icons.Default.School
                    "code" -> Icons.Default.Code
                    "edit" -> Icons.Default.Edit
                    "business" -> Icons.Default.BusinessCenter
                    "work" -> Icons.Default.Work
                    "calculate" -> Icons.Default.Calculate
                    else -> Icons.Default.SmartToy
                }
                Icon(
                    imageVector = icon,
                    contentDescription = agent.name,
                    tint = agent.accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = agent.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1
                )
                Text(
                    text = agent.category.displayName,
                    fontSize = 11.sp,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
fun RecentChatItem(
    session: ChatSession,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PunsuSurfaceCard)
            .border(1.dp, PunsuBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PunsuPurple.copy(alpha = 0.2f))
            ) {
                Icon(
                    imageVector = when (session.agentId) {
                        "code" -> Icons.Default.Code
                        "math" -> Icons.Default.Calculate
                        "pdf" -> Icons.Default.Description
                        else -> Icons.AutoMirrored.Filled.Chat
                    },
                    contentDescription = session.title,
                    tint = PunsuCyan,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = session.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1
                )
                Text(
                    text = "${session.category} • ${formatTimestamp(session.timestamp)}",
                    fontSize = 11.sp,
                    color = TextMuted
                )
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = "Open Chat",
            tint = TextMuted,
            modifier = Modifier.size(14.dp)
        )
    }
}

fun formatTimestamp(timestamp: Long): String {
    val diffMs = System.currentTimeMillis() - timestamp
    val minutes = diffMs / (1000 * 60)
    return when {
        minutes < 1 -> "just now"
        minutes < 60 -> "$minutes min ago"
        minutes < 1440 -> "${minutes / 60} hrs ago"
        else -> "${minutes / 1440} days ago"
    }
}
