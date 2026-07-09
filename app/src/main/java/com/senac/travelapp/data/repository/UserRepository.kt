package com.senac.travelapp.data.repository

import com.senac.travelapp.data.local.dao.UserDao
import com.senac.travelapp.data.local.entity.UserEntity

// Centraliza as operacoes de dados relacionadas a UserRepository.
class UserRepository(private val userDao: UserDao) {

    // Valida os dados e cadastra um novo usuario.
    suspend fun register(user: UserEntity): Result<Unit> {
        val existing = userDao.findByEmail(user.email)
        if (existing != null) {
            return Result.failure(Exception("E-mail já cadastrado"))
        }
        userDao.insert(user)
        return Result.success(Unit)
    }

    // Valida as credenciais e inicia a sessao do usuario.
    suspend fun login(email: String, password: String): UserEntity? {
        return userDao.login(email, password)
    }
}
