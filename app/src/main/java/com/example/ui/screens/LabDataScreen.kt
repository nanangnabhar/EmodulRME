package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LabPreset
import com.example.data.ModuleContentRepository
import com.example.data.StatisticsEngine
import com.example.ui.LabChartMode
import com.example.ui.LabUiState
import com.example.ui.components.BarChartWithMeanCanvas
import com.example.ui.components.BoxPlotCanvas
import com.example.ui.components.DotPlotFulcrumCanvas
import com.example.ui.theme.JetBrainsMonoFamily
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabDataScreen(
    labState: LabUiState,
    onSelectPreset: (LabPreset) -> Unit,
    onSelectChartMode: (LabChartMode) -> Unit,
    onAddValue: (String) -> Unit,
    onAddOutlier: () -> Unit,
    onRemoveAt: (Int) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    var numberInput by rememberSaveable { mutableStateOf("") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Laboratorium Eksplorasi Statistika",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Ubah data secara langsung dan amati bagaimana Mean, Median, Modus, serta Kuartil bereaksi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Preset Dataset Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Pilih Konteks Data Nyata:",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ModuleContentRepository.labPresets.forEach { preset ->
                            FilterChip(
                                selected = labState.activePresetId == preset.id,
                                onClick = { onSelectPreset(preset) },
                                label = { Text(preset.title) },
                                modifier = Modifier.testTag("lab_preset_${preset.id}")
                            )
                        }
                    }
                    Text(
                        text = labState.contextDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Input Controls Card
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            OutlinedTextField(
                                value = numberInput,
                                onValueChange = { numberInput = it },
                                label = { Text("Tambah angka (${labState.unit})") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        onAddValue(numberInput)
                                        numberInput = ""
                                    }
                                ),
                                isError = labState.inputError != null,
                                supportingText = labState.inputError?.let { err -> { Text(err) } },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("lab_value_input")
                            )
                            Button(
                                onClick = {
                                    onAddValue(numberInput)
                                    numberInput = ""
                                },
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .height(52.dp)
                                    .testTag("lab_add_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Tambah")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onAddOutlier,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("lab_add_outlier_button")
                            ) {
                                Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sisipkan Pencilan", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = onClearAll,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("lab_clear_button")
                            ) {
                                Icon(Icons.Filled.DeleteSweep, contentDescription = "Kosongkan data", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Kosongkan")
                            }
                        }

                        if (labState.dataValues.isNotEmpty()) {
                            Text(
                                text = "Ketuk angka untuk menghapus (n = ${labState.dataValues.size}):",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                labState.dataValues.forEachIndexed { idx, value ->
                                    InputChip(
                                        selected = false,
                                        onClick = { onRemoveAt(idx) },
                                        label = {
                                            Text(
                                                text = StatisticsEngine.formatNumber(value),
                                                fontFamily = JetBrainsMonoFamily
                                            )
                                        },
                                        trailingIcon = {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = "Hapus angka ${StatisticsEngine.formatNumber(value)}",
                                                modifier = Modifier.size(15.dp)
                                            )
                                        },
                                        modifier = Modifier.testTag("lab_chip_$idx")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Visualization & Summary
            val summary = labState.summary
            if (summary == null) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoGraph,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "Belum Ada Data di Lab",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Masukkan angka baru di atas atau pilih salah satu konteks data nyata SMP Kelas VIII untuk melihat grafik dan analisis otomatis.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                // Interactive Chart Card
                item {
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
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LabChartMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = labState.chartMode == mode,
                                        onClick = { onSelectChartMode(mode) },
                                        label = { Text(mode.label) },
                                        modifier = Modifier.testTag("lab_chart_mode_${mode.name.lowercase()}")
                                    )
                                }
                            }

                            when (labState.chartMode) {
                                LabChartMode.BAR_WITH_MEAN -> BarChartWithMeanCanvas(
                                    values = labState.dataValues,
                                    summary = summary
                                )
                                LabChartMode.DOT_PLOT_FULCRUM -> DotPlotFulcrumCanvas(summary = summary)
                                LabChartMode.BOX_PLOT -> BoxPlotCanvas(summary = summary)
                            }
                        }
                    }
                }

                // Sorted Data Strip
                item {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Data Terurut (Terkecil → Terbesar)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                summary.sortedData.forEach { v ->
                                    val isOutlier = summary.outliers.any { abs(it - v) < 1e-6 }
                                    val isMode = summary.modes.any { abs(it - v) < 1e-6 }
                                    Surface(
                                        color = when {
                                            isOutlier -> MaterialTheme.colorScheme.secondaryContainer
                                            isMode -> MaterialTheme.colorScheme.tertiaryContainer
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = StatisticsEngine.formatNumber(v),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontFamily = JetBrainsMonoFamily,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "Sorotan hijau = Modus • Sorotan jingga = Pencilan",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Statistics Metrics Grid
                item {
                    val modeText = if (summary.modes.isEmpty()) {
                        "Tidak ada"
                    } else {
                        summary.modes.joinToString(", ") { StatisticsEngine.formatNumber(it) }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Ukuran Pemusatan & Penyebaran",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricBox("Mean (x̄)", StatisticsEngine.formatNumber(summary.mean), true, Modifier.weight(1f))
                            MetricBox("Median (Q₂)", StatisticsEngine.formatNumber(summary.median), true, Modifier.weight(1f))
                            MetricBox("Modus (Mo)", modeText, false, Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricBox("Jangkauan (R)", StatisticsEngine.formatNumber(summary.range), false, Modifier.weight(1f))
                            MetricBox("Kuartil Q₁", StatisticsEngine.formatNumber(summary.q1), false, Modifier.weight(1f))
                            MetricBox("Kuartil Q₃", StatisticsEngine.formatNumber(summary.q3), false, Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricBox("IQR (Q₃ − Q₁)", StatisticsEngine.formatNumber(summary.iqr), false, Modifier.weight(1f))
                            MetricBox("Simpangan Qd", StatisticsEngine.formatNumber(summary.quartileDeviation), false, Modifier.weight(1f))
                            MetricBox("Banyak Data (n)", "${summary.count}", false, Modifier.weight(1f))
                        }
                    }
                }

                // Automatic RME Pedagogical Interpretation
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Insights,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Interpretasi RME Otomatis",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = summary.rmeInterpretation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    highlight: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (highlight) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
