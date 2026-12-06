package com.pratamax.pxclone.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.pratamax.pxclone.core.engine.ClonePipelineState
import com.pratamax.pxclone.ui.theme.PxColors
import java.io.File

@Composable
fun CloningProgressDialog(
    state: ClonePipelineState,
    onInstallApk: (File) -> Unit,
    onDismiss: () -> Unit
) {
    val isDone = state.stepIndex >= 3 && state.errorMessage == null
    val hasError = state.errorMessage != null

    Dialog(onDismissRequest = { if (isDone || hasError) onDismiss() }) {
        Surface(
            color = PxColors.Surface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, PxColors.Border)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = when {
                        hasError -> "Gagal Membuat Klon"
                        isDone -> "Klon Siap Dipasang"
                        else -> "Membuat Klon (${state.currentBatchIndex}/${state.totalBatchCount})"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    color = PxColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = state.targetPackage,
                    fontSize = 11.sp,
                    color = PxColors.TextMuted
                )

                Spacer(modifier = Modifier.height(16.dp))

                LinearProgressIndicator(
                    progress = { state.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = if (hasError) PxColors.Destructive else if (isDone) PxColors.RunningGreen else PxColors.Primary,
                    trackColor = PxColors.SurfaceElevated,
                    strokeCap = StrokeCap.Round
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = state.errorMessage ?: state.statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (hasError) PxColors.Destructive else PxColors.TextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                val steps = listOf(
                    "1. Ekstrak & verifikasi APK",
                    "2. Patch AndroidManifest.xml & alignment",
                    "3. Sign APK (Scheme v1/v2/v3)",
                    "4. Siap dipasang via PackageInstaller"
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    steps.forEachIndexed { idx, label ->
                        val active = idx == state.stepIndex && !isDone && !hasError
                        val completed = idx < state.stepIndex || isDone
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            completed -> PxColors.RunningGreen
                                            active -> PxColors.Primary
                                            else -> Color(0xFF3F3F46)
                                        }
                                    )
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                color = if (completed || active) PxColors.TextPrimary else PxColors.TextMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (isDone && state.outputApkFiles.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.outputApkFiles.forEachIndexed { idx, file ->
                            Button(
                                onClick = { onInstallApk(file) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PxColors.Primary,
                                    contentColor = PxColors.OnPrimary
                                )
                            ) {
                                val suffix = if (state.outputApkFiles.size > 1) " #${idx + 1}" else ""
                                Text("Pasang Klon$suffix", fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Button(
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PxColors.SurfaceElevated)
                        ) {
                            Text("Selesai", color = PxColors.TextPrimary)
                        }
                    }
                } else if (hasError) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PxColors.SurfaceElevated)
                    ) {
                        Text("Tutup", color = PxColors.TextPrimary)
                    }
                }
            }
        }
    }
}
