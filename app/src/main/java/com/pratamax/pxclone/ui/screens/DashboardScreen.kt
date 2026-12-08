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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.pratamax.pxclone.ui.components.PxIcons
import com.pratamax.pxclone.ui.components.SkeletonGridPlaceholder
import com.pratamax.pxclone.ui.components.SmallPillTag
import com.pratamax.pxclone.ui.theme.PxColors
import com.pratamax.pxclone.ui.theme.PxStr

enum class DashboardSortMode {
    RUNNING,
    NAME,
    NUMBER
}

@Composable
fun DashboardScreen(
    clones: List<VirtualCloneItem>,
    cloneMetaMap: Map<String, CloneMeta>,
    folders: List<String>,
    selectedFolder: String?,
    onSelectFolder: (String?) -> Unit,
    sortMode: DashboardSortMode,
    onSortModeChange: (DashboardSortMode) -> Unit,
    selectedKeys: Set<String>,
    onToggleSelectKey: (String) -> Unit,
    onClearSelection: () -> Unit,
    onBulkMoveFolder: () -> Unit,
    onBulkStop: () -> Unit,
    onBulkDelete: () -> Unit,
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
    val isSelectionMode = selectedKeys.isNotEmpty()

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
                        icon = if (isListView) PxIcons.GridView else PxIcons.ViewAgenda,
                        tint = PxColors.TextPrimary
                    ) { isListView = !isListView }
                    CircleIconAction(
                        icon = Icons.Rounded.Lock,
                        tint = if (isVaultMode) PxColors.RunningGreen else PxColors.TextSecondary,
                        onClick = onVaultToggle
                    )
                }
            }

            // Clean in-flow update card below header (never overlaps UI)
            AnimatedVisibility(
                visible = floatingUpdate != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                floatingUpdate?.let { release ->
                    Column {
                        Spacer(modifier = Modifier.height(12.dp))
                        FloatingUpdateBanner(
                            release = release,
                            isDownloading = isDownloadingUpdate,
                            progress = downloadProgress,
                            onInstallClick = { onInstallFloatingUpdate(release) },
                            onDismiss = onDismissFloatingUpdate
                        )
                    }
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
                            imageVector = PxIcons.CreateNewFolder,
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState())
                ) {
                    SmallPillTag(s.all, active = selectedFolder == null) { onSelectFolder(null) }
                    folders.forEach { folder ->
                        SmallPillTag(folder, active = selectedFolder == folder) {
                            onSelectFolder(if (selectedFolder == folder) null else folder)
                        }
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(18.dp)
                        .background(PxColors.Divider)
                )
                Spacer(modifier = Modifier.width(8.dp))
                val sortLabel = when (sortMode) {
                    DashboardSortMode.RUNNING -> "Aktif"
                    DashboardSortMode.NAME -> "A–Z"
                    DashboardSortMode.NUMBER -> "#No"
                }
                SmallPillTag(
                    text = sortLabel,
                    active = sortMode != DashboardSortMode.RUNNING,
                    leadingIcon = PxIcons.SwapVert
                ) {
                    val next = when (sortMode) {
                        DashboardSortMode.RUNNING -> DashboardSortMode.NAME
                        DashboardSortMode.NAME -> DashboardSortMode.NUMBER
                        DashboardSortMode.NUMBER -> DashboardSortMode.RUNNING
                    }
                    onSortModeChange(next)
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
                            isPinned = meta?.isPinned == true,
                            displayName = name,
                            subLabel = sub,
                            packageName = app.packageName,
                            colorTagHex = meta?.colorTagHex.orEmpty(),
                            isSelected = selectedKeys.contains(app.instanceKey),
                            isSelectionMode = isSelectionMode,
                            repository = repository,
                            onClick = {
                                if (isSelectionMode) onToggleSelectKey(app.instanceKey) else onTileClick(app)
                            },
                            onLongClick = {
                                if (isSelectionMode) onToggleSelectKey(app.instanceKey) else onTileLongClick(app)
                            },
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
                            isPinned = meta?.isPinned == true,
                            displayName = meta?.customName?.ifBlank { app.label } ?: app.label,
                            subLabel = sub,
                            packageName = app.packageName,
                            colorTagHex = meta?.colorTagHex.orEmpty(),
                            isSelected = selectedKeys.contains(app.instanceKey),
                            isSelectionMode = isSelectionMode,
                            repository = repository,
                            onClick = {
                                if (isSelectionMode) onToggleSelectKey(app.instanceKey) else onTileClick(app)
                            },
                            onLongClick = {
                                if (isSelectionMode) onToggleSelectKey(app.instanceKey) else onTileLongClick(app)
                            },
                            onMenuClick = { onTileMenuClick(app) }
                        )
                    }
                }
            }
        }

        // Docked Bottom Navigation Bar (switches to Multi-Select Bar when items are selected)
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = PxColors.NavBarBg
        ) {
            Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                HorizontalDivider(thickness = 1.dp, color = PxColors.Divider)
                if (isSelectionMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${selectedKeys.size} dipilih",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PxColors.TextPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            SmallPillTag("Folder", active = false, onClick = onBulkMoveFolder)
                            SmallPillTag("Hentikan", active = false, onClick = onBulkStop)
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onBulkDelete),
                                color = PxColors.Destructive.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "Hapus",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PxColors.Destructive,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            IconButton(onClick = onClearSelection, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Rounded.Close, contentDescription = s.close, tint = PxColors.TextMuted)
                            }
                        }
                    }
                } else {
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
                                imageVector = PxIcons.StopCircle,
                                contentDescription = s.navStop,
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
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CloneGridTile(
    cloneNumber: Int,
    isRunning: Boolean,
    isPinned: Boolean,
    displayName: String,
    subLabel: String,
    packageName: String,
    colorTagHex: String,
    isSelected: Boolean,
    isSelectionMode: Boolean,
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

    val tagColor = remember(colorTagHex) {
        if (colorTagHex.isBlank()) null
        else runCatching { Color(android.graphics.Color.parseColor(colorTagHex)) }.getOrNull()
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
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = when {
                isSelected -> PxColors.Primary
                isRunning -> PxColors.RunningBorder
                tagColor != null -> tagColor.copy(alpha = 0.55f)
                else -> PxColors.Border
            }
        )
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            Row(
                modifier = Modifier.align(Alignment.TopStart),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .height(20.dp)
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
                if (isPinned) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = "Disematkan",
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(13.dp)
                    )
                }
                if (tagColor != null) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(tagColor)
                    )
                }
            }

            if (isSelectionMode) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(if (isSelected) PxColors.Primary else PxColors.SurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Text("✓", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PxColors.OnPrimary)
                    }
                }
            } else {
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
                        Icon(PxIcons.Apps, contentDescription = null, tint = PxColors.TextMuted)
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
    isPinned: Boolean,
    displayName: String,
    subLabel: String,
    packageName: String,
    colorTagHex: String,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    repository: AppRepository,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    val iconBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = packageName) {
        value = repository.loadAppIcon(packageName)
    }
    val tagColor = remember(colorTagHex) {
        if (colorTagHex.isBlank()) null
        else runCatching { Color(android.graphics.Color.parseColor(colorTagHex)) }.getOrNull()
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        color = PxColors.Surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = when {
                isSelected -> PxColors.Primary
                isRunning -> PxColors.RunningBorder
                tagColor != null -> tagColor.copy(alpha = 0.55f)
                else -> PxColors.Border
            }
        )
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
                    Icon(PxIcons.Apps, contentDescription = null, tint = PxColors.TextMuted)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isPinned) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Disematkan",
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(13.dp)
                        )
                    }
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

    var showChangelogDialog by remember { mutableStateOf(false) }
    val s = PxStr.current
    val glowColor = if (PxColors.IsDark) Color(0x38FFFFFF) else Color(0x220F172A)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = glowColor,
                spotColor = glowColor
            ),
        color = PxColors.Surface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (PxColors.IsDark) Color(0xFF34343A) else PxColors.Border
        )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showChangelogDialog = true }
                        .padding(start = 14.dp, top = 14.dp, end = 34.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: 44dp ring wrapping mini PX icon (progress arc only when downloading)
                    Box(
                        modifier = Modifier.size(44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isDownloading) {
                            CircularProgressIndicator(
                                progress = { progress.coerceIn(0.02f, 1f) },
                                modifier = Modifier.size(44.dp),
                                color = PxColors.RunningGreen,
                                trackColor = PxColors.Border,
                                strokeWidth = 2.6.dp
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .border(2.2.dp, PxColors.Border, CircleShape)
                            )
                        }
                        Surface(
                            modifier = Modifier.size(28.dp),
                            color = if (PxColors.IsDark) Color.Black else PxColors.Primary,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, PxColors.Border)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "PX",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (PxColors.IsDark) Color.White else PxColors.OnPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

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
                        Spacer(modifier = Modifier.height(2.dp))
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
                            .height(30.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(enabled = !isDownloading, onClick = onInstallClick),
                        color = if (isDownloading) PxColors.SurfaceElevated else PxColors.Primary,
                        shape = RoundedCornerShape(999.dp),
                        border = if (isDownloading) BorderStroke(1.dp, PxColors.Border) else null
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 13.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isDownloading) "${(progress * 100).toInt()}%" else s.updateNowBtn,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDownloading) PxColors.RunningGreen else PxColors.OnPrimary
                            )
                        }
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

            // Close (X) neatly anchored at the top-right corner of the card
            if (!isDownloading) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 6.dp, end = 6.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss),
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
    isPinned: Boolean,
    onDismiss: () -> Unit,
    onLaunch: () -> Unit,
    onTogglePin: () -> Unit,
    onStop: () -> Unit,
    onClonePlusOne: () -> Unit,
    onStartMultiSelect: () -> Unit,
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
                        QuickMenuRow(
                            label = s.quickForceStop,
                            color = if (app.isRunning) PxColors.TextPrimary else PxColors.TextMuted.copy(alpha = 0.45f),
                            enabled = app.isRunning
                        ) {
                            onDismiss(); onStop()
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = PxColors.Divider)
                        QuickMenuRow(s.quickClonePlusOne, PxColors.TextPrimary) { onDismiss(); onClonePlusOne() }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = PxColors.Divider)
                        QuickMenuRow(
                            if (isPinned) "Lepas Sematan (★)" else "Sematkan di Atas (★)",
                            Color(0xFFF59E0B)
                        ) { onDismiss(); onTogglePin() }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = PxColors.Divider)
                        QuickMenuRow("Pilih Banyak", PxColors.TextPrimary) { onDismiss(); onStartMultiSelect() }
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
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp)
    ) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = color)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveClonesSheet(
    runningClones: List<VirtualCloneItem>,
    cloneMetaMap: Map<String, CloneMeta>,
    repository: AppRepository,
    onDismiss: () -> Unit,
    onStopSingle: (VirtualCloneItem) -> Unit,
    onStopAll: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PxColors.SheetBg,
        contentColor = PxColors.TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Klon Sedang Berjalan (${runningClones.size})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = PxColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Hentikan satu per satu atau hentikan semua proses aktif sekaligus.",
                fontSize = 12.sp,
                color = PxColors.TextMuted
            )
            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                runningClones.forEach { item ->
                    val name = cloneMetaMap[item.instanceKey]?.customName?.ifBlank { item.label } ?: item.label
                    val iconBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = item.packageName) {
                        value = repository.loadAppIcon(item.packageName)
                    }
                    Surface(
                        color = PxColors.SurfaceElevated,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, PxColors.Border),
                        modifier = Modifier.fillMaxWidth()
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
                                    contentDescription = name,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(PxColors.Surface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(PxIcons.Apps, contentDescription = null, tint = PxColors.TextMuted)
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "$name (#${item.cloneNumber})",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PxColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(PxColors.RunningGreen)
                                    )
                                    Text(
                                        text = "Sedang berjalan",
                                        fontSize = 11.sp,
                                        color = PxColors.RunningGreen
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                modifier = Modifier
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .clickable { onStopSingle(item) },
                                color = PxColors.Surface,
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(1.dp, PxColors.Border)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Hentikan",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = PxColors.TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onStopAll,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PxColors.Destructive,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Hentikan Semua (${runningClones.size})",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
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
