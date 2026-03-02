package com.example.wellnesspulse.chart

import android.util.Log
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.example.wellnesspulse.models.MoodEntry
import java.text.SimpleDateFormat
import java.util.*

class MoodChartHelper {

    fun setupMoodChart(chart: LineChart, moodEntries: List<MoodEntry>) {
        try {
            if (moodEntries.isEmpty()) {
                setupEmptyChart(chart)
                return
            }

            // Get last 7 days of data
            val last7DaysEntries = getLast7DaysEntries(moodEntries)
            val entries = ArrayList<Entry>()

            val moodValues = mapOf(
                "Angry" to -2f,
                "Sad" to -1f,
                "Neutral" to 0f,
                "Happy" to 1f,
                "Excited" to 2f
            )

            last7DaysEntries.forEachIndexed { index, entry ->
                val moodValue = moodValues[entry.moodText] ?: 0f
                entries.add(Entry(index.toFloat(), moodValue))
            }

            val dataSet = LineDataSet(entries, "Mood Trend")
            dataSet.color = android.graphics.Color.parseColor("#6366F1")
            dataSet.valueTextColor = android.graphics.Color.parseColor("#666666")
            dataSet.lineWidth = 3f
            dataSet.setCircleColor(android.graphics.Color.parseColor("#6366F1"))
            dataSet.circleRadius = 4f
            dataSet.setDrawCircleHole(false)
            dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
            dataSet.setDrawFilled(true)
            dataSet.fillColor = android.graphics.Color.parseColor("#A5B4FC")
            dataSet.fillAlpha = 100

            val lineData = LineData(dataSet)
            lineData.setValueTextSize(10f)
            chart.data = lineData

            // Customize chart appearance
            chart.description.isEnabled = false
            chart.legend.isEnabled = false
            chart.setTouchEnabled(true)
            chart.isDragEnabled = true
            chart.setScaleEnabled(true)
            chart.setPinchZoom(true)
            chart.setDrawGridBackground(false)
            chart.setNoDataText("No mood data available")
            chart.setNoDataTextColor(android.graphics.Color.parseColor("#666666"))

            // Customize X axis
            val xAxis = chart.xAxis
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.granularity = 1f
            xAxis.setDrawGridLines(false)
            xAxis.setDrawAxisLine(true)
            xAxis.textColor = android.graphics.Color.parseColor("#666666")
            xAxis.textSize = 10f
            xAxis.valueFormatter = object : com.github.mikephil.charting.formatter.ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    val days = arrayOf("Wed", "Thu", "Fri", "Sat", "Sun", "Mon", "Tue")
                    val index = value.toInt()
                    return if (index in days.indices) days[index] else ""
                }
            }

            // Customize Y axis
            val leftAxis = chart.axisLeft
            leftAxis.granularity = 1f
            leftAxis.axisMinimum = -3f
            leftAxis.axisMaximum = 3f
            leftAxis.setDrawGridLines(true)
            leftAxis.gridColor = android.graphics.Color.parseColor("#E2E8F0")
            leftAxis.textColor = android.graphics.Color.parseColor("#666666")
            leftAxis.textSize = 10f
            leftAxis.valueFormatter = object : com.github.mikephil.charting.formatter.ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return when (value) {
                        -3f -> "-3"
                        -2f -> "-2"
                        -1f -> "-1"
                        0f -> "0"
                        1f -> "1"
                        2f -> "2"
                        3f -> "3"
                        else -> ""
                    }
                }
            }

            val rightAxis = chart.axisRight
            rightAxis.isEnabled = false

            // Refresh chart
            chart.invalidate()

        } catch (e: Exception) {
            Log.e("MoodChartHelper", "Error setting up chart: ${e.message}")
            setupEmptyChart(chart)
        }
    }

    private fun getLast7DaysEntries(entries: List<MoodEntry>): List<MoodEntry> {
        val calendar = Calendar.getInstance()
        val last7Days = mutableListOf<MoodEntry>()

        // For demo purposes, return last 7 entries or create sample data
        return if (entries.size >= 7) {
            entries.takeLast(7)
        } else {
            // Create sample data for demo
            val sampleMoods = listOf("Neutral", "Happy", "Sad", "Excited", "Neutral", "Happy", "Angry")
            sampleMoods.mapIndexed { index, mood ->
                MoodEntry(
                    moodEmoji = when(mood) {
                        "Angry" -> "😠"
                        "Sad" -> "😔"
                        "Neutral" -> "😐"
                        "Happy" -> "😊"
                        "Excited" -> "🤩"
                        else -> "😐"
                    },
                    moodText = mood,
                    timestamp = System.currentTimeMillis() - (6 - index) * 24 * 60 * 60 * 1000L
                )
            }
        }
    }

    private fun setupEmptyChart(chart: LineChart) {
        chart.clear()
        chart.data = null
        chart.invalidate()
    }
}