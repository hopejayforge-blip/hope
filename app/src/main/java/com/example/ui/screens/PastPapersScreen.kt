package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Preview
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import coil.compose.AsyncImage
import com.example.data.model.PAPER_SUBJECTS
import com.example.data.model.PAPER_TERMS
import com.example.data.model.PastPaper
import com.example.data.model.matchesTermFilter
import com.example.ui.components.GlassCard
import com.example.ui.components.openExternalUrl
import com.example.ui.state.VendyViewModel
import com.example.ui.theme.CosmicCardBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightText
import kotlinx.coroutines.launch

@Composable
fun PastPapersScreen(
    vm: VendyViewModel,
    papers: List<PastPaper>,
    selectedGrade: String,
    dataSaver: Boolean,
    isVip: Boolean,
    onOpenVip: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var search by remember { mutableStateOf("") }
    var subjectFilter by remember { mutableStateOf("All") }
    var termFilter by remember { mutableStateOf("All") }
    var previewPaper by remember { mutableStateOf<PastPaper?>(null) }

    val filtered = remember(papers, selectedGrade, subjectFilter, termFilter, search) {
        val q = search.trim().lowercase()
        papers.filter { p ->
            val gradeOk = selectedGrade == "All Grades" || p.grade == selectedGrade
            val subjOk = subjectFilter == "All" || p.subject == subjectFilter
            val termOk = matchesTermFilter(p.term, termFilter)
            val qOk = q.isEmpty() || p.title.lowercase().contains(q) || p.subject.lowercase().contains(q)
            gradeOk && subjOk && termOk && qOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            GlassCard(borderColor = ElectricViolet.copy(alpha = 0.45f), cornerRadius = 22.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Description, null, tint = NeonCyan)
                        Text("Past Exam Papers & Memos", style = MaterialTheme.typography.headlineSmall, color = StarlightText)
                    }
                    Text(
                        text = "NSC, Prelim, and Term 1–3 question papers with official marking memos. VIP members earn +5 VP per download!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate,
                    )
                    if (!isVip) {
                        Button(
                            onClick = onOpenVip,
                            colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = DeepSpaceBg),
                        ) {
                            Icon(Icons.Rounded.WorkspacePremium, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Unlock All VIP Papers (R34/mo)", fontWeight = FontWeight.Bold)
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
                    placeholder = { Text("Search papers by subject or year...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = MutedSlate) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("papers_search_input"),
                )
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (listOf("All") + PAPER_SUBJECTS).forEach { s ->
                        FilterChip(selected = subjectFilter == s, onClick = { subjectFilter = s }, label = { Text(s, fontSize = 12.sp) })
                    }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (listOf("All") + PAPER_TERMS).forEach { t ->
                        FilterChip(selected = termFilter == t, onClick = { termFilter = t }, label = { Text(t, fontSize = 12.sp) })
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("No past papers published for this filter yet", style = MaterialTheme.typography.titleMedium, color = StarlightText)
                        Text("Try selecting All Grades or another subject. Admins can publish new papers in the Owner Dashboard.", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { paper ->
                val locked = paper.isVipOnly && !isVip
                GlassCard(
                    borderColor = if (locked) SolarGold.copy(alpha = 0.4f) else NeonCyan.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("${paper.subject} • ${paper.grade} • ${paper.year}", color = NeonCyan, style = MaterialTheme.typography.labelMedium)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (paper.isVipOnly) SolarGold.copy(alpha = 0.16f) else NeonCyan.copy(alpha = 0.16f),
                            ) {
                                Text(
                                    text = if (paper.isVipOnly) "VIP" else "FREE",
                                    color = if (paper.isVipOnly) SolarGold else NeonCyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                        Text(paper.title, style = MaterialTheme.typography.titleMedium, color = StarlightText)
                        Text("Term: ${paper.term}", style = MaterialTheme.typography.bodySmall, color = MutedSlate)

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!paper.sampleUrl.isNullOrBlank()) {
                                OutlinedButton(
                                    onClick = { previewPaper = paper },
                                    border = BorderStroke(1.dp, CosmicCardBorder),
                                ) {
                                    Icon(Icons.Rounded.Preview, null, tint = StarlightText, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Preview", color = StarlightText, fontSize = 12.sp)
                                }
                            }
                            Button(
                                onClick = {
                                    if (locked) {
                                        onOpenVip()
                                    } else {
                                        openExternalUrl(context, paper.paperUrl)
                                        scope.launch { vm.awardVipPaperDownloadVp(paper.title) }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (locked) SolarGold else NeonCyan,
                                    contentColor = DeepSpaceBg,
                                ),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(if (locked) Icons.Rounded.Lock else Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(if (locked) "Unlock VIP" else "Question Paper", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            if (!paper.memoUrl.isNullOrBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        if (locked) onOpenVip()
                                        else {
                                            openExternalUrl(context, paper.memoUrl)
                                            scope.launch { vm.awardVipPaperDownloadVp("${paper.title} Memo") }
                                        }
                                    },
                                    border = BorderStroke(1.dp, ElectricViolet),
                                ) {
                                    Text("Memo", color = ElectricViolet, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    previewPaper?.let { p ->
        AlertDialog(
            onDismissRequest = { previewPaper = null },
            containerColor = CosmicSurface,
            titleContentColor = StarlightText,
            textContentColor = StarlightText,
            title = { Text("Free Sample: ${p.title}") },
            text = {
                val sUrl = p.sampleUrl.orEmpty()
                if (p.sampleType == "image" && !dataSaver && sUrl.isNotBlank()) {
                    AsyncImage(
                        model = sUrl,
                        contentDescription = "Sample page preview",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(12.dp)),
                    )
                } else {
                    Text(
                        text = if (dataSaver && p.sampleType == "image") {
                            "Data Saver is active. Open the preview link directly or disable Data Saver to view inline."
                        } else {
                            "Open the free sample PDF in your browser."
                        },
                        color = MutedSlate,
                    )
                }
            },
            confirmButton = {
                if (!p.sampleUrl.isNullOrBlank()) {
                    Button(
                        onClick = { openExternalUrl(context, p.sampleUrl) },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceBg),
                    ) {
                        Text("Open Sample")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { previewPaper = null }) { Text("Close", color = MutedSlate) }
            },
        )
    }
}
