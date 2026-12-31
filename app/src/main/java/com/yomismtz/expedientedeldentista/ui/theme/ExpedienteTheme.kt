package com.yomismtz.expedientedeldentista.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.yomismtz.expedientedeldentista.settings.BirdPaletteStyle
import com.yomismtz.expedientedeldentista.settings.CardShapeStyle
import com.yomismtz.expedientedeldentista.settings.ColorVisionMode
import com.yomismtz.expedientedeldentista.settings.FontStyle
import com.yomismtz.expedientedeldentista.settings.TextSizeStyle
import java.text.Collator
import java.util.Locale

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
    val outline: Color
)

private val spanishPaletteCollator: Collator = Collator.getInstance(Locale("es"))

// El selector siempre se presenta en orden alfabético español, respetando acentos.
val BirdPaletteChoices: List<BirdPaletteStyle> = BirdPaletteStyle.entries.sortedWith { first, second ->
    spanishPaletteCollator.compare(paletteDisplayName(first, "es"), paletteDisplayName(second, "es"))
}

fun paletteDisplayName(style: BirdPaletteStyle, lang: String = "es"): String = when (style) {
    BirdPaletteStyle.AGAPORNI -> if(lang=="en") "Green lovebird" else "Agaporni verde"
    BirdPaletteStyle.TUCAN -> if(lang=="en") "Toucan" else "Tucán"
    BirdPaletteStyle.NINFA -> if(lang=="en") "Cockatiel" else "Ninfa"
    BirdPaletteStyle.BUHO -> if(lang=="en") "Owl" else "Búho"
    BirdPaletteStyle.CUERVO -> if(lang=="en") "Raven" else "Cuervo"
    BirdPaletteStyle.GUACAMAYA -> if(lang=="en") "Macaw" else "Guacamayo"
    BirdPaletteStyle.PAVO_REAL -> if(lang=="en") "Peacock" else "Pavo real"
    BirdPaletteStyle.COLIBRI -> if(lang=="en") "Hummingbird" else "Colibrí"
    BirdPaletteStyle.QUETZAL -> "Quetzal"
    BirdPaletteStyle.GALLO -> if(lang=="en") "Rooster" else "Gallo"
    BirdPaletteStyle.PERRO -> if(lang=="en") "Dog" else "Perro"
    BirdPaletteStyle.GATO -> if(lang=="en") "Cat" else "Gato"
    BirdPaletteStyle.CONEJO -> if(lang=="en") "Rabbit" else "Conejo"
    BirdPaletteStyle.ELEFANTE -> if(lang=="en") "Elephant" else "Elefante"
    BirdPaletteStyle.DELFIN -> if(lang=="en") "Dolphin" else "Delfín"
    BirdPaletteStyle.MURCIELAGO_NOCHE -> if(lang=="en") "Bat" else "Murciélago"
    BirdPaletteStyle.PANDA_MONO -> "Panda"
    BirdPaletteStyle.SERPIENTE -> if(lang=="en") "Snake" else "Serpiente"
    BirdPaletteStyle.IGUANA -> "Iguana"
    BirdPaletteStyle.RANA_VERDE -> if(lang=="en") "Frog" else "Rana"
    BirdPaletteStyle.AJOLOTE -> if(lang=="en") "Axolotl" else "Ajolote"
    BirdPaletteStyle.ABEJA_CONTRASTE -> if(lang=="en") "Bee" else "Abeja"
    BirdPaletteStyle.FAISAN -> if(lang=="en") "Pheasant" else "Faisán"
    BirdPaletteStyle.ZANCUDO -> if(lang=="en") "Mosquito" else "Zancudo"
}

fun birdPalette(style: BirdPaletteStyle): BirdPalette {
    fun p(a:Long,b:Long,c:Long,bg:Long,pc:Long,sc:Long,on:Long=0xFF29232AL)=BirdPalette(Color(a),Color.White,Color(b),Color(c),Color(bg),Color(bg).copy(alpha=0.88f),Color(on),Color(pc),Color(sc),Color(a).copy(alpha=0.55f))
    return when(style){
        BirdPaletteStyle.AGAPORNI -> BirdPalette(Color(0xFF78B77A),Color.White,Color(0xFFF3D77A),Color(0xFFF29A5A),Color(0xFFF4FAEF),Color(0xFFFFFCFF),Color(0xFF173B63),Color(0xFFCFE8C8),Color(0xFF8ECBE3),Color(0xFF008C95))
        BirdPaletteStyle.TUCAN -> p(0xFFF2C230,0xFF202124,0xFFF28C28,0xFFFFFAE8,0xFFFFED9B,0xFFE4E4E4,0xFF59400A)
        BirdPaletteStyle.NINFA -> p(0xFF74777D,0xFFF0C83F,0xFFF28B35,0xFFFAF9F2,0xFFE6E7E8,0xFFFFF0AD,0xFF41434A)
        BirdPaletteStyle.BUHO -> p(0xFF76513D,0xFFD8B98C,0xFF9A714F,0xFFFFF8F0,0xFFEAD9CA,0xFFF5E7CF,0xFF55351F)
        BirdPaletteStyle.CUERVO -> p(0xFF5D4388,0xFF191820,0xFF8870AE,0xFFF5F2F8,0xFFE7DFF2,0xFFDCD9E1,0xFF302044)
        BirdPaletteStyle.GUACAMAYA -> p(0xFFC72E36,0xFF2874C6,0xFFF2C438,0xFFFFF5F3,0xFFFFD9DC,0xFFD8E9FC,0xFF5A2027)
        BirdPaletteStyle.PERRO -> p(0xFF8B6F47,0xFF2F2925,0xFFE7C79A,0xFFF7F0E5,0xFFD8C19F,0xFFB8A58C,0xFF49331F)
        BirdPaletteStyle.GATO -> p(0xFF53606D,0xFFB35C88,0xFF6F4C8E,0xFFF1EDF5,0xFFCBD3DC,0xFFE5BED1,0xFF34404D)
        BirdPaletteStyle.CONEJO -> p(0xFFD05B91,0xFFF6C5D8,0xFF7D5A8C,0xFFFFEAF3,0xFFFFBCD5,0xFFE8D4F0,0xFF63334F)
        BirdPaletteStyle.ELEFANTE -> p(0xFF596875,0xFF93A4B0,0xFF345E7A,0xFFEAF0F3,0xFFC8D2D9,0xFFD3E4EE,0xFF354957)
        BirdPaletteStyle.SERPIENTE -> p(0xFF6B8E23,0xFFD4E157,0xFF274E13,0xFFF0F5CF,0xFFC8DB72,0xFFE3ED9A,0xFF354719)
        BirdPaletteStyle.IGUANA -> p(0xFF177245,0xFF56B870,0xFF8B6F47,0xFFE5F3E8,0xFFAED9B8,0xFFD7C8A9,0xFF194B35)
        BirdPaletteStyle.DELFIN -> p(0xFF1F8DBA,0xFF62D0D9,0xFF0E5F88,0xFFE2F7FA,0xFFAEE5EC,0xFFC8F2F1,0xFF174B63)
        BirdPaletteStyle.AJOLOTE -> p(0xFFD77FA8,0xFF8056A5,0xFFF0A7C6,0xFFFFF4FA,0xFFF7DCE9,0xFFE9DDF3,0xFF61344F)
        BirdPaletteStyle.PAVO_REAL -> p(0xFF176A9A,0xFF138C7A,0xFFB99132,0xFFF0F8FA,0xFFD4EAF4,0xFFD6F1EA,0xFF17495A)
        BirdPaletteStyle.COLIBRI -> p(0xFF8A3FA8,0xFF1BA89C,0xFFD85A9D,0xFFF8F2FA,0xFFEBDCF4,0xFFD5F2ED,0xFF4B285C)
        BirdPaletteStyle.QUETZAL -> p(0xFF087C62,0xFF15A69B,0xFFC43E58,0xFFF0FAF6,0xFFD2F1E5,0xFFD4F4F0,0xFF174A3F)
        BirdPaletteStyle.RANA_VERDE -> p(0xFF16803A,0xFF8BC34A,0xFFF4D03F,0xFFE6F4D7,0xFFB7DD8A,0xFFFFE58A,0xFF28502B)
        BirdPaletteStyle.MURCIELAGO_NOCHE -> BirdPalette(Color(0xFF243B66),Color.White,Color(0xFF536D9B),Color(0xFF7184AD),Color(0xFFEFF3FA),Color(0xFFF8FAFD),Color(0xFF17243D),Color(0xFFD9E2F1),Color(0xFFE4EAF4),Color(0xFF71809A))
        BirdPaletteStyle.PANDA_MONO -> BirdPalette(Color(0xFF303030),Color.White,Color(0xFF666666),Color(0xFF8A8A8A),Color(0xFFF5F5F5),Color.White,Color(0xFF344047),Color(0xFFE2E2E2),Color(0xFFECECEC),Color(0xFF777777))
        BirdPaletteStyle.ABEJA_CONTRASTE -> BirdPalette(Color(0xFF111111),Color.White,Color(0xFFFFD600),Color(0xFF005BBB),Color.White,Color.White,Color(0xFF493B00),Color(0xFFFFE766),Color(0xFFDDEBFF),Color(0xFF777777))
        BirdPaletteStyle.GALLO -> p(0xFF145DA0,0xFFF8FAFC,0xFFC62828,0xFFF1F6FB,0xFFB9D7EF,0xFFF2C2C2,0xFF183B60)
        BirdPaletteStyle.FAISAN -> p(0xFF8C3F2B,0xFF2F6B45,0xFFD9A441,0xFFFFF4E8,0xFFE9C6A5,0xFFD6E8D2,0xFF572D20)
        BirdPaletteStyle.ZANCUDO -> p(0xFF455A64,0xFF26A69A,0xFF90A4AE,0xFFEEF5F5,0xFFC9E5E1,0xFFDCE6EA,0xFF29444B)
    }
}

fun paletteSwatches(style: BirdPaletteStyle): List<Color> {
    val p = birdPalette(style)
    // Ocho colores funcionales, en el mismo orden para las paletas disponibles.
    return listOf(
        p.primary,
        p.secondary,
        p.tertiary,
        p.background,
        p.onSurface,
        p.primaryContainer,
        p.secondaryContainer,
        p.outline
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
            onSecondary = Color(0xFF17212B),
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
    MaterialTheme(colorScheme = colors, typography = typography, shapes = shapes, content = content)
}
