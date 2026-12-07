package com.lamontlabs.spark.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamontlabs.spark.R
import com.lamontlabs.spark.design.SparkBurst
import com.lamontlabs.spark.design.SparkLandscape
import com.lamontlabs.spark.design.sparkBackdrop

private data class IntroPage(val eyebrow: String, val title: String, val description: String)
private val pages = listOf(
    IntroPage("DAILY AFFIRMATIONS", "A little light, every day.", "Find words for the day ahead and a quiet place to keep your own."),
    IntroPage("YOUR PRACTICE", "What brings you here?", "Choose what you’d like to make a little more room for."),
    IntroPage("FIRST REFLECTION", "Keep a moment.", "What lifted your spirits today? A single line is enough."),
    IntroPage("DAILY RHYTHM", "A time to pause.", "Choose whether you’d like a gentle reminder to reflect."),
    IntroPage("ALL YOURS", "Make yourself at home.", "Your reflections stay on this device. Come back whenever you want a moment to yourself.")
)

@Composable
fun FirstLightScreen(step: Int, focus: String, onFocus: (String) -> Unit, onWrite: (String) -> Unit, remindersEnabled: Boolean, reminderHour: Int, onReminderToggle: (Boolean) -> Unit, onReminderHour: (Int) -> Unit, reminderMessage: String?, onNext: () -> Unit, onBack: () -> Unit, onSkip: () -> Unit) {
    val index = step.coerceIn(pages.indices)
    val page = pages[index]
    val colors = MaterialTheme.colorScheme
    BackHandler(enabled = index > 0, onBack = onBack)
    Box(Modifier.fillMaxSize().sparkBackdrop().safeDrawingPadding().imePadding(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 560.dp).fillMaxSize().padding(horizontal = 24.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                if (index == 0) {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        SparkBurst(Modifier.size(33.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("Spark", style = MaterialTheme.typography.headlineSmall)
                    }
                } else IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                if (index < pages.lastIndex) TextButton(onClick = onSkip, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Skip introduction", color = colors.onSurfaceVariant)
                }
            }
            key(index) {
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(top = 14.dp, bottom = 14.dp)) {
                    if (index == 0 || index == pages.lastIndex) {
                        val shape = RoundedCornerShape(18.dp)
                        val panel = Modifier.fillMaxWidth().aspectRatio(1.8f).clip(shape).border(1.dp, colors.outlineVariant, shape)
                        if (index == 0) {
                            Image(painterResource(R.drawable.afterglow_first_light), null,
                                modifier = panel, contentScale = ContentScale.Crop)
                        } else {
                            SparkLandscape(modifier = panel, phase = 1)
                        }
                        Spacer(Modifier.height(23.dp))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(24.dp).height(1.dp).background(colors.primary))
                        Spacer(Modifier.width(10.dp))
                        Text(page.eyebrow, style = MaterialTheme.typography.labelMedium,
                            color = colors.primary, letterSpacing = 1.8.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(page.title, modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.displaySmall,
                        fontSize = if (index == 0) 50.sp else 43.sp, lineHeight = if (index == 0) 51.sp else 46.sp,
                        letterSpacing = (-1.5).sp, color = colors.onBackground)
                    Spacer(Modifier.height(10.dp))
                    Text(page.description, style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant)
                    if (index in 1..3) Spacer(Modifier.height(23.dp))
                    when (index) {
                        1 -> Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("GRATITUDE" to "Noticing the good", "WINS" to "Celebrating my wins",
                                "CONFIDENCE" to "Building confidence", "EVERYTHING" to "A little of everything").forEach { (value, label) ->
                                FirstLightChoice(label, focus == value) { onFocus(value) }
                            }
                        }
                        2 -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf("GRATITUDE" to "Write a gratitude", "WIN" to "Celebrate a daily win").forEach { (value, label) ->
                                OutlinedButton(onClick = { onWrite(value) }, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                                    shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, colors.outline)) {
                                    Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(18.dp))
                                }
                            }
                        }
                        3 -> ReminderChoices(remindersEnabled, onReminderToggle, reminderHour, onReminderHour, reminderMessage)
                        else -> Unit
                    }
                }
            }
            Row(Modifier.padding(top = 8.dp, bottom = 12.dp).semantics {
                contentDescription = "Step ${index + 1} of ${pages.size}"
            }, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                pages.indices.forEach { marker ->
                    Box(Modifier.height(3.dp).width(if (marker == index) 23.dp else 10.dp)
                        .background(if (marker <= index) colors.primary else colors.outlineVariant, CircleShape))
                }
            }
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                shape = RoundedCornerShape(16.dp), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 15.dp)) {
                Text(when (index) {
                    0 -> "Begin"
                    2 -> "Write later"
                    pages.lastIndex -> "Open my Spark"
                    else -> "Continue"
                }, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun FirstLightChoice(label: String, selected: Boolean, onSelect: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(14.dp)
    Row(Modifier.fillMaxWidth().clip(shape)
        .background(if (selected) colors.primaryContainer else colors.surface)
        .border(1.dp, if (selected) colors.primary else colors.outlineVariant, shape)
        .selectable(selected, role = Role.RadioButton, onClick = onSelect)
        .heightIn(min = 54.dp).padding(horizontal = 16.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f),
            color = if (selected) colors.onPrimaryContainer else colors.onSurface)
        RadioButton(selected = selected, onClick = null)
    }
}

@Composable
private fun ReminderChoices(enabled: Boolean, onToggle: (Boolean) -> Unit, hour: Int, onHour: (Int) -> Unit, message: String?) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Row(Modifier.fillMaxWidth().clip(shape).background(colors.surface)
        .border(1.dp, colors.outlineVariant, shape).toggleable(enabled, role = Role.Switch, onValueChange = onToggle)
        .heightIn(min = 54.dp).padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("Gentle daily reminder", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Switch(checked = enabled, onCheckedChange = null)
    }
    Spacer(Modifier.height(9.dp))
    Text(if (enabled) "Notifications keep your journal text private." else "Off by default. You can change this in preferences.",
        style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
    if (message != null) {
        Spacer(Modifier.height(6.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = colors.primary)
    }
    if (enabled) {
        Spacer(Modifier.height(12.dp))
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(9 to "Morning", 14 to "Afternoon", 19 to "Evening").forEach { (value, label) ->
                FirstLightChoice(label, hour == value) { onHour(value) }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text("Delivery time is approximate.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
    }
}
