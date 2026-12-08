package com.pratamax.pxclone.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.pratamax.pxclone.core.storage.DeviceModelSpec
import com.pratamax.pxclone.data.AppRepository
import com.pratamax.pxclone.data.InstalledAppItem
import com.pratamax.pxclone.ui.components.AddFilterChip
import com.pratamax.pxclone.ui.components.PxIcons
import com.pratamax.pxclone.ui.components.SectionLabel
import com.pratamax.pxclone.ui.components.SegmentedTabItem
import com.pratamax.pxclone.ui.components.SkeletonAppListPlaceholder
import com.pratamax.pxclone.ui.theme.PxColors
import com.pratamax.pxclone.ui.theme.PxStr

enum class AddAppFilter {
    USER,
    SYSTEM,
    ALL
}

@Composable
fun AddCloneScreen(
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
    val s = PxStr.current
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
                Text(s.addCloneTitle, style = MaterialTheme.typography.headlineSmall, color = PxColors.TextPrimary)
                Text("$userCount ${s.addCloneSubSuffix}", style = MaterialTheme.typography.labelMedium, color = PxColors.TextMuted)
            }
        }

        SectionLabel(s.secManualInstall)

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onPickApkFile),
            color = PxColors.Surface,
            shape = RoundedCornerShape(14.dp)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(PxColors.SurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(PxIcons.CloudUpload, contentDescription = null, tint = PxColors.TextPrimary, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(s.installFromApkTitle, style = MaterialTheme.typography.titleMedium, color = PxColors.TextPrimary)
                    Text(
                        s.installFromApkSub,
                        style = MaterialTheme.typography.labelMedium,
                        color = PxColors.TextMuted
                    )
                }
                Icon(PxIcons.ChevronRight, contentDescription = null, tint = PxColors.TextMuted)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            placeholder = { Text(s.searchAppPlaceholder, color = PxColors.TextMuted) },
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

        Surface(
            color = PxColors.Surface,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SegmentedTabItem("${s.tabUser} ($userCount)", filter == AddAppFilter.USER, Modifier.weight(1f)) {
                    onFilterChange(AddAppFilter.USER)
                }
                SegmentedTabItem("${s.tabSystem} ($systemCount)", filter == AddAppFilter.SYSTEM, Modifier.weight(1f)) {
                    onFilterChange(AddAppFilter.SYSTEM)
                }
                SegmentedTabItem("${s.tabAll} ($allCount)", filter == AddAppFilter.ALL, Modifier.weight(1f)) {
                    onFilterChange(AddAppFilter.ALL)
                }
            }
        }

        SectionLabel(s.secInstalledApps)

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
                                color = PxColors.Divider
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
                Icon(PxIcons.Apps, contentDescription = null, tint = PxColors.TextMuted)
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
            Text(PxStr.current.btnAddClone, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Immutable
data class CloneCreationOptions(
    val count: Int = 1,
    val enableGms: Boolean = false,
    val customName: String = "",
    val folder: String = "",
    val colorTagHex: String = "",
    val isPinned: Boolean = false,
    val isLocked: Boolean = false,
    val devicePreset: DeviceModelSpec? = null,
    val randomizeDevicePerClone: Boolean = false
)

@Composable
fun BatchCloneDialog(
    app: InstalledAppItem,
    repository: AppRepository,
    folders: List<String>,
    gmsSupported: Boolean,
    defaultEnableGms: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (CloneCreationOptions) -> Unit
) {
    var countText by remember { mutableStateOf("1") }
    var enableGms by remember(defaultEnableGms) { mutableStateOf(defaultEnableGms && gmsSupported) }
    var showAdvanced by remember { mutableStateOf(false) }
    var customName by remember { mutableStateOf("") }
    var selectedFolder by remember { mutableStateOf("") }
    var selectedColorHex by remember { mutableStateOf("") }
    var isPinned by remember { mutableStateOf(false) }
    var isLocked by remember { mutableStateOf(false) }
    var devicePreset by remember { mutableStateOf<DeviceModelSpec?>(null) }
    var randomizeDevice by remember { mutableStateOf(false) }
    var showDevicePicker by remember { mutableStateOf(false) }

    val count = countText.toIntOrNull()?.coerceAtLeast(1) ?: 1

    val iconBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = app.packageName) {
        value = repository.loadAppIcon(app.packageName)
    }

    val colorChoices = remember {
        listOf("", "#22C55E", "#3B82F6", "#F59E0B", "#EF4444", "#A855F7", "#EC4899", "#06B6D4")
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = PxColors.Surface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, PxColors.Border)
        ) {
            val s = PxStr.current
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(s.batchTitle, style = MaterialTheme.typography.headlineSmall, color = PxColors.TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(s.batchSub, style = MaterialTheme.typography.bodyMedium, color = PxColors.TextSecondary)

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
                Text("Pilihan Cepat (Atau ketik bebas)", style = MaterialTheme.typography.labelMedium, color = PxColors.TextSecondary)
                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1, 5, 10, 25).forEach { preset ->
                        AddFilterChip("$preset klon", count == preset) { countText = preset.toString() }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = PxColors.SurfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(onClick = { if (count > 1) countText = (count - 1).toString() }) {
                            Icon(PxIcons.Remove, contentDescription = "Kurangi", tint = PxColors.TextPrimary)
                        }
                    }

                    OutlinedTextField(
                        value = countText,
                        onValueChange = { input ->
                            val digits = input.filter { it.isDigit() }
                            countText = digits
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.titleMedium.copy(textAlign = TextAlign.Center),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PxColors.SurfaceElevated,
                            unfocusedContainerColor = PxColors.SurfaceElevated,
                            focusedBorderColor = PxColors.Primary,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = PxColors.TextPrimary,
                            unfocusedTextColor = PxColors.TextPrimary
                        )
                    )

                    Surface(
                        color = PxColors.SurfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(onClick = { countText = (count + 1).toString() }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Tambah", tint = PxColors.TextPrimary)
                        }
                    }
                }

                if (gmsSupported) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        color = PxColors.Background,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PxColors.Border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { enableGms = !enableGms }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.gmsOptionTitle,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PxColors.TextPrimary
                                )
                                Text(
                                    text = s.gmsOptionSub,
                                    fontSize = 11.sp,
                                    color = PxColors.TextMuted
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = enableGms,
                                onCheckedChange = { enableGms = it },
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
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Collapsible Advanced Settings toggle
                val activeAdvancedCount = listOf(
                    customName.isNotBlank(),
                    selectedFolder.isNotBlank(),
                    selectedColorHex.isNotBlank(),
                    isPinned,
                    isLocked,
                    devicePreset != null || randomizeDevice
                ).count { it }

                Surface(
                    color = PxColors.Background,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (activeAdvancedCount > 0) PxColors.Primary.copy(alpha = 0.5f) else PxColors.Border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showAdvanced = !showAdvanced }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pengaturan Lanjutan (Advanced)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PxColors.TextPrimary
                            )
                            Text(
                                text = if (activeAdvancedCount > 0) {
                                    "$activeAdvancedCount opsi aktif • Spoof HP, Folder, Pin, Kunci"
                                } else {
                                    "Tipe HP (Spoof ID), nama, folder, warna, pin, kunci"
                                },
                                fontSize = 11.sp,
                                color = if (activeAdvancedCount > 0) PxColors.RunningGreen else PxColors.TextMuted
                            )
                        }
                        Text(
                            text = if (showAdvanced) "Tutup ▲" else "Buka ▼",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PxColors.TextSecondary
                        )
                    }
                }

                AnimatedVisibility(visible = showAdvanced) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 1. Spoof Device Picker (Brand -> Model)
                        val deviceLabel = when {
                            randomizeDevice -> "Acak per Klon (Otomatis)"
                            devicePreset != null -> "${devicePreset!!.modelName} (${devicePreset!!.brand})"
                            else -> "Perangkat Asli (Default)"
                        }
                        Surface(
                            color = PxColors.Background,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, PxColors.Border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showDevicePicker = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Tipe HP (Spoof Perangkat)", fontSize = 11.sp, color = PxColors.TextMuted)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = deviceLabel,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (devicePreset != null || randomizeDevice) PxColors.RunningGreen else PxColors.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(PxIcons.ChevronRight, contentDescription = null, tint = PxColors.TextMuted)
                            }
                        }

                        // 2. Custom Name
                        OutlinedTextField(
                            value = customName,
                            onValueChange = { customName = it },
                            label = { Text("Nama Klon Kustom (opsional)", fontSize = 11.sp) },
                            placeholder = {
                                Text(
                                    if (count > 1) "Mis. Akun Kerja (otomatis 1..$count)" else "Mis. WA Bisnis",
                                    fontSize = 12.sp,
                                    color = PxColors.TextMuted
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

                        // 3. Folder picker (if folders exist)
                        if (folders.isNotEmpty()) {
                            Column {
                                Text("Folder Tujuan", fontSize = 11.sp, color = PxColors.TextMuted)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AddFilterChip("Tanpa Folder", selectedFolder.isBlank()) { selectedFolder = "" }
                                    folders.forEach { folder ->
                                        AddFilterChip(folder, selectedFolder == folder) { selectedFolder = folder }
                                    }
                                }
                            }
                        }

                        // 4. Tag Warna
                        Column {
                            Text("Tag Warna", fontSize = 11.sp, color = PxColors.TextMuted)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                colorChoices.forEach { hex ->
                                    val isChosen = selectedColorHex == hex
                                    val fillColor = if (hex.isEmpty()) PxColors.SurfaceElevated
                                    else Color(android.graphics.Color.parseColor(hex))
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(fillColor)
                                            .border(
                                                width = if (isChosen) 2.5.dp else 1.dp,
                                                color = if (isChosen) PxColors.Primary else PxColors.Border,
                                                shape = CircleShape
                                            )
                                            .clickable { selectedColorHex = hex },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (hex.isEmpty()) {
                                            Text("×", fontSize = 11.sp, color = PxColors.TextMuted)
                                        }
                                    }
                                }
                            }
                        }

                        // 5. Pin & Lock toggles
                        Surface(
                            color = PxColors.Background,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, PxColors.Border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { isPinned = !isPinned }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Sematkan di Atas (Pin ★)",
                                        fontSize = 12.sp,
                                        color = PxColors.TextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Switch(
                                        checked = isPinned,
                                        onCheckedChange = { isPinned = it },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = PxColors.OnPrimary,
                                            checkedTrackColor = PxColors.Primary,
                                            uncheckedThumbColor = PxColors.TextMuted,
                                            uncheckedTrackColor = PxColors.SurfaceElevated,
                                            uncheckedBorderColor = Color.Transparent
                                        )
                                    )
                                }
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp), color = PxColors.Divider)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { isLocked = !isLocked }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Kunci Biometrik / PIN",
                                        fontSize = 12.sp,
                                        color = PxColors.TextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Switch(
                                        checked = isLocked,
                                        onCheckedChange = { isLocked = it },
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
                        Text(s.cancel, color = PxColors.TextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onConfirm(
                                CloneCreationOptions(
                                    count = count,
                                    enableGms = enableGms,
                                    customName = customName.trim(),
                                    folder = selectedFolder,
                                    colorTagHex = selectedColorHex,
                                    isPinned = isPinned,
                                    isLocked = isLocked,
                                    devicePreset = devicePreset,
                                    randomizeDevicePerClone = randomizeDevice
                                )
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PxColors.Primary,
                            contentColor = PxColors.OnPrimary
                        )
                    ) {
                        Text("${s.batchConfirmPrefix} ($count)", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    if (showDevicePicker) {
        DevicePresetPickerDialog(
            selectedFullModel = devicePreset?.fullModel,
            showRandomOption = true,
            isRandomSelected = randomizeDevice,
            onDismiss = { showDevicePicker = false },
            onSelectDefault = {
                devicePreset = null
                randomizeDevice = false
                showDevicePicker = false
            },
            onSelectRandom = {
                devicePreset = null
                randomizeDevice = true
                showDevicePicker = false
            },
            onSelectModel = { spec ->
                devicePreset = spec
                randomizeDevice = false
                showDevicePicker = false
            }
        )
    }
}
