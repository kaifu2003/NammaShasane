package com.example.nammashasane

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface InscriptionDao {

    @Insert
    suspend fun insert(
        inscription: InscriptionEntity
    )

    @Query("SELECT * FROM InscriptionEntity")
    suspend fun getAll(): List<InscriptionEntity>
}