package com.aitezgahi.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.aitezgahi.app.data.AiProvider
import com.aitezgahi.app.data.AppRepository
import com.aitezgahi.app.data.EngineConfig
import com.aitezgahi.app.data.GlossaryTerm
import com.aitezgahi.app.data.ModuleItem
import com.aitezgahi.app.data.UserProfileCard
import com.aitezgahi.app.network.AiEngineClient
import kotlinx.coroutines.launch

@Composable
fun WorkbenchScreen(
    modules: List<ModuleItem>,
    engineConfig: EngineConfig,
    profileCard: UserProfileCard?,
    onOpenModule: (Int) -> Unit,
    onOpenTab: (Int) -> Unit,
    onShowMessage: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AI Tezgâhı v0.1",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Aktif Motor: ${engineConfig.provider.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (engineConfig.isReadyForLiveApi()) EmeraldAccent else AmberAccent
                            )
                        }
                        OutlinedButton(onClick = { onOpenTab(2) }) {
                            Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Motor")
                        }
                    }

                    HorizontalDivider(color = SlateSurfaceAlt)

                    if (profileCard != null) {
                        val recMod = modules.firstOrNull { it.id == profileCard.recommendedStartModule }
                        val launchId = if (recMod?.available == true) recMod.id else if (profileCard.recommendedStartModule >= 4) 8 else 1
                        Text(
                            text = "Kişisel Rotan: Modül ${profileCard.recommendedStartModule} —${recMod?.titleTr ?: ""}",
                            style = MaterialTheme.typography.titleSmall,
                            color = CyanAccent,
                            fontWeight = FontWeight.Bold
                        )
                        if (profileCard.reasonTr.isNotBlank()) {
                            Text(
                                text = profileCard.reasonTr,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        if (profileCard.interests.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(profileCard.interests) { tag ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = SlateSurfaceAlt
                                    ) {
                                        Text(
                                            text = "#$tag",
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AmberAccent
                                        )
                                    }
                                }
                            }
                        }
                        Button(
                            onClick = { onOpenModule(launchId) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Önerilen Canlı Tezgâhtan Başla (Modül $launchId)")
                        }
                    } else {
                        Text(
                            text = "Nereden başlayacağından emin değil misin?",
                            style = MaterialTheme.typography.titleSmall,
                            color = AmberAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Sürekli kullandığın yapay zekâdan 10 saniyede Tanı Kartı alıp seviyene ve ilgi alanlarına göre özel başlangıç rotası kurabilirsin.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Button(
                            onClick = { onOpenTab(1) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Tanı Kartı ile Rotamı Kur")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "9 Uygulamalı Laboratuvar (Stanford CS193T Esintili)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        items(modules) { mod ->
            val isRecommended = profileCard?.recommendedStartModule == mod.id
            val borderColor = when {
                isRecommended -> CyanAccent
                mod.available -> EmeraldAccent.copy(alpha = 0.4f)
                else -> SlateSurfaceAlt
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (mod.available) {
                            onOpenModule(mod.id)
                        } else {
                            onShowMessage("Modül ${mod.id} v0.2'de açılacak. Şimdilik Modül 1 ve Modül 8 canlı çalışıyor.")
                        }
                    },
                colors = CardDefaults.cardColors(
                    containerColor = if (mod.available) SlateSurface else SlateSurface.copy(alpha = 0.6f)
                ),
                border = BorderStroke(if (isRecommended) 1.5.dp else 1.dp, borderColor)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${mod.id}.${mod.titleTr}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (mod.available) TextPrimary else TextSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (mod.available) EmeraldAccent.copy(alpha = 0.2f) else SlateSurfaceAlt
                        ) {
                            Text(
                                text = if (mod.available) "CANLI • ${mod.level}" else "Sırada • ${mod.level}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (mod.available) EmeraldAccent else TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = "\"${mod.termEn}\"",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanAccent.copy(alpha = if (mod.available) 1f else 0.6f)
                    )
                    Text(
                        text = mod.shortDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun DiagnosticCardScreen(
    repository: AppRepository,
    profileCard: UserProfileCard?,
    onProfileSaved: (UserProfileCard) -> Unit,
    onProfileCleared: () -> Unit,
    onOpenModule: (Int) -> Unit,
    onShowTerm: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var pastedJson by remember { mutableStateOf("") }
    var parseError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Tanı Kartı Köprüsü",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "API bağlantıları geçmiş sohbetlerini bilmez. Aylardır konuştuğun yapay zekâdan (Gemini, ChatGPT, Claude) gizli bilgi içermeyen 5 satırlık bir Tanı Kartı alıp buraya taşıyabilirsin.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        TermBadge("Bağlam Taşıma", "Context Transfer", { onShowTerm("context_transfer") })

        if (profileCard != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurfaceAlt),
                border = BorderStroke(1.dp, EmeraldAccent)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Aktif Tanı Kartın",
                            style = MaterialTheme.typography.titleSmall,
                            color = EmeraldAccent,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = onProfileCleared) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Sıfırla", color = RoseAccent)
                        }
                    }
                    Text("Seviye: ${profileCard.level}  •  Tarz: ${profileCard.learningStyle}", style = MaterialTheme.typography.bodySmall)
                    Text("Önerilen Başlangıç: Modül ${profileCard.recommendedStartModule}", style = MaterialTheme.typography.bodySmall, color = CyanAccent)
                    if (profileCard.interests.isNotEmpty()) {
                        Text("İlgi Alanları: ${profileCard.interests.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = AmberAccent)
                    }
                    if (profileCard.reasonTr.isNotBlank()) {
                        Text(profileCard.reasonTr, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = SlateSurface)) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Yöntem 1: Seni Tanıyan Yapay Zekâya Sor",
                    style = MaterialTheme.typography.titleSmall,
                    color = CyanAccent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "1) Aşağıdaki düğmeyle hazır Tanı İstemini kopyala.\n2) Kendi yapay zekâna yapıştırıp gönder.\n3) Ürettiği { ... } JSON bloğunu kopyalayıp aşağıdaki kutuya yapıştır.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(repository.buildDiagnosticPrompt()))
                        onShowMessage("Tanı İstemi kopyalandı! Şimdi kendi yapay zekâna yapıştır.")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("1. Tanı İstemini Kopyala")
                }

                OutlinedTextField(
                    value = pastedJson,
                    onValueChange = {
                        pastedJson = it
                        parseError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    maxLines = 8,
                    label = { Text("2. Yapay zekânın ürettiği JSON kartını yapıştır") }
                )

                if (parseError != null) {
                    Text(text = parseError ?: "", color = RoseAccent, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    onClick = {
                        repository.parseProfileCardJson(pastedJson)
                            .onSuccess { card ->
                                repository.saveProfileCard(card)
                                onProfileSaved(card)
                                pastedJson = ""
                                onShowMessage("Tanı Kartı kaydedildi! Önerilen başlangıç: Modül ${card.recommendedStartModule}")
                            }
                            .onFailure { err ->
                                parseError = err.message
                            }
                    },
                    enabled = pastedJson.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Kartı Oku ve Rotamı Kaydet")
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = SlateSurface)) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Yöntem 2: 5 Saniyede Elle Seç",
                    style = MaterialTheme.typography.titleSmall,
                    color = AmberAccent,
                    fontWeight = FontWeight.Bold
                )
                OutlinedButton(
                    onClick = {
                        val card = UserProfileCard(
                            level = "baslangic",
                            learningStyle = "uygulamali",
                            recommendedStartModule = 1,
                            interests = listOf("günlük işler"),
                            reasonTr = "Temel mekanizmayı ve uydurma sınırını oynayarak görmek için Modül 1 en iyi başlangıçtır.",
                            source = "manual"
                        )
                        repository.saveProfileCard(card)
                        onProfileSaved(card)
                        onOpenModule(1)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Yeni Başlıyorum → Modül 1 (Kaputun Altı)")
                }
                OutlinedButton(
                    onClick = {
                        val card = UserProfileCard(
                            level = "ileri",
                            learningStyle = "uygulamali",
                            recommendedStartModule = 8,
                            interests = listOf("sistem tasarımı", "otomasyon"),
                            reasonTr = "Temel sohbet pratiğin hazır; kaliteyi otomatik hakemle ölçmek ve jeton maliyetini yönetmek için Modül 8'den başla.",
                            source = "manual"
                        )
                        repository.saveProfileCard(card)
                        onProfileSaved(card)
                        onOpenModule(8)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Her Gün Kullanıyorum / Geliştiriciyim → Modül 8 (Hakem & Maliyet)")
                }
            }
        }
    }
}

@Composable
fun EngineSettingsScreen(
    repository: AppRepository,
    engineClient: AiEngineClient,
    currentConfig: EngineConfig,
    onConfigSaved: (EngineConfig) -> Unit,
    onShowTerm: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var selectedProvider by remember { mutableStateOf(currentConfig.provider) }
    var apiKey by remember { mutableStateOf(currentConfig.apiKey) }
    var baseUrl by remember { mutableStateOf(currentConfig.baseUrl) }
    var model by remember { mutableStateOf(currentConfig.model) }
    var showKey by remember { mutableStateOf(false) }

    var isTesting by remember { mutableStateOf(false) }
    var testStatus by remember { mutableStateOf<String?>(null) }
    var testSuccess by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Yapay Zekâ Motoru Ayarları",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Kendi API anahtarını (\"BYOK\") veya ev ağındaki yerel motoru bağla; anahtarın yalnızca bu cihazın şifreli kasasında saklanır. API anahtarın yoksa Köprü Modu ücretsiz çalışır.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        TermBadge("Kendi Anahtarını Getir", "BYOK", { onShowTerm("byok") })

        Text("Sağlayıcı Seç", style = MaterialTheme.typography.labelLarge, color = CyanAccent)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AiProvider.entries) { provider ->
                FilterChip(
                    selected = selectedProvider == provider,
                    onClick = {
                        selectedProvider = provider
                        val saved = repository.loadConfigForProvider(provider)
                        apiKey = saved.apiKey
                        baseUrl = saved.baseUrl
                        model = saved.model
                        testStatus = null
                    },
                    label = { Text(provider.name) }
                )
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = SlateSurface)) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = selectedProvider.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = AmberAccent,
                    fontWeight = FontWeight.Bold
                )

                if (selectedProvider == AiProvider.BRIDGE) {
                    Text(
                        text = "Köprü Modu seçiliyken hiçbir API anahtarına gerek yoktur. Laboratuvarlar hazır istem üretir, sen kendi sohbet uygulamanda çalıştırıp cevabı geri yapıştırırsın.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                } else {
                    if (selectedProvider.requiresKey) {
                        OutlinedTextField(
                            value = apiKey,
                            onValueChange = { apiKey = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("API Anahtarı (Cihazda Şifreli Saklanır)") },
                            visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showKey = !showKey }) {
                                    Icon(
                                        imageVector = if (showKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Göster/Gizle"
                                    )
                                }
                            }
                        )
                    }

                    OutlinedTextField(
                        value = model,
                        onValueChange = { model = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Model Adı (varsayılan: ${selectedProvider.defaultModel})") }
                    )

                    OutlinedTextField(
                        value = baseUrl,
                        onValueChange = { baseUrl = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Sunucu Adresi (Base URL)") }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val newCfg = EngineConfig(
                                provider = selectedProvider,
                                apiKey = apiKey.trim(),
                                baseUrl = baseUrl.trim().ifBlank { selectedProvider.defaultBaseUrl },
                                model = model.trim().ifBlank { selectedProvider.defaultModel }
                            )
                            repository.saveEngineConfig(newCfg)
                            onConfigSaved(newCfg)
                            onShowMessage("${selectedProvider.displayName} kaydedildi.")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Kaydet")
                    }

                    if (selectedProvider != AiProvider.BRIDGE) {
                        OutlinedButton(
                            onClick = {
                                val testCfg = EngineConfig(
                                    provider = selectedProvider,
                                    apiKey = apiKey.trim(),
                                    baseUrl = baseUrl.trim().ifBlank { selectedProvider.defaultBaseUrl },
                                    model = model.trim().ifBlank { selectedProvider.defaultModel }
                                )
                                isTesting = true
                                testStatus = null
                                scope.launch {
                                    val resp = engineClient.testConnection(testCfg)
                                    isTesting = false
                                    if (resp.error != null) {
                                        testSuccess = false
                                        testStatus = resp.error
                                    } else {
                                        testSuccess = true
                                        testStatus = "Bağlantı başarılı (${resp.elapsedMs} ms): ${resp.text}"
                                    }
                                }
                            },
                            enabled = !isTesting,
                            modifier = Modifier.weight(1f)
                        ) {
                            if (isTesting) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Text("Test Et")
                            }
                        }
                    }
                }

                if (testStatus != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (testSuccess) EmeraldAccent.copy(alpha = 0.15f) else RoseAccent.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = testStatus ?: "",
                            modifier = Modifier.padding(10.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (testSuccess) EmeraldAccent else RoseAccent
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GlossaryScreen(
    glossary: List<GlossaryTerm>,
    onOpenModule: (Int) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(glossary, query) {
        if (query.isBlank()) glossary
        else glossary.filter {
            it.titleTr.contains(query, ignoreCase = true) ||
                it.termEn.contains(query, ignoreCase = true) ||
                it.summary.contains(query, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Çift Etiketli Terimler Sözlüğü",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Türkçe veya İngilizce terim ara (ör. Token, Evals)...") }
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered) { term ->
                Card(colors = CardDefaults.cardColors(containerColor = SlateSurface)) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = term.titleTr,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "\"${term.termEn}\"",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyanAccent
                                )
                            }
                            if (term.linkedModuleId == 1 || term.linkedModuleId == 8) {
                                TextButton(onClick = { onOpenModule(term.linkedModuleId) }) {
                                    Text("Modül ${term.linkedModuleId}'de Gör →", color = AmberAccent)
                                }
                            }
                        }
                        Text(
                            text = term.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "Örnek: ${term.example}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}
