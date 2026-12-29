package com.yomismtz.expedientedeldentista.clinical

import kotlin.math.roundToInt

enum class CariesIndexStatus { EMPTY, PARTIAL, COMPLETE }

data class CariesIndexAssessment(val status: CariesIndexStatus, val result: IndexResult, val assessedTeeth: Int, val expectedTeeth: Int, val missingTeeth: Set<Int>)

object ClinicalEngines {
    fun isPrimaryTooth(tooth: Int): Boolean = tooth in ClinicalContent.primaryTeeth

    fun ageYearsFromProfile(value: String): Int? =
        value.trim().takeWhile { it.isDigit() }.toIntOrNull()

    // WHO Oral Health Surveys, 5th ed.: permanent DMFT is based on all 32 teeth.
    private fun cariesIndexDomain(primary: Boolean): List<Int> =
        if (primary) ClinicalContent.primaryTeeth else ClinicalContent.permanentTeeth

    fun cpod(session: EducationalSession, primary: Boolean): IndexResult =
        cariesIndexAssessment(session, primary).result

    fun cpod(teeth: Map<Int, ToothRecord>, primary: Boolean): IndexResult {
        val domain = cariesIndexDomain(primary)
        var c = 0
        var p = 0
        var o = 0
        domain.forEach { tooth ->
            when (teeth[tooth]?.status ?: ToothStatus.HEALTHY) {
                ToothStatus.CARIES -> c++
                ToothStatus.EXTRACTION_INDICATED, ToothStatus.UNERUPTED -> Unit
                ToothStatus.MISSING_CARIES -> p++
                ToothStatus.RESTORED -> o++
                else -> Unit
            }
        }
        return IndexResult(c, p, o, c + p + o)
    }

    fun cariesIndexAssessment(teeth: Map<Int, ToothRecord>, primary: Boolean): CariesIndexAssessment =
        cariesIndexAssessment(teeth, primary, includeMissingOther = false)

    private fun cariesIndexAssessment(
        teeth: Map<Int, ToothRecord>,
        primary: Boolean,
        includeMissingOther: Boolean
    ): CariesIndexAssessment {
        val domain = cariesIndexDomain(primary).toSet()
        // "Extraction indicated" is a treatment decision, not a DMFT/dmft status code.
        // Keep it pending until the current tooth status is classified or the tooth is actually missing.
        val assessed = domain.filter { tooth ->
            teeth[tooth] != null && teeth[tooth]?.status != ToothStatus.EXTRACTION_INDICATED
        }.toSet()
        var carious = 0
        var missingComponent = 0
        var restored = 0
        assessed.forEach { tooth ->
            when (teeth.getValue(tooth).status) {
                ToothStatus.CARIES -> carious++
                ToothStatus.MISSING_CARIES -> missingComponent++
                ToothStatus.MISSING_OTHER -> if (includeMissingOther) missingComponent++
                ToothStatus.RESTORED -> restored++
                ToothStatus.HEALTHY, ToothStatus.UNERUPTED,
                ToothStatus.EXTRACTION_INDICATED, ToothStatus.SEALANT -> Unit
            }
        }
        val status = when {
            assessed.isEmpty() -> CariesIndexStatus.EMPTY
            assessed.size == domain.size -> CariesIndexStatus.COMPLETE
            else -> CariesIndexStatus.PARTIAL
        }
        return CariesIndexAssessment(status, IndexResult(carious, missingComponent, restored, carious + missingComponent + restored), assessed.size, domain.size, domain - assessed)
    }

    /**
     * Session-aware assessment: surface findings take precedence over a tooth-level
     * "restored" label when active caries is also recorded on that tooth.
     */
    fun cariesIndexAssessment(session: EducationalSession, primary: Boolean): CariesIndexAssessment {
        val merged = session.teeth.toMutableMap()
        session.odontogramSurfaces.forEach { (tooth, surfaces) ->
            val existing = merged[tooth] ?: ToothRecord()
            val marks = surfaces.values
            val status = when {
                existing.status in setOf(ToothStatus.MISSING_CARIES, ToothStatus.MISSING_OTHER, ToothStatus.UNERUPTED) -> existing.status
                marks.any { it == SurfaceMark.CARIES } || existing.status == ToothStatus.CARIES -> ToothStatus.CARIES
                marks.any { it == SurfaceMark.RESTORATION } || existing.status == ToothStatus.RESTORED -> ToothStatus.RESTORED
                marks.any { it == SurfaceMark.SEALANT } -> ToothStatus.SEALANT
                else -> existing.status
            }
            merged[tooth] = existing.copy(status = status)
        }
        val ageYears = ageYearsFromProfile(session.profile.age)
        val includeMissingOther = !primary && ageYears != null && ageYears >= 30
        return cariesIndexAssessment(merged, primary, includeMissingOther)
    }

    fun cariesIndexSummary(session: EducationalSession, lang: String): String {
        val permanent = cariesIndexAssessment(session, primary = false)
        val primary = cariesIndexAssessment(session, primary = true)
        fun indexText(assessment: CariesIndexAssessment, isPrimary: Boolean): String {
            val result = assessment.result
            val counts = if (isPrimary) "c=${result.carious}, e=${result.missing}, o=${result.filled}" else "C=${result.carious}, P=${result.missing}, O=${result.filled}"
            return when (assessment.status) {
                CariesIndexStatus.COMPLETE -> "${result.total} ($counts)"
                CariesIndexStatus.EMPTY -> if (lang == "en") "pending (0/${assessment.expectedTeeth} teeth assessed)" else "pendiente (0/${assessment.expectedTeeth} dientes evaluados)"
                CariesIndexStatus.PARTIAL -> if (lang == "en") "incomplete (${assessment.assessedTeeth}/${assessment.expectedTeeth} assessed; provisional $counts)" else "incompleto (${assessment.assessedTeeth}/${assessment.expectedTeeth} evaluados; conteo provisional $counts)"
            }
        }
        return if (lang == "en") {
            "Caries indices: DMFT ${indexText(permanent, false)}; dmft ${indexText(primary, true)}."
        } else {
            "Índices de caries: CPOD ${indexText(permanent, false)}; ceod ${indexText(primary, true)}."
        }
    }

    fun cpodInterpretation(value: Int, lang: String): String =
        if (lang == "en") {
            "DMFT/dmft is a cumulative tooth count, not an individual severity diagnosis. For epidemiological severity, calculate the population mean and interpret it with the age group and survey protocol."
        } else {
            "El CPOD/ceod es un conteo acumulado de dientes, no un diagnóstico individual de gravedad. Para clasificar severidad epidemiológica, calcula la media poblacional e interprétala según el grupo de edad y el protocolo de encuesta."
        }

    fun olearyEligibleTeeth(session: EducationalSession, toothDomain: Set<Int>? = null): Set<Int> =
        session.presentTeeth.filter { tooth ->
            (toothDomain == null || tooth in toothDomain) && when (session.teeth[tooth]?.status ?: ToothStatus.HEALTHY) {
                ToothStatus.MISSING_CARIES, ToothStatus.MISSING_OTHER, ToothStatus.UNERUPTED -> false
                else -> true
            }
        }.toSet()

    fun olearyPercentageOrNull(session: EducationalSession, toothDomain: Set<Int>? = null): Double? {
        val present = olearyEligibleTeeth(session, toothDomain)
        if (present.isEmpty()) return null
        // An empty set is a valid explicit score (0%). A missing map entry means the tooth has not been evaluated yet.
        if (present.any { it !in session.oleary }) return null
        val denominator = present.size * 4
        if (denominator == 0) return null
        val scoredSurfaces = setOf(Surface.VESTIBULAR, Surface.LINGUAL_PALATAL, Surface.MESIAL, Surface.DISTAL)
        val affected = present.sumOf { tooth -> session.oleary[tooth].orEmpty().count { it in scoredSurfaces } }
        return affected * 100.0 / denominator
    }

    fun ihosOrNull(session: EducationalSession): Double? {
        val slots = listOf(16, 11, 26, 36, 31, 46)
        val excluded = session.ihosExcludedSlots
        val evaluableSlots = slots.filterNot { it in excluded }
        if (evaluableSlots.isEmpty()) return null
        val selected = evaluableSlots.map { indexTooth ->
            val tooth = session.ihosSelectedTeeth[indexTooth] ?: indexTooth
            val allowed = when (indexTooth) {
                16 -> setOf(16, 17, 18)
                11 -> setOf(11, 21)
                26 -> setOf(26, 27, 28)
                36 -> setOf(36, 37, 38)
                31 -> setOf(31, 41)
                46 -> setOf(46, 47, 48)
                else -> emptySet()
            }
            if (tooth !in allowed) return null
            val indexStatus = session.teeth[indexTooth]?.status
            if (tooth != indexTooth && indexStatus !in setOf(ToothStatus.MISSING_CARIES, ToothStatus.MISSING_OTHER, ToothStatus.UNERUPTED)) return null
            val status = session.teeth[tooth]?.status
            if (status in setOf(ToothStatus.MISSING_CARIES, ToothStatus.MISSING_OTHER, ToothStatus.UNERUPTED)) return null
            val debris = session.ihosDebris[tooth]
            val calculus = session.ihosCalculus[tooth]
            if (debris == null || debris !in 0..3 || calculus == null || calculus !in 0..3) return null
            debris + calculus
        }
        return selected.average()
    }

    fun olearyPercentage(session: EducationalSession): Double = olearyPercentageOrNull(session) ?: 0.0

    fun ihos(session: EducationalSession): Double = ihosOrNull(session) ?: 0.0

    fun ihosInterpretation(value: Double, lang: String): String {
        val es = when {
            value <= 1.2 -> "Buena higiene oral"
            value <= 3.0 -> "Higiene oral regular"
            else -> "Higiene oral deficiente"
        }
        val en = when {
            value <= 1.2 -> "Good oral hygiene"
            value <= 3.0 -> "Fair oral hygiene"
            else -> "Poor oral hygiene"
        }
        return if (lang == "en") en else es
    }

    fun ipcHighest(codes: List<String>): String {
        val valid = codes.mapNotNull { it.trim().toIntOrNull()?.takeIf { code -> code in 0..4 } }
        return valid.maxOrNull()?.toString() ?: if (codes.isNotEmpty() && codes.all { it.trim().uppercase() == "X" }) "X" else ""
    }

    /** WHO CPI pocket-depth codes are not recorded for subjects younger than 15 years. */
    fun isIpcPocketCodeAllowed(ageYears: Int?, code: String): Boolean =
        code !in setOf("3", "4") || (ageYears != null && ageYears >= 15)

    /** A sextant is pending until all teeth have been assessed; it is X only when fewer than two teeth remain evaluable. */
    fun ipcSextantHighest(toothResults: List<String>): String {
        val evaluable = toothResults.count { value -> value.toIntOrNull()?.let { it in 0..4 } == true }
        val allKnown = toothResults.isNotEmpty() && toothResults.all { value ->
            value.trim().uppercase() == "X" || value.toIntOrNull()?.let { it in 0..4 } == true
        }
        return when {
            evaluable >= 2 -> ipcHighest(toothResults)
            allKnown -> "X"
            else -> ""
        }
    }

    fun ipcInterpretation(code: String, lang: String): String {
        val es = when (code) {
            "0" -> "Periodontalmente sano"
            "1" -> "Sangrado al sondaje; compatible con gingivitis"
            "2" -> "Cálculo dental; requiere control de higiene profesional"
            "3" -> "Bolsa periodontal de 4–5 mm; requiere valoración periodontal"
            "4" -> "Bolsa periodontal ≥6 mm; probable compromiso periodontal avanzado"
            "X" -> "Sextante excluido"
            else -> "No registrable"
        }
        val en = when (code) {
            "0" -> "Periodontally healthy"
            "1" -> "Bleeding on probing; compatible with gingivitis"
            "2" -> "Dental calculus; professional hygiene control is needed"
            "3" -> "4–5 mm periodontal pocket; periodontal assessment is required"
            "4" -> "Periodontal pocket ≥6 mm; probable advanced periodontal involvement"
            "X" -> "Excluded sextant"
            else -> "Not recordable"
        }
        return if (lang == "en") en else es
    }

    fun pulpalDiagnosis(a: PulpalAssessment): DiagnosisResult {
        // A single sensibility result or deep lesion is not enough to establish a definitive pulpal diagnosis.
        // Correlate with control teeth, symptom history, examination and diagnostic-quality radiographs.
        val pulpal = when {
            a.previousRootCanal -> "previously_treated"
            a.previousPartialEndo -> "previously_initiated"
            a.sensitivityNegative && (a.apicalRadiolucency || a.widenedPdl) -> "necrosis"
            a.spontaneousPain || a.nightPain || a.coldLingering -> "irreversible"
            a.coldPositive && a.sweetsPain && !a.coldLingering -> "reversible"
            else -> "not_evaluated"
        }

        // Swelling alone cannot establish an acute apical abscess: rapid onset and purulence
        // must be assessed clinically. A sinus tract alone also requires confirmation of pulpal origin.
        val apical = when {
            a.fistula && a.sensitivityNegative && (a.apicalRadiolucency || a.widenedPdl) -> "chronic_abscess"
            a.apicalRadiopacity && a.sensitivityNegative && (a.deepCariesOrExposure || a.previousRootCanal || a.previousPartialEndo) -> "condensing_osteitis"
            (a.percussionPain || a.palpationPain) -> "symptomatic_apical"
            a.apicalRadiolucency && a.sensitivityNegative && !a.percussionPain && !a.palpationPain -> "asymptomatic_apical"
            else -> "not_evaluated_apical"
        }

        val pulpalEs = when (pulpal) {
            "previously_treated" -> "Previamente tratado"
            "previously_initiated" -> "Terapia previamente iniciada"
            "necrosis" -> "Necrosis pulpar"
            "irreversible" -> "Pulpitis irreversible sintomática"
            "irreversible_asymptomatic" -> "Pulpitis irreversible asintomática (orientación educativa)"
            "reversible" -> "Pulpitis reversible"
            else -> "Evaluación pulpar no concluida / datos insuficientes"
        }
        val pulpalEn = when (pulpal) {
            "previously_treated" -> "Previously treated"
            "previously_initiated" -> "Previously initiated therapy"
            "necrosis" -> "Pulp necrosis"
            "irreversible" -> "Symptomatic irreversible pulpitis"
            "irreversible_asymptomatic" -> "Asymptomatic irreversible pulpitis (educational orientation)"
            "reversible" -> "Reversible pulpitis"
            else -> "Pulpal assessment not concluded / insufficient data"
        }
        val apicalEs = when (apical) {
            "acute_abscess" -> "Absceso apical agudo"
            "chronic_abscess" -> "Absceso apical crónico"
            "condensing_osteitis" -> "Osteítis condensante"
            "symptomatic_apical" -> "Periodontitis apical sintomática"
            "asymptomatic_apical" -> "Periodontitis apical asintomática"
            else -> "Evaluación periapical no concluida / datos insuficientes"
        }
        val apicalEn = when (apical) {
            "acute_abscess" -> "Acute apical abscess"
            "chronic_abscess" -> "Chronic apical abscess"
            "condensing_osteitis" -> "Condensing osteitis"
            "symptomatic_apical" -> "Symptomatic apical periodontitis"
            "asymptomatic_apical" -> "Asymptomatic apical periodontitis"
            else -> "Apical assessment not concluded / insufficient data"
        }

        val explainEs = buildList {
            if (a.spontaneousPain) add("dolor espontáneo")
            if (a.nightPain) add("dolor nocturno")
            if (a.coldLingering) add("dolor térmico persistente")
            if (a.sensitivityNegative) add("ausencia de respuesta a sensibilidad")
            if (a.percussionPain) add("dolor a la percusión")
            if (a.palpationPain) add("dolor a la palpación")
            if (a.swelling) add("aumento de volumen")
            if (a.fistula) add("fístula")
            if (a.apicalRadiolucency) add("radiolucidez apical")
            if (a.widenedPdl) add("ensanchamiento del ligamento periodontal")
            if (a.apicalRadiopacity) add("radiopacidad apical")
            if (a.deepCariesOrExposure) add("lesión profunda/exposición compatible con compromiso pulpar")
        }.joinToString(", ").ifBlank { "sin hallazgos patológicos seleccionados" }

        val explainEn = buildList {
            if (a.spontaneousPain) add("spontaneous pain")
            if (a.nightPain) add("night pain")
            if (a.coldLingering) add("lingering thermal pain")
            if (a.sensitivityNegative) add("negative sensitivity response")
            if (a.percussionPain) add("percussion pain")
            if (a.palpationPain) add("palpation pain")
            if (a.swelling) add("swelling")
            if (a.fistula) add("sinus tract")
            if (a.apicalRadiolucency) add("apical radiolucency")
            if (a.widenedPdl) add("widened periodontal ligament")
            if (a.apicalRadiopacity) add("apical radiopacity")
            if (a.deepCariesOrExposure) add("deep lesion/exposure compatible with pulpal involvement")
        }.joinToString(", ").ifBlank { "no pathologic findings selected" }

        return DiagnosisResult(
            pulpalEs = pulpalEs,
            pulpalEn = pulpalEn,
            apicalEs = apicalEs,
            apicalEn = apicalEn,
            explanationEs = "Hallazgos que orientan el resultado: $explainEs. Es una ayuda educativa y debe correlacionarse con exploración y pruebas clínicas completas.",
            explanationEn = "Findings supporting the result: $explainEn. This is an educational aid and must be correlated with complete examination and clinical testing."
        )
    }

    fun periodontalSummary(session: EducationalSession, lang: String): String {
        val records = session.periodontogram.values
        if (records.isEmpty()) return if (lang == "en") "No periodontal chart data yet." else "Aún no hay datos en el periodontograma."
        val measuredDepths = records.flatMap { record ->
            val sites = record.probingDepthRecordedSites.ifEmpty {
                record.probingDepths.mapIndexedNotNull { index, value -> if (value != 0) index else null }.toSet()
            }
            sites.mapNotNull { record.probingDepths.getOrNull(it) }
        }
        val maxPocket = measuredDepths.maxOrNull()
        val bleedingCount = records.sumOf { it.bleedingSites.count { site -> site in 0..5 } }
        val legacyBleedingTeeth = records.count { it.bleeding && it.bleedingSites.isEmpty() }
        val suppurationCount = records.sumOf { it.suppurationSites.count { site -> site in 0..5 } }
        val legacySuppurationTeeth = records.count { it.suppuration && it.suppurationSites.isEmpty() }
        val severeMobility = records.any { it.mobilityRecorded && it.mobility >= 2 }
        val depthTextEs = maxPocket?.let { "$it mm" } ?: "pendiente"
        val depthTextEn = maxPocket?.let { "$it mm" } ?: "pending"
        val es = "Profundidad máxima registrada: $depthTextEs. Sitios con sangrado marcado: $bleedingCount. " +
            (if (legacyBleedingTeeth > 0) "Registros antiguos con sangrado general por diente: $legacyBleedingTeeth. " else "") +
            (if (suppurationCount > 0) "Sitios con supuración marcada: $suppurationCount. " else "") +
            (if (legacySuppurationTeeth > 0) "Registros antiguos con supuración general por diente: $legacySuppurationTeeth. " else "") +
            (if (severeMobility) "Existe movilidad grado 2–3. " else "") +
            "El diagnóstico periodontal definitivo requiere integrar nivel de inserción clínica, radiografías, extensión y factores de riesgo."
        val en = "Maximum recorded probing depth: $depthTextEn. Sites with marked bleeding: $bleedingCount. " +
            (if (legacyBleedingTeeth > 0) "Legacy tooth-level bleeding records: $legacyBleedingTeeth. " else "") +
            (if (suppurationCount > 0) "Sites with marked suppuration: $suppurationCount. " else "") +
            (if (legacySuppurationTeeth > 0) "Legacy tooth-level suppuration records: $legacySuppurationTeeth. " else "") +
            (if (severeMobility) "Grade 2–3 mobility is present. " else "") +
            "Definitive periodontal diagnosis requires clinical attachment level, radiographs, extent and risk factors."
        return if (lang == "en") en else es
    }

    fun pulpalSummary(session: EducationalSession, lang: String): String {
        val assessments = session.pulpalAssessments.ifEmpty {
            if (session.pulpal.hasAnyRecordedFinding()) mapOf(session.pulpal.tooth to session.pulpal) else emptyMap()
        }
        if (assessments.isEmpty()) {
            return if (lang == "en") "No pulpal/periapical assessment recorded" else "Sin evaluación pulpar/periapical registrada"
        }
        return assessments.toSortedMap().map { (tooth, assessment) ->
            val result = pulpalDiagnosis(assessment.copy(tooth = tooth))
            if (lang == "en") "Tooth $tooth: ${result.pulpalEn}; ${result.apicalEn}"
            else "OD $tooth: ${result.pulpalEs}; ${result.apicalEs}"
        }.joinToString(" | ")
    }

    fun generateIntakeNote(session: EducationalSession, lang: String): String {
        val p = session.profile
        val history = session.history
        val diseases = ClinicalContent.diseases.mapNotNull { guide ->
            val answer = history.diseases[guide.id]
            if (answer?.present == true) {
                if (lang == "en") guide.nameEn else guide.nameEs
            } else null
        }
        val pulpalText = pulpalSummary(session, lang)
        val ipc = ipcHighest(session.ipcCodes)

        return if (lang == "en") {
            buildString {
                append("EDUCATIONAL INTAKE NOTE\n")
                append("Identification: ${p.exerciseName.ifBlank { "Not entered" }}; age ${p.age.ifBlank { "—" }}; sex ${p.sex.ifBlank { "—" }}.\n")
                append("Reason for visit: ${p.reasonForVisit.ifBlank { "Not entered" }}.\n")
                append("Current condition: ${p.currentCondition.ifBlank { "Not entered" }}.\n")
                append("Systemic history: ASA ${history.asaClass}${if (history.asaEmergency) "E" else ""}; ")
                append(if (diseases.isEmpty()) "no selected conditions" else diseases.joinToString(", "))
                append(". Medications: ${p.medications.ifBlank { "none entered" }}. Allergies: ${p.allergies.ifBlank { "none entered" }}.\n")
                append(cariesIndexSummary(session, lang) + "\n")
                append("Periodontal screening: highest CPI code $ipc. OHI-S=${ihosOrNull(session)?.let { "%.2f".format(it) } ?: "Pending"}. O'Leary=${olearyPercentageOrNull(session)?.let { "%.1f".format(it) + "%" } ?: "Pending"}.\\n")
                append("Pulpal/periapical educational orientation: $pulpalText.\n")
                append("This automatically generated text is for learning how an intake note is organized; it is not a real clinical record.")
            }
        } else {
            buildString {
                append("NOTA DE INGRESO EDUCATIVA\n")
                append("Identificación: ${p.exerciseName.ifBlank { "No capturada" }}; edad ${p.age.ifBlank { "—" }}; sexo ${p.sex.ifBlank { "—" }}.\n")
                append("Motivo de consulta: ${p.reasonForVisit.ifBlank { "No capturado" }}.\n")
                append("Padecimiento actual: ${p.currentCondition.ifBlank { "No capturado" }}.\n")
                append("Antecedentes sistémicos: ASA ${history.asaClass}${if (history.asaEmergency) "E" else ""}; ")
                append(if (diseases.isEmpty()) "sin padecimientos seleccionados" else diseases.joinToString(", "))
                append(". Medicamentos: ${p.medications.ifBlank { "ninguno capturado" }}. Alergias: ${p.allergies.ifBlank { "ninguna capturada" }}.\n")
                append(cariesIndexSummary(session, lang) + "\n")
                append("Tamizaje periodontal: código IPC más alto $ipc. IHOS=${ihosOrNull(session)?.let { "%.2f".format(it) } ?: "Pendiente"}. O'Leary=${olearyPercentageOrNull(session)?.let { "%.1f".format(it) + "%" } ?: "Pendiente"}.\\n")
                append("Orientación pulpar/periapical educativa: $pulpalText.\n")
                append("Este texto automático sirve para aprender cómo se integra una nota de ingreso; no constituye un expediente clínico real.")
            }
        }
    }

    fun generateAutomaticClinicalNote(session: EducationalSession, lang: String): String {
        val p = session.profile
        val history = session.history
        val pulpalText = pulpalSummary(session, lang)
        val plans = ClinicalContent.treatmentPlans.associateBy { it.id }
        val options = ClinicalContent.treatmentPlans.flatMap { it.options }.associateBy { it.id }
        val linked = session.teeth.toSortedMap().mapNotNull { (tooth, r) ->
            val d = r.diagnosisId?.let { plans[it] }
            if (d == null) null else {
                val t = r.treatmentId?.let { options[it] }
                "OD $tooth: ${d.diagnosisEs}" + if (t != null) " → ${t.labelEs}" else ""
            }
        }
        val last = session.clinicalMeasurements.lastOrNull()
        val bp = p.bloodPressure.ifBlank { if (last?.systolic != null && last.diastolic != null) "${last.systolic}/${last.diastolic}" else "" }
        return if (lang == "en") buildString {
            append("AUTOMATIC EDUCATIONAL CLINICAL NOTE\n")
            append("Date: " + java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US).format(java.util.Date()) + ". ")
            append("Patient/session: " + p.exerciseName.ifBlank { "Not entered" } + "; age " + p.age.ifBlank { "—" } + "; sex " + p.sex.ifBlank { "—" } + ".\n")
            append("Reason: " + p.reasonForVisit.ifBlank { "Not entered" } + ". Current condition: " + p.currentCondition.ifBlank { "Not entered" } + ".\n")
            append("Relevant history: ASA " + history.asaClass + if(history.asaEmergency) "E" else "" + "; medications " + p.medications.ifBlank{"not entered"} + "; allergies " + p.allergies.ifBlank{"not entered"} + ".\n")
            append("Vitals/context: BP " + bp.ifBlank{"—"} + "; HR " + p.heartRate.ifBlank{"—"} + "; RR " + p.respiratoryRate.ifBlank{"—"} + "; SpO2 " + p.spo2.ifBlank{"—"} + "%; temperature " + p.temperature.ifBlank{"—"} + " °C; glucose " + p.glucose.ifBlank{"—"} + " mg/dL; pain " + p.painScore.ifBlank{"—"} + "/10.\n")
            append("Dental findings: " + p.clinicalSigns.ifBlank{"none entered"} + ". " + cariesIndexSummary(session, lang) + "; highest CPI=" + ipcHighest(session.ipcCodes) + ".\n")
            append("Pulpal/periapical educational orientation: " + pulpalText + ".\n")
            if (linked.isNotEmpty()) append("Tooth-linked findings: " + linked.joinToString(" | ") + ".\n")
            append("Recorded clinical events: " + session.clinicalEvents.size + "; longitudinal measurements: " + session.clinicalMeasurements.size + ".\n")
            append("This generated text is a drafting aid. Verify every statement against the actual examination, findings, procedures performed, consent and clinical record before use.")
        } else buildString {
            append("NOTA CLÍNICA EDUCATIVA AUTOMÁTICA\n")
            append("Fecha: " + java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date()) + ". ")
            append("Paciente/sesión: " + p.exerciseName.ifBlank { "No capturado" } + "; edad " + p.age.ifBlank { "—" } + "; sexo " + p.sex.ifBlank { "—" } + ".\n")
            append("Motivo de consulta: " + p.reasonForVisit.ifBlank { "No capturado" } + ". Padecimiento actual: " + p.currentCondition.ifBlank { "No capturado" } + ".\n")
            append("Antecedentes relevantes: ASA " + history.asaClass + if(history.asaEmergency) "E" else "" + "; medicamentos " + p.medications.ifBlank{"no capturados"} + "; alergias " + p.allergies.ifBlank{"no capturadas"} + ".\n")
            append("Signos/contexto: TA " + bp.ifBlank{"—"} + "; FC " + p.heartRate.ifBlank{"—"} + "; FR " + p.respiratoryRate.ifBlank{"—"} + "; SpO₂ " + p.spo2.ifBlank{"—"} + "%; temperatura " + p.temperature.ifBlank{"—"} + " °C; glucosa " + p.glucose.ifBlank{"—"} + " mg/dL; dolor " + p.painScore.ifBlank{"—"} + "/10.\n")
            append("Hallazgos odontológicos: " + p.clinicalSigns.ifBlank{"ninguno capturado"} + ". " + cariesIndexSummary(session, lang) + "; IPC más alto=" + ipcHighest(session.ipcCodes) + ".\n")
            append("Orientación pulpar/periapical educativa: " + pulpalText + ".\n")
            if (linked.isNotEmpty()) append("Hallazgos vinculados por diente: " + linked.joinToString(" | ") + ".\n")
            append("Eventos clínicos registrados: " + session.clinicalEvents.size + "; mediciones longitudinales: " + session.clinicalMeasurements.size + ".\n")
            append("Este texto es una ayuda de redacción. Verifica cada afirmación contra la exploración real, hallazgos, procedimientos efectuados, consentimiento y expediente antes de utilizarlo.")
        }
    }
    fun generateEvolutionNotes(session: EducationalSession, lang: String): List<String> {
        val plansById = ClinicalContent.treatmentPlans.associateBy { it.id }
        val optionsById = ClinicalContent.treatmentPlans.flatMap { it.options }.associateBy { it.id }
        val p = session.profile
        return session.teeth.toSortedMap().mapNotNull { (tooth, record) ->
            val diagnosis = record.diagnosisId?.let { plansById[it] } ?: return@mapNotNull null
            val option = record.treatmentId?.let { optionsById[it] } ?: return@mapNotNull null
            if (lang == "en") {
                "Tooth $tooth. Educational example: patient/session reviewed, vital signs recorded when applicable. Diagnosis: ${diagnosis.diagnosisEn}. Procedure/plan: ${option.labelEn}. Tolerance and relevant findings should be documented, followed by postoperative instructions, warning signs and next appointment. BP ${p.bloodPressure.ifBlank { "—" }}, HR ${p.heartRate.ifBlank { "—" }}, RR ${p.respiratoryRate.ifBlank { "—" }}, T ${p.temperature.ifBlank { "—" }}."
            } else {
                "OD $tooth. Ejemplo educativo: se revisa el estado de la sesión y se registran signos vitales cuando corresponda. Diagnóstico: ${diagnosis.diagnosisEs}. Procedimiento/plan: ${option.labelEs}. Debe documentarse tolerancia, hallazgos relevantes, indicaciones posoperatorias, signos de alarma y próxima cita. TA ${p.bloodPressure.ifBlank { "—" }}, FC ${p.heartRate.ifBlank { "—" }}, FR ${p.respiratoryRate.ifBlank { "—" }}, Temp. ${p.temperature.ifBlank { "—" }}."
            }
        }
    }

    fun orthodonticSuggestion(session: EducationalSession, lang: String): String {
        val extractionLike = session.teeth.filter { (tooth, record) ->
            isPrimaryTooth(tooth) && (
                record.status == ToothStatus.MISSING_CARIES ||
                    record.status == ToothStatus.EXTRACTION_INDICATED ||
                    record.treatmentId in setOf("extract", "extract_necrosis", "extract_space")
                )
        }.keys.sorted()
        if (extractionLike.isEmpty()) {
            return if (lang == "en") "No primary-tooth loss/extraction has been marked. No space-maintenance suggestion is generated." else
                "No se ha marcado pérdida o extracción de dientes temporales. No se genera sugerencia de mantenimiento de espacio."
        }
        val multiple = extractionLike.size > 1
        val secondPrimaryMolar = extractionLike.any { it % 10 == 5 }
        val es = buildString {
            append("Se detectó pérdida o extracción educativa de dientes temporales: ${extractionLike.joinToString()}. ")
            if (secondPrimaryMolar) append("Si se pierde un segundo molar temporal antes de la erupción del primer molar permanente, debe valorarse una zapatilla distal. ")
            if (multiple) append("Ante pérdidas múltiples, valorar mantenedores bilaterales como arco lingual en mandíbula o botón de Nance en maxilar, según erupción y soporte. ")
            else append("Ante una pérdida unilateral seleccionada puede valorarse un mantenedor tipo banda-ansa. ")
            append("La selección final exige revisar edad dental, diente sucesor, erupción, espacio disponible, oclusión y radiografía; la app solo muestra una orientación educativa.")
        }
        val en = buildString {
            append("Educational primary-tooth loss/extraction detected: ${extractionLike.joinToString()}. ")
            if (secondPrimaryMolar) append("If a second primary molar is lost before eruption of the first permanent molar, a distal shoe may need assessment. ")
            if (multiple) append("For multiple losses, consider bilateral appliances such as a lower lingual arch or maxillary Nance button according to eruption and support. ")
            else append("For a selected unilateral loss, a band-and-loop appliance may be considered. ")
            append("Final selection requires dental age, successor tooth, eruption, available space, occlusion and radiographic assessment; the app only provides educational orientation.")
        }
        return if (lang == "en") en else es
    }

    fun derivedTreatmentPlanId(session: EducationalSession, tooth: Int): String? {
        val record = session.teeth[tooth] ?: ToothRecord()
        val pulpal = (session.pulpalAssessments[tooth] ?: session.pulpal.takeIf { it.tooth == tooth && it.hasAnyRecordedFinding() })?.copy(tooth = tooth)

        // Previously treated/initiated teeth need case-specific review, not a new primary endodontic plan.
        if (pulpal?.previousRootCanal == true || pulpal?.previousPartialEndo == true) return null
        if (pulpal != null) {
            when (pulpalDiagnosis(pulpal).pulpalEs) {
                // A necrosis-compatible pattern still requires comparative sensibility confirmation;
                // do not auto-assign an endodontic treatment plan from this screening alone.
                "Necrosis pulpar" -> return null
                "Pulpitis irreversible sintomática" -> return "irreversible_pulpitis"
                "Pulpitis reversible" -> return "reversible_pulpitis"
            }
        }

        if (record.status in setOf(ToothStatus.MISSING_CARIES, ToothStatus.MISSING_OTHER, ToothStatus.UNERUPTED)) return null
        if (session.odontogramSurfaces[tooth].orEmpty().values.any { it == SurfaceMark.CARIES }) return "cavitated_caries"

        val surfaceRecords = session.icdasSurfaceRecords[tooth].orEmpty().values
        val cariesCode = if (surfaceRecords.isNotEmpty()) {
            surfaceRecords.mapNotNull { surface ->
                if (surface.specialCode == null) surface.cariesCode?.takeIf { it in 0..6 } else null
            }.maxOrNull()
        } else {
            IcdasCoding.fromCombined(record.icdas)?.cariesCode
        }

        if (cariesCode != null && cariesCode >= 3) return "cavitated_caries"
        if (cariesCode != null && cariesCode in 1..2) return "initial_caries"
        if (record.status == ToothStatus.CARIES) return "cavitated_caries"
        if (record.status == ToothStatus.RESTORED) return "healthy"
        return null
    }

    fun round1(value: Double): Double = (value * 10.0).roundToInt() / 10.0
}
