package com.yomismtz.expedientedeldentista.clinical

/** Conservative pediatric dental reference limits adapted from AAPD Best Practices: Use of Local Anesthesia (2026). Educational ceiling only, not a prescription or administration target. */
enum class PediatricDentalAnesthetic(
    val displayName: String,
    val maxMgPerKg: Double,
    val mgPerMl: Double,
    val cartridgeMl: Double,
    val minimumAgeYears: Double = 0.0
) {
    LIDOCAINE("Lidocaína 2% con epinefrina", 4.4, 20.0, 1.8),
    ARTICAINE("Articaína 4% con epinefrina", 7.0, 40.0, 1.8, 4.0),
    MEPIVACAINE("Mepivacaína 3% sin vasoconstrictor", 4.4, 30.0, 1.8),
    MEPIVACAINE_2_WITH_LEVONORDEFRIN("Mepivacaína 2% con levonordefrina", 4.4, 20.0, 1.8),
    BUPIVACAINE("Bupivacaína 0.5% con epinefrina", 1.3, 5.0, 1.8, 12.0)
}

enum class AnestheticCalculationStatus {
    VALID, INVALID_WEIGHT, INVALID_AGE, NOT_PEDIATRIC_REFERENCE, BELOW_MINIMUM_AGE
}

data class AnestheticDoseLimit(
    val status: AnestheticCalculationStatus,
    val maxMg: Double? = null,
    val mgPerCartridge: Double? = null,
    val theoreticalCartridges: Double? = null,
    val wholeCartridges: Int? = null,
    val appliedMgPerKg: Double? = null,
    val note: String
)

fun calculatePediatricDentalAnestheticLimit(
    agent: PediatricDentalAnesthetic,
    weightKg: Double,
    ageYears: Double
): AnestheticDoseLimit {
    if (!weightKg.isFinite() || weightKg <= 0.0) {
        return AnestheticDoseLimit(AnestheticCalculationStatus.INVALID_WEIGHT, note = "Registra un peso válido.")
    }
    if (!ageYears.isFinite() || ageYears < 0.0) {
        return AnestheticDoseLimit(AnestheticCalculationStatus.INVALID_AGE, note = "Registra una edad válida.")
    }
    if (ageYears >= 18.0) {
        return AnestheticDoseLimit(AnestheticCalculationStatus.NOT_PEDIATRIC_REFERENCE, note = "Esta tabla corresponde a referencia odontopediátrica; no calcula límites para adultos.")
    }
    if (ageYears < agent.minimumAgeYears) {
        return AnestheticDoseLimit(
            AnestheticCalculationStatus.BELOW_MINIMUM_AGE,
            note = "La referencia AAPD no recomienda este agente por debajo de " + agent.minimumAgeYears.toInt() + " años."
        )
    }

    val appliedMgPerKg = if (ageYears < 0.5) agent.maxMgPerKg * 0.70 else agent.maxMgPerKg
    val maximumMg = weightKg * appliedMgPerKg
    val mgPerCartridge = agent.mgPerMl * agent.cartridgeMl
    val cartridges = maximumMg / mgPerCartridge
    return AnestheticDoseLimit(
        status = AnestheticCalculationStatus.VALID,
        maxMg = maximumMg,
        mgPerCartridge = mgPerCartridge,
        theoreticalCartridges = cartridges,
        wholeCartridges = kotlin.math.floor(cartridges).toInt(),
        appliedMgPerKg = appliedMgPerKg,
        note = if (ageYears < 0.5)
            "Se aplicó una reducción del 30% por edad menor de 6 meses. Usar la menor dosis eficaz."
        else
            "Límite máximo educativo, no dosis objetivo. Usar la menor dosis eficaz."
    )
}
