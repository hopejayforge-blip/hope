package com.example.data.firebase

import android.content.Context
import com.example.data.model.CampusAd
import com.example.data.model.DAILY_IQ_BASE_VP
import com.example.data.model.IqTest
import com.example.data.model.MAX_FOUNDER_SPOTS
import com.example.data.model.MarketplaceListing
import com.example.data.model.MarketplaceRequest
import com.example.data.model.PastPaper
import com.example.data.model.QuizQuestion
import com.example.data.model.SafetyReport
import com.example.data.model.StudentPoll
import com.example.data.model.UserProfile
import com.example.data.model.VIP_PRICE_ZAR
import com.example.data.model.ValidationLimits
import com.example.data.model.VideoLesson
import com.example.data.model.VipPaymentProof
import com.example.data.model.VoucherItem
import com.example.data.model.generateVoucherCode
import com.example.data.model.getTodayIsoDate
import com.example.data.model.normalizeVoucherInput
import com.example.data.model.sanitizeText
import com.example.data.model.toCampusAd
import com.example.data.model.toIqTest
import com.example.data.model.toMarketplaceListing
import com.example.data.model.toMarketplaceRequest
import com.example.data.model.toPastPaper
import com.example.data.model.toSafetyReport
import com.example.data.model.toStudentPoll
import com.example.data.model.toUserProfile
import com.example.data.model.toVideoLesson
import com.example.data.model.toVipPaymentProof
import com.example.data.model.toVoucherItem
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Date

class VendyAdminRepository(context: Context) {
    private val db: FirebaseFirestore = provideFirestore(context)

    fun observeAdminUsers(): Flow<List<UserProfile>> = callbackFlow {
        val reg = db.collection("users").limit(100)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.LIST, "users")
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty()
                    .mapNotNull { it.toUserProfile() }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeAdminPaymentProofs(): Flow<List<VipPaymentProof>> = callbackFlow {
        val reg = db.collection("vip_payments").limit(40)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.LIST, "vip_payments")
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty()
                    .mapNotNull { it.toVipPaymentProof() }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeAdminVouchers(): Flow<List<VoucherItem>> = callbackFlow {
        val reg = db.collection("vouchers").limit(50)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.LIST, "vouchers")
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty()
                    .mapNotNull { it.toVoucherItem() }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeAdminPapers(): Flow<List<PastPaper>> = callbackFlow {
        val reg = db.collection("papers").limit(50)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.LIST, "papers")
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty()
                    .mapNotNull { it.toPastPaper() }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeAdminVideos(): Flow<List<VideoLesson>> = callbackFlow {
        val reg = db.collection("videos").limit(50)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.LIST, "videos")
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty()
                    .mapNotNull { it.toVideoLesson() }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeAdminIqTests(): Flow<List<IqTest>> = callbackFlow {
        val reg = db.collection("iq_tests").limit(50)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.LIST, "iq_tests")
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty()
                    .mapNotNull { it.toIqTest() }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeAdminAds(): Flow<List<CampusAd>> = callbackFlow {
        val reg = db.collection("ads").limit(50)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.LIST, "ads")
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty()
                    .mapNotNull { it.toCampusAd() }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeAdminPolls(): Flow<List<StudentPoll>> = callbackFlow {
        val reg = db.collection("polls").limit(50)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.LIST, "polls")
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty()
                    .mapNotNull { it.toStudentPoll() }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeAdminListings(): Flow<List<MarketplaceListing>> = callbackFlow {
        val reg = db.collection("listings").limit(100)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.LIST, "listings")
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty()
                    .mapNotNull { it.toMarketplaceListing() }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeAdminRequests(): Flow<List<MarketplaceRequest>> = callbackFlow {
        val reg = db.collection("requests").limit(80)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.LIST, "requests")
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty()
                    .mapNotNull { it.toMarketplaceRequest() }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeAdminReports(): Flow<List<SafetyReport>> = callbackFlow {
        val reg = db.collection("reports").limit(80)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.LIST, "reports")
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty()
                    .mapNotNull { it.toSafetyReport() }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun createCashVoucher(adminUid: String, customCode: String? = null): String? {
        val code = if (!customCode.isNullOrBlank()) normalizeVoucherInput(customCode) else generateVoucherCode()
        if (!ValidationLimits.VOUCHER_CODE_REGEX.matches(code)) return null
        db.collection("vouchers").document(code).set(
            mapOf(
                "code" to code,
                "days" to 30,
                "used" to false,
                "used_by" to null,
                "redeemed_by" to null,
                "used_at" to null,
                "created_by" to adminUid,
                "created_at" to FieldValue.serverTimestamp(),
            )
        ).await()
        return code
    }

    suspend fun createBulkCashVouchers(
        adminUid: String,
        existingCodes: Set<String>,
        count: Int = 10,
    ): List<String> {
        val safeCount = count.coerceIn(1, 25)
        val seen = existingCodes.toMutableSet()
        val codes = mutableListOf<String>()
        var attempts = 0
        while (codes.size < safeCount && attempts < safeCount * 10) {
            attempts++
            val c = generateVoucherCode()
            if (seen.add(c)) codes.add(c)
        }
        if (codes.isEmpty()) return emptyList()

        val batch = db.batch()
        for (code in codes) {
            batch.set(
                db.collection("vouchers").document(code),
                mapOf(
                    "code" to code,
                    "days" to 30,
                    "used" to false,
                    "used_by" to null,
                    "redeemed_by" to null,
                    "used_at" to null,
                    "created_by" to adminUid,
                    "created_at" to FieldValue.serverTimestamp(),
                )
            )
        }
        batch.commit().await()
        return codes
    }

    suspend fun deleteCashVoucher(code: String) {
        db.collection("vouchers").document(code).delete().await()
    }

    suspend fun updatePaymentSettings(paymentUrl: String, providerLabel: String): Boolean {
        val cleanUrl = paymentUrl.trim().take(300)
        val cleanLabel = sanitizeText(providerLabel, 60)
        if (!cleanUrl.startsWith("https://") || cleanLabel.length < 2) return false
        db.collection("settings").document("general").set(
            mapOf(
                "payment_url" to cleanUrl,
                "payment_provider_label" to cleanLabel,
                "vip_price_zar" to VIP_PRICE_ZAR,
                "updated_at" to FieldValue.serverTimestamp(),
            )
        ).await()
        return true
    }

    suspend fun reviewPaymentProof(adminUid: String, payment: VipPaymentProof, approve: Boolean) {
        if (!approve) {
            db.collection("vip_payments").document(payment.id).update(
                mapOf(
                    "status" to "rejected",
                    "reviewed_by" to adminUid,
                    "updated_at" to FieldValue.serverTimestamp(),
                )
            ).await()
            return
        }

        val paymentRef = db.collection("vip_payments").document(payment.id)
        val targetUserRef = db.collection("users").document(payment.userId)
        val foundersRef = db.collection("settings").document("founders")

        db.runTransaction { tx ->
            val pSnap = tx.get(paymentRef)
            val uSnap = tx.get(targetUserRef)
            val fSnap = tx.get(foundersRef)
            if (!pSnap.exists() || !uSnap.exists()) return@runTransaction

            val targetUser = uSnap.toUserProfile() ?: return@runTransaction
            val currentFounders = (fSnap.get("count") as? Number)?.toLong() ?: 0L
            val nowMs = System.currentTimeMillis()
            val curExpMs = targetUser.vipExpiresAt?.toDate()?.time
            val baseMs = if (targetUser.isVip && curExpMs != null && curExpMs > nowMs) curExpMs else nowMs
            val newExpiry = Timestamp(Date(baseMs + 30L * 86_400_000L))
            val grantFounderNow = !targetUser.isFounder && currentFounders < MAX_FOUNDER_SPOTS

            if (grantFounderNow) {
                if (fSnap.exists()) {
                    tx.update(
                        foundersRef,
                        mapOf(
                            "count" to currentFounders + 1L,
                            "updated_at" to FieldValue.serverTimestamp(),
                        )
                    )
                } else {
                    tx.set(
                        foundersRef,
                        mapOf(
                            "count" to 1L,
                            "max_spots" to MAX_FOUNDER_SPOTS.toLong(),
                            "updated_at" to FieldValue.serverTimestamp(),
                        )
                    )
                }
            }

            tx.update(
                targetUserRef,
                mapOf(
                    "is_vip" to true,
                    "vip_expires_at" to newExpiry,
                    "is_founder" to (targetUser.isFounder || grantFounderNow),
                    "updated_at" to FieldValue.serverTimestamp(),
                )
            )
            tx.update(
                paymentRef,
                mapOf(
                    "status" to "approved",
                    "reviewed_by" to adminUid,
                    "updated_at" to FieldValue.serverTimestamp(),
                )
            )
        }.await()
    }

    suspend fun adminUpdateUser(
        target: UserProfile,
        extendVipDays: Int? = null,
        revokeVip: Boolean = false,
        giftVp: Long? = null,
        earningsZar: Double? = null,
        toggleBan: Boolean? = null,
    ) {
        val payload = mutableMapOf<String, Any?>(
            "updated_at" to FieldValue.serverTimestamp(),
        )
        if (extendVipDays != null && extendVipDays > 0) {
            val nowMs = System.currentTimeMillis()
            val curExpMs = target.vipExpiresAt?.toDate()?.time
            val baseMs = if (target.isVip && curExpMs != null && curExpMs > nowMs) curExpMs else nowMs
            payload["is_vip"] = true
            payload["vip_expires_at"] = Timestamp(Date(baseMs + extendVipDays.toLong() * 86_400_000L))
        } else if (revokeVip) {
            payload["is_vip"] = false
            payload["vip_expires_at"] = null
        }

        if (giftVp != null && giftVp > 0L) {
            payload["vp_balance"] = (target.vpBalance + giftVp).coerceIn(0L, 10_000_000L)
        }
        if (earningsZar != null && earningsZar >= 0.0) {
            payload["earnings_zar"] = earningsZar.coerceIn(0.0, 10_000_000.0)
        }
        if (toggleBan != null) {
            payload["is_banned"] = toggleBan
            if (toggleBan && !target.isBanned) {
                payload["violation_count"] = (target.violationCount + 1L).coerceAtMost(1000L)
            }
        }
        db.collection("users").document(target.uid).update(payload).await()
    }

    suspend fun savePaper(
        adminUid: String,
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
    ): Boolean {
        val cleanTitle = sanitizeText(title, 120)
        val cleanSubject = sanitizeText(subject, 60)
        val cleanPaper = paperUrl.trim().take(800)
        val cleanMemo = memoUrl?.trim()?.take(800)?.takeIf { it.isNotEmpty() }
        val cleanSample = sampleUrl?.trim()?.take(800)?.takeIf { it.isNotEmpty() }
        val cleanSampleType = if (cleanSample != null) {
            if (sampleType == "image" || sampleType == "pdf") sampleType else "pdf"
        } else null

        if (cleanTitle.length < 3 || cleanSubject.length < 2 ||
            !cleanPaper.startsWith("https://") ||
            (cleanMemo != null && !cleanMemo.startsWith("https://")) ||
            (cleanSample != null && !cleanSample.startsWith("https://"))
        ) {
            return false
        }

        val payload = mutableMapOf<String, Any?>(
            "title" to cleanTitle,
            "subject" to cleanSubject,
            "grade" to grade,
            "year" to year.coerceIn(2000, 2035),
            "term" to term,
            "paperUrl" to cleanPaper,
            "memoUrl" to cleanMemo,
            "sampleUrl" to cleanSample,
            "sampleType" to cleanSampleType,
            "is_vip_only" to isVipOnly,
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        if (editingId == null) {
            payload["published"] = true
            payload["createdBy"] = adminUid
            payload["createdAt"] = FieldValue.serverTimestamp()
            db.collection("papers").add(payload).await()
        } else {
            db.collection("papers").document(editingId).update(payload).await()
        }
        return true
    }

    suspend fun deletePaper(id: String) {
        db.collection("papers").document(id).delete().await()
    }

    suspend fun saveVideo(
        adminUid: String,
        editingId: String?,
        title: String,
        description: String,
        subject: String,
        grade: String,
        durationLabel: String,
        videoUrl: String,
        isVipOnly: Boolean,
    ): Boolean {
        val cleanTitle = sanitizeText(title, 120)
        val cleanDesc = sanitizeText(description, 400)
        val cleanSub = sanitizeText(subject, 60)
        val cleanDur = sanitizeText(durationLabel.ifBlank { "Lesson" }, 20)
        val cleanUrl = videoUrl.trim().take(500)
        if (cleanTitle.length < 3 || cleanSub.length < 2 || cleanDur.length < 2 || !cleanUrl.startsWith("https://")) {
            return false
        }

        val payload = mutableMapOf<String, Any?>(
            "title" to cleanTitle,
            "description" to cleanDesc,
            "subject" to cleanSub,
            "grade" to grade,
            "durationLabel" to cleanDur,
            "videoUrl" to cleanUrl,
            "is_vip_only" to isVipOnly,
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        if (editingId == null) {
            payload["published"] = true
            payload["createdBy"] = adminUid
            payload["createdAt"] = FieldValue.serverTimestamp()
            db.collection("videos").add(payload).await()
        } else {
            db.collection("videos").document(editingId).update(payload).await()
        }
        return true
    }

    suspend fun deleteVideo(id: String) {
        db.collection("videos").document(id).delete().await()
    }

    suspend fun saveIqTest(
        adminUid: String,
        editingId: String?,
        title: String,
        grade: String,
        timeLimitSeconds: Int,
        questions: List<QuizQuestion>,
        vpReward: Int,
        active: Boolean,
    ): Boolean {
        val cleanTitle = sanitizeText(title, 120)
        val sanitizedQs = questions.take(15).mapNotNull { q ->
            val qText = sanitizeText(q.question, 300)
            val opts = q.options.map { sanitizeText(it, 160) }.filter { it.isNotEmpty() }.take(4)
            if (qText.length < 5 || opts.size < 2) return@mapNotNull null
            val idx = q.correctIndex.coerceIn(0, opts.lastIndex)
            val map = mutableMapOf<String, Any>(
                "question" to qText,
                "options" to opts,
                "correctIndex" to idx,
            )
            val exp = sanitizeText(q.explanation.orEmpty(), 400)
            if (exp.isNotEmpty()) map["explanation"] = exp
            map
        }
        if (cleanTitle.length < 3 || sanitizedQs.isEmpty()) return false

        val payload = mutableMapOf<String, Any?>(
            "title" to cleanTitle,
            "grade" to grade,
            "timeLimitSeconds" to timeLimitSeconds.coerceIn(15, 1800),
            "questions" to sanitizedQs,
            "vpReward" to vpReward.coerceIn(5, 200),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        if (editingId == null) {
            payload["active"] = active
            payload["activatedDate"] = if (active) getTodayIsoDate() else null
            payload["createdBy"] = adminUid
            payload["createdAt"] = FieldValue.serverTimestamp()
            db.collection("iq_tests").add(payload).await()
        } else {
            db.collection("iq_tests").document(editingId).update(payload).await()
        }
        return true
    }

    suspend fun toggleIqTestActive(testId: String, nextActive: Boolean) {
        db.collection("iq_tests").document(testId).update(
            mapOf(
                "active" to nextActive,
                "activatedDate" to if (nextActive) getTodayIsoDate() else null,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }

    suspend fun deleteIqTest(id: String) {
        db.collection("iq_tests").document(id).delete().await()
    }

    suspend fun createAd(
        adminUid: String,
        title: String,
        body: String,
        ctaLabel: String,
        targetUrl: String,
        placement: String,
    ): Boolean {
        val cleanTitle = sanitizeText(title, 100)
        val cleanBody = sanitizeText(body, 300)
        val cleanCta = sanitizeText(ctaLabel, 40)
        val cleanUrl = targetUrl.trim().take(300)
        if (cleanTitle.length < 3 || cleanBody.length < 5 || cleanCta.length < 2 || !cleanUrl.startsWith("https://")) {
            return false
        }
        db.collection("ads").add(
            mapOf(
                "title" to cleanTitle,
                "body" to cleanBody,
                "ctaLabel" to cleanCta,
                "targetUrl" to cleanUrl,
                "placement" to placement,
                "active" to true,
                "createdBy" to adminUid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        return true
    }

    suspend fun deleteAd(id: String) {
        db.collection("ads").document(id).delete().await()
    }

    suspend fun createPoll(
        adminUid: String,
        question: String,
        options: List<String>,
        grade: String,
    ): Boolean {
        val cleanQ = sanitizeText(question, 240)
        val cleanOpts = options.map { sanitizeText(it, 160) }.filter { it.isNotEmpty() }.take(4)
        if (cleanQ.length < 5 || cleanOpts.size < 2) return false
        db.collection("polls").add(
            mapOf(
                "question" to cleanQ,
                "options" to cleanOpts,
                "grade" to grade,
                "active" to true,
                "createdBy" to adminUid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        return true
    }

    suspend fun deletePoll(id: String) {
        db.collection("polls").document(id).delete().await()
    }

    suspend fun adminDeleteListing(id: String) {
        db.collection("listings").document(id).delete().await()
    }

    suspend fun adminDeleteRequest(id: String) {
        db.collection("requests").document(id).delete().await()
    }

    suspend fun adminReviewReport(adminUid: String, report: SafetyReport, deleteAndResolve: Boolean) {
        if (!deleteAndResolve) {
            db.collection("reports").document(report.id).update(
                mapOf(
                    "status" to "dismissed",
                    "reviewedBy" to adminUid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            return
        }
        try {
            val col = if (report.targetType == "listing") "listings" else "requests"
            db.collection(col).document(report.targetId).delete().await()
        } catch (_: Exception) {
            // Item may already be deleted
        }
        db.collection("reports").document(report.id).update(
            mapOf(
                "status" to "resolved",
                "reviewedBy" to adminUid,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }
}
