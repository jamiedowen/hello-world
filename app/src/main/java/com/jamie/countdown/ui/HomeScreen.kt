package com.jamie.countdown.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.activity.compose.BackHandler
import androidx.compose.ui.platform.LocalContext
import com.jamie.countdown.data.EventStore
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jamie.countdown.data.Event
import com.jamie.countdown.data.Mode
import com.jamie.countdown.data.display
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(events: List<Event>, onOpen: (Event) -> Unit, onAdd: () -> Unit) {
    val upcoming = events.filter { it.mode == Mode.COUNT_DOWN }.sortedBy { it.date }
    val streaks = events.filter { it.mode == Mode.COUNT_UP }.sortedBy { it.date }
    Scaffold(
        topBar = { LargeTopAppBar(title = { Text("Countdown", fontWeight = FontWeight.SemiBold) }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAdd, icon = { Icon(Icons.Default.Add, null) }, text = { Text("New") })
        },
    ) { pad ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp, pad.calculateTopPadding(), 16.dp, 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (events.isEmpty()) item {
                Text("Nothing yet. Tap New to add a holiday, race or streak.", Modifier.padding(top = 32.dp))
            }
            if (upcoming.isNotEmpty()) item { Section("Counting down") }
            items(upcoming, key = { it.id }) { EventRow(it, onOpen) }
            if (streaks.isNotEmpty()) item { Section("Counting up") }
            items(streaks, key = { it.id }) { EventRow(it, onOpen) }
            item {
                Text(
                    "Tip: long-press your home screen → Widgets → Countdown, then drag the edges to any size.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun Section(text: String) = Text(
    text, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary,
    modifier = Modifier.padding(top = 8.dp),
)

@Composable
private fun EventRow(e: Event, onOpen: (Event) -> Unit) {
    val fmt = DateTimeFormatter.ofPattern("EEE d MMM yyyy")
    val d = e.display()
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable { onOpen(e) },
    ) {
        EventCard(e, aspect = 2.4f, modifier = Modifier.fillMaxWidth())
        Row(Modifier.padding(horizontal = 6.dp, vertical = 6.dp)) {
            Text(e.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text(
                (if (e.mode == Mode.COUNT_UP) "since " else "") + e.date.format(fmt) +
                    if (d.isPast) " · passed" else "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Used by the widget configuration screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickEventScreen(onPick: (Event) -> Unit, onCancel: () -> Unit) {
    val ctx = LocalContext.current
    val events = remember { EventStore.all(ctx) }
    var creating by remember { mutableStateOf<Event?>(null) }
    val c = creating
    if (c != null) {
        EditorScreen(initial = c, onDone = onPick, onDelete = { creating = null }, onPin = null)
        return
    }
    BackHandler(onBack = onCancel)
    Scaffold(
        topBar = { TopAppBar(title = { Text("Choose what this widget shows") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { creating = Event() }, icon = { Icon(Icons.Default.Add, null) }, text = { Text("New event") })
        },
    ) { pad ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp, pad.calculateTopPadding(), 16.dp, 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items(events, key = { it.id }) { EventRow(it, onPick) }
        }
    }
}
