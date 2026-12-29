package com.yomismtz.expedientedeldentista.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Typography
import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.yomismtz.expedientedeldentista.settings.BirdPaletteStyle
import com.yomismtz.expedientedeldentista.settings.CardShapeStyle
import com.yomismtz.expedientedeldentista.settings.ColorVisionMode
import com.yomismtz.expedientedeldentista.settings.FontStyle
import com.yomismtz.expedientedeldentista.settings.TextSizeStyle
import com.yomismtz.expedientedeldentista.settings.TouchTargetStyle

data class BirdPalette(
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val tertiary: Color,
    val background: Color,
    val surface: Color,
    val onSurface: Color,
    val primaryContainer: Color,
    val secondaryContainer: Color,
    val outline: Color,
    val accent1: Color = primary,
    val accent2: Color = secondary,
    val accent3: Color = tertiary,
    val accent4: Color = primaryContainer
)

val BirdPaletteChoices: List<BirdPaletteStyle> = listOf(
    BirdPaletteStyle.AGAPORNI,
    BirdPaletteStyle.AVESTRUZ,
    BirdPaletteStyle.BUHO_REAL,
    BirdPaletteStyle.BUITRE,
    BirdPaletteStyle.CARDENAL,
    BirdPaletteStyle.CISNE,
    BirdPaletteStyle.COLIBRI,
    BirdPaletteStyle.COLORIN,
    BirdPaletteStyle.CONDOR,
    BirdPaletteStyle.CUERVO,
    BirdPaletteStyle.FAISAN,
    BirdPaletteStyle.FLAMENCO,
    BirdPaletteStyle.GALLO,
    BirdPaletteStyle.GUACAMAYA_ROJA,
    BirdPaletteStyle.GUACAMAYO_AZUL,
    BirdPaletteStyle.LORO_CABEZA_AMARILLA,
    BirdPaletteStyle.NINFA,
    BirdPaletteStyle.PAJARO_CARPINTERO,
    BirdPaletteStyle.PALOMA,
    BirdPaletteStyle.PATO_ANADE,
    BirdPaletteStyle.PAVO_REAL,
    BirdPaletteStyle.PELICANO,
    BirdPaletteStyle.QUETZAL,
    BirdPaletteStyle.TANGARA,
    BirdPaletteStyle.TUCAN
)

fun paletteDisplayName(style: BirdPaletteStyle, lang: String = "es"): String = when (style) {
    BirdPaletteStyle.AGAPORNI -> if (lang == "en") "Lovebird" else "Agaporni"
    BirdPaletteStyle.AVESTRUZ -> if (lang == "en") "Ostrich" else "Avestruz"
    BirdPaletteStyle.BUHO_REAL -> if (lang == "en") "Eagle owl" else "Búho real"
    BirdPaletteStyle.BUITRE -> if (lang == "en") "Vulture" else "Buitre"
    BirdPaletteStyle.CARDENAL -> if (lang == "en") "Cardinal" else "Cardenal"
    BirdPaletteStyle.CISNE -> if (lang == "en") "Swan" else "Cisne"
    BirdPaletteStyle.COLIBRI -> if (lang == "en") "Hummingbird" else "Colibrí"
    BirdPaletteStyle.COLORIN -> if (lang == "en") "Painted bunting" else "Colorín"
    BirdPaletteStyle.CONDOR -> if (lang == "en") "Andean condor" else "Cóndor"
    BirdPaletteStyle.CUERVO -> if (lang == "en") "Raven" else "Cuervo"
    BirdPaletteStyle.FAISAN -> if (lang == "en") "Pheasant" else "Faisán"
    BirdPaletteStyle.FLAMENCO -> if (lang == "en") "Flamingo" else "Flamenco"
    BirdPaletteStyle.GALLO -> if (lang == "en") "Rooster" else "Gallo"
    BirdPaletteStyle.GUACAMAYA_ROJA -> if (lang == "en") "Scarlet macaw" else "Guacamaya roja"
    BirdPaletteStyle.GUACAMAYO_AZUL -> if (lang == "en") "Blue-and-yellow macaw" else "Guacamayo azul y amarillo"
    BirdPaletteStyle.LORO_CABEZA_AMARILLA -> if (lang == "en") "Yellow-headed parrot" else "Loro cabeza amarilla"
    BirdPaletteStyle.NINFA -> if (lang == "en") "Cockatiel" else "Ninfa"
    BirdPaletteStyle.PAJARO_CARPINTERO -> if (lang == "en") "Woodpecker" else "Pájaro carpintero"
    BirdPaletteStyle.PALOMA -> if (lang == "en") "Dove" else "Paloma"
    BirdPaletteStyle.PATO_ANADE -> if (lang == "en") "Mallard" else "Pato ánade"
    BirdPaletteStyle.PAVO_REAL -> if (lang == "en") "Peacock" else "Pavo real"
    BirdPaletteStyle.PELICANO -> if (lang == "en") "Pelican" else "Pelícano"
    BirdPaletteStyle.QUETZAL -> "Quetzal"
    BirdPaletteStyle.TANGARA -> if (lang == "en") "Paradise tanager" else "Tángara del paraíso"
    BirdPaletteStyle.TUCAN -> if (lang == "en") "Toucan" else "Tucán"
}

private fun relativeLuminance(color: Color): Double {
    fun linear(channel: Float): Double {
        val value = channel.toDouble()
        return if (value <= 0.04045) value / 12.92 else Math.pow((value + 0.055) / 1.055, 2.4)
    }
    return 0.2126 * linear(color.red) + 0.7152 * linear(color.green) + 0.0722 * linear(color.blue)
}

/** WCAG contrast ratio, exposed for palette regression tests. */
fun contrastRatio(foreground: Color, background: Color): Double {
    val first = relativeLuminance(foreground)
    val second = relativeLuminance(background)
    val lighter = maxOf(first, second)
    val darker = minOf(first, second)
    return (lighter + 0.05) / (darker + 0.05)
}

private fun accessibleContentColor(background: Color): Color {
    val white = Color.White
    val nearBlack = Color(0xFF111111)
    return if (contrastRatio(white, background) >= contrastRatio(nearBlack, background)) white else nearBlack
}

private fun accessibleAccentBackground(background: Color): Color {
    val bestContrast = maxOf(
        contrastRatio(Color.White, background),
        contrastRatio(Color(0xFF111111), background)
    )
    return if (bestContrast >= 4.5) background else Color(0xFF333333)
}

fun birdPalette(style: BirdPaletteStyle): BirdPalette {
    fun p(
        a: Long, b: Long, c: Long, bg: Long, pc: Long, sc: Long, on: Long,
        x1: Long, x2: Long, x3: Long, x4: Long
    ) = BirdPalette(
        primary = Color(a), onPrimary = accessibleContentColor(Color(a)), secondary = accessibleAccentBackground(Color(b)), tertiary = Color(c),
        background = Color(bg), surface = Color(0xFFFFFEFC), onSurface = Color(on),
        primaryContainer = Color(pc), secondaryContainer = Color(sc), outline = Color(a).copy(alpha = 0.62f),
        accent1 = Color(x1), accent2 = Color(x2), accent3 = Color(x3), accent4 = Color(x4)
    )
    return when (style) {
        BirdPaletteStyle.AGAPORNI -> p(0xFF287A43,0xFFE6B82E,0xFFED7438,0xFFF3FAEF,0xFFD5EBCB,0xFFFFE8A3,0xFF173B26,0xFF69B85D,0xFFB9D94B,0xFF3C9BCB,0xFF8A5A35)
        BirdPaletteStyle.AVESTRUZ -> p(0xFF66513D,0xFFB58B5A,0xFF7D8790,0xFFFAF5EE,0xFFE9D9C5,0xFFDCE2E6,0xFF382B20,0xFF292522,0xFFC8B7A2,0xFF8D6B4A,0xFFE2C9A5)
        BirdPaletteStyle.BUHO_REAL -> p(0xFF62452F,0xFFD5B47A,0xFF9A6B42,0xFFFAF5EC,0xFFE8D8C1,0xFFF3E5C8,0xFF382719,0xFFB98752,0xFF7B5A43,0xFFDFCEAD,0xFF4B5664)
        BirdPaletteStyle.BUITRE -> p(0xFF4C5962,0xFFB6A58B,0xFF7C8A75,0xFFF3F5F3,0xFFDCE2E3,0xFFE8E2D5,0xFF26343A,0xFF343B3D,0xFF8E9A9E,0xFF6C7760,0xFFC6BBA7)
        BirdPaletteStyle.CARDENAL -> p(0xFF9E1B32,0xFF315C3A,0xFFE0B64B,0xFFFFF4F1,0xFFF4D5D9,0xFFDCEBDD,0xFF4B1720,0xFFCF354C,0xFF7E1628,0xFF3D7B4A,0xFFF0D47A)
        BirdPaletteStyle.CISNE -> p(0xFF526A80,0xFFE4B94F,0xFF9AAFC0,0xFFF2F7FA,0xFFDCE7EF,0xFFFFEFC2,0xFF243747,0xFFFFFFFF,0xFFB7C8D6,0xFF647D91,0xFFE7D8B8)
        BirdPaletteStyle.COLIBRI -> p(0xFF6A2F9B,0xFF0A9C91,0xFFD94B9A,0xFFFAF3FC,0xFFEBDCF4,0xFFD2F1E9,0xFF3B1D55,0xFF24B9B0,0xFFB7E84A,0xFFEA7B38,0xFF3B6FC4)
        BirdPaletteStyle.COLORIN -> p(0xFF174C8C,0xFFDA3D58,0xFF2F9B61,0xFFF2F7FC,0xFFD8E7F7,0xFFFFDCE3,0xFF1D3150,0xFFEDB83F,0xFF8A4BA5,0xFF31A6B8,0xFF74B84B)
        BirdPaletteStyle.CONDOR -> p(0xFF343B45,0xFFB63B35,0xFF8B9AA5,0xFFF3F5F7,0xFFDDE3E8,0xFFFFE1DD,0xFF202831,0xFF16191D,0xFF6D7882,0xFFB9C2C9,0xFFB68B57)
        BirdPaletteStyle.CUERVO -> p(0xFF38334C,0xFF75619A,0xFFB0A5C7,0xFFF5F2F8,0xFFE3DDF0,0xFFE9E3F2,0xFF292238,0xFF17151F,0xFF4E4766,0xFF8D7DB2,0xFFC0B9D0)
        BirdPaletteStyle.FAISAN -> p(0xFF7D3426,0xFF286447,0xFFD3A13B,0xFFFFF5EA,0xFFEED5BC,0xFFD9EBDD,0xFF462117,0xFFB54C2D,0xFF315B9A,0xFF8A4E83,0xFFE2C46B)
        BirdPaletteStyle.FLAMENCO -> p(0xFFB72D68,0xFFF08AA8,0xFF247E91,0xFFFFF3F6,0xFFF7DCE6,0xFFD9EFF1,0xFF541B35,0xFFE84E83,0xFFFFB9C9,0xFFEC6B4D,0xFF7F4A9C)
        BirdPaletteStyle.GALLO -> p(0xFF9E252B,0xFF244F91,0xFFE0B13C,0xFFFFF4EF,0xFFF5D9D4,0xFFDCE7F7,0xFF4D1B20,0xFF356CBA,0xFF4A8B4D,0xFF20242A,0xFFF0D16E)
        BirdPaletteStyle.GUACAMAYA_ROJA -> p(0xFFB3212D,0xFF147A4A,0xFFE5B52D,0xFFFFF4F1,0xFFF7D8D9,0xFFD8F0E1,0xFF4A151C,0xFFEA5B35,0xFF2473B9,0xFF7E3B9B,0xFFF2D45E)
        BirdPaletteStyle.GUACAMAYO_AZUL -> p(0xFF1766A6,0xFFE5B52B,0xFF168A65,0xFFF0F7FC,0xFFD6EAF8,0xFFFFEAB1,0xFF153B5C,0xFF2A9AD0,0xFF1C7D52,0xFFEC7A32,0xFF5A4599)
        BirdPaletteStyle.LORO_CABEZA_AMARILLA -> p(0xFF26764B,0xFFE8C52F,0xFF2C9B73,0xFFF2FAF2,0xFFD8EEDB,0xFFFFF0A8,0xFF1B422C,0xFF78B94D,0xFF1F9C8A,0xFFEA8A35,0xFF4D70B4)
        BirdPaletteStyle.NINFA -> p(0xFF686C75,0xFFE4C13D,0xFFE58A38,0xFFF7F6F1,0xFFE4E5E7,0xFFFFF0B1,0xFF34363B,0xFF9CA0A8,0xFF4A505A,0xFFF0B64A,0xFFE6A0A5)
        BirdPaletteStyle.PAJARO_CARPINTERO -> p(0xFFB52B32,0xFF20252C,0xFF4C7D4B,0xFFF7F5EF,0xFFF1D9D6,0xFFDDEBDD,0xFF42191D,0xFFE2E5E8,0xFF8A5737,0xFF4B6A9B,0xFFE6B84B)
        BirdPaletteStyle.PALOMA -> p(0xFF6E719C,0xFFB9A5D1,0xFF6E9A76,0xFFF7F4FA,0xFFE7E2F0,0xFFE3F0E3,0xFF343451,0xFF9B8DBD,0xFFD7CBE8,0xFF7899B7,0xFFB8C5A0)
        BirdPaletteStyle.PATO_ANADE -> p(0xFF176B59,0xFF8B4A32,0xFFE3C44D,0xFFF2F8F3,0xFFD7EBDD,0xFFF4E6C7,0xFF173C32,0xFF315D9A,0xFFB9C6CD,0xFFB86D39,0xFF4D8A66)
        BirdPaletteStyle.PAVO_REAL -> p(0xFF145B91,0xFF16856E,0xFFC39A2F,0xFFF0F7FA,0xFFD6E9F2,0xFFD8F0E8,0xFF163C50,0xFF2A9BC1,0xFF4E4AA0,0xFF1A9C85,0xFFE4C55A)
        BirdPaletteStyle.PELICANO -> p(0xFF526E83,0xFFE2A9A0,0xFFB9C9D2,0xFFF3F7F8,0xFFDCE8EC,0xFFF8E3E0,0xFF293E4A,0xFF31566F,0xFFDBB34C,0xFF8A9EAA,0xFF6C8B70)
        BirdPaletteStyle.QUETZAL -> p(0xFF08765A,0xFF0C9B8D,0xFFCB3B58,0xFFF0FAF5,0xFFD4F0E3,0xFFD2F2EE,0xFF16483A,0xFF1EAA70,0xFF2765A8,0xFFE0B43F,0xFFB52D4B)
        BirdPaletteStyle.TANGARA -> p(0xFF176C9A,0xFFE5A52E,0xFFCB3B55,0xFFF1F7FA,0xFFD7E9F2,0xFFFFE9BD,0xFF183C51,0xFF28A56A,0xFF7447A1,0xFFDF5B38,0xFFB8D64A)
        BirdPaletteStyle.TUCAN -> p(0xFF252B34,0xFFE5B52C,0xFFEC6B2D,0xFFFFF8E9,0xFFE8E5DA,0xFFFFE9A6,0xFF302719,0xFF0E6E55,0xFF2F9CC3,0xFFE84D4D,0xFF7C4AA5)
    }
}

fun paletteSwatches(style: BirdPaletteStyle): List<Color> {
    val p = birdPalette(style)
    return listOf(
        p.primary, p.secondary, p.tertiary, p.background,
        p.onSurface, p.primaryContainer, p.secondaryContainer, p.outline,
        p.accent1, p.accent2, p.accent3, p.accent4
    )
}

fun fontDisplayName(style: FontStyle, lang: String = "es"): String = when (style) {
    FontStyle.MODERN -> if (lang == "en") "Modern" else "Moderna"
    FontStyle.ROUNDED -> if (lang == "en") "Rounded" else "Redondeada"
    FontStyle.ACADEMIC -> if (lang == "en") "Academic" else "Académica"
    FontStyle.ACCESSIBLE -> if (lang == "en") "Accessible" else "Accesible"
    FontStyle.CLASSIC -> if (lang == "en") "Classic" else "Clásica"
    FontStyle.HANDWRITTEN -> if (lang == "en") "Handwritten" else "Manuscrita"
    FontStyle.COMPACT -> if (lang == "en") "Compact" else "Compacta"
}

fun textSizeDisplayName(style: TextSizeStyle, lang: String = "es"): String = when (style) {
    TextSizeStyle.SMALL -> if (lang == "en") "Small" else "Pequeña"
    TextSizeStyle.NORMAL -> if (lang == "en") "Standard" else "Normal"
    TextSizeStyle.LARGE -> if (lang == "en") "Large" else "Grande"
    TextSizeStyle.EXTRA_LARGE -> if (lang == "en") "Extra large" else "Muy grande"
}

private fun familyFor(style: FontStyle): FontFamily = when (style) {
    FontStyle.MODERN -> FontFamily.SansSerif
    FontStyle.ROUNDED -> FontFamily.Cursive
    FontStyle.ACADEMIC -> FontFamily.Serif
    FontStyle.ACCESSIBLE -> FontFamily.Monospace
    FontStyle.CLASSIC -> FontFamily.Serif
    FontStyle.HANDWRITTEN -> FontFamily.Cursive
    FontStyle.COMPACT -> FontFamily.SansSerif
}

private fun scaledSp(base: Float, textSizeStyle: TextSizeStyle) = (base * textSizeStyle.multiplier).sp

@Composable
fun ExpedienteTheme(
    paletteStyle: BirdPaletteStyle,
    fontStyle: FontStyle,
    textSizeStyle: TextSizeStyle = TextSizeStyle.NORMAL,
    cardShapeStyle: CardShapeStyle = CardShapeStyle.ROUNDED,
    colorVisionMode: ColorVisionMode = ColorVisionMode.STANDARD,
    touchTargetStyle: TouchTargetStyle = TouchTargetStyle.COMFORT_56,
    content: @Composable () -> Unit
) {
    val p = birdPalette(paletteStyle)
    val family = familyFor(fontStyle)
    // Accessibility palettes avoid relying on red/green or blue/yellow differences alone.
    // Statuses in the UI also retain text labels and symbols, not color-only encoding.
    val colors = when (colorVisionMode) {
        ColorVisionMode.STANDARD -> lightColorScheme(
            primary = p.primary,
            onPrimary = p.onPrimary,
            secondary = p.secondary,
            onSecondary = accessibleContentColor(p.secondary),
            tertiary = p.tertiary,
            background = p.background,
            surface = p.surface.copy(alpha = 0.98f),
            onSurface = p.onSurface,
            primaryContainer = p.primaryContainer,
            onPrimaryContainer = p.onSurface,
            secondaryContainer = p.secondaryContainer,
            onSecondaryContainer = p.onSurface,
            tertiaryContainer = p.tertiary.copy(alpha = 0.18f),
            onTertiaryContainer = p.onSurface,
            outline = p.outline,
            surfaceVariant = p.primaryContainer.copy(alpha = 0.58f),
            onSurfaceVariant = p.onSurface.copy(alpha = 0.92f)
        )
        ColorVisionMode.RED_GREEN -> lightColorScheme(
            primary = Color(0xFF005A9C), onPrimary = Color.White,
            secondary = Color(0xFFFFB000), onSecondary = Color(0xFF201600),
            tertiary = Color(0xFF6A3D9A),
            background = Color(0xFFF5F8FC), surface = Color.White, onSurface = Color(0xFF17212B),
            primaryContainer = Color(0xFFDCEEFF), onPrimaryContainer = Color(0xFF102B45),
            secondaryContainer = Color(0xFFFFE7B3), onSecondaryContainer = Color(0xFF3A2900),
            tertiaryContainer = Color(0xFFEDE2FA), onTertiaryContainer = Color(0xFF321B4D),
            error = Color(0xFF9B2C2C), onError = Color.White,
            outline = Color(0xFF526477), surfaceVariant = Color(0xFFE8EEF4),
            onSurfaceVariant = Color(0xFF28394A)
        )
        ColorVisionMode.BLUE_YELLOW -> lightColorScheme(
            primary = Color(0xFF7A285F), onPrimary = Color.White,
            secondary = Color(0xFF087F72), onSecondary = Color.White,
            tertiary = Color(0xFFB44718),
            background = Color(0xFFFAF7F9), surface = Color.White, onSurface = Color(0xFF261C25),
            primaryContainer = Color(0xFFF3DDEC), onPrimaryContainer = Color(0xFF4B183A),
            secondaryContainer = Color(0xFFD8F2EC), onSecondaryContainer = Color(0xFF064A42),
            tertiaryContainer = Color(0xFFFFE3D6), onTertiaryContainer = Color(0xFF5B260E),
            error = Color(0xFF9B2C2C), onError = Color.White,
            outline = Color(0xFF66505F), surfaceVariant = Color(0xFFF0E8EF),
            onSurfaceVariant = Color(0xFF40313D)
        )
        ColorVisionMode.MONOCHROME -> lightColorScheme(
            primary = Color(0xFF171717), onPrimary = Color.White,
            secondary = Color(0xFF4A4A4A), onSecondary = Color.White,
            tertiary = Color(0xFF707070),
            background = Color(0xFFF2F2F2), surface = Color.White, onSurface = Color(0xFF161616),
            primaryContainer = Color(0xFFE0E0E0), onPrimaryContainer = Color(0xFF171717),
            secondaryContainer = Color(0xFFD2D2D2), onSecondaryContainer = Color(0xFF202020),
            tertiaryContainer = Color(0xFFEAEAEA), onTertiaryContainer = Color(0xFF202020),
            error = Color(0xFF333333), onError = Color.White,
            outline = Color(0xFF595959), surfaceVariant = Color(0xFFE6E6E6),
            onSurfaceVariant = Color(0xFF303030)
        )
    }

    val typography = Typography(
        displaySmall = TextStyle(fontFamily = family, fontSize = scaledSp(32f, textSizeStyle)),
        headlineMedium = TextStyle(fontFamily = family, fontSize = scaledSp(26f, textSizeStyle)),
        titleLarge = TextStyle(fontFamily = family, fontSize = scaledSp(22f, textSizeStyle)),
        titleMedium = TextStyle(fontFamily = family, fontSize = scaledSp(18f, textSizeStyle)),
        bodyLarge = TextStyle(fontFamily = family, fontSize = scaledSp(17f, textSizeStyle)),
        bodyMedium = TextStyle(fontFamily = family, fontSize = scaledSp(15f, textSizeStyle)),
        labelLarge = TextStyle(fontFamily = family, fontSize = scaledSp(14f, textSizeStyle))
    )

    val radius = when(cardShapeStyle) { CardShapeStyle.SOFT -> 8.dp; CardShapeStyle.ROUNDED -> 18.dp; CardShapeStyle.SQUARE -> 2.dp }
    val shapes = Shapes(extraSmall=RoundedCornerShape(radius), small=RoundedCornerShape(radius), medium=RoundedCornerShape(radius), large=RoundedCornerShape(radius), extraLarge=RoundedCornerShape(radius))
    val minimumTouchSize = when (touchTargetStyle) {
        TouchTargetStyle.STANDARD_48 -> 48.dp
        TouchTargetStyle.COMFORT_56 -> 56.dp
        TouchTargetStyle.LARGE_64 -> 64.dp
        TouchTargetStyle.EXTRA_LARGE_72 -> 72.dp
    }
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides minimumTouchSize) {
        MaterialTheme(colorScheme = colors, typography = typography, shapes = shapes, content = content)
    }
}
