package com.lamontlabs.spark.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamontlabs.spark.affirm.dailyCard
import com.lamontlabs.spark.data.ReflectionRepository
import com.lamontlabs.spark.design.SparkBurst
import com.lamontlabs.spark.design.SparkLandscape
import com.lamontlabs.spark.design.SparkPalette
import com.lamontlabs.spark.design.sparkBackdrop
import com.lamontlabs.spark.prompts.PromptLibrary
import com.lamontlabs.spark.resurface.ResurfacingCard
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ReflectionTop = Color(0xFF483043)
private val ReflectionBottom = Color(0xFF30242F)
private val PaperTop = Color(0xFFFFF1DD)
private val PaperBottom = Color(0xFFF2DAC3)
private val PrintInk = Color(0xFF392332)
private val PrintCaption = Color(0xFF66414B)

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
    val entries by flow.collectAsState(initial = null)
    val winFirst = focus == "WINS"
    val primaryKind = if (winFirst) "WIN" else "GRATITUDE"
    val alternateKind = if (winFirst) "GRATITUDE" else "WIN"
    val prompt = PromptLibrary.daily(primaryKind, today)?.text ?: "What would you like to remember?"
    val affirmation = dailyCard(today)
    val date = today.format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault()))

    Box(modifier.fillMaxSize().sparkBackdrop(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 610.dp).fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "masthead") {
                TodayMasthead(date)
            }
            item(key = "prompt") {
                ReflectionPrompt(
                    label = if (winFirst) "DAILY WIN PROMPT" else "GRATITUDE PROMPT",
                    prompt = prompt,
                    onWrite = { onEdit(primaryKind) }
                )
            }
            item(key = "daily-affirmation") {
                AffirmationPreview(affirmation.words, affirmation.art, onAffirm)
            }
            item(key = "more-practice") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = SparkPalette.NightCard,
                    border = BorderStroke(1.dp, SparkPalette.Hairline.copy(alpha = 0.50f))
                ) {
                    Column {
                        PracticeLink(
                            title = if (winFirst) "Practice gratitude" else "Record a win",
                            icon = if (winFirst) Icons.Outlined.FavoriteBorder else Icons.Outlined.StarOutline,
                            onOpen = { onEdit(alternateKind) }
                        )
                        HorizontalDivider(
                            Modifier.padding(start = 58.dp, end = 16.dp),
                            color = SparkPalette.Hairline.copy(alpha = 0.32f)
                        )
                        PracticeLink(
                            title = "Open journal",
                            icon = Icons.Outlined.MenuBook,
                            detail = entries?.let { saved ->
                                when (saved.size) {
                                    0 -> "No entries today"
                                    1 -> "1 entry today"
                                    else -> "${saved.size} entries today"
                                }
                            },
                            onOpen = onJournal
                        )
                    }
                }
            }
            if (resurfacingEnabled) {
                item(key = "past-moment") { ResurfacingCard(repository) }
            }
        }
    }
}

@Composable
private fun TodayMasthead(date: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(date, style = MaterialTheme.typography.bodyMedium, color = SparkPalette.Apricot)
            Text(
                "Today",
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.displayMedium,
                color = SparkPalette.Ice
            )
        }
        Surface(
            shape = CircleShape,
            color = SparkPalette.NightCard,
            border = BorderStroke(1.dp, SparkPalette.Hairline.copy(alpha = 0.44f))
        ) {
            SparkBurst(Modifier.size(52.dp))
        }
    }
}

@Composable
private fun ReflectionPrompt(label: String, prompt: String, onWrite: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = ReflectionBottom,
        border = BorderStroke(1.dp, SparkPalette.Apricot.copy(alpha = 0.26f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.verticalGradient(listOf(ReflectionTop, ReflectionBottom)))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    label,
                    color = SparkPalette.Apricot,
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.6.sp
                )
                Text(
                    prompt,
                    modifier = Modifier.semantics { heading() },
                    color = SparkPalette.Ice,
                    style = MaterialTheme.typography.headlineMedium,
                    lineHeight = 31.sp
                )
            }
            Button(
                onClick = onWrite,
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(
                    "Write a reflection",
                    modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                    style = MaterialTheme.typography.labelLarge
                )
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun AffirmationPreview(words: String, art: Int, onOpen: () -> Unit) {
    Surface(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = PaperTop,
        contentColor = PrintInk
    ) {
        BoxWithConstraints(
            Modifier.fillMaxWidth()
                .background(Brush.verticalGradient(listOf(PaperTop, PaperBottom)))
                .padding(14.dp)
        ) {
            val showInlineArt = maxWidth >= 290.dp && LocalDensity.current.fontScale < 1.5f
            Row(
                horizontalArrangement = Arrangement.spacedBy(13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "DAILY AFFIRMATION",
                        color = PrintCaption,
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.1.sp
                    )
                    Text(
                        words,
                        color = PrintInk,
                        style = MaterialTheme.typography.headlineSmall,
                        lineHeight = 26.sp
                    )
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Read affirmations", color = PrintInk, style = MaterialTheme.typography.labelMedium)
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = PrintInk
                        )
                    }
                }
                if (showInlineArt) {
                    SparkLandscape(Modifier.size(width = 84.dp, height = 112.dp).clip(RoundedCornerShape(11.dp)), art)
                }
            }
        }
    }
}

@Composable
private fun PracticeLink(title: String, icon: ImageVector, detail: String? = null, onOpen: () -> Unit) {
    Surface(onClick = onOpen, color = Color.Transparent, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(32.dp).background(SparkPalette.Apricot.copy(alpha = 0.10f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, Modifier.size(17.dp), tint = SparkPalette.Apricot)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = SparkPalette.Ice)
                if (detail != null) {
                    Text(detail, style = MaterialTheme.typography.bodySmall, color = SparkPalette.MutedBlue)
                }
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(17.dp), tint = SparkPalette.MutedBlue)
        }
    }
}
