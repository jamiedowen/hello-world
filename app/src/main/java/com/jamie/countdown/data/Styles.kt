package com.jamie.countdown.data

/** One-tap looks. They change styling only; name, date and type are kept. */
class Style(val name: String, val apply: (Event) -> Event)

private const val HACIENDA_YELLOW = 0xFFFFD200.toInt()
private const val BEE_GOLD = 0xFFE0A526.toInt()

val STYLES = listOf(
    // Inspired by the Manchester race-day look: worker bee, honeycomb hexagons,
    // gold, and the yellow-and-black Hacienda stripes. No logos or official artwork.
    Style("Manchester 10K") {
        it.copy(
            bgType = BgType.GRADIENT, color1 = 0xFF1D1D1F.toInt(), color2 = 0xFF050505.toInt(), imagePath = it.imagePath,
            dim = 0f, textColor = 0xFFFFFFFF.toInt(), accentColor = HACIENDA_YELLOW,
            pattern = Pattern.HONEYCOMB, patternAlpha = 0.14f, band = Band.HAZARD,
            font = NumberFont.POSTER, layout = TextLayout.CENTER, icon = "emoji_nature", emoji = "🐝",
            showTitle = true, titleBadge = true, uppercase = true, showLabel = true,
            customLabel = if (it.mode == Mode.COUNT_DOWN && it.customLabel.isBlank()) "days to go" else it.customLabel,
            progress = Progress.HEXES, textShadow = false, cornerRadius = 0.12f,
        )
    },
    Style("Manchester gold") {
        it.copy(
            bgType = BgType.GRADIENT, color1 = 0xFFF2C14E.toInt(), color2 = 0xFFB07D12.toInt(), dim = 0f,
            textColor = 0xFF141414.toInt(), accentColor = 0xFF141414.toInt(),
            pattern = Pattern.HONEYCOMB, patternAlpha = 0.16f, band = Band.NONE,
            font = NumberFont.POSTER, icon = "emoji_nature", emoji = "🐝", layout = TextLayout.CENTER,
            showTitle = true, titleBadge = true, uppercase = true, progress = Progress.HEXES, textShadow = false,
        )
    },
    Style("Race day") {
        it.copy(
            bgType = BgType.SOLID, color1 = HACIENDA_YELLOW, dim = 0f, textColor = 0xFF111111.toInt(),
            accentColor = 0xFF111111.toInt(), pattern = Pattern.STRIPES, patternAlpha = 0.07f, band = Band.CHEVRONS,
            font = NumberFont.POSTER, layout = TextLayout.BOTTOM_LEFT, uppercase = true, titleBadge = true,
            showTitle = true, progress = Progress.BAR, textShadow = false, icon = if (it.icon.isBlank() && it.emoji.isBlank()) "directions_run" else it.icon,
        )
    },
    Style("Midnight") {
        it.copy(
            bgType = BgType.SOLID, color1 = 0xFF0B090D.toInt(), dim = 0f, textColor = 0xFFFFFFFF.toInt(),
            accentColor = 0xFFC9B8FF.toInt(), pattern = Pattern.NONE, band = Band.NONE, font = NumberFont.BOLD_ITALIC,
            layout = TextLayout.CENTER, titleBadge = false, uppercase = false, progress = Progress.NONE, textShadow = false,
        )
    },
    Style("Photo") {
        it.copy(
            bgType = if (it.imagePath.isNotBlank()) BgType.IMAGE else it.bgType, dim = 0.2f,
            textColor = 0xFFFFFFFF.toInt(), font = NumberFont.LIGHT, pattern = Pattern.NONE, band = Band.NONE,
            layout = TextLayout.CENTER, titleBadge = false, uppercase = false, progress = Progress.NONE, textShadow = true,
        )
    },
    Style("Sunset") {
        it.copy(
            bgType = BgType.GRADIENT, color1 = 0xFFFF7E5F.toInt(), color2 = 0xFFFEB47B.toInt(), dim = 0f,
            textColor = 0xFFFFFFFF.toInt(), accentColor = 0xFFFFFFFF.toInt(), pattern = Pattern.DOTS, patternAlpha = 0.16f,
            band = Band.NONE, font = NumberFont.SEMIBOLD, layout = TextLayout.BOTTOM_LEFT, titleBadge = false,
            uppercase = false, progress = Progress.BAR, textShadow = true,
        )
    },
    Style("Calm streak") {
        it.copy(
            bgType = BgType.GRADIENT, color1 = 0xFF0F5132.toInt(), color2 = 0xFF11998E.toInt(), dim = 0f,
            textColor = 0xFFFFFFFF.toInt(), accentColor = 0xFFA7F3D0.toInt(), pattern = Pattern.NONE, band = Band.NONE,
            font = NumberFont.THIN, layout = TextLayout.CENTER, titleBadge = false, uppercase = false,
            progress = Progress.BAR, textShadow = false,
        )
    },
    Style("Neon") {
        it.copy(
            bgType = BgType.SOLID, color1 = 0xFF050505.toInt(), dim = 0f, textColor = 0xFF39FF14.toInt(),
            accentColor = 0xFF39FF14.toInt(), pattern = Pattern.GRID, patternAlpha = 0.12f, band = Band.NONE,
            font = NumberFont.CONDENSED, layout = TextLayout.SIDE, uppercase = true, titleBadge = false,
            progress = Progress.BAR, textShadow = false,
        )
    },
    Style("Paper") {
        it.copy(
            bgType = BgType.SOLID, color1 = 0xFFF4EFE6.toInt(), dim = 0f, textColor = 0xFF1C1B22.toInt(),
            accentColor = 0xFFDC2626.toInt(), pattern = Pattern.NONE, band = Band.ACCENT, font = NumberFont.LIGHT,
            layout = TextLayout.TOP_LEFT, uppercase = false, titleBadge = false, showTitle = true,
            progress = Progress.NONE, textShadow = false,
        )
    },
)
