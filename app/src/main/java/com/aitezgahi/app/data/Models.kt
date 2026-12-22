package com.aitezgahi.app.data

enum class AppLang(val code: String, val label: String) {
    TR("tr", "TR"),
    EN("en", "EN"),
    RU("ru", "RU");

    companion object {
        fun fromCode(code: String?): AppLang =
            entries.firstOrNull { it.code == code } ?: TR
    }
}

enum class AiProvider(
    val id: String,
    val displayName: String,
    val defaultBaseUrl: String,
    val defaultModel: String,
    val requiresKey: Boolean,
    val suggestedModels: List<String>
) {
    BRIDGE(
        id = "bridge",
        displayName = "Köprü Modu / Bridge",
        defaultBaseUrl = "",
        defaultModel = "",
        requiresKey = false,
        suggestedModels = emptyList()
    ),
    GEMINI(
        id = "gemini",
        displayName = "Google Gemini API",
        defaultBaseUrl = "https://generativelanguage.googleapis.com",
        defaultModel = "gemini-3.5-flash-lite",
        requiresKey = true,
        suggestedModels = listOf(
            "gemini-3.5-flash-lite",
            "gemini-3.5-flash",
            "gemini-2.5-flash-lite",
            "gemini-2.5-pro"
        )
    ),
    OPENAI(
        id = "openai",
        displayName = "OpenAI API",
        defaultBaseUrl = "https://api.openai.com/v1",
        defaultModel = "gpt-4o-mini",
        requiresKey = true,
        suggestedModels = listOf("gpt-4o-mini", "gpt-4o", "gpt-4.1-mini")
    ),
    DEEPSEEK(
        id = "deepseek",
        displayName = "DeepSeek API",
        defaultBaseUrl = "https://api.deepseek.com/v1",
        defaultModel = "deepseek-chat",
        requiresKey = true,
        suggestedModels = listOf("deepseek-chat", "deepseek-reasoner")
    ),
    OPENROUTER(
        id = "openrouter",
        displayName = "OpenRouter API",
        defaultBaseUrl = "https://openrouter.ai/api/v1",
        defaultModel = "google/gemini-2.5-flash",
        requiresKey = true,
        suggestedModels = listOf(
            "google/gemini-2.5-flash",
            "openai/gpt-4o-mini",
            "deepseek/deepseek-chat"
        )
    ),
    ANTHROPIC(
        id = "anthropic",
        displayName = "Anthropic Claude API",
        defaultBaseUrl = "https://api.anthropic.com",
        defaultModel = "claude-3-5-haiku-latest",
        requiresKey = true,
        suggestedModels = listOf("claude-3-5-haiku-latest", "claude-3-7-sonnet-latest")
    ),
    LOCAL(
        id = "local",
        displayName = "Yerel / Local (Ollama, LM Studio)",
        defaultBaseUrl = "http://192.168.1.100:11434/v1",
        defaultModel = "llama3.2",
        requiresKey = false,
        suggestedModels = listOf("llama3.2", "qwen2.5:7b", "gemma2:9b")
    );

    companion object {
        fun fromId(id: String?): AiProvider =
            entries.firstOrNull { it.id == id } ?: BRIDGE
    }
}

data class EngineConfig(
    val provider: AiProvider = AiProvider.BRIDGE,
    val apiKey: String = "",
    val baseUrl: String = provider.defaultBaseUrl,
    val model: String = provider.defaultModel
) {
    fun isReadyForLiveApi(): Boolean {
        if (provider == AiProvider.BRIDGE) return false
        if (provider.requiresKey && apiKey.isBlank()) return false
        return baseUrl.isNotBlank() && model.isNotBlank()
    }
}

data class AiResponse(
    val text: String,
    val inputTokens: Int = 0,
    val outputTokens: Int = 0,
    val estimatedCostUsd: Double = 0.0,
    val elapsedMs: Long = 0L,
    val isEstimatedTokens: Boolean = false,
    val error: String? = null
)

data class EvalItem(
    val criterion: String,
    val score: Int,
    val note: String
)

data class EvalReport(
    val overallScore: Double,
    val verdict: String,
    val items: List<EvalItem>,
    val rawText: String,
    val judgeResponse: AiResponse
)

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
    val version: String,
    val modules: List<ModuleItem>,
    val glossary: List<GlossaryTerm>
)

data class UserProfileCard(
    val level: String,
    val learningStyle: String,
    val recommendedStartModule: Int,
    val interests: List<String>,
    val reasonTr: String,
    val source: String = "diagnostic"
)
