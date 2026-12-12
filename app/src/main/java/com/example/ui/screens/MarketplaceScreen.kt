package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.LISTING_CATEGORIES
import com.example.data.model.MarketplaceListing
import com.example.data.model.MarketplaceMessage
import com.example.data.model.MarketplaceRequest
import com.example.data.model.STARTER_CATALOG
import com.example.data.model.STARTER_REQUESTS
import com.example.data.model.SellerRating
import com.example.data.model.SellerRatingStats
import com.example.data.model.formatCurrency
import com.example.ui.components.GlassCard
import com.example.ui.components.ListingDetailSheet
import com.example.ui.components.MarketplaceMessageSheet
import com.example.ui.components.PostListingSheet
import com.example.ui.components.PostRequestSheet
import com.example.ui.components.ReportContentDialog
import com.example.ui.components.VipCrownBadge
import com.example.ui.state.VendyViewModel
import com.example.ui.theme.CosmicCardBorder
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PinkWishlist
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightText
import kotlinx.coroutines.launch

private data class MessageTarget(
    val contextType: String,
    val contextId: String,
    val contextTitle: String,
    val recipientId: String,
    val recipientName: String,
)

private data class ReportTarget(
    val targetType: String,
    val targetId: String,
    val targetTitle: String,
    val targetOwnerId: String,
    val targetOwnerName: String,
)

@Composable
fun MarketplaceScreen(
    vm: VendyViewModel,
    listings: List<MarketplaceListing>,
    requests: List<MarketplaceRequest>,
    bookmarks: List<String>,
    ratingMap: Map<String, SellerRatingStats>,
    allRatings: List<SellerRating>,
    contactedSellerIds: Set<String>,
    myMessages: List<MarketplaceMessage>,
    selectedGrade: String,
    dataSaver: Boolean,
    isSignedIn: Boolean,
    currentUid: String?,
    isVip: Boolean,
    onOpenWallet: () -> Unit,
    onOpenVip: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var subTab by remember { mutableIntStateOf(0) } // 0 = Browse, 1 = Looking For
    var search by remember { mutableStateOf("") }
    var categoryFilter by remember { mutableStateOf("All") }
    var wishlistOnly by remember { mutableStateOf(false) }

    var selectedListing by remember { mutableStateOf<MarketplaceListing?>(null) }
    var postListingOpen by remember { mutableStateOf(false) }
    var postRequestOpen by remember { mutableStateOf(false) }
    var messageTarget by remember { mutableStateOf<MessageTarget?>(null) }
    var reportTarget by remember { mutableStateOf<ReportTarget?>(null) }

    val mergedListings = remember(listings) {
        if (listings.isNotEmpty()) listings else STARTER_CATALOG
    }
    val mergedRequests = remember(requests) {
        if (requests.isNotEmpty()) requests else STARTER_REQUESTS
    }

    val flashDeals = remember(mergedListings, selectedGrade) {
        mergedListings.filter {
            it.isUrgentFlashDeal &&
                it.status == "available" &&
                (selectedGrade == "All Grades" || it.grade == "All Grades" || it.grade == selectedGrade)
        }
    }

    val filteredListings = remember(mergedListings, selectedGrade, categoryFilter, search, wishlistOnly, bookmarks) {
        val q = search.trim().lowercase()
        mergedListings.filter { item ->
            val gradeOk = selectedGrade == "All Grades" || item.grade == "All Grades" || item.grade == selectedGrade
            val catOk = categoryFilter == "All" || item.category == categoryFilter
            val wishOk = !wishlistOnly || item.id in bookmarks
            val qOk = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.description.lowercase().contains(q) ||
                item.sellerName.lowercase().contains(q)
            gradeOk && catOk && wishOk && qOk
        }
    }

    val filteredRequests = remember(mergedRequests, selectedGrade, categoryFilter, search) {
        val q = search.trim().lowercase()
        mergedRequests.filter { req ->
            val gradeOk = selectedGrade == "All Grades" || req.grade == "All Grades" || req.grade == selectedGrade
            val catOk = categoryFilter == "All" || req.category == categoryFilter
            val qOk = q.isEmpty() ||
                req.title.lowercase().contains(q) ||
                req.description.lowercase().contains(q) ||
                req.buyerName.lowercase().contains(q)
            gradeOk && catOk && qOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Hero Banner
        item {
            GlassCard(
                borderColor = NeonCyan.copy(alpha = 0.4f),
                cornerRadius = 22.dp,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Storefront, null, tint = NeonCyan)
                        Text("Student Marketplace", style = MaterialTheme.typography.headlineSmall, color = StarlightText)
                    }
                    Text(
                        text = "Buy, sell, and trade textbooks, calculators, uniforms, and tutoring safely on campus.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = {
                                if (!isSignedIn) onOpenWallet() else postListingOpen = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceBg),
                            modifier = Modifier.weight(1f).testTag("open_post_item_button"),
                        ) {
                            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Post Item", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                if (!isSignedIn) onOpenWallet() else postRequestOpen = true
                            },
                            border = BorderStroke(1.dp, ElectricViolet),
                            modifier = Modifier.weight(1f).testTag("open_post_request_button"),
                        ) {
                            Text("Request", color = ElectricViolet, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        if (!isVip) {
                            OutlinedButton(
                                onClick = onOpenVip,
                                border = BorderStroke(1.dp, SolarGold),
                            ) {
                                Icon(Icons.Rounded.WorkspacePremium, null, tint = SolarGold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(3.dp))
                                Text("VIP", color = SolarGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // Sub-tabs + Wishlist filter
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilterChip(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    label = { Text("Listings (${filteredListings.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCyan.copy(alpha = 0.22f),
                        selectedLabelColor = NeonCyan,
                    ),
                )
                FilterChip(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    label = { Text("Looking For (${filteredRequests.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricViolet.copy(alpha = 0.24f),
                        selectedLabelColor = StarlightText,
                    ),
                )
                if (subTab == 0) {
                    FilterChip(
                        selected = wishlistOnly,
                        onClick = { wishlistOnly = !wishlistOnly },
                        label = { Text("Saved") },
                        leadingIcon = {
                            Icon(
                                imageVector = if (wishlistOnly) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = null,
                                tint = PinkWishlist,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                    )
                }
            }
        }

        // Search & Category Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search textbooks, calculators, tutors...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = MutedSlate) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("marketplace_search_input"),
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    (listOf("All") + LISTING_CATEGORIES).forEach { cat ->
                        FilterChip(
                            selected = categoryFilter == cat,
                            onClick = { categoryFilter = cat },
                            label = { Text(cat, fontSize = 12.sp) },
                        )
                    }
                }
            }
        }

        // Hot Flash Deals horizontal carousel (when viewing Listings)
        if (subTab == 0 && flashDeals.isNotEmpty() && search.isBlank() && !wishlistOnly) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.FlashOn, null, tint = SolarGold, modifier = Modifier.size(18.dp))
                        Text("Hot Flash Deals", style = MaterialTheme.typography.titleMedium, color = SolarGold)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(flashDeals, key = { "flash_${it.id}" }) { deal ->
                            GlassCard(
                                borderColor = SolarGold.copy(alpha = 0.55f),
                                cornerRadius = 18.dp,
                                modifier = Modifier
                                    .width(220.dp)
                                    .clickable { selectedListing = deal },
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text("FLASH DEAL", color = SolarGold, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                        Text(deal.grade, color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        text = deal.title,
                                        color = StarlightText,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(formatCurrency(deal.priceCents), color = NeonCyan, fontWeight = FontWeight.ExtraBold)
                                        if (deal.originalPriceCents != null && deal.originalPriceCents > deal.priceCents) {
                                            Text(
                                                text = formatCurrency(deal.originalPriceCents),
                                                color = MutedSlate,
                                                fontSize = 11.sp,
                                                textDecoration = TextDecoration.LineThrough,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (subTab == 0) {
            if (filteredListings.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("No items match your filters", style = MaterialTheme.typography.titleMedium, color = StarlightText)
                            Text("Try clearing your search or switching back to All Grades.", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                        }
                    }
                }
            } else {
                items(filteredListings, key = { it.id }) { item ->
                    val bookmarked = item.id in bookmarks
                    val sellerStats = ratingMap[item.sellerId]
                    ListingCard(
                        item = item,
                        isBookmarked = bookmarked,
                        dataSaver = dataSaver,
                        sellerStats = sellerStats,
                        onClick = { selectedListing = item },
                        onToggleBookmark = { vm.toggleBookmark(item.id) },
                    )
                }
            }
        } else {
            if (filteredRequests.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No open requests match your filters yet.",
                            color = MutedSlate,
                            modifier = Modifier.padding(24.dp),
                        )
                    }
                }
            } else {
                items(filteredRequests, key = { it.id }) { req ->
                    val isOwner = currentUid != null && currentUid == req.buyerId
                    GlassCard(
                        borderColor = ElectricViolet.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (req.status == "open") NeonCyan.copy(alpha = 0.16f) else CosmicSurfaceElevated,
                                ) {
                                    Text(
                                        text = if (req.status == "open") "LOOKING FOR" else "FULFILLED",
                                        color = if (req.status == "open") NeonCyan else MutedSlate,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                                Text(
                                    text = "Budget: ${formatCurrency(req.budgetCents)}",
                                    color = SolarGold,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                            Text(req.title, style = MaterialTheme.typography.titleMedium, color = StarlightText)
                            Text(req.description, style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("${req.buyerName} • ${req.grade}", color = MutedSlate, style = MaterialTheme.typography.labelSmall)
                                    if (req.buyerIsVip) VipCrownBadge(compact = true)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (!req.isStarterShowcase) {
                                        if (isOwner) {
                                            IconButton(onClick = { scope.launch { vm.toggleRequestFulfilled(req) } }) {
                                                Icon(Icons.Rounded.CheckCircle, "Toggle Fulfilled", tint = NeonCyan)
                                            }
                                            IconButton(onClick = { scope.launch { vm.deleteRequest(req.id) } }) {
                                                Icon(Icons.Rounded.Delete, "Delete Request", tint = ErrorCoral)
                                            }
                                        } else {
                                            Button(
                                                onClick = {
                                                    if (!isSignedIn) onOpenWallet()
                                                    else messageTarget = MessageTarget("request", req.id, req.title, req.buyerId, req.buyerName)
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet, contentColor = StarlightText),
                                            ) {
                                                Icon(Icons.Rounded.ChatBubbleOutline, null, modifier = Modifier.size(15.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Offer Item", fontSize = 12.sp)
                                            }
                                            IconButton(onClick = {
                                                if (!isSignedIn) onOpenWallet()
                                                else reportTarget = ReportTarget("request", req.id, req.title, req.buyerId, req.buyerName)
                                            }) {
                                                Icon(Icons.Rounded.Flag, "Report Request", tint = ErrorCoral)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedListing?.let { item ->
        val freshItem = mergedListings.firstOrNull { it.id == item.id } ?: item
        val myExistingRating = allRatings.firstOrNull { it.buyerId == currentUid && it.sellerId == freshItem.sellerId }
        ListingDetailSheet(
            listing = freshItem,
            currentUid = currentUid,
            isBookmarked = freshItem.id in bookmarks,
            dataSaver = dataSaver,
            ratingStats = ratingMap[freshItem.sellerId],
            canRateSeller = freshItem.sellerId in contactedSellerIds,
            existingMyRating = myExistingRating,
            onDismiss = { selectedListing = null },
            onToggleBookmark = { vm.toggleBookmark(freshItem.id) },
            onReserve = { vm.reserveListing(freshItem) },
            onUpdateStatus = { nextStatus -> vm.updateListingStatus(freshItem.id, nextStatus) },
            onDelete = { vm.deleteListing(freshItem.id) },
            onOpenMessage = {
                if (!isSignedIn) {
                    onOpenWallet()
                } else {
                    messageTarget = MessageTarget(
                        contextType = "listing",
                        contextId = freshItem.id,
                        contextTitle = freshItem.title,
                        recipientId = freshItem.sellerId,
                        recipientName = freshItem.sellerName,
                    )
                }
            },
            onOpenReport = {
                if (!isSignedIn) {
                    onOpenWallet()
                } else {
                    reportTarget = ReportTarget(
                        targetType = "listing",
                        targetId = freshItem.id,
                        targetTitle = freshItem.title,
                        targetOwnerId = freshItem.sellerId,
                        targetOwnerName = freshItem.sellerName,
                    )
                }
            },
            onSubmitRating = { stars, comment ->
                vm.submitSellerRating(freshItem.sellerId, stars, comment, freshItem.id)
            },
        )
    }

    if (postListingOpen) {
        PostListingSheet(
            defaultGrade = selectedGrade,
            onDismiss = { postListingOpen = false },
            onPublish = { title, desc, cat, gr, price, orig, vp, cond, photos, flash ->
                vm.createListing(title, desc, cat, gr, price, orig, vp, cond, photos, flash)
            },
        )
    }

    if (postRequestOpen) {
        PostRequestSheet(
            defaultGrade = selectedGrade,
            onDismiss = { postRequestOpen = false },
            onPublish = { title, desc, cat, gr, budget ->
                vm.createRequest(title, desc, cat, gr, budget)
            },
        )
    }

    messageTarget?.let { target ->
        val uid = currentUid.orEmpty()
        val thread = remember(myMessages, target, uid) {
            myMessages.filter { m ->
                m.contextId == target.contextId &&
                    ((m.senderId == uid && m.recipientId == target.recipientId) ||
                        (m.senderId == target.recipientId && m.recipientId == uid))
            }
        }
        MarketplaceMessageSheet(
            contextTitle = target.contextTitle,
            recipientId = target.recipientId,
            recipientName = target.recipientName,
            currentUid = uid,
            messages = thread,
            onDismiss = { messageTarget = null },
            onSend = { text ->
                vm.sendMarketplaceMessage(
                    contextType = target.contextType,
                    contextId = target.contextId,
                    contextTitle = target.contextTitle,
                    recipientId = target.recipientId,
                    recipientName = target.recipientName,
                    text = text,
                )
            },
        )
    }

    reportTarget?.let { target ->
        ReportContentDialog(
            targetTitle = target.targetTitle,
            onDismiss = { reportTarget = null },
            onSubmit = { reason, details ->
                vm.submitSafetyReport(
                    targetType = target.targetType,
                    targetId = target.targetId,
                    targetTitle = target.targetTitle,
                    targetOwnerId = target.targetOwnerId,
                    targetOwnerName = target.targetOwnerName,
                    reason = reason,
                    details = details,
                )
            },
        )
    }
}

@Composable
private fun ListingCard(
    item: MarketplaceListing,
    isBookmarked: Boolean,
    dataSaver: Boolean,
    sellerStats: SellerRatingStats?,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
) {
    GlassCard(
        borderColor = if (item.isUrgentFlashDeal) SolarGold.copy(alpha = 0.55f) else CosmicCardBorder,
        cornerRadius = 20.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("listing_card_${item.id}"),
    ) {
        Column {
            if (!dataSaver && (item.localDrawableRes != null || item.imageUrls.isNotEmpty() || !item.imageUrl.isNullOrBlank())) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                        .background(DeepSpaceBg),
                ) {
                    if (item.localDrawableRes != null) {
                        Image(
                            painter = painterResource(id = item.localDrawableRes),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        val photo = item.imageUrls.firstOrNull() ?: item.imageUrl
                        AsyncImage(
                            model = photo,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        if (item.isUrgentFlashDeal) {
                            Row(
                                modifier = Modifier
                                    .background(SolarGold, RoundedCornerShape(50))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.FlashOn, null, tint = DeepSpaceBg, modifier = Modifier.size(13.dp))
                                Text("FLASH", color = DeepSpaceBg, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        } else {
                            Spacer(Modifier.width(1.dp))
                        }
                        Surface(
                            onClick = onToggleBookmark,
                            shape = RoundedCornerShape(50),
                            color = DeepSpaceBg.copy(alpha = 0.78f),
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = "Save to wishlist",
                                tint = if (isBookmarked) PinkWishlist else StarlightText,
                                modifier = Modifier.padding(7.dp).size(18.dp),
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("${item.category} • ${item.grade}", color = NeonCyan, style = MaterialTheme.typography.labelMedium)
                    Text(item.condition, color = MutedSlate, style = MaterialTheme.typography.labelSmall)
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = StarlightText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(formatCurrency(item.priceCents), color = NeonCyan, style = MaterialTheme.typography.titleLarge)
                        if (item.originalPriceCents != null && item.originalPriceCents > item.priceCents) {
                            Text(
                                text = formatCurrency(item.originalPriceCents),
                                color = MutedSlate,
                                style = MaterialTheme.typography.bodySmall,
                                textDecoration = TextDecoration.LineThrough,
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (sellerStats != null && sellerStats.count > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Star, null, tint = SolarGold, modifier = Modifier.size(14.dp))
                                Text(
                                    text = String.format(java.util.Locale.US, "%.1f", sellerStats.average),
                                    color = SolarGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        Text(item.sellerName, color = MutedSlate, style = MaterialTheme.typography.labelSmall)
                        if (item.sellerIsVip) VipCrownBadge(compact = true)
                    }
                }
            }
        }
    }
}
