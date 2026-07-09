package com.senac.travelapp.data.remote.dto

// Representa os dados usados por GenerateContentResponse.
data class GenerateContentResponse(
    val candidates: List<Candidate>?
)

// Representa os dados usados por Candidate.
data class Candidate(
    val content: Content?
)
