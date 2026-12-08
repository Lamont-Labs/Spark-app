package com.lamontlabs.spark.progress

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Settings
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
import com.lamontlabs.spark.design.sparkBackdrop
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun ProgressScreen(repository: ReflectionRepository, modifier: Modifier = Modifier, onPrivacy: () -> Unit = {}) {
    val entries by remember(repository) { repository.observeAll() }.collectAsState(initial = emptyList())
    val today = LocalDate.now()
    val progress = remember(entries, today) { ProgressCalculator.calculate(entries, today) }
    val recorded = remember(entries) { entries.mapTo(mutableSetOf()) { it.reflectionDate } }
    val days = remember(today) { (6 downTo 0).map { today.minusDays(it.toLong()) } }
    val weekCount = days.count { it.toString() in recorded }
    val colors = MaterialTheme.colorScheme
    Box(modifier.fillMaxSize().sparkBackdrop(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(Modifier.widthIn(max = 620.dp).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)) {
            item {
                Column {
                    SparkLabel("YOUR JOURNAL")
                    Spacer(Modifier.height(5.dp))
                    Text("Your rhythm", Modifier.semantics { heading() }, style = MaterialTheme.typography.displayMedium)
                    TextButton(onClick = onPrivacy, modifier = Modifier.heightIn(min = 48.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 8.dp)) {
                        Icon(Icons.Outlined.Settings, null, Modifier.size(19.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Privacy & preferences", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            item {
                SparkGlassSurface(Modifier.fillMaxWidth(), prominent = true) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 19.dp)) {
                        SparkLabel("LAST SEVEN DAYS")
                        Spacer(Modifier.height(5.dp))
                        Text(if (weekCount == 1) "1 day of reflection" else "$weekCount days of reflection",
                            style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(17.dp))
                        Row(Modifier.fillMaxWidth()) {
                            days.forEach { day ->
                                val active = day.toString() in recorded
                                val dayLabel = day.format(DateTimeFormatter.ofPattern("EEEE, MMMM d"))
                                val summary = if (active) "$dayLabel, reflection saved" else "$dayLabel, no reflection"
                                Column(Modifier.weight(1f).clearAndSetSemantics { contentDescription = summary },
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(day.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                                        style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                                    Surface(Modifier.size(24.dp), shape = CircleShape,
                                        color = if (active) colors.primary else colors.surface,
                                        border = BorderStroke(if (day == today) 2.dp else 1.dp,
                                            if (day == today || active) colors.primary else colors.outline)) {
                                        if (active) Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Outlined.Check, null, Modifier.size(15.dp), tint = colors.onPrimary)
                                        }
                                    }
                                    Text(day.dayOfMonth.toString(), style = MaterialTheme.typography.labelSmall,
                                        color = if (day == today) colors.primary else colors.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
            item {
                Column {
                    SparkLabel("ALL TIME")
                    listOf("Reflections saved" to progress.totalReflections, "Days you wrote" to progress.activeDays,
                        "Current gentle streak" to progress.currentGentleStreak, "Longest gentle streak" to progress.longestGentleStreak
                    ).forEach { (label, value) ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                            Text(value.toString(), style = MaterialTheme.typography.titleLarge, color = colors.primary)
                        }
                        HorizontalDivider(color = colors.outlineVariant)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("A gentle streak can bridge one missed day. Only days you write count.",
                        style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                }
            }
        }
    }
}
