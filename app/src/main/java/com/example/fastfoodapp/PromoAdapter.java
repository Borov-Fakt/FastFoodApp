package com.example.fastfoodapp;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fastfoodapp.database.PromoEntity;

import java.util.List;

public class PromoAdapter extends RecyclerView.Adapter<PromoAdapter.PromoViewHolder> {

    private List<PromoEntity> promoList;
    private OnPromoClickListener listener;

    public interface OnPromoClickListener {
        void onPromoClick(PromoEntity promo);
    }

    public PromoAdapter(List<PromoEntity> promoList, OnPromoClickListener listener) {
        this.promoList = promoList;
        this.listener = listener;
    }

    public void setPromoList(List<PromoEntity> promoList) {
        this.promoList = promoList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PromoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_promo, parent, false);
        return new PromoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PromoViewHolder holder, int position) {
        PromoEntity promo = promoList.get(position);
        holder.tvPromoTitle.setText(promo.title);
        if (promo.imageUri != null && !promo.imageUri.isEmpty()) {
            try {
                holder.imgPromo.setImageURI(null);
                Uri parsedUri = Uri.parse(promo.imageUri);
                if ("file".equals(parsedUri.getScheme())) {
                    java.io.File localFile = new java.io.File(holder.itemView.getContext().getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES), parsedUri.getLastPathSegment());
                    if (localFile.exists()) {
                        com.bumptech.glide.Glide.with(holder.itemView.getContext())
                            .load(localFile).into(holder.imgPromo);
                    } else {
                        com.bumptech.glide.Glide.with(holder.itemView.getContext())
                            .load(parsedUri).into(holder.imgPromo);
                    }
                } else {
                    com.bumptech.glide.Glide.with(holder.itemView.getContext())
                        .load(parsedUri).into(holder.imgPromo);
                }
            } catch (Exception e) {
                holder.imgPromo.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } else {
            holder.imgPromo.setImageResource(android.R.drawable.ic_menu_gallery);
        }
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPromoClick(promo);
            }
        });
    }

    @Override
    public int getItemCount() {
        return promoList != null ? promoList.size() : 0;
    }

    static class PromoViewHolder extends RecyclerView.ViewHolder {
        ImageView imgPromo;
        TextView tvPromoTitle;

        public PromoViewHolder(@NonNull View itemView) {
            super(itemView);
            imgPromo = itemView.findViewById(R.id.imgPromo);
            tvPromoTitle = itemView.findViewById(R.id.tvPromoTitle);
        }
    }
}
