package com.jamie.countdown.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import android.widget.RemoteViews
import com.jamie.countdown.R
import com.jamie.countdown.data.EventStore
import com.jamie.countdown.render.WidgetRenderer
import com.jamie.countdown.ui.MainActivity
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

class CountdownWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { update(context, manager, it) }
        scheduleMidnight(context)
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, newOptions: Bundle) {
        update(context, manager, id)
    }

    override fun onDeleted(context: Context, ids: IntArray) {
        ids.forEach { EventStore.unbindWidget(context, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_TICK, Intent.ACTION_DATE_CHANGED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED -> refreshAll(context)
            else -> super.onReceive(context, intent)
        }
    }

    companion object {
        const val ACTION_TICK = "com.jamie.countdown.TICK"
        const val EXTRA_EVENT_ID = "event_id"

        /** Redraw every placed widget, e.g. after editing an event or at midnight. */
        fun refreshAll(context: Context) {
            val m = AppWidgetManager.getInstance(context)
            m.getAppWidgetIds(ComponentName(context, CountdownWidget::class.java)).forEach { update(context, m, it) }
            scheduleMidnight(context)
        }

        fun update(context: Context, manager: AppWidgetManager, id: Int) {
            val event = EventStore.eventIdForWidget(context, id)?.let { EventStore.get(context, it) }
            if (event == null) {
                val rv = RemoteViews(context.packageName, R.layout.widget_empty)
                rv.setOnClickPendingIntent(R.id.widget_root, configIntent(context, id))
                manager.updateAppWidget(id, rv)
                return
            }
            val opts = manager.getAppWidgetOptions(id)
            val density = context.resources.displayMetrics.density
            val today = LocalDate.now()

            fun viewsFor(wDp: Float, hDp: Float, budgetPx: Float): RemoteViews {
                // Render at screen density, but stay under RemoteViews' bitmap memory limit.
                val scale = min(density, sqrt(budgetPx / max(1f, wDp * hDp)))
                val bmp = WidgetRenderer.render(context, event, (wDp * scale).toInt(), (hDp * scale).toInt(), today)
                return RemoteViews(context.packageName, R.layout.widget).apply {
                    setImageViewBitmap(R.id.widget_image, bmp)
                    setContentDescription(R.id.widget_image, event.title)
                    setOnClickPendingIntent(R.id.widget_root, openIntent(context, event.id, id))
                }
            }

            // Keep total bitmap memory around ~8 MB.
            val totalBudgetPx = 2_000_000f
            val rv: RemoteViews = if (Build.VERSION.SDK_INT >= 31) {
                @Suppress("DEPRECATION")
                val sizes = opts.getParcelableArrayList<SizeF>(AppWidgetManager.OPTION_APPWIDGET_SIZES)
                    ?.filter { it.width > 0 && it.height > 0 }?.distinct()?.take(4)
                if (!sizes.isNullOrEmpty()) {
                    val budget = totalBudgetPx / sizes.size
                    RemoteViews(sizes.associateWith { viewsFor(it.width, it.height, budget) })
                } else legacy(opts, ::viewsFor, totalBudgetPx)
            } else legacy(opts, ::viewsFor, totalBudgetPx)
            manager.updateAppWidget(id, rv)
        }

        private fun legacy(opts: Bundle, viewsFor: (Float, Float, Float) -> RemoteViews, budget: Float): RemoteViews {
            val minW = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 110).toFloat()
            val maxW = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 110).toFloat()
            val minH = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110).toFloat()
            val maxH = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 110).toFloat()
            val landscape = viewsFor(maxW, minH, budget / 2)
            val portrait = viewsFor(minW, maxH, budget / 2)
            return RemoteViews(landscape, portrait)
        }

        private fun openIntent(context: Context, eventId: String, widgetId: Int): PendingIntent {
            val i = Intent(context, MainActivity::class.java)
                .putExtra(EXTRA_EVENT_ID, eventId)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            return PendingIntent.getActivity(
                context, widgetId, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        private fun configIntent(context: Context, widgetId: Int): PendingIntent {
            val i = Intent(context, WidgetConfigActivity::class.java)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            return PendingIntent.getActivity(
                context, 100_000 + widgetId, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        /** Inexact alarm just after midnight so the day count rolls over. No special permission needed. */
        fun scheduleMidnight(context: Context) {
            val am = context.getSystemService(AlarmManager::class.java) ?: return
            val next = LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() + 30_000
            val pi = PendingIntent.getBroadcast(
                context, 1,
                Intent(context, CountdownWidget::class.java).setAction(ACTION_TICK),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            am.setAndAllowWhileIdle(AlarmManager.RTC, next, pi)
        }
    }
}
