package com.jamie.countdown.render

import android.content.Context
import android.graphics.*
import com.jamie.countdown.data.*
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.min

/**
 * Draws an event card into a bitmap of an exact pixel size. Used for both the
 * in-app previews and the home screen widgets, so they always match.
 */
object WidgetRenderer {
    private val typefaces = HashMap<String, Typeface>()
    private val photoCache = object : android.util.LruCache<String, Bitmap>(3) {}

    fun typeface(c: Context, file: String): Typeface = synchronized(typefaces) {
        typefaces.getOrPut(file) {
            runCatching { Typeface.createFromAsset(c.assets, "fonts/$file") }.getOrDefault(Typeface.DEFAULT)
        }
    }

    private fun photo(path: String): Bitmap? {
        if (path.isBlank()) return null
        photoCache.get(path)?.let { return it }
        if (!File(path).exists()) return null
        return BitmapFactory.decodeFile(path)?.also { photoCache.put(path, it) }
    }

    fun forgetPhoto(path: String) { photoCache.remove(path) }

    private class Row(val w: Float, val h: Float, val stretch: Boolean = false, val draw: (Canvas, Float, Float, Float) -> Unit)

    fun render(c: Context, e: Event, width: Int, height: Int, today: LocalDate = LocalDate.now()): Bitmap {
        val w = max(width, 8); val h = max(height, 8)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        draw(c, Canvas(bmp), e, w.toFloat(), h.toFloat(), today)
        return bmp
    }

    fun draw(c: Context, canvas: Canvas, e: Event, w: Float, h: Float, today: LocalDate = LocalDate.now()) {
        val short = min(w, h)
        val radius = e.cornerRadius.coerceIn(0f, 0.5f) * short
        val clip = Path().apply { addRoundRect(RectF(0f, 0f, w, h), radius, radius, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(clip)
        drawBackground(canvas, e, w, h)
        if (e.dim > 0f) canvas.drawColor(Color.argb((e.dim.coerceIn(0f, 0.9f) * 255).toInt(), 0, 0, 0))
        drawPattern(canvas, e, w, h)
        val bandH = if (e.band == Band.NONE) 0f else max(6f, min(h * 0.1f, short * 0.14f))
        if (bandH > 0f) drawBand(canvas, e, w, h, bandH)
        drawContent(c, canvas, e, w, h - bandH, today)
        canvas.restore()
    }

    private fun drawBackground(canvas: Canvas, e: Event, w: Float, h: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        when (e.bgType) {
            BgType.SOLID -> canvas.drawColor(e.color1)
            BgType.GRADIENT -> {
                p.shader = LinearGradient(0f, 0f, w, h, e.color1, e.color2, Shader.TileMode.CLAMP)
                canvas.drawRect(0f, 0f, w, h, p)
            }
            BgType.IMAGE -> {
                val img = photo(e.imagePath)
                if (img == null) { canvas.drawColor(e.color1); return }
                // centre-crop, with a movable vertical focus point
                val scale = max(w / img.width, h / img.height)
                val sw = w / scale; val sh = h / scale
                val left = (img.width - sw) / 2f
                val top = (img.height - sh) * e.imageFocusY.coerceIn(0f, 1f)
                val src = Rect(left.toInt(), top.toInt(), (left + sw).toInt(), (top + sh).toInt())
                canvas.drawBitmap(img, src, RectF(0f, 0f, w, h), p)
            }
        }
    }


    private fun hexPath(cx: Float, cy: Float, r: Float, path: Path = Path()): Path {
        // pointy-top hexagon
        for (i in 0 until 6) {
            val a = Math.toRadians((60.0 * i) - 90.0)
            val x = cx + r * Math.cos(a).toFloat(); val y = cy + r * Math.sin(a).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close(); return path
    }

    private fun drawPattern(canvas: Canvas, e: Event, w: Float, h: Float) {
        if (e.pattern == Pattern.NONE) return
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = e.accentColor; alpha = (e.patternAlpha.coerceIn(0f, 1f) * 255).toInt()
        }
        val unit = min(w, h)
        when (e.pattern) {
            Pattern.HONEYCOMB -> {
                val r = unit / 5.5f
                p.style = Paint.Style.STROKE; p.strokeWidth = max(1.5f, r * 0.09f)
                val dx = Math.sqrt(3.0).toFloat() * r; val dy = 1.5f * r
                val path = Path()
                var row = 0; var y = -r
                while (y < h + r) {
                    var x = if (row % 2 == 0) 0f else dx / 2
                    while (x < w + dx) { hexPath(x, y, r * 0.94f, path); x += dx }
                    y += dy; row++
                }
                canvas.drawPath(path, p)
            }
            Pattern.STRIPES -> {
                val gap = unit / 6f
                p.strokeWidth = gap * 0.35f
                var x = -h
                while (x < w) { canvas.drawLine(x, h, x + h, 0f, p); x += gap }
            }
            Pattern.DOTS -> {
                val gap = unit / 7f
                var y = gap / 2
                while (y < h) { var x = gap / 2; while (x < w) { canvas.drawCircle(x, y, gap * 0.12f, p); x += gap }; y += gap }
            }
            Pattern.GRID -> {
                val gap = unit / 6f; p.strokeWidth = max(1f, gap * 0.04f)
                var x = 0f; while (x < w) { canvas.drawLine(x, 0f, x, h, p); x += gap }
                var y = 0f; while (y < h) { canvas.drawLine(0f, y, w, y, p); y += gap }
            }
            Pattern.NONE -> {}
        }
    }

    private fun drawBand(canvas: Canvas, e: Event, w: Float, h: Float, bh: Float) {
        val top = h - bh
        canvas.save(); canvas.clipRect(0f, top, w, h)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        when (e.band) {
            Band.HAZARD -> {
                canvas.drawColor(e.accentColor)
                p.color = 0xFF111111.toInt()
                val step = bh * 1.4f
                var x = -bh
                while (x < w + bh) {
                    val path = Path().apply {
                        moveTo(x, h); lineTo(x + step / 2, h); lineTo(x + step / 2 + bh, top); lineTo(x + bh, top); close()
                    }
                    canvas.drawPath(path, p); x += step
                }
            }
            Band.ACCENT -> canvas.drawColor(e.accentColor)
            Band.CHEVRONS -> {
                p.color = e.accentColor; p.style = Paint.Style.STROKE; p.strokeWidth = bh * 0.22f
                p.strokeJoin = Paint.Join.MITER
                val step = bh * 0.9f; var x = 0f
                while (x < w + step) {
                    val path = Path().apply { moveTo(x, top + bh * 0.2f); lineTo(x + bh * 0.3f, top + bh / 2); lineTo(x, h - bh * 0.2f) }
                    canvas.drawPath(path, p); x += step
                }
            }
            Band.NONE -> {}
        }
        canvas.restore()
    }

    private fun onColour(bg: Int): Int {
        val l = (0.299 * Color.red(bg) + 0.587 * Color.green(bg) + 0.114 * Color.blue(bg)) / 255
        return if (l > 0.6) 0xFF111111.toInt() else Color.WHITE
    }

    /** The name inside a filled accent pill. */
    private fun badgeRow(text: String, paint: Paint, accent: Int): Row {
        paint.color = onColour(accent); paint.clearShadowLayer()
        val cap = Rect().also { paint.getTextBounds("H", 0, 1, it) }.height().toFloat()
        val padX = paint.textSize * 0.55f; val padY = paint.textSize * 0.32f
        val tw = paint.measureText(text)
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        return Row(tw + padX * 2, cap + padY * 2) { cv, x, y, _ ->
            val r = (cap + padY * 2) / 2f
            cv.drawRoundRect(RectF(x, y, x + tw + padX * 2, y + cap + padY * 2), r * 0.35f, r * 0.35f, bg)
            cv.drawText(text, x + padX, y + padY + cap, paint)
        }
    }

    private fun barRow(e: Event, frac: Float, s: Float): Row {
        val hgt = max(3f, s * 0.07f)
        return Row(s * 1.4f, hgt, stretch = true) { cv, x, y, width ->
            val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = e.textColor; alpha = 60 }
            val fg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = e.accentColor }
            val r = hgt / 2
            cv.drawRoundRect(RectF(x, y, x + width, y + hgt), r, r, bg)
            if (frac > 0f) cv.drawRoundRect(RectF(x, y, x + max(hgt, width * frac), y + hgt), r, r, fg)
        }
    }

    /** Ten hexagons, one per km, filled as the day gets closer. */
    private fun hexRow(e: Event, frac: Float, s: Float): Row {
        val n = 10
        val r = s * 0.085f
        val hexW = Math.sqrt(3.0).toFloat() * r
        val gap = r * 0.25f
        val total = n * hexW + (n - 1) * gap
        val filled = Math.round(frac * n)
        return Row(total, r * 2) { cv, x, y, _ ->
            val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = e.accentColor }
            val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = e.textColor; alpha = 110; style = Paint.Style.STROKE; strokeWidth = max(1f, r * 0.16f)
            }
            for (i in 0 until n) {
                val path = hexPath(x + hexW / 2 + i * (hexW + gap), y + r, r * 0.92f)
                cv.drawPath(path, if (i < filled) fill else line)
            }
        }
    }

    private fun textPaint(c: Context, e: Event, file: String, size: Float, alpha: Int = 255) =
        Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            typeface = typeface(c, file)
            textSize = size
            color = e.textColor
            this.alpha = alpha * Color.alpha(e.textColor) / 255
            if (e.textShadow) setShadowLayer(max(2f, size * 0.08f), 0f, size * 0.03f, 0x88000000.toInt())
        }

    /** A single line of text measured tightly so rows stack neatly. */
    private fun textRow(text: String, paint: Paint, capHeightOnly: Boolean): Row {
        val b = Rect(); paint.getTextBounds(text, 0, text.length, b)
        val width = paint.measureText(text)
        return if (capHeightOnly) {
            // Use the cap height of the font, not this string, so "7" and "Today" line up the same.
            val cap = Rect().also { paint.getTextBounds("H", 0, 1, it) }
            Row(width, cap.height().toFloat()) { cv, x, y, _ -> cv.drawText(text, x, y + cap.height(), paint) }
        } else {
            val fm = paint.fontMetrics
            val hgt = (fm.descent - fm.ascent) * 0.82f
            Row(width, hgt) { cv, x, y, _ -> cv.drawText(text, x, y - fm.ascent * 0.86f, paint) }
        }
    }

    /** An icon glyph or emoji drawn from its tight bounds. */
    private fun glyphRow(text: String, paint: Paint): Row {
        val b = Rect(); paint.getTextBounds(text, 0, text.length, b)
        return Row(b.width().toFloat(), b.height().toFloat()) { cv, x, y, _ ->
            cv.drawText(text, x - b.left, y - b.top, paint)
        }
    }

    private class Parts(val head: List<Row>, val tail: List<Row>, val sideIcon: Row?)

    private fun drawContent(c: Context, canvas: Canvas, e: Event, w: Float, h: Float, today: LocalDate) {
        val d = e.display(today)
        val pad = min(w, h) * 0.12f
        val availW = w - pad * 2; val availH = h - pad * 2
        val iconText = e.emoji.ifBlank { e.icon }
        val iconFile = if (e.emoji.isNotBlank()) null else "symbols.ttf"
        val side = e.layout == TextLayout.SIDE && iconText.isNotBlank()

        /**
         * head = name + number, tail = label, icon, progress, date.
         * [k] enlarges the tail when it sits beside the number on wide widgets.
         */
        fun build(s: Float, extras: Boolean, k: Float): Parts {
            val head = mutableListOf<Row>(); val tail = mutableListOf<Row>()
            val title = if (e.uppercase) e.title.uppercase() else e.title
            if (extras && e.showTitle && title.isNotBlank()) head +=
                if (e.titleBadge) badgeRow(title, textPaint(c, e, "Poppins-SemiBold.ttf", s * 0.2f), e.accentColor)
                else textRow(title, textPaint(c, e, "Poppins-Regular.ttf", s * 0.24f, 230), false)
            head += textRow(d.number, textPaint(c, e, e.font.file, s), true)
            val ts = s * k
            if (e.showLabel && d.label.isNotBlank()) {
                val label = if (e.uppercase) d.label.uppercase() else d.label
                val lp = textPaint(c, e, if (e.uppercase) "Poppins-SemiBold.ttf" else "Poppins-Light.ttf", ts * (if (e.uppercase) 0.19f else 0.24f), 170)
                if (e.uppercase) lp.letterSpacing = 0.12f
                tail += textRow(label, lp, false)
            }
            var icon: Row? = null
            if (iconText.isNotBlank()) {
                val ip = textPaint(c, e, iconFile ?: "Poppins-Regular.ttf", if (side) s * 0.9f else ts * 0.42f)
                if (iconFile == null) ip.typeface = Typeface.DEFAULT
                icon = glyphRow(iconText, ip)
                if (!side) tail += icon
            }
            if (e.progress != Progress.NONE) {
                val f = e.progressFraction(today)
                tail += if (e.progress == Progress.BAR) barRow(e, f, ts) else hexRow(e, f, ts)
            }
            if (extras && e.showDate) {
                val fmt = DateTimeFormatter.ofPattern("d MMM yyyy")
                val ds = e.date.format(fmt).let { if (e.uppercase) it.uppercase() else it }
                tail += textRow(ds, textPaint(c, e, "Poppins-Regular.ttf", ts * 0.2f, 170), false)
            }
            return Parts(head, tail, if (side) icon else null)
        }

        fun gap(s: Float) = s * 0.1f
        fun colSize(rows: List<Row>, s: Float): Pair<Float, Float> =
            if (rows.isEmpty()) 0f to 0f
            else rows.maxOf { it.w } to rows.sumOf { it.h.toDouble() }.toFloat() + gap(s) * (rows.size - 1)

        /** Columns left to right: [side icon], head(+tail when stacked), [tail when split]. */
        fun columns(p: Parts, split: Boolean): List<List<Row>> = buildList {
            p.sideIcon?.let { add(listOf(it)) }
            if (split) { add(p.head); add(p.tail) } else add(p.head + p.tail)
        }

        fun measure(cols: List<List<Row>>, s: Float): Pair<Float, Float> {
            val sizes = cols.map { colSize(it, s) }
            return (sizes.sumOf { it.first.toDouble() }.toFloat() + gap(s) * 2.5f * (cols.size - 1)) to sizes.maxOf { it.second }
        }

        class Fit(val s: Float, val cols: List<List<Row>>)
        // Largest number size that fits: measure at a reference size, then scale.
        fun fit(extras: Boolean, split: Boolean): Fit {
            val ref = 100f; val k = if (split) 1.35f else 1f
            val (mw, mh) = measure(columns(build(ref, extras, k), split), ref)
            val s = min(ref * min(availW / mw, availH / mh), h * 0.62f)
            return Fit(s, columns(build(s, extras, k), split))
        }

        fun best(extras: Boolean): Fit {
            val stacked = fit(extras, false)
            val canSplit = !side && w / h >= 1.6f && build(100f, extras, 1f).tail.isNotEmpty()
            if (!canSplit) return stacked
            val split = fit(extras, true)
            return if (split.s > stacked.s * 1.2f) split else stacked
        }

        var f = best(true)
        if (f.s < h * 0.3f && (e.showTitle || e.showDate)) f = best(false)
        val s = f.s
        val (bw, bh) = measure(f.cols, s)

        val left = when (e.layout) {
            TextLayout.CENTER, TextLayout.SIDE -> (w - bw) / 2f
            else -> pad
        }
        val top = when (e.layout) {
            TextLayout.CENTER, TextLayout.SIDE -> (h - bh) / 2f
            TextLayout.BOTTOM_LEFT -> h - pad - bh
            TextLayout.TOP_LEFT -> pad
        }
        val centred = e.layout == TextLayout.CENTER && f.cols.size == 1
        var x0 = left
        for (col in f.cols) {
            val (cw, ch) = colSize(col, s)
            var y = top + (bh - ch) / 2f
            for (r in col) {
                val rw = if (r.stretch) cw else r.w
                val x = if (centred) x0 + (cw - rw) / 2f else x0
                r.draw(canvas, x, y, rw)
                y += r.h + gap(s)
            }
            x0 += cw + gap(s) * 2.5f
        }
    }
}
