package com.lamontlabs.spark.affirm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.lamontlabs.spark.design.*
import java.time.LocalDate

private data class Leaf(val theme: String, val words: String)
private val leaves = listOf(
    Leaf("Growth", "I can grow at my own pace."),
    Leaf("Courage", "My effort matters, even when progress feels small."),
    Leaf("Kindness", "I can be kind to myself while I learn."),
    Leaf("Beginnings", "Today offers another chance to begin."),
    Leaf("Joy", "I am allowed to celebrate small victories."),
    Leaf("Connection", "I can ask for help when I need it."),
    Leaf("Gratitude", "I notice the good without ignoring what is hard."),
    Leaf("Rest", "I can put something down before I pick something up."),
    Leaf("Attention", "There is room in this day to notice one beautiful thing."),
    Leaf("Patience", "I can let an unfinished thought rest."),
    Leaf("Trust", "I can take the next small step with what I know today."),
    Leaf("Belonging", "I can be myself in the company of people who care.")
)

private fun pageFor(date: LocalDate) = Math.floorMod(date.toEpochDay(), leaves.size.toLong()).toInt()
internal fun dailyAffirmation(date: LocalDate) = leaves[pageFor(date)].words

@Composable
fun AffirmScreen(modifier: Modifier = Modifier) {
    val today = LocalDate.now()
    val daily = pageFor(today)
    var page by rememberSaveable(today.toEpochDay()) { mutableIntStateOf(daily) }
    var showAll by rememberSaveable { mutableStateOf(false) }
    val leaf = leaves[page]
    val c = MaterialTheme.colorScheme
    Box(modifier.fillMaxSize().sparkBackdrop(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(Modifier.widthIn(max = 620.dp).fillMaxSize(), contentPadding = PaddingValues(22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SparkLabel("SPARK")
                    Text("Affirmations", Modifier.semantics { heading() }, style = MaterialTheme.typography.displayMedium)
                }
            }
            item {
                Surface(shape = RoundedCornerShape(24.dp), color = c.surface, border = BorderStroke(1.dp, c.outlineVariant)) {
                    Column {
                        SparkLandscape(Modifier.fillMaxWidth().aspectRatio(2.16f), page)
                        Column(Modifier.padding(horizontal = 22.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            SparkLabel(if (page == daily) "TODAY  /  " + leaf.theme.uppercase() else leaf.theme.uppercase())
                            Text(leaf.words, Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                                style = MaterialTheme.typography.headlineLarge, color = c.onSurface)
                            HorizontalDivider(color = c.outlineVariant)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${page + 1} of ${leaves.size}", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge,
                                    color = c.onSurfaceVariant)
                                IconButton(onClick = { page = Math.floorMod(page - 1, leaves.size) }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Previous affirmation")
                                }
                                FilledTonalIconButton(onClick = { page = (page + 1) % leaves.size }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, "Next affirmation")
                                }
                            }
                        }
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("The collection", Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall)
                    TextButton(onClick = { showAll = !showAll }) { Text(if (showAll) "Close" else "Browse") }
                }
            }
            if (showAll) itemsIndexed(leaves, key = { _, it -> it.words }) { index, entry ->
                Surface(onClick = { page = index; showAll = false }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    color = c.surfaceVariant) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(entry.theme, style = MaterialTheme.typography.labelMedium, color = c.primary)
                        Text(entry.words, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}
