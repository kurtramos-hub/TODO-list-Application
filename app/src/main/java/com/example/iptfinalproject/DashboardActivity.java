package com.example.iptfinalproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;

public class DashboardActivity extends AppCompatActivity {

    TextView welcomeText, totalText;
    EditText inputTitle, inputCategory, inputAmount;
    Button btnAdd, btnUpdate, btnLogout;
    ListView expenseListView;

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    ArrayList<Expense> expenseArrayList;
    ArrayList<String> expenseDisplayList;
    ArrayAdapter<String> adapter;

    String selectedExpenseId = null;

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

        welcomeText = findViewById(R.id.welcomeText);
        totalText = findViewById(R.id.totalText);
        inputTitle = findViewById(R.id.inputTitle);
        inputCategory = findViewById(R.id.inputCategory);
        inputAmount = findViewById(R.id.inputAmount);
        btnAdd = findViewById(R.id.btnAdd);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnLogout = findViewById(R.id.btnLogout);
        expenseListView = findViewById(R.id.expenseListView);

        welcomeText.setText("Welcome, " + mAuth.getCurrentUser().getEmail());

        db = FirebaseFirestore.getInstance();

        expenseArrayList = new ArrayList<>();
        expenseDisplayList = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                expenseDisplayList
        );

        expenseListView.setAdapter(adapter);

        loadExpenses();

        btnAdd.setOnClickListener(v -> addExpense());

        btnUpdate.setOnClickListener(v -> updateExpense());

        expenseListView.setOnItemClickListener((parent, view, position, id) -> {
            Expense expense = expenseArrayList.get(position);

            selectedExpenseId = expense.getId();

            inputTitle.setText(expense.getTitle());
            inputCategory.setText(expense.getCategory());
            inputAmount.setText(String.valueOf(expense.getAmount()));
        });

        expenseListView.setOnItemLongClickListener((parent, view, position, id) -> {
            Expense expense = expenseArrayList.get(position);

            db.collection("expenses")
                    .document(expense.getId())
                    .delete();

            Toast.makeText(this, "Expense deleted", Toast.LENGTH_SHORT).show();

            return true;
        });

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void addExpense() {

        String title = inputTitle.getText().toString().trim();
        String category = inputCategory.getText().toString().trim();
        String amountText = inputAmount.getText().toString().trim();

        if (title.isEmpty()) {
            inputTitle.setError("Required");
            return;
        }

        if (category.isEmpty()) {
            inputCategory.setError("Required");
            return;
        }

        if (amountText.isEmpty()) {
            inputAmount.setError("Required");
            return;
        }

        double amount = Double.parseDouble(amountText);

        HashMap<String, Object> expense = new HashMap<>();
        expense.put("title", title);
        expense.put("category", category);
        expense.put("amount", amount);

        db.collection("expenses")
                .add(expense)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Expense added", Toast.LENGTH_SHORT).show();
                    clearFields();
                    loadExpenses();
                });
    }

    private void loadExpenses() {

        db.collection("expenses")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    expenseArrayList.clear();
                    expenseDisplayList.clear();

                    double total = 0;

                    for (var doc : queryDocumentSnapshots) {

                        Expense expense = new Expense(
                                doc.getId(),
                                doc.getString("title"),
                                doc.getString("category"),
                                doc.getDouble("amount")
                        );

                        expenseArrayList.add(expense);

                        total += expense.getAmount();

                        expenseDisplayList.add(
                                expense.getTitle() +
                                        "\nCategory: " + expense.getCategory() +
                                        "\nAmount: ₱" + expense.getAmount()
                        );
                    }

                    totalText.setText("Total: ₱" + total);

                    adapter.notifyDataSetChanged();
                });
    }

    private void updateExpense() {

        if (selectedExpenseId == null) {
            Toast.makeText(this, "Select expense first", Toast.LENGTH_SHORT).show();
            return;
        }

        String title = inputTitle.getText().toString().trim();
        String category = inputCategory.getText().toString().trim();
        String amountText = inputAmount.getText().toString().trim();

        double amount = Double.parseDouble(amountText);

        HashMap<String, Object> updated = new HashMap<>();
        updated.put("title", title);
        updated.put("category", category);
        updated.put("amount", amount);

        db.collection("expenses")
                .document(selectedExpenseId)
                .update(updated)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show();
                    clearFields();
                    loadExpenses();
                });
    }

    private void clearFields() {
        inputTitle.setText("");
        inputCategory.setText("");
        inputAmount.setText("");
        selectedExpenseId = null;
    }
}