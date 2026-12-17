package com.jamie.countdown

import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import com.jamie.countdown.data.*
import com.jamie.countdown.render.WidgetRenderer
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class RenderTest {
    private val today = LocalDate.of(2026, 12, 17)

    @Test fun counts() {
        assertEquals("277", Event(date = today.minusDays(277), mode = Mode.COUNT_UP).display(today).number)
        assertEquals("days", Event(date = today.minusDays(277), mode = Mode.COUNT_UP).display(today).label)
        assertEquals("151", Event(date = LocalDate.of(2027, 5, 17)).display(today).number)
        assertEquals("Today", Event(date = today).display(today).number)
        assertEquals("3 days ago", Event(date = today.minusDays(3)).display(today).let { it.number + " " + it.label })
        val sober = Event(date = today.minusDays(277), mode = Mode.COUNT_UP)
        assertEquals((277 - 180) / 185f, sober.progressFraction(today), 0.001f)
        assertEquals(0.5f, Event(date = today.plusDays(10), progressStart = today.minusDays(10)).progressFraction(today), 0.001f)
        assertEquals("21w 4d", Event(date = today.plusDays(151), units = Units.WEEKS_DAYS).display(today).number)
    }

    @Test fun renderSamples() {
        val c = ApplicationProvider.getApplicationContext<android.content.Context>()
        val out = File(System.getProperty("renderOut") ?: "build/renders").apply { mkdirs() }
        val run = Event(title = "10K race", date = LocalDate.of(2027, 5, 17), icon = "directions_run",
            font = NumberFont.LIGHT, bgType = BgType.GRADIENT, color1 = 0xFF8A5A3C.toInt(), color2 = 0xFF2E2A28.toInt(),
            showLabel = false)
        val sober = Event(title = "Sober", date = today.minusDays(277), mode = Mode.COUNT_UP, color1 = 0xFF0B090D.toInt(), textShadow = false)
        val xmas = Event(title = "Christmas", date = LocalDate.of(2026, 12, 25), emoji = "🎄", units = Units.SLEEPS,
            bgType = BgType.GRADIENT, color1 = 0xFF0F5132.toInt(), color2 = 0xFF8B1E2D.toInt(), font = NumberFont.SEMIBOLD,
            showTitle = true, showDate = true, layout = TextLayout.BOTTOM_LEFT)
        val trip = Event(title = "Japan", date = LocalDate.of(2027, 4, 2), icon = "flight", units = Units.WEEKS_DAYS,
            layout = TextLayout.SIDE, bgType = BgType.GRADIENT, color1 = 0xFF2193B0.toInt(), color2 = 0xFF6DD5ED.toInt(),
            font = NumberFont.CONDENSED, showTitle = true)
        val gmr = Event(title = "Manchester 10K", date = LocalDate.of(2027, 5, 23), progressStart = LocalDate.of(2026, 9, 1))
        val styled = STYLES.map { st -> st.name.lowercase().replace(" ", "_") to st.apply(gmr) } +
            ("sober_calm" to STYLES.first { it.name == "Calm streak" }.apply(sober.copy(customLabel = "days sober"))) +
            ("sober_gmr" to STYLES.first().apply(sober))
        val sizes = listOf("1x1" to (180 to 180), "2x1" to (420 to 200), "4x1" to (900 to 200), "2x2" to (420 to 420), "4x2" to (900 to 420))
        for ((name, e) in listOf("run" to run, "sober" to sober, "xmas" to xmas, "trip" to trip) + styled) for ((s, wh) in sizes) {
            val b = WidgetRenderer.render(c, e, wh.first, wh.second, today)
            File(out, "$name-$s.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
}
