package com.example.aichatbot.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.aichatbot.R;
import com.example.aichatbot.model.Message;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MessageAdapter extends ListAdapter<Message, MessageAdapter.MessageViewHolder> {

    private final OnMessageLongClickListener onMessageLongClickListener;
    private final OnFavoriteToggleListener onFavoriteToggleListener;
    private final OnDeleteMessageListener onDeleteMessageListener;

    public interface OnMessageLongClickListener {
        void onMessageLongClick(Message message);
    }

    public interface OnFavoriteToggleListener {
        void onFavoriteToggle(Message message);
    }

    public interface OnDeleteMessageListener {
        void onDeleteMessage(Message message);
    }

    public MessageAdapter(OnMessageLongClickListener longClickListener,
                          OnFavoriteToggleListener favoriteToggleListener,
                          OnDeleteMessageListener deleteMessageListener) {
        super(new MessageDiffCallback());
        this.onMessageLongClickListener = longClickListener;
        this.onFavoriteToggleListener = favoriteToggleListener;
        this.onDeleteMessageListener = deleteMessageListener;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class MessageViewHolder extends RecyclerView.ViewHolder {
        private final TextView messageText;
        private final TextView timestampText;

        MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageText = itemView.findViewById(R.id.messageText);
            timestampText = itemView.findViewById(R.id.timestampText);
        }

        void bind(Message message) {
            messageText.setText(message.getContent());

            SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
            String timeString = dateFormat.format(new Date(message.getTimestamp()));
            timestampText.setText(timeString);

            if (message.isUser()) {
                messageText.setBackgroundResource(R.drawable.message_user_background);
                messageText.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.text_primary));
            } else {
                messageText.setBackgroundResource(R.drawable.message_bot_background);
                messageText.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.text_primary));
            }

            itemView.setOnLongClickListener(v -> {
                if (onMessageLongClickListener != null) {
                    onMessageLongClickListener.onMessageLongClick(message);
                }
                showPopupMenu(itemView, message);
                return true;
            });
        }

        private void showPopupMenu(View view, Message message) {
            PopupMenu popupMenu = new PopupMenu(view.getContext(), view);
            popupMenu.getMenu().add(message.isFavorite() ? "Remove from Favorites" : "Add to Favorites");
            popupMenu.getMenu().add("Delete");

            popupMenu.setOnMenuItemClickListener(item -> {
                String title = item.getTitle().toString();
                if ("Add to Favorites".equals(title)) {
                    message.setFavorite(true);
                    if (onFavoriteToggleListener != null) {
                        onFavoriteToggleListener.onFavoriteToggle(message);
                    }
                    Toast.makeText(view.getContext(), "Added to favorites", Toast.LENGTH_SHORT).show();
                    return true;
                } else if ("Remove from Favorites".equals(title)) {
                    message.setFavorite(false);
                    if (onFavoriteToggleListener != null) {
                        onFavoriteToggleListener.onFavoriteToggle(message);
                    }
                    Toast.makeText(view.getContext(), "Removed from favorites", Toast.LENGTH_SHORT).show();
                    return true;
                } else if ("Delete".equals(title)) {
                    if (onDeleteMessageListener != null) {
                        onDeleteMessageListener.onDeleteMessage(message);
                    }
                    Toast.makeText(view.getContext(), "Message deleted", Toast.LENGTH_SHORT).show();
                    return true;
                }
                return false;
            });

            popupMenu.show();
        }
    }

    static class MessageDiffCallback extends DiffUtil.ItemCallback<Message> {
        @Override
        public boolean areItemsTheSame(@NonNull Message oldItem, @NonNull Message newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Message oldItem, @NonNull Message newItem) {
            return oldItem.getId() == newItem.getId() &&
                    oldItem.isUser() == newItem.isUser() &&
                    oldItem.isFavorite() == newItem.isFavorite() &&
                    oldItem.getContent().equals(newItem.getContent());
        }
    }
}
