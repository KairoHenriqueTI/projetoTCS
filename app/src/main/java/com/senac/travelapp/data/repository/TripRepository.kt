package com.senac.travelapp.data.repository

import com.senac.travelapp.data.local.dao.TripDao
import com.senac.travelapp.data.local.entity.TripEntity

// Centraliza as operacoes de dados relacionadas a TripRepository.
class TripRepository(private val tripDao: TripDao) {

    // Insere o registro informado no banco local.
    suspend fun insert(trip: TripEntity) = tripDao.insert(trip)

    // Atualiza os dados de uma viagem existente.
    suspend fun update(trip: TripEntity) = tripDao.update(trip)

    // Remove uma viagem existente do banco local.
    suspend fun delete(trip: TripEntity) = tripDao.delete(trip)

    // Busca os dados retornados por getTripsByUser.
    suspend fun getTripsByUser(userId: Int): List<TripEntity> =
        tripDao.getTripsByUser(userId)

}
