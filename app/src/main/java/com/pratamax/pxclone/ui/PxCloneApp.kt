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
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxclone.BuildConfig
import com.pratamax.pxclone.data.AppRepository
import com.pratamax.pxclone.data.InstalledAppItem
import com.pratamax.pxclone.ui.theme.PxColors
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

private enum class PxTab(val label: String) {
    APPS("Apps"),
    CLONES("Clones"),
    SETTINGS("Settings")
}

private enum class AppFilter(val label: String) {
    USER("User"),
    ALL("All"),
    SINGLE_APK("Single APK")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PxCloneApp(
    repository: AppRepository
) {
    var selectedTab by remember { mutableStateOf(PxTab.APPS) }
    var apps by remember { mutableStateOf<List<InstalledAppItem>>(emptyList()) }
    var isSplashVisible by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(AppFilter.USER) }
    var selectedAppForClone by remember { mutableStateOf<InstalledAppItem?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val loadedDeferred = async { repository.loadInstalledApps() }
        delay(650L)
        apps = loadedDeferred.await()
        isSplashVisible = false
    }

    val filteredApps by remember(apps, searchQuery, filter) {
        derivedStateOf {
            val q = searchQuery.trim().lowercase(Locale.getDefault())
            apps.filter { item ->
                val matchesFilter = when (filter) {
                    AppFilter.USER -> !item.isSystemApp
                    AppFilter.ALL -> true
                    AppFilter.SINGLE_APK -> !item.isSystemApp && !item.hasSplitApks
                }
                val matchesQuery = q.isEmpty() ||
                    item.label.lowercase(Locale.getDefault()).contains(q) ||
                    item.packageName.lowercase(Locale.getDefault()).contains(q)
                matchesFilter && matchesQuery
            }
        }
    }

    val clonedApps by remember(apps) {
        derivedStateOf { apps.filter { it.isPxClone } }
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
                    initialScale = 0.98f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ),
            exit = fadeOut()
        ) {
            Scaffold(
                containerColor = PxColors.Background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    PxTopHeader(appCount = filteredApps.size)
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = PxColors.Surface,
                        tonalElevation = 0.dp
                    ) {
                        PxTab.entries.forEach { tab ->
                            val selected = tab == selectedTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = when (tab) {
                                            PxTab.APPS -> Icons.Rounded.Apps
                                            PxTab.CLONES -> Icons.Rounded.Layers
                                            PxTab.SETTINGS -> Icons.Rounded.Settings
                                        },
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PxColors.Secondary,
                                    selectedTextColor = PxColors.TextPrimary,
                                    indicatorColor = PxColors.Primary.copy(alpha = 0.2f),
                                    unselectedIconColor = PxColors.TextMuted,
                                    unselectedTextColor = PxColors.TextMuted
                                )
                            )
                        }
                    }
                }
            ) { innerPadding ->
                AnimatedContent(
                    targetState = selectedTab,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    transitionSpec = {
                        (fadeIn(
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                        ) + slideInVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            initialOffsetY = { it / 24 }
                        )) togetherWith fadeOut(
                            animationSpec = spring(stiffness = Spring.StiffnessMedium)
                        )
                    },
                    label = "px_tab_transition"
                ) { tab ->
                    when (tab) {
                        PxTab.APPS -> InstalledAppsScreen(
                            apps = filteredApps,
                            isLoading = false,
                            searchQuery = searchQuery,
                            onSearchChange = { searchQuery = it },
                            filter = filter,
                            onFilterChange = { filter = it },
                            repository = repository,
                            onAppClick = { selectedAppForClone = it }
                        )

                        PxTab.CLONES -> ClonedAppsScreen(
                            clones = clonedApps,
                            repository = repository,
                            onCloneClick = { selectedAppForClone = it }
                        )

                        PxTab.SETTINGS -> SettingsScreen()
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isSplashVisible,
            enter = fadeIn(),
            exit = fadeOut(animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing))
        ) {
            PxSplashScreen()
        }
    }

    selectedAppForClone?.let { app ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedAppForClone = null },
            sheetState = sheetState,
            containerColor = PxColors.Surface,
            contentColor = PxColors.TextPrimary
        ) {
            CloneConfigSheet(
                app = app,
                onStartClone = { customName, suffix ->
                    selectedAppForClone = null
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            "Config ready: $customName (${app.packageName}.$suffix) — Core Engine coming in Phase 3"
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun PxSplashScreen() {
    val infiniteTransition = rememberInfiniteTransition(label = "splash_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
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
                    .size(144.dp)
                    .graphicsLayer {
                        scaleX = pulseScale
                        scaleY = pulseScale
                    }
                    .clip(CircleShape)
                    .background(Color(0xFF131A2E))
                    .border(1.dp, PxColors.Border, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(106.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF182038))
                        .border(1.dp, Color(0xFF313B66), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.size(64.dp)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .align(Alignment.TopStart)
                                .clip(RoundedCornerShape(13.dp))
                                .background(PxColors.Primary)
                        )
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .align(Alignment.BottomEnd)
                                .alpha(0.92f)
                                .clip(RoundedCornerShape(13.dp))
                                .background(PxColors.Secondary)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "PX-Clone",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = PxColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Lightweight Standalone App Cloner",
                style = MaterialTheme.typography.bodyMedium,
                color = PxColors.TextSecondary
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
                    .width(210.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = PxColors.Secondary,
                trackColor = PxColors.SurfaceElevated,
                strokeCap = StrokeCap.Round
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Scanning installed packages...",
                style = MaterialTheme.typography.labelMedium,
                color = PxColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "v${BuildConfig.VERSION_NAME}  •  Open Source",
                fontSize = 11.sp,
                color = PxColors.TextMuted
            )
        }
    }
}

@Composable
private fun PxTopHeader(
    appCount: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "PX-Clone",
                style = MaterialTheme.typography.headlineSmall,
                color = PxColors.TextPrimary
            )
            Text(
                text = "$appCount apps ready • Static Engine",
                style = MaterialTheme.typography.labelMedium,
                color = PxColors.TextSecondary
            )
        }
    }
}

@Composable
private fun InstalledAppsScreen(
    apps: List<InstalledAppItem>,
    isLoading: Boolean,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    filter: AppFilter,
    onFilterChange: (AppFilter) -> Unit,
    repository: AppRepository,
    onAppClick: (InstalledAppItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            placeholder = { Text("Search apps or package name...", color = PxColors.TextMuted) },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = PxColors.TextSecondary)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = PxColors.TextSecondary)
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

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            AppFilter.entries.forEach { item ->
                val selected = item == filter
                FilterChip(
                    selected = selected,
                    onClick = { onFilterChange(item) },
                    label = { Text(item.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PxColors.Primary.copy(alpha = 0.22f),
                        selectedLabelColor = PxColors.TextPrimary,
                        containerColor = PxColors.Surface,
                        labelColor = PxColors.TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = PxColors.Border,
                        selectedBorderColor = PxColors.Primary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PxColors.Primary)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = apps,
                    key = { it.packageName },
                    contentType = { "app_card" }
                ) { app ->
                    AppItemCard(
                        app = app,
                        repository = repository,
                        onClick = { onAppClick(app) },
                        modifier = Modifier.animateItem(
                            placementSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun AppItemCard(
    app: InstalledAppItem,
    repository: AppRepository,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.975f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "card_press_scale"
    )

    val iconBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = app.packageName) {
        value = repository.loadAppIcon(app.packageName)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        color = PxColors.Surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, PxColors.Border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(PxColors.SurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                if (iconBitmap != null) {
                    Image(
                        bitmap = iconBitmap!!,
                        contentDescription = app.label,
                        modifier = Modifier.size(42.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = null,
                        tint = PxColors.TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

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
                    style = MaterialTheme.typography.labelMedium,
                    color = PxColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MetaPill(text = "v${app.versionName}")
                    MetaPill(text = String.format(Locale.US, "%.1f MB", app.apkSizeMb))
                    if (app.hasSplitApks) {
                        MetaPill(text = "Split", tint = PxColors.Warning)
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(PxColors.Primary.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Clone",
                    tint = PxColors.Secondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun MetaPill(
    text: String,
    tint: Color = PxColors.TextSecondary
) {
    Text(
        text = text,
        fontSize = 11.sp,
        color = tint,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(PxColors.SurfaceElevated)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

@Composable
private fun ClonedAppsScreen(
    clones: List<InstalledAppItem>,
    repository: AppRepository,
    onCloneClick: (InstalledAppItem) -> Unit
) {
    if (clones.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(PxColors.Primary.copy(alpha = 0.25f), PxColors.Secondary.copy(alpha = 0.2f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Layers,
                        contentDescription = null,
                        tint = PxColors.Secondary,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No Cloned Apps Yet",
                    style = MaterialTheme.typography.titleMedium,
                    color = PxColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Select any app from the Apps tab to configure your first standalone clone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PxColors.TextSecondary
                )
            }
        }
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(clones, key = { it.packageName }) { app ->
                AppItemCard(app = app, repository = repository, onClick = { onCloneClick(app) })
            }
        }
    }
}

@Composable
private fun SettingsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingCard(
            title = "Cloning Engine",
            subtitle = "Static APK Repackager (Phase 3 — Manifest Patch + v2/v3 Signer)"
        )
        SettingCard(
            title = "Local Signing Keystore",
            subtitle = "RSA-2048 • APK Signature Scheme v2/v3"
        )
        SettingCard(
            title = "Build Version",
            subtitle = "PX-Clone ${BuildConfig.VERSION_NAME} (Open Source • MIT)"
        )
    }
}

@Composable
private fun SettingCard(title: String, subtitle: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = PxColors.Surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, PxColors.Border)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = PxColors.TextPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = PxColors.TextSecondary)
        }
    }
}

@Composable
private fun CloneConfigSheet(
    app: InstalledAppItem,
    onStartClone: (customName: String, suffix: String) -> Unit
) {
    var customName by remember(app) { mutableStateOf("${app.label} Clone") }
    var cloneIndex by remember(app) { mutableIntStateOf(1) }
    val suffix = "pxclone$cloneIndex"

    val badgeColors = listOf(
        PxColors.Primary,
        PxColors.Secondary,
        PxColors.Success,
        PxColors.Warning,
        Color(0xFFF43F5E)
    )
    var selectedColorIdx by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp)
    ) {
        Text(
            text = "Configure Clone",
            style = MaterialTheme.typography.headlineSmall,
            color = PxColors.TextPrimary
        )
        Text(
            text = "${app.packageName}.$suffix",
            style = MaterialTheme.typography.labelMedium,
            color = PxColors.Secondary
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = customName,
            onValueChange = { customName = it },
            label = { Text("App Display Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PxColors.Primary,
                unfocusedBorderColor = PxColors.Border,
                focusedTextColor = PxColors.TextPrimary,
                unfocusedTextColor = PxColors.TextPrimary
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("Clone Number", style = MaterialTheme.typography.labelMedium, color = PxColors.TextSecondary)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (1..5).forEach { num ->
                FilterChip(
                    selected = cloneIndex == num,
                    onClick = { cloneIndex = num },
                    label = { Text("#$num") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PxColors.Primary.copy(alpha = 0.25f),
                        selectedLabelColor = PxColors.TextPrimary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text("Icon Badge Accent", style = MaterialTheme.typography.labelMedium, color = PxColors.TextSecondary)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            badgeColors.forEachIndexed { idx, color ->
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (idx == selectedColorIdx) 2.5.dp else 0.dp,
                            color = if (idx == selectedColorIdx) Color.White else Color.Transparent,
                            shape = CircleShape
                        )
                        .clickable { selectedColorIdx = idx }
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = { onStartClone(customName.trim().ifEmpty { app.label }, suffix) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PxColors.Primary)
        ) {
            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Clone App", fontWeight = FontWeight.SemiBold)
        }
    }
}
