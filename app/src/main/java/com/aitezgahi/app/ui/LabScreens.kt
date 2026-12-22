package com.aitezgahi.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aitezgahi.app.data.*
import com.aitezgahi.app.network.AiEngineClient
import kotlinx.coroutines.launch
import java.util.Locale

private data class Mod1Run(
    val label: String,
    val response: AiResponse
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun Module1LabScreen(
    isWide: Boolean,
    lang: AppLang,
    strings: UiStrings,
    engineConfig: EngineConfig,
    client: AiEngineClient,
    glossary: List<GlossaryTerm>,
    onOpenGlossary: (String) -> Unit,
    onBack: () -> Unit
) {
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

    var prompt by remember(lang) { mutableStateOf(presets.first().second) }
    var temperature by remember { mutableFloatStateOf(0.8f) }
    var shieldOn by remember { mutableStateOf(false) }

    var isRunning by remember { mutableStateOf(false) }
    var streamingText by remember { mutableStateOf("") }
    var latestRun by remember { mutableStateOf<Mod1Run?>(null) }
    var previousRun by remember { mutableStateOf<Mod1Run?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val isLive = engineConfig.isReadyForLiveApi()

    val modTitle = when (lang) {
        AppLang.TR -> "Modül 1: Kaputun Altı"
        AppLang.EN -> "Module 1: Under the Hood"
        AppLang.RU -> "Модуль 1: Под капотом"
    }
    val modSubtitle = when (lang) {
        AppLang.TR -> "Aynı soruyu farklı yaratıcılık ve halüsinasyon kalkanı ayarlarıyla çalıştır; iki çıktıyı alt alta kıyasla."
        AppLang.EN -> "Run the same prompt with different temperature and hallucination shield settings; compare outputs."
        AppLang.RU -> "Запусти один вопрос с разной температурой и щитом от галлюцинаций; сравни два ответа."
    }

    val controls: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(modTitle, color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(modSubtitle, color = TextMuted, fontSize = 12.sp)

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

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CardDark,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        presets.forEach { (title, text) ->
                            FilterChip(
                                selected = prompt == text,
                                onClick = { prompt = text },
                                label = { Text(title, fontSize = 12.sp) }
                            )
                        }
                    }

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
                    Slider(
                        value = temperature,
                        onValueChange = { temperature = it },
                        valueRange = 0.0f..1.5f,
                        enabled = isLive
                    )
                    if (!isLive) {
                        Text(strings.bridgeLockedTemp, color = AmberAccent, fontSize = 11.sp)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val shieldTitle = when (lang) {
                                AppLang.TR -> "Halüsinasyon Kalkanı (System Prompt)"
                                AppLang.EN -> "Hallucination Shield (System Prompt)"
                                AppLang.RU -> "Щит от галлюцинаций (System Prompt)"
                            }
                            Text(shieldTitle, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                        Switch(checked = shieldOn, onCheckedChange = { shieldOn = it })
                    }

                    if (isLive) {
                        Button(
                            enabled = !isRunning && prompt.isNotBlank(),
                            onClick = {
                                isRunning = true
                                errorMsg = null
                                streamingText = ""
                                val sys = if (shieldOn) shieldSystemPrompt else ""
                                val tag = "Temp=${String.format(Locale.US, "%.2f", temperature)} | Shield=${if (shieldOn) "ON" else "OFF"}"
                                scope.launch {
                                    val resp = client.generateStreaming(
                                        config = engineConfig,
                                        systemPrompt = sys,
                                        userPrompt = prompt,
                                        temperature = temperature.toDouble(),
                                        maxTokens = 450
                                    ) { chunk -> streamingText = chunk }
                                    isRunning = false
                                    if (resp.error != null) {
                                        errorMsg = resp.error
                                    } else {
                                        previousRun = latestRun
                                        latestRun = Mod1Run(tag, resp)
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
                        val bridgeText = buildString {
                            if (shieldOn) {
                                appendLine("SYSTEM:")
                                appendLine(shieldSystemPrompt)
                                appendLine()
                            }
                            appendLine("PROMPT:")
                            append(prompt)
                        }
                        BridgePromptCard(
                            title = "Bridge Mode",
                            promptToCopy = bridgeText,
                            strings = strings,
                            onSaveReply = { pasted ->
                                val tag = "Bridge | Shield=${if (shieldOn) "ON" else "OFF"}"
                                val resp = AiResponse(
                                    text = pasted,
                                    inputTokens = AiEngineClient.estimateTurkishTokens(bridgeText),
                                    outputTokens = AiEngineClient.estimateTurkishTokens(pasted),
                                    isEstimatedTokens = true
                                )
                                previousRun = latestRun
                                latestRun = Mod1Run(tag, resp)
                            }
                        )
                    }

                    errorMsg?.let { err ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = RedWarn.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, RedWarn)
                        ) {
                            Text(err, color = RedWarn, fontSize = 12.sp, modifier = Modifier.padding(10.dp))
                        }
                    }
                }
            }
        }
    }

    val outputPanel: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (isRunning) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CardDark,
                    border = BorderStroke(1.dp, CyanAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(strings.running, color = CyanAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        if (streamingText.isBlank()) ThinkingIndicator(lang) else MarkdownCleanText(streamingText)
                    }
                }
            }

            latestRun?.let { run ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CardDark,
                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(run.label, color = CyanAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        MarkdownCleanText(run.response.text)
                        TokenCostBox("Tokens & Cost", run.response, lang)
                    }
                }
            } ?: if (!isRunning) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CardDark,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            if (isLive) "Live Output" else "Bridge Mode",
                            color = CyanAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            if (isLive) modSubtitle else strings.bridgeReadyNote,
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {}

            previousRun?.let { prev ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CardAlt,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Previous: ${prev.label}", color = AmberAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        MarkdownCleanText(prev.response.text, color = TextMuted, fontSize = 12.sp, lineHeight = 18.sp)
                    }
                }
            }
        }
    }

    Scaffold(
        containerColor = BgDark,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CardDark),
                title = { Text(modTitle, color = TextPrimary, fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backDesc, tint = TextPrimary)
                    }
                }
            )
        }
    ) { pad ->
        if (isWide) {
            Row(
                modifier = Modifier.padding(pad).fillMaxSize().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) { controls() }
                Box(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) { outputPanel() }
            }
        } else {
            Column(
                modifier = Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                controls()
                outputPanel()
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun Module8EvalScreen(
    isWide: Boolean,
    lang: AppLang,
    strings: UiStrings,
    engineConfig: EngineConfig,
    client: AiEngineClient,
    glossary: List<GlossaryTerm>,
    onOpenGlossary: (String) -> Unit,
    onBack: () -> Unit
) {
    val defaultTask = remember(lang) {
        when (lang) {
            AppLang.TR -> "Evdeki Linux sunucumda Wi-Fi kopmalarını otomatik kontrol edip bağlantıyı yenileyen 3 maddelik kısa bir çözüm planı ver."
            AppLang.EN -> "Give a 3-step plan to automatically detect and recover Wi-Fi drops on a home Linux server."
            AppLang.RU -> "Дай краткий план из 3 шагов для автоматического контроля и восстановления Wi-Fi на домашнем Linux-сервере."
        }
    }
    val defaultCriteria = remember(lang) {
        when (lang) {
            AppLang.TR -> listOf(
                "Doğruluk ve somutluk: Yuvarlak laf veya uydurma bilgi yok",
                "Kısalık ve netlik: Gereksiz uzatma ve süslü giriş cümlesi yok",
                "Uygulanabilirlik: Hemen test edilebilecek açık adımlar içeriyor"
            )
            AppLang.EN -> listOf(
                "Accuracy: No vague filler or fabricated details",
                "Brevity: Concise, no unnecessary intro fluff",
                "Actionability: Contains concrete steps ready to test"
            )
            AppLang.RU -> listOf(
                "Точность: без воды и выдуманных фактов",
                "Краткость: без лишних вступлений",
                "Применимость: конкретные шаги, которые можно сразу проверить"
            )
        }
    }

    var taskPrompt by remember(lang) { mutableStateOf(defaultTask) }
    var candidateAnswer by remember { mutableStateOf("") }
    var candidateResp by remember { mutableStateOf<AiResponse?>(null) }

    val criteria = remember(lang) { mutableStateListOf<String>().apply { addAll(defaultCriteria) } }
    var newCriterion by remember { mutableStateOf("") }

    var isGenerating by remember { mutableStateOf(false) }
    var isJudging by remember { mutableStateOf(false) }
    var evalReport by remember { mutableStateOf<EvalReport?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val isLive = engineConfig.isReadyForLiveApi()

    val modTitle = when (lang) {
        AppLang.TR -> "Modül 8: Hakem ve Maliyet"
        AppLang.EN -> "Module 8: Judge & Cost"
        AppLang.RU -> "Модуль 8: Судья и стоимость"
    }
    val genBtnText = when (lang) {
        AppLang.TR -> "Aday Cevabı Motordan Üret"
        AppLang.EN -> "Generate Candidate Answer"
        AppLang.RU -> "Сгенерировать ответ"
    }
    val judgeBtnText = when (lang) {
        AppLang.TR -> "Hakeme Puanlat (Run Eval)"
        AppLang.EN -> "Run Judge Eval"
        AppLang.RU -> "Оценить судьёй (Run Eval)"
    }

    val controls: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(modTitle, color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("evals", "llm_judge", "token").forEach { id ->
                    glossary.firstOrNull { it.id == id }?.let { t ->
                        TermChip(t, lang) { onOpenGlossary(t.id) }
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
                        value = taskPrompt,
                        onValueChange = { taskPrompt = it },
                        label = { Text("Prompt") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (isLive) {
                        OutlinedButton(
                            enabled = !isGenerating && taskPrompt.isNotBlank(),
                            onClick = {
                                isGenerating = true
                                errorMsg = null
                                candidateAnswer = ""
                                scope.launch {
                                    val resp = client.generateStreaming(
                                        config = engineConfig,
                                        systemPrompt = "",
                                        userPrompt = taskPrompt,
                                        temperature = 0.4,
                                        maxTokens = 500
                                    ) { chunk -> candidateAnswer = chunk }
                                    isGenerating = false
                                    if (resp.error != null) errorMsg = resp.error
                                    else candidateResp = resp
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isGenerating) strings.running else genBtnText)
                        }
                    }

                    OutlinedTextField(
                        value = candidateAnswer,
                        onValueChange = { candidateAnswer = it },
                        label = { Text("Candidate Answer") },
                        minLines = 4,
                        maxLines = 8,
                        modifier = Modifier.fillMaxWidth()
                    )

                    criteria.forEachIndexed { idx, crit ->
                        Surface(shape = RoundedCornerShape(8.dp), color = CardAlt) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${idx + 1}. $crit", color = TextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                IconButton(onClick = { criteria.removeAt(idx) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newCriterion,
                            onValueChange = { newCriterion = it },
                            label = { Text("+ Rubric") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                if (newCriterion.isNotBlank()) {
                                    criteria.add(newCriterion.trim())
                                    newCriterion = ""
                                }
                            }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = CyanAccent)
                        }
                    }

                    if (isLive) {
                        Button(
                            enabled = !isJudging && candidateAnswer.isNotBlank() && criteria.isNotEmpty(),
                            onClick = {
                                isJudging = true
                                errorMsg = null
                                val judgePrompt = AiEngineClient.buildJudgePrompt(taskPrompt, candidateAnswer, criteria.toList(), lang)
                                scope.launch {
                                    val resp = client.generateStreaming(
                                        config = engineConfig,
                                        systemPrompt = "Return ONLY valid JSON.",
                                        userPrompt = judgePrompt,
                                        temperature = 0.0,
                                        maxTokens = 600
                                    ) {}
                                    isJudging = false
                                    if (resp.error != null) errorMsg = resp.error
                                    else evalReport = AiEngineClient.parseEvalReport(resp)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Gavel, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isJudging) strings.running else judgeBtnText)
                        }
                    } else if (candidateAnswer.isNotBlank() && criteria.isNotEmpty()) {
                        val judgePrompt = AiEngineClient.buildJudgePrompt(taskPrompt, candidateAnswer, criteria.toList(), lang)
                        BridgePromptCard(
                            title = "Bridge Mode — Judge",
                            promptToCopy = judgePrompt,
                            strings = strings,
                            onSaveReply = { pasted ->
                                val fakeResp = AiResponse(
                                    text = pasted,
                                    inputTokens = AiEngineClient.estimateTurkishTokens(judgePrompt),
                                    outputTokens = AiEngineClient.estimateTurkishTokens(pasted),
                                    isEstimatedTokens = true
                                )
                                evalReport = AiEngineClient.parseEvalReport(fakeResp)
                            }
                        )
                    }

                    errorMsg?.let { err ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = RedWarn.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, RedWarn)
                        ) {
                            Text(err, color = RedWarn, fontSize = 12.sp, modifier = Modifier.padding(10.dp))
                        }
                    }
                }
            }
        }
    }

    val reportPanel: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            evalReport?.let { rep ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CardDark,
                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Eval Report", color = CyanAccent, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (rep.overallScore >= 4.0) GreenOk else if (rep.overallScore >= 2.5) AmberAccent else RedWarn
                            ) {
                                Text(
                                    String.format(Locale.US, "%.1f / 5.0", rep.overallScore),
                                    color = BgDark,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (rep.verdict.isNotBlank()) {
                            MarkdownCleanText(rep.verdict, fontSize = 13.sp)
                        }

                        if (rep.items.isNotEmpty()) {
                            rep.items.forEach { item ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(item.criterion, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                        Text("${item.score}/5", color = if (item.score >= 4) GreenOk else if (item.score >= 3) AmberAccent else RedWarn, fontWeight = FontWeight.Bold)
                                    }
                                    LinearProgressIndicator(
                                        progress = { item.score / 5f },
                                        color = if (item.score >= 4) GreenOk else if (item.score >= 3) AmberAccent else RedWarn,
                                        trackColor = CardAlt,
                                        modifier = Modifier.fillMaxWidth().height(6.dp)
                                    )
                                    Text(item.note, color = TextMuted, fontSize = 12.sp)
                                }
                            }
                        } else {
                            Text(rep.rawText, color = TextMuted, fontSize = 12.sp)
                        }

                        candidateResp?.let { TokenCostBox("1. Candidate Cost", it, lang) }
                        TokenCostBox("2. Judge Cost", rep.judgeResponse, lang)

                        val totalTokens = (candidateResp?.let { it.inputTokens + it.outputTokens } ?: 0) +
                            rep.judgeResponse.inputTokens + rep.judgeResponse.outputTokens
                        val totalCost = (candidateResp?.estimatedCostUsd ?: 0.0) + rep.judgeResponse.estimatedCostUsd
                        Text(
                            String.format(Locale.US, "Total: %d tokens (1000x ≈ $%.3f)", totalTokens, totalCost * 1000.0),
                            color = AmberAccent,
                            fontSize = 12.sp
                        )
                    }
                }
            } ?: Surface(
                shape = RoundedCornerShape(12.dp),
                color = CardDark,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Eval Report", color = CyanAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(
                        if (isLive) "$genBtnText → $judgeBtnText" else strings.bridgeReadyNote,
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }

    Scaffold(
        containerColor = BgDark,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CardDark),
                title = { Text(modTitle, color = TextPrimary, fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backDesc, tint = TextPrimary)
                    }
                }
            )
        }
    ) { pad ->
        if (isWide) {
            Row(
                modifier = Modifier.padding(pad).fillMaxSize().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) { controls() }
                Box(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) { reportPanel() }
            }
        } else {
            Column(
                modifier = Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                controls()
                reportPanel()
            }
        }
    }
}
