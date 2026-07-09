package com.senac.travelapp.data.local.dao

import androidx.room.*
import com.senac.travelapp.data.local.entity.TripEntity

@Dao
interface TripDao {
    @Insert
    suspend fun insert(trip: TripEntity)

    @Update
    suspend fun update(trip: TripEntity)

    @Delete
    suspend fun delete(trip: TripEntity)

    @Query("SELECT * FROM trips WHERE userId = :userId")
    suspend fun getTripsByUser(userId: Int): List<TripEntity>

    @Query("""
        SELECT * FROM trips 
        WHERE userId = :userId 
        AND LOWER(destination) LIKE LOWER('%' || :city || '%')
        LIMIT 1
    """)
    suspend fun findTripByCityAndUser(userId: Int, city: String): TripEntity?
}