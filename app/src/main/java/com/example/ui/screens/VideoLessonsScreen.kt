package com.example.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.PAPER_SUBJECTS
import com.example.data.model.UserProfile
import com.example.data.model.VideoLesson
import com.example.data.model.WEEKLY_FREE_VIDEO_LIMIT
import com.example.data.model.extractYouTubeId
import com.example.data.model.getYouTubeThumbnailUrl
import com.example.ui.components.GlassCard
import com.example.ui.components.openExternalUrl
import com.example.ui.components.shareViaWhatsApp
import com.example.ui.state.VendyViewModel
import com.example.ui.theme.CosmicCardBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightText
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.launch

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VideoLessonsScreen(
    vm: VendyViewModel,
    videos: List<VideoLesson>,
    completedVideoIds: List<String>,
    profile: UserProfile?,
    selectedGrade: String,
    dataSaver: Boolean,
    isVip: Boolean,
    isSignedIn: Boolean,
    onOpenWallet: () -> Unit,
    onOpenVip: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var search by remember { mutableStateOf("") }
    var subjectFilter by remember { mutableStateOf("All") }
    var activePlayerVideo by remember { mutableStateOf<VideoLesson?>(null) }

    val resetMs = profile?.weekResetDate?.toDate()?.time
    val needsReset = resetMs == null || System.currentTimeMillis() >= resetMs
    val weeklyWatchedCount = if (needsReset) 0 else (profile?.weeklyWatchedIds?.size ?: 0)
    val freeVideosRemaining = maxOf(0, WEEKLY_FREE_VIDEO_LIMIT - weeklyWatchedCount)

    val filtered = remember(videos, selectedGrade, subjectFilter, search) {
        val q = search.trim().lowercase()
        videos.filter { v ->
            val gradeOk = selectedGrade == "All Grades" || v.grade == selectedGrade
            val subjOk = subjectFilter == "All" || v.subject == subjectFilter
            val qOk = q.isEmpty() || v.title.lowercase().contains(q) || v.description.lowercase().contains(q)
            gradeOk && subjOk && qOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            GlassCard(borderColor = NeonCyan.copy(alpha = 0.45f), cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.OndemandVideo, null, tint = NeonCyan)
                        Text("Video Lessons", style = MaterialTheme.typography.headlineSmall, color = StarlightText)
                    }
                    Text(
                        text = "Curated curriculum walkthroughs. Earn +10 VP per completed lesson (+20 VP for VIPs)!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate,
                    )
                    if (!isVip) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = "$freeVideosRemaining of $WEEKLY_FREE_VIDEO_LIMIT Free Videos Left This Week",
                                    color = SolarGold,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                Text(
                                    text = "Upgrade",
                                    color = NeonCyan,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.clickable(onClick = onOpenVip),
                                )
                            }
                            LinearProgressIndicator(
                                progress = { freeVideosRemaining.toFloat() / WEEKLY_FREE_VIDEO_LIMIT.toFloat() },
                                color = SolarGold,
                                trackColor = CosmicSurfaceElevated,
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search lessons by topic or subject...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = MutedSlate) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("videos_search_input"),
                )
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (listOf("All") + PAPER_SUBJECTS).forEach { s ->
                        FilterChip(selected = subjectFilter == s, onClick = { subjectFilter = s }, label = { Text(s, fontSize = 12.sp) })
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No video lessons match your current grade or subject filters.",
                        color = MutedSlate,
                        modifier = Modifier.padding(24.dp),
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { video ->
                val ytId = extractYouTubeId(video.videoUrl)
                val completed = video.id in completedVideoIds
                val locked = video.isVipOnly && !isVip
                GlassCard(
                    borderColor = if (completed) NeonCyan.copy(alpha = 0.55f) else CosmicCardBorder,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        if (!dataSaver && ytId != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(175.dp)
                                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                                    .background(DeepSpaceBg)
                                    .clickable {
                                        if (locked) onOpenVip()
                                        else scope.launch {
                                            if (vm.checkAndTrackVideoWatch(video)) activePlayerVideo = video
                                        }
                                    },
                            ) {
                                AsyncImage(
                                    model = getYouTubeThumbnailUrl(ytId),
                                    contentDescription = video.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = DeepSpaceBg.copy(alpha = 0.8f),
                                    modifier = Modifier.align(Alignment.Center),
                                ) {
                                    Icon(
                                        imageVector = if (locked) Icons.Rounded.Lock else Icons.Rounded.PlayArrow,
                                        contentDescription = "Play video",
                                        tint = if (locked) SolarGold else NeonCyan,
                                        modifier = Modifier.padding(12.dp).size(28.dp),
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("${video.subject} • ${video.grade} • ${video.durationLabel}", color = NeonCyan, style = MaterialTheme.typography.labelMedium)
                                if (completed) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.CheckCircle, null, tint = NeonCyan, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text("Completed", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else if (video.isVipOnly) {
                                    Text("VIP ONLY", color = SolarGold, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                            Text(video.title, style = MaterialTheme.typography.titleMedium, color = StarlightText)
                            if (video.description.isNotBlank()) {
                                Text(video.description, style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        if (locked) {
                                            onOpenVip()
                                        } else {
                                            scope.launch {
                                                if (vm.checkAndTrackVideoWatch(video)) {
                                                    activePlayerVideo = video
                                                }
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (locked) SolarGold else NeonCyan,
                                        contentColor = DeepSpaceBg,
                                    ),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(if (locked) Icons.Rounded.Lock else Icons.Rounded.PlayArrow, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(if (locked) "Unlock VIP" else "Watch Lesson", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = {
                                        shareViaWhatsApp(context, "Study this ${video.grade} ${video.subject} lesson on Vendy: \"${video.title}\" ${video.videoUrl}")
                                    },
                                    border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.6f)),
                                ) {
                                    Icon(Icons.Rounded.Share, "Share on WhatsApp", tint = WhatsAppGreen, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    activePlayerVideo?.let { video ->
        val ytId = extractYouTubeId(video.videoUrl)
        val completed = video.id in completedVideoIds
        Dialog(
            onDismissRequest = { activePlayerVideo = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            GlassCard(
                borderColor = NeonCyan.copy(alpha = 0.55f),
                containerColor = CosmicSurface,
                cornerRadius = 22.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(video.title, style = MaterialTheme.typography.titleMedium, color = StarlightText, modifier = Modifier.weight(1f))
                        IconButton(onClick = { activePlayerVideo = null }) {
                            Icon(Icons.Rounded.Close, "Close Player", tint = MutedSlate)
                        }
                    }
                    if (ytId != null) {
                        AndroidView(
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.mediaPlaybackRequiresUserGesture = false
                                    webViewClient = WebViewClient()
                                    webChromeClient = WebChromeClient()
                                    loadUrl("https://www.youtube.com/embed/$ytId?rel=0&playsinline=1")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(14.dp)),
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (!isSignedIn) {
                                    activePlayerVideo = null
                                    onOpenWallet()
                                } else {
                                    scope.launch { vm.markVideoCompleted(video) }
                                }
                            },
                            enabled = !completed,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (completed) CosmicSurfaceElevated else NeonCyan,
                                contentColor = if (completed) MutedSlate else DeepSpaceBg,
                            ),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (completed) "Completed" else "Complete (+${if (isVip) 20 else 10} VP)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                            )
                        }
                        OutlinedButton(
                            onClick = { openExternalUrl(context, video.videoUrl) },
                            border = BorderStroke(1.dp, ElectricViolet),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, tint = ElectricViolet, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("YouTube", color = ElectricViolet, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
