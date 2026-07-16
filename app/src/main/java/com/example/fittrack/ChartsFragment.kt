package com.example.fittrack

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.android.material.button.MaterialButtonToggleGroup
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ChartsFragment : Fragment() {

    private var rangeDays = 7

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_charts, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val toggle = view.findViewById<MaterialButtonToggleGroup>(R.id.range_toggle)
        toggle.check(R.id.btn_7d)
        toggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                rangeDays = if (checkedId == R.id.btn_30d) 30 else 7
                render(view)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        view?.let { render(it) }
    }

    private fun render(view: View) {
        val workouts = WorkoutStore.load(requireContext())
        val days = rangeDays

        // Day buckets
        val labels = mutableListOf<String>()
        val dayStarts = mutableListOf<Long>()
        val fmt = SimpleDateFormat(if (days == 7) "EEE" else "d/M", Locale.getDefault())
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        cal.add(Calendar.DAY_OF_YEAR, -(days - 1))
        repeat(days) {
            dayStarts.add(cal.timeInMillis)
            labels.add(fmt.format(cal.time))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }

        val calsPerDay = FloatArray(days)
        val minsPerDay = FloatArray(days)
        var rangeWorkouts = 0
        val rangeStart = dayStarts[0]
        val oneDay = 24L * 60 * 60 * 1000
        for (w in workouts) {
            if (w.dateMillis < rangeStart) continue
            val i = ((w.dateMillis - rangeStart) / oneDay).toInt()
            if (i in 0 until days) {
                calsPerDay[i] += w.calories.toFloat()
                minsPerDay[i] += w.durationMin.toFloat()
                rangeWorkouts++
            }
        }

        view.findViewById<TextView>(R.id.text_week_summary).text = getString(
            R.string.range_summary,
            days, rangeWorkouts, minsPerDay.sum().toInt(), calsPerDay.sum().toInt()
        )

        // Personal records
        view.findViewById<TextView>(R.id.text_records).text = getString(
            R.string.records,
            Stats.longestWorkoutMin(workouts),
            Stats.bestDayCalories(workouts),
            Stats.currentStreak(workouts)
        )

        val accent = Color.parseColor("#2E7D32")
        val accentLight = Color.parseColor("#66BB6A")
        val showValues = days == 7

        // Bar chart: calories per day
        val barChart = view.findViewById<BarChart>(R.id.chart_calories)
        val barEntries = calsPerDay.mapIndexed { i, v -> BarEntry(i.toFloat(), v) }
        val barSet = BarDataSet(barEntries, getString(R.string.calories)).apply {
            color = accent
            valueTextSize = 10f
            setDrawValues(showValues)
        }
        barChart.data = BarData(barSet).apply { barWidth = 0.6f }
        styleChartAxes(barChart.xAxis, labels, days)
        barChart.axisRight.isEnabled = false
        barChart.axisLeft.axisMinimum = 0f
        barChart.description.isEnabled = false
        barChart.setFitBars(true)
        barChart.animateY(400)
        barChart.invalidate()

        // Line chart: minutes per day
        val lineChart = view.findViewById<LineChart>(R.id.chart_minutes)
        val lineEntries = minsPerDay.mapIndexed { i, v -> Entry(i.toFloat(), v) }
        val lineSet = LineDataSet(lineEntries, getString(R.string.minutes)).apply {
            color = accent
            setCircleColor(accent)
            lineWidth = 2.5f
            circleRadius = if (days == 7) 4f else 2f
            setDrawFilled(true)
            fillColor = accentLight
            fillAlpha = 60
            valueTextSize = 10f
            setDrawValues(showValues)
            mode = LineDataSet.Mode.CUBIC_BEZIER
        }
        lineChart.data = LineData(lineSet)
        styleChartAxes(lineChart.xAxis, labels, days)
        lineChart.axisRight.isEnabled = false
        lineChart.axisLeft.axisMinimum = 0f
        lineChart.description.isEnabled = false
        lineChart.animateX(400)
        lineChart.invalidate()
    }

    private fun styleChartAxes(xAxis: XAxis, labels: List<String>, days: Int) {
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.granularity = 1f
        xAxis.setDrawGridLines(false)
        xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        xAxis.labelCount = if (days == 7) 7 else 6
    }
}
