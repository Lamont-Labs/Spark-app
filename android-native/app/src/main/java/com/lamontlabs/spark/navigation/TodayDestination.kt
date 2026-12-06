package com.lamontlabs.spark.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lamontlabs.spark.data.ReflectionEntity
import com.lamontlabs.spark.data.ReflectionRepository
import com.lamontlabs.spark.design.*
import com.lamontlabs.spark.resurface.ResurfacingCard
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
internal fun TodayDestination(
    repository: ReflectionRepository,
    resurfacingEnabled: Boolean,
    focus: String,
    modifier: Modifier,
    onEdit: (String) -> Unit,
    onAffirm: () -> Unit,
    onJournal: () -> Unit
) {
    val today = LocalDate.now()
    val dateLabel = today.format(DateTimeFormatter.ofPattern("EEEE, MMMM d"))
    val flow = remember(repository, today) { repository.observeByDate(today) }
    val entries by flow.collectAsState(initial = null as List<ReflectionEntity>?)
    val gratitude = focus != "WINS"
    val prompt = when(focus) {
        "WINS" -> "What went a little better?"
        "CONFIDENCE" -> "What did you make room for?"
        else -> "What’s one thing worth keeping?"
    }
    Box(modifier.fillMaxSize().sparkBackdrop(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 610.dp).fillMaxSize(),
            contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 22.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        SparkLabel("S P A R K")
                        Text(dateLabel, color = SparkPalette.MutedBlue, style = MaterialTheme.typography.bodyMedium)
                    }
                    Surface(shape = CircleShape, color = SparkPalette.NightCard) {
                        Icon(Icons.Outlined.Lock, contentDescription = "Reflections stay on this device",
                            tint = SparkPalette.MutedBlue, modifier = Modifier.padding(11.dp).size(18.dp))
                    }
                }
            }
            item {
                SparkGlassSurface(Modifier.fillMaxWidth(), prominent = true) {
                    Box(Modifier.fillMaxWidth().clipToBounds()) {
                        
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                            SparkLandscape(Modifier.fillMaxWidth().height(156.dp), Math.floorMod(today.toEpochDay(), 3L).toInt())
                            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                            SparkLabel("TODAY’S SPARK")
                            Text(prompt, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge,
                                color = SparkPalette.Ice)
                            Text("A few words are enough.", color = SparkPalette.MutedBlue,
                                style = MaterialTheme.typography.bodyLarge)
                            Button(onClick = { onEdit(if(gratitude) "GRATITUDE" else "WIN") },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                                Text(if(gratitude) "Write a reflection" else "Record a win", Modifier.weight(1f))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                            }
                            }
                        }
                    }
                }
            }
            item {
                Text("Make it yours", Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleLarge, color = SparkPalette.Ice)
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickAction(if(gratitude) "Daily win" else "Gratitude",
                        if(gratitude) Icons.Outlined.StarOutline else Icons.Outlined.FavoriteBorder,
                        Modifier.weight(1f)) { onEdit(if(gratitude) "WIN" else "GRATITUDE") }
                    QuickAction("Affirmations", Icons.Outlined.AutoAwesome, Modifier.weight(1f), onAffirm)
                }
            }
            entries?.let { saved ->
                item {
                    Surface(
                        onClick = onJournal, shape = RoundedCornerShape(20.dp), color = SparkPalette.NightCard,
                        border = BorderStroke(1.dp, SparkPalette.Hairline.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Open journal", color = SparkPalette.Ice, style = MaterialTheme.typography.titleMedium)
                                Text(when(saved.size) {
                                    0 -> "No reflections yet today"
                                    1 -> "1 reflection saved today"
                                    else -> "${saved.size} reflections saved today"
                                }, color = SparkPalette.MutedBlue, style = MaterialTheme.typography.bodyMedium)
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = SparkPalette.Cyan)
                        }
                    }
                }
            }
            if (resurfacingEnabled) item { ResurfacingCard(repository) }
        }
    }
}

@Composable
private fun QuickAction(title: String, icon: ImageVector, modifier: Modifier, task: () -> Unit) {
    Surface(onClick = task, modifier = modifier, shape = RoundedCornerShape(19.dp),
        color = SparkPalette.NightCard, border = BorderStroke(1.dp, SparkPalette.Hairline.copy(alpha = 0.33f))) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Icon(icon, contentDescription = null, tint = SparkPalette.Cyan, modifier = Modifier.size(21.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}
