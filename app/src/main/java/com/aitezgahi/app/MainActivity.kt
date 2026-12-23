package com.aitezgahi.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aitezgahi.app.data.*
import com.aitezgahi.app.network.AiEngineClient
import com.aitezgahi.app.ui.*

enum class MainTab { WORKBENCH, DIAGNOSTIC, ENGINES, GLOSSARY }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = AppRepository(applicationContext)
        val client = AiEngineClient()
        setContent {
            AiTezgahiTheme {
                AiTezgahiApp(repo = repo, client = client)
            }
        }
    }
}

@Composable
fun AiTezgahiApp(repo: AppRepository, client: AiEngineClient) {
    var lang by remember { mutableStateOf(repo.loadLanguage()) }
    var curriculum by remember(lang) { mutableStateOf(repo.loadCurriculum(lang)) }
    val strings = remember(lang) { stringsFor(lang) }

    var engineConfig by remember { mutableStateOf(repo.loadEngineConfig()) }
    var profileCard by remember { mutableStateOf(repo.loadProfileCard()) }
    var activeTab by remember { mutableStateOf(MainTab.WORKBENCH) }
    var activeModuleId by rememberSaveable { mutableStateOf<Int?>(null) }
    var popupTerm by remember { mutableStateOf<GlossaryTerm?>(null) }

    val onChangeLang: (AppLang) -> Unit = { newLang ->
        lang = newLang
        repo.saveLanguage(newLang)
        curriculum = repo.loadCurriculum(newLang)
    }

    val openGlossary: (String) -> Unit = { id ->
        popupTerm = curriculum.glossary.firstOrNull { it.id == id }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = BgDark) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            val isWide = maxWidth >= 800.dp

            var openModule8SpecialLab by rememberSaveable { mutableStateOf(false) }

            if (activeModuleId != null) {
                when (activeModuleId) {
                    1 -> Module1RealScreen(
                        isWide = isWide,
                        lang = lang,
                        strings = strings,
                        engineConfig = engineConfig,
                        client = client,
                        glossary = curriculum.glossary,
                        onOpenGlossary = openGlossary,
                        onBack = { activeModuleId = null },
                        onOpenEngineSettings = { activeModuleId = null; activeTab = MainTab.ENGINES }
                    )
                    2 -> Module2RealScreen(
                        isWide = isWide,
                        lang = lang,
                        strings = strings,
                        engineConfig = engineConfig,
                        client = client,
                        glossary = curriculum.glossary,
                        onOpenGlossary = openGlossary,
                        onBack = { activeModuleId = null },
                        onOpenEngineSettings = { activeModuleId = null; activeTab = MainTab.ENGINES }
                    )
                    8 -> if (openModule8SpecialLab) {
                        Module8EvalScreen(
                            isWide = isWide,
                            lang = lang,
                            strings = strings,
                            engineConfig = engineConfig,
                            client = client,
                            glossary = curriculum.glossary,
                            onOpenGlossary = openGlossary,
                            onBack = { openModule8SpecialLab = false }
                        )
                    } else {
                        val specialBtn = when (lang) {
                            AppLang.TR -> "Özel Hakem & Maliyet Tezgâhını Aç →"
                            AppLang.EN -> "Open Dedicated Judge & Cost Lab →"
                            AppLang.RU -> "Открыть стенд судьи и стоимости →"
                        }
                        UniversalLessonScreen(
                            lesson = getModule8Lesson(lang),
                            isWide = isWide,
                            lang = lang,
                            strings = strings,
                            engineConfig = engineConfig,
                            client = client,
                            glossary = curriculum.glossary,
                            onOpenGlossary = openGlossary,
                            onBack = { openModule8SpecialLab = false; activeModuleId = null },
                            extraLabAction = specialBtn to { openModule8SpecialLab = true }
                        )
                    }
                    2, 3, 4, 5, 6, 7, 9 -> {
                        val lesson = when (activeModuleId) {
                            2 -> getModule2Lesson(lang)
                            3 -> getModule3Lesson(lang)
                            4 -> getModule4Lesson(lang)
                            5 -> getModule5Lesson(lang)
                            6 -> getModule6Lesson(lang)
                            7 -> getModule7Lesson(lang)
                            else -> getModule9Lesson(lang)
                        }
                        UniversalLessonScreen(
                            lesson = lesson,
                            isWide = isWide,
                            lang = lang,
                            strings = strings,
                            engineConfig = engineConfig,
                            client = client,
                            glossary = curriculum.glossary,
                            onOpenGlossary = openGlossary,
                            onBack = { activeModuleId = null }
                        )
                    }
                    else -> activeModuleId = null
                }
            } else if (isWide) {
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(containerColor = CardDark) {
                        Spacer(Modifier.height(10.dp))
                        NavItem(MainTab.WORKBENCH, strings.tabWorkbench, Icons.Default.Build, activeTab) { activeTab = it }
                        NavItem(MainTab.DIAGNOSTIC, strings.tabDiagnostic, Icons.Default.AutoAwesome, activeTab) { activeTab = it }
                        NavItem(MainTab.ENGINES, strings.tabEngines, Icons.Default.Tune, activeTab) { activeTab = it }
                        NavItem(MainTab.GLOSSARY, strings.tabGlossary, Icons.Default.Book, activeTab) { activeTab = it }
                        Spacer(Modifier.weight(1f))
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(bottom = 14.dp)
                        ) {
                            AppLang.entries.forEach { l ->
                                FilterChip(
                                    selected = l == lang,
                                    onClick = { onChangeLang(l) },
                                    label = { Text(l.label, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        MainTabContent(
                            tab = activeTab,
                            isWide = true,
                            lang = lang,
                            strings = strings,
                            onChangeLang = onChangeLang,
                            curriculum = curriculum,
                            engineConfig = engineConfig,
                            profileCard = profileCard,
                            repo = repo,
                            client = client,
                            onOpenModule = { activeModuleId = it },
                            onGoTab = { activeTab = it },
                            onSaveEngine = {
                                repo.saveEngineConfig(it)
                                engineConfig = it
                            },
                            onSaveProfile = {
                                repo.saveProfileCard(it)
                                profileCard = it
                            },
                            onClearProfile = {
                                repo.clearProfileCard()
                                profileCard = null
                            },
                            onOpenGlossary = openGlossary
                        )
                    }
                }
            } else {
                Scaffold(
                    containerColor = BgDark,
                    bottomBar = {
                        NavigationBar(containerColor = CardDark) {
                            NavigationBarItem(
                                selected = activeTab == MainTab.WORKBENCH,
                                onClick = { activeTab = MainTab.WORKBENCH },
                                icon = { Icon(Icons.Default.Build, null) },
                                label = { Text(strings.tabWorkbench, fontSize = 11.sp) }
                            )
                            NavigationBarItem(
                                selected = activeTab == MainTab.DIAGNOSTIC,
                                onClick = { activeTab = MainTab.DIAGNOSTIC },
                                icon = { Icon(Icons.Default.AutoAwesome, null) },
                                label = { Text(strings.tabDiagnostic, fontSize = 11.sp) }
                            )
                            NavigationBarItem(
                                selected = activeTab == MainTab.ENGINES,
                                onClick = { activeTab = MainTab.ENGINES },
                                icon = { Icon(Icons.Default.Tune, null) },
                                label = { Text(strings.tabEngines, fontSize = 11.sp) }
                            )
                            NavigationBarItem(
                                selected = activeTab == MainTab.GLOSSARY,
                                onClick = { activeTab = MainTab.GLOSSARY },
                                icon = { Icon(Icons.Default.Book, null) },
                                label = { Text(strings.tabGlossary, fontSize = 11.sp) }
                            )
                        }
                    }
                ) { pad ->
                    Box(modifier = Modifier.padding(pad).fillMaxSize()) {
                        MainTabContent(
                            tab = activeTab,
                            isWide = false,
                            lang = lang,
                            strings = strings,
                            onChangeLang = onChangeLang,
                            curriculum = curriculum,
                            engineConfig = engineConfig,
                            profileCard = profileCard,
                            repo = repo,
                            client = client,
                            onOpenModule = { activeModuleId = it },
                            onGoTab = { activeTab = it },
                            onSaveEngine = {
                                repo.saveEngineConfig(it)
                                engineConfig = it
                            },
                            onSaveProfile = {
                                repo.saveProfileCard(it)
                                profileCard = it
                            },
                            onClearProfile = {
                                repo.clearProfileCard()
                                profileCard = null
                            },
                            onOpenGlossary = openGlossary
                        )
                    }
                }
            }
        }
    }

    popupTerm?.let { term ->
        GlossaryPopupDialog(
            term = term,
            lang = lang,
            strings = strings,
            onDismiss = { popupTerm = null },
            onOpenModule = { id ->
                popupTerm = null
                if (id == 1 || id == 8) activeModuleId = id
            }
        )
    }
}

@Composable
private fun NavItem(
    tab: MainTab,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: MainTab,
    onSelect: (MainTab) -> Unit
) {
    NavigationRailItem(
        selected = active == tab,
        onClick = { onSelect(tab) },
        icon = { Icon(icon, contentDescription = label) },
        label = { Text(label, fontSize = 11.sp) }
    )
}

@Composable
private fun MainTabContent(
    tab: MainTab,
    isWide: Boolean,
    lang: AppLang,
    strings: UiStrings,
    onChangeLang: (AppLang) -> Unit,
    curriculum: CurriculumData,
    engineConfig: EngineConfig,
    profileCard: UserProfileCard?,
    repo: AppRepository,
    client: AiEngineClient,
    onOpenModule: (Int) -> Unit,
    onGoTab: (MainTab) -> Unit,
    onSaveEngine: (EngineConfig) -> Unit,
    onSaveProfile: (UserProfileCard) -> Unit,
    onClearProfile: () -> Unit,
    onOpenGlossary: (String) -> Unit
) {
    when (tab) {
        MainTab.WORKBENCH -> WorkbenchScreen(
            isWide = isWide,
            lang = lang,
            strings = strings,
            onChangeLang = onChangeLang,
            curriculum = curriculum,
            engineConfig = engineConfig,
            profileCard = profileCard,
            onOpenModule = onOpenModule,
            onGoDiagnostic = { onGoTab(MainTab.DIAGNOSTIC) },
            onGoEngines = { onGoTab(MainTab.ENGINES) }
        )
        MainTab.DIAGNOSTIC -> DiagnosticScreen(
            lang = lang,
            strings = strings,
            repo = repo,
            profileCard = profileCard,
            onSaveProfile = onSaveProfile,
            onClearProfile = onClearProfile,
            onOpenGlossary = onOpenGlossary
        )
        MainTab.ENGINES -> EnginesScreen(
            lang = lang,
            strings = strings,
            repo = repo,
            client = client,
            currentConfig = engineConfig,
            onSave = onSaveEngine,
            onOpenGlossary = onOpenGlossary
        )
        MainTab.GLOSSARY -> GlossaryScreen(
            lang = lang,
            strings = strings,
            terms = curriculum.glossary,
            onOpenModule = { id -> if (id == 1 || id == 8) onOpenModule(id) }
        )
    }
}
