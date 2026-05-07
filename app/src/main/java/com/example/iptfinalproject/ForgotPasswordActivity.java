package com.example.iptfinalproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText resetEmail;
    private Button btnSend;
    private ImageButton backButton;
    private TextView tvTerms;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        resetEmail = findViewById(R.id.resetEmail);
        btnSend = findViewById(R.id.btnSend);
        backButton = findViewById(R.id.backButton);
        tvTerms = findViewById(R.id.tvTerms);
        mAuth = FirebaseAuth.getInstance();
    }

    private void setupClickListeners() {
        btnSend.setOnClickListener(v -> {
            String email = resetEmail.getText().toString().trim();
            if (email.isEmpty()) {
                resetEmail.setError("Email is required");
                return;
            }

            mAuth.sendPasswordResetEmail(email)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Reset email sent", Toast.LENGTH_LONG).show();
                        startActivity(new Intent(this, ResetSentActivity.class));
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show()
                    );
        });

        tvTerms.setOnClickListener(v -> startActivity(new Intent(this, TermsActivity.class)));
        backButton.setOnClickListener(v -> finish());
    }
}