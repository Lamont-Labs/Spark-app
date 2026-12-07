package com.lamontlabs.spark.journal

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.FilterChip
import androidx.compose.material3.TextButton
import androidx.compose.runtime.produceState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.lamontlabs.spark.design.sparkBackdrop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.clickable
import com.lamontlabs.spark.design.SparkPalette
import com.lamontlabs.spark.design.SparkGlassSurface
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamontlabs.spark.data.ReflectionRepository
import com.lamontlabs.spark.media.PrivatePhotoStore
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun JournalScreen(repository: ReflectionRepository, modifier: Modifier = Modifier, onWrite: (() -> Unit)? = null) {
    val context = LocalContext.current
    val photoStore = remember(context) { PrivatePhotoStore(context) }
    val stream = remember(repository) { repository.observeAll() }
    val reflections by stream.collectAsState(initial = emptyList())
    val dateFormat = remember { DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy") }
    var search by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("ALL") }
    val matching = remember(reflections, search, filter) {
        matchReflections(reflections, search, filter)
    }
    val grouped = remember(matching) { matching.groupBy { it.reflectionDate }.toSortedMap(compareByDescending { it }) }
    var expandedDate by rememberSaveable { mutableStateOf<String?>(null) }
    val activeDate = if(search.isNotBlank()) null else expandedDate ?: grouped.keys.firstOrNull()
    LazyColumn(
        modifier = modifier.fillMaxSize().sparkBackdrop(),
        contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 28.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Outlined.Lock, null, tint = SparkPalette.Apricot, modifier = Modifier.size(15.dp))
                    Text("Private on this device", style = MaterialTheme.typography.labelMedium, color = SparkPalette.Apricot)
                }
                Text("Journal", Modifier.semantics { heading() }, style = MaterialTheme.typography.displayMedium, color = SparkPalette.Ice)
            }
        }
        if (reflections.isNotEmpty()) {
            item {
                OutlinedTextField(search, { search = it }, singleLine = true, leadingIcon = { Icon(Icons.Outlined.Search, null) }, label = { Text("Search reflections") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
                    trailingIcon = { if(search.isNotEmpty()) TextButton(onClick = { search = "" }) { Text("Clear") } })
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ALL" to "All", "GRATITUDE" to "Gratitude", "WIN" to "Wins").forEach { (key, label) ->
                        FilterChip(selected = filter == key, onClick = { filter = key; expandedDate = null },
                            label = { Text(label) }, shape = RoundedCornerShape(50))
                    }
                }
            }
            if (matching.isEmpty()) item {
                Text("No reflections match. Try another search or filter.", color = SparkPalette.MutedBlue,
                    style = MaterialTheme.typography.bodyLarge)
            }
        }
        if (reflections.isEmpty()) {
            item {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(SparkPalette.NightCard)) {
                    BookEngraving()
                    Column(modifier = Modifier.fillMaxWidth().padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Your first page", style = MaterialTheme.typography.headlineMedium, color = SparkPalette.Ice)
                        Text("What’s one thing you’d like to remember about today?",
                            style = MaterialTheme.typography.bodyLarge, color = SparkPalette.MutedBlue)
                        if (onWrite != null) Button(onClick = onWrite, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text("Write a reflection")
                        }
                    }
                }
            }
        }
        grouped.forEach { (date, entries) ->
            item(key = "date:$date") {
                val readable = remember(date) {
                    runCatching { LocalDate.parse(date).format(dateFormat) }.getOrDefault(date)
                }
                val expanded = search.isNotBlank() || activeDate == date
                SparkGlassSurface(modifier = Modifier.fillMaxWidth()
                    .clickable(enabled = search.isBlank(), role = Role.Button, onClickLabel = if (expanded) "Collapse $readable" else "Expand $readable") {
                        expandedDate = if (expanded) "" else date
                    }) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(readable, style = MaterialTheme.typography.titleMedium,
                                color = SparkPalette.Ice, fontWeight = FontWeight.SemiBold)
                            Text("${entries.size} ${if (entries.size == 1) "moment" else "moments"}",
                                style = MaterialTheme.typography.bodySmall, color = SparkPalette.MutedBlue)
                        }
                        Icon(if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                            contentDescription = null, tint = SparkPalette.Cyan)
                    }
                }
            }
            if (search.isNotBlank() || activeDate == date) {
            items(entries, key = { it.id }) { reflection ->
                val gratitude = reflection.kind == "GRATITUDE"
                val accent = if (gratitude) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                SparkGlassSurface(modifier = Modifier.fillMaxWidth(), accent = accent) {
                    Column(modifier = Modifier.padding(21.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (gratitude) Icons.Filled.FavoriteBorder else Icons.Filled.StarOutline,
                                contentDescription = null, tint = accent
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(if (gratitude) "GRATITUDE" else "DAILY WIN",
                                style = MaterialTheme.typography.labelMedium, color = accent,
                                fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
                        }
                        if (reflection.body.isNotBlank()) {
                            Text(reflection.body, style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface, lineHeight = 25.sp)
                        }
                        reflection.photoId?.let { id ->
                            val preview by produceState<Pair<Boolean,Bitmap?>>(false to null, id, photoStore) {
                                value = true to withContext(Dispatchers.IO) {
                                    photoStore.fileFor(id)?.let { file ->
                                        BitmapFactory.decodeFile(file.absolutePath,
                                            BitmapFactory.Options().apply { inSampleSize = 4 })
                                    }
                                }
                            }
                            val bitmap = preview.second
                            if (bitmap != null) {
                                Image(bitmap.asImageBitmap(), contentDescription = "Attached reflection photo",
                                    modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop)
                            } else if(preview.first) {
                                Text("Attached photo unavailable", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        reflection.mood?.let { mood ->
                            Text("Feeling · $mood", style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun BookEngraving() {
    Canvas(Modifier.fillMaxWidth().height(144.dp)) {
        val w = size.width
        val h = size.height
        val ink = SparkPalette.Apricot
        drawRect(Brush.verticalGradient(listOf(SparkPalette.RaisedCard, SparkPalette.NightCard)))
        val sun = Offset(w * 0.62f, h * 0.28f)
        drawCircle(Brush.radialGradient(listOf(ink.copy(alpha = 0.20f), Color.Transparent), sun, h * 0.8f), h * 0.8f, sun)
        drawCircle(ink, h * 0.11f, sun)
        drawCircle(ink.copy(alpha = 0.45f), h * 0.15f, sun, style = Stroke(0.7.dp.toPx()))
        // Curves follow the fold of thirteen leaves across the spine.
        for (leaf in 0..12) {
            val t = leaf / 12f
            val y = h * (0.57f + 0.27f * t)
            val edge = w * (0.17f + 0.04f * (1f - t))
            val path = Path().apply {
                moveTo(edge, y)
                cubicTo(w * 0.30f, y - h * 0.10f, w * 0.39f, y - h * 0.08f, w * 0.5f, h * (0.74f + t * 0.16f))
                cubicTo(w * 0.62f, y - h * 0.13f, w * 0.72f, y - h * 0.18f, w - edge, y - h * 0.10f)
            }
            drawPath(path, ink.copy(alpha = if (leaf % 4 == 0) 0.82f else 0.35f), style = Stroke(0.9.dp.toPx()))
        }
    }
}
