package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.GRADE_OPTIONS
import com.example.data.model.LISTING_CATEGORIES
import com.example.data.model.LISTING_CONDITIONS
import com.example.data.model.MarketplaceListing
import com.example.data.model.MarketplaceMessage
import com.example.data.model.REPORT_REASONS
import com.example.data.model.SellerRating
import com.example.data.model.SellerRatingStats
import com.example.data.model.formatCurrency
import com.example.ui.theme.CosmicCardBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PinkWishlist
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightText
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingDetailSheet(
    listing: MarketplaceListing,
    currentUid: String?,
    isBookmarked: Boolean,
    dataSaver: Boolean,
    ratingStats: SellerRatingStats?,
    canRateSeller: Boolean,
    existingMyRating: SellerRating?,
    onDismiss: () -> Unit,
    onToggleBookmark: () -> Unit,
    onReserve: suspend () -> Unit,
    onUpdateStatus: suspend (String) -> Unit,
    onDelete: suspend () -> Unit,
    onOpenMessage: () -> Unit,
    onOpenReport: () -> Unit,
    onSubmitRating: suspend (rating: Int, comment: String?) -> Result<Unit>,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isSeller = currentUid != null && currentUid == listing.sellerId

    var selectedPhotoIdx by remember(listing.id) { mutableIntStateOf(0) }
    var ratingStars by remember(existingMyRating?.rating) { mutableIntStateOf(existingMyRating?.rating ?: 5) }
    var ratingComment by remember(existingMyRating?.comment) { mutableStateOf(existingMyRating?.comment.orEmpty()) }
    var busy by remember { mutableStateOf(false) }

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
            // Photo display (local drawable or remote URLs)
            if (!dataSaver && (listing.localDrawableRes != null || listing.imageUrls.isNotEmpty() || !listing.imageUrl.isNullOrBlank())) {
                val remoteUrls = if (listing.imageUrls.isNotEmpty()) listing.imageUrls else listOfNotNull(listing.imageUrl)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(DeepSpaceBg),
                ) {
                    if (listing.localDrawableRes != null) {
                        Image(
                            painter = painterResource(id = listing.localDrawableRes),
                            contentDescription = listing.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(210.dp),
                        )
                    } else {
                        val activeUrl = remoteUrls.getOrElse(selectedPhotoIdx) { remoteUrls.first() }
                        AsyncImage(
                            model = activeUrl,
                            contentDescription = listing.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(210.dp),
                        )
                    }
                    if (listing.isUrgentFlashDeal) {
                        Row(
                            modifier = Modifier
                                .padding(10.dp)
                                .background(SolarGold, RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.FlashOn, null, tint = DeepSpaceBg, modifier = Modifier.size(14.dp))
                            Text("FLASH DEAL", color = DeepSpaceBg, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
                if (listing.localDrawableRes == null && remoteUrls.size > 1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        remoteUrls.forEachIndexed { idx, url ->
                            AsyncImage(
                                model = url,
                                contentDescription = "Photo ${idx + 1}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        2.dp,
                                        if (idx == selectedPhotoIdx) NeonCyan else CosmicCardBorder,
                                        RoundedCornerShape(10.dp),
                                    )
                                    .clickable { selectedPhotoIdx = idx },
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(listing.title, style = MaterialTheme.typography.headlineSmall, color = StarlightText)
                    Spacer(Modifier.height(4.dp))
                    Text("${listing.category} • ${listing.grade} • ${listing.condition}", color = MutedSlate, style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Save to wishlist",
                        tint = if (isBookmarked) PinkWishlist else MutedSlate,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(formatCurrency(listing.priceCents), color = NeonCyan, style = MaterialTheme.typography.headlineMedium)
                if (listing.originalPriceCents != null && listing.originalPriceCents > listing.priceCents) {
                    Text(
                        text = formatCurrency(listing.originalPriceCents),
                        color = MutedSlate,
                        style = MaterialTheme.typography.bodyMedium,
                        textDecoration = TextDecoration.LineThrough,
                    )
                }
                if (listing.vpPrice > 0L) {
                    Text("or ${listing.vpPrice} VP", color = SolarGold, style = MaterialTheme.typography.labelLarge)
                }
            }

            Text(listing.description, color = StarlightText, style = MaterialTheme.typography.bodyMedium)

            // Seller Row
            GlassCard(containerColor = DeepSpaceBg) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Verified, null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(listing.sellerName, color = StarlightText, style = MaterialTheme.typography.titleSmall)
                                if (listing.sellerIsVip) VipCrownBadge(compact = true)
                            }
                            if (ratingStats != null && ratingStats.count > 0) {
                                Text(
                                    text = "★ ${String.format(java.util.Locale.US, "%.1f", ratingStats.average)} (${ratingStats.count} ratings)",
                                    color = SolarGold,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            } else {
                                Text("Verified campus student", color = MutedSlate, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = when (listing.status) {
                            "available" -> NeonCyan.copy(alpha = 0.16f)
                            "reserved" -> SolarGold.copy(alpha = 0.18f)
                            else -> ErrorCoral.copy(alpha = 0.18f)
                        },
                    ) {
                        Text(
                            text = listing.status.uppercase(),
                            color = when (listing.status) {
                                "available" -> NeonCyan
                                "reserved" -> SolarGold
                                else -> ErrorCoral
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            // Actions
            if (listing.isStarterShowcase) {
                Text(
                    text = "This is a curated campus showcase item. Post your own item or browse live student listings to message sellers directly!",
                    color = MutedSlate,
                    style = MaterialTheme.typography.bodySmall,
                )
            } else if (isSeller) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("available", "reserved", "sold").forEach { statusOpt ->
                        val active = listing.status == statusOpt
                        FilterChip(
                            selected = active,
                            onClick = { scope.launch { onUpdateStatus(statusOpt) } },
                            label = { Text(statusOpt.replaceFirstChar { it.uppercase() }) },
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            onDelete()
                            onDismiss()
                        }
                    },
                    border = BorderStroke(1.dp, ErrorCoral),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.Delete, null, tint = ErrorCoral)
                    Spacer(Modifier.width(6.dp))
                    Text("Delete My Listing", color = ErrorCoral)
                }
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onOpenMessage,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceBg),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("message_seller_button"),
                    ) {
                        Icon(Icons.Rounded.ChatBubbleOutline, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Message Seller", fontWeight = FontWeight.Bold)
                    }
                    if (listing.status == "available") {
                        OutlinedButton(
                            onClick = {
                                if (busy) return@OutlinedButton
                                busy = true
                                scope.launch {
                                    onReserve()
                                    busy = false
                                }
                            },
                            border = BorderStroke(1.dp, SolarGold),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("reserve_listing_button"),
                        ) {
                            Text("Reserve Item", color = SolarGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // WhatsApp Share + Safety Report row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        shareViaWhatsApp(
                            context,
                            "Check out \"${listing.title}\" (${formatCurrency(listing.priceCents)}) on Vendy Student Market!",
                        )
                    },
                    border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.6f)),
                    modifier = Modifier.weight(1f).height(44.dp),
                ) {
                    Icon(Icons.Rounded.Share, null, tint = WhatsAppGreen, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("WhatsApp", color = WhatsAppGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                if (!listing.isStarterShowcase && !isSeller) {
                    OutlinedButton(
                        onClick = onOpenReport,
                        border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.6f)),
                        modifier = Modifier.weight(1f).height(44.dp),
                    ) {
                        Icon(Icons.Rounded.Flag, null, tint = ErrorCoral, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Report", color = ErrorCoral, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Verified Seller Rating Form (unlocked after messaging seller)
            if (canRateSeller && !listing.isStarterShowcase && !isSeller) {
                GlassCard(borderColor = SolarGold.copy(alpha = 0.45f), containerColor = DeepSpaceBg) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (existingMyRating != null) "Update Your Seller Rating" else "Rate ${listing.sellerName}",
                            style = MaterialTheme.typography.titleSmall,
                            color = SolarGold,
                        )
                        Row {
                            (1..5).forEach { star ->
                                IconButton(onClick = { ratingStars = star }) {
                                    Icon(
                                        imageVector = if (star <= ratingStars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        contentDescription = "$star stars",
                                        tint = SolarGold,
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = ratingComment,
                            onValueChange = { ratingComment = it.take(240) },
                            placeholder = { Text("Optional feedback...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = {
                                scope.launch { onSubmitRating(ratingStars, ratingComment) }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = DeepSpaceBg),
                        ) {
                            Text("Save Rating", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PostListingSheet(
    defaultGrade: String,
    onDismiss: () -> Unit,
    onPublish: suspend (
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
    ) -> Result<Unit>,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(LISTING_CATEGORIES.first()) }
    var grade by remember { mutableStateOf(if (defaultGrade in GRADE_OPTIONS) defaultGrade else "All Grades") }
    var condition by remember { mutableStateOf("Good") }
    var priceZar by remember { mutableStateOf("") }
    var originalPriceZar by remember { mutableStateOf("") }
    var vpPrice by remember { mutableStateOf("0") }
    var flashDeal by remember { mutableStateOf(false) }
    val selectedPhotos = remember { mutableStateListOf<Uri>() }
    var busy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(3)
    ) { uris ->
        selectedPhotos.clear()
        selectedPhotos.addAll(uris.take(3))
    }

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
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Sell on Vendy Market", style = MaterialTheme.typography.headlineSmall, color = StarlightText)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(100) },
                label = { Text("Item Title") },
                placeholder = { Text("e.g. Casio FX-991ZA Plus Calculator") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("post_item_title"),
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it.take(600) },
                label = { Text("Description & Condition Notes") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth().testTag("post_item_desc"),
            )

            Text("Category", style = MaterialTheme.typography.labelLarge, color = MutedSlate)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LISTING_CATEGORIES.forEach { cat ->
                    FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat, fontSize = 12.sp) })
                }
            }

            Text("Target Grade & Condition", style = MaterialTheme.typography.labelLarge, color = MutedSlate)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GRADE_OPTIONS.forEach { g ->
                    FilterChip(selected = grade == g, onClick = { grade = g }, label = { Text(g, fontSize = 12.sp) })
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LISTING_CONDITIONS.forEach { cond ->
                    FilterChip(selected = condition == cond, onClick = { condition = cond }, label = { Text(cond, fontSize = 12.sp) })
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = priceZar,
                    onValueChange = { priceZar = it },
                    label = { Text("Price (ZAR)") },
                    placeholder = { Text("150") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = vpPrice,
                    onValueChange = { vpPrice = it },
                    label = { Text("Alt VP Price") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DeepSpaceBg)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Mark as Hot Flash Deal", color = SolarGold, style = MaterialTheme.typography.titleSmall)
                Switch(checked = flashDeal, onCheckedChange = { flashDeal = it })
            }
            if (flashDeal) {
                OutlinedTextField(
                    value = originalPriceZar,
                    onValueChange = { originalPriceZar = it },
                    label = { Text("Original Price (ZAR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            OutlinedButton(
                onClick = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.AddPhotoAlternate, null, tint = NeonCyan)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (selectedPhotos.isEmpty()) "Add Up to 3 Photos (Optional)" else "${selectedPhotos.size} Photo(s) Selected",
                    color = NeonCyan,
                )
            }

            if (errorMsg != null) {
                Text(errorMsg!!, color = ErrorCoral, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    if (busy) return@Button
                    if (title.trim().length < 3 || description.trim().length < 5) {
                        errorMsg = "Enter a valid title (3+ chars) and description (5+ chars)."
                        return@Button
                    }
                    val priceCents = ((priceZar.toDoubleOrNull() ?: 0.0) * 100.0).roundToLong().coerceAtLeast(0L)
                    val origCents = originalPriceZar.toDoubleOrNull()?.let { (it * 100.0).roundToLong() }
                    val vp = vpPrice.toLongOrNull() ?: 0L
                    errorMsg = null
                    busy = true
                    scope.launch {
                        val res = onPublish(title, description, category, grade, priceCents, origCents, vp, condition, selectedPhotos.toList(), flashDeal)
                        busy = false
                        if (res.isSuccess) onDismiss()
                        else errorMsg = res.exceptionOrNull()?.localizedMessage ?: "Failed to publish listing."
                    }
                },
                enabled = !busy,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceBg),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("publish_listing_submit"),
            ) {
                if (busy) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = DeepSpaceBg, strokeWidth = 2.dp)
                else Text("Publish Listing", fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostRequestSheet(
    defaultGrade: String,
    onDismiss: () -> Unit,
    onPublish: suspend (
        title: String,
        description: String,
        category: String,
        grade: String,
        budgetCents: Long,
    ) -> Result<Unit>,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(LISTING_CATEGORIES.first()) }
    var grade by remember { mutableStateOf(if (defaultGrade in GRADE_OPTIONS) defaultGrade else "All Grades") }
    var budgetZar by remember { mutableStateOf("200") }
    var busy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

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
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Post a Looking-For Request", style = MaterialTheme.typography.headlineSmall, color = StarlightText)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(100) },
                label = { Text("What do you need?") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("post_request_title"),
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it.take(600) },
                label = { Text("Details & Edition / Size") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LISTING_CATEGORIES.forEach { cat ->
                    FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat, fontSize = 12.sp) })
                }
            }
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GRADE_OPTIONS.forEach { g ->
                    FilterChip(selected = grade == g, onClick = { grade = g }, label = { Text(g, fontSize = 12.sp) })
                }
            }
            OutlinedTextField(
                value = budgetZar,
                onValueChange = { budgetZar = it },
                label = { Text("Max Budget (ZAR)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            if (errorMsg != null) Text(errorMsg!!, color = ErrorCoral, style = MaterialTheme.typography.bodySmall)
            Button(
                onClick = {
                    if (busy) return@Button
                    if (title.trim().length < 3 || description.trim().length < 5) {
                        errorMsg = "Enter a valid title and description."
                        return@Button
                    }
                    val cents = ((budgetZar.toDoubleOrNull() ?: 0.0) * 100.0).roundToLong().coerceAtLeast(0L)
                    busy = true
                    scope.launch {
                        val res = onPublish(title, description, category, grade, cents)
                        busy = false
                        if (res.isSuccess) onDismiss()
                        else errorMsg = res.exceptionOrNull()?.localizedMessage ?: "Failed to post request."
                    }
                },
                enabled = !busy,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet, contentColor = StarlightText),
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Text("Post Request", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceMessageSheet(
    contextTitle: String,
    recipientId: String,
    recipientName: String,
    currentUid: String,
    messages: List<MarketplaceMessage>,
    onDismiss: () -> Unit,
    onSend: suspend (String) -> Result<Unit>,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var text by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CosmicSurface,
        contentColor = StarlightText,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Chat with $recipientName", style = MaterialTheme.typography.titleLarge, color = StarlightText)
                    Text(contextTitle, style = MaterialTheme.typography.bodySmall, color = NeonCyan)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, "Close", tint = MutedSlate) }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(DeepSpaceBg)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (messages.isEmpty()) {
                    item {
                        Text(
                            text = "Start the conversation — agree on a safe school-ground meetup spot and time.",
                            color = MutedSlate,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                } else {
                    items(messages, key = { it.id }) { msg ->
                        val mine = msg.senderId == currentUid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (mine) NeonCyan.copy(alpha = 0.2f) else CosmicSurfaceElevated,
                                border = BorderStroke(1.dp, if (mine) NeonCyan.copy(alpha = 0.4f) else CosmicCardBorder),
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    Text(msg.text, color = StarlightText, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(500) },
                    placeholder = { Text("Message $recipientName...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("marketplace_message_input"),
                )
                Surface(
                    onClick = {
                        if (busy || text.isBlank()) return@Surface
                        val draft = text
                        busy = true
                        scope.launch {
                            val res = onSend(draft)
                            busy = false
                            if (res.isSuccess) text = ""
                        }
                    },
                    shape = CircleShape,
                    color = NeonCyan,
                    modifier = Modifier.size(48.dp).testTag("marketplace_send_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.Send, "Send", tint = DeepSpaceBg)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun ReportContentDialog(
    targetTitle: String,
    onDismiss: () -> Unit,
    onSubmit: suspend (reason: String, details: String) -> Result<Unit>,
) {
    val scope = rememberCoroutineScope()
    var reason by remember { mutableStateOf(REPORT_REASONS.first()) }
    var details by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CosmicSurface,
        titleContentColor = StarlightText,
        textContentColor = StarlightText,
        title = { Text("Report \"$targetTitle\"") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                REPORT_REASONS.forEach { r ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (reason == r) ErrorCoral.copy(alpha = 0.16f) else DeepSpaceBg)
                            .clickable { reason = r }
                            .padding(10.dp),
                    ) {
                        Text(r, color = if (reason == r) ErrorCoral else StarlightText, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it.take(400) },
                    label = { Text("Additional details (optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (busy) return@Button
                    busy = true
                    scope.launch {
                        onSubmit(reason, details)
                        busy = false
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ErrorCoral, contentColor = DeepSpaceBg),
            ) {
                Text("Submit Report", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = MutedSlate) }
        },
    )
}
