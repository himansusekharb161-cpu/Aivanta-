package com.example.ui.components

import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
fun PaywallDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit,
    onConfigureCustomKey: () -> Unit
) {
    val context = LocalContext.current
    var selectedPlanIndex by remember { mutableStateOf(1) } // Default: Annual (Best Value)
    var showRedeemInput by remember { mutableStateOf(false) }
    var promoCode by remember { mutableStateOf("") }
    var showOwnerLogin by remember { mutableStateOf(false) }
    var ownerPinInput by remember { mutableStateOf("") }

    val plans = listOf(
        SubscriptionPlan(
            id = "monthly",
            title = "Pro Monthly",
            price = "₹299 / mo",
            altPrice = "₹299 / month (Standard)",
            badge = "MONTHLY PASS",
            badgeColor = Color(0xFF38BDF8),
            features = listOf("Unlimited AI Assistant & Voice", "All 6 Specialized AI Agents", "Ultra fast cloud AI latency", "Billed ₹299/- per month")
        ),
        SubscriptionPlan(
            id = "annual",
            title = "Pro Annual (1 Year)",
            price = "₹3,588 / yr",
            altPrice = "₹3,588 / year (Full Access)",
            badge = "MOST POPULAR",
            badgeColor = Color(0xFFFFD700),
            isPopular = true,
            features = listOf("Everything in Monthly", "Priority GPU Acceleration", "Document PDF & Code Studio", "Full 12 Months Uninterrupted Access", "Billed ₹3,588/- per year")
        ),
        SubscriptionPlan(
            id = "developer",
            title = "Developer Free Master Pass",
            price = "FREE ₹0",
            altPrice = "Exclusive for Himansu Sekhar",
            badge = "PUNSU HUB EXCLUSIVE",
            badgeColor = PunsuMagenta,
            features = listOf("Reserved for Lead Developer & Founder", "Unlimited Master API access for building apps", "Unrestricted cloud access with zero charges")
        )
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .clip(RoundedCornerShape(26.dp))
                .background(PunsuBackground)
                .border(1.5.dp, PunsuMagenta.copy(alpha = 0.6f), RoundedCornerShape(26.dp)),
            color = PunsuBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Close button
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
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(PunsuMagenta.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = PunsuMagenta,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "AIvanta Pro Access Gate",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = TextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Hero Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF2A103D),
                                    Color(0xFF160F35),
                                    Color(0xFF0F1E38)
                                )
                            )
                        )
                        .border(1.dp, PunsuMagenta.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(Color(0xFFFFD700), Color(0xFFE11D48))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Developer Master Key & Public Gate",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFD700),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Public users require a subscription (₹299/mo or ₹3,588/yr) or their own API key. Lead Developer (Himansu Sekhar Behera) gets 100% Free Lifetime Master API Access to create apps.",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 17.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Plan Cards
                plans.forEachIndexed { index, plan ->
                    val isSelected = selectedPlanIndex == index
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { selectedPlanIndex = index }
                            .testTag("plan_card_${plan.id}"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFF1E163B) else PunsuSurfaceCard
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) PunsuMagenta else PunsuBorder
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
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
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .border(
                                                2.dp,
                                                if (isSelected) PunsuMagenta else TextMuted,
                                                CircleShape
                                            )
                                            .background(
                                                if (isSelected) PunsuMagenta else Color.Transparent
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = plan.title,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(plan.badgeColor.copy(alpha = 0.2f))
                                        .border(1.dp, plan.badgeColor, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = plan.badge,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = plan.badgeColor
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = plan.price,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSelected) Color(0xFFFFD700) else TextPrimary
                                )
                                Text(
                                    text = "(${plan.altPrice})",
                                    fontSize = 12.sp,
                                    color = TextMuted
                                )
                            }

                            if (isSelected) {
                                Spacer(modifier = Modifier.height(8.dp))
                                plan.features.forEach { feature ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = PunsuCyan,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = feature,
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Subscribe Button
                Button(
                    onClick = {
                        val chosenPlan = plans[selectedPlanIndex]
                        viewModel.purchaseSubscription(chosenPlan.title)
                        Toast.makeText(context, "🎉 ${chosenPlan.title} activated successfully!", Toast.LENGTH_LONG).show()
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("subscribe_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(PunsuMagenta, PunsuPurple, PunsuCyan)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Unlock ${plans[selectedPlanIndex].title}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Alternative Options Divider
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(PunsuBorder)
                    )
                    Text(
                        text = " OR BRING YOUR OWN KEY ",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(PunsuBorder)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // BYOK: Use Own Free API Key
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onConfigureCustomKey()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("byok_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PunsuCyan.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PunsuCyan)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = null,
                            tint = PunsuCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Use Free Custom API Key (BYOK $0)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PunsuCyan
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bottom Action Links (Redeem Code & Founder Login)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "🎟️ Redeem Promo Code",
                        fontSize = 11.sp,
                        color = PunsuPurple,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clickable {
                                showRedeemInput = !showRedeemInput
                                showOwnerLogin = false
                            }
                            .padding(4.dp)
                    )

                    Text(
                        text = "👑 Founder Login",
                        fontSize = 11.sp,
                        color = Color(0xFFFFD700),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clickable {
                                showOwnerLogin = !showOwnerLogin
                                showRedeemInput = false
                            }
                            .padding(4.dp)
                    )
                }

                // Redeem Promo Code Expansion
                AnimatedVisibility(visible = showRedeemInput) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(PunsuSurfaceCard)
                            .border(1.dp, PunsuBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Enter Access / Promo Code",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = promoCode,
                                onValueChange = { promoCode = it.uppercase() },
                                placeholder = { Text("e.g. AIVANTA_PRO", fontSize = 11.sp, color = TextMuted) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PunsuMagenta,
                                    unfocusedBorderColor = PunsuBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                )
                            )

                            Button(
                                onClick = {
                                    val code = promoCode.trim()
                                    if (code.equals("AIVANTA_PRO", ignoreCase = true) ||
                                        code.equals("HIMANSU_VIP", ignoreCase = true) ||
                                        code.equals("WELCOME_2026", ignoreCase = true) ||
                                        code.equals("FOUNDER", ignoreCase = true)
                                    ) {
                                        viewModel.purchaseSubscription("Pro Lifetime (Promo Unlocked)")
                                        Toast.makeText(context, "✨ Code Redeemed! Full Pro features unlocked!", Toast.LENGTH_LONG).show()
                                        onDismiss()
                                    } else {
                                        Toast.makeText(context, "❌ Invalid promo code. Try AIVANTA_PRO", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PunsuMagenta),
                                modifier = Modifier.height(46.dp)
                            ) {
                                Text("Apply", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Founder & Developer Login Expansion
                AnimatedVisibility(visible = showOwnerLogin) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF1B152B))
                            .border(1.dp, Color(0xFFFFD700), RoundedCornerShape(14.dp))
                            .padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = Color(0xFFFFD700),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Himansu Sekhar Behera (Developer Mode)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFD700)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Punsu Digital Hub • Mob: +91 8984738530",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PunsuCyan
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Select your verified developer email or enter your PIN/Mobile number below to unlock 100% Free Lifetime API access:",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            lineHeight = 15.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // Quick Developer Email Buttons
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(
                                "himansusekharbehera637@gmail.com",
                                "himansusekharb161@gmail.com",
                                "punsudigitalhub@gmail.com"
                            ).forEach { devEmail ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            viewModel.setOwnerMode(true, devEmail)
                                            Toast.makeText(context, "👑 Welcome back Himansu Sekhar!\n100% Free Developer Access Unlocked ($devEmail)", Toast.LENGTH_LONG).show()
                                            onDismiss()
                                        },
                                    color = Color(0xFF281E45),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFD700).copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "⚡ $devEmail",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFFFFD700)
                                        )
                                        Text(
                                            text = "FREE LOGIN",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PunsuCyan
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = ownerPinInput,
                                onValueChange = { ownerPinInput = it },
                                placeholder = { Text("PIN / Phone (8984738530)", fontSize = 11.sp, color = TextMuted) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFFFFD700),
                                    unfocusedBorderColor = PunsuBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                )
                            )

                            Button(
                                onClick = {
                                    if (viewModel.verifyDeveloperCredential(ownerPinInput)) {
                                        viewModel.setOwnerMode(true)
                                        Toast.makeText(context, "👑 Welcome Himansu Sekhar! 100% Free Master API access active.", Toast.LENGTH_LONG).show()
                                        onDismiss()
                                    } else {
                                        Toast.makeText(context, "❌ Invalid credential. Use your registered mobile or PIN.", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700)),
                                modifier = Modifier.height(46.dp)
                            ) {
                                Text("Verify", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                        }
                    }
                }
            }
        }
    }
}

data class SubscriptionPlan(
    val id: String,
    val title: String,
    val price: String,
    val altPrice: String,
    val badge: String,
    val badgeColor: Color,
    val isPopular: Boolean = false,
    val features: List<String>
)
