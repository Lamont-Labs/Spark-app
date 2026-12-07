package com.lamontlabs.spark.affirm

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.lamontlabs.spark.design.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.coroutines.launch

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

private val paper = Color(0xFFF5E6D1)
private val printInk = Color(0xFF38232E)
private val captionInk = Color(0xFF774B4B)

@Composable
fun AffirmScreen(modifier: Modifier = Modifier) {
    val today = LocalDate.now()
    val daily = pageFor(today)
    var page by rememberSaveable(today.toEpochDay()) { mutableIntStateOf(daily) }
    var showAll by rememberSaveable { mutableStateOf(false) }
    val scroll = rememberLazyListState()
    val scope = rememberCoroutineScope()
    Box(modifier.fillMaxSize().sparkBackdrop(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = scroll,
            modifier = Modifier.widthIn(max = 590.dp).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(today.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)),
                        style = MaterialTheme.typography.labelMedium, color = SparkPalette.MutedBlue)
                    Text("Affirmations", Modifier.semantics { heading() },
                        style = MaterialTheme.typography.displayMedium, color = SparkPalette.Ice)
                }
            }
            item { ReadingCard(page, page == daily) }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("${page + 1} of ${leaves.size}", Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium, color = SparkPalette.MutedBlue)
                    IconButton(
                        onClick = { page = Math.floorMod(page - 1, leaves.size) },
                        modifier = Modifier.size(48.dp).border(1.dp, SparkPalette.Hairline, CircleShape)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Previous affirmation", tint = SparkPalette.Ice)
                    }
                    IconButton(
                        onClick = { page = (page + 1) % leaves.size },
                        modifier = Modifier.size(48.dp).background(SparkPalette.Apricot, CircleShape)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, "Next affirmation", tint = SparkPalette.Void)
                    }
                }
            }
            item {
                Column {
                    HorizontalDivider(color = SparkPalette.Hairline.copy(alpha = 0.55f))
                    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("The collection", Modifier.semantics { heading() }, color = SparkPalette.Ice,
                                style = MaterialTheme.typography.titleLarge)
                            Text("${leaves.size} offline affirmations", color = SparkPalette.MutedBlue,
                                style = MaterialTheme.typography.bodySmall)
                        }
                        TextButton(onClick = { showAll = !showAll },
                            modifier = Modifier.semantics { stateDescription = if (showAll) "Expanded" else "Collapsed" }) {
                            Text(if (showAll) "Close" else "Browse")
                        }
                    }
                }
            }
            if (showAll) itemsIndexed(leaves, key = { _, entry -> entry.words }) { index, entry ->
                Column {
                    Row(
                        Modifier.fillMaxWidth().clickable(role = Role.Button) {
                            page = index
                            showAll = false
                            scope.launch { scroll.scrollToItem(0) }
                        }.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SparkLandscape(Modifier.size(62.dp).clip(RoundedCornerShape(10.dp)), phase = index)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(entry.theme, style = MaterialTheme.typography.labelMedium, color = SparkPalette.Apricot)
                            Text(entry.words, style = MaterialTheme.typography.bodyMedium, color = SparkPalette.Ice)
                        }
                    }
                    HorizontalDivider(color = SparkPalette.Hairline.copy(alpha = 0.32f))
                }
            }
        }
    }
}

@Composable
private fun ReadingCard(page: Int, isDaily: Boolean) {
    val entry = leaves[page]
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(paper)) {
        SparkLandscape(Modifier.fillMaxWidth().aspectRatio(2.12f), phase = page)
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 23.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Text(if (isDaily) "TODAY’S AFFIRMATION" else "FROM THE COLLECTION",
                style = MaterialTheme.typography.labelSmall, color = captionInk, letterSpacing = 1.6.sp)
            Text(entry.words, Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Normal,
                fontSize = 35.sp, lineHeight = 40.sp, letterSpacing = (-0.8).sp, color = printInk)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HorizontalDivider(Modifier.width(22.dp), color = captionInk, thickness = 1.dp)
                Text(entry.theme, color = captionInk, style = MaterialTheme.typography.titleMedium,
                    fontStyle = FontStyle.Italic)
            }
        }
    }
}
