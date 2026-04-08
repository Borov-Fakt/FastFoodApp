package com.example.fastfoodapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.app.AlertDialog;

import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.fastfoodapp.database.AppDatabase;
import com.example.fastfoodapp.database.CartEntity;

import java.util.ArrayList;
import java.util.List;

public class CartFragment extends Fragment {

    private RecyclerView rvCart;
    private CartAdapter cartAdapter;
    private TextView tvTotalSum;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);
        
        rvCart = view.findViewById(R.id.rvCart);
        tvTotalSum = view.findViewById(R.id.tvTotalSum);
        Button btnCheckout = view.findViewById(R.id.btnCheckout);

        rvCart.setLayoutManager(new LinearLayoutManager(requireContext()));
        cartAdapter = new CartAdapter(new ArrayList<>(), item -> {
            AppDatabase.getInstance(requireContext()).cartDao().delete(item);
            Toast.makeText(requireContext(), "Товар удален", Toast.LENGTH_SHORT).show();
            loadCart();
        });
        rvCart.setAdapter(cartAdapter);

        btnCheckout.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                .setTitle("Оформление заказа")
                .setMessage("Круто! Но эта функция пока находится В РАЗРАБОТКЕ 🛠️")
                .setPositiveButton("Понятно", null)
                .show();
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCart();
    }

    private void loadCart() {
        List<CartEntity> cartItems = AppDatabase.getInstance(requireContext()).cartDao().getAllCartItems();
        cartAdapter.setCartList(cartItems);

        double total = 0;
        for (CartEntity item : cartItems) {
            total += (item.price * item.quantity);
        }
        tvTotalSum.setText(String.format("Итого: %.2f ₽", total));
    }
}
