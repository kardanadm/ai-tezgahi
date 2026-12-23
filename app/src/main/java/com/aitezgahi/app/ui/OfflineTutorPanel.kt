package com.aitezgahi.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aitezgahi.app.data.AppLang
import com.aitezgahi.app.data.OfflineTutorRepository
import com.aitezgahi.app.data.OfflineTutorTopic

data class OfflineTutorBubble(
    val isUser: Boolean,
    val text: String,
    val badge: String = ""
)

class OfflineTutorSession {
    val messages = mutableStateOf(listOf<OfflineTutorBubble>())
    val activeTopicId = mutableStateOf<String?>(null)
    val topicStepProgress = mutableStateOf(mapOf<String, Int>())
    val triggeredSingleKeys = mutableStateOf(setOf<String>())

    fun reset() {
        messages.value = emptyList()
        activeTopicId.value = null
        topicStepProgress.value = emptyMap()
        triggeredSingleKeys.value = emptySet()
    }
}

private fun ot(lang: AppLang, tr: String, en: String, ru: String): String = when (lang) {
    AppLang.TR -> tr
    AppLang.EN -> en
    AppLang.RU -> ru
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OfflineTutorPanel(
    moduleId: Int,
    lang: AppLang,
    isWide: Boolean,
    fullLessonMode: Boolean,
    onFullLessonModeChange: (Boolean) -> Unit,
    session: OfflineTutorSession,
    scrollState: ScrollState,
    onOpenEngineSettings: () -> Unit
) {
    val pack = remember(moduleId, lang) { OfflineTutorRepository.getPack(moduleId, lang) }
    val messages by session.messages
    val activeTopicId by session.activeTopicId
    val topicStepProgress by session.topicStepProgress
    val triggeredSingleKeys by session.triggeredSingleKeys

    // Auto-scroll smoothly only when a new message bubble is appended
    var lastObservedCount by remember { mutableStateOf(messages.size) }
    LaunchedEffect(messages.size) {
        if (messages.size > lastObservedCount && messages.isNotEmpty()) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
        lastObservedCount = messages.size
    }

    fun modeTag(): String = if (fullLessonMode) {
        ot(lang, "Tam Ders", "Full Lesson", "Полный урок")
    } else {
        ot(lang, "Hızlı Özet", "Quick Summary", "Кратко")
    }

    fun tutorBadge(stepIdx: Int, totalSteps: Int): String {
        val base = ot(lang, "CS193T Rehber", "CS193T Guide", "Гид CS193T")
        return if (totalSteps > 1) {
            val stepLbl = ot(
                lang,
                "Adım ${stepIdx + 1}/$totalSteps",
                "Step ${stepIdx + 1}/$totalSteps",
                "Шаг ${stepIdx + 1}/$totalSteps"
            )
            "$base • $stepLbl • ${modeTag()}"
        } else {
            "$base • ${modeTag()}"
        }
    }

    fun onTopicClicked(topic: OfflineTutorTopic) {
        if (topic.steps.isEmpty()) return
        val progressKey = "${topic.id}|${lang.code}"
        val modeKey = if (fullLessonMode) "full" else "sum"
        val singleKey = "${topic.id}|${lang.code}|$modeKey"

        if (topic.steps.size > 1) {
            val alreadyShown = topicStepProgress[progressKey] ?: 0
            if (alreadyShown > 0) {
                // Prevent duplicate bubbles; simply focus this topic so "Continue" resumes if steps remain
                session.activeTopicId.value = topic.id
                return
            }
            val firstStep = topic.steps.first()
            val body = if (fullLessonMode) firstStep.fullMarkdown else firstStep.summaryMarkdown
            session.messages.value = messages +
                OfflineTutorBubble(isUser = true, text = topic.chipLabel) +
                OfflineTutorBubble(
                    isUser = false,
                    text = body,
                    badge = tutorBadge(0, topic.steps.size)
                )
            session.topicStepProgress.value = topicStepProgress + (progressKey to 1)
            session.activeTopicId.value = topic.id
        } else {
            if (singleKey in triggeredSingleKeys) {
                // Prevent duplicate bubbles on repeated taps of the same starter chip
                session.activeTopicId.value = topic.id
                return
            }
            val step = topic.steps.first()
            val body = if (fullLessonMode) step.fullMarkdown else step.summaryMarkdown
            session.messages.value = messages +
                OfflineTutorBubble(isUser = true, text = topic.chipLabel) +
                OfflineTutorBubble(
                    isUser = false,
                    text = body,
                    badge = tutorBadge(0, 1)
                )
            session.triggeredSingleKeys.value = triggeredSingleKeys + singleKey
            session.activeTopicId.value = topic.id
        }
    }

    val activeTopic = pack.topics.firstOrNull { it.id == activeTopicId }
    val activeProgressKey = activeTopic?.let { "${it.id}|${lang.code}" }
    val shownStepCount = if (activeProgressKey != null) topicStepProgress[activeProgressKey] ?: 0 else 0
    val remainingSteps = if (activeTopic != null && activeTopic.steps.size > 1) {
        (activeTopic.steps.size - shownStepCount).coerceAtLeast(0)
    } else {
        0
    }

    fun advanceActiveTopic() {
        val topic = activeTopic ?: return
        val key = activeProgressKey ?: return
        val nextIdx = topicStepProgress[key] ?: return
        if (nextIdx >= topic.steps.size) return
        val step = topic.steps[nextIdx]
        val body = if (fullLessonMode) step.fullMarkdown else step.summaryMarkdown
        session.messages.value = messages + OfflineTutorBubble(
            isUser = false,
            text = body,
            badge = tutorBadge(nextIdx, topic.steps.size)
        )
        session.topicStepProgress.value = topicStepProgress + (key to (nextIdx + 1))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = if (isWide) 24.dp else 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Top mode toggle + offline badge + reset
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = fullLessonMode,
                    onClick = { onFullLessonModeChange(true) },
                    label = { Text(ot(lang, "Tam Ders Modu", "Full Lesson Mode", "Полный урок")) }
                )
                FilterChip(
                    selected = !fullLessonMode,
                    onClick = { onFullLessonModeChange(false) },
                    label = { Text(ot(lang, "Hızlı Özet", "Quick Summary", "Кратко")) }
                )
            }
            if (messages.isNotEmpty()) {
                TextButton(onClick = { session.reset() }) {
                    Text(ot(lang, "Sıfırla", "Reset", "Сброс"), color = AmberAccent, fontSize = 12.sp)
                }
            }
        }

        // Starter topic chips (strictly deduplicated)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            pack.topics.forEach { topic ->
                val isSelected = activeTopicId == topic.id
                val progressKey = "${topic.id}|${lang.code}"
                val isStarted = if (topic.steps.size > 1) {
                    (topicStepProgress[progressKey] ?: 0) > 0
                } else {
                    "${topic.id}|${lang.code}|${if (fullLessonMode) "full" else "sum"}" in triggeredSingleKeys
                }
                FilterChip(
                    selected = isSelected,
                    onClick = { onTopicClicked(topic) },
                    label = {
                        Text(
                            text = topic.chipLabel,
                            fontSize = 12.sp,
                            color = when {
                                isSelected -> CyanAccent
                                isStarted -> TextMuted
                                else -> TextPrimary
                            }
                        )
                    }
                )
            }
        }

        // Messages area (NO red Bridge warning)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardDark),
                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = ot(
                                lang,
                                "Çevrimdışı Rehber Modu",
                                "Offline Guide Mode",
                                "Офлайн-режим гида"
                            ),
                            color = CyanAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = if (fullLessonMode) {
                                ot(
                                    lang,
                                    "API anahtarı gerekmeden uygulama içi rehberle çalışabilirsin. Yukarıdaki hazır başlıklardan birine dokun; çok adımlı konuları alttaki \"Devam Et →\" butonuyla adım adım ilerletebilirsin (şu an Tam Ders Modu açık).",
                                    "Study right inside the app without an API key. Tap any starter topic above and step through multi-part topics with \"Continue →\" below (Full Lesson Mode active).",
                                    "Занимайтесь прямо в приложении без API-ключа. Выберите тему выше и проходите пошаговые разборы кнопкой «Далее →» (активен Полный урок)."
                                )
                            } else {
                                ot(
                                    lang,
                                    "API anahtarı gerekmeden hızlı tekrar yapabilirsin. Yukarıdaki başlıklardan birini seç; şu an Hızlı Özet modu açık, derin anlatım için Tam Ders Modu'na geçebilirsin.",
                                    "Quick review without an API key. Pick any topic above—Quick Summary mode is active; switch to Full Lesson Mode for deeper explanations.",
                                    "Быстрое повторение без API-ключа. Выберите тему выше — сейчас включён краткий режим."
                                )
                            },
                            color = TextMuted,
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                    }
                }
            }

            messages.forEach { msg ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (msg.isUser) CardAlt else CardDark
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (msg.isUser) CyanAccent.copy(alpha = 0.4f) else BorderSubtle
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (msg.isUser) {
                                ot(lang, "Sen", "You", "Вы")
                            } else {
                                msg.badge.ifBlank { ot(lang, "CS193T Rehber", "CS193T Guide", "Гид CS193T") }
                            },
                            color = if (msg.isUser) CyanAccent else AmberAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        if (msg.isUser) {
                            Text(msg.text, color = TextPrimary, fontSize = 14.sp, lineHeight = 21.sp)
                        } else {
                            AiMarkdownText(
                                markdown = msg.text,
                                color = TextPrimary,
                                fontSize = 14.sp,
                                lineHeight = 21.sp
                            )
                        }
                    }
                }
            }
        }

        // Only "Devam Et → (X adım kaldı)" shown when multi-step topic has remaining steps.
        // Live-AI-only buttons ("Derinleştir", "Örnek Ver", "Basitleştir") are intentionally hidden in offline mode.
        if (remainingSteps > 0) {
            val continueLabel = ot(
                lang,
                "Devam Et → ($remainingSteps adım kaldı)",
                "Continue → ($remainingSteps steps left)",
                "Далее → (осталось шагов: $remainingSteps)"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                Button(
                    onClick = { advanceActiveTopic() },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(continueLabel, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Single-line CTA replacing the text input box, jumping straight to API Key / Engines screen
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenEngineSettings),
            color = CardAlt,
            border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = ot(
                    lang,
                    "Kendi sorularını sormak ve canlı sohbet etmek için ücretsiz API anahtarı ekle →",
                    "Add a free API key to ask your own questions and chat live →",
                    "Добавьте бесплатный API-ключ, чтобы задавать свои вопросы в живом чате →"
                ),
                color = CyanAccent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            )
        }
    }
}
