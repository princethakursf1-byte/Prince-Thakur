package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AddressDao {
    @Query("SELECT * FROM addresses WHERE userEmail = :userEmail")
    fun getAddressesByEmail(userEmail: String): Flow<List<Address>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAddress(address: Address)

    @Query("DELETE FROM addresses WHERE id = :id")
    suspend fun deleteAddressById(id: Int)
}
