package com.lamontlabs.spark.affirm

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamontlabs.spark.design.SparkLabel
import com.lamontlabs.spark.design.SparkLandscape
import com.lamontlabs.spark.design.SparkPalette
import com.lamontlabs.spark.design.sparkBackdrop
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.launch

private enum class Shelf(val label: String) { READ("Read"), EXPLORE("Explore"), SAVED("Saved") }
private val paper = Color(0xFFF8EAD7)
private val ink = Color(0xFF39242D)
private val caption = Color(0xFF744B4A)

@Composable
internal fun AffirmScreen(
    modifier: Modifier = Modifier,
    requestDaily: Boolean = false,
    onDailyOpened: () -> Unit = {}
) {
    val context = LocalContext.current
    val preferences = remember(context) { AffirmationPreferences(context) }
    val savedIds by preferences.saved.collectAsState(initial = emptySet())
    val scope = rememberCoroutineScope()
    val daily = dailyCard(LocalDate.now())
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedShelf by rememberSaveable { mutableStateOf(Shelf.READ.name) }
    var filter by rememberSaveable { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val shelf = Shelf.valueOf(selectedShelf)
    val card = affirmations.firstOrNull { it.id == selectedId } ?: daily
    val index = affirmations.indexOf(card)
    val readerScroll = rememberLazyListState()
    val libraryScroll = rememberLazyListState()
    val savedScroll = rememberLazyListState()

    fun switchShelf(next: Shelf) {
        selectedShelf = next.name
        error = null
    }

    fun openCard(id: String?) {
        selectedId = id
        switchShelf(Shelf.READ)
        scope.launch { readerScroll.scrollToItem(0) }
    }

    fun save(id: String) {
        scope.launch {
            try {
                preferences.toggle(id)
                error = null
            } catch (_: IOException) {
                error = "Couldn’t update your saved cards. Try again."
            }
        }
    }

    LaunchedEffect(requestDaily) {
        if (requestDaily) {
            selectedId = null
            switchShelf(Shelf.READ)
            readerScroll.scrollToItem(0)
            onDailyOpened()
        }
    }
    BackHandler(enabled = shelf != Shelf.READ) { openCard(null) }

    Box(modifier.fillMaxSize().sparkBackdrop(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 620.dp).fillMaxSize().padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text("Affirmations", Modifier.padding(top = 12.dp).semantics { heading() },
                color = SparkPalette.Ice, style = MaterialTheme.typography.displaySmall)
            ShelfSelector(shelf, ::switchShelf)
            error?.let {
                Text(it, Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            when (shelf) {
                Shelf.READ -> {
                    LazyColumn(state = readerScroll, modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(top = 6.dp, bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item { ReadingCard(card, card.id == daily.id) }
                        if (card.id != daily.id) {
                            item { TextButton(onClick = { openCard(null) }) { Text("Return to today’s card") } }
                        }
                    }
                    ReaderControls(
                        saved = card.id in savedIds,
                        onSave = { save(card.id) },
                        onShare = {
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "“${card.words}”\n\n— Spark")
                            }
                            try {
                                context.startActivity(Intent.createChooser(share, "Share affirmation"))
                            } catch (_: ActivityNotFoundException) {
                                error = "No sharing apps are available."
                            }
                        },
                        onPrevious = { openCard(affirmations[Math.floorMod(index - 1, affirmations.size)].id) },
                        onNext = { openCard(affirmations[(index + 1) % affirmations.size].id) }
                    )
                }
                Shelf.EXPLORE -> {
                    val matches = affirmations.filter { filter == null || it.theme == filter }
                    LazyColumn(state = libraryScroll, modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(top = 6.dp, bottom = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item { ThemeFilters(filter) { filter = it } }
                        items(matches, key = { it.id }) {
                            LibraryCard(it, it.id in savedIds, onRead = { openCard(it.id) }, onSave = { save(it.id) })
                        }
                    }
                }
                Shelf.SAVED -> {
                    val saved = affirmations.filter { it.id in savedIds }
                    LazyColumn(state = savedScroll, modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(top = 6.dp, bottom = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (saved.isEmpty()) {
                            item {
                                Surface(shape = RoundedCornerShape(22.dp), color = SparkPalette.NightCard) {
                                    Column(Modifier.fillMaxWidth().padding(24.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Icon(Icons.Outlined.BookmarkBorder, null, tint = SparkPalette.Apricot)
                                        Text("Make this yours", style = MaterialTheme.typography.headlineSmall)
                                        Text("Save a card to keep its words close.", color = SparkPalette.MutedBlue,
                                            style = MaterialTheme.typography.bodyMedium)
                                        TextButton(onClick = { switchShelf(Shelf.EXPLORE) }) { Text("Explore affirmations") }
                                    }
                                }
                            }
                        }
                        items(saved, key = { it.id }) {
                            LibraryCard(it, saved = true, onRead = { openCard(it.id) }, onSave = { save(it.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShelfSelector(selected: Shelf, onSelect: (Shelf) -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Row(Modifier.fillMaxWidth().background(SparkPalette.NightCard, shape).padding(4.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Shelf.entries.forEach { shelf ->
            val active = shelf == selected
            Box(
                Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(14.dp))
                    .background(if (active) SparkPalette.Apricot else SparkPalette.NightCard)
                    .selectable(selected = active, role = Role.Tab, onClick = { onSelect(shelf) })
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(shelf.label, color = if (active) SparkPalette.Void else SparkPalette.Ice,
                    style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ThemeFilters(selected: String?, onSelect: (String?) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.selectableGroup()) {
        (listOf(null) + affirmationThemes).forEach { theme ->
            FilterChip(
                selected = theme == selected, onClick = { onSelect(theme) }, label = { Text(theme ?: "All themes") },
                modifier = Modifier.heightIn(min = 48.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = SparkPalette.Apricot, selectedLabelColor = SparkPalette.Void)
            )
        }
    }
}

@Composable
private fun ReadingCard(card: Affirmation, isDaily: Boolean) {
    Surface(color = paper, contentColor = ink, shape = RoundedCornerShape(25.dp), modifier = Modifier.fillMaxWidth()) {
        Column {
            SparkLandscape(Modifier.fillMaxWidth().aspectRatio(2.45f), phase = card.art)
            Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 17.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(if (isDaily) "TODAY’S AFFIRMATION" else card.theme.uppercase(),
                    color = caption, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.45.sp)
                Text(card.words, Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.headlineLarge, fontSize = 36.sp, lineHeight = 39.sp)
                if (isDaily) Text(card.theme, style = MaterialTheme.typography.bodyMedium, color = caption)
            }
        }
    }
}

@Composable
private fun ReaderControls(saved: Boolean, onSave: () -> Unit, onShare: () -> Unit, onPrevious: () -> Unit, onNext: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        SaveButton(saved, onSave)
        IconButton(onClick = onShare) { Icon(Icons.Outlined.Share, "Share affirmation", tint = SparkPalette.Ice) }
        Spacer(Modifier.weight(1f))
        OutlinedIconButton(onClick = onPrevious, modifier = Modifier.size(48.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Previous affirmation", tint = SparkPalette.Ice)
        }
        Spacer(Modifier.width(8.dp))
        FilledIconButton(onClick = onNext, modifier = Modifier.size(48.dp),
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = SparkPalette.Apricot, contentColor = SparkPalette.Void)) {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, "Next affirmation")
        }
    }
}

@Composable
private fun SaveButton(saved: Boolean, onSave: () -> Unit) {
    IconToggleButton(checked = saved, onCheckedChange = { onSave() }, modifier = Modifier.size(48.dp)) {
        Icon(
            if (saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
            if (saved) "Remove saved affirmation" else "Save affirmation",
            tint = SparkPalette.Apricot
        )
    }
}

@Composable
private fun LibraryCard(card: Affirmation, saved: Boolean, onRead: () -> Unit, onSave: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp), color = SparkPalette.NightCard,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f).clickable(role = Role.Button, onClickLabel = "Read affirmation", onClick = onRead)
                .padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                SparkLandscape(Modifier.size(50.dp).clip(RoundedCornerShape(11.dp)), phase = card.art)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SparkLabel(card.theme)
                    Text(card.words, style = MaterialTheme.typography.bodyLarge)
                }
            }
            SaveButton(saved, onSave)
        }
    }
}
