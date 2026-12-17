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

    private class Row(val w: Float, val h: Float, val draw: (Canvas, Float, Float) -> Unit)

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
        drawContent(c, canvas, e, w, h, today)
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
            Row(width, cap.height().toFloat()) { cv, x, y -> cv.drawText(text, x, y + cap.height(), paint) }
        } else {
            val fm = paint.fontMetrics
            val hgt = (fm.descent - fm.ascent) * 0.82f
            Row(width, hgt) { cv, x, y -> cv.drawText(text, x, y - fm.ascent * 0.86f, paint) }
        }
    }

    /** An icon glyph or emoji drawn from its tight bounds. */
    private fun glyphRow(text: String, paint: Paint): Row {
        val b = Rect(); paint.getTextBounds(text, 0, text.length, b)
        return Row(b.width().toFloat(), b.height().toFloat()) { cv, x, y ->
            cv.drawText(text, x - b.left, y - b.top, paint)
        }
    }

    private fun drawContent(c: Context, canvas: Canvas, e: Event, w: Float, h: Float, today: LocalDate) {
        val d = e.display(today)
        val pad = min(w, h) * 0.12f
        val availW = w - pad * 2; val availH = h - pad * 2
        val iconText = e.emoji.ifBlank { e.icon }
        val iconFile = if (e.emoji.isNotBlank()) null else "symbols.ttf"
        val side = e.layout == TextLayout.SIDE && iconText.isNotBlank()

        // Build the rows for a given number size; shrink extras away on tiny widgets.
        fun build(s: Float, extras: Boolean): Pair<List<Row>, Row?> {
            val rows = mutableListOf<Row>()
            if (extras && e.showTitle && e.title.isNotBlank())
                rows += textRow(e.title, textPaint(c, e, "Poppins-Regular.ttf", s * 0.24f, 230), false)
            rows += textRow(d.number, textPaint(c, e, e.font.file, s), true)
            if (e.showLabel && d.label.isNotBlank())
                rows += textRow(d.label, textPaint(c, e, "Poppins-Light.ttf", s * 0.24f, 170), false)
            var icon: Row? = null
            if (iconText.isNotBlank()) {
                val ip = textPaint(c, e, iconFile ?: "Poppins-Regular.ttf", s * (if (side) 0.9f else 0.42f))
                if (iconFile == null) ip.typeface = Typeface.DEFAULT
                icon = glyphRow(iconText, ip)
                if (!side) rows += icon
            }
            if (extras && e.showDate) {
                val fmt = DateTimeFormatter.ofPattern("d MMM yyyy")
                rows += textRow(e.date.format(fmt), textPaint(c, e, "Poppins-Regular.ttf", s * 0.2f, 170), false)
            }
            return rows to icon
        }

        fun gap(s: Float) = s * 0.1f
        fun measure(rows: List<Row>, icon: Row?, s: Float): Pair<Float, Float> {
            val colW = rows.maxOf { it.w }
            val colH = rows.sumOf { it.h.toDouble() }.toFloat() + gap(s) * (rows.size - 1)
            return if (side && icon != null) (icon.w + gap(s) * 2.5f + colW) to max(colH, icon.h)
            else colW to colH
        }

        // Find the largest number size that fits (measure at a reference size, then scale).
        fun fit(extras: Boolean): Triple<Float, List<Row>, Row?> {
            val ref = 100f
            val (r0, i0) = build(ref, extras)
            val (mw, mh) = measure(r0, i0, ref)
            var s = ref * min(availW / mw, availH / mh)
            s = min(s, h * 0.62f) // keep it from looking cramped
            val (r, i) = build(s, extras)
            return Triple(s, r, i)
        }

        var (s, rows, icon) = fit(true)
        if (s < h * 0.3f && (e.showTitle || e.showDate)) {
            val again = fit(false); s = again.first; rows = again.second; icon = again.third
        }
        val (bw, bh) = measure(rows, icon, s)

        val left = when (e.layout) {
            TextLayout.CENTER, TextLayout.SIDE -> (w - bw) / 2f
            else -> pad
        }
        val top = when (e.layout) {
            TextLayout.CENTER, TextLayout.SIDE -> (h - bh) / 2f
            TextLayout.BOTTOM_LEFT -> h - pad - bh
            TextLayout.TOP_LEFT -> pad
        }
        var colLeft = left
        val colW = rows.maxOf { it.w }
        if (side && icon != null) {
            icon.draw(canvas, left, top + (bh - icon.h) / 2f)
            colLeft = left + icon.w + gap(s) * 2.5f
        }
        val colH = rows.sumOf { it.h.toDouble() }.toFloat() + gap(s) * (rows.size - 1)
        var y = top + (bh - colH) / 2f
        val centred = e.layout == TextLayout.CENTER
        for (r in rows) {
            val x = if (centred) colLeft + (colW - r.w) / 2f else colLeft
            r.draw(canvas, x, y)
            y += r.h + gap(s)
        }
    }
}
