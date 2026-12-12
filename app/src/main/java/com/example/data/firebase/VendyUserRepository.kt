package com.example.data.firebase

import android.content.Context
import com.example.data.model.DAILY_IQ_BASE_VP
import com.example.data.model.DAILY_IQ_VIP_VP
import com.example.data.model.GeneralSettings
import com.example.data.model.IqScore
import com.example.data.model.IqTest
import com.example.data.model.MAX_FOUNDER_SPOTS
import com.example.data.model.NotificationItem
import com.example.data.model.OWNER_ADMIN_EMAIL
import com.example.data.model.UserProfile
import com.example.data.model.VIP_PRICE_ZAR
import com.example.data.model.ValidationLimits
import com.example.data.model.VideoLesson
import com.example.data.model.VipPaymentProof
import com.example.data.model.WEEKLY_FREE_VIDEO_LIMIT
import com.example.data.model.generateReferralCode
import com.example.data.model.getGradeWarsFieldForGrade
import com.example.data.model.getIqTestTitle
import com.example.data.model.getTodayIsoDate
import com.example.data.model.getUpcomingMondayDate
import com.example.data.model.getWeekMondayIsoDate
import com.example.data.model.isOwnerEmail
import com.example.data.model.isStudentGrade
import com.example.data.model.isVipActive
import com.example.data.model.normalizeReferralInput
import com.example.data.model.normalizeVoucherInput
import com.example.data.model.sanitizeText
import com.example.data.model.toNotificationItem
import com.example.data.model.toUserProfile
import com.example.data.model.toVipPaymentProof
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Transaction
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Date
import kotlin.random.Random

data class RedeemVoucherResult(
    val success: Boolean,
    val message: String,
    val becameFounder: Boolean = false,
)

data class CheckInResult(val awarded: Long, val streak: Long, val vipActive: Boolean)

data class SpinResult(val iqCreditAwarded: Long, val vpAwarded: Long, val label: String)

data class ReferralClaimResult(val claimedCount: Long, val creditsAwarded: Long, val vpAwarded: Long)

data class SubmitIqScoreResult(
    val success: Boolean,
    val scoreDoc: IqScore? = null,
    val vpAwarded: Int = 0,
    val reason: String? = null,
)

class VendyUserRepository(context: Context) {
    val db: FirebaseFirestore = provideFirestore(context)

    fun observeFounderCount(): Flow<Int> = callbackFlow {
        val reg = db.collection("settings").document("founders")
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.GET, "settings/founders")
                    return@addSnapshotListener
                }
                val count = (snap?.get("count") as? Number)?.toInt() ?: 0
                trySend(count)
            }
        awaitClose { reg.remove() }
    }

    fun observeGeneralSettings(): Flow<GeneralSettings> = callbackFlow {
        val reg = db.collection("settings").document("general")
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.GET, "settings/general")
                    return@addSnapshotListener
                }
                if (snap != null && snap.exists()) {
                    trySend(
                        GeneralSettings(
                            paymentUrl = (snap.getString("payment_url")).orEmpty()
                                .ifBlank { "https://pay.yoco.com/vendy-vip" },
                            paymentProviderLabel = (snap.getString("payment_provider_label")).orEmpty()
                                .ifBlank { "Pay R34 Online via Yoco / PayFast" },
                            vipPriceZar = (snap.get("vip_price_zar") as? Number)?.toInt() ?: VIP_PRICE_ZAR,
                        )
                    )
                } else {
                    trySend(GeneralSettings())
                }
            }
        awaitClose { reg.remove() }
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> = callbackFlow {
        val reg = db.collection("users").document(uid)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.GET, "users/$uid")
                    return@addSnapshotListener
                }
                trySend(snap?.toUserProfile())
            }
        awaitClose { reg.remove() }
    }

    fun observeNotifications(uid: String): Flow<List<NotificationItem>> = callbackFlow {
        val reg = db.collection("notifications")
            .whereEqualTo("userId", uid)
            .limit(25)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.LIST, "notifications")
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty()
                    .mapNotNull { it.toNotificationItem() }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeMyPaymentProofs(uid: String): Flow<List<VipPaymentProof>> = callbackFlow {
        val reg = db.collection("vip_payments")
            .whereEqualTo("user_id", uid)
            .limit(15)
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

    fun observeCompletedVideoIds(uid: String): Flow<List<String>> = callbackFlow {
        val reg = db.collection("users").document(uid).collection("completed_videos")
            .limit(300)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.LIST, "users/$uid/completed_videos")
                    return@addSnapshotListener
                }
                trySend(snap?.documents.orEmpty().map { it.id })
            }
        awaitClose { reg.remove() }
    }

    fun observePendingReferrals(code: String, claimedCount: Long): Flow<Int> = callbackFlow {
        val reg = db.collection("referral_codes").document(code)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.GET, "referral_codes/$code")
                    return@addSnapshotListener
                }
                val total = (snap?.get("claimCount") as? Number)?.toLong() ?: 0L
                trySend(maxOf(0L, total - claimedCount).toInt())
            }
        awaitClose { reg.remove() }
    }

    /**
     * Returns true if user needs onboarding dialog, false if profile exists or owner auto-provisioned.
     */
    suspend fun syncSignedInUser(firebaseUser: FirebaseUser, preferredGrade: String): Boolean {
        val uid = firebaseUser.uid
        val userRef = db.collection("users").document(uid)
        val snap = userRef.get().await()
        val isOwner = isOwnerEmail(firebaseUser.email, firebaseUser.isEmailVerified)

        if (!snap.exists()) {
            if (isOwner) {
                val rawName = firebaseUser.displayName?.trim()
                    ?: firebaseUser.email?.substringBefore("@")
                    ?: "Vendy Owner"
                val safeUsername = sanitizeText(rawName, ValidationLimits.USERNAME_MAX)
                    .let { if (it.length >= ValidationLimits.USERNAME_MIN) it else "Vendy Owner" }
                val grade = if (isStudentGrade(preferredGrade)) preferredGrade else "Grade 12"
                val email = sanitizeText(
                    firebaseUser.email ?: OWNER_ADMIN_EMAIL,
                    ValidationLimits.EMAIL_MAX,
                )
                val payload = mutableMapOf<String, Any?>(
                    "uid" to uid,
                    "username" to safeUsername,
                    "email" to email,
                    "grade" to grade,
                    "role" to "admin",
                    "is_vip" to true,
                    "vip_expires_at" to null,
                    "is_founder" to true,
                    "vp_balance" to 10L,
                    "earnings_zar" to 0.0,
                    "streak_days" to 1L,
                    "referral_code" to generateReferralCode(),
                    "referred_by" to null,
                    "violation_count" to 0L,
                    "is_banned" to false,
                    "last_check_in_date" to getTodayIsoDate(),
                    "weekly_watched_ids" to emptyList<String>(),
                    "week_reset_date" to Timestamp(getUpcomingMondayDate()),
                    "iq_credit" to 0L,
                    "claimed_referral_count" to 0L,
                    "created_at" to FieldValue.serverTimestamp(),
                    "updated_at" to FieldValue.serverTimestamp(),
                )
                firebaseUser.photoUrl?.toString()?.take(500)?.let {
                    payload["photo_url"] = it
                }
                userRef.set(payload).await()
                addNotification(
                    uid,
                    "Owner Access Activated!",
                    "Your Vendy Owner Admin, permanent VIP Crown, and Founder Trophy are active.",
                    "reward",
                )
                return false
            }
            return true
        }

        val existing = snap.toUserProfile()
        if (isOwner && existing != null &&
            (existing.role != "admin" || !existing.isVip || !existing.isFounder || existing.vipExpiresAt != null)
        ) {
            userRef.update(
                mapOf(
                    "role" to "admin",
                    "is_vip" to true,
                    "is_founder" to true,
                    "vip_expires_at" to null,
                    "updated_at" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
        return false
    }

    suspend fun ensureReferralDocExists(uid: String, code: String) {
        if (code.isBlank()) return
        val codeRef = db.collection("referral_codes").document(code)
        try {
            val snap = codeRef.get().await()
            if (!snap.exists()) {
                codeRef.set(
                    mapOf(
                        "code" to code,
                        "ownerUid" to uid,
                        "claimCount" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
        } catch (_: Exception) {
            // Non-fatal
        }
    }

    suspend fun autoClearExpiredVipIfNeeded(uid: String, profile: UserProfile) {
        if (profile.role == "admin" || !profile.isVip) return
        val exp = profile.vipExpiresAt ?: return
        if (exp.toDate().time <= System.currentTimeMillis()) {
            try {
                db.collection("users").document(uid).update(
                    mapOf(
                        "is_vip" to false,
                        "updated_at" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } catch (e: Exception) {
                logFirestoreWarning(e, OperationType.UPDATE, "users/$uid")
            }
        }
    }

    suspend fun autoResetWeeklyVideosIfNeeded(uid: String, profile: UserProfile) {
        if (profile.role == "admin" || profile.isBanned) return
        val resetMs = profile.weekResetDate?.toDate()?.time
        val needsReset = resetMs == null || System.currentTimeMillis() >= resetMs
        if (needsReset) {
            try {
                db.collection("users").document(uid).update(
                    mapOf(
                        "weekly_watched_ids" to emptyList<String>(),
                        "week_reset_date" to Timestamp(getUpcomingMondayDate()),
                        "updated_at" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } catch (e: Exception) {
                logFirestoreWarning(e, OperationType.UPDATE, "users/$uid")
            }
        }
    }

    suspend fun completeOnboarding(
        firebaseUser: FirebaseUser,
        rawUsername: String,
        grade: String,
        rawReferredBy: String,
    ): Result<Unit> {
        val cleanUsername = sanitizeText(rawUsername, ValidationLimits.USERNAME_MAX)
        if (cleanUsername.length < ValidationLimits.USERNAME_MIN) {
            return Result.failure(IllegalArgumentException("Username must be at least 2 characters long."))
        }
        if (!isStudentGrade(grade)) {
            return Result.failure(IllegalArgumentException("Please select Grade 8 through Grade 12."))
        }
        val trimmedRef = rawReferredBy.trim()
        val normalizedRef = if (trimmedRef.isNotEmpty()) normalizeReferralInput(trimmedRef) else null
        if (trimmedRef.isNotEmpty() && normalizedRef == null) {
            return Result.failure(
                IllegalArgumentException("Friend referral code must be 6 letters/numbers (e.g. V7K9P2), or leave blank.")
            )
        }

        val uid = firebaseUser.uid
        var referralCode = generateReferralCode()
        while (normalizedRef != null && referralCode == normalizedRef) {
            referralCode = generateReferralCode()
        }

        var friendClaimCount = 0L
        if (normalizedRef != null) {
            val friendSnap = db.collection("referral_codes").document(normalizedRef).get().await()
            if (!friendSnap.exists()) {
                return Result.failure(
                    IllegalArgumentException("Friend referral code not found. Double-check the 6-character code or leave blank.")
                )
            }
            val ownerUid = friendSnap.getString("ownerUid")
            if (ownerUid == uid) {
                return Result.failure(IllegalArgumentException("You cannot enter your own referral code."))
            }
            friendClaimCount = (friendSnap.get("claimCount") as? Number)?.toLong() ?: 0L
        }

        val isOwner = isOwnerEmail(firebaseUser.email, firebaseUser.isEmailVerified)
        val email = sanitizeText(
            firebaseUser.email ?: "$uid@student.vendy.app",
            ValidationLimits.EMAIL_MAX,
        )
        val userPayload = mutableMapOf<String, Any?>(
            "uid" to uid,
            "username" to cleanUsername,
            "email" to email,
            "grade" to grade,
            "role" to if (isOwner) "admin" else "student",
            "is_vip" to isOwner,
            "vip_expires_at" to null,
            "is_founder" to isOwner,
            "vp_balance" to 10L,
            "earnings_zar" to 0.0,
            "streak_days" to 1L,
            "referral_code" to referralCode,
            "referred_by" to normalizedRef,
            "violation_count" to 0L,
            "is_banned" to false,
            "last_check_in_date" to getTodayIsoDate(),
            "weekly_watched_ids" to emptyList<String>(),
            "week_reset_date" to Timestamp(getUpcomingMondayDate()),
            "iq_credit" to if (normalizedRef != null) 1L else 0L,
            "claimed_referral_count" to 0L,
            "created_at" to FieldValue.serverTimestamp(),
            "updated_at" to FieldValue.serverTimestamp(),
        )
        firebaseUser.photoUrl?.toString()?.take(500)?.let {
            userPayload["photo_url"] = it
        }

        val batch = db.batch()
        batch.set(db.collection("users").document(uid), userPayload)
        batch.set(
            db.collection("referral_codes").document(referralCode),
            mapOf(
                "code" to referralCode,
                "ownerUid" to uid,
                "claimCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        )
        if (normalizedRef != null) {
            batch.update(
                db.collection("referral_codes").document(normalizedRef),
                mapOf(
                    "claimCount" to friendClaimCount + 1L,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
        }
        batch.commit().await()

        addNotification(
            uid = uid,
            title = "Welcome to Vendy!",
            body = if (normalizedRef != null) {
                "+10 VP welcome bonus, +1 Free Daily IQ Credit (referral bonus), and your code $referralCode are ready!"
            } else {
                "+10 VP welcome bonus and your referral code $referralCode are ready in your wallet."
            },
            type = "reward",
        )
        return Result.success(Unit)
    }

    suspend fun updateGradePreference(uid: String, grade: String) {
        if (!isStudentGrade(grade)) return
        try {
            db.collection("users").document(uid).update(
                mapOf(
                    "grade" to grade,
                    "updated_at" to FieldValue.serverTimestamp(),
                )
            ).await()
        } catch (e: Exception) {
            logFirestoreWarning(e, OperationType.UPDATE, "users/$uid")
        }
    }

    suspend fun claimDailyCheckIn(uid: String): CheckInResult? {
        val today = getTodayIsoDate()
        val weekKey = getWeekMondayIsoDate()
        val userRef = db.collection("users").document(uid)
        val gradeWarsRef = db.collection("grade_wars").document(weekKey)

        val result = db.runTransaction { tx ->
            val userSnap = tx.get(userRef)
            val gradeWarsSnap = tx.get(gradeWarsRef)
            val userData = userSnap.toUserProfile() ?: return@runTransaction null
            if (userData.isBanned || userData.lastCheckInDate == today) return@runTransaction null

            val vipActive = isVipActive(userData)
            val awarded = if (vipActive) 50L else 25L
            val nextStreak = userData.streakDays + 1L

            tx.update(
                userRef,
                mapOf(
                    "streak_days" to nextStreak,
                    "vp_balance" to userData.vpBalance + awarded,
                    "last_check_in_date" to today,
                    "updated_at" to FieldValue.serverTimestamp(),
                )
            )
            syncGradeWarsInTx(tx, gradeWarsRef, gradeWarsSnap, weekKey, userData.grade, awarded)
            CheckInResult(awarded, nextStreak, vipActive)
        }.await()

        if (result != null) {
            addNotification(
                uid = uid,
                title = "Day ${result.streak} Streak Bonus!",
                body = if (result.vipActive) {
                    "VIP 2x Boost! You claimed +${result.awarded} VP for checking into Vendy today."
                } else {
                    "You claimed +${result.awarded} VP for checking into Vendy today."
                },
                type = "reward",
            )
        }
        return result
    }

    suspend fun claimDailySpin(firebaseUser: FirebaseUser): SpinResult? {
        val uid = firebaseUser.uid
        val today = getTodayIsoDate()
        val weekKey = getWeekMondayIsoDate()
        val userRef = db.collection("users").document(uid)
        val gradeWarsRef = db.collection("grade_wars").document(weekKey)
        val isOwner = isOwnerEmail(firebaseUser.email, firebaseUser.isEmailVerified)

        val res = db.runTransaction { tx ->
            val userSnap = tx.get(userRef)
            val gradeWarsSnap = tx.get(gradeWarsRef)
            val userData = userSnap.toUserProfile() ?: return@runTransaction null
            if (userData.isBanned || userData.lastSpinDate == today) return@runTransaction null

            val vipActive = isVipActive(userData) || isOwner
            val vpPool = if (vipActive) listOf(20L, 30L, 50L) else listOf(10L, 15L, 25L)
            val vpAwarded = vpPool[Random.nextInt(vpPool.size)]
            val nextCredit = minOf(1000L, userData.iqCredit + 1L)

            tx.update(
                userRef,
                mapOf(
                    "iq_credit" to nextCredit,
                    "vp_balance" to userData.vpBalance + vpAwarded,
                    "last_spin_date" to today,
                    "updated_at" to FieldValue.serverTimestamp(),
                )
            )
            syncGradeWarsInTx(tx, gradeWarsRef, gradeWarsSnap, weekKey, userData.grade, vpAwarded)
            SpinResult(1L, vpAwarded, "+1 Free IQ Credit & +$vpAwarded VP")
        }.await()

        if (res != null) {
            addNotification(
                uid = uid,
                title = "Daily Cosmic Spin Won!",
                body = "You spun ${res.label}! Use your IQ credit in the Daily IQ tab.",
                type = "reward",
            )
        }
        return res
    }

    suspend fun claimReferralBonus(firebaseUser: FirebaseUser, code: String): ReferralClaimResult? {
        if (code.isBlank()) return null
        val uid = firebaseUser.uid
        val weekKey = getWeekMondayIsoDate()
        val userRef = db.collection("users").document(uid)
        val codeRef = db.collection("referral_codes").document(code)
        val gradeWarsRef = db.collection("grade_wars").document(weekKey)
        val isOwner = isOwnerEmail(firebaseUser.email, firebaseUser.isEmailVerified)

        val res = db.runTransaction { tx ->
            val userSnap = tx.get(userRef)
            val codeSnap = tx.get(codeRef)
            val gradeWarsSnap = tx.get(gradeWarsRef)
            val userData = userSnap.toUserProfile() ?: return@runTransaction null
            if (!codeSnap.exists() || userData.isBanned) return@runTransaction null

            val totalClaims = (codeSnap.get("claimCount") as? Number)?.toLong() ?: 0L
            val unclaimed = maxOf(0L, totalClaims - userData.claimedReferralCount)
            if (unclaimed <= 0L) return@runTransaction null

            val vipActive = isVipActive(userData) || isOwner
            val vpPerRef = if (vipActive) 30L else 15L
            val vpAwarded = minOf(100L, unclaimed * vpPerRef)

            tx.update(
                userRef,
                mapOf(
                    "iq_credit" to minOf(1000L, userData.iqCredit + unclaimed),
                    "vp_balance" to userData.vpBalance + vpAwarded,
                    "claimed_referral_count" to totalClaims,
                    "updated_at" to FieldValue.serverTimestamp(),
                )
            )
            syncGradeWarsInTx(tx, gradeWarsRef, gradeWarsSnap, weekKey, userData.grade, vpAwarded)
            ReferralClaimResult(unclaimed, unclaimed, vpAwarded)
        }.await()

        if (res != null) {
            addNotification(
                uid = uid,
                title = "Referral Bonus Claimed!",
                body = "+${res.creditsAwarded} Free IQ Credit${if (res.creditsAwarded > 1) "s" else ""} and +${res.vpAwarded} VP unlocked from friend referrals.",
                type = "reward",
            )
        }
        return res
    }

    suspend fun redeemCashVoucher(uid: String, rawCode: String): RedeemVoucherResult {
        val code = normalizeVoucherInput(rawCode)
        if (!ValidationLimits.VOUCHER_CODE_REGEX.matches(code)) {
            return RedeemVoucherResult(false, "Enter a valid voucher code (6–32 letters, numbers, or hyphens).")
        }

        val voucherRef = db.collection("vouchers").document(code)
        val userRef = db.collection("users").document(uid)
        val foundersRef = db.collection("settings").document("founders")

        return try {
            val (becameFounder, days) = db.runTransaction { tx ->
                val vSnap = tx.get(voucherRef)
                if (!vSnap.exists()) throw IllegalStateException("VOUCHER_NOT_FOUND")
                if (vSnap.getBoolean("used") == true) throw IllegalStateException("VOUCHER_USED")

                val uSnap = tx.get(userRef)
                val userData = uSnap.toUserProfile() ?: throw IllegalStateException("USER_NOT_FOUND")
                val fSnap = tx.get(foundersRef)
                val currentFounders = (fSnap.get("count") as? Number)?.toLong() ?: 0L

                val days = (vSnap.get("days") as? Number)?.toInt() ?: 30
                val nowMs = System.currentTimeMillis()
                val curExpMs = userData.vipExpiresAt?.toDate()?.time
                val baseMs = if (userData.isVip && curExpMs != null && curExpMs > nowMs) curExpMs else nowMs
                val newExpiry = Timestamp(Date(baseMs + days.toLong() * 86_400_000L))

                val alreadyFounder = userData.isFounder
                val grantFounderNow = !alreadyFounder && currentFounders < MAX_FOUNDER_SPOTS

                tx.update(
                    voucherRef,
                    mapOf(
                        "used" to true,
                        "used_by" to uid,
                        "redeemed_by" to uid,
                        "used_at" to FieldValue.serverTimestamp(),
                    )
                )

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
                    userRef,
                    mapOf(
                        "is_vip" to true,
                        "vip_expires_at" to newExpiry,
                        "is_founder" to (alreadyFounder || grantFounderNow),
                        "last_vip_voucher" to code,
                        "updated_at" to FieldValue.serverTimestamp(),
                    )
                )
                grantFounderNow to days
            }.await()

            addNotification(
                uid = uid,
                title = if (becameFounder) "VIP Founder Trophy Unlocked!" else "Vendy VIP Activated!",
                body = if (becameFounder) {
                    "Your $days-day VIP pass & permanent VIP Founder badge are now active with 2x VP!"
                } else {
                    "Your $days-day Vendy VIP pass is active with 2x VP rewards."
                },
                type = "reward",
            )

            RedeemVoucherResult(
                success = true,
                becameFounder = becameFounder,
                message = if (becameFounder) {
                    "VIP activated + permanent VIP Founder trophy unlocked!"
                } else {
                    "VIP activated for $days days with 2x VP!"
                },
            )
        } catch (e: IllegalStateException) {
            when (e.message) {
                "VOUCHER_NOT_FOUND" -> RedeemVoucherResult(false, "Voucher code not found. Double-check the code.")
                "VOUCHER_USED" -> RedeemVoucherResult(false, "This voucher code has already been redeemed.")
                else -> RedeemVoucherResult(false, "Could not redeem voucher. Please try again.")
            }
        }
    }

    suspend fun submitPaymentProof(
        profile: UserProfile,
        reference: String,
        note: String,
    ): Pair<Boolean, String> {
        val cleanRef = sanitizeText(reference, ValidationLimits.PAYMENT_REF_MAX)
        val cleanNote = sanitizeText(note, ValidationLimits.PAYMENT_NOTE_MAX)
        if (cleanRef.length < ValidationLimits.PAYMENT_REF_MIN) {
            return false to "Payment reference must be at least 3 characters."
        }
        if (cleanNote.length < ValidationLimits.PAYMENT_NOTE_MIN) {
            return false to "Please add a short note or payment details."
        }

        db.collection("vip_payments").add(
            mapOf(
                "user_id" to profile.uid,
                "username" to profile.username,
                "email" to profile.email,
                "reference" to cleanRef,
                "note" to cleanNote,
                "amount_zar" to VIP_PRICE_ZAR,
                "status" to "pending",
                "reviewed_by" to null,
                "created_at" to FieldValue.serverTimestamp(),
                "updated_at" to FieldValue.serverTimestamp(),
            )
        ).await()

        addNotification(
            uid = profile.uid,
            title = "Payment Proof Submitted",
            body = "Reference \"$cleanRef\" for R$VIP_PRICE_ZAR VIP is awaiting owner approval.",
            type = "reward",
        )
        return true to "Proof of payment submitted! Owner approval activates your 30-day VIP pass."
    }

    suspend fun awardStudyVp(
        firebaseUser: FirebaseUser,
        profile: UserProfile,
        amount: Int,
        reasonTitle: String,
        reasonBody: String,
    ): Boolean {
        val vipEligible = isVipActive(profile) || isOwnerEmail(firebaseUser.email, firebaseUser.isEmailVerified)
        if (!vipEligible || profile.isBanned) return false

        val delta = amount.coerceIn(1, 5).toLong()
        val weekKey = getWeekMondayIsoDate()
        val userRef = db.collection("users").document(firebaseUser.uid)
        val gradeWarsRef = db.collection("grade_wars").document(weekKey)

        db.runTransaction { tx ->
            val uSnap = tx.get(userRef)
            val gwSnap = tx.get(gradeWarsRef)
            val uData = uSnap.toUserProfile() ?: return@runTransaction
            tx.update(
                userRef,
                mapOf(
                    "vp_balance" to uData.vpBalance + delta,
                    "updated_at" to FieldValue.serverTimestamp(),
                )
            )
            syncGradeWarsInTx(tx, gradeWarsRef, gwSnap, weekKey, uData.grade, delta)
        }.await()

        addNotification(firebaseUser.uid, reasonTitle, reasonBody, "study")
        return true
    }

    suspend fun openVideoWithWeeklyLimit(
        firebaseUser: FirebaseUser,
        profile: UserProfile,
        videoId: String,
    ): String {
        if (profile.isBanned) return "paywall"
        if (isVipActive(profile) || isOwnerEmail(firebaseUser.email, firebaseUser.isEmailVerified)) {
            return "allowed"
        }
        val resetMs = profile.weekResetDate?.toDate()?.time
        val needsReset = resetMs == null || System.currentTimeMillis() >= resetMs
        val currentWatched = if (needsReset) emptyList() else profile.weeklyWatchedIds
        if (videoId in currentWatched) return "allowed"
        if (currentWatched.size >= WEEKLY_FREE_VIDEO_LIMIT) return "paywall"

        val nextWatched = currentWatched + videoId
        val nextReset = if (needsReset) Timestamp(getUpcomingMondayDate()) else Timestamp(Date(resetMs))
        db.collection("users").document(firebaseUser.uid).update(
            mapOf(
                "weekly_watched_ids" to nextWatched,
                "week_reset_date" to nextReset,
                "updated_at" to FieldValue.serverTimestamp(),
            )
        ).await()
        return "allowed"
    }

    suspend fun markVideoCompleted(
        firebaseUser: FirebaseUser,
        video: VideoLesson,
    ): Pair<Boolean, Int> {
        val uid = firebaseUser.uid
        val weekKey = getWeekMondayIsoDate()
        val userRef = db.collection("users").document(uid)
        val completedRef = userRef.collection("completed_videos").document(video.id)
        val gradeWarsRef = db.collection("grade_wars").document(weekKey)

        val (awarded, already) = db.runTransaction { tx ->
            val uSnap = tx.get(userRef)
            val cSnap = tx.get(completedRef)
            val gwSnap = tx.get(gradeWarsRef)
            val uData = uSnap.toUserProfile() ?: return@runTransaction 0 to false
            if (cSnap.exists()) return@runTransaction 0 to true
            val vpAwarded = if (uData.isVip) 20 else 10

            tx.set(
                completedRef,
                mapOf(
                    "videoId" to video.id,
                    "vpAwarded" to vpAwarded,
                    "completedAt" to FieldValue.serverTimestamp(),
                )
            )
            tx.update(
                userRef,
                mapOf(
                    "vp_balance" to uData.vpBalance + vpAwarded.toLong(),
                    "last_completed_video" to video.id,
                    "updated_at" to FieldValue.serverTimestamp(),
                )
            )
            syncGradeWarsInTx(tx, gradeWarsRef, gwSnap, weekKey, uData.grade, vpAwarded.toLong())
            vpAwarded to false
        }.await()

        if (!already && awarded > 0) {
            addNotification(
                uid = uid,
                title = "Lesson Completed (+$awarded VP)!",
                body = "Earned +$awarded VP for completing \"${video.title}\".",
                type = "study",
            )
        }
        return (!already && awarded > 0) to awarded
    }

    suspend fun submitDailyIqScore(
        firebaseUser: FirebaseUser,
        test: IqTest,
        score: Int,
        totalQuestions: Int,
        completionTimeSeconds: Double,
        challenger: String? = null,
        targetScore: Int? = null,
        targetTime: Double? = null,
    ): SubmitIqScoreResult {
        val uid = firebaseUser.uid
        val dateKey = getTodayIsoDate()
        val weekKey = getWeekMondayIsoDate()
        val scoreId = "${test.id}_${dateKey}_$uid"
        val userRef = db.collection("users").document(uid)
        val scoreRef = db.collection("iq_scores").document(scoreId)
        val gradeWarsRef = db.collection("grade_wars").document(weekKey)

        val safeTotal = totalQuestions.coerceIn(1, 15)
        val safeScore = score.coerceIn(0, safeTotal)
        val safeTime = (Math.round(completionTimeSeconds * 100.0) / 100.0).coerceIn(0.1, 3600.0)
        val testTitle = sanitizeText(getIqTestTitle(test), 120)
        val isOwner = isOwnerEmail(firebaseUser.email, firebaseUser.isEmailVerified)

        val res = db.runTransaction { tx ->
            val uSnap = tx.get(userRef)
            val sSnap = tx.get(scoreRef)
            val gwSnap = tx.get(gradeWarsRef)
            val userData = uSnap.toUserProfile()
                ?: return@runTransaction SubmitIqScoreResult(false, reason = "auth_required")
            if (userData.isBanned) {
                return@runTransaction SubmitIqScoreResult(false, reason = "error")
            }
            if (sSnap.exists()) {
                return@runTransaction SubmitIqScoreResult(
                    success = false,
                    scoreDoc = sSnap.toIqScoreSafe(scoreId),
                    reason = "already_played_today",
                )
            }

            val isOwnerOrVip = isOwner || isVipActive(userData)
            if (!isOwnerOrVip && userData.iqCredit < 1L) {
                return@runTransaction SubmitIqScoreResult(false, reason = "needs_access")
            }

            val vpAwarded = if (isOwnerOrVip) DAILY_IQ_VIP_VP else DAILY_IQ_BASE_VP
            val nextCredits = if (isOwnerOrVip) userData.iqCredit else maxOf(0L, userData.iqCredit - 1L)

            val scoreMap = mutableMapOf<String, Any?>(
                "testId" to test.id,
                "testTitle" to testTitle,
                "userId" to uid,
                "username" to userData.username,
                "grade" to userData.grade,
                "isVip" to isOwnerOrVip,
                "isFounder" to userData.isFounder,
                "score" to safeScore,
                "totalQuestions" to safeTotal,
                "completionTimeSeconds" to safeTime,
                "vpEarned" to vpAwarded,
                "dateKey" to dateKey,
                "weekKey" to weekKey,
                "battleChallenger" to challenger?.let { sanitizeText(it, 40) },
                "battleTargetScore" to targetScore?.coerceIn(0, 15),
                "battleTargetTime" to targetTime?.coerceIn(0.1, 3600.0),
                "createdAt" to FieldValue.serverTimestamp(),
            )
            tx.set(scoreRef, scoreMap)
            tx.update(
                userRef,
                mapOf(
                    "vp_balance" to userData.vpBalance + vpAwarded.toLong(),
                    "iq_credit" to nextCredits,
                    "last_iq_score_id" to scoreId,
                    "updated_at" to FieldValue.serverTimestamp(),
                )
            )
            syncGradeWarsInTx(tx, gradeWarsRef, gwSnap, weekKey, userData.grade, vpAwarded.toLong())

            SubmitIqScoreResult(
                success = true,
                vpAwarded = vpAwarded,
                scoreDoc = IqScore(
                    id = scoreId,
                    testId = test.id,
                    testTitle = testTitle,
                    userId = uid,
                    username = userData.username,
                    grade = userData.grade,
                    isVip = isOwnerOrVip,
                    isFounder = userData.isFounder,
                    score = safeScore,
                    totalQuestions = safeTotal,
                    completionTimeSeconds = safeTime,
                    vpEarned = vpAwarded,
                    dateKey = dateKey,
                    weekKey = weekKey,
                    battleChallenger = challenger,
                    battleTargetScore = targetScore,
                    battleTargetTime = targetTime,
                ),
            )
        }.await()

        if (res.success) {
            addNotification(
                uid = uid,
                title = "Daily IQ Ranked: $safeScore/$safeTotal (+${res.vpAwarded} VP)",
                body = "Completed \"$testTitle\" in ${String.format(java.util.Locale.US, "%.1f", safeTime)}s. Your score is live on the Friday Cash Prize Leaderboard!",
                type = "study",
            )
        }
        return res
    }

    suspend fun addNotification(uid: String, title: String, body: String, type: String) {
        try {
            db.collection("notifications").add(
                mapOf(
                    "userId" to uid,
                    "title" to sanitizeText(title, ValidationLimits.NOTIF_TITLE_MAX),
                    "body" to sanitizeText(body, ValidationLimits.NOTIF_BODY_MAX),
                    "type" to type,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } catch (e: Exception) {
            logFirestoreWarning(e, OperationType.CREATE, "notifications")
        }
    }

    suspend fun markNotificationRead(notificationId: String) {
        try {
            db.collection("notifications").document(notificationId)
                .update("read", true)
                .await()
        } catch (e: Exception) {
            logFirestoreWarning(e, OperationType.UPDATE, "notifications/$notificationId")
        }
    }

    suspend fun markAllNotificationsRead(notifications: List<NotificationItem>) {
        notifications.filter { !it.read }.forEach { markNotificationRead(it.id) }
    }

    private fun DocumentSnapshot.toIqScoreSafe(fallbackId: String): IqScore {
        return IqScore(
            id = fallbackId,
            testId = getString("testId").orEmpty(),
            testTitle = getString("testTitle").orEmpty(),
            userId = getString("userId").orEmpty(),
            username = getString("username").orEmpty(),
            grade = getString("grade") ?: "Grade 10",
            isVip = getBoolean("isVip") ?: false,
            isFounder = getBoolean("isFounder") ?: false,
            score = (get("score") as? Number)?.toInt() ?: 0,
            totalQuestions = (get("totalQuestions") as? Number)?.toInt() ?: 1,
            completionTimeSeconds = (get("completionTimeSeconds") as? Number)?.toDouble() ?: 0.0,
            vpEarned = (get("vpEarned") as? Number)?.toInt() ?: 0,
            dateKey = getString("dateKey").orEmpty(),
            weekKey = getString("weekKey").orEmpty(),
            battleChallenger = getString("battleChallenger"),
            battleTargetScore = (get("battleTargetScore") as? Number)?.toInt(),
            battleTargetTime = (get("battleTargetTime") as? Number)?.toDouble(),
        )
    }
}

fun syncGradeWarsInTx(
    tx: Transaction,
    gradeWarsRef: DocumentReference,
    gradeWarsSnap: DocumentSnapshot,
    weekKey: String,
    grade: String,
    vpDelta: Long,
) {
    if (vpDelta <= 0L) return
    val field = getGradeWarsFieldForGrade(grade)
    if (gradeWarsSnap.exists()) {
        val current = (gradeWarsSnap.get(field) as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L
        tx.update(
            gradeWarsRef,
            mapOf(
                field to current + vpDelta,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        )
    } else {
        tx.set(
            gradeWarsRef,
            mapOf(
                "weekKey" to weekKey,
                "grade8Vp" to if (field == "grade8Vp") vpDelta else 0L,
                "grade9Vp" to if (field == "grade9Vp") vpDelta else 0L,
                "grade10Vp" to if (field == "grade10Vp") vpDelta else 0L,
                "grade11Vp" to if (field == "grade11Vp") vpDelta else 0L,
                "grade12Vp" to if (field == "grade12Vp") vpDelta else 0L,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        )
    }
}
