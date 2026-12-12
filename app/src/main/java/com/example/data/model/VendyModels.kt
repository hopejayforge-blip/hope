package com.example.data.model

import androidx.annotation.DrawableRes
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

const val OWNER_ADMIN_EMAIL = "shudufh12@gmail.com"
const val MAX_FOUNDER_SPOTS = 50
const val VIP_PRICE_ZAR = 34
const val WEEKLY_FREE_VIDEO_LIMIT = 5
const val DAILY_IQ_BASE_VP = 25
const val DAILY_IQ_VIP_VP = 50

val STUDENT_GRADES = listOf("Grade 8", "Grade 9", "Grade 10", "Grade 11", "Grade 12")
val GRADE_OPTIONS = listOf("All Grades") + STUDENT_GRADES

val LISTING_CATEGORIES = listOf(
    "Textbooks",
    "Uniforms",
    "Electronics",
    "Calculators & Stationery",
    "Study Guides & Notes",
    "Peer Tutoring",
    "Other",
)

val LISTING_CONDITIONS = listOf("New", "Like New", "Good", "Used")

val REPORT_REASONS = listOf(
    "Scam / Fake Item",
    "Inappropriate Content",
    "Spam / Misleading",
    "Harassment / Safety",
)

val PAPER_SUBJECTS = listOf(
    "Mathematics",
    "Mathematical Literacy",
    "Physical Sciences",
    "Life Sciences",
    "Accounting",
    "English",
    "Geography",
    "History",
    "Other",
)

val PAPER_TERMS = listOf(
    "Term 1",
    "Term 2 / June",
    "Term 3 / Prelim",
    "Final NSC",
)

enum class VendyTab(val route: String, val label: String) {
    MARKETPLACE("marketplace", "Market"),
    PAST_PAPERS("past-papers", "Papers"),
    VIDEO_LESSONS("video-lessons", "Lessons"),
    DAILY_IQ("daily-iq", "Daily IQ"),
    STUDENT_CHAT("student-chat", "Chat"),
}

object ValidationLimits {
    val ID_REGEX = Regex("^[a-zA-Z0-9_-]+$")
    val REFERRAL_CODE_REGEX = Regex("^[A-Z0-9]{6}$")
    val VOUCHER_CODE_REGEX = Regex("^[A-Z0-9_-]{6,32}$")
    const val USERNAME_MIN = 2
    const val USERNAME_MAX = 40
    const val EMAIL_MAX = 254
    const val PAYMENT_REF_MIN = 3
    const val PAYMENT_REF_MAX = 80
    const val PAYMENT_NOTE_MIN = 3
    const val PAYMENT_NOTE_MAX = 400
    const val TITLE_MIN = 3
    const val TITLE_MAX = 100
    const val DESCRIPTION_MIN = 5
    const val DESCRIPTION_MAX = 600
    const val IMAGE_URL_MAX = 800
    const val PRICE_CENTS_MAX = 5_000_000L
    const val VP_PRICE_MAX = 100_000L
    const val MESSAGE_MIN = 1
    const val MESSAGE_MAX = 500
    const val REPORT_DETAILS_MAX = 400
    const val NOTIF_TITLE_MAX = 100
    const val NOTIF_BODY_MAX = 300
}

data class UserProfile(
    val uid: String = "",
    val username: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val grade: String = "Grade 10",
    val role: String = "student",
    val isVip: Boolean = false,
    val vipExpiresAt: Timestamp? = null,
    val isFounder: Boolean = false,
    val lastVipVoucher: String? = null,
    val vpBalance: Long = 10L,
    val earningsZar: Double = 0.0,
    val streakDays: Long = 1L,
    val referralCode: String = "",
    val referredBy: String? = null,
    val violationCount: Long = 0L,
    val isBanned: Boolean = false,
    val lastCheckInDate: String = "",
    val weeklyWatchedIds: List<String> = emptyList(),
    val weekResetDate: Timestamp? = null,
    val lastCompletedVideo: String? = null,
    val iqCredit: Long = 0L,
    val lastSpinDate: String? = null,
    val lastIqScoreId: String? = null,
    val claimedReferralCount: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
)

data class VoucherItem(
    val code: String = "",
    val days: Int = 30,
    val used: Boolean = false,
    val usedBy: String? = null,
    val redeemedBy: String? = null,
    val usedAt: Timestamp? = null,
    val createdBy: String = "",
    val createdAt: Timestamp? = null,
)

data class GeneralSettings(
    val paymentUrl: String = "https://pay.yoco.com/vendy-vip",
    val paymentProviderLabel: String = "Pay R34 Online via Yoco / PayFast",
    val vipPriceZar: Int = VIP_PRICE_ZAR,
)

data class VipPaymentProof(
    val id: String = "",
    val userId: String = "",
    val username: String = "",
    val email: String = "",
    val reference: String = "",
    val note: String = "",
    val amountZar: Int = VIP_PRICE_ZAR,
    val status: String = "pending",
    val reviewedBy: String? = null,
    val createdAt: Timestamp? = null,
)

data class MarketplaceListing(
    val id: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val sellerIsVip: Boolean = false,
    val title: String = "",
    val description: String = "",
    val category: String = "Other",
    val grade: String = "All Grades",
    val priceCents: Long = 0L,
    val originalPriceCents: Long? = null,
    val vpPrice: Long = 0L,
    val condition: String = "Good",
    val imageUrl: String? = null,
    val imageUrls: List<String> = emptyList(),
    @DrawableRes val localDrawableRes: Int? = null,
    val isUrgentFlashDeal: Boolean = false,
    val status: String = "available",
    val reservedBy: String? = null,
    val isStarterShowcase: Boolean = false,
    val createdAt: Timestamp? = null,
)

data class MarketplaceRequest(
    val id: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val buyerIsVip: Boolean = false,
    val title: String = "",
    val description: String = "",
    val category: String = "Other",
    val grade: String = "All Grades",
    val budgetCents: Long = 0L,
    val status: String = "open",
    val isStarterShowcase: Boolean = false,
    val createdAt: Timestamp? = null,
)

data class SafetyReport(
    val id: String = "",
    val targetType: String = "listing",
    val targetId: String = "",
    val targetTitle: String = "",
    val targetOwnerId: String = "",
    val targetOwnerName: String = "",
    val reporterId: String = "",
    val reporterName: String = "",
    val reason: String = REPORT_REASONS.first(),
    val details: String = "",
    val status: String = "open",
    val reviewedBy: String? = null,
    val createdAt: Timestamp? = null,
)

data class MarketplaceMessage(
    val id: String = "",
    val contextType: String = "listing",
    val contextId: String = "",
    val contextTitle: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderIsVip: Boolean = false,
    val recipientId: String = "",
    val recipientName: String = "",
    val participants: List<String> = emptyList(),
    val text: String = "",
    val createdAt: Timestamp? = null,
)

data class SellerRating(
    val id: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val sellerId: String = "",
    val rating: Int = 5,
    val comment: String? = null,
    val listingId: String? = null,
    val createdAt: Timestamp? = null,
)

data class SellerRatingStats(
    val average: Double,
    val count: Int,
)

data class NotificationItem(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = "study",
    val read: Boolean = false,
    val createdAt: Timestamp? = null,
)

data class BookmarkItem(
    val id: String = "",
    val userId: String = "",
    val listingId: String = "",
    val createdAt: Timestamp? = null,
)

data class PastPaper(
    val id: String = "",
    val title: String = "",
    val subject: String = "Mathematics",
    val grade: String = "Grade 12",
    val year: Int = 2024,
    val term: String = "Final NSC",
    val paperUrl: String = "",
    val memoUrl: String? = null,
    val sampleUrl: String? = null,
    val sampleType: String? = null,
    val isVipOnly: Boolean = true,
    val published: Boolean = true,
    val createdBy: String = "",
    val createdAt: Timestamp? = null,
)

data class VideoLesson(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val subject: String = "Mathematics",
    val grade: String = "Grade 12",
    val durationLabel: String = "Lesson",
    val videoUrl: String = "",
    val isVipOnly: Boolean = false,
    val published: Boolean = true,
    val createdBy: String = "",
    val createdAt: Timestamp? = null,
)

data class QuizQuestion(
    val question: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val explanation: String? = null,
)

data class IqTest(
    val id: String = "",
    val title: String = "",
    val timeLimitSeconds: Int = 90,
    val questions: List<QuizQuestion> = emptyList(),
    val legacyQuestion: String? = null,
    val legacyOptions: List<String> = emptyList(),
    val legacyCorrectIndex: Int = 0,
    val legacyExplanation: String? = null,
    val grade: String = "All Grades",
    val vpReward: Int = DAILY_IQ_BASE_VP,
    val active: Boolean = true,
    val activatedDate: String? = null,
    val createdBy: String = "",
    val createdAt: Timestamp? = null,
)

data class IqScore(
    val id: String = "",
    val testId: String = "",
    val testTitle: String = "",
    val userId: String = "",
    val username: String = "",
    val grade: String = "Grade 10",
    val isVip: Boolean = false,
    val isFounder: Boolean = false,
    val score: Int = 0,
    val totalQuestions: Int = 1,
    val completionTimeSeconds: Double = 0.0,
    val vpEarned: Int = 0,
    val dateKey: String = "",
    val weekKey: String = "",
    val battleChallenger: String? = null,
    val battleTargetScore: Int? = null,
    val battleTargetTime: Double? = null,
    val createdAt: Timestamp? = null,
)

data class GradeWarsWeek(
    val weekKey: String = "",
    val grade8Vp: Long = 0L,
    val grade9Vp: Long = 0L,
    val grade10Vp: Long = 0L,
    val grade11Vp: Long = 0L,
    val grade12Vp: Long = 0L,
)

data class BattleChallengeParams(
    val battleTestId: String,
    val challenger: String,
    val targetScore: Int,
    val targetTime: Double,
)

data class CampusAd(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val ctaLabel: String = "Learn More",
    val targetUrl: String = "",
    val placement: String = "marketplace",
    val active: Boolean = true,
    val createdBy: String = "",
    val createdAt: Timestamp? = null,
)

data class StudentPoll(
    val id: String = "",
    val question: String = "",
    val options: List<String> = emptyList(),
    val grade: String = "All Grades",
    val active: Boolean = true,
    val createdBy: String = "",
    val createdAt: Timestamp? = null,
)

// =========================================================================
// Defensive DocumentSnapshot Mappers (matching exact Firestore field names)
// =========================================================================

fun DocumentSnapshot.toUserProfile(): UserProfile? {
    if (!exists()) return null
    val data = data ?: return null
    @Suppress("UNCHECKED_CAST")
    val watched = (data["weekly_watched_ids"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
    return UserProfile(
        uid = (data["uid"] as? String) ?: id,
        username = (data["username"] as? String) ?: "Scholar",
        email = (data["email"] as? String) ?: "",
        photoUrl = data["photo_url"] as? String,
        grade = (data["grade"] as? String)?.takeIf { isStudentGrade(it) } ?: "Grade 10",
        role = (data["role"] as? String) ?: "student",
        isVip = (data["is_vip"] as? Boolean) ?: false,
        vipExpiresAt = data["vip_expires_at"] as? Timestamp,
        isFounder = (data["is_founder"] as? Boolean) ?: false,
        lastVipVoucher = data["last_vip_voucher"] as? String,
        vpBalance = (data["vp_balance"] as? Number)?.toLong() ?: 10L,
        earningsZar = (data["earnings_zar"] as? Number)?.toDouble() ?: 0.0,
        streakDays = (data["streak_days"] as? Number)?.toLong() ?: 1L,
        referralCode = (data["referral_code"] as? String) ?: "",
        referredBy = data["referred_by"] as? String,
        violationCount = (data["violation_count"] as? Number)?.toLong() ?: 0L,
        isBanned = (data["is_banned"] as? Boolean) ?: false,
        lastCheckInDate = (data["last_check_in_date"] as? String) ?: "",
        weeklyWatchedIds = watched,
        weekResetDate = data["week_reset_date"] as? Timestamp,
        lastCompletedVideo = data["last_completed_video"] as? String,
        iqCredit = (data["iq_credit"] as? Number)?.toLong() ?: 0L,
        lastSpinDate = data["last_spin_date"] as? String,
        lastIqScoreId = data["last_iq_score_id"] as? String,
        claimedReferralCount = (data["claimed_referral_count"] as? Number)?.toLong() ?: 0L,
        createdAt = data["created_at"] as? Timestamp,
        updatedAt = data["updated_at"] as? Timestamp,
    )
}

fun DocumentSnapshot.toVoucherItem(): VoucherItem? {
    val d = data ?: return null
    return VoucherItem(
        code = (d["code"] as? String) ?: id,
        days = (d["days"] as? Number)?.toInt() ?: 30,
        used = (d["used"] as? Boolean) ?: false,
        usedBy = d["used_by"] as? String,
        redeemedBy = d["redeemed_by"] as? String,
        usedAt = d["used_at"] as? Timestamp,
        createdBy = (d["created_by"] as? String) ?: "",
        createdAt = d["created_at"] as? Timestamp,
    )
}

fun DocumentSnapshot.toVipPaymentProof(): VipPaymentProof? {
    val d = data ?: return null
    return VipPaymentProof(
        id = id,
        userId = (d["user_id"] as? String) ?: "",
        username = (d["username"] as? String) ?: "",
        email = (d["email"] as? String) ?: "",
        reference = (d["reference"] as? String) ?: "",
        note = (d["note"] as? String) ?: "",
        amountZar = (d["amount_zar"] as? Number)?.toInt() ?: VIP_PRICE_ZAR,
        status = (d["status"] as? String) ?: "pending",
        reviewedBy = d["reviewed_by"] as? String,
        createdAt = d["created_at"] as? Timestamp,
    )
}

fun DocumentSnapshot.toMarketplaceListing(): MarketplaceListing? {
    val d = data ?: return null
    val urls = (d["imageUrls"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
    return MarketplaceListing(
        id = id,
        sellerId = (d["sellerId"] as? String) ?: "",
        sellerName = (d["sellerName"] as? String) ?: "",
        sellerIsVip = (d["sellerIsVip"] as? Boolean) ?: false,
        title = (d["title"] as? String) ?: "",
        description = (d["description"] as? String) ?: "",
        category = (d["category"] as? String) ?: "Other",
        grade = (d["grade"] as? String) ?: "All Grades",
        priceCents = (d["priceCents"] as? Number)?.toLong() ?: 0L,
        originalPriceCents = (d["originalPriceCents"] as? Number)?.toLong(),
        vpPrice = (d["vpPrice"] as? Number)?.toLong() ?: 0L,
        condition = (d["condition"] as? String) ?: "Good",
        imageUrl = d["imageUrl"] as? String,
        imageUrls = urls,
        isUrgentFlashDeal = (d["isUrgentFlashDeal"] as? Boolean) ?: false,
        status = (d["status"] as? String) ?: "available",
        reservedBy = d["reservedBy"] as? String,
        createdAt = d["createdAt"] as? Timestamp,
    )
}

fun DocumentSnapshot.toMarketplaceRequest(): MarketplaceRequest? {
    val d = data ?: return null
    return MarketplaceRequest(
        id = id,
        buyerId = (d["buyerId"] as? String) ?: "",
        buyerName = (d["buyerName"] as? String) ?: "",
        buyerIsVip = (d["buyerIsVip"] as? Boolean) ?: false,
        title = (d["title"] as? String) ?: "",
        description = (d["description"] as? String) ?: "",
        category = (d["category"] as? String) ?: "Other",
        grade = (d["grade"] as? String) ?: "All Grades",
        budgetCents = (d["budgetCents"] as? Number)?.toLong() ?: 0L,
        status = (d["status"] as? String) ?: "open",
        createdAt = d["createdAt"] as? Timestamp,
    )
}

fun DocumentSnapshot.toSafetyReport(): SafetyReport? {
    val d = data ?: return null
    return SafetyReport(
        id = id,
        targetType = (d["targetType"] as? String) ?: "listing",
        targetId = (d["targetId"] as? String) ?: "",
        targetTitle = (d["targetTitle"] as? String) ?: "",
        targetOwnerId = (d["targetOwnerId"] as? String) ?: "",
        targetOwnerName = (d["targetOwnerName"] as? String) ?: "",
        reporterId = (d["reporterId"] as? String) ?: "",
        reporterName = (d["reporterName"] as? String) ?: "",
        reason = (d["reason"] as? String) ?: REPORT_REASONS.first(),
        details = (d["details"] as? String) ?: "",
        status = (d["status"] as? String) ?: "open",
        reviewedBy = d["reviewedBy"] as? String,
        createdAt = d["createdAt"] as? Timestamp,
    )
}

fun DocumentSnapshot.toMarketplaceMessage(): MarketplaceMessage? {
    val d = data ?: return null
    val participants = (d["participants"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
    return MarketplaceMessage(
        id = id,
        contextType = (d["contextType"] as? String) ?: "listing",
        contextId = (d["contextId"] as? String) ?: "",
        contextTitle = (d["contextTitle"] as? String) ?: "",
        senderId = (d["senderId"] as? String) ?: "",
        senderName = (d["senderName"] as? String) ?: "",
        senderIsVip = (d["senderIsVip"] as? Boolean) ?: false,
        recipientId = (d["recipientId"] as? String) ?: "",
        recipientName = (d["recipientName"] as? String) ?: "",
        participants = participants,
        text = (d["text"] as? String) ?: "",
        createdAt = d["createdAt"] as? Timestamp,
    )
}

fun DocumentSnapshot.toSellerRating(): SellerRating? {
    val d = data ?: return null
    return SellerRating(
        id = id,
        buyerId = (d["buyerId"] as? String) ?: "",
        buyerName = (d["buyerName"] as? String) ?: "",
        sellerId = (d["sellerId"] as? String) ?: "",
        rating = (d["rating"] as? Number)?.toInt() ?: 5,
        comment = d["comment"] as? String,
        listingId = d["listingId"] as? String,
        createdAt = d["createdAt"] as? Timestamp,
    )
}

fun DocumentSnapshot.toNotificationItem(): NotificationItem? {
    val d = data ?: return null
    return NotificationItem(
        id = id,
        userId = (d["userId"] as? String) ?: "",
        title = (d["title"] as? String) ?: "",
        body = (d["body"] as? String) ?: "",
        type = (d["type"] as? String) ?: "study",
        read = (d["read"] as? Boolean) ?: false,
        createdAt = d["createdAt"] as? Timestamp,
    )
}

fun DocumentSnapshot.toBookmarkItem(): BookmarkItem? {
    val d = data ?: return null
    return BookmarkItem(
        id = id,
        userId = (d["userId"] as? String) ?: "",
        listingId = (d["listingId"] as? String) ?: "",
        createdAt = d["createdAt"] as? Timestamp,
    )
}

fun DocumentSnapshot.toPastPaper(): PastPaper? {
    val d = data ?: return null
    return PastPaper(
        id = id,
        title = (d["title"] as? String) ?: "",
        subject = (d["subject"] as? String) ?: "Mathematics",
        grade = (d["grade"] as? String) ?: "Grade 12",
        year = (d["year"] as? Number)?.toInt() ?: 2024,
        term = (d["term"] as? String) ?: "Final NSC",
        paperUrl = (d["paperUrl"] as? String) ?: "",
        memoUrl = d["memoUrl"] as? String,
        sampleUrl = d["sampleUrl"] as? String,
        sampleType = d["sampleType"] as? String,
        isVipOnly = (d["is_vip_only"] as? Boolean) ?: true,
        published = (d["published"] as? Boolean) ?: true,
        createdBy = (d["createdBy"] as? String) ?: "",
        createdAt = d["createdAt"] as? Timestamp,
    )
}

fun DocumentSnapshot.toVideoLesson(): VideoLesson? {
    val d = data ?: return null
    return VideoLesson(
        id = id,
        title = (d["title"] as? String) ?: "",
        description = (d["description"] as? String) ?: "",
        subject = (d["subject"] as? String) ?: "Mathematics",
        grade = (d["grade"] as? String) ?: "Grade 12",
        durationLabel = (d["durationLabel"] as? String) ?: "Lesson",
        videoUrl = (d["videoUrl"] as? String) ?: "",
        isVipOnly = (d["is_vip_only"] as? Boolean) ?: false,
        published = (d["published"] as? Boolean) ?: true,
        createdBy = (d["createdBy"] as? String) ?: "",
        createdAt = d["createdAt"] as? Timestamp,
    )
}

fun DocumentSnapshot.toIqTest(): IqTest? {
    val d = data ?: return null
    val rawList = d["questions"] as? List<*>
    val parsedQuestions = rawList?.mapNotNull { entry ->
        val map = entry as? Map<*, *> ?: return@mapNotNull null
        val qText = map["question"] as? String ?: return@mapNotNull null
        val opts = (map["options"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        val cIdx = (map["correctIndex"] as? Number)?.toInt() ?: 0
        val exp = map["explanation"] as? String
        QuizQuestion(qText, opts, cIdx, exp)
    } ?: emptyList()

    val legacyOpts = (d["options"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()

    return IqTest(
        id = id,
        title = (d["title"] as? String) ?: "",
        timeLimitSeconds = (d["timeLimitSeconds"] as? Number)?.toInt() ?: 90,
        questions = parsedQuestions,
        legacyQuestion = d["question"] as? String,
        legacyOptions = legacyOpts,
        legacyCorrectIndex = (d["correctIndex"] as? Number)?.toInt() ?: 0,
        legacyExplanation = d["explanation"] as? String,
        grade = (d["grade"] as? String) ?: "All Grades",
        vpReward = (d["vpReward"] as? Number)?.toInt() ?: DAILY_IQ_BASE_VP,
        active = (d["active"] as? Boolean) ?: false,
        activatedDate = d["activatedDate"] as? String,
        createdBy = (d["createdBy"] as? String) ?: "",
        createdAt = d["createdAt"] as? Timestamp,
    )
}

fun DocumentSnapshot.toIqScore(): IqScore? {
    val d = data ?: return null
    return IqScore(
        id = id,
        testId = (d["testId"] as? String) ?: "",
        testTitle = (d["testTitle"] as? String) ?: "",
        userId = (d["userId"] as? String) ?: "",
        username = (d["username"] as? String) ?: "Scholar",
        grade = (d["grade"] as? String) ?: "Grade 10",
        isVip = (d["isVip"] as? Boolean) ?: false,
        isFounder = (d["isFounder"] as? Boolean) ?: false,
        score = (d["score"] as? Number)?.toInt() ?: 0,
        totalQuestions = (d["totalQuestions"] as? Number)?.toInt() ?: 1,
        completionTimeSeconds = (d["completionTimeSeconds"] as? Number)?.toDouble() ?: 0.0,
        vpEarned = (d["vpEarned"] as? Number)?.toInt() ?: 0,
        dateKey = (d["dateKey"] as? String) ?: "",
        weekKey = (d["weekKey"] as? String) ?: "",
        battleChallenger = d["battleChallenger"] as? String,
        battleTargetScore = (d["battleTargetScore"] as? Number)?.toInt(),
        battleTargetTime = (d["battleTargetTime"] as? Number)?.toDouble(),
        createdAt = d["createdAt"] as? Timestamp,
    )
}

fun DocumentSnapshot.toGradeWarsWeek(fallbackWeekKey: String): GradeWarsWeek {
    val d = data ?: return GradeWarsWeek(weekKey = fallbackWeekKey)
    return GradeWarsWeek(
        weekKey = (d["weekKey"] as? String) ?: fallbackWeekKey,
        grade8Vp = (d["grade8Vp"] as? Number)?.toLong() ?: 0L,
        grade9Vp = (d["grade9Vp"] as? Number)?.toLong() ?: 0L,
        grade10Vp = (d["grade10Vp"] as? Number)?.toLong() ?: 0L,
        grade11Vp = (d["grade11Vp"] as? Number)?.toLong() ?: 0L,
        grade12Vp = (d["grade12Vp"] as? Number)?.toLong() ?: 0L,
    )
}

fun DocumentSnapshot.toCampusAd(): CampusAd? {
    val d = data ?: return null
    return CampusAd(
        id = id,
        title = (d["title"] as? String) ?: "",
        body = (d["body"] as? String) ?: "",
        ctaLabel = (d["ctaLabel"] as? String) ?: "Learn More",
        targetUrl = (d["targetUrl"] as? String) ?: "",
        placement = (d["placement"] as? String) ?: "marketplace",
        active = (d["active"] as? Boolean) ?: true,
        createdBy = (d["createdBy"] as? String) ?: "",
        createdAt = d["createdAt"] as? Timestamp,
    )
}

fun DocumentSnapshot.toStudentPoll(): StudentPoll? {
    val d = data ?: return null
    val opts = (d["options"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
    return StudentPoll(
        id = id,
        question = (d["question"] as? String) ?: "",
        options = opts,
        grade = (d["grade"] as? String) ?: "All Grades",
        active = (d["active"] as? Boolean) ?: true,
        createdBy = (d["createdBy"] as? String) ?: "",
        createdAt = d["createdAt"] as? Timestamp,
    )
}

// =========================================================================
// Domain & Formatting Utilities
// =========================================================================

fun sanitizeText(value: String, maxLen: Int): String =
    value.trim().take(maxLen)

fun isStudentGrade(value: String): Boolean = value in STUDENT_GRADES

fun isOwnerEmail(email: String?, emailVerified: Boolean): Boolean {
    if (!emailVerified || email.isNullOrBlank()) return false
    return email.trim().equals(OWNER_ADMIN_EMAIL, ignoreCase = true)
}

fun isVipActive(profile: UserProfile?): Boolean {
    if (profile == null || !profile.isVip) return false
    val expires = profile.vipExpiresAt ?: return true
    return expires.toDate().time > System.currentTimeMillis()
}

fun formatExpiryDate(ts: Timestamp?): String {
    if (ts == null) return "No active expiry"
    return SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(ts.toDate())
}

fun getTodayIsoDate(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

fun getWeekMondayIsoDate(): String {
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    val day = cal.get(Calendar.DAY_OF_WEEK)
    val diff = if (day == Calendar.SUNDAY) -6 else Calendar.MONDAY - day
    cal.add(Calendar.DAY_OF_MONTH, diff)
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
}

fun getUpcomingMondayDate(): Date {
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    val day = cal.get(Calendar.DAY_OF_WEEK)
    val daysUntil = when (day) {
        Calendar.MONDAY -> 7
        Calendar.SUNDAY -> 1
        else -> (Calendar.SATURDAY - day) + 2
    }
    cal.add(Calendar.DAY_OF_MONTH, daysUntil)
    return cal.time
}

fun getGradeWarsFieldForGrade(grade: String): String = when (grade) {
    "Grade 8" -> "grade8Vp"
    "Grade 9" -> "grade9Vp"
    "Grade 10" -> "grade10Vp"
    "Grade 11" -> "grade11Vp"
    else -> "grade12Vp"
}

fun formatCurrency(priceCents: Long): String {
    if (priceCents <= 0L) return "Free"
    return String.format(Locale.US, "R %.2f", priceCents / 100.0)
}

fun formatZar(amount: Double): String = String.format(Locale.US, "R %.2f", amount)

private val secureRng = SecureRandom()
private const val CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

fun generateReferralCode(): String = buildString {
    repeat(6) {
        append(CODE_ALPHABET[secureRng.nextInt(CODE_ALPHABET.length)])
    }
}

fun generateVoucherCode(): String = buildString {
    repeat(8) {
        append(CODE_ALPHABET[secureRng.nextInt(CODE_ALPHABET.length)])
    }
}

fun normalizeReferralInput(raw: String): String? {
    val cleaned = raw.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9]"), "")
    if (cleaned.isEmpty()) return null
    return cleaned.takeIf { ValidationLimits.REFERRAL_CODE_REGEX.matches(it) }
}

fun normalizeVoucherInput(raw: String): String =
    raw.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9_-]"), "")

fun extractYouTubeId(rawUrl: String): String? {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return null
    val patterns = listOf(
        Regex("""youtu\.be/([a-zA-Z0-9_-]{6,20})"""),
        Regex("""[?&]v=([a-zA-Z0-9_-]{6,20})"""),
        Regex("""youtube(?:-nocookie)?\.com/(?:embed|shorts|live)/([a-zA-Z0-9_-]{6,20})"""),
    )
    for (p in patterns) {
        val m = p.find(trimmed)
        if (m != null) return m.groupValues[1]
    }
    return null
}

fun getYouTubeThumbnailUrl(videoId: String): String =
    "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"

fun normalizeIqTestQuestions(test: IqTest): List<QuizQuestion> {
    if (test.questions.isNotEmpty()) return test.questions
    val legacyQ = test.legacyQuestion
    if (!legacyQ.isNullOrBlank() && test.legacyOptions.size >= 2) {
        return listOf(
            QuizQuestion(
                question = legacyQ,
                options = test.legacyOptions,
                correctIndex = test.legacyCorrectIndex,
                explanation = test.legacyExplanation,
            )
        )
    }
    return emptyList()
}

fun getIqTestTitle(test: IqTest): String {
    if (test.title.isNotBlank()) return test.title.trim()
    if (!test.legacyQuestion.isNullOrBlank()) return test.legacyQuestion.trim()
    return "Daily IQ Sprint"
}

fun getIqTestTimeLimit(test: IqTest): Int {
    if (test.timeLimitSeconds >= 15) return test.timeLimitSeconds
    val qCount = normalizeIqTestQuestions(test).size
    return maxOf(45, qCount * 15)
}

fun getCosmicRankBadge(score: Int, totalQuestions: Int, isVip: Boolean): String {
    val ratio = if (totalQuestions > 0) score.toDouble() / totalQuestions.toDouble() else 0.0
    return when {
        ratio >= 0.9 -> if (isVip) "Solar Legend" else "Cosmic Ace"
        ratio >= 0.7 -> "Nebula Scholar"
        ratio >= 0.5 -> "Orbit Challenger"
        else -> "Star Cadet"
    }
}

fun matchesTermFilter(paperTerm: String, filter: String): Boolean {
    if (filter == "All") return true
    if (paperTerm == filter) return true
    if (filter == "Term 2 / June" && paperTerm == "Term 2") return true
    if (filter == "Term 3 / Prelim" && (paperTerm == "Term 3" || paperTerm == "Term 4")) return true
    if (filter == "Final NSC" && paperTerm == "Final") return true
    return false
}
