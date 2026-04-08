package com.example.fastfoodapp;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fastfoodapp.database.ProductEntity;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;

    private List<Object> items;
    private OnAddToCartClickListener listener;
    private OnImageClickListener imageClickListener;

    public interface OnAddToCartClickListener {
        void onAddToCart(ProductEntity product);
    }
    
    public interface OnImageClickListener {
        void onImageClick(ProductEntity product);
    }

    public ProductAdapter(List<Object> items, OnAddToCartClickListener listener, OnImageClickListener imageClickListener) {
        this.items = items;
        this.listener = listener;
        this.imageClickListener = imageClickListener;
    }

    public void setItems(List<Object> items) {
        this.items = items;
        notifyDataSetChanged();
    }
    
    public List<Object> getItems() {
        return this.items;
    }

    @Override
    public int getItemViewType(int position) {
        if (items.get(position) instanceof String) {
            return TYPE_HEADER;
        }
        return TYPE_ITEM;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_text_header, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_food, parent, false);
            return new ProductViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {
            String title = (String) items.get(position);
            ((HeaderViewHolder) holder).tvTitle.setText(title);
        } else if (holder instanceof ProductViewHolder) {
            ProductEntity product = (ProductEntity) items.get(position);
            ProductViewHolder pHolder = (ProductViewHolder) holder;
            
            pHolder.tvTitle.setText(product.title);
            pHolder.tvDescription.setText(product.description);
            pHolder.tvPrice.setText(String.format("%s ₽", product.price));

            if (product.imageUri != null && !product.imageUri.isEmpty()) {
                try {
                    pHolder.imgFood.setImageURI(null);
                    

                    Uri parsedUri = Uri.parse(product.imageUri);
                    if ("file".equals(parsedUri.getScheme())) {
                        java.io.File localFile = new java.io.File(pHolder.itemView.getContext().getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES), parsedUri.getLastPathSegment());
                        if (localFile.exists()) {
                            com.bumptech.glide.Glide.with(pHolder.itemView.getContext())
                                .load(localFile).into(pHolder.imgFood);
                        } else {
                            com.bumptech.glide.Glide.with(pHolder.itemView.getContext())
                                .load(parsedUri).into(pHolder.imgFood);
                        }
                    } else {
                        com.bumptech.glide.Glide.with(pHolder.itemView.getContext())
                            .load(parsedUri).into(pHolder.imgFood);
                    }
                } catch (Exception e) {
                    pHolder.imgFood.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            } else {
                pHolder.imgFood.setImageResource(android.R.drawable.ic_menu_gallery);
            }

            if (pHolder.btnAdd != null) {
                pHolder.btnAdd.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onAddToCart(product);
                    }
                });
            }
            
            if (pHolder.imgFood != null) {
                pHolder.imgFood.setOnClickListener(v -> {
                    if (imageClickListener != null) {
                        imageClickListener.onImageClick(product);
                    }
                });
            }
        }
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvHeaderTitle);
        }
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvPrice;
        ImageView imgFood;
        Button btnAdd; 

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            imgFood = itemView.findViewById(R.id.imgFood);
            btnAdd = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}
