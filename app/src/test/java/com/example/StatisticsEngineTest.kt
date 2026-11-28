package com.example

import com.example.data.StatisticsEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StatisticsEngineTest {

    @Test
    fun analyzeOddCountDataset_calculatesMeanMedianModeQuartilesCorrectly() {
        // KB2 Waktu Tempuh dataset: 8, 10, 12, 14, 15, 18, 22, 25, 30
        val data = listOf(8.0, 15.0, 10.0, 22.0, 12.0, 25.0, 18.0, 30.0, 14.0)
        val summary = StatisticsEngine.analyze(data)
        assertNotNull(summary)
        summary!!

        assertEquals(9, summary.count)
        assertEquals(17.11, summary.mean, 0.02)
        assertEquals(15.0, summary.median, 0.001)
        assertTrue(summary.modes.isEmpty())
        assertEquals(22.0, summary.range, 0.001)
        assertEquals(11.0, summary.q1, 0.001)
        assertEquals(15.0, summary.q2, 0.001)
        assertEquals(23.5, summary.q3, 0.001)
        assertEquals(12.5, summary.iqr, 0.001)
        assertEquals(6.25, summary.quartileDeviation, 0.001)
    }

    @Test
    fun analyzeEvenCountDatasetWithMode_calculatesCorrectly() {
        // KB1 Risoles dataset: 12, 15, 12, 18, 20, 14, 21 (7 items -> mode 12, mean 16, median 15)
        val kb1 = listOf(12.0, 15.0, 12.0, 18.0, 20.0, 14.0, 21.0)
        val s1 = StatisticsEngine.analyze(kb1)!!
        assertEquals(16.0, s1.mean, 0.001)
        assertEquals(15.0, s1.median, 0.001)
        assertEquals(listOf(12.0), s1.modes)

        // Even dataset: 3, 4, 4, 5, 6, 7, 8, 9 -> Q1=4, Q2=5.5, Q3=7.5
        val even = listOf(3.0, 4.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0)
        val s2 = StatisticsEngine.analyze(even)!!
        assertEquals(5.5, s2.median, 0.001)
        assertEquals(4.0, s2.q1, 0.001)
        assertEquals(7.5, s2.q3, 0.001)
        assertEquals(3.5, s2.iqr, 0.001)
    }

    @Test
    fun analyzeDatasetWithOutlier_detectsOutlier() {
        val data = listOf(6.0, 7.0, 7.0, 8.0, 8.0, 9.0, 24.0)
        val summary = StatisticsEngine.analyze(data)!!
        assertEquals(listOf(24.0), summary.outliers)
        assertEquals(8.0, summary.median, 0.001)
        assertTrue(summary.mean > summary.median)
    }
}
