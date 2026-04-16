package com.example.aichatbot.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.aichatbot.adapter.MessageAdapter;
import com.example.aichatbot.database.AppDatabase;
import com.example.aichatbot.model.Message;
import com.example.aichatbot.databinding.ActivityFavoritesBinding;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FavoritesActivity extends AppCompatActivity {

    private ActivityFavoritesBinding binding;
    private AppDatabase database;
    private MessageAdapter messageAdapter;
    private ExecutorService executorService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFavoritesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        database = AppDatabase.getDatabase(this);
        executorService = Executors.newSingleThreadExecutor();

        setupRecyclerView();
        setupClickListeners();
        observeFavoriteMessages();
    }

    private void setupRecyclerView() {
        messageAdapter = new MessageAdapter(
                message -> {},
                this::updateFavoriteStatus,
                this::deleteMessage
        );

        binding.favoritesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.favoritesRecyclerView.setAdapter(messageAdapter);
    }

    private void setupClickListeners() {
        binding.backButton.setOnClickListener(v -> finish());
    }

    private void observeFavoriteMessages() {
        database.messageDao().getFavoriteMessages().observe(this, messages -> {
            messageAdapter.submitList(messages);
            if (messages.isEmpty()) {
                binding.emptyView.setVisibility(View.VISIBLE);
                binding.favoritesRecyclerView.setVisibility(View.GONE);
            } else {
                binding.emptyView.setVisibility(View.GONE);
                binding.favoritesRecyclerView.setVisibility(View.VISIBLE);
            }
        });
    }

    private void updateFavoriteStatus(Message message) {
        executorService.execute(() -> {
            database.messageDao().updateFavoriteStatus(message.getId(), false);
            runOnUiThread(() -> Toast.makeText(this, "Removed from favorites", Toast.LENGTH_SHORT).show());
        });
    }

    private void deleteMessage(Message message) {
        executorService.execute(() -> {
            database.messageDao().deleteMessage(message);
            runOnUiThread(() -> Toast.makeText(this, "Message deleted", Toast.LENGTH_SHORT).show());
        });
    }
}
