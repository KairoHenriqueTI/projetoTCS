package com.senac.travelapp.ui.screen.login.photos

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.senac.travelapp.data.local.AppDatabase
import com.senac.travelapp.data.local.entity.PhotoEntity
import com.senac.travelapp.data.repository.PhotoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

data class PhotoUiState(
    val photos: List<PhotoEntity> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String = ""
)

class PhotoViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "travelapp.db"
    ).fallbackToDestructiveMigration(dropAllTables = true).build()

    private val repository = PhotoRepository(db.photoDao())

    private val _uiState = MutableStateFlow(PhotoUiState())
    val uiState: StateFlow<PhotoUiState> = _uiState

    fun loadPhotos(tripId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val photos = repository.getPhotosByTrip(tripId)
            _uiState.value = _uiState.value.copy(photos = photos, isLoading = false)
        }
    }

    fun createCameraDestination(context: Context): File = repository.createCameraDestination(context)

    fun addPhotoFromCamera(tripId: Int, file: File) {
        viewModelScope.launch {
            try {
                if (!file.exists() || file.length() == 0L) {
                    _uiState.value = _uiState.value.copy(errorMessage = "A foto capturada não foi salva pela câmera")
                    return@launch
                }
                repository.insert(PhotoEntity(tripId = tripId, filePath = file.absolutePath))
                loadPhotos(tripId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.message ?: "Erro ao salvar foto")
            }
        }
    }

    fun addPhotoFromGallery(context: Context, tripId: Int, uri: Uri) {
        viewModelScope.launch {
            try {
                val path = repository.copyUriToAppStorage(context, uri)
                repository.insert(PhotoEntity(tripId = tripId, filePath = path))
                loadPhotos(tripId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.message ?: "Erro ao importar foto")
            }
        }
    }

    fun deletePhoto(tripId: Int, photo: PhotoEntity) {
        viewModelScope.launch {
            repository.delete(photo)
            loadPhotos(tripId)
        }
    }
}
