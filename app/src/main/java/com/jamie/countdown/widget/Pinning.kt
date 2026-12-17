package com.jamie.countdown.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.jamie.countdown.data.Event
import com.jamie.countdown.data.EventStore

/** Ask the launcher (One UI supports this) to drop a widget for [event] on the home screen. */
fun requestPin(context: Context, event: Event) {
    val m = AppWidgetManager.getInstance(context)
    if (!m.isRequestPinAppWidgetSupported) {
        Toast.makeText(context, "Long-press your home screen → Widgets → Countdown", Toast.LENGTH_LONG).show()
        return
    }
    val cb = PendingIntent.getBroadcast(
        context, event.id.hashCode(),
        Intent(context, PinReceiver::class.java).putExtra(CountdownWidget.EXTRA_EVENT_ID, event.id),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
    )
    m.requestPinAppWidget(ComponentName(context, CountdownWidget::class.java), null, cb)
}

/** Called by the launcher once the pinned widget exists; binds it to the event. */
class PinReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        val eventId = intent.getStringExtra(CountdownWidget.EXTRA_EVENT_ID) ?: return
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        EventStore.bindWidget(context, widgetId, eventId)
        CountdownWidget.update(context, AppWidgetManager.getInstance(context), widgetId)
    }
}
