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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.semantics.heading
import java.time.format.DateTimeFormatter
import com.lamontlabs.spark.design.sparkBackdrop
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.lamontlabs.spark.data.ReflectionEntity
import com.lamontlabs.spark.design.SparkPalette
import com.lamontlabs.spark.prompts.PromptLibrary
import com.lamontlabs.spark.media.PrivatePhotoStore
import java.time.LocalDate
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReflectionEditor(
    kind: String,
    repository: ReflectionRepository,
    onSaved: () -> Unit,
    onCancel: () -> Unit,
    reflection: ReflectionEntity? = null
) {
    val context = LocalContext.current
    val photoStore = remember(context) { PrivatePhotoStore(context) }
    val originalPhoto = reflection?.photoId
    val originalBody = reflection?.body.orEmpty()
    val originalMood = reflection?.mood
    var selectedPhoto by rememberSaveable(kind, reflection?.id) { mutableStateOf(originalPhoto) }
    var body by rememberSaveable(kind, reflection?.id) { mutableStateOf(originalBody) }
    var mood by rememberSaveable(kind, reflection?.id) { mutableStateOf(originalMood) }
    var saving by remember { mutableStateOf(false) }
    var importing by remember { mutableStateOf(false) }
    var confirmDiscard by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    fun removeDraft(photoId: String?) {
        if (photoId != null && photoId != originalPhoto) {
            scope.launch(start = CoroutineStart.UNDISPATCHED) {
                withContext(NonCancellable) { repository.discardDraftPhoto(photoId) }
            }
        }
    }
    val requestBack: () -> Unit = {
        if (!saving && !importing) {
            if (body != originalBody || mood != originalMood || selectedPhoto != originalPhoto) confirmDiscard = true
            else onCancel()
        }
    }
    BackHandler(onBack = requestBack)
    if (confirmDiscard) AlertDialog(
        onDismissRequest = { confirmDiscard = false },
        title = { Text(if (reflection == null) "Discard this reflection?" else "Discard your changes?") },
        text = { Text(if (reflection == null) "This draft hasn’t been saved." else "Your journal will keep the saved version.") },
        confirmButton = { TextButton(onClick = {
            removeDraft(selectedPhoto)
            onCancel()
        }) { Text("Discard") } },
        dismissButton = { TextButton(onClick = { confirmDiscard = false }) { Text("Keep writing") } }
    )
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            importing = true
            scope.launch {
                var pendingPhoto: String? = null
                try {
                    withContext(Dispatchers.IO) {
                        pendingPhoto = photoStore.importPhoto(uri)
                    }
                    removeDraft(selectedPhoto)
                    selectedPhoto = pendingPhoto
                    pendingPhoto = null
                    error = null
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    error = "Could not attach this photo. Choose a smaller image (15 MB maximum)."
                } finally {
                    pendingPhoto?.let { draft ->
                        withContext(NonCancellable) { repository.discardDraftPhoto(draft) }
                    }
                    importing = false
                }
            }
        }
    }
    val date = reflection?.let { runCatching { LocalDate.parse(it.reflectionDate) }.getOrNull() } ?: LocalDate.now()
    val prompt = if (reflection == null) PromptLibrary.daily(kind, date) else reflection.promptId?.let(PromptLibrary::byId)
    val label = if (kind == "GRATITUDE") "Gratitude" else "Daily Win"
    Box(Modifier.fillMaxSize().sparkBackdrop().safeDrawingPadding().imePadding(),
        contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 620.dp).fillMaxSize().padding(horizontal = 20.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = requestBack, enabled = !saving && !importing) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Go back")
                }
                Spacer(Modifier.width(8.dp))
                Text(date.format(DateTimeFormatter.ofPattern("EEEE, MMMM d")),
                    style = MaterialTheme.typography.labelLarge, color = SparkPalette.MutedBlue)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(label, style = MaterialTheme.typography.labelLarge, color = SparkPalette.Apricot)
                Text(if (reflection != null) "Edit reflection" else prompt?.text
                    ?: if (kind == "GRATITUDE") "What are you grateful for today?" else "What did you accomplish today?",
                    Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge, color = SparkPalette.Ice)
                if (reflection != null && prompt != null) {
                    Text(prompt.text, style = MaterialTheme.typography.bodyMedium, color = SparkPalette.MutedBlue)
                }
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it; error = null },
                    label = { Text("Your reflection") },
                    minLines = 4,
                    maxLines = 12,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SparkPalette.NightCard,
                        unfocusedContainerColor = SparkPalette.NightCard
                    ),
                    textStyle = MaterialTheme.typography.bodyLarge,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !saving && !importing
                )
                Text("Mood (optional)", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Calm", "Happy", "Proud", "Hopeful", "Tough").forEach { option ->
                        FilterChip(
                            selected = mood == option,
                            onClick = { mood = if (mood == option) null else option },
                            label = { Text(option) },
                            modifier = Modifier.heightIn(min = 48.dp),
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SparkPalette.Cyan, selectedLabelColor = SparkPalette.Void, labelColor = SparkPalette.MutedBlue),
                            enabled = !saving && !importing
                        )
                    }
                }
                OutlinedButton(onClick = { picker.launch("image/*") }, enabled = !saving && !importing,
                    modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(if (importing) "Attaching photo…" else if (selectedPhoto == null) "Attach a photo (optional)" else "Replace attached photo")
                }
                if (selectedPhoto != null) {
                    Text("Photo attached", style = MaterialTheme.typography.bodySmall, color = SparkPalette.Cyan)
                    OutlinedButton(onClick = {
                        removeDraft(selectedPhoto)
                        selectedPhoto = null
                    }, enabled = !saving && !importing) {
                        Text("Remove photo")
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(Modifier.fillMaxWidth().padding(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                    if (reflection == null) {
                                        repository.create(kind, body, date, mood = mood, photoId = selectedPhoto, promptId = prompt?.id)
                                        onSaved()
                                    } else if (repository.update(reflection, body, mood, selectedPhoto)) {
                                        onSaved()
                                    } else {
                                        error = "This reflection changed while you were editing. Reopen it to see the latest version."
                                    }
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
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    if (saving) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Text(if (reflection == null) "Save to journal" else "Save changes")
                    }
                }
            }
        }
    }
}
