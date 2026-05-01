package com.example.iptfinalproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;

public class DashboardActivity extends AppCompatActivity {

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    TextView btnFilter, btnAdd, incomeTotalText, expenseTotalText;
    LinearLayout navHome, navChart, navProfile;

    RecyclerView transactionRecyclerView;
    ArrayList<TransactionGroup> transactionList;
    TransactionAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();

        if (mAuth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_dashboard);

        db = FirebaseFirestore.getInstance();

        btnFilter = findViewById(R.id.btnFilter);
        btnAdd = findViewById(R.id.btnAdd);
        incomeTotalText = findViewById(R.id.incomeTotalText);
        expenseTotalText = findViewById(R.id.expenseTotalText);

        navHome = findViewById(R.id.navHome);
        navChart = findViewById(R.id.navChart);
        navProfile = findViewById(R.id.navProfile);

        transactionRecyclerView = findViewById(R.id.transactionRecyclerView);
        transactionList = new ArrayList<>();
        adapter = new TransactionAdapter(transactionList);

        transactionRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        transactionRecyclerView.setAdapter(adapter);

        loadTransactions();

        btnAdd.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, ExpenseActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        btnFilter.setOnClickListener(v -> {
            BottomSheetDialog bottomSheetDialog =
                    new BottomSheetDialog(DashboardActivity.this);

            View view = getLayoutInflater()
                    .inflate(R.layout.bottom_sheet_filter, null);

            bottomSheetDialog.setContentView(view);
            bottomSheetDialog.show();
        });

        navChart.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, ChartActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            finish();
        });

        navProfile.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, ProfileActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            finish();
        });
    }

    private void loadTransactions() {
        db.collection("transactions")
                .whereEqualTo("userId", mAuth.getCurrentUser().getUid())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    transactionList.clear();

                    HashMap<String, TransactionGroup> groupedMap = new HashMap<>();

                    double totalIncome = 0;
                    double totalExpense = 0;

                    for (var doc : queryDocumentSnapshots) {

                        String category = doc.getString("category");
                        String type = doc.getString("type");
                        Double amountValue = doc.getDouble("amount");
                        Long timestampValue = doc.getLong("timestamp");
                        String sessionId = doc.getString("sessionId");

                        if (amountValue == null || timestampValue == null) {
                            continue;
                        }

                        if (sessionId == null) {
                            sessionId = doc.getId();
                        }

                        Transaction transaction = new Transaction(
                                category,
                                type,
                                amountValue,
                                timestampValue
                        );

                        if (!groupedMap.containsKey(sessionId)) {
                            groupedMap.put(sessionId, new TransactionGroup(sessionId, type));
                        }

                        groupedMap.get(sessionId).addTransaction(transaction);

                        if ("Income".equals(type)) {
                            totalIncome += amountValue;
                        } else {
                            totalExpense += amountValue;
                        }
                    }

                    transactionList.addAll(groupedMap.values());

                    incomeTotalText.setText("₱ " + totalIncome);
                    expenseTotalText.setText("₱ " + totalExpense);

                    adapter.notifyDataSetChanged();
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mAuth != null && mAuth.getCurrentUser() != null) {
            loadTransactions();
        }
    }
}