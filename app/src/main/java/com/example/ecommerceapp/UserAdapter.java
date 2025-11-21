package com.example.ecommerceapp;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.Chip;
import java.util.List;

/**
 * An adapter for displaying a list of User objects in a RecyclerView.
 * It uses the "item_user.xml" layout for each user row.
 */
public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private final Context context;
    private final List<User> userList;

    public UserAdapter(Context context, List<User> userList) {
        this.context = context;
        this.userList = userList;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the layout for a single user item
        View view = LayoutInflater.from(context).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User currentUser = userList.get(position);
        if (currentUser == null) {
            return;
        }

        // --- Populate the views with data ---
        holder.nameTextView.setText(currentUser.getName());
        holder.emailTextView.setText(currentUser.getEmail());

        // Set the user role and style the chip accordingly
        String role = currentUser.getRole() != null ? currentUser.getRole().toUpperCase() : "USER";
        holder.roleChip.setText(role);
        updateRoleChip(holder.roleChip, role);
    }

    private void updateRoleChip(Chip chip, String role) {
        int backgroundColor;
        int textColor;

        if ("ADMIN".equalsIgnoreCase(role)) {
            backgroundColor = ContextCompat.getColor(context, R.color.md_theme_secondaryContainer);
            textColor = ContextCompat.getColor(context, R.color.md_theme_onSecondaryContainer);
        } else {
            backgroundColor = ContextCompat.getColor(context, R.color.md_theme_tertiaryContainer);
            textColor = ContextCompat.getColor(context, R.color.md_theme_onTertiaryContainer);
        }

        chip.setChipBackgroundColor(ColorStateList.valueOf(backgroundColor));
        chip.setTextColor(textColor);
    }

    @Override
    public int getItemCount() {
        return userList != null ? userList.size() : 0;
    }

    /**
     * The ViewHolder class holds references to the views in each item of the RecyclerView.
     */
    public static class UserViewHolder extends RecyclerView.ViewHolder {
        ImageView userAvatar;
        TextView nameTextView;
        TextView emailTextView;
        Chip roleChip;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            // Find and assign the views using the CORRECT IDs
            userAvatar = itemView.findViewById(R.id.image_user_avatar);
            nameTextView = itemView.findViewById(R.id.text_user_name);
            emailTextView = itemView.findViewById(R.id.text_user_email);
            roleChip = itemView.findViewById(R.id.chip_user_role);
        }
    }
}
