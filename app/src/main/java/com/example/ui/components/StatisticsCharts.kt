package com.example.ui.components

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.example.data.StatisticsEngine
import com.example.data.StatisticsSummary
import kotlin.math.abs
import kotlin.math.max

@Composable
fun BarChartWithMeanCanvas(
    values: List<Double>,
    summary: StatisticsSummary,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val outlineColor = MaterialTheme.colorScheme.outline
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .padding(top = 8.dp, bottom = 4.dp)
        ) {
            if (values.isEmpty()) return@Canvas

            val leftPad = 44.dp.toPx()
            val rightPad = 16.dp.toPx()
            val topPad = 22.dp.toPx()
            val bottomPad = 28.dp.toPx()

            val chartW = (size.width - leftPad - rightPad).coerceAtLeast(10f)
            val chartH = (size.height - topPad - bottomPad).coerceAtLeast(10f)

            val maxVal = max(values.maxOrNull() ?: 10.0, 1.0) * 1.15

            val labelPaint = Paint().apply {
                color = textColor.toArgb()
                textSize = 10.5.dp.toPx()
                isAntiAlias = true
                textAlign = Paint.Align.RIGHT
            }
            val barValuePaint = Paint().apply {
                color = textColor.toArgb()
                textSize = 9.5.dp.toPx()
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
            }

            // Grid lines (0, 50%, 100%)
            val steps = 4
            for (i in 0..steps) {
                val frac = i / steps.toFloat()
                val y = topPad + chartH * (1f - frac)
                drawLine(
                    color = outlineColor.copy(alpha = 0.45f),
                    start = Offset(leftPad, y),
                    end = Offset(leftPad + chartW, y),
                    strokeWidth = 1.dp.toPx()
                )
                val gridVal = maxVal * frac
                drawContext.canvas.nativeCanvas.drawText(
                    StatisticsEngine.formatNumber(gridVal),
                    leftPad - 6.dp.toPx(),
                    y + 3.5.dp.toPx(),
                    labelPaint
                )
            }

            val n = values.size
            val slotW = chartW / n
            val barW = (slotW * 0.64f).coerceIn(8.dp.toPx(), 40.dp.toPx())

            values.forEachIndexed { index, v ->
                val ratio = (v / maxVal).toFloat().coerceIn(0f, 1f)
                val barH = chartH * ratio
                val x = leftPad + slotW * index + (slotW - barW) / 2f
                val y = topPad + chartH - barH

                val isOutlier = summary.outliers.any { abs(it - v) < 1e-6 }
                val barColor = if (isOutlier) secondaryColor else primaryColor.copy(alpha = 0.88f)

                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(x, y),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )

                // Value label above bar if space permits
                if (n <= 12) {
                    drawContext.canvas.nativeCanvas.drawText(
                        StatisticsEngine.formatNumber(v),
                        x + barW / 2f,
                        (y - 4.dp.toPx()).coerceAtLeast(10.dp.toPx()),
                        barValuePaint
                    )
                }
                // Index label below axis
                drawContext.canvas.nativeCanvas.drawText(
                    "${index + 1}",
                    x + barW / 2f,
                    topPad + chartH + 15.dp.toPx(),
                    barValuePaint
                )
            }

            // Median line (emerald dashed)
            val medianRatio = (summary.median / maxVal).toFloat().coerceIn(0f, 1f)
            val medianY = topPad + chartH * (1f - medianRatio)
            drawLine(
                color = tertiaryColor,
                start = Offset(leftPad, medianY),
                end = Offset(leftPad + chartW, medianY),
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
            )

            // Mean line (coral dashed)
            val meanRatio = (summary.mean / maxVal).toFloat().coerceIn(0f, 1f)
            val meanY = topPad + chartH * (1f - meanRatio)
            drawLine(
                color = secondaryColor,
                start = Offset(leftPad, meanY),
                end = Offset(leftPad + chartW, meanY),
                strokeWidth = 2.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f), 0f)
            )
        }

        ChartLegendRow(
            items = listOf(
                primaryColor to "Batang Data",
                secondaryColor to "Mean (x̄ = ${StatisticsEngine.formatNumber(summary.mean)})",
                tertiaryColor to "Median (Me = ${StatisticsEngine.formatNumber(summary.median)})"
            )
        )
    }
}

@Composable
fun DotPlotFulcrumCanvas(
    summary: StatisticsSummary,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val outlineColor = MaterialTheme.colorScheme.outline
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .padding(top = 8.dp, bottom = 4.dp)
        ) {
            val sorted = summary.sortedData
            if (sorted.isEmpty()) return@Canvas

            val leftPad = 24.dp.toPx()
            val rightPad = 24.dp.toPx()
            val chartW = (size.width - leftPad - rightPad).coerceAtLeast(20f)
            val baselineY = size.height * 0.66f

            val minV = summary.min
            val maxV = summary.max
            val span = (maxV - minV).let { if (it < 1e-6) 2.0 else it }
            val axisMin = minV - span * 0.08
            val axisMax = maxV + span * 0.08
            val axisSpan = (axisMax - axisMin).coerceAtLeast(1.0)

            fun xFor(value: Double): Float {
                val frac = ((value - axisMin) / axisSpan).toFloat().coerceIn(0f, 1f)
                return leftPad + frac * chartW
            }

            // Number line / balance beam
            drawLine(
                color = outlineColor,
                start = Offset(leftPad, baselineY),
                end = Offset(leftPad + chartW, baselineY),
                strokeWidth = 3.dp.toPx()
            )

            // Group close values to stack dots cleanly
            val grouped = sorted.groupBy { StatisticsEngine.formatNumber(it) }
            val dotRadius = 6.5.dp.toPx()

            grouped.forEach { (_, groupList) ->
                val v = groupList.first()
                val cx = xFor(v)
                val isOutlier = summary.outliers.any { abs(it - v) < 1e-6 }
                val dotColor = if (isOutlier) secondaryColor else primaryColor

                groupList.forEachIndexed { stackIdx, _ ->
                    val cy = baselineY - dotRadius - 4.dp.toPx() - stackIdx * (dotRadius * 2.25f)
                    if (cy > 12.dp.toPx()) {
                        drawCircle(
                            color = dotColor,
                            radius = dotRadius,
                            center = Offset(cx, cy)
                        )
                    }
                }
            }

            // Median vertical marker
            val medX = xFor(summary.median)
            drawLine(
                color = tertiaryColor,
                start = Offset(medX, 16.dp.toPx()),
                end = Offset(medX, baselineY + 8.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
            )

            // Fulcrum triangle at Mean position (RME balance point!)
            val meanX = xFor(summary.mean)
            val triTopY = baselineY + 2.dp.toPx()
            val triHeight = 20.dp.toPx()
            val triHalfW = 12.dp.toPx()
            val fulcrumPath = Path().apply {
                moveTo(meanX, triTopY)
                lineTo(meanX - triHalfW, triTopY + triHeight)
                lineTo(meanX + triHalfW, triTopY + triHeight)
                close()
            }
            drawPath(path = fulcrumPath, color = secondaryColor)

            val labelPaint = Paint().apply {
                color = textColor.toArgb()
                textSize = 10.5.dp.toPx()
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
            }
            val fulcrumPaint = Paint().apply {
                color = secondaryColor.toArgb()
                textSize = 10.5.dp.toPx()
                isAntiAlias = true
                isFakeBoldText = true
                textAlign = Paint.Align.CENTER
            }

            drawContext.canvas.nativeCanvas.drawText(
                "Min: ${StatisticsEngine.formatNumber(minV)}",
                xFor(minV).coerceIn(leftPad + 20.dp.toPx(), size.width - 40.dp.toPx()),
                baselineY + 38.dp.toPx(),
                labelPaint
            )
            if (span > 1e-6) {
                drawContext.canvas.nativeCanvas.drawText(
                    "Maks: ${StatisticsEngine.formatNumber(maxV)}",
                    xFor(maxV).coerceIn(40.dp.toPx(), size.width - 28.dp.toPx()),
                    baselineY + 38.dp.toPx(),
                    labelPaint
                )
            }
            drawContext.canvas.nativeCanvas.drawText(
                "▲ Tumpu Mean (${StatisticsEngine.formatNumber(summary.mean)})",
                meanX.coerceIn(72.dp.toPx(), size.width - 72.dp.toPx()),
                baselineY + triHeight + 16.dp.toPx(),
                fulcrumPaint
            )
        }

        ChartLegendRow(
            items = listOf(
                primaryColor to "Titik Data",
                secondaryColor to "Titik Tumpu Mean (▲) / Pencilan",
                tertiaryColor to "Garis Median (Me)"
            )
        )
    }
}

@Composable
fun BoxPlotCanvas(
    summary: StatisticsSummary,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val outlineColor = MaterialTheme.colorScheme.outline
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
                .padding(top = 8.dp, bottom = 4.dp)
        ) {
            if (summary.count == 0) return@Canvas

            val leftPad = 28.dp.toPx()
            val rightPad = 28.dp.toPx()
            val chartW = (size.width - leftPad - rightPad).coerceAtLeast(20f)
            val centerY = size.height * 0.45f
            val boxH = 44.dp.toPx()

            val minV = summary.min
            val maxV = summary.max
            val span = (maxV - minV).let { if (it < 1e-6) 2.0 else it }
            val axisMin = minV - span * 0.08
            val axisMax = maxV + span * 0.08
            val axisSpan = (axisMax - axisMin).coerceAtLeast(1.0)

            fun xFor(value: Double): Float {
                val frac = ((value - axisMin) / axisSpan).toFloat().coerceIn(0f, 1f)
                return leftPad + frac * chartW
            }

            val xMin = xFor(summary.min)
            val xQ1 = xFor(summary.q1)
            val xQ2 = xFor(summary.q2)
            val xQ3 = xFor(summary.q3)
            val xMax = xFor(summary.max)

            // Bottom axis line
            val axisY = centerY + boxH / 2f + 26.dp.toPx()
            drawLine(
                color = outlineColor,
                start = Offset(leftPad, axisY),
                end = Offset(leftPad + chartW, axisY),
                strokeWidth = 1.5.dp.toPx()
            )

            // Whiskers (Min to Q1, Q3 to Max)
            drawLine(
                color = primaryColor,
                start = Offset(xMin, centerY),
                end = Offset(xQ1, centerY),
                strokeWidth = 2.5.dp.toPx()
            )
            drawLine(
                color = primaryColor,
                start = Offset(xQ3, centerY),
                end = Offset(xMax, centerY),
                strokeWidth = 2.5.dp.toPx()
            )
            // End caps
            drawLine(
                color = primaryColor,
                start = Offset(xMin, centerY - 12.dp.toPx()),
                end = Offset(xMin, centerY + 12.dp.toPx()),
                strokeWidth = 2.5.dp.toPx()
            )
            drawLine(
                color = primaryColor,
                start = Offset(xMax, centerY - 12.dp.toPx()),
                end = Offset(xMax, centerY + 12.dp.toPx()),
                strokeWidth = 2.5.dp.toPx()
            )

            // IQR Box (Q1 to Q3)
            val boxWidth = (xQ3 - xQ1).coerceAtLeast(4.dp.toPx())
            drawRoundRect(
                color = tertiaryColor.copy(alpha = 0.22f),
                topLeft = Offset(xQ1, centerY - boxH / 2f),
                size = Size(boxWidth, boxH),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            drawRoundRect(
                color = tertiaryColor,
                topLeft = Offset(xQ1, centerY - boxH / 2f),
                size = Size(boxWidth, boxH),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                style = Stroke(width = 2.5.dp.toPx())
            )

            // Median line inside box
            drawLine(
                color = secondaryColor,
                start = Offset(xQ2, centerY - boxH / 2f),
                end = Offset(xQ2, centerY + boxH / 2f),
                strokeWidth = 3.5.dp.toPx()
            )

            // Outlier dots
            summary.outliers.forEach { out ->
                drawCircle(
                    color = secondaryColor,
                    radius = 5.dp.toPx(),
                    center = Offset(xFor(out), centerY)
                )
            }

            // Five-number labels
            val labelPaint = Paint().apply {
                color = textColor.toArgb()
                textSize = 10.dp.toPx()
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
            }
            val topLabelPaint = Paint().apply {
                color = tertiaryColor.toArgb()
                textSize = 10.dp.toPx()
                isAntiAlias = true
                isFakeBoldText = true
                textAlign = Paint.Align.CENTER
            }

            drawContext.canvas.nativeCanvas.drawText(
                "Q₁=${StatisticsEngine.formatNumber(summary.q1)}",
                xQ1.coerceIn(36.dp.toPx(), size.width - 36.dp.toPx()),
                centerY - boxH / 2f - 8.dp.toPx(),
                topLabelPaint
            )
            drawContext.canvas.nativeCanvas.drawText(
                "Q₃=${StatisticsEngine.formatNumber(summary.q3)}",
                xQ3.coerceIn(36.dp.toPx(), size.width - 36.dp.toPx()),
                centerY - boxH / 2f - 8.dp.toPx(),
                topLabelPaint
            )
            drawContext.canvas.nativeCanvas.drawText(
                "Me=${StatisticsEngine.formatNumber(summary.q2)}",
                xQ2.coerceIn(40.dp.toPx(), size.width - 40.dp.toPx()),
                axisY + 14.dp.toPx(),
                labelPaint
            )
            drawContext.canvas.nativeCanvas.drawText(
                "Min=${StatisticsEngine.formatNumber(summary.min)}",
                xMin.coerceIn(36.dp.toPx(), size.width - 36.dp.toPx()),
                axisY + 28.dp.toPx(),
                labelPaint
            )
            drawContext.canvas.nativeCanvas.drawText(
                "Max=${StatisticsEngine.formatNumber(summary.max)}",
                xMax.coerceIn(36.dp.toPx(), size.width - 36.dp.toPx()),
                axisY + 28.dp.toPx(),
                labelPaint
            )
        }

        ChartLegendRow(
            items = listOf(
                tertiaryColor to "Kotak IQR (Q₁–Q₃, 50% data tengah)",
                secondaryColor to "Median (Q₂)",
                primaryColor to "Rentang Min–Maks"
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChartLegendRow(items: List<Pair<Color, String>>) {
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items.forEach { (color, label) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(color)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
