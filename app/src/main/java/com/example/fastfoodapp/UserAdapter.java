package com.example.fastfoodapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fastfoodapp.database.UserEntity;

import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private List<UserEntity> userList;
    private OnRoleToggleClickListener listener;

    public interface OnRoleToggleClickListener {
        void onToggleRole(UserEntity user);
    }

    public UserAdapter(List<UserEntity> userList, OnRoleToggleClickListener listener) {
        this.userList = userList;
        this.listener = listener;
    }

    public void setUserList(List<UserEntity> userList) {
        this.userList = userList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        UserEntity user = userList.get(position);
        holder.tvUserName.setText(user.name);
        holder.tvUserEmail.setText(user.email);
        holder.tvUserRole.setText("Роль: " + user.role);

        if ("admin".equals(user.role)) {
            holder.btnToggleRole.setText("Убрать админа");
            holder.btnToggleRole.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFFFCDD2));
            holder.btnToggleRole.setTextColor(0xFFD32F2F);
        } else {
            holder.btnToggleRole.setText("Сделать админом");
            holder.btnToggleRole.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF4CAF50));
            holder.btnToggleRole.setTextColor(0xFFFFFFFF);
        }

        holder.btnToggleRole.setOnClickListener(v -> {
            if (listener != null) {
                listener.onToggleRole(user);
            }
        });
    }

    @Override
    public int getItemCount() {
        return userList != null ? userList.size() : 0;
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView tvUserName, tvUserEmail, tvUserRole;
        Button btnToggleRole;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserEmail = itemView.findViewById(R.id.tvUserEmail);
            tvUserRole = itemView.findViewById(R.id.tvUserRole);
            btnToggleRole = itemView.findViewById(R.id.btnToggleRole);
        }
    }
}
