package com.anirudh.myapplication;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private final List<Map<String, Object>> users = new ArrayList<>();
    private final List<Map<String, Object>> allUsers = new ArrayList<>();

    // Load users into the adapter
    public void setUsers(List<Map<String, Object>> newUsers) {
        allUsers.clear();
        allUsers.addAll(newUsers);
        filter("");
    }

    // Search users by full name or username
    public void filter(String query) {
        users.clear();

        String search = query.toLowerCase(Locale.ROOT).trim();

        for (Map<String, Object> user : allUsers) {
            String name = String.valueOf(user.get("fullName"));
            String username = String.valueOf(user.get("username"));

            if (name.toLowerCase(Locale.ROOT).contains(search)
                    || username.toLowerCase(Locale.ROOT).contains(search)) {
                users.add(user);
            }
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user, parent, false);

        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull UserViewHolder holder, int position) {

        Map<String, Object> user = users.get(position);

        String name = String.valueOf(user.get("fullName"));
        String username = String.valueOf(user.get("username"));

        // Display user details
        holder.textUserName.setText(name);
        holder.textUsername.setText("@" + username);

        // Display the first letter as the avatar
        holder.textUserAvatar.setText(
                name.isEmpty()
                        ? "U"
                        : name.substring(0, 1).toUpperCase(Locale.ROOT)
        );

        // Open ChatActivity when a user is tapped
        holder.itemView.setOnClickListener(v -> {

            Object uidObject = user.get("uid");
            String uid = uidObject == null
                    ? ""
                    : uidObject.toString();

            if (uid.isEmpty()) {
                Toast.makeText(
                        v.getContext(),
                        "User information is missing",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            Intent intent = new Intent(
                    v.getContext(),
                    ChatActivity.class
            );

            intent.putExtra("userId", uid);
            intent.putExtra("userName", name);
            intent.putExtra("username", username);

            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    // Holds references to the views in item_user.xml
    static class UserViewHolder extends RecyclerView.ViewHolder {

        TextView textUserAvatar;
        TextView textUserName;
        TextView textUsername;

        UserViewHolder(@NonNull View itemView) {
            super(itemView);

            textUserAvatar = itemView.findViewById(R.id.textUserAvatar);
            textUserName = itemView.findViewById(R.id.textUserName);
            textUsername = itemView.findViewById(R.id.textUsername);
        }
    }
}