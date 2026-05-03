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

public class IncomeActivity extends AppCompatActivity {

    TextView switchIcon, backButton, amountText;

    TextView categoryAllowance,
            categorySalary,
            categoryInvestment,
            categoryBonus,
            categoryPartTime;

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    String selectedCategory = "";
    String amount = "";

    String sessionId = String.valueOf(System.currentTimeMillis());

    long selectedDate = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_income);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        switchIcon = findViewById(R.id.switchIcon);
        backButton = findViewById(R.id.backButton);
        amountText = findViewById(R.id.amountText);

        setupCategories();
        setupKeypad();

        switchIcon.setOnClickListener(v -> {

            startActivity(new Intent(
                    IncomeActivity.this,
                    ExpenseActivity.class
            ));

            overridePendingTransition(
                    R.anim.slide_in_left,
                    R.anim.slide_out_right
            );

            finish();
        });

        backButton.setOnClickListener(v -> goToDashboard());
    }

    private void setupCategories() {

        categoryAllowance = findViewById(R.id.categoryAllowance);
        categorySalary = findViewById(R.id.categorySalary);
        categoryInvestment = findViewById(R.id.categoryInvestment);
        categoryBonus = findViewById(R.id.categoryBonus);
        categoryPartTime = findViewById(R.id.categoryPartTime);

        categoryAllowance.setOnClickListener(v ->
                selectCategory(categoryAllowance, "Allowance"));

        categorySalary.setOnClickListener(v ->
                selectCategory(categorySalary, "Salary"));

        categoryInvestment.setOnClickListener(v ->
                selectCategory(categoryInvestment, "Investment"));

        categoryBonus.setOnClickListener(v ->
                selectCategory(categoryBonus, "Bonus"));

        categoryPartTime.setOnClickListener(v ->
                selectCategory(categoryPartTime, "Part-time"));
    }

    private void selectCategory(TextView selectedView, String category) {

        resetCategoryBackgrounds();

        selectedView.setBackgroundResource(
                R.drawable.category_selected
        );

        selectedCategory = category;
    }

    private void resetCategoryBackgrounds() {

        categoryAllowance.setBackground(null);
        categorySalary.setBackground(null);
        categoryInvestment.setBackground(null);
        categoryBonus.setBackground(null);
        categoryPartTime.setBackground(null);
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
                saveIncome());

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

    private void saveIncome() {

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

        transaction.put("type", "Income");
        transaction.put("category", selectedCategory);

        transaction.put(
                "amount",
                Double.parseDouble(amount)
        );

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
                            "Income added",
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
                IncomeActivity.this,
                DashboardActivity.class
        ));

        overridePendingTransition(
                R.anim.slide_in_left,
                R.anim.slide_out_right
        );

        finish();
    }
}