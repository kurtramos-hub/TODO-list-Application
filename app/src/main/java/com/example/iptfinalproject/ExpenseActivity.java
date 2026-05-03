package com.example.iptfinalproject;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;

public class ExpenseActivity extends AppCompatActivity {

    TextView switchIcon, backButton, amountText;

    TextView categoryTransport, categoryFood, categoryEntertainment,
            categoryGrocery, categoryElectronics, categoryGifts,
            categoryClothing, categoryBeauty, categoryMedical;

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    String selectedCategory = "";
    String amount = "";

    String sessionId = String.valueOf(System.currentTimeMillis());

    long selectedDate = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        switchIcon = findViewById(R.id.switchIcon);
        backButton = findViewById(R.id.backButton);
        amountText = findViewById(R.id.amountText);

        setupCategories();
        setupKeypad();

        switchIcon.setOnClickListener(v -> {

            startActivity(new Intent(
                    ExpenseActivity.this,
                    IncomeActivity.class
            ));

            overridePendingTransition(
                    R.anim.slide_in_right,
                    R.anim.slide_out_left
            );

            finish();
        });

        backButton.setOnClickListener(v -> goToDashboard());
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

        categoryTransport.setOnClickListener(v ->
                selectCategory(categoryTransport, "Transport"));

        categoryFood.setOnClickListener(v ->
                selectCategory(categoryFood, "Food"));

        categoryEntertainment.setOnClickListener(v ->
                selectCategory(categoryEntertainment, "Entertainment"));

        categoryGrocery.setOnClickListener(v ->
                selectCategory(categoryGrocery, "Grocery"));

        categoryElectronics.setOnClickListener(v ->
                selectCategory(categoryElectronics, "Electronics"));

        categoryGifts.setOnClickListener(v ->
                selectCategory(categoryGifts, "Gifts"));

        categoryClothing.setOnClickListener(v ->
                selectCategory(categoryClothing, "Clothing"));

        categoryBeauty.setOnClickListener(v ->
                selectCategory(categoryBeauty, "Beauty"));

        categoryMedical.setOnClickListener(v ->
                selectCategory(categoryMedical, "Medical"));
    }

    private void selectCategory(TextView selectedView, String category) {

        resetCategoryBackgrounds();

        selectedView.setBackgroundResource(
                R.drawable.category_selected
        );

        selectedCategory = category;
    }

    private void resetCategoryBackgrounds() {

        categoryTransport.setBackground(null);
        categoryFood.setBackground(null);
        categoryEntertainment.setBackground(null);
        categoryGrocery.setBackground(null);
        categoryElectronics.setBackground(null);
        categoryGifts.setBackground(null);
        categoryClothing.setBackground(null);
        categoryBeauty.setBackground(null);
        categoryMedical.setBackground(null);
    }

    private void setupKeypad() {

        int[] numberButtons = {
                R.id.btn0, R.id.btn1, R.id.btn2,
                R.id.btn3, R.id.btn4, R.id.btn5,
                R.id.btn6, R.id.btn7, R.id.btn8,
                R.id.btn9
        };

        for (int id : numberButtons) {

            AppCompatButton button = findViewById(id);

            button.setOnClickListener(v -> {

                amount += button.getText().toString();

                updateAmountText();
            });
        }

        findViewById(R.id.btnToday).setOnClickListener(v ->
                showDatePicker());

        findViewById(R.id.btnDot).setOnClickListener(v -> {

            if (!amount.contains(".")) {

                if (amount.isEmpty()) {
                    amount = "0.";
                } else {
                    amount += ".";
                }

                updateAmountText();
            }
        });

        findViewById(R.id.btnBackspace).setOnClickListener(v -> {

            if (!amount.isEmpty()) {

                amount = amount.substring(
                        0,
                        amount.length() - 1
                );

                updateAmountText();
            }
        });

        findViewById(R.id.btnPlus).setOnClickListener(v ->
                saveExpense());

        findViewById(R.id.btnCheck).setOnClickListener(v ->
                goToDashboard());
    }

    private void showDatePicker() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePickerDialog =
                new DatePickerDialog(
                        this,

                        (view, year, month, dayOfMonth) -> {

                            Calendar selectedCalendar =
                                    Calendar.getInstance();

                            selectedCalendar.set(
                                    year,
                                    month,
                                    dayOfMonth
                            );

                            selectedDate =
                                    selectedCalendar.getTimeInMillis();

                            Toast.makeText(
                                    this,
                                    "Date selected: "
                                            + (month + 1)
                                            + "/"
                                            + dayOfMonth
                                            + "/"
                                            + year,
                                    Toast.LENGTH_SHORT
                            ).show();
                        },

                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                );

        datePickerDialog.show();
    }

    private void updateAmountText() {

        if (amount.isEmpty()) {

            amountText.setText("₱ 0");

        } else {

            amountText.setText("₱ " + amount);
        }
    }

    private void saveExpense() {

        if (selectedCategory.isEmpty()) {

            Toast.makeText(
                    this,
                    "Please select a category",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (selectedDate == 0) {

            Toast.makeText(
                    this,
                    "Please select a date first",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (amount.isEmpty()
                || amount.equals(".")
                || amount.equals("0.")) {

            Toast.makeText(
                    this,
                    "Enter amount first",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        HashMap<String, Object> transaction =
                new HashMap<>();

        transaction.put("type", "Expense");
        transaction.put("category", selectedCategory);
        transaction.put("amount",
                Double.parseDouble(amount));

        transaction.put(
                "userId",
                mAuth.getCurrentUser().getUid()
        );

        transaction.put("timestamp", selectedDate);

        transaction.put("sessionId", sessionId);

        db.collection("transactions")
                .add(transaction)

                .addOnSuccessListener(documentReference -> {

                    Toast.makeText(
                            this,
                            "Expense added",
                            Toast.LENGTH_SHORT
                    ).show();

                    amount = "";

                    updateAmountText();
                })

                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Error: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    private void goToDashboard() {

        startActivity(new Intent(
                ExpenseActivity.this,
                DashboardActivity.class
        ));

        overridePendingTransition(
                R.anim.slide_in_left,
                R.anim.slide_out_right
        );

        finish();
    }
}