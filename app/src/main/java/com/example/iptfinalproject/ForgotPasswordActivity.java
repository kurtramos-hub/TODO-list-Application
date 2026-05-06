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

    EditText resetEmail;
    Button btnSend;
    ImageButton backButton;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        resetEmail = findViewById(R.id.resetEmail);
        btnSend = findViewById(R.id.btnSend);
        backButton = findViewById(R.id.backButton);
        mAuth = FirebaseAuth.getInstance();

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

        backButton.setOnClickListener(v -> finish());
    }
}