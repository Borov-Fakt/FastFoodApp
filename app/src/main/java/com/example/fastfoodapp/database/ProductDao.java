package com.example.fastfoodapp.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ProductDao {
    @Insert
    long insert(ProductEntity product);

    @Query("SELECT * FROM products")
    List<ProductEntity> getAllProducts();

    @Query("SELECT * FROM products WHERE category = :category")
    List<ProductEntity> getProductsByCategory(String category);

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    ProductEntity getProductById(int id);
    
    @androidx.room.Update
    void update(ProductEntity product);
    
    @Query("DELETE FROM products WHERE id = :id")
    void deleteById(int id);
}
