package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.InteractiveExplorationType
import com.example.data.LessonModule
import com.example.data.StatisticsEngine
import com.example.ui.components.BoxPlotCanvas
import com.example.ui.components.DotPlotFulcrumCanvas
import com.example.ui.theme.JetBrainsMonoFamily

private val rmeStageLabels = listOf(
    "1. Konteks",
    "2. Eksplorasi",
    "3. Konsep",
    "4. Cek"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonDetailScreen(
    lesson: LessonModule,
    isCompleted: Boolean,
    onBack: () -> Unit,
    onMarkExplorationDone: () -> Unit,
    onToggleCompleted: (Boolean) -> Unit,
    onOpenLab: () -> Unit
) {
    var activeStage by rememberSaveable(lesson.id) { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = lesson.numberLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("lesson_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
            ) {
                // 4-Step RME Stage Indicator Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rmeStageLabels.forEachIndexed { idx, label ->
                        val selected = activeStage == idx
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = when {
                                selected -> MaterialTheme.colorScheme.primary
                                idx < activeStage -> MaterialTheme.colorScheme.tertiaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("rme_stage_tab_$idx")
                                .clickable {
                                    activeStage = idx
                                    if (idx == 1) onMarkExplorationDone()
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = when {
                                        selected -> MaterialTheme.colorScheme.onPrimary
                                        idx < activeStage -> MaterialTheme.colorScheme.onTertiaryContainer
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        }
                    }
                }

                AnimatedContent(
                    targetState = activeStage,
                    label = "rme_stage_transition",
                    modifier = Modifier.weight(1f)
                ) { stage ->
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        when (stage) {
                            0 -> item { StageContextContent(lesson) }
                            1 -> item {
                                StageExplorationContent(
                                    lesson = lesson,
                                    onInteracted = onMarkExplorationDone,
                                    onOpenLab = onOpenLab
                                )
                            }
                            2 -> item { StageFormalConceptContent(lesson) }
                            3 -> item {
                                StageGuidedCheckContent(
                                    lesson = lesson,
                                    isCompleted = isCompleted,
                                    onToggleCompleted = onToggleCompleted
                                )
                            }
                        }
                    }
                }

                // Bottom Stage Navigation Controls
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { if (activeStage > 0) activeStage -= 1 else onBack() },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("lesson_prev_stage_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (activeStage == 0) "Beranda" else "Sebelumnya")
                        }

                        if (activeStage < 3) {
                            Button(
                                onClick = {
                                    val next = activeStage + 1
                                    activeStage = next
                                    if (next == 1) onMarkExplorationDone()
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("lesson_next_stage_button")
                            ) {
                                Text("Tahap Berikutnya")
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else {
                            Button(
                                onClick = {
                                    onToggleCompleted(true)
                                    onBack()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiary
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("lesson_finish_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Selesai & Kembali")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StageContextContent(lesson: LessonModule) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Learning objectives
        OutlinedCard(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.outlinedCardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Tujuan Pembelajaran",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                lesson.learningObjectives.forEach { obj ->
                    Text(
                        text = "• $obj",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Story + Illustration
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column {
                Image(
                    painter = painterResource(id = lesson.illustrationRes),
                    contentDescription = lesson.illustrationContentDesc,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                )
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(50.dp)
                    ) {
                        Text(
                            text = "Tahap 1 RME • Masalah Kontekstual",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = lesson.contextTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = lesson.contextStory,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Concrete Context Data Table
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = lesson.contextTableTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = lesson.contextTableHeaders.first,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = lesson.contextTableHeaders.second,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                lesson.contextTableRows.forEachIndexed { idx, row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = row.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = row.value,
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (idx < lesson.contextTableRows.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    }
                }
            }
        }

        // Guiding Question Prompt
        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Filled.Lightbulb,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Pertanyaan Pemantik",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        text = lesson.contextGuidingQuestion,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StageExplorationContent(
    lesson: LessonModule,
    onInteracted: () -> Unit,
    onOpenLab: () -> Unit
) {
    val editableData = remember(lesson.id) {
        mutableStateListOf<Double>().apply { addAll(lesson.explorationData) }
    }
    var sortAscending by remember(lesson.id) { mutableStateOf(false) }
    var includeOutlier by remember(lesson.id) { mutableStateOf(false) }

    val activeValues = remember(editableData.toList(), includeOutlier, lesson.explorationType) {
        if (lesson.explorationType == InteractiveExplorationType.OUTLIER_IMPACT_KB3 && includeOutlier) {
            editableData.toList() + 24.0
        } else {
            editableData.toList()
        }
    }
    val summary = StatisticsEngine.analyze(activeValues)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Explore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = lesson.explorationTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = lesson.explorationPrompt,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                when (lesson.explorationType) {
                    InteractiveExplorationType.BALANCE_AND_SORT_KB1 -> {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = sortAscending,
                                onClick = {
                                    sortAscending = !sortAscending
                                    onInteracted()
                                },
                                label = { Text(if (sortAscending) "Data Terurut (Aktif)" else "Urutkan Data") },
                                leadingIcon = {
                                    Icon(Icons.Filled.Sort, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                modifier = Modifier.testTag("kb1_sort_chip")
                            )
                            IconButton(
                                onClick = {
                                    editableData.clear()
                                    editableData.addAll(lesson.explorationData)
                                    sortAscending = false
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.RestartAlt, contentDescription = "Reset data eksplorasi")
                            }
                        }

                        val displayList = if (sortAscending) editableData.sorted() else editableData.toList()
                        val midIdx = displayList.size / 2
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            displayList.forEachIndexed { idx, value ->
                                val isMedianPos = sortAscending && idx == midIdx
                                Surface(
                                    color = if (isMedianPos) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(12.dp),
                                    border = if (isMedianPos) BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary) else null
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        if (!sortAscending) {
                                            IconButton(
                                                onClick = {
                                                    if (editableData[idx] > 1) {
                                                        editableData[idx] = editableData[idx] - 1.0
                                                        onInteracted()
                                                    }
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(Icons.Filled.Remove, contentDescription = "Kurangi nilai", modifier = Modifier.size(16.dp))
                                            }
                                        }
                                        Text(
                                            text = StatisticsEngine.formatNumber(value) + if (isMedianPos) " (Me)" else "",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontFamily = JetBrainsMonoFamily,
                                            modifier = Modifier.padding(horizontal = 6.dp)
                                        )
                                        if (!sortAscending) {
                                            IconButton(
                                                onClick = {
                                                    if (editableData[idx] < 50) {
                                                        editableData[idx] = editableData[idx] + 1.0
                                                        onInteracted()
                                                    }
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(Icons.Filled.Add, contentDescription = "Tambah nilai", modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    InteractiveExplorationType.QUARTILE_DIVIDER_KB2 -> {
                        val sorted = editableData.sorted()
                        val midIdx = sorted.size / 2
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            sorted.forEachIndexed { idx, v ->
                                val groupColor = when {
                                    idx < midIdx -> MaterialTheme.colorScheme.primaryContainer
                                    idx == midIdx && sorted.size % 2 == 1 -> MaterialTheme.colorScheme.secondaryContainer
                                    else -> MaterialTheme.colorScheme.tertiaryContainer
                                }
                                Surface(
                                    color = groupColor,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = StatisticsEngine.formatNumber(v) + if (idx == midIdx && sorted.size % 2 == 1) " (Q₂)" else "",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontFamily = JetBrainsMonoFamily,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    if (editableData.size < 13) {
                                        editableData.add(35.0)
                                        onInteracted()
                                    }
                                },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tambah Siswa (35 mnt)")
                            }
                            OutlinedButton(
                                onClick = {
                                    editableData.clear()
                                    editableData.addAll(lesson.explorationData)
                                },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Reset")
                            }
                        }
                    }

                    InteractiveExplorationType.OUTLIER_IMPACT_KB3 -> {
                        Surface(
                            color = if (includeOutlier) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Sertakan Skor Pemain Tamu (24 poin)",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = if (includeOutlier) "Pencilan aktif! Bandingkan lonjakan Mean vs Median." else "Kondisi normal (6 pemain inti).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = includeOutlier,
                                    onCheckedChange = {
                                        includeOutlier = it
                                        onInteracted()
                                    },
                                    modifier = Modifier.testTag("kb3_outlier_switch")
                                )
                            }
                        }
                    }
                }

                // Live Chart & Readout
                if (summary != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    if (lesson.explorationType == InteractiveExplorationType.QUARTILE_DIVIDER_KB2) {
                        BoxPlotCanvas(summary = summary)
                    } else {
                        DotPlotFulcrumCanvas(summary = summary)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatMiniPill(
                            label = "Mean (x̄)",
                            value = "${StatisticsEngine.formatNumber(summary.mean)} ${lesson.explorationUnit}",
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniPill(
                            label = "Median (Me)",
                            value = "${StatisticsEngine.formatNumber(summary.median)} ${lesson.explorationUnit}",
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniPill(
                            label = if (lesson.explorationType == InteractiveExplorationType.QUARTILE_DIVIDER_KB2) "IQR (Q₃-Q₁)" else "Jangkauan",
                            value = StatisticsEngine.formatNumber(
                                if (lesson.explorationType == InteractiveExplorationType.QUARTILE_DIVIDER_KB2) summary.iqr else summary.range
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onOpenLab,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("lesson_to_lab_button")
        ) {
            Text("Buka Laboratorium Data Lengkap")
        }
    }
}

@Composable
private fun StageFormalConceptContent(lesson: LessonModule) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "Tahap 3 RME • Pemodelan Formal (Model for)",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary
        )
        Text(
            text = lesson.formalIntro,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        lesson.formulas.forEach { formula ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = formula.symbol,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = JetBrainsMonoFamily,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = formula.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = formula.formulaText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Text(
                        text = formula.explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Worked Example
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Functions,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text = lesson.workedExampleTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                lesson.workedExampleSteps.forEach { step ->
                    Text(
                        text = step,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun StageGuidedCheckContent(
    lesson: LessonModule,
    isCompleted: Boolean,
    onToggleCompleted: (Boolean) -> Unit
) {
    val selectedOptions = remember(lesson.id) { mutableStateMapOf<String, Int>() }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "Tahap 4 RME • Ayo Cek Pemahamanmu",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary
        )

        lesson.guidedQuestions.forEachIndexed { qIdx, question ->
            val selected = selectedOptions[question.id]
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Latihan ${qIdx + 1}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    question.options.forEachIndexed { optIdx, optionText ->
                        val isChosen = selected == optIdx
                        val isCorrect = optIdx == question.correctIndex
                        val bg = when {
                            selected == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            isChosen && isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                            isChosen && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                            isCorrect -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        }
                        Surface(
                            color = bg,
                            shape = RoundedCornerShape(12.dp),
                            border = if (isChosen) {
                                BorderStroke(1.5.dp, if (isCorrect) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error)
                            } else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("guided_${question.id}_opt_$optIdx")
                                .clickable { selectedOptions[question.id] = optIdx }
                        ) {
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }

                    if (selected != null) {
                        val isRight = selected == question.correctIndex
                        Surface(
                            color = if (isRight) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = (if (isRight) "Tepat! " else "Coba cermati lagi: ") + question.rmeFeedback,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }

        // Toggle Tuntas Card
        Surface(
            color = if (isCompleted) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, if (isCompleted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("complete_lesson_button")
                .clickable { onToggleCompleted(!isCompleted) }
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (isCompleted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isCompleted) "Kegiatan Belajar Tuntas" else stringResource(R.string.btn_tandai_tuntas),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isCompleted) "Ketuk jika ingin mengubah status belajar." else "Progresmu akan tersimpan otomatis di perangkat.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StatMiniPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.small,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontFamily = JetBrainsMonoFamily,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
