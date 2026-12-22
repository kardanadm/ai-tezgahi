package com.aitezgahi.app.network

import com.aitezgahi.app.data.AiProvider
import com.aitezgahi.app.data.AiResponse
import com.aitezgahi.app.data.EngineConfig
import com.aitezgahi.app.data.EvalReport
import com.aitezgahi.app.data.EvalScoreItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit
import kotlin.math.ceil

class AiEngineClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun testConnection(config: EngineConfig): AiResponse {
        return generateStreaming(
            config = config,
            systemPrompt = "Sadece tek cümle Türkçe cevap ver.",
            userPrompt = "Bağlantı testi: Beni duyuyorsan 'Motor hazır' yaz.",
            temperature = 0.1,
            maxTokens = 64,
            onChunk = {}
        )
    }

    suspend fun generateStreaming(
        config: EngineConfig,
        systemPrompt: String,
        userPrompt: String,
        temperature: Double = 0.7,
        maxTokens: Int = 700,
        onChunk: (String) -> Unit
    ): AiResponse = withContext(Dispatchers.IO) {
        if (!config.isReadyForLiveApi()) {
            return@withContext AiResponse(
                text = "",
                inputTokens = 0,
                outputTokens = 0,
                estimatedCostUsd = 0.0,
                elapsedMs = 0L,
                error = "Canlı motor ayarlı değil. 'Motorlar' sekmesinden API anahtarı gir veya Köprü Modunu kullan."
            )
        }

        val startMs = System.currentTimeMillis()
        try {
            when (config.provider) {
                AiProvider.GEMINI -> streamGemini(config, systemPrompt, userPrompt, temperature, maxTokens, startMs, onChunk)
                AiProvider.ANTHROPIC -> streamAnthropic(config, systemPrompt, userPrompt, temperature, maxTokens, startMs, onChunk)
                AiProvider.OPENAI, AiProvider.DEEPSEEK, AiProvider.OPENROUTER, AiProvider.LOCAL ->
                    streamOpenAiCompatible(config, systemPrompt, userPrompt, temperature, maxTokens, startMs, onChunk)
                AiProvider.BRIDGE -> AiResponse(
                    text = "",
                    inputTokens = 0,
                    outputTokens = 0,
                    estimatedCostUsd = 0.0,
                    elapsedMs = 0L,
                    error = "Köprü Modu seçili."
                )
            }
        } catch (e: Exception) {
            AiResponse(
                text = "",
                inputTokens = 0,
                outputTokens = 0,
                estimatedCostUsd = 0.0,
                elapsedMs = System.currentTimeMillis() - startMs,
                error = "Bağlantı hatası: ${e.localizedMessage ?: e.javaClass.simpleName}"
            )
        }
    }

    private fun streamOpenAiCompatible(
        config: EngineConfig,
        systemPrompt: String,
        userPrompt: String,
        temperature: Double,
        maxTokens: Int,
        startMs: Long,
        onChunk: (String) -> Unit
    ): AiResponse {
        val url = "${config.effectiveBaseUrl().trimEnd('/')}/chat/completions"
        val messages = JSONArray()
        if (systemPrompt.isNotBlank()) {
            messages.put(JSONObject().put("role", "system").put("content", systemPrompt))
        }
        messages.put(JSONObject().put("role", "user").put("content", userPrompt))

        val payload = JSONObject().apply {
            put("model", config.effectiveModel())
            put("messages", messages)
            put("temperature", temperature)
            put("max_tokens", maxTokens)
            put("stream", true)
            if (config.provider != AiProvider.LOCAL) {
                put("stream_options", JSONObject().put("include_usage", true))
            }
        }

        val reqBuilder = Request.Builder()
            .url(url)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .header("Content-Type", "application/json")

        if (config.apiKey.isNotBlank()) {
            reqBuilder.header("Authorization", "Bearer ${config.apiKey}")
        }
        if (config.provider == AiProvider.OPENROUTER) {
            reqBuilder.header("X-Title", "AI Tezgahi")
        }

        val fullText = StringBuilder()
        var promptTokens = 0
        var completionTokens = 0

        client.newCall(reqBuilder.build()).execute().use { resp ->
            if (!resp.isSuccessful) {
                val errBody = resp.body?.string()?.take(300) ?: ""
                return AiResponse("", 0, 0, 0.0, System.currentTimeMillis() - startMs, error = "HTTP ${resp.code}: $errBody")
            }
            val reader = BufferedReader(InputStreamReader(resp.body!!.byteStream()))
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                val trimmed = line!!.trim()
                if (!trimmed.startsWith("data:")) continue
                val data = trimmed.removePrefix("data:").trim()
                if (data == "[DONE]") break
                runCatching {
                    val obj = JSONObject(data)
                    val choices = obj.optJSONArray("choices")
                    if (choices != null && choices.length() > 0) {
                        val delta = choices.getJSONObject(0).optJSONObject("delta")
                        val content = delta?.optString("content", "") ?: ""
                        if (content.isNotEmpty()) {
                            fullText.append(content)
                            onChunk(fullText.toString())
                        }
                    }
                    val usage = obj.optJSONObject("usage")
                    if (usage != null) {
                        promptTokens = usage.optInt("prompt_tokens", promptTokens)
                        completionTokens = usage.optInt("completion_tokens", completionTokens)
                    }
                }
            }
        }

        return finalizeUsage(config.provider, systemPrompt + "\n" + userPrompt, fullText.toString(), promptTokens, completionTokens, startMs)
    }

    private fun streamGemini(
        config: EngineConfig,
        systemPrompt: String,
        userPrompt: String,
        temperature: Double,
        maxTokens: Int,
        startMs: Long,
        onChunk: (String) -> Unit
    ): AiResponse {
        val base = config.effectiveBaseUrl().trimEnd('/')
        val model = config.effectiveModel()
        val url = "$base/v1beta/models/$model:streamGenerateContent?alt=sse&key=${config.apiKey}"

        val payload = JSONObject().apply {
            if (systemPrompt.isNotBlank()) {
                put(
                    "systemInstruction",
                    JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt)))
                )
            }
            put(
                "contents",
                JSONArray().put(
                    JSONObject()
                        .put("role", "user")
                        .put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))
                )
            )
            put(
                "generationConfig",
                JSONObject()
                    .put("temperature", temperature)
                    .put("maxOutputTokens", maxTokens)
            )
        }

        val request = Request.Builder()
            .url(url)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .header("Content-Type", "application/json")
            .build()

        val fullText = StringBuilder()
        var promptTokens = 0
        var completionTokens = 0

        client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) {
                val errBody = resp.body?.string()?.take(300) ?: ""
                return AiResponse("", 0, 0, 0.0, System.currentTimeMillis() - startMs, error = "HTTP ${resp.code}: $errBody")
            }
            val reader = BufferedReader(InputStreamReader(resp.body!!.byteStream()))
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                val trimmed = line!!.trim()
                if (!trimmed.startsWith("data:")) continue
                val data = trimmed.removePrefix("data:").trim()
                runCatching {
                    val obj = JSONObject(data)
                    val candidates = obj.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val parts = candidates.getJSONObject(0)
                            .optJSONObject("content")
                            ?.optJSONArray("parts")
                        if (parts != null) {
                            for (i in 0 until parts.length()) {
                                val txt = parts.getJSONObject(i).optString("text", "")
                                if (txt.isNotEmpty()) {
                                    fullText.append(txt)
                                    onChunk(fullText.toString())
                                }
                            }
                        }
                    }
                    val usage = obj.optJSONObject("usageMetadata")
                    if (usage != null) {
                        promptTokens = usage.optInt("promptTokenCount", promptTokens)
                        completionTokens = usage.optInt("candidatesTokenCount", completionTokens)
                    }
                }
            }
        }

        return finalizeUsage(config.provider, systemPrompt + "\n" + userPrompt, fullText.toString(), promptTokens, completionTokens, startMs)
    }

    private fun streamAnthropic(
        config: EngineConfig,
        systemPrompt: String,
        userPrompt: String,
        temperature: Double,
        maxTokens: Int,
        startMs: Long,
        onChunk: (String) -> Unit
    ): AiResponse {
        val url = "${config.effectiveBaseUrl().trimEnd('/')}/v1/messages"
        val payload = JSONObject().apply {
            put("model", config.effectiveModel())
            put("max_tokens", maxTokens)
            put("temperature", temperature.coerceIn(0.0, 1.0))
            put("stream", true)
            if (systemPrompt.isNotBlank()) {
                put("system", systemPrompt)
            }
            put(
                "messages",
                JSONArray().put(JSONObject().put("role", "user").put("content", userPrompt))
            )
        }

        val request = Request.Builder()
            .url(url)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .header("x-api-key", config.apiKey)
            .header("anthropic-version", "2023-06-01")
            .header("content-type", "application/json")
            .build()

        val fullText = StringBuilder()
        var promptTokens = 0
        var completionTokens = 0

        client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) {
                val errBody = resp.body?.string()?.take(300) ?: ""
                return AiResponse("", 0, 0, 0.0, System.currentTimeMillis() - startMs, error = "HTTP ${resp.code}: $errBody")
            }
            val reader = BufferedReader(InputStreamReader(resp.body!!.byteStream()))
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                val trimmed = line!!.trim()
                if (!trimmed.startsWith("data:")) continue
                val data = trimmed.removePrefix("data:").trim()
                runCatching {
                    val obj = JSONObject(data)
                    when (obj.optString("type")) {
                        "message_start" -> {
                            promptTokens = obj.optJSONObject("message")
                                ?.optJSONObject("usage")
                                ?.optInt("input_tokens", promptTokens) ?: promptTokens
                        }
                        "content_block_delta" -> {
                            val txt = obj.optJSONObject("delta")?.optString("text", "") ?: ""
                            if (txt.isNotEmpty()) {
                                fullText.append(txt)
                                onChunk(fullText.toString())
                            }
                        }
                        "message_delta" -> {
                            completionTokens = obj.optJSONObject("usage")
                                ?.optInt("output_tokens", completionTokens) ?: completionTokens
                        }
                    }
                }
            }
        }

        return finalizeUsage(config.provider, systemPrompt + "\n" + userPrompt, fullText.toString(), promptTokens, completionTokens, startMs)
    }

    private fun finalizeUsage(
        provider: AiProvider,
        inputCombined: String,
        outputText: String,
        apiIn: Int,
        apiOut: Int,
        startMs: Long
    ): AiResponse {
        val estimated = apiIn == 0 && apiOut == 0
        val inTok = if (apiIn > 0) apiIn else estimateTurkishTokens(inputCombined)
        val outTok = if (apiOut > 0) apiOut else estimateTurkishTokens(outputText)
        val cost = (inTok / 1_000_000.0) * provider.inputPricePer1M +
            (outTok / 1_000_000.0) * provider.outputPricePer1M
        return AiResponse(
            text = outputText.trim(),
            inputTokens = inTok,
            outputTokens = outTok,
            estimatedCostUsd = cost,
            elapsedMs = System.currentTimeMillis() - startMs,
            isEstimatedTokens = estimated
        )
    }

    companion object {
        fun estimateTurkishTokens(text: String): Int {
            if (text.isBlank()) return 0
            return ceil(text.length / 3.2).toInt().coerceAtLeast(1)
        }

        fun buildJudgePrompt(
            originalQuestion: String,
            modelAnswer: String,
            criteria: List<String>
        ): String {
            val rulesText = criteria.mapIndexed { idx, c -> "${idx + 1}. $c" }.joinToString("\n")
            return """
Sen tarafsız bir Değerlendirme Hakemisin ("LLM-as-a-Judge").
Aşağıdaki KULLANICI SORUSU ile ADAY CEVABI, verilen KRİTERLERE göre 1 ile 5 arasında acımasızca ve somut gerekçeyle puanla.

KULLANICI SORUSU:
$originalQuestion

ADAY CEVAP:
$modelAnswer

KRİTERLER:
$rulesText

Ek açıklama veya kod bloğu işareti eklemeden sadece aşağıdaki JSON yapısında cevap ver:
{
  "genel_karar": "Tek cümlelik net özet karar",
  "puanlar": [
    { "kriter": "Kriter adı", "puan": 4, "not": "Kısa ve somut gerekçe" }
  ]
}
            """.trimIndent()
        }

        fun parseEvalReport(judgeResponse: AiResponse): EvalReport {
            val raw = judgeResponse.text
            val parsed = runCatching {
                val start = raw.indexOf('{')
                val end = raw.lastIndexOf('}')
                val obj = JSONObject(raw.substring(start, end + 1))
                val verdict = obj.optString("genel_karar", "Değerlendirme tamamlandı.")
                val arr = obj.optJSONArray("puanlar") ?: JSONArray()
                val items = mutableListOf<EvalScoreItem>()
                for (i in 0 until arr.length()) {
                    val it = arr.getJSONObject(i)
                    items.add(
                        EvalScoreItem(
                            criterion = it.optString("kriter", "Kriter ${i + 1}"),
                            score = it.optInt("puan", 3).coerceIn(1, 5),
                            note = it.optString("not", "")
                        )
                    )
                }
                val avg = if (items.isNotEmpty()) items.map { it.score }.average() else 0.0
                EvalReport(avg, verdict, items, raw, judgeResponse)
            }
            return parsed.getOrElse {
                EvalReport(
                    overallScore = 0.0,
                    verdict = "Hakem çıktısı yapısal JSON dönmedi; ham değerlendirme aşağıda.",
                    items = emptyList(),
                    rawText = raw,
                    judgeResponse = judgeResponse
                )
            }
        }
    }
}
