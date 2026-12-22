package com.aitezgahi.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aitezgahi.app.data.*
import com.aitezgahi.app.network.AiEngineClient
import kotlinx.coroutines.launch

@Composable
fun WorkbenchScreen(
    isWide: Boolean,
    lang: AppLang,
    strings: UiStrings,
    onChangeLang: (AppLang) -> Unit,
    curriculum: CurriculumData,
    engineConfig: EngineConfig,
    profileCard: UserProfileCard?,
    onOpenModule: (Int) -> Unit,
    onGoDiagnostic: () -> Unit,
    onGoEngines: () -> Unit
) {
    var infoMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Üst Özet Kartı
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = CardDark,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.appTitle, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        val engineText = if (engineConfig.isReadyForLiveApi()) {
                            "${engineConfig.provider.displayName} (${engineConfig.model})"
                        } else {
                            engineConfig.provider.displayName
                        }
                        Text(
                            "${strings.activeEngine}: $engineText",
                            color = if (engineConfig.isReadyForLiveApi()) GreenOk else AmberAccent,
                            fontSize = 12.sp
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (!isWide) {
                            LanguageSelector(current = lang, onSelect = onChangeLang, compact = true)
                        }
                        OutlinedButton(onClick = onGoEngines) {
                            Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.engineBtn)
                        }
                    }
                }

                HorizontalDivider(color = BorderSubtle)

                if (profileCard == null) {
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                                Text(strings.notSureTitle, color = AmberAccent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(strings.notSureDesc, color = TextMuted, fontSize = 12.sp)
                            }
                            Button(onClick = onGoDiagnostic) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.setupRouteBtn)
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(strings.notSureTitle, color = AmberAccent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(strings.notSureDesc, color = TextMuted, fontSize = 12.sp)
                            Button(onClick = onGoDiagnostic, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.setupRouteBtn)
                            }
                        }
                    }
                } else {
                    val recMod = curriculum.modules.firstOrNull { it.id == profileCard.recommendedStartModule }
                    val targetLive = if (recMod?.available == true) recMod.id else 8
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            strings.personalRoute(profileCard.recommendedStartModule, recMod?.titleTr ?: ""),
                            color = CyanAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        if (profileCard.reasonTr.isNotBlank()) {
                            Text(profileCard.reasonTr, color = TextPrimary, fontSize = 13.sp)
                        }
                        Button(onClick = { onOpenModule(targetLive) }) {
                            Text(strings.startRecommended(targetLive))
                        }
                    }
                }
            }
        }

        infoMsg?.let { msg ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = AmberAccent.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(msg, color = AmberAccent, fontSize = 13.sp, modifier = Modifier.padding(12.dp))
            }
        }

        Text(strings.labsTitle, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)

        if (isWide) {
            curriculum.modules.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { mod ->
                        ModuleCard(
                            mod = mod,
                            lang = lang,
                            strings = strings,
                            isRecommended = profileCard?.recommendedStartModule == mod.id,
                            modifier = Modifier.weight(1f).heightIn(min = 148.dp),
                            onClick = {
                                if (mod.available) onOpenModule(mod.id)
                                else infoMsg = strings.soonMsg(mod.id)
                            }
                        )
                    }
                    repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        } else {
            curriculum.modules.forEach { mod ->
                ModuleCard(
                    mod = mod,
                    lang = lang,
                    strings = strings,
                    isRecommended = profileCard?.recommendedStartModule == mod.id,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        if (mod.available) onOpenModule(mod.id)
                        else infoMsg = strings.soonMsg(mod.id)
                    }
                )
            }
        }
    }
}

@Composable
private fun ModuleCard(
    mod: ModuleItem,
    lang: AppLang,
    strings: UiStrings,
    isRecommended: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val borderColor = when {
        isRecommended -> AmberAccent
        mod.available -> CyanAccent.copy(alpha = 0.65f)
        else -> BorderSubtle.copy(alpha = 0.6f)
    }
    val bgColor = if (mod.available) CardDark else CardDark.copy(alpha = 0.55f)

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(if (mod.available || isRecommended) 1.5.dp else 1.dp, borderColor),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${mod.id}. ${mod.titleTr}",
                    color = if (mod.available) TextPrimary else TextMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (mod.available) GreenOk.copy(alpha = 0.16f) else CardAlt
                ) {
                    Text(
                        text = if (mod.available) "${strings.liveBadge} • ${mod.level}" else "${strings.soonBadge} • ${mod.level}",
                        color = if (mod.available) GreenOk else TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
            if (lang != AppLang.EN) {
                Text("\"${mod.termEn}\"", color = CyanAccent.copy(alpha = if (mod.available) 0.9f else 0.5f), fontSize = 11.sp)
            }
            Text(
                mod.shortDesc,
                color = if (mod.available) TextMuted else TextMuted.copy(alpha = 0.7f),
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EnginesScreen(
    lang: AppLang,
    strings: UiStrings,
    repo: AppRepository,
    client: AiEngineClient,
    currentConfig: EngineConfig,
    onSave: (EngineConfig) -> Unit,
    onOpenGlossary: (String) -> Unit
) {
    var selectedProvider by remember { mutableStateOf(currentConfig.provider) }
    var apiKey by remember(selectedProvider) { mutableStateOf(repo.loadConfigForProvider(selectedProvider).apiKey) }
    var model by remember(selectedProvider) { mutableStateOf(repo.loadConfigForProvider(selectedProvider).model) }
    var baseUrl by remember(selectedProvider) { mutableStateOf(repo.loadConfigForProvider(selectedProvider).baseUrl) }
    var showKey by remember { mutableStateOf(false) }

    var fetchedModels by remember(selectedProvider) { mutableStateOf<List<String>>(emptyList()) }
    var isFetchingModels by remember { mutableStateOf(false) }
    var isTesting by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var statusOk by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    val modelChoices = remember(selectedProvider, fetchedModels) {
        if (fetchedModels.isNotEmpty()) fetchedModels else selectedProvider.suggestedModels
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(strings.engineTitle, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(strings.engineDesc, color = TextMuted, fontSize = 13.sp)

        Text(strings.selectProvider, color = CyanAccent, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AiProvider.entries.forEach { p ->
                FilterChip(
                    selected = selectedProvider == p,
                    onClick = {
                        selectedProvider = p
                        statusMsg = null
                    },
                    label = { Text(p.name, fontSize = 12.sp) }
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = CardDark,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(selectedProvider.displayName, color = AmberAccent, fontWeight = FontWeight.Bold, fontSize = 15.sp)

                if (selectedProvider == AiProvider.BRIDGE) {
                    Text(strings.bridgeInfo, color = TextMuted, fontSize = 13.sp)
                    Button(
                        onClick = {
                            onSave(EngineConfig(provider = AiProvider.BRIDGE))
                            statusOk = true
                            statusMsg = "OK: ${AiProvider.BRIDGE.displayName}"
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(strings.saveBtn)
                    }
                } else {
                    if (selectedProvider.requiresKey) {
                        OutlinedTextField(
                            value = apiKey,
                            onValueChange = { apiKey = it.trim() },
                            label = { Text(strings.apiKeyLabel) },
                            singleLine = true,
                            visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showKey = !showKey }) {
                                    Icon(
                                        if (showKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = null
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Şıklı Model Seçimi + Hesaptaki Modelleri Getir
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.quickModels, color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        if (selectedProvider != AiProvider.ANTHROPIC) {
                            TextButton(
                                enabled = !isFetchingModels,
                                onClick = {
                                    isFetchingModels = true
                                    statusMsg = null
                                    val cfg = EngineConfig(selectedProvider, apiKey, baseUrl, model)
                                    scope.launch {
                                        val res = client.fetchAvailableModels(cfg)
                                        isFetchingModels = false
                                        res.onSuccess { list ->
                                            fetchedModels = list
                                            if (list.isNotEmpty() && !list.contains(model)) {
                                                model = list.first()
                                            }
                                            statusOk = true
                                            statusMsg = "${list.size} model listelendi."
                                        }.onFailure { err ->
                                            statusOk = false
                                            statusMsg = err.message
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isFetchingModels) strings.fetchingModels else strings.fetchModelsBtn, fontSize = 12.sp)
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        modelChoices.forEach { m ->
                            FilterChip(
                                selected = model == m,
                                onClick = { model = m },
                                label = { Text(m, fontSize = 11.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = model,
                        onValueChange = { model = it.trim() },
                        label = { Text(strings.modelLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = baseUrl,
                        onValueChange = { baseUrl = it.trim() },
                        label = { Text(strings.baseUrlLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                val cfg = EngineConfig(selectedProvider, apiKey, baseUrl, model)
                                onSave(cfg)
                                statusOk = true
                                statusMsg = "OK: ${selectedProvider.name} ($model)"
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.saveBtn)
                        }
                        OutlinedButton(
                            enabled = !isTesting,
                            onClick = {
                                isTesting = true
                                statusMsg = null
                                val cfg = EngineConfig(selectedProvider, apiKey, baseUrl, model)
                                scope.launch {
                                    val resp = client.testConnection(cfg)
                                    isTesting = false
                                    if (resp.error != null) {
                                        statusOk = false
                                        statusMsg = resp.error
                                    } else {
                                        statusOk = true
                                        statusMsg = "OK (${resp.elapsedMs} ms): ${resp.text}"
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            if (isTesting) WaveDots() else Text(strings.testBtn)
                        }
                    }
                }

                statusMsg?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (statusOk) GreenOk.copy(alpha = 0.14f) else RedWarn.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, if (statusOk) GreenOk else RedWarn)
                    ) {
                        Text(
                            msg,
                            color = if (statusOk) GreenOk else RedWarn,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DiagnosticScreen(
    lang: AppLang,
    strings: UiStrings,
    repo: AppRepository,
    profileCard: UserProfileCard?,
    onSaveProfile: (UserProfileCard) -> Unit,
    onClearProfile: () -> Unit,
    onOpenGlossary: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val promptText = remember(lang) { repo.buildDiagnosticPrompt(lang) }
    var pastedJson by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(strings.tabDiagnostic, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(strings.notSureDesc, color = TextMuted, fontSize = 13.sp)

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = CardDark,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(promptText))
                        feedback = strings.copiedMsg
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.copyPrompt)
                }

                OutlinedTextField(
                    value = pastedJson,
                    onValueChange = { pastedJson = it },
                    label = { Text("JSON ({ ... })") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        repo.parseProfileCardJson(pastedJson).onSuccess { card ->
                            onSaveProfile(card)
                            pastedJson = ""
                            feedback = "OK: Modül ${card.recommendedStartModule}"
                        }.onFailure { err ->
                            feedback = err.message
                        }
                    },
                    enabled = pastedJson.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.saveBtn)
                }

                feedback?.let { Text(it, color = CyanAccent, fontSize = 12.sp) }
            }
        }

        profileCard?.let { card ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CardAlt,
                border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Level: ${card.level}  •  Style: ${card.learningStyle}", color = CyanAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    if (card.interests.isNotEmpty()) {
                        Text(card.interests.joinToString(", "), color = TextMuted, fontSize = 12.sp)
                    }
                    if (card.reasonTr.isNotBlank()) {
                        Text(card.reasonTr, color = TextPrimary, fontSize = 13.sp)
                    }
                    TextButton(onClick = onClearProfile) {
                        Text("Reset", color = RedWarn)
                    }
                }
            }
        }
    }
}

@Composable
fun GlossaryScreen(
    lang: AppLang,
    strings: UiStrings,
    terms: List<GlossaryTerm>,
    onOpenModule: (Int) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, terms) {
        if (query.isBlank()) terms
        else terms.filter {
            it.titleTr.contains(query, ignoreCase = true) ||
                it.termEn.contains(query, ignoreCase = true) ||
                it.summary.contains(query, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(strings.glossaryTitle, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(strings.glossarySearch) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        filtered.forEach { term ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CardDark,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(formatTermLabel(term, lang), color = CyanAccent, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(term.summary, color = TextPrimary, fontSize = 13.sp, lineHeight = 19.sp)
                    Text(term.example, color = TextMuted, fontSize = 12.sp)
                    if (term.linkedModuleId == 1 || term.linkedModuleId == 8) {
                        TextButton(onClick = { onOpenModule(term.linkedModuleId) }) {
                            Text(strings.seeInModule(term.linkedModuleId), color = AmberAccent, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
