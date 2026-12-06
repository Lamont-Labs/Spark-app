package com.lamontlabs.spark.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.lamontlabs.spark.affirm.AffirmScreen
import com.lamontlabs.spark.data.ReflectionRepository
import com.lamontlabs.spark.design.SparkPalette
import com.lamontlabs.spark.design.sparkBackdrop
import com.lamontlabs.spark.editor.ReflectionEditor
import com.lamontlabs.spark.journal.JournalScreen
import com.lamontlabs.spark.onboarding.OnboardingPreferences
import com.lamontlabs.spark.privacy.PrivacyPreferences
import com.lamontlabs.spark.privacy.PrivacyScreen
import com.lamontlabs.spark.progress.ProgressScreen

private enum class Destination(val label: String) {
    TODAY("Today"), AFFIRM("Affirm"), JOURNAL("Journal"), YOU("You")
}

@Composable
fun SparkNavigation(repository: ReflectionRepository) {
    val context = LocalContext.current
    val preferences = remember(context) { PrivacyPreferences(context) }
    val resurfacingEnabled by preferences.resurfacingEnabled.collectAsState(initial = false)
    val onboarding = remember(context) { OnboardingPreferences(context) }
    val focus by onboarding.focus.collectAsState(initial = "EVERYTHING")
    var privacyOpen by rememberSaveable { mutableStateOf(false) }
    var editingKind by rememberSaveable { mutableStateOf<String?>(null) }
    var savedNotice by rememberSaveable { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    var selected by rememberSaveable { mutableStateOf(Destination.TODAY.name) }
    val destination = Destination.entries.firstOrNull { it.name == selected } ?: Destination.TODAY
    if (privacyOpen) {
        BackHandler { privacyOpen = false }
        Column(Modifier.fillMaxSize().safeDrawingPadding().sparkBackdrop()) {
            TextButton(onClick = { privacyOpen = false }) { Text("Back to Spark") }
            PrivacyScreen(preferences)
        }
        return
    }
    if (editingKind != null) {
        ReflectionEditor(kind = editingKind!!, repository = repository,
            onSaved = { editingKind = null; savedNotice = true }, onCancel = { editingKind = null })
        return
    }
    LaunchedEffect(savedNotice) {
        if (savedNotice) {
            snackbar.showSnackbar("Reflection saved on this device.")
            savedNotice = false
        }
    }
    val viewStates = rememberSaveableStateHolder()
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)
                NavigationBar(
                    containerColor = SparkPalette.Midnight,
                    tonalElevation = 0.dp
                ) {
                    Destination.entries.forEach { item ->
                        NavigationBarItem(
                            selected = destination == item,
                            onClick = { selected = item.name },
                            icon = {
                                Icon(
                                    imageVector = when (item) {
                                        Destination.TODAY -> Icons.Outlined.WbSunny
                                        Destination.JOURNAL -> Icons.Outlined.MenuBook
                                        Destination.AFFIRM -> Icons.Outlined.AutoAwesome
                                        Destination.YOU -> Icons.Outlined.PersonOutline
                                    },
                                    contentDescription = null
                                )
                            },
                            label = {
                                Text(
                                    item.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = SparkPalette.Cyan,
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                unselectedIconColor = SparkPalette.MutedBlue,
                                unselectedTextColor = SparkPalette.MutedBlue
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        AnimatedContent(
            targetState = destination,
            modifier = Modifier.fillMaxSize().padding(padding),
            transitionSpec = {
                fadeIn(animationSpec = tween(180)) togetherWith
                    fadeOut(animationSpec = tween(100))
            },
            label = "Spark destination transition"
        ) { active ->
            viewStates.SaveableStateProvider(active.name) { when (active) {
                Destination.TODAY -> TodayDestination(repository, resurfacingEnabled, focus, Modifier,
                    onEdit = { editingKind = it }, onAffirm = { selected = Destination.AFFIRM.name }, onJournal = { selected = Destination.JOURNAL.name })
                Destination.JOURNAL -> JournalScreen(repository, Modifier, onWrite = { editingKind = "GRATITUDE" })
                Destination.AFFIRM -> AffirmScreen(Modifier)
                Destination.YOU -> ProgressScreen(repository, onPrivacy = { privacyOpen = true })
            } }
        }
    }
}
