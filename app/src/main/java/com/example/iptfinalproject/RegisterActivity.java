package com.example.iptfinalproject;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.GoogleAuthProvider;

public class RegisterActivity extends AppCompatActivity {

    EditText registerEmail, registerPassword, confirmPassword;

    Button btnRegister;
    AppCompatButton btnGoogleLogin;

    TextView goToLogin;

    ImageButton backButton;

    FirebaseAuth mAuth;
    GoogleSignInClient googleSignInClient;

    ActivityResultLauncher<Intent> googleLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        registerEmail = findViewById(R.id.registerEmail);
        registerPassword = findViewById(R.id.registerPassword);
        confirmPassword = findViewById(R.id.confirmPassword);

        btnRegister = findViewById(R.id.btnRegister);
        btnGoogleLogin = findViewById(R.id.btnGoogleLogin);

        goToLogin = findViewById(R.id.goToLogin);
        backButton = findViewById(R.id.backButton);

        mAuth = FirebaseAuth.getInstance();

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(
                GoogleSignInOptions.DEFAULT_SIGN_IN
        )
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        googleSignInClient = GoogleSignIn.getClient(this, gso);

        googleLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    try {

                        GoogleSignInAccount account = GoogleSignIn
                                .getSignedInAccountFromIntent(result.getData())
                                .getResult(ApiException.class);

                        firebaseAuthWithGoogle(account.getIdToken());

                    } catch (ApiException e) {

                        Toast.makeText(
                                this,
                                "Google Sign-In failed: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );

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

        btnGoogleLogin.setOnClickListener(v -> {

            Intent signInIntent = googleSignInClient.getSignInIntent();
            googleLauncher.launch(signInIntent);

        });

        goToLogin.setOnClickListener(v -> {

            startActivity(
                    new Intent(RegisterActivity.this, LoginActivity.class)
            );

            finish();
        });

        backButton.setOnClickListener(v -> {

            Intent intent = new Intent(
                    RegisterActivity.this,
                    LoginActivity.class
            );

            startActivity(intent);

            overridePendingTransition(
                    R.anim.slide_in_left,
                    R.anim.slide_out_right
            );

            finish();
        });
    }

    private void firebaseAuthWithGoogle(String idToken) {

        mAuth.signInWithCredential(
                        GoogleAuthProvider.getCredential(idToken, null)
                )
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        Toast.makeText(
                                this,
                                "Google Login Successful",
                                Toast.LENGTH_SHORT
                        ).show();

                        startActivity(
                                new Intent(this, DashboardActivity.class)
                        );

                        finish();

                    } else {

                        Toast.makeText(
                                this,
                                "Firebase Google Auth failed",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}