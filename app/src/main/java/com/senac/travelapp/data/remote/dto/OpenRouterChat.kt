package com.senac.travelapp.data.remote.dto

data class OpenRouterChatRequest(
    val model: String,
    val messages: List<OpenRouterMessage>,
    val temperature: Double = 0.45,
    val max_tokens: Int = 8192
)

data class OpenRouterMessage(
    val role: String,
    val content: String
)

data class OpenRouterChatResponse(
    val choices: List<OpenRouterChoice>?
)

data class OpenRouterChoice(
    val message: OpenRouterMessage?
)
