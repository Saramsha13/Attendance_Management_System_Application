package com.example.attendancemanagementsystem;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.util.ArrayList;
import java.util.List;

public class PieChartView {

    private final PieChart pieChart;
    private final View view;

    public PieChartView(Context context) {
        view = LayoutInflater.from(context).inflate(R.layout.pie_chart, null);
        pieChart = view.findViewById(R.id.pieChart);
        setupChart();
    }

    private void setupChart() {
        pieChart.getDescription().setEnabled(false);
        pieChart.setUsePercentValues(true);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.WHITE);

        // ✅ Make the inner circle smaller (so the text area is larger)
        pieChart.setHoleRadius(17f);
        pieChart.setTransparentCircleRadius(22f);

        pieChart.setRotationEnabled(true);
        pieChart.setHighlightPerTapEnabled(true);
        pieChart.setEntryLabelColor(Color.BLACK);
        pieChart.setEntryLabelTextSize(20f);

        // ✅ Center the chart visually
        pieChart.setExtraOffsets(10, 10, 10, 0);

        // ✅ Legend customization
        Legend legend = pieChart.getLegend();
        legend.setEnabled(true);
        legend.setYOffset(0f);
        legend.setTextSize(20f);
        legend.setFormSize(20f);
        legend.setXEntrySpace(20f);
        legend.setYEntrySpace(0f);
        legend.setFormToTextSpace(5f);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);
        legend.setWordWrapEnabled(true);
    }

    public void setData(int present, int total) {
        float presentPercent = (float) present / total * 100;
        float absentPercent = 100 - presentPercent;

        List<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(presentPercent, "Present"));
        entries.add(new PieEntry(absentPercent, "Absent"));

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(Color.parseColor("#4CAF50"), Color.parseColor("#F44336"));
        dataSet.setSliceSpace(3f);
        dataSet.setValueTextSize(18f);
        dataSet.setValueTextColor(Color.BLACK);

        // ✅ Custom ValueFormatter to show count + percentage
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int count = Math.round(value * total / 100f);
                return count + " (" + (int) value + "%)";
            }
        });

        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.animateY(1000);
        pieChart.invalidate();
    }

    public View getView() {
        return view;
    }
}
