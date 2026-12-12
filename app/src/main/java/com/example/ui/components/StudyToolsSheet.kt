package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FORMULA_SHEET
import com.example.data.model.evaluateScientificExpression
import com.example.data.model.formatCalcResult
import com.example.ui.theme.CosmicCardBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyToolsSheet(
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CosmicSurface,
        contentColor = StarlightText,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 420.dp, max = 660.dp)
                .padding(horizontal = 16.dp),
        ) {
            Text(
                text = "Study Toolkit",
                style = MaterialTheme.typography.headlineSmall,
                color = StarlightText,
            )
            Text(
                text = "Scientific calculator & Matric Math/Physics formula reference",
                style = MaterialTheme.typography.bodySmall,
                color = MutedSlate,
            )
            Spacer(Modifier.height(10.dp))

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = DeepSpaceBg,
                contentColor = NeonCyan,
                indicator = { tabPositions ->
                    SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = NeonCyan,
                    )
                },
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Calculate, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Calculator")
                        }
                    },
                    modifier = Modifier.testTag("study_tab_calculator"),
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Functions, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Formulas (${FORMULA_SHEET.size})")
                        }
                    },
                    modifier = Modifier.testTag("study_tab_formulas"),
                )
            }
            Spacer(Modifier.height(12.dp))

            if (selectedTab == 0) {
                ScientificCalculatorTab()
            } else {
                FormulaSheetTab()
            }
        }
    }
}

@Composable
private fun ScientificCalculatorTab() {
    var expression by remember { mutableStateOf("") }
    var displayResult by remember { mutableStateOf("0") }
    var isError by remember { mutableStateOf(false) }
    var isDegrees by remember { mutableStateOf(true) }
    var ansValue by remember { mutableDoubleStateOf(0.0) }
    val history = remember { mutableStateListOf<Pair<String, String>>() }

    fun evaluateNow() {
        val raw = expression.ifBlank { displayResult }
        if (raw.isBlank() || raw == "Error") return
        try {
            val value = evaluateScientificExpression(raw, isDegrees, ansValue)
            val formatted = formatCalcResult(value)
            displayResult = formatted
            ansValue = value
            isError = false
            history.add(0, raw to formatted)
            if (history.size > 5) history.removeAt(history.lastIndex)
        } catch (_: Exception) {
            displayResult = "Error"
            isError = true
        }
    }

    fun appendToken(token: String) {
        if (isError) {
            expression = ""
            isError = false
        }
        expression += token
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Display card
        GlassCard(
            borderColor = if (isError) ErrorCoral.copy(alpha = 0.6f) else NeonCyan.copy(alpha = 0.4f),
            containerColor = DeepSpaceBg,
            cornerRadius = 16.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            onClick = { isDegrees = !isDegrees },
                            shape = RoundedCornerShape(8.dp),
                            color = NeonCyan.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
                        ) {
                            Text(
                                text = if (isDegrees) "DEG" else "RAD",
                                color = NeonCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        Surface(
                            onClick = { appendToken("Ans") },
                            shape = RoundedCornerShape(8.dp),
                            color = CosmicSurfaceElevated,
                        ) {
                            Text(
                                text = "Ans = ${formatCalcResult(ansValue)}",
                                color = MutedSlate,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    if (history.isNotEmpty()) {
                        Text(
                            text = "${history.first().first} = ${history.first().second}",
                            color = MutedSlate,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .clickable { expression = history.first().first },
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = expression.ifBlank { " " },
                    color = MutedSlate,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 14.sp,
                    maxLines = 2,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = displayResult,
                    color = if (isError) ErrorCoral else StarlightText,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    maxLines = 1,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // Scientific function rows
        val sciRows = listOf(
            listOf("sin(" to "sin", "cos(" to "cos", "tan(" to "tan", "ln(" to "ln", "log(" to "log"),
            listOf("asin(" to "sin⁻¹", "acos(" to "cos⁻¹", "atan(" to "tan⁻¹", "√(" to "√", "^2" to "x²"),
            listOf("(" to "(", ")" to ")", "^" to "^", "π" to "π", "e" to "e"),
        )
        sciRows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                row.forEach { (token, label) ->
                    CalcButton(
                        label = label,
                        onClick = { appendToken(token) },
                        isScientific = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Standard numeric & operator grid
        val numRows = listOf(
            listOf("7", "8", "9", "÷", "DEL"),
            listOf("4", "5", "6", "×", "AC"),
            listOf("1", "2", "3", "−", "%"),
            listOf("0", ".", "Ans", "+", "="),
        )
        numRows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                row.forEach { key ->
                    CalcButton(
                        label = key,
                        isPrimaryAction = key == "=",
                        isDanger = key == "AC" || key == "DEL",
                        isOperator = key in setOf("÷", "×", "−", "+", "%"),
                        onClick = {
                            when (key) {
                                "=" -> evaluateNow()
                                "AC" -> {
                                    expression = ""
                                    displayResult = "0"
                                    isError = false
                                }
                                "DEL" -> {
                                    if (expression.isNotEmpty()) {
                                        expression = expression.dropLast(1)
                                    }
                                }
                                else -> appendToken(key)
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun CalcButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isScientific: Boolean = false,
    isPrimaryAction: Boolean = false,
    isDanger: Boolean = false,
    isOperator: Boolean = false,
) {
    val bg = when {
        isPrimaryAction -> NeonCyan
        isDanger -> ErrorCoral.copy(alpha = 0.2f)
        isOperator -> ElectricViolet.copy(alpha = 0.24f)
        isScientific -> DeepSpaceBg
        else -> CosmicSurfaceElevated
    }
    val fg = when {
        isPrimaryAction -> DeepSpaceBg
        isDanger -> ErrorCoral
        isOperator -> NeonCyan
        isScientific -> SolarGold
        else -> StarlightText
    }
    Box(
        modifier = modifier
            .height(if (isScientific) 38.dp else 44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, CosmicCardBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("calc_btn_$label"),
        contentAlignment = Alignment.Center,
    ) {
        if (label == "DEL") {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = "Backspace",
                tint = fg,
                modifier = Modifier.size(16.dp),
            )
        } else {
            Text(
                text = label,
                color = fg,
                fontSize = if (isScientific) 12.sp else 15.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun FormulaSheetTab() {
    var subjectFilter by remember { mutableStateOf("All") }
    var search by remember { mutableStateOf("") }

    val filtered = remember(subjectFilter, search) {
        val q = search.trim().lowercase()
        FORMULA_SHEET.filter { entry ->
            (subjectFilter == "All" || entry.subject == subjectFilter) &&
                (q.isEmpty() ||
                    entry.name.lowercase().contains(q) ||
                    entry.topic.lowercase().contains(q) ||
                    entry.formula.lowercase().contains(q))
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search formula, topic, symbol...") },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = MutedSlate) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Mathematics", "Physical Sciences").forEach { subj ->
                FilterChip(
                    selected = subjectFilter == subj,
                    onClick = { subjectFilter = subj },
                    label = { Text(subj, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                        selectedLabelColor = NeonCyan,
                    ),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(filtered, key = { it.id }) { item ->
                GlassCard(
                    borderColor = if (item.subject == "Mathematics") NeonCyan.copy(alpha = 0.3f) else ElectricViolet.copy(alpha = 0.35f),
                    containerColor = DeepSpaceBg,
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = item.name,
                                color = StarlightText,
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = item.topic,
                                color = SolarGold,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = item.formula,
                            color = NeonCyan,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = item.notes,
                            color = MutedSlate,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }
}
