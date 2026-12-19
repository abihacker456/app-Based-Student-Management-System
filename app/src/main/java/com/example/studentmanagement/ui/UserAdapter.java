package com.example.studentmanagement.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagement.R;
import com.example.studentmanagement.model.User;

import java.util.ArrayList;
import java.util.List;

/** Shows the local user accounts. */
public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserHolder> {

    public interface OnUserClick {
        void onClick(User user);
    }

    private final List<User> items = new ArrayList<>();
    private final OnUserClick listener;

    public UserAdapter(OnUserClick listener) {
        this.listener = listener;
    }

    public void setItems(List<User> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UserHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user, parent, false);
        return new UserHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserHolder holder, int position) {
        User user = items.get(position);
        Context context = holder.itemView.getContext();

        holder.avatar.setText(UiUtils.initials(user.getDisplayName()));
        holder.avatar.setBackgroundTintList(ColorStateList.valueOf(
                UiUtils.avatarColor(context, user.getUsername())));
        holder.name.setText(user.getDisplayName());
        holder.meta.setText("@" + user.getUsername() + " · " + user.getRole().getLabel());
        holder.itemView.setOnClickListener(v -> listener.onClick(user));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class UserHolder extends RecyclerView.ViewHolder {
        final TextView avatar;
        final TextView name;
        final TextView meta;

        UserHolder(@NonNull View itemView) {
            super(itemView);
            avatar = itemView.findViewById(R.id.user_avatar);
            name = itemView.findViewById(R.id.user_name);
            meta = itemView.findViewById(R.id.user_meta);
        }
    }
}
