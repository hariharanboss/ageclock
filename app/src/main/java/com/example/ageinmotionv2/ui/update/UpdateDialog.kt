package com.example.ageinmotionv2.ui.update

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ageinmotionv2.BuildConfig
import com.example.ageinmotionv2.update.AppReleaseInfo
import com.example.ageinmotionv2.update.DownloadState
import java.util.Locale

@Composable
fun UpdateDialog(
    release: AppReleaseInfo,
    downloadState: DownloadState,
    needsInstallPermission: Boolean,
    onStartDownload: () -> Unit,
    onInstallNow: () -> Unit,
    onOpenPermissionSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sizeMb = if (release.apkSizeBytes > 0) {
        String.format(Locale.US, "%.1f MB", release.apkSizeBytes / (1024.0 * 1024.0))
    } else {
        "APK"
    }

    val isDownloading = downloadState is DownloadState.Downloading || downloadState is DownloadState.Verifying

    AlertDialog(
        onDismissRequest = { if (!isDownloading) onDismiss() },
        title = {
            Column {
                Text(
                    text = "Update Available",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "v${BuildConfig.VERSION_NAME} → ${release.tagName} ($sizeMb)",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (release.releaseNotes.isNotBlank()) {
                    val headingColor = MaterialTheme.colorScheme.primary
                    val emphasisColor = MaterialTheme.colorScheme.onSurface
                    val codeColor = MaterialTheme.colorScheme.onSurface
                    val codeBg = MaterialTheme.colorScheme.surfaceContainerHigh
                    val formattedNotes = remember(
                        release.releaseNotes,
                        headingColor,
                        emphasisColor,
                        codeColor,
                        codeBg
                    ) {
                        formatReleaseNotes(
                            markdown = release.releaseNotes,
                            headingColor = headingColor,
                            emphasisColor = emphasisColor,
                            codeColor = codeColor,
                            codeBackground = codeBg
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 200.dp)
                    ) {
                        Text(
                            text = formattedNotes,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.5.sp,
                                lineHeight = 19.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(12.dp)
                                .verticalScroll(rememberScrollState())
                        )
                    }
                } else {
                    Text(
                        text = "A new release of AgeClock is ready to install. Your birth date and widget settings will be preserved.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                when (downloadState) {
                    is DownloadState.Downloading -> {
                        val progress = if (downloadState.totalBytes > 0) {
                            (downloadState.bytesRead.toFloat() / downloadState.totalBytes.toFloat()).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        val readMb = downloadState.bytesRead / (1024.0 * 1024.0)
                        val totalMb = downloadState.totalBytes / (1024.0 * 1024.0)
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Downloading APK…",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (downloadState.totalBytes > 0) {
                                        String.format(Locale.US, "%.1f / %.1f MB", readMb, totalMb)
                                    } else {
                                        String.format(Locale.US, "%.1f MB", readMb)
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            if (downloadState.totalBytes > 0) {
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    strokeCap = StrokeCap.Round
                                )
                            } else {
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }
                    }

                    DownloadState.Verifying -> {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Verifying SHA-256 signature…",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }

                    is DownloadState.ReadyToInstall -> {
                        if (needsInstallPermission) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Allow \"Install unknown apps\" for AgeClock once in Android Settings so it can apply updates directly.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        } else {
                            Text(
                                text = "Verified and ready to install.",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    is DownloadState.Failed -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = downloadState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                                TextButton(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(release.htmlUrl))
                                        context.startActivity(intent)
                                    }
                                ) {
                                    Text("Open release in browser", fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    DownloadState.Idle -> Unit
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isDownloading) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Later")
                    }
                }

                when (downloadState) {
                    DownloadState.Idle,
                    is DownloadState.Failed -> {
                        Button(
                            onClick = onStartDownload,
                            modifier = Modifier.weight(1.3f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (downloadState is DownloadState.Failed) "Retry" else "Update Now")
                        }
                    }

                    is DownloadState.Downloading,
                    DownloadState.Verifying -> {
                        Button(
                            onClick = {},
                            enabled = false,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Downloading…")
                        }
                    }

                    is DownloadState.ReadyToInstall -> {
                        if (needsInstallPermission) {
                            Button(
                                onClick = onOpenPermissionSettings,
                                modifier = Modifier.weight(1.4f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Allow & Install")
                            }
                        } else {
                            Button(
                                onClick = onInstallNow,
                                modifier = Modifier.weight(1.3f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Install")
                            }
                        }
                    }
                }
            }
        }
    )
}
