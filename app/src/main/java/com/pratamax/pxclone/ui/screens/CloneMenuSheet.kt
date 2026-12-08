package com.pratamax.pxclone.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.pratamax.pxclone.core.engine.CloneStorageInfo
import com.pratamax.pxclone.core.engine.VirtualCloneItem
import com.pratamax.pxclone.core.storage.CloneMeta
import com.pratamax.pxclone.core.storage.DeviceModelSpec
import com.pratamax.pxclone.core.storage.DevicePresetCatalog
import com.pratamax.pxclone.core.storage.VirtualDeviceIdentity
import com.pratamax.pxclone.data.AppRepository
import com.pratamax.pxclone.ui.components.PxIcons
import com.pratamax.pxclone.ui.components.SectionLabel
import com.pratamax.pxclone.ui.theme.PxColors
import com.pratamax.pxclone.ui.theme.PxStr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloneMenuSheet(
    app: VirtualCloneItem,
    meta: CloneMeta,
    folders: List<String>,
    repository: AppRepository,
    gmsSupported: Boolean,
    isGmsBusy: Boolean,
    onDismiss: () -> Unit,
    onUpdateMeta: (CloneMeta) -> Unit,
    onCreateFolderAndMove: (String) -> Unit,
    onPinShortcut: () -> Unit,
    onReclone: () -> Unit,
    onLoadStorageInfo: suspend () -> CloneStorageInfo,
    onClearCache: () -> Unit,
    onResetData: () -> Unit,
    onToggleCloneGms: (Boolean) -> Unit,
    onClonePlusOne: () -> Unit,
    onBatchClone: () -> Unit,
    onStopClone: () -> Unit,
    onUninstall: () -> Unit,
    onMessage: (String) -> Unit
) {
    val s = PxStr.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showRenameDialog by remember { mutableStateOf(false) }
    var showMemoDialog by remember { mutableStateOf(false) }
    var showFolderPicker by remember { mutableStateOf(false) }
    var showNewFolderInPicker by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }
    var showDeviceIdDialog by remember { mutableStateOf(false) }
    var showResetDataConfirm by remember { mutableStateOf(false) }
    var storageRefreshNonce by remember { mutableIntStateOf(0) }

    val displayName = meta.customName.ifBlank { app.label }
    val appIcon by produceState<ImageBitmap?>(initialValue = null, key1 = app.packageName) {
        value = repository.loadAppIcon(app.packageName)
    }
    val storageInfo by produceState<CloneStorageInfo?>(
        initialValue = null,
        key1 = app.instanceKey,
        key2 = storageRefreshNonce
    ) {
        value = onLoadStorageInfo()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PxColors.SheetBg,
        contentColor = PxColors.TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp)
        ) {
            Surface(
                color = PxColors.SurfaceElevated,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (appIcon != null) {
                            Image(
                                bitmap = appIcon!!,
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
                                    .background(PxColors.Primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = displayName.take(1).uppercase(),
                                    color = PxColors.OnPrimary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(displayName, style = MaterialTheme.typography.titleMedium, color = PxColors.TextPrimary)
                            Text("Klon #${app.cloneNumber} • ${app.packageName}", fontSize = 11.sp, color = PxColors.TextMuted)
                            val storageText = storageInfo?.let { info ->
                                "Data ${CloneStorageInfo.formatBytes(info.dataBytes)} • Cache ${CloneStorageInfo.formatBytes(info.cacheBytes)}"
                            } ?: "Menghitung penyimpanan..."
                            Text(storageText, fontSize = 11.sp, color = PxColors.TextSecondary)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        QuickSheetAction(s.sheetColor, false, Modifier.weight(1f)) {
                            showColorPicker = true
                        }
                        QuickSheetAction("Klon +1", true, Modifier.weight(1f)) {
                            onDismiss()
                            onClonePlusOne()
                        }
                        QuickSheetAction(s.sheetRename, false, Modifier.weight(1f)) {
                            showRenameDialog = true
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                color = PxColors.SurfaceElevated,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable {
                    onDismiss()
                    onBatchClone()
                }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.sheetBatchClone, style = MaterialTheme.typography.titleMedium, color = PxColors.TextPrimary)
                        Text(s.sheetBatchSub, fontSize = 11.sp, color = PxColors.TextMuted)
                    }
                    Icon(PxIcons.ChevronRight, contentDescription = null, tint = PxColors.TextMuted)
                }
            }

            SectionLabel(s.secAppSettings)
            Surface(color = PxColors.SurfaceElevated, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column {
                    SheetOptionRow(
                        title = "Sematkan di Atas (Pin ★)",
                        trailing = if (meta.isPinned) s.active else s.off
                    ) {
                        val nextPinned = !meta.isPinned
                        onUpdateMeta(meta.copy(isPinned = nextPinned))
                        onMessage(if (nextPinned) "$displayName disematkan di atas" else "Sematkan dilepas")
                    }
                    SheetDivider()
                    SheetOptionRow(s.optMoveFolder, meta.folder.ifBlank { s.noFolder }) { showFolderPicker = true }
                    SheetDivider()
                    SheetOptionRow(s.optMemo, if (meta.memo.isBlank()) "—" else "✓") { showMemoDialog = true }
                    SheetDivider()
                    SheetOptionRow(s.optLock, if (meta.isLocked) s.active else s.off) {
                        onUpdateMeta(meta.copy(isLocked = !meta.isLocked))
                        onMessage(if (!meta.isLocked) s.active else s.off)
                    }
                    SheetDivider()
                    SheetOptionRow(s.optVault, if (meta.isHiddenInVault) s.active else "") {
                        onUpdateMeta(meta.copy(isHiddenInVault = !meta.isHiddenInVault))
                        onDismiss()
                    }
                    SheetDivider()
                    SheetOptionRow(s.optPinShortcut, "") {
                        onDismiss()
                        onPinShortcut()
                    }
                    SheetDivider()
                    SheetOptionRow(s.optReclone, "") {
                        onDismiss()
                        onReclone()
                    }
                }
            }

            SectionLabel(s.secPerfReset)
            Surface(color = PxColors.SurfaceElevated, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = gmsSupported && !isGmsBusy) {
                                onToggleCloneGms(!app.hasGms)
                            }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.optGms, fontSize = 13.sp, color = PxColors.TextPrimary)
                            Text(
                                text = when {
                                    !gmsSupported -> "Tidak tersedia"
                                    isGmsBusy -> "Memproses GMS..."
                                    app.hasGms -> s.active
                                    else -> s.off
                                },
                                fontSize = 11.sp,
                                color = if (app.hasGms) PxColors.RunningGreen else PxColors.TextMuted
                            )
                        }
                        if (isGmsBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = PxColors.Primary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Switch(
                                checked = app.hasGms,
                                enabled = gmsSupported,
                                onCheckedChange = { onToggleCloneGms(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = PxColors.OnPrimary,
                                    checkedTrackColor = PxColors.Primary,
                                    uncheckedThumbColor = PxColors.TextMuted,
                                    uncheckedTrackColor = PxColors.Surface,
                                    uncheckedBorderColor = Color.Transparent
                                )
                            )
                        }
                    }
                    SheetDivider()
                    SheetOptionRow(
                        title = s.optDeviceId,
                        trailing = meta.deviceIdentity?.model?.substringBefore(" (") ?: "Default"
                    ) {
                        if (meta.deviceIdentity == null) {
                            onUpdateMeta(meta.copy(deviceIdentity = VirtualDeviceIdentity.random()))
                        }
                        showDeviceIdDialog = true
                    }
                    SheetDivider()
                    val cacheBytes = storageInfo?.cacheBytes ?: 0L
                    SheetOptionRow(
                        title = "Bersihkan Cache Klon",
                        trailing = CloneStorageInfo.formatBytes(cacheBytes),
                        textColor = if (cacheBytes > 0L) PxColors.TextPrimary else PxColors.TextMuted.copy(alpha = 0.55f),
                        enabled = cacheBytes > 0L
                    ) {
                        onClearCache()
                        storageRefreshNonce++
                    }
                    SheetDivider()
                    SheetOptionRow(
                        title = "Reset Data Klon",
                        trailing = storageInfo?.let { CloneStorageInfo.formatBytes(it.dataBytes) } ?: "",
                        textColor = Color(0xFFF59E0B)
                    ) {
                        showResetDataConfirm = true
                    }
                    SheetDivider()
                    SheetOptionRow(
                        title = s.optForceStop,
                        trailing = if (app.isRunning) s.running else "",
                        textColor = if (app.isRunning) PxColors.TextPrimary else PxColors.TextMuted.copy(alpha = 0.45f),
                        enabled = app.isRunning
                    ) {
                        onDismiss()
                        onStopClone()
                    }
                    SheetDivider()
                    SheetOptionRow(s.optDeleteClone, "", textColor = PxColors.Destructive) {
                        onDismiss()
                        onUninstall()
                    }
                }
            }
        }
    }

    if (showRenameDialog) {
        SimpleTextInputDialog(
            title = "Ganti Nama Klon",
            initialValue = displayName,
            placeholder = "Nama tampilan klon...",
            onDismiss = { showRenameDialog = false },
            onSave = { newName ->
                onUpdateMeta(meta.copy(customName = newName))
                showRenameDialog = false
                onMessage("Nama klon diubah menjadi \"$newName\"")
            }
        )
    }

    if (showMemoDialog) {
        SimpleTextInputDialog(
            title = "Catatan Akun / Memo",
            initialValue = meta.memo,
            placeholder = "Catat email / nomor HP / info akun...",
            onDismiss = { showMemoDialog = false },
            onSave = { memo ->
                onUpdateMeta(meta.copy(memo = memo))
                showMemoDialog = false
                onMessage("Memo akun tersimpan")
            }
        )
    }

    if (showFolderPicker) {
        Dialog(onDismissRequest = { showFolderPicker = false }) {
            Surface(
                color = PxColors.Surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, PxColors.Border)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Pilih Folder", style = MaterialTheme.typography.titleMedium, color = PxColors.TextPrimary)
                    Spacer(modifier = Modifier.height(10.dp))
                    SheetOptionRow("Tanpa Folder", "") {
                        onUpdateMeta(meta.copy(folder = ""))
                        showFolderPicker = false
                    }
                    folders.forEach { folder ->
                        SheetDivider()
                        SheetOptionRow(folder, if (meta.folder == folder) s.active else "") {
                            onUpdateMeta(meta.copy(folder = folder))
                            showFolderPicker = false
                            onMessage("Dipindahkan ke folder \"$folder\"")
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            showFolderPicker = false
                            showNewFolderInPicker = true
                        },
                        modifier = Modifier.fillMaxWidth().height(42.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PxColors.Primary,
                            contentColor = PxColors.OnPrimary
                        )
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.createFolderTitle, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    if (showNewFolderInPicker) {
        SimpleTextInputDialog(
            title = s.createFolderTitle,
            initialValue = "",
            placeholder = s.folderNamePlaceholder,
            onDismiss = { showNewFolderInPicker = false },
            onSave = { newFolder ->
                if (newFolder.isNotBlank()) {
                    onCreateFolderAndMove(newFolder)
                    showNewFolderInPicker = false
                }
            }
        )
    }

    if (showColorPicker) {
        val swatches = listOf(
            "" to "Tanpa Warna",
            "#38BDF8" to "Biru",
            "#22C55E" to "Hijau",
            "#F59E0B" to "Kuning",
            "#EF4444" to "Merah",
            "#A855F7" to "Ungu",
            "#EC4899" to "Pink"
        )
        Dialog(onDismissRequest = { showColorPicker = false }) {
            Surface(
                color = PxColors.Surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, PxColors.Border)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Tag Warna Klon", style = MaterialTheme.typography.titleMedium, color = PxColors.TextPrimary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        swatches.forEach { (hex, label) ->
                            val isSel = meta.colorTagHex.equals(hex, ignoreCase = true)
                            val dotColor = if (hex.isBlank()) PxColors.SurfaceElevated else runCatching {
                                Color(android.graphics.Color.parseColor(hex))
                            }.getOrElse { PxColors.SurfaceElevated }
                            Surface(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        onUpdateMeta(meta.copy(colorTagHex = hex))
                                        showColorPicker = false
                                        onMessage("Tag warna: $label")
                                    },
                                shape = CircleShape,
                                color = dotColor,
                                border = BorderStroke(
                                    width = if (isSel) 2.5.dp else 1.dp,
                                    color = if (isSel) PxColors.Primary else PxColors.Border
                                )
                            ) {
                                if (hex.isBlank()) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("✕", fontSize = 11.sp, color = PxColors.TextMuted)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { showColorPicker = false },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PxColors.SurfaceElevated,
                            contentColor = PxColors.TextPrimary
                        )
                    ) { Text(s.close, fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }

    if (showResetDataConfirm) {
        Dialog(onDismissRequest = { showResetDataConfirm = false }) {
            Surface(
                color = PxColors.Surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, PxColors.Border)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Reset Data Klon?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PxColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Seluruh data login dan cache \"$displayName (#${app.cloneNumber})\" akan dihapus bersih tanpa menghapus klonnya.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PxColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = { showResetDataConfirm = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PxColors.SurfaceElevated)
                        ) { Text("Batal", color = PxColors.TextPrimary) }
                        Button(
                            onClick = {
                                showResetDataConfirm = false
                                onResetData()
                                storageRefreshNonce++
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PxColors.Destructive,
                                contentColor = Color.White
                            )
                        ) { Text("Reset Data", fontWeight = FontWeight.SemiBold) }
                    }
                }
            }
        }
    }

    if (showDeviceIdDialog) {
        val currentIdentity = meta.deviceIdentity ?: VirtualDeviceIdentity.random()
        VirtualDeviceIdentityDialog(
            appName = displayName,
            cloneNumber = app.cloneNumber,
            identity = currentIdentity,
            onDismiss = { showDeviceIdDialog = false },
            onSelectPreset = { model, brand ->
                val nextId = VirtualDeviceIdentity.fromPreset(model, brand)
                onUpdateMeta(meta.copy(deviceIdentity = nextId))
                onMessage("Profil diubah ke ${model.substringBefore(" (")}")
            },
            onResetDefault = {
                onUpdateMeta(meta.copy(deviceIdentity = null))
                showDeviceIdDialog = false
                onMessage("Profil perangkat dikembalikan ke default HP")
            },
            onRandomize = {
                val nextId = VirtualDeviceIdentity.random()
                onUpdateMeta(meta.copy(deviceIdentity = nextId))
                onMessage("ID perangkat virtual diacak (${nextId.model.substringBefore(" (")})")
            }
        )
    }
}

@Composable
private fun VirtualDeviceIdentityDialog(
    appName: String,
    cloneNumber: Int,
    identity: VirtualDeviceIdentity,
    onDismiss: () -> Unit,
    onSelectPreset: (String, String) -> Unit,
    onResetDefault: () -> Unit,
    onRandomize: () -> Unit
) {
    var showFullPicker by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = PxColors.Surface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, PxColors.Border)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Identitas Perangkat Virtual",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PxColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$appName (#$cloneNumber) • Disuntikkan ke android.os.Build saat dibuka",
                    fontSize = 11.sp,
                    color = PxColors.TextMuted
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showFullPicker = true },
                    color = PxColors.SurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, PxColors.Border)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pilih Brand & Tipe HP",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PxColors.TextPrimary
                            )
                            Text(
                                text = "${DevicePresetCatalog.brands.size} brand • ${DevicePresetCatalog.allModels.size} tipe tersedia",
                                fontSize = 11.sp,
                                color = PxColors.TextMuted
                            )
                        }
                        Icon(PxIcons.ChevronRight, contentDescription = null, tint = PxColors.TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    color = PxColors.SurfaceElevated,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, PxColors.Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                        DeviceIdRow("Model HP", identity.model, mono = false)
                        HorizontalDivider(color = PxColors.Divider)
                        DeviceIdRow("Brand", identity.brand, mono = false)
                        HorizontalDivider(color = PxColors.Divider)
                        DeviceIdRow("Android ID", identity.androidId, mono = true)
                        HorizontalDivider(color = PxColors.Divider)
                        DeviceIdRow("IMEI", identity.imei, mono = true)
                        HorizontalDivider(color = PxColors.Divider)
                        DeviceIdRow("MAC Address", identity.macAddress, mono = true)
                        HorizontalDivider(color = PxColors.Divider)
                        DeviceIdRow("Build ID", identity.buildId, mono = true)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val s = PxStr.current
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(0.85f).height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PxColors.SurfaceElevated)
                    ) {
                        Text(s.close, color = PxColors.TextPrimary, fontWeight = FontWeight.Medium, maxLines = 1)
                    }
                    Button(
                        onClick = onRandomize,
                        modifier = Modifier.weight(1.25f).height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PxColors.Primary,
                            contentColor = PxColors.OnPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.randomizeIdBtn, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onResetDefault)
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Gunakan Perangkat Asli (Nonaktifkan Spoof)",
                        fontSize = 11.sp,
                        color = PxColors.TextMuted
                    )
                }
            }
        }
    }

    if (showFullPicker) {
        DevicePresetPickerDialog(
            selectedFullModel = identity.model,
            showRandomOption = false,
            onDismiss = { showFullPicker = false },
            onSelectDefault = {
                showFullPicker = false
                onResetDefault()
            },
            onSelectRandom = {
                showFullPicker = false
                onRandomize()
            },
            onSelectModel = { spec ->
                showFullPicker = false
                onSelectPreset(spec.fullModel, spec.fullBrand)
            }
        )
    }
}

@Composable
fun DevicePresetPickerDialog(
    selectedFullModel: String?,
    showRandomOption: Boolean = true,
    isRandomSelected: Boolean = false,
    onDismiss: () -> Unit,
    onSelectDefault: () -> Unit,
    onSelectRandom: () -> Unit,
    onSelectModel: (DeviceModelSpec) -> Unit
) {
    var selectedBrand by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredModels = remember(selectedBrand, searchQuery) {
        DevicePresetCatalog.search(searchQuery, selectedBrand)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = PxColors.Surface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, PxColors.Border)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Pilih Brand & Tipe HP",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PxColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${DevicePresetCatalog.brands.size} brand • ${DevicePresetCatalog.allModels.size} tipe perangkat Android",
                    fontSize = 11.sp,
                    color = PxColors.TextMuted
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Quick mode row: Perangkat Asli & Acak Otomatis
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isDefaultActive = selectedFullModel == null && !isRandomSelected
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onSelectDefault),
                        color = if (isDefaultActive) PxColors.Primary else PxColors.SurfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        border = if (isDefaultActive) null else BorderStroke(1.dp, PxColors.Border)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Perangkat Asli",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDefaultActive) PxColors.OnPrimary else PxColors.TextPrimary,
                                maxLines = 1
                            )
                        }
                    }
                    if (showRandomOption) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onSelectRandom),
                            color = if (isRandomSelected) PxColors.Primary else PxColors.SurfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = if (isRandomSelected) null else BorderStroke(1.dp, PxColors.Border)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Acak per Klon",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isRandomSelected) PxColors.OnPrimary else PxColors.TextPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Search bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari model atau kode (mis. S24, ROG, POCO)...", fontSize = 12.sp, color = PxColors.TextMuted) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = PxColors.TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    },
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

                Spacer(modifier = Modifier.height(10.dp))

                // Step 1: Brand selector chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BrandChip("Semua", selectedBrand == null) { selectedBrand = null }
                    DevicePresetCatalog.brands.forEach { brand ->
                        BrandChip(brand, selectedBrand == brand) { selectedBrand = brand }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Step 2: Model list for chosen brand
                Surface(
                    color = PxColors.Background,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, PxColors.Border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 180.dp, max = 290.dp)
                ) {
                    if (filteredModels.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Tidak ada model yang cocok", fontSize = 12.sp, color = PxColors.TextMuted)
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxWidth()) {
                            items(
                                items = filteredModels,
                                key = { "${it.brand}_${it.modelCode}_${it.modelName}" }
                            ) { spec ->
                                val isChosen = selectedFullModel == spec.fullModel && !isRandomSelected
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectModel(spec) }
                                        .padding(horizontal = 14.dp, vertical = 11.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = spec.modelName,
                                            fontSize = 13.sp,
                                            fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isChosen) PxColors.RunningGreen else PxColors.TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${spec.brand} • ${spec.modelCode}",
                                            fontSize = 11.sp,
                                            color = PxColors.TextMuted,
                                            maxLines = 1
                                        )
                                    }
                                    if (isChosen) {
                                        Text("✓", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PxColors.RunningGreen)
                                    }
                                }
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    color = PxColors.Divider
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PxColors.SurfaceElevated)
                ) {
                    Text(PxStr.current.close, color = PxColors.TextPrimary, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun BrandChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .height(30.dp)
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClick),
        color = if (active) PxColors.Primary else PxColors.SurfaceElevated,
        shape = RoundedCornerShape(9.dp),
        border = if (active) null else BorderStroke(1.dp, PxColors.Border)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                color = if (active) PxColors.OnPrimary else PxColors.TextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DeviceIdRow(
    label: String,
    value: String,
    mono: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = PxColors.TextMuted
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default,
            color = PxColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickSheetAction(
    label: String,
    primary: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        color = if (primary) PxColors.Primary else PxColors.BadgeIdleBg,
        shape = RoundedCornerShape(10.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (primary) PxColors.OnPrimary else PxColors.TextPrimary
            )
        }
    }
}

@Composable
private fun SheetOptionRow(
    title: String,
    trailing: String,
    textColor: Color = PxColors.TextPrimary,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 13.sp, color = textColor)
        if (trailing.isNotEmpty()) {
            Text(trailing, fontSize = 12.sp, color = PxColors.TextSecondary)
        }
    }
}

@Composable
private fun SheetDivider() {
    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = PxColors.Divider)
}

@Composable
private fun SimpleTextInputDialog(
    title: String,
    initialValue: String,
    placeholder: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var value by remember { mutableStateOf(initialValue) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = PxColors.Surface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, PxColors.Border)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = PxColors.TextPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    placeholder = { Text(placeholder, color = PxColors.TextMuted) },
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
                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PxColors.SurfaceElevated)
                    ) { Text("Batal", color = PxColors.TextPrimary) }
                    Button(
                        onClick = { onSave(value.trim()) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PxColors.Primary,
                            contentColor = PxColors.OnPrimary
                        )
                    ) { Text("Simpan", fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }
}
