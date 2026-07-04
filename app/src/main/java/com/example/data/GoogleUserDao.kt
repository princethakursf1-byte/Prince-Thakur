package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GoogleUserDao {
    @Query("SELECT * FROM google_users")
    fun getAllUsers(): Flow<List<GoogleUser>>

    @Query("SELECT * FROM google_users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): GoogleUser?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: GoogleUser)

    @Delete
    suspend fun deleteUser(user: GoogleUser)
}
