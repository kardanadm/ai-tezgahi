package com.aitezgahi.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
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

private data class UniTutorMsg(val isUser: Boolean, val text: String)
private data class UniRun(val label: String, val response: AiResponse)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun UniversalLessonScreen(
    lesson: ModuleLesson,
    isWide: Boolean,
    lang: AppLang,
    strings: UiStrings,
    engineConfig: EngineConfig,
    client: AiEngineClient,
    glossary: List<GlossaryTerm>,
    onOpenGlossary: (String) -> Unit,
    onBack: () -> Unit,
    extraLabAction: Pair<String, () -> Unit>? = null
) {
    val context = LocalContext.current
    var fullLessonMode by remember { mutableStateOf(true) }
    var selectedTab by remember(lesson.title) { mutableIntStateOf(0) }
    val tabLabels = remember(lang) {
        when (lang) {
            AppLang.TR -> listOf("1. Ders", "2. Deney", "3. Eğitmen")
            AppLang.EN -> listOf("1. Lesson", "2. Lab", "3. Tutor")
            AppLang.RU -> listOf("1. Урок", "2. Практика", "3. Тренер")
        }
    }

    val presets = lesson.presets.ifEmpty { listOf("Test" to "Test prompt") }
    var prompt by remember(lesson.title, lang) { mutableStateOf(presets.first().second) }
    var temperature by remember(lesson.title) { mutableFloatStateOf(lesson.missions.firstOrNull()?.suggestedTemp ?: 0.3f) }
    var ruleOn by remember(lesson.title) { mutableStateOf(lesson.missions.firstOrNull()?.suggestedShield ?: false) }
    val completedMissions = remember(lesson.title) { mutableStateListOf<Int>() }
    var isRunning by remember { mutableStateOf(false) }
    var streamingText by remember { mutableStateOf("") }
    var latestRun by remember(lesson.title) { mutableStateOf<UniRun?>(null) }
    var previousRun by remember(lesson.title) { mutableStateOf<UniRun?>(null) }
    var labError by remember { mutableStateOf<String?>(null) }

    val tutorMessages = remember(lesson.title, lang) { mutableStateListOf<UniTutorMsg>() }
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
                0 -> {
                    Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(shape = RoundedCornerShape(12.dp), color = CardDark, border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f)), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val lblFull = when (lang) { AppLang.TR -> "Tam Ders"; AppLang.EN -> "Full Lesson"; AppLang.RU -> "Полный урок" }
                                    val lblSum = when (lang) { AppLang.TR -> "Hızlı Özet"; AppLang.EN -> "Quick Summary"; AppLang.RU -> "Кратко" }
                                    FilterChip(selected = fullLessonMode, onClick = { fullLessonMode = true }, label = { Text(lblFull, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) })
                                    FilterChip(selected = !fullLessonMode, onClick = { fullLessonMode = false }, label = { Text(lblSum, fontSize = 12.sp) })
                                }
                                Text(lesson.subtitle, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 21.sp)
                                Text(lesson.readTime, color = CyanAccent, fontSize = 12.sp)
                                if (lesson.glossaryIds.isNotEmpty()) {
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        lesson.glossaryIds.forEach { id ->
                                            glossary.firstOrNull { it.id == id }?.let { t -> TermChip(t, lang) { onOpenGlossary(t.id) } }
                                        }
                                    }
                                }
                            }
                        }
                        lesson.sections.forEachIndexed { secIdx, sec ->
                            Surface(shape = RoundedCornerShape(12.dp), color = CardDark, border = BorderStroke(1.dp, BorderSubtle), modifier = Modifier.fillMaxWidth()) {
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
                        Surface(shape = RoundedCornerShape(12.dp), color = RedWarn.copy(alpha = 0.08f), border = BorderStroke(1.dp, RedWarn.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(18.dp))
                                    val pitTitle = when (lang) { AppLang.TR -> "İnsanlar Nerede Yanılıyor?"; AppLang.EN -> "Common Pitfalls"; AppLang.RU -> "Частые ошибки" }
                                    Text(pitTitle, color = AmberAccent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                                lesson.pitfalls.forEach { p -> Text("• $p", color = TextPrimary, fontSize = 13.sp, lineHeight = 19.sp) }
                            }
                        }
                        Button(onClick = { selectedTab = 1 }, modifier = Modifier.fillMaxWidth()) {
                            val goLab = when (lang) { AppLang.TR -> "Anladım — 2. Adım: Deney Tezgâhına Geç →"; AppLang.EN -> "Got it — Step 2: Live Lab →"; AppLang.RU -> "Понятно — Шаг 2: Практика →" }
                            Text(goLab)
                        }
                    }
                }
                1 -> {
                    val controls: @Composable () -> Unit = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(shape = RoundedCornerShape(12.dp), color = CardDark, border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.5f)), modifier = Modifier.fillMaxWidth()) {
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
                                                    IconButton(onClick = { if (done) completedMissions.remove(m.id) else completedMissions.add(m.id) }, modifier = Modifier.size(28.dp)) {
                                                        Icon(if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked, contentDescription = null, tint = if (done) GreenOk else TextMuted, modifier = Modifier.size(20.dp))
                                                    }
                                                    Spacer(Modifier.width(6.dp))
                                                    Text(m.title, color = if (done) GreenOk else TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                                    TextButton(onClick = {
                                                        prompt = presets.getOrElse(m.suggestedPresetIndex) { presets.first() }.second
                                                        temperature = m.suggestedTemp
                                                        ruleOn = m.suggestedShield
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
                            Surface(shape = RoundedCornerShape(12.dp), color = CardDark, border = BorderStroke(1.dp, BorderSubtle), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        presets.forEach { (label, text) ->
                                            FilterChip(selected = prompt == text, onClick = { prompt = text }, label = { Text(label, fontSize = 11.sp) })
                                        }
                                    }
                                    OutlinedTextField(value = prompt, onValueChange = { prompt = it }, label = { Text("Prompt") }, minLines = 3, maxLines = 6, modifier = Modifier.fillMaxWidth())
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("Temperature", color = if (isLive) TextPrimary else TextMuted, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                        Text(String.format(Locale.US, "%.2f", temperature), color = CyanAccent, fontWeight = FontWeight.Bold)
                                    }
                                    Slider(value = temperature, onValueChange = { temperature = it }, valueRange = 0.0f..1.5f, enabled = isLive)
                                    if (lesson.toggleLabel.isNotBlank()) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text(lesson.toggleLabel, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                            Switch(checked = ruleOn, onCheckedChange = { ruleOn = it })
                                        }
                                    }
                                    if (isLive) {
                                        Button(
                                            enabled = !isRunning && prompt.isNotBlank(),
                                            onClick = {
                                                isRunning = true; labError = null; streamingText = ""
                                                val sys = if (ruleOn) lesson.toggleSystemPrompt else ""
                                                val tag = "Temp=" + String.format(Locale.US, "%.2f", temperature) + " / Rule=" + (if (ruleOn) "ON" else "OFF")
                                                scope.launch {
                                                    val resp = client.generateStreaming(engineConfig, sys, prompt, temperature.toDouble(), 550) { streamingText = it }
                                                    isRunning = false
                                                    if (resp.error != null) labError = resp.error
                                                    else { previousRun = latestRun; latestRun = UniRun(tag, resp) }
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                                            Spacer(Modifier.width(6.dp))
                                            if (isRunning) WaveDots(color = BgDark) else Text("${strings.runLive} (${engineConfig.provider.name})")
                                        }
                                    } else {
                                        val bridgeText = (if (ruleOn && lesson.toggleSystemPrompt.isNotBlank()) "SYSTEM:\n${lesson.toggleSystemPrompt}\n\n" else "") + "PROMPT:\n$prompt"
                                        BridgePromptCard("Bridge Mode", bridgeText, strings) { pasted ->
                                            previousRun = latestRun
                                            latestRun = UniRun("Bridge", AiResponse(text = pasted, isEstimatedTokens = true))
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
                            extraLabAction?.let { (btnLabel, onClickExtra) ->
                                Button(
                                    onClick = onClickExtra,
                                    colors = ButtonDefaults.buttonColors(containerColor = AmberAccent, contentColor = BgDark),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(btnLabel, fontWeight = FontWeight.Bold)
                                }
                            }
                            OutlinedButton(onClick = { selectedTab = 2 }, modifier = Modifier.fillMaxWidth()) {
                                val goTutor = when (lang) { AppLang.TR -> "3. Adım: Eğitmene Sor / Mini Test Yap →"; AppLang.EN -> "Step 3: Ask Tutor / Mini Quiz →"; AppLang.RU -> "Шаг 3: Тренер / Мини-тест →" }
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
                            controls(); outputPanel()
                        }
                    }
                }
                else -> {
                    val sendToTutor: (String) -> Unit = { question ->
                        if (question.isNotBlank() && !isTutorThinking) {
                            tutorMessages.add(UniTutorMsg(true, question))
                            tutorInput = ""; tutorError = null
                            if (!isLive) {
                                tutorError = strings.bridgeReadyNote
                            } else {
                                isTutorThinking = true; tutorStreaming = ""
                                val ctx = tutorMessages.takeLast(8).joinToString("\n") { (if (it.isUser) "Student: " else "Tutor: ") + it.text }
                                scope.launch {
                                    val resp = client.generateStreaming(engineConfig, lesson.tutorSystemPrompt, ctx, 0.4, 500) { tutorStreaming = it }
                                    isTutorThinking = false
                                    if (resp.error != null) tutorError = resp.error
                                    else tutorMessages.add(UniTutorMsg(false, resp.text))
                                }
                            }
                        }
                    }
                    val tutorScroll = rememberScrollState()
                    LaunchedEffect(tutorMessages.size, tutorStreaming.length) { tutorScroll.animateScrollTo(tutorScroll.maxValue) }

                    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            lesson.tutorQuickPrompts.forEach { qp -> SuggestionChip(onClick = { sendToTutor(qp) }, label = { Text(qp, fontSize = 12.sp) }) }
                        }
                        Column(modifier = Modifier.weight(1f).verticalScroll(tutorScroll), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (tutorMessages.isEmpty()) {
                                Surface(shape = RoundedCornerShape(12.dp), color = CardDark, border = BorderStroke(1.dp, BorderSubtle), modifier = Modifier.fillMaxWidth()) {
                                    val w = when (lang) {
                                        AppLang.TR -> "Bu modül hakkında aklına takılanları sorabilir veya yukarıdan 'Dersi sıfırdan, adım adım anlat' diyebilirsin."
                                        AppLang.EN -> "Ask anything about this module or tap 'Teach me step-by-step' above."
                                        AppLang.RU -> "Задай любой вопрос по модулю или выбери «Объясни шаг за шагом» выше."
                                    }
                                    Text(w, color = TextMuted, fontSize = 13.sp, modifier = Modifier.padding(14.dp))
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
                                        val roleLbl = if (msg.isUser) when (lang) { AppLang.TR -> "Sen"; AppLang.EN -> "You"; AppLang.RU -> "Вы" } else when (lang) { AppLang.TR -> "Eğitmen"; AppLang.EN -> "Tutor"; AppLang.RU -> "Тренер" }
                                        Text(roleLbl, color = if (msg.isUser) CyanAccent else AmberAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.height(4.dp))
                                        MarkdownCleanText(msg.text)
                                    }
                                }
                            }
                            if (isTutorThinking) {
                                Surface(shape = RoundedCornerShape(12.dp), color = CardDark, border = BorderStroke(1.dp, CyanAccent), modifier = Modifier.fillMaxWidth()) {
                                    if (tutorStreaming.isBlank()) Box(Modifier.padding(12.dp)) { ThinkingIndicator(lang) }
                                    else MarkdownCleanText(tutorStreaming, modifier = Modifier.padding(12.dp))
                                }
                            }
                            tutorError?.let { Text(it, color = RedWarn, fontSize = 12.sp) }
                        }
                        if (tutorMessages.isNotEmpty() && !isTutorThinking) {
                            val quick = when (lang) {
                                AppLang.TR -> listOf("Devam Et →", "Anladım, sıradaki konuya devam edelim.", "Örnek Ver", "Bununla ilgili günlük hayattan bir örnek daha verir misin?", "Basitleştir", "Bunu daha basit bir dille özetler misin?")
                                AppLang.EN -> listOf("Continue →", "Got it, let's continue to the next topic.", "Example", "Can you give another everyday example?", "Simplify", "Can you explain this more simply?")
                                AppLang.RU -> listOf("Дальше →", "Понятно, давай перейдём к следующей теме.", "Пример", "Приведи ещё один пример из жизни.", "Проще", "Объясни это ещё проще.")
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { sendToTutor(quick[1]) }, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) { Text(quick[0], fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                                OutlinedButton(onClick = { sendToTutor(quick[3]) }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) { Text(quick[2], fontSize = 12.sp) }
                                OutlinedButton(onClick = { sendToTutor(quick[5]) }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) { Text(quick[4], fontSize = 12.sp) }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = tutorInput, onValueChange = { tutorInput = it }, label = { Text(when (lang) { AppLang.TR -> "Soru veya cevabını yaz..."; AppLang.EN -> "Write your question or answer..."; AppLang.RU -> "Напиши вопрос или ответ..." }) }, singleLine = true, modifier = Modifier.weight(1f))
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
