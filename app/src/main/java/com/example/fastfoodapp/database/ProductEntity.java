package com.example.fastfoodapp.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "products")
public class ProductEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;
    
    public String title;
    public String description;
    public double price;
    public String imageUri;
    public String category;
}
