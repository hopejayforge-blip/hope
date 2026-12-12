package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ToggleOff
import androidx.compose.material.icons.rounded.ToggleOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.DAILY_IQ_BASE_VP
import com.example.data.model.GRADE_OPTIONS
import com.example.data.model.IqTest
import com.example.data.model.PAPER_SUBJECTS
import com.example.data.model.PAPER_TERMS
import com.example.data.model.PastPaper
import com.example.data.model.QuizQuestion
import com.example.data.model.STUDENT_GRADES
import com.example.data.model.VideoLesson
import com.example.data.model.extractYouTubeId
import com.example.data.model.getIqTestTimeLimit
import com.example.data.model.getIqTestTitle
import com.example.data.model.getYouTubeThumbnailUrl
import com.example.data.model.normalizeIqTestQuestions
import com.example.ui.state.VendyViewModel
import com.example.ui.theme.CosmicCardBorder
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightText
import kotlinx.coroutines.launch

@Composable
fun AdminPastPapersSection(
    vm: VendyViewModel,
    papers: List<PastPaper>,
) {
    val scope = rememberCoroutineScope()
    var editingId by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("Mathematics") }
    var grade by remember { mutableStateOf("Grade 12") }
    var yearText by remember { mutableStateOf("2025") }
    var term by remember { mutableStateOf("Final NSC") }
    var paperUrl by remember { mutableStateOf("") }
    var memoUrl by remember { mutableStateOf("") }
    var sampleUrl by remember { mutableStateOf("") }
    var sampleType by remember { mutableStateOf("pdf") }
    var isVipOnly by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }

    fun reset() {
        editingId = null
        title = ""
        subject = "Mathematics"
        grade = "Grade 12"
        yearText = "2025"
        term = "Final NSC"
        paperUrl = ""
        memoUrl = ""
        sampleUrl = ""
        sampleType = "pdf"
        isVipOnly = true
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassCard(borderColor = NeonCyan.copy(alpha = 0.45f)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (editingId == null) "Publish Past Exam Paper" else "Edit Past Exam Paper",
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonCyan,
                )
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Paper Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PAPER_SUBJECTS.forEach { s -> FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s, fontSize = 11.sp) }) }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    STUDENT_GRADES.forEach { g -> FilterChip(selected = grade == g, onClick = { grade = g }, label = { Text(g, fontSize = 11.sp) }) }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PAPER_TERMS.forEach { t -> FilterChip(selected = term == t, onClick = { term = t }, label = { Text(t, fontSize = 11.sp) }) }
                }
                OutlinedTextField(
                    value = yearText,
                    onValueChange = { yearText = it },
                    label = { Text("Exam Year") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(value = paperUrl, onValueChange = { paperUrl = it }, label = { Text("Question Paper URL (https://...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = memoUrl, onValueChange = { memoUrl = it }, label = { Text("Memo URL (Optional https://...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = sampleUrl, onValueChange = { sampleUrl = it }, label = { Text("Free Sample URL (Optional https://...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("VIP Only Access", color = StarlightText)
                    Switch(checked = isVipOnly, onCheckedChange = { isVipOnly = it })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (busy) return@Button
                            busy = true
                            scope.launch {
                                val ok = vm.adminSavePaper(editingId, title, subject, grade, yearText.toIntOrNull() ?: 2025, term, paperUrl, memoUrl, sampleUrl, sampleType, isVipOnly)
                                busy = false
                                if (ok) reset()
                            }
                        },
                        enabled = !busy,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepSpaceBg),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(if (editingId == null) "Publish Paper" else "Update Paper", fontWeight = FontWeight.Bold)
                    }
                    if (editingId != null) {
                        OutlinedButton(onClick = ::reset) { Text("Cancel") }
                    }
                }
            }
        }

        papers.forEach { p ->
            GlassCard(containerColor = DeepSpaceBg) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(p.title, style = MaterialTheme.typography.titleSmall, color = StarlightText)
                        Text("${p.grade} • ${p.subject} • ${p.year} • ${if (p.isVipOnly) "VIP" else "Free"}", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    }
                    IconButton(onClick = {
                        editingId = p.id; title = p.title; subject = p.subject; grade = p.grade; yearText = p.year.toString()
                        term = p.term; paperUrl = p.paperUrl; memoUrl = p.memoUrl.orEmpty(); sampleUrl = p.sampleUrl.orEmpty(); isVipOnly = p.isVipOnly
                    }) { Icon(Icons.Rounded.Edit, "Edit Paper", tint = NeonCyan) }
                    IconButton(onClick = { vm.adminDeletePaper(p.id) }) { Icon(Icons.Rounded.Delete, "Delete Paper", tint = ErrorCoral) }
                }
            }
        }
    }
}

@Composable
fun AdminVideoLessonsSection(
    vm: VendyViewModel,
    videos: List<VideoLesson>,
) {
    val scope = rememberCoroutineScope()
    var editingId by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("Mathematics") }
    var grade by remember { mutableStateOf("Grade 12") }
    var duration by remember { mutableStateOf("18 min") }
    var videoUrl by remember { mutableStateOf("") }
    var isVipOnly by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    val previewYtId = extractYouTubeId(videoUrl)

    fun reset() {
        editingId = null; title = ""; description = ""; subject = "Mathematics"; grade = "Grade 12"
        duration = "18 min"; videoUrl = ""; isVipOnly = false
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassCard(borderColor = ElectricViolet.copy(alpha = 0.45f)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (editingId == null) "Publish YouTube Video Lesson" else "Edit Video Lesson", style = MaterialTheme.typography.titleMedium, color = ElectricViolet)
                OutlinedTextField(value = videoUrl, onValueChange = { videoUrl = it }, label = { Text("YouTube Link (https://youtube.com/...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (previewYtId != null) {
                    AsyncImage(
                        model = getYouTubeThumbnailUrl(previewYtId),
                        contentDescription = "YouTube preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(12.dp)),
                    )
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Lesson Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Summary / Topics") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PAPER_SUBJECTS.forEach { s -> FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s, fontSize = 11.sp) }) }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    STUDENT_GRADES.forEach { g -> FilterChip(selected = grade == g, onClick = { grade = g }, label = { Text(g, fontSize = 11.sp) }) }
                }
                OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Duration Label (e.g. 15 min)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("VIP Only Lesson", color = StarlightText)
                    Switch(checked = isVipOnly, onCheckedChange = { isVipOnly = it })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (busy) return@Button
                            busy = true
                            scope.launch {
                                val ok = vm.adminSaveVideo(editingId, title, description, subject, grade, duration, videoUrl, isVipOnly)
                                busy = false
                                if (ok) reset()
                            }
                        },
                        enabled = !busy,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet, contentColor = StarlightText),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(if (editingId == null) "Publish Lesson" else "Update Lesson", fontWeight = FontWeight.Bold)
                    }
                    if (editingId != null) OutlinedButton(onClick = ::reset) { Text("Cancel") }
                }
            }
        }

        videos.forEach { v ->
            GlassCard(containerColor = DeepSpaceBg) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(v.title, style = MaterialTheme.typography.titleSmall, color = StarlightText)
                        Text("${v.grade} • ${v.subject} • ${v.durationLabel}", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                    }
                    IconButton(onClick = {
                        editingId = v.id; title = v.title; description = v.description; subject = v.subject; grade = v.grade
                        duration = v.durationLabel; videoUrl = v.videoUrl; isVipOnly = v.isVipOnly
                    }) { Icon(Icons.Rounded.Edit, "Edit Video", tint = NeonCyan) }
                    IconButton(onClick = { vm.adminDeleteVideo(v.id) }) { Icon(Icons.Rounded.Delete, "Delete Video", tint = ErrorCoral) }
                }
            }
        }
    }
}

private data class DraftQuestion(
    val question: String = "",
    val optA: String = "",
    val optB: String = "",
    val optC: String = "",
    val optD: String = "",
    val correctIndex: Int = 0,
    val explanation: String = "",
)

@Composable
fun AdminDailyIqSection(
    vm: VendyViewModel,
    tests: List<IqTest>,
) {
    val scope = rememberCoroutineScope()
    var editingId by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("") }
    var grade by remember { mutableStateOf("All Grades") }
    var timeLimitText by remember { mutableStateOf("120") }
    var activeOnCreate by remember { mutableStateOf(true) }
    val draftQuestions = remember { mutableStateListOf(DraftQuestion()) }
    var busy by remember { mutableStateOf(false) }

    fun reset() {
        editingId = null
        title = ""
        grade = "All Grades"
        timeLimitText = "120"
        activeOnCreate = true
        draftQuestions.clear()
        draftQuestions.add(DraftQuestion())
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassCard(borderColor = SolarGold.copy(alpha = 0.55f)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (editingId == null) "Daily IQ Quiz Creator" else "Edit Daily IQ Quiz",
                    style = MaterialTheme.typography.titleMedium,
                    color = SolarGold,
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(120) },
                    label = { Text("Quiz Title") },
                    placeholder = { Text("e.g. Friday Speed Math & Logic Sprint") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_iq_title_input"),
                )
                Text("Target Grade", style = MaterialTheme.typography.labelMedium, color = MutedSlate)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GRADE_OPTIONS.forEach { g ->
                        FilterChip(selected = grade == g, onClick = { grade = g }, label = { Text(g, fontSize = 11.sp) })
                    }
                }
                OutlinedTextField(
                    value = timeLimitText,
                    onValueChange = { timeLimitText = it },
                    label = { Text("Time Limit (Seconds)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text("Questions (${draftQuestions.size}/15)", style = MaterialTheme.typography.titleSmall, color = StarlightText)
                draftQuestions.forEachIndexed { idx, dq ->
                    GlassCard(borderColor = CosmicCardBorder, containerColor = DeepSpaceBg) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Question ${idx + 1}", color = NeonCyan, style = MaterialTheme.typography.titleSmall)
                                if (draftQuestions.size > 1) {
                                    IconButton(onClick = { draftQuestions.removeAt(idx) }) {
                                        Icon(Icons.Rounded.Delete, "Remove question", tint = ErrorCoral)
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = dq.question,
                                onValueChange = { draftQuestions[idx] = dq.copy(question = it.take(300)) },
                                label = { Text("Question Prompt") },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = dq.optA, onValueChange = { draftQuestions[idx] = dq.copy(optA = it.take(160)) }, label = { Text("Option A") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = dq.optB, onValueChange = { draftQuestions[idx] = dq.copy(optB = it.take(160)) }, label = { Text("Option B") }, singleLine = true, modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = dq.optC, onValueChange = { draftQuestions[idx] = dq.copy(optC = it.take(160)) }, label = { Text("Option C") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = dq.optD, onValueChange = { draftQuestions[idx] = dq.copy(optD = it.take(160)) }, label = { Text("Option D") }, singleLine = true, modifier = Modifier.weight(1f))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Correct:", color = MutedSlate, fontSize = 12.sp)
                                listOf("A", "B", "C", "D").forEachIndexed { optIdx, letter ->
                                    FilterChip(
                                        selected = dq.correctIndex == optIdx,
                                        onClick = { draftQuestions[idx] = dq.copy(correctIndex = optIdx) },
                                        label = { Text(letter, fontWeight = FontWeight.Bold) },
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = dq.explanation,
                                onValueChange = { draftQuestions[idx] = dq.copy(explanation = it.take(400)) },
                                label = { Text("Explanation (Optional)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }

                if (draftQuestions.size < 15) {
                    OutlinedButton(
                        onClick = { draftQuestions.add(DraftQuestion()) },
                        border = BorderStroke(1.dp, NeonCyan),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.Add, null, tint = NeonCyan)
                        Spacer(Modifier.width(6.dp))
                        Text("Add Question (${draftQuestions.size}/15)", color = NeonCyan)
                    }
                }

                if (editingId == null) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Activate Immediately as Today's Quiz", color = StarlightText, style = MaterialTheme.typography.bodySmall)
                        Switch(checked = activeOnCreate, onCheckedChange = { activeOnCreate = it })
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (busy) return@Button
                            busy = true
                            val qs = draftQuestions.map { dq ->
                                val opts = listOf(dq.optA, dq.optB, dq.optC, dq.optD).map { it.trim() }.filter { it.isNotEmpty() }
                                QuizQuestion(dq.question, opts, dq.correctIndex.coerceIn(0, maxOf(0, opts.lastIndex)), dq.explanation)
                            }
                            scope.launch {
                                val ok = vm.adminSaveIqTest(
                                    editingId = editingId,
                                    title = title,
                                    grade = grade,
                                    timeLimitSeconds = timeLimitText.toIntOrNull() ?: 120,
                                    questions = qs,
                                    vpReward = DAILY_IQ_BASE_VP,
                                    active = activeOnCreate,
                                )
                                busy = false
                                if (ok) reset()
                            }
                        },
                        enabled = !busy,
                        colors = ButtonDefaults.buttonColors(containerColor = SolarGold, contentColor = DeepSpaceBg),
                        modifier = Modifier.weight(1f).testTag("admin_save_iq_button"),
                    ) {
                        Text(if (editingId == null) "Publish Daily IQ Quiz" else "Save Quiz Changes", fontWeight = FontWeight.ExtraBold)
                    }
                    if (editingId != null) OutlinedButton(onClick = ::reset) { Text("Cancel") }
                }
            }
        }

        // Created Quizzes List with Activate Today's Quiz toggle & Delete
        Text("Created Quizzes (${tests.size})", style = MaterialTheme.typography.titleMedium, color = StarlightText)
        tests.forEach { test ->
            val qs = normalizeIqTestQuestions(test)
            GlassCard(
                borderColor = if (test.active) NeonCyan.copy(alpha = 0.65f) else CosmicCardBorder,
                containerColor = DeepSpaceBg,
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(getIqTestTitle(test), style = MaterialTheme.typography.titleSmall, color = StarlightText)
                            Text("${test.grade} • ${qs.size} Qs • ${getIqTestTimeLimit(test)}s", color = MutedSlate, style = MaterialTheme.typography.bodySmall)
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (test.active) NeonCyan.copy(alpha = 0.16f) else CosmicCardBorder,
                        ) {
                            Text(
                                text = if (test.active) "ACTIVE TODAY" else "INACTIVE",
                                color = if (test.active) NeonCyan else MutedSlate,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = { vm.adminToggleIqTestActive(test.id, !test.active) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (test.active) CosmicCardBorder else NeonCyan,
                                contentColor = if (test.active) StarlightText else DeepSpaceBg,
                            ),
                            modifier = Modifier.weight(1f).testTag("toggle_iq_active_${test.id}"),
                        ) {
                            Icon(if (test.active) Icons.Rounded.ToggleOn else Icons.Rounded.ToggleOff, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(if (test.active) "Deactivate" else "Activate Today's Quiz", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = {
                            editingId = test.id
                            title = getIqTestTitle(test)
                            grade = test.grade
                            timeLimitText = getIqTestTimeLimit(test).toString()
                            draftQuestions.clear()
                            qs.forEach { q ->
                                draftQuestions.add(
                                    DraftQuestion(
                                        question = q.question,
                                        optA = q.options.getOrElse(0) { "" },
                                        optB = q.options.getOrElse(1) { "" },
                                        optC = q.options.getOrElse(2) { "" },
                                        optD = q.options.getOrElse(3) { "" },
                                        correctIndex = q.correctIndex,
                                        explanation = q.explanation.orEmpty(),
                                    )
                                )
                            }
                        }) {
                            Icon(Icons.Rounded.Edit, "Edit Quiz", tint = SolarGold)
                        }
                        IconButton(onClick = { vm.adminDeleteIqTest(test.id) }) {
                            Icon(Icons.Rounded.Delete, "Delete Quiz", tint = ErrorCoral)
                        }
                    }
                }
            }
        }
    }
}
