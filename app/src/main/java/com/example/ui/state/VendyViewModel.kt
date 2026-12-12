package com.example.ui.state

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.AuthRepository
import com.example.data.firebase.CheckInResult
import com.example.data.firebase.GoogleSignInOutcome
import com.example.data.firebase.OperationType
import com.example.data.firebase.ReferralClaimResult
import com.example.data.firebase.SpinResult
import com.example.data.firebase.SubmitIqScoreResult
import com.example.data.firebase.VendyAdminRepository
import com.example.data.firebase.VendyMarketplaceRepository
import com.example.data.firebase.VendyUserRepository
import com.example.data.firebase.logFirestoreWarning
import com.example.data.model.BattleChallengeParams
import com.example.data.model.BookmarkItem
import com.example.data.model.CampusAd
import com.example.data.model.GRADE_OPTIONS
import com.example.data.model.GeneralSettings
import com.example.data.model.GradeWarsWeek
import com.example.data.model.IqScore
import com.example.data.model.IqTest
import com.example.data.model.MarketplaceListing
import com.example.data.model.MarketplaceMessage
import com.example.data.model.MarketplaceRequest
import com.example.data.model.NotificationItem
import com.example.data.model.PastPaper
import com.example.data.model.QuizQuestion
import com.example.data.model.SafetyReport
import com.example.data.model.SellerRating
import com.example.data.model.SellerRatingStats
import com.example.data.model.StudentPoll
import com.example.data.model.UserProfile
import com.example.data.model.VendyTab
import com.example.data.model.VideoLesson
import com.example.data.model.VipPaymentProof
import com.example.data.model.VoucherItem
import com.example.data.model.getTodayIsoDate
import com.example.data.model.getWeekMondayIsoDate
import com.example.data.model.isOwnerEmail
import com.example.data.model.isVipActive
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ToastEvent(
    val message: String,
    val isError: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class VendyViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("vendy_prefs", Context.MODE_PRIVATE)
    private val authRepository = AuthRepository(application)
    private val userRepository = VendyUserRepository(application)
    private val marketplaceRepository = VendyMarketplaceRepository(application)
    private val adminRepository = VendyAdminRepository(application)
    private val firebaseAuth = FirebaseAuth.getInstance()

    private val _currentUser = MutableStateFlow(firebaseAuth.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _authReady = MutableStateFlow(true)
    val authReady: StateFlow<Boolean> = _authReady.asStateFlow()

    private val _authBusy = MutableStateFlow(false)
    val authBusy: StateFlow<Boolean> = _authBusy.asStateFlow()

    private val _needsOnboarding = MutableStateFlow(false)
    val needsOnboarding: StateFlow<Boolean> = _needsOnboarding.asStateFlow()

    private val _activeTab = MutableStateFlow(VendyTab.MARKETPLACE)
    val activeTab: StateFlow<VendyTab> = _activeTab.asStateFlow()

    private val _showOwnerAdmin = MutableStateFlow(false)
    val showOwnerAdmin: StateFlow<Boolean> = _showOwnerAdmin.asStateFlow()

    private val _selectedGrade = MutableStateFlow(
        prefs.getString("vendy_grade", "All Grades")
            ?.takeIf { it in GRADE_OPTIONS } ?: "All Grades"
    )
    val selectedGrade: StateFlow<String> = _selectedGrade.asStateFlow()

    private val _dataSaver = MutableStateFlow(prefs.getBoolean("vendy_data_saver", false))
    val dataSaver: StateFlow<Boolean> = _dataSaver.asStateFlow()

    private val _battleChallenge = MutableStateFlow<BattleChallengeParams?>(null)
    val battleChallenge: StateFlow<BattleChallengeParams?> = _battleChallenge.asStateFlow()

    private val _selectedIqTestId = MutableStateFlow<String?>(null)
    val selectedIqTestId: StateFlow<String?> = _selectedIqTestId.asStateFlow()

    private val _walletSheetOpen = MutableStateFlow(false)
    val walletSheetOpen: StateFlow<Boolean> = _walletSheetOpen.asStateFlow()

    private val _vipSheetOpen = MutableStateFlow(false)
    val vipSheetOpen: StateFlow<Boolean> = _vipSheetOpen.asStateFlow()

    private val _studyToolsOpen = MutableStateFlow(false)
    val studyToolsOpen: StateFlow<Boolean> = _studyToolsOpen.asStateFlow()

    private val _toastEvents = MutableSharedFlow<ToastEvent>(extraBufferCapacity = 16)
    val toastEvents = _toastEvents.asSharedFlow()

    private val weekKey: String get() = getWeekMondayIsoDate()

    // Public global & catalog streams
    val founderCount: StateFlow<Int> = userRepository.observeFounderCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val generalSettings: StateFlow<GeneralSettings> = userRepository.observeGeneralSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GeneralSettings())

    val listings: StateFlow<List<MarketplaceListing>> = marketplaceRepository.observeListings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val requests: StateFlow<List<MarketplaceRequest>> = marketplaceRepository.observeRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sellerRatings: StateFlow<List<SellerRating>> = marketplaceRepository.observeSellerRatings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sellerRatingMap: StateFlow<Map<String, SellerRatingStats>> = sellerRatings
        .map { list ->
            list.groupBy { it.sellerId }.mapValues { (_, items) ->
                val avg = items.map { it.rating }.average()
                SellerRatingStats(average = avg, count = items.size)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val publishedPapers: StateFlow<List<PastPaper>> = marketplaceRepository.observePublishedPapers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val publishedVideos: StateFlow<List<VideoLesson>> = marketplaceRepository.observePublishedVideos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeIqTests: StateFlow<List<IqTest>> = marketplaceRepository.observeActiveIqTests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weeklyIqScores: StateFlow<List<IqScore>> = marketplaceRepository.observeWeeklyIqScores(weekKey)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gradeWarsWeek: StateFlow<GradeWarsWeek> = marketplaceRepository.observeGradeWars(weekKey)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GradeWarsWeek(weekKey = weekKey))

    // User-scoped reactive streams (strictly keyed on uid)
    private val uidFlow = _currentUser.map { it?.uid.orEmpty() }.distinctUntilChanged()

    val userProfile: StateFlow<UserProfile?> = uidFlow.flatMapLatest { uid ->
        if (uid.isBlank()) flowOf(null) else userRepository.observeUserProfile(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val isOwnerAdmin: StateFlow<Boolean> = combine(_currentUser, userProfile) { user, profile ->
        user != null &&
            isOwnerEmail(user.email, user.isEmailVerified) &&
            profile?.role == "admin"
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val isVip: StateFlow<Boolean> = combine(userProfile, isOwnerAdmin) { profile, owner ->
        owner || isVipActive(profile)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val notifications: StateFlow<List<NotificationItem>> = uidFlow.flatMapLatest { uid ->
        if (uid.isBlank()) flowOf(emptyList()) else userRepository.observeNotifications(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myPaymentProofs: StateFlow<List<VipPaymentProof>> = uidFlow.flatMapLatest { uid ->
        if (uid.isBlank()) flowOf(emptyList()) else userRepository.observeMyPaymentProofs(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val completedVideoIds: StateFlow<List<String>> = uidFlow.flatMapLatest { uid ->
        if (uid.isBlank()) flowOf(emptyList()) else userRepository.observeCompletedVideoIds(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myListings: StateFlow<List<MarketplaceListing>> = uidFlow.flatMapLatest { uid ->
        if (uid.isBlank()) flowOf(emptyList()) else marketplaceRepository.observeMyListings(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<BookmarkItem>> = uidFlow.flatMapLatest { uid ->
        if (uid.isBlank()) flowOf(emptyList()) else marketplaceRepository.observeBookmarks(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myMessages: StateFlow<List<MarketplaceMessage>> = uidFlow.flatMapLatest { uid ->
        if (uid.isBlank()) flowOf(emptyList()) else marketplaceRepository.observeMyMessages(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contactedSellerIds: StateFlow<Set<String>> = uidFlow.flatMapLatest { uid ->
        if (uid.isBlank()) flowOf(emptySet()) else marketplaceRepository.observeContactedSellerIds(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val pendingReferrals: StateFlow<Int> = userProfile.flatMapLatest { profile ->
        val code = profile?.referralCode.orEmpty()
        if (code.isBlank()) flowOf(0)
        else userRepository.observePendingReferrals(code, profile?.claimedReferralCount ?: 0L)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val todayIqScore: StateFlow<IqScore?> = combine(_selectedIqTestId, uidFlow) { testId, uid ->
        testId to uid
    }.flatMapLatest { (testId, uid) ->
        if (testId.isNullOrBlank() || uid.isBlank()) flowOf(null)
        else marketplaceRepository.observeTodayIqScore(testId, uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Strict Owner-Admin only streams
    val adminUsers: StateFlow<List<UserProfile>> = isOwnerAdmin.flatMapLatest { admin ->
        if (!admin) flowOf(emptyList()) else adminRepository.observeAdminUsers()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminPaymentProofs: StateFlow<List<VipPaymentProof>> = isOwnerAdmin.flatMapLatest { admin ->
        if (!admin) flowOf(emptyList()) else adminRepository.observeAdminPaymentProofs()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminVouchers: StateFlow<List<VoucherItem>> = isOwnerAdmin.flatMapLatest { admin ->
        if (!admin) flowOf(emptyList()) else adminRepository.observeAdminVouchers()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminPapers: StateFlow<List<PastPaper>> = isOwnerAdmin.flatMapLatest { admin ->
        if (!admin) flowOf(emptyList()) else adminRepository.observeAdminPapers()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminVideos: StateFlow<List<VideoLesson>> = isOwnerAdmin.flatMapLatest { admin ->
        if (!admin) flowOf(emptyList()) else adminRepository.observeAdminVideos()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminIqTests: StateFlow<List<IqTest>> = isOwnerAdmin.flatMapLatest { admin ->
        if (!admin) flowOf(emptyList()) else adminRepository.observeAdminIqTests()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminAds: StateFlow<List<CampusAd>> = isOwnerAdmin.flatMapLatest { admin ->
        if (!admin) flowOf(emptyList()) else adminRepository.observeAdminAds()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminPolls: StateFlow<List<StudentPoll>> = isOwnerAdmin.flatMapLatest { admin ->
        if (!admin) flowOf(emptyList()) else adminRepository.observeAdminPolls()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminListings: StateFlow<List<MarketplaceListing>> = isOwnerAdmin.flatMapLatest { admin ->
        if (!admin) flowOf(emptyList()) else adminRepository.observeAdminListings()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminRequests: StateFlow<List<MarketplaceRequest>> = isOwnerAdmin.flatMapLatest { admin ->
        if (!admin) flowOf(emptyList()) else adminRepository.observeAdminRequests()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminReports: StateFlow<List<SafetyReport>> = isOwnerAdmin.flatMapLatest { admin ->
        if (!admin) flowOf(emptyList()) else adminRepository.observeAdminReports()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val authListener = FirebaseAuth.AuthStateListener { auth ->
        val user = auth.currentUser
        _currentUser.value = user
        if (user == null) {
            _needsOnboarding.value = false
            _showOwnerAdmin.value = false
        } else {
            syncSignedInAccount(user)
        }
    }

    init {
        firebaseAuth.addAuthStateListener(authListener)
        firebaseAuth.currentUser?.let { syncSignedInAccount(it) }

        // Auto-sync user housekeeping & saved grade when profile loads
        viewModelScope.launch {
            userProfile.collect { profile ->
                val user = _currentUser.value ?: return@collect
                if (profile != null) {
                    if (profile.grade in GRADE_OPTIONS && _selectedGrade.value != profile.grade) {
                        _selectedGrade.value = profile.grade
                        prefs.edit().putString("vendy_grade", profile.grade).apply()
                    }
                    if (profile.referralCode.isNotBlank()) {
                        userRepository.ensureReferralDocExists(user.uid, profile.referralCode)
                    }
                    userRepository.autoClearExpiredVipIfNeeded(user.uid, profile)
                    userRepository.autoResetWeeklyVideosIfNeeded(user.uid, profile)
                }
            }
        }
    }

    override fun onCleared() {
        firebaseAuth.removeAuthStateListener(authListener)
        super.onCleared()
    }

    private fun syncSignedInAccount(user: FirebaseUser) {
        viewModelScope.launch {
            try {
                val needsOnb = userRepository.syncSignedInUser(user, _selectedGrade.value)
                _needsOnboarding.value = needsOnb
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logFirestoreWarning(e, OperationType.GET, "users/${user.uid}")
            }
        }
    }

    fun emitToast(message: String, isError: Boolean = false) {
        _toastEvents.tryEmit(ToastEvent(message, isError))
    }

    fun selectTab(tab: VendyTab) {
        _activeTab.value = tab
    }

    fun openOwnerAdmin() {
        if (isOwnerAdmin.value) {
            _showOwnerAdmin.value = true
        } else {
            emitToast("Owner admin access is restricted.", isError = true)
        }
    }

    fun closeOwnerAdmin() {
        _showOwnerAdmin.value = false
    }

    fun openWalletSheet() {
        _walletSheetOpen.value = true
    }

    fun closeWalletSheet() {
        _walletSheetOpen.value = false
    }

    fun openVipSheet() {
        _vipSheetOpen.value = true
    }

    fun closeVipSheet() {
        _vipSheetOpen.value = false
    }

    fun openStudyTools() {
        _studyToolsOpen.value = true
    }

    fun closeStudyTools() {
        _studyToolsOpen.value = false
    }

    fun selectGrade(grade: String) {
        if (grade !in GRADE_OPTIONS) return
        _selectedGrade.value = grade
        prefs.edit().putString("vendy_grade", grade).apply()
        val uid = _currentUser.value?.uid ?: return
        viewModelScope.launch {
            userRepository.updateGradePreference(uid, grade)
        }
    }

    fun toggleDataSaver() {
        val next = !_dataSaver.value
        _dataSaver.value = next
        prefs.edit().putBoolean("vendy_data_saver", next).apply()
        emitToast(if (next) "Data Saver enabled — low bandwidth mode" else "Data Saver disabled")
    }

    fun setSelectedIqTestId(testId: String?) {
        _selectedIqTestId.value = testId
    }

    fun handleBattleDeepLink(uri: Uri?) {
        if (uri == null) return
        val testId = uri.getQueryParameter("battle_test_id")?.trim() ?: return
        if (testId.isEmpty()) return
        val challenger = uri.getQueryParameter("challenger")?.trim()?.take(40)?.ifBlank { null }
            ?: "A Vendy Friend"
        val score = uri.getQueryParameter("target_score")?.toIntOrNull()?.coerceAtLeast(0) ?: 0
        val time = uri.getQueryParameter("target_time")?.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 60.0
        _battleChallenge.value = BattleChallengeParams(
            battleTestId = testId,
            challenger = challenger,
            targetScore = score,
            targetTime = time,
        )
        _activeTab.value = VendyTab.DAILY_IQ
        _showOwnerAdmin.value = false
    }

    fun clearBattleChallenge() {
        _battleChallenge.value = null
    }

    // Auth actions
    fun signInWithGoogle(activityContext: Context) {
        if (_authBusy.value) return
        viewModelScope.launch {
            _authBusy.value = true
            try {
                when (val outcome = authRepository.signInWithGoogle(activityContext)) {
                    is GoogleSignInOutcome.Success -> {
                        _currentUser.value = outcome.user
                        val needsOnb = userRepository.syncSignedInUser(outcome.user, _selectedGrade.value)
                        _needsOnboarding.value = needsOnb
                        emitToast("Signed in as ${outcome.user.displayName ?: "Vendy Scholar"}!")
                    }
                    GoogleSignInOutcome.Cancelled -> Unit
                    is GoogleSignInOutcome.Error -> emitToast(outcome.message, isError = true)
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                _authBusy.value = false
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            _authBusy.value = true
            try {
                _showOwnerAdmin.value = false
                _walletSheetOpen.value = false
                _vipSheetOpen.value = false
                _needsOnboarding.value = false
                authRepository.signOut()
                _currentUser.value = null
                emitToast("Signed out safely.")
            } catch (e: CancellationException) {
                throw e
            } finally {
                _authBusy.value = false
            }
        }
    }

    suspend fun completeOnboarding(username: String, grade: String, referralCode: String): Result<Unit> {
        val user = _currentUser.value
            ?: return Result.failure(IllegalStateException("Please sign in with Google first."))
        return try {
            val res = userRepository.completeOnboarding(user, username, grade, referralCode)
            if (res.isSuccess) {
                _needsOnboarding.value = false
                emitToast("Welcome to Vendy! +10 VP added to your wallet.")
            }
            res
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Wallet & VIP actions
    suspend fun claimDailyCheckIn(): CheckInResult? {
        val uid = _currentUser.value?.uid ?: return null
        return try {
            userRepository.claimDailyCheckIn(uid)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emitToast(e.localizedMessage ?: "Daily check-in failed.", isError = true)
            null
        }
    }

    suspend fun claimDailySpin(): SpinResult? {
        val user = _currentUser.value ?: return null
        return try {
            userRepository.claimDailySpin(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emitToast(e.localizedMessage ?: "Cosmic spin failed.", isError = true)
            null
        }
    }

    suspend fun claimReferralBonus(): ReferralClaimResult? {
        val user = _currentUser.value ?: return null
        val code = userProfile.value?.referralCode.orEmpty()
        if (code.isBlank()) return null
        return try {
            userRepository.claimReferralBonus(user, code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emitToast(e.localizedMessage ?: "Could not claim referral bonus.", isError = true)
            null
        }
    }

    suspend fun redeemCashVoucher(code: String) = try {
        val uid = _currentUser.value?.uid
            ?: throw IllegalStateException("Please sign in first.")
        userRepository.redeemCashVoucher(uid, code)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        com.example.data.firebase.RedeemVoucherResult(
            success = false,
            message = e.localizedMessage ?: "Could not redeem voucher.",
        )
    }

    suspend fun submitPaymentProof(reference: String, note: String): Pair<Boolean, String> {
        val profile = userProfile.value ?: return false to "Please finish signing in first."
        return try {
            userRepository.submitPaymentProof(profile, reference, note)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false to (e.localizedMessage ?: "Failed to submit proof.")
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { userRepository.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch { userRepository.markAllNotificationsRead(notifications.value) }
    }

    fun notifyStudentChatLaunch() {
        val uid = _currentUser.value?.uid
        if (uid == null) {
            _walletSheetOpen.value = true
            emitToast("Sign in with Google to receive launch alerts.")
            return
        }
        viewModelScope.launch {
            userRepository.addNotification(
                uid = uid,
                title = "Student Chat Alert Enabled",
                body = "We saved your seat for the Grade 8–12 Cosmic Study Lounge launch!",
                type = "study",
            )
            emitToast("We'll notify you as soon as Student Chat goes live!")
        }
    }

    // Study Hub actions (Papers & Video Lessons)
    suspend fun awardVipPaperDownloadVp(paperTitle: String) {
        val user = _currentUser.value ?: return
        val profile = userProfile.value ?: return
        try {
            val awarded = userRepository.awardStudyVp(
                firebaseUser = user,
                profile = profile,
                amount = 5,
                reasonTitle = "VIP Paper Download (+5 VP)",
                reasonBody = "Earned +5 VP for downloading \"$paperTitle\".",
            )
            if (awarded) {
                emitToast("+5 VIP Study VP awarded!")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Non-blocking
        }
    }

    suspend fun checkAndTrackVideoWatch(video: VideoLesson): Boolean {
        val user = _currentUser.value
        val profile = userProfile.value
        if (user == null || profile == null) {
            return true // Allow preview in player or gate if VIP only in UI
        }
        return try {
            val status = userRepository.openVideoWithWeeklyLimit(user, profile, video.id)
            if (status == "paywall") {
                _vipSheetOpen.value = true
                emitToast("Weekly 5/5 free video limit reached! Upgrade to VIP for unlimited lessons.", isError = true)
                false
            } else {
                true
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            true
        }
    }

    suspend fun markVideoCompleted(video: VideoLesson) {
        val user = _currentUser.value
        if (user == null) {
            _walletSheetOpen.value = true
            return
        }
        try {
            val (awarded, vp) = userRepository.markVideoCompleted(user, video)
            if (awarded) {
                emitToast("Lesson completed! +$vp VP added to your wallet.")
            } else {
                emitToast("You already earned completion VP for this lesson.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emitToast(e.localizedMessage ?: "Could not mark lesson complete.", isError = true)
        }
    }

    // Daily IQ submission
    suspend fun submitDailyIqScore(
        test: IqTest,
        score: Int,
        totalQuestions: Int,
        completionTimeSeconds: Double,
    ): SubmitIqScoreResult {
        val user = _currentUser.value
            ?: return SubmitIqScoreResult(false, reason = "auth_required")
        val battle = _battleChallenge.value?.takeIf { it.battleTestId == test.id }
        return try {
            userRepository.submitDailyIqScore(
                firebaseUser = user,
                test = test,
                score = score,
                totalQuestions = totalQuestions,
                completionTimeSeconds = completionTimeSeconds,
                challenger = battle?.challenger,
                targetScore = battle?.targetScore,
                targetTime = battle?.targetTime,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emitToast(e.localizedMessage ?: "Failed to save IQ score.", isError = true)
            SubmitIqScoreResult(false, reason = "error")
        }
    }

    // Marketplace actions
    suspend fun createListing(
        title: String,
        description: String,
        category: String,
        grade: String,
        priceCents: Long,
        originalPriceCents: Long?,
        vpPrice: Long,
        condition: String,
        photoUris: List<Uri>,
        isUrgentFlashDeal: Boolean,
    ): Result<Unit> {
        val user = _currentUser.value ?: return Result.failure(IllegalStateException("Sign in first."))
        val profile = userProfile.value ?: return Result.failure(IllegalStateException("Complete your profile first."))
        if (profile.isBanned) return Result.failure(IllegalStateException("Account suspended."))
        return try {
            val urls = if (photoUris.isNotEmpty()) {
                marketplaceRepository.uploadMarketplacePhotos(user.uid, photoUris).getOrThrow()
            } else emptyList()
            marketplaceRepository.createListing(
                sellerId = user.uid,
                sellerName = profile.username,
                sellerIsVip = isVip.value,
                title = title,
                description = description,
                category = category,
                grade = grade,
                priceCents = priceCents,
                originalPriceCents = originalPriceCents,
                vpPrice = vpPrice,
                condition = condition,
                imageUrls = urls,
                isUrgentFlashDeal = isUrgentFlashDeal,
            )
            emitToast("Listing published to Vendy Market!")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateListingStatus(listingId: String, nextStatus: String) {
        try {
            marketplaceRepository.updateListingStatus(listingId, nextStatus)
            emitToast("Item marked as ${nextStatus.replaceFirstChar { it.uppercase() }}.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emitToast(e.localizedMessage ?: "Status update failed.", isError = true)
        }
    }

    suspend fun reserveListing(listing: MarketplaceListing) {
        val uid = _currentUser.value?.uid
        if (uid == null) {
            _walletSheetOpen.value = true
            return
        }
        try {
            marketplaceRepository.reserveListing(listing.id, uid)
            emitToast("Item reserved! Send a message to the seller to arrange handover.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emitToast(e.localizedMessage ?: "Could not reserve item.", isError = true)
        }
    }

    suspend fun deleteListing(listingId: String) {
        try {
            marketplaceRepository.deleteListing(listingId)
            emitToast("Listing deleted.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emitToast(e.localizedMessage ?: "Could not delete listing.", isError = true)
        }
    }

    suspend fun createRequest(
        title: String,
        description: String,
        category: String,
        grade: String,
        budgetCents: Long,
    ): Result<Unit> {
        val user = _currentUser.value ?: return Result.failure(IllegalStateException("Sign in first."))
        val profile = userProfile.value ?: return Result.failure(IllegalStateException("Complete your profile first."))
        if (profile.isBanned) return Result.failure(IllegalStateException("Account suspended."))
        return try {
            marketplaceRepository.createRequest(
                buyerId = user.uid,
                buyerName = profile.username,
                buyerIsVip = isVip.value,
                title = title,
                description = description,
                category = category,
                grade = grade,
                budgetCents = budgetCents,
            )
            emitToast("Looking For request posted!")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleRequestFulfilled(req: MarketplaceRequest) {
        try {
            marketplaceRepository.toggleRequestFulfilled(req.id, req.status)
            emitToast("Request status updated.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emitToast(e.localizedMessage ?: "Update failed.", isError = true)
        }
    }

    suspend fun deleteRequest(requestId: String) {
        try {
            marketplaceRepository.deleteRequest(requestId)
            emitToast("Request deleted.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emitToast(e.localizedMessage ?: "Delete failed.", isError = true)
        }
    }

    fun toggleBookmark(listingId: String) {
        val uid = _currentUser.value?.uid
        if (uid == null) {
            _walletSheetOpen.value = true
            emitToast("Sign in to save items to your wishlist.")
            return
        }
        val existingId = bookmarks.value.firstOrNull { it.listingId == listingId }?.id
        viewModelScope.launch {
            try {
                val added = marketplaceRepository.toggleBookmark(uid, listingId, existingId)
                emitToast(if (added) "Saved to wishlist" else "Removed from wishlist")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitToast(e.localizedMessage ?: "Could not update wishlist.", isError = true)
            }
        }
    }

    suspend fun sendMarketplaceMessage(
        contextType: String,
        contextId: String,
        contextTitle: String,
        recipientId: String,
        recipientName: String,
        text: String,
    ): Result<Unit> {
        val user = _currentUser.value ?: return Result.failure(IllegalStateException("Sign in first."))
        val profile = userProfile.value ?: return Result.failure(IllegalStateException("Complete your profile first."))
        return try {
            marketplaceRepository.sendMarketplaceMessage(
                contextType = contextType,
                contextId = contextId,
                contextTitle = contextTitle,
                senderId = user.uid,
                senderName = profile.username,
                senderIsVip = isVip.value,
                recipientId = recipientId,
                recipientName = recipientName,
                text = text,
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun submitSellerRating(
        sellerId: String,
        rating: Int,
        comment: String?,
        listingId: String?,
    ): Result<Unit> {
        val user = _currentUser.value ?: return Result.failure(IllegalStateException("Sign in first."))
        val profile = userProfile.value ?: return Result.failure(IllegalStateException("Complete profile first."))
        val existing = sellerRatings.value.firstOrNull {
            it.buyerId == user.uid && it.sellerId == sellerId
        }
        return try {
            marketplaceRepository.submitSellerRating(
                buyerId = user.uid,
                buyerName = profile.username,
                sellerId = sellerId,
                rating = rating,
                comment = comment,
                listingId = listingId,
                existingRating = existing,
            )
            emitToast("Seller rating saved!")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun submitSafetyReport(
        targetType: String,
        targetId: String,
        targetTitle: String,
        targetOwnerId: String,
        targetOwnerName: String,
        reason: String,
        details: String,
    ): Result<Unit> {
        val user = _currentUser.value ?: return Result.failure(IllegalStateException("Sign in first."))
        val profile = userProfile.value ?: return Result.failure(IllegalStateException("Complete profile first."))
        return try {
            marketplaceRepository.submitSafetyReport(
                targetType = targetType,
                targetId = targetId,
                targetTitle = targetTitle,
                targetOwnerId = targetOwnerId,
                targetOwnerName = targetOwnerName,
                reporterId = user.uid,
                reporterName = profile.username,
                reason = reason,
                details = details,
            )
            emitToast("Safety report submitted to Vendy Owner Admin.")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Owner Admin actions
    private fun requireAdminUid(): String {
        check(isOwnerAdmin.value) { "Owner admin verification required." }
        return _currentUser.value?.uid ?: error("Not signed in")
    }

    suspend fun adminCreateVoucher(customCode: String?): String? = try {
        val uid = requireAdminUid()
        val created = adminRepository.createCashVoucher(uid, customCode)
        if (created != null) emitToast("Created voucher $created (30 days)")
        else emitToast("Voucher code must be 6–32 letters/numbers.", isError = true)
        created
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        emitToast(e.localizedMessage ?: "Failed to create voucher.", isError = true)
        null
    }

    suspend fun adminCreateBulkVouchers(): List<String> = try {
        val uid = requireAdminUid()
        val existing = adminVouchers.value.map { it.code }.toSet()
        val codes = adminRepository.createBulkCashVouchers(uid, existing, 10)
        emitToast("Generated ${codes.size} cash vouchers!")
        codes
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        emitToast(e.localizedMessage ?: "Bulk voucher generation failed.", isError = true)
        emptyList()
    }

    fun adminDeleteVoucher(code: String) {
        viewModelScope.launch {
            try {
                requireAdminUid()
                adminRepository.deleteCashVoucher(code)
                emitToast("Deleted voucher $code")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitToast(e.localizedMessage ?: "Delete failed.", isError = true)
            }
        }
    }

    suspend fun adminUpdatePaymentSettings(url: String, label: String): Boolean = try {
        requireAdminUid()
        val ok = adminRepository.updatePaymentSettings(url, label)
        if (ok) emitToast("Payment link saved!")
        else emitToast("Use a valid https:// URL and button label.", isError = true)
        ok
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        emitToast(e.localizedMessage ?: "Save failed.", isError = true)
        false
    }

    fun adminReviewPayment(payment: VipPaymentProof, approve: Boolean) {
        viewModelScope.launch {
            try {
                val uid = requireAdminUid()
                adminRepository.reviewPaymentProof(uid, payment, approve)
                emitToast(if (approve) "Payment approved & VIP activated!" else "Payment proof rejected.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitToast(e.localizedMessage ?: "Review failed.", isError = true)
            }
        }
    }

    fun adminExtendVip(target: UserProfile, days: Int = 30) {
        viewModelScope.launch {
            try {
                requireAdminUid()
                adminRepository.adminUpdateUser(target, extendVipDays = days)
                emitToast("Extended ${target.username} VIP by $days days.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitToast(e.localizedMessage ?: "Update failed.", isError = true)
            }
        }
    }

    fun adminRevokeVip(target: UserProfile) {
        viewModelScope.launch {
            try {
                requireAdminUid()
                adminRepository.adminUpdateUser(target, revokeVip = true)
                emitToast("Revoked VIP for ${target.username}.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitToast(e.localizedMessage ?: "Update failed.", isError = true)
            }
        }
    }

    fun adminGiftVp(target: UserProfile, vp: Long) {
        viewModelScope.launch {
            try {
                requireAdminUid()
                adminRepository.adminUpdateUser(target, giftVp = vp)
                emitToast("Gifted +$vp VP to ${target.username}.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitToast(e.localizedMessage ?: "Update failed.", isError = true)
            }
        }
    }

    fun adminSetEarnings(target: UserProfile, zar: Double) {
        viewModelScope.launch {
            try {
                requireAdminUid()
                adminRepository.adminUpdateUser(target, earningsZar = zar)
                emitToast("Updated ZAR earnings for ${target.username}.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitToast(e.localizedMessage ?: "Update failed.", isError = true)
            }
        }
    }

    fun adminToggleBan(target: UserProfile) {
        viewModelScope.launch {
            try {
                requireAdminUid()
                val nextBan = !target.isBanned
                adminRepository.adminUpdateUser(target, toggleBan = nextBan)
                emitToast(if (nextBan) "Banned ${target.username}." else "Unbanned ${target.username}.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitToast(e.localizedMessage ?: "Ban toggle failed.", isError = true)
            }
        }
    }

    suspend fun adminSavePaper(
        editingId: String?,
        title: String,
        subject: String,
        grade: String,
        year: Int,
        term: String,
        paperUrl: String,
        memoUrl: String?,
        sampleUrl: String?,
        sampleType: String?,
        isVipOnly: Boolean,
    ): Boolean = try {
        val uid = requireAdminUid()
        val ok = adminRepository.savePaper(
            uid, editingId, title, subject, grade, year, term, paperUrl, memoUrl, sampleUrl, sampleType, isVipOnly
        )
        if (ok) emitToast(if (editingId == null) "Past paper published!" else "Past paper updated!")
        else emitToast("Check title and https:// PDF URLs.", isError = true)
        ok
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        emitToast(e.localizedMessage ?: "Failed to save paper.", isError = true)
        false
    }

    fun adminDeletePaper(id: String) {
        viewModelScope.launch {
            try {
                requireAdminUid()
                adminRepository.deletePaper(id)
                emitToast("Past paper deleted.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitToast(e.localizedMessage ?: "Delete failed.", isError = true)
            }
        }
    }

    suspend fun adminSaveVideo(
        editingId: String?,
        title: String,
        description: String,
        subject: String,
        grade: String,
        durationLabel: String,
        videoUrl: String,
        isVipOnly: Boolean,
    ): Boolean = try {
        val uid = requireAdminUid()
        val ok = adminRepository.saveVideo(
            uid, editingId, title, description, subject, grade, durationLabel, videoUrl, isVipOnly
        )
        if (ok) emitToast(if (editingId == null) "Video lesson published!" else "Video lesson updated!")
        else emitToast("Check title and valid https:// YouTube URL.", isError = true)
        ok
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        emitToast(e.localizedMessage ?: "Failed to save video.", isError = true)
        false
    }

    fun adminDeleteVideo(id: String) {
        viewModelScope.launch {
            try {
                requireAdminUid()
                adminRepository.deleteVideo(id)
                emitToast("Video lesson deleted.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitToast(e.localizedMessage ?: "Delete failed.", isError = true)
            }
        }
    }

    suspend fun adminSaveIqTest(
        editingId: String?,
        title: String,
        grade: String,
        timeLimitSeconds: Int,
        questions: List<QuizQuestion>,
        vpReward: Int,
        active: Boolean,
    ): Boolean = try {
        val uid = requireAdminUid()
        val ok = adminRepository.saveIqTest(
            uid, editingId, title, grade, timeLimitSeconds, questions, vpReward, active
        )
        if (ok) emitToast(if (editingId == null) "Daily IQ Quiz created!" else "Daily IQ Quiz updated!")
        else emitToast("Provide quiz title and at least 1 valid question.", isError = true)
        ok
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        emitToast(e.localizedMessage ?: "Failed to save IQ quiz.", isError = true)
        false
    }

    fun adminToggleIqTestActive(testId: String, nextActive: Boolean) {
        viewModelScope.launch {
            try {
                requireAdminUid()
                adminRepository.toggleIqTestActive(testId, nextActive)
                emitToast(if (nextActive) "Activated as Today's Quiz!" else "Quiz deactivated.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitToast(e.localizedMessage ?: "Toggle failed.", isError = true)
            }
        }
    }

    fun adminDeleteIqTest(id: String) {
        viewModelScope.launch {
            try {
                requireAdminUid()
                adminRepository.deleteIqTest(id)
                emitToast("Daily IQ quiz deleted.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitToast(e.localizedMessage ?: "Delete failed.", isError = true)
            }
        }
    }

    suspend fun adminCreateAd(
        title: String,
        body: String,
        ctaLabel: String,
        targetUrl: String,
        placement: String,
    ): Boolean = try {
        val uid = requireAdminUid()
        val ok = adminRepository.createAd(uid, title, body, ctaLabel, targetUrl, placement)
        if (ok) emitToast("Campus ad published!")
        else emitToast("Check title, body, CTA, and https:// URL.", isError = true)
        ok
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        emitToast(e.localizedMessage ?: "Ad creation failed.", isError = true)
        false
    }

    fun adminDeleteAd(id: String) {
        viewModelScope.launch {
            try {
                requireAdminUid()
                adminRepository.deleteAd(id)
                emitToast("Ad deleted.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitToast(e.localizedMessage ?: "Delete failed.", isError = true)
            }
        }
    }

    suspend fun adminCreatePoll(question: String, options: List<String>, grade: String): Boolean = try {
        val uid = requireAdminUid()
        val ok = adminRepository.createPoll(uid, question, options, grade)
        if (ok) emitToast("Student poll published!")
        else emitToast("Provide a question and at least 2 options.", isError = true)
        ok
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        emitToast(e.localizedMessage ?: "Poll creation failed.", isError = true)
        false
    }

    fun adminDeletePoll(id: String) {
        viewModelScope.launch {
            try {
                requireAdminUid()
                adminRepository.deletePoll(id)
                emitToast("Poll deleted.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitToast(e.localizedMessage ?: "Delete failed.", isError = true)
            }
        }
    }

    fun adminDeleteListing(id: String) {
        viewModelScope.launch {
            try {
                requireAdminUid()
                adminRepository.adminDeleteListing(id)
                emitToast("Listing removed.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitToast(e.localizedMessage ?: "Remove failed.", isError = true)
            }
        }
    }

    fun adminDeleteRequest(id: String) {
        viewModelScope.launch {
            try {
                requireAdminUid()
                adminRepository.adminDeleteRequest(id)
                emitToast("Request removed.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitToast(e.localizedMessage ?: "Remove failed.", isError = true)
            }
        }
    }

    fun adminReviewReport(report: SafetyReport, deleteAndResolve: Boolean) {
        viewModelScope.launch {
            try {
                val uid = requireAdminUid()
                adminRepository.adminReviewReport(uid, report, deleteAndResolve)
                emitToast(if (deleteAndResolve) "Content removed & report resolved." else "Report dismissed.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitToast(e.localizedMessage ?: "Review failed.", isError = true)
            }
        }
    }
}
