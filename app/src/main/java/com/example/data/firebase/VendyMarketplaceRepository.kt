package com.example.data.firebase

import android.content.Context
import android.net.Uri
import com.example.data.model.BookmarkItem
import com.example.data.model.GradeWarsWeek
import com.example.data.model.IqScore
import com.example.data.model.IqTest
import com.example.data.model.MarketplaceListing
import com.example.data.model.MarketplaceMessage
import com.example.data.model.MarketplaceRequest
import com.example.data.model.PastPaper
import com.example.data.model.SellerRating
import com.example.data.model.ValidationLimits
import com.example.data.model.VideoLesson
import com.example.data.model.getTodayIsoDate
import com.example.data.model.sanitizeText
import com.example.data.model.toBookmarkItem
import com.example.data.model.toGradeWarsWeek
import com.example.data.model.toIqScore
import com.example.data.model.toIqTest
import com.example.data.model.toMarketplaceListing
import com.example.data.model.toMarketplaceMessage
import com.example.data.model.toMarketplaceRequest
import com.example.data.model.toPastPaper
import com.example.data.model.toSellerRating
import com.example.data.model.toVideoLesson
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class VendyMarketplaceRepository(private val context: Context) {
    private val db: FirebaseFirestore = provideFirestore(context)
    private val storage: FirebaseStorage by lazy { FirebaseStorage.getInstance() }

    fun observeListings(): Flow<List<MarketplaceListing>> = callbackFlow {
        val reg = db.collection("listings").limit(60)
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

    fun observeMyListings(uid: String): Flow<List<MarketplaceListing>> = callbackFlow {
        val reg = db.collection("listings")
            .whereEqualTo("sellerId", uid)
            .limit(30)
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

    fun observeRequests(): Flow<List<MarketplaceRequest>> = callbackFlow {
        val reg = db.collection("requests").limit(50)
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

    fun observeSellerRatings(): Flow<List<SellerRating>> = callbackFlow {
        val reg = db.collection("seller_ratings").limit(120)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.LIST, "seller_ratings")
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty().mapNotNull { it.toSellerRating() }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeBookmarks(uid: String): Flow<List<BookmarkItem>> = callbackFlow {
        val reg = db.collection("bookmarks")
            .whereEqualTo("userId", uid)
            .limit(50)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.LIST, "bookmarks")
                    return@addSnapshotListener
                }
                trySend(snap?.documents.orEmpty().mapNotNull { it.toBookmarkItem() })
            }
        awaitClose { reg.remove() }
    }

    fun observeMyMessages(uid: String): Flow<List<MarketplaceMessage>> = callbackFlow {
        val reg = db.collection("marketplace_messages")
            .whereArrayContains("participants", uid)
            .limit(100)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.LIST, "marketplace_messages")
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty()
                    .mapNotNull { it.toMarketplaceMessage() }
                    .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeContactedSellerIds(uid: String): Flow<Set<String>> = callbackFlow {
        val reg = db.collection("seller_contacts")
            .whereEqualTo("buyerId", uid)
            .limit(60)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.LIST, "seller_contacts")
                    return@addSnapshotListener
                }
                val ids = snap?.documents.orEmpty().mapNotNull { it.getString("sellerId") }.toSet()
                trySend(ids)
            }
        awaitClose { reg.remove() }
    }

    fun observePublishedPapers(): Flow<List<PastPaper>> = callbackFlow {
        val reg = db.collection("papers")
            .whereEqualTo("published", true)
            .limit(100)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.LIST, "papers")
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty()
                    .mapNotNull { it.toPastPaper() }
                    .sortedWith(compareByDescending<PastPaper> { it.year }.thenByDescending { it.createdAt?.seconds ?: 0L })
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observePublishedVideos(): Flow<List<VideoLesson>> = callbackFlow {
        val reg = db.collection("videos")
            .whereEqualTo("published", true)
            .limit(100)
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

    fun observeActiveIqTests(): Flow<List<IqTest>> = callbackFlow {
        val reg = db.collection("iq_tests")
            .whereEqualTo("active", true)
            .limit(40)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.LIST, "iq_tests")
                    return@addSnapshotListener
                }
                val list = snap?.documents.orEmpty()
                    .mapNotNull { it.toIqTest() }
                    .sortedWith(
                        compareByDescending<IqTest> { it.activatedDate ?: "" }
                            .thenByDescending { it.createdAt?.seconds ?: 0L }
                    )
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeTodayIqScore(testId: String, uid: String): Flow<IqScore?> = callbackFlow {
        val scoreId = "${testId}_${getTodayIsoDate()}_$uid"
        val reg = db.collection("iq_scores").document(scoreId)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.GET, "iq_scores/$scoreId")
                    return@addSnapshotListener
                }
                trySend(snap?.toIqScore())
            }
        awaitClose { reg.remove() }
    }

    fun observeWeeklyIqScores(weekKey: String): Flow<List<IqScore>> = callbackFlow {
        val reg = db.collection("iq_scores")
            .whereEqualTo("weekKey", weekKey)
            .limit(150)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.LIST, "iq_scores")
                    return@addSnapshotListener
                }
                trySend(snap?.documents.orEmpty().mapNotNull { it.toIqScore() })
            }
        awaitClose { reg.remove() }
    }

    fun observeGradeWars(weekKey: String): Flow<GradeWarsWeek> = callbackFlow {
        val reg = db.collection("grade_wars").document(weekKey)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err != null) {
                    logFirestoreWarning(err, OperationType.GET, "grade_wars/$weekKey")
                    return@addSnapshotListener
                }
                trySend(snap?.toGradeWarsWeek(weekKey) ?: GradeWarsWeek(weekKey = weekKey))
            }
        awaitClose { reg.remove() }
    }

    suspend fun uploadMarketplacePhotos(uid: String, uris: List<Uri>): Result<List<String>> {
        if (uris.isEmpty()) return Result.success(emptyList())
        return try {
            val urls = mutableListOf<String>()
            for (uri in uris.take(3)) {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: return Result.failure(IllegalStateException("Could not read selected photo."))
                if (bytes.size > 5 * 1024 * 1024) {
                    return Result.failure(IllegalArgumentException("Each photo must be under 5 MB."))
                }
                val ref = storage.reference.child("marketplace/$uid/${UUID.randomUUID()}.jpg")
                ref.putBytes(bytes).await()
                val downloadUrl = ref.downloadUrl.await().toString().take(ValidationLimits.IMAGE_URL_MAX)
                urls.add(downloadUrl)
            }
            Result.success(urls)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createListing(
        sellerId: String,
        sellerName: String,
        sellerIsVip: Boolean,
        title: String,
        description: String,
        category: String,
        grade: String,
        priceCents: Long,
        originalPriceCents: Long?,
        vpPrice: Long,
        condition: String,
        imageUrls: List<String>,
        isUrgentFlashDeal: Boolean,
    ) {
        val payload = mutableMapOf<String, Any?>(
            "sellerId" to sellerId,
            "sellerName" to sanitizeText(sellerName, 80),
            "sellerIsVip" to sellerIsVip,
            "title" to sanitizeText(title, ValidationLimits.TITLE_MAX),
            "description" to sanitizeText(description, ValidationLimits.DESCRIPTION_MAX),
            "category" to category,
            "grade" to grade,
            "priceCents" to priceCents.coerceIn(0L, ValidationLimits.PRICE_CENTS_MAX),
            "vpPrice" to vpPrice.coerceIn(0L, ValidationLimits.VP_PRICE_MAX),
            "condition" to condition,
            "isUrgentFlashDeal" to isUrgentFlashDeal,
            "status" to "available",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        if (originalPriceCents != null && originalPriceCents > priceCents) {
            payload["originalPriceCents"] = originalPriceCents.coerceIn(0L, ValidationLimits.PRICE_CENTS_MAX)
        }
        if (imageUrls.isNotEmpty()) {
            val clipped = imageUrls.take(3).map { it.take(ValidationLimits.IMAGE_URL_MAX) }
            payload["imageUrls"] = clipped
            payload["imageUrl"] = clipped.first()
        }
        db.collection("listings").add(payload).await()
    }

    suspend fun updateListingStatus(listingId: String, nextStatus: String) {
        val update = mutableMapOf<String, Any?>(
            "status" to nextStatus,
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        if (nextStatus == "available") {
            update["reservedBy"] = null
        }
        db.collection("listings").document(listingId).update(update).await()
    }

    suspend fun reserveListing(listingId: String, buyerUid: String) {
        db.collection("listings").document(listingId).update(
            mapOf(
                "status" to "reserved",
                "reservedBy" to buyerUid,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }

    suspend fun deleteListing(listingId: String) {
        db.collection("listings").document(listingId).delete().await()
    }

    suspend fun createRequest(
        buyerId: String,
        buyerName: String,
        buyerIsVip: Boolean,
        title: String,
        description: String,
        category: String,
        grade: String,
        budgetCents: Long,
    ) {
        db.collection("requests").add(
            mapOf(
                "buyerId" to buyerId,
                "buyerName" to sanitizeText(buyerName, 80),
                "buyerIsVip" to buyerIsVip,
                "title" to sanitizeText(title, ValidationLimits.TITLE_MAX),
                "description" to sanitizeText(description, ValidationLimits.DESCRIPTION_MAX),
                "category" to category,
                "grade" to grade,
                "budgetCents" to budgetCents.coerceIn(0L, ValidationLimits.PRICE_CENTS_MAX),
                "status" to "open",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }

    suspend fun toggleRequestFulfilled(requestId: String, currentStatus: String) {
        val next = if (currentStatus == "open") "fulfilled" else "open"
        db.collection("requests").document(requestId).update(
            mapOf(
                "status" to next,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }

    suspend fun deleteRequest(requestId: String) {
        db.collection("requests").document(requestId).delete().await()
    }

    suspend fun toggleBookmark(uid: String, listingId: String, existingBookmarkId: String?): Boolean {
        return if (existingBookmarkId != null) {
            db.collection("bookmarks").document(existingBookmarkId).delete().await()
            false
        } else {
            db.collection("bookmarks").add(
                mapOf(
                    "userId" to uid,
                    "listingId" to listingId,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            true
        }
    }

    suspend fun sendMarketplaceMessage(
        contextType: String,
        contextId: String,
        contextTitle: String,
        senderId: String,
        senderName: String,
        senderIsVip: Boolean,
        recipientId: String,
        recipientName: String,
        text: String,
    ) {
        val cleanText = sanitizeText(text, ValidationLimits.MESSAGE_MAX)
        if (cleanText.isBlank()) return
        db.collection("marketplace_messages").add(
            mapOf(
                "contextType" to contextType,
                "contextId" to contextId,
                "contextTitle" to sanitizeText(contextTitle, 120),
                "senderId" to senderId,
                "senderName" to sanitizeText(senderName, 80),
                "senderIsVip" to senderIsVip,
                "recipientId" to recipientId,
                "recipientName" to sanitizeText(recipientName, 80),
                "participants" to listOf(senderId, recipientId),
                "text" to cleanText,
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()

        if (senderId != recipientId) {
            db.collection("seller_contacts").document("${senderId}_$recipientId").set(
                mapOf(
                    "buyerId" to senderId,
                    "sellerId" to recipientId,
                    "contextId" to contextId,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    suspend fun submitSellerRating(
        buyerId: String,
        buyerName: String,
        sellerId: String,
        rating: Int,
        comment: String?,
        listingId: String?,
        existingRating: SellerRating?,
    ) {
        val ratingId = "${buyerId}_$sellerId"
        val docRef = db.collection("seller_ratings").document(ratingId)
        val safeRating = rating.coerceIn(1, 5)
        val cleanComment = comment?.trim()?.take(240)?.takeIf { it.isNotEmpty() }

        if (existingRating != null) {
            val updates = mutableMapOf<String, Any>(
                "rating" to safeRating,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (cleanComment != null) updates["comment"] = cleanComment
            if (!listingId.isNullOrBlank()) updates["listingId"] = listingId
            docRef.update(updates).await()
        } else {
            val payload = mutableMapOf<String, Any>(
                "buyerId" to buyerId,
                "buyerName" to sanitizeText(buyerName, 80),
                "sellerId" to sellerId,
                "rating" to safeRating,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (cleanComment != null) payload["comment"] = cleanComment
            if (!listingId.isNullOrBlank()) payload["listingId"] = listingId
            docRef.set(payload).await()
        }
    }

    suspend fun submitSafetyReport(
        targetType: String,
        targetId: String,
        targetTitle: String,
        targetOwnerId: String,
        targetOwnerName: String,
        reporterId: String,
        reporterName: String,
        reason: String,
        details: String,
    ) {
        db.collection("reports").add(
            mapOf(
                "targetType" to targetType,
                "targetId" to targetId,
                "targetTitle" to sanitizeText(targetTitle, 120),
                "targetOwnerId" to targetOwnerId,
                "targetOwnerName" to sanitizeText(targetOwnerName, 80),
                "reporterId" to reporterId,
                "reporterName" to sanitizeText(reporterName, 80),
                "reason" to reason,
                "details" to sanitizeText(details, ValidationLimits.REPORT_DETAILS_MAX),
                "status" to "open",
                "reviewedBy" to null,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
    }
}
