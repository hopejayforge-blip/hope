package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.GlassCard
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightText

@Composable
fun StudentChatScreen(
    selectedGrade: String,
    onNotifyLaunch: () -> Unit,
    onBrowseMarket: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 96.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlassCard(
            borderColor = ElectricViolet.copy(alpha = 0.5f),
            cornerRadius = 24.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Rounded.Forum, null, tint = NeonCyan, modifier = Modifier.size(46.dp))
                Text(
                    text = "Student Study Chat",
                    style = MaterialTheme.typography.headlineMedium,
                    color = StarlightText,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Grade-scoped live study lounges ($selectedGrade) with moderated peer homework help are rolling out next!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate,
                    textAlign = TextAlign.Center,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.AutoAwesome, null, tint = SolarGold, modifier = Modifier.size(16.dp))
                    Text("Safe Campus Moderation • Direct Marketplace Chat Already Live", color = SolarGold, style = MaterialTheme.typography.labelMedium)
                }
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onNotifyLaunch,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceBg),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("notify_chat_launch_button"),
                ) {
                    Icon(Icons.Rounded.NotificationsActive, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Notify Me on Launch", fontWeight = FontWeight.ExtraBold)
                }
                OutlinedButton(
                    onClick = onBrowseMarket,
                    border = BorderStroke(1.dp, ElectricViolet),
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                ) {
                    Icon(Icons.Rounded.Storefront, null, tint = ElectricViolet, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Browse Marketplace & Chat Sellers", color = ElectricViolet, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
