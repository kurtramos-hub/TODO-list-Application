package com.example.iptfinalproject;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;

public class ChartActivity extends AppCompatActivity {

    PieChart expenseChart, incomeChart;
    TextView expenseLegend, incomeLegend;
    LinearLayout navHome, navChart, navProfile;

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    int[] chartColors = {
            Color.rgb(0, 72, 220),
            Color.rgb(0, 120, 220),
            Color.rgb(20, 155, 220),
            Color.rgb(40, 185, 220),
            Color.rgb(70, 210, 225)
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chart);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        expenseChart = findViewById(R.id.expenseChart);
        incomeChart = findViewById(R.id.incomeChart);
        expenseLegend = findViewById(R.id.expenseLegend);
        incomeLegend = findViewById(R.id.incomeLegend);

        navHome = findViewById(R.id.navHome);
        navChart = findViewById(R.id.navChart);
        navProfile = findViewById(R.id.navProfile);

        setupNavigation();
        loadChartData();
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
        db.collection("transactions")
                .whereEqualTo("userId", mAuth.getCurrentUser().getUid())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    HashMap<String, Double> expenseMap = new HashMap<>();
                    HashMap<String, Double> incomeMap = new HashMap<>();

                    for (var doc : queryDocumentSnapshots) {
                        String type = doc.getString("type");
                        String category = doc.getString("category");
                        Double amount = doc.getDouble("amount");

                        if (type == null || category == null || amount == null) {
                            continue;
                        }

                        if (type.equals("Expense")) {
                            expenseMap.put(category, expenseMap.getOrDefault(category, 0.0) + amount);
                        } else if (type.equals("Income")) {
                            incomeMap.put(category, incomeMap.getOrDefault(category, 0.0) + amount);
                        }
                    }

                    setupPieChart(expenseChart, expenseMap, expenseLegend);
                    setupPieChart(incomeChart, incomeMap, incomeLegend);
                });
    }

    private void setupPieChart(PieChart chart, HashMap<String, Double> dataMap, TextView legendText) {
        ArrayList<PieEntry> entries = new ArrayList<>();

        double total = 0;
        for (double value : dataMap.values()) {
            total += value;
        }

        StringBuilder legend = new StringBuilder();

        if (dataMap.isEmpty() || total == 0) {
            entries.add(new PieEntry(1, "No Data"));
            legend.append("No data yet");

        } else {
            int index = 0;

            for (String category : dataMap.keySet()) {
                double amount = dataMap.get(category);
                float percent = (float) ((amount / total) * 100);

                entries.add(new PieEntry((float) amount, category));

                legend.append("●  ")
                        .append(category)
                        .append("        ")
                        .append(String.format("%.0f", percent))
                        .append("%\n\n");

                index++;
            }
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(chartColors);
        dataSet.setDrawValues(false);

        PieData pieData = new PieData(dataSet);

        chart.setData(pieData);
        chart.setDrawHoleEnabled(true);
        chart.setHoleRadius(55f);
        chart.setTransparentCircleRadius(60f);
        chart.setHoleColor(Color.BLACK);
        chart.setDrawEntryLabels(false);
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.setRotationEnabled(false);
        chart.setUsePercentValues(false);
        chart.invalidate();

        legendText.setText(legend.toString());
    }
}