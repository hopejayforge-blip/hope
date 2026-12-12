package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GRADE_OPTIONS
import com.example.data.model.GradeWarsWeek
import com.example.data.model.IqScore
import com.example.data.model.getCosmicRankBadge
import com.example.data.model.getTodayIsoDate
import com.example.ui.theme.CosmicCardBorder
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightText

private val SilverMedal = Color(0xFFE2E8F0)
private val BronzeMedal = Color(0xFFF59E0B)

@Composable
fun IqLeaderboardSection(
    weeklyScores: List<IqScore>,
    gradeWars: GradeWarsWeek,
    selectedGrade: String,
    currentUid: String?,
) {
    var timeWindow by remember { mutableStateOf("week") } // "today" | "week"
    var boardGradeFilter by remember(selectedGrade) { mutableStateOf(selectedGrade) }
    val todayKey = remember { getTodayIsoDate() }

    val gradeEntries = remember(gradeWars) {
        listOf(
            Triple("Grade 8", gradeWars.grade8Vp, NeonCyan),
            Triple("Grade 9", gradeWars.grade9Vp, ElectricViolet),
            Triple("Grade 10", gradeWars.grade10Vp, SolarGold),
            Triple("Grade 11", gradeWars.grade11Vp, Color(0xFF38BDF8)),
            Triple("Grade 12", gradeWars.grade12Vp, Color(0xFFF472B6)),
        )
    }
    val totalGradeVp = remember(gradeEntries) {
        maxOf(1L, gradeEntries.sumOf { it.second })
    }
    val leadingGrade = remember(gradeEntries) {
        gradeEntries.maxByOrNull { it.second }?.takeIf { it.second > 0L }?.first
    }

    val rankedPlayers = remember(weeklyScores, timeWindow, boardGradeFilter, todayKey) {
        val windowFiltered = weeklyScores.filter { s ->
            (timeWindow == "week" || s.dateKey == todayKey) &&
                (boardGradeFilter == "All Grades" || s.grade == boardGradeFilter)
        }
        val bestPerUser = mutableMapOf<String, IqScore>()
        windowFiltered.forEach { s ->
            val existing = bestPerUser[s.userId]
            val better = existing == null ||
                s.score > existing.score ||
                (s.score == existing.score && s.completionTimeSeconds < existing.completionTimeSeconds)
            if (better) bestPerUser[s.userId] = s
        }
        bestPerUser.values
            .sortedWith(compareByDescending<IqScore> { it.score }.thenBy { it.completionTimeSeconds })
            .take(20)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Friday Cash Prize Solar Gold Banner
        GlassCard(
            borderColor = SolarGold.copy(alpha = 0.7f),
            containerColor = SolarGold.copy(alpha = 0.12f),
            cornerRadius = 20.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(SolarGold, Color(0xFFF59E0B)))),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.EmojiEvents, "Friday Cash Prize", tint = DeepSpaceBg)
                }
                Column {
                    Text(
                        text = "Top 3 VIP Scorers Every Friday Win Real Cash Prizes!",
                        color = SolarGold,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "Ranked by highest exact score first, then fastest completion time.",
                        color = StarlightText,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }

        // Live Grade Wars Battle Bar
        GlassCard(borderColor = ElectricViolet.copy(alpha = 0.45f), cornerRadius = 20.dp) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Live Grade Wars", style = MaterialTheme.typography.titleMedium, color = StarlightText)
                        Text("Weekly VP earned across Grade 8–12", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    }
                    if (leadingGrade != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SolarGold.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, SolarGold.copy(alpha = 0.6f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.WorkspacePremium, null, tint = SolarGold, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("#1 $leadingGrade", color = SolarGold, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }

                // Multi-segment progress bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(50))
                        .background(DeepSpaceBg),
                ) {
                    gradeEntries.forEach { (_, vp, color) ->
                        val weight = maxOf(0.05f, vp.toFloat() / totalGradeVp.toFloat())
                        Box(
                            modifier = Modifier
                                .weight(weight)
                                .height(14.dp)
                                .background(color.copy(alpha = if (vp > 0L) 0.9f else 0.2f)),
                        )
                    }
                }

                // Per-grade breakdown rows
                gradeEntries.forEach { (gradeLabel, vp, color) ->
                    val pct = (vp.toFloat() / totalGradeVp.toFloat()).coerceIn(0f, 1f)
                    val isLeader = leadingGrade == gradeLabel
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = if (isLeader) "👑 $gradeLabel" else gradeLabel,
                            color = if (isLeader) SolarGold else StarlightText,
                            fontSize = 12.sp,
                            fontWeight = if (isLeader) FontWeight.ExtraBold else FontWeight.SemiBold,
                            modifier = Modifier.width(86.dp),
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(DeepSpaceBg),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(pct)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(color),
                            )
                        }
                        Text(
                            text = "$vp VP",
                            color = color,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(62.dp),
                        )
                    }
                }
            }
        }

        // Leaderboard Header + Toggles
        GlassCard(borderColor = NeonCyan.copy(alpha = 0.35f), cornerRadius = 20.dp) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Daily IQ Leaderboard", style = MaterialTheme.typography.titleMedium, color = StarlightText)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = timeWindow == "today",
                            onClick = { timeWindow = "today" },
                            label = { Text("Today", fontSize = 11.sp) },
                        )
                        FilterChip(
                            selected = timeWindow == "week",
                            onClick = { timeWindow = "week" },
                            label = { Text("This Week", fontSize = 11.sp) },
                        )
                    }
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    GRADE_OPTIONS.forEach { g ->
                        FilterChip(
                            selected = boardGradeFilter == g,
                            onClick = { boardGradeFilter = g },
                            label = { Text(g, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                                selectedLabelColor = NeonCyan,
                            ),
                        )
                    }
                }

                if (rankedPlayers.isEmpty()) {
                    Text(
                        text = "No ranked Daily IQ scores yet for this filter. Play today's quiz to claim Rank #1!",
                        color = MutedSlate,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 12.dp),
                    )
                } else {
                    rankedPlayers.forEachIndexed { idx, entry ->
                        val rank = idx + 1
                        val medalColor = when (rank) {
                            1 -> SolarGold
                            2 -> SilverMedal
                            3 -> BronzeMedal
                            else -> CosmicCardBorder
                        }
                        val isMe = currentUid != null && entry.userId == currentUid
                        val rankBadge = getCosmicRankBadge(entry.score, entry.totalQuestions, entry.isVip)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isMe) NeonCyan.copy(alpha = 0.12f) else DeepSpaceBg)
                                .border(
                                    width = if (rank <= 3 || isMe) 1.5.dp else 1.dp,
                                    color = if (rank <= 3) medalColor.copy(alpha = 0.7f) else if (isMe) NeonCyan.copy(alpha = 0.6f) else CosmicCardBorder,
                                    shape = RoundedCornerShape(14.dp),
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(if (rank <= 3) medalColor.copy(alpha = 0.22f) else CosmicSurfaceElevated),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "#$rank",
                                    color = if (rank <= 3) medalColor else MutedSlate,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = if (isMe) "${entry.username} (You)" else entry.username,
                                        color = StarlightText,
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    if (entry.isVip) VipCrownBadge(compact = true)
                                    if (entry.isFounder) FounderTrophyBadge()
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(entry.grade, color = MutedSlate, fontSize = 11.sp)
                                    CosmicRankPill(rankBadge)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Bolt, null, tint = NeonCyan, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "${entry.score}/${entry.totalQuestions}",
                                        color = NeonCyan,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Timer, null, tint = MutedSlate, modifier = Modifier.size(12.dp))
                                    Spacer(Modifier.width(2.dp))
                                    Text(
                                        text = "${String.format(java.util.Locale.US, "%.1f", entry.completionTimeSeconds)}s",
                                        color = MutedSlate,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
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
