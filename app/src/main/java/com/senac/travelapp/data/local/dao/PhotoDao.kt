package com.senac.travelapp.data.local.dao

import androidx.room.*
import com.senac.travelapp.data.local.entity.PhotoEntity

// Define o contrato de acesso para PhotoDao.
@Dao
interface PhotoDao {
    // Insere o registro informado no banco local.
    @Insert
    suspend fun insert(photo: PhotoEntity)

    // Remove uma viagem existente do banco local.
    @Delete
    suspend fun delete(photo: PhotoEntity)

    // Busca os dados retornados por getPhotosByTrip.
    @Query("SELECT * FROM photos WHERE tripId = :tripId ORDER BY createdAt DESC")
    suspend fun getPhotosByTrip(tripId: Int): List<PhotoEntity>
}
