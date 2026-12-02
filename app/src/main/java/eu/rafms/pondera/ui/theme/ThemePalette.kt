package eu.rafms.pondera.ui.theme

import androidx.compose.ui.graphics.Color

/** Each theme pairs its signature swatch with two colors for supporting panels. */
internal enum class ThemePalette(
    val label: String,
    val swatch: Color,
    val secondarySwatch: Color,
    val tertiarySwatch: Color
) {
    Original("Pondera", Color(0xFF47418B), Color(0xFF6FDDB4), Color(0xFFE3A675)),
    TeaGreen("Tea Green", Color(0xFFAACC96), Color(0xFFB8CEE8), Color(0xFFF4BEAE)),
    Forest("Forest", Color(0xFF25533F), Color(0xFFAACC96), Color(0xFFEFCE7B)),
    PeachFrost("Peach Frost", Color(0xFFF4BEAE), Color(0xFFD3B6D3), Color(0xFFAACC96)),
    Blueberry("Blueberry", Color(0xFF52A5CE), Color(0xFF69B9AB), Color(0xFFFFAB86)),
    Bubblegum("Bubblegum", Color(0xFFFF7BAC), Color(0xFFAB9BE0), Color(0xFF72C7AE)),
    GrapeJuice("Grape Juice", Color(0xFF6D1F42), Color(0xFFD3B6D3), Color(0xFFF4BEAE)),
    Lilacs("Lilacs", Color(0xFFD3B6D3), Color(0xFFB8CEE8), Color(0xFFAACC96)),
    ButterYellow("Butter Yellow", Color(0xFFEFCE7B), Color(0xFFA795D5), Color(0xFF76B8A0)),
    IcedBlue("Iced Blue", Color(0xFFB8CEE8), Color(0xFFD3B6D3), Color(0xFFF4BEAE)),
    BloodOrange("Blood Orange", Color(0xFFEF6F3C), Color(0xFFEFCE7B), Color(0xFFB8CEE8)),
    OliveGreen("Olive Green", Color(0xFFAFAB23), Color(0xFFD9BE93), Color(0xFF619F9B))
}
