package com.example.aichatbot.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.aichatbot.database.AppDatabase;
import com.example.aichatbot.model.User;
import com.example.aichatbot.utils.PasswordUtils;
import com.example.aichatbot.databinding.ActivityProfileBinding;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProfileActivity extends AppCompatActivity {

    private ActivityProfileBinding binding;
    private AppDatabase database;
    private ExecutorService executorService;
    private Long currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        database = AppDatabase.getDatabase(this);
        executorService = Executors.newSingleThreadExecutor();
        currentUserId = PreferencesManager.getUserId(this);

        if (currentUserId == null) {
            navigateToLogin();
            return;
        }

        setupClickListeners();
        loadUserProfile();
    }

    private void setupClickListeners() {
        binding.saveButton.setOnClickListener(v -> updateProfile());
        binding.changePasswordButton.setOnClickListener(v -> changePassword());
        binding.logoutButton.setOnClickListener(v -> logout());
        binding.backButton.setOnClickListener(v -> finish());
    }

    private void loadUserProfile() {
        executorService.execute(() -> {
            User user = database.userDao().getUserById(currentUserId).getValue();
            runOnUiThread(() -> {
                if (user != null) {
                    binding.usernameEdit.setText(user.getUsername());
                    binding.emailEdit.setText(user.getEmail());
                }
            });
        });
    }

    private void updateProfile() {
        String newUsername = binding.getUsernameEdit().getText().toString().trim();
        String newEmail = binding.getEmailEdit().getText().toString().trim();

        if (newUsername.isEmpty() || newEmail.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        executorService.execute(() -> {
            try {
                User user = database.userDao().getUserById(currentUserId).getValue();
                if (user != null) {
                    user.setUsername(newUsername);
                    user.setEmail(newEmail);
                    database.userDao().updateUser(user);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                        PreferencesManager.saveUsername(this, newUsername);
                    });
                }
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void changePassword() {
        String currentPassword = binding.getCurrentPasswordEdit().getText().toString().trim();
        String newPassword = binding.getNewPasswordEdit().getText().toString().trim();
        String confirmPassword = binding.getConfirmPasswordEdit().getText().toString().trim();

        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill in all password fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            Toast.makeText(this, "New passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        if (newPassword.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        executorService.execute(() -> {
            try {
                User user = database.userDao().getUserById(currentUserId).getValue();
                if (user != null && PasswordUtils.verifyPassword(currentPassword, user.getPasswordHash())) {
                    database.userDao().updatePassword(currentUserId, PasswordUtils.hashPassword(newPassword));
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Password changed successfully", Toast.LENGTH_SHORT).show();
                        binding.getCurrentPasswordEdit().setText("");
                        binding.getNewPasswordEdit().setText("");
                        binding.getConfirmPasswordEdit().setText("");
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Current password is incorrect", Toast.LENGTH_SHORT).show());
                }
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void logout() {
        PreferencesManager.clearSession(this);
        navigateToLogin();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
