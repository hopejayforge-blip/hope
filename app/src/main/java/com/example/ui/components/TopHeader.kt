package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.GRADE_OPTIONS
import com.example.data.model.NotificationItem
import com.example.data.model.UserProfile
import com.example.ui.theme.CosmicCardBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopHeader(
    profile: UserProfile?,
    isSignedIn: Boolean,
    isVip: Boolean,
    isOwnerAdmin: Boolean,
    selectedGrade: String,
    dataSaver: Boolean,
    notifications: List<NotificationItem>,
    onSelectGrade: (String) -> Unit,
    onToggleDataSaver: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenVip: () -> Unit,
    onOpenOwnerAdmin: () -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onMarkAllNotificationsRead: () -> Unit,
) {
    var gradeMenuExpanded by remember { mutableStateOf(false) }
    var notifSheetOpen by remember { mutableStateOf(false) }
    val unreadCount = notifications.count { !it.read }

    Surface(
        color = DeepSpaceBg.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, CosmicCardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Top Row: Brand, Streak/VP pills, Bell, Owner Panel, Profile
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(NeonCyan, ElectricViolet))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Vendy Logo",
                            tint = DeepSpaceBg,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "Vendy",
                            style = MaterialTheme.typography.titleLarge,
                            color = StarlightText,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "Study & Market",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (isOwnerAdmin) {
                        Surface(
                            onClick = onOpenOwnerAdmin,
                            shape = RoundedCornerShape(12.dp),
                            color = SolarGold.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("owner_admin_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = "Owner Admin Dashboard",
                                    tint = SolarGold,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Admin",
                                    color = SolarGold,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    if (isSignedIn) {
                        Box {
                            IconButton(
                                onClick = { notifSheetOpen = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("notifications_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = "Notifications",
                                    tint = StarlightText,
                                )
                            }
                            if (unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 6.dp, end = 6.dp)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(ErrorCoral),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                                        color = DeepSpaceBg,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        onClick = onOpenWallet,
                        shape = RoundedCornerShape(50),
                        color = CosmicSurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            if (isVip) SolarGold.copy(alpha = 0.65f) else NeonCyan.copy(alpha = 0.4f),
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("profile_wallet_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (!dataSaver && !profile?.photoUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = profile?.photoUrl,
                                    contentDescription = "Student Avatar",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape),
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(NeonCyan.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = profile?.username?.firstOrNull()?.uppercase() ?: "V",
                                        color = NeonCyan,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                            Text(
                                text = if (isSignedIn) {
                                    profile?.username?.take(12) ?: "Wallet"
                                } else "Sign In",
                                color = StarlightText,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (isVip) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = "VIP Active",
                                    tint = SolarGold,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Second Row: Horizontally scrollable quick telemetry & filter pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (isSignedIn && profile != null) {
                    // Streak pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(CosmicSurface)
                            .border(1.dp, SolarGold.copy(alpha = 0.35f), RoundedCornerShape(50))
                            .clickable(onClick = onOpenWallet)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = "Study Streak",
                            tint = SolarGold,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${profile.streakDays}d",
                            color = SolarGold,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    // VP balance pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(CosmicSurface)
                            .border(1.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(50))
                            .clickable(onClick = onOpenWallet)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Vendy Points",
                            tint = NeonCyan,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "${profile.vpBalance} VP",
                            color = NeonCyan,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // Grade selector pill
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(CosmicSurface)
                            .border(1.dp, ElectricViolet.copy(alpha = 0.45f), RoundedCornerShape(50))
                            .clickable { gradeMenuExpanded = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("grade_selector_button"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = "Grade Filter",
                            tint = ElectricViolet,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = selectedGrade,
                            color = StarlightText,
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Icon(
                            imageVector = Icons.Rounded.ArrowDropDown,
                            contentDescription = null,
                            tint = MutedSlate,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    DropdownMenu(
                        expanded = gradeMenuExpanded,
                        onDismissRequest = { gradeMenuExpanded = false },
                        containerColor = CosmicSurfaceElevated,
                    ) {
                        GRADE_OPTIONS.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option,
                                        color = if (option == selectedGrade) NeonCyan else StarlightText,
                                        fontWeight = if (option == selectedGrade) FontWeight.Bold else FontWeight.Normal,
                                    )
                                },
                                onClick = {
                                    gradeMenuExpanded = false
                                    onSelectGrade(option)
                                },
                            )
                        }
                    }
                }

                // Data Saver toggle pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (dataSaver) NeonCyan.copy(alpha = 0.16f) else CosmicSurface)
                        .border(
                            1.dp,
                            if (dataSaver) NeonCyan.copy(alpha = 0.55f) else CosmicCardBorder,
                            RoundedCornerShape(50),
                        )
                        .clickable(onClick = onToggleDataSaver)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("data_saver_toggle"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DataSaverOn,
                        contentDescription = "Toggle Data Saver",
                        tint = if (dataSaver) NeonCyan else MutedSlate,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (dataSaver) "Data Saver ON" else "Data Saver",
                        color = if (dataSaver) NeonCyan else MutedSlate,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }

                // VIP button if not active VIP
                if (!isVip) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(SolarGold.copy(alpha = 0.16f))
                            .border(1.dp, SolarGold.copy(alpha = 0.55f), RoundedCornerShape(50))
                            .clickable(onClick = onOpenVip)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("header_vip_button"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = "Upgrade to Vendy VIP",
                            tint = SolarGold,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "VIP R34",
                            color = SolarGold,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }

    if (notifSheetOpen) {
        ModalBottomSheet(
            onDismissRequest = { notifSheetOpen = false },
            containerColor = CosmicSurface,
            contentColor = StarlightText,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Notifications ($unreadCount unread)",
                        style = MaterialTheme.typography.titleLarge,
                        color = StarlightText,
                    )
                    if (unreadCount > 0) {
                        TextButton(onClick = onMarkAllNotificationsRead) {
                            Icon(
                                imageVector = Icons.Rounded.DoneAll,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Mark all read", color = NeonCyan)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (notifications.isEmpty()) {
                    Text(
                        text = "No notifications yet. Daily streaks, IQ ranks, and marketplace replies will appear here.",
                        color = MutedSlate,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp),
                    ) {
                        items(notifications, key = { it.id }) { item ->
                            Surface(
                                onClick = { onMarkNotificationRead(item.id) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (item.read) DeepSpaceBg.copy(alpha = 0.5f) else NeonCyan.copy(alpha = 0.08f),
                                border = BorderStroke(
                                    1.dp,
                                    if (item.read) CosmicCardBorder else NeonCyan.copy(alpha = 0.35f),
                                ),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = item.title,
                                        color = StarlightText,
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = item.body,
                                        color = MutedSlate,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
