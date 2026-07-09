package com.senac.travelapp.data.remote

import com.senac.travelapp.data.remote.dto.GenerateContentRequest
import com.senac.travelapp.data.remote.dto.GenerateContentResponse
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

// Define o contrato de acesso para GeminiApiService.
interface GeminiApiService {
    // Executa a acao principal de generateContent.
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}
