package com.senac.travelapp.data.remote.dto

// Representa os dados usados por GenerateContentRequest.
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig = GenerationConfig()
)

// Representa os dados usados por Content.
data class Content(
    val parts: List<Part>
)

// Representa os dados usados por Part.
data class Part(
    val text: String
)

// Representa os dados usados por GenerationConfig.
data class GenerationConfig(
    val temperature: Double = 0.45,
    val maxOutputTokens: Int = 8192
)
