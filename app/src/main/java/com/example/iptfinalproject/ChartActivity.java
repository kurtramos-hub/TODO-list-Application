package com.example.iptfinalproject;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ChartActivity extends AppCompatActivity {

    private PieChart expenseChart, incomeChart;
    private LinearLayout expenseLegendContainer, incomeLegendContainer;
    private LinearLayout navHome, navChart, navProfile, monthFilterContainer;
    private TextView monthText;
    private final Calendar selectedCalendar = Calendar.getInstance();

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private final int[] chartColors = {
            Color.parseColor("#6B9080"), // Sage Green
            Color.parseColor("#A4C3B2"), // Mint Green
            Color.parseColor("#FFB7C3"), // Soft Pink
            Color.parseColor("#EEC6CA"), // Light Pink
            Color.parseColor("#DED6D1")  // Neutral Beige
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chart);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initViews();
        setupNavigation();
        updateMonthText();
        loadChartData();
    }

    private void initViews() {
        expenseChart = findViewById(R.id.expenseChart);
        incomeChart = findViewById(R.id.incomeChart);
        expenseLegendContainer = findViewById(R.id.expenseLegendContainer);
        incomeLegendContainer = findViewById(R.id.incomeLegendContainer);
        monthFilterContainer = findViewById(R.id.monthFilterContainer);
        monthText = findViewById(R.id.monthText);
        navHome = findViewById(R.id.navHome);
        navChart = findViewById(R.id.navChart);
        navProfile = findViewById(R.id.navProfile);

        monthFilterContainer.setOnClickListener(v -> showMonthYearPicker());
    }

    private void setupNavigation() {
        navHome.setOnClickListener(v -> {
            startActivity(new Intent(this, DashboardActivity.class));
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            finish();
        });
        navProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            finish();
        });
    }

    private void updateMonthText() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        monthText.setText(sdf.format(selectedCalendar.getTime()));
    }

    private void showMonthYearPicker() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER);

        NumberPicker monthPicker = new NumberPicker(this);
        monthPicker.setMinValue(0);
        monthPicker.setMaxValue(11);
        monthPicker.setDisplayedValues(new String[]{"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"});
        monthPicker.setValue(selectedCalendar.get(Calendar.MONTH));

        NumberPicker yearPicker = new NumberPicker(this);
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        yearPicker.setMinValue(currentYear - 5);
        yearPicker.setMaxValue(currentYear + 5);
        yearPicker.setValue(selectedCalendar.get(Calendar.YEAR));

        layout.addView(monthPicker);
        layout.addView(yearPicker);

        new AlertDialog.Builder(this)
                .setTitle("Select Month and Year")
                .setView(layout)
                .setPositiveButton("OK", (dialog, which) -> {
                    selectedCalendar.set(Calendar.MONTH, monthPicker.getValue());
                    selectedCalendar.set(Calendar.YEAR, yearPicker.getValue());
                    updateMonthText();
                    loadChartData();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void loadChartData() {
        if (mAuth.getCurrentUser() == null) return;

        Calendar start = (Calendar) selectedCalendar.clone();
        start.set(Calendar.DAY_OF_MONTH, 1);
        start.set(Calendar.HOUR_OF_DAY, 0);

        Calendar end = (Calendar) selectedCalendar.clone();
        end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH));
        end.set(Calendar.HOUR_OF_DAY, 23);

        db.collection("transactions")
                .whereEqualTo("userId", mAuth.getCurrentUser().getUid())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    HashMap<String, Double> expenseMap = new HashMap<>();
                    HashMap<String, Double> incomeMap = new HashMap<>();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Long time = doc.getLong("timestamp");
                        if (time == null || time < start.getTimeInMillis() || time > end.getTimeInMillis()) continue;

                        String type = doc.getString("type");
                        String category = doc.getString("category");
                        Double amount = doc.getDouble("amount");

                        if (type != null && category != null && amount != null) {
                            if (type.equalsIgnoreCase("Expense")) expenseMap.put(category, expenseMap.getOrDefault(category, 0.0) + amount);
                            else if (type.equalsIgnoreCase("Income")) incomeMap.put(category, incomeMap.getOrDefault(category, 0.0) + amount);
                        }
                    }
                    setupPieChart(expenseChart, expenseMap, expenseLegendContainer);
                    setupPieChart(incomeChart, incomeMap, incomeLegendContainer);
                });
    }

    private void setupPieChart(PieChart chart, HashMap<String, Double> dataMap, LinearLayout legendContainer) {
        legendContainer.removeAllViews();
        if (dataMap.isEmpty()) {
            chart.clear();
            TextView tv = new TextView(this);
            tv.setText("No data");
            tv.setGravity(Gravity.CENTER);
            legendContainer.addView(tv);
            return;
        }

        List<Map.Entry<String, Double>> sorted = new ArrayList<>(dataMap.entrySet());
        Collections.sort(sorted, (a, b) -> b.getValue().compareTo(a.getValue()));

        ArrayList<PieEntry> entries = new ArrayList<>();
        double total = 0;
        for (Double val : dataMap.values()) total += val;

        int count = 0;
        double otherSum = 0;
        List<Map.Entry<String, Double>> displayed = new ArrayList<>();

        for (Map.Entry<String, Double> entry : sorted) {
            if (count < 4) {
                entries.add(new PieEntry(entry.getValue().floatValue(), entry.getKey()));
                displayed.add(entry);
            } else otherSum += entry.getValue();
            count++;
        }

        if (otherSum > 0) {
            entries.add(new PieEntry((float) otherSum, "Other"));
            displayed.add(new java.util.AbstractMap.SimpleEntry<>("Other", otherSum));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(chartColors);
        dataSet.setDrawValues(false);

        chart.setData(new PieData(dataSet));
        chart.setHoleRadius(75f);
        chart.setHoleColor(Color.TRANSPARENT);
        chart.setDrawEntryLabels(false);
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.animateY(800);
        chart.invalidate();

        for (int i = 0; i < displayed.size(); i++) {
            addLegendRow(legendContainer, displayed.get(i).getKey(), displayed.get(i).getValue(), total, chartColors[i % chartColors.length]);
        }
    }

    private void addLegendRow(LinearLayout container, String name, double amount, double total, int color) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, 8, 0, 8);

        ImageView circle = new ImageView(this);
        circle.setImageResource(R.drawable.legend_circle);
        circle.setColorFilter(color);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(24, 24);
        cp.setMargins(0, 0, 16, 0);
        row.addView(circle, cp);

        TextView nameText = new TextView(this);
        nameText.setText(name);
        nameText.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        row.addView(nameText);

        TextView pText = new TextView(this);
        pText.setText((int) Math.round((amount / total) * 100) + "%");
        pText.setTypeface(null, Typeface.BOLD);
        row.addView(pText);

        container.addView(row);
    }
}