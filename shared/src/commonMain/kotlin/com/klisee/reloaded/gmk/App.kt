package com.klisee.reloaded.gmk

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CatchingPokemon
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Shapes
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private enum class Pushed { About, Saves, Mods, Touch, TouchEditor, TouchAppearance, TouchAssets, Fps, Language, Controls, Updates }

@Composable
fun App(
    repo: GameStore,
    settings: SettingsStore,
    onPickZip: ((PickedFile?) -> Unit) -> Unit,
    onLaunch: () -> Unit,
    onOpenUrl: (String) -> Unit = {},
    onShareLogs: ((String) -> Unit)? = null,
    onPickImage: ((PickedFile?) -> Unit) -> Unit = {},
    onSaveFile: ((String, ByteArray) -> Unit)? = null,
    supportedAbis: List<String> = emptyList(),
    connectedPads: List<String> = emptyList(),
    refreshRate: Float = 60f,
    networkGranted: Boolean = true,
    onRequestNetwork: () -> Unit = {},
    appVersion: String = "0.5.0-dev",
    fontFamily: androidx.compose.ui.text.font.FontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
    colorScheme: ColorScheme? = null,
    shapes: Shapes? = null,
    desktopUi: Boolean = false,
    logo: Painter? = null,
    updateManager: com.klisee.reloaded.gmk.update.UpdateManager? = null,
    onDarkModeChanged: ((String) -> Unit)? = null,
) {
    // El idioma de la interfaz sale del ajuste guardado desde el primer fotograma.
    remember(settings) { UiLanguage.set(settings.language) }
    // Los textos que leen LocalLauncherStrings siguen el idioma elegido en toda la app.
    CompositionLocalProvider(LocalLauncherStrings provides launcherStrings(UiLanguage.code)) {

    var theme by remember { mutableStateOf(settings.theme) }
    var darkMode by remember { mutableStateOf(settings.darkMode) }
    val backdrop = rememberReloadedBackdrop()
    ReloadedTheme(
        theme = theme,
        darkMode = darkMode,
        fontFamily = fontFamily,
        colorSchemeOverride = colorScheme,
        shapesOverride = shapes,
    ) {
        val liquid = LocalLiquidGlass.current
        val tabs = if (liquid) AppTab.entries else MaterialTabs
        CompositionLocalProvider(LocalBackdrop provides if (theme == "liquid") backdrop else null) {
        Box(modifier = Modifier.fillMaxSize()) {
        if (theme == "liquid") {
            BackdropSource(backdrop) { LiquidGlassBackground() }
        }
        BoxWithConstraints {
        val wide = maxWidth >= 900.dp
        var onboarded by remember { mutableStateOf(settings.onboardingDone) }
        var tab by remember { mutableStateOf(AppTab.Home) }
        var pushed by remember { mutableStateOf<Pushed?>(null) }
        // Atrás (gesto o botón) vuelve a la pantalla anterior en lugar de cerrar la app. Las
        // pantallas de edición registran su propio manejador, que tiene prioridad sobre este.
        PlatformBackHandler(enabled = onboarded && (pushed != null || tab != AppTab.Home)) {
            if (pushed != null) {
                pushed = when (pushed) {
                    Pushed.TouchEditor, Pushed.TouchAppearance, Pushed.TouchAssets -> Pushed.Touch
                    else -> null
                }
            } else {
                tab = AppTab.Home
            }
        }
        var revision by remember { mutableStateOf(0) }
        var launching by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()
        val snackbar = remember { SnackbarHostState() }
        val pagerState = rememberPagerState { tabs.size }

        LaunchedEffect(pagerState.currentPage, wide, tabs) {
            if (!wide) {
                tab = tabs[pagerState.currentPage.coerceIn(tabs.indices)]
                revision++
            }
        }

        fun goTo(target: AppTab) {
            val page = tabs.indexOf(target)
            if (wide) {
                if (page >= 0) {
                    tab = target
                    revision++
                }
            } else if (page >= 0) {
                scope.launch { pagerState.animateScrollToPage(page) }
            }
        }

        LaunchedEffect(launching) {
            if (launching) {
                delay(4000)
                launching = false
            }
        }

        // Comprobación silenciosa al abrir: como mucho una vez por hora, y si falla no molesta.
        // Si encuentra algo, no se avisa con una notificación del sistema: se abre un aviso dentro
        // de la app, en el momento en que el usuario la está usando.
        var updateNotice by remember { mutableStateOf<com.klisee.reloaded.gmk.update.GitHubRelease?>(null) }
        var updateDismissed by remember { mutableStateOf(false) }
        LaunchedEffect(updateManager) {
            val manager = updateManager ?: return@LaunchedEffect
            if (!manager.updateSettings.autoCheck) return@LaunchedEffect
            runCatching { manager.check(automatic = true) }
            val found = manager.state.value as? com.klisee.reloaded.gmk.update.UpdateState.Available
            // Una vez descartada, no se vuelve a enseñar en esta sesión: molesta más que ayuda.
            if (found != null && !updateDismissed) updateNotice = found.release
        }

        if (updateNotice != null && updateManager != null) {
            val release = updateNotice!!
            val manager = updateManager
            val updateState by manager.state.collectAsState()
            val updateProgress by manager.progress.collectAsState()
            com.klisee.reloaded.gmk.update.UpdateAvailableDialog(
                release = release,
                state = updateState,
                progress = updateProgress,
                onInstall = {
                    kotlinx.coroutines.MainScope().launch { manager.downloadAndInstall(release) }
                },
                onDismiss = {
                    updateNotice = null
                    updateDismissed = true
                },
                onOpenUrl = onOpenUrl,
                logo = logo,
            )
        }

        if (!onboarded) {
            Onboarding(
                repo = repo,
                settings = settings,
                logo = logo,
                desktop = desktopUi,
                theme = theme,
                onThemeChange = { theme = it },
                onPickZip = onPickZip,
                onOpenUrl = onOpenUrl,
                onFinish = {
                    settings.onboardingDone = true
                    onboarded = true
                    revision++
                },
            )
        } else {

        val current = pushed
        if (current != null) {
            when (current) {
                Pushed.About -> AboutScreen(appVersion = appVersion, logo = logo, onOpenUrl = onOpenUrl, onBack = { pushed = null })
                Pushed.Saves -> SavesScreen(
                    repo = repo,
                    onPickZip = onPickZip,
                    onSaveFile = onSaveFile,
                    onBack = { pushed = null },
                    desktopUi = desktopUi,
                )
                Pushed.Mods -> ModsScreen(
                    repo = repo,
                    settings = settings,
                    onBack = { pushed = null },
                )
                Pushed.Touch -> TouchScreen(
                    settings = settings,
                    onEditor = { pushed = Pushed.TouchEditor },
                    onAppearance = { pushed = Pushed.TouchAppearance },
                    onAssets = { pushed = Pushed.TouchAssets },
                    onBack = { pushed = null },
                    desktop = desktopUi,
                )
                Pushed.TouchEditor -> TouchEditorScreen(settings = settings, onBack = { pushed = Pushed.Touch })
                Pushed.TouchAppearance -> TouchAppearanceScreen(settings = settings, onBack = { pushed = Pushed.Touch })
                Pushed.TouchAssets -> TouchAssetsScreen(
                    settings = settings,
                    onPickImage = onPickImage,
                    onPickZip = onPickZip,
                    onBack = { pushed = Pushed.Touch },
                )
                Pushed.Fps -> FpsScreen(settings = settings, refreshRate = refreshRate, onBack = { pushed = null })
                Pushed.Language -> LanguageScreen(repo = repo, settings = settings, onBack = { pushed = null })
                Pushed.Controls -> ControlsScreen(settings = settings, pads = connectedPads, onBack = { pushed = null })
                Pushed.Updates -> if (updateManager != null) {
                    com.klisee.reloaded.gmk.update.UpdatesScreen(
                        manager = updateManager,
                        settings = updateManager.updateSettings,
                        onBack = { pushed = null },
                        onOpenUrl = onOpenUrl,
                    )
                }
            }
        } else {

        val tabContent: @Composable (AppTab) -> Unit = { target ->
            when (target) {
                AppTab.Home -> HomeScreen(
                    repo = repo,
                    language = settings.language,
                    revision = revision,
                    launching = launching,
                    wide = wide,
                    desktop = desktopUi,
                    onPickZip = onPickZip,
                    onLaunch = {
                        launching = true
                        onLaunch()
                    },
                    onLogs = { goTo(AppTab.Logs) },
                    onSettings = { goTo(AppTab.Settings) },
                    onOpenUrl = onOpenUrl,
                    networkGranted = networkGranted,
                    onRequestNetwork = onRequestNetwork,
                    logo = logo,
                )
                AppTab.Saves -> SavesScreen(
                    repo = repo,
                    onPickZip = onPickZip,
                    onSaveFile = onSaveFile,
                    onBack = null,
                    desktopUi = desktopUi,
                )
                AppTab.Mods -> ModsScreen(
                    repo = repo,
                    settings = settings,
                    onBack = null,
                )
                AppTab.Logs -> LogsScreen(
                    repo = repo,
                    revision = revision,
                    onSettings = { goTo(AppTab.Settings) },
                    onShare = onShareLogs,
                )
                AppTab.Settings -> SettingsScreen(
                    repo = repo,
                    settings = settings,
                    revision = revision,
                    desktop = desktopUi,
                    onLogs = { goTo(AppTab.Logs) },
                    onAbout = { pushed = Pushed.About },
                    onSaves = { pushed = Pushed.Saves },
                    onMods = { pushed = Pushed.Mods },
                    onTouch = { pushed = Pushed.Touch },
                    onControls = { pushed = Pushed.Controls },
                    onFps = { pushed = Pushed.Fps },
                    onLanguage = { pushed = Pushed.Language },
                    onUpdates = if (updateManager != null) ({ pushed = Pushed.Updates }) else null,
                    appVersion = appVersion,
                    theme = theme,
                    onThemeChange = {
                        settings.theme = it
                        theme = it
                        revision++
                    },
                    darkMode = darkMode,
                    onDarkModeChange = {
                        settings.darkMode = it
                        darkMode = it
                        onDarkModeChanged?.invoke(it)
                        revision++
                    },
                    onClose = { goTo(AppTab.Home) },
                    onOpenUrl = onOpenUrl,
                    supportedAbis = supportedAbis,
                    onChanged = { revision++ },
                )
            }
        }

        Scaffold(
            bottomBar = {},
            snackbarHost = {
                SnackbarHost(
                    snackbar,
                    modifier = Modifier.padding(bottom = if (wide) 16.dp else BottomNavSpace),
                )
            },
            contentWindowInsets = WindowInsets(0.dp),
        ) { padding ->
            Row(modifier = Modifier.fillMaxSize().padding(padding)) {
                if (wide) {
                    if (desktopUi) {
                        PcSidebar(
                            current = tab,
                            tabs = tabs,
                            onSelect = ::goTo,
                            onControls = { pushed = Pushed.Controls },
                            version = appVersion,
                            logo = logo,
                        )
                    } else {
                        DesktopSidebar(current = tab, onSelect = ::goTo, version = appVersion, tabs = tabs, logo = logo)
                    }
                }
                if (wide) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxSize(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        if (tab == AppTab.Home || desktopUi) {
                            Box(Modifier.fillMaxSize()) { tabContent(tab) }
                        } else {
                            Box(Modifier.widthIn(max = 1080.dp).fillMaxSize()) { tabContent(tab) }
                        }
                    }
                } else {
                    Box(Modifier.weight(1f).fillMaxSize()) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize(),
                        ) { page ->
                            tabContent(tabs[page])
                        }
                        if (!(liquid && tab == AppTab.Settings)) {
                            ReloadedBottomNav(
                                current = tab,
                                onSelect = ::goTo,
                                modifier = Modifier.align(Alignment.BottomCenter),
                            )
                        }
                    }
                }
            }
        }
        }
        }
        }
        }
        }
    }
    }
}

/**
 * Descarga del juego. Va al post exacto de F3R, no a la portada del blog: así el usuario llega a
 * la versión vigente sin buscar entre entradas.
 */
private const val BLOG_DOWNLOAD_URL = "https://pokemon-reloaded.blogspot.com/2026/08/the-last-beta-192.html"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Onboarding(
    repo: GameStore,
    settings: SettingsStore,
    logo: Painter?,
    desktop: Boolean = false,
    theme: String,
    onThemeChange: (String) -> Unit,
    onPickZip: ((PickedFile?) -> Unit) -> Unit,
    onOpenUrl: (String) -> Unit,
    onFinish: () -> Unit,
) {
    var step by remember { mutableStateOf(0) }
    var language by remember { mutableStateOf(settings.language) }
    var showLanguage by remember { mutableStateOf(false) }
    var darkTheme by remember(theme) { mutableStateOf(theme != "light") }
    var post by remember { mutableStateOf<BlogPost?>(null) }
    var status by remember { mutableStateOf(repo.status()) }
    var busy by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0) }
    var log by remember { mutableStateOf(emptyList<String>()) }
    var keepScreenOn by remember { mutableStateOf(settings.keepScreenOn) }
    var touchControls by remember { mutableStateOf(settings.touchAppearance.controls) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { post = latestBlogPost().getOrNull() }

    fun import() {
        onPickZip { file ->
            if (file == null) return@onPickZip
            busy = true
            progress = 0
            log = emptyList()
            scope.launch {
                val result = repo.importZip(file, onProgress = { progress = it }, onLog = { log = (log + it).takeLast(8) })
                busy = false
                status = repo.status()
                if (result.isFailure) log = log + (result.exceptionOrNull()?.message ?: tr("No pude importar.", "I couldn't import.", "Não consegui importar."))
            }
        }
    }

    val installed = status as? GameStatus.Ready
    val scheme = MaterialTheme.colorScheme

    if (desktop) {
        CompositionLocalProvider(LocalLauncherStrings provides launcherStrings(language)) {
            DesktopOnboarding(
                logo = logo,
                language = language,
                onLanguage = { showLanguage = true },
                theme = theme,
                onToggleTheme = {
                    val next = if (theme == "light") "dark" else "light"
                    settings.theme = next
                    onThemeChange(next)
                },
                post = post,
                busy = busy,
                progress = progress,
                log = log,
                installed = installed,
                onDownload = {
                    BLOG_DOWNLOAD_URL.let(onOpenUrl)
                },
                onImport = ::import,
                keepScreenOn = keepScreenOn,
                onKeepScreenOn = { keepScreenOn = it },
                onFinish = {
                    settings.keepScreenOn = keepScreenOn
                    onFinish()
                },
            )
            if (showLanguage) {
                AlertDialog(
                    onDismissRequest = { showLanguage = false },
                    title = { Text(launcherStrings(language).languageTitle) },
                    text = { LanguageOptions(language) { mode -> language = mode; settings.language = mode; UiLanguage.set(mode); showLanguage = false } },
                    confirmButton = { TextButton(onClick = { showLanguage = false }) { Text(launcherStrings(language).close) } },
                )
            }
        }
        return
    }

    val animatedProgress by animateFloatAsState(
        targetValue = (step + 1) / 3f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "onboarding-progress",
    )

    CompositionLocalProvider(LocalLauncherStrings provides launcherStrings(language)) {
    if (showLanguage) {
        AlertDialog(
            onDismissRequest = { showLanguage = false },
            title = { Text(LocalLauncherStrings.current.languageTitle) },
            text = {
                Column {
                    val t = LocalLauncherStrings.current
                    listOf(
                        "auto" to (t.languageAuto to t.languageAutoSubtitle),
                        "es" to (t.languageSpanish to t.languageSpanishSubtitle),
                        "en" to (t.languageEnglish to t.languageEnglishSubtitle),
                        "pt" to (t.languagePortuguese to t.languagePortugueseSubtitle),
                    ).forEachIndexed { index, (mode, titles) ->
                        ChoiceRow(
                            icon = Icons.Filled.Language,
                            title = titles.first,
                            subtitle = titles.second,
                            selected = language == mode,
                            items = 4,
                            index = index,
                        ) {
                            language = mode
                            settings.language = mode; UiLanguage.set(mode)
                            showLanguage = false
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showLanguage = false }) { Text(LocalLauncherStrings.current.close) } },
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(scheme.surface)) {
        OnboardingBackdrop()
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            OnboardingTopBar(
                step = step,
                progress = animatedProgress,
                language = language,
                darkTheme = darkTheme,
                onBack = if (step > 0) ({ step-- }) else null,
                onLanguage = { showLanguage = true },
                onToggleTheme = {
                    darkTheme = !darkTheme
                    val next = if (darkTheme) "dark" else "light"
                    settings.theme = next
                    onThemeChange(next)
                },
            )

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    val forward = targetState > initialState
                    (slideInHorizontally(animationSpec = tween(320)) { if (forward) it / 3 else -it / 3 } +
                        fadeIn(animationSpec = tween(220))) togetherWith
                        (slideOutHorizontally(animationSpec = tween(280)) { if (forward) -it / 4 else it / 4 } +
                            fadeOut(animationSpec = tween(180)))
                },
                modifier = Modifier.weight(1f),
                label = "onboarding-step",
            ) { current ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Spacer(Modifier.height(8.dp))
                    when (current) {
                        0 -> OnboardingWelcome(logo = logo)
                        1 -> OnboardingInstall(
                            post = post,
                            busy = busy,
                            progress = progress,
                            log = log,
                            installed = installed,
                            onDownload = { BLOG_DOWNLOAD_URL.let(onOpenUrl) },
                            onImport = ::import,
                        )
                        else -> OnboardingPreferences(
                            controls = touchControls,
                            onControls = { chosen ->
                                touchControls = chosen
                                // Se guarda al elegir: así no se pierde aunque se cierre la app antes de terminar.
                                settings.touchAppearance = settings.touchAppearance.copy(controls = chosen)
                            },
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }

            OnboardingFooter(
                step = step,
                enabled = step != 1 || installed != null || busy,
                busy = busy,
                onContinue = {
                    when (step) {
                        0 -> step = 1
                        1 -> step = 2
                        else -> onFinish()
                    }
                },
            )
        }
    }
    }
}

@Composable
private fun LanguageOptions(selected: String, onPick: (String) -> Unit) {
    val t = LocalLauncherStrings.current
    Column {
        listOf(
            "auto" to (t.languageAuto to t.languageAutoSubtitle),
            "es" to (t.languageSpanish to t.languageSpanishSubtitle),
            "en" to (t.languageEnglish to t.languageEnglishSubtitle),
            "pt" to (t.languagePortuguese to t.languagePortugueseSubtitle),
        ).forEachIndexed { index, (mode, titles) ->
            ChoiceRow(
                icon = Icons.Filled.Language,
                title = titles.first,
                subtitle = titles.second,
                selected = selected == mode,
                items = 3,
                index = index,
            ) { onPick(mode) }
        }
    }
}

@Composable
private fun DesktopOnboarding(
    logo: Painter?,
    language: String,
    onLanguage: () -> Unit,
    theme: String,
    onToggleTheme: () -> Unit,
    post: BlogPost?,
    busy: Boolean,
    progress: Int,
    log: List<String>,
    installed: GameStatus.Ready?,
    onDownload: () -> Unit,
    onImport: () -> Unit,
    keepScreenOn: Boolean,
    onKeepScreenOn: (Boolean) -> Unit,
    onFinish: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val display = reloadedDisplayFont()
    val t = LocalLauncherStrings.current
    // La descarga va al post del juego de F3R; el post del blog propio es solo la novedad.
    val downloadUrl = BLOG_DOWNLOAD_URL

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.surface),
    ) {
        OnboardingBackdrop()

        Column(Modifier.fillMaxSize()) {
            // Barra superior
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(Modifier.weight(1f))
                Surface(
                    onClick = onToggleTheme,
                    shape = CircleShape,
                    color = scheme.surfaceContainerHigh,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (theme == "light") Icons.Filled.DarkMode else Icons.Filled.LightMode,
                            contentDescription = t.lightTheme,
                            modifier = Modifier.size(18.dp),
                            tint = scheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Surface(
                    onClick = onLanguage,
                    shape = RoundedCornerShape(999.dp),
                    color = scheme.surfaceContainerHigh,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Language, contentDescription = null, modifier = Modifier.size(16.dp), tint = scheme.onSurfaceVariant)
                        Spacer(Modifier.width(7.dp))
                        Text(
                            when (language) {
                                "es" -> "Español"
                                "en" -> "English"
                                "pt" -> "Português"
                                else -> t.language
                            },
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }

            // Cuerpo a dos columnas
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Columna izquierda: marca
                Column(Modifier.weight(1f)) {
                    if (logo != null) {
                        Image(
                            painter = logo,
                            contentDescription = null,
                            modifier = Modifier.size(88.dp).clip(RoundedCornerShape(22.dp)),
                            contentScale = ContentScale.Crop,
                        )
                        Spacer(Modifier.height(22.dp))
                    }
                    Text(
                        t.welcomeTo,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = display,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 3.sp,
                        ),
                        color = scheme.onSurfaceVariant,
                    )
                    Text(
                        t.brandTitle,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = display,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp,
                            lineHeight = 78.sp,
                        ),
                        color = scheme.onSurface,
                    )
                    Spacer(Modifier.height(18.dp))
                    Text(
                        t.welcomeSubtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.widthIn(max = 460.dp),
                    )
                    Spacer(Modifier.height(28.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DesktopFeatureChip(Icons.Filled.Memory, tr("Motor nativo en Rust", "Native Rust engine", "Motor nativo em Rust"))
                        DesktopFeatureChip(Icons.Filled.Speed, tr("Más de 30 FPS", "Over 30 FPS", "Mais de 30 FPS"))
                        DesktopFeatureChip(Icons.Filled.Save, tr("Partidas portables", "Portable saves", "Jogos salvos portáteis"))
                    }
                }

                Spacer(Modifier.width(48.dp))

                // Columna derecha: tarjeta de acción
                Column(Modifier.width(420.dp)) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = scheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, scheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                tr("Primeros pasos", "Getting started", "Primeiros passos"),
                                style = MaterialTheme.typography.labelMedium,
                                color = scheme.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                if (installed != null) tr("Todo listo para jugar", "All set to play", "Tudo pronto para jogar") else t.installTitle,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = display,
                                    fontWeight = FontWeight.Black,
                                ),
                            )

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = scheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        Modifier
                                            .size(9.dp)
                                            .background(
                                                if (installed != null) scheme.primary else scheme.error,
                                                CircleShape,
                                            ),
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            if (installed != null) t.gameReady else t.noGame,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            if (installed != null) {
                                                "${installed.version ?: "?"} · ${formatBytes(installed.sizeBytes)}"
                                            } else {
                                                t.importToContinue
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = scheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }

                            if (busy) {
                                LinearProgressIndicator(
                                    progress = { progress / 100f },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                                    gapSize = 0.dp,
                                    drawStopIndicator = {},
                                )
                                Text(
                                    "${t.importing} $progress %",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.onSurfaceVariant,
                                )
                            }

                            Button(
                                onClick = onDownload,
                                enabled = downloadUrl != null && !busy,
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                shape = RoundedCornerShape(13.dp),
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(if (post?.version != null) "${t.download} ${post.version}" else t.downloadFromBlog)
                            }
                            OutlinedButton(
                                onClick = onImport,
                                enabled = !busy,
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                shape = RoundedCornerShape(13.dp),
                            ) {
                                Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(if (busy) t.importing else t.importZip)
                            }

                            // Antes de abrir el selector. El paquete "Data" de Android no trae el
                            // ejecutable, y desde la 1.9.3 el zip de PC lo lleva cifrado dentro.
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    Icons.Filled.Info,
                                    contentDescription = null,
                                    tint = scheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp).padding(top = 1.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    t.importZipNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant,
                                )
                            }

                            HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.6f))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LightMode, contentDescription = null, modifier = Modifier.size(18.dp), tint = scheme.onSurfaceVariant)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    t.keepScreenOn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                Switch(checked = keepScreenOn, onCheckedChange = onKeepScreenOn)
                            }
                        }
                    }
                }
            }

            // Pie con botón
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 48.dp, vertical = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    t.canChangeLater,
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = onFinish,
                    enabled = !busy,
                    modifier = Modifier.width(240.dp).height(52.dp),
                    shape = RoundedCornerShape(13.dp),
                ) {
                    Text(
                        if (installed != null) t.startPlaying else t.continueLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun DesktopFeatureChip(icon: ImageVector, text: String) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = scheme.surfaceContainerLow,
        border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp), tint = scheme.primary)
            Spacer(Modifier.width(7.dp))
            Text(text, style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun OnboardingTopBar(
    step: Int,
    progress: Float,
    language: String,
    darkTheme: Boolean,
    onBack: (() -> Unit)?,
    onLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val t = LocalLauncherStrings.current
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 12.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = scheme.surfaceContainerHigh,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = t.back,
                            modifier = Modifier.size(20.dp),
                            tint = scheme.onSurface,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    t.stepOf(step + 1, 3),
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.weight(1f))
            Surface(
                onClick = onToggleTheme,
                shape = CircleShape,
                color = scheme.surfaceContainerHigh,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (darkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = if (darkTheme) t.lightTheme else t.darkTheme,
                        modifier = Modifier.size(19.dp),
                        tint = scheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                onClick = onLanguage,
                shape = RoundedCornerShape(999.dp),
                color = scheme.surfaceContainerHigh,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Language, contentDescription = null, modifier = Modifier.size(16.dp), tint = scheme.onSurfaceVariant)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        when (language) {
                            "es" -> "Español"
                            "en" -> "English"
                            "pt" -> "Português"
                            else -> t.language
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurface,
                    )
                }
            }
        }
        if (step > 0) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(3.dp),
                color = scheme.primary,
                trackColor = scheme.surfaceContainerHighest,
                gapSize = 0.dp,
                drawStopIndicator = {},
            )
        }
    }
}

@Composable
private fun OnboardingWelcome(logo: Painter?) {
    val scheme = MaterialTheme.colorScheme
    val display = reloadedDisplayFont()
    val t = LocalLauncherStrings.current
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (logo != null) {
            Image(
                painter = logo,
                contentDescription = null,
                modifier = Modifier.size(164.dp).clip(RoundedCornerShape(38.dp)),
                contentScale = ContentScale.Crop,
            )
        } else {
            Surface(shape = RoundedCornerShape(38.dp), color = scheme.primaryContainer, modifier = Modifier.size(164.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Filled.CatchingPokemon,
                        contentDescription = null,
                        tint = scheme.onPrimaryContainer,
                        modifier = Modifier.size(88.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(34.dp))
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val longWord = t.brandTitle.split(' ').maxOfOrNull { it.length } ?: 8
            val titleSize = ((maxWidth.value / (longWord * 0.62f)).coerceIn(22f, 34f)).sp
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    t.welcomeTo,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = display,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.4.sp,
                    ),
                    color = scheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    t.brandTitle,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = display,
                        fontWeight = FontWeight.Black,
                        fontSize = titleSize * 1.06f,
                        letterSpacing = 0.2.sp,
                        lineHeight = titleSize * 1.06f,
                    ),
                    color = scheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    softWrap = true,
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(
            t.welcomeSubtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

@Composable
private fun OnboardingFeature(icon: ImageVector, title: String, text: String) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = scheme.surfaceContainerLow,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp)) {
            Surface(shape = RoundedCornerShape(12.dp), color = scheme.surfaceContainerHighest, modifier = Modifier.size(40.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(21.dp))
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
                Text(text, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun OnboardingInstall(
    post: BlogPost?,
    busy: Boolean,
    progress: Int,
    log: List<String>,
    installed: GameStatus.Ready?,
    onDownload: () -> Unit,
    onImport: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val display = reloadedDisplayFont()
    val t = LocalLauncherStrings.current
    val downloadUrl = BLOG_DOWNLOAD_URL
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            t.installNeeded.uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = display,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.2.sp,
            ),
            color = scheme.onSurface,
        )
        Text(
            t.installTitle.uppercase(),
            style = MaterialTheme.typography.displaySmall.copy(
                fontFamily = display,
                fontWeight = FontWeight.Black,
                lineHeight = 42.sp,
            ),
            color = scheme.onSurface,
        )
        Text(
            t.installBody,
            style = MaterialTheme.typography.bodyLarge,
            color = scheme.onSurface,
        )

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = scheme.surfaceContainerLow,
            border = BorderStroke(1.dp, if (installed != null) scheme.primary.copy(alpha = 0.6f) else scheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = if (installed != null) scheme.primary.copy(alpha = 0.18f) else scheme.surfaceContainerHighest,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (installed != null) Icons.Filled.Save else Icons.Filled.FolderOpen,
                                contentDescription = null,
                                tint = if (installed != null) scheme.primary else scheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (installed != null) t.gameReady else t.noGame,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            installed?.let { it.exe.substringAfterLast('/').ifBlank { it.exe } } ?: t.importToContinue,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (installed != null) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(18.dp))
                    }
                }
                if (busy) {
                    Spacer(Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                        gapSize = 0.dp,
                        drawStopIndicator = {},
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "${t.importing} $progress %",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                    )
                    if (log.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            log.takeLast(3).joinToString("\n"),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = scheme.onSurfaceVariant,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        Button(
            onClick = onDownload,
            enabled = downloadUrl != null && !busy,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(9.dp))
            Text(if (post?.version != null) "${t.download} ${post?.version}" else t.downloadFromBlog)
        }
        OutlinedButton(
            onClick = onImport,
            enabled = !busy,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(9.dp))
            Text(if (busy) t.importing else t.importZip)
        }

        // Antes de abrir el selector: qué zip hay que elegir. El paquete "Data" de Android no
        // trae el ejecutable, y desde la 1.9.3 el de PC lo lleva cifrado dentro.
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = scheme.surfaceContainerLow,
            border = BorderStroke(1.dp, scheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Info,
                        contentDescription = null,
                        tint = scheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        t.importZipNoteTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Text(
                    t.importZipNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun OnboardingPreferences(controls: TouchControls, onControls: (TouchControls) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val display = reloadedDisplayFont()
    val t = LocalLauncherStrings.current
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            t.almostReady.uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = display,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.2.sp,
            ),
            color = scheme.onSurface,
        )
        Text(
            t.howToPlay.uppercase(),
            style = MaterialTheme.typography.displaySmall.copy(
                fontFamily = display,
                fontWeight = FontWeight.Black,
                lineHeight = 42.sp,
            ),
            color = scheme.onSurface,
        )
        Text(
            t.touchControlsNote,
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurface,
        )
        ControlsChoiceCards(selected = controls, onSelect = onControls)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = scheme.surfaceContainerLow,
            border = BorderStroke(1.dp, scheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(Modifier.padding(16.dp)) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    t.changeLater,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun OnboardingFooter(
    step: Int,
    enabled: Boolean,
    busy: Boolean,
    onContinue: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val t = LocalLauncherStrings.current
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
        Button(
            onClick = onContinue,
            enabled = enabled && !busy,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(
                when {
                    busy -> t.importing
                    step == 2 -> t.startPlaying
                    else -> t.continueLabel
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
        }
        if (step == 1 && !enabled && !busy) {
            Text(
                t.installToContinue,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(
    repo: GameStore,
    revision: Int,
    launching: Boolean,
    wide: Boolean = false,
    desktop: Boolean = false,
    onPickZip: ((PickedFile?) -> Unit) -> Unit,
    onLaunch: () -> Unit,
    onLogs: () -> Unit,
    onSettings: () -> Unit,
    onOpenUrl: (String) -> Unit,
    networkGranted: Boolean,
    onRequestNetwork: () -> Unit,
    logo: Painter? = null,
    /** Idioma elegido en los ajustes: de él salen los textos de los avisos del inicio. */
    language: String = "auto",
    updateManager: com.klisee.reloaded.gmk.update.UpdateManager? = null,
) {
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val liquid = LocalLiquidGlass.current
    val strings = launcherStrings(language)
    var status by remember(revision) { mutableStateOf(repo.status()) }
    var busy by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf<Int?>(null) }
    var installLog by remember { mutableStateOf(emptyList<String>()) }
    var post by remember { mutableStateOf<BlogPost?>(null) }
    var blogError by remember { mutableStateOf<String?>(null) }
    var loadingPost by remember { mutableStateOf(true) }
    var blogAttempt by remember { mutableStateOf(0) }

    LaunchedEffect(blogAttempt, networkGranted) {
        post = null
        blogError = null
        loadingPost = true
        if (!networkGranted) {
            loadingPost = false
            return@LaunchedEffect
        }
        latestBlogPost().fold(
            onSuccess = { post = it },
            onFailure = { blogError = it.message },
        )
        loadingPost = false
    }

    // Aviso previo: el paquete "Data" de Android no trae el ejecutable y desde la 1.9.3 el zip
    // de PC lo lleva cifrado dentro, asi que conviene decir cual hay que elegir antes de abrir
    // el selector, no despues con un error.
    var showImportNote by remember { mutableStateOf(false) }

    fun importGame() {
        showImportNote = true
    }

    fun pickZipNow() {
        onPickZip { file ->
            if (file == null) return@onPickZip
            val hadGame = status is GameStatus.Ready
            busy = true
            installLog = emptyList()
            progress = 0
            scope.launch {
                val result = repo.importZip(
                    file,
                    onProgress = { progress = it },
                    onLog = { line -> installLog = (installLog + line).takeLast(40) },
                )
                busy = false
                progress = null
                status = repo.status()
                snackbar.showSnackbar(
                    result.fold(
                        { if (hadGame) tr("Juego actualizado. Tus partidas se conservaron.", "Game updated. Your saves were kept.", "Jogo atualizado. Seus jogos salvos foram mantidos.") else tr("Juego instalado.", "Game installed.", "Jogo instalado.") },
                        { it.message ?: tr("No pude importar el juego.", "I couldn't import the game.", "Não consegui importar o jogo.") },
                    ),
                )
            }
        }
    }

    val installed = status as? GameStatus.Ready
    val downloadUrl = BLOG_DOWNLOAD_URL
    val postVersion = post?.version
    // Mientras la versión instalada sea anterior a la 1.9.3: aviso arriba y «Importar y Actualizar».
    val outdated = GameVersions.isOutdated(installed?.version)
    val importLabel = if (outdated) strings.importAndUpdate else strings.importShort

    val news: @Composable () -> Unit = {
        if (liquid) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    "Reloaded OpenGMK",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        if (liquid) {
            when {
                loadingPost -> NewsPlaceholder()
                post != null -> NewsFeed(post!!, onOpenUrl)
                !networkGranted -> NoticeCard(
                    text = tr("La app necesita permiso de red para leer las novedades del blog y descargar el juego.", "The app needs network permission to read the blog news and download the game.", "O app precisa de permissão de rede para ler as novidades do blog e baixar o jogo."),
                    action = tr("Conceder permiso", "Grant permission", "Conceder permissão"),
                    onAction = onRequestNetwork,
                )
                blogError != null -> NoticeCard(
                    text = tr("No pude leer el blog: $blogError", "I couldn't read the blog: $blogError", "Não consegui ler o blog: $blogError"),
                    action = tr("Reintentar", "Retry", "Tentar novamente"),
                    onAction = { blogAttempt++ },
                )
                else -> NoticeCard(
                    text = tr("El blog no devolvió ninguna entrada.", "The blog returned no entries.", "O blog não retornou nenhuma entrada."),
                    action = tr("Reintentar", "Retry", "Tentar novamente"),
                    onAction = { blogAttempt++ },
                )
            }
        } else {
            when {
                loadingPost -> NewsPlaceholder()
                post != null -> MaterialNewsFeed(post!!, onOpenUrl)
                !networkGranted -> NoticeCard(
                    text = tr("La app necesita permiso de red para leer las novedades del blog y descargar el juego.", "The app needs network permission to read the blog news and download the game.", "O app precisa de permissão de rede para ler as novidades do blog e baixar o jogo."),
                    action = tr("Conceder permiso", "Grant permission", "Conceder permissão"),
                    onAction = onRequestNetwork,
                )
                blogError != null -> NoticeCard(
                    text = tr("No pude leer el blog: $blogError", "I couldn't read the blog: $blogError", "Não consegui ler o blog: $blogError"),
                    action = tr("Reintentar", "Retry", "Tentar novamente"),
                    onAction = { blogAttempt++ },
                )
                else -> NoticeCard(
                    text = tr("El blog no devolvió ninguna entrada.", "The blog returned no posts.", "O blog não retornou nenhuma publicação."),
                    action = tr("Reintentar", "Retry", "Tentar novamente"),
                    onAction = { blogAttempt++ },
                )
            }
        }
    }

    @Composable
    fun playButton(modifier: Modifier = Modifier) {
        val enabled = installed != null && !busy && !launching
        if (liquid) {
            val shape = RoundedCornerShape(50)
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .alpha(if (enabled) 1f else 0.45f)
                    .clip(shape)
                    .clickable(enabled = enabled, onClick = onLaunch),
            ) {
                GlassPanel(
                    shape = shape,
                    modifier = Modifier.fillMaxSize(),
                    fallbackColor = MaterialTheme.colorScheme.primary,
                    glassTint = MaterialTheme.colorScheme.primary.copy(alpha = 0.34f),
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (launching) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 3.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        } else {
                            Icon(
                                Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(26.dp),
                                tint = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            if (launching) tr("Cargando...", "Loading...", "Carregando...") else tr("Jugar", "Play", "Jogar"),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }
        } else {
            Button(
                onClick = onLaunch,
                enabled = enabled,
                modifier = modifier.fillMaxWidth().height(64.dp),
                shape = RoundedCornerShape(50),
            ) {
                if (launching) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                } else {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(26.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text(if (launching) tr("Cargando...", "Loading...", "Carregando...") else tr("Jugar", "Play", "Jogar"), style = MaterialTheme.typography.titleLarge)
            }
        }
    }

    @Composable
    fun importButtons() {
        if (liquid) {
            val shape = RoundedCornerShape(50)
            val tint = MaterialTheme.colorScheme.surface.copy(alpha = 0.22f)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .alpha(if (downloadUrl != null && !busy) 1f else 0.45f)
                        .clip(shape)
                        .clickable(enabled = downloadUrl != null && !busy) {
                            downloadUrl?.let(onOpenUrl)
                        },
                ) {
                    GlassPanel(
                        shape = shape,
                        modifier = Modifier.fillMaxSize(),
                        fallbackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        glassTint = tint,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Filled.Download,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                if (postVersion != null) tr("Descargar $postVersion", "Download $postVersion", "Baixar $postVersion") else tr("Descargar", "Download", "Baixar"),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .alpha(if (!busy) 1f else 0.45f)
                        .clip(shape)
                        .clickable(enabled = !busy, onClick = ::importGame),
                ) {
                    GlassPanel(
                        shape = shape,
                        modifier = Modifier.fillMaxSize(),
                        fallbackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        glassTint = tint,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Filled.FolderOpen,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(importLabel, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                TextButton(
                    onClick = { downloadUrl?.let(onOpenUrl) },
                    enabled = downloadUrl != null && !busy,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(if (postVersion != null) tr("Descargar $postVersion", "Download $postVersion", "Baixar $postVersion") else tr("Descargar", "Download", "Baixar"))
                }
                TextButton(
                    onClick = ::importGame,
                    enabled = !busy,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(importLabel)
                }
            }
        }
    }

    if (desktop) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Inicio", "Home", "Início"), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(
                        tr("Novedades y estado de tu instalación", "News and the status of your installation", "Novidades e o estado da sua instalação"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    PcHeaderAction(Icons.Filled.Article, "Logs", onLogs)
                    PcHeaderAction(Icons.Filled.Settings, tr("Ajustes", "Settings", "Configurações"), onSettings)
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    PcNewsPanel(
                        post = post,
                        loading = loadingPost,
                        error = blogError,
                        networkGranted = networkGranted,
                        onOpenUrl = onOpenUrl,
                        onRetry = { blogAttempt++ },
                    )
                }
                Column(Modifier.width(380.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (outdated) {
                        UpdateGameBanner(
                            strings = strings,
                            onDownload = { downloadUrl?.let(onOpenUrl) },
                        )
                    }
                    DesktopHeroCard(
                        installed = installed,
                        launching = launching,
                        busy = busy,
                        downloadUrl = downloadUrl,
                        postVersion = postVersion,
                        onLaunch = onLaunch,
                        onDownload = { downloadUrl?.let(onOpenUrl) },
                        onImport = ::importGame,
                        importLabel = importLabel,
                        strings = strings,
                        onOpenUrl = onOpenUrl,
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
        ImportPanel(busy = busy, progress = progress, lines = installLog)
        return
    }

    Scaffold(
        topBar = {
            if (liquid) {
                TopAppBar(
                    colors = reloadedTopBarColors(),
                    title = {},
                    actions = {
                        if (!wide) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(end = 6.dp),
                            ) {
                                CircleIconButton(Icons.Filled.Article, "Logs", onLogs)
                                CircleIconButton(Icons.Filled.Settings, tr("Ajustes", "Settings", "Configurações"), onSettings)
                            }
                        }
                    },
                )
            } else if (wide) {
                LargeTopAppBar(
                    colors = reloadedTopBarColors(),
                    title = { MaterialBrandTitle(logo = logo, wide = true) },
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbar, modifier = Modifier.padding(bottom = if (wide) 16.dp else BottomNavSpace)) },
        contentWindowInsets = WindowInsets(0.dp),
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (wide) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 32.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(22.dp),
                    ) {
                        news()
                        Spacer(Modifier.height(24.dp))
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.width(380.dp).fillMaxHeight(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(28.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            if (outdated) {
                                UpdateGameBanner(
                                    strings = strings,
                                    onDownload = { downloadUrl?.let(onOpenUrl) },
                                )
                            }
                            DiscordCommunityButton(onClick = { onOpenUrl(DISCORD_INVITE_URL) })
                            Text(tr("Tu partida", "Your game", "Seu jogo"), style = MaterialTheme.typography.headlineSmall)
                            if (installed == null) {
                                Text(
                                    tr("Todavía no hay una copia del juego instalada.", "There is no installed copy of the game yet.", "Ainda não há uma cópia do jogo instalada."),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                Text(installed.exe, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    tr(
                                        "Versión ${installed.version ?: "desconocida"} · ${formatBytes(installed.sizeBytes)}",
                                        "Version ${installed.version ?: "unknown"} · ${formatBytes(installed.sizeBytes)}",
                                        "Versão ${installed.version ?: "desconhecida"} · ${formatBytes(installed.sizeBytes)}",
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            playButton()
                            if (installed == null) {
                                Text(
                                    tr("Para jugar hace falta el juego: descárgalo del blog o importa el zip que ya tengas.", "You need the game to play: download it from the blog or import the zip you already have.", "Para jogar é preciso ter o jogo: baixe-o do blog ou importe o zip que você já tem."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            importButtons()
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(tr("Consejo", "Tip", "Dica"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    Text(
                                        tr("Puedes importar una copia nueva del juego sin perder tus partidas: se conservan automáticamente.", "You can import a new copy of the game without losing your saves: they are kept automatically.", "Você pode importar uma cópia nova do jogo sem perder seus jogos salvos: eles são mantidos automaticamente."),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                        .padding(bottom = BottomNavSpace),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    Spacer(Modifier.height(4.dp))
                    if (outdated) {
                        UpdateGameBanner(
                            strings = strings,
                            onDownload = { downloadUrl?.let(onOpenUrl) },
                        modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }
                    MaterialHomeHero(
                        logo = logo,
                        installed = installed,
                        launching = launching,
                        busy = busy,
                        downloadUrl = downloadUrl,
                        postVersion = postVersion,
                        onLaunch = onLaunch,
                        onDownload = { downloadUrl?.let(onOpenUrl) },
                        onImport = ::importGame,
                        importLabel = importLabel,
                        strings = strings,
                        onOpenUrl = onOpenUrl,
                    )
                    news()
                    Spacer(Modifier.height(12.dp))
                }
            }
            ImportPanel(busy = busy, progress = progress, lines = installLog)

            if (showImportNote) {
                val t = LocalLauncherStrings.current
                AlertDialog(
                    onDismissRequest = { showImportNote = false },
                    title = { Text(t.importZipNoteTitle) },
                    text = { Text(t.importZipNote) },
                    confirmButton = {
                        TextButton(onClick = {
                            showImportNote = false
                            pickZipNow()
                        }) { Text(t.importZip) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showImportNote = false }) { Text(t.back) }
                    },
                )
            }
        }
    }
}



@Composable
private fun MaterialBrandTitle(logo: Painter?, wide: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.size(48.dp),
        ) {
            if (logo != null) {
                Image(
                    painter = logo,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().padding(5.dp),
                    contentScale = ContentScale.Fit,
                )
            } else {
                Icon(
                    Icons.Filled.CatchingPokemon,
                    contentDescription = null,
                    modifier = Modifier.padding(10.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                "Reloaded OpenGMK",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
            )
            if (wide) {
                Text(
                    tr("Inicio", "Home", "Início"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun MaterialHomeHero(
    logo: Painter?,
    installed: GameStatus.Ready?,
    launching: Boolean,
    busy: Boolean,
    downloadUrl: String?,
    postVersion: String?,
    onLaunch: () -> Unit,
    onDownload: () -> Unit,
    onImport: () -> Unit,
    importLabel: String,
    strings: LauncherStrings,
    onOpenUrl: (String) -> Unit = {},
) {
    val canPlay = installed != null && !busy && !launching
    val shape = RoundedCornerShape(36.dp)
    val background = Brush.linearGradient(
        listOf(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = .84f),
            MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(shape)
            .background(background)
            .border(1.dp, MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .08f), shape),
    ) {
        Icon(
            Icons.Filled.CatchingPokemon,
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(190.dp)
                .padding(top = 4.dp, end = 2.dp),
            tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .055f),
        )
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            DiscordCommunityButton(onClick = { onOpenUrl(DISCORD_INVITE_URL) })

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = .62f),
                    modifier = Modifier.size(62.dp),
                ) {
                    if (logo != null) {
                        Image(
                            painter = logo,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize().padding(6.dp),
                            contentScale = ContentScale.Fit,
                        )
                    } else {
                        Icon(
                            Icons.Filled.CatchingPokemon,
                            contentDescription = null,
                            modifier = Modifier.padding(14.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Reloaded OpenGMK",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        tr("Cliente no oficial de Pokémon Reloaded", "Unofficial Pokémon Reloaded client", "Cliente não oficial de Pokémon Reloaded"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .72f),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = .42f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(9.dp)
                            .background(
                                if (installed != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                CircleShape,
                            ),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            if (installed != null) tr("Listo para jugar", "Ready to play", "Pronto para jogar") else tr("Falta instalar el juego", "Game not installed", "Jogo não instalado"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            if (installed != null) {
                                installed.version?.let { "$it · ${formatBytes(installed.sizeBytes)}" } ?: tr("Versión desconocida", "Unknown version", "Versão desconhecida") + " · ${formatBytes(installed.sizeBytes)}"
                            } else {
                                tr("Descarga o importa tu copia para empezar.", "Download or import your copy to get started.", "Baixe ou importe sua cópia para começar.")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            val heroHaptics = rememberInterfaceHaptics()
            Button(
                onClick = { heroHaptics.confirm(); onLaunch() },
                enabled = canPlay,
                modifier = Modifier.fillMaxWidth().height(66.dp),
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryFixed,
                    contentColor = MaterialTheme.colorScheme.onPrimaryFixed,
                    disabledContainerColor = MaterialTheme.colorScheme.primaryFixed.copy(alpha = .4f),
                    disabledContentColor = MaterialTheme.colorScheme.onPrimaryFixed.copy(alpha = .55f),
                ),
            ) {
                if (launching) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 3.dp,
                        color = MaterialTheme.colorScheme.onPrimaryFixed,
                    )
                } else {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(30.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    if (launching) tr("Cargando...", "Loading...", "Carregando...") else tr("Jugar", "Play", "Jogar"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onDownload,
                    enabled = downloadUrl != null && !busy,
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(17.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        disabledContentColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .4f),
                    ),
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(
                        if (postVersion != null) tr("Descargar $postVersion", "Download $postVersion", "Baixar $postVersion") else tr("Descargar", "Download", "Baixar"),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = onImport,
                    enabled = !busy,
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(17.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        disabledContentColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .4f),
                    ),
                ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(importLabel, maxLines = 2, textAlign = androidx.compose.ui.text.style.TextAlign.Center, lineHeight = 16.sp)
                }
            }

            ZibelanOnlinePromo(strings = strings, onOpen = { onOpenUrl(ZIBELAN_ONLINE_URL) })
        }
    }
}

@Composable
private fun MaterialNewsFeed(post: BlogPost, onOpenUrl: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Novedades", "News", "Novidades"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
            Spacer(Modifier.weight(1f))
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                Text(
                    "BLOG",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (post.images.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(post.images.size) { index ->
                            RemoteImage(
                                url = post.images[index],
                                modifier = Modifier
                                    .height(210.dp)
                                    .width(if (index == 0) 300.dp else 230.dp)
                                    .clip(RoundedCornerShape(22.dp)),
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (post.published != null) {
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Filled.CalendarToday,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    formatDate(post.publishedMillis ?: 0L),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    if (post.version != null) {
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(
                                post.version,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
                Text(
                    post.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                if (post.summary.isNotBlank()) {
                    Text(
                        post.summary,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (post.postUrl != null) {
                    FilledTonalButton(
                        onClick = { onOpenUrl(post.postUrl) },
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(Icons.Filled.Article, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(tr("Leer entrada completa", "Read full post", "Ler publicação completa"))
                    }
                }
            }
        }
    }
}

@Composable
private fun PcHeaderAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Row(
        modifier = Modifier
            .height(32.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(
                if (hovered) MaterialTheme.colorScheme.surfaceContainerHigh else Color.Transparent,
            )
            .hoverable(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon,
            contentDescription = label,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun DesktopHeroCard(
    installed: GameStatus.Ready?,
    launching: Boolean,
    busy: Boolean,
    downloadUrl: String?,
    postVersion: String?,
    onLaunch: () -> Unit,
    onDownload: () -> Unit,
    onImport: () -> Unit,
    importLabel: String,
    strings: LauncherStrings,
    onOpenUrl: (String) -> Unit = {},
) {
    val scheme = MaterialTheme.colorScheme
    val canPlay = installed != null && !busy && !launching
    val shape = RoundedCornerShape(32.dp)
    val background = Brush.linearGradient(
        listOf(
            scheme.primaryContainer,
            scheme.primaryContainer.copy(alpha = 0.84f),
            scheme.surfaceContainerHigh,
        ),
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(background)
            .border(1.dp, scheme.onPrimaryContainer.copy(alpha = 0.08f), shape),
    ) {
        Icon(
            Icons.Filled.CatchingPokemon,
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(200.dp)
                .padding(top = 2.dp, end = 0.dp),
            tint = scheme.onPrimaryContainer.copy(alpha = 0.07f),
        )

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // El botón de la comunidad va arriba del todo, antes del estado de la partida.
            DiscordCommunityButton(onClick = { onOpenUrl(DISCORD_INVITE_URL) })

            Text(
                tr("Tu partida", "Your game", "Seu jogo"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = scheme.onPrimaryContainer,
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = scheme.surface.copy(alpha = 0.42f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(9.dp)
                            .background(
                                if (installed != null) scheme.primary else scheme.error,
                                CircleShape,
                            ),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (installed != null) tr("Listo para jugar", "Ready to play", "Pronto para jogar") else tr("Falta instalar el juego", "Game not installed", "Jogo não instalado"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onSurface,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            if (installed != null) {
                                installed.version?.let { "$it · ${formatBytes(installed.sizeBytes)}" } ?: tr("Versión desconocida", "Unknown version", "Versão desconhecida") + " · ${formatBytes(installed.sizeBytes)}"
                            } else {
                                tr("Descarga o importa tu copia para empezar.", "Download or import your copy to get started.", "Baixe ou importe sua cópia para começar.")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                        if (installed != null) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                installed.exe,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            val launchHaptics = rememberInterfaceHaptics()
            Button(
                onClick = { launchHaptics.confirm(); onLaunch() },
                enabled = canPlay,
                modifier = Modifier.fillMaxWidth().height(64.dp),
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = scheme.primaryFixed,
                    contentColor = scheme.onPrimaryFixed,
                    disabledContainerColor = scheme.primaryFixed.copy(alpha = 0.4f),
                    disabledContentColor = scheme.onPrimaryFixed.copy(alpha = 0.55f),
                ),
            ) {
                if (launching) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 3.dp,
                        color = scheme.onPrimaryFixed,
                    )
                } else {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(30.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    if (launching) tr("Cargando...", "Loading...", "Carregando...") else tr("Jugar", "Play", "Jogar"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onDownload,
                    enabled = downloadUrl != null && !busy,
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(17.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = scheme.onPrimaryContainer,
                        disabledContentColor = scheme.onPrimaryContainer.copy(alpha = 0.4f),
                    ),
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(
                        if (postVersion != null) tr("Descargar $postVersion", "Download $postVersion", "Baixar $postVersion") else tr("Descargar", "Download", "Baixar"),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = onImport,
                    enabled = !busy,
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(17.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = scheme.onPrimaryContainer,
                        disabledContentColor = scheme.onPrimaryContainer.copy(alpha = 0.4f),
                    ),
                ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(importLabel, maxLines = 2, textAlign = androidx.compose.ui.text.style.TextAlign.Center, lineHeight = 16.sp)
                }
            }

            ZibelanOnlinePromo(strings = strings, onOpen = { onOpenUrl(ZIBELAN_ONLINE_URL) })

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = scheme.surfaceContainerHigh.copy(alpha = 0.72f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        tr("Consejo", "Tip", "Dica"),
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        tr("Puedes importar una copia nueva del juego sin perder tus partidas: se conservan automáticamente.", "You can import a new copy of the game without losing your saves: they are kept automatically.", "Você pode importar uma nova cópia do jogo sem perder seus jogos salvos: eles são mantidos automaticamente."),
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun PcPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium),
    ) {
        Column(Modifier.padding(20.dp), content = content)
    }
}

@Composable
private fun PcNewsPanel(
    post: BlogPost?,
    loading: Boolean,
    error: String?,
    networkGranted: Boolean,
    onOpenUrl: (String) -> Unit,
    onRetry: () -> Unit,
) {
    PcPanel {
        when {
            loading -> {
                Text(tr("Cargando novedades…", "Loading news…", "Carregando novidades…"), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(12.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(220.dp),
                ) {}
            }
            post != null -> {
                Text(post.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                if (post.published != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        tr("Publicado el ${formatDate(post.publishedMillis ?: 0L)}", "Published on ${formatDate(post.publishedMillis ?: 0L)}", "Publicado em ${formatDate(post.publishedMillis ?: 0L)}"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                post.images.firstOrNull()?.let { image ->
                    Spacer(Modifier.height(16.dp))
                    RemoteImage(
                        url = image,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(RoundedCornerShape(10.dp)),
                    )
                }
                if (post.summary.isNotBlank()) {
                    Spacer(Modifier.height(14.dp))
                    Text(post.summary, style = MaterialTheme.typography.bodyLarge)
                }
                if (post.postUrl != null) {
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = { onOpenUrl(post.postUrl) }) {
                        Text(tr("Leer la entrada completa", "Read the full post", "Ler a publicação completa"))
                    }
                }
            }
            !networkGranted -> {
                Text(
                    tr("La app necesita permiso de red para leer las novedades del blog y descargar el juego.", "The app needs network permission to read the blog news and download the game.", "O app precisa de permissão de rede para ler as novidades do blog e baixar o jogo."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = onRetry) { Text(tr("Reintentar", "Retry", "Tentar novamente")) }
            }
            else -> {
                Text(
                    error?.let { tr("No pude leer el blog: $it", "Couldn't read the blog: $it", "Não consegui ler o blog: $it") } ?: tr("El blog no devolvió ninguna entrada.", "The blog returned no entries.", "O blog não retornou nenhuma publicação."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = onRetry) { Text(tr("Reintentar", "Retry", "Tentar novamente")) }
            }
        }
    }
}

@Composable
private fun NewsFeed(post: BlogPost, onOpenUrl: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(modifier = Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(post.title, style = MaterialTheme.typography.headlineSmall)
            if (post.published != null) {
                Text(
                    text = tr("Publicado el ${formatDate(post.publishedMillis ?: 0L)}", "Published on ${formatDate(post.publishedMillis ?: 0L)}", "Publicado em ${formatDate(post.publishedMillis ?: 0L)}"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        if (post.images.isNotEmpty()) {
            androidx.compose.foundation.lazy.LazyRow(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(post.images.size) { index ->
                    RemoteImage(
                        url = post.images[index],
                        modifier = Modifier
                            .height(200.dp)
                            .width(if (index == 0) 320.dp else 240.dp)
                            .clip(MaterialTheme.shapes.extraLarge),
                    )
                }
            }
        }
        if (post.summary.isNotBlank()) {
            Text(
                text = post.summary,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
        }
        if (post.postUrl != null) {
            TextButton(
                onClick = { onOpenUrl(post.postUrl) },
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                Text(tr("Leer la entrada completa", "Read the full post", "Ler a publicação completa"))
            }
        }
    }
}

@Composable
private fun NewsPlaceholder() {
    Column(
        modifier = Modifier.padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerHighest, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth(0.7f).height(32.dp)) {}
        Surface(color = MaterialTheme.colorScheme.surfaceContainerHighest, shape = MaterialTheme.shapes.extraLarge, modifier = Modifier.fillMaxWidth().height(200.dp)) {}
        Surface(color = MaterialTheme.colorScheme.surfaceContainerHighest, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth().height(16.dp)) {}
        Surface(color = MaterialTheme.colorScheme.surfaceContainerHighest, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth(0.8f).height(16.dp)) {}
    }
}

@Composable
private fun NoticeCard(text: String, action: String, onAction: () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
    ) {
        Row(
            modifier = Modifier.padding(start = 24.dp, top = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            TextButton(onClick = onAction) { Text(action) }
        }
    }
}

@Composable
private fun ImportPanel(busy: Boolean, progress: Int?, lines: List<String>) {
    if (!busy) return
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Surface(color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.5f), modifier = Modifier.fillMaxSize()) {}
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.padding(32.dp),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = if (progress == null) tr("Preparando el archivo…", "Preparing the file…", "Preparando o arquivo…") else tr("Instalando el juego…", "Installing the game…", "Instalando o jogo…"),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                if (progress == null) {
                    CircularProgressIndicator()
                } else {
                    androidx.compose.material3.LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text("$progress %", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                ImportConsole(lines)
            }
        }
    }
}

@Composable
private fun ImportConsole(lines: List<String>) {
    if (lines.isEmpty()) return
    val scroll = rememberScrollState()
    LaunchedEffect(lines.size) { scroll.scrollTo(scroll.maxValue) }
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(tr("Registro", "Log", "Registro"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Text(
                text = lines.takeLast(6).joinToString("\n"),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 104.dp)
                    .padding(top = 4.dp)
                    .verticalScroll(scroll),
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                lineHeight = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SettingsScreen(
    repo: GameStore,
    settings: SettingsStore,
    revision: Int,
    desktop: Boolean = false,
    onLogs: () -> Unit,
    onAbout: () -> Unit,
    onSaves: () -> Unit,
    onMods: () -> Unit,
    onTouch: () -> Unit,
    onControls: () -> Unit,
    onFps: () -> Unit,
    onLanguage: () -> Unit,
    onUpdates: (() -> Unit)? = null,
    appVersion: String,
    theme: String,
    onThemeChange: (String) -> Unit,
    darkMode: String,
    onDarkModeChange: (String) -> Unit,
    onClose: () -> Unit,
    onOpenUrl: (String) -> Unit,
    supportedAbis: List<String>,
    onChanged: () -> Unit,
) {
    if (LocalLiquidGlass.current) {
        LiquidSettingsScreen(
            repo = repo,
            settings = settings,
            revision = revision,
            appVersion = appVersion,
            theme = theme,
            onThemeChange = onThemeChange,
            darkMode = darkMode,
            onDarkModeChange = onDarkModeChange,
            onClose = onClose,
            onLogs = onLogs,
            onAbout = onAbout,
            onSaves = onSaves,
            onMods = onMods,
            onTouch = onTouch,
            onControls = onControls,
            onFps = onFps,
            onLanguage = onLanguage,
            onUpdates = onUpdates,
            onChanged = onChanged,
        )
    } else {
        MaterialSettingsScreen(
            repo = repo,
            settings = settings,
            revision = revision,
            desktop = desktop,
            onLogs = onLogs,
            onAbout = onAbout,
            onSaves = onSaves,
            onMods = onMods,
            onTouch = onTouch,
            onControls = onControls,
            onFps = onFps,
            onLanguage = onLanguage,
            onUpdates = onUpdates,
            appVersion = appVersion,
            theme = theme,
            onThemeChange = onThemeChange,
            darkMode = darkMode,
            onDarkModeChange = onDarkModeChange,
            onOpenUrl = onOpenUrl,
            supportedAbis = supportedAbis,
            onChanged = onChanged,
            onClose = onClose,
        )
    }
}

@Composable
private fun PcSettingsCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 2.dp, bottom = 6.dp),
        )
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium),
        ) {
            Column(Modifier.padding(vertical = 4.dp), content = content)
        }
    }
}

@Composable
private fun PcSettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
private fun PcSettingsDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MaterialSettingsScreen(
    repo: GameStore,
    settings: SettingsStore,
    revision: Int,
    desktop: Boolean = false,
    onLogs: () -> Unit,
    onAbout: () -> Unit,
    onSaves: () -> Unit,
    onMods: () -> Unit,
    onTouch: () -> Unit,
    onControls: () -> Unit,
    onFps: () -> Unit,
    onLanguage: () -> Unit,
    onUpdates: (() -> Unit)? = null,
    appVersion: String,
    theme: String,
    onThemeChange: (String) -> Unit,
    darkMode: String,
    onDarkModeChange: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    supportedAbis: List<String>,
    onChanged: () -> Unit,
    onClose: () -> Unit,
) {
    var status by remember(revision) { mutableStateOf(repo.status()) }
    val installed = status as? GameStatus.Ready
    var language by remember { mutableStateOf(settings.language) }
    var darkTheme by remember(theme) { mutableStateOf(theme != "light") }
    var confirmingDelete by remember { mutableStateOf(false) }
    var keepAspect by remember { mutableStateOf(settings.keepAspect) }
    var renderer by remember { mutableStateOf(settings.renderer) }
    var showRenderer by remember { mutableStateOf(false) }
    var keepScreenOn by remember { mutableStateOf(settings.keepScreenOn) }
    var updateFound by remember { mutableStateOf<UpdateRelease?>(null) }
    var checkingUpdate by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    if (confirmingDelete) {
        AlertDialog(
            onDismissRequest = { confirmingDelete = false },
            title = { Text(tr("¿Borrar el juego?", "Delete the game?", "Excluir o jogo?")) },
            text = { Text(tr("Se borra la copia extraída (${formatBytes(installed?.sizeBytes ?: 0)}). Podrás volver a importarlo, pero tus partidas guardadas se pierden.", "The extracted copy (${formatBytes(installed?.sizeBytes ?: 0)}) will be deleted. You can import it again, but your saved games will be lost.", "A cópia extraída (${formatBytes(installed?.sizeBytes ?: 0)}) será excluída. Você poderá importá-lo novamente, mas seus jogos salvos serão perdidos.")) },
            confirmButton = {
                TextButton(onClick = {
                    confirmingDelete = false
                    scope.launch {
                        repo.deleteGame()
                        status = repo.status()
                        onChanged()
                    }
                }) { Text(tr("Borrar", "Delete", "Excluir")) }
            },
            dismissButton = { TextButton(onClick = { confirmingDelete = false }) { Text(tr("Cancelar", "Cancel", "Cancelar")) } },
        )
    }

    updateFound?.let { release ->
        AlertDialog(
            onDismissRequest = { updateFound = null },
            title = { Text(tr("Actualización disponible", "Update available", "Atualização disponível")) },
            text = { Text(tr("Hay una versión nueva: ${release.version}. Puedes abrir la página de la release para descargarla.", "A new version is available: ${release.version}. You can open the release page to download it.", "Há uma nova versão: ${release.version}. Você pode abrir a página da release para baixá-la.")) },
            confirmButton = {
                TextButton(onClick = {
                    updateFound = null
                    onOpenUrl(release.pageUrl)
                }) { Text(tr("Ver release", "View release", "Ver release")) }
            },
            dismissButton = { TextButton(onClick = { updateFound = null }) { Text(tr("Cerrar", "Close", "Fechar")) } },
        )
    }

    if (desktop) {
        var section by remember { mutableStateOf(0) }
        val sections = listOf(
            Triple(tr("Juego", "Game", "Jogo"), Icons.Filled.VideogameAsset, tr("Instalación, idioma, shaders y partidas", "Installation, language, shaders and saves", "Instalação, idioma, shaders e jogos salvos")),
            Triple(tr("Apariencia", "Appearance", "Aparência"), Icons.Filled.Palette, tr("Temas, resolución y pantalla", "Themes, resolution and display", "Temas, resolução e tela")),
            Triple(tr("Controles", "Controls", "Controles"), Icons.Filled.SportsEsports, tr("Controles táctiles, mando y FPS", "Touch controls, gamepad and FPS", "Controles de toque, gamepad e FPS")),
            Triple(tr("Sistema", "System", "Sistema"), Icons.Filled.Settings, tr("Actualizaciones y registros", "Updates and logs", "Atualizações e logs")),
            Triple(tr("Ayuda", "Help", "Ajuda"), Icons.Filled.Info, tr("Acerca de Reloaded OpenGMK", "About Reloaded OpenGMK", "Sobre o Reloaded OpenGMK")),
        )
        Box(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .width(200.dp)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .padding(horizontal = 10.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        tr("AJUSTES", "SETTINGS", "CONFIGURAÇÕES"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                    sections.forEachIndexed { index, (label, icon, _) ->
                        val selected = section == index
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                    else Color.Transparent,
                                )
                                .clickable { section = index }
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                icon,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(9.dp))
                            Text(
                                label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        }
                    }
                }
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 900.dp)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 28.dp, vertical = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        Column {
                            Text(
                                sections[section].first,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                sections[section].third,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        when (section) {
                            0 -> {
                                PcSettingsCard(tr("Instalación", "Installation", "Instalação")) {
                                    if (installed == null) {
                                        PcSettingRow(Icons.Filled.Info, tr("Sin juego instalado", "No game installed", "Nenhum jogo instalado"), tr("Impórtalo desde Inicio", "Import it from Home", "Importe-o na Página inicial"))
                                    } else {
                                        PcSettingRow(Icons.Filled.VideogameAsset, tr("Versión", "Version", "Versão"), installed.version ?: tr("sin datos", "no data", "sem dados"))
                                        PcSettingsDivider()
                                        PcSettingRow(Icons.Filled.Storage, tr("Tamaño en disco", "Size on disk", "Tamanho em disco"), formatBytes(installed.sizeBytes))
                                        PcSettingsDivider()
                                        PcSettingRow(Icons.Filled.CalendarMonth, tr("Instalado el", "Installed on", "Instalado em"), formatDate(installed.installedAt))
                                        PcSettingsDivider()
                                        PcSettingRow(
                                            Icons.Filled.Delete,
                                            tr("Borrar el juego", "Delete the game", "Excluir o jogo"),
                                            tr("Libera ${formatBytes(installed.sizeBytes)}", "Frees ${formatBytes(installed.sizeBytes)}", "Libera ${formatBytes(installed.sizeBytes)}"),
                                            onClick = { confirmingDelete = true },
                                        )
                                    }
                                }
                                PcSettingsCard(tr("Idioma", "Language", "Idioma")) {
                                    PcSettingRow(
                                        Icons.Filled.Language,
                                        tr("Idioma del juego", "Game language", "Idioma do jogo"),
                                        when (language) {
                                            "es" -> "Español"
                                            "en" -> "English"
                                            "pt" -> "Português"
                                            else -> tr("Automático", "Automatic", "Automático")
                                        },
                                        onClick = onLanguage,
                                    )
                                }
                                PcSettingsCard(tr("Juego y contenido", "Game and content", "Jogo e conteúdo")) {
                                    PcSettingRow(
                                        Icons.Filled.Build,
                                        launcherStrings(settings.language).shadersTitle,
                                        launcherStrings(settings.language).shadersRowSubtitle,
                                        onClick = onMods,
                                    )
                                    PcSettingsDivider()
                                    PcSettingRow(
                                        Icons.Filled.Save,
                                        tr("Mis partidas", "My saves", "Meus jogos salvos"),
                                        if (installed == null) tr("El juego no está instalado", "The game is not installed", "O jogo não está instalado") else tr("Consulta, importa y exporta tus partidas", "View, import and export your saves", "Veja, importe e exporte seus jogos salvos"),
                                        onClick = if (installed != null) onSaves else null,
                                    )
                                }
                            }
                            1 -> {
                                PcSettingsCard(tr("Tema", "Theme", "Tema")) {
                                    PcSettingRow(
                                        Icons.Filled.DarkMode,
                                        tr("Modo oscuro", "Dark mode", "Modo escuro"),
                                        when (darkMode) {
                                            "dark" -> tr("Siempre oscuro", "Always dark", "Sempre escuro")
                                            "light" -> tr("Siempre claro", "Always light", "Sempre claro")
                                            else -> tr("Sigue al sistema", "Follows the system", "Segue o sistema")
                                        },
                                        trailing = {
                                            RadioButton(selected = darkMode == "auto", onClick = null)
                                        },
                                        onClick = { onDarkModeChange("auto") },
                                    )
                                    PcSettingsDivider()
                                    PcSettingRow(
                                        Icons.Filled.LightMode,
                                        tr("Modo claro forzado", "Force light mode", "Forçar modo claro"),
                                        tr("Útil si el sistema no informa el tema", "Useful if the system doesn't report the theme", "Útil se o sistema não informar o tema"),
                                        trailing = {
                                            RadioButton(selected = darkMode == "light", onClick = null)
                                        },
                                        onClick = { onDarkModeChange("light") },
                                    )
                                    PcSettingsDivider()
                                    PcSettingRow(
                                        Icons.Filled.DarkMode,
                                        tr("Modo oscuro forzado", "Force dark mode", "Forçar modo escuro"),
                                        tr("Negro y azul, como Windows 11", "Black and blue, like Windows 11", "Preto e azul, como o Windows 11"),
                                        trailing = {
                                            RadioButton(selected = darkMode == "dark", onClick = null)
                                        },
                                        onClick = { onDarkModeChange("dark") },
                                    )
                                }
                                PcSettingsCard(tr("Estilo visual", "Visual style", "Estilo visual")) {
                                    PcSettingRow(
                                        Icons.Filled.Palette,
                                        "Material You",
                                        tr("Adaptado a los colores del sistema", "Adapted to the system colors", "Adaptado às cores do sistema"),
                                        trailing = { RadioButton(selected = theme == "material", onClick = null) },
                                        onClick = { onThemeChange("material") },
                                    )
                                    PcSettingsDivider()
                                    PcSettingRow(
                                        Icons.Filled.Palette,
                                        "Liquid Glass",
                                        tr("Cristal translúcido, reflejos y fondo degradado", "Translucent glass, reflections and gradient background", "Vidro translúcido, reflexos e fundo em degradê"),
                                        trailing = { RadioButton(selected = theme == "liquid", onClick = null) },
                                        onClick = { onThemeChange("liquid") },
                                    )
                                }
                                PcSettingsCard(tr("Resolución", "Resolution", "Resolução")) {
                                    PcSettingRow(
                                        Icons.Filled.Fullscreen,
                                        tr("Rellenar la pantalla", "Fill the screen", "Preencher a tela"),
                                        tr("La imagen ocupa toda la ventana", "The image fills the whole window", "A imagem ocupa toda a janela"),
                                        trailing = { RadioButton(selected = !keepAspect, onClick = null) },
                                        onClick = {
                                            keepAspect = false
                                            settings.keepAspect = false
                                        },
                                    )
                                    PcSettingsDivider()
                                    PcSettingRow(
                                        Icons.Filled.AspectRatio,
                                        tr("Mantener proporción", "Keep aspect ratio", "Manter proporção"),
                                        tr("Aspecto clásico con bandas oscuras", "Classic look with dark bars", "Aparência clássica com faixas escuras"),
                                        trailing = { RadioButton(selected = keepAspect, onClick = null) },
                                        onClick = {
                                            keepAspect = true
                                            settings.keepAspect = true
                                        },
                                    )
                                }
                                PcSettingsCard(tr("Gráficos", "Graphics", "Gráficos")) {
                                    PcSettingRow(
                                        Icons.Filled.Memory,
                                        tr("Renderizador", "Renderer", "Renderizador"),
                                        when (renderer) {
                                            "opengl" -> tr("OpenGL, forzado", "OpenGL, forced", "OpenGL, forçado")
                                            "dx12" -> "DirectX 12 (wgpu)"
                                            "vulkan" -> "Vulkan (wgpu)"
                                            "gl" -> tr("OpenGL por wgpu", "OpenGL via wgpu", "OpenGL via wgpu")
                                            "wgpu" -> tr("wgpu, automático", "wgpu, automatic", "wgpu, automático")
                                            else -> tr("Automático (OpenGL)", "Automatic (OpenGL)", "Automático (OpenGL)")
                                        },
                                        onClick = { showRenderer = true },
                                    )
                                }
                                PcSettingsCard(tr("Pantalla", "Display", "Tela")) {
                                    PcSettingRow(
                                        Icons.Filled.LightMode,
                                        tr("Mantener la pantalla encendida", "Keep the screen on", "Manter a tela ligada"),
                                        tr("Evita que se bloquee mientras juegas", "Prevents it from locking while you play", "Evita que bloqueie enquanto você joga"),
                                        trailing = {
                                            Switch(checked = keepScreenOn, onCheckedChange = {
                                                keepScreenOn = it
                                                settings.keepScreenOn = it
                                            })
                                        },
                                        onClick = {
                                            keepScreenOn = !keepScreenOn
                                            settings.keepScreenOn = keepScreenOn
                                        },
                                    )
                                }
                            }
                            2 -> {
                                PcSettingsCard(tr("Entrada", "Input", "Entrada")) {
                                    PcSettingRow(
                                        Icons.Filled.Tune,
                                        tr("Controles táctiles", "Touch controls", "Controles de toque"),
                                        tr("Estilo, movimiento, transparencia y editores", "Style, movement, transparency and editors", "Estilo, movimento, transparência e editores"),
                                        onClick = onTouch,
                                    )
                                    PcSettingsDivider()
                                    PcSettingRow(
                                        Icons.Filled.SportsEsports,
                                        tr("Mando", "Controller", "Controle"),
                                        tr("Elige qué botón hace cada tecla y pruébalo", "Choose which button each key does and test it", "Escolha qual botão cada tecla aciona e teste"),
                                        onClick = onControls,
                                    )
                                }
                                PcSettingsCard(tr("Rendimiento", "Performance", "Desempenho")) {
                                    PcSettingRow(
                                        Icons.Filled.Speed,
                                        "FPS",
                                        tr("Modifica el framerate del juego", "Changes the game's frame rate", "Altera a taxa de quadros do jogo"),
                                        onClick = onFps,
                                    )
                                }
                            }
                            3 -> {
                                PcSettingsCard(tr("Aplicación", "Application", "Aplicativo")) {
                                    PcSettingRow(
                                        Icons.Filled.SystemUpdate,
                                        tr("Versión de la app: $appVersion", "App version: $appVersion", "Versão do app: $appVersion"),
                                        tr("Actualizaciones: busca, descarga e instala", "Updates: check, download and install", "Atualizações: procurar, baixar e instalar"),
                                        onClick = {
                                            if (onUpdates != null) onUpdates()
                                            else scope.launch {
                                                val found = checkForUpdate(appVersion, supportedAbis).getOrNull()
                                                if (found != null) updateFound = found
                                                else snackbar.showSnackbar(tr("Ya tienes la última versión ($appVersion).", "You already have the latest version ($appVersion).", "Você já tem a versão mais recente ($appVersion)."))
                                            }
                                        },
                                    )
                                    PcSettingsDivider()
                                    PcSettingRow(
                                        Icons.Filled.Article,
                                        "Logs",
                                        tr("Comparte los registros si algo falla", "Share the logs if something fails", "Compartilhe os registros se algo falhar"),
                                        onClick = onLogs,
                                    )
                                }
                            }
                            else -> {
                                PcSettingsCard("Reloaded OpenGMK") {
                                    PcSettingRow(Icons.Filled.Info, tr("Versión $appVersion", "Version $appVersion", "Versão $appVersion"), tr("Cliente de escritorio para Pokémon Reloaded", "Desktop client for Pokémon Reloaded", "Cliente de desktop para Pokémon Reloaded"))
                                    PcSettingsDivider()
                                    PcSettingRow(Icons.Filled.Article, tr("Acerca de", "About", "Sobre"), tr("Créditos, licencias y aviso", "Credits, licenses and notice", "Créditos, licenças e aviso"), onClick = onAbout)
                                    PcSettingsDivider()
                                    PcSettingRow(Icons.Filled.Language, tr("Proyecto", "Project", "Projeto"), "github.com/Klisee/Reloaded-OpenGMK", onClick = {
                                        onOpenUrl("https://github.com/Klisee/Reloaded-OpenGMK")
                                    })
                                }
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                    }
                }
            }
            SnackbarHost(snackbar, modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp))
        }
        if (showRenderer) {
            val options = if (desktop) {
                listOf(
                    Triple("auto", tr("Automático", "Automatic", "Automático"), tr("OpenGL, el backend probado. Es lo que se usa por defecto.", "OpenGL, the proven backend. This is the default.", "OpenGL, o backend testado. É o usado por padrão.")),
                    Triple("opengl", "OpenGL", tr("Fuerza el backend clásico en todas las plataformas.", "Forces the classic backend on all platforms.", "Força o backend clássico em todas as plataformas.")),
                    Triple("dx12", "DirectX 12", tr("wgpu sobre Direct3D 12. El más rápido en Windows modernos.", "wgpu on Direct3D 12. The fastest on modern Windows.", "wgpu sobre Direct3D 12. O mais rápido em Windows modernos.")),
                    Triple("vulkan", "Vulkan", tr("wgpu sobre Vulkan. Buen rendimiento en Windows y Linux.", "wgpu on Vulkan. Good performance on Windows and Linux.", "wgpu sobre Vulkan. Bom desempenho em Windows e Linux.")),
                    Triple("gl", tr("OpenGL por wgpu", "OpenGL via wgpu", "OpenGL via wgpu"), tr("wgpu sobre OpenGL. Útil si fallan DX12 y Vulkan.", "wgpu on OpenGL. Useful if DX12 and Vulkan fail.", "wgpu sobre OpenGL. Útil se DX12 e Vulkan falharem.")),
                    Triple("wgpu", tr("wgpu automático", "Automatic wgpu", "wgpu automático"), tr("Deja que wgpu elija la mejor API disponible.", "Lets wgpu pick the best available API.", "Deixa o wgpu escolher a melhor API disponível.")),
                )
            } else {
                listOf(
                    Triple("auto", tr("Automático", "Automatic", "Automático"), tr("OpenGL, el backend probado. Es lo que se usa por defecto.", "OpenGL, the proven backend. This is the default.", "OpenGL, o backend testado. É o usado por padrão.")),
                    Triple("opengl", "OpenGL", tr("Fuerza el backend clásico en todas las plataformas.", "Forces the classic backend on all platforms.", "Força o backend clássico em todas as plataformas.")),
                    Triple("vulkan", gpuBackendLabel(), tr("Backend wgpu. Experimental; puede ir más fino en móviles modernos.", "wgpu backend. Experimental; may run smoother on modern phones.", "Backend wgpu. Experimental; pode rodar melhor em celulares modernos.")),
                )
            }
            AlertDialog(
                onDismissRequest = { showRenderer = false },
                title = { Text(tr("Renderizador", "Renderer", "Renderizador")) },
                text = {
                    Column {
                        options.forEachIndexed { index, (value, title, subtitle) ->
                            ChoiceRow(
                                icon = Icons.Filled.Memory,
                                title = title,
                                subtitle = subtitle,
                                selected = renderer == value,
                                items = options.size,
                                index = index,
                            ) { renderer = value; settings.renderer = value; showRenderer = false }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showRenderer = false }) { Text(tr("Cerrar", "Close", "Fechar")) } },
            )
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = reloadedTopBarColors(),
                navigationIcon = { CircleBackButton(onClose) },
                title = {
                    Column(Modifier.padding(start = 2.dp)) {
                        Text(
                            tr("Ajustes", "Settings", "Configurações"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                        )
                        Spacer(Modifier.height(1.dp))
                        Text(
                            tr("Personaliza tu experiencia", "Personalize your experience", "Personalize sua experiência"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar, modifier = Modifier.padding(bottom = BottomNavSpace)) },
        contentWindowInsets = WindowInsets(0.dp),
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = BottomNavSpace),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Spacer(Modifier.height(4.dp))

            MaterialSettingsSection(tr("Juego", "Game", "Jogo")) {
                if (installed == null) {
                    MaterialSettingRow(
                        icon = Icons.Filled.Info,
                        title = tr("Sin juego instalado", "No game installed", "Nenhum jogo instalado"),
                        subtitle = tr("Impórtalo desde Inicio", "Import it from Home", "Importe-o pela Página inicial"),
                    )
                } else {
                    MaterialSettingRow(
                        icon = Icons.Filled.VideogameAsset,
                        title = tr("Versión", "Version", "Versão"),
                        subtitle = installed.version ?: tr("sin datos", "no data", "sem dados"),
                    )
                    MaterialSettingDivider()
                    MaterialSettingRow(
                        icon = Icons.Filled.Storage,
                        title = tr("Tamaño en disco", "Size on disk", "Tamanho em disco"),
                        subtitle = formatBytes(installed.sizeBytes),
                        iconContainer = MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    MaterialSettingDivider()
                    MaterialSettingRow(
                        icon = Icons.Filled.CalendarMonth,
                        title = tr("Instalado el", "Installed on", "Instalado em"),
                        subtitle = formatDate(installed.installedAt),
                        iconContainer = MaterialTheme.colorScheme.tertiaryContainer,
                        iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                    MaterialSettingDivider()
                    MaterialSettingRow(
                        icon = Icons.Filled.Delete,
                        title = tr("Borrar el juego", "Delete the game", "Excluir o jogo"),
                        subtitle = tr("Libera ${formatBytes(installed.sizeBytes)}", "Frees ${formatBytes(installed.sizeBytes)}", "Libera ${formatBytes(installed.sizeBytes)}"),
                        destructive = true,
                        onClick = { confirmingDelete = true },
                    )
                }
            }

            MaterialSettingsSection(tr("Preferencias", "Preferences", "Preferências")) {
                MaterialSettingRow(
                    icon = Icons.Filled.Language,
                    title = tr("Idioma del juego", "Game language", "Idioma do jogo"),
                    subtitle = when (language) {
                        "es" -> "Español"
                        "en" -> "English"
                        "pt" -> "Português"
                        else -> tr("Automático", "Automatic", "Automático")
                    },
                    onClick = onLanguage,
                )
                MaterialSettingDivider()
                MaterialSettingRow(
                    icon = Icons.Filled.Build,
                    title = launcherStrings(settings.language).shadersTitle,
                    subtitle = launcherStrings(settings.language).shadersRowSubtitle,
                    iconContainer = MaterialTheme.colorScheme.secondaryContainer,
                    iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = onMods,
                )
                MaterialSettingDivider()
                MaterialSettingRow(
                    icon = Icons.Filled.Save,
                    title = tr("Mis partidas", "My saves", "Meus jogos salvos"),
                    subtitle = if (installed == null) tr("El juego no está instalado", "The game is not installed", "O jogo não está instalado") else tr("Consulta, importa y exporta tus partidas", "View, import and export your saves", "Veja, importe e exporte seus jogos salvos"),
                    iconContainer = MaterialTheme.colorScheme.tertiaryContainer,
                    iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                    enabled = installed != null,
                    onClick = onSaves,
                )
            }

            MaterialSettingsSection(tr("Apariencia", "Appearance", "Aparência")) {
                MaterialSettingRow(
                    icon = Icons.Filled.DarkMode,
                    title = tr("Modo oscuro", "Dark mode", "Modo escuro"),
                    subtitle = when (darkMode) {
                        "dark" -> tr("Siempre oscuro", "Always dark", "Sempre escuro")
                        "light" -> tr("Siempre claro", "Always light", "Sempre claro")
                        else -> tr("Sigue al sistema", "Follows the system", "Segue o sistema")
                    },
                    trailing = { RadioButton(selected = darkMode == "auto", onClick = null) },
                    onClick = { onDarkModeChange("auto") },
                )
                MaterialSettingDivider()
                MaterialSettingRow(
                    icon = Icons.Filled.LightMode,
                    title = tr("Modo claro forzado", "Force light mode", "Forçar modo claro"),
                    subtitle = tr("Útil si el sistema no informa el tema", "Useful if the system doesn't report its theme", "Útil se o sistema não informar o tema"),
                    trailing = { RadioButton(selected = darkMode == "light", onClick = null) },
                    onClick = { onDarkModeChange("light") },
                )
                MaterialSettingDivider()
                MaterialSettingRow(
                    icon = Icons.Filled.Nightlight,
                    title = tr("Modo oscuro forzado", "Force dark mode", "Forçar modo escuro"),
                    subtitle = tr("Negro y azul, como Windows 11", "Black and blue, like Windows 11", "Preto e azul, como o Windows 11"),
                    trailing = { RadioButton(selected = darkMode == "dark", onClick = null) },
                    onClick = { onDarkModeChange("dark") },
                )
                MaterialSettingDivider()
                MaterialSettingRow(
                    icon = Icons.Filled.Palette,
                    title = "Material You",
                    subtitle = tr("Colores adaptados al sistema", "Colors adapted to the system", "Cores adaptadas ao sistema"),
                    trailing = { RadioButton(selected = theme == "material", onClick = null) },
                    onClick = { onThemeChange("material") },
                )
                MaterialSettingDivider()
                MaterialSettingRow(
                    icon = Icons.Filled.Brush,
                    title = "Liquid Glass",
                    subtitle = tr("Cristal translúcido, reflejos y fondo degradado", "Translucent glass, reflections and gradient background", "Vidro translúcido, reflexos e fundo degradê"),
                    iconContainer = MaterialTheme.colorScheme.secondaryContainer,
                    iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                    trailing = { RadioButton(selected = theme == "liquid", onClick = null) },
                    onClick = { onThemeChange("liquid") },
                )
                MaterialSettingDivider()
                MaterialSettingRow(
                    icon = Icons.Filled.Fullscreen,
                    title = tr("Rellenar la pantalla", "Fill the screen", "Preencher a tela"),
                    subtitle = tr("La imagen ocupa todo el móvil, aunque se deforme un poco", "The image fills the whole phone, even if slightly stretched", "A imagem ocupa todo o celular, mesmo que fique um pouco deformada"),
                    iconContainer = MaterialTheme.colorScheme.tertiaryContainer,
                    iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                    trailing = { RadioButton(selected = !keepAspect, onClick = null) },
                    onClick = {
                        keepAspect = false
                        settings.keepAspect = false
                    },
                )
                MaterialSettingDivider()
                MaterialSettingRow(
                    icon = Icons.Filled.AspectRatio,
                    title = tr("Mantener la proporción", "Keep aspect ratio", "Manter a proporção"),
                    subtitle = tr("El aspecto clásico del PC, con bandas oscuras a los lados", "The classic PC look, with dark bars on the sides", "O visual clássico do PC, com faixas escuras nas laterais"),
                    trailing = { RadioButton(selected = keepAspect, onClick = null) },
                    onClick = {
                        keepAspect = true
                        settings.keepAspect = true
                    },
                )
                MaterialSettingDivider()
                MaterialSettingRow(
                    icon = Icons.Filled.LightMode,
                    title = tr("Mantener la pantalla encendida", "Keep the screen on", "Manter a tela ligada"),
                    subtitle = tr("Evita que el móvil se bloquee mientras juegas", "Prevents the phone from locking while you play", "Impede que o celular bloqueie enquanto você joga"),
                    iconContainer = MaterialTheme.colorScheme.secondaryContainer,
                    iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                    trailing = {
                        Switch(
                            checked = keepScreenOn,
                            onCheckedChange = {
                                keepScreenOn = it
                                settings.keepScreenOn = it
                            },
                        )
                    },
                    onClick = {
                        keepScreenOn = !keepScreenOn
                        settings.keepScreenOn = keepScreenOn
                    },
                )
            }

            MaterialSettingsSection(tr("Gráficos", "Graphics", "Gráficos")) {
                MaterialSettingRow(
                    icon = Icons.Filled.Memory,
                    title = tr("Renderizador", "Renderer", "Renderizador"),
                    subtitle = when (renderer) {
                        "opengl" -> tr("OpenGL, forzado", "OpenGL, forced", "OpenGL, forçado")
                        "dx12" -> "DirectX 12 (wgpu)"
                        "vulkan" -> "Vulkan (wgpu)"
                        "gl" -> tr("OpenGL por wgpu", "OpenGL via wgpu", "OpenGL via wgpu")
                        "wgpu" -> tr("wgpu, automático", "wgpu, automatic", "wgpu, automático")
                        else -> tr("Automático (OpenGL)", "Automatic (OpenGL)", "Automático (OpenGL)")
                    },
                    iconContainer = MaterialTheme.colorScheme.secondaryContainer,
                    iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = { showRenderer = true },
                )
            }

            MaterialSettingsSection(tr("Controles", "Controls", "Controles")) {
                MaterialSettingRow(
                    icon = Icons.Filled.Tune,
                    title = tr("Controles táctiles", "Touch controls", "Controles por toque"),
                    subtitle = tr("Estilo, movimiento, transparencia y editores", "Style, movement, transparency and editors", "Estilo, movimento, transparência e editores"),
                    onClick = onTouch,
                )
                MaterialSettingDivider()
                MaterialSettingRow(
                    icon = Icons.Filled.SportsEsports,
                    title = tr("Mando", "Gamepad", "Controle"),
                    subtitle = tr("Elige qué botón hace cada tecla y pruébalo", "Choose which button does what for each key and test it", "Escolha qual botão faz cada tecla e teste-o"),
                    iconContainer = MaterialTheme.colorScheme.secondaryContainer,
                    iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = onControls,
                )
                MaterialSettingDivider()
                MaterialSettingRow(
                    icon = Icons.Filled.Speed,
                    title = "FPS",
                    subtitle = tr("Modifica el framerate del juego a tu gusto", "Change the game's frame rate to your liking", "Altere a taxa de quadros do jogo como preferir"),
                    iconContainer = MaterialTheme.colorScheme.tertiaryContainer,
                    iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                    onClick = onFps,
                )
            }

            MaterialSettingsSection(tr("Sistema", "System", "Sistema")) {
                MaterialSettingRow(
                    icon = Icons.Filled.SystemUpdate,
                    title = tr("Versión de la app: $appVersion", "App version: $appVersion", "Versão do app: $appVersion"),
                    subtitle = tr("Actualizaciones: busca, descarga e instala", "Updates: check, download and install", "Atualizações: procure, baixe e instale"),
                    enabled = true,
                    onClick = {
                        if (onUpdates != null) onUpdates()
                        else scope.launch {
                            val found = checkForUpdate(appVersion, supportedAbis).getOrNull()
                            if (found != null) updateFound = found
                            else snackbar.showSnackbar(tr("Ya tienes la última versión ($appVersion).", "You already have the latest version ($appVersion).", "Você já tem a versão mais recente ($appVersion)."))
                        }
                    },
                )
                MaterialSettingDivider()
                MaterialSettingRow(
                    icon = Icons.Filled.Article,
                    title = "Logs",
                    subtitle = tr("Comparte los registros si algo falla", "Share the logs if something fails", "Compartilhe os registros se algo falhar"),
                    iconContainer = MaterialTheme.colorScheme.secondaryContainer,
                    iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = onLogs,
                )
                MaterialSettingDivider()
                MaterialSettingRow(
                    icon = Icons.Filled.Info,
                    title = tr("Acerca de", "About", "Sobre"),
                    subtitle = tr("Versión, créditos y aviso", "Version, credits and notice", "Versão, créditos e aviso"),
                    iconContainer = MaterialTheme.colorScheme.tertiaryContainer,
                    iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                    onClick = onAbout,
                )
            }

            Spacer(Modifier.height(8.dp))
        }
        if (showRenderer) {
            val options = if (desktop) {
                listOf(
                    Triple("auto", tr("Automático", "Automatic", "Automático"), tr("OpenGL, el backend probado. Es lo que se usa por defecto.", "OpenGL, the proven backend. This is the default.", "OpenGL, o backend já comprovado. É o padrão.")),
                    Triple("opengl", "OpenGL", tr("Fuerza el backend clásico en todas las plataformas.", "Forces the classic backend on all platforms.", "Força o backend clássico em todas as plataformas.")),
                    Triple("dx12", "DirectX 12", tr("wgpu sobre Direct3D 12. El más rápido en Windows modernos.", "wgpu on Direct3D 12. The fastest on modern Windows.", "wgpu sobre Direct3D 12. O mais rápido em Windows modernos.")),
                    Triple("vulkan", "Vulkan", tr("wgpu sobre Vulkan. Buen rendimiento en Windows y Linux.", "wgpu on Vulkan. Good performance on Windows and Linux.", "wgpu sobre Vulkan. Bom desempenho no Windows e no Linux.")),
                    Triple("gl", tr("OpenGL por wgpu", "OpenGL via wgpu", "OpenGL via wgpu"), tr("wgpu sobre OpenGL. Útil si fallan DX12 y Vulkan.", "wgpu on OpenGL. Useful if DX12 and Vulkan fail.", "wgpu sobre OpenGL. Útil se DX12 e Vulkan falharem.")),
                    Triple("wgpu", tr("wgpu automático", "wgpu automatic", "wgpu automático"), tr("Deja que wgpu elija la mejor API disponible.", "Lets wgpu pick the best available API.", "Deixa o wgpu escolher a melhor API disponível.")),
                )
            } else {
                listOf(
                    Triple("auto", tr("Automático", "Automatic", "Automático"), tr("OpenGL, el backend probado. Es lo que se usa por defecto.", "OpenGL, the proven backend. This is the default.", "OpenGL, o backend já comprovado. É o padrão.")),
                    Triple("opengl", "OpenGL", tr("Fuerza el backend clásico en todas las plataformas.", "Forces the classic backend on all platforms.", "Força o backend clássico em todas as plataformas.")),
                    Triple("vulkan", gpuBackendLabel(), tr("Backend wgpu. Experimental; puede ir más fino en móviles modernos.", "wgpu backend. Experimental; may run smoother on modern phones.", "Backend wgpu. Experimental; pode rodar melhor em celulares modernos.")),
                )
            }
            AlertDialog(
                onDismissRequest = { showRenderer = false },
                title = { Text(tr("Renderizador", "Renderer", "Renderizador")) },
                text = {
                    Column {
                        options.forEachIndexed { index, (value, title, subtitle) ->
                            ChoiceRow(
                                icon = Icons.Filled.Memory,
                                title = title,
                                subtitle = subtitle,
                                selected = renderer == value,
                                items = options.size,
                                index = index,
                            ) { renderer = value; settings.renderer = value; showRenderer = false }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showRenderer = false }) { Text(tr("Cerrar", "Close", "Fechar")) } },
            )
        }
    }
}

@Composable
private fun CircleBackButton(onClick: () -> Unit) {
    Box(modifier = Modifier.padding(start = 6.dp, end = 0.dp), contentAlignment = Alignment.Center) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.size(44.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = tr("Volver", "Back", "Voltar"),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun MaterialSettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp),
        )
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(content = content)
        }
    }
}

@Composable
private fun MaterialSettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    iconContainer: Color = MaterialTheme.colorScheme.primaryContainer,
    iconTint: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    destructive: Boolean = false,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val container = if (destructive) MaterialTheme.colorScheme.errorContainer else iconContainer
    val tint = if (destructive) MaterialTheme.colorScheme.onErrorContainer else iconTint
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(enabled = enabled, onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .alpha(if (enabled) 1f else .5f),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(shape = CircleShape, color = container, modifier = Modifier.size(42.dp)) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.padding(10.dp),
                tint = tint,
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (trailing != null) {
            trailing()
        } else if (onClick != null) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MaterialSettingDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 72.dp, end = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .55f),
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SavesScreen(
    repo: GameStore,
    onPickZip: ((PickedFile?) -> Unit) -> Unit,
    onSaveFile: ((String, ByteArray) -> Unit)?,
    onBack: (() -> Unit)?,
    desktopUi: Boolean = false,
) {
    var slots by remember { mutableStateOf<List<SaveSlot>?>(null) }
    var revision by remember { mutableStateOf(0) }
    var deleting by remember { mutableStateOf<Int?>(null) }
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(revision) {
        slots = withContext(Dispatchers.IO) { repo.saveSlots() }
    }

    fun importInto(index: Int) {
        onPickZip { file ->
            if (file == null) return@onPickZip
            scope.launch {
                val result = withContext(Dispatchers.IO) { repo.importSlot(file, index) }
                revision++
                snackbar.showSnackbar(result.fold({ tr("Partida importada en la ranura $index.", "Save imported into slot $index.", "Jogo salvo importado no slot $index.") }, { tr("No pude importar: ${it.message}", "Couldn't import: ${it.message}", "Não foi possível importar: ${it.message}") }))
            }
        }
    }

    fun exportAll() {
        scope.launch {
            val result = withContext(Dispatchers.IO) { repo.exportSaves() }
            result.onSuccess { file ->
                if (onSaveFile != null) {
                    onSaveFile("partidas-reloaded.zip", file.readBytes())
                    snackbar.showSnackbar(tr("Elige dónde guardar las partidas.", "Choose where to save the saves.", "Escolha onde salvar os jogos salvos."))
                } else {
                    snackbar.showSnackbar(tr("Partidas exportadas.", "Saves exported.", "Jogos salvos exportados."))
                }
            }.onFailure { snackbar.showSnackbar(tr("No pude exportar: ${it.message}", "Couldn't export: ${it.message}", "Não foi possível exportar: ${it.message}")) }
        }
    }

    fun importAll() {
        onPickZip { file ->
            if (file == null) return@onPickZip
            scope.launch {
                val result = withContext(Dispatchers.IO) { repo.importSaves(file) }
                revision++
                snackbar.showSnackbar(
                    result.fold({ tr("Partidas, equipos y personajes restaurados.", "Saves, teams and characters restored.", "Jogos salvos, equipes e personagens restaurados.") }, { tr("No pude importar: ${it.message}", "Couldn't import: ${it.message}", "Não foi possível importar: ${it.message}") }),
                )
            }
        }
    }

    deleting?.let { index ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(tr("Borrar la partida", "Delete save", "Excluir jogo salvo")) },
            text = { Text(tr("¿Seguro que quieres borrar la ranura $index? Esta acción no se puede deshacer.", "Are you sure you want to delete slot $index? This action cannot be undone.", "Tem certeza de que deseja excluir o slot $index? Esta ação não pode ser desfeita.")) },
            confirmButton = {
                TextButton(onClick = {
                    deleting = null
                    scope.launch {
                        val result = withContext(Dispatchers.IO) { repo.deleteSlot(index) }
                        revision++
                        snackbar.showSnackbar(result.fold({ tr("Partida $index borrada.", "Save $index deleted.", "Jogo salvo $index excluído.") }, { tr("No pude borrar: ${it.message}", "Couldn't delete: ${it.message}", "Não foi possível excluir: ${it.message}") }))
                    }
                }) { Text(tr("Borrar", "Delete", "Excluir")) }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(tr("Cancelar", "Cancel", "Cancelar")) } },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = reloadedTopBarColors(),
                title = { Text(tr("Mis partidas", "My saves", "Meus jogos salvos"), modifier = Modifier.padding(start = 2.dp)) },
                navigationIcon = { onBack?.let { ReloadedBackButton(it) } },
            )
        },
        snackbarHost = { SnackbarHost(snackbar, modifier = Modifier.padding(bottom = 16.dp)) },
        contentWindowInsets = WindowInsets(0.dp),
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            val list = slots
            if (list == null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(tr("Leyendo las partidas…", "Reading saves…", "Lendo os jogos salvos…"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                return@Column
            }

            val used = list.count { it.name != null }
            SavesHero(
                used = used,
                total = list.size,
                onExportAll = { exportAll() },
                onImportAll = { importAll() },
            )

            Spacer(Modifier.height(2.dp))
            Text(
                tr("RANURAS", "SLOTS", "SLOTS"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp),
            )

            if (desktopUi) {
                BoxWithConstraints {
                    val columns = if (maxWidth >= 1100.dp) 3 else if (maxWidth >= 720.dp) 2 else 1
                    val gap = 14.dp
                    val cardWidth = (maxWidth - gap * (columns - 1)) / columns
                    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                        list.chunked(columns).forEach { rowSlots ->
                            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                                rowSlots.forEach { slot ->
                                    SaveSlotCard(
                                        slot = slot,
                                        art = remember(slot) { repo.slotArt(slot) },
                                        onExport = {
                                            scope.launch {
                                                val result = withContext(Dispatchers.IO) { repo.exportSlot(slot.index) }
                                                result.onSuccess { file ->
                                                    if (onSaveFile != null) {
                                                        onSaveFile("partida${slot.index}.zip", file.readBytes())
                                                        snackbar.showSnackbar(tr("Elige dónde guardar la partida.", "Choose where to save the save file.", "Escolha onde salvar o jogo salvo."))
                                                    } else {
                                                        snackbar.showSnackbar(tr("Partida exportada.", "Save exported.", "Jogo salvo exportado."))
                                                    }
                                                }.onFailure { snackbar.showSnackbar(tr("No pude exportar: ${it.message}", "Couldn't export: ${it.message}", "Não foi possível exportar: ${it.message}")) }
                                            }
                                        },
                                        onImport = { importInto(slot.index) },
                                        onDelete = { deleting = slot.index },
                                        modifier = Modifier.width(cardWidth),
                                        wide = columns > 1,
                                    )
                                }
                                while (rowSlots.size < columns) {
                                    Spacer(Modifier.width(cardWidth))
                                    break
                                }
                            }
                        }
                    }
                }
            } else {
                list.forEach { slot ->
                    SaveSlotCard(
                        slot = slot,
                        art = remember(slot) { repo.slotArt(slot) },
                        onExport = {
                            scope.launch {
                                val result = withContext(Dispatchers.IO) { repo.exportSlot(slot.index) }
                                result.onSuccess { file ->
                                    if (onSaveFile != null) {
                                        onSaveFile("partida${slot.index}.zip", file.readBytes())
                                        snackbar.showSnackbar(tr("Elige dónde guardar la partida.", "Choose where to save the save file.", "Escolha onde salvar o jogo salvo."))
                                    } else {
                                        snackbar.showSnackbar(tr("Partida exportada.", "Save exported.", "Jogo salvo exportado."))
                                    }
                                }.onFailure { snackbar.showSnackbar(tr("No pude exportar: ${it.message}", "Couldn't export: ${it.message}", "Não foi possível exportar: ${it.message}")) }
                            }
                        },
                        onImport = { importInto(slot.index) },
                        onDelete = { deleting = slot.index },
                    )
                }
            }
            Spacer(Modifier.height(BottomNavSpace))
        }
    }
}

@Composable
private fun SavesHero(
    used: Int,
    total: Int,
    onExportAll: () -> Unit,
    onImportAll: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (used == 0) tr("Sin partidas guardadas", "No saves", "Nenhum jogo salvo") else tr("$used de $total ranuras en uso", "$used of $total slots in use", "$used de $total slots em uso"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    tr("Las partidas viven en la carpeta del juego. Puedes copiarlas o restaurarlas cuando quieras.", "Saves live in the game's folder. You can copy or restore them whenever you want.", "Os jogos salvos ficam na pasta do jogo. Você pode copiá-los ou restaurá-los quando quiser."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(16.dp))
            TextButton(onClick = onImportAll) { Text(tr("Importar todo", "Import all", "Importar tudo")) }
            Spacer(Modifier.width(4.dp))
            OutlinedButton(onClick = onExportAll, shape = RoundedCornerShape(10.dp)) { Text(tr("Exportar todo", "Export all", "Exportar tudo")) }
        }
    }
}

@Composable
private fun SaveSlotCard(
    slot: SaveSlot,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    art: SlotArt = SlotArt(),
    wide: Boolean = false,
) {
    val filled = slot.name != null
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    val portraitSize = if (wide) 104.dp else 84.dp
    val pkmnSize = if (wide) 84.dp else 64.dp

    Surface(
        shape = shape,
        color = if (filled) scheme.surfaceContainerLow else scheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = if (filled) 0.9f else 0.55f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 20.dp, bottom = 4.dp),
                verticalAlignment = Alignment.Top,
            ) {
                SpriteFrame(
                    path = art.portraitPath,
                    fallback = Icons.Filled.Person,
                    size = portraitSize,
                    contentDescription = tr("Protagonista de la ranura ${slot.index}", "Protagonist of slot ${slot.index}", "Protagonista do slot ${slot.index}"),
                )
                Spacer(Modifier.width(18.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        tr("RANURA ${slot.index}", "SLOT ${slot.index}", "SLOT ${slot.index}"),
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = MaterialTheme.typography.labelSmall.letterSpacing,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        if (filled) slot.name.orEmpty() else tr("Vacía", "Empty", "Vazio"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (filled) scheme.onSurface else scheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    if (filled) {
                        SlotInfoRow(Icons.Filled.Place, tr("Ubicación", "Location", "Localização"), slot.place.orEmpty().ifBlank { "—" })
                        SlotInfoRow(Icons.Filled.CatchingPokemon, tr("Vistos", "Seen", "Vistos"), slot.seen ?: "—")
                        SlotInfoRow(Icons.Filled.Favorite, tr("Capturados", "Caught", "Capturados"), slot.caught ?: "—")
                    } else {
                        Text(
                            tr("No hay ninguna partida en esta ranura.", "There is no save in this slot.", "Não há nenhum jogo salvo neste slot."),
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.End) {
                    SpriteFrame(
                        path = if (filled) art.pkmnPath else null,
                        fallback = Icons.Filled.CatchingPokemon,
                        size = pkmnSize,
                        contentDescription = tr("Pokémon actual de la ranura ${slot.index}", "Current Pokémon in slot ${slot.index}", "Pokémon atual do slot ${slot.index}"),
                    )
                    if (filled) {
                        IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = tr("Borrar la ranura ${slot.index}", "Delete slot ${slot.index}", "Excluir o slot ${slot.index}"),
                                tint = scheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                color = scheme.outlineVariant.copy(alpha = 0.6f),
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onImport, shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.Filled.FileUpload, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Importar", "Import", "Importar"))
                }
                Spacer(Modifier.width(4.dp))
                TextButton(onClick = onExport, enabled = filled, shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.Filled.FileDownload, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Exportar", "Export", "Exportar"))
                }
                Spacer(Modifier.weight(1f))
                if (filled) {
                    Text(
                        tr("Guardada", "Saved", "Salva"),
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun SlotInfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.widthIn(min = 88.dp),
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SpriteFrame(
    path: String?,
    fallback: ImageVector,
    size: Dp,
    contentDescription: String?,
) {
    val shape = RoundedCornerShape(12.dp)
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = Modifier.size(size),
    ) {
        Box(Modifier.fillMaxSize().padding(size * 0.09f), contentAlignment = Alignment.Center) {
            if (path != null) {
                AsyncImage(
                    model = path,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    filterQuality = FilterQuality.None,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    fallback,
                    contentDescription = contentDescription,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(size * 0.42f),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModsScreen(
    repo: GameStore,
    settings: SettingsStore,
    onBack: (() -> Unit)?,
) {
    val t = launcherStrings(settings.language)
    val lang = resolveLauncherLanguage(settings.language)
    var revision by remember { mutableStateOf(0) }
    var enabled by remember(revision) { mutableStateOf(repo.modsEnabled()) }
    val mods = remember(revision) { repo.mods() }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                colors = reloadedTopBarColors(),
                title = { Text(t.shadersTitle, modifier = Modifier.padding(start = 2.dp)) },
                navigationIcon = { onBack?.let { ReloadedBackButton(it) } },
            )
        },
        snackbarHost = { SnackbarHost(snackbar, modifier = Modifier.padding(bottom = 16.dp)) },
        contentWindowInsets = WindowInsets(0.dp),
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SettingsGroup(t.shadersGeneral) {
                SwitchRow(
                    icon = Icons.Filled.Build,
                    title = t.shadersEnableTitle,
                    subtitle = if (enabled) t.shadersEnabledBody else t.shadersDisabledBody,
                    checked = enabled,
                    items = 1,
                    index = 0,
                    onCheckedChange = {
                        enabled = it
                        repo.setModsEnabled(it)
                        revision++
                    },
                )
            }
            if (enabled) {
                if (mods.isEmpty()) {
                    Text(t.shadersNone, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Text(
                        tr(
                            "Puedes tener hasta 2 shaders activos a la vez. Activos ahora: ${mods.count { it.enabled }} de 2.",
                            "You can have up to 2 shaders on at the same time. On now: ${mods.count { it.enabled }} of 2.",
                            "Você pode ter até 2 shaders ativos ao mesmo tempo. Ativos agora: ${mods.count { it.enabled }} de 2.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    SettingsGroup(t.shadersInstalled) {
                        mods.forEachIndexed { index, mod ->
                            SwitchRow(
                                icon = Icons.Filled.Build,
                                title = when (lang) { "en" -> mod.nameEn; "pt" -> mod.namePt; else -> "" }.ifBlank { mod.name },
                                subtitle = buildString {
                                    if (mod.author.isNotBlank()) append(t.shadersBy(mod.author)).append(' ')
                                    val description = when (lang) { "en" -> mod.descriptionEn; "pt" -> mod.descriptionPt; else -> "" }.ifBlank { mod.description }
                                    append(description.ifBlank { mod.id })
                                },
                                checked = mod.enabled,
                                items = mods.size,
                                index = index,
                                onCheckedChange = {
                                    val turnedOff = repo.setModEnabled(mod, it)
                                    revision++
                                    if (turnedOff.isNotEmpty()) {
                                        val names = turnedOff.joinToString(", ") { off ->
                                            when (lang) { "en" -> off.nameEn; "pt" -> off.namePt; else -> "" }.ifBlank { off.name }
                                        }
                                        scope.launch {
                                            snackbar.showSnackbar(
                                                tr(
                                                    "Máximo 2 shaders a la vez: se desactivó $names.",
                                                    "At most 2 shaders at a time: $names was turned off.",
                                                    "No máximo 2 shaders por vez: $names foi desativado.",
                                                ),
                                            )
                                        }
                                    }
                                },
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(BottomNavSpace))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TouchScreen(
    settings: SettingsStore,
    onEditor: () -> Unit,
    onAppearance: () -> Unit,
    onAssets: () -> Unit,
    onBack: () -> Unit,
    /** En PC no se elige entre controles del launcher y oficiales: es una opción solo de móvil. */
    desktop: Boolean = false,
) {
    val t = launcherStrings(settings.language)
    var appearance by remember { mutableStateOf(settings.touchAppearance) }
    var move by remember { mutableStateOf(settings.moveMode) }
    var scale by remember { mutableStateOf(settings.touchScale) }
    var opacity by remember { mutableStateOf(settings.touchOpacity) }

    fun saveAppearance(next: TouchAppearance) {
        appearance = next
        settings.touchAppearance = next
        // El estilo solo cambia la imagen de los botones del launcher; no toca el movimiento.
        // Antes, elegir "Original" forzaba el joystick y el resto forzaba la cruceta, de modo que
        // el ajuste de Movimiento parecía no guardarse.
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = reloadedTopBarColors(),
                title = { Text(t.touchScreenTitle) },
                navigationIcon = { ReloadedBackButton(onBack) },
            )
        },
        contentWindowInsets = WindowInsets(0.dp),
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            if (!desktop) Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    t.controlsGroup,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 4.dp),
                )
                ControlsChoiceCards(
                    selected = appearance.controls,
                    onSelect = { chosen -> saveAppearance(appearance.copy(controls = chosen)) },
                    t = t,
                )
            }

            // Cruceta o joystick solo tiene sentido con los controles del launcher: los oficiales
            // los dibuja el juego y su forma no se puede cambiar desde aquí.
            if (appearance.controls == TouchControls.DEFAULT) {
                SettingsGroup(t.movementGroup) {
                    ChoiceRow(
                        icon = Icons.Filled.SportsEsports,
                        title = t.joystickTitle,
                        subtitle = t.joystickBody,
                        selected = move == "joystick",
                        items = 2,
                        index = 0,
                    ) { move = "joystick"; settings.moveMode = move }
                    ChoiceRow(
                        icon = Icons.Filled.SportsEsports,
                        title = t.dpadTitle,
                        subtitle = t.dpadBody,
                        selected = move == "dpad",
                        items = 2,
                        index = 1,
                    ) { move = "dpad"; settings.moveMode = move }
                }
            }

            // La transparencia, el tamaño y los editores solo afectan a los controles del launcher.
            // Con los oficiales los dibuja el juego y estos ajustes no se aplicarían.
            if (appearance.controls == TouchControls.DEFAULT) {
                SettingsGroup(t.sizeGroup) {
                    SliderRow(
                        icon = Icons.Filled.Opacity,
                        title = t.opacityTitle,
                        subtitle = "${(opacity * 100).roundToInt()} %",
                        value = opacity,
                        items = 2,
                        index = 0,
                    ) { opacity = it; settings.touchOpacity = it }
                    SliderRow(
                        icon = Icons.Filled.Fullscreen,
                        title = t.scaleTitle,
                        subtitle = "${(scale * 100).roundToInt()} %",
                        value = scale,
                        items = 2,
                        index = 1,
                    ) { scale = it; settings.touchScale = it }
                }

                SettingsGroup(t.editorsGroup) {
                    NavRow(
                        icon = Icons.Filled.Tune,
                        title = t.layoutEditorTitle,
                        subtitle = t.layoutEditorBody,
                        items = 3,
                        index = 0,
                        onClick = onEditor,
                    )
                    NavRow(
                        icon = Icons.Filled.VideogameAsset,
                        title = t.spritePacksTitle,
                        subtitle = t.spritePacksBody,
                        items = 3,
                        index = 1,
                        onClick = onAssets,
                    )
                    NavRow(
                        icon = Icons.Filled.Settings,
                        title = t.spriteColorsTitle,
                        subtitle = t.spriteColorsBody,
                        items = 3,
                        index = 2,
                        onClick = onAppearance,
                    )
                }
            }

            Text(
                when (appearance.controls) {
                    TouchControls.DEFAULT -> t.launcherControlsNote
                    TouchControls.OFFICIAL -> t.officialControlsNote
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
/** Submenú de Ajustes para elegir el idioma de la interfaz y del texto del juego. */
@Composable
private fun LanguageScreen(repo: GameStore, settings: SettingsStore, onBack: () -> Unit) {
    var language by remember { mutableStateOf(settings.language) }
    val scheme = MaterialTheme.colorScheme
    val installed = repo.status() as? GameStatus.Ready
    // Los textos del juego en portugués llegaron con la 1.9.3.
    val noPortugueseInGame = GameVersions.isOutdated(installed?.version)
    val options = listOf(
        "auto" to (tr("Automático", "Automatic", "Automático") to tr("Según el idioma del teléfono", "Follow the phone language", "Segue o idioma do celular")),
        "es" to ("Español" to tr("Interfaz y texto del juego en español", "Interface and game text in Spanish", "Interface e texto do jogo em espanhol")),
        "en" to ("English" to tr("Interfaz y texto del juego en inglés", "Interface and game text in English", "Interface e texto do jogo em inglês")),
        "pt" to ("Português" to tr("Interfaz y texto del juego en portugués", "Interface and game text in Portuguese", "Interface e texto do jogo em português")),
    )
    Scaffold(
        topBar = {
            TopAppBar(
                colors = reloadedTopBarColors(),
                title = { Text(tr("Idioma", "Language", "Idioma"), modifier = Modifier.padding(start = 2.dp)) },
                navigationIcon = { ReloadedBackButton(onBack) },
            )
        },
        contentWindowInsets = WindowInsets(0.dp),
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                tr(
                    "Cambia el idioma de la aplicación y el del propio juego. Se aplica al momento.",
                    "Changes the language of the app and of the game itself. It applies right away.",
                    "Muda o idioma do aplicativo e do próprio jogo. A mudança vale na hora.",
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
            )
            Column {
                options.forEachIndexed { index, (mode, titles) ->
                    ChoiceRow(
                        icon = Icons.Filled.Language,
                        title = titles.first,
                        subtitle = titles.second,
                        selected = language == mode,
                        items = options.size,
                        index = index,
                    ) {
                        language = mode
                        settings.language = mode
                        UiLanguage.set(mode)
                    }
                }
            }
            if (noPortugueseInGame && (language == "pt" || (language == "auto" && resolveLauncherLanguage("auto") == "pt"))) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = scheme.tertiaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        tr(
                            "Tu versión del juego no incluye portugués. La app se verá en portugués y el juego en inglés. Con la 1.9.3 el juego también se ve en portugués.",
                            "Your version of the game has no Portuguese. The app will be in Portuguese and the game in English. With 1.9.3 the game also shows in Portuguese.",
                            "Sua versão do jogo não inclui português. O aplicativo ficará em português e o jogo em inglês. Com a 1.9.3 o jogo também aparece em português.",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onTertiaryContainer,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FpsScreen(settings: SettingsStore, refreshRate: Float, onBack: () -> Unit) {
    var fps by remember { mutableStateOf(settings.fpsMode) }
    var showFps by remember { mutableStateOf(settings.showFps) }
    val supports60 = refreshRate >= 59.5f
    val supports120 = refreshRate >= 119.5f
    val scheme = MaterialTheme.colorScheme
    val detectedHz = refreshRate.roundToInt()

    fun select(mode: String) {
        fps = mode
        settings.fpsMode = mode
    }

    val recommended = when {
        refreshRate >= 119.5f -> "120"
        refreshRate >= 59.5f -> if (refreshRate >= 75f) "uncapped" else "60"
        else -> "original"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = reloadedTopBarColors(),
                title = { Text("FPS", modifier = Modifier.padding(start = 2.dp)) },
                navigationIcon = { ReloadedBackButton(onBack) },
            )
        },
        contentWindowInsets = WindowInsets(0.dp),
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            FpsScreenPanel(
                refreshRate = refreshRate,
                mode = fps,
                supports60 = supports60,
                supports120 = supports120,
                recommended = recommended,
                onAutoAdjust = { select(recommended) },
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = scheme.surfaceContainerLow,
                border = BorderStroke(1.dp, scheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Speed, contentDescription = null, tint = scheme.onSurfaceVariant)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(tr("Mostrar FPS en el juego", "Show FPS in game", "Mostrar FPS no jogo"), style = MaterialTheme.typography.titleMedium)
                        Text(
                            tr("Superpone un contador en la esquina del juego.", "Overlays a counter in the corner of the game.", "Sobrepõe um contador no canto do jogo."),
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Switch(checked = showFps, onCheckedChange = { showFps = it; settings.showFps = it })
                }
            }

            Text(
                tr("LÍMITE DE FOTOGRAMAS", "FRAME RATE LIMIT", "LIMITE DE QUADROS"),
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp),
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FpsModeCard(
                    title = "Original",
                    value = "30 FPS",
                    description = tr("El ritmo clásico de Pokémon Reloaded. Todo se mueve como en la versión de Game Maker 8.", "The classic Pokémon Reloaded pace. Everything moves like in the Game Maker 8 version.", "O ritmo clássico do Pokémon Reloaded. Tudo se move como na versão do Game Maker 8."),
                    selected = fps == "original",
                    enabled = true,
                    badge = tr("Recomendado", "Recommended", "Recomendado"),
                ) { select("original") }
                FpsModeCard(
                    title = tr("Fluido", "Smooth", "Fluido"),
                    value = "60 FPS",
                    description = tr("El doble de fotogramas. Animaciones más suaves; el motor lo soporta de forma experimental.", "Double the frames. Smoother animations; the engine supports it experimentally.", "O dobro de quadros. Animações mais suaves; o motor oferece suporte experimental."),
                    selected = fps == "60",
                    enabled = true,
                    badge = "Experimental",
                ) { select("60") }
                FpsModeCard(
                    title = tr("Muy fluido", "Very smooth", "Muito fluido"),
                    value = "120 FPS",
                    description = tr("Fuerza 120 fotogramas por segundo. En pantallas de menos Hz puede provocar tirones; pruébalo.", "Forces 120 frames per second. On screens with fewer Hz it may cause stuttering; try it out.", "Força 120 quadros por segundo. Em telas com menos Hz pode causar travadinhas; experimente."),
                    selected = fps == "120",
                    enabled = true,
                    badge = "Experimental",
                ) { select("120") }
                FpsModeCard(
                    title = tr("Máximo de pantalla", "Screen maximum", "Máximo da tela"),
                    value = "$detectedHz FPS",
                    description = tr("Corre justo a la frecuencia de tu pantalla ($detectedHz Hz), sin pasarse ni quedarse corto.", "Runs exactly at your screen's refresh rate ($detectedHz Hz), no more and no less.", "Roda exatamente na taxa de atualização da sua tela ($detectedHz Hz), sem passar nem ficar abaixo."),
                    selected = fps == "uncapped",
                    enabled = true,
                    badge = "Experimental",
                ) { select("uncapped") }
            }

            if (fps != "original") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = scheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, scheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(Modifier.padding(14.dp)) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            tr("Los modos por encima de 30 FPS son experimentales: si notas aceleraciones, velocidad extra o fallos, vuelve a Original y repórtalo.", "Modes above 30 FPS are experimental: if you notice speed-ups, extra speed or glitches, go back to Original and report it.", "Os modos acima de 30 FPS são experimentais: se notar aceleração, velocidade extra ou falhas, volte para Original e relate o problema."),
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(Modifier.height(BottomNavSpace))
        }
    }
}

@Composable
private fun FpsScreenPanel(
    refreshRate: Float,
    mode: String,
    supports60: Boolean,
    supports120: Boolean,
    recommended: String,
    onAutoAdjust: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val hz = refreshRate.roundToInt()
    val active = when (mode) {
        "60" -> minOf(60, hz)
        "120" -> minOf(120, hz)
        "uncapped" -> hz
        else -> 30
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = scheme.surfaceContainerLow,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                tr("PANTALLA DETECTADA", "DETECTED SCREEN", "TELA DETECTADA"),
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "$hz",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurface,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "Hz",
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                Spacer(Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = scheme.surfaceContainerHighest,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Filled.Speed,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = scheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            tr("Jugando a $active FPS", "Playing at $active FPS", "Jogando a $active FPS"),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            FpsGauge(refreshRate = refreshRate)
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    tr("Ajusta el límite a lo que detectó tu pantalla.", "Adjust the limit to what your screen detected.", "Ajuste o limite ao que sua tela detectou."),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(12.dp))
                FilledTonalButton(onClick = onAutoAdjust, shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (mode == recommended) tr("Ya ajustado a $hz Hz", "Already set to $hz Hz", "Já ajustado a $hz Hz") else tr("Usar $hz Hz", "Use $hz Hz", "Usar $hz Hz"))
                }
            }
        }
    }
}

@Composable
private fun FpsGauge(refreshRate: Float) {
    val detected = refreshRate.roundToInt()
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FpsGaugeStep("30", "Hz", true, Modifier.weight(1f))
        FpsGaugeStep("60", "Hz", true, Modifier.weight(1f))
        FpsGaugeStep("120", "Hz", true, Modifier.weight(1f))
        FpsGaugeStep("$detected", tr("Tu pantalla", "Your screen", "Sua tela"), true, Modifier.weight(1f))
    }
}

@Composable
private fun FpsGaugeStep(label: String, caption: String, supported: Boolean, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (supported) scheme.primary.copy(alpha = 0.14f) else scheme.surfaceContainerHighest,
        modifier = modifier.height(58.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                label,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (supported) scheme.primary else scheme.onSurfaceVariant.copy(alpha = 0.5f),
            )
            Text(
                caption,
                style = MaterialTheme.typography.labelSmall,
                color = if (supported) scheme.onSurfaceVariant else scheme.onSurfaceVariant.copy(alpha = 0.5f),
            )
        }
    }
}

@Composable
private fun FpsModeCard(
    title: String,
    value: String,
    description: String,
    selected: Boolean,
    enabled: Boolean,
    badge: String?,
    onSelect: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val border = when {
        selected -> scheme.primary.copy(alpha = 0.7f)
        else -> scheme.outlineVariant.copy(alpha = 0.7f)
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) scheme.surfaceContainerHigh else scheme.surfaceContainerLow,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = enabled, onClick = onSelect)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (enabled) scheme.onSurface else scheme.onSurfaceVariant.copy(alpha = 0.6f),
                    )
                    Spacer(Modifier.width(8.dp))
                    if (badge != null) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = scheme.surfaceContainerHighest,
                        ) {
                            Text(
                                badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (enabled) scheme.onSurfaceVariant else scheme.onSurfaceVariant.copy(alpha = 0.6f),
                )
            }
            Spacer(Modifier.width(14.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (enabled) scheme.primary else scheme.onSurfaceVariant.copy(alpha = 0.5f),
            )
            Spacer(Modifier.width(10.dp))
            RadioButton(selected = selected, onClick = null, enabled = enabled)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LogsScreen(repo: GameStore, revision: Int, onSettings: () -> Unit, onShare: ((String) -> Unit)?) {
    var text by remember { mutableStateOf(tr("Cargando…", "Loading…", "Carregando…")) }
    var nonce by remember { mutableStateOf(0) }

    LaunchedEffect(revision, nonce) {
        text = withContext(Dispatchers.IO) { readLog(repo) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = reloadedTopBarColors(),
                title = { Text("Logs") },
                actions = {
                    IconButton(onClick = { nonce++ }) { Icon(Icons.Filled.Refresh, tr("Actualizar", "Refresh", "Atualizar")) }
                    if (onShare != null) {
                        IconButton(onClick = { onShare(text) }) { Icon(Icons.Filled.Share, tr("Compartir", "Share", "Compartilhar")) }
                    }
                    CircleIconButton(Icons.Filled.Settings, tr("Ajustes", "Settings", "Configurações"), onSettings)
                    Spacer(Modifier.width(6.dp))
                },
            )
        },
        contentWindowInsets = WindowInsets(0.dp),
    ) { padding ->
        androidx.compose.foundation.text.selection.SelectionContainer {
            Text(
                text,
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).padding(bottom = BottomNavSpace).verticalScroll(rememberScrollState()),
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AboutScreen(appVersion: String, logo: Painter?, onOpenUrl: (String) -> Unit, onBack: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Scaffold(
        topBar = {
            TopAppBar(
                colors = reloadedTopBarColors(),
                title = { Text(tr("Acerca de", "About", "Sobre"), modifier = Modifier.padding(start = 2.dp)) },
                navigationIcon = { ReloadedBackButton(onBack) },
            )
        },
        contentWindowInsets = WindowInsets(0.dp),
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = BottomNavSpace),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Spacer(Modifier.height(8.dp))

            AboutHeader(appVersion = appVersion, logo = logo)

            AboutSection(tr("EL JUEGO", "THE GAME", "O JOGO")) {
                AboutCard {
                    AboutTextRow(
                        tr(
                            "Pokémon Reloaded es un fangame hecho con Game Maker 8 en 2008, con más de una " +
                            "década de actualizaciones. Todo su contenido pertenece a sus autores.",
                            "Pokémon Reloaded is a fangame made with Game Maker 8 in 2008, with more than a " +
                            "decade of updates. All of its content belongs to its authors.",
                            "Pokémon Reloaded é um fangame feito com Game Maker 8 em 2008, com mais de uma " +
                            "década de atualizações. Todo o seu conteúdo pertence aos seus autores.",
                        ),
                    )
                }
            }

            AboutSection(tr("EL MOTOR", "THE ENGINE", "O MOTOR")) {
                AboutCard {
                    AboutPersonRow(
                        icon = Icons.Filled.Memory,
                        title = "OpenGMK",
                        subtitle = tr("Reimplementación nativa en Rust", "Native reimplementation in Rust", "Reimplementação nativa em Rust"),
                        detail = tr("Código abierto", "Open source", "Código aberto"),
                    )
                    AboutDivider()
                    AboutTextRow(
                        tr(
                            "En lugar de emular Windows, traduce los datos del Game Maker 8 a instrucciones " +
                            "nativas. Por eso el juego carga rápido y puede correr por encima de los 30 FPS.",
                            "Instead of emulating Windows, it translates Game Maker 8 data into native " +
                            "instructions. That's why the game loads fast and can run above 30 FPS.",
                            "Em vez de emular o Windows, ele traduz os dados do Game Maker 8 em instruções " +
                            "nativas. Por isso o jogo carrega rápido e pode rodar acima de 30 FPS.",
                        ),
                    )
                }
            }

            AboutSection(tr("ESTE LAUNCHER", "THIS LAUNCHER", "ESTE LAUNCHER")) {
                AboutCard {
                    AboutPersonRow(
                        icon = Icons.Filled.Favorite,
                        title = "Reloaded OpenGMK",
                        subtitle = tr("Launcher comunitario", "Community launcher", "Launcher da comunidade"),
                        detail = tr("Sin ánimo de lucro", "Non-profit", "Sem fins lucrativos"),
                    )
                    AboutDivider()
                    AboutTextRow(
                        tr(
                            "Interfaz, importación del juego, partidas, shaders y ajustes. " +
                            "Disponible para Android, Windows y Linux.",
                            "Interface, game import, saves, shaders and settings. " +
                            "Available for Android, Windows and Linux.",
                            "Interface, importação do jogo, partidas salvas, shaders e configurações. " +
                            "Disponível para Android, Windows e Linux.",
                        ),
                    )
                }
            }

            AboutSection(tr("CÓDIGO Y LICENCIAS", "CODE AND LICENSES", "CÓDIGO E LICENÇAS")) {
                AboutCard {
                    AboutLicenseRow(
                        icon = Icons.Filled.Brush,
                        title = tr("Tipografía", "Typography", "Tipografia"),
                        detail = "Google Sans Flex",
                        license = "SIL OFL",
                    )
                    AboutDivider()
                    AboutLicenseRow(
                        icon = Icons.Filled.Opacity,
                        title = "Liquid Glass",
                        detail = tr("Backdrop de Kyant0", "Backdrop by Kyant0", "Backdrop de Kyant0"),
                        license = "Apache 2.0",
                    )
                    AboutDivider()
                    AboutLicenseRow(
                        icon = Icons.Filled.CatchingPokemon,
                        title = "Pokémon",
                        detail = tr("Nintendo, Game Freak y Creatures", "Nintendo, Game Freak and Creatures", "Nintendo, Game Freak e Creatures"),
                        license = tr("Marcas de sus autores", "Trademarks of their owners", "Marcas registradas de seus autores"),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { onOpenUrl("https://github.com/Klisee/Reloaded-OpenGMK") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Filled.Article, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(7.dp))
                        Text(tr("Ver código", "View code", "Ver código"))
                    }
                    OutlinedButton(
                        onClick = { onOpenUrl("https://www.gnu.org/licenses/old-licenses/gpl-2.0.html") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Filled.Article, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(7.dp))
                        Text(tr("Licencia GPL", "GPL license", "Licença GPL"))
                    }
                }
                OutlinedButton(
                    onClick = { onOpenUrl("https://github.com/OpenGMK/OpenGMK") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Filled.Memory, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(tr("Ver el motor OpenGMK", "View the OpenGMK engine", "Ver o motor OpenGMK"))
                }
            }

            AboutSection(tr("VERSIÓN", "VERSION", "VERSÃO")) {
                AboutCard {
                    AboutVersionRow("Launcher", appVersion)
                    AboutDivider()
                    AboutVersionRow(tr("Plataforma", "Platform", "Plataforma"), platformLabel())
                    AboutDivider()
                    AboutVersionRow(tr("Motor", "Engine", "Motor"), "OpenGMK · Rust")
                }
            }

            HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.5f))
            Text(
                tr("Reloaded OpenGMK es un launcher no oficial para Pokemon Reloaded, no estamos afiliados a GameFreak, ni a Fer Productions", "Reloaded OpenGMK is an unofficial launcher for Pokemon Reloaded; we are not affiliated with GameFreak or Fer Productions", "Reloaded OpenGMK é um launcher não oficial para Pokemon Reloaded, não somos afiliados à GameFreak nem à Fer Productions"),
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun AboutHeader(appVersion: String, logo: Painter?) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = scheme.surfaceContainerLow,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = scheme.primaryContainer,
                modifier = Modifier.size(72.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (logo != null) {
                        Image(
                            painter = logo,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        Icon(
                            Icons.Filled.CatchingPokemon,
                            contentDescription = null,
                            tint = scheme.onPrimaryContainer,
                            modifier = Modifier.size(38.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Reloaded OpenGMK",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    tr("Launcher para Pokémon Reloaded", "Launcher for Pokémon Reloaded", "Launcher para Pokémon Reloaded"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AboutBadge("v$appVersion")
                    AboutBadge(platformLabel())
                    AboutBadge("Beta")
                }
            }
        }
    }
}

@Composable
private fun AboutBadge(text: String) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun AboutSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 4.dp),
        )
        content()
    }
}

@Composable
private fun AboutCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.fillMaxWidth().padding(4.dp), content = content)
    }
}

@Composable
private fun AboutDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 14.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
    )
}

@Composable
private fun AboutPersonRow(icon: ImageVector, title: String, subtitle: String, detail: String) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        Text(detail, style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
    }
}

@Composable
private fun AboutTextRow(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
    )
}

@Composable
private fun AboutLicenseRow(icon: ImageVector, title: String, detail: String, license: String) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = scheme.surfaceContainerHighest,
        ) {
            Text(
                license,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun AboutVersionRow(label: String, value: String) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant,
            fontFamily = FontFamily.Monospace,
        )
    }
}
