package com.example.iptfinalproject;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;

public class ExpenseActivity extends AppCompatActivity {

    // UI Elements
    ImageButton backButton;
    ImageView switchIcon;
    EditText amountText; // Changed to EditText for system keyboard input
    TextView btnToday;

    // Category Containers
    LinearLayout categoryTransport, categoryFood, categoryEntertainment,
            categoryGrocery, categoryElectronics, categoryGifts,
            categoryClothing, categoryBeauty, categoryMedical;

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    String selectedCategory = "";
    String sessionId = String.valueOf(System.currentTimeMillis());

    // Default to current time so the user doesn't have to pick a date
    long selectedDate = System.currentTimeMillis();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize Views
        backButton = findViewById(R.id.backButton);
        switchIcon = findViewById(R.id.switchIcon);
        amountText = findViewById(R.id.amountText); // Matches the EditText in your XML
        btnToday = findViewById(R.id.btnToday);

        // 1. Set default date text to today immediately
        updateDateText(selectedDate);

        // 2. Setup Category Click Listeners
        setupCategories();

        // 3. TYPE SECTION: Switch to IncomeActivity
        switchIcon.setOnClickListener(v -> {
            startActivity(new Intent(ExpenseActivity.this, IncomeActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            finish();
        });

        // 4. DATE PICKER: Opens dialog when date box is clicked
        btnToday.setOnClickListener(v -> showDatePicker());

        // 5. BACK BUTTON: Return to Dashboard
        backButton.setOnClickListener(v -> goToDashboard());

        // 6. SAVE BUTTON: Validation and Firebase logic
        findViewById(R.id.btnCheck).setOnClickListener(v -> {
            if (validateInputs()) {
                saveExpense();
            }
        });
    }

    private void setupCategories() {
        categoryTransport = findViewById(R.id.categoryTransport);
        categoryFood = findViewById(R.id.categoryFood);
        categoryEntertainment = findViewById(R.id.categoryEntertainment);
        categoryGrocery = findViewById(R.id.categoryGrocery);
        categoryElectronics = findViewById(R.id.categoryElectronics);
        categoryGifts = findViewById(R.id.categoryGifts);
        categoryClothing = findViewById(R.id.categoryClothing);
        categoryBeauty = findViewById(R.id.categoryBeauty);
        categoryMedical = findViewById(R.id.categoryMedical);

        categoryTransport.setOnClickListener(v -> selectCategory(categoryTransport, "Transport"));
        categoryFood.setOnClickListener(v -> selectCategory(categoryFood, "Food"));
        categoryEntertainment.setOnClickListener(v -> selectCategory(categoryEntertainment, "Entertainment"));
        categoryGrocery.setOnClickListener(v -> selectCategory(categoryGrocery, "Grocery"));
        categoryElectronics.setOnClickListener(v -> selectCategory(categoryElectronics, "Electronics"));
        categoryGifts.setOnClickListener(v -> selectCategory(categoryGifts, "Gifts"));
        categoryClothing.setOnClickListener(v -> selectCategory(categoryClothing, "Clothing"));
        categoryBeauty.setOnClickListener(v -> selectCategory(categoryBeauty, "Beauty"));
        categoryMedical.setOnClickListener(v -> selectCategory(categoryMedical, "Medical"));
    }

    private void selectCategory(LinearLayout selectedView, String category) {
        resetCategoryBackgrounds();
        // Applies the blue highlight to the selected category container
        selectedView.setBackgroundResource(R.drawable.category_selected);
        selectedCategory = category;
    }

    private void resetCategoryBackgrounds() {
        LinearLayout[] categories = {categoryTransport, categoryFood, categoryEntertainment,
                categoryGrocery, categoryElectronics, categoryGifts,
                categoryClothing, categoryBeauty, categoryMedical};
        for (LinearLayout layout : categories) {
            layout.setBackground(null);
        }
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selectedCalendar = Calendar.getInstance();
                    selectedCalendar.set(year, month, dayOfMonth);
                    selectedDate = selectedCalendar.getTimeInMillis();
                    updateDateText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void updateDateText(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault());
        btnToday.setText(sdf.format(timestamp));
    }

    private boolean validateInputs() {
        String amountInput = amountText.getText().toString().trim();

        // Check if amount is entered
        if (amountInput.isEmpty()) {
            Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Check if amount is valid number > 0
        try {
            double val = Double.parseDouble(amountInput);
            if (val <= 0) {
                Toast.makeText(this, "Amount must be greater than 0", Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Check if category is selected
        if (selectedCategory.isEmpty()) {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void saveExpense() {
        String amountInput = amountText.getText().toString().trim();
        double finalAmount = Double.parseDouble(amountInput);

        HashMap<String, Object> transaction = new HashMap<>();
        transaction.put("type", "Expense");
        transaction.put("category", selectedCategory);
        transaction.put("amount", finalAmount);
        transaction.put("userId", mAuth.getCurrentUser().getUid());
        transaction.put("timestamp", selectedDate);
        transaction.put("sessionId", sessionId);

        db.collection("transactions").add(transaction)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Expense added successfully", Toast.LENGTH_SHORT).show();
                    goToDashboard();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void goToDashboard() {
        startActivity(new Intent(ExpenseActivity.this, DashboardActivity.class));
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        finish();
    }
}