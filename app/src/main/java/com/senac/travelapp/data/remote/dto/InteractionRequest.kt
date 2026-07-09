package com.senac.travelapp.data.remote.dto

data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig = GenerationConfig()
)

data class Content(
    val parts: List<Part>
)

data class Part(
    val text: String
)

data class GenerationConfig(
    val temperature: Double = 0.45,
    val maxOutputTokens: Int = 8192
)
