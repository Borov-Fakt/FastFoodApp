package com.example.fastfoodapp.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface CartDao {
    @Insert
    void insert(CartEntity item);
    
    @Update
    void update(CartEntity item);

    @Query("SELECT * FROM cart WHERE productId = :prodId LIMIT 1")
    CartEntity getCartItemByProductId(int prodId);

    @Query("SELECT * FROM cart")
    List<CartEntity> getAllCartItems();

    @Query("DELETE FROM cart")
    void clearCart();

    @androidx.room.Delete
    void delete(CartEntity item);

    default void insertOrUpdate(CartEntity item) {
        CartEntity existing = getCartItemByProductId(item.productId);
        if (existing != null) {
            existing.quantity += item.quantity;
            update(existing);
        } else {
            insert(item);
        }
    }
}
