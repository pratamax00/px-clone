package com.pratamax.pxclone.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.pratamax.pxclone.BuildConfig
import com.pratamax.pxclone.core.engine.DiagnosticLogger
import com.pratamax.pxclone.core.engine.VirtualCloneItem
import com.pratamax.pxclone.core.storage.PxSettings
import com.pratamax.pxclone.core.updater.GitHubUpdater
import com.pratamax.pxclone.core.updater.ReleaseInfo
import com.pratamax.pxclone.ui.components.PxIcons
import com.pratamax.pxclone.ui.components.SectionLabel
import com.pratamax.pxclone.ui.theme.PxColors
import com.pratamax.pxclone.ui.theme.PxStr
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    settings: PxSettings,
    updater: GitHubUpdater,
    gmsSupported: Boolean,
    gmsComponents: List<VirtualCloneItem>,
    onUpdateSettings: (PxSettings) -> Unit,
    onResetSettings: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onBack: () -> Unit,
    onAction: (String) -> Unit
) {
    val s = PxStr.current
    val scope = rememberCoroutineScope()
    var infoDialogContent by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showLogDialog by remember { mutableStateOf(false) }
    var showGmsComponentsDialog by remember { mutableStateOf(false) }
    var showThemePicker by remember { mutableStateOf(false) }
    var showLanguagePicker by remember { mutableStateOf(false) }

    var isCheckingUpdate by remember { mutableStateOf(false) }
    var availableRelease by remember { mutableStateOf<ReleaseInfo?>(null) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }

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
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.back, tint = PxColors.TextPrimary)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                Text(s.settingsTitle, style = MaterialTheme.typography.headlineSmall, color = PxColors.TextPrimary)
                Text(s.settingsSub, style = MaterialTheme.typography.labelMedium, color = PxColors.TextMuted)
            }
        }

        Surface(
            color = PxColors.Surface,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, PxColors.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = PxColors.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = s.settingsHint,
                    fontSize = 11.sp,
                    color = PxColors.TextSecondary
                )
            }
        }

        SectionLabel(s.secAppearanceLang)
        Surface(color = PxColors.Surface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column {
                val (themeLabel, themeDesc) = when (settings.themeMode.uppercase()) {
                    "LIGHT" -> s.themeLight to "Light (#F8FAFC)"
                    "DARK" -> s.themeDark to "Dark (#0F1115)"
                    "SYSTEM" -> s.themeSystem to "Auto (System)"
                    else -> s.themeAmoled to "AMOLED (#000000)"
                }
                SettingRowItem(s.themeTitle, themeDesc, themeLabel, PxColors.Primary, PxColors.OnPrimary) {
                    showThemePicker = true
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = PxColors.Divider)
                val langLabel = when (settings.language) {
                    "en" -> "English"
                    "zh" -> "中文"
                    else -> "Indonesia"
                }
                SettingRowItem(s.langTitle, s.langSub, langLabel, PxColors.SurfaceElevated, PxColors.TextPrimary) {
                    showLanguagePicker = true
                }
            }
        }

        SectionLabel(s.secBackupRestore)
        Surface(color = PxColors.Surface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column {
                SettingRowItem(s.backupTitle, s.backupSub, s.backupBtn, PxColors.SurfaceElevated, PxColors.TextPrimary) {
                    onExportBackup()
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = PxColors.Divider)
                SettingRowItem(s.restoreTitle, s.restoreSub, s.restoreBtn, PxColors.SurfaceElevated, PxColors.TextPrimary) {
                    onImportBackup()
                }
            }
        }

        SectionLabel(s.secAccountGame)
        Surface(color = PxColors.Surface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column {
                SettingToggleRowItem(
                    title = s.defaultGmsTitle,
                    subtitle = if (!gmsSupported) {
                        "GMS tidak tersedia di perangkat ini"
                    } else if (settings.defaultGmsForNewClones) {
                        "${s.active} — GMS default ON"
                    } else {
                        "${s.off} — GMS default OFF"
                    },
                    checked = settings.defaultGmsForNewClones && gmsSupported,
                    onCheckedChange = { enable ->
                        if (!gmsSupported) {
                            onAction("Perangkat tidak memiliki paket GMS yang didukung")
                        } else {
                            onUpdateSettings(settings.copy(defaultGmsForNewClones = enable))
                        }
                    },
                    onInfoClick = {
                        infoDialogContent = s.defaultGmsTitle to
                            "Menentukan apakah pilihan Google Play Services (GMS) otomatis aktif saat membuat klon baru. Tetap bisa diubah per klon di menu opsi (⋮)."
                    }
                )
                if (gmsComponents.isNotEmpty()) {
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = PxColors.Divider)
                    SettingNavRowItem(
                        title = s.gmsComponentsTitle,
                        subtitle = "${gmsComponents.size} GMS packages",
                        onInfoClick = null,
                        onClick = { showGmsComponentsDialog = true }
                    )
                }
            }
        }

        SectionLabel(s.secSecurity)
        Surface(color = PxColors.Surface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column {
                SettingToggleRowItem(
                    title = s.hideRootTitle,
                    subtitle = s.hideRootSub,
                    checked = settings.hideRoot,
                    onCheckedChange = { onUpdateSettings(settings.copy(hideRoot = it)) },
                    onInfoClick = {
                        infoDialogContent = s.hideRootTitle to s.hideRootSub
                    }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = PxColors.Divider)
                SettingNavRowItem(
                    title = s.vaultTitle,
                    subtitle = s.vaultSub,
                    onInfoClick = null,
                    onClick = { onAction(s.vaultTitle) }
                )
            }
        }

        SectionLabel(s.secPerformance)
        Surface(color = PxColors.Surface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column {
                SettingToggleRowItem(
                    title = s.bgNotifTitle,
                    subtitle = s.bgNotifSub,
                    checked = settings.bgNotification,
                    onCheckedChange = { onUpdateSettings(settings.copy(bgNotification = it)) },
                    onInfoClick = {
                        infoDialogContent = s.bgNotifTitle to s.bgNotifSub
                    }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = PxColors.Divider)
                SettingToggleRowItem(
                    title = s.keepAliveTitle,
                    subtitle = s.keepAliveSub,
                    checked = settings.keepAlive,
                    onCheckedChange = { onUpdateSettings(settings.copy(keepAlive = it)) },
                    onInfoClick = {
                        infoDialogContent = s.keepAliveTitle to s.keepAliveSub
                    }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = PxColors.Divider)
                SettingToggleRowItem(
                    title = s.allowScreenshotTitle,
                    subtitle = s.allowScreenshotSub,
                    checked = settings.allowScreenshot,
                    onCheckedChange = { onUpdateSettings(settings.copy(allowScreenshot = it)) },
                    onInfoClick = {
                        infoDialogContent = s.allowScreenshotTitle to s.allowScreenshotSub
                    }
                )
            }
        }

        SectionLabel(s.secInfoMaintenance)
        Surface(color = PxColors.Surface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column {
                SettingRowItem(
                    title = s.checkUpdateTitle,
                    subtitle = "v${BuildConfig.VERSION_NAME} (GitHub)",
                    badge = if (isCheckingUpdate) s.checkingBtn else s.checkUpdateBtn,
                    badgeBg = PxColors.SurfaceElevated,
                    badgeFg = PxColors.TextPrimary
                ) {
                    if (isCheckingUpdate) return@SettingRowItem
                    isCheckingUpdate = true
                    scope.launch {
                        val result = updater.checkLatestRelease()
                        isCheckingUpdate = false
                        result.onSuccess { release ->
                            if (release.isNewerThanCurrent) {
                                availableRelease = release
                            } else {
                                onAction("Sudah versi terbaru (${release.tagName})")
                            }
                        }.onFailure { err ->
                            DiagnosticLogger.log("UPDATER", err.message ?: "Update check failed")
                            onAction(err.message ?: "Update check failed")
                        }
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = PxColors.Divider)
                SettingNavRowItem(
                    title = s.diagnosticLogTitle,
                    subtitle = s.diagnosticLogSub,
                    onInfoClick = null,
                    onClick = { showLogDialog = true }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = PxColors.Divider)
                SettingRowItem(s.resetDefaultTitle, s.resetDefaultSub, s.resetBtn, PxColors.SurfaceElevated, PxColors.Accent) {
                    onResetSettings()
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "PX-Clone v${BuildConfig.VERSION_NAME} • MIT Open Source • pratamax00/px-clone",
            fontSize = 11.sp,
            color = PxColors.TextMuted,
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
                    ) { Text("Mengerti", fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }

    availableRelease?.let { release ->
        Dialog(onDismissRequest = { if (!isDownloadingUpdate) availableRelease = null }) {
            Surface(
                color = PxColors.Surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, PxColors.Border)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = if (release.isNewerThanCurrent) "Pembaruan Tersedia (${release.tagName})" else "Sudah Versi Terbaru (${release.tagName})",
                        style = MaterialTheme.typography.titleMedium,
                        color = PxColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = release.changelog,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PxColors.TextSecondary,
                        maxLines = 8,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isDownloadingUpdate) {
                        Spacer(modifier = Modifier.height(14.dp))
                        LinearProgressIndicator(
                            progress = { downloadProgress },
                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(999.dp)),
                            color = PxColors.Primary,
                            trackColor = PxColors.SurfaceElevated,
                            strokeCap = StrokeCap.Round
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Mengunduh APK... ${(downloadProgress * 100).toInt()}%", fontSize = 11.sp, color = PxColors.TextMuted)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    if (release.apkDownloadUrl != null && release.isNewerThanCurrent) {
                        Button(
                            enabled = !isDownloadingUpdate,
                            onClick = {
                                isDownloadingUpdate = true
                                downloadProgress = 0f
                                scope.launch {
                                    val dl = updater.downloadApk(release.apkDownloadUrl) { p ->
                                        downloadProgress = p
                                    }
                                    isDownloadingUpdate = false
                                    dl.onSuccess { file ->
                                        availableRelease = null
                                        updater.launchApkInstaller(file)
                                    }.onFailure { err ->
                                        DiagnosticLogger.log("UPDATER", err.message ?: "Gagal download")
                                        onAction(err.message ?: "Gagal mengunduh APK")
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PxColors.Primary,
                                contentColor = PxColors.OnPrimary
                            )
                        ) { Text("Unduh & Pasang Sekarang", fontWeight = FontWeight.SemiBold) }
                    } else {
                        Button(
                            onClick = { availableRelease = null },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PxColors.Primary,
                                contentColor = PxColors.OnPrimary
                            )
                        ) { Text("Tutup", fontWeight = FontWeight.SemiBold) }
                    }
                }
            }
        }
    }

    if (showThemePicker) {
        val options = listOf(
            PickerOption("AMOLED", s.themeAmoled, "#000000 OLED Pure Black", swatchColor = Color(0xFF000000)),
            PickerOption("DARK", s.themeDark, "#0F1115 Modern Dark", swatchColor = Color(0xFF181B22)),
            PickerOption("LIGHT", s.themeLight, "#F8FAFC Clean Light", swatchColor = Color(0xFFF8FAFC)),
            PickerOption("SYSTEM", s.themeSystem, "Auto Dark / Light", swatchColor = Color(0xFF64748B))
        )
        OptionPickerDialog(
            title = s.themePickerTitle,
            options = options,
            selectedKey = settings.themeMode.uppercase(),
            closeLabel = s.close,
            onDismiss = { showThemePicker = false },
            onSelect = { key ->
                onUpdateSettings(settings.copy(themeMode = key))
                showThemePicker = false
            }
        )
    }

    if (showLanguagePicker) {
        val options = listOf(
            PickerOption("id", "Indonesia", "Bahasa Indonesia", badgeText = "ID"),
            PickerOption("en", "English", "English (US)", badgeText = "EN"),
            PickerOption("zh", "中文 (简体)", "Simplified Chinese", badgeText = "中")
        )
        OptionPickerDialog(
            title = s.langPickerTitle,
            options = options,
            selectedKey = settings.language.lowercase(),
            closeLabel = s.close,
            onDismiss = { showLanguagePicker = false },
            onSelect = { key ->
                onUpdateSettings(settings.copy(language = key))
                showLanguagePicker = false
            }
        )
    }

    if (showGmsComponentsDialog) {
        Dialog(onDismissRequest = { showGmsComponentsDialog = false }) {
            Surface(
                color = PxColors.Surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, PxColors.Border)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Komponen GMS Virtual", style = MaterialTheme.typography.titleMedium, color = PxColors.TextPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Paket sistem Google ini berjalan di latar belakang untuk Login Google & disembunyikan dari Home Dashboard.",
                        fontSize = 11.sp,
                        color = PxColors.TextMuted
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = PxColors.Background,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(240.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            if (gmsComponents.isEmpty()) {
                                Text("Belum ada komponen GMS terpasang.", fontSize = 12.sp, color = PxColors.TextMuted)
                            } else {
                                gmsComponents.forEachIndexed { idx, item ->
                                    if (idx > 0) {
                                        HorizontalDivider(color = PxColors.Divider)
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = PxColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(item.packageName, fontSize = 10.sp, color = PxColors.TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        Text(
                                            text = if (item.isRunning) "Aktif" else "Siap",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (item.isRunning) PxColors.RunningGreen else PxColors.TextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { showGmsComponentsDialog = false },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PxColors.Primary,
                            contentColor = PxColors.OnPrimary
                        )
                    ) { Text("Tutup", fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }

    if (showLogDialog) {
        Dialog(onDismissRequest = { showLogDialog = false }) {
            Surface(
                color = PxColors.Surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, PxColors.Border)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Log Diagnostik", style = MaterialTheme.typography.titleMedium, color = PxColors.TextPrimary)
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = PxColors.Background,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(220.dp)
                    ) {
                        Text(
                            text = DiagnosticLogger.dump(),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = PxColors.TextSecondary,
                            modifier = Modifier.verticalScroll(rememberScrollState()).padding(12.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { showLogDialog = false },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PxColors.Primary,
                            contentColor = PxColors.OnPrimary
                        )
                    ) { Text("Tutup", fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }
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
            Text(title, style = MaterialTheme.typography.titleMedium, color = PxColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, fontSize = 11.sp, color = PxColors.TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 84.dp)
                .height(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(badgeBg)
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(badge, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = badgeFg, maxLines = 1)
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
        Icon(PxIcons.ChevronRight, contentDescription = null, tint = PxColors.TextMuted)
    }
}

private data class PickerOption(
    val key: String,
    val label: String,
    val desc: String,
    val swatchColor: Color? = null,
    val badgeText: String? = null
)

@Composable
private fun OptionPickerDialog(
    title: String,
    options: List<PickerOption>,
    selectedKey: String,
    closeLabel: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = PxColors.Surface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, PxColors.Border)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = PxColors.TextPrimary)
                Spacer(modifier = Modifier.height(14.dp))
                Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                    options.forEach { opt ->
                        val selected = opt.key.equals(selectedKey, ignoreCase = true)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelect(opt.key) },
                            color = if (selected) PxColors.SurfaceElevated else PxColors.Background,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) PxColors.Primary else PxColors.Border
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (opt.swatchColor != null) {
                                    Surface(
                                        modifier = Modifier.size(28.dp),
                                        color = opt.swatchColor,
                                        shape = CircleShape,
                                        border = BorderStroke(1.dp, PxColors.Border)
                                    ) {}
                                    Spacer(modifier = Modifier.width(12.dp))
                                } else if (opt.badgeText != null) {
                                    Surface(
                                        modifier = Modifier.size(30.dp),
                                        color = if (selected) PxColors.Primary else PxColors.SurfaceElevated,
                                        shape = RoundedCornerShape(9.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = opt.badgeText,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) PxColors.OnPrimary else PxColors.TextPrimary
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = opt.label,
                                        fontSize = 14.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = PxColors.TextPrimary
                                    )
                                    Text(opt.desc, fontSize = 11.sp, color = PxColors.TextMuted)
                                }

                                Surface(
                                    modifier = Modifier.size(22.dp),
                                    shape = CircleShape,
                                    color = if (selected) PxColors.Primary else Color.Transparent,
                                    border = BorderStroke(1.5.dp, if (selected) PxColors.Primary else PxColors.Border)
                                ) {
                                    if (selected) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "✓",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = PxColors.OnPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PxColors.SurfaceElevated,
                        contentColor = PxColors.TextPrimary
                    )
                ) { Text(closeLabel, fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}
