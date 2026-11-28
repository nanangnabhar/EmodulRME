package com.example.data

import kotlin.math.abs
import kotlin.math.roundToInt

data class StatisticsSummary(
    val rawData: List<Double>,
    val sortedData: List<Double>,
    val count: Int,
    val sum: Double,
    val mean: Double,
    val median: Double,
    val modes: List<Double>,
    val modeFrequency: Int,
    val min: Double,
    val max: Double,
    val range: Double,
    val q1: Double,
    val q2: Double,
    val q3: Double,
    val iqr: Double,
    val quartileDeviation: Double,
    val outliers: List<Double>,
    val rmeInterpretation: String
)

object StatisticsEngine {

    fun analyze(values: List<Double>): StatisticsSummary? {
        if (values.isEmpty()) return null
        val sorted = values.sorted()
        val n = sorted.size
        val sum = sorted.sum()
        val mean = sum / n
        val median = computeMedian(sorted)

        val freqMap = sorted.groupingBy { it }.eachCount()
        val maxFreq = freqMap.values.maxOrNull() ?: 1
        val modes = if (maxFreq > 1 && freqMap.values.any { it < maxFreq }) {
            freqMap.filterValues { it == maxFreq }.keys.sorted()
        } else if (maxFreq > 1 && freqMap.size == 1) {
            freqMap.keys.toList()
        } else {
            emptyList()
        }

        val minVal = sorted.first()
        val maxVal = sorted.last()
        val range = maxVal - minVal

        val (q1, q2, q3) = computeQuartiles(sorted)
        val iqr = q3 - q1
        val qd = iqr / 2.0

        val lowerFence = q1 - 1.5 * iqr
        val upperFence = q3 + 1.5 * iqr
        val outliers = if (n >= 4 && iqr > 0) {
            sorted.filter { it < lowerFence || it > upperFence }
        } else {
            emptyList()
        }

        val interpretation = buildRmeInterpretation(
            count = n,
            mean = mean,
            median = median,
            modes = modes,
            iqr = iqr,
            outliers = outliers
        )

        return StatisticsSummary(
            rawData = values,
            sortedData = sorted,
            count = n,
            sum = sum,
            mean = mean,
            median = median,
            modes = modes,
            modeFrequency = maxFreq,
            min = minVal,
            max = maxVal,
            range = range,
            q1 = q1,
            q2 = q2,
            q3 = q3,
            iqr = iqr,
            quartileDeviation = qd,
            outliers = outliers,
            rmeInterpretation = interpretation
        )
    }

    fun computeMedian(sorted: List<Double>): Double {
        if (sorted.isEmpty()) return 0.0
        val n = sorted.size
        return if (n % 2 == 1) {
            sorted[n / 2]
        } else {
            (sorted[n / 2 - 1] + sorted[n / 2]) / 2.0
        }
    }

    /**
     * Metode Kuartil SMP Kurikulum Merdeka:
     * Q2 adalah median seluruh data terurut.
     * Jika n ganjil, data dibagi menjadi paruh bawah & paruh atas tanpa menyertakan Q2.
     * Jika n genap, data dibagi tepat dua bagian sama banyak.
     */
    fun computeQuartiles(sorted: List<Double>): Triple<Double, Double, Double> {
        val n = sorted.size
        if (n == 1) return Triple(sorted[0], sorted[0], sorted[0])
        if (n == 2) return Triple(sorted[0], (sorted[0] + sorted[1]) / 2.0, sorted[1])
        if (n == 3) return Triple(sorted[0], sorted[1], sorted[2])

        val q2 = computeMedian(sorted)
        val mid = n / 2
        val lowerHalf = sorted.subList(0, mid)
        val upperHalf = if (n % 2 == 0) {
            sorted.subList(mid, n)
        } else {
            sorted.subList(mid + 1, n)
        }
        val q1 = computeMedian(lowerHalf)
        val q3 = computeMedian(upperHalf)
        return Triple(q1, q2, q3)
    }

    private fun buildRmeInterpretation(
        count: Int,
        mean: Double,
        median: Double,
        modes: List<Double>,
        iqr: Double,
        outliers: List<Double>
    ): String {
        val diff = mean - median
        val skewText = when {
            count < 3 -> "Tambahkan minimal 3 data untuk mengamati pola pemusatan dan sebaran."
            abs(diff) <= 0.5 -> "Mean (${formatNumber(mean)}) hampir sama dengan Median (${formatNumber(median)}). Artinya, data tersebar cukup simetris sehingga Mean dan Median sama baiknya mewakili pusat data."
            diff > 0.5 -> "Mean (${formatNumber(mean)}) lebih besar daripada Median (${formatNumber(median)}). Terdapat nilai besar yang menarik titik kesetimbangan ke kanan."
            else -> "Mean (${formatNumber(mean)}) lebih kecil daripada Median (${formatNumber(median)}). Terdapat nilai kecil yang menarik titik kesetimbangan ke kiri."
        }
        val outlierText = if (outliers.isNotEmpty()) {
            " Terdeteksi pencilan (outlier): ${outliers.joinToString(", ") { formatNumber(it) }}. Dalam situasi ini, Median lebih stabil mewakili pusat data."
        } else {
            ""
        }
        val modeText = if (modes.isEmpty()) {
            " Semua nilai memiliki frekuensi yang sama sehingga tidak ada modus tunggal."
        } else {
            " Nilai yang paling sering muncul (Modus): ${modes.joinToString(", ") { formatNumber(it) }}."
        }
        val spreadText = if (count >= 4) {
            " 50% data bagian tengah berada pada rentang selebar ${formatNumber(iqr)} (IQR)."
        } else ""
        return skewText + outlierText + modeText + spreadText
    }

    fun formatNumber(value: Double): String {
        val rounded = (value * 100.0).roundToInt() / 100.0
        return if (abs(rounded - rounded.toLong()) < 1e-6) {
            rounded.toLong().toString()
        } else {
            val formatted = String.format(java.util.Locale.US, "%.2f", rounded)
            formatted.trimEnd('0').trimEnd('.')
        }
    }
}
