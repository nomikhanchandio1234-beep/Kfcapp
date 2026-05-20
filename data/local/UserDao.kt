package com.nadeem.kfcapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.nadeem.kfcapp.data.model.User

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun findById(id: Int): User?

    @Insert
    suspend fun insert(user: User): Long
}
