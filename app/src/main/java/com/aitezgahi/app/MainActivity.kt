package com.aitezgahi.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import com.aitezgahi.app.data.AppRepository
import com.aitezgahi.app.data.GlossaryTerm
import com.aitezgahi.app.network.AiEngineClient
import com.aitezgahi.app.ui.AiTezgahiTheme
import com.aitezgahi.app.ui.DiagnosticCardScreen
import com.aitezgahi.app.ui.EngineSettingsScreen
import com.aitezgahi.app.ui.GlossaryDialog
import com.aitezgahi.app.ui.GlossaryScreen
import com.aitezgahi.app.ui.Module1Screen
import com.aitezgahi.app.ui.Module8Screen
import com.aitezgahi.app.ui.SlateBg
import com.aitezgahi.app.ui.SlateSurface
import com.aitezgahi.app.ui.TextPrimary
import com.aitezgahi.app.ui.WorkbenchScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = AppRepository(applicationContext)
        val engineClient = AiEngineClient()

        setContent {
            AiTezgahiTheme {
                AiTezgahiApp(repository = repository, engineClient = engineClient)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AiTezgahiApp(
    repository: AppRepository,
    engineClient: AiEngineClient
) {
    val curriculum = remember { repository.loadCurriculum() }
    var engineConfig by remember { mutableStateOf(repository.loadEngineConfig()) }
    var profileCard by remember { mutableStateOf(repository.loadProfileCard()) }

    var selectedTab by remember { mutableIntStateOf(0) }
    var activeModuleId by remember { mutableStateOf<Int?>(null) }
    var dialogTerm by remember { mutableStateOf<GlossaryTerm?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val isTablet = LocalConfiguration.current.screenWidthDp >= 720

    val showMessage: (String) -> Unit = { msg ->
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    val showTermById: (String) -> Unit = { id ->
        dialogTerm = curriculum.glossary.firstOrNull { it.id == id }
    }

    val tabs = listOf(
        "Tezgâh" to Icons.Default.Build,
        "Tanı Kartı" to Icons.Default.AutoAwesome,
        "Motorlar" to Icons.Default.Tune,
        "Sözlük" to Icons.Default.MenuBook
    )

    Scaffold(
        containerColor = SlateBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (activeModuleId != null) {
                val modTitle = curriculum.modules.firstOrNull { it.id == activeModuleId }?.titleTr ?: "Laboratuvar"
                TopAppBar(
                    title = { Text("Modül $activeModuleId: $modTitle") },
                    navigationIcon = {
                        IconButton(onClick = { activeModuleId = null }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SlateSurface,
                        titleContentColor = TextPrimary,
                        navigationIconContentColor = TextPrimary
                    )
                )
            }
        },
        bottomBar = {
            if (!isTablet && activeModuleId == null) {
                NavigationBar(containerColor = SlateSurface) {
                    tabs.forEachIndexed { idx, (label, icon) ->
                        NavigationBarItem(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isTablet && activeModuleId == null) {
                NavigationRail(containerColor = SlateSurface) {
                    tabs.forEachIndexed { idx, (label, icon) ->
                        NavigationRailItem(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) }
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                when (activeModuleId) {
                    1 -> Module1Screen(
                        engineConfig = engineConfig,
                        engineClient = engineClient,
                        profileCard = profileCard,
                        onShowTerm = showTermById,
                        onShowMessage = showMessage
                    )
                    8 -> Module8Screen(
                        engineConfig = engineConfig,
                        engineClient = engineClient,
                        profileCard = profileCard,
                        onShowTerm = showTermById,
                        onShowMessage = showMessage
                    )
                    else -> when (selectedTab) {
                        0 -> WorkbenchScreen(
                            modules = curriculum.modules,
                            engineConfig = engineConfig,
                            profileCard = profileCard,
                            onOpenModule = { id -> activeModuleId = id },
                            onOpenTab = { tab -> selectedTab = tab },
                            onShowMessage = showMessage
                        )
                        1 -> DiagnosticCardScreen(
                            repository = repository,
                            profileCard = profileCard,
                            onProfileSaved = { profileCard = it },
                            onProfileCleared = {
                                repository.clearProfileCard()
                                profileCard = null
                                showMessage("Tanı Kartı sıfırlandı.")
                            },
                            onOpenModule = { id -> activeModuleId = id },
                            onShowTerm = showTermById,
                            onShowMessage = showMessage
                        )
                        2 -> EngineSettingsScreen(
                            repository = repository,
                            engineClient = engineClient,
                            currentConfig = engineConfig,
                            onConfigSaved = { engineConfig = it },
                            onShowTerm = showTermById,
                            onShowMessage = showMessage
                        )
                        3 -> GlossaryScreen(
                            glossary = curriculum.glossary,
                            onOpenModule = { id -> activeModuleId = id }
                        )
                    }
                }
            }
        }
    }

    dialogTerm?.let { term ->
        GlossaryDialog(
            term = term,
            onDismiss = { dialogTerm = null },
            onOpenModule = { id -> activeModuleId = id }
        )
    }
}
