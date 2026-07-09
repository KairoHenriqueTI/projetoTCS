package com.senac.travelapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Representa os dados persistidos na tabela relacionada a TripEntity.
@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val destination: String,
    val type: String, // "Lazer" ou "Negócios"
    val startDate: String,
    val endDate: String,
    val budget: Double,
    val userId: Int
)
