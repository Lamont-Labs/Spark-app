package com.lamontlabs.spark.privacy

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.lamontlabs.spark.data.SparkDatabase
import com.lamontlabs.spark.design.SparkHeading
import com.lamontlabs.spark.design.SparkLabel
import com.lamontlabs.spark.design.sparkBackdrop
import com.lamontlabs.spark.portability.PhotoArchive
import com.lamontlabs.spark.portability.ReflectionBackup
import com.lamontlabs.spark.portability.readBackup
import com.lamontlabs.spark.reminders.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrivacyScreen(preferences: PrivacyPreferences, modifier: Modifier = Modifier) {
    val enabled by preferences.resurfacingEnabled.collectAsState(initial = false)
    val remindersEnabled by preferences.remindersEnabled.collectAsState(initial = false)
    val reminderHour by preferences.reminderHour.collectAsState(initial = 19)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var notificationDenied by rememberSaveable { mutableStateOf(false) }
    fun setReminder(enabled: Boolean) {
        scope.launch {
            preferences.setRemindersEnabled(enabled)
            ReminderScheduler.configure(context, enabled, reminderHour)
        }
    }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notificationDenied = !granted
        if (granted) setReminder(true)
    }
    val openNotificationSettings = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (Build.VERSION.SDK_INT >= 33) {
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            notificationDenied = !granted
            if (granted) setReminder(true)
        }
    }
    val backup = remember(context) { ReflectionBackup(SparkDatabase.get(context).reflectionDao()) }
    val photoArchive = remember(context) { PhotoArchive(context, SparkDatabase.get(context).reflectionDao()) }
    var message by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var showLegacyBackup by rememberSaveable { mutableStateOf(false) }
    val exportPicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            busy = true
            try {
                withContext(Dispatchers.IO) {
                    val text = backup.exportJson()
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(text) }
                        ?: error("Unable to open destination")
                }
                message = "Text reflections exported to an unencrypted JSON file. Photos stay in Spark."
            } catch (exception: Exception) { message = "Export failed: ${exception.message}" }
            finally { busy = false }
        }
    }
    val importPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            try {
                val result = withContext(Dispatchers.IO) {
                    val text = context.contentResolver.openInputStream(uri)?.use { it.readBackup() }
                        ?: error("Unable to open backup")
                    backup.importJson(text)
                }
                message = "Imported ${result.imported} reflections. Skipped ${result.skippedExisting} existing entries."
            } catch (exception: Exception) { message = "Import failed: ${exception.message}" }
            finally { busy = false }
        }
    }
    val photoExportPicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) scope.launch {
            busy = true
            try {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { photoArchive.exportTo(it) }
                        ?: error("Unable to open destination")
                }
                message = "Your complete backup is ready. Keep the unencrypted ZIP somewhere private."
            } catch (exception: Exception) { message = "Photo export failed: ${exception.message}" }
            finally { busy = false }
        }
    }
    val photoImportPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            try {
                val result = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { photoArchive.importFrom(it) }
                        ?: error("Unable to open archive")
                }
                message = "Restored ${result.imported} reflections with photos. Skipped ${result.skippedExisting} existing entries."
            } catch (exception: Exception) { message = "Photo restore failed: ${exception.message}" }
            finally { busy = false }
        }
    }
    val colors = MaterialTheme.colorScheme
    Box(modifier.fillMaxSize().sparkBackdrop(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 620.dp).fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SparkHeading("YOUR JOURNAL", "Privacy & preferences", "Your reflections stay on this device.")
            SparkLabel("DAILY PRACTICE")
            SettingSwitch("Remember past moments", "Show an older reflection on Today.", enabled) { next ->
                scope.launch { preferences.setResurfacingEnabled(next) }
            }
            HorizontalDivider(color = colors.outlineVariant)
            SettingSwitch("Daily reminder", "Receive a private notification around your preferred time.", remindersEnabled) { next ->
                notificationDenied = false
                if (next && Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else setReminder(next)
            }
            if (notificationDenied) {
                Text("Enable notifications in Android settings to receive reminders.", style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }, color = colors.primary)
                OutlinedButton(onClick = {
                    openNotificationSettings.launch(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
                }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Open notification settings") }
            }
            if (remindersEnabled) {
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(9 to "Morning", 14 to "Afternoon", 19 to "Evening").forEach { (hour, label) ->
                        FilterChip(selected = reminderHour == hour, onClick = {
                            scope.launch {
                                preferences.setReminderHour(hour)
                                ReminderScheduler.configure(context, true, hour)
                            }
                        }, modifier = Modifier.heightIn(min = 48.dp), label = { Text(label) })
                    }
                }
                Text("Notifications only carry a reminder to reflect.", style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant)
            }
            HorizontalDivider(color = colors.outlineVariant)
            SparkLabel("BACKUP & RESTORE")
            Text("Complete backup", style = MaterialTheme.typography.headlineSmall)
            Text("Save your reflections and photos in one unencrypted ZIP. Store it somewhere private. Restoring adds missing entries and keeps existing ones.",
                style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(onClick = { photoExportPicker.launch("spark-complete-backup.zip") }, enabled = !busy,
                    modifier = Modifier.heightIn(min = 48.dp)) { Text("Export ZIP") }
                OutlinedButton(onClick = { photoImportPicker.launch(arrayOf("application/zip", "application/octet-stream")) }, enabled = !busy,
                    modifier = Modifier.heightIn(min = 48.dp)) { Text("Restore ZIP") }
            }
            if (busy) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                Text("Processing backup…", modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.bodyMedium)
            }
            message?.let { Text(it, Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.bodyMedium, color = colors.primary) }
            HorizontalDivider(color = colors.outlineVariant)
            TextButton(onClick = { showLegacyBackup = !showLegacyBackup }, modifier = Modifier.heightIn(min = 48.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)) {
                Text(if (showLegacyBackup) "Hide text-only backup" else "Show text-only backup (JSON)")
            }
            if (showLegacyBackup) {
                Text("JSON stores unencrypted journal text only. Use ZIP for reflections that contain only photos. Import keeps existing entries.",
                    style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Button(onClick = { exportPicker.launch("spark-reflections.json") }, enabled = !busy,
                        modifier = Modifier.heightIn(min = 48.dp)) { Text("Export JSON") }
                    OutlinedButton(onClick = { importPicker.launch(arrayOf("application/json", "text/plain")) }, enabled = !busy,
                        modifier = Modifier.heightIn(min = 48.dp)) { Text("Import JSON") }
                }
            }
            Text("Keep a backup before uninstalling Spark or clearing its storage.", style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant)
        }
    }
}

@Composable
private fun SettingSwitch(label: String, description: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = onChange)
        .heightIn(min = 56.dp).padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}
