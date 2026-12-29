package com.yomismtz.expedientedeldentista.settings

import android.content.Context

enum class ClinicianTitle { DOCTOR, DOCTORA }

/** Compatibilidad con pantallas antiguas. */
enum class PaletteStyle { WOOD, CLINICAL_GREEN, DENTAL_BLUE, WINE, SAGE, MONO }

/** Paletas nuevas de la interfaz YSM. */
enum class BirdPaletteStyle {
    AGAPORNI, AVESTRUZ, BUHO_REAL, BUITRE, CARDENAL, CISNE, COLIBRI, COLORIN,
    CONDOR, CUERVO, FAISAN, FLAMENCO, GALLO, GUACAMAYA_ROJA, GUACAMAYO_AZUL,
    LORO_CABEZA_AMARILLA, NINFA, PAJARO_CARPINTERO, PALOMA, PATO_ANADE,
    PAVO_REAL, PELICANO, QUETZAL, TANGARA, TUCAN
}

enum class CardShapeStyle { SOFT, ROUNDED, SQUARE }

enum class FontStyle { MODERN, ROUNDED, ACADEMIC, ACCESSIBLE, CLASSIC, HANDWRITTEN, COMPACT }

enum class ColorVisionMode { STANDARD, RED_GREEN, BLUE_YELLOW, MONOCHROME }

/** Minimum physical hit area for interactive controls. 48dp is the Android accessibility baseline. */
enum class TouchTargetStyle {
    STANDARD_48, COMFORT_56, LARGE_64, EXTRA_LARGE_72
}

enum class TextSizeStyle(val multiplier: Float) {
    SMALL(0.90f),
    NORMAL(1.00f),
    LARGE(1.15f),
    EXTRA_LARGE(1.30f)
}

data class AppPreferences(
    val onboardingComplete: Boolean = false,
    val clinicianTitle: ClinicianTitle = ClinicianTitle.DOCTORA,
    val paletteStyle: PaletteStyle = PaletteStyle.WOOD,
    val birdPaletteStyle: BirdPaletteStyle = BirdPaletteStyle.AGAPORNI,
    val fontStyle: FontStyle = FontStyle.MODERN,
    val textSizeStyle: TextSizeStyle = TextSizeStyle.NORMAL,
    val cardShapeStyle: CardShapeStyle = CardShapeStyle.ROUNDED,
    val colorVisionMode: ColorVisionMode = ColorVisionMode.STANDARD,
    val touchTargetStyle: TouchTargetStyle = TouchTargetStyle.COMFORT_56,
    val languageTag: String = "es"
)

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("expediente_settings", Context.MODE_PRIVATE)

    fun load(): AppPreferences = AppPreferences(
        onboardingComplete = prefs.getBoolean(KEY_ONBOARDING, false),
        clinicianTitle = enumValueOrDefault(prefs.getString(KEY_TITLE, null), ClinicianTitle.DOCTORA),
        paletteStyle = enumValueOrDefault(prefs.getString(KEY_PALETTE, null), PaletteStyle.WOOD),
        birdPaletteStyle = loadBirdPalette(),
        fontStyle = enumValueOrDefault(prefs.getString(KEY_FONT, null), FontStyle.MODERN),
        textSizeStyle = enumValueOrDefault(prefs.getString(KEY_TEXT_SIZE, null), TextSizeStyle.NORMAL),
        cardShapeStyle = enumValueOrDefault(prefs.getString(KEY_CARD_SHAPE, null), CardShapeStyle.ROUNDED),
        colorVisionMode = enumValueOrDefault(prefs.getString(KEY_COLOR_VISION, null), ColorVisionMode.STANDARD),
        touchTargetStyle = enumValueOrDefault(prefs.getString(KEY_TOUCH_TARGET, null), TouchTargetStyle.COMFORT_56),
        languageTag = prefs.getString(KEY_LANGUAGE, "es") ?: "es"
    )

    private fun loadBirdPalette(): BirdPaletteStyle {
        val stored = prefs.getString(KEY_BIRD_PALETTE, null)
        // Las preferencias de mascotas anteriores se migran a la paleta de ave predeterminada.
        if (stored == "PUG" || stored == "POMERANIA") {
            return BirdPaletteStyle.AGAPORNI
        }
        return stored?.let { runCatching { BirdPaletteStyle.valueOf(it) }.getOrNull() } ?: BirdPaletteStyle.AGAPORNI
    }

    fun save(value: AppPreferences) {
        prefs.edit()
            .putBoolean(KEY_ONBOARDING, value.onboardingComplete)
            .putString(KEY_TITLE, value.clinicianTitle.name)
            .putString(KEY_PALETTE, value.paletteStyle.name)
            .putString(KEY_BIRD_PALETTE, value.birdPaletteStyle.name)
            .putString(KEY_FONT, value.fontStyle.name)
            .putString(KEY_TEXT_SIZE, value.textSizeStyle.name)
            .putString(KEY_CARD_SHAPE, value.cardShapeStyle.name)
            .putString(KEY_COLOR_VISION, value.colorVisionMode.name)
            .putString(KEY_TOUCH_TARGET, value.touchTargetStyle.name)
            .putString(KEY_LANGUAGE, value.languageTag)
            .apply()
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String?, fallback: T): T {
        return raw?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: fallback
    }

    private companion object {
        const val KEY_ONBOARDING = "onboarding_complete"
        const val KEY_TITLE = "clinician_title"
        const val KEY_PALETTE = "palette_style"
        const val KEY_BIRD_PALETTE = "bird_palette_style"
        const val KEY_FONT = "font_style"
        const val KEY_TEXT_SIZE = "text_size_style"
        const val KEY_CARD_SHAPE = "card_shape_style"
        const val KEY_COLOR_VISION = "color_vision_mode"
        const val KEY_TOUCH_TARGET = "touch_target_style"
        const val KEY_LANGUAGE = "language_tag"
    }
}
