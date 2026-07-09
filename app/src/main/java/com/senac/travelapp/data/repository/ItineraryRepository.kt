package com.senac.travelapp.data.repository

import com.senac.travelapp.BuildConfig
import com.senac.travelapp.data.remote.GeminiApiService
import com.senac.travelapp.data.remote.OpenRouterApiService
import com.senac.travelapp.data.remote.RetrofitClient
import com.senac.travelapp.data.remote.dto.Content
import com.senac.travelapp.data.remote.dto.GenerateContentRequest
import com.senac.travelapp.data.remote.dto.OpenRouterChatRequest
import com.senac.travelapp.data.remote.dto.OpenRouterMessage
import com.senac.travelapp.data.remote.dto.Part
import retrofit2.HttpException
import java.io.IOException

// Centraliza as operacoes de dados relacionadas a ItineraryRepository.
class ItineraryRepository(
    private val geminiApiService: GeminiApiService = RetrofitClient.geminiApiService,
    private val openRouterApiService: OpenRouterApiService = RetrofitClient.openRouterApiService
) {
    // Gera um roteiro de viagem usando o servico de IA.
    suspend fun generateItinerary(
        destination: String,
        startDate: String,
        endDate: String,
        interests: String,
        budget: Double,
        type: String
    ): Result<String> {
        val prompt = """
            Voce e um planejador de viagens brasileiro. Responda obrigatoriamente em portugues do Brasil do inicio ao fim.
            Nao use ingles. Nao encerre a resposta de forma brusca. Entregue um roteiro completo e fechado.

            Monte um roteiro de viagem muito completo, pratico e bem organizado, dia a dia, para a viagem abaixo.

            Dados da viagem:
            Destino: $destination
            Período: de $startDate até $endDate
            Tipo de viagem: $type
            Interesses do viajante: $interests
            Orçamento aproximado total: R$ $budget

            Quero um roteiro forte, com nomes de lugares reais e sugestoes uteis. Para cada dia, organize assim:
            Dia X - título curto do dia
            08:00 - Cafe da manha: sugira uma regiao, cafe, padaria ou estilo de lugar.
            09:30 - Primeiro passeio: diga o local, por que vale a pena, tempo medio de visita e dica pratica.
            12:30 - Almoço: sugira restaurante, bairro ou tipo de comida local.
            14:00 - Segundo passeio: diga local, melhor forma de chegar e cuidado importante.
            17:30 - Fim de tarde: mirante, praia, parque, centro historico, compras ou experiencia local.
            20:00 - Jantar/noite: sugestão de restaurante, bar, evento, passeio noturno ou descanso.

            Inclua também:
            - estimativa simples de custo por dia dentro do orçamento;
            - melhores formas de deslocamento;
            - lugares imperdíveis;
            - alternativas caso chova;
            - dicas de segurança e horários;
            - uma observação final com o que reservar com antecedência.

            Se alguma informação exata não for garantida, diga como sugestão e evite inventar endereço ou preço preciso.
            Gere todos os dias do periodo. No final, inclua um resumo com:
            custo total estimado, itens para reservar antes, bairros/regioes recomendadas para hospedagem e uma lista curta do que levar.
            Responda em texto simples, sem markdown.
        """.trimIndent()

        val geminiResult = generateWithGemini(prompt)
        if (geminiResult.isSuccess) return geminiResult

        val openRouterResult = generateWithOpenRouter(prompt)
        if (openRouterResult.isSuccess) return openRouterResult

        val geminiError = geminiResult.exceptionOrNull()?.message.orEmpty()
        val openRouterError = openRouterResult.exceptionOrNull()?.message.orEmpty()
        return Result.failure(Exception("Não foi possível gerar o roteiro. Gemini: $geminiError OpenRouter: $openRouterError"))
    }

    // Tenta gerar o roteiro com modelos Gemini Flash antes do fallback.
    private suspend fun generateWithGemini(prompt: String): Result<String> {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "SUBSTITUA_PELA_SUA_CHAVE") {
            return Result.failure(Exception("chave Gemini ausente"))
        }

        var lastError: Throwable? = null
        GEMINI_MODEL_NAMES.forEach { model ->
            val result = runCatching {
                val response = geminiApiService.generateContent(
                    model = model,
                    apiKey = apiKey,
                    request = GenerateContentRequest(contents = listOf(Content(parts = listOf(Part(text = prompt)))))
                )
                response.candidates
                    ?.flatMap { it.content?.parts.orEmpty() }
                    ?.mapNotNull { it.text }
                    ?.joinToString("\n")
                    ?.takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("resposta vazia")
            }
            if (result.isSuccess) return Result.success(result.getOrThrow())
            lastError = result.exceptionOrNull()
        }

        return Result.failure(Exception(lastError?.friendlyMessage("Gemini") ?: "falha no Gemini"))
    }

    // Executa a acao principal de generateWithOpenRouter.
    private suspend fun generateWithOpenRouter(prompt: String): Result<String> {
        val apiKey = BuildConfig.OPENROUTER_API_KEY
        if (apiKey.isBlank()) return Result.failure(Exception("chave OpenRouter ausente"))

        var lastError: Throwable? = null
        OPEN_ROUTER_FREE_MODELS.forEach { model ->
            val result = runCatching {
                val response = openRouterApiService.createChatCompletion(
                    authorization = "Bearer $apiKey",
                    referer = "https://vounarea.local",
                    title = "vounarea",
                    request = OpenRouterChatRequest(
                        model = model,
                        messages = listOf(
                            OpenRouterMessage(
                                role = "system",
                                content = "Voce responde sempre em portugues do Brasil, com detalhes praticos e sem encerrar bruscamente."
                            ),
                            OpenRouterMessage(role = "user", content = prompt)
                        )
                    )
                )
                response.choices
                    ?.firstOrNull()
                    ?.message
                    ?.content
                    ?.takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("resposta vazia")
            }
            if (result.isSuccess) return Result.success(result.getOrThrow())
            lastError = result.exceptionOrNull()
        }

        return Result.failure(Exception(lastError?.friendlyMessage("OpenRouter") ?: "falha no OpenRouter"))
    }

    private companion object {
        val GEMINI_MODEL_NAMES = listOf(
            "gemini-2.5-flash",
            "gemini-2.0-flash",
            "gemini-1.5-flash"
        )
        val OPEN_ROUTER_FREE_MODELS = listOf(
            "google/gemma-3-27b-it:free",
            "meta-llama/llama-3.3-70b-instruct:free",
            "deepseek/deepseek-chat-v3-0324:free",
            "qwen/qwen3-30b-a3b:free"
        )
    }
}

// Executa a acao principal de Result.
private fun Result<String>.mapError(provider: String): Result<String> =
    fold(
        onSuccess = { Result.success(it) },
        onFailure = { Result.failure(Exception(it.friendlyMessage(provider))) }
    )

// Executa a acao principal de Throwable.
private fun Throwable.friendlyMessage(provider: String): String =
    when (this) {
        is HttpException -> when (code()) {
            400 -> "$provider requisição inválida"
            401, 403 -> "$provider chave inválida ou sem permissão"
            404 -> "$provider modelo não encontrado"
            429 -> "$provider limite de uso atingido"
            else -> "$provider HTTP ${code()}"
        }
        is IOException -> "$provider sem conexão"
        else -> "$provider ${message ?: "erro desconhecido"}"
    }
