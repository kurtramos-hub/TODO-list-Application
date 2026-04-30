package com.example.iptfinalproject;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class RegisterActivity extends AppCompatActivity {

    EditText registerEmail, registerPassword, confirmPassword;
    Button btnRegister;
    TextView goToLogin, backButton;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        registerEmail = findViewById(R.id.registerEmail);
        registerPassword = findViewById(R.id.registerPassword);
        confirmPassword = findViewById(R.id.confirmPassword);

        btnRegister = findViewById(R.id.btnRegister);

        goToLogin = findViewById(R.id.goToLogin);
        backButton = findViewById(R.id.backButton);


        mAuth = FirebaseAuth.getInstance();

        btnRegister.setOnClickListener(v -> {

            String email = registerEmail.getText().toString().trim();
            String password = registerPassword.getText().toString().trim();
            String confirmPass = confirmPassword.getText().toString().trim();

            if (TextUtils.isEmpty(email)) {
                registerEmail.setError("Email is required");
                return;
            }

            if (TextUtils.isEmpty(password)) {
                registerPassword.setError("Password is required");
                return;
            }

            if (TextUtils.isEmpty(confirmPass)) {
                confirmPassword.setError("Confirm your password");
                return;
            }

            if (!password.equals(confirmPass)) {
                confirmPassword.setError("Passwords do not match");
                return;
            }

            if (password.length() < 6) {
                registerPassword.setError("Password must be at least 6 characters");
                return;
            }

            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {

                        if (task.isSuccessful()) {

                            Toast.makeText(
                                    RegisterActivity.this,
                                    "Registered Successfully",
                                    Toast.LENGTH_SHORT
                            ).show();

                            startActivity(
                                    new Intent(RegisterActivity.this, LoginActivity.class)
                            );

                            finish();

                        } else {

                            Toast.makeText(
                                    RegisterActivity.this,
                                    "Error: " + task.getException().getMessage(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    });
        });

        goToLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });

        backButton.setOnClickListener(v -> {

            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);

            overridePendingTransition(
                    R.anim.slide_in_left,
                    R.anim.slide_out_right
            );

            finish();
        });

    }
}