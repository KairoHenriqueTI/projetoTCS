package com.senac.travelapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.senac.travelapp.data.local.dao.PhotoDao
import com.senac.travelapp.data.local.dao.TripDao
import com.senac.travelapp.data.local.dao.UserDao
import com.senac.travelapp.data.local.entity.PhotoEntity
import com.senac.travelapp.data.local.entity.TripEntity
import com.senac.travelapp.data.local.entity.UserEntity

@Database(
    entities = [UserEntity::class, TripEntity::class, PhotoEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun tripDao(): TripDao
    abstract fun photoDao(): PhotoDao
}