package com.example.iptfinalproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileActivity extends AppCompatActivity {

    FirebaseAuth mAuth;

    TextView profileUsername, profileEmail, btnSignOut;

    LinearLayout navHome, navChart, navProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mAuth = FirebaseAuth.getInstance();

        profileUsername = findViewById(R.id.profileUsername);
        profileEmail = findViewById(R.id.profileEmail);
        btnSignOut = findViewById(R.id.btnSignOut);

        navHome = findViewById(R.id.navHome);
        navChart = findViewById(R.id.navChart);
        navProfile = findViewById(R.id.navProfile);

        FirebaseUser user = mAuth.getCurrentUser();

        if (user != null) {

            String email = user.getEmail();

            profileEmail.setText(email);

            if (email != null && email.contains("@")) {
                String username = email.substring(0, email.indexOf("@"));
                profileUsername.setText(username);
            }
        }

        btnSignOut.setOnClickListener(v -> {

            mAuth.signOut();

            Intent intent = new Intent(
                    ProfileActivity.this,
                    LoginActivity.class
            );

            startActivity(intent);
            finish();
        });

        navHome.setOnClickListener(v -> {

            startActivity(new Intent(
                    ProfileActivity.this,
                    DashboardActivity.class
            ));

            overridePendingTransition(
                    R.anim.slide_in_left,
                    R.anim.slide_out_right
            );

            finish();
        });

        navChart.setOnClickListener(v -> {

            startActivity(new Intent(
                    ProfileActivity.this,
                    ChartActivity.class
            ));

            overridePendingTransition(
                    R.anim.slide_in_left,
                    R.anim.slide_out_right
            );

            finish();
        });

        navProfile.setOnClickListener(v -> {
            // current page
        });
    }
}