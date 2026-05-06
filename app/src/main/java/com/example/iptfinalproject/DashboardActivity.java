package com.example.iptfinalproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    TextView btnAdd, incomeTotalText, expenseTotalText;
    ImageView btnFilter;
    LinearLayout navHome, navChart, navProfile;

    RecyclerView transactionRecyclerView;
    ArrayList<TransactionGroup> transactionList;
    TransactionAdapter adapter;

    String selectedFilter = "All";
    String selectedSort = "Newest";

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
        transactionRecyclerView.setVisibility(View.VISIBLE);

        transactionList = new ArrayList<>();

        adapter = new TransactionAdapter(
                transactionList,
                new TransactionAdapter.OnTransactionActionListener() {
                    @Override
                    public void onDelete(TransactionGroup group) {
                        deleteTransactionGroup(group);
                    }

                    @Override
                    public void onEdit(TransactionGroup group) {
                        if (group.getTransactions() != null && !group.getTransactions().isEmpty()) {
                            showCardOptions(group.getTransactions().get(0));
                        }
                    }
                }
        );

        transactionRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        transactionRecyclerView.setAdapter(adapter);

        loadTransactions();

        btnAdd.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, ExpenseActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        btnFilter.setOnClickListener(v -> showFilterSheet());

        navHome.setOnClickListener(v -> {
            // current page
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

    private void showFilterSheet() {
        BottomSheetDialog bottomSheetDialog =
                new BottomSheetDialog(DashboardActivity.this);

        View view = getLayoutInflater()
                .inflate(R.layout.bottom_sheet_filter, null);

        AppCompatButton filterIncome = view.findViewById(R.id.filterIncome);
        AppCompatButton filterExpense = view.findViewById(R.id.filterExpense);
        AppCompatButton sortHighest = view.findViewById(R.id.sortHighest);
        AppCompatButton sortLowest = view.findViewById(R.id.sortLowest);
        AppCompatButton sortNewest = view.findViewById(R.id.sortNewest);
        AppCompatButton sortOldest = view.findViewById(R.id.sortOldest);
        AppCompatButton btnApply = view.findViewById(R.id.btnApply);
        AppCompatButton btnReset = view.findViewById(R.id.btnReset);

        final String[] tempFilter = {selectedFilter};
        final String[] tempSort = {selectedSort};

        if (selectedFilter.equals("Income")) {
            selectFilterButton(filterIncome);
        } else if (selectedFilter.equals("Expense")) {
            selectFilterButton(filterExpense);
        }

        if (selectedSort.equals("Highest")) {
            selectFilterButton(sortHighest);
        } else if (selectedSort.equals("Lowest")) {
            selectFilterButton(sortLowest);
        } else if (selectedSort.equals("Newest")) {
            selectFilterButton(sortNewest);
        } else if (selectedSort.equals("Oldest")) {
            selectFilterButton(sortOldest);
        }

        filterIncome.setOnClickListener(v -> {
            tempFilter[0] = "Income";
            resetFilterButtons(filterIncome, filterExpense);
            selectFilterButton(filterIncome);
        });

        filterExpense.setOnClickListener(v -> {
            tempFilter[0] = "Expense";
            resetFilterButtons(filterIncome, filterExpense);
            selectFilterButton(filterExpense);
        });

        sortHighest.setOnClickListener(v -> {
            tempSort[0] = "Highest";
            resetFilterButtons(sortHighest, sortLowest, sortNewest, sortOldest);
            selectFilterButton(sortHighest);
        });

        sortLowest.setOnClickListener(v -> {
            tempSort[0] = "Lowest";
            resetFilterButtons(sortHighest, sortLowest, sortNewest, sortOldest);
            selectFilterButton(sortLowest);
        });

        sortNewest.setOnClickListener(v -> {
            tempSort[0] = "Newest";
            resetFilterButtons(sortHighest, sortLowest, sortNewest, sortOldest);
            selectFilterButton(sortNewest);
        });

        sortOldest.setOnClickListener(v -> {
            tempSort[0] = "Oldest";
            resetFilterButtons(sortHighest, sortLowest, sortNewest, sortOldest);
            selectFilterButton(sortOldest);
        });

        btnApply.setOnClickListener(v -> {
            selectedFilter = tempFilter[0];
            selectedSort = tempSort[0];
            loadTransactions();
            bottomSheetDialog.dismiss();
        });

        btnReset.setOnClickListener(v -> {
            selectedFilter = "All";
            selectedSort = "Newest";
            loadTransactions();
            bottomSheetDialog.dismiss();
        });

        bottomSheetDialog.setContentView(view);
        bottomSheetDialog.show();
    }

    private void selectFilterButton(AppCompatButton button) {
        button.setBackgroundResource(R.drawable.filter_button_blue);
        button.setTextColor(0xFFFFFFFF);
    }

    private void resetFilterButtons(AppCompatButton... buttons) {
        for (AppCompatButton button : buttons) {
            button.setBackgroundResource(R.drawable.filter_button_outline);
            button.setTextColor(0xFFFFFFFF);
        }
    }

    private void showCardOptions(Transaction transaction) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.item_edit_row, null);
        dialog.setContentView(view);

        Spinner categorySpinner = view.findViewById(R.id.editCategorySpinner);
        EditText amountInput = view.findViewById(R.id.editAmountInput);
        AppCompatButton btnUpdate = view.findViewById(R.id.btnUpdate);
        AppCompatButton btnDelete = view.findViewById(R.id.btnDelete);

        // 1. Setup Spinner Categories based on type
        String[] categories = transaction.getType().equalsIgnoreCase("Income") ?
                new String[]{"Allowance", "Salary", "Investment", "Bonus", "Part-time"} :
                new String[]{"Transport", "Food", "Entertainment", "Grocery", "Electronics", "Gifts", "Clothing", "Beauty", "Medical"};

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                R.layout.spinner_item, categories);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(spinnerAdapter);

        // 2. Set Current Values
        amountInput.setText(String.valueOf(transaction.getAmount()));
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(transaction.getCategory())) {
                categorySpinner.setSelection(i);
                break;
            }
        }

        // 3. Update Logic
        btnUpdate.setOnClickListener(v -> {
            String newAmount = amountInput.getText().toString().trim();
            String newCategory = categorySpinner.getSelectedItem().toString();

            if (newAmount.isEmpty()) return;

            HashMap<String, Object> updates = new HashMap<>();
            updates.put("amount", Double.parseDouble(newAmount));
            updates.put("category", newCategory);

            db.collection("transactions").document(transaction.getId())
                    .update(updates)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Transaction Updated", Toast.LENGTH_SHORT).show();
                        loadTransactions(); // Refresh list
                        dialog.dismiss();
                    });
        });

        // 4. Delete Logic
        btnDelete.setOnClickListener(v -> {
            // Optional: Add an "Are you sure?" AlertDialog here
            db.collection("transactions").document(transaction.getId())
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Transaction Deleted", Toast.LENGTH_SHORT).show();
                        loadTransactions(); // Refresh list
                        dialog.dismiss();
                    });
        });

        dialog.show();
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

                        if (category == null) {
                            category = "Unknown";
                        }

                        if (type == null) {
                            type = "Expense";
                        }

                        if (amountValue == null) {
                            continue;
                        }

                        if (timestampValue == null) {
                            timestampValue = System.currentTimeMillis();
                        }

                        if (sessionId == null || sessionId.isEmpty()) {
                            sessionId = doc.getId();
                        }

                        Transaction transaction = new Transaction(
                                doc.getId(),
                                category,
                                type,
                                amountValue,
                                timestampValue,
                                sessionId
                        );

                        if (!groupedMap.containsKey(sessionId)) {
                            groupedMap.put(
                                    sessionId,
                                    new TransactionGroup(sessionId, type)
                            );
                        }

                        groupedMap.get(sessionId).addTransaction(transaction);

                        if ("Income".equals(type)) {
                            totalIncome += amountValue;
                        } else {
                            totalExpense += amountValue;
                        }
                    }

                    transactionList.addAll(groupedMap.values());

                    if (!selectedFilter.equals("All")) {
                        ArrayList<TransactionGroup> filteredList = new ArrayList<>();

                        for (TransactionGroup group : transactionList) {
                            if (selectedFilter.equals(group.getType())) {
                                filteredList.add(group);
                            }
                        }

                        transactionList.clear();
                        transactionList.addAll(filteredList);
                    }

                    if (selectedSort.equals("Highest")) {
                        Collections.sort(transactionList, (a, b) ->
                                Double.compare(b.getTotalAmount(), a.getTotalAmount()));
                    } else if (selectedSort.equals("Lowest")) {
                        Collections.sort(transactionList, (a, b) ->
                                Double.compare(a.getTotalAmount(), b.getTotalAmount()));
                    } else if (selectedSort.equals("Newest")) {
                        Collections.sort(transactionList, (a, b) ->
                                Long.compare(
                                        b.getTransactions().get(0).getTimestamp(),
                                        a.getTransactions().get(0).getTimestamp()
                                ));
                    } else if (selectedSort.equals("Oldest")) {
                        Collections.sort(transactionList, (a, b) ->
                                Long.compare(
                                        a.getTransactions().get(0).getTimestamp(),
                                        b.getTransactions().get(0).getTimestamp()
                                ));
                    }

                    incomeTotalText.setText(String.format(Locale.getDefault(), "₱ %.2f", totalIncome));
                    expenseTotalText.setText(String.format(Locale.getDefault(), "₱ %.2f", totalExpense));

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(
                            DashboardActivity.this,
                            "Firestore error: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void deleteTransactionGroup(TransactionGroup group) {
        for (Transaction transaction : group.getTransactions()) {
            db.collection("transactions")
                    .document(transaction.getId())
                    .delete();
        }

        loadTransactions();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (mAuth != null && mAuth.getCurrentUser() != null) {
            loadTransactions();
        }
    }
}