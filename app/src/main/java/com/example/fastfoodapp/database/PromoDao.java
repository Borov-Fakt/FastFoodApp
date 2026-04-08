package com.example.fastfoodapp.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface PromoDao {
    @Insert
    long insert(PromoEntity promo);

    @Query("SELECT * FROM promotions")
    List<PromoEntity> getAllPromos();

    @androidx.room.Update
    void update(PromoEntity promo);

    @Query("DELETE FROM promotions WHERE id = :id")
    void deleteById(int id);
}
