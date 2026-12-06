package com.pratamax.pxclone.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.pratamax.pxclone.BuildConfig
import com.pratamax.pxclone.data.AppRepository
import com.pratamax.pxclone.data.InstalledAppItem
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

private enum class AddAppFilter {
    USER,
    SYSTEM,
    ALL
}

@Composable
fun PxCloneApp(repository: AppRepository) {
    var route by remember { mutableStateOf(PxRoute.DASHBOARD) }
    var apps by remember { mutableStateOf<List<InstalledAppItem>>(emptyList()) }
    var isSplashVisible by remember { mutableStateOf(true) }
    var isLoadingApps by remember { mutableStateOf(true) }

    var dashboardSearch by remember { mutableStateOf("") }
    var addSearch by remember { mutableStateOf("") }
    var addFilter by remember { mutableStateOf(AddAppFilter.USER) }

    var selectedAppForBatch by remember { mutableStateOf<InstalledAppItem?>(null) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    val folders = remember { mutableStateListOf<String>() }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val loadedDeferred = async { repository.loadInstalledApps() }
        delay(450L)
        isSplashVisible = false
        apps = loadedDeferred.await()
        isLoadingApps = false
    }

    val clonedApps by remember(apps, dashboardSearch) {
        derivedStateOf {
            val q = dashboardSearch.trim().lowercase(Locale.getDefault())
            apps.filter { item ->
                item.isPxClone && (q.isEmpty() ||
                    item.label.lowercase(Locale.getDefault()).contains(q) ||
                    item.packageName.lowercase(Locale.getDefault()).contains(q))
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
                            isLoading = isLoadingApps,
                            folderCount = folders.size,
                            searchQuery = dashboardSearch,
                            onSearchChange = { dashboardSearch = it },
                            repository = repository,
                            onAddFolder = { showCreateFolderDialog = true },
                            onBoostClick = {
                                scope.launch { snackbarHostState.showSnackbar("Aplikasi klon aktif dihentikan") }
                            },
                            onAddCloneClick = { route = PxRoute.ADD_CLONE },
                            onSettingsClick = { route = PxRoute.SETTINGS },
                            onTileClick = { app ->
                                scope.launch { snackbarHostState.showSnackbar("Membuka ${app.label}...") }
                            }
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
                                scope.launch {
                                    snackbarHostState.showSnackbar("Pemilih berkas .apk siap di Fase 3")
                                }
                            },
                            onCloneClick = { selectedAppForBatch = it }
                        )

                        PxRoute.SETTINGS -> SettingsScreen(
                            onBack = { route = PxRoute.DASHBOARD },
                            onAction = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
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
                scope.launch {
                    snackbarHostState.showSnackbar(
                        "Siap menggandakan ${app.label} ($count klon) — Core Engine di Fase 3"
                    )
                }
            }
        )
    }

    if (showCreateFolderDialog) {
        CreateFolderDialog(
            onDismiss = { showCreateFolderDialog = false },
            onSave = { name ->
                folders.add(name)
                showCreateFolderDialog = false
                scope.launch { snackbarHostState.showSnackbar("Folder \"$name\" dibuat") }
            }
        )
    }
}

@Composable
private fun PxSplashScreen() {
    val infiniteTransition = rememberInfiniteTransition(label = "splash_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PxColors.Background)
            .padding(horizontal = 32.dp, vertical = 48.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .graphicsLayer {
                        scaleX = pulseScale
                        scaleY = pulseScale
                    }
                    .clip(RoundedCornerShape(22.dp))
                    .background(PxColors.Surface)
                    .border(1.dp, PxColors.Border, RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(56.dp)) {
                    val w = size.width
                    val h = size.height
                    val backBlade = Path().apply {
                        moveTo(w * 0.24f, h * 0.34f)
                        lineTo(w * 0.72f, h * 0.34f)
                        lineTo(w * 0.54f, h * 0.86f)
                        lineTo(w * 0.06f, h * 0.86f)
                        close()
                    }
                    val frontBlade = Path().apply {
                        moveTo(w * 0.44f, h * 0.14f)
                        lineTo(w * 0.92f, h * 0.14f)
                        lineTo(w * 0.74f, h * 0.66f)
                        lineTo(w * 0.26f, h * 0.66f)
                        close()
                    }
                    val accentSlash = Path().apply {
                        moveTo(w * 0.68f, h * 0.52f)
                        lineTo(w * 0.94f, h * 0.52f)
                        lineTo(w * 0.88f, h * 0.68f)
                        lineTo(w * 0.62f, h * 0.68f)
                        close()
                    }
                    drawPath(backBlade, color = Color(0xFF3F3F46))
                    drawPath(frontBlade, color = PxColors.Primary)
                    drawPath(accentSlash, color = PxColors.Accent)
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = "PX-CLONE",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = PxColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Manajer Klon Aplikasi Ringan & Cepat",
                style = MaterialTheme.typography.bodyMedium,
                color = PxColors.TextMuted
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LinearProgressIndicator(
                modifier = Modifier
                    .width(200.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = PxColors.Primary,
                trackColor = PxColors.SurfaceElevated,
                strokeCap = StrokeCap.Round
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Memuat daftar klon...",
                style = MaterialTheme.typography.labelMedium,
                color = PxColors.TextMuted
            )
            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = "v${BuildConfig.VERSION_NAME} • Open Source",
                fontSize = 11.sp,
                color = Color(0xFF52525B)
            )
        }
    }
}

@Composable
private fun DashboardScreen(
    clones: List<InstalledAppItem>,
    isLoading: Boolean,
    folderCount: Int,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    repository: AppRepository,
    onAddFolder: () -> Unit,
    onBoostClick: () -> Unit,
    onAddCloneClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onTileClick: (InstalledAppItem) -> Unit
) {
    val runningCount = remember(clones) { clones.count { it.isRunning } }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "PX-CLONE",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = PxColors.TextPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (runningCount > 0) PxColors.RunningGreen else PxColors.TextMuted)
                        )
                        Text(
                            text = "${clones.size} klon • $runningCount berjalan" +
                                if (folderCount > 0) " • $folderCount folder" else "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PxColors.TextSecondary
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircleIconAction(Icons.Rounded.EditNote, PxColors.TextSecondary, onAddCloneClick)
                    CircleIconAction(Icons.Rounded.CleaningServices, PxColors.TextSecondary, onBoostClick)
                    CircleIconAction(Icons.Rounded.CloudUpload, PxColors.TextSecondary, onSettingsClick)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    placeholder = { Text("Cari aplikasi klon...", color = PxColors.TextMuted) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = PxColors.TextMuted)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = null, tint = PxColors.TextMuted)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PxColors.Surface,
                        unfocusedContainerColor = PxColors.Surface,
                        focusedBorderColor = PxColors.Primary,
                        unfocusedBorderColor = PxColors.Border,
                        focusedTextColor = PxColors.TextPrimary,
                        unfocusedTextColor = PxColors.TextPrimary
                    )
                )

                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onAddFolder),
                    color = PxColors.Surface,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, PxColors.Border)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.CreateNewFolder,
                            contentDescription = "Buat Folder",
                            tint = PxColors.TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "SEMUA APLIKASI",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PxColors.TextMuted
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SmallPillTag("Urutan Bebas")
                    SmallPillTag("Folder: Semua")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (isLoading) {
                SkeletonGridPlaceholder(modifier = Modifier.weight(1f))
            } else if (clones.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(bottom = 96.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Belum ada aplikasi klon",
                            style = MaterialTheme.typography.titleMedium,
                            color = PxColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tekan tombol + di bawah untuk menggandakan aplikasi pertama.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PxColors.TextMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 110.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    itemsIndexed(
                        items = clones,
                        key = { _, item -> item.packageName }
                    ) { _, app ->
                        CloneGridTile(
                            cloneNumber = app.cloneNumber,
                            isRunning = app.isRunning,
                            app = app,
                            repository = repository,
                            onClick = { onTileClick(app) }
                        )
                    }
                }
            }
        }

        // Docked Bottom Navigation Bar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = Color(0xFF0A0A0A)
        ) {
            Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                HorizontalDivider(thickness = 1.dp, color = Color(0xFF1F1F1F))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .width(96.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onBoostClick)
                            .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box {
                            Icon(
                                imageVector = Icons.Rounded.StopCircle,
                                contentDescription = "Hentikan",
                                tint = PxColors.TextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            if (runningCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .align(Alignment.TopEnd)
                                        .clip(CircleShape)
                                        .background(PxColors.RunningGreen)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (runningCount > 0) "Hentikan ($runningCount)" else "Hentikan",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PxColors.TextSecondary
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .width(62.dp)
                            .height(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onAddCloneClick),
                        color = PxColors.Primary,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Tambah Klon",
                                tint = PxColors.OnPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .width(96.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onSettingsClick)
                            .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Setelan",
                            tint = PxColors.TextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Setelan",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PxColors.TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CloneGridTile(
    cloneNumber: Int,
    isRunning: Boolean,
    app: InstalledAppItem,
    repository: AppRepository,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tile_scale"
    )

    val iconBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = app.packageName) {
        value = repository.loadAppIcon(app.packageName)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.84f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(14.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        color = PxColors.Surface,
        shape = RoundedCornerShape(14.dp),
        border = if (isRunning) BorderStroke(1.dp, PxColors.RunningBorder) else null
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .align(Alignment.TopStart)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isRunning) PxColors.RunningGreen else PxColors.SurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = cloneNumber.toString(),
                    color = if (isRunning) Color.Black else PxColors.TextPrimary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = null,
                tint = PxColors.TextMuted,
                modifier = Modifier
                    .size(14.dp)
                    .align(Alignment.TopEnd)
            )

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (iconBitmap != null) {
                    Image(
                        bitmap = iconBitmap!!,
                        contentDescription = app.label,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(11.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(PxColors.SurfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Apps, contentDescription = null, tint = PxColors.TextMuted)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = app.label,
                    fontSize = 11.sp,
                    color = PxColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AddCloneScreen(
    apps: List<InstalledAppItem>,
    isLoading: Boolean,
    userCount: Int,
    systemCount: Int,
    allCount: Int,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    filter: AddAppFilter,
    onFilterChange: (AddAppFilter) -> Unit,
    repository: AppRepository,
    onBack: () -> Unit,
    onPickApkFile: () -> Unit,
    onCloneClick: (InstalledAppItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali", tint = PxColors.TextPrimary)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                Text("Tambah Klon Aplikasi", style = MaterialTheme.typography.headlineSmall, color = PxColors.TextPrimary)
                Text("$userCount aplikasi siap diklon", style = MaterialTheme.typography.labelMedium, color = PxColors.TextMuted)
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onPickApkFile),
            color = PxColors.Surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, PxColors.Border)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(PxColors.SurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = PxColors.TextPrimary)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Pasang dari Berkas APK", style = MaterialTheme.typography.titleMedium, color = PxColors.TextPrimary)
                    Text(
                        "Pilih file .apk dari penyimpanan atau folder Download",
                        style = MaterialTheme.typography.labelMedium,
                        color = PxColors.TextMuted
                    )
                }
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = PxColors.TextMuted)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            placeholder = { Text("Cari nama aplikasi atau nama paket...", color = PxColors.TextMuted) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = PxColors.TextMuted) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PxColors.Surface,
                unfocusedContainerColor = PxColors.Surface,
                focusedBorderColor = PxColors.Primary,
                unfocusedBorderColor = PxColors.Border,
                focusedTextColor = PxColors.TextPrimary,
                unfocusedTextColor = PxColors.TextPrimary
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Segmented Filter Bar
        Surface(
            color = PxColors.Surface,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SegmentedTabItem("Utama ($userCount)", filter == AddAppFilter.USER, Modifier.weight(1f)) {
                    onFilterChange(AddAppFilter.USER)
                }
                SegmentedTabItem("Sistem ($systemCount)", filter == AddAppFilter.SYSTEM, Modifier.weight(1f)) {
                    onFilterChange(AddAppFilter.SYSTEM)
                }
                SegmentedTabItem("Semua ($allCount)", filter == AddAppFilter.ALL, Modifier.weight(1f)) {
                    onFilterChange(AddAppFilter.ALL)
                }
            }
        }

        SectionLabel("APLIKASI TERINSTALL")

        Surface(
            color = PxColors.Surface,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            if (isLoading) {
                SkeletonAppListPlaceholder()
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(apps.size, key = { idx -> apps[idx].packageName }) { idx ->
                        val app = apps[idx]
                        InstallableAppRow(
                            app = app,
                            repository = repository,
                            onCloneClick = { onCloneClick(app) }
                        )
                        if (idx < apps.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                thickness = 1.dp,
                                color = Color(0xFF222222)
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
    }
}

@Composable
private fun SegmentedTabItem(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(32.dp)
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClick),
        color = if (selected) PxColors.Primary else Color.Transparent,
        shape = RoundedCornerShape(9.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) PxColors.OnPrimary else PxColors.TextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun InstallableAppRow(
    app: InstalledAppItem,
    repository: AppRepository,
    onCloneClick: () -> Unit
) {
    val iconBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = app.packageName) {
        value = repository.loadAppIcon(app.packageName)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
            if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap!!,
                    contentDescription = app.label,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PxColors.SurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Apps, contentDescription = null, tint = PxColors.TextMuted)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = PxColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.packageName,
                    fontSize = 11.sp,
                    color = PxColors.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onCloneClick,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PxColors.Primary,
                    contentColor = PxColors.OnPrimary
                )
            ) {
                Text("+ Klon", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
}

@Composable
private fun BatchCloneDialog(
    app: InstalledAppItem,
    repository: AppRepository,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var count by remember { mutableIntStateOf(1) }
    val iconBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = app.packageName) {
        value = repository.loadAppIcon(app.packageName)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = PxColors.Surface,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, PxColors.Border)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Duplikasi Aplikasi", style = MaterialTheme.typography.headlineSmall, color = PxColors.TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Masukkan jumlah salinan (tanpa batas)", style = MaterialTheme.typography.bodyMedium, color = PxColors.TextSecondary)

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    color = PxColors.Background,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (iconBitmap != null) {
                            Image(
                                bitmap = iconBitmap!!,
                                contentDescription = app.label,
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp))
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(app.label, style = MaterialTheme.typography.titleMedium, color = PxColors.TextPrimary)
                            Text(app.packageName, fontSize = 11.sp, color = PxColors.TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("Pilihan Cepat Jumlah Klon", style = MaterialTheme.typography.labelMedium, color = PxColors.TextSecondary)
                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1, 5, 10, 25).forEach { preset ->
                        AddFilterChip("$preset klon", count == preset) { count = preset }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    color = PxColors.SurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { if (count > 1) count-- }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Kurangi", tint = PxColors.TextPrimary)
                        }
                        Text("$count", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PxColors.TextPrimary)
                        IconButton(onClick = { count++ }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Tambah", tint = PxColors.TextPrimary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Batal", color = PxColors.TextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(count) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PxColors.Primary,
                            contentColor = PxColors.OnPrimary
                        )
                    ) {
                        Text("Gandakan ($count Klon)", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateFolderDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var folderName by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = PxColors.Surface,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, PxColors.Border)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Buat Folder", style = MaterialTheme.typography.headlineSmall, color = PxColors.TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Kelompokkan klon agar tampilan dashboard lebih rapi",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PxColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it },
                    placeholder = { Text("Nama folder...", color = PxColors.TextMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PxColors.Background,
                        unfocusedContainerColor = PxColors.Background,
                        focusedBorderColor = PxColors.Primary,
                        unfocusedBorderColor = PxColors.Border,
                        focusedTextColor = PxColors.TextPrimary,
                        unfocusedTextColor = PxColors.TextPrimary
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PxColors.SurfaceElevated)
                    ) {
                        Text("Batal", color = PxColors.TextPrimary)
                    }
                    Button(
                        onClick = { if (folderName.isNotBlank()) onSave(folderName.trim()) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PxColors.Primary,
                            contentColor = PxColors.OnPrimary
                        )
                    ) {
                        Text("Simpan", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    onBack: () -> Unit,
    onAction: (String) -> Unit
) {
    var hideRoot by remember { mutableStateOf(true) }
    var bgNotification by remember { mutableStateOf(false) }
    var keepAlive by remember { mutableStateOf(false) }
    var allowScreenshot by remember { mutableStateOf(false) }
    var infoDialogContent by remember { mutableStateOf<Pair<String, String>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali", tint = PxColors.TextPrimary)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                Text("Pengaturan Sistem", style = MaterialTheme.typography.headlineSmall, color = PxColors.TextPrimary)
                Text("Fitur Kompatibilitas, Cadangan & Privasi", style = MaterialTheme.typography.labelMedium, color = PxColors.TextMuted)
            }
        }

        Surface(
            color = PxColors.Surface,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFF222222)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Ketuk ikon (i) di tiap fitur untuk panduan detail & tips penggunaan.",
                fontSize = 11.sp,
                color = PxColors.TextSecondary,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
            )
        }

        SectionLabel("TAMPILAN & BAHASA")
        Surface(color = PxColors.Surface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column {
                SettingRowItem("Tema Tampilan", "AMOLED Hitam Pekat (#000000)", "Gelap", PxColors.Primary, PxColors.OnPrimary) {
                    onAction("Tema AMOLED Hitam Pekat aktif")
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFF222222))
                SettingRowItem("Bahasa Aplikasi", "Indonesia, English, atau China", "Indonesia", PxColors.SurfaceElevated, PxColors.TextPrimary) {
                    onAction("Bahasa Indonesia aktif")
                }
            }
        }

        SectionLabel("CADANGAN & PEMULIHAN DATA")
        Surface(color = PxColors.Surface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column {
                SettingRowItem("Cadangkan Semua Klon", "Simpan data klon, folder & memo (.pxclone)", "Cadangkan", PxColors.SurfaceElevated, PxColors.TextPrimary) {
                    onAction("Fitur ekspor .pxclone tersedia di Fase 4")
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFF222222))
                SettingRowItem("Pulihkan dari Cadangan", "Pulihkan data & susunan dari .pxclone", "Pulihkan", PxColors.SurfaceElevated, PxColors.TextPrimary) {
                    onAction("Fitur impor .pxclone tersedia di Fase 4")
                }
            }
        }

        SectionLabel("LAYANAN AKUN & GAME")
        Surface(color = PxColors.Surface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            SettingNavRowItem(
                title = "Layanan Google Play (GMS)",
                subtitle = "Untuk game & aplikasi butuh Login Google",
                onInfoClick = {
                    infoDialogContent = "Layanan Google Play (GMS)" to
                        "Diperlukan untuk aplikasi atau game yang memakai Login Google / Play Games."
                },
                onClick = { onAction("Pengaturan GMS akan aktif bersama Core Engine") }
            )
        }

        SectionLabel("KEAMANAN & ANTI-BLOKIR")
        Surface(color = PxColors.Surface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column {
                SettingToggleRowItem(
                    title = "Samarkan Root",
                    subtitle = "Cegah deteksi root pada bank & game",
                    checked = hideRoot,
                    onCheckedChange = { hideRoot = it },
                    onInfoClick = {
                        infoDialogContent = "Samarkan Root" to
                            "Menyembunyikan indikator root terhadap aplikasi perbankan, e-wallet, dan game."
                    }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFF222222))
                SettingNavRowItem(
                    title = "Brankas Rahasia",
                    subtitle = "Aplikasi tersembunyi & perlindungan privasi",
                    onInfoClick = null,
                    onClick = { onAction("Brankas Rahasia siap di Fase 4") }
                )
            }
        }

        SectionLabel("KINERJA, NOTIFIKASI & LAYAR")
        Surface(color = PxColors.Surface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column {
                SettingToggleRowItem(
                    title = "Notifikasi Latar Belakang",
                    subtitle = "Jaga mesin aktif agar chat lebih andal",
                    checked = bgNotification,
                    onCheckedChange = { bgNotification = it },
                    onInfoClick = {
                        infoDialogContent = "Notifikasi Latar Belakang" to
                            "Menjaga layanan PX-Clone tetap aktif di latar belakang agar pesan dari aplikasi klon masuk tepat waktu."
                    }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFF222222))
                SettingToggleRowItem(
                    title = "Mode Tetap Aktif (Background)",
                    subtitle = "Jaga klon terakhir agar tidak restart",
                    checked = keepAlive,
                    onCheckedChange = { keepAlive = it },
                    onInfoClick = {
                        infoDialogContent = "Mode Tetap Aktif" to
                            "Menjaga klon yang terakhir digunakan tetap tersimpan di memori agar tidak memuat ulang saat berpindah aplikasi."
                    }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFF222222))
                SettingToggleRowItem(
                    title = "Izinkan Tangkapan Layar",
                    subtitle = "Buka blokir screenshot di aplikasi klon",
                    checked = allowScreenshot,
                    onCheckedChange = { allowScreenshot = it },
                    onInfoClick = {
                        infoDialogContent = "Izinkan Tangkapan Layar" to
                            "Menghapus pembatasan FLAG_SECURE pada aplikasi klon sehingga tangkapan layar tetap diizinkan."
                    }
                )
            }
        }

        SectionLabel("INFORMASI & PEMELIHARAAN")
        Surface(color = PxColors.Surface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column {
                SettingRowItem("Periksa Pembaruan", "Versi saat ini: v${BuildConfig.VERSION_NAME} (GitHub)", "Periksa", PxColors.SurfaceElevated, PxColors.TextPrimary) {
                    onAction("Memeriksa rilis terbaru di github.com/pratamax00/px-clone")
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFF222222))
                SettingRowItem("Kembalikan ke Default", "Reset preferensi. Data klon tetap aman.", "Reset", PxColors.SurfaceElevated, PxColors.Accent) {
                    hideRoot = true
                    bgNotification = false
                    keepAlive = false
                    allowScreenshot = false
                    onAction("Pengaturan dikembalikan ke bawaan")
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "PX-Clone v${BuildConfig.VERSION_NAME} • MIT Open Source • pratamax00/px-clone",
            fontSize = 11.sp,
            color = Color(0xFF525252),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(32.dp))
    }

    infoDialogContent?.let { (title, body) ->
        Dialog(onDismissRequest = { infoDialogContent = null }) {
            Surface(
                color = PxColors.Surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, PxColors.Border)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = PxColors.TextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(body, style = MaterialTheme.typography.bodyMedium, color = PxColors.TextSecondary)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { infoDialogContent = null },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PxColors.Primary,
                            contentColor = PxColors.OnPrimary
                        )
                    ) {
                        Text("Mengerti", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRowItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onInfoClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = PxColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, fontSize = 11.sp, color = PxColors.TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        IconButton(onClick = onInfoClick, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Rounded.Info, contentDescription = "Info", tint = PxColors.TextMuted, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(4.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PxColors.OnPrimary,
                checkedTrackColor = PxColors.Primary,
                uncheckedThumbColor = PxColors.TextMuted,
                uncheckedTrackColor = PxColors.SurfaceElevated,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun SettingNavRowItem(
    title: String,
    subtitle: String,
    onInfoClick: (() -> Unit)?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = PxColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, fontSize = 11.sp, color = PxColors.TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (onInfoClick != null) {
            IconButton(onClick = onInfoClick, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Rounded.Info, contentDescription = "Info", tint = PxColors.TextMuted, modifier = Modifier.size(18.dp))
            }
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = PxColors.TextMuted)
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = PxColors.TextMuted,
        modifier = Modifier.padding(top = 14.dp, bottom = 8.dp, start = 4.dp)
    )
}

@Composable
private fun SettingRowItem(
    title: String,
    subtitle: String,
    badge: String,
    badgeBg: Color,
    badgeFg: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = PxColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = PxColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .width(88.dp)
                .height(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(badgeBg),
            contentAlignment = Alignment.Center
        ) {
            Text(badge, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = badgeFg)
        }
    }
}

@Composable
private fun CircleIconAction(
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        color = PxColors.Surface,
        shape = CircleShape,
        border = BorderStroke(1.dp, PxColors.Border)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
private fun SmallPillTag(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(PxColors.SurfaceElevated)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(text, fontSize = 11.sp, color = PxColors.TextSecondary)
    }
}

@Composable
private fun rememberSkeletonPulseAlpha(): Float {
    val transition = rememberInfiniteTransition(label = "skeleton_pulse")
    val alpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skeleton_alpha"
    )
    return alpha
}

@Composable
private fun SkeletonGridPlaceholder(modifier: Modifier = Modifier) {
    val pulseAlpha = rememberSkeletonPulseAlpha()
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        userScrollEnabled = false,
        modifier = modifier
    ) {
        items(8) {
            Surface(
                modifier = Modifier.fillMaxWidth().aspectRatio(0.84f),
                color = PxColors.Surface,
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .graphicsLayer { alpha = pulseAlpha }
                            .clip(RoundedCornerShape(11.dp))
                            .background(Color(0xFF242424))
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .width(48.dp)
                            .height(9.dp)
                            .graphicsLayer { alpha = pulseAlpha }
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color(0xFF1F1F1F))
                    )
                }
            }
        }
    }
}

@Composable
private fun SkeletonAppListPlaceholder() {
    val pulseAlpha = rememberSkeletonPulseAlpha()
    Column(modifier = Modifier.fillMaxSize()) {
        repeat(6) { idx ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .graphicsLayer { alpha = pulseAlpha }
                        .clip(RoundedCornerShape(11.dp))
                        .background(Color(0xFF242424))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .width(116.dp)
                            .height(12.dp)
                            .graphicsLayer { alpha = pulseAlpha }
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF262626))
                    )
                    Spacer(modifier = Modifier.height(7.dp))
                    Box(
                        modifier = Modifier
                            .width(164.dp)
                            .height(9.dp)
                            .graphicsLayer { alpha = pulseAlpha }
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color(0xFF1E1E1E))
                    )
                }
                Box(
                    modifier = Modifier
                        .width(62.dp)
                        .height(28.dp)
                        .graphicsLayer { alpha = pulseAlpha }
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF242424))
                )
            }
            if (idx < 5) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    thickness = 1.dp,
                    color = Color(0xFF222222)
                )
            }
        }
    }
}

@Composable
private fun AddFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, fontSize = 11.sp) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = PxColors.Primary,
            selectedLabelColor = PxColors.OnPrimary,
            containerColor = PxColors.SurfaceElevated,
            labelColor = PxColors.TextSecondary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = Color.Transparent,
            selectedBorderColor = Color.Transparent
        )
    )
}
