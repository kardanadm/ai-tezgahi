package com.aitezgahi.app.data

enum class AiProvider(
    val id: String,
    val displayName: String,
    val defaultBaseUrl: String,
    val defaultModel: String,
    val requiresKey: Boolean,
    val inputPricePer1M: Double,
    val outputPricePer1M: Double
) {
    BRIDGE(
        id = "bridge",
        displayName = "Köprü Modu (Anahtarsız / Kopyala-Yapıştır)",
        defaultBaseUrl = "",
        defaultModel = "manual",
        requiresKey = false,
        inputPricePer1M = 0.0,
        outputPricePer1M = 0.0
    ),
    GEMINI(
        id = "gemini",
        displayName = "Google Gemini API",
        defaultBaseUrl = "https://generativelanguage.googleapis.com",
        defaultModel = "gemini-2.5-flash",
        requiresKey = true,
        inputPricePer1M = 0.15,
        outputPricePer1M = 0.60
    ),
    OPENAI(
        id = "openai",
        displayName = "OpenAI (GPT) API",
        defaultBaseUrl = "https://api.openai.com/v1",
        defaultModel = "gpt-4o-mini",
        requiresKey = true,
        inputPricePer1M = 0.15,
        outputPricePer1M = 0.60
    ),
    DEEPSEEK(
        id = "deepseek",
        displayName = "DeepSeek API",
        defaultBaseUrl = "https://api.deepseek.com/v1",
        defaultModel = "deepseek-chat",
        requiresKey = true,
        inputPricePer1M = 0.27,
        outputPricePer1M = 1.10
    ),
    OPENROUTER(
        id = "openrouter",
        displayName = "OpenRouter (Çoklu Model)",
        defaultBaseUrl = "https://openrouter.ai/api/v1",
        defaultModel = "google/gemini-2.5-flash",
        requiresKey = true,
        inputPricePer1M = 0.20,
        outputPricePer1M = 0.60
    ),
    ANTHROPIC(
        id = "anthropic",
        displayName = "Anthropic (Claude) API",
        defaultBaseUrl = "https://api.anthropic.com",
        defaultModel = "claude-3-5-haiku-latest",
        requiresKey = true,
        inputPricePer1M = 0.80,
        outputPricePer1M = 4.00
    ),
    LOCAL(
        id = "local",
        displayName = "Yerel Motor (Ollama / LM Studio)",
        defaultBaseUrl = "http://192.168.1.10:11434/v1",
        defaultModel = "llama3.2",
        requiresKey = false,
        inputPricePer1M = 0.0,
        outputPricePer1M = 0.0
    );

    companion object {
        fun fromId(id: String?): AiProvider =
            entries.firstOrNull { it.id == id } ?: BRIDGE
    }
}

data class EngineConfig(
    val provider: AiProvider = AiProvider.BRIDGE,
    val apiKey: String = "",
    val baseUrl: String = "",
    val model: String = ""
) {
    fun effectiveBaseUrl(): String =
        baseUrl.ifBlank { provider.defaultBaseUrl }

    fun effectiveModel(): String =
        model.ifBlank { provider.defaultModel }

    fun isReadyForLiveApi(): Boolean {
        if (provider == AiProvider.BRIDGE) return false
        if (provider.requiresKey && apiKey.isBlank()) return false
        return effectiveBaseUrl().isNotBlank() && effectiveModel().isNotBlank()
    }
}

data class ModuleItem(
    val id: Int,
    val titleTr: String,
    val termEn: String,
    val shortDesc: String,
    val level: String,
    val available: Boolean
)

data class GlossaryTerm(
    val id: String,
    val titleTr: String,
    val termEn: String,
    val summary: String,
    val example: String,
    val linkedModuleId: Int
)

data class CurriculumData(
    val modules: List<ModuleItem>,
    val glossary: List<GlossaryTerm>
)

data class UserProfileCard(
    val level: String = "orta",
    val learningStyle: String = "uygulamali",
    val recommendedStartModule: Int = 1,
    val interests: List<String> = emptyList(),
    val reasonTr: String = "",
    val source: String = "manual"
)

data class AiResponse(
    val text: String,
    val inputTokens: Int,
    val outputTokens: Int,
    val estimatedCostUsd: Double,
    val elapsedMs: Long,
    val isEstimatedTokens: Boolean = false,
    val error: String? = null
)

data class EvalScoreItem(
    val criterion: String,
    val score: Int,
    val note: String
)

data class EvalReport(
    val overallScore: Double,
    val verdict: String,
    val items: List<EvalScoreItem>,
    val rawText: String,
    val judgeResponse: AiResponse
)
