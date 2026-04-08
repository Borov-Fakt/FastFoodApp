package com.example.fastfoodapp.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "promotions")
public class PromoEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;
    
    public String title;
    public String imageUri;
    public String productIds;
}
