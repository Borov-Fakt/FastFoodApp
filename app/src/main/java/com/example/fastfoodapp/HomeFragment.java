package com.example.fastfoodapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fastfoodapp.database.AppDatabase;
import com.example.fastfoodapp.database.CartEntity;
import com.example.fastfoodapp.database.ProductEntity;
import com.example.fastfoodapp.database.PromoEntity;
import com.example.fastfoodapp.utils.SessionManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private RecyclerView rvProducts;
    private RecyclerView rvPromos;
    private ProductAdapter productAdapter;
    private PromoAdapter promoAdapter;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        sessionManager = new SessionManager(requireContext());

        View profileBtn = view.findViewById(R.id.cardProfile);
        profileBtn.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), ProfileActivity.class));
        });

        rvPromos = view.findViewById(R.id.rvPromos);
        promoAdapter = new PromoAdapter(new ArrayList<>(), promo -> showPromoBottomSheet(promo));
        rvPromos.setAdapter(promoAdapter);

        LinearLayout llCategories = view.findViewById(R.id.llCategoryContainer);
        String[] cats = {"Новинки", "Акции", "Бургеры", "Напитки", "Картофель и снеки", "Десерты", "Соусы"};
        for (String cat : cats) {
            TextView tv = new TextView(requireContext());
            tv.setText(cat);
            tv.setPadding(50, 20, 50, 20);
            tv.setTextColor(0xFF000000);
            tv.setTextSize(16);
            tv.setBackgroundResource(R.drawable.bg_category_pill);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 24, 0);
            tv.setLayoutParams(lp);
            tv.setOnClickListener(v -> scrollToCategory(cat));
            llCategories.addView(tv);
        }

        rvProducts = view.findViewById(R.id.rvProducts);
        productAdapter = new ProductAdapter(new ArrayList<>(), product -> {
            CartEntity cartItem = new CartEntity();
            cartItem.productId = product.id;
            cartItem.title = product.title;
            cartItem.price = product.price;
            cartItem.quantity = 1;
            AppDatabase.getInstance(requireContext()).cartDao().insertOrUpdate(cartItem);
            Toast.makeText(requireContext(), "Добавлено: " + product.title, Toast.LENGTH_SHORT).show();
        }, product -> {
            showProductBottomSheet(product);
        });
        rvProducts.setAdapter(productAdapter);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }
    
    private void loadData() {
        List<ProductEntity> dbProducts = AppDatabase.getInstance(requireContext()).productDao().getAllProducts();
        List<Object> groupedList = new ArrayList<>();
        String[] order = {"Новинки", "Акции", "Бургеры", "Напитки", "Картофель и снеки", "Десерты", "Соусы"};

        for (String cat : order) {
            List<ProductEntity> catItems = new ArrayList<>();
            for (ProductEntity p : dbProducts) {
                if (cat.equals(p.category)) {
                    catItems.add(p);
                }
            }
            if (!catItems.isEmpty()) {
                groupedList.add(cat);
                groupedList.addAll(catItems);
            }
        }
        
        List<ProductEntity> otherItems = new ArrayList<>();
        for (ProductEntity p : dbProducts) {
            boolean found = false;
            for (String cat : order) {
                if (cat.equals(p.category)) {
                    found = true;
                    break;
                }
            }
            if (!found) otherItems.add(p);
        }
        if (!otherItems.isEmpty()) {
            groupedList.add("Другое");
            groupedList.addAll(otherItems);
        }
        
        productAdapter.setItems(groupedList);
        
        List<PromoEntity> promos = AppDatabase.getInstance(requireContext()).promoDao().getAllPromos();
        promoAdapter.setPromoList(promos);
    }

    private void scrollToCategory(String category) {
        List<Object> list = productAdapter.getItems();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i) instanceof String && category.equals(list.get(i))) {
                ((LinearLayoutManager)rvProducts.getLayoutManager()).scrollToPositionWithOffset(i, 0);
                return;
            }
        }
        Toast.makeText(requireContext(), "Здесь пока пусто!", Toast.LENGTH_SHORT).show();
    }

    private void showProductBottomSheet(ProductEntity product) {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View view = getLayoutInflater().inflate(R.layout.layout_bottom_sheet_product, null);
        dialog.setContentView(view);

        ImageView imgPreview = view.findViewById(R.id.bsImgPreview);
        TextView tvTitle = view.findViewById(R.id.bsTvTitle);
        TextView tvPrice = view.findViewById(R.id.bsTvPrice);
        TextView tvDesc = view.findViewById(R.id.bsTvDesc);
        LinearLayout adminControls = view.findViewById(R.id.bsAdminControls);
        Button btnEdit = view.findViewById(R.id.bsBtnEdit);
        Button btnDelete = view.findViewById(R.id.bsBtnDelete);

        tvTitle.setText(product.title);
        tvPrice.setText(product.price + " ₽");
        tvDesc.setText(product.description);
        if (product.imageUri != null && !product.imageUri.isEmpty()) {
            try {
                Uri parsedUri = Uri.parse(product.imageUri);
                if ("file".equals(parsedUri.getScheme())) {
                    java.io.File localFile = new java.io.File(requireContext().getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES), parsedUri.getLastPathSegment());
                    if (localFile.exists()) {
                        com.bumptech.glide.Glide.with(requireContext()).load(localFile).into(imgPreview);
                    } else {
                        com.bumptech.glide.Glide.with(requireContext()).load(parsedUri).into(imgPreview);
                    }
                } else {
                    com.bumptech.glide.Glide.with(requireContext()).load(parsedUri).into(imgPreview);
                }
            } catch (Exception e) {
                imgPreview.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        }

        if (sessionManager.isAdmin()) {
            adminControls.setVisibility(View.VISIBLE);
            btnEdit.setOnClickListener(v -> {
                dialog.dismiss();
                Intent intent = new Intent(requireContext(), AddProductActivity.class);
                intent.putExtra("EDIT_PRODUCT_ID", product.id);
                startActivity(intent);
            });
            btnDelete.setOnClickListener(v -> {
                dialog.dismiss();
                AppDatabase.getInstance(requireContext()).productDao().deleteById(product.id);
                Toast.makeText(requireContext(), "Товар удален", Toast.LENGTH_SHORT).show();
                loadData();
            });
        }

        dialog.show();
    }

    private void showPromoBottomSheet(PromoEntity promo) {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View view = getLayoutInflater().inflate(R.layout.layout_bottom_sheet_product, null);
        dialog.setContentView(view);

        ImageView imgPreview = view.findViewById(R.id.bsImgPreview);
        TextView tvTitle = view.findViewById(R.id.bsTvTitle);
        TextView tvPrice = view.findViewById(R.id.bsTvPrice);
        TextView tvDesc = view.findViewById(R.id.bsTvDesc);
        LinearLayout adminControls = view.findViewById(R.id.bsAdminControls);
        Button btnEdit = view.findViewById(R.id.bsBtnEdit);
        Button btnDelete = view.findViewById(R.id.bsBtnDelete);

        tvTitle.setText(promo.title);
        tvPrice.setText("Акция");
        
        if (promo.imageUri != null && !promo.imageUri.isEmpty()) {
            try {
                Uri parsedUri = Uri.parse(promo.imageUri);
                if ("file".equals(parsedUri.getScheme())) {
                    java.io.File localFile = new java.io.File(requireContext().getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES), parsedUri.getLastPathSegment());
                    if (localFile.exists()) {
                        com.bumptech.glide.Glide.with(requireContext()).load(localFile).into(imgPreview);
                    } else {
                        com.bumptech.glide.Glide.with(requireContext()).load(parsedUri).into(imgPreview);
                    }
                } else {
                    com.bumptech.glide.Glide.with(requireContext()).load(parsedUri).into(imgPreview);
                }
            } catch (Exception e) {
                imgPreview.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        }

        StringBuilder components = new StringBuilder();
        if (promo.productIds != null && !promo.productIds.isEmpty()) {
            String[] ids = promo.productIds.split(",");
            for (String idStr : ids) {
                try {
                    int pid = Integer.parseInt(idStr.trim());
                    ProductEntity p = AppDatabase.getInstance(requireContext()).productDao().getProductById(pid);
                    if (p != null) {
                        components.append("• ").append(p.title).append("\n");
                    }
                } catch (Exception e) {}
            }
        }
        
        String msg = components.toString();
        if (msg.isEmpty()) msg = "Товары не указаны";
        tvDesc.setText("В эту акцию входит:\n" + msg);

        if (sessionManager.isAdmin()) {
            adminControls.setVisibility(View.VISIBLE);
            btnEdit.setVisibility(View.GONE);
            btnDelete.setOnClickListener(v -> {
                dialog.dismiss();
                AppDatabase.getInstance(requireContext()).promoDao().deleteById(promo.id);
                Toast.makeText(requireContext(), "Акция удалена", Toast.LENGTH_SHORT).show();
                loadData();
            });
        }

        dialog.show();
    }
}