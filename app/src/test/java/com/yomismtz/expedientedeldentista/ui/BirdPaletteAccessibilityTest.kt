package com.yomismtz.expedientedeldentista.ui

import androidx.compose.ui.graphics.Color
import com.yomismtz.expedientedeldentista.settings.BirdPaletteStyle
import com.yomismtz.expedientedeldentista.ui.theme.BirdPaletteChoices
import com.yomismtz.expedientedeldentista.ui.theme.birdPalette
import com.yomismtz.expedientedeldentista.ui.theme.contrastRatio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BirdPaletteAccessibilityTest {
    @Test
    fun allBirdPalettesArePresentedExactlyOnce() {
        assertEquals(25, BirdPaletteChoices.size)
        assertEquals(BirdPaletteStyle.entries.toSet(), BirdPaletteChoices.toSet())
    }

    @Test
    fun primaryAndSecondaryTextMeetWcagAaContrast() {
        BirdPaletteChoices.forEach { style ->
            val palette = birdPalette(style)
            assertTrue(
                "${style.name}: primary text contrast is below 4.5:1",
                contrastRatio(palette.onPrimary, palette.primary) >= 4.5
            )
            val secondaryText = if (
                contrastRatio(Color.White, palette.secondary) >=
                contrastRatio(Color(0xFF111111), palette.secondary)
            ) Color.White else Color(0xFF111111)
            assertTrue(
                "${style.name}: secondary text contrast is below 4.5:1",
                contrastRatio(secondaryText, palette.secondary) >= 4.5
            )
            assertTrue(
                "${style.name}: body text contrast is below 4.5:1",
                contrastRatio(palette.onSurface, palette.surface) >= 4.5
            )
        }
    }
}
