package com.pratamax.pxclone.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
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
import com.pratamax.pxclone.ui.components.SectionLabel
import com.pratamax.pxclone.ui.theme.PxColors
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    settings: PxSettings,
    updater: GitHubUpdater,
    gmsSupported: Boolean,
    gmsInstalled: Boolean,
    gmsComponents: List<VirtualCloneItem>,
    isGmsBusy: Boolean,
    onToggleGms: (Boolean) -> Unit,
    onUpdateSettings: (PxSettings) -> Unit,
    onResetSettings: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onBack: () -> Unit,
    onAction: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var infoDialogContent by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showLogDialog by remember { mutableStateOf(false) }
    var showGmsComponentsDialog by remember { mutableStateOf(false) }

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
                val langLabel = when (settings.language) {
                    "en" -> "English"
                    "zh" -> "中文"
                    else -> "Indonesia"
                }
                SettingRowItem("Bahasa Aplikasi", "Indonesia, English, atau China", langLabel, PxColors.SurfaceElevated, PxColors.TextPrimary) {
                    val next = when (settings.language) {
                        "id" -> "en"
                        "en" -> "zh"
                        else -> "id"
                    }
                    onUpdateSettings(settings.copy(language = next))
                }
            }
        }

        SectionLabel("CADANGAN & PEMULIHAN DATA")
        Surface(color = PxColors.Surface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column {
                SettingRowItem("Cadangkan Semua Klon", "Simpan data klon, folder & memo (.pxclone)", "Cadangkan", PxColors.SurfaceElevated, PxColors.TextPrimary) {
                    onExportBackup()
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFF222222))
                SettingRowItem("Pulihkan dari Cadangan", "Pulihkan data & susunan dari .pxclone", "Pulihkan", PxColors.SurfaceElevated, PxColors.TextPrimary) {
                    onImportBackup()
                }
            }
        }

        SectionLabel("LAYANAN AKUN & GAME")
        Surface(color = PxColors.Surface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column {
                SettingToggleRowItem(
                    title = "Layanan Google Play (GMS)",
                    subtitle = when {
                        !gmsSupported -> "GMS tidak tersedia di perangkat ini"
                        isGmsBusy -> "Memproses layanan Google Play..."
                        gmsInstalled -> "Terpasang — Login Google & Play Games aktif"
                        else -> "Belum dipasang — Aktifkan untuk Login Google"
                    },
                    checked = gmsInstalled,
                    onCheckedChange = { enable ->
                        if (!gmsSupported) {
                            onAction("Perangkat tidak memiliki paket GMS yang didukung")
                        } else if (!isGmsBusy) {
                            onToggleGms(enable)
                        }
                    },
                    onInfoClick = {
                        infoDialogContent = "Layanan Google Play (GMS)" to
                            "Memasang layanan Google Play Services ke dalam ruang virtual PX-Clone agar aplikasi dan game yang memakai Login Google / Play Games dapat berjalan lancar. Paket sistem GMS disembunyikan otomatis dari Home Dashboard agar tetap rapi."
                    }
                )
                if (gmsInstalled || gmsComponents.isNotEmpty()) {
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFF222222))
                    SettingNavRowItem(
                        title = "Komponen GMS Terpasang",
                        subtitle = "${gmsComponents.size} layanan sistem Google di ruang virtual",
                        onInfoClick = null,
                        onClick = { showGmsComponentsDialog = true }
                    )
                }
            }
        }

        SectionLabel("KEAMANAN & ANTI-BLOKIR")
        Surface(color = PxColors.Surface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column {
                SettingToggleRowItem(
                    title = "Samarkan Root",
                    subtitle = "Cegah deteksi root pada bank & game",
                    checked = settings.hideRoot,
                    onCheckedChange = { onUpdateSettings(settings.copy(hideRoot = it)) },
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
                    onClick = { onAction("Brankas Rahasia siap digunakan") }
                )
            }
        }

        SectionLabel("KINERJA, NOTIFIKASI & LAYAR")
        Surface(color = PxColors.Surface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column {
                SettingToggleRowItem(
                    title = "Notifikasi Latar Belakang",
                    subtitle = "Jaga mesin aktif agar chat lebih andal",
                    checked = settings.bgNotification,
                    onCheckedChange = { onUpdateSettings(settings.copy(bgNotification = it)) },
                    onInfoClick = {
                        infoDialogContent = "Notifikasi Latar Belakang" to
                            "Menjaga layanan PX-Clone tetap aktif di latar belakang agar pesan dari aplikasi klon masuk tepat waktu."
                    }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFF222222))
                SettingToggleRowItem(
                    title = "Mode Tetap Aktif (Background)",
                    subtitle = "Jaga klon terakhir agar tidak restart",
                    checked = settings.keepAlive,
                    onCheckedChange = { onUpdateSettings(settings.copy(keepAlive = it)) },
                    onInfoClick = {
                        infoDialogContent = "Mode Tetap Aktif" to
                            "Menjaga klon yang terakhir digunakan tetap tersimpan di memori agar tidak memuat ulang saat berpindah aplikasi."
                    }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFF222222))
                SettingToggleRowItem(
                    title = "Izinkan Tangkapan Layar",
                    subtitle = "Buka blokir screenshot di aplikasi klon",
                    checked = settings.allowScreenshot,
                    onCheckedChange = { onUpdateSettings(settings.copy(allowScreenshot = it)) },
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
                SettingRowItem(
                    title = "Periksa Pembaruan",
                    subtitle = "Versi saat ini: v${BuildConfig.VERSION_NAME} (GitHub)",
                    badge = if (isCheckingUpdate) "Cek..." else "Periksa",
                    badgeBg = PxColors.SurfaceElevated,
                    badgeFg = PxColors.TextPrimary
                ) {
                    if (isCheckingUpdate) return@SettingRowItem
                    isCheckingUpdate = true
                    scope.launch {
                        val result = updater.checkLatestRelease()
                        isCheckingUpdate = false
                        result.onSuccess { release ->
                            availableRelease = release
                        }.onFailure { err ->
                            DiagnosticLogger.log("UPDATER", err.message ?: "Gagal cek update")
                            onAction(err.message ?: "Gagal memeriksa pembaruan")
                        }
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFF222222))
                SettingNavRowItem(
                    title = "Log Diagnostik",
                    subtitle = "Lihat catatan proses klon & pembaruan",
                    onInfoClick = null,
                    onClick = { showLogDialog = true }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFF222222))
                SettingRowItem("Kembalikan ke Default", "Reset preferensi. Data klon tetap aman.", "Reset", PxColors.SurfaceElevated, PxColors.Accent) {
                    onResetSettings()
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
                                        HorizontalDivider(color = Color(0xFF1F1F1F))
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
