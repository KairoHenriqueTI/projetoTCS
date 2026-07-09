package com.senac.travelapp.data.remote.dto

// Representa os dados usados por OpenRouterChatRequest.
data class OpenRouterChatRequest(
    val model: String,
    val messages: List<OpenRouterMessage>,
    val temperature: Double = 0.45,
    val max_tokens: Int = 8192
)

// Representa os dados usados por OpenRouterMessage.
data class OpenRouterMessage(
    val role: String,
    val content: String
)

// Representa os dados usados por OpenRouterChatResponse.
data class OpenRouterChatResponse(
    val choices: List<OpenRouterChoice>?
)

// Representa os dados usados por OpenRouterChoice.
data class OpenRouterChoice(
    val message: OpenRouterMessage?
)
