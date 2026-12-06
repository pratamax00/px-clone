package com.pratamax.pxclone.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import com.pratamax.pxclone.core.engine.AppSystemActions
import com.pratamax.pxclone.core.engine.ClonePipelineState
import com.pratamax.pxclone.core.engine.DiagnosticLogger
import com.pratamax.pxclone.core.engine.StaticApkCloner
import com.pratamax.pxclone.core.storage.CloneMeta
import com.pratamax.pxclone.core.storage.PxSettings
import com.pratamax.pxclone.core.storage.PxSnapshot
import com.pratamax.pxclone.core.storage.PxStore
import com.pratamax.pxclone.core.updater.GitHubUpdater
import com.pratamax.pxclone.data.AppRepository
import com.pratamax.pxclone.data.InstalledAppItem
import com.pratamax.pxclone.ui.components.CloningProgressDialog
import com.pratamax.pxclone.ui.components.PxSplashScreen
import com.pratamax.pxclone.ui.screens.AddAppFilter
import com.pratamax.pxclone.ui.screens.AddCloneScreen
import com.pratamax.pxclone.ui.screens.BatchCloneDialog
import com.pratamax.pxclone.ui.screens.CloneMenuSheet
import com.pratamax.pxclone.ui.screens.CreateFolderDialog
import com.pratamax.pxclone.ui.screens.DashboardScreen
import com.pratamax.pxclone.ui.screens.SettingsScreen
import com.pratamax.pxclone.ui.theme.PxColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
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
    systemActions: AppSystemActions,
    cloner: StaticApkCloner
) {
    val context = LocalContext.current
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
    var activeCloneState by remember { mutableStateOf<ClonePipelineState?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun persistSnapshot(updated: PxSnapshot) {
        snapshot = updated
        store.save(updated)
    }

    fun showToast(msg: String) {
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    fun runCloneBatch(app: InstalledAppItem, count: Int) {
        scope.launch {
            val basePkg = app.packageName.substringBefore(".pxclone")
            val existingMax = apps
                .filter { it.packageName.startsWith("$basePkg.pxclone") }
                .maxOfOrNull { it.cloneNumber }
                ?: 0

            val builtFiles = mutableListOf<File>()
            for (i in 1..count) {
                val nextIndex = existingMax + i
                val targetPkg = "$basePkg.pxclone$nextIndex"
                val targetLabel = "${app.label} ($nextIndex)"

                val result = cloner.cloneSingleApk(
                    sourceApkFile = File(app.sourceApkPath),
                    originalPackage = app.packageName,
                    originalLabel = app.label,
                    newPackageName = targetPkg,
                    customLabel = targetLabel,
                    batchIndex = i,
                    batchTotal = count,
                    onProgress = { progressState ->
                        activeCloneState = progressState.copy(outputApkFiles = builtFiles.toList())
                    }
                )

                result.onSuccess { apkFile ->
                    builtFiles.add(apkFile)
                }.onFailure { err ->
                    DiagnosticLogger.log("CLONER", "Gagal klon $targetPkg: ${err.message}")
                    activeCloneState = ClonePipelineState(
                        stepIndex = 1,
                        progress = 0.5f,
                        statusText = "Gagal membuat klon",
                        targetPackage = targetPkg,
                        currentBatchIndex = i,
                        totalBatchCount = count,
                        errorMessage = err.message ?: "Terjadi kesalahan saat repack APK."
                    )
                    return@launch
                }
            }

            activeCloneState = ClonePipelineState(
                stepIndex = 3,
                progress = 1f,
                statusText = if (builtFiles.size == 1) "APK klon siap dipasang!" else "${builtFiles.size} APK klon siap dipasang!",
                targetPackage = "$basePkg.pxclone${existingMax + 1}",
                currentBatchIndex = count,
                totalBatchCount = count,
                outputApkFiles = builtFiles.toList()
            )
            if (builtFiles.size == 1) {
                cloner.installApk(builtFiles.first())
            }
        }
    }

    val pickExternalApkLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val imported = cloner.copyExternalApkToCache(uri)
            imported.onSuccess { item ->
                selectedAppForBatch = item
            }.onFailure { err ->
                DiagnosticLogger.log("IMPORT_APK", err.message ?: "Gagal impor APK")
                showToast(err.message ?: "Gagal membaca file .apk")
            }
        }
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val json = store.exportBackupJson(snapshot)
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Tidak dapat menulis berkas cadangan.")
                }.isSuccess
            }
            showToast(if (ok) "Cadangan .pxclone berhasil disimpan" else "Gagal menyimpan cadangan")
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val restored = withContext(Dispatchers.IO) {
                runCatching {
                    val raw = context.contentResolver.openInputStream(uri)
                        ?.bufferedReader()
                        ?.use { it.readText() }
                        ?: return@runCatching null
                    store.importBackupJson(raw)
                }.getOrNull()
            }
            if (restored != null) {
                snapshot = restored
                showToast("Cadangan berhasil dipulihkan (${restored.folders.size} folder)")
            } else {
                showToast("Berkas cadangan .pxclone tidak valid")
            }
        }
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
                            onPickApkFile = {
                                pickExternalApkLauncher.launch(
                                    arrayOf("application/vnd.android.package-archive", "*/*")
                                )
                            },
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
                                exportBackupLauncher.launch("px-clone-backup.pxclone")
                            },
                            onImportBackup = {
                                importBackupLauncher.launch(arrayOf("application/json", "*/*"))
                            },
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
                runCloneBatch(app, count)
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
            onClonePlusOne = { runCloneBatch(app, 1) },
            onBatchClone = { selectedAppForBatch = app },
            onOpenStorage = { systemActions.openAppStorageSettings(app.packageName) },
            onUninstall = { systemActions.requestUninstall(app.packageName) },
            onMessage = { showToast(it) }
        )
    }

    activeCloneState?.let { state ->
        CloningProgressDialog(
            state = state,
            onInstallApk = { apk -> cloner.installApk(apk) },
            onDismiss = {
                activeCloneState = null
                scope.launch { apps = repository.loadInstalledApps() }
            }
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
