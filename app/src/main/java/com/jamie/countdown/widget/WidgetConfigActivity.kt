package com.jamie.countdown.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.jamie.countdown.data.EventStore
import com.jamie.countdown.ui.AppTheme
import com.jamie.countdown.ui.PickEventScreen

/** Shown when a widget is placed (or reconfigured): pick which event it shows. */
class WidgetConfigActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val widgetId = intent?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            ?: AppWidgetManager.INVALID_APPWIDGET_ID
        setResult(RESULT_CANCELED, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) { finish(); return }

        setContent {
            AppTheme {
                PickEventScreen(
                    onPick = { event ->
                        EventStore.upsert(this, event) // saves a newly created one too
                        EventStore.bindWidget(this, widgetId, event.id)
                        CountdownWidget.update(this, AppWidgetManager.getInstance(this), widgetId)
                        CountdownWidget.scheduleMidnight(this)
                        setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))
                        finish()
                    },
                    onCancel = { finish() },
                )
            }
        }
    }
}
