package com.lamontlabs.spark.progress

import com.lamontlabs.spark.design.SparkHeading
import com.lamontlabs.spark.design.sparkBackdrop
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamontlabs.spark.data.ReflectionRepository
import com.lamontlabs.spark.design.SparkGlassSurface
import com.lamontlabs.spark.design.SparkPalette
import java.time.LocalDate

@Composable
fun ProgressScreen(repository: ReflectionRepository, modifier: Modifier = Modifier, onPrivacy: () -> Unit = {}) {
    val flow = remember(repository) { repository.observeAll() }
    val reflections by flow.collectAsState(initial = emptyList())
    val today = LocalDate.now()
    val progress = remember(reflections, today) { ProgressCalculator.calculate(reflections, today) }
    val activeDates = remember(reflections) { reflections.map { it.reflectionDate }.toSet() }
    LazyColumn(
        modifier = modifier.fillMaxSize().sparkBackdrop(),
        contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 20.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SparkHeading("YOUR SPACE", "Every moment counts.", "Your progress and preferences, on your terms.")
        }
        item {
            SparkGlassSurface(modifier = Modifier.fillMaxWidth(), prominent = true) {
                Column(modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("MOMENTS SAVED", style = MaterialTheme.typography.labelSmall,
                        color = SparkPalette.Cyan, letterSpacing = 1.3.sp)
                    Text("${progress.totalReflections}", style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold, color = SparkPalette.Ice)
                    Text("The last seven days", style = MaterialTheme.typography.bodyMedium, color = SparkPalette.MutedBlue)
                    val format = remember { DateTimeFormatter.ofPattern("EEE, MMM d") }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (6L downTo 0L).forEach { offset ->
                            val day = today.minusDays(offset)
                            val active = day.toString() in activeDates
                            Surface(modifier = Modifier.weight(1f).clearAndSetSemantics {
                                    contentDescription = "${day.format(format)}: ${if(active) "reflection saved" else "no reflections"}"
                                }, color = if(active) SparkPalette.Cyan else SparkPalette.Void,
                                border = BorderStroke(1.dp, SparkPalette.Hairline.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(9.dp)) {
                                Text(day.dayOfWeek.name.take(1), Modifier.fillMaxWidth().padding(vertical = 9.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if(active) SparkPalette.Void else SparkPalette.MutedBlue)
                            }
                        }
                    }
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ProgressMetric("${progress.activeDays}", "Active days", Modifier.weight(1f))
                ProgressMetric("${progress.currentGentleStreak}", "Gentle streak", Modifier.weight(1f))
            }
        }
        item {
            SparkGlassSurface(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("LONGEST GENTLE STREAK", style = MaterialTheme.typography.labelSmall,
                        color = SparkPalette.Cyan, letterSpacing = 1.1.sp)
                    Text("${progress.longestGentleStreak} active days",
                        style = MaterialTheme.typography.titleLarge, color = SparkPalette.Ice)
                    Text("A gentle streak allows one missed day between reflection days. Missed days never count as active days.",
                        style = MaterialTheme.typography.bodySmall, color = SparkPalette.MutedBlue)
                }
            }
        }
        item {
            SparkGlassSurface(modifier = Modifier.fillMaxWidth().clickable(
                role = Role.Button, onClickLabel = "Open privacy and preferences",
                onClick = onPrivacy
            )) {
                Column(modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("PRIVACY & PREFERENCES", style = MaterialTheme.typography.labelSmall,
                        color = SparkPalette.Cyan, letterSpacing = 1.1.sp)
                    Text("Your space, your choices", style = MaterialTheme.typography.titleMedium,
                        color = SparkPalette.Ice)
                    Text("Manage your private experience and resurfacing preferences.",
                        style = MaterialTheme.typography.bodySmall, color = SparkPalette.MutedBlue)
                }
            }
        }
        item {
            Text("Your progress is not a score of your worth.",
                style = MaterialTheme.typography.bodySmall, color = SparkPalette.MutedBlue)
        }
    }
}

@Composable
private fun ProgressMetric(value: String, label: String, modifier: Modifier = Modifier) {
    SparkGlassSurface(modifier = modifier) {
        Column(modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold, color = SparkPalette.Ice)
            Text(label, style = MaterialTheme.typography.bodySmall,
                color = SparkPalette.MutedBlue)
        }
    }
}
