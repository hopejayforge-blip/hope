package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.VendyTab
import com.example.ui.components.CosmicBackground
import com.example.ui.components.OnboardingDialog
import com.example.ui.components.ProfileWalletSheet
import com.example.ui.components.StudyToolsSheet
import com.example.ui.components.TopHeader
import com.example.ui.components.VipUpgradeSheet
import com.example.ui.components.findActivity
import com.example.ui.screens.DailyIqScreen
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.OwnerAdminScreen
import com.example.ui.screens.PastPapersScreen
import com.example.ui.screens.StudentChatScreen
import com.example.ui.screens.VideoLessonsScreen
import com.example.ui.state.VendyViewModel
import com.example.ui.theme.CosmicCardBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StarlightText
import com.example.ui.theme.VendyTheme

class MainActivity : ComponentActivity() {

    private val viewModel: VendyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.handleBattleDeepLink(intent?.data)
        setContent {
            VendyTheme {
                VendyAppShell(vm = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleBattleDeepLink(intent.data)
    }
}

private fun tabIcon(tab: VendyTab, selected: Boolean): ImageVector = when (tab) {
    VendyTab.MARKETPLACE -> if (selected) Icons.Rounded.Storefront else Icons.Outlined.Storefront
    VendyTab.PAST_PAPERS -> if (selected) Icons.Rounded.Description else Icons.Outlined.Description
    VendyTab.VIDEO_LESSONS -> if (selected) Icons.Rounded.PlayCircle else Icons.Outlined.PlayCircle
    VendyTab.DAILY_IQ -> if (selected) Icons.Rounded.Psychology else Icons.Outlined.Psychology
    VendyTab.STUDENT_CHAT -> if (selected) Icons.Rounded.Forum else Icons.Outlined.Forum
}

@Composable
private fun VendyAppShell(vm: VendyViewModel) {
    val context = LocalContext.current
    val activityContext = remember(context) { context.findActivity() ?: context }

    val currentUser by vm.currentUser.collectAsStateWithLifecycle()
    val userProfile by vm.userProfile.collectAsStateWithLifecycle()
    val isOwnerAdmin by vm.isOwnerAdmin.collectAsStateWithLifecycle()
    val isVip by vm.isVip.collectAsStateWithLifecycle()
    val authBusy by vm.authBusy.collectAsStateWithLifecycle()
    val needsOnboarding by vm.needsOnboarding.collectAsStateWithLifecycle()

    val activeTab by vm.activeTab.collectAsStateWithLifecycle()
    val showOwnerAdmin by vm.showOwnerAdmin.collectAsStateWithLifecycle()
    val selectedGrade by vm.selectedGrade.collectAsStateWithLifecycle()
    val dataSaver by vm.dataSaver.collectAsStateWithLifecycle()

    val walletSheetOpen by vm.walletSheetOpen.collectAsStateWithLifecycle()
    val vipSheetOpen by vm.vipSheetOpen.collectAsStateWithLifecycle()
    val studyToolsOpen by vm.studyToolsOpen.collectAsStateWithLifecycle()

    val founderCount by vm.founderCount.collectAsStateWithLifecycle()
    val generalSettings by vm.generalSettings.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()
    val myPaymentProofs by vm.myPaymentProofs.collectAsStateWithLifecycle()
    val myListings by vm.myListings.collectAsStateWithLifecycle()
    val pendingReferrals by vm.pendingReferrals.collectAsStateWithLifecycle()

    val listings by vm.listings.collectAsStateWithLifecycle()
    val requests by vm.requests.collectAsStateWithLifecycle()
    val bookmarks by vm.bookmarks.collectAsStateWithLifecycle()
    val sellerRatings by vm.sellerRatings.collectAsStateWithLifecycle()
    val sellerRatingMap by vm.sellerRatingMap.collectAsStateWithLifecycle()
    val contactedSellerIds by vm.contactedSellerIds.collectAsStateWithLifecycle()
    val myMessages by vm.myMessages.collectAsStateWithLifecycle()

    val publishedPapers by vm.publishedPapers.collectAsStateWithLifecycle()
    val publishedVideos by vm.publishedVideos.collectAsStateWithLifecycle()
    val completedVideoIds by vm.completedVideoIds.collectAsStateWithLifecycle()

    val activeIqTests by vm.activeIqTests.collectAsStateWithLifecycle()
    val todayIqScore by vm.todayIqScore.collectAsStateWithLifecycle()
    val weeklyIqScores by vm.weeklyIqScores.collectAsStateWithLifecycle()
    val gradeWarsWeek by vm.gradeWarsWeek.collectAsStateWithLifecycle()
    val battleChallenge by vm.battleChallenge.collectAsStateWithLifecycle()

    // Admin collections (empty when not owner admin)
    val adminUsers by vm.adminUsers.collectAsStateWithLifecycle()
    val adminVouchers by vm.adminVouchers.collectAsStateWithLifecycle()
    val adminPaymentProofs by vm.adminPaymentProofs.collectAsStateWithLifecycle()
    val adminListings by vm.adminListings.collectAsStateWithLifecycle()
    val adminRequests by vm.adminRequests.collectAsStateWithLifecycle()
    val adminReports by vm.adminReports.collectAsStateWithLifecycle()
    val adminPapers by vm.adminPapers.collectAsStateWithLifecycle()
    val adminVideos by vm.adminVideos.collectAsStateWithLifecycle()
    val adminIqTests by vm.adminIqTests.collectAsStateWithLifecycle()
    val adminAds by vm.adminAds.collectAsStateWithLifecycle()
    val adminPolls by vm.adminPolls.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(vm) {
        vm.toastEvents.collect { event ->
            snackbarHostState.showSnackbar(
                message = event.message,
                actionLabel = if (event.isError) "Dismiss" else null,
                duration = SnackbarDuration.Short,
            )
        }
    }

    val isSignedIn = currentUser != null
    val bookmarkedListingIds = remember(bookmarks) { bookmarks.map { it.listingId } }

    Box(modifier = Modifier.fillMaxSize()) {
        CosmicBackground(dataSaver = dataSaver)

        if (showOwnerAdmin && isOwnerAdmin) {
            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = {
                    SnackbarHost(snackbarHostState) { data ->
                        VendySnackbar(message = data.visuals.message, isError = data.visuals.actionLabel != null)
                    }
                },
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    OwnerAdminScreen(
                        vm = vm,
                        isOwnerAdmin = isOwnerAdmin,
                        users = adminUsers,
                        vouchers = adminVouchers,
                        paymentProofs = adminPaymentProofs,
                        generalSettings = generalSettings,
                        listings = adminListings,
                        requests = adminRequests,
                        reports = adminReports,
                        papers = adminPapers,
                        videos = adminVideos,
                        iqTests = adminIqTests,
                        ads = adminAds,
                        polls = adminPolls,
                        onBack = { vm.closeOwnerAdmin() },
                        onSignOut = { vm.signOut() },
                    )
                }
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavRail) {
                        Surface(
                            color = DeepSpaceBg.copy(alpha = 0.90f),
                            border = BorderStroke(1.dp, CosmicCardBorder),
                            modifier = Modifier.fillMaxHeight(),
                        ) {
                            NavigationRail(
                                containerColor = Color.Transparent,
                                contentColor = StarlightText,
                                modifier = Modifier.statusBarsPadding().padding(vertical = 8.dp),
                            ) {
                                VendyTab.entries.forEach { tab ->
                                    val selected = activeTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { vm.selectTab(tab) },
                                        icon = {
                                            Icon(
                                                imageVector = tabIcon(tab, selected),
                                                contentDescription = tab.label,
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.label,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = DeepSpaceBg,
                                            selectedTextColor = NeonCyan,
                                            indicatorColor = NeonCyan,
                                            unselectedIconColor = MutedSlate,
                                            unselectedTextColor = MutedSlate,
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("nav_tab_${tab.route}"),
                                    )
                                }
                            }
                        }
                    }

                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets.navigationBars,
                        topBar = {
                            TopHeader(
                                profile = userProfile,
                                isSignedIn = isSignedIn,
                                isVip = isVip,
                                isOwnerAdmin = isOwnerAdmin,
                                selectedGrade = selectedGrade,
                                dataSaver = dataSaver,
                                notifications = notifications,
                                onSelectGrade = { vm.selectGrade(it) },
                                onToggleDataSaver = { vm.toggleDataSaver() },
                                onOpenWallet = { vm.openWalletSheet() },
                                onOpenVip = { vm.openVipSheet() },
                                onOpenOwnerAdmin = { vm.openOwnerAdmin() },
                                onMarkNotificationRead = { vm.markNotificationRead(it) },
                                onMarkAllNotificationsRead = { vm.markAllNotificationsRead() },
                            )
                        },
                        bottomBar = {
                            if (!useNavRail) {
                                Surface(
                                    color = DeepSpaceBg.copy(alpha = 0.94f),
                                    border = BorderStroke(1.dp, CosmicCardBorder),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    NavigationBar(
                                        containerColor = Color.Transparent,
                                        contentColor = StarlightText,
                                    ) {
                                        VendyTab.entries.forEach { tab ->
                                            val selected = activeTab == tab
                                            NavigationBarItem(
                                                selected = selected,
                                                onClick = { vm.selectTab(tab) },
                                                icon = {
                                                    Icon(
                                                        imageVector = tabIcon(tab, selected),
                                                        contentDescription = tab.label,
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = tab.label,
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                },
                                                colors = NavigationBarItemDefaults.colors(
                                                    selectedIconColor = DeepSpaceBg,
                                                    selectedTextColor = NeonCyan,
                                                    indicatorColor = NeonCyan,
                                                    unselectedIconColor = MutedSlate,
                                                    unselectedTextColor = MutedSlate,
                                                ),
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("nav_tab_${tab.route}"),
                                            )
                                        }
                                    }
                                }
                            }
                        },
                        floatingActionButton = {
                            if (activeTab == VendyTab.PAST_PAPERS || activeTab == VendyTab.VIDEO_LESSONS) {
                                FloatingActionButton(
                                    onClick = { vm.openStudyTools() },
                                    containerColor = ElectricViolet,
                                    contentColor = Color.White,
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .size(56.dp)
                                        .testTag("study_tools_fab"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Calculate,
                                        contentDescription = "Open Study Calculator & Formula Sheet",
                                    )
                                }
                            }
                        },
                        snackbarHost = {
                            SnackbarHost(snackbarHostState) { data ->
                                VendySnackbar(
                                    message = data.visuals.message,
                                    isError = data.visuals.actionLabel != null,
                                )
                            }
                        },
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 960.dp),
                            ) {
                                when (activeTab) {
                                    VendyTab.MARKETPLACE -> MarketplaceScreen(
                                        vm = vm,
                                        listings = listings,
                                        requests = requests,
                                        bookmarks = bookmarkedListingIds,
                                        ratingMap = sellerRatingMap,
                                        allRatings = sellerRatings,
                                        contactedSellerIds = contactedSellerIds,
                                        myMessages = myMessages,
                                        selectedGrade = selectedGrade,
                                        dataSaver = dataSaver,
                                        isSignedIn = isSignedIn,
                                        currentUid = currentUser?.uid,
                                        isVip = isVip,
                                        onOpenWallet = { vm.openWalletSheet() },
                                        onOpenVip = { vm.openVipSheet() },
                                    )
                                    VendyTab.PAST_PAPERS -> PastPapersScreen(
                                        vm = vm,
                                        papers = publishedPapers,
                                        selectedGrade = selectedGrade,
                                        dataSaver = dataSaver,
                                        isVip = isVip,
                                        onOpenVip = { vm.openVipSheet() },
                                    )
                                    VendyTab.VIDEO_LESSONS -> VideoLessonsScreen(
                                        vm = vm,
                                        videos = publishedVideos,
                                        completedVideoIds = completedVideoIds,
                                        profile = userProfile,
                                        selectedGrade = selectedGrade,
                                        dataSaver = dataSaver,
                                        isVip = isVip,
                                        isSignedIn = isSignedIn,
                                        onOpenWallet = { vm.openWalletSheet() },
                                        onOpenVip = { vm.openVipSheet() },
                                    )
                                    VendyTab.DAILY_IQ -> DailyIqScreen(
                                        vm = vm,
                                        activeTests = activeIqTests,
                                        todayScore = todayIqScore,
                                        weeklyScores = weeklyIqScores,
                                        gradeWars = gradeWarsWeek,
                                        battleChallenge = battleChallenge,
                                        profile = userProfile,
                                        selectedGrade = selectedGrade,
                                        dataSaver = dataSaver,
                                        isSignedIn = isSignedIn,
                                        isVip = isVip,
                                        isOwnerAdmin = isOwnerAdmin,
                                        pendingReferrals = pendingReferrals,
                                        onOpenWallet = { vm.openWalletSheet() },
                                        onOpenVip = { vm.openVipSheet() },
                                    )
                                    VendyTab.STUDENT_CHAT -> StudentChatScreen(
                                        selectedGrade = selectedGrade,
                                        onNotifyLaunch = { vm.notifyStudentChatLaunch() },
                                        onBrowseMarket = { vm.selectTab(VendyTab.MARKETPLACE) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Modals & Bottom Sheets
        if (needsOnboarding && isSignedIn) {
            OnboardingDialog(
                initialUsername = currentUser?.displayName?.take(40).orEmpty(),
                initialGrade = selectedGrade,
                onComplete = { username, grade, referralCode ->
                    vm.completeOnboarding(username, grade, referralCode)
                },
                onSignOut = { vm.signOut() },
            )
        }

        if (walletSheetOpen) {
            ProfileWalletSheet(
                isSignedIn = isSignedIn,
                authBusy = authBusy,
                profile = userProfile,
                isVip = isVip,
                selectedGrade = selectedGrade,
                dataSaver = dataSaver,
                pendingReferrals = pendingReferrals,
                myListings = myListings,
                onDismiss = { vm.closeWalletSheet() },
                onSignInClick = { vm.signInWithGoogle(activityContext) },
                onSignOutClick = { vm.signOut() },
                onOpenVip = {
                    vm.closeWalletSheet()
                    vm.openVipSheet()
                },
                onSelectGrade = { vm.selectGrade(it) },
                onToggleDataSaver = { vm.toggleDataSaver() },
                onDailyCheckIn = {
                    val res = vm.claimDailyCheckIn()
                    if (res != null && res.awarded > 0L) {
                        vm.emitToast("Daily check-in claimed! +${res.awarded} VP (${res.streak}-day streak)")
                        true
                    } else {
                        false
                    }
                },
                onClaimReferralBonus = {
                    val res = vm.claimReferralBonus()
                    if (res != null && res.claimedCount > 0) {
                        vm.emitToast("Claimed +${res.vpAwarded} VP & +${res.claimedCount} IQ Credit!")
                        true
                    } else {
                        false
                    }
                },
                onUpdateListingStatus = { id, status -> vm.updateListingStatus(id, status) },
                onEmitToast = { vm.emitToast(it) },
            )
        }

        if (vipSheetOpen) {
            VipUpgradeSheet(
                isSignedIn = isSignedIn,
                isVip = isVip,
                profile = userProfile,
                founderCount = founderCount,
                generalSettings = generalSettings,
                myPaymentProofs = myPaymentProofs,
                onDismiss = { vm.closeVipSheet() },
                onSignInClick = {
                    vm.closeVipSheet()
                    vm.signInWithGoogle(activityContext)
                },
                onRedeemVoucher = { code -> vm.redeemCashVoucher(code) },
                onSubmitPaymentProof = { ref, note -> vm.submitPaymentProof(ref, note) },
            )
        }

        if (studyToolsOpen) {
            StudyToolsSheet(
                onDismiss = { vm.closeStudyTools() },
            )
        }
    }
}

@Composable
private fun VendySnackbar(
    message: String,
    isError: Boolean,
) {
    Snackbar(
        containerColor = if (isError) ErrorCoral.copy(alpha = 0.94f) else CosmicSurface,
        contentColor = if (isError) Color.White else NeonCyan,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
