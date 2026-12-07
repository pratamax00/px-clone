package com.pratamax.pxclone.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.pratamax.pxclone.core.engine.VirtualCloneItem
import com.pratamax.pxclone.core.storage.CloneMeta
import com.pratamax.pxclone.core.updater.ReleaseInfo
import com.pratamax.pxclone.data.AppRepository
import com.pratamax.pxclone.ui.components.CircleIconAction
import com.pratamax.pxclone.ui.components.SkeletonGridPlaceholder
import com.pratamax.pxclone.ui.components.SmallPillTag
import com.pratamax.pxclone.ui.theme.PxColors
import com.pratamax.pxclone.ui.theme.PxStr

@Composable
fun DashboardScreen(
    clones: List<VirtualCloneItem>,
    cloneMetaMap: Map<String, CloneMeta>,
    folders: List<String>,
    selectedFolder: String?,
    onSelectFolder: (String?) -> Unit,
    isLoading: Boolean,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    repository: AppRepository,
    onAddFolder: () -> Unit,
    onVaultToggle: () -> Unit,
    isVaultMode: Boolean,
    onStopActiveClick: () -> Unit,
    onAddCloneClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onTileClick: (VirtualCloneItem) -> Unit,
    onTileLongClick: (VirtualCloneItem) -> Unit,
    onTileMenuClick: (VirtualCloneItem) -> Unit,
    floatingUpdate: ReleaseInfo? = null,
    isDownloadingUpdate: Boolean = false,
    downloadProgress: Float = 0f,
    onInstallFloatingUpdate: (ReleaseInfo) -> Unit = {},
    onDismissFloatingUpdate: () -> Unit = {}
) {
    val s = PxStr.current
    val runningCount = remember(clones) { clones.count { it.isRunning } }
    var isListView by remember { mutableStateOf(false) }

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
                            text = "${clones.size} ${s.clonesWord} • $runningCount ${s.runningWord}" +
                                if (folders.isNotEmpty()) " • ${folders.size} ${s.foldersWord}" else "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PxColors.TextSecondary
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircleIconAction(
                        icon = if (isListView) Icons.Rounded.GridView else Icons.Rounded.ViewAgenda,
                        tint = PxColors.TextPrimary
                    ) { isListView = !isListView }
                    CircleIconAction(
                        icon = Icons.Rounded.Lock,
                        tint = if (isVaultMode) PxColors.RunningGreen else PxColors.TextSecondary,
                        onClick = onVaultToggle
                    )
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
                    shape = RoundedCornerShape(12.dp),
                    placeholder = { Text(s.searchClonePlaceholder, color = PxColors.TextMuted) },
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
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onAddFolder),
                    color = PxColors.Surface,
                    shape = RoundedCornerShape(12.dp),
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

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SmallPillTag(s.all, active = selectedFolder == null) { onSelectFolder(null) }
                folders.take(3).forEach { folder ->
                    SmallPillTag(folder, active = selectedFolder == folder) {
                        onSelectFolder(if (selectedFolder == folder) null else folder)
                    }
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
                            text = if (selectedFolder != null) "${s.emptyFolderPrefix} \"$selectedFolder\"" else s.emptyClonesTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = PxColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = s.emptyClonesSub,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PxColors.TextMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else if (isListView) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    items(items = clones, key = { it.instanceKey }) { app ->
                        val meta = cloneMetaMap[app.instanceKey]
                        val name = meta?.customName?.ifBlank { app.label } ?: app.label
                        val sub = when {
                            app.isRunning -> s.running
                            !meta?.folder.isNullOrBlank() -> meta!!.folder
                            else -> s.ready
                        }
                        CloneListRowItem(
                            cloneNumber = app.cloneNumber,
                            isRunning = app.isRunning,
                            displayName = name,
                            subLabel = sub,
                            packageName = app.packageName,
                            repository = repository,
                            onClick = { onTileClick(app) },
                            onLongClick = { onTileLongClick(app) },
                            onMenuClick = { onTileMenuClick(app) }
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 100.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(items = clones, key = { it.instanceKey }) { app ->
                        val meta = cloneMetaMap[app.instanceKey]
                        val sub = when {
                            app.isRunning -> s.running
                            !meta?.folder.isNullOrBlank() -> meta!!.folder
                            else -> s.ready
                        }
                        CloneGridTile(
                            cloneNumber = app.cloneNumber,
                            isRunning = app.isRunning,
                            displayName = meta?.customName?.ifBlank { app.label } ?: app.label,
                            subLabel = sub,
                            packageName = app.packageName,
                            repository = repository,
                            onClick = { onTileClick(app) },
                            onLongClick = { onTileLongClick(app) },
                            onMenuClick = { onTileMenuClick(app) }
                        )
                    }
                }
            }
        }

        // True Floating Overlay Update Window (matching notif float.jpeg)
        AnimatedVisibility(
            visible = floatingUpdate != null,
            enter = fadeIn() + slideInVertically(initialOffsetY = { -it / 2 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { -it / 2 }),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 66.dp, start = 14.dp, end = 14.dp)
        ) {
            floatingUpdate?.let { release ->
                FloatingUpdateBanner(
                    release = release,
                    isDownloading = isDownloadingUpdate,
                    progress = downloadProgress,
                    onInstallClick = { onInstallFloatingUpdate(release) },
                    onDismiss = onDismissFloatingUpdate
                )
            }
        }

        // Docked Bottom Navigation Bar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = PxColors.NavBarBg
        ) {
            Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                HorizontalDivider(thickness = 1.dp, color = PxColors.Divider)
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
                            .clickable(onClick = onStopActiveClick)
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
                            text = if (runningCount > 0) "${s.navStop} ($runningCount)" else s.navStop,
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
                            text = s.navSettings,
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CloneGridTile(
    cloneNumber: Int,
    isRunning: Boolean,
    displayName: String,
    subLabel: String,
    packageName: String,
    repository: AppRepository,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tile_scale"
    )

    val iconBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = packageName) {
        value = repository.loadAppIcon(packageName)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.88f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            ),
        color = PxColors.Surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (isRunning) PxColors.RunningBorder else PxColors.Border)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            Box(
                modifier = Modifier
                    .height(20.dp)
                    .align(Alignment.TopStart)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isRunning) PxColors.RunningGreen else PxColors.BadgeIdleBg)
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#$cloneNumber",
                    color = if (isRunning) Color.Black else PxColors.BadgeIdleFg,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .clickable(onClick = onMenuClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "Menu",
                    tint = PxColors.TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (iconBitmap != null) {
                    Image(
                        bitmap = iconBitmap!!,
                        contentDescription = displayName,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(13.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(PxColors.SurfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Apps, contentDescription = null, tint = PxColors.TextMuted)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = displayName,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PxColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subLabel,
                    fontSize = 10.sp,
                    color = if (isRunning) PxColors.RunningGreen else PxColors.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CloneListRowItem(
    cloneNumber: Int,
    isRunning: Boolean,
    displayName: String,
    subLabel: String,
    packageName: String,
    repository: AppRepository,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    val iconBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = packageName) {
        value = repository.loadAppIcon(packageName)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        color = PxColors.Surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (isRunning) PxColors.RunningBorder else PxColors.Border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap!!,
                    contentDescription = displayName,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PxColors.SurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Apps, contentDescription = null, tint = PxColors.TextMuted)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = displayName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PxColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(if (isRunning) PxColors.RunningGreen else PxColors.BadgeIdleBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "#$cloneNumber",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isRunning) Color.Black else PxColors.BadgeIdleFg
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (isRunning) PxColors.RunningGreen else PxColors.TextMuted)
                    )
                    Text(
                        text = subLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isRunning) PxColors.RunningGreen else PxColors.TextSecondary,
                        maxLines = 1
                    )
                    Text(
                        text = "• $packageName",
                        fontSize = 10.sp,
                        color = PxColors.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            val s = PxStr.current
            Surface(
                modifier = Modifier
                    .height(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onClick),
                color = if (isRunning) PxColors.BadgeIdleBg else PxColors.Primary,
                shape = RoundedCornerShape(8.dp)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = s.open,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isRunning) PxColors.TextPrimary else PxColors.OnPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onMenuClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "Menu",
                    tint = PxColors.TextSecondary,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun FloatingUpdateBanner(
    release: ReleaseInfo,
    isDownloading: Boolean,
    progress: Float,
    onInstallClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val totalMb = remember(release.apkSizeBytes) {
        if (release.apkSizeBytes > 0L) release.apkSizeBytes / (1024f * 1024f) else 0f
    }
    val downloadedMb = totalMb * progress.coerceIn(0f, 1f)
    val subtitleText = remember(release.tagName, totalMb, isDownloading, downloadedMb) {
        when {
            isDownloading && totalMb > 0f ->
                "PX-Clone ${release.tagName} • ${String.format("%.1f / %.1f MB", downloadedMb, totalMb)}"
            isDownloading ->
                "PX-Clone ${release.tagName} • ${(progress * 100).toInt()}%"
            totalMb > 0f ->
                "PX-Clone ${release.tagName} • ${String.format("%.1f MB", totalMb)}"
            else ->
                "PX-Clone ${release.tagName}"
        }
    }

    var isExpanded by remember { mutableStateOf(false) }
    var showChangelogDialog by remember { mutableStateOf(false) }
    val s = PxStr.current
    val glowColor = if (PxColors.IsDark) Color(0x40FFFFFF) else Color(0x280F172A)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
    ) {
        // Stacked back-card peek layer (gives floating depth like notif float.jpeg)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .height(22.dp)
                .align(Alignment.BottomCenter),
            color = PxColors.SurfaceElevated,
            shape = RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp),
            border = BorderStroke(1.dp, PxColors.Border)
        ) {}

        // Main Floating Card with subtle outer glow / soft shadow
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = glowColor,
                    spotColor = glowColor
                ),
            color = PxColors.Surface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(
                width = 1.dp,
                color = if (PxColors.IsDark) Color(0xFF34343A) else PxColors.Border
            )
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showChangelogDialog = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: 46dp progress ring wrapping mini PX icon
                    Box(
                        modifier = Modifier.size(46.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = { if (isDownloading) progress.coerceIn(0.06f, 1f) else 0.72f },
                            modifier = Modifier.size(46.dp),
                            color = if (isDownloading) PxColors.RunningGreen else PxColors.Primary,
                            trackColor = PxColors.Border,
                            strokeWidth = 2.8.dp
                        )
                        Surface(
                            modifier = Modifier.size(30.dp),
                            color = if (PxColors.IsDark) Color.Black else PxColors.Primary,
                            shape = RoundedCornerShape(9.dp),
                            border = BorderStroke(1.dp, PxColors.Border)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "PX",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (PxColors.IsDark) Color.White else PxColors.OnPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    // Center: Title + live MB/size subtitle
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isDownloading) s.downloadingUpdate else s.updateAvailable,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PxColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = subtitleText,
                            fontSize = 12.sp,
                            color = PxColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    // Right: Single clean pill badge (Perbarui / %)
                    Surface(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(enabled = !isDownloading, onClick = onInstallClick),
                        color = if (isDownloading) PxColors.SurfaceElevated else PxColors.Primary,
                        shape = RoundedCornerShape(999.dp),
                        border = if (isDownloading) BorderStroke(1.dp, PxColors.Border) else null
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isDownloading) "${(progress * 100).toInt()}%" else s.updateNowBtn,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDownloading) PxColors.RunningGreen else PxColors.OnPrimary
                            )
                        }
                    }
                }

                // Expandable release notes when user taps bottom-right floating pill
                AnimatedVisibility(visible = isExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 18.dp)
                    ) {
                        HorizontalDivider(color = PxColors.Divider)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = release.changelog,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = PxColors.TextSecondary,
                            maxLines = 5,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (isDownloading) {
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0.02f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp),
                        color = PxColors.RunningGreen,
                        trackColor = PxColors.Divider
                    )
                }
            }
        }

        // Bottom-right overlapping floating chip (like "v +1" pill in notif float.jpeg)
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp),
            color = PxColors.SurfaceElevated,
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, PxColors.Border),
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { isExpanded = !isExpanded }
                        .padding(horizontal = 4.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = PxColors.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                if (!isDownloading) {
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(12.dp)
                            .background(PxColors.Border)
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onDismiss)
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = s.close,
                            tint = PxColors.TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }

    if (showChangelogDialog) {
        Dialog(onDismissRequest = { showChangelogDialog = false }) {
            Surface(
                color = PxColors.Surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, PxColors.Border)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "${s.updateAvailable} (${release.tagName})",
                        style = MaterialTheme.typography.titleMedium,
                        color = PxColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitleText,
                        fontSize = 11.sp,
                        color = PxColors.TextMuted
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = PxColors.SurfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = release.changelog,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PxColors.TextSecondary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showChangelogDialog = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PxColors.SurfaceElevated,
                                contentColor = PxColors.TextPrimary
                            )
                        ) { Text(s.close, fontWeight = FontWeight.Medium) }
                        Button(
                            enabled = !isDownloading,
                            onClick = {
                                showChangelogDialog = false
                                onInstallClick()
                            },
                            modifier = Modifier.weight(1.2f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PxColors.Primary,
                                contentColor = PxColors.OnPrimary
                            )
                        ) { Text(s.updateNowBtn, fontWeight = FontWeight.SemiBold) }
                    }
                }
            }
        }
    }
}

@Composable
fun CloneQuickActionDialog(
    app: VirtualCloneItem,
    displayName: String,
    onDismiss: () -> Unit,
    onLaunch: () -> Unit,
    onStop: () -> Unit,
    onClonePlusOne: () -> Unit,
    onDelete: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = PxColors.Surface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, PxColors.Border)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "$displayName (#${app.cloneNumber})",
                    style = MaterialTheme.typography.titleMedium,
                    color = PxColors.TextPrimary
                )
                Text(
                    text = if (app.isRunning) "Sedang berjalan" else "Tidak aktif",
                    fontSize = 11.sp,
                    color = if (app.isRunning) PxColors.RunningGreen else PxColors.TextMuted
                )
                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    color = PxColors.SurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        val s = PxStr.current
                        QuickMenuRow(s.quickOpenApp, PxColors.TextPrimary) { onDismiss(); onLaunch() }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = PxColors.Divider)
                        QuickMenuRow(s.quickForceStop, if (app.isRunning) PxColors.TextPrimary else PxColors.TextMuted) {
                            onDismiss(); onStop()
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = PxColors.Divider)
                        QuickMenuRow(s.quickClonePlusOne, PxColors.TextPrimary) { onDismiss(); onClonePlusOne() }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = PxColors.Divider)
                        QuickMenuRow(s.quickDeleteClone, PxColors.Destructive) { onDismiss(); onDelete() }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickMenuRow(
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp)
    ) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = color)
    }
}

@Composable
fun CreateFolderDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var folderName by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = PxColors.Surface,
            shape = RoundedCornerShape(20.dp),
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
                    shape = RoundedCornerShape(12.dp),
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
                        shape = RoundedCornerShape(12.dp),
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
