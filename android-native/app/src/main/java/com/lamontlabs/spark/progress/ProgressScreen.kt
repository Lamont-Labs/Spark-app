package com.lamontlabs.spark.progress

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lamontlabs.spark.data.ReflectionRepository
import com.lamontlabs.spark.design.SparkGlassSurface
import com.lamontlabs.spark.design.SparkLabel
import com.lamontlabs.spark.design.SparkPalette
import com.lamontlabs.spark.design.sparkBackdrop
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun ProgressScreen(repository: ReflectionRepository, modifier: Modifier = Modifier, onPrivacy: () -> Unit = {}) {
    val reflections by remember(repository) { repository.observeAll() }.collectAsState(initial = emptyList())
    val today = LocalDate.now()
    val progress = remember(reflections, today) { ProgressCalculator.calculate(reflections, today) }
    val activeDays = remember(reflections) { reflections.map { it.reflectionDate }.toSet() }
    val colors = MaterialTheme.colorScheme
    Box(modifier.fillMaxSize().sparkBackdrop(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            Modifier.widthIn(max = 620.dp).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 26.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    SparkLabel("YOUR JOURNAL")
                    Text("Your rhythm", Modifier.semantics { heading() }, style = MaterialTheme.typography.displayMedium)
                    Text(today.format(DateTimeFormatter.ofPattern("MMMM yyyy")), style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurfaceVariant)
                }
            }
            item {
                SparkGlassSurface(Modifier.fillMaxWidth(), prominent = true) {
                    Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Reflections saved", style = MaterialTheme.typography.titleMedium)
                        Text(progress.totalReflections.toString(), style = MaterialTheme.typography.displayLarge, color = colors.primary)
                        HorizontalDivider(Modifier.padding(vertical = 8.dp), color = colors.outlineVariant)
                        Text("This past week", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                        Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                            for (offset in 6 downTo 0) {
                                val day = today.minusDays(offset.toLong())
                                val active = day.toString() in activeDays
                                val label = day.format(DateTimeFormatter.ofPattern("EEEE, MMMM d")) +
                                    if (active) ", reflection saved" else ", no reflection"
                                Column(Modifier.weight(1f).clearAndSetSemantics { contentDescription = label },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(day.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                                        style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                                    Surface(shape = CircleShape, color = if (active) colors.primary else colors.surface,
                                        border = BorderStroke(1.dp, if (active) colors.primary else colors.outline),
                                        modifier = Modifier.size(if (day == today) 14.dp else 11.dp)) {}
                                }
                            }
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Metric("Days with a reflection", progress.activeDays)
                    Metric("Current gentle streak", progress.currentGentleStreak)
                    Metric("Longest gentle streak", progress.longestGentleStreak)
                    Text("A gentle streak can bridge one missed day. Only days you write count toward your total.",
                        style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                }
            }
            item {
                Surface(onClick = onPrivacy, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                    color = colors.surface, border = BorderStroke(1.dp, colors.outlineVariant)) {
                    Row(Modifier.padding(18.dp), horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = colors.primary)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Privacy & preferences", style = MaterialTheme.typography.titleMedium)
                            Text("Reminders, backups, and past reflections", style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = colors.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun Metric(label: String, value: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            Text(value.toString(), style = MaterialTheme.typography.headlineSmall, color = SparkPalette.Cyan)
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}
