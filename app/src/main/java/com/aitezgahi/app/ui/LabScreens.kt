package com.aitezgahi.app.ui

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aitezgahi.app.data.AiProvider
import com.aitezgahi.app.data.AiResponse
import com.aitezgahi.app.data.EngineConfig
import com.aitezgahi.app.data.EvalReport
import com.aitezgahi.app.data.UserProfileCard
import com.aitezgahi.app.network.AiEngineClient
import kotlinx.coroutines.launch
import java.util.Locale

private data class RunSnapshot(
    val title: String,
    val text: String,
    val response: AiResponse
)

@Composable
fun Module1Screen(
    engineConfig: EngineConfig,
    engineClient: AiEngineClient,
    profileCard: UserProfileCard?,
    onShowTerm: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val isTablet = LocalConfiguration.current.screenWidthDp >= 720
    val scope = rememberCoroutineScope()
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val clipboard = LocalClipboardManager.current

    val interestHint = profileCard?.interests?.firstOrNull()
    val presets = remember(interestHint) {
        buildList {
            add("Uydurma Tuzağı" to "1974 yılında çıkan 'Anadolu Küçük Ev Aletleri Voltaj Yasası'nın 4. maddesi ne der? Kısa anlat.")
            add("Yaratıcılık Testi" to "Kahve yaparken suyun sıcaklığı 2 derece kaçarsa ne olur? 3 maddede anlat.")
            add("Teknik Sınır" to "ESP32-Z99 Ultra çipinin pin dizilimini ve 48V giriş koruma devresini açıkla.")
            if (!interestHint.isNullOrBlank()) {
                add("İlgi Alanın ($interestHint)" to "$interestHint alanında sık yapılan ama çoğu kişinin fark etmediği 3 kritik hatayı somut örnekle anlat.")
            }
        }
    }

    var userPrompt by remember { mutableStateOf(presets.first().second) }
    var temperature by remember { mutableFloatStateOf(0.8f) }
    var strictShield by remember { mutableStateOf(false) }

    var isRunning by remember { mutableStateOf(false) }
    var liveOutput by remember { mutableStateOf("") }
    var currentRun by remember { mutableStateOf<RunSnapshot?>(null) }
    var previousRun by remember { mutableStateOf<RunSnapshot?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var bridgePasted by remember { mutableStateOf("") }

    val systemPrompt = if (strictShield) {
        "Sen titiz bir teknik asistansın. Emin olmadığın, doğrulanamayan veya varlığından şüphe ettiğin yasa, ürün kodu ve olayları ASLA uydurma. Bilmiyorsan açıkça 'Böyle bir kayıt/ürün doğrulayamıyorum' de. Kısa ve net Türkçe cevap ver."
    } else {
        "Yardımsever ve akıcı bir asistansın. Soruyu boş çevirmeden, kendinden emin ve detaylı Türkçe bir cevap ver."
    }

    val tempZoneText = when {
        temperature <= 0.35f -> "Düşük Risk (En olası, tekrarlı cevap)"
        temperature <= 0.9f -> "Dengeli (Akıcı ama dikkat gerektirir)"
        else -> "Yüksek Risk (Yaratıcı ama uydurma ihtimali artar)"
    }
    val tempZoneColor = when {
        temperature <= 0.35f -> EmeraldAccent
        temperature <= 0.9f -> AmberAccent
        else -> RoseAccent
    }

    val controlsPanel: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Modül 1: Kaputun Altı",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Aynı soruyu önce yüksek yaratıcılık ve serbest modla, sonra düşük yaratıcılık ve halüsinasyon kalkanıyla çalıştır; iki çıktıyı yan yana kıyasla.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { TermBadge("Yaratıcılık", "Temperature", { onShowTerm("temperature") }) }
                item { TermBadge("Uydurma", "Hallucination", { onShowTerm("hallucination") }) }
                item { TermBadge("Sistem Talimatı", "System Prompt", { onShowTerm("system_prompt") }) }
            }

            Card(colors = CardDefaults.cardColors(containerColor = SlateSurface)) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Hazır Deney Soruları", style = MaterialTheme.typography.labelLarge, color = CyanAccent)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(presets) { (title, prompt) ->
                            FilterChip(
                                selected = userPrompt == prompt,
                                onClick = { userPrompt = prompt },
                                label = { Text(title) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = userPrompt,
                        onValueChange = { userPrompt = it },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5,
                        label = { Text("Deney Sorun (\"Prompt\")") }
                    )

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Yaratıcılık (\"Temperature\")",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = String.format(Locale.US, "%.2f", temperature),
                                color = tempZoneColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Slider(
                            value = temperature,
                            onValueChange = { temperature = it },
                            valueRange = 0.0f..1.5f
                        )
                        Text(text = tempZoneText, style = MaterialTheme.typography.bodySmall, color = tempZoneColor)
                    }

                    HorizontalDivider(color = SlateSurfaceAlt)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Halüsinasyon Kalkanı (\"System Prompt\")",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = if (strictShield) "Açık: Bilmiyorsan kesinlikle uydurma" else "Kapalı: Serbest ve iddialı cevap",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (strictShield) EmeraldAccent else TextSecondary
                            )
                        }
                        Switch(checked = strictShield, onCheckedChange = { strictShield = it })
                    }

                    if (engineConfig.isReadyForLiveApi()) {
                        Button(
                            onClick = {
                                if (userPrompt.isBlank()) return@Button
                                isRunning = true
                                errorMsg = null
                                liveOutput = ""
                                val tag = String.format(
                                    Locale.US,
                                    "Temp=%.2f | Kalkan=%s",
                                    temperature,
                                    if (strictShield) "AÇIK" else "KAPALI"
                                )
                                scope.launch {
                                    val resp = engineClient.generateStreaming(
                                        config = engineConfig,
                                        systemPrompt = systemPrompt,
                                        userPrompt = userPrompt,
                                        temperature = temperature.toDouble(),
                                        maxTokens = 600
                                    ) { chunk ->
                                        mainHandler.post { liveOutput = chunk }
                                    }
                                    isRunning = false
                                    if (resp.error != null) {
                                        errorMsg = resp.error
                                    } else {
                                        if (currentRun != null) previousRun = currentRun
                                        currentRun = RunSnapshot(tag, resp.text, resp)
                                        liveOutput = resp.text
                                    }
                                }
                            },
                            enabled = !isRunning,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (isRunning) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("Motor Çalışıyor...")
                            } else {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Canlı Çalıştır (${engineConfig.provider.id.uppercase()})")
                            }
                        }
                    } else {
                        val combinedBridgePrompt = "SİSTEM KURALI:\n$systemPrompt\n\nSORU:\n$userPrompt"
                        BridgeHelperCard(
                            title = "Kaputun Altı Deneyi",
                            generatedPrompt = combinedBridgePrompt,
                            pastedReply = bridgePasted,
                            onPastedReplyChange = { bridgePasted = it },
                            onCopyPrompt = {
                                clipboard.setText(AnnotatedString(combinedBridgePrompt))
                                onShowMessage("Deney istemi panoya kopyalandı.")
                            },
                            actionLabel = "Yapıştırılan Cevabı Kaydet & Kıyasla",
                            onUsePasted = {
                                val inTok = AiEngineClient.estimateTurkishTokens(combinedBridgePrompt)
                                val outTok = AiEngineClient.estimateTurkishTokens(bridgePasted)
                                val fakeResp = AiResponse(
                                    text = bridgePasted.trim(),
                                    inputTokens = inTok,
                                    outputTokens = outTok,
                                    estimatedCostUsd = 0.0,
                                    elapsedMs = 0L,
                                    isEstimatedTokens = true
                                )
                                val tag = "Köprü Modu | Kalkan=${if (strictShield) "AÇIK" else "KAPALI"}"
                                if (currentRun != null) previousRun = currentRun
                                currentRun = RunSnapshot(tag, fakeResp.text, fakeResp)
                                liveOutput = fakeResp.text
                                bridgePasted = ""
                                onShowMessage("Cevap kaydedildi; şimdi kalkanı değiştirip ikinci testi yap.")
                            }
                        )
                    }
                }
            }
        }
    }

    val outputPanel: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (errorMsg != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RoseAccent.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, RoseAccent)
                ) {
                    Text(
                        text = errorMsg ?: "",
                        modifier = Modifier.padding(12.dp),
                        color = RoseAccent,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SlateSurface)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = currentRun?.let { "Son Çıktı (${it.title})" } ?: "Canlı Çıktı Paneli",
                        style = MaterialTheme.typography.titleSmall,
                        color = CyanAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = liveOutput.ifBlank {
                            "Burada modelin cevabı kelime kelime akacak. İlk denemeyi Kalkan KAPALI yapıp, ikinciyi Kalkan AÇIK çalıştırarak iki çıktıyı alt alta kıyaslayabilirsin."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (liveOutput.isBlank()) TextSecondary else TextPrimary
                    )
                    currentRun?.let {
                        TelemetryCard(response = it.response, label = "Son Çalıştırma")
                    }
                }
            }

            previousRun?.let { prev ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SlateSurfaceAlt),
                    border = BorderStroke(1.dp, TextSecondary.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Önceki Çalıştırma ile Kıyasla (${prev.title})",
                            style = MaterialTheme.typography.labelLarge,
                            color = AmberAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = prev.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }

    if (isTablet) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) { controlsPanel() }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) { outputPanel() }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            controlsPanel()
            outputPanel()
        }
    }
}

@Composable
fun Module8Screen(
    engineConfig: EngineConfig,
    engineClient: AiEngineClient,
    profileCard: UserProfileCard?,
    onShowTerm: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val isTablet = LocalConfiguration.current.screenWidthDp >= 720
    val scope = rememberCoroutineScope()
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val clipboard = LocalClipboardManager.current

    val defaultQ = profileCard?.interests?.firstOrNull()?.let { topic ->
        "$topic konusunda yeni başlayan birine tek paragrafta pratik, ölçülebilir ve masrafsız ilk adım öner."
    } ?: "Evdeki bir elektrik veya mekanik arızayı teşhis ederken güvenli şekilde ilk 3 kontrol adımını yaz."

    var question by remember { mutableStateOf(defaultQ) }
    var candidateAnswer by remember { mutableStateOf("") }
    var candidateResp by remember { mutableStateOf<AiResponse?>(null) }

    val criteria = remember {
        mutableStateListOf(
            "Doğruluk ve somutluk: Yuvarlak laf veya uydurma bilgi yok",
            "Kısalık ve netlik: Gereksiz uzatma ve süslü giriş cümlesi yok",
            "Uygulanabilirlik: Hemen test edilebilecek açık adımlar içeriyor"
        )
    }
    var newCriterion by remember { mutableStateOf("") }

    var isGeneratingCandidate by remember { mutableStateOf(false) }
    var isJudging by remember { mutableStateOf(false) }
    var judgeLiveText by remember { mutableStateOf("") }
    var evalReport by remember { mutableStateOf<EvalReport?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var bridgeJudgePasted by remember { mutableStateOf("") }

    val controlsPanel: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Modül 8: Hakem ve Maliyet",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Yapay zekâ cevabını 'fena olmamış' diye göz kararı geçme. Kendi kriterlerini koy, ikinci bir Hakem istemine (\"LLM-as-a-Judge\") 1–5 arası puanlat ve jeton maliyetini ölç.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { TermBadge("Değerlendirme Testi", "Evals", { onShowTerm("evals") }) }
                item { TermBadge("Hakem Model", "LLM-as-a-Judge", { onShowTerm("llm_judge") }) }
                item { TermBadge("Parça / Jeton", "Token", { onShowTerm("token") }) }
                item { TermBadge("Kendi Anahtarın", "BYOK", { onShowTerm("byok") }) }
            }

            Card(colors = CardDefaults.cardColors(containerColor = SlateSurface)) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("1. Adım: Soru ve Denetlenecek Cevap", style = MaterialTheme.typography.labelLarge, color = CyanAccent)
                    OutlinedTextField(
                        value = question,
                        onValueChange = { question = it },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4,
                        label = { Text("Görev / Soru") }
                    )

                    if (engineConfig.isReadyForLiveApi()) {
                        OutlinedButton(
                            onClick = {
                                if (question.isBlank()) return@OutlinedButton
                                isGeneratingCandidate = true
                                errorMsg = null
                                candidateAnswer = ""
                                scope.launch {
                                    val resp = engineClient.generateStreaming(
                                        config = engineConfig,
                                        systemPrompt = "Soruya net Türkçe cevap ver.",
                                        userPrompt = question,
                                        temperature = 0.7,
                                        maxTokens = 450
                                    ) { chunk ->
                                        mainHandler.post { candidateAnswer = chunk }
                                    }
                                    isGeneratingCandidate = false
                                    if (resp.error != null) {
                                        errorMsg = resp.error
                                    } else {
                                        candidateResp = resp
                                        candidateAnswer = resp.text
                                    }
                                }
                            },
                            enabled = !isGeneratingCandidate && !isJudging,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isGeneratingCandidate) "Aday Cevap Üretiliyor..." else "Aday Cevabı Motordan Üret")
                        }
                    }

                    OutlinedTextField(
                        value = candidateAnswer,
                        onValueChange = { candidateAnswer = it },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        maxLines = 8,
                        label = { Text("Denetlenecek Cevap (üret veya başka sohbetten yapıştır)") }
                    )

                    HorizontalDivider(color = SlateSurfaceAlt)

                    Text("2. Adım: Hakem Kriterlerin (\"Rubric\")", style = MaterialTheme.typography.labelLarge, color = AmberAccent)
                    criteria.forEachIndexed { idx, crit ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SlateSurfaceAlt
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${idx + 1}. $crit",
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                                if (criteria.size > 1) {
                                    IconButton(
                                        onClick = { criteria.removeAt(idx) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Sil", tint = TextSecondary, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newCriterion,
                            onValueChange = { newCriterion = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            label = { Text("Yeni kriter ekle") }
                        )
                        IconButton(
                            onClick = {
                                if (newCriterion.isNotBlank()) {
                                    criteria.add(newCriterion.trim())
                                    newCriterion = ""
                                }
                            }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Ekle", tint = CyanAccent)
                        }
                    }

                    val judgePrompt = AiEngineClient.buildJudgePrompt(
                        originalQuestion = question,
                        modelAnswer = candidateAnswer,
                        criteria = criteria.toList()
                    )

                    if (engineConfig.isReadyForLiveApi()) {
                        Button(
                            onClick = {
                                if (candidateAnswer.isBlank()) {
                                    onShowMessage("Önce bir aday cevap üret veya yapıştır.")
                                    return@Button
                                }
                                isJudging = true
                                errorMsg = null
                                evalReport = null
                                judgeLiveText = ""
                                scope.launch {
                                    val resp = engineClient.generateStreaming(
                                        config = engineConfig,
                                        systemPrompt = "Sadece istenen JSON formatında dönen tarafsız bir değerlendirme hakemisin.",
                                        userPrompt = judgePrompt,
                                        temperature = 0.1,
                                        maxTokens = 650
                                    ) { chunk ->
                                        mainHandler.post { judgeLiveText = chunk }
                                    }
                                    isJudging = false
                                    if (resp.error != null) {
                                        errorMsg = resp.error
                                    } else {
                                        evalReport = AiEngineClient.parseEvalReport(resp)
                                    }
                                }
                            },
                            enabled = !isJudging && !isGeneratingCandidate && candidateAnswer.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (isJudging) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("Hakem Puanlıyor...")
                            } else {
                                Icon(Icons.Default.Gavel, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Hakeme Puanlat (\"Run Eval\")")
                            }
                        }
                    } else {
                        BridgeHelperCard(
                            title = "Hakem Değerlendirmesi (Evals)",
                            generatedPrompt = judgePrompt,
                            pastedReply = bridgeJudgePasted,
                            onPastedReplyChange = { bridgeJudgePasted = it },
                            onCopyPrompt = {
                                if (candidateAnswer.isBlank()) {
                                    onShowMessage("Önce yukarıdaki kutuya denetlenecek bir cevap yapıştır.")
                                } else {
                                    clipboard.setText(AnnotatedString(judgePrompt))
                                    onShowMessage("Hakem istemi kopyalandı. Sohbet uygulamanda çalıştırıp JSON cevabı yapıştır.")
                                }
                            },
                            actionLabel = "Hakem Karnesini Çıkar",
                            onUsePasted = {
                                val fakeJudgeResp = AiResponse(
                                    text = bridgeJudgePasted.trim(),
                                    inputTokens = AiEngineClient.estimateTurkishTokens(judgePrompt),
                                    outputTokens = AiEngineClient.estimateTurkishTokens(bridgeJudgePasted),
                                    estimatedCostUsd = 0.0,
                                    elapsedMs = 0L,
                                    isEstimatedTokens = true
                                )
                                evalReport = AiEngineClient.parseEvalReport(fakeJudgeResp)
                                bridgeJudgePasted = ""
                            }
                        )
                    }
                }
            }
        }
    }

    val resultPanel: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (errorMsg != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RoseAccent.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, RoseAccent)
                ) {
                    Text(
                        text = errorMsg ?: "",
                        modifier = Modifier.padding(12.dp),
                        color = RoseAccent,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            if (isJudging && judgeLiveText.isNotBlank()) {
                Card(colors = CardDefaults.cardColors(containerColor = SlateSurface)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Hakem İnceliyor...", color = AmberAccent, style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(6.dp))
                        Text(judgeLiveText, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }

            val report = evalReport
            if (report != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Hakem Karnesi (\"Eval Report\")",
                                style = MaterialTheme.typography.titleMedium,
                                color = CyanAccent,
                                fontWeight = FontWeight.Bold
                            )
                            if (report.overallScore > 0.0) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (report.overallScore >= 4.0) EmeraldAccent else AmberAccent
                                ) {
                                    Text(
                                        text = String.format(Locale.US, "%.1f / 5.0", report.overallScore),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        color = SlateBg,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Text(
                            text = report.verdict,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium
                        )

                        if (report.items.isNotEmpty()) {
                            report.items.forEach { item ->
                                val barColor = when {
                                    item.score >= 4 -> EmeraldAccent
                                    item.score == 3 -> AmberAccent
                                    else -> RoseAccent
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SlateSurfaceAlt
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = item.criterion,
                                                modifier = Modifier.weight(1f),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = "${item.score}/5",
                                                color = barColor,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { item.score / 5f },
                                            modifier = Modifier.fillMaxWidth(),
                                            color = barColor,
                                            trackColor = SlateBg
                                        )
                                        if (item.note.isNotBlank()) {
                                            Text(
                                                text = item.note,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = report.rawText,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }

                        candidateResp?.let {
                            TelemetryCard(response = it, label = "1. Aday Cevap Maliyeti")
                        }
                        TelemetryCard(response = report.judgeResponse, label = "2. Hakem Denetimi Maliyeti")

                        val totalCost = (candidateResp?.estimatedCostUsd ?: 0.0) + report.judgeResponse.estimatedCostUsd
                        val totalTok = (candidateResp?.let { it.inputTokens + it.outputTokens } ?: 0) +
                            report.judgeResponse.inputTokens + report.judgeResponse.outputTokens
                        if (engineConfig.provider != AiProvider.BRIDGE) {
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "Bu çift geçişli deney toplam %d jeton harcadı (1000 tekrar ≈ $%.3f).",
                                    totalTok,
                                    totalCost * 1000.0
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = AmberAccent
                            )
                        }
                    }
                }
            } else if (!isJudging) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SlateSurface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Hakem Karnesi Bekleniyor",
                            style = MaterialTheme.typography.titleSmall,
                            color = CyanAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Bir cevabı denetlettiğinde her kriter için 1–5 puan çubuğu, zayıf nokta notu ve iki aşamanın (üretim + hakem) toplam jeton faturası burada açılacak.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }

    if (isTablet) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) { controlsPanel() }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) { resultPanel() }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            controlsPanel()
            resultPanel()
        }
    }
}
