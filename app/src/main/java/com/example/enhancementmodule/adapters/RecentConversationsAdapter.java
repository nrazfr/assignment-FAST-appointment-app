package com.example.enhancementmodule.adapters;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.enhancementmodule.R;
import com.example.enhancementmodule.databinding.ItemContainerUserConversationBinding;
import com.example.enhancementmodule.listeners.ConversionListener;
import com.example.enhancementmodule.models.ChatMessage;
import com.example.enhancementmodule.models.User;

import java.util.List;

public class RecentConversationsAdapter extends RecyclerView.Adapter<RecentConversationsAdapter.ConversionViewHolder> {

    private final List<ChatMessage> chatMessages;
    private final ConversionListener conversionListener;

    public RecentConversationsAdapter(List<ChatMessage> chatMessages, ConversionListener conversionListener) {
        this.chatMessages = chatMessages;
        this.conversionListener = conversionListener;
    }

    @NonNull
    @Override
    public ConversionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ConversionViewHolder(
                ItemContainerUserConversationBinding.inflate(
                        LayoutInflater.from(parent.getContext()),
                        parent,
                        false
                )
        );
    }

    @Override
    public void onBindViewHolder(@NonNull ConversionViewHolder holder, int position) {
        holder.setData(chatMessages.get(position));
    }

    @Override
    public int getItemCount() {
        return chatMessages.size();
    }

    class ConversionViewHolder extends RecyclerView.ViewHolder {

        ItemContainerUserConversationBinding binding;

        ConversionViewHolder(ItemContainerUserConversationBinding itemContainerUserConversationBinding) {
            super(itemContainerUserConversationBinding.getRoot());
            binding = itemContainerUserConversationBinding;
        }

        void setData(ChatMessage chatMessage) {
            try {
                if (chatMessage == null) {
                    // Handle the case where chatMessage is null
                    Log.e("RecentConversationsAdapter", "Null ChatMessage at position: " + getAdapterPosition());
                    return;
                }

                if (chatMessage.conversationImage != null) {
                    binding.imageProfile.setImageBitmap(getConversionImage(chatMessage.conversationImage));
                } else {
                    // Set a placeholder image or handle the null case
                    binding.imageProfile.setImageResource(R.drawable.ic_profile);
                }

                if (chatMessage.conversationName != null) {
                    binding.textName.setText(chatMessage.conversationName);
                } else {
                    binding.textName.setText("Unknown");
                    Log.e("RecentConversationsAdapter", "Null conversationName for position: " + getAdapterPosition());
                }

                if (chatMessage.message != null) {
                    binding.textRecentMessage.setText(chatMessage.message);
                } else {
                    binding.textRecentMessage.setText("");
                    Log.e("RecentConversationsAdapter", "Null message for position: " + getAdapterPosition());
                }
            } catch (Exception e) {
                Log.e("RecentConversationsAdapter", "Error setting data for position: " + getAdapterPosition(), e);
            }

            binding.getRoot().setOnClickListener(v -> {
                User user = new User();
                user.id = chatMessage.conversationId;
                user.name = chatMessage.conversationName;
                user.image = chatMessage.conversationImage;
                conversionListener.onConversionClicked(user);
            });
        }
    }

    private Bitmap getConversionImage(String encodedImage) {
        byte[] bytes = Base64.decode(encodedImage, Base64.DEFAULT);
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
    }
}

