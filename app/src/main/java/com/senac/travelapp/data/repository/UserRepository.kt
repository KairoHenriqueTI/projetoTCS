package com.senac.travelapp.data.repository

import com.senac.travelapp.data.local.dao.UserDao
import com.senac.travelapp.data.local.entity.UserEntity

class UserRepository(private val userDao: UserDao) {

    suspend fun register(user: UserEntity): Result<Unit> {
        val existing = userDao.findByEmail(user.email)
        if (existing != null) {
            return Result.failure(Exception("E-mail já cadastrado"))
        }
        userDao.insert(user)
        return Result.success(Unit)
    }

    suspend fun login(email: String, password: String): UserEntity? {
        return userDao.login(email, password)
    }
}