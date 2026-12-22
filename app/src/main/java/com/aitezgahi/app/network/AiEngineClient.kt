package com.aitezgahi.app.network

import com.aitezgahi.app.data.AiProvider
import com.aitezgahi.app.data.AiResponse
import com.aitezgahi.app.data.AppLang
import com.aitezgahi.app.data.EngineConfig
import com.aitezgahi.app.data.EvalItem
import com.aitezgahi.app.data.EvalReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.util.concurrent.TimeUnit

class AiEngineClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    suspend fun testConnection(config: EngineConfig): AiResponse {
        return generateStreaming(
            config = config,
            systemPrompt = "Kısa cevap ver.",
            userPrompt = "Sadece 'Motor hazır.' yaz.",
            temperature = 0.0,
            maxTokens = 30
        ) {}
    }

    suspend fun fetchAvailableModels(config: EngineConfig): Result<List<String>> =
        withContext(Dispatchers.IO) {
            try {
                val base = config.baseUrl.trimEnd('/')
                val reqBuilder = Request.Builder().get()
                when (config.provider) {
                    AiProvider.GEMINI -> {
                        if (config.apiKey.isBlank()) {
                            return@withContext Result.failure(IllegalArgumentException("API anahtarı boş."))
                        }
                        reqBuilder.url("$base/v1beta/models?key=${config.apiKey}")
                    }
                    AiProvider.OPENAI, AiProvider.DEEPSEEK, AiProvider.OPENROUTER, AiProvider.LOCAL -> {
                        reqBuilder.url("$base/models")
                        if (config.apiKey.isNotBlank()) {
                            reqBuilder.addHeader("Authorization", "Bearer ${config.apiKey}")
                        }
                    }
                    else -> {
                        return@withContext Result.success(config.provider.suggestedModels)
                    }
                }

                client.newCall(reqBuilder.build()).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        return@withContext Result.failure(IllegalStateException("HTTP ${resp.code}: ${body.take(200)}"))
                    }
                    val root = JSONObject(body)
                    val list = mutableListOf<String>()
                    if (config.provider == AiProvider.GEMINI) {
                        val arr = root.optJSONArray("models") ?: JSONArray()
                        for (i in 0 until arr.length()) {
                            val m = arr.getJSONObject(i)
                            val methods = m.optJSONArray("supportedGenerationMethods")?.toString().orEmpty()
                            val name = m.optString("name").removePrefix("models/")
                            if (methods.contains("generateContent") && name.contains("gemini") && !name.contains("embedding")) {
                                list.add(name)
                            }
                        }
                    } else {
                        val arr = root.optJSONArray("data") ?: JSONArray()
                        for (i in 0 until arr.length()) {
                            val id = arr.getJSONObject(i).optString("id")
                            if (id.isNotBlank()) list.add(id)
                        }
                    }
                    val distinct = list.distinct().take(25)
                    Result.success(if (distinct.isEmpty()) config.provider.suggestedModels else distinct)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun generateStreaming(
        config: EngineConfig,
        systemPrompt: String,
        userPrompt: String,
        temperature: Double,
        maxTokens: Int,
        onChunk: (String) -> Unit
    ): AiResponse = withContext(Dispatchers.IO) {
        val startMs = System.currentTimeMillis()
        try {
            when (config.provider) {
                AiProvider.GEMINI -> callGemini(config, systemPrompt, userPrompt, temperature, maxTokens, startMs, onChunk)
                AiProvider.ANTHROPIC -> callAnthropic(config, systemPrompt, userPrompt, temperature, maxTokens, startMs, onChunk)
                AiProvider.BRIDGE -> AiResponse(text = "", error = "Köprü Modu seçili.")
                else -> callOpenAiCompatible(config, systemPrompt, userPrompt, temperature, maxTokens, startMs, onChunk)
            }
        } catch (e: Exception) {
            AiResponse(
                text = "",
                elapsedMs = System.currentTimeMillis() - startMs,
                error = e.message ?: "Bilinmeyen bağlantı hatası"
            )
        }
    }

    private fun callGemini(
        config: EngineConfig,
        systemPrompt: String,
        userPrompt: String,
        temperature: Double,
        maxTokens: Int,
        startMs: Long,
        onChunk: (String) -> Unit
    ): AiResponse {
        val base = config.baseUrl.trimEnd('/')
        val url = "$base/v1beta/models/${config.model}:streamGenerateContent?alt=sse&key=${config.apiKey}"

        val payload = JSONObject().apply {
            if (systemPrompt.isNotBlank()) {
                put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt))))
            }
            put("contents", JSONArray().put(
                JSONObject().put("role", "user").put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))
            ))
            put("generationConfig", JSONObject().apply {
                put("temperature", temperature)
                put("maxOutputTokens", maxTokens)
            })
        }

        val req = Request.Builder().url(url).post(payload.toString().toRequestBody(jsonMedia)).build()
        val sb = StringBuilder()
        var inTok = 0
        var outTok = 0

        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                val errBody = resp.body?.string().orEmpty()
                return AiResponse("", elapsedMs = System.currentTimeMillis() - startMs, error = "HTTP ${resp.code}: ${errBody.take(400)}")
            }
            val reader = BufferedReader(resp.body!!.charStream())
            reader.forEachLine { line ->
                if (line.startsWith("data:")) {
                    val data = line.removePrefix("data:").trim()
                    if (data.isNotBlank() && data != "[DONE]") {
                        try {
                            val obj = JSONObject(data)
                            val cands = obj.optJSONArray("candidates")
                            if (cands != null && cands.length() > 0) {
                                val parts = cands.getJSONObject(0).optJSONObject("content")?.optJSONArray("parts")
                                if (parts != null) {
                                    for (i in 0 until parts.length()) {
                                        val t = parts.getJSONObject(i).optString("text")
                                        if (t.isNotEmpty()) {
                                            sb.append(t)
                                            onChunk(sb.toString())
                                        }
                                    }
                                }
                            }
                            obj.optJSONObject("usageMetadata")?.let { u ->
                                val p = u.optInt("promptTokenCount", 0)
                                val c = u.optInt("candidatesTokenCount", 0)
                                if (p > 0) inTok = p
                                if (c > 0) outTok = c
                            }
                        } catch (_: Exception) { }
                    }
                }
            }
        }
        val text = sb.toString().trim()
        val est = inTok == 0 && outTok == 0
        if (est) {
            inTok = estimateTurkishTokens(systemPrompt + "\n" + userPrompt)
            outTok = estimateTurkishTokens(text)
        }
        return AiResponse(
            text = text,
            inputTokens = inTok,
            outputTokens = outTok,
            estimatedCostUsd = estimateCost(config.provider, inTok, outTok),
            elapsedMs = System.currentTimeMillis() - startMs,
            isEstimatedTokens = est
        )
    }

    private fun callOpenAiCompatible(
        config: EngineConfig,
        systemPrompt: String,
        userPrompt: String,
        temperature: Double,
        maxTokens: Int,
        startMs: Long,
        onChunk: (String) -> Unit
    ): AiResponse {
        val base = config.baseUrl.trimEnd('/')
        val url = "$base/chat/completions"
        val msgs = JSONArray().apply {
            if (systemPrompt.isNotBlank()) put(JSONObject().put("role", "system").put("content", systemPrompt))
            put(JSONObject().put("role", "user").put("content", userPrompt))
        }
        val payload = JSONObject().apply {
            put("model", config.model)
            put("messages", msgs)
            put("temperature", temperature)
            put("max_tokens", maxTokens)
            put("stream", true)
        }
        val reqBuilder = Request.Builder().url(url).post(payload.toString().toRequestBody(jsonMedia))
        if (config.apiKey.isNotBlank()) reqBuilder.addHeader("Authorization", "Bearer ${config.apiKey}")

        val sb = StringBuilder()
        var inTok = 0
        var outTok = 0

        client.newCall(reqBuilder.build()).execute().use { resp ->
            if (!resp.isSuccessful) {
                val errBody = resp.body?.string().orEmpty()
                return AiResponse("", elapsedMs = System.currentTimeMillis() - startMs, error = "HTTP ${resp.code}: ${errBody.take(400)}")
            }
            val reader = BufferedReader(resp.body!!.charStream())
            reader.forEachLine { line ->
                if (line.startsWith("data:")) {
                    val data = line.removePrefix("data:").trim()
                    if (data.isNotBlank() && data != "[DONE]") {
                        try {
                            val obj = JSONObject(data)
                            val choices = obj.optJSONArray("choices")
                            if (choices != null && choices.length() > 0) {
                                val delta = choices.getJSONObject(0).optJSONObject("delta")?.optString("content").orEmpty()
                                if (delta.isNotEmpty()) {
                                    sb.append(delta)
                                    onChunk(sb.toString())
                                }
                            }
                            obj.optJSONObject("usage")?.let { u ->
                                inTok = u.optInt("prompt_tokens", inTok)
                                outTok = u.optInt("completion_tokens", outTok)
                            }
                        } catch (_: Exception) { }
                    }
                }
            }
        }
        val text = sb.toString().trim()
        val est = inTok == 0 && outTok == 0
        if (est) {
            inTok = estimateTurkishTokens(systemPrompt + "\n" + userPrompt)
            outTok = estimateTurkishTokens(text)
        }
        return AiResponse(
            text = text,
            inputTokens = inTok,
            outputTokens = outTok,
            estimatedCostUsd = estimateCost(config.provider, inTok, outTok),
            elapsedMs = System.currentTimeMillis() - startMs,
            isEstimatedTokens = est
        )
    }

    private fun callAnthropic(
        config: EngineConfig,
        systemPrompt: String,
        userPrompt: String,
        temperature: Double,
        maxTokens: Int,
        startMs: Long,
        onChunk: (String) -> Unit
    ): AiResponse {
        val base = config.baseUrl.trimEnd('/')
        val url = "$base/v1/messages"
        val payload = JSONObject().apply {
            put("model", config.model)
            put("max_tokens", maxTokens)
            put("temperature", temperature)
            if (systemPrompt.isNotBlank()) put("system", systemPrompt)
            put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", userPrompt)))
        }
        val req = Request.Builder()
            .url(url)
            .addHeader("x-api-key", config.apiKey)
            .addHeader("anthropic-version", "2023-06-01")
            .post(payload.toString().toRequestBody(jsonMedia))
            .build()

        client.newCall(req).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                return AiResponse("", elapsedMs = System.currentTimeMillis() - startMs, error = "HTTP ${resp.code}: ${body.take(400)}")
            }
            val obj = JSONObject(body)
            val contentArr = obj.optJSONArray("content")
            val text = if (contentArr != null && contentArr.length() > 0) contentArr.getJSONObject(0).optString("text") else ""
            onChunk(text)
            val usage = obj.optJSONObject("usage")
            val inTok = usage?.optInt("input_tokens", 0) ?: estimateTurkishTokens(systemPrompt + userPrompt)
            val outTok = usage?.optInt("output_tokens", 0) ?: estimateTurkishTokens(text)
            return AiResponse(
                text = text.trim(),
                inputTokens = inTok,
                outputTokens = outTok,
                estimatedCostUsd = estimateCost(config.provider, inTok, outTok),
                elapsedMs = System.currentTimeMillis() - startMs,
                isEstimatedTokens = usage == null
            )
        }
    }

    private fun estimateCost(provider: AiProvider, inTok: Int, outTok: Int): Double {
        val (inPer1M, outPer1M) = when (provider) {
            AiProvider.GEMINI -> 0.15 to 0.60
            AiProvider.OPENAI -> 0.15 to 0.60
            AiProvider.DEEPSEEK -> 0.27 to 1.10
            AiProvider.OPENROUTER -> 0.25 to 0.80
            AiProvider.ANTHROPIC -> 0.80 to 4.00
            else -> 0.0 to 0.0
        }
        return (inTok / 1_000_000.0) * inPer1M + (outTok / 1_000_000.0) * outPer1M
    }

    companion object {
        fun estimateTurkishTokens(text: String): Int {
            if (text.isBlank()) return 0
            return (text.length / 3.2).toInt().coerceAtLeast(1)
        }

        fun buildJudgePrompt(
            originalQuestion: String,
            modelAnswer: String,
            criteria: List<String>,
            lang: AppLang = AppLang.TR
        ): String {
            val critList = criteria.mapIndexed { i, c -> "${i + 1}. $c" }.joinToString("\n")
            val langName = when (lang) {
                AppLang.TR -> "Turkish"
                AppLang.EN -> "English"
                AppLang.RU -> "Russian"
            }
            return """
You are an objective evaluation judge. Score the candidate answer from 1 to 5 for each criterion.
Write "verdict" and each "note" strictly in $langName. Return ONLY valid JSON with no extra text:
{
  "overall_score": 4.0,
  "verdict": "1 sentence summary in $langName",
  "items": [
    {"criterion": "criterion name", "score": 4, "note": "short reason in $langName"}
  ]
}

QUESTION:
$originalQuestion

CANDIDATE ANSWER:
$modelAnswer

CRITERIA:
$critList
            """.trimIndent()
        }

        fun parseEvalReport(judgeResponse: AiResponse): EvalReport {
            val raw = judgeResponse.text
            return try {
                val start = raw.indexOf('{')
                val end = raw.lastIndexOf('}')
                val obj = JSONObject(raw.substring(start, end + 1))
                val arr = obj.optJSONArray("items") ?: JSONArray()
                val items = buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            EvalItem(
                                criterion = o.optString("criterion"),
                                score = o.optInt("score", 3).coerceIn(1, 5),
                                note = o.optString("note")
                            )
                        )
                    }
                }
                val overall = obj.optDouble("overall_score", if (items.isNotEmpty()) items.map { it.score }.average() else 0.0)
                EvalReport(
                    overallScore = overall,
                    verdict = obj.optString("verdict", ""),
                    items = items,
                    rawText = raw,
                    judgeResponse = judgeResponse
                )
            } catch (_: Exception) {
                EvalReport(
                    overallScore = 0.0,
                    verdict = "JSON ayrıştırılamadı / Raw judge output",
                    items = emptyList(),
                    rawText = raw,
                    judgeResponse = judgeResponse
                )
            }
        }
    }
}
