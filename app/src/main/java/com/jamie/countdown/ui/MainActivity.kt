package com.jamie.countdown.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.jamie.countdown.data.Event
import com.jamie.countdown.data.EventStore
import com.jamie.countdown.widget.CountdownWidget
import com.jamie.countdown.widget.requestPin

class MainActivity : ComponentActivity() {
    private var openEventId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        openEventId = intent?.getStringExtra(CountdownWidget.EXTRA_EVENT_ID)
        CountdownWidget.refreshAll(this)
        setContent { AppTheme { App() } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.getStringExtra(CountdownWidget.EXTRA_EVENT_ID)?.let { openEventId = it }
    }

    @Composable
    private fun App() {
        var events by remember { mutableStateOf(EventStore.all(this)) }
        var editing by remember { mutableStateOf<Event?>(null) }

        LaunchedEffect(openEventId) {
            openEventId?.let { id -> EventStore.get(this@MainActivity, id)?.let { editing = it } }
            openEventId = null
        }
        fun reload() { events = EventStore.all(this); CountdownWidget.refreshAll(this) }

        val current = editing
        if (current == null) {
            HomeScreen(
                events = events,
                onOpen = { editing = it },
                onAdd = { editing = Event() },
            )
        } else {
            EditorScreen(
                initial = current,
                onDone = { e -> EventStore.upsert(this, e); editing = null; reload() },
                onDelete = { EventStore.delete(this, current.id); editing = null; reload() },
                onPin = { e -> EventStore.upsert(this, e); reload(); requestPin(this, e) },
            )
        }
    }
}
