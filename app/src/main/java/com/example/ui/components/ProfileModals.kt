package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.GRADE_OPTIONS
import com.example.data.model.GeneralSettings
import com.example.data.model.MAX_FOUNDER_SPOTS
import com.example.data.model.MarketplaceListing
import com.example.data.model.STUDENT_GRADES
import com.example.data.model.UserProfile
import com.example.data.model.VIP_PRICE_ZAR
import com.example.data.model.VipPaymentProof
import com.example.data.model.formatCurrency
import com.example.data.model.formatExpiryDate
import com.example.data.model.formatZar
import com.example.data.model.getTodayIsoDate
import com.example.ui.theme.CosmicCardBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightText
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingDialog(
    initialUsername: String,
    initialGrade: String,
    onComplete: suspend (username: String, grade: String, referralCode: String) -> Result<Unit>,
    onSignOut: () -> Unit,
) {
    var username by remember(initialUsername) { mutableStateOf(initialUsername) }
    var grade by remember(initialGrade) {
        mutableStateOf(if (initialGrade in STUDENT_GRADES) initialGrade else "Grade 10")
    }
    var referralCode by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
    ) {
        GlassCard(
            borderColor = NeonCyan.copy(alpha = 0.55f),
            containerColor = CosmicSurface,
            cornerRadius = 24.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(NeonCyan, ElectricViolet))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = DeepSpaceBg)
                    }
                    Column {
                        Text(
                            text = "Welcome to Vendy!",
                            style = MaterialTheme.typography.headlineSmall,
                            color = StarlightText,
                        )
                        Text(
                            text = "Claim your +10 Welcome VP bonus",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonCyan,
                        )
                    }
                }

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Student Display Name") },
                    placeholder = { Text("e.g. Thabo M.") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_username_input"),
                )

                Text(
                    text = "Select Your Grade",
                    style = MaterialTheme.typography.titleSmall,
                    color = StarlightText,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    STUDENT_GRADES.forEach { g ->
                        FilterChip(
                            selected = grade == g,
                            onClick = { grade = g },
                            label = { Text(g) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonCyan.copy(alpha = 0.22f),
                                selectedLabelColor = NeonCyan,
                            ),
                        )
                    }
                }

                OutlinedTextField(
                    value = referralCode,
                    onValueChange = { referralCode = it.uppercase().take(6) },
                    label = { Text("Friend Referral Code (Optional)") },
                    placeholder = { Text("6-char code e.g. V7K9P2") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_referral_input"),
                )

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        color = ErrorCoral,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                Button(
                    onClick = {
                        if (busy) return@Button
                        errorMsg = null
                        busy = true
                        scope.launch {
                            val res = onComplete(username, grade, referralCode)
                            busy = false
                            if (res.isFailure) {
                                errorMsg = res.exceptionOrNull()?.localizedMessage ?: "Setup failed."
                            }
                        }
                    },
                    enabled = !busy,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("onboarding_submit_button"),
                ) {
                    if (busy) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = DeepSpaceBg, strokeWidth = 2.dp)
                    } else {
                        Text("Enter Vendy (+10 Welcome VP)", fontWeight = FontWeight.ExtraBold)
                    }
                }

                TextButton(
                    onClick = onSignOut,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Text("Switch Google Account", color = MutedSlate)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileWalletSheet(
    isSignedIn: Boolean,
    authBusy: Boolean,
    profile: UserProfile?,
    isVip: Boolean,
    selectedGrade: String,
    dataSaver: Boolean,
    pendingReferrals: Int,
    myListings: List<MarketplaceListing>,
    onDismiss: () -> Unit,
    onSignInClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onOpenVip: () -> Unit,
    onSelectGrade: (String) -> Unit,
    onToggleDataSaver: () -> Unit,
    onDailyCheckIn: suspend () -> Boolean,
    onClaimReferralBonus: suspend () -> Boolean,
    onUpdateListingStatus: suspend (String, String) -> Unit,
    onEmitToast: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var checkInBusy by remember { mutableStateOf(false) }
    var refClaimBusy by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CosmicSurface,
        contentColor = StarlightText,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (!isSignedIn || profile == null) {
                GlassCard(
                    borderColor = NeonCyan.copy(alpha = 0.45f),
                    containerColor = DeepSpaceBg,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(NeonCyan, ElectricViolet))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Login, null, tint = DeepSpaceBg, modifier = Modifier.size(28.dp))
                        }
                        Text(
                            text = "Sign in to Vendy",
                            style = MaterialTheme.typography.headlineSmall,
                            color = StarlightText,
                        )
                        Text(
                            text = "Access your Vendy Points wallet, R34/month VIP Founder perks, Daily IQ Arena leaderboard, and campus peer chat.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate,
                            textAlign = TextAlign.Center,
                        )
                        Button(
                            onClick = onSignInClick,
                            enabled = !authBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceBg),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("google_sign_in_button"),
                        ) {
                            if (authBusy) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = DeepSpaceBg, strokeWidth = 2.dp)
                            } else {
                                Text("Continue with Google", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                return@ModalBottomSheet
            }

            // Signed-in Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    if (!dataSaver && !profile.photoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = profile.photoUrl,
                            contentDescription = "Profile Picture",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .border(2.dp, if (isVip) SolarGold else NeonCyan, CircleShape),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(ElectricViolet.copy(alpha = 0.25f))
                                .border(2.dp, if (isVip) SolarGold else NeonCyan, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = profile.username.firstOrNull()?.uppercase() ?: "S",
                                style = MaterialTheme.typography.titleLarge,
                                color = StarlightText,
                            )
                        }
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = profile.username,
                                style = MaterialTheme.typography.titleLarge,
                                color = StarlightText,
                            )
                            if (isVip) VipCrownBadge(compact = true)
                            if (profile.isFounder) FounderTrophyBadge()
                        }
                        Text(
                            text = "${profile.grade} • ${profile.email}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSlate,
                        )
                    }
                }
                IconButton(
                    onClick = onSignOutClick,
                    modifier = Modifier.testTag("sign_out_button"),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Sign Out", tint = ErrorCoral)
                }
            }

            // 3-Stat Wallet Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatPillCard(
                    label = "Vendy Points",
                    value = "${profile.vpBalance} VP",
                    accent = NeonCyan,
                    icon = Icons.Rounded.Bolt,
                    modifier = Modifier.weight(1f),
                )
                StatPillCard(
                    label = "Earnings",
                    value = formatZar(profile.earningsZar),
                    accent = SolarGold,
                    icon = Icons.Rounded.Paid,
                    modifier = Modifier.weight(1f),
                )
                StatPillCard(
                    label = "Streak",
                    value = "${profile.streakDays} Days",
                    accent = ElectricViolet,
                    icon = Icons.Rounded.LocalFireDepartment,
                    modifier = Modifier.weight(1f),
                )
            }

            // Daily Check-in + VIP Banner
            val checkedInToday = profile.lastCheckInDate == getTodayIsoDate()
            Button(
                onClick = {
                    if (checkInBusy || checkedInToday) return@Button
                    checkInBusy = true
                    scope.launch {
                        onDailyCheckIn()
                        checkInBusy = false
                    }
                },
                enabled = !checkedInToday && !checkInBusy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (checkedInToday) CosmicSurfaceElevated else NeonCyan,
                    contentColor = if (checkedInToday) MutedSlate else DeepSpaceBg,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("daily_checkin_button"),
            ) {
                Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when {
                        checkedInToday -> "Daily Check-In Claimed Today"
                        isVip -> "Claim Daily Streak (+50 VP • 2x VIP Boost)"
                        else -> "Claim Daily Streak (+25 VP)"
                    },
                    fontWeight = FontWeight.Bold,
                )
            }

            // VIP Card
            GlassCard(
                borderColor = SolarGold.copy(alpha = 0.5f),
                containerColor = DeepSpaceBg,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isVip) "Vendy VIP Active" else "Upgrade to Vendy VIP",
                            color = SolarGold,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = if (isVip) {
                                if (profile.role == "admin" || profile.vipExpiresAt == null) "Permanent Crown Active"
                                else "Expires ${formatExpiryDate(profile.vipExpiresAt)}"
                            } else {
                                "Unlock 2x VP, unlimited papers & videos, and Friday Cash IQ Arena for R$VIP_PRICE_ZAR/mo"
                            },
                            color = MutedSlate,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Button(
                        onClick = {
                            onDismiss()
                            onOpenVip()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = DeepSpaceBg),
                        modifier = Modifier.testTag("wallet_vip_button"),
                    ) {
                        Text(if (isVip) "Manage" else "Go VIP", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Referral Code + Pending Bonus Claim
            GlassCard(
                borderColor = ElectricViolet.copy(alpha = 0.45f),
                containerColor = DeepSpaceBg,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Your Referral Code", style = MaterialTheme.typography.titleSmall, color = StarlightText)
                            Text(
                                text = "Earn +1 Free IQ Credit & +${if (isVip) 30 else 15} VP per friend",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSlate,
                            )
                        }
                        Surface(
                            onClick = {
                                copyTextToClipboard(context, "Vendy Referral Code", profile.referralCode)
                                onEmitToast("Copied referral code ${profile.referralCode}")
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = ElectricViolet.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.6f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = profile.referralCode.ifBlank { "------" },
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = StarlightText,
                                )
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.Rounded.ContentCopy, "Copy code", tint = NeonCyan, modifier = Modifier.size(15.dp))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "IQ Credits: ${profile.iqCredit} • Unclaimed referrals: $pendingReferrals",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan,
                        )
                        if (pendingReferrals > 0) {
                            Button(
                                onClick = {
                                    if (refClaimBusy) return@Button
                                    refClaimBusy = true
                                    scope.launch {
                                        onClaimReferralBonus()
                                        refClaimBusy = false
                                    }
                                },
                                enabled = !refClaimBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceBg),
                                modifier = Modifier.testTag("claim_referral_button"),
                            ) {
                                Icon(Icons.Rounded.CardGiftcard, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Claim ($pendingReferrals)", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Grade Preference & Data Saver
            Text("Study Preferences", style = MaterialTheme.typography.titleSmall, color = StarlightText)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GRADE_OPTIONS.forEach { g ->
                    FilterChip(
                        selected = selectedGrade == g,
                        onClick = { onSelectGrade(g) },
                        label = { Text(g, fontSize = 12.sp) },
                        leadingIcon = if (selectedGrade == g) {
                            { Icon(Icons.Rounded.School, null, modifier = Modifier.size(14.dp)) }
                        } else null,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(DeepSpaceBg)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.DataSaverOn, null, tint = NeonCyan)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Data Saver Mode", style = MaterialTheme.typography.titleSmall, color = StarlightText)
                        Text("Reduces images & animations on mobile data", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    }
                }
                Switch(checked = dataSaver, onCheckedChange = { onToggleDataSaver() })
            }

            // My Marketplace Listings Quick Status Manager
            if (myListings.isNotEmpty()) {
                Text("My Marketplace Listings (${myListings.size})", style = MaterialTheme.typography.titleSmall, color = StarlightText)
                myListings.forEach { item ->
                    GlassCard(containerColor = DeepSpaceBg) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(item.title, style = MaterialTheme.typography.titleSmall, color = StarlightText, modifier = Modifier.weight(1f))
                                Text(formatCurrency(item.priceCents), color = NeonCyan, fontWeight = FontWeight.Bold)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("available", "reserved", "sold").forEach { statusOpt ->
                                    val selected = item.status == statusOpt
                                    Surface(
                                        onClick = {
                                            scope.launch { onUpdateListingStatus(item.id, statusOpt) }
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (selected) NeonCyan.copy(alpha = 0.2f) else CosmicSurfaceElevated,
                                        border = BorderStroke(1.dp, if (selected) NeonCyan else CosmicCardBorder),
                                    ) {
                                        Text(
                                            text = statusOpt.replaceFirstChar { it.uppercase() },
                                            color = if (selected) NeonCyan else MutedSlate,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun StatPillCard(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    GlassCard(
        borderColor = accent.copy(alpha = 0.4f),
        containerColor = DeepSpaceBg,
        cornerRadius = 16.dp,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(18.dp))
            Text(value, color = StarlightText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
            Text(label, color = MutedSlate, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VipUpgradeSheet(
    isSignedIn: Boolean,
    isVip: Boolean,
    profile: UserProfile?,
    founderCount: Int,
    generalSettings: GeneralSettings,
    myPaymentProofs: List<VipPaymentProof>,
    onDismiss: () -> Unit,
    onSignInClick: () -> Unit,
    onRedeemVoucher: suspend (String) -> com.example.data.firebase.RedeemVoucherResult,
    onSubmitPaymentProof: suspend (reference: String, note: String) -> Pair<Boolean, String>,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var tabIdx by remember { mutableIntStateOf(0) }
    var voucherCode by remember { mutableStateOf("") }
    var voucherStatus by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var voucherBusy by remember { mutableStateOf(false) }

    var payRef by remember { mutableStateOf("") }
    var payNote by remember { mutableStateOf("") }
    var payStatus by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var payBusy by remember { mutableStateOf(false) }

    val spotsLeft = maxOf(0, MAX_FOUNDER_SPOTS - founderCount)
    val founderProgress = (founderCount.toFloat() / MAX_FOUNDER_SPOTS.toFloat()).coerceIn(0f, 1f)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CosmicSurface,
        contentColor = StarlightText,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.WorkspacePremium, null, tint = SolarGold, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("Vendy VIP • R${generalSettings.vipPriceZar}/month", style = MaterialTheme.typography.headlineSmall, color = SolarGold)
                        Text("Unlock unlimited study hub & Friday Cash IQ Arena", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = MutedSlate)
                }
            }

            // Founding Member Tracker
            GlassCard(borderColor = SolarGold.copy(alpha = 0.5f), containerColor = DeepSpaceBg) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Founding Member Trophy", color = SolarGold, style = MaterialTheme.typography.titleSmall)
                        Text("$spotsLeft of $MAX_FOUNDER_SPOTS spots left", color = NeonCyan, style = MaterialTheme.typography.labelMedium)
                    }
                    LinearProgressIndicator(
                        progress = { founderProgress },
                        color = SolarGold,
                        trackColor = CosmicSurfaceElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                    )
                    Text(
                        text = "First 50 VIP members unlock a permanent Founder Trophy badge on Marketplace & Daily IQ Leaderboards.",
                        color = MutedSlate,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            if (isVip && profile != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NeonCyan.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = NeonCyan)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (profile.role == "admin" || profile.vipExpiresAt == null) {
                                "Your Vendy VIP Crown is permanently active!"
                            } else {
                                "VIP Active until ${formatExpiryDate(profile.vipExpiresAt)} — redeeming a voucher extends your expiry."
                            },
                            color = StarlightText,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }

            if (!isSignedIn) {
                Button(
                    onClick = onSignInClick,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceBg),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text("Sign In with Google to Activate VIP", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(16.dp))
                return@ModalBottomSheet
            }

            TabRow(
                selectedTabIndex = tabIdx,
                containerColor = DeepSpaceBg,
                contentColor = SolarGold,
                indicator = { tabPositions ->
                    SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[tabIdx]),
                        color = SolarGold,
                    )
                },
            ) {
                Tab(
                    selected = tabIdx == 0,
                    onClick = { tabIdx = 0 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.ConfirmationNumber, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Redeem Voucher")
                        }
                    },
                    modifier = Modifier.testTag("vip_tab_voucher"),
                )
                Tab(
                    selected = tabIdx == 1,
                    onClick = { tabIdx = 1 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.ReceiptLong, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Pay Online R${generalSettings.vipPriceZar}")
                        }
                    },
                    modifier = Modifier.testTag("vip_tab_online"),
                )
            }

            if (tabIdx == 0) {
                OutlinedTextField(
                    value = voucherCode,
                    onValueChange = { voucherCode = it.uppercase() },
                    label = { Text("8-Character Cash Voucher Code") },
                    placeholder = { Text("e.g. VENDY9X2") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vip_voucher_input"),
                )
                voucherStatus?.let { (ok, msg) ->
                    Text(
                        text = msg,
                        color = if (ok) NeonCyan else ErrorCoral,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Button(
                    onClick = {
                        if (voucherBusy) return@Button
                        voucherBusy = true
                        scope.launch {
                            val res = onRedeemVoucher(voucherCode)
                            voucherBusy = false
                            voucherStatus = res.success to res.message
                            if (res.success) voucherCode = ""
                        }
                    },
                    enabled = !voucherBusy && voucherCode.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = DeepSpaceBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("vip_redeem_button"),
                ) {
                    if (voucherBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = DeepSpaceBg, strokeWidth = 2.dp)
                    } else {
                        Text("Activate VIP Pass Now", fontWeight = FontWeight.ExtraBold)
                    }
                }
            } else {
                OutlinedButton(
                    onClick = { openExternalUrl(context, generalSettings.paymentUrl) },
                    border = BorderStroke(1.dp, SolarGold),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, tint = SolarGold)
                    Spacer(Modifier.width(8.dp))
                    Text(generalSettings.paymentProviderLabel, color = SolarGold, fontWeight = FontWeight.Bold)
                }

                OutlinedTextField(
                    value = payRef,
                    onValueChange = { payRef = it },
                    label = { Text("Payment Reference / Receipt ID") },
                    placeholder = { Text("e.g. YOCO-847291 or Capitec ref") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = payNote,
                    onValueChange = { payNote = it },
                    label = { Text("Payment Note") },
                    placeholder = { Text("Account name or date paid") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                payStatus?.let { (ok, msg) ->
                    Text(
                        text = msg,
                        color = if (ok) NeonCyan else ErrorCoral,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Button(
                    onClick = {
                        if (payBusy) return@Button
                        payBusy = true
                        scope.launch {
                            val (ok, msg) = onSubmitPaymentProof(payRef, payNote)
                            payBusy = false
                            payStatus = ok to msg
                            if (ok) {
                                payRef = ""
                                payNote = ""
                            }
                        }
                    },
                    enabled = !payBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceBg),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text("Submit Proof of Payment", fontWeight = FontWeight.Bold)
                }

                if (myPaymentProofs.isNotEmpty()) {
                    Text("Recent Payment Submissions", style = MaterialTheme.typography.titleSmall, color = StarlightText)
                    myPaymentProofs.forEach { p ->
                        GlassCard(containerColor = DeepSpaceBg) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(p.reference, color = StarlightText, style = MaterialTheme.typography.titleSmall)
                                    Text(p.note, color = MutedSlate, style = MaterialTheme.typography.bodySmall)
                                }
                                Text(
                                    text = p.status.uppercase(),
                                    color = when (p.status) {
                                        "approved" -> NeonCyan
                                        "rejected" -> ErrorCoral
                                        else -> SolarGold
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}
