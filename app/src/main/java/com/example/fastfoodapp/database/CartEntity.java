package com.example.fastfoodapp.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "cart")
public class CartEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int productId;
    public String title;
    public double price;
    public int quantity;
}
