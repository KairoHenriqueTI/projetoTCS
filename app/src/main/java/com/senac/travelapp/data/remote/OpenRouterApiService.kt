package com.senac.travelapp.data.remote

import com.senac.travelapp.data.remote.dto.OpenRouterChatRequest
import com.senac.travelapp.data.remote.dto.OpenRouterChatResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

// Define o contrato de acesso para OpenRouterApiService.
interface OpenRouterApiService {
    // Executa a acao principal de createChatCompletion.
    @POST("api/v1/chat/completions")
    suspend fun createChatCompletion(
        @Header("Authorization") authorization: String,
        @Header("HTTP-Referer") referer: String,
        @Header("X-Title") title: String,
        @Body request: OpenRouterChatRequest
    ): OpenRouterChatResponse
}
