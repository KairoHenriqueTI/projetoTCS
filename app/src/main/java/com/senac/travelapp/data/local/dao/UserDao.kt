package com.senac.travelapp.data.local.dao

import androidx.room.*
import com.senac.travelapp.data.local.entity.UserEntity

// Define o contrato de acesso para UserDao.
@Dao
interface UserDao {
    // Insere o registro informado no banco local.
    @Insert
    suspend fun insert(user: UserEntity)

    // Valida as credenciais e inicia a sessao do usuario.
    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    suspend fun login(email: String, password: String): UserEntity?

    // Procura um registro conforme os filtros informados.
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?
}
