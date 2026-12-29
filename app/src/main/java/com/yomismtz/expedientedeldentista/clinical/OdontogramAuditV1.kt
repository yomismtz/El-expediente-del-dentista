package com.yomismtz.expedientedeldentista.clinical

data class OdontogramAuditIssue(
    val tooth: Int,
    val code: String,
    val messageEs: String,
    val messageEn: String
)

/**
 * Finds contradictions between whole-tooth status, the conventional odontogram and ICDAS.
 * It never changes or deletes clinical findings automatically.
 */
fun auditOdontogram(session: EducationalSession): List<OdontogramAuditIssue> {
    val issues = mutableListOf<OdontogramAuditIssue>()
    val allTeeth = session.teeth.keys + session.odontogramSurfaces.keys + session.icdasSurfaceRecords.keys
    allTeeth.forEach { tooth ->
        val record = session.teeth[tooth] ?: ToothRecord()
        val marks = session.odontogramSurfaces[tooth].orEmpty()
        val icdas = session.icdasSurfaceRecords[tooth].orEmpty()
        val specialCodes = icdas.values.mapNotNull { it.specialCode }.toSet()
        val absent = record.status == ToothStatus.MISSING_CARIES || record.status == ToothStatus.MISSING_OTHER
        val unavailable = absent || record.status == ToothStatus.UNERUPTED
        if (unavailable && marks.isNotEmpty()) {
            issues += OdontogramAuditIssue(tooth, "MISSING_WITH_SURFACE_MARKS",
                "El diente está marcado ausente o no erupcionado, pero conserva marcas de superficies.",
                "The tooth is marked missing or unerupted but still has conventional surface marks.")
        }
        val compatibleSpecialStatus = when (record.status) {
            ToothStatus.MISSING_CARIES -> specialCodes.any { it in setOf(91, 93, 97) }
            ToothStatus.MISSING_OTHER -> specialCodes.any { it in setOf(90, 92, 98) }
            ToothStatus.UNERUPTED -> 99 in specialCodes
            else -> false
        }
        if ((absent || record.status == ToothStatus.UNERUPTED) && icdas.isNotEmpty() && !compatibleSpecialStatus) {
            issues += OdontogramAuditIssue(tooth, "TOOTH_STATUS_WITH_ICDAS",
                "El estado del diente no coincide con los registros ICDAS conservados; revisar antes de cerrar.",
                "The tooth status conflicts with retained ICDAS records; review before closing.")
        }
        if (record.status != ToothStatus.MISSING_CARIES && specialCodes.any { it in setOf(91, 93, 97) }) {
            issues += OdontogramAuditIssue(tooth, "ICDAS_CARIES_MISSING_STATUS_MISMATCH",
                "ICDAS 91, 93 o 97 indica reemplazo/ausencia por caries; revisar el estado general del diente.",
                "ICDAS 91, 93 or 97 indicates replacement/missing due to caries; review whole-tooth status.")
        }
        if (record.status != ToothStatus.MISSING_OTHER && specialCodes.any { it in setOf(90, 92, 98) }) {
            issues += OdontogramAuditIssue(tooth, "ICDAS_OTHER_MISSING_STATUS_MISMATCH",
                "ICDAS 90, 92 o 98 indica reemplazo/ausencia por otra causa; revisar el estado general del diente.",
                "ICDAS 90, 92 or 98 indicates replacement/missing for another reason; review whole-tooth status.")
        }
        if (record.status != ToothStatus.UNERUPTED && 99 in specialCodes) {
            issues += OdontogramAuditIssue(tooth, "ICDAS_99_STATUS_MISMATCH",
                "ICDAS 99 indica diente no erupcionado; revisar el estado general del diente.",
                "ICDAS 99 indicates an unerupted tooth; review whole-tooth status.")
        }
        if (specialCodes.size > 1) {
            issues += OdontogramAuditIssue(tooth, "CONFLICTING_ICDAS_SPECIAL_CODES",
                "El diente conserva más de un código ICDAS especial distinto; revisar la codificación.",
                "The tooth contains more than one distinct ICDAS special code; review the coding.")
        }
        icdas.forEach { (surface, code) ->
            val valid = when {
                code.specialCode != null -> IcdasCoding.isValidSpecial(code.specialCode) &&
                    !code.legacyPending && code.restorationCode == null && code.cariesCode == null
                code.legacyPending -> code.restorationCode == null && code.cariesCode?.let(IcdasCoding::isValidCaries) == true
                else -> code.restorationCode?.let(IcdasCoding::isValidRestoration) == true &&
                    code.cariesCode?.let(IcdasCoding::isValidCaries) == true
            }
            if (!valid) {
                issues += OdontogramAuditIssue(tooth, "INVALID_ICDAS_RECORD",
                    "La superficie $surface contiene una combinación ICDAS incompleta o inválida.",
                    "Surface $surface contains an incomplete or invalid ICDAS combination.")
            }
        }
        marks.forEach { (surface, mark) ->
            val code = icdas[surface] ?: return@forEach
            if (!code.isComplete || code.legacyPending) return@forEach
            if (code.specialCode == 96 && mark != SurfaceMark.HEALTHY) {
                issues += OdontogramAuditIssue(tooth, "ICDAS_96_WITH_SURFACE_MARK",
                    "La superficie $surface está excluida en ICDAS 96, pero conserva un hallazgo convencional; revisar la evaluación.",
                    "Surface $surface is excluded by ICDAS 96 but retains a conventional finding; review the assessment.")
            }
            if (mark == SurfaceMark.CARIES && code.cariesCode == 0 && code.specialCode == null) {
                issues += OdontogramAuditIssue(tooth, "CARIES_SURFACE_ICDAS_SOUND",
                    "La cara $surface está marcada con caries en el odontograma, pero ICDAS registra caries 0.",
                    "Surface $surface is marked carious in the odontogram but ICDAS records caries 0.")
            }
            if (mark == SurfaceMark.RESTORATION && code.restorationCode == 0 && code.specialCode == null) {
                issues += OdontogramAuditIssue(tooth, "RESTORATION_SURFACE_ICDAS_UNRESTORED",
                    "La cara $surface está marcada como restauración, pero ICDAS registra restauración 0.",
                    "Surface $surface is marked restored but ICDAS records restoration 0.")
            }
        }
    }
    return issues.distinctBy { Triple(it.tooth, it.code, it.messageEs) }
}
