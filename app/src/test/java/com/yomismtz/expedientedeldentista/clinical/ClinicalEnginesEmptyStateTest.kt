package com.yomismtz.expedientedeldentista.clinical

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClinicalEnginesEmptyStateTest {
    @Test fun medicalHistoryNegativeIsDistinctFromUnrecorded() {
        val unrecorded = DiseaseAnswer()
        val explicitNegative = DiseaseAnswer(recorded = true)
        val positive = DiseaseAnswer(present = true, recorded = true)

        assertTrue(!unrecorded.recorded)
        assertTrue(explicitNegative.recorded)
        assertTrue(!explicitNegative.present)
        assertTrue(positive.recorded)
        assertTrue(positive.present)
    }

    @Test fun emptyIpcIsNotHealthy() {
        assertTrue(EducationalSession().ipcCodes.isEmpty())
        assertEquals("", ClinicalEngines.ipcHighest(emptyList()))
    }

    @Test fun ipcIgnoresOutOfRangeCodesAndKeepsPendingDistinctFromZero() {
        assertEquals("", ClinicalEngines.ipcHighest(emptyList()))
        assertEquals("1", ClinicalEngines.ipcHighest(listOf("9", "1", "pending")))
        assertEquals("", ClinicalEngines.ipcHighest(listOf("X", "pending")))
        assertEquals("X", ClinicalEngines.ipcHighest(listOf("X", "X")))
    }

    @Test fun profileAgeParsingAcceptsYearSuffix() {
        assertEquals(14, ClinicalEngines.ageYearsFromProfile("14 años"))
        assertEquals(30, ClinicalEngines.ageYearsFromProfile("30"))
        assertNull(ClinicalEngines.ageYearsFromProfile(""))
    }

    @Test fun ipcPocketCodesAreDisabledForChildrenUnderFifteen() {
        assertFalse(ClinicalEngines.isIpcPocketCodeAllowed(14, "3"))
        assertFalse(ClinicalEngines.isIpcPocketCodeAllowed(14, "4"))
        assertTrue(ClinicalEngines.isIpcPocketCodeAllowed(14, "2"))
        assertTrue(ClinicalEngines.isIpcPocketCodeAllowed(15, "4"))
        assertFalse(ClinicalEngines.isIpcPocketCodeAllowed(null, "4"))
    }

    @Test fun ipcSextantSeparatesIncompleteFromExcluded() {
        assertEquals("", ClinicalEngines.ipcSextantHighest(listOf("0", "", "", "", "")))
        assertEquals("X", ClinicalEngines.ipcSextantHighest(listOf("0", "X", "X", "X", "X")))
        assertEquals("", ClinicalEngines.ipcSextantHighest(listOf("0", "9", "X", "", "")))
        assertEquals("2", ClinicalEngines.ipcSextantHighest(listOf("0", "2", "", "", "")))
    }

    @Test fun explicitHealthyIpcIsCodeZero() {
        assertEquals("0", ClinicalEngines.ipcHighest(List(6) { "0" }))
        assertEquals("Periodontalmente sano", ClinicalEngines.ipcInterpretation("0", "es"))
    }

    @Test fun heatAloneDoesNotForceEndodonticTreatment() {
        val s = EducationalSession(pulpal = PulpalAssessment(tooth = 16, heatPositive = true))
        val dx = ClinicalEngines.pulpalDiagnosis(s.pulpal)
        assertTrue(dx.pulpalEs.contains("no concluida"))
        assertNull(ClinicalEngines.derivedTreatmentPlanId(s, 16))
    }

    @Test fun necrosisNeedsNegativeSensibilityAndApicalRadiographicSupport() {
        val insufficient = EducationalSession(pulpal = PulpalAssessment(tooth = 16, sensitivityNegative = true, deepCariesOrExposure = true))
        assertTrue(ClinicalEngines.pulpalDiagnosis(insufficient.pulpal).pulpalEs.contains("no concluida"))
        assertNull(ClinicalEngines.derivedTreatmentPlanId(insufficient, 16))

        val supported = EducationalSession(pulpal = PulpalAssessment(tooth = 16, sensitivityNegative = true, apicalRadiolucency = true))
        assertTrue(ClinicalEngines.pulpalDiagnosis(supported.pulpal).pulpalEs.contains("Necrosis pulpar"))
        assertEquals("necrosis", ClinicalEngines.derivedTreatmentPlanId(supported, 16))
    }

    @Test fun isolatedNegativeSensibilityTestDoesNotDiagnoseNecrosis() {
        val session = EducationalSession(pulpal = PulpalAssessment(tooth = 16, sensitivityNegative = true))
        val result = ClinicalEngines.pulpalDiagnosis(session.pulpal)
        assertTrue(result.pulpalEs.contains("no concluida"))
        assertNull(ClinicalEngines.derivedTreatmentPlanId(session, 16))
    }

    @Test fun fistulaWithoutApicalEvidenceDoesNotDiagnoseChronicAbscess() {
        val result = ClinicalEngines.pulpalDiagnosis(PulpalAssessment(tooth = 16, sensitivityNegative = true, fistula = true))
        assertTrue(result.apicalEs.contains("no concluida"))
    }

    @Test fun pulpalAssessmentsAreIndependentPerTooth() {
        val session = EducationalSession(
            pulpalAssessments = mapOf(
                16 to PulpalAssessment(tooth = 16, sensitivityNegative = true, apicalRadiolucency = true),
                17 to PulpalAssessment(tooth = 17, coldPositive = true, sweetsPain = true)
            )
        )
        assertEquals("necrosis", ClinicalEngines.derivedTreatmentPlanId(session, 16))
        assertEquals("reversible_pulpitis", ClinicalEngines.derivedTreatmentPlanId(session, 17))
        val summary = ClinicalEngines.pulpalSummary(session, "es")
        assertTrue(summary.contains("OD 16"))
        assertTrue(summary.contains("OD 17"))
    }

    @Test fun previouslyTreatedToothDoesNotReceiveNewPrimaryEndodonticPlan() {
        val session = EducationalSession(
            pulpal = PulpalAssessment(tooth = 16, previousRootCanal = true),
            teeth = mapOf(16 to ToothRecord(status = ToothStatus.CARIES))
        )
        assertNull(ClinicalEngines.derivedTreatmentPlanId(session, 16))
    }

    @Test fun combinedIcdasUsesCariesDigitNotRestorationDigit() {
        val initial = EducationalSession(teeth = mapOf(16 to ToothRecord(icdas = 32)))
        val cavitated = EducationalSession(teeth = mapOf(16 to ToothRecord(icdas = 33)))
        assertEquals("initial_caries", ClinicalEngines.derivedTreatmentPlanId(initial, 16))
        assertEquals("cavitated_caries", ClinicalEngines.derivedTreatmentPlanId(cavitated, 16))
    }

    @Test fun icdasSpecialCodesAreNotMisreadAsCavitatedCaries() {
        val special = EducationalSession(
            teeth = mapOf(16 to ToothRecord(icdas = 97)),
            icdasSurfaceRecords = mapOf(16 to mapOf(Surface.OCCLUSAL to IcdasSurfaceRecord(specialCode = 97)))
        )
        assertNull(ClinicalEngines.derivedTreatmentPlanId(special, 16))
    }

    @Test fun conventionalSurfaceCariesOverridesRestoredToothStatusForTreatmentSuggestion() {
        val session = EducationalSession(
            teeth = mapOf(16 to ToothRecord(status = ToothStatus.RESTORED)),
            odontogramSurfaces = mapOf(16 to mapOf(Surface.OCCLUSAL to SurfaceMark.CARIES))
        )
        assertEquals("cavitated_caries", ClinicalEngines.derivedTreatmentPlanId(session, 16))
    }

    @Test fun deepCariesAloneDoesNotDiagnoseIrreversiblePulpitis() {
        val result = ClinicalEngines.pulpalDiagnosis(PulpalAssessment(tooth = 16, deepCariesOrExposure = true))
        assertTrue(result.pulpalEs.contains("no concluida"))
    }

    @Test fun swellingAloneDoesNotDiagnoseAcuteApicalAbscess() {
        val result = ClinicalEngines.pulpalDiagnosis(PulpalAssessment(tooth = 16, swelling = true))
        assertTrue(result.apicalEs.contains("no concluida"))
    }

    @Test fun isolatedApicalRadiopacityDoesNotDiagnoseCondensingOsteitis() {
        val result = ClinicalEngines.pulpalDiagnosis(PulpalAssessment(tooth = 16, apicalRadiopacity = true))
        assertTrue(result.apicalEs.contains("no concluida"))
    }

    @Test fun emptyPulpalIsNotEvaluated() {
        val result = ClinicalEngines.pulpalDiagnosis(PulpalAssessment())
        assertTrue(result.pulpalEs.contains("no concluida"))
        assertTrue(result.apicalEs.contains("no concluida"))
    }

    @Test fun partialOLearyIsNotReportedAsZero() {
        val s = EducationalSession(presentTeeth = setOf(11, 12), oleary = mapOf(11 to emptySet()))
        assertNull(ClinicalEngines.olearyPercentageOrNull(s))
    }

    @Test fun explicitZeroOLearyRequiresEveryPresentTooth() {
        val s = EducationalSession(
            presentTeeth = setOf(11, 12),
            oleary = mapOf(11 to emptySet(), 12 to emptySet())
        )
        assertEquals(0.0, requireNotNull(ClinicalEngines.olearyPercentageOrNull(s)), 0.001)
    }

    @Test fun partialIhosIsNotReportedAsHealthy() {
        val s = EducationalSession(
            ihosDebris = mapOf(16 to 0),
            ihosCalculus = mapOf(16 to 0)
        )
        assertNull(ClinicalEngines.ihosOrNull(s))
    }

    @Test fun uneruptedIhosIndexToothIsNotUsedEvenWhenStaleScoresExist() {
        val teeth = listOf(16, 11, 26, 36, 31, 46)
        val session = EducationalSession(
            teeth = mapOf(16 to ToothRecord(status = ToothStatus.UNERUPTED)),
            ihosDebris = teeth.associateWith { 0 },
            ihosCalculus = teeth.associateWith { 0 }
        )
        assertNull(ClinicalEngines.ihosOrNull(session))
    }

    @Test fun invalidIhosScoresAreNotUsed() {
        val teeth = listOf(16, 11, 26, 36, 31, 46)
        val session = EducationalSession(
            ihosDebris = teeth.associateWith { 0 }.toMutableMap().apply { put(16, 4) },
            ihosCalculus = teeth.associateWith { 0 }
        )
        assertNull(ClinicalEngines.ihosOrNull(session))
    }

    @Test fun ihosDoesNotUseSubstituteWhenIndexToothIsPresent() {
        val session = EducationalSession(
            teeth = mapOf(16 to ToothRecord(status = ToothStatus.HEALTHY)),
            ihosDebris = mapOf(17 to 1, 11 to 1, 26 to 1, 36 to 1, 31 to 1, 46 to 1),
            ihosCalculus = mapOf(17 to 0, 11 to 0, 26 to 0, 36 to 0, 31 to 0, 46 to 0),
            ihosSelectedTeeth = mapOf(16 to 17)
        )
        assertNull(ClinicalEngines.ihosOrNull(session))
    }

    @Test fun ihosUsesPersistedSubstituteAndExcludesOnlyExplicitlyExcludedSites() {
        val session = EducationalSession(
            teeth = mapOf(
                16 to ToothRecord(status = ToothStatus.MISSING_OTHER),
                17 to ToothRecord(status = ToothStatus.HEALTHY)
            ),
            ihosDebris = mapOf(17 to 2, 26 to 1, 36 to 1, 31 to 1, 46 to 1),
            ihosCalculus = mapOf(17 to 1, 26 to 0, 36 to 0, 31 to 0, 46 to 0),
            ihosSelectedTeeth = mapOf(16 to 17),
            ihosExcludedSlots = setOf(11)
        )
        assertEquals(1.4, requireNotNull(ClinicalEngines.ihosOrNull(session)), 0.001)
    }

    @Test fun completeIhosCanBeZeroWhenAllSitesAreExplicitlyRecorded() {
        val teeth = listOf(16, 11, 26, 36, 31, 46)
        val s = EducationalSession(
            ihosDebris = teeth.associateWith { 0 },
            ihosCalculus = teeth.associateWith { 0 }
        )
        assertEquals(0.0, requireNotNull(ClinicalEngines.ihosOrNull(s)), 0.001)
    }

    @Test fun periodontalSummaryCountsExplicitZeroDepthAsMeasuredAndReportsSiteFindings() {
        val session = EducationalSession(
            periodontogram = mapOf(
                16 to PerioRecord(
                    probingDepths = List(6) { 0 },
                    probingDepthRecordedSites = setOf(0, 1, 2),
                    bleedingSites = setOf(1),
                    suppurationSites = setOf(2)
                )
            )
        )
        val summary = ClinicalEngines.periodontalSummary(session, "es")
        assertTrue(summary.contains("0 mm"))
        assertTrue(summary.contains("1."))
        assertTrue(summary.contains("supuración marcada: 1"))
    }

    @Test fun periodontalZeroIsOnlyClinicalWhenExplicitlyRecorded() {
        val pending = PerioRecord()
        val explicitZero = PerioRecord(
            probingDepths = List(6) { 0 },
            probingDepthRecordedSites = (0..5).toSet(),
            mobility = 0,
            mobilityRecorded = true,
            furcation = 0,
            furcationRecorded = true,
            recessionBySite = List(6) { 0 },
            recessionRecordedSites = (0..5).toSet()
        )

        assertTrue(pending.probingDepthRecordedSites.isEmpty())
        assertTrue(!pending.mobilityRecorded)
        assertTrue(!pending.furcationRecorded)
        assertTrue(pending.recessionRecordedSites.isEmpty())

        assertEquals((0..5).toSet(), explicitZero.probingDepthRecordedSites)
        assertTrue(explicitZero.mobilityRecorded)
        assertTrue(explicitZero.furcationRecorded)
        assertEquals((0..5).toSet(), explicitZero.recessionRecordedSites)
    }

    @Test fun birthDateValidationRejectsInvalidAndFutureDates() {
        val today = java.time.LocalDate.of(2026, 10, 8)
        assertEquals(BirthDateStatus.EMPTY, validateBirthDate("", today))
        assertEquals(BirthDateStatus.VALID, validateBirthDate("08/10/2000", today))
        assertEquals(BirthDateStatus.VALID, validateBirthDate("2000-10-08", today))
        assertEquals(BirthDateStatus.INVALID_FORMAT, validateBirthDate("08-10-2000", today))
        assertEquals(BirthDateStatus.INVALID_DATE, validateBirthDate("31/02/2000", today))
        assertEquals(BirthDateStatus.FUTURE, validateBirthDate("09/10/2026", today))
    }

    @Test fun ageCalculationAndConsistencyWork() {
        val today = java.time.LocalDate.of(2026, 10, 8)
        assertEquals(26, calculateAgeYears("08/10/2000", today))
        assertEquals(AgeConsistencyStatus.VALID, validateAgeConsistency("08/10/2000", "26", today))
        assertEquals(AgeConsistencyStatus.MISMATCH, validateAgeConsistency("08/10/2000", "25", today))
        assertEquals(AgeConsistencyStatus.INVALID_RECORDED_AGE, validateAgeConsistency("08/10/2000", "abc", today))
    }

    @Test fun sexValidationRequiresExplicitRecordedValue() {
        assertEquals(SexRecordStatus.EMPTY, validateRecordedSex(""))
        assertEquals(SexRecordStatus.RECORDED, validateRecordedSex("referido por paciente"))
    }

    @Test fun asaDefaultIsNotMistakenForClinicianAssessment() {
        assertEquals(1, EducationalSession().history.asaClass)
        assertEquals(null, EducationalSession().history.asaClassClinician)
        assertEquals(AsaRecordStatus.NOT_ASSESSED, validateClinicianAsaClass(null))
    }

    @Test fun clinicianAsaRequiresValidClassFromOneToSix() {
        assertEquals(AsaRecordStatus.VALID, validateClinicianAsaClass(1))
        assertEquals(AsaRecordStatus.VALID, validateClinicianAsaClass(6))
        assertEquals(AsaRecordStatus.INVALID, validateClinicianAsaClass(0))
        assertEquals(AsaRecordStatus.INVALID, validateClinicianAsaClass(7))
    }

    @Test fun allergyHistoryCanStoreSpecificAgentAndReportedReaction() {
        val allergy = DiseaseAnswer(
            present = true,
            recorded = true,
            allergen = "sustancia referida",
            reaction = "manifestación referida"
        )
        assertTrue(allergy.present)
        assertTrue(allergy.recorded)
        assertEquals("sustancia referida", allergy.allergen)
        assertEquals("manifestación referida", allergy.reaction)
        assertEquals("", DiseaseAnswer(present = true, recorded = true).allergen)
    }


@Test
fun emptyOdontogramIsNotConsideredComplete() {
    val result = validateOdontogramCompleteness(EducationalSession())
    assertEquals(OdontogramCompletenessStatus.EMPTY, result.status)
    assertEquals(32, result.missingPermanent.size)
    assertEquals(20, result.missingPrimary.size)
}

@Test
fun cpodDoesNotCountExtractionIndicationOrUneruptedTeethAsDmft() {
    val records = mapOf(
        11 to ToothRecord(status = ToothStatus.EXTRACTION_INDICATED),
        12 to ToothRecord(status = ToothStatus.UNERUPTED),
        13 to ToothRecord(status = ToothStatus.MISSING_CARIES),
        14 to ToothRecord(status = ToothStatus.CARIES),
        15 to ToothRecord(status = ToothStatus.RESTORED)
    )
    val result = ClinicalEngines.cpod(records, primary = false)
    assertEquals(1, result.carious)
    assertEquals(1, result.missing)
    assertEquals(1, result.filled)
    assertEquals(3, result.total)
}

@Test
fun partialPermanentOdontogramIsDetected() {
    val teeth = (setOf(11, 12, 13, 14, 15, 16, 17, 18)).associateWith { ToothRecord() }
    val result = validateOdontogramCompleteness(EducationalSession(teeth = teeth))
    assertEquals(OdontogramCompletenessStatus.PARTIAL_PERMANENT, result.status)
    assertEquals(8, result.registeredPermanent)
    assertEquals(24, result.missingPermanent.size)
}

@Test
fun completePermanentOdontogramIsAccepted() {
    val teeth = listOf(
        11,12,13,14,15,16,17,18,21,22,23,24,25,26,27,28,
        31,32,33,34,35,36,37,38,41,42,43,44,45,46,47,48
    ).associateWith { ToothRecord() }
    val result = validateOdontogramCompleteness(EducationalSession(teeth = teeth))
    assertEquals(OdontogramCompletenessStatus.COMPLETE_PERMANENT, result.status)
    assertEquals(32, result.registeredPermanent)
    assertTrue(result.missingPermanent.isEmpty())
}

@Test
fun mixedDentitionIsNotSilentlyDeclaredComplete() {
    val teeth = mapOf(11 to ToothRecord(), 51 to ToothRecord())
    val result = validateOdontogramCompleteness(EducationalSession(teeth = teeth))
    assertEquals(OdontogramCompletenessStatus.MIXED_DENTITION, result.status)
}

    @Test fun emptyCariesIndexIsPendingRatherThanHealthy() {
        val assessment = ClinicalEngines.cariesIndexAssessment(emptyMap(), primary = false)
        assertEquals(CariesIndexStatus.EMPTY, assessment.status)
        assertEquals(0, assessment.assessedTeeth)
        assertEquals(32, assessment.expectedTeeth)
        assertEquals(32, assessment.missingTeeth.size)
        assertEquals(0, assessment.result.total)
    }

    @Test fun cariesOnAnySurfaceTakesPriorityOverRestorationInCariesIndex() {
        val session = EducationalSession(
            teeth = mapOf(16 to ToothRecord(status = ToothStatus.RESTORED)),
            odontogramSurfaces = mapOf(
                16 to mapOf(
                    Surface.OCCLUSAL to SurfaceMark.RESTORATION,
                    Surface.MESIAL to SurfaceMark.CARIES
                )
            )
        )
        val assessment = ClinicalEngines.cariesIndexAssessment(session, primary = false)
        assertEquals(1, assessment.result.carious)
        assertEquals(0, assessment.result.filled)
    }

    @Test fun existingRestorationStatusIsNotDowngradedBySeparateSealantMark() {
        val session = EducationalSession(
            teeth = mapOf(16 to ToothRecord(status = ToothStatus.RESTORED)),
            odontogramSurfaces = mapOf(16 to mapOf(Surface.OCCLUSAL to SurfaceMark.SEALANT))
        )
        val assessment = ClinicalEngines.cariesIndexAssessment(session, primary = false)
        assertEquals(1, assessment.result.filled)
        assertEquals(0, assessment.result.carious)
    }

    @Test fun missingToothStatusDoesNotRetainSurfaceMarksInSessionIndex() {
        val session = EducationalSession(
            teeth = mapOf(16 to ToothRecord(status = ToothStatus.MISSING_CARIES)),
            odontogramSurfaces = mapOf(16 to mapOf(Surface.OCCLUSAL to SurfaceMark.CARIES))
        )
        val assessment = ClinicalEngines.cariesIndexAssessment(session, primary = false)
        assertEquals(1, assessment.result.missing)
        assertEquals(0, assessment.result.carious)
    }

    @Test fun explicitHealthyToothDiffersFromUnassessedTeeth() {
        val assessment = ClinicalEngines.cariesIndexAssessment(
            mapOf(11 to ToothRecord(status = ToothStatus.HEALTHY)),
            primary = false
        )
        assertEquals(CariesIndexStatus.PARTIAL, assessment.status)
        assertEquals(1, assessment.assessedTeeth)
        assertEquals(31, assessment.missingTeeth.size)
    }

    @Test fun extractionIndicatedIsNotTreatedAsAnAssessedHealthyTooth() {
        val domain = ClinicalContent.permanentTeeth.associateWith { ToothRecord(status = ToothStatus.HEALTHY) }.toMutableMap()
        domain[16] = ToothRecord(status = ToothStatus.EXTRACTION_INDICATED)
        val assessment = ClinicalEngines.cariesIndexAssessment(domain, primary = false)
        assertEquals(CariesIndexStatus.PARTIAL, assessment.status)
        assertTrue(16 in assessment.missingTeeth)
    }

    @Test fun permanentCariesIndexCountsCariesMissingDueToCariesAndRestoredTeeth() {
        val teeth = mapOf(
            11 to ToothRecord(status = ToothStatus.CARIES),
            12 to ToothRecord(status = ToothStatus.MISSING_CARIES),
            13 to ToothRecord(status = ToothStatus.RESTORED),
            14 to ToothRecord(status = ToothStatus.MISSING_OTHER),
            15 to ToothRecord(status = ToothStatus.EXTRACTION_INDICATED),
            16 to ToothRecord(status = ToothStatus.UNERUPTED)
        )
        val result = ClinicalEngines.cariesIndexAssessment(teeth, primary = false).result
        assertEquals(1, result.carious)
        assertEquals(1, result.missing)
        assertEquals(1, result.filled)
        assertEquals(3, result.total)
    }

    @Test fun completePermanentCariesIndexRequiresExplicitStatusForAllThirtyTwoTeeth() {
        val domain = ClinicalContent.permanentTeeth.associateWith { ToothRecord(status = ToothStatus.HEALTHY) }.toMutableMap()
        domain[11] = ToothRecord(status = ToothStatus.CARIES)
        val assessment = ClinicalEngines.cariesIndexAssessment(domain, primary = false)
        assertEquals(CariesIndexStatus.COMPLETE, assessment.status)
        assertEquals(32, assessment.assessedTeeth)
        assertEquals(0, assessment.missingTeeth.size)
        assertEquals(1, assessment.result.carious)
    }

    @Test fun whoDmftIncludesMissingOtherOnlyFromAgeThirty() {
        val teeth = mapOf(
            16 to ToothRecord(status = ToothStatus.MISSING_OTHER),
            51 to ToothRecord(status = ToothStatus.MISSING_OTHER)
        )
        val underThirty = EducationalSession(
            profile = PatientProfile(age = "29"),
            teeth = teeth
        )
        val ageThirty = EducationalSession(
            profile = PatientProfile(age = "30"),
            teeth = teeth
        )
        assertEquals(0, ClinicalEngines.cariesIndexAssessment(underThirty, primary = false).result.missing)
        assertEquals(1, ClinicalEngines.cariesIndexAssessment(ageThirty, primary = false).result.missing)
        assertEquals(0, ClinicalEngines.cariesIndexAssessment(ageThirty, primary = true).result.missing)
    }

    @Test fun thirdMolarsAreIncludedInWhoPermanentCariesIndex() {
        val teeth = mapOf(
            18 to ToothRecord(status = ToothStatus.CARIES),
            28 to ToothRecord(status = ToothStatus.MISSING_CARIES)
        )
        val assessment = ClinicalEngines.cariesIndexAssessment(teeth, primary = false)
        assertEquals(CariesIndexStatus.PARTIAL, assessment.status)
        assertEquals(2, assessment.result.total)
        assertEquals(32, assessment.expectedTeeth)
    }

    @Test fun emptyOLearyIsNotZeroPercent() {
        assertNull(ClinicalEngines.olearyPercentageOrNull(EducationalSession()))
    }

    @Test fun completeOLearyCanBeExplicitlyOneHundredPercent() {
        val allSurfaces = setOf(Surface.VESTIBULAR, Surface.LINGUAL_PALATAL, Surface.MESIAL, Surface.DISTAL)
        val s = EducationalSession(
            presentTeeth = setOf(11, 12),
            oleary = mapOf(11 to allSurfaces, 12 to allSurfaces)
        )
        assertEquals(100.0, requireNotNull(ClinicalEngines.olearyPercentageOrNull(s)), 0.001)
    }

    @Test fun olearyCanBeCalculatedForSelectedDentitionOnly() {
        val s = EducationalSession(
            presentTeeth = setOf(11, 51),
            oleary = mapOf(11 to emptySet(), 51 to setOf(Surface.VESTIBULAR))
        )
        assertEquals(0.0, requireNotNull(ClinicalEngines.olearyPercentageOrNull(s, setOf(11))), 0.001)
        assertEquals(25.0, requireNotNull(ClinicalEngines.olearyPercentageOrNull(s, setOf(51))), 0.001)
    }

}
