package com.jamie.countdown.ui

import android.app.DatePickerDialog
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jamie.countdown.data.*
import com.jamie.countdown.render.WidgetRenderer
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private enum class PreviewSize(val label: String, val aspect: Float) {
    SMALL("1×1", 1f), WIDE("2×1", 2.1f), WIDER("4×1", 4.2f), BIG("2×2", 1.05f), PANEL("4×2", 2.1f),
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditorScreen(
    initial: Event,
    onDone: (Event) -> Unit,
    onDelete: () -> Unit,
    onPin: ((Event) -> Unit)?,
) {
    val ctx = LocalContext.current
    var e by remember(initial.id) { mutableStateOf(initial) }
    var previewSize by remember { mutableStateOf(PreviewSize.WIDE) }
    var confirmDelete by remember { mutableStateOf(false) }
    BackHandler { onDone(e) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            Images.importPhoto(ctx, uri)?.let { path ->
                if (e.imagePath.isNotBlank() && e.imagePath != initial.imagePath) java.io.File(e.imagePath).delete()
                WidgetRenderer.forgetPhoto(path)
                e = e.copy(bgType = BgType.IMAGE, imagePath = path, dim = maxOf(e.dim, 0.2f))
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (initial.title == "New event") "New event" else "Edit") },
                navigationIcon = { IconButton({ onDone(e) }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
                actions = {
                    IconButton({ confirmDelete = true }) { Icon(Icons.Default.Delete, "Delete") }
                    IconButton({ onDone(e) }) { Icon(Icons.Default.Check, "Save") }
                },
            )
        },
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            // ---- live preview (stays on screen while scrolling the options) ----
            Box(
                Modifier.fillMaxWidth().height(190.dp).padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                val w = when (previewSize) { PreviewSize.SMALL -> 0.42f; PreviewSize.BIG -> 0.48f; PreviewSize.PANEL -> 0.9f; else -> 1f }
                EventCard(e, previewSize.aspect, Modifier.fillMaxWidth(w).fillMaxHeight(if (previewSize == PreviewSize.WIDER) 0.55f else 1f).wrapContentSize())
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.Center) {
                PreviewSize.entries.forEach {
                    FilterChip(previewSize == it, { previewSize = it }, { Text(it.label) }, Modifier.padding(horizontal = 3.dp))
                }
            }
            HorizontalDivider(Modifier.padding(top = 4.dp))

            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Group("Styles") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(STYLES, key = { it.name }) { st ->
                            Column(
                                Modifier.width(132.dp).clip(RoundedCornerShape(14.dp)).clickable { e = st.apply(e) },
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                EventCard(st.apply(e), 1.9f, Modifier.fillMaxWidth())
                                Text(st.name, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                }

                OutlinedTextField(e.title, { e = e.copy(title = it) }, label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Group("Type") {
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        SegmentedButton(e.mode == Mode.COUNT_DOWN, { e = e.copy(mode = Mode.COUNT_DOWN) }, SegmentedButtonDefaults.itemShape(0, 2)) { Text("Count down to") }
                        SegmentedButton(e.mode == Mode.COUNT_UP, { e = e.copy(mode = Mode.COUNT_UP) }, SegmentedButtonDefaults.itemShape(1, 2)) { Text("Count up since") }
                    }
                }

                Group(if (e.mode == Mode.COUNT_UP) "Start date" else "Date") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton({
                            DatePickerDialog(ctx, { _, y, m, d -> e = e.copy(date = LocalDate.of(y, m + 1, d)) },
                                e.date.year, e.date.monthValue - 1, e.date.dayOfMonth).show()
                        }) {
                            Icon(Icons.Default.CalendarMonth, null); Spacer(Modifier.width(8.dp))
                            Text(e.date.format(DateTimeFormatter.ofPattern("EEE d MMM yyyy")))
                        }
                        if (e.mode == Mode.COUNT_UP) {
                            TextButton({ e = e.copy(date = LocalDate.now()) }) { Text("Reset to today") }
                        }
                    }
                }

                Group("Show as") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Units.entries.forEach { FilterChip(e.units == it, { e = e.copy(units = it) }, { Text(it.label) }) }
                    }
                    OutlinedTextField(
                        e.customLabel, { e = e.copy(customLabel = it) },
                        label = { Text("Text under number") },
                        placeholder = { Text("Automatic (e.g. days). Try \"days sober\" or \"sleeps\"") },
                        singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    )
                    Toggle("Show that text", e.showLabel) { e = e.copy(showLabel = it) }
                    Toggle("Show name", e.showTitle) { e = e.copy(showTitle = it) }
                    Toggle("Show date", e.showDate) { e = e.copy(showDate = it) }
                }

                Group("Number style") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(NumberFont.entries) { f ->
                            val sel = e.font == f
                            Column(
                                Modifier.clip(RoundedCornerShape(14.dp))
                                    .background(if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .clickable { e = e.copy(font = f) }.padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text("157", fontFamily = assetFont(f.file), fontSize = 28.sp)
                                Text(f.label, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                Group("Layout") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextLayout.entries.forEach { FilterChip(e.layout == it, { e = e.copy(layout = it) }, { Text(it.label) }) }
                    }
                }

                Group("Symbol") { SymbolPicker(e) { e = it } }

                Group("Accent colour") {
                    Text("Used for patterns, badges, bands and progress", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Swatches(e.accentColor) { e = e.copy(accentColor = it) }
                    CustomColour(e.accentColor) { e = e.copy(accentColor = it) }
                }

                Group("Pattern") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Pattern.entries.forEach { FilterChip(e.pattern == it, { e = e.copy(pattern = it) }, { Text(it.label) }) }
                    }
                    if (e.pattern != Pattern.NONE) LabeledSlider("Pattern strength", e.patternAlpha, 0.03f..0.6f) { e = e.copy(patternAlpha = it) }
                }

                Group("Bottom band") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Band.entries.forEach { FilterChip(e.band == it, { e = e.copy(band = it) }, { Text(it.label) }) }
                    }
                }

                Group("Progress") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Progress.entries.forEach { FilterChip(e.progress == it, { e = e.copy(progress = it) }, { Text(it.label) }) }
                    }
                    if (e.progress != Progress.NONE) {
                        if (e.mode == Mode.COUNT_DOWN) {
                            OutlinedButton({
                                DatePickerDialog(ctx, { _, y, m, d -> e = e.copy(progressStart = LocalDate.of(y, m + 1, d)) },
                                    e.progressStart.year, e.progressStart.monthValue - 1, e.progressStart.dayOfMonth).show()
                            }, Modifier.padding(top = 6.dp)) {
                                Text("Counting from " + e.progressStart.format(DateTimeFormatter.ofPattern("d MMM yyyy")))
                            }
                            Text("e.g. the day your training plan started. Hexagons: one per km.",
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            Text("Fills towards your next milestone: 1 week, 30, 60, 90, 180 days, then each year.",
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                Group("Text extras") {
                    Toggle("Name as a badge", e.titleBadge) { e = e.copy(titleBadge = it, showTitle = it || e.showTitle) }
                    Toggle("CAPITALS", e.uppercase) { e = e.copy(uppercase = it) }
                }

                Group("Background") {
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        BgType.entries.forEachIndexed { i, t ->
                            SegmentedButton(e.bgType == t, {
                                if (t == BgType.IMAGE && e.imagePath.isBlank())
                                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                else e = e.copy(bgType = t)
                            }, SegmentedButtonDefaults.itemShape(i, BgType.entries.size)) {
                                Text(when (t) { BgType.SOLID -> "Colour"; BgType.GRADIENT -> "Gradient"; BgType.IMAGE -> "Photo" })
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    when (e.bgType) {
                        BgType.SOLID -> {
                            Swatches(e.color1) { e = e.copy(color1 = it) }
                            CustomColour(e.color1) { e = e.copy(color1 = it) }
                        }
                        BgType.GRADIENT -> {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(GRADIENTS) { (a, b) ->
                                    Box(
                                        Modifier.size(44.dp).clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(Color(a), Color(b))))
                                            .border(if (e.color1 == a && e.color2 == b) 3.dp else 0.dp, Color.White, CircleShape)
                                            .clickable { e = e.copy(color1 = a, color2 = b) },
                                    )
                                }
                            }
                            Text("Start colour", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 10.dp))
                            Swatches(e.color1) { e = e.copy(color1 = it) }
                            Text("End colour", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 6.dp))
                            Swatches(e.color2) { e = e.copy(color2 = it) }
                        }
                        BgType.IMAGE -> {
                            OutlinedButton({ photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                                Icon(Icons.Default.Image, null); Spacer(Modifier.width(8.dp))
                                Text(if (e.imagePath.isBlank()) "Choose photo" else "Change photo")
                            }
                            LabeledSlider("Photo position (up / down)", e.imageFocusY, 0f..1f) { e = e.copy(imageFocusY = it) }
                        }
                    }
                    LabeledSlider("Darken", e.dim, 0f..0.8f) { e = e.copy(dim = it) }
                    LabeledSlider("Corner roundness", e.cornerRadius, 0f..0.5f) { e = e.copy(cornerRadius = it) }
                }

                Group("Text colour") {
                    Swatches(e.textColor) { e = e.copy(textColor = it) }
                    Toggle("Text shadow", e.textShadow) { e = e.copy(textShadow = it) }
                }

                if (onPin != null) {
                    Button({ onPin(e) }, Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Widgets, null); Spacer(Modifier.width(8.dp)); Text("Add widget to home screen")
                    }
                } else {
                    Button({ onDone(e) }, Modifier.fillMaxWidth()) { Text("Use this for the widget") }
                }
                Spacer(Modifier.height(40.dp))
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete \"${e.title}\"?") },
            text = { Text("Widgets showing it will ask you to pick another event.") },
            confirmButton = { TextButton({ confirmDelete = false; onDelete() }) { Text("Delete") } },
            dismissButton = { TextButton({ confirmDelete = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun Group(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 8.dp))
        content()
    }
}

@Composable
private fun Toggle(text: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onChange(!value) }.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text, Modifier.weight(1f))
        Switch(value, onChange)
    }
}

@Composable
private fun LabeledSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column(Modifier.padding(top = 6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Slider(value, onChange, valueRange = range)
    }
}

@Composable
private fun Swatches(selected: Int, onPick: (Int) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
        items(SWATCHES) { c ->
            Box(
                Modifier.size(36.dp).clip(CircleShape).background(Color(c))
                    .border(if (c == selected) 3.dp else 1.dp, if (c == selected) MaterialTheme.colorScheme.primary else Color(0x33FFFFFF), CircleShape)
                    .clickable { onPick(c) },
            )
        }
    }
}

@Composable
private fun CustomColour(color: Int, onChange: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    TextButton({ open = !open }) { Text(if (open) "Hide custom colour" else "Custom colour…") }
    if (!open) return
    val hsv = remember(color) { FloatArray(3).also { android.graphics.Color.colorToHSV(color, it) } }
    fun set(i: Int, v: Float) { val n = hsv.copyOf(); n[i] = v; onChange(android.graphics.Color.HSVToColor(n)) }
    LabeledSlider("Hue", hsv[0], 0f..360f) { set(0, it) }
    LabeledSlider("Intensity", hsv[1], 0f..1f) { set(1, it) }
    LabeledSlider("Brightness", hsv[2], 0f..1f) { set(2, it) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SymbolPicker(e: Event, onChange: (Event) -> Unit) {
    var tab by remember { mutableIntStateOf(if (e.emoji.isNotBlank()) 1 else 0) }
    val symbols = assetFont("symbols.ttf")
    Row(verticalAlignment = Alignment.CenterVertically) {
        FilterChip(tab == 0, { tab = 0 }, { Text("Icons") })
        Spacer(Modifier.width(6.dp))
        FilterChip(tab == 1, { tab = 1 }, { Text("Emoji") })
        Spacer(Modifier.weight(1f))
        TextButton({ onChange(e.copy(icon = "", emoji = "")) }) { Text("None") }
    }
    val cell = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (tab == 0) ICONS.forEach { name ->
            val sel = e.emoji.isBlank() && e.icon == name
            Box(
                cell.background(if (sel) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                    .clickable { onChange(e.copy(icon = name, emoji = "")) },
                contentAlignment = Alignment.Center,
            ) { Text(name, fontFamily = symbols, fontSize = 26.sp, textAlign = TextAlign.Center, maxLines = 1) }
        } else EMOJIS.forEach { em ->
            val sel = e.emoji == em
            Box(
                cell.background(if (sel) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                    .clickable { onChange(e.copy(emoji = em)) },
                contentAlignment = Alignment.Center,
            ) { Text(em, fontSize = 24.sp) }
        }
    }
    if (tab == 1) {
        OutlinedTextField(
            e.emoji, { onChange(e.copy(emoji = it.take(8))) }, label = { Text("Or type any emoji") },
            singleLine = true, modifier = Modifier.padding(top = 6.dp),
        )
    }
}
