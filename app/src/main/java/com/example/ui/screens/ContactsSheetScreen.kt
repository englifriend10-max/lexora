package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ContactChannelEntity
import com.example.ui.components.LexoraTopBar
import com.example.ui.theme.LexoraBorder
import com.example.ui.theme.LexoraInk
import com.example.ui.theme.LexoraInkMuted
import com.example.ui.theme.LexoraLavender
import com.example.ui.theme.LexoraPrimaryPurple
import com.example.ui.theme.LexoraWhite
import com.example.util.SecurityUtils

@Composable
fun ContactsScreen(
    contacts: List<ContactChannelEntity>,
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LexoraWhite)
            .navigationBarsPadding()
    ) {
        LexoraTopBar(
            title = "Get Your Password",
            subtitle = "Reach Admissions for student access",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Student credentials are provisioned directly by our Working Staff desk. Choose any official channel below to request your Name & Password login.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LexoraInkMuted
                )
                Spacer(Modifier.height(8.dp))
            }

            if (contacts.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No contact channels configured yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LexoraInkMuted
                        )
                    }
                }
            }

            items(contacts, key = { it.id }) { contact ->
                val icon: ImageVector = when (contact.platform.uppercase()) {
                    "WHATSAPP" -> Icons.Filled.Chat
                    "INSTAGRAM" -> Icons.Filled.CameraAlt
                    "TELEGRAM" -> Icons.Filled.Send
                    "EMAIL" -> Icons.Filled.AlternateEmail
                    "PHONE" -> Icons.Filled.Call
                    else -> Icons.Filled.Language
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("contact_card_${contact.id}"),
                    shape = RoundedCornerShape(18.dp),
                    color = LexoraWhite,
                    border = BorderStroke(1.dp, LexoraBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val opened = SecurityUtils.openSafeUrl(context, contact.url)
                                if (!opened) onNotify("No app available to open ${contact.label}.")
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(LexoraLavender),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = contact.platform,
                                tint = LexoraPrimaryPurple,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = contact.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = LexoraInk
                            )
                            Text(
                                text = contact.valueText,
                                style = MaterialTheme.typography.bodySmall,
                                color = LexoraInkMuted
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Open ${contact.label}",
                            tint = LexoraPrimaryPurple,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
