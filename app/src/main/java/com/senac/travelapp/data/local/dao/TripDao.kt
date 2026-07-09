package com.senac.travelapp.data.local.dao

import androidx.room.*
import com.senac.travelapp.data.local.entity.TripEntity

// Define o contrato de acesso para TripDao.
@Dao
interface TripDao {
    // Insere o registro informado no banco local.
    @Insert
    suspend fun insert(trip: TripEntity)

    // Atualiza os dados de uma viagem existente.
    @Update
    suspend fun update(trip: TripEntity)

    // Remove uma viagem existente do banco local.
    @Delete
    suspend fun delete(trip: TripEntity)

    // Busca os dados retornados por getTripsByUser.
    @Query("SELECT * FROM trips WHERE userId = :userId")
    suspend fun getTripsByUser(userId: Int): List<TripEntity>

    // Procura um registro conforme os filtros informados.
    @Query("""
        SELECT * FROM trips 
        WHERE userId = :userId 
        AND LOWER(destination) LIKE LOWER('%' || :city || '%')
        LIMIT 1
    """)
    suspend fun findTripByCityAndUser(userId: Int, city: String): TripEntity?
}
