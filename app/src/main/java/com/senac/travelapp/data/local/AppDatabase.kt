package com.senac.travelapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.senac.travelapp.data.local.dao.PhotoDao
import com.senac.travelapp.data.local.dao.TripDao
import com.senac.travelapp.data.local.dao.UserDao
import com.senac.travelapp.data.local.entity.PhotoEntity
import com.senac.travelapp.data.local.entity.TripEntity
import com.senac.travelapp.data.local.entity.UserEntity

// Define o banco Room local com as tabelas principais do app.
@Database(
    entities = [UserEntity::class, TripEntity::class, PhotoEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    // Fornece o DAO responsavel pelos usuarios.
    abstract fun userDao(): UserDao

    // Fornece o DAO responsavel pelas viagens.
    abstract fun tripDao(): TripDao

    // Fornece o DAO responsavel pelas fotos.
    abstract fun photoDao(): PhotoDao
}