package com.jamie.countdown.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import com.jamie.countdown.data.Event
import com.jamie.countdown.render.WidgetRenderer

/** Draws the event exactly as the home screen widget will. */
@Composable
fun EventCard(event: Event, aspect: Float, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    Canvas(modifier.aspectRatio(aspect)) {
        drawIntoCanvas { WidgetRenderer.draw(ctx, it.nativeCanvas, event, size.width, size.height) }
    }
}
