package com.aitezgahi.app.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import org.json.JSONArray
import org.json.JSONObject

class AppRepository(private val context: Context) {

    private val securePrefs: SharedPreferences by lazy {
        try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                "ai_tezgahi_secure_prefs",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (_: Exception) {
            context.getSharedPreferences("ai_tezgahi_fallback_prefs", Context.MODE_PRIVATE)
        }
    }

    fun loadCurriculum(): CurriculumData {
        val raw = context.assets.open("curriculum_tr.json").bufferedReader().use { it.readText() }
        val root = JSONObject(raw)

        val modules = mutableListOf<ModuleItem>()
        val modArray = root.getJSONArray("modules")
        for (i in 0 until modArray.length()) {
            val obj = modArray.getJSONObject(i)
            modules.add(
                ModuleItem(
                    id = obj.getInt("id"),
                    titleTr = obj.getString("titleTr"),
                    termEn = obj.getString("termEn"),
                    shortDesc = obj.getString("shortDesc"),
                    level = obj.getString("level"),
                    available = obj.optBoolean("available", false)
                )
            )
        }

        val glossary = mutableListOf<GlossaryTerm>()
        val glossArray = root.getJSONArray("glossary")
        for (i in 0 until glossArray.length()) {
            val obj = glossArray.getJSONObject(i)
            glossary.add(
                GlossaryTerm(
                    id = obj.getString("id"),
                    titleTr = obj.getString("titleTr"),
                    termEn = obj.getString("termEn"),
                    summary = obj.getString("summary"),
                    example = obj.getString("example"),
                    linkedModuleId = obj.optInt("linkedModuleId", 1)
                )
            )
        }
        return CurriculumData(modules = modules, glossary = glossary)
    }

    fun loadEngineConfig(): EngineConfig {
        val provider = AiProvider.fromId(securePrefs.getString("active_provider", AiProvider.BRIDGE.id))
        return loadConfigForProvider(provider)
    }

    fun loadConfigForProvider(provider: AiProvider): EngineConfig {
        val p = provider.id
        return EngineConfig(
            provider = provider,
            apiKey = securePrefs.getString("key_$p", "") ?: "",
            baseUrl = securePrefs.getString("url_$p", provider.defaultBaseUrl) ?: provider.defaultBaseUrl,
            model = securePrefs.getString("model_$p", provider.defaultModel) ?: provider.defaultModel
        )
    }

    fun saveEngineConfig(config: EngineConfig) {
        val p = config.provider.id
        securePrefs.edit()
            .putString("active_provider", p)
            .putString("key_$p", config.apiKey.trim())
            .putString("url_$p", config.baseUrl.trim())
            .putString("model_$p", config.model.trim())
            .apply()
    }

    fun saveProfileCard(card: UserProfileCard) {
        val obj = JSONObject().apply {
            put("seviye", card.level)
            put("ogrenme_tarzi", card.learningStyle)
            put("onerilen_baslangic", card.recommendedStartModule)
            put("ilgi_alanlari", JSONArray(card.interests))
            put("gerekce", card.reasonTr)
            put("kaynak", card.source)
        }
        securePrefs.edit().putString("user_profile_card", obj.toString()).apply()
    }

    fun loadProfileCard(): UserProfileCard? {
        val raw = securePrefs.getString("user_profile_card", null) ?: return null
        return parseProfileCardJson(raw, defaultSource = "saved").getOrNull()
    }

    fun clearProfileCard() {
        securePrefs.edit().remove("user_profile_card").apply()
    }

    fun buildDiagnosticPrompt(): String = """
Geçmiş sohbetlerimizden yapay zekâ kullanım seviyemi, öğrenme tarzımı ve genel ilgi alanlarımı biliyorsun.
"AI Tezgâhı" adlı uygulamada şu 9 uygulamalı laboratuvar var:
1: Kaputun Altı (Next-Token Prediction & Temperature)
2: Doğru İstem ve Karşılaştırma (Prompt Engineering)
3: Hafıza Sınırı ve Bağlam Çürümesi (Context Window & Context Rot)
4: Kaynak Yönetimi (Grounding & RAG)
5: Derin Araştırma ve Kanıt Avı (Deep Research)
6: İş Yapan Ajanlar (Agentic Workflows)
7: Kodlama ve Kontrol Sende (Coding Agents)
8: Hakem ve Maliyet (Evals, Tokens & API Cost)
9: Zihni Keskin Tutmak (Staying Sharp)

Adımı, yaşımı, adresimi veya özel hayatıma dair HİÇBİR kişisel bilgi yazmadan; sadece bu uygulamanın beni doğru yerden başlatması ve deney örneklerini ilgi alanlarıma uyarlaması için ek açıklama yazmadan sadece aşağıdaki JSON nesnesini üret:

{
  "seviye": "baslangic | orta | ileri",
  "ogrenme_tarzi": "uygulamali | gorsel | adim_adim",
  "onerilen_baslangic": 1,
  "ilgi_alanlari": ["genel tema 1", "genel tema 2", "genel tema 3"],
  "gerekce": "Bu modülden başlamamın 1-2 cümlelik nedeni."
}
    """.trimIndent()

    fun parseProfileCardJson(input: String, defaultSource: String = "ai_bridge"): Result<UserProfileCard> {
        return runCatching {
            val start = input.indexOf('{')
            val end = input.lastIndexOf('}')
            if (start == -1 || end == -1 || end <= start) {
                error("Geçerli bir JSON Tanı Kartı bulunamadı. Süslü parantez { ... } içeren kısmı yapıştır.")
            }
            val cleanJson = input.substring(start, end + 1)
            val obj = JSONObject(cleanJson)

            val mod = obj.optInt("onerilen_baslangic", 1).coerceIn(1, 9)
            val interests = mutableListOf<String>()
            val arr = obj.optJSONArray("ilgi_alanlari")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val item = arr.optString(i).trim()
                    if (item.isNotEmpty()) interests.add(item)
                }
            }

            UserProfileCard(
                level = obj.optString("seviye", "orta").trim(),
                learningStyle = obj.optString("ogrenme_tarzi", "uygulamali").trim(),
                recommendedStartModule = mod,
                interests = interests.take(5),
                reasonTr = obj.optString("gerekce", "").trim(),
                source = obj.optString("kaynak", defaultSource)
            )
        }
    }
}
