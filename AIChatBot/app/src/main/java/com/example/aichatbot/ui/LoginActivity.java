package com.example.aichatbot.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;

import com.example.aichatbot.database.AppDatabase;
import com.example.aichatbot.model.User;
import com.example.aichatbot.utils.PasswordUtils;
import com.example.aichatbot.databinding.ActivityLoginBinding;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private AppDatabase database;
    private ExecutorService executorService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        database = AppDatabase.getDatabase(this);
        executorService = Executors.newSingleThreadExecutor();

        setupClickListeners();
    }

    private void setupClickListeners() {
        binding.loginButton.setOnClickListener(v -> {
            String username = binding.getUsernameEdit().getText().toString().trim();
            String password = binding.getPasswordEdit().getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            loginUser(username, password);
        });

        binding.registerButton.setOnClickListener(v -> {
            String username = binding.getUsernameEdit().getText().toString().trim();
            String password = binding.getPasswordEdit().getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            registerUser(username, password);
        });
    }

    private void loginUser(String username, String password) {
        showLoading(true);

        executorService.execute(() -> {
            try {
                User user = database.userDao().getUserByUsername(username);

                runOnUiThread(() -> {
                    if (user != null && PasswordUtils.verifyPassword(password, user.getPasswordHash())) {
                        PreferencesManager.saveUserId(LoginActivity.this, user.getId());
                        Toast.makeText(LoginActivity.this, "Login successful", Toast.LENGTH_SHORT).show();
                        navigateToMain();
                    } else {
                        Toast.makeText(LoginActivity.this, "Invalid username or password", Toast.LENGTH_SHORT).show();
                    }
                    showLoading(false);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(LoginActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    showLoading(false);
                });
            }
        });
    }

    private void registerUser(String username, String password) {
        showLoading(true);

        executorService.execute(() -> {
            try {
                User existingUser = database.userDao().getUserByUsername(username);

                if (existingUser != null) {
                    runOnUiThread(() -> {
                        Toast.makeText(LoginActivity.this, "Username already exists", Toast.LENGTH_SHORT).show();
                        showLoading(false);
                    });
                    return;
                }

                User newUser = new User(username, username + "@example.com", PasswordUtils.hashPassword(password));
                database.userDao().insertUser(newUser);

                User createdUser = database.userDao().getUserByUsername(username);
                if (createdUser != null) {
                    PreferencesManager.saveUserId(LoginActivity.this, createdUser.getId());
                    runOnUiThread(() -> {
                        Toast.makeText(LoginActivity.this, "Registration successful", Toast.LENGTH_SHORT).show();
                        navigateToMain();
                    });
                }
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(LoginActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    showLoading(false);
                });
            }
        });
    }

    private void navigateToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.getLoginButton().setEnabled(!show);
        binding.getRegisterButton().setEnabled(!show);
        binding.getUsernameEdit().setEnabled(!show);
        binding.getPasswordEdit().setEnabled(!show);
    }
}
