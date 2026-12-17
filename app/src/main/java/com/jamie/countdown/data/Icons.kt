package com.jamie.countdown.data

/** Icons bundled in assets/fonts/symbols.ttf (Material Symbols Rounded subset). */
val ICONS = listOf(
    "directions_run", "sprint", "directions_walk", "hiking", "directions_bike", "pool", "fitness_center",
    "sports_score", "emoji_events", "trophy", "military_tech", "workspace_premium", "sports_soccer", "stadium",
    "flight", "beach_access", "luggage", "sunny", "sailing", "surfing", "downhill_skiing", "ac_unit", "kayaking",
    "camping", "landscape", "forest", "park", "train", "directions_car", "directions_boat",
    "celebration", "cake", "redeem", "festival", "nightlife", "music_note", "theater_comedy", "confirmation_number",
    "restaurant", "wine_bar", "sports_bar", "local_bar", "favorite", "ecg_heart", "star", "rocket_launch",
    "emoji_nature", "hexagon", "flag", "timer", "no_drinks", "smoke_free", "self_improvement", "spa", "eco", "local_florist", "local_fire_department",
    "bolt", "mood", "pets", "home", "work", "school", "event", "hourglass_top",
)

val EMOJIS = listOf(
    "🏃", "🐝", "🏅", "🏆", "✈️", "🏖️", "🌴", "⛰️", "🎄", "🎅", "🎂", "🎉", "💍", "❤️", "🎓",
    "🎸", "🎟️", "⚽", "🚴", "🏊", "🧘", "🌱", "💪", "🔥", "⭐", "🌙", "☀️", "❄️", "🍾",
    "🚭", "🚫", "🍀", "🐶", "👶", "🏠",
)

val SWATCHES = listOf(
    0xFF0B090D, 0xFF1C1B22, 0xFF3A2C5A, 0xFF5B3E96, 0xFF1E3A8A, 0xFF2563EB, 0xFF0E7490, 0xFF0F766E,
    0xFF0F5132, 0xFF65A30D, 0xFFCA8A04, 0xFFEA580C, 0xFFDC2626, 0xFF8B1E2D, 0xFFDB2777, 0xFFF9A8D4,
    0xFF8A5A3C, 0xFF78716C, 0xFFE5E7EB, 0xFFFFFFFF,
).map { it.toInt() }

val GRADIENTS = listOf(
    0xFF3A2C5A to 0xFF0B090D, 0xFFFF7E5F to 0xFFFEB47B, 0xFF2193B0 to 0xFF6DD5ED, 0xFF8E2DE2 to 0xFF4A00E0,
    0xFF11998E to 0xFF38EF7D, 0xFFFC466B to 0xFF3F5EFB, 0xFF0F2027 to 0xFF2C5364, 0xFFF7971E to 0xFFFFD200,
    0xFF0F5132 to 0xFF8B1E2D, 0xFF8A5A3C to 0xFF2E2A28, 0xFFEE9CA7 to 0xFFFFDDE1, 0xFF000428 to 0xFF004E92,
).map { it.first.toInt() to it.second.toInt() }
