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

public class IncomeActivity extends AppCompatActivity {

    // UI Elements updated to match the new XML Redesign
    ImageButton backButton;
    ImageView switchIcon;
    EditText amountText;
    TextView btnToday;

    // Categories are now LinearLayouts (the containers)
    LinearLayout categoryAllowance,
            categorySalary,
            categoryInvestment,
            categoryBonus,
            categoryPartTime;

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    String selectedCategory = "";
    String sessionId = String.valueOf(System.currentTimeMillis());

    // Default to current time so the user doesn't have to select a date
    long selectedDate = System.currentTimeMillis();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_income);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // 1. Initialize Views
        backButton = findViewById(R.id.backButton);
        switchIcon = findViewById(R.id.switchIcon);
        amountText = findViewById(R.id.amountText);
        btnToday = findViewById(R.id.btnToday);

        // 2. Setup initial state
        updateDateText(selectedDate);
        setupCategories();

        // 3. SWITCH TYPE: Go to ExpenseActivity
        switchIcon.setOnClickListener(v -> {
            startActivity(new Intent(IncomeActivity.this, ExpenseActivity.class));
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            finish();
        });

        // 4. BACK BUTTON: Return to Dashboard
        backButton.setOnClickListener(v -> goToDashboard());

        // 5. DATE PICKER: Opens when the date field is clicked
        btnToday.setOnClickListener(v -> showDatePicker());

        // 6. SAVE BUTTON (btnCheck): Validates and saves to Firebase
        findViewById(R.id.btnCheck).setOnClickListener(v -> {
            if (validateInputs()) {
                saveIncome();
            }
        });
    }

    private void setupCategories() {
        categoryAllowance = findViewById(R.id.categoryAllowance);
        categorySalary = findViewById(R.id.categorySalary);
        categoryInvestment = findViewById(R.id.categoryInvestment);
        categoryBonus = findViewById(R.id.categoryBonus);
        categoryPartTime = findViewById(R.id.categoryPartTime);

        categoryAllowance.setOnClickListener(v -> selectCategory(categoryAllowance, "Allowance"));
        categorySalary.setOnClickListener(v -> selectCategory(categorySalary, "Salary"));
        categoryInvestment.setOnClickListener(v -> selectCategory(categoryInvestment, "Investment"));
        categoryBonus.setOnClickListener(v -> selectCategory(categoryBonus, "Bonus"));
        categoryPartTime.setOnClickListener(v -> selectCategory(categoryPartTime, "Part-time"));
    }

    private void selectCategory(LinearLayout selectedView, String category) {
        resetCategoryBackgrounds();
        // Applies the blue highlight to the selected container
        selectedView.setBackgroundResource(R.drawable.category_selected);
        selectedCategory = category;
    }

    private void resetCategoryBackgrounds() {
        categoryAllowance.setBackground(null);
        categorySalary.setBackground(null);
        categoryInvestment.setBackground(null);
        categoryBonus.setBackground(null);
        categoryPartTime.setBackground(null);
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

        if (amountInput.isEmpty()) {
            Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show();
            return false;
        }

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

        if (selectedCategory.isEmpty()) {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void saveIncome() {
        String amountInput = amountText.getText().toString().trim();
        double finalAmount = Double.parseDouble(amountInput);

        HashMap<String, Object> transaction = new HashMap<>();
        transaction.put("type", "Income");
        transaction.put("category", selectedCategory);
        transaction.put("amount", finalAmount);
        transaction.put("userId", mAuth.getCurrentUser().getUid());
        transaction.put("timestamp", selectedDate);
        transaction.put("sessionId", sessionId);

        db.collection("transactions").add(transaction)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Income added successfully", Toast.LENGTH_SHORT).show();
                    goToDashboard();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void goToDashboard() {
        startActivity(new Intent(IncomeActivity.this, DashboardActivity.class));
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        finish();
    }
}