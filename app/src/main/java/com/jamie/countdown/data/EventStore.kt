package com.jamie.countdown.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate

/** Tiny JSON-file store: events plus which event each home-screen widget shows. */
object EventStore {
    private const val PREFS = "countdown"
    private const val KEY_EVENTS = "events"
    private const val KEY_WIDGETS = "widgets"
    private const val KEY_SEEDED = "seeded"

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    @Synchronized
    fun all(c: Context): List<Event> {
        val p = prefs(c)
        if (!p.getBoolean(KEY_SEEDED, false)) {
            p.edit().putBoolean(KEY_SEEDED, true).apply()
            saveAll(c, samples())
        }
        val arr = JSONArray(p.getString(KEY_EVENTS, null) ?: "[]")
        return (0 until arr.length()).map { Event.fromJson(arr.getJSONObject(it)) }
    }

    fun get(c: Context, id: String): Event? = all(c).firstOrNull { it.id == id }

    @Synchronized
    fun upsert(c: Context, e: Event) {
        val list = all(c).toMutableList()
        val i = list.indexOfFirst { it.id == e.id }
        if (i >= 0) list[i] = e else list.add(e)
        saveAll(c, list)
    }

    @Synchronized
    fun delete(c: Context, id: String) {
        val e = get(c, id)
        if (e != null && e.imagePath.isNotBlank()) File(e.imagePath).delete()
        saveAll(c, all(c).filterNot { it.id == id })
    }

    private fun saveAll(c: Context, list: List<Event>) {
        val arr = JSONArray().apply { list.forEach { put(it.toJson()) } }
        prefs(c).edit().putString(KEY_EVENTS, arr.toString()).apply()
    }

    // ---- widget id -> event id ----
    private fun widgetMap(c: Context) = JSONObject(prefs(c).getString(KEY_WIDGETS, null) ?: "{}")

    fun eventIdForWidget(c: Context, widgetId: Int): String? =
        widgetMap(c).optString(widgetId.toString()).ifBlank { null }

    @Synchronized
    fun bindWidget(c: Context, widgetId: Int, eventId: String) {
        val m = widgetMap(c).put(widgetId.toString(), eventId)
        prefs(c).edit().putString(KEY_WIDGETS, m.toString()).apply()
    }

    @Synchronized
    fun unbindWidget(c: Context, widgetId: Int) {
        val m = widgetMap(c); m.remove(widgetId.toString())
        prefs(c).edit().putString(KEY_WIDGETS, m.toString()).apply()
    }

    private fun samples(): List<Event> {
        val today = LocalDate.now()
        return listOf(
            Event(
                title = "10K race", date = LocalDate.of(today.year + if (today.monthValue > 5) 1 else 0, 5, 17),
                icon = "directions_run", font = NumberFont.LIGHT, bgType = BgType.GRADIENT,
                color1 = 0xFF8A5A3C.toInt(), color2 = 0xFF2E2A28.toInt(), showLabel = false, showTitle = true,
            ),
            Event(
                title = "Sober", date = today.minusDays(277), mode = Mode.COUNT_UP,
                font = NumberFont.BOLD_ITALIC, color1 = 0xFF0B090D.toInt(), textShadow = false,
            ),
            Event(
                title = "Christmas", date = LocalDate.of(today.year + if (today.monthValue == 12 && today.dayOfMonth > 25) 1 else 0, 12, 25),
                icon = "redeem", units = Units.SLEEPS, bgType = BgType.GRADIENT,
                color1 = 0xFF0F5132.toInt(), color2 = 0xFF8B1E2D.toInt(), font = NumberFont.SEMIBOLD, showTitle = true,
            ),
        )
    }
}
