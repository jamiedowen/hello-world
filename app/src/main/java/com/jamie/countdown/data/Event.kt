package com.jamie.countdown.data

import org.json.JSONObject
import java.time.LocalDate
import java.time.Period
import java.time.temporal.ChronoUnit
import java.util.UUID

/** Count down to a date (holidays, races) or count up from one (sobriety, streaks). */
enum class Mode { COUNT_DOWN, COUNT_UP }

/** How the big number is expressed. */
enum class Units(val label: String) {
    DAYS("Days"),
    WEEKS("Weeks"),
    MONTHS("Months"),
    WEEKS_DAYS("Weeks + days"),
    YMD("Years / months / days"),
    SLEEPS("Sleeps"),
}

enum class BgType { SOLID, GRADIENT, IMAGE }

enum class TextLayout(val label: String) {
    CENTER("Centered"),
    BOTTOM_LEFT("Bottom left"),
    TOP_LEFT("Top left"),
    SIDE("Icon beside"),
}

enum class Pattern(val label: String) { NONE("None"), HONEYCOMB("Honeycomb"), STRIPES("Stripes"), DOTS("Dots"), GRID("Grid") }

/** A strip along the bottom edge. */
enum class Band(val label: String) { NONE("None"), HAZARD("Hazard stripes"), ACCENT("Accent"), CHEVRONS("Chevrons") }

enum class Progress(val label: String) { NONE("None"), BAR("Bar"), HEXES("Hexagons") }

/** Fonts bundled in assets/fonts. */
enum class NumberFont(val label: String, val file: String) {
    THIN("Thin", "Poppins-Thin.ttf"),
    LIGHT("Light", "Poppins-Light.ttf"),
    REGULAR("Regular", "Poppins-Regular.ttf"),
    SEMIBOLD("Semibold", "Poppins-SemiBold.ttf"),
    BOLD_ITALIC("Bold italic", "Poppins-BoldItalic.ttf"),
    BLACK_ITALIC("Black italic", "Poppins-BlackItalic.ttf"),
    CONDENSED("Condensed", "BebasNeue-Regular.ttf"),
    POSTER("Poster", "Anton-Regular.ttf"),
    SCRIPT("Script", "Pacifico-Regular.ttf"),
}

data class Event(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "New event",
    val date: LocalDate = LocalDate.now().plusDays(30),
    val mode: Mode = Mode.COUNT_DOWN,
    val units: Units = Units.DAYS,
    /** Text under the number; blank means automatic ("days", "days to go", ...). */
    val customLabel: String = "",
    /** Material Symbols ligature name, e.g. "directions_run"; blank for none. */
    val icon: String = "",
    /** Emoji alternative to the icon; used when not blank. */
    val emoji: String = "",
    val bgType: BgType = BgType.SOLID,
    val color1: Int = 0xFF0E0B12.toInt(),
    val color2: Int = 0xFF3A2C5A.toInt(),
    /** Absolute path to a copied, downscaled photo in app storage. */
    val imagePath: String = "",
    /** 0..1, vertical focus point for cropping the photo. */
    val imageFocusY: Float = 0.5f,
    /** 0..0.8, black overlay to keep the text readable on photos. */
    val dim: Float = 0.15f,
    val textColor: Int = 0xFFFFFFFF.toInt(),
    val font: NumberFont = NumberFont.BOLD_ITALIC,
    val layout: TextLayout = TextLayout.CENTER,
    val showTitle: Boolean = false,
    val showLabel: Boolean = true,
    val showDate: Boolean = false,
    val textShadow: Boolean = true,
    /** Corner radius as a fraction of the widget's shorter side (0..0.5). */
    val cornerRadius: Float = 0.18f,
    val createdAt: Long = System.currentTimeMillis(),
    // ---- extra styling ----
    val accentColor: Int = 0xFFFFD200.toInt(),
    val pattern: Pattern = Pattern.NONE,
    val patternAlpha: Float = 0.18f,
    val band: Band = Band.NONE,
    val progress: Progress = Progress.NONE,
    /** Where progress starts for a countdown (e.g. when training began). */
    val progressStart: LocalDate = LocalDate.now(),
    /** Draw the name as a filled accent pill. */
    val titleBadge: Boolean = false,
    val uppercase: Boolean = false,
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id); put("title", title); put("date", date.toString())
        put("mode", mode.name); put("units", units.name); put("customLabel", customLabel)
        put("icon", icon); put("emoji", emoji); put("bgType", bgType.name)
        put("color1", color1); put("color2", color2); put("imagePath", imagePath)
        put("imageFocusY", imageFocusY.toDouble()); put("dim", dim.toDouble())
        put("textColor", textColor); put("font", font.name); put("layout", layout.name)
        put("showTitle", showTitle); put("showLabel", showLabel); put("showDate", showDate)
        put("textShadow", textShadow); put("cornerRadius", cornerRadius.toDouble())
        put("createdAt", createdAt)
        put("accentColor", accentColor); put("pattern", pattern.name); put("patternAlpha", patternAlpha.toDouble())
        put("band", band.name); put("progress", progress.name); put("progressStart", progressStart.toString())
        put("titleBadge", titleBadge); put("uppercase", uppercase)
    }

    companion object {
        private inline fun <reified T : Enum<T>> JSONObject.enum(key: String, def: T): T =
            optString(key).let { v -> enumValues<T>().firstOrNull { it.name == v } ?: def }

        fun fromJson(o: JSONObject): Event {
            val d = Event()
            return Event(
                id = o.optString("id", d.id),
                title = o.optString("title", d.title),
                date = runCatching { LocalDate.parse(o.getString("date")) }.getOrDefault(d.date),
                mode = o.enum("mode", d.mode),
                units = o.enum("units", d.units),
                customLabel = o.optString("customLabel"),
                icon = o.optString("icon"),
                emoji = o.optString("emoji"),
                bgType = o.enum("bgType", d.bgType),
                color1 = o.optInt("color1", d.color1),
                color2 = o.optInt("color2", d.color2),
                imagePath = o.optString("imagePath"),
                imageFocusY = o.optDouble("imageFocusY", 0.5).toFloat(),
                dim = o.optDouble("dim", 0.15).toFloat(),
                textColor = o.optInt("textColor", d.textColor),
                font = o.enum("font", d.font),
                layout = o.enum("layout", d.layout),
                showTitle = o.optBoolean("showTitle", d.showTitle),
                showLabel = o.optBoolean("showLabel", d.showLabel),
                showDate = o.optBoolean("showDate", d.showDate),
                textShadow = o.optBoolean("textShadow", d.textShadow),
                cornerRadius = o.optDouble("cornerRadius", 0.18).toFloat(),
                createdAt = o.optLong("createdAt", d.createdAt),
                accentColor = o.optInt("accentColor", d.accentColor),
                pattern = o.enum("pattern", d.pattern),
                patternAlpha = o.optDouble("patternAlpha", 0.18).toFloat(),
                band = o.enum("band", d.band),
                progress = o.enum("progress", d.progress),
                progressStart = runCatching { LocalDate.parse(o.getString("progressStart")) }.getOrDefault(d.progressStart),
                titleBadge = o.optBoolean("titleBadge", d.titleBadge),
                uppercase = o.optBoolean("uppercase", d.uppercase),
            )
        }
    }
}

/** What the widget actually shows: the big number plus the line under it. */
data class Display(val number: String, val label: String, val isPast: Boolean, val days: Long)

fun Event.display(today: LocalDate = LocalDate.now()): Display {
    val signed = ChronoUnit.DAYS.between(today, date) // >0 future, <0 past
    val countingUp = mode == Mode.COUNT_UP
    val days = if (countingUp) -signed else signed
    if (!countingUp && days == 0L) {
        return Display("Today", customLabel.ifBlank { "" }, false, 0)
    }
    val past = days < 0
    val n = kotlin.math.abs(days)
    val from = if (countingUp) date else today
    val to = if (countingUp) today else date

    fun plural(v: Long, word: String) = if (v == 1L) word else word + "s"
    val (number, autoUnit) = when (units) {
        Units.DAYS -> n.toString() to plural(n, "day")
        Units.SLEEPS -> n.toString() to plural(n, "sleep")
        Units.WEEKS -> {
            val w = n / 7.0
            val s = if (n % 7 == 0L) (n / 7).toString() else String.format("%.1f", w)
            s to if (n == 7L) "week" else "weeks"
        }
        Units.MONTHS -> {
            val p = Period.between(minOf(from, to), maxOf(from, to))
            val m = p.toTotalMonths()
            m.toString() to plural(m, "month")
        }
        Units.WEEKS_DAYS -> {
            val w = n / 7; val d = n % 7
            (if (w > 0) "${w}w ${d}d" else "${d}d") to ""
        }
        Units.YMD -> {
            val p = Period.between(minOf(from, to), maxOf(from, to))
            val parts = buildList {
                if (p.years > 0) add("${p.years}y")
                if (p.months > 0) add("${p.months}m")
                add("${p.days}d")
            }
            parts.joinToString(" ") to ""
        }
    }
    val auto = when {
        countingUp -> autoUnit
        past -> listOf(autoUnit, "ago").filter { it.isNotBlank() }.joinToString(" ")
        else -> autoUnit
    }
    return Display(number, customLabel.ifBlank { auto }, past, days)
}

private val MILESTONES = listOf(1L, 7, 14, 30, 60, 90, 180, 365)

/**
 * 0..1. Countdowns: how far from [Event.progressStart] to the date.
 * Count-ups: progress towards the next milestone (1 week, 30 days, 90 days, 1 year, then each year).
 */
fun Event.progressFraction(today: LocalDate = LocalDate.now()): Float {
    if (mode == Mode.COUNT_DOWN) {
        val total = ChronoUnit.DAYS.between(progressStart, date).toFloat()
        if (total <= 0f) return 1f
        return (ChronoUnit.DAYS.between(progressStart, today) / total).coerceIn(0f, 1f)
    }
    val days = ChronoUnit.DAYS.between(date, today).coerceAtLeast(0)
    val prev = MILESTONES.lastOrNull { it <= days }?.let { if (days >= 365) days / 365 * 365 else it } ?: 0L
    val next = MILESTONES.firstOrNull { it > days } ?: ((days / 365 + 1) * 365)
    return ((days - prev).toFloat() / (next - prev)).coerceIn(0f, 1f)
}
