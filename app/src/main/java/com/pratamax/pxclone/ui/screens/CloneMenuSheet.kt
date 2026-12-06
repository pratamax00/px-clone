package com.pratamax.pxclone.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.pratamax.pxclone.core.engine.VirtualCloneItem
import com.pratamax.pxclone.core.storage.CloneMeta
import com.pratamax.pxclone.core.storage.VirtualDeviceIdentity
import com.pratamax.pxclone.ui.components.SectionLabel
import com.pratamax.pxclone.ui.theme.PxColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloneMenuSheet(
    app: VirtualCloneItem,
    meta: CloneMeta,
    folders: List<String>,
    gmsSupported: Boolean,
    isGmsBusy: Boolean,
    onDismiss: () -> Unit,
    onUpdateMeta: (CloneMeta) -> Unit,
    onToggleCloneGms: (Boolean) -> Unit,
    onClonePlusOne: () -> Unit,
    onBatchClone: () -> Unit,
    onStopClone: () -> Unit,
    onUninstall: () -> Unit,
    onMessage: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showRenameDialog by remember { mutableStateOf(false) }
    var showMemoDialog by remember { mutableStateOf(false) }
    var showFolderPicker by remember { mutableStateOf(false) }
    var showDeviceIdDialog by remember { mutableStateOf(false) }

    val displayName = meta.customName.ifBlank { app.label }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF121212),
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
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(displayName, style = MaterialTheme.typography.titleMedium, color = PxColors.TextPrimary)
                            Text("Klon #${app.cloneNumber} • ${app.packageName}", fontSize = 11.sp, color = PxColors.TextMuted)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        QuickSheetAction("Warna", false, Modifier.weight(1f)) {
                            onMessage("Tag warna klon diperbarui")
                        }
                        QuickSheetAction("Klon +1", true, Modifier.weight(1f)) {
                            onDismiss()
                            onClonePlusOne()
                        }
                        QuickSheetAction("Ganti Nama", false, Modifier.weight(1f)) {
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
                        Text("Klon Banyak", style = MaterialTheme.typography.titleMedium, color = PxColors.TextPrimary)
                        Text("Buat berapa pun tanpa batas", fontSize = 11.sp, color = PxColors.TextMuted)
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = PxColors.TextMuted)
                }
            }

            SectionLabel("PENGATURAN APLIKASI")
            Surface(color = PxColors.SurfaceElevated, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column {
                    SheetOptionRow("Pindah Folder", meta.folder.ifBlank { "Tanpa folder" }) { showFolderPicker = true }
                    SheetDivider()
                    SheetOptionRow("Catatan Akun / Memo", if (meta.memo.isBlank()) "Tulis" else "Lihat") { showMemoDialog = true }
                    SheetDivider()
                    SheetOptionRow("Kunci Sandi (PIN / Biometrik)", if (meta.isLocked) "Aktif" else "Mati") {
                        onUpdateMeta(meta.copy(isLocked = !meta.isLocked))
                        onMessage(if (!meta.isLocked) "Kunci klon diaktifkan" else "Kunci klon dimatikan")
                    }
                    SheetDivider()
                    SheetOptionRow("Sembunyikan ke Brankas Rahasia", if (meta.isHiddenInVault) "Tersembunyi" else "") {
                        onUpdateMeta(meta.copy(isHiddenInVault = !meta.isHiddenInVault))
                        onMessage("Dipindahkan ke Brankas Rahasia")
                        onDismiss()
                    }
                    SheetDivider()
                    SheetOptionRow("Perbarui Klon (Re-Clone)", "") {
                        onMessage("Re-clone tanpa hapus login tersedia di Fase 3B")
                    }
                }
            }

            SectionLabel("KINERJA & RESET")
            Surface(color = PxColors.SurfaceElevated, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column {
                    SheetOptionRow(
                        title = "Layanan Google Play (GMS)",
                        trailing = when {
                            !gmsSupported -> "Tidak tersedia"
                            isGmsBusy -> "Memproses..."
                            app.hasGms -> "Aktif"
                            else -> "Mati"
                        }
                    ) {
                        if (!gmsSupported) {
                            onMessage("Perangkat tidak memiliki paket GMS yang didukung")
                        } else if (!isGmsBusy) {
                            onToggleCloneGms(!app.hasGms)
                        }
                    }
                    SheetDivider()
                    SheetOptionRow(
                        title = "ID Perangkat",
                        trailing = meta.deviceIdentity?.model?.substringBefore(" (") ?: "Acak / Default"
                    ) {
                        if (meta.deviceIdentity == null) {
                            onUpdateMeta(meta.copy(deviceIdentity = VirtualDeviceIdentity.random()))
                        }
                        showDeviceIdDialog = true
                    }
                    SheetDivider()
                    SheetOptionRow("Hentikan Paksa Klon Ini", if (app.isRunning) "Berjalan" else "") {
                        onDismiss()
                        onStopClone()
                    }
                    SheetDivider()
                    SheetOptionRow("Hapus Klon", "", textColor = PxColors.Destructive) {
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
                        SheetOptionRow(folder, if (meta.folder == folder) "Aktif" else "") {
                            onUpdateMeta(meta.copy(folder = folder))
                            showFolderPicker = false
                            onMessage("Dipindahkan ke folder \"$folder\"")
                        }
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
    onRandomize: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = PxColors.Surface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, PxColors.Border)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Identitas Perangkat Virtual",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PxColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$appName (#$cloneNumber)",
                    fontSize = 12.sp,
                    color = PxColors.TextMuted
                )

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    color = PxColors.SurfaceElevated,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFF262626)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                        DeviceIdRow("Model HP", identity.model, mono = false)
                        HorizontalDivider(color = Color(0xFF262626))
                        DeviceIdRow("Brand", identity.brand, mono = false)
                        HorizontalDivider(color = Color(0xFF262626))
                        DeviceIdRow("Android ID", identity.androidId, mono = true)
                        HorizontalDivider(color = Color(0xFF262626))
                        DeviceIdRow("IMEI", identity.imei, mono = true)
                        HorizontalDivider(color = Color(0xFF262626))
                        DeviceIdRow("MAC Address", identity.macAddress, mono = true)
                        HorizontalDivider(color = Color(0xFF262626))
                        DeviceIdRow("Build ID", identity.buildId, mono = true)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(0.9f).height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF242424))
                    ) {
                        Text("Tutup", color = PxColors.TextPrimary, fontWeight = FontWeight.Medium)
                    }
                    Button(
                        onClick = onRandomize,
                        modifier = Modifier.weight(1.3f).height(44.dp),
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
                        Text("Acak ID Baru", fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }
            }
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
        color = if (primary) PxColors.Primary else Color(0xFF262626),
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
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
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
    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFF262626))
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
