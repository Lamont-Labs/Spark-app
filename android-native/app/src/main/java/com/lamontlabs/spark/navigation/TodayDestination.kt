package com.lamontlabs.spark.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamontlabs.spark.affirm.dailyAffirmation
import com.lamontlabs.spark.data.ReflectionEntity
import com.lamontlabs.spark.data.ReflectionRepository
import com.lamontlabs.spark.design.SparkLandscape
import com.lamontlabs.spark.design.SparkPalette
import com.lamontlabs.spark.design.sparkBackdrop
import com.lamontlabs.spark.prompts.PromptLibrary
import com.lamontlabs.spark.resurface.ResurfacingCard
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val PrintInk = Color(0xFF392332)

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
    val flow = remember(repository, today) { repository.observeByDate(today) }
    val entries by flow.collectAsState(initial = null as List<ReflectionEntity>?)
    val winFirst = focus == "WINS"
    val primaryKind = if (winFirst) "WIN" else "GRATITUDE"
    val prompt = if (focus == "CONFIDENCE") "What did you make room for?"
        else PromptLibrary.daily(primaryKind, today)?.text ?: "What would you like to remember?"
    val date = today.format(DateTimeFormatter.ofPattern("EEEE\nMMMM d", Locale.getDefault()))

    Box(modifier.fillMaxSize().sparkBackdrop(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 610.dp).fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Outlined.WbSunny, null, Modifier.size(27.dp), tint = SparkPalette.Apricot)
                    Text("Spark", Modifier.weight(1f), color = SparkPalette.Ice,
                        style = MaterialTheme.typography.headlineLarge)
                    Text(date, color = SparkPalette.MutedBlue, textAlign = TextAlign.End,
                        style = MaterialTheme.typography.bodySmall, lineHeight = 17.sp)
                }
            }
            item { DayPrint(dailyAffirmation(today), today.dayOfYear, onAffirm) }
            item {
                Text("Your practice", Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineSmall, color = SparkPalette.Ice)
            }
            item {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(SparkPalette.NightCard)) {
                    PracticeLink(if (winFirst) "Record a win" else "Write a reflection", prompt,
                        Icons.Outlined.Edit) { onEdit(primaryKind) }
                    HorizontalDivider(Modifier.padding(start = 66.dp, end = 16.dp),
                        color = SparkPalette.Hairline.copy(alpha = 0.4f))
                    PracticeLink(if (winFirst) "Practice gratitude" else "Record a win", null,
                        if (winFirst) Icons.Outlined.FavoriteBorder else Icons.Outlined.AutoAwesome
                    ) { onEdit(if (winFirst) "GRATITUDE" else "WIN") }
                }
            }
            entries?.let { saved ->
                item {
                    val count = when (saved.size) {
                        0 -> "No entries today"
                        1 -> "1 entry today"
                        else -> "${saved.size} entries today"
                    }
                    Surface(
                        onClick = onJournal, shape = RoundedCornerShape(16.dp), color = Color.Transparent,
                        border = BorderStroke(1.dp, SparkPalette.Hairline.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Outlined.MenuBook, null, Modifier.size(21.dp), tint = SparkPalette.MutedBlue)
                            Column(Modifier.weight(1f)) {
                                Text("Open journal", color = SparkPalette.Ice, style = MaterialTheme.typography.titleMedium)
                                Text(count, color = SparkPalette.MutedBlue, style = MaterialTheme.typography.bodySmall)
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(19.dp), tint = SparkPalette.MutedBlue)
                        }
                    }
                }
            }
            if (resurfacingEnabled) item { ResurfacingCard(repository) }
        }
    }
}

@Composable
private fun DayPrint(affirmation: String, phase: Int, onOpen: () -> Unit) {
    val paper = Color(0xFFFFE9C9)
    Surface(
        onClick = onOpen, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
        color = paper, contentColor = PrintInk
    ) {
        Column {
            SparkLandscape(Modifier.fillMaxWidth().aspectRatio(2.18f), phase)
            Column(
                Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(paper, Color(0xFFF7C9A8))))
                    .padding(horizontal = 22.dp, vertical = 19.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("DAILY AFFIRMATION", color = Color(0xFF61414A), fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp, style = MaterialTheme.typography.labelSmall)
                Text(affirmation, Modifier.semantics { heading() }, color = PrintInk,
                    style = MaterialTheme.typography.headlineLarge)
                Row(Modifier.fillMaxWidth().padding(top = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Explore affirmations", Modifier.weight(1f), color = PrintInk,
                        style = MaterialTheme.typography.labelLarge)
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(20.dp), tint = PrintInk)
                }
            }
        }
    }
}

@Composable
private fun PracticeLink(title: String, detail: String?, icon: ImageVector, onOpen: () -> Unit) {
    Surface(onClick = onOpen, color = Color.Transparent, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(40.dp).background(SparkPalette.Apricot.copy(alpha = 0.10f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, Modifier.size(19.dp), tint = SparkPalette.Apricot)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = SparkPalette.Ice, style = MaterialTheme.typography.titleMedium)
                if (detail != null) Text(detail, color = SparkPalette.MutedBlue, style = MaterialTheme.typography.bodyMedium)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(18.dp), tint = SparkPalette.MutedBlue)
        }
    }
}
