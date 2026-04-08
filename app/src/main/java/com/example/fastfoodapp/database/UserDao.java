package com.example.fastfoodapp.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface UserDao {
    @Insert
    long insert(UserEntity user);

    @Query("SELECT * FROM users WHERE (email = :login COLLATE NOCASE OR name = :login COLLATE NOCASE) AND password = :password LIMIT 1")
    UserEntity login(String login, String password);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    UserEntity getUserByEmail(String email);

    @Query("SELECT * FROM users WHERE name = :name COLLATE NOCASE LIMIT 1")
    UserEntity getUserByName(String name);

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    UserEntity getUserById(int userId);

    @Query("SELECT * FROM users")
    List<UserEntity> getAllUsers();

    @Query("UPDATE users SET role = :newRole WHERE id = :userId")
    void updateUserRole(int userId, String newRole);

    @androidx.room.Update
    void update(UserEntity user);
}
