package com.senac.travelapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Representa os dados persistidos na tabela relacionada a PhotoEntity.
@Entity(tableName = "photos")
data class PhotoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val tripId: Int,
    val filePath: String,
    val createdAt: Long = System.currentTimeMillis()
)
