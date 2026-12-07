package com.lamontlabs.spark.editor

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.semantics.heading
import java.time.format.DateTimeFormatter
import com.lamontlabs.spark.design.sparkBackdrop
import kotlinx.coroutines.CancellationException
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lamontlabs.spark.data.ReflectionRepository
import com.lamontlabs.spark.design.SparkPalette
import com.lamontlabs.spark.prompts.PromptLibrary
import com.lamontlabs.spark.media.PrivatePhotoStore
import java.time.LocalDate
import kotlinx.coroutines.launch

@Composable
fun ReflectionEditor(
    kind: String,
    repository: ReflectionRepository,
    onSaved: () -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val photoStore = androidx.compose.runtime.remember(context) { PrivatePhotoStore(context) }
    var selectedPhoto by rememberSaveable(kind) { mutableStateOf<String?>(null) }
    var body by rememberSaveable(kind) { mutableStateOf("") }
    var mood by rememberSaveable(kind) { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var importing by remember { mutableStateOf(false) }
    var confirmDiscard by rememberSaveable { mutableStateOf(false) }
    val requestBack: () -> Unit = {
        if(!saving && !importing) {
            if(body.isNotBlank() || mood != null || selectedPhoto != null) confirmDiscard = true
            else onCancel()
        }
    }
    BackHandler(onBack = requestBack)
    if(confirmDiscard) AlertDialog(
        onDismissRequest = { confirmDiscard = false },
        title = { Text("Discard this reflection?") },
        text = { Text("It hasn’t been saved to your journal.") },
        confirmButton = { TextButton(onClick = {
            selectedPhoto?.let { photoStore.delete(it) }
            onCancel()
        }) { Text("Discard") } },
        dismissButton = { TextButton(onClick = { confirmDiscard = false }) { Text("Keep writing") } }
    )
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            importing = true
            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                try {
                    val imported = photoStore.importPhoto(uri)
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        selectedPhoto?.let { photoStore.delete(it) }
                        selectedPhoto = imported
                        error = null
                    }
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        error = "Could not attach this photo. Choose a smaller image (15 MB maximum)."
                    }
                } finally {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable + kotlinx.coroutines.Dispatchers.Main) { importing = false }
                }
            }
        }
    }
    val prompt = PromptLibrary.daily(kind, LocalDate.now())
    val label = if (kind == "GRATITUDE") "Gratitude" else "Daily Win"
    Column(
        modifier = Modifier.fillMaxSize().sparkBackdrop().safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = requestBack, enabled = !saving && !importing) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = "Go back")
            }
            Spacer(Modifier.width(8.dp))
            Text(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d")),
                style = MaterialTheme.typography.labelLarge, color = SparkPalette.MutedBlue)
        }
        HorizontalDivider(color = SparkPalette.Hairline.copy(alpha = 0.45f))
        Text(label, style = MaterialTheme.typography.labelLarge, color = SparkPalette.Apricot)
        Text(prompt?.text ?: if (kind == "GRATITUDE") "What are you grateful for today?" else "What did you accomplish today?",
            Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge, color = SparkPalette.Ice)
        OutlinedTextField(
            value = body,
            onValueChange = { body = it; error = null },
            label = { Text("Your reflection") },
            minLines = 5,
            textStyle = MaterialTheme.typography.bodyLarge,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth(),
            enabled = !saving && !importing
        )
        Text("Mood (optional)", style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Calm", "Happy", "Proud", "Hopeful", "Tough").forEach { option ->
                FilterChip(
                    selected = mood == option,
                    onClick = { mood = if (mood == option) null else option },
                    label = { Text(option) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SparkPalette.Cyan, selectedLabelColor = SparkPalette.Void, labelColor = SparkPalette.MutedBlue),
                    enabled = !saving && !importing
                )
            }
        }
        OutlinedButton(onClick = { picker.launch("image/*") }, enabled = !saving && !importing) {
            Text(if (importing) "Attaching photo…" else if (selectedPhoto == null) "Attach a photo (optional)" else "Replace attached photo")
        }
        if (selectedPhoto != null) {
            Text("Photo attached", style = MaterialTheme.typography.bodySmall, color = SparkPalette.Cyan)
            OutlinedButton(onClick = { selectedPhoto?.let { photoStore.delete(it) }; selectedPhoto = null }, enabled = !saving && !importing) {
                Text("Remove photo")
            }
        }
        if (error != null) {
            Text(error!!, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }, color = MaterialTheme.colorScheme.error)
        }
        Button(
            onClick = {
                if (body.isBlank() && selectedPhoto == null) {
                    error = "Write a reflection or attach a photo before saving."
                } else if (!saving) {
                    saving = true
                    scope.launch {
                        try {
                            repository.create(kind, body, LocalDate.now(), mood = mood, photoId = selectedPhoto, promptId = prompt?.id)
                            onSaved()
                        } catch (exception: CancellationException) {
                            throw exception
                        } catch (exception: Exception) {
                            error = "Could not save. Your text is still here. Try again."
                        } finally {
                            saving = false
                        }
                    }
                }
            },
            enabled = !saving && !importing,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
        ) { if (saving) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Save to journal") }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Outlined.Lock, null, modifier = Modifier.size(14.dp), tint = SparkPalette.MutedBlue)
            Text("Private on this device", style = MaterialTheme.typography.bodySmall, color = SparkPalette.MutedBlue)
        }
    }
}
