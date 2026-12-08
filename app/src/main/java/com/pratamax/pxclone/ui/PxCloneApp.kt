package com.pratamax.pxclone.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.pratamax.pxclone.BuildConfig
import com.pratamax.pxclone.core.engine.CloneStorageInfo
import com.pratamax.pxclone.core.engine.DiagnosticLogger
import com.pratamax.pxclone.core.engine.ShortcutHelper
import com.pratamax.pxclone.core.engine.VirtualCloneItem
import com.pratamax.pxclone.core.engine.VirtualContainerEngine
import com.pratamax.pxclone.core.security.BiometricLockHelper
import com.pratamax.pxclone.core.storage.CloneMeta
import com.pratamax.pxclone.core.storage.PxSettings
import com.pratamax.pxclone.core.storage.PxSnapshot
import com.pratamax.pxclone.core.storage.PxStore
import com.pratamax.pxclone.core.storage.VirtualDeviceIdentity
import com.pratamax.pxclone.core.updater.GitHubUpdater
import com.pratamax.pxclone.core.updater.ReleaseInfo
import com.pratamax.pxclone.data.AppRepository
import com.pratamax.pxclone.data.InstalledAppItem
import com.pratamax.pxclone.ui.components.PxSplashScreen
import com.pratamax.pxclone.ui.screens.ActiveClonesSheet
import com.pratamax.pxclone.ui.screens.AddAppFilter
import com.pratamax.pxclone.ui.screens.AddCloneScreen
import com.pratamax.pxclone.ui.screens.BatchCloneDialog
import com.pratamax.pxclone.ui.screens.CloneCreationOptions
import com.pratamax.pxclone.ui.screens.CloneMenuSheet
import com.pratamax.pxclone.ui.screens.CloneQuickActionDialog
import com.pratamax.pxclone.ui.screens.CreateFolderDialog
import com.pratamax.pxclone.ui.screens.DashboardScreen
import com.pratamax.pxclone.ui.screens.DashboardSortMode
import com.pratamax.pxclone.ui.screens.SettingsScreen
import com.pratamax.pxclone.ui.theme.PxCloneTheme
import com.pratamax.pxclone.ui.theme.PxColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
    virtualEngine: VirtualContainerEngine
) {
    val context = LocalContext.current
    var route by remember { mutableStateOf(PxRoute.DASHBOARD) }
    var hostApps by remember { mutableStateOf<List<InstalledAppItem>>(emptyList()) }
    var virtualClones by remember { mutableStateOf<List<VirtualCloneItem>>(emptyList()) }
    var snapshot by remember { mutableStateOf(store.load()) }
    var isSplashVisible by remember { mutableStateOf(true) }
    var isLoadingClones by remember { mutableStateOf(true) }
    var isLoadingHostApps by remember { mutableStateOf(false) }
    var hasLoadedHostApps by remember { mutableStateOf(false) }

    var dashboardSearch by remember { mutableStateOf("") }
    var selectedFolder by remember { mutableStateOf<String?>(null) }
    var sortMode by remember { mutableStateOf(DashboardSortMode.RUNNING) }
    var selectedKeys by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showBulkFolderPicker by remember { mutableStateOf(false) }
    var showActiveClonesSheet by remember { mutableStateOf(false) }
    var isVaultMode by remember { mutableStateOf(false) }
    var addSearch by remember { mutableStateOf("") }
    var addFilter by remember { mutableStateOf(AddAppFilter.USER) }

    var selectedAppForBatch by remember { mutableStateOf<InstalledAppItem?>(null) }
    var selectedExternalApkUri by remember { mutableStateOf<Uri?>(null) }
    var selectedCloneForMenu by remember { mutableStateOf<VirtualCloneItem?>(null) }
    var selectedCloneForQuickMenu by remember { mutableStateOf<VirtualCloneItem?>(null) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var cloningBannerText by remember { mutableStateOf<String?>(null) }

    var floatingUpdate by remember { mutableStateOf<ReleaseInfo?>(null) }
    var isDownloadingFloatingUpdate by remember { mutableStateOf(false) }
    var floatingDownloadProgress by remember { mutableFloatStateOf(0f) }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var updateStatusMessage by remember { mutableStateOf<String?>(null) }

    val gmsSupported = remember { virtualEngine.isGmsSupported() }
    var gmsComponents by remember { mutableStateOf<List<VirtualCloneItem>>(emptyList()) }
    var isGmsBusy by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun persistSnapshot(updated: PxSnapshot) {
        snapshot = updated
        store.save(updated)
        (context.applicationContext as? com.pratamax.pxclone.PxCloneApplication)
            ?.updateCachedSettings(updated.settings)
    }

    BackHandler(
        enabled = route != PxRoute.DASHBOARD ||
            selectedKeys.isNotEmpty() ||
            selectedFolder != null ||
            dashboardSearch.isNotEmpty()
    ) {
        when {
            selectedKeys.isNotEmpty() -> selectedKeys = emptySet()
            route != PxRoute.DASHBOARD -> route = PxRoute.DASHBOARD
            dashboardSearch.isNotEmpty() -> dashboardSearch = ""
            selectedFolder != null -> selectedFolder = null
        }
    }

    fun showToast(msg: String) {
        snackbarHostState.currentSnackbarData?.dismiss()
        scope.launch {
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
        }
    }

    fun refreshVirtualClones() {
        scope.launch {
            virtualClones = virtualEngine.listClones()
            gmsComponents = virtualEngine.listGmsComponents()
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshVirtualClones()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun runVirtualClone(app: InstalledAppItem, options: CloneCreationOptions, externalUri: Uri?) {
        val count = options.count.coerceAtLeast(1)
        scope.launch {
            cloningBannerText = "Menyiapkan 1/$count klon ${app.label}..."
            val result = if (externalUri != null) {
                virtualEngine.cloneFromApkUri(externalUri, count, options.enableGms) { cur, tot ->
                    cloningBannerText = "Menyiapkan $cur/$tot klon ${app.label}..."
                }
            } else {
                virtualEngine.cloneInstalledApp(app.packageName, count, options.enableGms) { cur, tot ->
                    cloningBannerText = "Menyiapkan $cur/$tot klon ${app.label}..."
                }
            }
            cloningBannerText = null
            result.onSuccess { createdUserIds ->
                val hasCustomMeta = options.customName.isNotBlank() ||
                    options.folder.isNotBlank() ||
                    options.colorTagHex.isNotBlank() ||
                    options.isPinned ||
                    options.isLocked ||
                    options.devicePreset != null ||
                    options.randomizeDevicePerClone

                if (hasCustomMeta && createdUserIds.isNotEmpty()) {
                    val newMetaMap = snapshot.cloneMeta.toMutableMap()
                    createdUserIds.forEachIndexed { idx, uid ->
                        val instanceKey = "${app.packageName}#$uid"
                        val resolvedName = when {
                            options.customName.isBlank() -> ""
                            createdUserIds.size == 1 -> options.customName
                            else -> "${options.customName} ${idx + 1}"
                        }
                        val resolvedIdentity = when {
                            options.randomizeDevicePerClone -> VirtualDeviceIdentity.random()
                            options.devicePreset != null -> VirtualDeviceIdentity.fromSpec(options.devicePreset)
                            else -> null
                        }
                        newMetaMap[instanceKey] = CloneMeta(
                            packageName = instanceKey,
                            customName = resolvedName,
                            folder = options.folder,
                            colorTagHex = options.colorTagHex,
                            isPinned = options.isPinned,
                            isLocked = options.isLocked,
                            deviceIdentity = resolvedIdentity
                        )
                    }
                    persistSnapshot(snapshot.copy(cloneMeta = newMetaMap))
                }

                virtualClones = virtualEngine.listClones()
                gmsComponents = virtualEngine.listGmsComponents()
                route = PxRoute.DASHBOARD
                showToast("Berhasil menambahkan ${createdUserIds.size} klon ${app.label}")
            }.onFailure { err ->
                DiagnosticLogger.log("VCLONE", err.message ?: "Gagal klon")
                showToast(err.message ?: "Gagal membuat klon virtual (cek Log Diagnostik)")
            }
        }
    }

    val pickExternalApkLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val inspected = virtualEngine.inspectExternalApk(uri)
            inspected.onSuccess { (item, validUri) ->
                selectedExternalApkUri = validUri
                selectedAppForBatch = item
            }.onFailure { err ->
                DiagnosticLogger.log("IMPORT_APK", err.message ?: "Gagal impor APK")
                showToast(err.message ?: "Gagal membaca berkas .apk")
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

    fun ensureHostAppsLoaded() {
        if (hasLoadedHostApps || isLoadingHostApps) return
        isLoadingHostApps = true
        scope.launch {
            hostApps = repository.loadInstalledApps()
            hasLoadedHostApps = true
            isLoadingHostApps = false
            DiagnosticLogger.log("APP", "Terdeteksi ${hostApps.size} aplikasi HP.")
        }
    }

    LaunchedEffect(Unit) {
        DiagnosticLogger.log("APP", "Memulai PX-Clone Virtual Container...")
        val clonesDeferred = async { virtualEngine.listClones() }
        val gmsDeferred = async { virtualEngine.listGmsComponents() }

        delay(280L)
        virtualClones = clonesDeferred.await()
        gmsComponents = gmsDeferred.await()
        isLoadingClones = false
        isSplashVisible = false
        DiagnosticLogger.log("APP", "Terdeteksi ${virtualClones.size} klon virtual.")

        // Silent background update check for in-app floating banner
        launch {
            updater.checkLatestRelease().onSuccess { release ->
                if (release.isNewerThanCurrent && release.apkDownloadUrl != null) {
                    floatingUpdate = release
                }
            }
        }
    }

    fun launchCloneWithLockCheck(item: VirtualCloneItem) {
        val meta = snapshot.cloneMeta[item.instanceKey]
        val displayName = meta?.customName?.ifBlank { item.label } ?: item.label
        val runLaunch = {
            val launched = virtualEngine.launchClone(item.packageName, item.userId)
            if (!launched) {
                showToast("Gagal menjalankan $displayName")
            } else {
                scope.launch {
                    delay(800L)
                    refreshVirtualClones()
                }
            }
        }

        val activity = context as? FragmentActivity
        if (meta?.isLocked == true && activity != null) {
            BiometricLockHelper.authenticate(
                activity = activity,
                title = "Buka $displayName",
                subtitle = "Verifikasi sidik jari atau PIN untuk membuka klon terkunci",
                onSuccess = { runLaunch() },
                onError = { err -> showToast(err) }
            )
        } else {
            runLaunch()
        }
    }

    val visibleClones by remember(virtualClones, dashboardSearch, selectedFolder, isVaultMode, snapshot, sortMode) {
        derivedStateOf {
            val q = dashboardSearch.trim().lowercase(Locale.getDefault())
            val filtered = virtualClones.filter { item ->
                val meta = snapshot.cloneMeta[item.instanceKey]
                val matchesVault = if (isVaultMode) meta?.isHiddenInVault == true else meta?.isHiddenInVault != true
                val matchesFolder = selectedFolder == null || meta?.folder == selectedFolder
                val displayName = meta?.customName?.ifBlank { item.label } ?: item.label
                val matchesQuery = q.isEmpty() ||
                    displayName.lowercase(Locale.getDefault()).contains(q) ||
                    item.packageName.lowercase(Locale.getDefault()).contains(q)
                matchesVault && matchesFolder && matchesQuery
            }
            when (sortMode) {
                DashboardSortMode.RUNNING -> filtered.sortedWith(
                    compareByDescending<VirtualCloneItem> { snapshot.cloneMeta[it.instanceKey]?.isPinned == true }
                        .thenByDescending { it.isRunning }
                        .thenBy { (snapshot.cloneMeta[it.instanceKey]?.customName?.ifBlank { it.label } ?: it.label).lowercase(Locale.getDefault()) }
                )
                DashboardSortMode.NAME -> filtered.sortedWith(
                    compareByDescending<VirtualCloneItem> { snapshot.cloneMeta[it.instanceKey]?.isPinned == true }
                        .thenBy { (snapshot.cloneMeta[it.instanceKey]?.customName?.ifBlank { it.label } ?: it.label).lowercase(Locale.getDefault()) }
                )
                DashboardSortMode.NUMBER -> filtered.sortedWith(
                    compareByDescending<VirtualCloneItem> { snapshot.cloneMeta[it.instanceKey]?.isPinned == true }
                        .thenBy { it.cloneNumber }
                        .thenBy { it.label.lowercase(Locale.getDefault()) }
                )
            }
        }
    }

    val userAppsCount by remember(hostApps) { derivedStateOf { hostApps.count { !it.isSystemApp } } }
    val systemAppsCount by remember(hostApps) { derivedStateOf { hostApps.count { it.isSystemApp } } }

    val filteredInstallableApps by remember(hostApps, addSearch, addFilter) {
        derivedStateOf {
            val q = addSearch.trim().lowercase(Locale.getDefault())
            hostApps.filter { item ->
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

    PxCloneTheme(
        themeMode = snapshot.settings.themeMode,
        languageCode = snapshot.settings.language
    ) {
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
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 112.dp)
                    ) { data ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = PxColors.SurfaceElevated,
                            border = BorderStroke(1.2.dp, PxColors.Border),
                            shadowElevation = 10.dp
                        ) {
                            Text(
                                text = data.visuals.message,
                                color = PxColors.TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)
                            )
                        }
                    }
                }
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
                            clones = visibleClones,
                            cloneMetaMap = snapshot.cloneMeta,
                            folders = snapshot.folders,
                            selectedFolder = selectedFolder,
                            onSelectFolder = { selectedFolder = it },
                            sortMode = sortMode,
                            onSortModeChange = { sortMode = it },
                            selectedKeys = selectedKeys,
                            onToggleSelectKey = { key ->
                                selectedKeys = if (selectedKeys.contains(key)) selectedKeys - key else selectedKeys + key
                            },
                            onClearSelection = { selectedKeys = emptySet() },
                            onBulkMoveFolder = { showBulkFolderPicker = true },
                            onBulkStop = {
                                val targets = virtualClones.filter { selectedKeys.contains(it.instanceKey) }
                                scope.launch {
                                    targets.forEach { virtualEngine.stopClone(it.packageName, it.userId) }
                                    selectedKeys = emptySet()
                                    refreshVirtualClones()
                                    showToast("${targets.size} klon dihentikan")
                                }
                            },
                            onBulkDelete = {
                                val targets = virtualClones.filter { selectedKeys.contains(it.instanceKey) }
                                scope.launch {
                                    targets.forEach { virtualEngine.removeClone(it.packageName, it.userId) }
                                    selectedKeys = emptySet()
                                    refreshVirtualClones()
                                    showToast("${targets.size} klon dihapus")
                                }
                            },
                            isLoading = isLoadingClones,
                            searchQuery = dashboardSearch,
                            onSearchChange = { dashboardSearch = it },
                            repository = repository,
                            onAddFolder = { showCreateFolderDialog = true },
                            onVaultToggle = {
                                if (isVaultMode) {
                                    isVaultMode = false
                                    showToast("Kembali ke Dashboard Utama")
                                } else {
                                    val activity = context as? FragmentActivity
                                    if (activity != null) {
                                        BiometricLockHelper.authenticate(
                                            activity = activity,
                                            title = "Brankas Rahasia",
                                            subtitle = "Verifikasi sidik jari atau PIN untuk membuka Brankas",
                                            onSuccess = {
                                                isVaultMode = true
                                                showToast("Menampilkan Brankas Rahasia")
                                            },
                                            onError = { err -> showToast(err) }
                                        )
                                    } else {
                                        isVaultMode = true
                                        showToast("Menampilkan Brankas Rahasia")
                                    }
                                }
                            },
                            isVaultMode = isVaultMode,
                            onStopActiveClick = {
                                val runningCount = virtualClones.count { it.isRunning }
                                if (runningCount == 0) {
                                    showToast("Tidak ada aplikasi klon yang berjalan")
                                } else {
                                    showActiveClonesSheet = true
                                }
                            },
                            onAddCloneClick = {
                                ensureHostAppsLoaded()
                                route = PxRoute.ADD_CLONE
                            },
                            onSettingsClick = { route = PxRoute.SETTINGS },
                            onTileClick = { item -> launchCloneWithLockCheck(item) },
                            onTileLongClick = { item -> selectedCloneForQuickMenu = item },
                            onTileMenuClick = { item -> selectedCloneForMenu = item },
                            floatingUpdate = floatingUpdate,
                            isDownloadingUpdate = isDownloadingFloatingUpdate,
                            downloadProgress = floatingDownloadProgress,
                            onDismissFloatingUpdate = { floatingUpdate = null },
                            onInstallFloatingUpdate = { release ->
                                val url = release.apkDownloadUrl ?: return@DashboardScreen
                                if (isDownloadingFloatingUpdate) return@DashboardScreen
                                isDownloadingFloatingUpdate = true
                                floatingDownloadProgress = 0f
                                scope.launch {
                                    val dl = updater.downloadApk(url) { p ->
                                        floatingDownloadProgress = p
                                    }
                                    isDownloadingFloatingUpdate = false
                                    dl.onSuccess { file ->
                                        floatingUpdate = null
                                        updater.launchApkInstaller(file)
                                    }.onFailure { err ->
                                        DiagnosticLogger.log("UPDATER", err.message ?: "Gagal unduh update")
                                        showToast(err.message ?: "Gagal mengunduh pembaruan")
                                    }
                                }
                            }
                        )

                        PxRoute.ADD_CLONE -> AddCloneScreen(
                            apps = filteredInstallableApps,
                            isLoading = isLoadingHostApps,
                            userCount = userAppsCount,
                            systemCount = systemAppsCount,
                            allCount = hostApps.size,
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
                            onCloneClick = { app ->
                                selectedExternalApkUri = null
                                selectedAppForBatch = app
                            }
                        )

                        PxRoute.SETTINGS -> SettingsScreen(
                            settings = snapshot.settings,
                            gmsSupported = gmsSupported,
                            gmsComponents = gmsComponents,
                            isCheckingUpdate = isCheckingUpdate,
                            updateStatusMessage = updateStatusMessage,
                            onCheckUpdate = {
                                if (isCheckingUpdate) return@SettingsScreen
                                scope.launch {
                                    isCheckingUpdate = true
                                    updateStatusMessage = "Memeriksa rilis terbaru di GitHub..."
                                    updater.checkLatestRelease()
                                        .onSuccess { release ->
                                            isCheckingUpdate = false
                                            if (release.isNewerThanCurrent && release.apkDownloadUrl != null) {
                                                floatingUpdate = release
                                                updateStatusMessage = "Versi baru ${release.tagName} tersedia!"
                                                showToast("Pembaruan ${release.tagName} tersedia")
                                                route = PxRoute.DASHBOARD
                                            } else {
                                                updateStatusMessage = "Sudah versi terbaru (v${BuildConfig.VERSION_NAME})"
                                                showToast("Sudah versi terbaru (v${BuildConfig.VERSION_NAME})")
                                            }
                                        }
                                        .onFailure { err ->
                                            isCheckingUpdate = false
                                            val msg = err.message ?: "Gagal memeriksa pembaruan"
                                            DiagnosticLogger.log("UPDATER", msg)
                                            updateStatusMessage = msg
                                            showToast(msg)
                                        }
                                }
                            },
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
            folders = snapshot.folders,
            gmsSupported = gmsSupported,
            defaultEnableGms = snapshot.settings.defaultGmsForNewClones,
            onDismiss = {
                selectedAppForBatch = null
                selectedExternalApkUri = null
            },
            onConfirm = { options ->
                val extUri = selectedExternalApkUri
                selectedAppForBatch = null
                selectedExternalApkUri = null
                runVirtualClone(app, options, extUri)
            }
        )
    }

    selectedCloneForMenu?.let { item ->
        val latestItem = virtualClones.find { it.instanceKey == item.instanceKey } ?: item
        val currentMeta = snapshot.cloneMeta[latestItem.instanceKey] ?: CloneMeta(packageName = latestItem.instanceKey)
        CloneMenuSheet(
            app = latestItem,
            meta = currentMeta,
            folders = snapshot.folders,
            repository = repository,
            gmsSupported = gmsSupported,
            isGmsBusy = isGmsBusy,
            onDismiss = { selectedCloneForMenu = null },
            onUpdateMeta = { updatedMeta ->
                val newMap = snapshot.cloneMeta.toMutableMap().apply {
                    put(latestItem.instanceKey, updatedMeta)
                }
                persistSnapshot(snapshot.copy(cloneMeta = newMap))
            },
            onCreateFolderAndMove = { folderName ->
                val updatedFolders = if (snapshot.folders.contains(folderName)) {
                    snapshot.folders
                } else {
                    snapshot.folders + folderName
                }
                val newMap = snapshot.cloneMeta.toMutableMap().apply {
                    put(latestItem.instanceKey, currentMeta.copy(folder = folderName))
                }
                persistSnapshot(snapshot.copy(folders = updatedFolders, cloneMeta = newMap))
                showToast("Folder \"$folderName\" dibuat & klon dipindahkan")
            },
            onPinShortcut = {
                val displayName = currentMeta.customName.ifBlank { latestItem.label }
                ShortcutHelper.pinCloneShortcut(
                    context = context,
                    packageName = latestItem.packageName,
                    userId = latestItem.userId,
                    displayName = displayName,
                    cloneNumber = latestItem.cloneNumber
                ).onSuccess {
                    showToast("Pintasan \"$displayName\" dikirim ke layar utama")
                }.onFailure { err ->
                    showToast(err.message ?: "Gagal membuat pintasan")
                }
            },
            onReclone = {
                scope.launch {
                    cloningBannerText = "Memperbarui ${latestItem.label} (#${latestItem.cloneNumber})..."
                    val res = virtualEngine.reclonePackage(latestItem.packageName, latestItem.userId)
                    cloningBannerText = null
                    res.onSuccess {
                        refreshVirtualClones()
                        showToast("${latestItem.label} (#${latestItem.cloneNumber}) berhasil diperbarui")
                    }.onFailure { err ->
                        showToast(err.message ?: "Gagal memperbarui klon")
                    }
                }
            },
            onLoadStorageInfo = {
                virtualEngine.getCloneStorageInfo(latestItem.packageName, latestItem.userId)
            },
            onClearCache = {
                scope.launch {
                    val freed = virtualEngine.clearCloneCache(latestItem.packageName, latestItem.userId)
                    showToast("Cache dibersihkan (${CloneStorageInfo.formatBytes(freed)} bebas)")
                }
            },
            onResetData = {
                scope.launch {
                    val res = virtualEngine.resetCloneData(latestItem.packageName, latestItem.userId)
                    refreshVirtualClones()
                    res.onSuccess {
                        showToast("Data ${latestItem.label} (#${latestItem.cloneNumber}) berhasil direset")
                    }.onFailure { err ->
                        showToast(err.message ?: "Gagal mereset data klon")
                    }
                }
            },
            onToggleCloneGms = { enable ->
                isGmsBusy = true
                scope.launch {
                    val res = virtualEngine.toggleGms(enable, latestItem.userId)
                    isGmsBusy = false
                    res.onSuccess { active ->
                        refreshVirtualClones()
                        showToast(
                            if (active) "GMS dipasang untuk ${latestItem.label} (#${latestItem.cloneNumber})"
                            else "GMS dimatikan untuk ${latestItem.label} (#${latestItem.cloneNumber})"
                        )
                    }.onFailure { err ->
                        DiagnosticLogger.log("GMS", err.message ?: "Gagal mengatur GMS")
                        showToast(err.message ?: "Gagal mengatur GMS")
                    }
                }
            },
            onClonePlusOne = {
                val hostItem = hostApps.find { it.packageName == latestItem.packageName }
                if (hostItem != null) {
                    runVirtualClone(
                        hostItem,
                        CloneCreationOptions(count = 1, enableGms = snapshot.settings.defaultGmsForNewClones),
                        null
                    )
                } else {
                    scope.launch {
                        virtualEngine.cloneInstalledApp(
                            latestItem.packageName,
                            1,
                            snapshot.settings.defaultGmsForNewClones
                        )
                        refreshVirtualClones()
                        showToast("Berhasil menambahkan +1 klon ${latestItem.label}")
                    }
                }
            },
            onBatchClone = {
                val hostItem = hostApps.find { it.packageName == item.packageName }
                    ?: InstalledAppItem(item.packageName, item.label, "1.0", "", 0f, false, false, false)
                selectedExternalApkUri = null
                selectedAppForBatch = hostItem
            },
            onStopClone = {
                scope.launch {
                    virtualEngine.stopClone(item.packageName, item.userId)
                    refreshVirtualClones()
                    showToast("${item.label} (#${item.cloneNumber}) dihentikan")
                }
            },
            onUninstall = {
                scope.launch {
                    virtualEngine.removeClone(item.packageName, item.userId)
                    refreshVirtualClones()
                    showToast("${item.label} (#${item.cloneNumber}) dihapus dari PX-Clone")
                }
            },
            onMessage = { showToast(it) }
        )
    }

    cloningBannerText?.let { msg ->
        Dialog(onDismissRequest = {}) {
            Surface(
                color = PxColors.Surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, PxColors.Border)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Menyiapkan Klon Virtual", style = MaterialTheme.typography.titleMedium, color = PxColors.TextPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(msg, style = MaterialTheme.typography.bodyMedium, color = PxColors.TextSecondary)
                    Spacer(modifier = Modifier.height(14.dp))
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(999.dp)),
                        color = PxColors.Primary,
                        trackColor = PxColors.SurfaceElevated,
                        strokeCap = StrokeCap.Round
                    )
                }
            }
        }
    }

    selectedCloneForQuickMenu?.let { item ->
        val currentMeta = snapshot.cloneMeta[item.instanceKey] ?: CloneMeta(packageName = item.instanceKey)
        val displayName = currentMeta.customName.ifBlank { item.label }
        CloneQuickActionDialog(
            app = item,
            displayName = displayName,
            isPinned = currentMeta.isPinned,
            onDismiss = { selectedCloneForQuickMenu = null },
            onLaunch = { launchCloneWithLockCheck(item) },
            onTogglePin = {
                val nextPinned = !currentMeta.isPinned
                val newMap = snapshot.cloneMeta.toMutableMap().apply {
                    put(item.instanceKey, currentMeta.copy(isPinned = nextPinned))
                }
                persistSnapshot(snapshot.copy(cloneMeta = newMap))
                showToast(if (nextPinned) "$displayName disematkan di atas" else "Sematan $displayName dilepas")
            },
            onStop = {
                scope.launch {
                    virtualEngine.stopClone(item.packageName, item.userId)
                    refreshVirtualClones()
                    showToast("$displayName (#${item.cloneNumber}) dihentikan")
                }
            },
            onClonePlusOne = {
                scope.launch {
                    virtualEngine.cloneInstalledApp(item.packageName, 1, snapshot.settings.defaultGmsForNewClones)
                    refreshVirtualClones()
                    showToast("Berhasil menambahkan +1 klon $displayName")
                }
            },
            onStartMultiSelect = {
                selectedKeys = selectedKeys + item.instanceKey
            },
            onDelete = {
                scope.launch {
                    virtualEngine.removeClone(item.packageName, item.userId)
                    refreshVirtualClones()
                    showToast("$displayName (#${item.cloneNumber}) dihapus")
                }
            }
        )
    }

    if (showActiveClonesSheet) {
        val runningClones = virtualClones.filter { it.isRunning }
        if (runningClones.isEmpty()) {
            showActiveClonesSheet = false
        } else {
            ActiveClonesSheet(
                runningClones = runningClones,
                cloneMetaMap = snapshot.cloneMeta,
                repository = repository,
                onDismiss = { showActiveClonesSheet = false },
                onStopSingle = { item ->
                    val name = snapshot.cloneMeta[item.instanceKey]?.customName?.ifBlank { item.label } ?: item.label
                    scope.launch {
                        virtualEngine.stopClone(item.packageName, item.userId)
                        refreshVirtualClones()
                        showToast("$name (#${item.cloneNumber}) dihentikan")
                    }
                },
                onStopAll = {
                    showActiveClonesSheet = false
                    scope.launch {
                        val stopped = virtualEngine.stopAllRunning(runningClones)
                        refreshVirtualClones()
                        showToast("$stopped aplikasi klon aktif dihentikan")
                    }
                }
            )
        }
    }

    if (showBulkFolderPicker) {
        Dialog(onDismissRequest = { showBulkFolderPicker = false }) {
            Surface(
                color = PxColors.Surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, PxColors.Border)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Pindahkan ${selectedKeys.size} klon ke folder",
                        style = MaterialTheme.typography.titleMedium,
                        color = PxColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    val allFolderChoices = listOf("") + snapshot.folders
                    allFolderChoices.forEach { folder ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    val newMap = snapshot.cloneMeta.toMutableMap()
                                    selectedKeys.forEach { key ->
                                        val existing = newMap[key] ?: CloneMeta(packageName = key)
                                        newMap[key] = existing.copy(folder = folder)
                                    }
                                    persistSnapshot(snapshot.copy(cloneMeta = newMap))
                                    val movedCount = selectedKeys.size
                                    selectedKeys = emptySet()
                                    showBulkFolderPicker = false
                                    showToast("$movedCount klon dipindahkan")
                                },
                            color = PxColors.SurfaceElevated,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = folder.ifBlank { "Tanpa Folder" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = PxColors.TextPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }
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
}
