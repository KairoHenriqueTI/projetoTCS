package com.senac.travelapp.data.local.dao

import androidx.room.*
import com.senac.travelapp.data.local.entity.PhotoEntity

@Dao
interface PhotoDao {
    @Insert
    suspend fun insert(photo: PhotoEntity)

    @Delete
    suspend fun delete(photo: PhotoEntity)

    @Query("SELECT * FROM photos WHERE tripId = :tripId ORDER BY createdAt DESC")
    suspend fun getPhotosByTrip(tripId: Int): List<PhotoEntity>
}
