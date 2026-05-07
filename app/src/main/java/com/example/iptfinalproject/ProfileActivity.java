package com.example.iptfinalproject;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    TextView profileUsername, profileEmail, btnSignOut;
    ImageView profileImage, btnChangeProfilePic;
    LinearLayout btnEditAccount, btnRate, btnX, btnFacebook, btnHelp, btnTerms, btnPrivacy;
    LinearLayout navHome, navChart, navProfile;

    // Gallery picker launcher
    private final ActivityResultLauncher<String> getContent = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    Glide.with(this)
                            .load(uri)
                            .apply(RequestOptions.circleCropTransform())
                            .into(profileImage);
                    updateProfilePicture(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize Views
        profileUsername = findViewById(R.id.profileUsername);
        profileEmail = findViewById(R.id.profileEmail);
        profileImage = findViewById(R.id.profileImage);
        btnChangeProfilePic = findViewById(R.id.btnChangeProfilePic);
        btnEditAccount = findViewById(R.id.btnEditAccount);
        
        btnRate = findViewById(R.id.btnRate);
        btnX = findViewById(R.id.btnX);
        btnFacebook = findViewById(R.id.btnFacebook);
        btnHelp = findViewById(R.id.btnHelp);
        btnTerms = findViewById(R.id.btnTerms);
        btnPrivacy = findViewById(R.id.btnPrivacy);
        
        btnSignOut = findViewById(R.id.btnSignOut);

        navHome = findViewById(R.id.navHome);
        navChart = findViewById(R.id.navChart);
        navProfile = findViewById(R.id.navProfile);

        loadUserData();

        // --- BUTTON ACTIONS ---

        // Change Profile Picture
        btnChangeProfilePic.setOnClickListener(v -> getContent.launch("image/*"));

        // Edit Account Info (Username)
        btnEditAccount.setOnClickListener(v -> showEditNameDialog());

        // Social Buttons
        btnRate.setOnClickListener(v -> openUrl("https://play.google.com/store/apps/details?id=" + getPackageName()));
        btnX.setOnClickListener(v -> openUrl("https://x.com/iptfinalproject"));
        btnFacebook.setOnClickListener(v -> openUrl("https://facebook.com/iptfinalproject"));

        // Support Pages
        btnHelp.setOnClickListener(v -> startActivity(new Intent(this, HelpActivity.class)));
        btnTerms.setOnClickListener(v -> startActivity(new Intent(this, TermsActivity.class)));
        btnPrivacy.setOnClickListener(v -> startActivity(new Intent(this, PrivacyActivity.class)));

        // Sign Out
        btnSignOut.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
            finish();
        });

        // Bottom Navigation
        navHome.setOnClickListener(v -> {
            startActivity(new Intent(this, DashboardActivity.class));
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            finish();
        });

        navChart.setOnClickListener(v -> {
            startActivity(new Intent(this, ChartActivity.class));
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            finish();
        });
    }

    private void loadUserData() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            profileEmail.setText(user.getEmail());
            
            // Set name from DisplayName or fall back to email prefix
            if (user.getDisplayName() != null && !user.getDisplayName().isEmpty()) {
                profileUsername.setText(user.getDisplayName());
            } else {
                String email = user.getEmail();
                if (email != null && email.contains("@")) {
                    profileUsername.setText(email.substring(0, email.indexOf("@")));
                }
            }

            // Set profile image if available
            if (user.getPhotoUrl() != null) {
                Glide.with(this)
                        .load(user.getPhotoUrl())
                        .apply(RequestOptions.circleCropTransform())
                        .placeholder(R.drawable.ic_profile)
                        .into(profileImage);
            }
        }
    }

    private void showEditNameDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_username, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        // Set background to transparent to see the rounded corners of our custom layout
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        EditText input = dialogView.findViewById(R.id.editUsernameInput);
        TextView btnCancel = dialogView.findViewById(R.id.btnCancelDialog);
        TextView btnSave = dialogView.findViewById(R.id.btnSaveDialog);

        input.setText(profileUsername.getText().toString());
        input.setSelection(input.getText().length()); // Cursor at the end

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String newName = input.getText().toString().trim();
            if (!newName.isEmpty()) {
                updateFirebaseName(newName);
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Username cannot be empty", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private void updateFirebaseName(String name) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                    .setDisplayName(name)
                    .build();

            user.updateProfile(profileUpdates)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            profileUsername.setText(name);
                            Toast.makeText(this, "Username updated", Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    private void updateProfilePicture(Uri uri) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                    .setPhotoUri(uri)
                    .build();

            user.updateProfile(profileUpdates)
                    .addOnSuccessListener(aVoid -> Toast.makeText(this, "Profile picture updated", Toast.LENGTH_SHORT).show());
        }
    }

    private void openUrl(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        startActivity(intent);
    }
}