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

    private ImageButton backButton;
    private ImageView switchIcon;
    private EditText amountText;
    private TextView btnToday;

    private LinearLayout categoryTransport, categoryFood, categoryEntertainment,
            categoryGrocery, categoryElectronics, categoryGifts,
            categoryClothing, categoryBeauty, categoryMedical;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private String selectedCategory = "";
    private final String sessionId = String.valueOf(System.currentTimeMillis());
    private long selectedDate = System.currentTimeMillis();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initViews();
        setupCategories();
        setupClickListeners();
        updateDateText(selectedDate);
    }

    private void initViews() {
        backButton = findViewById(R.id.backButton);
        switchIcon = findViewById(R.id.switchIcon);
        amountText = findViewById(R.id.amountText);
        btnToday = findViewById(R.id.btnToday);

        categoryTransport = findViewById(R.id.categoryTransport);
        categoryFood = findViewById(R.id.categoryFood);
        categoryEntertainment = findViewById(R.id.categoryEntertainment);
        categoryGrocery = findViewById(R.id.categoryGrocery);
        categoryElectronics = findViewById(R.id.categoryElectronics);
        categoryGifts = findViewById(R.id.categoryGifts);
        categoryClothing = findViewById(R.id.categoryClothing);
        categoryBeauty = findViewById(R.id.categoryBeauty);
        categoryMedical = findViewById(R.id.categoryMedical);
    }

    private void setupCategories() {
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

    private void setupClickListeners() {
        switchIcon.setOnClickListener(v -> {
            startActivity(new Intent(this, IncomeActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            finish();
        });

        backButton.setOnClickListener(v -> goToDashboard());
        btnToday.setOnClickListener(v -> showDatePicker());
        findViewById(R.id.btnCheck).setOnClickListener(v -> {
            if (validateInputs()) saveExpense();
        });
    }

    private void selectCategory(LinearLayout selectedView, String category) {
        resetCategoryBackgrounds();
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
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            Calendar selectedCalendar = Calendar.getInstance();
            selectedCalendar.set(year, month, dayOfMonth);
            selectedDate = selectedCalendar.getTimeInMillis();
            updateDateText(selectedDate);
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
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
        if (selectedCategory.isEmpty()) {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void saveExpense() {
        double finalAmount = Double.parseDouble(amountText.getText().toString().trim());

        HashMap<String, Object> transaction = new HashMap<>();
        transaction.put("type", "Expense");
        transaction.put("category", selectedCategory);
        transaction.put("amount", finalAmount);
        transaction.put("userId", mAuth.getCurrentUser().getUid());
        transaction.put("timestamp", selectedDate);
        transaction.put("sessionId", sessionId);

        db.collection("transactions").add(transaction)
                .addOnSuccessListener(ref -> {
                    Toast.makeText(this, "Expense added", Toast.LENGTH_SHORT).show();
                    goToDashboard();
                });
    }

    private void goToDashboard() {
        startActivity(new Intent(this, DashboardActivity.class));
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        finish();
    }
}