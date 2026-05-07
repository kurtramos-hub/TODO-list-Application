package com.example.iptfinalproject;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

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

    PieChart expenseChart, incomeChart;
    LinearLayout expenseLegendContainer, incomeLegendContainer;
    LinearLayout navHome, navChart, navProfile;
    
    LinearLayout monthFilterContainer;
    TextView monthText;
    Calendar selectedCalendar = Calendar.getInstance();

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    // Modern Blue Gradient Palette
    int[] chartColors = {
            Color.parseColor("#0048DC"),
            Color.parseColor("#0078DC"),
            Color.parseColor("#149BDC"),
            Color.parseColor("#28B9DC"),
            Color.parseColor("#46D2E1")
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chart);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        expenseChart = findViewById(R.id.expenseChart);
        incomeChart = findViewById(R.id.incomeChart);
        expenseLegendContainer = findViewById(R.id.expenseLegendContainer);
        incomeLegendContainer = findViewById(R.id.incomeLegendContainer);
        
        monthFilterContainer = findViewById(R.id.monthFilterContainer);
        monthText = findViewById(R.id.monthText);

        navHome = findViewById(R.id.navHome);
        navChart = findViewById(R.id.navChart);
        navProfile = findViewById(R.id.navProfile);

        setupNavigation();
        updateMonthText();
        monthFilterContainer.setOnClickListener(v -> showMonthYearPicker());
        loadChartData();
    }

    private void updateMonthText() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        monthText.setText(sdf.format(selectedCalendar.getTime()));
    }

    private void showMonthYearPicker() {
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        layout.setGravity(android.view.Gravity.CENTER);

        final android.widget.NumberPicker monthPicker = new android.widget.NumberPicker(this);
        monthPicker.setMinValue(0);
        monthPicker.setMaxValue(11);
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        monthPicker.setDisplayedValues(months);
        monthPicker.setValue(selectedCalendar.get(Calendar.MONTH));

        final android.widget.NumberPicker yearPicker = new android.widget.NumberPicker(this);
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        yearPicker.setMinValue(currentYear - 10);
        yearPicker.setMaxValue(currentYear + 10);
        yearPicker.setValue(selectedCalendar.get(Calendar.YEAR));

        layout.addView(monthPicker, new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, 
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT));
        layout.addView(yearPicker, new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, 
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT));

        new android.app.AlertDialog.Builder(this)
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

    private void setupNavigation() {
        navHome.setOnClickListener(v -> {
            startActivity(new Intent(ChartActivity.this, DashboardActivity.class));
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            finish();
        });

        navChart.setOnClickListener(v -> {
            // current page
        });

        navProfile.setOnClickListener(v -> {
            startActivity(new Intent(ChartActivity.this, ProfileActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            finish();
        });
    }

    private void loadChartData() {
        Calendar start = (Calendar) selectedCalendar.clone();
        start.set(Calendar.DAY_OF_MONTH, 1);
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);

        Calendar end = (Calendar) selectedCalendar.clone();
        end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH));
        end.set(Calendar.HOUR_OF_DAY, 23);
        end.set(Calendar.MINUTE, 59);
        end.set(Calendar.SECOND, 59);
        end.set(Calendar.MILLISECOND, 999);

        long startMillis = start.getTimeInMillis();
        long endMillis = end.getTimeInMillis();

        if (mAuth.getCurrentUser() == null) {
            return;
        }

        db.collection("transactions")
                .whereEqualTo("userId", mAuth.getCurrentUser().getUid())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    HashMap<String, Double> expenseMap = new HashMap<>();
                    HashMap<String, Double> incomeMap = new HashMap<>();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {

                        Long transactionTime = getTransactionMillis(doc);

                        if (transactionTime == null) continue;

                        if (transactionTime < startMillis || transactionTime > endMillis) {
                            continue;
                        }

                        String type = doc.getString("type");
                        String category = doc.getString("category");
                        Double amount = doc.getDouble("amount");

                        if (type == null || category == null || amount == null) continue;

                        if (type.equalsIgnoreCase("Expense")) {
                            expenseMap.put(category, expenseMap.getOrDefault(category, 0.0) + amount);
                        } else if (type.equalsIgnoreCase("Income")) {
                            incomeMap.put(category, incomeMap.getOrDefault(category, 0.0) + amount);
                        }
                    }

                    setupPieChart(expenseChart, expenseMap, expenseLegendContainer);
                    setupPieChart(incomeChart, incomeMap, incomeLegendContainer);
                });
    }

    private Long getTransactionMillis(QueryDocumentSnapshot doc) {
        Object timestamp = doc.get("timestamp");

        if (timestamp instanceof Long) {
            return (Long) timestamp;
        }

        if (timestamp instanceof com.google.firebase.Timestamp) {
            return ((com.google.firebase.Timestamp) timestamp).toDate().getTime();
        }

        if (timestamp instanceof java.util.Date) {
            return ((java.util.Date) timestamp).getTime();
        }

        return null;
    }

    private void setupPieChart(PieChart chart, HashMap<String, Double> dataMap, LinearLayout legendContainer) {
        legendContainer.removeAllViews();

        if (dataMap.isEmpty()) {
            chart.clear();
            TextView noData = new TextView(this);
            noData.setText("No data recorded");
            noData.setTextColor(Color.GRAY);
            noData.setGravity(Gravity.CENTER);
            legendContainer.addView(noData);
            return;
        }

        // 1. Sort entries by value descending
        List<Map.Entry<String, Double>> list = new ArrayList<>(dataMap.entrySet());
        Collections.sort(list, (a, b) -> b.getValue().compareTo(a.getValue()));

        // 2. Process top 4 and "Other"
        ArrayList<PieEntry> entries = new ArrayList<>();
        double total = 0;
        for (Double val : dataMap.values()) total += val;

        double otherSum = 0;
        int count = 0;
        List<ChartEntry> processedEntries = new ArrayList<>();

        for (Map.Entry<String, Double> entry : list) {
            if (count < 4) {
                processedEntries.add(new ChartEntry(entry.getKey(), entry.getValue()));
                entries.add(new PieEntry(entry.getValue().floatValue(), entry.getKey()));
            } else {
                otherSum += entry.getValue();
            }
            count++;
        }

        if (otherSum > 0) {
            processedEntries.add(new ChartEntry("Other", otherSum));
            entries.add(new PieEntry((float) otherSum, "Other"));
        }

        // 3. Configure Chart
        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(chartColors);
        dataSet.setDrawValues(false);
        dataSet.setSliceSpace(2f);

        PieData pieData = new PieData(dataSet);
        chart.setData(pieData);
        chart.setDrawHoleEnabled(true);
        chart.setHoleRadius(75f); // Thinner donut
        chart.setHoleColor(Color.TRANSPARENT);
        chart.setTransparentCircleRadius(0f);
        chart.setDrawEntryLabels(false);
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.setRotationEnabled(true);
        chart.setHighlightPerTapEnabled(true);
        chart.animateY(1000);
        chart.invalidate();

        // 4. Build Custom Legend
        for (int i = 0; i < processedEntries.size(); i++) {
            ChartEntry entry = processedEntries.get(i);
            int color = chartColors[i % chartColors.length];
            addLegendRow(legendContainer, entry.name, entry.amount, total, color);
        }
    }

    private void addLegendRow(LinearLayout container, String name, double amount, double total, int color) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, 8, 0, 8);

        // Colored Circle
        ImageView circle = new ImageView(this);
        circle.setImageResource(R.drawable.legend_circle);
        circle.setColorFilter(color);
        LinearLayout.LayoutParams circleParams = new LinearLayout.LayoutParams(24, 24);
        circleParams.setMargins(0, 0, 16, 0);
        row.addView(circle, circleParams);

        // Category Name
        TextView nameText = new TextView(this);
        nameText.setText(name);
        nameText.setTextColor(Color.WHITE);
        nameText.setTextSize(14);
        nameText.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(nameText);

        // Percentage
        int percent = (int) Math.round((amount / total) * 100);
        TextView percentText = new TextView(this);
        percentText.setText(percent + "%");
        percentText.setTextColor(Color.WHITE);
        percentText.setTextSize(14);
        percentText.setTypeface(null, Typeface.BOLD);
        row.addView(percentText);

        container.addView(row);
    }

    private static class ChartEntry {
        String name;
        double amount;
        ChartEntry(String name, double amount) {
            this.name = name;
            this.amount = amount;
        }
    }
}
