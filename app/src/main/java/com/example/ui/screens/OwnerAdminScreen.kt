package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CampusAd
import com.example.data.model.GRADE_OPTIONS
import com.example.data.model.GeneralSettings
import com.example.data.model.IqTest
import com.example.data.model.MarketplaceListing
import com.example.data.model.MarketplaceRequest
import com.example.data.model.PastPaper
import com.example.data.model.SafetyReport
import com.example.data.model.StudentPoll
import com.example.data.model.UserProfile
import com.example.data.model.VideoLesson
import com.example.data.model.VipPaymentProof
import com.example.data.model.VoucherItem
import com.example.data.model.formatCurrency
import com.example.data.model.formatExpiryDate
import com.example.data.model.formatZar
import com.example.ui.components.AdminDailyIqSection
import com.example.ui.components.AdminPastPapersSection
import com.example.ui.components.AdminVideoLessonsSection
import com.example.ui.components.GlassCard
import com.example.ui.components.copyTextToClipboard
import com.example.ui.state.VendyViewModel
import com.example.ui.theme.CosmicCardBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightText
import kotlinx.coroutines.launch

private val ADMIN_TABS = listOf(
    "Vouchers",
    "Billing",
    "Users",
    "Marketplace",
    "Past Papers",
    "Video Lessons",
    "Daily IQ",
    "Engagement",
)

@Composable
fun OwnerAdminScreen(
    vm: VendyViewModel,
    isOwnerAdmin: Boolean,
    users: List<UserProfile>,
    vouchers: List<VoucherItem>,
    paymentProofs: List<VipPaymentProof>,
    generalSettings: GeneralSettings,
    listings: List<MarketplaceListing>,
    requests: List<MarketplaceRequest>,
    reports: List<SafetyReport>,
    papers: List<PastPaper>,
    videos: List<VideoLesson>,
    iqTests: List<IqTest>,
    ads: List<CampusAd>,
    polls: List<StudentPoll>,
    onBack: () -> Unit,
    onSignOut: () -> Unit,
) {
    BackHandler(onBack = onBack)

    // Strict defense-in-depth owner guard
    if (!isOwnerAdmin) {
        Box(modifier = Modifier.fillMaxSize().background(DeepSpaceBg))
        return
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var activeTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Owner Header Bar
        Surface(
            color = CosmicSurface.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back to Vendy", tint = StarlightText)
                        }
                        Icon(Icons.Rounded.AdminPanelSettings, null, tint = SolarGold)
                        Column {
                            Text("Owner Control Center", style = MaterialTheme.typography.titleLarge, color = SolarGold)
                            Text("shudufh12@gmail.com Verified", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                        }
                    }
                    IconButton(onClick = onSignOut) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, "Sign Out", tint = ErrorCoral)
                    }
                }

                // KPI Strip
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AdminKpiPill("Users", users.size.toString(), NeonCyan)
                    AdminKpiPill("Pending R34", paymentProofs.count { it.status == "pending" }.toString(), SolarGold)
                    AdminKpiPill("Unused Vouchers", vouchers.count { !it.used }.toString(), ElectricViolet)
                    AdminKpiPill("Active IQ", iqTests.count { it.active }.toString(), NeonCyan)
                    AdminKpiPill("Open Reports", reports.count { it.status == "open" }.toString(), ErrorCoral)
                }

                // Scrollable 8-Tab Selector
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ADMIN_TABS.forEachIndexed { idx, label ->
                        FilterChip(
                            selected = activeTab == idx,
                            onClick = { activeTab = idx },
                            label = { Text(label, fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                            modifier = Modifier.testTag("admin_tab_${label.lowercase().replace(" ", "_")}"),
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                when (activeTab) {
                    0 -> AdminVouchersTab(vm, vouchers, onCopy = { label, text ->
                        copyTextToClipboard(context, label, text)
                        vm.emitToast("Copied $label")
                    })
                    1 -> AdminBillingTab(vm, generalSettings, paymentProofs)
                    2 -> AdminUsersTab(vm, users)
                    3 -> AdminMarketplaceTab(vm, reports, listings, requests)
                    4 -> AdminPastPapersSection(vm, papers)
                    5 -> AdminVideoLessonsSection(vm, videos)
                    6 -> AdminDailyIqSection(vm, iqTests)
                    7 -> AdminEngagementTab(vm, ads, polls)
                }
            }
        }
    }
}

@Composable
private fun AdminKpiPill(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DeepSpaceBg,
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
    ) {
        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(value, color = color, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.ExtraBold)
            Text(label, color = MutedSlate, fontSize = 11.sp)
        }
    }
}

@Composable
private fun AdminVouchersTab(
    vm: VendyViewModel,
    vouchers: List<VoucherItem>,
    onCopy: (String, String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var customCode by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("all") }
    var busy by remember { mutableStateOf(false) }

    val filtered = vouchers.filter {
        filter == "all" || (filter == "unused" && !it.used) || (filter == "used" && it.used)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassCard(borderColor = SolarGold.copy(alpha = 0.45f)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Cash VIP Voucher Generator (R34 / 30d)", style = MaterialTheme.typography.titleMedium, color = SolarGold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = customCode,
                        onValueChange = { customCode = it.uppercase() },
                        label = { Text("Custom Code (optional)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = {
                            if (busy) return@Button
                            busy = true
                            scope.launch {
                                val res = vm.adminCreateVoucher(customCode.ifBlank { null })
                                busy = false
                                if (res != null) customCode = ""
                            }
                        },
                        enabled = !busy,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceBg),
                        modifier = Modifier.height(56.dp),
                    ) { Text("Create 1", fontWeight = FontWeight.Bold) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (busy) return@Button
                            busy = true
                            scope.launch {
                                vm.adminCreateBulkVouchers()
                                busy = false
                            }
                        },
                        enabled = !busy,
                        colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = DeepSpaceBg),
                        modifier = Modifier.weight(1f),
                    ) { Text("Generate 10 Bulk", fontWeight = FontWeight.Bold) }
                    OutlinedButton(
                        onClick = {
                            val unusedList = vouchers.filter { !it.used }.joinToString("\n") { it.code }
                            if (unusedList.isNotBlank()) onCopy("unused vouchers", unusedList)
                        },
                        modifier = Modifier.weight(1f),
                    ) { Text("Copy Unused") }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("all" to "All (${vouchers.size})", "unused" to "Unused", "used" to "Used").forEach { (k, label) ->
                FilterChip(selected = filter == k, onClick = { filter = k }, label = { Text(label) })
            }
        }

        filtered.forEach { v ->
            GlassCard(containerColor = DeepSpaceBg) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(v.code, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.ExtraBold, color = if (v.used) MutedSlate else NeonCyan)
                        Text(if (v.used) "Redeemed by ${v.usedBy ?: "student"}" else "${v.days} days • Ready", color = MutedSlate, style = MaterialTheme.typography.bodySmall)
                    }
                    Row {
                        IconButton(onClick = { onCopy("code ${v.code}", v.code) }) { Icon(Icons.Rounded.ContentCopy, "Copy", tint = StarlightText) }
                        IconButton(onClick = { vm.adminDeleteVoucher(v.code) }) { Icon(Icons.Rounded.Delete, "Delete", tint = ErrorCoral) }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminBillingTab(
    vm: VendyViewModel,
    settings: GeneralSettings,
    proofs: List<VipPaymentProof>,
) {
    val scope = rememberCoroutineScope()
    var payUrl by remember(settings.paymentUrl) { mutableStateOf(settings.paymentUrl) }
    var payLabel by remember(settings.paymentProviderLabel) { mutableStateOf(settings.paymentProviderLabel) }
    var filter by remember { mutableStateOf("pending") }

    val filteredProofs = proofs.filter { filter == "all" || it.status == "pending" }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassCard(borderColor = NeonCyan.copy(alpha = 0.45f)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Payment Link Configuration", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                OutlinedTextField(value = payUrl, onValueChange = { payUrl = it }, label = { Text("Yoco / PayFast URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = payLabel, onValueChange = { payLabel = it }, label = { Text("Button Label") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = { scope.launch { vm.adminUpdatePaymentSettings(payUrl, payLabel) } },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceBg),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Save Payment Settings", fontWeight = FontWeight.Bold) }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = filter == "pending", onClick = { filter = "pending" }, label = { Text("Pending (${proofs.count { it.status == "pending" }})") })
            FilterChip(selected = filter == "all", onClick = { filter = "all" }, label = { Text("All (${proofs.size})") })
        }

        filteredProofs.forEach { p ->
            GlassCard(containerColor = DeepSpaceBg) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${p.username} (${p.email})", color = StarlightText, style = MaterialTheme.typography.titleSmall)
                        Text(p.status.uppercase(), color = SolarGold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                    Text("Ref: ${p.reference} • Note: ${p.note}", color = MutedSlate, style = MaterialTheme.typography.bodySmall)
                    if (p.status == "pending") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { vm.adminReviewPayment(p, true) },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceBg),
                                modifier = Modifier.weight(1f),
                            ) { Text("Approve +30d VIP", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                            OutlinedButton(
                                onClick = { vm.adminReviewPayment(p, false) },
                                border = BorderStroke(1.dp, ErrorCoral),
                                modifier = Modifier.weight(1f),
                            ) { Text("Reject", color = ErrorCoral, fontSize = 12.sp) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUsersTab(
    vm: VendyViewModel,
    users: List<UserProfile>,
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(users, search) {
        val q = search.trim().lowercase()
        users.filter {
            q.isEmpty() || it.username.lowercase().contains(q) || it.email.lowercase().contains(q)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search users by name or email...") },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = MutedSlate) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        filtered.forEach { u ->
            var vpDraft by remember(u.uid) { mutableStateOf("50") }
            var zarDraft by remember(u.uid, u.earningsZar) { mutableStateOf(u.earningsZar.toString()) }
            GlassCard(containerColor = DeepSpaceBg) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${u.username} (${u.grade})", color = StarlightText, style = MaterialTheme.typography.titleSmall)
                            Text(u.email, color = MutedSlate, style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "VP: ${u.vpBalance} • ${formatZar(u.earningsZar)} • VIP: ${if (u.isVip) formatExpiryDate(u.vipExpiresAt) else "Free"}${if (u.isBanned) " • BANNED" else ""}",
                                color = NeonCyan,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(onClick = { vm.adminExtendVip(u, 30) }, colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = DeepSpaceBg)) {
                            Text("+30d VIP", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        if (u.isVip && u.role != "admin") {
                            OutlinedButton(onClick = { vm.adminRevokeVip(u) }) { Text("Revoke", fontSize = 11.sp) }
                        }
                        if (u.role != "admin") {
                            OutlinedButton(
                                onClick = { vm.adminToggleBan(u) },
                                border = BorderStroke(1.dp, if (u.isBanned) NeonCyan else ErrorCoral),
                            ) {
                                Text(if (u.isBanned) "Unban" else "Ban", color = if (u.isBanned) NeonCyan else ErrorCoral, fontSize = 11.sp)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = vpDraft,
                            onValueChange = { vpDraft = it },
                            label = { Text("Gift VP") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        Button(onClick = { vm.adminGiftVp(u, vpDraft.toLongOrNull() ?: 50L) }) { Text("Gift") }
                        OutlinedTextField(
                            value = zarDraft,
                            onValueChange = { zarDraft = it },
                            label = { Text("ZAR") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        Button(onClick = { vm.adminSetEarnings(u, zarDraft.toDoubleOrNull() ?: 0.0) }) { Text("Set") }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMarketplaceTab(
    vm: VendyViewModel,
    reports: List<SafetyReport>,
    listings: List<MarketplaceListing>,
    requests: List<MarketplaceRequest>,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Safety Reports (${reports.count { it.status == "open" }} open)", style = MaterialTheme.typography.titleMedium, color = ErrorCoral)
        if (reports.isEmpty()) {
            Text("No safety reports filed.", color = MutedSlate, style = MaterialTheme.typography.bodySmall)
        } else {
            reports.forEach { r ->
                GlassCard(borderColor = ErrorCoral.copy(alpha = 0.45f), containerColor = DeepSpaceBg) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${r.targetType.uppercase()}: ${r.targetTitle} (${r.status})", color = StarlightText, style = MaterialTheme.typography.titleSmall)
                        Text("Reason: ${r.reason} • By: ${r.reporterName}", color = MutedSlate, style = MaterialTheme.typography.bodySmall)
                        if (r.details.isNotBlank()) Text(r.details, color = StarlightText, style = MaterialTheme.typography.bodySmall)
                        if (r.status == "open") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { vm.adminReviewReport(r, true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ErrorCoral, contentColor = DeepSpaceBg),
                                    modifier = Modifier.weight(1f),
                                ) { Text("Delete & Resolve", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                                OutlinedButton(
                                    onClick = { vm.adminReviewReport(r, false) },
                                    modifier = Modifier.weight(1f),
                                ) { Text("Dismiss", fontSize = 12.sp) }
                            }
                        }
                    }
                }
            }
        }

        Text("Live Listings (${listings.size})", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
        listings.forEach { item ->
            GlassCard(containerColor = DeepSpaceBg) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, color = StarlightText, style = MaterialTheme.typography.titleSmall)
                        Text("${item.sellerName} • ${formatCurrency(item.priceCents)} • ${item.status}", color = MutedSlate, style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { vm.adminDeleteListing(item.id) }) { Icon(Icons.Rounded.Delete, "Remove Listing", tint = ErrorCoral) }
                }
            }
        }

        Text("Looking For Requests (${requests.size})", style = MaterialTheme.typography.titleMedium, color = ElectricViolet)
        requests.forEach { req ->
            GlassCard(containerColor = DeepSpaceBg) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(req.title, color = StarlightText, style = MaterialTheme.typography.titleSmall)
                        Text("${req.buyerName} • ${formatCurrency(req.budgetCents)}", color = MutedSlate, style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { vm.adminDeleteRequest(req.id) }) { Icon(Icons.Rounded.Delete, "Remove Request", tint = ErrorCoral) }
                }
            }
        }
    }
}

@Composable
private fun AdminEngagementTab(
    vm: VendyViewModel,
    ads: List<CampusAd>,
    polls: List<StudentPoll>,
) {
    val scope = rememberCoroutineScope()
    var adTitle by remember { mutableStateOf("") }
    var adBody by remember { mutableStateOf("") }
    var adCta by remember { mutableStateOf("Learn More") }
    var adUrl by remember { mutableStateOf("") }
    var adPlace by remember { mutableStateOf("marketplace") }

    var pollQuestion by remember { mutableStateOf("") }
    var pollOpt1 by remember { mutableStateOf("") }
    var pollOpt2 by remember { mutableStateOf("") }
    var pollGrade by remember { mutableStateOf("All Grades") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassCard(borderColor = NeonCyan.copy(alpha = 0.45f)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Create Campus Ad", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                OutlinedTextField(value = adTitle, onValueChange = { adTitle = it }, label = { Text("Ad Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = adBody, onValueChange = { adBody = it }, label = { Text("Ad Body") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = adCta, onValueChange = { adCta = it }, label = { Text("CTA Label") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = adUrl, onValueChange = { adUrl = it }, label = { Text("Target URL (https://...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("marketplace", "study_hub", "banner").forEach { p ->
                        FilterChip(selected = adPlace == p, onClick = { adPlace = p }, label = { Text(p, fontSize = 11.sp) })
                    }
                }
                Button(
                    onClick = {
                        scope.launch {
                            if (vm.adminCreateAd(adTitle, adBody, adCta, adUrl, adPlace)) {
                                adTitle = ""; adBody = ""; adUrl = ""
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceBg),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Publish Ad", fontWeight = FontWeight.Bold) }
            }
        }

        ads.forEach { a ->
            GlassCard(containerColor = DeepSpaceBg) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(a.title, color = StarlightText, style = MaterialTheme.typography.titleSmall)
                        Text("${a.placement} • ${a.targetUrl}", color = MutedSlate, style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { vm.adminDeleteAd(a.id) }) { Icon(Icons.Rounded.Delete, "Delete Ad", tint = ErrorCoral) }
                }
            }
        }

        GlassCard(borderColor = ElectricViolet.copy(alpha = 0.45f)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Create Student Poll", style = MaterialTheme.typography.titleMedium, color = ElectricViolet)
                OutlinedTextField(value = pollQuestion, onValueChange = { pollQuestion = it }, label = { Text("Poll Question") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = pollOpt1, onValueChange = { pollOpt1 = it }, label = { Text("Option 1") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = pollOpt2, onValueChange = { pollOpt2 = it }, label = { Text("Option 2") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GRADE_OPTIONS.forEach { g -> FilterChip(selected = pollGrade == g, onClick = { pollGrade = g }, label = { Text(g, fontSize = 11.sp) }) }
                }
                Button(
                    onClick = {
                        scope.launch {
                            if (vm.adminCreatePoll(pollQuestion, listOf(pollOpt1, pollOpt2), pollGrade)) {
                                pollQuestion = ""; pollOpt1 = ""; pollOpt2 = ""
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet, contentColor = StarlightText),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Publish Poll", fontWeight = FontWeight.Bold) }
            }
        }

        polls.forEach { p ->
            GlassCard(containerColor = DeepSpaceBg) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(p.question, color = StarlightText, style = MaterialTheme.typography.titleSmall)
                        Text("${p.grade} • ${p.options.joinToString(" / ")}", color = MutedSlate, style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { vm.adminDeletePoll(p.id) }) { Icon(Icons.Rounded.Delete, "Delete Poll", tint = ErrorCoral) }
                }
            }
        }
    }
}
