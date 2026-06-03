package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.Localization
import com.example.ui.components.LanguageSelector
import com.example.viewmodel.SerialViewModel

@Composable
fun AboutScreen(
    viewModel: SerialViewModel,
    modifier: Modifier = Modifier
) {
    val appLanguage by viewModel.appLanguage.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Base Profile Configuration Link URIs
    val facebookUrl = "https://facebook.com/CbJewel.Rana"
    val whatsappUrl = "https://wa.me/8801992893576" // Updated with user's correct number
    val telegramUrl = "https://t.me/NmJewel"
    val emailAddress = "Ranabd148@gmail.com"

    val openUrl = { url: String ->
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: Exception) {
            val toastMsg = Localization.get("about_no_app_error", appLanguage)
            Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
        }
    }

    val sendEmail = {
        try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_EMAIL, arrayOf(emailAddress))
                putExtra(Intent.EXTRA_SUBJECT, "Query regarding Serial Bluetooth Terminal")
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            try {
                // Fallback to general intent
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("mailto:$emailAddress"))
                context.startActivity(intent)
            } catch (ex: Exception) {
                val toastMsg = Localization.get("about_no_app_error", appLanguage)
                Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFEF7FF))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = Localization.get("about_header_title", appLanguage),
                        color = Color(0xFF1D1B20),
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = Localization.get("about_header_subtitle", appLanguage),
                        color = Color(0xFF49454F),
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                LanguageSelector(
                    currentLanguage = appLanguage,
                    onLanguageChange = { viewModel.setLanguage(it) }
                )
            }

            // Scrollable Profile Container
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Developer Profile Hero Avatar Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF6750A4), Color(0xFFEADDFF))
                            )
                        )
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Monogram / Avatar badge
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(2.dp, Color(0xFF21005D), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "JR",
                                color = Color(0xFF6750A4),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Developer Name Title
                        Text(
                            text = Localization.get("about_developer_name", appLanguage),
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Category tag badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF21005D).copy(alpha = 0.25f))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = Localization.get("about_developer_tag", appLanguage),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Custom Bio Summary Description Box
                        Text(
                            text = Localization.get("about_developer_bio", appLanguage),
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                }

                // Social Grid Connect Title
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = Localization.get("about_connect_title", appLanguage),
                        color = Color(0xFF1D1B20),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Divider(color = Color(0xFFCAC4D0).copy(alpha = 0.5f), modifier = Modifier.weight(1f))
                }

                // Social Networks Media List
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Facebook Card Row
                    SocialNetworkButton(
                        label = Localization.get("about_facebook_action", appLanguage),
                        networkName = "Facebook",
                        brandColor = Color(0xFF1877F2),
                        iconText = "f",
                        onClick = { openUrl(facebookUrl) },
                        badgeText = "@CbJewel.Rana",
                        modifier = Modifier.testTag("about_facebook")
                    )

                    // WhatsApp Messenger Card Row
                    SocialNetworkButton(
                        label = Localization.get("about_whatsapp_action", appLanguage),
                        networkName = "WhatsApp",
                        brandColor = Color(0xFF25D366),
                        iconText = "WA",
                        onClick = { openUrl(whatsappUrl) },
                        badgeText = "+880 1992-893576",
                        modifier = Modifier.testTag("about_whatsapp")
                    )

                    // Telegram Card Row
                    SocialNetworkButton(
                        label = Localization.get("about_telegram_action", appLanguage),
                        networkName = "Telegram",
                        brandColor = Color(0xFF26A5E4),
                        iconText = "TG",
                        onClick = { openUrl(telegramUrl) },
                        badgeText = "@NmJewel",
                        modifier = Modifier.testTag("about_telegram")
                    )

                    // Email Direct Contact Button
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFF3EDF7)
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCAC4D0)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { sendEmail() }
                            .testTag("about_email")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFB3261E).copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Email,
                                        contentDescription = "Email",
                                        tint = Color(0xFFB3261E),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = Localization.get("about_email_action", appLanguage),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1D1B20)
                                    )
                                    Text(
                                        text = emailAddress,
                                        fontSize = 11.sp,
                                        color = Color(0xFF49454F)
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = Color(0xFF49454F),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SocialNetworkButton(
    label: String,
    networkName: String,
    brandColor: Color,
    iconText: String,
    badgeText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF3EDF7)
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCAC4D0)),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Branded circular icon box
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(brandColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = iconText,
                        color = brandColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.SansSerif
                    )
                }

                Column {
                    Text(
                        text = label,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D1B20)
                    )
                    Text(
                        text = badgeText,
                        fontSize = 11.sp,
                        color = Color(0xFF49454F)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(brandColor.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = networkName.uppercase(),
                    color = brandColor,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
