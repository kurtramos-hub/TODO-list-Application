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
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private TextView btnAdd, incomeTotalText, expenseTotalText;
    private ImageView btnFilter;
    private LinearLayout navHome, navChart, navProfile;

    private RecyclerView transactionRecyclerView;
    private ArrayList<Transaction> transactionList;
    private TransactionAdapter adapter;

    private String selectedFilter = "All";
    private String selectedSort = "Newest";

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

        initViews();
        setupRecyclerView();
        setupClickListeners();
        loadTransactions();
    }

    private void initViews() {
        btnFilter = findViewById(R.id.btnFilter);
        btnAdd = findViewById(R.id.btnAdd);
        incomeTotalText = findViewById(R.id.incomeTotalText);
        expenseTotalText = findViewById(R.id.expenseTotalText);
        navHome = findViewById(R.id.navHome);
        navChart = findViewById(R.id.navChart);
        navProfile = findViewById(R.id.navProfile);
        transactionRecyclerView = findViewById(R.id.transactionRecyclerView);
    }

    private void setupRecyclerView() {
        transactionList = new ArrayList<>();
        adapter = new TransactionAdapter(transactionList, new TransactionAdapter.OnTransactionActionListener() {
            @Override
            public void onDelete(Transaction transaction) {
                deleteTransaction(transaction);
            }

            @Override
            public void onEdit(Transaction transaction) {
                showEditTransactionDialog(transaction);
            }
        });

        transactionRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        transactionRecyclerView.setAdapter(adapter);
    }

    private void setupClickListeners() {
        btnAdd.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, ExpenseActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        btnFilter.setOnClickListener(v -> showFilterSheet());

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

    /**
     * Shows filter and sort options in a bottom sheet.
     */
    private void showFilterSheet() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_filter, null);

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

        // Highlight currently selected
        if (selectedFilter.equals("Income")) selectButton(filterIncome);
        else if (selectedFilter.equals("Expense")) selectButton(filterExpense);

        if (selectedSort.equals("Highest")) selectButton(sortHighest);
        else if (selectedSort.equals("Lowest")) selectButton(sortLowest);
        else if (selectedSort.equals("Newest")) selectButton(sortNewest);
        else if (selectedSort.equals("Oldest")) selectButton(sortOldest);

        filterIncome.setOnClickListener(v -> { tempFilter[0] = "Income"; resetButtonStyles(filterIncome, filterExpense); selectButton(filterIncome); });
        filterExpense.setOnClickListener(v -> { tempFilter[0] = "Expense"; resetButtonStyles(filterIncome, filterExpense); selectButton(filterExpense); });
        sortHighest.setOnClickListener(v -> { tempSort[0] = "Highest"; resetButtonStyles(sortHighest, sortLowest, sortNewest, sortOldest); selectButton(sortHighest); });
        sortLowest.setOnClickListener(v -> { tempSort[0] = "Lowest"; resetButtonStyles(sortHighest, sortLowest, sortNewest, sortOldest); selectButton(sortLowest); });
        sortNewest.setOnClickListener(v -> { tempSort[0] = "Newest"; resetButtonStyles(sortHighest, sortLowest, sortNewest, sortOldest); selectButton(sortNewest); });
        sortOldest.setOnClickListener(v -> { tempSort[0] = "Oldest"; resetButtonStyles(sortHighest, sortLowest, sortNewest, sortOldest); selectButton(sortOldest); });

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

    private void selectButton(AppCompatButton button) {
        button.setBackgroundResource(R.drawable.filter_button);
        button.setTextColor(0xFFFFFFFF);
    }

    private void resetButtonStyles(AppCompatButton... buttons) {
        for (AppCompatButton button : buttons) {
            button.setBackgroundResource(R.drawable.filter_button_outline);
            button.setTextColor(0xFFFFFFFF);
        }
    }

    //update and delete
    private void showEditTransactionDialog(Transaction transaction) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.item_edit_row, null);
        dialog.setContentView(view);

        Spinner categorySpinner = view.findViewById(R.id.editCategorySpinner);
        EditText amountInput = view.findViewById(R.id.editAmountInput);
        AppCompatButton btnUpdate = view.findViewById(R.id.btnUpdate);
        AppCompatButton btnDelete = view.findViewById(R.id.btnDelete);

        String[] categories = transaction.getType().equalsIgnoreCase("Income") ?
                new String[]{"Allowance", "Salary", "Investment", "Bonus", "Part-time"} :
                new String[]{"Transport", "Food", "Entertainment", "Grocery", "Electronics", "Gifts", "Clothing", "Beauty", "Medical"};

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, categories);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(spinnerAdapter);

        amountInput.setText(String.valueOf(transaction.getAmount()));
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(transaction.getCategory())) {
                categorySpinner.setSelection(i);
                break;
            }
        }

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
                        loadTransactions();
                        dialog.dismiss();
                    });
        });

        btnDelete.setOnClickListener(v -> {
            deleteTransaction(transaction);
            dialog.dismiss();
        });

        dialog.show();
    }

    //filters
    private void loadTransactions() {
        if (mAuth.getCurrentUser() == null) return;

        db.collection("transactions")
                .whereEqualTo("userId", mAuth.getCurrentUser().getUid())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    transactionList.clear();
                    double totalIncome = 0;
                    double totalExpense = 0;

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Transaction transaction = doc.toObject(Transaction.class);
                        transaction.setId(doc.getId()); // Ensure ID is set

                        if ("Income".equals(transaction.getType())) {
                            totalIncome += transaction.getAmount();
                        } else {
                            totalExpense += transaction.getAmount();
                        }

                        if (selectedFilter.equals("All") || selectedFilter.equalsIgnoreCase(transaction.getType())) {
                            transactionList.add(transaction);
                        }
                    }

                    sortList();
                    updateUI(totalIncome, totalExpense);
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void sortList() {
        if (selectedSort.equals("Highest")) {
            Collections.sort(transactionList, (a, b) -> Double.compare(b.getAmount(), a.getAmount()));
        } else if (selectedSort.equals("Lowest")) {
            Collections.sort(transactionList, (a, b) -> Double.compare(a.getAmount(), b.getAmount()));
        } else if (selectedSort.equals("Newest")) {
            Collections.sort(transactionList, (a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));
        } else if (selectedSort.equals("Oldest")) {
            Collections.sort(transactionList, (a, b) -> Long.compare(a.getTimestamp(), b.getTimestamp()));
        }
    }

    private void updateUI(double totalIncome, double totalExpense) {
        incomeTotalText.setText(String.format(Locale.getDefault(), "₱ %.2f", totalIncome));
        expenseTotalText.setText(String.format(Locale.getDefault(), "₱ %.2f", totalExpense));
        adapter.notifyDataSetChanged();
    }

    private void deleteTransaction(Transaction transaction) {
        db.collection("transactions").document(transaction.getId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Transaction Deleted", Toast.LENGTH_SHORT).show();
                    loadTransactions();
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTransactions();
    }
}