package io.shadowvault

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.DateFormat
import java.util.Date

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ShadowVaultApp() }
    }
}

private data class AuditResult(
    val accessible: Boolean,
    val entries: List<String>,
    val message: String,
    val checkedAt: String
)

@Composable
private fun ShadowVaultApp() {
    val bg = Color(0xFF090D18)
    val panel = Color(0xFF141C2D)
    val accent = Color(0xFF8B9CFF)
    var audit by remember { mutableStateOf<AuditResult?>(null) }
    var scanning by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    suspend fun runAudit() {
        scanning = true
        audit = withContext(Dispatchers.IO) {
            val dir = File("/data/local/tmp")
            val exists = dir.exists()
            val canRead = exists && dir.canRead()
            val files = if (canRead) dir.listFiles()?.take(100)?.map {
                val kind = if (it.isDirectory) "DIR" else "FILE"
                "$kind  ${it.name}"
            }.orEmpty() else emptyList()
            val message = when {
                !exists -> "Path is not present on this device."
                !canRead -> "Access denied for the app process. No permission was escalated."
                else -> "Read-only listing completed. Showing up to 100 entries."
            }
            AuditResult(canRead, files, message, DateFormat.getDateTimeInstance().format(Date()))
        }
        scanning = false
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = accent, background = bg, surface = panel,
        onBackground = Color(0xFFEAF0FF), onSurface = Color(0xFFEAF0FF)
    )) {
        Scaffold(containerColor = bg) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = accent.copy(alpha = .16f), shape = RoundedCornerShape(16.dp)) {
                            Icon(Icons.Rounded.Security, null, tint = accent, modifier = Modifier.padding(12.dp).size(28.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("SHADOWVAULT", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                            Text("Device diagnostics · private workspace", color = Color(0xFF9AA8C3), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                item {
                    Surface(color = panel, shape = RoundedCornerShape(22.dp)) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Device overview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            InfoRow("Android", android.os.Build.VERSION.RELEASE ?: "Unknown")
                            InfoRow("API level", android.os.Build.VERSION.SDK_INT.toString())
                            InfoRow("Architecture", android.os.Build.SUPPORTED_ABIS.firstOrNull() ?: "Unknown")
                            InfoRow("Root binary", if (File("/system/bin/su").exists() || File("/system/xbin/su").exists()) "Common su path detected" else "Not detected in common paths")
                            Text("This is an informational check, not proof of root access. Security state is never changed or spoofed.", color = Color(0xFF9AA8C3), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                item {
                    Surface(color = panel, shape = RoundedCornerShape(22.dp)) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.FolderOpen, null, tint = accent)
                                Spacer(Modifier.width(8.dp))
                                Text("/data/local/tmp audit", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Text("Read-only inspection using normal app permissions. Access may be denied on production Android builds.", color = Color(0xFF9AA8C3), style = MaterialTheme.typography.bodySmall)
                            Button(
                                onClick = { scope.launch { runAudit() } },
                                enabled = !scanning,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (scanning) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                                else Icon(Icons.Rounded.Refresh, null)
                                Spacer(Modifier.width(8.dp))
                                Text(if (scanning) "Inspecting…" else "Inspect directory")
                            }
                            audit?.let { result ->
                                HorizontalDivider(color = Color(0xFF2A3650))
                                Text(result.message, color = if (result.accessible) Color(0xFF91D9B2) else Color(0xFFFFC47A), style = MaterialTheme.typography.bodySmall)
                                Text("Checked: ${result.checkedAt}", color = Color(0xFF9AA8C3), style = MaterialTheme.typography.labelSmall)
                                if (result.entries.isEmpty()) Text("No entries available.", color = Color(0xFF9AA8C3))
                                result.entries.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
                            }
                        }
                    }
                }
                item {
                    Surface(color = panel, shape = RoundedCornerShape(22.dp)) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Storage, null, tint = accent)
                                Spacer(Modifier.width(8.dp))
                                Text("Private workspace", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Text("App-private storage belongs only to ShadowVault. It does not grant access to other apps' private data.", color = Color(0xFF9AA8C3), style = MaterialTheme.typography.bodySmall)
                            Text("Package: io.shadowvault", color = Color(0xFFEAF0FF), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                item {
                    Text("Safety: this screen does not change, move, delete, or overwrite files.", color = Color(0xFF7887A5), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color(0xFF9AA8C3))
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}
