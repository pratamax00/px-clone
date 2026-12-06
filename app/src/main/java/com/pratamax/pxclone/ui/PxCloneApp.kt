package com.pratamax.pxclone.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.pratamax.pxclone.core.engine.AppSystemActions
import com.pratamax.pxclone.core.engine.DiagnosticLogger
import com.pratamax.pxclone.core.storage.CloneMeta
import com.pratamax.pxclone.core.storage.PxSettings
import com.pratamax.pxclone.core.storage.PxStore
import com.pratamax.pxclone.core.updater.GitHubUpdater
import com.pratamax.pxclone.data.AppRepository
import com.pratamax.pxclone.data.InstalledAppItem
import com.pratamax.pxclone.ui.components.PxSplashScreen
import com.pratamax.pxclone.ui.screens.AddAppFilter
import com.pratamax.pxclone.ui.screens.AddCloneScreen
import com.pratamax.pxclone.ui.screens.BatchCloneDialog
import com.pratamax.pxclone.ui.screens.CloneMenuSheet
import com.pratamax.pxclone.ui.screens.CreateFolderDialog
import com.pratamax.pxclone.ui.screens.DashboardScreen
import com.pratamax.pxclone.ui.screens.SettingsScreen
import com.pratamax.pxclone.ui.theme.PxColors
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

private enum class PxRoute {
    DASHBOARD,
    ADD_CLONE,
    SETTINGS
}

@Composable
fun PxCloneApp(
    repository: AppRepository,
    store: PxStore,
    updater: GitHubUpdater,
    systemActions: AppSystemActions
) {
    var route by remember { mutableStateOf(PxRoute.DASHBOARD) }
    var apps by remember { mutableStateOf<List<InstalledAppItem>>(emptyList()) }
    var snapshot by remember { mutableStateOf(store.load()) }
    var isSplashVisible by remember { mutableStateOf(true) }
    var isLoadingApps by remember { mutableStateOf(true) }

    var dashboardSearch by remember { mutableStateOf("") }
    var selectedFolder by remember { mutableStateOf<String?>(null) }
    var addSearch by remember { mutableStateOf("") }
    var addFilter by remember { mutableStateOf(AddAppFilter.USER) }

    var selectedAppForBatch by remember { mutableStateOf<InstalledAppItem?>(null) }
    var selectedCloneForMenu by remember { mutableStateOf<InstalledAppItem?>(null) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun persistSnapshot(updated: com.pratamax.pxclone.core.storage.PxSnapshot) {
        snapshot = updated
        store.save(updated)
    }

    fun showToast(msg: String) {
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    LaunchedEffect(Unit) {
        DiagnosticLogger.log("APP", "Memulai PX-Clone & memindai paket...")
        val loadedDeferred = async { repository.loadInstalledApps() }
        delay(420L)
        isSplashVisible = false
        apps = loadedDeferred.await()
        isLoadingApps = false
        DiagnosticLogger.log("APP", "Selesai memindai ${apps.size} aplikasi.")
    }

    val clonedApps by remember(apps, dashboardSearch, selectedFolder, snapshot) {
        derivedStateOf {
            val q = dashboardSearch.trim().lowercase(Locale.getDefault())
            apps.filter { item ->
                val meta = snapshot.cloneMeta[item.packageName]
                val notHidden = meta?.isHiddenInVault != true
                val matchesFolder = selectedFolder == null || meta?.folder == selectedFolder
                val displayName = meta?.customName?.ifBlank { item.label } ?: item.label
                val matchesQuery = q.isEmpty() ||
                    displayName.lowercase(Locale.getDefault()).contains(q) ||
                    item.packageName.lowercase(Locale.getDefault()).contains(q)
                item.isPxClone && notHidden && matchesFolder && matchesQuery
            }
        }
    }

    val userAppsCount by remember(apps) { derivedStateOf { apps.count { !it.isSystemApp } } }
    val systemAppsCount by remember(apps) { derivedStateOf { apps.count { it.isSystemApp } } }

    val filteredInstallableApps by remember(apps, addSearch, addFilter) {
        derivedStateOf {
            val q = addSearch.trim().lowercase(Locale.getDefault())
            apps.filter { item ->
                val matchesFilter = when (addFilter) {
                    AddAppFilter.USER -> !item.isSystemApp
                    AddAppFilter.SYSTEM -> item.isSystemApp
                    AddAppFilter.ALL -> true
                }
                val matchesQuery = q.isEmpty() ||
                    item.label.lowercase(Locale.getDefault()).contains(q) ||
                    item.packageName.lowercase(Locale.getDefault()).contains(q)
                matchesFilter && matchesQuery
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PxColors.Background)
    ) {
        AnimatedVisibility(
            visible = !isSplashVisible,
            enter = fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                scaleIn(
                    initialScale = 0.985f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ),
            exit = fadeOut()
        ) {
            Scaffold(
                containerColor = PxColors.Background,
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { innerPadding ->
                AnimatedContent(
                    targetState = route,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    transitionSpec = {
                        val forward = targetState != PxRoute.DASHBOARD
                        (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                            slideInHorizontally(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                initialOffsetX = { if (forward) it / 8 else -it / 8 }
                            )) togetherWith
                            (fadeOut(spring(stiffness = Spring.StiffnessMedium)) +
                                slideOutHorizontally(
                                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                                    targetOffsetX = { if (forward) -it / 12 else it / 12 }
                                ))
                    },
                    label = "px_route_transition"
                ) { currentRoute ->
                    when (currentRoute) {
                        PxRoute.DASHBOARD -> DashboardScreen(
                            clones = clonedApps,
                            cloneMetaMap = snapshot.cloneMeta,
                            folders = snapshot.folders,
                            selectedFolder = selectedFolder,
                            onSelectFolder = { selectedFolder = it },
                            isLoading = isLoadingApps,
                            searchQuery = dashboardSearch,
                            onSearchChange = { dashboardSearch = it },
                            repository = repository,
                            onAddFolder = { showCreateFolderDialog = true },
                            onStopActiveClick = { showToast("Aplikasi klon aktif dihentikan") },
                            onAddCloneClick = { route = PxRoute.ADD_CLONE },
                            onSettingsClick = { route = PxRoute.SETTINGS },
                            onTileClick = { app ->
                                if (!systemActions.launchApp(app.packageName)) {
                                    showToast("Tidak dapat membuka ${app.label}")
                                }
                            },
                            onTileMenuClick = { app -> selectedCloneForMenu = app }
                        )

                        PxRoute.ADD_CLONE -> AddCloneScreen(
                            apps = filteredInstallableApps,
                            isLoading = isLoadingApps,
                            userCount = userAppsCount,
                            systemCount = systemAppsCount,
                            allCount = apps.size,
                            searchQuery = addSearch,
                            onSearchChange = { addSearch = it },
                            filter = addFilter,
                            onFilterChange = { addFilter = it },
                            repository = repository,
                            onBack = { route = PxRoute.DASHBOARD },
                            onPickApkFile = { showToast("Pemilih berkas .apk siap di Tahap 3B") },
                            onCloneClick = { selectedAppForBatch = it }
                        )

                        PxRoute.SETTINGS -> SettingsScreen(
                            settings = snapshot.settings,
                            updater = updater,
                            onUpdateSettings = { newSettings ->
                                persistSnapshot(snapshot.copy(settings = newSettings))
                            },
                            onResetSettings = {
                                persistSnapshot(snapshot.copy(settings = PxSettings()))
                                showToast("Pengaturan dikembalikan ke bawaan")
                            },
                            onExportBackup = {
                                val json = store.exportBackupJson(snapshot)
                                DiagnosticLogger.log("BACKUP", "Snapshot v${snapshot.schemaVersion} diekspor (${json.length} byte)")
                                showToast("Backup .pxclone siap (${snapshot.folders.size} folder)")
                            },
                            onImportBackup = { showToast("Pemilih berkas .pxclone tersedia di Tahap 3B") },
                            onBack = { route = PxRoute.DASHBOARD },
                            onAction = { showToast(it) }
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isSplashVisible,
            enter = fadeIn(),
            exit = fadeOut(animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing))
        ) {
            PxSplashScreen()
        }
    }

    selectedAppForBatch?.let { app ->
        BatchCloneDialog(
            app = app,
            repository = repository,
            onDismiss = { selectedAppForBatch = null },
            onConfirm = { count ->
                selectedAppForBatch = null
                DiagnosticLogger.log("CLONE", "Antrean $count klon untuk ${app.packageName}")
                showToast("Antrean $count klon ${app.label} siap (Engine di Tahap 3B)")
            }
        )
    }

    selectedCloneForMenu?.let { app ->
        val currentMeta = snapshot.cloneMeta[app.packageName] ?: CloneMeta(packageName = app.packageName)
        CloneMenuSheet(
            app = app,
            meta = currentMeta,
            folders = snapshot.folders,
            onDismiss = { selectedCloneForMenu = null },
            onUpdateMeta = { updatedMeta ->
                val newMap = snapshot.cloneMeta.toMutableMap().apply {
                    put(app.packageName, updatedMeta)
                }
                persistSnapshot(snapshot.copy(cloneMeta = newMap))
            },
            onClonePlusOne = { showToast("Duplikasi cepat +1 untuk ${app.label} (Tahap 3B)") },
            onBatchClone = { selectedAppForBatch = app },
            onOpenStorage = { systemActions.openAppStorageSettings(app.packageName) },
            onUninstall = { systemActions.requestUninstall(app.packageName) },
            onMessage = { showToast(it) }
        )
    }

    if (showCreateFolderDialog) {
        CreateFolderDialog(
            onDismiss = { showCreateFolderDialog = false },
            onSave = { name ->
                if (!snapshot.folders.contains(name)) {
                    persistSnapshot(snapshot.copy(folders = snapshot.folders + name))
                }
                showCreateFolderDialog = false
                showToast("Folder \"$name\" dibuat")
            }
        )
    }
}
