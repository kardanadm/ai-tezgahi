package com.aitezgahi.app.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import org.json.JSONArray
import org.json.JSONObject

class AppRepository(private val context: Context) {

    private val prefs: SharedPreferences by lazy {
        try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                "ai_tezgahi_vault",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (_: Exception) {
            context.getSharedPreferences("ai_tezgahi_fallback", Context.MODE_PRIVATE)
        }
    }

    fun loadLanguage(): AppLang = AppLang.fromCode(prefs.getString("app_lang", "tr"))

    fun saveLanguage(lang: AppLang) {
        prefs.edit().putString("app_lang", lang.code).apply()
    }

    fun loadCurriculum(lang: AppLang = loadLanguage()): CurriculumData {
        val fileName = "curriculum_${lang.code}.json"
        val raw = try {
            context.assets.open(fileName).bufferedReader().use { it.readText() }
        } catch (_: Exception) {
            context.assets.open("curriculum_tr.json").bufferedReader().use { it.readText() }
        }
        val root = JSONObject(raw)
        val modArr = root.getJSONArray("modules")
        val modules = buildList {
            for (i in 0 until modArr.length()) {
                val o = modArr.getJSONObject(i)
                add(
                    ModuleItem(
                        id = o.getInt("id"),
                        titleTr = o.getString("titleTr"),
                        termEn = o.getString("termEn"),
                        shortDesc = o.getString("shortDesc"),
                        level = o.getString("level"),
                        available = o.optBoolean("available", false)
                    )
                )
            }
        }
        val glossArr = root.getJSONArray("glossary")
        val glossary = buildList {
            for (i in 0 until glossArr.length()) {
                val o = glossArr.getJSONObject(i)
                add(
                    GlossaryTerm(
                        id = o.getString("id"),
                        titleTr = o.getString("titleTr"),
                        termEn = o.getString("termEn"),
                        summary = o.getString("summary"),
                        example = o.getString("example"),
                        linkedModuleId = o.optInt("linkedModuleId", 1)
                    )
                )
            }
        }
        return CurriculumData(
            version = root.optString("version", "0.2"),
            modules = modules,
            glossary = glossary
        )
    }

    fun loadEngineConfig(): EngineConfig {
        val provider = AiProvider.fromId(prefs.getString("active_provider", AiProvider.BRIDGE.id))
        return loadConfigForProvider(provider)
    }

    fun loadConfigForProvider(provider: AiProvider): EngineConfig {
        val key = prefs.getString("key_${provider.id}", "") ?: ""
        val url = prefs.getString("url_${provider.id}", provider.defaultBaseUrl) ?: provider.defaultBaseUrl
        val model = prefs.getString("model_${provider.id}", provider.defaultModel) ?: provider.defaultModel
        return EngineConfig(
            provider = provider,
            apiKey = key,
            baseUrl = url.ifBlank { provider.defaultBaseUrl },
            model = model.ifBlank { provider.defaultModel }
        )
    }

    fun saveEngineConfig(config: EngineConfig) {
        prefs.edit()
            .putString("active_provider", config.provider.id)
            .putString("key_${config.provider.id}", config.apiKey)
            .putString("url_${config.provider.id}", config.baseUrl)
            .putString("model_${config.provider.id}", config.model)
            .apply()
    }

    fun loadProfileCard(): UserProfileCard? {
        val raw = prefs.getString("profile_card_json", null) ?: return null
        return parseProfileCardJson(raw).getOrNull()
    }

    fun saveProfileCard(card: UserProfileCard) {
        val obj = JSONObject().apply {
            put("level", card.level)
            put("learning_style", card.learningStyle)
            put("recommended_start_module", card.recommendedStartModule)
            put("interests", JSONArray(card.interests))
            put("reason_tr", card.reasonTr)
            put("source", card.source)
        }
        prefs.edit().putString("profile_card_json", obj.toString()).apply()
    }

    fun clearProfileCard() {
        prefs.edit().remove("profile_card_json").apply()
    }

    fun buildDiagnosticPrompt(lang: AppLang = loadLanguage()): String = when (lang) {
        AppLang.TR -> """
Beni tanıdığın kadarıyla, gizli kişisel bilgi (ad, adres, sağlık, finans vb.) EKLEMEDEN yalnızca aşağıdaki JSON formatında kısa bir öğrenme tanı kartı üret. Başka açıklama yazma:
{
  "level": "baslangic | orta | ileri",
  "learning_style": "uygulamali | gorsel | analitik",
  "recommended_start_module": 1,
  "interests": ["ilgi1", "ilgi2"],
  "reason_tr": "Neden bu modülden başlanmalı (1 cümle)"
}
Modül listesi: 1=Kaputun Altı, 2=Prompt, 3=Bağlam Çürümesi, 4=RAG, 5=Derin Araştırma, 6=Ajanlar, 7=Kodlama, 8=Hakem & Maliyet (Evals), 9=Özel Sistemler.
        """.trimIndent()
        AppLang.EN -> """
Based on what you know about me, generate a short privacy-safe learning diagnostic card WITHOUT any personal info (name, address, health, finances). Output ONLY valid JSON:
{
  "level": "beginner | intermediate | advanced",
  "learning_style": "hands-on | visual | analytical",
  "recommended_start_module": 1,
  "interests": ["topic1", "topic2"],
  "reason_tr": "Why start from this module (1 sentence)"
}
Modules: 1=Under the Hood, 2=Prompting, 3=Context Rot, 4=RAG, 5=Deep Research, 6=Agents, 7=Coding, 8=Judge & Cost (Evals), 9=Custom Systems.
        """.trimIndent()
        AppLang.RU -> """
На основе того, что ты знаешь обо мне, создай краткую диагностическую карточку обучения БЕЗ личных данных (имя, адрес, здоровье, финансы). Выведи ТОЛЬКО валидный JSON:
{
  "level": "начальный | средний | продвинутый",
  "learning_style": "практический | визуальный | аналитический",
  "recommended_start_module": 1,
  "interests": ["тема1", "тема2"],
  "reason_tr": "Почему стоит начать с этого модуля (1 предложение)"
}
Модули: 1=Под капотом, 2=Промптинг, 3=Деградация контекста, 4=RAG, 5=Глубокое исследование, 6=Агенты, 7=Код, 8=Судья и стоимость (Evals), 9=Свои системы.
        """.trimIndent()
    }

    fun parseProfileCardJson(raw: String): Result<UserProfileCard> {
        return try {
            val start = raw.indexOf('{')
            val end = raw.lastIndexOf('}')
            if (start == -1 || end <= start) {
                return Result.failure(IllegalArgumentException("JSON bloğu ({ ... }) bulunamadı."))
            }
            val obj = JSONObject(raw.substring(start, end + 1))
            val interests = buildList {
                val arr = obj.optJSONArray("interests")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val s = arr.optString(i).trim()
                        if (s.isNotBlank()) add(s)
                    }
                }
            }
            val rec = obj.optInt("recommended_start_module", 1).coerceIn(1, 9)
            val reason = obj.optString("reason_tr").ifBlank { obj.optString("reason", "") }
            Result.success(
                UserProfileCard(
                    level = obj.optString("level", "orta"),
                    learningStyle = obj.optString("learning_style", "uygulamali"),
                    recommendedStartModule = rec,
                    interests = interests,
                    reasonTr = reason,
                    source = obj.optString("source", "diagnostic")
                )
            )
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("JSON okunamadı: ${e.message}"))
        }
    }
}
