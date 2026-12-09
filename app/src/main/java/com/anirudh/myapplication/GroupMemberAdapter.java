package com.anirudh.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class GroupMemberAdapter
        extends RecyclerView.Adapter<GroupMemberAdapter.MemberViewHolder> {

    private final List<SelectGroupMembersActivity.UserItem> users;
    private final List<String> selectedUserIds;

    public GroupMemberAdapter(
            List<SelectGroupMembersActivity.UserItem> users,
            List<String> selectedUserIds) {
        this.users = users;
        this.selectedUserIds = selectedUserIds;
    }

    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_group_member, parent, false);
        return new MemberViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull MemberViewHolder holder, int position) {
        SelectGroupMembersActivity.UserItem user = users.get(position);

        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setText(user.name);
        holder.checkBox.setChecked(selectedUserIds.contains(user.uid));

        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (!selectedUserIds.contains(user.uid)) {
                    selectedUserIds.add(user.uid);
                }
            } else {
                selectedUserIds.remove(user.uid);
            }
        });
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class MemberViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkBox;

        MemberViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.checkboxGroupMember);
        }
    }
}
