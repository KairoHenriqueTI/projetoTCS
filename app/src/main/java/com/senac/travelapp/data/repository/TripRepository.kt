package com.senac.travelapp.data.repository

import com.senac.travelapp.data.local.dao.TripDao
import com.senac.travelapp.data.local.entity.TripEntity

class TripRepository(private val tripDao: TripDao) {

    suspend fun insert(trip: TripEntity) = tripDao.insert(trip)

    suspend fun update(trip: TripEntity) = tripDao.update(trip)

    suspend fun delete(trip: TripEntity) = tripDao.delete(trip)

    suspend fun getTripsByUser(userId: Int): List<TripEntity> =
        tripDao.getTripsByUser(userId)

    suspend fun findTripByCityAndUser(userId: Int, city: String): TripEntity? =
        tripDao.findTripByCityAndUser(userId, city)
}