package com.example.fastfoodapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fastfoodapp.database.CartEntity;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private List<CartEntity> cartList;
    private OnCartItemDeleteListener deleteListener;

    public interface OnCartItemDeleteListener {
        void onDeleteClick(CartEntity item);
    }

    public CartAdapter(List<CartEntity> cartList, OnCartItemDeleteListener deleteListener) {
        this.cartList = cartList;
        this.deleteListener = deleteListener;
    }

    public void setCartList(List<CartEntity> cartList) {
        this.cartList = cartList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartEntity item = cartList.get(position);
        holder.tvTitle.setText(item.title);
        holder.tvPrice.setText(String.format("%s ₽", item.price));
        holder.tvQuantity.setText("x" + item.quantity);

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDeleteClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return cartList != null ? cartList.size() : 0;
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvPrice, tvQuantity;
        ImageButton btnDelete;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvCartTitle);
            tvPrice = itemView.findViewById(R.id.tvCartPrice);
            tvQuantity = itemView.findViewById(R.id.tvCartQuantity);
            btnDelete = itemView.findViewById(R.id.btnDeleteFromCart);
        }
    }
}
