package com.example.iptfinalproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ResetSentActivity extends AppCompatActivity {

    private Button btnBackToLogin;
    private TextView tvTerms;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_sent);

        btnBackToLogin = findViewById(R.id.btnBackToLogin);
        tvTerms = findViewById(R.id.tvTerms);

        btnBackToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        tvTerms.setOnClickListener(v -> startActivity(new Intent(this, TermsActivity.class)));
    }
}