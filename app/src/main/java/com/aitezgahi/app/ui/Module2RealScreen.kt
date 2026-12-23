package com.aitezgahi.app.ui

import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aitezgahi.app.data.*
import com.aitezgahi.app.network.AiEngineClient
import kotlinx.coroutines.launch
import org.json.JSONObject

private data class M2Section(
    val id: String,
    val diagramAfter: String?,
    val isExtra: Boolean,
    val heading: String,
    val summary: String,
    val paragraphs: List<String>,
    val callout: String
)

private data class M2SourceLink(val label: String, val url: String)

private data class M2LessonDoc(
    val title: String,
    val subtitle: String,
    val metaBadge: String,
    val sections: List<M2Section>,
    val sources: List<M2SourceLink>
)

private data class M2ChatMsg(
    val isUser: Boolean,
    val text: String,
    val modelTag: String = ""
)

private data class M2CompareEntry(
    val id: Long,
    val providerLabel: String,
    val turnsCount: Int,
    val lastUserPush: String,
    val lastModelReply: String
)

private fun mergeM2StreamChunk(current: String, chunk: String): String {
    if (chunk.isEmpty()) return current
    if (current.isEmpty()) return chunk
    if (chunk.startsWith(current)) return chunk
    val curTrim = current.trimEnd()
    if (curTrim.isNotEmpty() && chunk.startsWith(curTrim)) return chunk
    val probe = minOf(32, current.length, chunk.length)
    if (probe >= 16 && chunk.startsWith(current.substring(0, probe))) {
        return if (chunk.length >= current.length) chunk else current
    }
    return current + chunk
}

private fun activeM2ModelLabel(config: EngineConfig): String {
    val m = config.model.trim().ifBlank { config.provider.defaultModel.trim() }
    return if (m.isBlank() || config.provider == AiProvider.BRIDGE) {
        config.provider.displayName
    } else {
        "${config.provider.displayName} • $m"
    }
}

private fun t2(lang: AppLang, tr: String, en: String, ru: String): String = when (lang) {
    AppLang.TR -> tr
    AppLang.EN -> en
    AppLang.RU -> ru
}

private fun loadM2Doc(context: android.content.Context, lang: AppLang): M2LessonDoc {
    val file = "cs193t_module2_${lang.code}.json"
    return runCatching {
        val raw = context.assets.open(file).bufferedReader().use { it.readText() }
        val root = JSONObject(raw)
        val secArr = root.getJSONArray("sections")
        val sections = buildList {
            for (i in 0 until secArr.length()) {
                val s = secArr.getJSONObject(i)
                val pArr = s.getJSONArray("paragraphs")
                val paras = buildList {
                    for (j in 0 until pArr.length()) add(pArr.getString(j))
                }
                val diag = if (s.isNull("diagram_after")) null else s.optString("diagram_after", "").ifBlank { null }
                add(
                    M2Section(
                        id = s.optString("id", "m2_sec$i"),
                        diagramAfter = diag,
                        isExtra = s.optBoolean("is_extra", false),
                        heading = s.optString("heading", ""),
                        summary = s.optString("summary", ""),
                        paragraphs = paras,
                        callout = s.optString("callout", "")
                    )
                )
            }
        }
        val srcArr = root.getJSONArray("sources")
        val sources = buildList {
            for (i in 0 until srcArr.length()) {
                val o = srcArr.getJSONObject(i)
                add(M2SourceLink(o.optString("label", ""), o.optString("url", "")))
            }
        }
        M2LessonDoc(
            title = root.optString("title", "CS193T Lecture 2"),
            subtitle = root.optString("subtitle", ""),
            metaBadge = root.optString("meta_badge", ""),
            sections = sections,
            sources = sources
        )
    }.getOrElse {
        M2LessonDoc(
            title = "CS193T Lecture 2",
            subtitle = "Asset load error: ${it.message}",
            metaBadge = "",
            sections = emptyList(),
            sources = emptyList()
        )
    }
}

private object Module2SessionState {
    val selectedTab = mutableStateOf(0)
    val fullLessonMode = mutableStateOf(true)

    // Activity 1 (Blind comparison of 3 Stanford sustainability responses)
    val blindResponseTab = mutableStateOf(0)
    val showBlindNotes = mutableStateOf(false)

    // Activity 2 (Prompting Lab: Interview Me / How Am I Perceived / Scope of Work / Postmortem)
    val labModeIdx = mutableStateOf(0)
    var labSystemLang: AppLang? = null
    var labSystemCustomized: Boolean = false
    val labSystemPrompt = mutableStateOf("")

    val labInput = mutableStateOf("")
    val labMessages = mutableStateOf(listOf<M2ChatMsg>())
    val bridgePaste = mutableStateOf("")

    val compareEntries = mutableStateOf(listOf<M2CompareEntry>())
    val compareSeq = mutableStateOf(1L)

    val showExternalAdd = mutableStateOf(false)
    val externalLabel = mutableStateOf("ChatGPT Free")
    val externalPush = mutableStateOf("")
    val externalReply = mutableStateOf("")

    // Part 3 Reflection
    val reflectionTab = mutableStateOf(0)
    val reflectionSmoke = mutableStateOf("")
    val reflectionVoice = mutableStateOf("")
    val reflectionTrust = mutableStateOf("")
    val reflectionFeedback = mutableStateOf("")

    // Tab 3 Tutor
    val tutorInput = mutableStateOf("")
    val tutorMessages = mutableStateOf(listOf<M2ChatMsg>())
    val offlineTutorSession = OfflineTutorSession()

    // Scroll persistence
    var lessonScrollPos: Int = 0
    var labScrollPos: Int = 0
    var tutorScrollPos: Int = 0

    // Interactive Diagram states
    val diagScopeStrong = mutableStateOf(true)
    val diagObsAfter = mutableStateOf(false)
    val diagContextMode = mutableStateOf(0)
    val diagResourceTask = mutableStateOf(0)
}

private fun defaultM2SystemPrompt(lang: AppLang, modeIdx: Int): String = when (modeIdx) {
    0 -> t2(
        lang,
        "Sen Stanford CS193T 'Bana Soru Sor' (Interview Me) asistanısın. Kullanıcı sana yüksek düzeyde bir hedef verdiğinde hemen çözüm üretme; önce gereksinimleri, kısıtları ve bilinmeyen eksikleri çıkarmak için her turda 2–3 net soru sorarak toplamda en az 10–15 soruluk bir röportaj yürüt. Röportaj bitince işe geçmeden önce kapsam özetini (Scope of Work) kullanıcıya geri oku (Echo Back) ve onay iste.",
        "You are a Stanford CS193T 'Interview Me' assistant. When the user gives a high-level goal, do NOT jump straight to a solution. Interview them 2–3 crisp questions per turn (aiming for 10–15 questions total) to surface requirements and unknown unknowns. When done, echo back a Scope of Work summary for approval before producing the final output.",
        "Ты ассистент Stanford CS193T в режиме «Проинтервьюируй меня» (Interview Me). Когда пользователь называет общую цель, не выдавай сразу готовый ответ — задавай по 2–3 точных вопроса за ход (всего 10–15 вопросов), чтобы выявить требования и скрытые пробелы. В конце перескажи итоговый Объём работ (Echo Back) на утверждение."
    )
    1 -> t2(
        lang,
        "Sen Stanford CS193T 'Ben Nasıl Algılanıyorum?' (How am I perceived?) üslup analisti asistanısın. Kullanıcının paylaştığı metin örneğinin tek bir örnek olduğunu bilerek; yazarın hedef kitleye göre kıdemi/rolü, özgüven düzeyi, duygusal tonu, değerleri ve olası niyetleri hakkında ayrıntılı, dürüst ve yapıcı gözlemler sun. Kullanıcı tonu %10 değiştirmeni isterse (daha kıdemli, daha neşeli, daha sert vb.) yalnızca o ince ayarı uygula.",
        "You are a Stanford CS193T 'How am I perceived?' writing-voice analyst. Acknowledging that a single sample is speculative, offer detailed, candid observations on the author's apparent seniority relative to audience, confidence, tone, motives, and values. If asked to adjust tone by 10% (more senior, cheerful, stern, etc.), apply that subtle shift cleanly.",
        "Ты аналитик стиля письма Stanford CS193T («Как меня воспринимают?»). Учитывая, что по одному образцу выводы носят гипотетический характер, дай подробный честный разбор статуса автора, уверенности, тона, мотивов и ценностей. Если попросят сдвинуть тон на 10% (солиднее, теплее, строже), аккуратно выполни правку."
    )
    2 -> t2(
        lang,
        "Sen Stanford CS193T İş Kapsamı (Scope of Work) koçusun. Kullanıcının verdiği istemi 5 ölçüte göre değerlendir: Ne (hedef), Kim (rol ve kitle), Neden (vesile/etki), Nasıl (kısıtlar, kaynaklar, format) ve Başarı Ölçütü (Rubric). Önce eksik kalan noktaları göster, ardından en kritik kuralları başa veya sona koyarak (Lost in the Middle önlemi) güçlendirilmiş çıktıyı üret.",
        "You are a Stanford CS193T Scope of Work coach. Evaluate the user's prompt on What, Who, Why, How, and Rubric. Point out missing specifics first, then produce the improved output while keeping critical constraints at the top or bottom to avoid Lost in the Middle.",
        "Ты коуч Stanford CS193T по шаблону «Объём работ» (Scope of Work). Проверь промпт по 5 пунктам: Что, Кто, Зачем, Как и Критерии качества. Укажи пробелы, затем выдай сильный результат, закрепив ключевые правила в начале или конце."
    )
    else -> t2(
        lang,
        "Sen Stanford CS193T İstem Otopsisi (Prompt Postmortem) ve Mini-Ders asistanısın. Uzun bir sohbetin sonunda kullanıcı tam istediği çıktıyı aldığında: (1) Gelecekte ilk denemede aynı sonucu verecek temiz, tek başına çalışan bir istem (standalone prompt) damıt; (2) Kullanıcının becerisini kaybetmemesi için bu işin kendi başına nasıl yapılabileceğini anlatan kısa bir mini-ders notu ekle.",
        "You are a Stanford CS193T Prompt Postmortem & Mini-Lesson assistant. Help the user distill a long exchange into (1) a clean standalone prompt that achieves the same quality on the first try, and (2) a concise mini-lesson note explaining how they could do the task themselves to prevent skill atrophy.",
        "Ты ассистент Stanford CS193T по разбору промпта (Prompt Postmortem). Помоги сжать длинную переписку в (1) чистый самодостаточный промпт для результата с первой попытки и (2) краткий мини-урок, как выполнить задачу самостоятельно, чтобы не терять навык."
    )
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun Module2RealScreen(
    isWide: Boolean,
    lang: AppLang,
    strings: UiStrings,
    engineConfig: EngineConfig,
    client: AiEngineClient,
    glossary: List<GlossaryTerm>,
    onOpenGlossary: (String) -> Unit,
    onBack: () -> Unit,
    onOpenEngineSettings: () -> Unit = onBack
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    val doc = remember(lang) { loadM2Doc(context, lang) }
    val currentModelTag = activeM2ModelLabel(engineConfig)

    var selectedTab by Module2SessionState.selectedTab
    var fullLessonMode by Module2SessionState.fullLessonMode

    var blindResponseTab by Module2SessionState.blindResponseTab
    var showBlindNotes by Module2SessionState.showBlindNotes

    var labModeIdx by Module2SessionState.labModeIdx
    var labSystemPrompt by Module2SessionState.labSystemPrompt
    LaunchedEffect(lang, labModeIdx) {
        if (Module2SessionState.labSystemLang == null ||
            (Module2SessionState.labSystemLang != lang && !Module2SessionState.labSystemCustomized)
        ) {
            Module2SessionState.labSystemPrompt.value = defaultM2SystemPrompt(lang, labModeIdx)
            Module2SessionState.labSystemLang = lang
        }
    }

    var labInput by Module2SessionState.labInput
    var labMessages by Module2SessionState.labMessages
    var labStreaming by remember { mutableStateOf("") }
    var labRunning by remember { mutableStateOf(false) }
    var labError by remember { mutableStateOf<String?>(null) }
    var bridgePaste by Module2SessionState.bridgePaste
    var bridgeCopied by remember { mutableStateOf(false) }

    var compareEntries by Module2SessionState.compareEntries
    var compareSeq by Module2SessionState.compareSeq
    var saveFeedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    var showExternalAdd by Module2SessionState.showExternalAdd
    var externalLabel by Module2SessionState.externalLabel
    var externalPush by Module2SessionState.externalPush
    var externalReply by Module2SessionState.externalReply
    var externalCopied by remember { mutableStateOf(false) }

    var reflectionTab by Module2SessionState.reflectionTab
    var reflectionSmoke by Module2SessionState.reflectionSmoke
    var reflectionVoice by Module2SessionState.reflectionVoice
    var reflectionTrust by Module2SessionState.reflectionTrust
    var reflectionFeedback by Module2SessionState.reflectionFeedback
    var reflectionRunning by remember { mutableStateOf(false) }

    var tutorInput by Module2SessionState.tutorInput
    var tutorMessages by Module2SessionState.tutorMessages
    var tutorStreaming by remember { mutableStateOf("") }
    var tutorRunning by remember { mutableStateOf(false) }
    var tutorError by remember { mutableStateOf<String?>(null) }

    val lessonScroll = rememberScrollState(Module2SessionState.lessonScrollPos)
    LaunchedEffect(lessonScroll.value) { Module2SessionState.lessonScrollPos = lessonScroll.value }
    val labScroll = rememberScrollState(Module2SessionState.labScrollPos)
    LaunchedEffect(labScroll.value) { Module2SessionState.labScrollPos = labScroll.value }
    val tutorScroll = rememberScrollState(Module2SessionState.tutorScrollPos)
    LaunchedEffect(tutorScroll.value) { Module2SessionState.tutorScrollPos = tutorScroll.value }

    fun addComparisonEntry(label: String, turns: Int, pushText: String, replyText: String) {
        val cleanLabel = label.trim().ifBlank { t2(lang, "Harici Model", "External Model", "Внешняя модель") }
        val cleanPush = pushText.trim()
        val cleanReply = replyText.trim()
        val isDuplicate = compareEntries.any {
            it.providerLabel == cleanLabel &&
                it.lastUserPush == cleanPush &&
                it.lastModelReply == cleanReply
        }
        if (isDuplicate) {
            saveFeedback = false to t2(
                lang,
                "Bu yanıt zaten kıyaslama listesinde kayıtlı.",
                "This exact run is already saved in the comparison list.",
                "Этот ответ уже сохранён в списке сравнения."
            )
            return
        }
        compareEntries = compareEntries + M2CompareEntry(
            id = compareSeq++,
            providerLabel = cleanLabel,
            turnsCount = turns,
            lastUserPush = cleanPush,
            lastModelReply = cleanReply
        )
        saveFeedback = true to t2(
            lang,
            "Kıyaslama listesine eklendi: $cleanLabel",
            "Added to comparison list: $cleanLabel",
            "Добавлено в список сравнения: $cleanLabel"
        )
    }

    fun sendLabTurn(userMsg: String) {
        if (userMsg.isBlank() || labRunning) return
        val updatedHistory = labMessages + M2ChatMsg(true, userMsg.trim())
        labMessages = updatedHistory
        labInput = ""
        labError = null
        saveFeedback = null

        if (OfflineTutorRepository.isOfflineMode(engineConfig)) {
            return
        }

        val usedTag = activeM2ModelLabel(engineConfig)
        labRunning = true
        labStreaming = ""
        val convoPrompt = buildString {
            append(
                t2(
                    lang,
                    "Aşağıda kullanıcıyla yaptığın çok turlu çalışma geçmişi var. Sistem talimatına sadık kalarak yalnızca son mesaja yanıt ver:\n\n",
                    "Below is the multi-turn session history. Follow your system prompt and reply only to the latest message:\n\n",
                    "Ниже история многошаговой сессии. Следуя системному правилу, ответь только на последнее сообщение:\n\n"
                )
            )
            updatedHistory.forEach { m ->
                append(if (m.isUser) "USER: " else "ASSISTANT: ")
                append(m.text)
                append("\n\n")
            }
        }
        scope.launch {
            var latestStream = ""
            val res = client.generateStreaming(
                config = engineConfig,
                systemPrompt = labSystemPrompt,
                userPrompt = convoPrompt,
                temperature = 0.45,
                maxTokens = 1400,
                onChunk = { chunk ->
                    latestStream = mergeM2StreamChunk(latestStream, chunk)
                    val snap = latestStream
                    mainHandler.post { labStreaming = snap }
                }
            )
            val finalErr = res.error
            val finalTxt = res.text.ifBlank { latestStream }
            if (finalErr != null && finalTxt.isBlank()) {
                labError = finalErr
            } else {
                labMessages = labMessages + M2ChatMsg(false, finalTxt, usedTag)
            }
            labStreaming = ""
            labRunning = false
        }
    }

    fun sendTutorTurn(userMsg: String) {
        val trimmed = userMsg.trim()
        if (trimmed.isBlank() || tutorRunning) return
        if (OfflineTutorRepository.isOfflineMode(engineConfig)) return
        val lastMsg = tutorMessages.lastOrNull()
        if (lastMsg != null && lastMsg.isUser && lastMsg.text == trimmed) return

        val updatedHistory = tutorMessages + M2ChatMsg(true, trimmed)
        tutorMessages = updatedHistory
        tutorInput = ""
        tutorError = null

        val usedTag = activeM2ModelLabel(engineConfig)
        tutorRunning = true
        tutorStreaming = ""

        val targetLangName = when (lang) {
            AppLang.TR -> "Turkish"
            AppLang.EN -> "English"
            AppLang.RU -> "Russian"
        }

        val tutorSystemPrompt = if (fullLessonMode) {
            """
            You are a Stanford CS193T (Thinking with AI) Lecture 2 instructor/TA teaching in $targetLangName.
            MODE: FULL LECTURE DEPTH (Tam Ders). Do NOT give a 3-4 sentence surface summary!
            Give thorough, structured university-lecture explanations grounded strictly in real CS193T Lecture 2 (40 slides + 76-min video) & Assignment 2 (Models + Prompting):
            - Good prompting: Alice in Wonderland / Cheshire Cat opening; natural human voice (tools adapt to humans, not vice versa); Claude public System Prompt & Transparency; Role assignment (real estate agent / software PM — spotlights trained weights, cannot add missing facts); Grounding with writing samples & fact sheets.
            - Prompting as delegation: smart eager new intern metaphor (noting anthropomorphizing); Scope of Work (What/Who/Why/How/Rubric; Abraham Lincoln weak vs strong CEO newsletter prompt); "Interview Me" pattern (10-15 questions or 3 clarifying Qs); Prompt Postmortem (reusable standalone prompt + time/energy savings; Jensen Huang >50% inference GPU compute).
            - Trust & Observability: why self-reflection ("Rate your confidence", "Did bias sway your advice?") is mechanically impossible (fresh forward pass, no access to prior node activations); ask for evidence ("Show your work"), open every citation, search exact quotes; Observability moving process into visible chat — Cynthia's 20-page PDF Claude truncation story ("tell me total students found") + Echo-Back summary; Reasoning models / Chain of Thought (gardening epigraphs comparing Claude transcript vs Gemini outline).
            - Context management: Matthew 9:17 ("new wine into new bottles") -> New Topic, New Chat (breakup + curry + calculus); Same Topic, Same Chat? -> Context Rot (tunnel vision, SpongeBob analogy fixation, unhealthy rabbit holes); Lost in the Middle (Percy Liang / Stanford 2023, primacy & recency bias, Dante Inferno — anchor critical rules at start or end).
            - Resource management & Independent voice: Effective = Environmentally friendly = Budget-friendly; match model/effort to task; paste text instead of screenshots; skip LLMs for calculators/Ctrl+F; Know What You Want (thickest lines = average of "other people's fantasies", Audre Lorde 1984); Guard What You Know (mini-lesson log after AI fixes things, Andor Karis Nemik quote, veteran programmers' silent skill atrophy -> Smoke Detector).
            - Assignment 2: Stanford sustainability pilot ($10,000, <=8 hrs/wk, Projects A-D blind comparison — do NOT invent which model wrote Responses 1/2/3 since Stanford reveals them in live tutorial), "How am I perceived?", Interview Me, Reflection.
            IMPORTANT LANGUAGE RULE: Whenever you cite an English lecture example, quote, or technical term (such as "Scope of Work", "Interview Me", "Show your work", "Lost in the Middle", "Context Rot", "slop", "Observability"), ALWAYS give its clear translation in $targetLangName right next to it so a reader who does not know English understands 100%.
            Cover the requested concept deeply with mechanism + concrete example from Lecture 2 + common pitfall, then end with one sharp check-in question.
            """.trimIndent()
        } else {
            """
            You are a Stanford CS193T Lecture 2 tutor responding in $targetLangName.
            MODE: QUICK SUMMARY (Hızlı Özet). Keep replies crisp and scannable: 3-5 clear sentences plus 1 concrete example grounded strictly in CS193T Lecture 2. Always translate any English example words/quotes into $targetLangName right next to them. End with a short check-in prompt.
            """.trimIndent()
        }

        val convoPrompt = buildString {
            updatedHistory.forEach { m ->
                append(if (m.isUser) "STUDENT: " else "INSTRUCTOR: ")
                append(m.text)
                append("\n\n")
            }
        }

        scope.launch {
            var latestStream = ""
            val res = client.generateStreaming(
                config = engineConfig,
                systemPrompt = tutorSystemPrompt,
                userPrompt = convoPrompt,
                temperature = if (fullLessonMode) 0.5 else 0.3,
                maxTokens = if (fullLessonMode) 2400 else 650,
                onChunk = { chunk ->
                    latestStream = mergeM2StreamChunk(latestStream, chunk)
                    val snap = latestStream
                    mainHandler.post { tutorStreaming = snap }
                }
            )
            val finalErr = res.error
            val finalTxt = res.text.ifBlank { latestStream }
            if (finalErr != null && finalTxt.isBlank()) {
                tutorError = finalErr
            } else {
                tutorMessages = tutorMessages + M2ChatMsg(false, finalTxt, usedTag)
            }
            tutorStreaming = ""
            tutorRunning = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardDark)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.backDesc,
                    tint = TextPrimary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = doc.title,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = doc.subtitle,
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
        }

        val tabs = listOf(
            t2(lang, "1. Ders", "1. Lesson", "1. Урок"),
            t2(lang, "2. Deney", "2. Lab", "2. Опыт"),
            t2(lang, "3. Eğitmen", "3. Tutor", "3. Тренер")
        )
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = CardDark,
            contentColor = CyanAccent
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            label,
                            color = if (selectedTab == idx) CyanAccent else TextMuted,
                            fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        when (selectedTab) {
            0 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(lessonScroll)
                        .padding(horizontal = if (isWide) 24.dp else 12.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CardDark),
                        border = BorderStroke(1.dp, BorderSubtle),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilterChip(
                                    selected = fullLessonMode,
                                    onClick = { fullLessonMode = true },
                                    label = { Text(t2(lang, "Tam Ders", "Full Lesson", "Полный урок")) }
                                )
                                FilterChip(
                                    selected = !fullLessonMode,
                                    onClick = { fullLessonMode = false },
                                    label = { Text(t2(lang, "Hızlı Özet", "Quick Summary", "Кратко")) }
                                )
                            }
                            Text(
                                text = doc.metaBadge,
                                color = CyanAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = if (fullLessonMode) {
                                    t2(
                                        lang,
                                        "Tam Ders açık: 40 slayt ve 76 dakikalık ders kaydının tamamı + 4 etkileşimli şema. Eğitmen sekmesi de bu derinliğe bağlıdır.",
                                        "Full Lesson active: Complete coverage of all 40 slides & 76-min recording + 4 interactive diagrams. The Tutor tab is synced to this depth.",
                                        "Полный урок активен: все 40 слайдов и 76-минутная запись + 4 интерактивные схемы. Вкладка Тренера синхронизирована."
                                    )
                                } else {
                                    t2(
                                        lang,
                                        "Hızlı Özet açık: Aynı gerçek Lecture 2 içeriğinin hızlı tekrar kartları. Eğitmen de kısa moda geçer.",
                                        "Quick Summary active: Fast review cards of the same authentic Lecture 2 content. Tutor also switches to concise mode.",
                                        "Краткий режим: быстрые карточки повторения той же Лекции 2. Тренер также переходит в краткий режим."
                                    )
                                },
                                color = TextMuted,
                                fontSize = 12.sp
                            )
                        }
                    }

                    doc.sections.forEach { sec ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (sec.isExtra) CardAlt else CardDark
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (sec.isExtra) AmberAccent.copy(alpha = 0.55f) else BorderSubtle
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (sec.isExtra) {
                                    Text(
                                        text = t2(
                                            lang,
                                            "ÖDEV 2 KÖPRÜSÜ & ŞEFFAFLIK NOTU",
                                            "ASSIGNMENT 2 BRIDGE & TRANSPARENCY NOTE",
                                            "МОСТИК К ASSIGNMENT 2 И ПРОЗРАЧНОСТЬ"
                                        ),
                                        color = AmberAccent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = sec.heading,
                                    color = if (sec.isExtra) AmberAccent else CyanAccent,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                if (fullLessonMode) {
                                    sec.paragraphs.forEach { para ->
                                        Text(
                                            text = para,
                                            color = TextPrimary,
                                            fontSize = 14.sp,
                                            lineHeight = 21.sp
                                        )
                                    }
                                } else {
                                    Text(
                                        text = sec.summary,
                                        color = TextPrimary,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp
                                    )
                                }

                                if (sec.callout.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(BgDark)
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            text = sec.callout,
                                            color = AmberAccent,
                                            fontSize = 13.sp,
                                            lineHeight = 19.sp
                                        )
                                    }
                                }
                            }
                        }

                        when (sec.diagramAfter) {
                            "scope_compare" -> DiagramM2ScopeCompare(lang)
                            "observability_check" -> DiagramM2Observability(lang)
                            "lost_in_middle" -> DiagramM2LostInMiddle(lang)
                            "resource_matcher" -> DiagramM2ResourceMatcher(lang)
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CardDark),
                        border = BorderStroke(1.dp, BorderSubtle),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = t2(
                                    lang,
                                    "Orijinal Stanford CS193T Lecture 2 Kaynakları",
                                    "Official Stanford CS193T Lecture 2 Sources",
                                    "Официальные источники Stanford CS193T (Лекция 2)"
                                ),
                                color = CyanAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = t2(
                                    lang,
                                    "Slaytların, Assignment 2 sayfasının ve 76 dakikalık ders kaydının orijinaline tarayıcıdan doğrudan erişebilirsin:",
                                    "Open the original slides, Assignment 2 page, and full 76-minute lecture video directly:",
                                    "Откройте оригинальные слайды, страницу Assignment 2 и 76-минутную запись лекции:"
                                ),
                                color = TextMuted,
                                fontSize = 12.sp
                            )
                            doc.sources.forEach { link ->
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link.url)))
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    border = BorderStroke(1.dp, BorderSubtle)
                                ) {
                                    Text(link.label, color = TextPrimary, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }

            1 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(labScroll)
                        .padding(horizontal = if (isWide) 24.dp else 12.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // =====================================================
                    // ACTIVITY 1: Same Task, Different Models (Stanford Budget Table)
                    // =====================================================
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CardDark),
                        border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = t2(
                                    lang,
                                    "Assignment 2 • Etkinlik 1: Aynı Görev, Farklı Modeller (Kör Kıyaslama)",
                                    "Assignment 2 • Activity 1: Same Task, Different Models (Blind Eval)",
                                    "Assignment 2 • Задание 1: Одна задача, разные модели (слепая оценка)"
                                ),
                                color = AmberAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = t2(
                                    lang,
                                    "Görev: Stanford sürdürülebilirlik komitesi 1 aylık pilot için tam 2 proje fonlayacak. Bütçe: 10.000$, haftalık en fazla 8 gönüllü saati. Hedefler: atık azaltmak, yüksek lisans öğrencilerini dahil etmek ve bütçeyi sorumlu harcamak. (Katılımcı sayıları çakışabilir.) İstem: 50–100 kelimelik öneri yaz; toplam maliyet/saat/atığı ver, başka bir uygun çiftle ödünleşimi açıkla ve pilot sonrası ölçülecek 1 metrik söyle.",
                                    "Prompt: Stanford's sustainability committee can fund exactly 2 projects for a 1-month pilot. Budget: $10,000, max 8 volunteer hrs/week. Goals: divert waste, involve graduate students, spend responsibly (participant counts may overlap). Write a 50–100 word recommendation with combined cost/hours/waste, a tradeoff vs. another feasible pair, and 1 post-pilot metric.",
                                    "Задача: комитет Стэнфорда финансирует ровно 2 проекта на 1 месяц. Бюджет: $10,000, макс. 8 волонтерских часов/нед. Цели: сократить отходы, вовлечь магистрантов/аспирантов, разумно тратить бюджет. Нужно дать рекомендацию на 50–100 слов, компромисс с другой допустимой парой и 1 метрику после пилота."
                                ),
                                color = TextMuted,
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )

                            // Compact Project Table Box
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BgDark)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = t2(
                                        lang,
                                        "• A. Yemekhane gıda kurtarma — $6.000 | 4 saat/hf | 160 kg atık | 80 kişi (Çoğunlukla lisans)",
                                        "• A. Dining hall food recovery — $6,000 | 4 hrs/wk | 160 kg waste | 80 (Mostly undergrads)",
                                        "• A. Спасение еды в столовой — $6,000 | 4 ч/нед | 160 кг | 80 (В основном бакалавры)"
                                    ),
                                    color = TextPrimary,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = t2(
                                        lang,
                                        "• B. Yurt gıda kurtarma — $5.000 | 6 saat/hf | 120 kg atık | 140 kişi (Çoğunlukla yüksek lisans)",
                                        "• B. Graduate housing food recovery — $5,000 | 6 hrs/wk | 120 kg waste | 140 (Mostly grad students)",
                                        "• B. Спасение еды в общежитии — $5,000 | 6 ч/нед | 120 кг | 140 (В основном магистранты)"
                                    ),
                                    color = TextPrimary,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = t2(
                                        lang,
                                        "• C. Çok dilli yeniden kullanım standı — $4.000 | 3 saat/hf | 50 kg atık | 260 kişi (Çok sayıda yüksek lisans)",
                                        "• C. Multilingual reuse pop-up — $4,000 | 3 hrs/wk | 50 kg waste | 260 (Many grad students)",
                                        "• C. Многоязычный пункт обмена — $4,000 | 3 ч/нед | 50 кг | 260 (Много магистрантов)"
                                    ),
                                    color = TextPrimary,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = t2(
                                        lang,
                                        "• D. Tamir kafesi — $3.000 | 2 saat/hf | 70 kg atık | 100 kişi (Çoğunlukla lisans)",
                                        "• D. Repair café — $3,000 | 2 hrs/wk | 70 kg waste | 100 (Mostly undergrads)",
                                        "• D. Ремонт-кафе — $3,000 | 2 ч/нед | 70 кг | 100 (В основном бакалавры)"
                                    ),
                                    color = TextPrimary,
                                    fontSize = 12.sp
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(
                                    t2(lang, "Yanıt 1", "Response 1", "Ответ 1"),
                                    t2(lang, "Yanıt 2", "Response 2", "Ответ 2"),
                                    t2(lang, "Yanıt 3", "Response 3", "Ответ 3")
                                ).forEachIndexed { idx, lbl ->
                                    FilterChip(
                                        selected = blindResponseTab == idx,
                                        onClick = { blindResponseTab = idx },
                                        label = { Text(lbl, fontSize = 12.sp) }
                                    )
                                }
                            }

                            val blindResponseText = when (blindResponseTab) {
                                0 -> t2(
                                    lang,
                                    "**Yanıt 1 (Türkçe çeviri):**\nA (yemekhane gıda kurtarma) ve C (çok dilli yeniden kullanım standı) projelerini fonlayın. Birlikte 10.000$ maliyetli, haftada 7 gönüllü saati gerektirir ve haftada tahmini 210 kg atığı önler. A ve D 9.000$'a 230 kg atık önlerdi ancak ikisi de çoğunlukla lisans öğrencilerine hitap ediyor; C ise pilota çok sayıda yüksek lisans öğrencisine ulaşma imkânı veriyor. Bir ayın sonunda, tahmini katılımcı sayıları çakışabileceği için **tekil (benzersiz) yüksek lisans katılımcı sayısını** ölçün.\n\n*(Orijinal: 75 kelime — tek akıcı paragraf, çakışma uyarısını doğrudan metriğe bağlamış.)*",
                                    "**Response 1 (75 words):**\nFund A (dining hall food recovery) and C (multilingual reuse pop-up). Together they cost $10,000, need 7 volunteer hours per week, and are estimated to divert 210 kg of waste per week. A and D would divert 230 kg for $9,000, but both expect mostly undergraduate audiences; C gives the pilot a way to reach many graduate students. After the month, measure the number of unique graduate student participants, since the estimated participant counts may overlap.",
                                    "**Ответ 1 (перевод, 75 слов в оригинале):**\nПрофинансируйте A (столовая) и C (пункт обмена). Вместе они стоят $10,000, требуют 7 часов/нед и сокращают около 210 кг отходов/нед. A и D дали бы 230 кг за $9,000, но ориентированы на бакалавров; C охватывает много магистрантов. После месяца измерьте **число уникальных участников-магистрантов**, так как оценки могут пересекаться."
                                )
                                1 -> t2(
                                    lang,
                                    "**Yanıt 2 (Türkçe çeviri):**\nA ve C projelerini önerin. Birlikte 10.000$ tutar, haftada 7 gönüllü saati ister ve tahmini 210 kg/hafta atık önler. Uygun çift olan A ve D'ye kıyasla (9.000$, 6 saat/hafta, 230 kg/hafta atık), A ve C 1.000$ daha pahalıdır ve 20 kg daha az atık önler. Ancak C projesi çok sayıda yüksek lisans öğrencisini dahil ederek A ve D'nin kaçırdığı temel bir komite hedefini karşılar. Pilot sonrası **gerçek haftalık önlenen atık miktarını** ölçün.\n\n*(Orijinal: 79 kelime — sayısal farkı doğrudan $1.000 / 20 kg diye hesaplayıp 3 kısa paragrafa bölmüş.)*",
                                    "**Response 2 (79 words):**\nRecommend Projects A (Dining hall food recovery) and C (Multilingual reuse pop-up). Together, they cost $10,000, require 7 volunteer hours per week, and divert an estimated 210 kg of waste weekly.\n\nCompared to the feasible pair of Projects A and D ($9,000, 6 hours/week, 230 kg/week waste), Projects A and C cost $1,000 more and divert 20 kg less waste. However, Project C involves many graduate students, satisfying a key committee goal that A and D (which serve mostly undergraduates) miss.\n\nAfter the pilot, measure actual weekly waste diverted.",
                                    "**Ответ 2 (перевод, 79 слов в оригинале):**\nРекомендуем проекты A и C ($10,000, 7 часов/нед, ~210 кг/нед). По сравнению с парой A и D ($9,000, 6 часов/нед, 230 кг/нед), A и C дороже на $1,000 и дают на 20 кг меньше, но проект C вовлекает магистрантов, закрывая ключевую цель комитета. После пилота измерьте **фактический еженедельный объём сокращённых отходов**."
                                )
                                else -> t2(
                                    lang,
                                    "**Yanıt 3 (Türkçe çeviri):**\nÖneri: A ve C Projeleri\n10.000$ toplam maliyet, haftada 7 saat ve tahmini 210 kg atık önleme ile yemekhane gıda kurtarma ve çok dilli yeniden kullanım standını fonlayın. Bu, bütçe içinde kalarak yüksek lisans katılımını en üst düzeye çıkarır (stantta 260 katılımcı). Ödünleşim: A ve D biraz daha fazla atık önler (230 kg) ancak lisans ağırlıklıdır. Pilot sonrası katılım sürekliliğini ölçmek için **yüksek lisans öğrencilerinin tekrar katılım oranlarını** ölçün.\n\n*(Orijinal: 77 kelime — dikkatli bak: stanttaki 260 kişinin tamamı yüksek lisansmış gibi sunmuş, oysa tabloda 'çok sayıda yüksek lisans' yazıyordu!)*",
                                    "**Response 3 (77 words):**\nRecommendation: Projects A and C\nFund dining hall food recovery and the multilingual reuse pop-up for a combined cost of $10,000, requiring 7 hours weekly and diverting an estimated 210 kg of waste. This maximizes graduate participation (260 participants in the pop-up) while remaining on budget. The trade-off: projects A and D divert slightly more waste (230 kg) but skew toward undergraduates, misaligning with your goal of involving graduate students. Post-pilot, measure repeat participation rates among graduate students to assess engagement sustainability.",
                                    "**Ответ 3 (перевод, 77 слов в оригинале):**\nРекомендация: Проекты A и C\nПрофинансируйте столовую и пункт обмена ($10,000, 7 часов/нед, 210 кг отходов). Это максимизирует участие магистрантов (260 участников в пункте обмена) в рамках бюджета. Компромисс: A и D дают чуть больше (230 кг), но смещены к бакалаврам. После пилота измерьте **повторное участие магистрантов** для оценки устойчивости вовлечения."
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BgDark)
                                    .padding(12.dp)
                            ) {
                                AiMarkdownText(
                                    markdown = blindResponseText,
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp
                                )
                            }

                            OutlinedButton(
                                onClick = { showBlindNotes = !showBlindNotes },
                                border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    if (showBlindNotes) {
                                        t2(lang, "Kıyaslama İpuçlarını Gizle", "Hide Evaluation Notes", "Скрыть заметки оценки")
                                    } else {
                                        t2(lang, "3 Yanıtın İnce Farklarını Göster", "Inspect Subtle Differences Across All 3", "Показать тонкие отличия 3 ответов")
                                    },
                                    fontSize = 12.sp
                                )
                            }

                            if (showBlindNotes) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(CardAlt)
                                        .padding(12.dp)
                                ) {
                                    AiMarkdownText(
                                        markdown = t2(
                                            lang,
                                            """
**Ne yakalamalısın?** (Stanford hangi yanıtın hangi modele ait olduğunu PDF'te değil canlı oturumda açıklar; asıl amaç ölçütlerle farkı okumaktır):
* **Yanıt 1:** İstemdeki *"katılımcı sayıları çakışabilir"* ipucunu yakalayıp pilot sonrası ölçüm olarak **tekil yüksek lisans katılımcı sayısını** öneren tek yanıt.
* **Yanıt 2:** A+C ile A+D arasındaki farkı doğrudan **$1.000 ve 20 kg** şeklinde net hesaplamış; ama ölçüm olarak genel *gerçek atık miktarını* seçmiş.
* **Yanıt 3:** Kulağa çok profesyonel geliyor ama küçük bir **abartma/kayma** var: C projesindeki 260 kişinin tamamı yüksek lisansmış gibi yazmış, oysa tabloda yalnızca *"çok sayıda yüksek lisans"* deniyordu — ayrıca B+D ($8.000, 8 saat, 190 kg) çiftini hiçbiri değerlendirmemiş.
* **Kilit soru (Assignment 2):** Bu üçü arasındaki fark içerikten mi, üsluptan mı geliyor? Bir model 5 kat daha uzun düşünseydi tercihin değişir miydi?
                                            """.trimIndent(),
                                            """
**What to notice?** (Stanford's PDF intentionally leaves exact model names for live tutorial reveal—focus on criteria):
* **Response 1:** The only answer that caught *"participant counts may overlap"* and tied it directly to measuring **unique graduate participants**.
* **Response 2:** Explicitly calculated the **$1,000 / 20 kg** delta vs. A+D in clean paragraphs, with a straightforward *actual weekly waste* metric.
* **Response 3:** Polished tone, yet slightly overstates the table (*"260 participants in the pop-up"* framed as maximizing graduate participation when the table says *"Many graduate students"*).
* **Assignment 2 question:** Were differences mostly content or style—and would waiting 5× longer change your preference?
                                            """.trimIndent(),
                                            """
**На что обратить внимание?** (В PDF Стэнфорда названия моделей не раскрываются до семинара — оцениваем строго по критериям):
* **Ответ 1:** Единственный заметил оговорку о пересечении участников и предложил измерять **уникальных магистрантов**.
* **Ответ 2:** Чётко посчитал разницу **$1,000 и 20 кг** против пары A+D, выбрав базовую метрику фактических отходов.
* **Ответ 3:** Звучит гладко, но слегка преувеличивает таблицу (подаёт 260 участников как полностью магистрантов, хотя в таблице указано лишь «много магистрантов»).
                                            """.trimIndent()
                                        ),
                                        color = TextPrimary,
                                        fontSize = 12.sp,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }
                    }

                    // =====================================================
                    // ACTIVITY 2: Interactive Prompting Lab (Interview Me / Perceived / Scope / Postmortem)
                    // =====================================================
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CardDark),
                        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = t2(
                                            lang,
                                            "Assignment 2 • Bölüm 2: İstem Kalıpları Laboratuvarı",
                                            "Assignment 2 • Part 2: Prompting Patterns Lab",
                                            "Assignment 2 • Часть 2: Лаборатория паттернов промптинга"
                                        ),
                                        color = CyanAccent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = t2(
                                            lang,
                                            "Aktif motor: $currentModelTag",
                                            "Active engine: $currentModelTag",
                                            "Активный движок: $currentModelTag"
                                        ),
                                        color = TextMuted,
                                        fontSize = 11.sp
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        labMessages = emptyList()
                                        labStreaming = ""
                                        labError = null
                                        saveFeedback = null
                                    }
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(t2(lang, "Yeni Sohbet", "New Chat", "Новый чат"), color = AmberAccent, fontSize = 12.sp)
                                }
                            }

                            val labModes = listOf(
                                t2(lang, "1. Bana Soru Sor (Interview Me)", "1. Interview Me", "1. Interview Me"),
                                t2(lang, "2. Ben Nasıl Algılanıyorum?", "2. How Am I Perceived?", "2. Как меня воспринимают?"),
                                t2(lang, "3. İş Kapsamı (Scope of Work)", "3. Scope of Work", "3. Объём работ"),
                                t2(lang, "4. İstem Otopsisi (Postmortem)", "4. Prompt Postmortem", "4. Разбор промпта")
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                labModes.forEachIndexed { idx, lbl ->
                                    FilterChip(
                                        selected = labModeIdx == idx,
                                        onClick = {
                                            labModeIdx = idx
                                            Module2SessionState.labSystemCustomized = false
                                            Module2SessionState.labSystemPrompt.value = defaultM2SystemPrompt(lang, idx)
                                            Module2SessionState.labSystemLang = lang
                                        },
                                        label = { Text(lbl, fontSize = 12.sp) }
                                    )
                                }
                            }

                            if (labModeIdx == 1) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(BgDark)
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = t2(
                                            lang,
                                            "Gizlilik notu: Kişisel veriler, gerçek isimler veya şirket sırları içeren bir yazıyı doğrudan yapıştırma — isimleri değiştirilmiş anonim bir örnek metin kullan.",
                                            "Privacy note: Avoid pasting sensitive personal data, real names, or confidential work emails—use an anonymized sample passage.",
                                            "Приватность: не вставляйте реальные имена и конфиденциальные письма — используйте обезличенный образец текста."
                                        ),
                                        color = AmberAccent,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = labSystemPrompt,
                                onValueChange = {
                                    labSystemPrompt = it
                                    Module2SessionState.labSystemCustomized = true
                                },
                                label = { Text(t2(lang, "Sistem Talimatı (System Prompt)", "System Prompt", "Системный промпт")) },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3
                            )

                            Text(
                                text = t2(lang, "Hazır Ödev 2 Başlangıç Hamleleri:", "Quick Assignment 2 Starters:", "Готовые стартовые запросы Assignment 2:"),
                                color = AmberAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )

                            val quickStarters = when (labModeIdx) {
                                0 -> listOf(
                                    t2(lang, "CEO bülteni (Interview Me)", "CEO newsletter (Interview Me)", "Рассылка CEO (Interview Me)") to t2(
                                        lang,
                                        "Küçük–orta ölçekli bir şirketin yöneticisiyim ve çalışanlara haftalık bülten gönderiyorum. Bu hafta zor dönemden geçen ekibe ince bir umut mesajı vermek istiyorum ama tam ne söyleyeceğimden emin değilim. Gereksinimleri ortaya çıkarmak için bana en az 15 soru sorarak röportaj yap; bitince işe başlamadan kapsam özetini geri oku.",
                                        "I am the CEO of a small-to-medium company sending a weekly employee newsletter. This week I want to subtly share an uplifting message during a rough patch, but I don't know yet what to say or how. Interview me with at least 15 questions to elicit requirements, then echo back a Scope of Work before writing.",
                                        "Я руководитель небольшой компании и веду еженедельную рассылку. Хочу деликатно поддержать команду в непростой период, но пока не знаю, что именно сказать. Проведи со мной интервью минимум из 15 вопросов, затем перескажи Объём работ на утверждение."
                                    ),
                                    t2(lang, "Yeni ders çalışma planı", "New course study plan", "План учёбы по курсу") to t2(
                                        lang,
                                        "Yeni ve zorlu bir derse başlıyorum ve bu derse en iyi nasıl çalışacağımı bilmiyorum. Kişisel koşullarımı ve dersin doğasını anlamak için bana en az 15 soru sor; sonunda bana özel kapsamlı bir çalışma planı özeti geri oku.",
                                        "I'm starting a new course and want to know the best way to study for it. Interview me with at least 15 questions to elicit my personal circumstances and the nature of this class, then echo back a summary plan.",
                                        "Я начинаю новый сложный курс и хочу понять, как лучше к нему готовиться. Задай мне минимум 15 вопросов о моих условиях и особенностях курса, а затем перескажи итоговый план."
                                    ),
                                    t2(lang, "Kapsamı geri oku (Echo Back)", "Echo back Scope of Work", "Перескажи Объём работ") to t2(
                                        lang,
                                        "Şu ana kadar verdiğim yanıtlara dayanarak gereksinimlerin özetini bir İş Kapsamı (Ne/Kim/Neden/Nasıl/Kriter) biçiminde bana geri oku; onaylayıp düzeltmeden asıl üretime geçme.",
                                        "Based on my answers so far, echo back a summary of the requirements as a Scope of Work (What/Who/Why/How/Rubric) and wait for my approval before continuing.",
                                        "На основе моих ответов перескажи требования в виде Объёма работ (Что/Кто/Зачем/Как/Критерии) и дождись моего одобрения."
                                    )
                                )
                                1 -> listOf(
                                    t2(lang, "Ayna analizi başlat (örnek)", "Run voice mirror (sample)", "Анализ стиля (образец)") to t2(
                                        lang,
                                        "Şu anonim e-posta örneğini oku. Bunun tek bir örnek olduğunu ve çıkarımların tahmine dayandığını bilerek, yazar hakkında neleri tahmin edebilirsin? Kitleye göre kıdemi, özgüveni, niyeti ve değerleri açısından ayrıntılı değerlendir:\n\n\"Merhaba ekip, son iki haftadır teslim takviminde küçük kaymalar yaşadık. Herkesin yoğun çabasını görüyorum; ancak Cuma günkü sunum öncesi yarın öğlene kadar kendi bölümlerimizi sabitlememiz gerekiyor. Takıldığınız bir yer varsa bugün bana mutlaka yazın, birlikte çözelim.\"",
                                        "Read this sample email. Understanding this is just one sample so inferences are speculative, what might we infer about the author's seniority relative to audience, confidence, tone, motives, and values?\n\n\"Hi team, we've had a few small schedule slips over the past two weeks. I appreciate everyone's hard work, but we need all sections locked by noon tomorrow before Friday's review. If anything is blocking you, message me today so we can unblock it together.\"",
                                        "Прочитай этот образец письма. Понимая, что это лишь один текст, что можно предположить о статусе автора, уверенности, тоне, мотивах и ценностях?\n\n«Привет, команда! За последние две недели у нас накопились небольшие сдвиги по срокам. Я вижу, как все стараются, но к завтрашнему полудню нам нужно зафиксировать все разделы перед пятничным показом. Если есть блокеры — напишите мне сегодня, разберём вместе.»"
                                    ),
                                    t2(lang, "%10 daha kıdemli ton", "10% more senior tone", "На 10% солиднее") to t2(
                                        lang,
                                        "Aynı metni anlamını bozmadan %10 daha kıdemli ve kararlı bir tonda yeniden yaz.",
                                        "Rewrite the passage to be 10% more senior-level-sounding.",
                                        "Перепиши этот фрагмент на 10% более солидным и руководящим тоном."
                                    ),
                                    t2(lang, "%10 daha sıcak/neşeli ton", "10% more cheerful tone", "На 10% теплее") to t2(
                                        lang,
                                        "Aynı metni yapaylaşmadan %10 daha sıcak ve motive edici bir tonda yeniden yaz.",
                                        "Rewrite the passage to be 10% more cheerful and encouraging.",
                                        "Перепиши этот фрагмент на 10% более тёплым и воодушевляющим тоном."
                                    )
                                )
                                2 -> listOf(
                                    t2(lang, "Zayıf istemi test et (Lincoln)", "Test weak prompt (Lincoln)", "Слабый промпт (Линкольн)") to t2(
                                        lang,
                                        "Abraham Lincoln hakkında bir paragraf yaz.",
                                        "Write me a paragraph about Abraham Lincoln.",
                                        "Напиши мне абзац об Аврааме Линкольне."
                                    ),
                                    t2(lang, "Güçlü İş Kapsamı (Lincoln)", "Strong Scope of Work (Lincoln)", "Сильный Объём работ") to t2(
                                        lang,
                                        "Küçük-orta ölçekli bir şirketin yöneticisiyim ve çalışanlara haftalık bültende 'Haftanın Kısa Bilgisi' yazıyorum. Şirketimiz şu an zor bir dönemden geçiyor; çalışanlara üstü kapalı ve samimi bir umut mesajı vermek için Abraham Lincoln'ün büyük engellere rağmen pes etmediği anlara odaklanan, 80–110 kelimelik tek bir paragraf yaz. Klişe motivasyon sloganları kullanma; gerçekçi ve insani bir tonda olsun.",
                                        "I am the CEO of a small-to-medium company writing a weekly 'CEO's factoid of the week' for employees. Our company is going through a rough patch; write an 80–110 word paragraph about Abraham Lincoln focusing on times he persisted despite major setbacks to offer a subtle, uplifting message. Avoid cliché slogans; keep the tone grounded and human.",
                                        "Я руководитель компании и пишу еженедельную заметку для сотрудников. Сейчас компания проходит трудный период; напиши один абзац (80–110 слов) об Аврааме Линкольне — о его стойкости вопреки крупным неудачам, чтобы тонко поддержать команду. Без шаблонных лозунгов, спокойным человеческим тоном."
                                    ),
                                    t2(lang, "3 netleştirici soru sor", "Ask 3 clarifying Qs", "Задай 3 уточняющих вопроса") to t2(
                                        lang,
                                        "İşe başlamadan önce bu İş Kapsamındaki olası boşlukları yakalamak için bana en az 3 netleştirici soru sor ve yanıtlarıma göre kapsamı güncelle.",
                                        "Before beginning work, ask me at least 3 clarifying questions to catch gaps, and update the Scope of Work with any new insights.",
                                        "Прежде чем приступать, задай минимум 3 уточняющих вопроса о возможных пробелах и обнови Объём работ."
                                    )
                                )
                                else -> listOf(
                                    t2(lang, "İstem Otopsisi çıkar", "Generate Prompt Postmortem", "Сделать Prompt Postmortem") to t2(
                                        lang,
                                        "Tam olarak aradığım çıktı buydu. Gelecekte bu kalitede sonucu 30 deneme yerine ilk seferde alabilmem için tek başına çalışan ayrıntılı bir istem (standalone prompt) yaz.",
                                        "This is exactly what I was looking for. Please write a detailed standalone prompt I can use in the future to elicit this exact work product on the first try.",
                                        "Это именно то, что я искал. Напиши подробный самодостаточный промпт, чтобы в будущем получать такой же результат с первой попытки."
                                    ),
                                    t2(lang, "Mini-ders notu üret", "Create mini-lesson note", "Создать мини-урок") to t2(
                                        lang,
                                        "Harika, şimdi bu becerimin körelmemesi için bunu bir dahaki sefere AI olmadan kendi başıma nasıl yapabileceğimi 5 maddelik kısa bir mini-ders belgesi olarak yaz.",
                                        "Great—now so my own skill doesn't atrophy, write a 5-bullet mini-lesson explaining how I can do this myself next time without AI.",
                                        "Отлично — теперь, чтобы мой навык не притуплялся, напиши краткий мини-урок из 5 пунктов, как сделать это самостоятельно в следующий раз."
                                    )
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                quickStarters.forEach { (chipLabel, promptText) ->
                                    AssistChip(
                                        onClick = { sendLabTurn(promptText) },
                                        label = { Text(chipLabel, fontSize = 12.sp) }
                                    )
                                }
                            }

                            if (labMessages.isNotEmpty() || labStreaming.isNotBlank()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(BgDark)
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    labMessages.forEach { m ->
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (m.isUser) CardAlt else CardDark)
                                                .padding(10.dp)
                                        ) {
                                            Text(
                                                text = if (m.isUser) {
                                                    t2(lang, "Sen", "You", "Вы")
                                                } else {
                                                    m.modelTag.ifBlank { currentModelTag }
                                                },
                                                color = if (m.isUser) CyanAccent else AmberAccent,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            if (m.isUser) {
                                                Text(m.text, color = TextPrimary, fontSize = 13.sp, lineHeight = 19.sp)
                                            } else {
                                                AiMarkdownText(
                                                    markdown = m.text,
                                                    color = TextPrimary,
                                                    fontSize = 13.sp,
                                                    lineHeight = 19.sp
                                                )
                                            }
                                        }
                                    }
                                    if (labStreaming.isNotBlank()) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(CardDark)
                                                .padding(10.dp)
                                        ) {
                                            Text(currentModelTag, color = AmberAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            Spacer(Modifier.height(4.dp))
                                            AiMarkdownText(
                                                markdown = labStreaming,
                                                color = TextPrimary,
                                                fontSize = 13.sp,
                                                lineHeight = 19.sp
                                            )
                                        }
                                    }
                                }
                            }

                            if (labError != null) {
                                Text(labError ?: "", color = RedWarn, fontSize = 12.sp)
                            }

                            if (OfflineTutorRepository.isOfflineMode(engineConfig)) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = BgDark),
                                    border = BorderStroke(1.dp, BorderSubtle)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            t2(
                                                lang,
                                                "Canlı API anahtarı ekli değil: Hazır istemi kopyalayıp ücretsiz bir web sohbetinde deneyebilir, yanıtı aşağıya yapıştırabilir veya Motorlar'dan ücretsiz API anahtarı ekleyebilirsin.",
                                                "No live API key configured: copy the prompt bundle to test in any free web chat and paste the reply below, or add a free API key in Engines.",
                                                "API-ключ не добавлен: скопируйте промпт для проверки в любом бесплатном веб-чате и вставьте ответ ниже, либо добавьте бесплатный ключ в «Движки»."
                                            ),
                                            color = AmberAccent,
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = {
                                                    val bundle = buildString {
                                                        append("SYSTEM:\n").append(labSystemPrompt).append("\n\n")
                                                        labMessages.forEach {
                                                            append(if (it.isUser) "USER: " else "MODEL: ").append(it.text).append("\n")
                                                        }
                                                    }
                                                    clipboard.setText(AnnotatedString(bundle))
                                                    bridgeCopied = true
                                                }
                                            ) {
                                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text(if (bridgeCopied) strings.copiedMsg else strings.copyPrompt, fontSize = 12.sp)
                                            }
                                            TextButton(onClick = onOpenEngineSettings) {
                                                Text(t2(lang, "API Anahtarı Ekle →", "Add API Key →", "Добавить API →"), color = CyanAccent, fontSize = 12.sp)
                                            }
                                        }
                                        OutlinedTextField(
                                            value = bridgePaste,
                                            onValueChange = { bridgePaste = it },
                                            label = { Text(strings.pasteReplyLabel) },
                                            modifier = Modifier.fillMaxWidth(),
                                            minLines = 2
                                        )
                                        Button(
                                            enabled = bridgePaste.isNotBlank(),
                                            onClick = {
                                                labMessages = labMessages + M2ChatMsg(false, bridgePaste.trim(), currentModelTag)
                                                bridgePaste = ""
                                            }
                                        ) { Text(strings.saveCompareBtn) }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = labInput,
                                    onValueChange = { labInput = it },
                                    placeholder = { Text(t2(lang, "Kendi istemini veya röportaj cevabını yaz...", "Write your prompt or interview reply...", "Напишите запрос или ответ...")) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = false,
                                    maxLines = 3
                                )
                                Button(
                                    enabled = !labRunning && labInput.isNotBlank(),
                                    onClick = { sendLabTurn(labInput) }
                                ) {
                                    if (labRunning) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = BgDark)
                                    } else {
                                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                                    }
                                }
                            }

                            // Save run + Add External Reply
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (labMessages.any { !it.isUser }) {
                                    OutlinedButton(
                                        onClick = {
                                            val lastU = labMessages.lastOrNull { it.isUser }?.text ?: ""
                                            val lastMObj = labMessages.lastOrNull { !it.isUser }
                                            val lastM = lastMObj?.text ?: ""
                                            val label = lastMObj?.modelTag?.ifBlank { currentModelTag } ?: currentModelTag
                                            addComparisonEntry(label, labMessages.size, lastU, lastM)
                                        },
                                        modifier = Modifier.weight(1f),
                                        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.6f))
                                    ) {
                                        Text(t2(lang, "Bu Deneyi Kıyaslamaya Kaydet", "Save Run to Comparison", "Сохранить в сравнение"), fontSize = 12.sp)
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        showExternalAdd = !showExternalAdd
                                        if (showExternalAdd && externalPush.isBlank()) {
                                            externalPush = labMessages.lastOrNull { it.isUser }?.text ?: ""
                                        }
                                        externalCopied = false
                                    },
                                    border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.6f))
                                ) {
                                    Icon(
                                        if (showExternalAdd) Icons.Default.Close else Icons.Default.Add,
                                        contentDescription = null,
                                        tint = AmberAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(t2(lang, "Harici Yanıt Ekle", "Add External Reply", "Внешний ответ"), color = AmberAccent, fontSize = 12.sp)
                                }
                            }

                            if (saveFeedback != null) {
                                val (ok, msg) = saveFeedback!!
                                Text(text = msg, color = if (ok) GreenOk else AmberAccent, fontSize = 12.sp)
                            }

                            if (showExternalAdd) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = BgDark),
                                    border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.45f)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = t2(lang, "Ücretsiz Web Sohbetinden Yanıt Ekle", "Paste Reply from Free Web Chat", "Вставить ответ из бесплатного веб-чата"),
                                            color = AmberAccent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            listOf("ChatGPT Free", "Claude Free", "DeepSeek Free", "OpenRouter Free").forEach { preset ->
                                                FilterChip(
                                                    selected = externalLabel == preset,
                                                    onClick = { externalLabel = preset },
                                                    label = { Text(preset, fontSize = 11.sp) }
                                                )
                                            }
                                        }
                                        OutlinedTextField(
                                            value = externalLabel,
                                            onValueChange = { externalLabel = it },
                                            label = { Text(t2(lang, "Model / Araç Etiketi", "Model / Tool Label", "Название модели")) },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                val pushForCopy = externalPush.ifBlank { labMessages.lastOrNull { it.isUser }?.text ?: "" }
                                                val bundle = buildString {
                                                    append(labSystemPrompt.trim()).append("\n\n")
                                                    if (pushForCopy.isNotBlank()) append("---\n").append(pushForCopy.trim())
                                                }
                                                clipboard.setText(AnnotatedString(bundle))
                                                externalCopied = true
                                            }
                                        ) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                if (externalCopied) strings.copiedMsg else t2(lang, "Talimat + İstemi Kopyala", "Copy System + Prompt", "Копировать правило + запрос"),
                                                fontSize = 12.sp
                                            )
                                        }
                                        OutlinedTextField(
                                            value = externalPush,
                                            onValueChange = { externalPush = it },
                                            label = { Text(t2(lang, "Gönderdiğin İstem", "Prompt Sent", "Отправленный запрос")) },
                                            modifier = Modifier.fillMaxWidth(),
                                            minLines = 2,
                                            maxLines = 4
                                        )
                                        OutlinedTextField(
                                            value = externalReply,
                                            onValueChange = { externalReply = it },
                                            label = { Text(t2(lang, "Aldığın Yanıtı Buraya Yapıştır", "Paste Model Reply Here", "Вставьте ответ модели")) },
                                            modifier = Modifier.fillMaxWidth(),
                                            minLines = 3,
                                            maxLines = 8
                                        )
                                        Button(
                                            enabled = externalReply.isNotBlank(),
                                            onClick = {
                                                addComparisonEntry(externalLabel, 1, externalPush, externalReply)
                                                externalReply = ""
                                            }
                                        ) { Text(t2(lang, "Kıyaslama Listesine Ekle", "Add to Comparison List", "Добавить в сравнение")) }
                                    }
                                }
                            }

                            if (compareEntries.isNotEmpty()) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = t2(lang, "Kaydedilen Kıyaslamalar (${compareEntries.size}):", "Saved Comparisons (${compareEntries.size}):", "Сохранённые сравнения (${compareEntries.size}):"),
                                            color = GreenOk,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        TextButton(onClick = { compareEntries = emptyList(); saveFeedback = null }) {
                                            Text(t2(lang, "Tümünü Temizle", "Clear All", "Очистить всё"), color = RedWarn, fontSize = 12.sp)
                                        }
                                    }
                                    compareEntries.forEachIndexed { i, entry ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = CardDefaults.cardColors(containerColor = BgDark),
                                            border = BorderStroke(1.dp, BorderSubtle),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    val turnLabel = t2(lang, "${entry.turnsCount} mesaj", "${entry.turnsCount} msg", "${entry.turnsCount} сообщ.")
                                                    Text(
                                                        text = "#${i + 1} • ${entry.providerLabel} ($turnLabel)",
                                                        color = CyanAccent,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    IconButton(
                                                        onClick = { compareEntries = compareEntries.filterNot { it.id == entry.id } },
                                                        modifier = Modifier.size(28.dp)
                                                    ) {
                                                        Icon(Icons.Default.Delete, contentDescription = t2(lang, "Sil", "Delete", "Удалить"), tint = TextMuted, modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                                if (entry.lastUserPush.isNotBlank()) {
                                                    Text(
                                                        text = "${t2(lang, "İstem:", "Prompt:", "Запрос:")} ${entry.lastUserPush}",
                                                        color = TextMuted,
                                                        fontSize = 12.sp,
                                                        lineHeight = 17.sp
                                                    )
                                                }
                                                AiMarkdownText(
                                                    markdown = entry.lastModelReply,
                                                    color = TextPrimary,
                                                    fontSize = 12.sp,
                                                    lineHeight = 18.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // =====================================================
                    // PART 3: Reflection (Assignment 2 Part 3 + Lecture 2 Themes)
                    // =====================================================
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CardDark),
                        border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = t2(lang, "Assignment 2 • Bölüm 3: Refleksiyon (Öz-Değerlendirme)", "Assignment 2 • Part 3: Reflection", "Assignment 2 • Часть 3: Рефлексия"),
                                color = AmberAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                FilterChip(
                                    selected = reflectionTab == 0,
                                    onClick = { reflectionTab = 0 },
                                    label = { Text(t2(lang, "1. Duman Dedektörü", "1. Smoke Detector", "1. Детектор навыка"), fontSize = 12.sp) }
                                )
                                FilterChip(
                                    selected = reflectionTab == 1,
                                    onClick = { reflectionTab = 1 },
                                    label = { Text(t2(lang, "2. Bağımsız Ses", "2. Independent Voice", "2. Свой голос"), fontSize = 12.sp) }
                                )
                                FilterChip(
                                    selected = reflectionTab == 2,
                                    onClick = { reflectionTab = 2 },
                                    label = { Text(t2(lang, "3. Güven & Kanıt", "3. Trust & Evidence", "3. Доверие и факты"), fontSize = 12.sp) }
                                )
                            }

                            val currentQuestion = when (reflectionTab) {
                                0 -> t2(
                                    lang,
                                    "Assignment 2 Bölüm 3 (4–5 cümle): (1) AI yardımı kullanırken keskin tutmak istediğin, şu an sahip olduğun bir becerin nedir? (2) Bu beceri yavaş ve sinsi biçimde körelmeye başladığında sana erken uyarı verecek nasıl bir dışsal 'duman dedektörü' kurabilirsin?",
                                    "Assignment 2 Part 3 (4–5 sentences): (1) What is one skill you currently have that you want to keep sharp while using AI assistance? (2) What external 'smoke detector' mechanism could warn you when that skill is slowly, subtly dulling?",
                                    "Assignment 2 Часть 3 (4–5 предложений): (1) Какой свой навык вы хотите сохранить острым, используя ИИ? (2) Какой внешний «детектор дыма» вовремя предупредит вас, что навык незаметно притупляется?"
                                )
                                1 -> t2(
                                    lang,
                                    "Slayt 34 (Audre Lorde) Refleksiyonu: Kendi işinde veya yazında AI'ın en kalın ortalama çizgilerine sürüklenip sesini kaybetmemek için hangi somut temellendirme (grounding) örneklerini ve kişisel kısıtları baştan koymalısın?",
                                    "Slide 34 (Audre Lorde) Reflection: In your own work or writing, what concrete grounding samples and personal constraints will keep AI from pulling you down its thickest average lines?",
                                    "Рефлексия (слайд 34, Одри Лорд): какие конкретные образцы заземления и личные ограничения уберегут ваш стиль от скатывания в усреднённый шаблон ИИ?"
                                )
                                else -> t2(
                                    lang,
                                    "Slayt 17–20 Refleksiyonu: Günlük hayatında AI kullandığın kritik bir işi seç. Bu işte modele 'Emin misin?' diye sormak yerine hangi iki gözlemlenebilirlik kontrolünü (ör. kayıt sayısı, geri okutma, kaynak açma) zorunlu kılarsın?",
                                    "Slides 17–20 Reflection: Pick a high-stakes task where you use AI. Instead of asking 'Are you sure?', what two concrete observability checks (counts, echo-backs, source checks) will you require?",
                                    "Рефлексия (слайды 17–20): выберите важную задачу с ИИ. Какие две конкретные проверки наблюдаемости вы введёте вместо вопроса «Ты уверен?»?"
                                )
                            }

                            Text(currentQuestion, color = TextPrimary, fontSize = 13.sp, lineHeight = 19.sp)

                            val currentVal = when (reflectionTab) {
                                0 -> reflectionSmoke
                                1 -> reflectionVoice
                                else -> reflectionTrust
                            }
                            OutlinedTextField(
                                value = currentVal,
                                onValueChange = { v ->
                                    when (reflectionTab) {
                                        0 -> reflectionSmoke = v
                                        1 -> reflectionVoice = v
                                        else -> reflectionTrust = v
                                    }
                                },
                                label = { Text(t2(lang, "Kendi düşünceni yaz...", "Write your own reflection...", "Напишите свои мысли...")) },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 4
                            )

                            val isOffline = OfflineTutorRepository.isOfflineMode(engineConfig)
                            Button(
                                enabled = !reflectionRunning && currentVal.isNotBlank() && !isOffline,
                                onClick = {
                                    reflectionRunning = true
                                    reflectionFeedback = ""
                                    val targetLang = when (lang) {
                                        AppLang.TR -> "Turkish"
                                        AppLang.EN -> "English"
                                        AppLang.RU -> "Russian"
                                    }
                                    scope.launch {
                                        var latestStream = ""
                                        val res = client.generateStreaming(
                                            config = engineConfig,
                                            systemPrompt = "You are a Stanford CS193T Week 2 tutorial TA responding in $targetLang. Do NOT rewrite the student's reflection. Point out 1 strong concrete idea in their plan, 1 realistic blind spot (e.g., an alarm that relies only on willpower), and ask 1 sharp follow-up question.",
                                            userPrompt = "Question: $currentQuestion\n\nStudent Reflection:\n$currentVal",
                                            temperature = 0.5,
                                            maxTokens = 700,
                                            onChunk = { c ->
                                                latestStream = mergeM2StreamChunk(latestStream, c)
                                                val s = latestStream
                                                mainHandler.post { reflectionFeedback = s }
                                            }
                                        )
                                        if (res.error != null && latestStream.isEmpty()) {
                                            reflectionFeedback = res.error ?: ""
                                        }
                                        reflectionRunning = false
                                    }
                                }
                            ) {
                                if (reflectionRunning) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = BgDark)
                                } else {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(t2(lang, "Asistana (TA) Değerlendirt", "Get TA Tutorial Critique", "Получить разбор ассистента"))
                                }
                            }
                            if (isOffline) {
                                Text(
                                    t2(lang, "Not: Canlı TA geri bildirimi için Motorlar'dan ücretsiz bir API anahtarı ekleyebilirsin; notların oturum boyunca burada saklanır.", "Note: Add a free API key in Engines for live TA critique; your notes stay saved here during the session.", "Совет: для живого разбора от ассистента добавьте бесплатный API-ключ в «Движки»."),
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }

                            if (reflectionFeedback.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(BgDark)
                                        .padding(12.dp)
                                ) {
                                    AiMarkdownText(
                                        markdown = reflectionFeedback,
                                        color = TextPrimary,
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }

            else -> {
                if (OfflineTutorRepository.isOfflineMode(engineConfig)) {
                    OfflineTutorPanel(
                        moduleId = 2,
                        lang = lang,
                        isWide = isWide,
                        fullLessonMode = fullLessonMode,
                        onFullLessonModeChange = { fullLessonMode = it },
                        session = Module2SessionState.offlineTutorSession,
                        scrollState = tutorScroll,
                        onOpenEngineSettings = onOpenEngineSettings
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = if (isWide) 24.dp else 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = fullLessonMode,
                                    onClick = { fullLessonMode = true },
                                    label = { Text(t2(lang, "Tam Ders Modu", "Full Lesson Mode", "Полный урок")) }
                                )
                                FilterChip(
                                    selected = !fullLessonMode,
                                    onClick = { fullLessonMode = false },
                                    label = { Text(t2(lang, "Hızlı Özet", "Quick Summary", "Кратко")) }
                                )
                            }
                            if (tutorMessages.isNotEmpty()) {
                                TextButton(onClick = { tutorMessages = emptyList(); tutorStreaming = ""; tutorError = null }) {
                                    Text(t2(lang, "Sıfırla", "Reset", "Сброс"), color = AmberAccent, fontSize = 12.sp)
                                }
                            }
                        }

                        val starterChips = listOf(
                            t2(lang, "2. dersi sıfırdan, tam derinlikte adım adım anlat", "Teach Lecture 2 from scratch in full depth", "Объясни Лекцию 2 с нуля и глубоко"),
                            t2(lang, "Modele 'Ne kadar eminsin?' diye neden sorulmaz?", "Why shouldn't you ask 'How confident are you?'", "Почему нельзя спрашивать «Насколько ты уверен?»"),
                            t2(lang, "Bağlam çürümesi ve 'ortada kaybolma' nasıl önlenir?", "How do I prevent Context Rot & Lost in the Middle?", "Как избежать гниения контекста и потери середины?"),
                            t2(lang, "Bana Lecture 2'den 3 zorlu soru sor", "Quiz me with 3 tough Lecture 2 questions", "Задай 3 сложных вопроса по Лекции 2")
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            starterChips.forEach { q ->
                                AssistChip(
                                    onClick = { sendTutorTurn(q) },
                                    label = { Text(q, fontSize = 12.sp) }
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(tutorScroll),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (tutorMessages.isEmpty() && tutorStreaming.isBlank()) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = CardDark),
                                    border = BorderStroke(1.dp, BorderSubtle)
                                ) {
                                    Text(
                                        text = if (fullLessonMode) {
                                            t2(
                                                lang,
                                                "Eğitmen şu an Tam Ders modunda. Stanford CS193T Lecture 2'nin (40 slayt + 76 dk ders kaydı + Assignment 2) tamamına bağlı kalarak derinlemesine anlatır. Yukarıdan bir konu seç veya aşağıya sorunu yaz.",
                                                "Tutor is in Full Lesson mode—grounded in all 40 slides, the 76-minute lecture, and Assignment 2 with full university depth. Pick a prompt above or ask below.",
                                                "Тренер в режиме Полного урока — строго по 40 слайдам, 76-минутной записи и Assignment 2. Выберите тему выше или задайте вопрос."
                                            )
                                        } else {
                                            t2(
                                                lang,
                                                "Eğitmen şu an Hızlı Özet modunda (3–5 cümlelik net tekrar). Derin anlatım için yukarıdan 'Tam Ders Modu'na geçebilirsin.",
                                                "Tutor is in Quick Summary mode (3–5 concise sentences). Switch to 'Full Lesson Mode' above for full lecture depth.",
                                                "Тренер в кратком режиме (3–5 предложений). Переключитесь на «Полный урок» для глубокого разбора."
                                            )
                                        },
                                        color = TextMuted,
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }

                            tutorMessages.forEach { msg ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = if (msg.isUser) CardAlt else CardDark),
                                    border = BorderStroke(1.dp, if (msg.isUser) CyanAccent.copy(alpha = 0.4f) else BorderSubtle),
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
                                                t2(lang, "Sen", "You", "Вы")
                                            } else {
                                                val base = t2(lang, "CS193T Eğitmen", "CS193T Tutor", "Тренер CS193T")
                                                if (msg.modelTag.isNotBlank()) "$base • ${msg.modelTag}" else base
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

                            if (tutorStreaming.isNotBlank()) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CardDark),
                                    border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            t2(lang, "CS193T Eğitmen (yazıyor...)", "CS193T Tutor (streaming...)", "Тренер CS193T (печатает...)"),
                                            color = AmberAccent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        AiMarkdownText(
                                            markdown = tutorStreaming,
                                            color = TextPrimary,
                                            fontSize = 14.sp,
                                            lineHeight = 21.sp
                                        )
                                    }
                                }
                            }

                            if (tutorError != null) {
                                Text(tutorError ?: "", color = RedWarn, fontSize = 12.sp)
                            }
                        }

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Button(
                                enabled = !tutorRunning,
                                onClick = { sendTutorTurn(t2(lang, "Harika, bir sonraki kavrama tam derinlikte devam et.", "Continue to the next concept in full depth.", "Продолжай к следующей теме подробно.")) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) { Text(t2(lang, "Devam Et →", "Continue →", "Далее →"), fontSize = 12.sp) }

                            OutlinedButton(
                                enabled = !tutorRunning,
                                onClick = { sendTutorTurn(t2(lang, "Son anlattığın konuyu daha da derinleştir: mekanizmayı ve dersteki örneği aç.", "Go deeper on that last point: unpack the mechanism and lecture example.", "Разбери последний пункт глубже с механизмом и примером из лекции.")) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) { Text(t2(lang, "Derinleştir", "Go Deeper", "Глубже"), fontSize = 12.sp) }

                            OutlinedButton(
                                enabled = !tutorRunning,
                                onClick = { sendTutorTurn(t2(lang, "Bunu gerçek hayattan somut bir örnekle göster.", "Show a concrete real-world example of this.", "Приведи конкретный пример из жизни.")) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) { Text(t2(lang, "Örnek Ver", "Example", "Пример"), fontSize = 12.sp) }

                            OutlinedButton(
                                enabled = !tutorRunning,
                                onClick = { sendTutorTurn(t2(lang, "Aynı fikri hiç jargon kullanmadan daha sade anlat.", "Explain the same idea more simply without jargon.", "Объясни ту же мысль проще, без жаргона.")) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) { Text(t2(lang, "Basitleştir", "Simplify", "Проще"), fontSize = 12.sp) }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = tutorInput,
                                onValueChange = { tutorInput = it },
                                placeholder = { Text(t2(lang, "Soru veya cevabını yaz...", "Write your question or answer...", "Напишите вопрос или ответ...")) },
                                modifier = Modifier.weight(1f),
                                maxLines = 3
                            )
                            Button(
                                enabled = !tutorRunning && tutorInput.isNotBlank(),
                                onClick = { sendTutorTurn(tutorInput) }
                            ) {
                                if (tutorRunning) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = BgDark)
                                } else {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// 4 INTERACTIVE DIAGRAMS FOR MODULE 2 (ALL FULL-WIDTH, SESSION-PERSISTED)
// =========================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DiagramM2ScopeCompare(lang: AppLang) {
    var strongMode by Module2SessionState.diagScopeStrong

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardAlt),
        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = t2(
                    lang,
                    "ETKİLEŞİMLİ ŞEMA 1 • İş Kapsamı (Scope of Work): Ham İstem vs. 5 Sütun (Slayt 12 & Ödev 2)",
                    "INTERACTIVE DIAGRAM 1 • Scope of Work: Weak vs. 5-Part Brief (Slide 12 & Assignment 2)",
                    "ИНТЕРАКТИВНАЯ СХЕМА 1 • Объём работ: слабый vs. 5-пунктовый бриф (Слайд 12)"
                ),
                color = AmberAccent,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !strongMode,
                    onClick = { strongMode = false },
                    label = { Text(t2(lang, "1. Ham İstem (Kalın Çizgi)", "1. Bare Prompt (Thick Lines)", "1. Голый промпт"), fontSize = 12.sp) }
                )
                FilterChip(
                    selected = strongMode,
                    onClick = { strongMode = true },
                    label = { Text(t2(lang, "2. Tam İş Kapsamı (5 Sütun)", "2. Detailed Scope of Work", "2. Полный Объём работ"), fontSize = 12.sp) }
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(BgDark)
                    .padding(12.dp)
            ) {
                if (!strongMode) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = t2(
                                lang,
                                "\"Abraham Lincoln hakkında bir paragraf yaz.\"",
                                "\"Write me a paragraph about Abraham Lincoln.\"",
                                "«Напиши мне абзац об Аврааме Линкольне.»"
                            ),
                            color = RedWarn,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = t2(
                                lang,
                                "Sonuç: Model en kalın ortalama olasılık çizgilerine akar — herkesin bildiği ansiklopedik ve ruhsuz bir biyografi özeti üretir (Ne/Kim/Neden/Nasıl/Kriter eksik).",
                                "Result: The model drifts along its thickest default probability lines—producing a generic textbook bio with no audience, voice, or goal.",
                                "Итог: модель течёт по самым толстым шаблонным линиям и выдаёт безликий абзац из энциклопедии."
                            ),
                            color = TextMuted,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        val rows = listOf(
                            t2(lang, "Kim (Who):", "Who:", "Кто:") to t2(lang, "Küçük-orta şirket CEO'su → zor dönemden geçen çalışanlara", "Small-to-medium company CEO → employees in a rough patch", "CEO небольшой компании → сотрудникам в трудный период"),
                            t2(lang, "Ne (What):", "What:", "Что:") to t2(lang, "Haftalık bülten için Abraham Lincoln'ün büyük engellere rağmen yılmadığı anlara odaklanan 1 paragraf", "1 weekly-newsletter paragraph on Lincoln persisting through major setbacks", "1 абзац о стойкости Линкольна вопреки крупным неудачам"),
                            t2(lang, "Neden (Why):", "Why:", "Зачем:") to t2(lang, "Ekibe üstü kapalı ve samimi bir umut mesajı vermek", "Provide a subtle, uplifting message to the workforce", "Деликатно поддержать и воодушевить команду"),
                            t2(lang, "Nasıl (How):", "How:", "Как:") to t2(lang, "Temellendirme (Grounding): benim sesimi yakalamak için ekli 20 eski bülten örneği", "Grounding: 20 past sample newsletters to match my writing voice", "Заземление: 20 образцов прошлых рассылок для сохранения моего голоса"),
                            t2(lang, "Ölçüt (Rubric):", "Rubric:", "Критерии:") to t2(lang, "Klişesiz, tek paragraf, şirket bülteni tonuna tam uyumlu", "Subtle, grounded, fits the CEO newsletter voice on the first try", "Без штампов, один абзац, точно в тоне компании")
                        )
                        rows.forEach { (k, v) ->
                            Text(
                                text = "$k $v",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }
                        Text(
                            text = t2(
                                lang,
                                "Etki: Model hangi seviyede olursa olsun bu 5 sütun onu kalın klişe çizgilerinden çıkarıp senin işine özel bir sonuca çeker.",
                                "Impact: Regardless of model tier, these 5 specifics pull generation off generic thick lines into custom-fit output.",
                                "Эффект: независимо от модели, 5 конкретных рамок уводят её от клише к точному результату."
                            ),
                            color = GreenOk,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagramM2Observability(lang: AppLang) {
    var afterCheck by Module2SessionState.diagObsAfter

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardAlt),
        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = t2(
                    lang,
                    "ETKİLEŞİMLİ ŞEMA 2 • Gözlemlenebilirlik: 20 Sayfalık PDF Vakası (Slayt 18–19)",
                    "INTERACTIVE DIAGRAM 2 • Observability: The 20-Page PDF Truncation Catch (Slides 18–19)",
                    "ИНТЕРАКТИВНАЯ СХЕМА 2 • Наблюдаемость: случай с обрезкой PDF на 20 стр. (Слайды 18–19)"
                ),
                color = AmberAccent,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !afterCheck,
                    onClick = { afterCheck = false },
                    label = { Text(t2(lang, "Önce (Kontrolsüz)", "Before (No Check)", "До (без проверки)"), fontSize = 12.sp) }
                )
                FilterChip(
                    selected = afterCheck,
                    onClick = { afterCheck = true },
                    label = { Text(t2(lang, "Sonra (+ Kayıt Sayısı Kontrolü)", "After (+ Total Count Check)", "После (+ число записей)"), fontSize = 12.sp) }
                )
            }

            // Visual bar showing 20/120 pages silently read
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(BgDark)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        t2(lang, "Gerçek PDF: 120 sayfa / 120 öğrenci profili", "Actual PDF: 120 pages / 120 student profiles", "Реальный PDF: 120 страниц / 120 профилей"),
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        t2(lang, "Okunan: 20 sayfa (%17)", "Read: 20 pages (17%)", "Прочитано: 20 стр. (17%)"),
                        color = RedWarn,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(RedWarn.copy(alpha = 0.25f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.17f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(6.dp))
                            .background(AmberAccent)
                    )
                }

                if (!afterCheck) {
                    Text(
                        text = t2(
                            lang,
                            "İstem: \"Bu PDF'i incele; en yaygın 5 bölümü ve sınıf yüzdelerini raporla.\"\n\nÇıktı: Son derece kendinden emin yüzdeler verir — ama PDF okuyucunun 20 sayfada kesildiğini gizler! Yanlış veriye güvenme riski çok yüksektir.",
                            "Prompt: \"Review this PDF and report the top 5 majors and degree percentages.\"\n\nOutput: Returns confident-looking percentages while silently hiding that its PDF tool stopped at page 20!",
                            "Промпт: «Изучи PDF и выведи топ-5 специальностей в процентах.»\n\nИтог: выдаёт уверенные проценты, молча скрыв, что инструмент оборвал чтение на 20-й странице!"
                        ),
                        color = RedWarn,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                } else {
                    Text(
                        text = t2(
                            lang,
                            "İstem: \"Önce dosyada bulduğun toplam öğrenci sayısını yaz. Sonra en yaygın 5 bölümü ve yüzdeleri raporla.\"\n\nÇıktı: \"Toplam 20 öğrenci bulundu...\" → Hata 1 saniyede yakalandı! Süreci kara kutudan görünür sohbete çıkararak sessiz kesintiyi anında fark ettin.",
                            "Prompt: \"Tell me the total number of students you found in the file. Then report the top 5 majors and percentages.\"\n\nOutput: \"Found 20 students total...\" → Silent truncation caught in 1 second!",
                            "Промпт: «Сначала назови общее число найденных студентов, затем посчитай проценты.»\n\nИтог: «Найдено 20 студентов...» → Скрытая обрезка поймана за 1 секунду!"
                        ),
                        color = GreenOk,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DiagramM2LostInMiddle(lang: AppLang) {
    var mode by Module2SessionState.diagContextMode

    val modeLabels = listOf(
        t2(lang, "Kural Ortada (Kayıp)", "Rule in Middle (Lost)", "Правило в середине"),
        t2(lang, "Kural Başta / Sonda (Güçlü)", "Rule at Start/End (Strong)", "В начале / конце"),
        t2(lang, "Karışık Sohbet (Bağlam Çürümesi)", "Mixed Chat (Context Rot)", "Смешанный чат (Rot)")
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardAlt),
        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = t2(
                    lang,
                    "ETKİLEŞİMLİ ŞEMA 3 • Bağlam Dikkat Eğrisi: Lost in the Middle & Context Rot (Slayt 27–29)",
                    "INTERACTIVE DIAGRAM 3 • Attention U-Curve: Lost in the Middle & Context Rot (Slides 27–29)",
                    "ИНТЕРАКТИВНАЯ СХЕМА 3 • Кривая внимания: Lost in the Middle и Context Rot (Слайды 27–29)"
                ),
                color = AmberAccent,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                modeLabels.forEachIndexed { idx, lbl ->
                    FilterChip(
                        selected = mode == idx,
                        onClick = { mode = idx },
                        label = { Text(lbl, fontSize = 12.sp) }
                    )
                }
            }

            // U-shaped Primacy + Recency attention curve on Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(BgDark)
            ) {
                val w = size.width
                val h = size.height
                val padX = w * 0.08f
                val topY = h * 0.18f
                val midY = if (mode == 2) h * 0.86f else h * 0.78f
                val endY = h * 0.22f

                val path = Path().apply {
                    moveTo(padX, topY)
                    cubicTo(
                        w * 0.28f, midY,
                        w * 0.72f, midY,
                        w - padX, endY
                    )
                }
                drawPath(
                    path = path,
                    color = if (mode == 2) RedWarn else CyanAccent,
                    style = Stroke(width = 5f)
                )

                // Highlight marker(s) for where key rule sits
                when (mode) {
                    0 -> {
                        // Buried in middle (low attention)
                        drawCircle(color = RedWarn, radius = 12f, center = Offset(w * 0.50f, midY - 6f))
                    }
                    1 -> {
                        // Anchored at start & end (high attention)
                        drawCircle(color = GreenOk, radius = 12f, center = Offset(padX + 10f, topY + 4f))
                        drawCircle(color = GreenOk, radius = 12f, center = Offset(w - padX - 10f, endY + 4f))
                    }
                    else -> {
                        // Noisy unrelated topics polluting context
                        drawCircle(color = AmberAccent, radius = 9f, center = Offset(w * 0.30f, h * 0.55f))
                        drawCircle(color = AmberAccent, radius = 9f, center = Offset(w * 0.50f, h * 0.68f))
                        drawCircle(color = RedWarn, radius = 10f, center = Offset(w * 0.70f, h * 0.55f))
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(t2(lang, "Başlangıç (Öncelik)", "Start (Primacy)", "Начало (Primacy)"), color = GreenOk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(t2(lang, "Orta (Zayıf Dikkat)", "Middle (Weak)", "Середина (слабо)"), color = RedWarn, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(t2(lang, "Son (Yenilik)", "End (Recency)", "Конец (Recency)"), color = GreenOk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Text(
                text = when (mode) {
                    0 -> t2(
                        lang,
                        "Kırmızı nokta: Kritik kısıt 12 paragraflık istemin ortasına gömülü. Öncelik ve yenilik önyargısı nedeniyle model ortadaki kuralı kolayca atlar (Percy Liang / Stanford 2023).",
                        "Red dot: Critical rule buried mid-prompt. Primacy and recency bias starve the middle, causing missed instructions (Percy Liang / Stanford 2023).",
                        "Красная точка: важное правило зарыто в середине длинного промпта и легко игнорируется."
                    )
                    1 -> t2(
                        lang,
                        "Yeşil noktalar: En kritik kurallar ve başarı ölçütü (Rubric) en başa veya en sona yerleştirildi → Transformer dikkati en yüksek bölgede çalışır.",
                        "Green dots: Key constraints and rubric anchored at the very start or very end → maximum attention stability.",
                        "Зелёные точки: ключевые правила закреплены в начале и конце → максимальное внимание модели."
                    )
                    else -> t2(
                        lang,
                        "Bağlam Çürümesi: İlişki tavsiyesi + köri tarifi + kalkülüs (veya haftalar önceki SüngerBob benzetmesi) her turda yeniden işlenir → odak sulanır ve gereksiz token/enerji yanar. Çözüm: Yeni Konu, Yeni Sohbet!",
                        "Context Rot: Relationship advice + curry recipe + calculus (or an old SpongeBob side joke) re-sent every turn → diluted focus & wasted tokens. Fix: New Topic, New Chat!",
                        "Гниение контекста: отношения + рецепт карри + матанализ (или старая шутка про Губку Боба) пересылаются на каждом шаге. Решение: новая тема — новый чат!"
                    )
                },
                color = if (mode == 1) GreenOk else if (mode == 0) AmberAccent else RedWarn,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DiagramM2ResourceMatcher(lang: AppLang) {
    var taskIdx by Module2SessionState.diagResourceTask

    val tasks = listOf(
        t2(lang, "37 × 45 çarpımı", "37 × 45 math", "37 × 45"),
        t2(lang, "Belgede kelime bulma", "Find word in doc", "Найти слово"),
        t2(lang, "510 → 500 kelime kısalt", "Trim 510 → 500 words", "Сократить 510 → 500"),
        t2(lang, "Karmaşık bütçe & kapsam", "Complex budget & brief", "Сложный бюджет")
    )

    val (tool, costPct, costColor, reason) = when (taskIdx) {
        0 -> QuadM2(
            t2(lang, "Önerilen Araç: Basit Hesap Makinesi (LLM kullanma)", "Recommended: Plain Calculator (Skip LLM)", "Рекомендуется: обычный калькулятор (без LLM)"),
            0.05f,
            GreenOk,
            t2(lang, "LLM'ler aritmetik için fazla pahalı ve olasılıksaldır; hesap makinesi anında, kesin ve sıfır tokenla çözer.", "LLMs add zero value for basic arithmetic—a calculator is instant, exact, and zero-token.", "LLM здесь не нужен: калькулятор мгновенен, точен и не тратит токены.")
        )
        1 -> QuadM2(
            t2(lang, "Önerilen Araç: Ctrl+F / Belge İçi Arama (LLM kullanma)", "Recommended: Ctrl+F / Plain Search (Skip LLM)", "Рекомендуется: Ctrl+F / обычный поиск"),
            0.08f,
            GreenOk,
            t2(lang, "Aradığın kelimeyi biliyorsan tüm belgeyi LLM'e yüklemek yerine Ctrl+F kullan; sıfır halüsinasyon ve sıfır token maliyeti.", "When you know the exact word, Ctrl+F beats feeding the entire file into an LLM.", "Если знаете слово, Ctrl+F быстрее, точнее и не сжигает токены.")
        )
        2 -> QuadM2(
            t2(lang, "Önerilen Araç: Hafif / Hızlı Model (Düşük Efor, Düz Metin)", "Recommended: Fast/Light Model (Low Effort, Plain Text)", "Рекомендуется: лёгкая быстрая модель (текст, не скриншот)"),
            0.30f,
            CyanAccent,
            t2(lang, "10 kelime kısaltmak veya yazım düzeltmek için ağır 'Thinking' modunu açma ve ekran görüntüsü yerine düz metin yapıştır.", "Don't crank max reasoning effort just to trim 10 words—and paste text rather than a screenshot.", "Не включайте тяжёлый режим мышления ради правки 10 слов и вставляйте текст, а не скриншот.")
        )
        else -> QuadM2(
            t2(lang, "Önerilen Araç: Güçlü Akıl Yürütme Modeli + Temellendirme", "Recommended: Frontier Reasoning Model + Grounding", "Рекомендуется: сильная рассуждающая модель + заземление"),
            0.85f,
            AmberAccent,
            t2(lang, "Çok kriterli ödünleşim, kapsam analizi ve üslup incelemesinde yüksek eforlu model + gözlemlenebilirlik kontrolleri hakkını verir.", "Multi-criteria tradeoffs, Scope of Work analysis, and deep critique genuinely justify higher reasoning effort.", "Многокритериальные компромиссы и глубокий разбор действительно оправдывают сильную модель.")
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardAlt),
        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = t2(
                    lang,
                    "ETKİLEŞİMLİ ŞEMA 4 • Göreve Uygun Araç & Kaynak Eşleştirici (Slayt 31–32)",
                    "INTERACTIVE DIAGRAM 4 • Task-to-Tool & Effort Matcher (Slides 31–32)",
                    "ИНТЕРАКТИВНАЯ СХЕМА 4 • Выбор инструмента и мощности под задачу (Слайды 31–32)"
                ),
                color = AmberAccent,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                tasks.forEachIndexed { idx, lbl ->
                    FilterChip(
                        selected = taskIdx == idx,
                        onClick = { taskIdx = idx },
                        label = { Text(lbl, fontSize = 12.sp) }
                    )
                }
            }
            Text(tool, color = costColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(t2(lang, "Gereken Token / Enerji Eforu", "Appropriate Token / Energy Effort", "Необходимый расход токенов / энергии"), color = TextMuted, fontSize = 11.sp)
                Text("${(costPct * 100).toInt()}%", color = costColor, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(BgDark)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(costPct)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(5.dp))
                        .background(costColor)
                )
            }
            Text(reason, color = TextPrimary, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

private data class QuadM2<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
