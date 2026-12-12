package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BattleChallengeParams
import com.example.data.model.DAILY_IQ_BASE_VP
import com.example.data.model.DAILY_IQ_VIP_VP
import com.example.data.model.GradeWarsWeek
import com.example.data.model.IqScore
import com.example.data.model.IqTest
import com.example.data.model.UserProfile
import com.example.data.model.getCosmicRankBadge
import com.example.data.model.getIqTestTimeLimit
import com.example.data.model.getIqTestTitle
import com.example.data.model.getTodayIsoDate
import com.example.data.model.normalizeIqTestQuestions
import com.example.ui.components.CosmicRankPill
import com.example.ui.components.GlassCard
import com.example.ui.components.IqLeaderboardSection
import com.example.ui.components.NeonConfettiBurst
import com.example.ui.components.buildBattleInviteUrl
import com.example.ui.components.copyTextToClipboard
import com.example.ui.components.shareViaWhatsApp
import com.example.ui.state.VendyViewModel
import com.example.ui.theme.CosmicCardBorder
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightText
import com.example.ui.theme.WhatsAppGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class QuizPhase { LOBBY, PLAYING, RESULTS }

@Composable
fun DailyIqScreen(
    vm: VendyViewModel,
    activeTests: List<IqTest>,
    todayScore: IqScore?,
    weeklyScores: List<IqScore>,
    gradeWars: GradeWarsWeek,
    battleChallenge: BattleChallengeParams?,
    profile: UserProfile?,
    selectedGrade: String,
    dataSaver: Boolean,
    isSignedIn: Boolean,
    isVip: Boolean,
    isOwnerAdmin: Boolean,
    pendingReferrals: Int,
    onOpenWallet: () -> Unit,
    onOpenVip: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val matchingTests = remember(activeTests, selectedGrade, battleChallenge) {
        val gradeMatched = activeTests.filter { t ->
            selectedGrade == "All Grades" || t.grade == "All Grades" || t.grade == selectedGrade
        }
        val base = if (gradeMatched.isNotEmpty()) gradeMatched else activeTests
        if (battleChallenge != null) {
            val challenged = activeTests.firstOrNull { it.id == battleChallenge.battleTestId }
            if (challenged != null) listOf(challenged) + base.filterNot { it.id == challenged.id }
            else base
        } else base
    }

    var selectedTestId by remember(matchingTests, battleChallenge) {
        mutableStateOf(battleChallenge?.battleTestId ?: matchingTests.firstOrNull()?.id)
    }
    val activeTest = remember(matchingTests, selectedTestId) {
        matchingTests.firstOrNull { it.id == selectedTestId } ?: matchingTests.firstOrNull()
    }

    LaunchedEffect(activeTest?.id) {
        vm.setSelectedIqTestId(activeTest?.id)
    }

    var phase by remember(activeTest?.id) { mutableStateOf(QuizPhase.LOBBY) }
    var currentQIdx by remember(activeTest?.id) { mutableIntStateOf(0) }
    val selectedAnswers = remember(activeTest?.id) { mutableStateMapOf<Int, Int>() }
    var elapsedSeconds by remember(activeTest?.id) { mutableDoubleStateOf(0.0) }
    var startEpochMs by remember(activeTest?.id) { mutableStateOf(0L) }
    var submitBusy by remember { mutableStateOf(false) }
    var lastResultScore by remember { mutableStateOf<IqScore?>(null) }
    var breakdownExpanded by remember { mutableStateOf(false) }
    var confettiTick by remember { mutableIntStateOf(0) }
    var spinBusy by remember { mutableStateOf(false) }
    var refBusy by remember { mutableStateOf(false) }

    val questions = remember(activeTest) {
        activeTest?.let { normalizeIqTestQuestions(it) } ?: emptyList()
    }
    val timeLimitSec = remember(activeTest) {
        activeTest?.let { getIqTestTimeLimit(it) } ?: 90
    }

    // Precision 50ms quiz timer
    suspend fun finishQuizNow() {
        val test = activeTest ?: return
        if (submitBusy || phase != QuizPhase.PLAYING) return
        submitBusy = true
        val finalElapsed = ((System.currentTimeMillis() - startEpochMs).coerceAtLeast(200L) / 1000.0)
            .coerceAtMost(timeLimitSec.toDouble())
        var correctCount = 0
        questions.forEachIndexed { idx, q ->
            if (selectedAnswers[idx] == q.correctIndex) correctCount++
        }
        val res = vm.submitDailyIqScore(test, correctCount, questions.size, finalElapsed)
        submitBusy = false
        if (res.success && res.scoreDoc != null) {
            lastResultScore = res.scoreDoc
            phase = QuizPhase.RESULTS
            confettiTick++
        } else if (res.reason == "already_played_today" && res.scoreDoc != null) {
            lastResultScore = res.scoreDoc
            phase = QuizPhase.RESULTS
        } else if (res.reason == "needs_access") {
            phase = QuizPhase.LOBBY
            onOpenVip()
        } else if (res.reason == "auth_required") {
            phase = QuizPhase.LOBBY
            onOpenWallet()
        }
    }

    LaunchedEffect(phase, startEpochMs, timeLimitSec) {
        if (phase == QuizPhase.PLAYING && startEpochMs > 0L) {
            while (phase == QuizPhase.PLAYING) {
                val secs = (System.currentTimeMillis() - startEpochMs) / 1000.0
                elapsedSeconds = secs
                if (secs >= timeLimitSec) {
                    finishQuizNow()
                    break
                }
                delay(50)
            }
        }
    }

    val effectiveResult = lastResultScore ?: todayScore
    val hasAccess = isVip || isOwnerAdmin || (profile?.iqCredit ?: 0L) >= 1L
    val spunToday = profile?.lastSpinDate == getTodayIsoDate()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 1v1 Battle Challenge Incoming Banner
            if (battleChallenge != null) {
                item {
                    GlassCard(
                        borderColor = SolarGold.copy(alpha = 0.75f),
                        containerColor = SolarGold.copy(alpha = 0.14f),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("⚔️ 1v1 Battle Challenge!", color = SolarGold, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                                Text(
                                    text = "${battleChallenge.challenger} scored ${battleChallenge.targetScore} in ${String.format(java.util.Locale.US, "%.1f", battleChallenge.targetTime)}s. Beat them!",
                                    color = StarlightText,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            IconButton(onClick = { vm.clearBattleChallenge() }) {
                                Icon(Icons.Rounded.Close, "Dismiss challenge", tint = MutedSlate)
                            }
                        }
                    }
                }
            }

            // Daily Cosmic Spin & Referral IQ Credits Strip
            if (isSignedIn && profile != null) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        GlassCard(
                            borderColor = NeonCyan.copy(alpha = 0.45f),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Casino, null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                                    Text("Cosmic Spin", color = StarlightText, style = MaterialTheme.typography.titleSmall)
                                }
                                Text(
                                    text = if (spunToday) "Spun today!" else "Win +1 IQ Credit & VP",
                                    color = MutedSlate,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Button(
                                    onClick = {
                                        if (spinBusy || spunToday) return@Button
                                        spinBusy = true
                                        scope.launch {
                                            val res = vm.claimDailySpin()
                                            spinBusy = false
                                            if (res != null) {
                                                confettiTick++
                                                vm.emitToast(res.label)
                                            }
                                        }
                                    },
                                    enabled = !spunToday && !spinBusy,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (spunToday) CosmicSurfaceElevated else NeonCyan,
                                        contentColor = if (spunToday) MutedSlate else DeepSpaceBg,
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("daily_spin_button"),
                                ) {
                                    Text(if (spunToday) "Used Today" else "Spin Free", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        GlassCard(
                            borderColor = ElectricViolet.copy(alpha = 0.45f),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("IQ Credits: ${profile.iqCredit}", color = ElectricViolet, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                                Text(
                                    text = "Code: ${profile.referralCode} • Unclaimed: $pendingReferrals",
                                    color = MutedSlate,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Button(
                                    onClick = {
                                        if (pendingReferrals > 0 && !refBusy) {
                                            refBusy = true
                                            scope.launch {
                                                val res = vm.claimReferralBonus()
                                                refBusy = false
                                                if (res != null) {
                                                    confettiTick++
                                                    vm.emitToast("+${res.creditsAwarded} IQ Credits & +${res.vpAwarded} VP!")
                                                }
                                            }
                                        } else {
                                            copyTextToClipboard(context, "Vendy Referral Code", profile.referralCode)
                                            vm.emitToast("Copied code ${profile.referralCode} — share with friends!")
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet, contentColor = StarlightText),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = if (pendingReferrals > 0) "Claim +$pendingReferrals" else "Copy Code",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quiz Switcher Chips if multiple active quizzes exist
            if (matchingTests.size > 1 && phase == QuizPhase.LOBBY) {
                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        matchingTests.forEach { t ->
                            FilterChip(
                                selected = activeTest?.id == t.id,
                                onClick = { selectedTestId = t.id },
                                label = { Text("${getIqTestTitle(t)} (${t.grade})", fontSize = 12.sp) },
                            )
                        }
                    }
                }
            }

            // Main Quiz Arena Card
            item {
                if (activeTest == null || questions.isEmpty()) {
                    GlassCard(borderColor = ElectricViolet.copy(alpha = 0.45f), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Psychology, null, tint = NeonCyan)
                                Text("Daily IQ Arena", style = MaterialTheme.typography.headlineSmall, color = StarlightText)
                            }
                            Text(
                                text = "No active Daily IQ challenge is published for $selectedGrade right now. Check back soon or compete on the Weekly Leaderboard below!",
                                color = MutedSlate,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                } else when {
                    // Show Results if user just finished OR already completed today's official ranked run
                    phase == QuizPhase.RESULTS || (phase == QuizPhase.LOBBY && todayScore != null) -> {
                        val result = effectiveResult ?: todayScore!!
                        val rankBadge = getCosmicRankBadge(result.score, result.totalQuestions, result.isVip)
                        val challengeTarget = battleChallenge ?: result.battleChallenger?.let {
                            BattleChallengeParams(
                                battleTestId = result.testId,
                                challenger = it,
                                targetScore = result.battleTargetScore ?: 0,
                                targetTime = result.battleTargetTime ?: 60.0,
                            )
                        }

                        GlassCard(
                            borderColor = NeonCyan.copy(alpha = 0.65f),
                            cornerRadius = 22.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("Ranked Attempt Recorded", color = NeonCyan, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                                    CosmicRankPill(rankBadge)
                                }

                                // 1v1 Head-to-Head Battle Verdict Banner
                                if (challengeTarget != null) {
                                    val beatScore = result.score > challengeTarget.targetScore
                                    val tiedScoreWonTime = result.score == challengeTarget.targetScore &&
                                        result.completionTimeSeconds < challengeTarget.targetTime
                                    val exactDraw = result.score == challengeTarget.targetScore &&
                                        kotlin.math.abs(result.completionTimeSeconds - challengeTarget.targetTime) < 0.05
                                    val victory = beatScore || tiedScoreWonTime
                                    val verdictTitle = when {
                                        beatScore -> "🏆 1v1 BATTLE VICTORY!"
                                        tiedScoreWonTime -> "⚡ SPEED TIE-BREAKER VICTORY!"
                                        exactDraw -> "🤝 1v1 BATTLE DRAW!"
                                        else -> "⚔️ 1v1 BATTLE DEFEAT"
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (victory) NeonCyan.copy(alpha = 0.16f) else if (exactDraw) SolarGold.copy(alpha = 0.16f) else ErrorCoral.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, if (victory) NeonCyan else if (exactDraw) SolarGold else ErrorCoral),
                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(verdictTitle, color = StarlightText, fontWeight = FontWeight.ExtraBold)
                                            Text(
                                                text = "You: ${result.score}/${result.totalQuestions} in ${String.format(java.util.Locale.US, "%.1f", result.completionTimeSeconds)}s  vs  ${challengeTarget.challenger}: ${challengeTarget.targetScore}/${result.totalQuestions} in ${String.format(java.util.Locale.US, "%.1f", challengeTarget.targetTime)}s",
                                                color = StarlightText,
                                                style = MaterialTheme.typography.bodySmall,
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    ResultMetricTile("Exact Score", "${result.score}/${result.totalQuestions}", NeonCyan, Modifier.weight(1f))
                                    ResultMetricTile("Exact Time", "${String.format(java.util.Locale.US, "%.1f", result.completionTimeSeconds)}s", ElectricViolet, Modifier.weight(1f))
                                    ResultMetricTile("Reward", "+${result.vpEarned} VP", SolarGold, Modifier.weight(1f))
                                }

                                val battleUrl = buildBattleInviteUrl(
                                    testId = result.testId,
                                    challenger = result.username,
                                    score = result.score,
                                    timeSeconds = result.completionTimeSeconds,
                                )

                                Button(
                                    onClick = {
                                        shareViaWhatsApp(
                                            context,
                                            "I scored ${result.score}/${result.totalQuestions} in ${String.format(java.util.Locale.US, "%.1f", result.completionTimeSeconds)}s on \"${result.testTitle}\" in Vendy Daily IQ! Think you can beat my time? $battleUrl",
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = DeepSpaceBg),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("challenge_friend_whatsapp_button"),
                                ) {
                                    Icon(Icons.Rounded.Share, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Challenge a Friend via WhatsApp", fontWeight = FontWeight.ExtraBold)
                                }

                                OutlinedButton(
                                    onClick = {
                                        copyTextToClipboard(context, "Vendy 1v1 Battle Link", battleUrl)
                                        vm.emitToast("Copied 1v1 Battle Link!")
                                    },
                                    border = BorderStroke(1.dp, CosmicCardBorder),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, null, tint = StarlightText, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Copy 1v1 Battle Link", color = StarlightText)
                                }

                                // Question Breakdown
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { breakdownExpanded = !breakdownExpanded }
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("Question Breakdown (${questions.size})", style = MaterialTheme.typography.titleSmall, color = StarlightText)
                                    Icon(if (breakdownExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, tint = MutedSlate)
                                }
                                if (breakdownExpanded) {
                                    questions.forEachIndexed { qIdx, q ->
                                        GlassCard(containerColor = DeepSpaceBg) {
                                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text("Q${qIdx + 1}: ${q.question}", color = StarlightText, style = MaterialTheme.typography.titleSmall)
                                                val correctOpt = q.options.getOrNull(q.correctIndex).orEmpty()
                                                Text("Answer: $correctOpt", color = NeonCyan, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                                if (!q.explanation.isNullOrBlank()) {
                                                    Text(q.explanation, color = MutedSlate, style = MaterialTheme.typography.bodySmall)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    phase == QuizPhase.LOBBY -> {
                        val rewardVp = if (isVip || isOwnerAdmin) DAILY_IQ_VIP_VP else DAILY_IQ_BASE_VP
                        GlassCard(
                            borderColor = ElectricViolet.copy(alpha = 0.6f),
                            cornerRadius = 22.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("${activeTest.grade} • ${questions.size} Questions", color = NeonCyan, style = MaterialTheme.typography.labelLarge)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Timer, null, tint = SolarGold, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("${timeLimitSec}s limit", color = SolarGold, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                                Text(getIqTestTitle(activeTest), style = MaterialTheme.typography.headlineSmall, color = StarlightText)
                                Text(
                                    text = "Complete your ranked attempt once per day for +$rewardVp VP, Grade Wars points, and Friday VIP Cash Prize ranking.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSlate,
                                )

                                Button(
                                    onClick = {
                                        if (!isSignedIn) {
                                            onOpenWallet()
                                        } else if (!hasAccess) {
                                            onOpenVip()
                                        } else {
                                            selectedAnswers.clear()
                                            currentQIdx = 0
                                            elapsedSeconds = 0.0
                                            startEpochMs = System.currentTimeMillis()
                                            phase = QuizPhase.PLAYING
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSignedIn && !hasAccess) SolarGold else NeonCyan,
                                        contentColor = DeepSpaceBg,
                                    ),
                                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("start_daily_iq_button"),
                                ) {
                                    if (isSignedIn && !hasAccess) {
                                        Icon(Icons.Rounded.WorkspacePremium, null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Unlock with VIP (R34/mo) or Referral Credit", fontWeight = FontWeight.ExtraBold)
                                    } else {
                                        Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = if (!isSignedIn) "Sign In to Play Daily IQ" else "Start Ranked Challenge (+$rewardVp VP)",
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    phase == QuizPhase.PLAYING -> {
                        val remaining = (timeLimitSec - elapsedSeconds).coerceAtLeast(0.0)
                        val mins = (remaining.toInt() / 60)
                        val secs = remaining % 60.0
                        val timerLabel = String.format(java.util.Locale.US, "%02d:%04.1f", mins, secs)
                        val q = questions[currentQIdx.coerceIn(0, questions.lastIndex)]
                        val chosen = selectedAnswers[currentQIdx]

                        GlassCard(
                            borderColor = NeonCyan.copy(alpha = 0.65f),
                            cornerRadius = 22.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Question ${currentQIdx + 1} of ${questions.size}",
                                        color = NeonCyan,
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (remaining < 15.0) ErrorCoral.copy(alpha = 0.2f) else SolarGold.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, if (remaining < 15.0) ErrorCoral else SolarGold),
                                    ) {
                                        Text(
                                            text = timerLabel,
                                            color = if (remaining < 15.0) ErrorCoral else SolarGold,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        )
                                    }
                                }

                                // Dual Timer + Question Progress Bars
                                LinearProgressIndicator(
                                    progress = { (remaining / timeLimitSec.toDouble()).toFloat().coerceIn(0f, 1f) },
                                    color = if (remaining < 15.0) ErrorCoral else SolarGold,
                                    trackColor = DeepSpaceBg,
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                                )
                                LinearProgressIndicator(
                                    progress = { ((currentQIdx + 1).toFloat() / questions.size.toFloat()).coerceIn(0f, 1f) },
                                    color = NeonCyan,
                                    trackColor = DeepSpaceBg,
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                                )

                                Text(q.question, style = MaterialTheme.typography.titleLarge, color = StarlightText)

                                val letters = listOf("A", "B", "C", "D")
                                q.options.forEachIndexed { optIdx, optText ->
                                    val selected = chosen == optIdx
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (selected) NeonCyan.copy(alpha = 0.18f) else DeepSpaceBg)
                                            .border(
                                                width = if (selected) 2.dp else 1.dp,
                                                color = if (selected) NeonCyan else CosmicCardBorder,
                                                shape = RoundedCornerShape(14.dp),
                                            )
                                            .clickable { selectedAnswers[currentQIdx] = optIdx }
                                            .padding(14.dp)
                                            .testTag("iq_option_${currentQIdx}_$optIdx"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (selected) NeonCyan else CosmicSurfaceElevated),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = letters.getOrElse(optIdx) { "${optIdx + 1}" },
                                                color = if (selected) DeepSpaceBg else StarlightText,
                                                fontWeight = FontWeight.ExtraBold,
                                            )
                                        }
                                        Text(optText, color = StarlightText, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    if (currentQIdx > 0) {
                                        OutlinedButton(
                                            onClick = { currentQIdx-- },
                                            border = BorderStroke(1.dp, CosmicCardBorder),
                                            modifier = Modifier.weight(1f).height(48.dp),
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = StarlightText, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Previous", color = StarlightText)
                                        }
                                    }
                                    if (currentQIdx < questions.lastIndex) {
                                        Button(
                                            onClick = { currentQIdx++ },
                                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceBg),
                                            modifier = Modifier.weight(1f).height(48.dp),
                                        ) {
                                            Text("Next", fontWeight = FontWeight.Bold)
                                            Spacer(Modifier.width(4.dp))
                                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, modifier = Modifier.size(16.dp))
                                        }
                                    } else {
                                        Button(
                                            onClick = { scope.launch { finishQuizNow() } },
                                            enabled = !submitBusy,
                                            colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = DeepSpaceBg),
                                            modifier = Modifier.weight(1f).height(48.dp).testTag("submit_daily_iq_button"),
                                        ) {
                                            if (submitBusy) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = DeepSpaceBg, strokeWidth = 2.dp)
                                            else Text("Submit Final Answers", fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Friday Cash Prize Leaderboard & Live Grade Wars
            item {
                IqLeaderboardSection(
                    weeklyScores = weeklyScores,
                    gradeWars = gradeWars,
                    selectedGrade = selectedGrade,
                    currentUid = profile?.uid,
                )
            }
        }

        NeonConfettiBurst(triggerKey = confettiTick, dataSaver = dataSaver)
    }
}

@Composable
private fun ResultMetricTile(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    GlassCard(borderColor = accent.copy(alpha = 0.4f), containerColor = DeepSpaceBg, modifier = modifier) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = accent, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            Text(label, color = MutedSlate, style = MaterialTheme.typography.labelSmall)
        }
    }
}
