package com.senac.travelapp.data.repository

import android.content.Context
import android.net.Uri
import com.senac.travelapp.data.local.dao.PhotoDao
import com.senac.travelapp.data.local.entity.PhotoEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class PhotoRepository(private val photoDao: PhotoDao) {

    suspend fun insert(photo: PhotoEntity) = photoDao.insert(photo)

    suspend fun delete(photo: PhotoEntity) = photoDao.delete(photo)

    suspend fun getPhotosByTrip(tripId: Int): List<PhotoEntity> = photoDao.getPhotosByTrip(tripId)

    fun createCameraDestination(context: Context): File {
        val photosDir = File(context.filesDir, "photos").apply { if (!exists()) mkdirs() }
        return File(photosDir, "photo_${System.currentTimeMillis()}.jpg")
    }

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
