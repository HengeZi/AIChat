package com.example.aichatbot.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.aichatbot.model.Message;
import java.util.List;

@Dao
public interface MessageDao {
    @Query("SELECT * FROM messages ORDER BY timestamp ASC")
    LiveData<List<Message>> getAllMessages();

    @Query("SELECT * FROM messages WHERE isFavorite = 1 ORDER BY timestamp DESC")
    LiveData<List<Message>> getFavoriteMessages();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertMessage(Message message);

    @Delete
    void deleteMessage(Message message);

    @Query("DELETE FROM messages WHERE id = :messageId")
    void deleteMessageById(long messageId);

    @Query("UPDATE messages SET isFavorite = :isFavorite WHERE id = :messageId")
    void updateFavoriteStatus(long messageId, boolean isFavorite);

    @Query("DELETE FROM messages")
    void deleteAllMessages();
}
