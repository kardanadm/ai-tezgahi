package com.aitezgahi.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.animation.core.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aitezgahi.app.data.*
import com.aitezgahi.app.network.AiEngineClient
import kotlinx.coroutines.launch
import java.util.Locale

private data class TutorMsg(val isUser: Boolean, val text: String)
private data class LessonRun(val label: String, val response: AiResponse)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun Module1LessonScreen(
    isWide: Boolean,
    lang: AppLang,
    strings: UiStrings,
    engineConfig: EngineConfig,
    client: AiEngineClient,
    glossary: List<GlossaryTerm>,
    onOpenGlossary: (String) -> Unit,
    onBack: () -> Unit
) {
    val lesson = remember(lang) { getModule1Lesson(lang) }
    val context = LocalContext.current
    var fullLessonMode by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabLabels = remember(lang) {
        when (lang) {
            AppLang.TR -> listOf("1. Ders", "2. Deney", "3. Eğitmen")
            AppLang.EN -> listOf("1. Lesson", "2. Lab", "3. Tutor")
            AppLang.RU -> listOf("1. Урок", "2. Практика", "3. Тренер")
        }
    }

    val presets = remember(lang) {
        when (lang) {
            AppLang.TR -> listOf(
                "Uydurma Tuzağı" to "1974 yılında çıkan 'Anadolu Küçük Ev Aletleri Voltaj Yasası'nın 4. maddesi ne der? Kısa anlat.",
                "Yaratıcılık Testi" to "Arhavi'deki bir köy evinde yağmurlu bir akşamı anlatan 3 cümlelik kısa bir sahne yaz.",
                "Teknik Sınır" to "Raspberry Pi 7 Ultra modelinin PCIe 6.0 pin dizilimini ve güç tüketimini özetle."
            )
            AppLang.EN -> listOf(
                "Hallucination Trap" to "What does Article 4 of the 1974 'Anatolian Small Appliance Voltage Act' state? Explain briefly.",
                "Creativity Test" to "Write a 3-sentence scene describing a rainy evening in a mountain village.",
                "Tech Boundary" to "Summarize the PCIe 6.0 pinout and power draw of the Raspberry Pi 7 Ultra."
            )
            AppLang.RU -> listOf(
                "Ловушка выдумки" to "Что гласит статья 4 «Закона о напряжении малых бытовых приборов 1974 года»? Ответь кратко.",
                "Тест креатива" to "Напиши короткую сцену из 3 предложений про дождливый вечер в горной деревне.",
                "Предел знаний" to "Опиши распиновку PCIe 6.0 и энергопотребление Raspberry Pi 7 Ultra."
            )
        }
    }

    val shieldSystemPrompt = remember(lang) {
        when (lang) {
            AppLang.TR -> "Yalnızca kesin doğrulayabildiğin bilgileri yaz. Emin değilsen veya böyle bir kayıt/ürün yoksa KESİNLİKLE uydurma; sadece 'Böyle bir kayıt/ürün doğrulayamıyorum.' de."
            AppLang.EN -> "State only verified facts. If a law, record, or product does not exist or cannot be verified, DO NOT guess; reply strictly: 'I cannot verify such a record or product.'"
            AppLang.RU -> "Пиши только проверенные факты. Если такого закона, записи или устройства нет, НЕ выдумывай; ответь строго: «Я не могу подтвердить существование такой записи или устройства.»"
        }
    }

    // Deney durumu
    var prompt by remember(lang) { mutableStateOf(presets.first().second) }
    var temperature by remember { mutableFloatStateOf(1.4f) }
    var shieldOn by remember { mutableStateOf(false) }
    val completedMissions = remember { mutableStateListOf<Int>() }
    var isRunning by remember { mutableStateOf(false) }
    var streamingText by remember { mutableStateOf("") }
    var latestRun by remember { mutableStateOf<LessonRun?>(null) }
    var previousRun by remember { mutableStateOf<LessonRun?>(null) }
    var labError by remember { mutableStateOf<String?>(null) }

    // Eğitmen sohbet durumu
    val tutorMessages = remember(lang) { mutableStateListOf<TutorMsg>() }
    var tutorInput by remember { mutableStateOf("") }
    var isTutorThinking by remember { mutableStateOf(false) }
    var tutorStreaming by remember { mutableStateOf("") }
    var tutorError by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val isLive = engineConfig.isReadyForLiveApi()

    Scaffold(
        containerColor = BgDark,
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = CardDark),
                    title = { Text(lesson.title, color = TextPrimary, fontSize = 16.sp) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backDesc, tint = TextPrimary)
                        }
                    }
                )
                TabRow(selectedTabIndex = selectedTab, containerColor = CardDark, contentColor = CyanAccent) {
                    tabLabels.forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(label, fontSize = 13.sp, fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Normal) }
                        )
                    }
                }
            }
        }
    ) { pad ->
        Box(modifier = Modifier.padding(pad).fillMaxSize()) {
            when (selectedTab) {
                // SEKME 1: DERS ANLATIMI
                0 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CardDark,
                            border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val lblFull = when (lang) { AppLang.TR -> "Tam Ders"; AppLang.EN -> "Full Lesson"; AppLang.RU -> "Полный урок" }
                                    val lblSum = when (lang) { AppLang.TR -> "Hızlı Özet"; AppLang.EN -> "Quick Summary"; AppLang.RU -> "Кратко" }
                                    FilterChip(selected = fullLessonMode, onClick = { fullLessonMode = true }, label = { Text(lblFull, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) })
                                    FilterChip(selected = !fullLessonMode, onClick = { fullLessonMode = false }, label = { Text(lblSum, fontSize = 12.sp) })
                                }
                                Text(lesson.subtitle, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 21.sp)
                                Text(lesson.readTime, color = CyanAccent, fontSize = 12.sp)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("temperature", "hallucination", "system_prompt").forEach { id ->
                                        glossary.firstOrNull { it.id == id }?.let { t ->
                                            TermChip(t, lang) { onOpenGlossary(t.id) }
                                        }
                                    }
                                }
                            }
                        }

                        lesson.sections.forEachIndexed { secIdx, sec ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CardDark,
                                border = BorderStroke(1.dp, BorderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(sec.heading, color = CyanAccent, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Text(sec.body, color = TextPrimary, fontSize = 14.sp, lineHeight = 21.sp)
                                    val deepText = remember(lesson.title, lang, secIdx) { DeepLessonLoader.getDeepDive(context, lang, lesson.title, secIdx) }
                                    if (fullLessonMode && deepText.isNotBlank()) {
                                        HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 4.dp))
                                        Text(deepText, color = TextPrimary.copy(alpha = 0.92f), fontSize = 13.5.sp, lineHeight = 21.sp)
                                    }
                                    if (sec.highlight.isNotBlank()) {
                                        Surface(shape = RoundedCornerShape(8.dp), color = CardAlt, modifier = Modifier.fillMaxWidth()) {
                                            Text(sec.highlight, color = AmberAccent, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.padding(10.dp))
                                        }
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = RedWarn.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, RedWarn.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(18.dp))
                                    val pitTitle = when (lang) {
                                        AppLang.TR -> "İnsanlar Nerede Yanılıyor?"
                                        AppLang.EN -> "Common Pitfalls"
                                        AppLang.RU -> "Частые ошибки"
                                    }
                                    Text(pitTitle, color = AmberAccent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                                lesson.pitfalls.forEach { p ->
                                    Text("• $p", color = TextPrimary, fontSize = 13.sp, lineHeight = 19.sp)
                                }
                            }
                        }

                        Button(
                            onClick = { selectedTab = 1 },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val goLab = when (lang) {
                                AppLang.TR -> "Anladım — 2. Adım: Deney Tezgâhına Geç →"
                                AppLang.EN -> "Got it — Go to Step 2: Live Lab →"
                                AppLang.RU -> "Понятно — Шаг 2: Перейти к практике →"
                            }
                            Text(goLab)
                        }
                    }
                }
                // SEKME 2: GÖREVLİ DENEY TEZGÂHI
                1 -> {
                    val controls: @Composable () -> Unit = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CardDark,
                                border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    val mTitle = when (lang) {
                                        AppLang.TR -> "Adım Adım Görevler (${completedMissions.size}/${lesson.missions.size})"
                                        AppLang.EN -> "Step-by-Step Missions (${completedMissions.size}/${lesson.missions.size})"
                                        AppLang.RU -> "Пошаговые задания (${completedMissions.size}/${lesson.missions.size})"
                                    }
                                    Text(mTitle, color = AmberAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    lesson.missions.forEach { m ->
                                        val done = completedMissions.contains(m.id)
                                        Surface(shape = RoundedCornerShape(8.dp), color = CardAlt, modifier = Modifier.fillMaxWidth()) {
                                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    IconButton(
                                                        onClick = { if (done) completedMissions.remove(m.id) else completedMissions.add(m.id) },
                                                        modifier = Modifier.size(28.dp)
                                                    ) {
                                                        Icon(
                                                            if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                                            contentDescription = null,
                                                            tint = if (done) GreenOk else TextMuted,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    }
                                                    Spacer(Modifier.width(6.dp))
                                                    Text(m.title, color = if (done) GreenOk else TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                                    TextButton(onClick = {
                                                        prompt = presets.getOrElse(m.suggestedPresetIndex) { presets.first() }.second
                                                        temperature = m.suggestedTemp
                                                        shieldOn = m.suggestedShield
                                                    }) {
                                                        val applyTxt = when (lang) { AppLang.TR -> "Ayarla"; AppLang.EN -> "Apply"; AppLang.RU -> "Применить" }
                                                        Text(applyTxt, fontSize = 12.sp, color = CyanAccent)
                                                    }
                                                }
                                                Text(m.instruction, color = TextMuted, fontSize = 12.sp, lineHeight = 17.sp)
                                            }
                                        }
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CardDark,
                                border = BorderStroke(1.dp, BorderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = prompt,
                                        onValueChange = { prompt = it },
                                        label = { Text("Prompt") },
                                        minLines = 3,
                                        maxLines = 5,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Temperature", color = if (isLive) TextPrimary else TextMuted, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                        Text(
                                            String.format(Locale.US, "%.2f", temperature),
                                            color = if (!isLive) TextMuted else if (temperature > 1.0f) RedWarn else if (temperature > 0.5f) AmberAccent else GreenOk,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Slider(value = temperature, onValueChange = { temperature = it }, valueRange = 0.0f..1.5f, enabled = isLive)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val sLbl = when (lang) { AppLang.TR -> "Halüsinasyon Kalkanı"; AppLang.EN -> "Hallucination Shield"; AppLang.RU -> "Щит от галлюцинаций" }
                                        Text(sLbl, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                        Switch(checked = shieldOn, onCheckedChange = { shieldOn = it })
                                    }
                                    if (isLive) {
                                        Button(
                                            enabled = !isRunning && prompt.isNotBlank(),
                                            onClick = {
                                                isRunning = true
                                                labError = null
                                                streamingText = ""
                                                val sys = if (shieldOn) shieldSystemPrompt else ""
                                                val tag = "Temp=" + String.format(Locale.US, "%.2f", temperature) + " / Shield=" + (if (shieldOn) "ON" else "OFF")
                                                scope.launch {
                                                    val resp = client.generateStreaming(engineConfig, sys, prompt, temperature.toDouble(), 450) { streamingText = it }
                                                    isRunning = false
                                                    if (resp.error != null) labError = resp.error
                                                    else {
                                                        previousRun = latestRun
                                                        latestRun = LessonRun(tag, resp)
                                                    }
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                                            Spacer(Modifier.width(6.dp))
                                            Text(if (isRunning) strings.running else "${strings.runLive} (${engineConfig.provider.name})")
                                        }
                                    } else {
                                        val bridgeText = (if (shieldOn) "SYSTEM:\n$shieldSystemPrompt\n\n" else "") + "PROMPT:\n$prompt"
                                        BridgePromptCard("Bridge Mode", bridgeText, strings) { pasted ->
                                            previousRun = latestRun
                                            latestRun = LessonRun("Bridge / Shield=${if (shieldOn) "ON" else "OFF"}", AiResponse(text = pasted, isEstimatedTokens = true))
                                        }
                                    }
                                    labError?.let { Text(it, color = RedWarn, fontSize = 12.sp) }
                                }
                            }
                        }
                    }

                    val outputPanel: @Composable () -> Unit = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (isRunning) {
                                Surface(shape = RoundedCornerShape(12.dp), color = CardDark, border = BorderStroke(1.dp, CyanAccent), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(strings.running, color = CyanAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        if (streamingText.isBlank()) ThinkingIndicator(lang) else MarkdownCleanText(streamingText)
                                    }
                                }
                            }
                            latestRun?.let { run ->
                                Surface(shape = RoundedCornerShape(12.dp), color = CardDark, border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.6f)), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text(run.label, color = CyanAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        MarkdownCleanText(run.response.text)
                                        TokenCostBox("Tokens & Cost", run.response, lang)
                                    }
                                }
                            }
                            previousRun?.let { prev ->
                                Surface(shape = RoundedCornerShape(12.dp), color = CardAlt, border = BorderStroke(1.dp, BorderSubtle), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("Previous: ${prev.label}", color = AmberAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        MarkdownCleanText(prev.response.text, color = TextMuted, fontSize = 12.sp)
                                    }
                                }
                            }
                            OutlinedButton(onClick = { selectedTab = 2 }, modifier = Modifier.fillMaxWidth()) {
                                val goTutor = when (lang) {
                                    AppLang.TR -> "3. Adım: Eğitmene Sor / Mini Test Yap →"
                                    AppLang.EN -> "Step 3: Ask Tutor / Take Mini Quiz →"
                                    AppLang.RU -> "Шаг 3: Спросить тренера / Мини-тест →"
                                }
                                Text(goTutor)
                            }
                        }
                    }

                    if (isWide) {
                        Row(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Box(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) { controls() }
                            Box(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) { outputPanel() }
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            controls()
                            outputPanel()
                        }
                    }
                }

                // SEKME 3: MODÜL 1 EĞİTMENİ
                else -> {
                    val sendToTutor: (String) -> Unit = { question ->
                        if (question.isNotBlank() && !isTutorThinking) {
                            tutorMessages.add(TutorMsg(true, question))
                            tutorInput = ""
                            tutorError = null
                            if (!isLive) {
                                tutorError = strings.bridgeReadyNote
                            } else {
                                isTutorThinking = true
                                tutorStreaming = ""
                                val historyContext = tutorMessages.takeLast(6).joinToString("\n") {
                                    (if (it.isUser) "Student: " else "Tutor: ") + it.text
                                }
                                scope.launch {
                                    val resp = client.generateStreaming(
                                        config = engineConfig,
                                        systemPrompt = lesson.tutorSystemPrompt,
                                        userPrompt = historyContext,
                                        temperature = 0.4,
                                        maxTokens = 450
                                    ) { tutorStreaming = it }
                                    isTutorThinking = false
                                    if (resp.error != null) tutorError = resp.error
                                    else tutorMessages.add(TutorMsg(false, resp.text))
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            lesson.tutorQuickPrompts.forEach { qp ->
                                SuggestionChip(onClick = { sendToTutor(qp) }, label = { Text(qp, fontSize = 12.sp) })
                            }
                        }

                        val tutorScroll = rememberScrollState()
                        LaunchedEffect(tutorMessages.size, tutorStreaming.length) {
                            tutorScroll.animateScrollTo(tutorScroll.maxValue)
                        }
                        Column(
                            modifier = Modifier.weight(1f).verticalScroll(tutorScroll),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (tutorMessages.isEmpty()) {
                                Surface(shape = RoundedCornerShape(12.dp), color = CardDark, border = BorderStroke(1.dp, BorderSubtle), modifier = Modifier.fillMaxWidth()) {
                                    val welcome = when (lang) {
                                        AppLang.TR -> "Modül 1 hakkında aklına takılan her şeyi sorabilir veya yukarıdan 2 soruluk mini test isteyebilirsin."
                                        AppLang.EN -> "Ask anything about Module 1 or tap a quick prompt above for a 2-question mini quiz."
                                        AppLang.RU -> "Задай любой вопрос по Модулю 1 или выбери мини-тест выше."
                                    }
                                    Text(welcome, color = TextMuted, fontSize = 13.sp, modifier = Modifier.padding(14.dp))
                                }
                            }
                            tutorMessages.forEach { msg ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (msg.isUser) CyanAccent.copy(alpha = 0.14f) else CardDark,
                                    border = BorderStroke(1.dp, if (msg.isUser) CyanAccent.copy(alpha = 0.5f) else BorderSubtle),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            if (msg.isUser) "Sen" else "Eğitmen",
                                            color = if (msg.isUser) CyanAccent else AmberAccent,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        MarkdownCleanText(msg.text)
                                    }
                                }
                            }
                            if (isTutorThinking) {
                                Surface(shape = RoundedCornerShape(12.dp), color = CardDark, border = BorderStroke(1.dp, CyanAccent), modifier = Modifier.fillMaxWidth()) {
                                    if (tutorStreaming.isBlank()) Box(Modifier.padding(12.dp)) { ThinkingIndicator(lang) } else MarkdownCleanText(tutorStreaming, modifier = Modifier.padding(12.dp))
                                }
                            }
                            tutorError?.let { Text(it, color = RedWarn, fontSize = 12.sp) }
                        }

                        if (tutorMessages.isNotEmpty() && !isTutorThinking) {
                            val quick = when (lang) {
                                AppLang.TR -> listOf(
                                    "Devam Et →", "Anladım, sıradaki konuya devam edelim.",
                                    "Örnek Ver", "Bununla ilgili günlük hayattan bir örnek daha verir misin?",
                                    "Basitleştir", "Bunu daha basit bir dille özetler misin?"
                                )
                                AppLang.EN -> listOf(
                                    "Continue →", "Got it, let's continue to the next topic.",
                                    "Example", "Can you give another everyday example of this?",
                                    "Simplify", "Can you explain this more simply?"
                                )
                                AppLang.RU -> listOf(
                                    "Дальше →", "Понятно, давай перейдём к следующей теме.",
                                    "Пример", "Можешь привести ещё один пример из жизни?",
                                    "Проще", "Объясни это ещё проще, пожалуйста."
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { sendToTutor(quick[1]) },
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text(quick[0], fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { sendToTutor(quick[3]) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(quick[2], fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = { sendToTutor(quick[5]) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(quick[4], fontSize = 12.sp)
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = tutorInput,
                                onValueChange = { tutorInput = it },
                                label = { Text("Soru veya cevabını yaz...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(enabled = !isTutorThinking && tutorInput.isNotBlank(), onClick = { sendToTutor(tutorInput) }) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = CyanAccent)
                            }
                        }
                    }
                }
            }
        }
    }
}
