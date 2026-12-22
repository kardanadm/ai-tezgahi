package com.aitezgahi.app.data

import android.content.Context
import org.json.JSONObject

object DeepLessonLoader {
    private val cache = mutableMapOf<String, JSONObject>()

    fun getDeepDive(context: Context, lang: AppLang, lessonTitle: String, sectionIndex: Int): String {
        val code = when (lang) {
            AppLang.TR -> "tr"
            AppLang.EN -> "en"
            AppLang.RU -> "ru"
        }
        val modId = Regex("\\d+").find(lessonTitle)?.value ?: "1"
        val root = cache.getOrPut(code) {
            runCatching {
                val text = context.assets.open("lessons_deep_$code.json").bufferedReader().use { it.readText() }
                JSONObject(text)
            }.getOrElse { JSONObject() }
        }
        val arr = root.optJSONArray(modId) ?: return ""
        return arr.optString(sectionIndex, "")
    }
}
