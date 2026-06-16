package com.example.lifeharmonyapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.lifeharmonyapp.data.model.Wish

@Dao
interface WishDao {
    @Query("SELECT * FROM wishes_table")
    suspend fun getAllWishes(): List<Wish>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWish(wish: Wish)

    @Query("DELETE FROM wishes_table WHERE position = :position")
    suspend fun deleteWishAtPosition(position: Int)

    // Тот самый метод, который решит проблему дублей
    @Transaction
    suspend fun saveOrUpdateWish(wish: Wish) {
        deleteWishAtPosition(wish.position)
        insertWish(wish)
    }
}