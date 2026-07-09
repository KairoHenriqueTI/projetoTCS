package com.senac.travelapp.data.repository

import android.content.Context
import android.net.Uri
import com.senac.travelapp.data.local.dao.PhotoDao
import com.senac.travelapp.data.local.entity.PhotoEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

// Centraliza as operacoes de dados relacionadas a PhotoRepository.
class PhotoRepository(private val photoDao: PhotoDao) {

    // Insere o registro informado no banco local.
    suspend fun insert(photo: PhotoEntity) = photoDao.insert(photo)

    // Remove uma viagem existente do banco local.
    suspend fun delete(photo: PhotoEntity) = photoDao.delete(photo)

    // Busca os dados retornados por getPhotosByTrip.
    suspend fun getPhotosByTrip(tripId: Int): List<PhotoEntity> = photoDao.getPhotosByTrip(tripId)

    // Cria o arquivo onde a camera deve salvar a foto.
    fun createCameraDestination(context: Context): File {
        val photosDir = File(context.filesDir, "photos").apply { if (!exists()) mkdirs() }
        return File(photosDir, "photo_${System.currentTimeMillis()}.jpg")
    }

    // Executa a acao principal de copyUriToAppStorage.
    suspend fun copyUriToAppStorage(context: Context, uri: Uri): String = withContext(Dispatchers.IO) {
        val photosDir = File(context.filesDir, "photos").apply { if (!exists()) mkdirs() }
        val destFile = File(photosDir, "photo_${System.currentTimeMillis()}.jpg")
        val copied = context.contentResolver.openInputStream(uri)?.use { input ->
            destFile.outputStream().use { output -> input.copyTo(output) }
            true
        } ?: false
        if (!copied || !destFile.exists() || destFile.length() == 0L) {
            throw IllegalStateException("Não foi possível copiar a imagem selecionada")
        }
        destFile.absolutePath
    }
}
