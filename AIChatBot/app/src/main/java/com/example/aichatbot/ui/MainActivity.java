package com.example.aichatbot.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.aichatbot.adapter.MessageAdapter;
import com.example.aichatbot.api.ApiClient;
import com.example.aichatbot.api.ChatRequest;
import com.example.aichatbot.api.ChatResponse;
import com.example.aichatbot.database.AppDatabase;
import com.example.aichatbot.model.Message;
import com.example.aichatbot.databinding.ActivityMainBinding;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private AppDatabase database;
    private MessageAdapter messageAdapter;
    private ExecutorService executorService;
    private Long currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        database = AppDatabase.getDatabase(this);
        executorService = Executors.newSingleThreadExecutor();
        currentUserId = PreferencesManager.getUserId(this);

        if (currentUserId == null) {
            navigateToLogin();
            return;
        }

        setupRecyclerView();
        setupClickListeners();
        observeMessages();
    }

    private void setupRecyclerView() {
        messageAdapter = new MessageAdapter(
                message -> {},
                this::updateFavoriteStatus,
                this::deleteMessage
        );

        binding.messagesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.messagesRecyclerView.setAdapter(messageAdapter);
    }

    private void setupClickListeners() {
        binding.sendButton.setOnClickListener(v -> sendMessage());

        binding.toolbar.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            } else if (itemId == R.id.action_favorites) {
                startActivity(new Intent(this, FavoritesActivity.class));
                return true;
            } else if (itemId == R.id.action_clear_chat) {
                clearChat();
                return true;
            }
            return false;
        });
    }

    private void observeMessages() {
        database.messageDao().getAllMessages().observe(this, messages -> {
            messageAdapter.submitList(messages);
            if (!messages.isEmpty()) {
                binding.messagesRecyclerView.scrollToPosition(messages.size() - 1);
            }
        });
    }

    private void sendMessage() {
        String content = binding.messageInput.getText().toString().trim();
        if (content.isEmpty()) {
            Toast.makeText(this, "Please enter a message", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.messageInput.setText("");
        showLoading(true);

        Message userMessage = new Message(content, true);
        executorService.execute(() -> {
            database.messageDao().insertMessage(userMessage);

            sendToAI(content);
        });
    }

    private void sendToAI(String message) {
        ChatRequest request = new ChatRequest(message, String.valueOf(currentUserId));
        
        ApiClient.getChatApi().sendMessage(request).enqueue(new Callback<ChatResponse>() {
            @Override
            public void onResponse(Call<ChatResponse> call, Response<ChatResponse> response) {
                runOnUiThread(() -> {
                    String aiResponse;
                    if (response.isSuccessful() && response.body() != null) {
                        aiResponse = response.body().getReply();
                    } else {
                        aiResponse = simulateAIResponse(message);
                    }
                    
                    Message botMessage = new Message(aiResponse, false);
                    executorService.execute(() -> database.messageDao().insertMessage(botMessage));
                    showLoading(false);
                });
            }

            @Override
            public void onFailure(Call<ChatResponse> call, Throwable t) {
                runOnUiThread(() -> {
                    String errorMessage;
                    if (t instanceof IOException) {
                        errorMessage = "Network error. Please check your connection.";
                    } else {
                        errorMessage = "Error: " + t.getMessage();
                    }
                    Toast.makeText(MainActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    
                    Message botMessage = new Message("Sorry, I encountered an error. Please try again.", false);
                    executorService.execute(() -> database.messageDao().insertMessage(botMessage));
                    showLoading(false);
                });
            }
        });
    }

    private String simulateAIResponse(String message) {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        String lowerMessage = message.toLowerCase();
        if (lowerMessage.contains("hello")) {
            return "Hello! How can I help you today?";
        } else if (lowerMessage.contains("how are you")) {
            return "I'm doing great, thank you for asking! How about you?";
        } else if (lowerMessage.contains("time")) {
            return "The current time is " + java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT).format(new java.util.Date());
        } else if (lowerMessage.contains("date")) {
            return "Today's date is " + java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM).format(new java.util.Date());
        } else if (lowerMessage.contains("bye")) {
            return "Goodbye! Have a great day!";
        } else {
            return "That's interesting! Tell me more about that. I'm here to chat and help you with any questions you might have.";
        }
    }

    private void updateFavoriteStatus(Message message) {
        executorService.execute(() -> {
            database.messageDao().updateFavoriteStatus(message.getId(), !message.isFavorite());
            runOnUiThread(() -> {
                String action = message.isFavorite() ? "removed from" : "added to";
                Toast.makeText(this, "Message " + action + " favorites", Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void deleteMessage(Message message) {
        executorService.execute(() -> {
            database.messageDao().deleteMessage(message);
            runOnUiThread(() -> Toast.makeText(this, "Message deleted", Toast.LENGTH_SHORT).show());
        });
    }

    private void clearChat() {
        executorService.execute(() -> {
            database.messageDao().deleteAllMessages();
            runOnUiThread(() -> Toast.makeText(this, "Chat cleared", Toast.LENGTH_SHORT).show());
        });
    }

    private void showLoading(boolean show) {
        runOnUiThread(() -> {
            binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
            binding.sendButton.setEnabled(!show);
        });
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
