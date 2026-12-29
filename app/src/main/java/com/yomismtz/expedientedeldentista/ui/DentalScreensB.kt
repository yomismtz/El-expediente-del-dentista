package com.yomismtz.expedientedeldentista.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yomismtz.expedientedeldentista.R
import com.yomismtz.expedientedeldentista.clinical.ClinicalContent
import com.yomismtz.expedientedeldentista.clinical.ClinicalEngines
import com.yomismtz.expedientedeldentista.clinical.EducationalSession
import com.yomismtz.expedientedeldentista.clinical.Surface
import com.yomismtz.expedientedeldentista.clinical.ToothStatus

@Composable
fun OlearyScreen(lang: String, session: EducationalSession, onSessionChanged: (EducationalSession) -> Unit, onBack: () -> Unit) {
    var primary by remember { mutableStateOf(false) }
    val shown = if (primary) ClinicalContent.primaryTeeth else ClinicalContent.permanentTeeth
    var selectedTooth by remember { mutableStateOf(shown.first()) }
    if (selectedTooth !in shown) selectedTooth = shown.first()
    val surfaces = listOf(Surface.VESTIBULAR, Surface.LINGUAL_PALATAL, Surface.MESIAL, Surface.DISTAL)
    val present = ClinicalEngines.olearyEligibleTeeth(session, shown.toSet())
    val selectedUnavailable = session.teeth[selectedTooth]?.status in setOf(ToothStatus.MISSING_CARIES, ToothStatus.MISSING_OTHER, ToothStatus.UNERUPTED)
    val selectedSurfaces = (session.oleary[selectedTooth] ?: emptySet()).intersect(surfaces.toSet())
    val plaqueFaces = present.sumOf { tooth -> session.oleary[tooth].orEmpty().count { it in surfaces } }
    val totalFaces = present.size * 4
    val percentage = ClinicalEngines.olearyPercentageOrNull(session, shown.toSet())
    val recordedPresentCount = present.count { it in session.oleary }
    val otherDentitionPresent = session.presentTeeth - shown.toSet()

    fun setMarks(newSet: Set<Surface>) {
        val map = session.oleary.toMutableMap().apply { put(selectedTooth, newSet) }
        onSessionChanged(session.copy(oleary = map, presentTeeth = otherDentitionPresent + present + selectedTooth))
    }

    LazyColumn(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { ScreenHeader("O’Leary", onBack,
            tr(lang, "Marca una, varias o las cuatro caras. O’Leary usa vestibular, lingual/palatina, mesial y distal; no incluye oclusal.", "Mark one, several or all four surfaces. O’Leary uses buccal, lingual/palatal, mesial and distal; occlusal is not included.")) }
        item { SectionCard(tr(lang,"1 · Dentición","1 · Dentition")) { Row(horizontalArrangement = Arrangement.spacedBy(8.dp),modifier=Modifier.fillMaxWidth()) {
            FilterChip(!primary,{primary=false},{Text(tr(lang,"Permanente","Permanent"))},modifier=Modifier.weight(1f)); FilterChip(primary,{primary=true},{Text(tr(lang,"Temporal","Primary"))},modifier=Modifier.weight(1f))
        } } }
        item { SectionCard(tr(lang,"2 · Diente evaluable","2 · Evaluable tooth")) {
            Text(tr(lang,"Selecciona el órgano dentario y confirma si entra en el denominador.","Select the tooth and confirm whether it belongs in the denominator."),style=MaterialTheme.typography.bodySmall)
            DentalArchSelector(shown,selectedTooth,{selectedTooth=it}) { tooth -> session.oleary[tooth]?.any{it in surfaces}==true }
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedTooth in present,
                    onClick = { if (!selectedUnavailable) onSessionChanged(session.copy(presentTeeth=otherDentitionPresent + present + selectedTooth)) },
                    enabled = !selectedUnavailable,
                    label = { Text(tr(lang,"Presente","Present")) }
                )
                FilterChip(
                    selected = selectedTooth !in present,
                    onClick = {
                        val p=present-selectedTooth; val map=session.oleary.toMutableMap().apply{remove(selectedTooth)}
                        onSessionChanged(session.copy(presentTeeth=otherDentitionPresent + p,oleary=map))
                    },
                    label = { Text(tr(lang,"Ausente / excluir","Missing / exclude")) }
                )
            }
            if (selectedUnavailable) Text(tr(lang,"El odontograma marca este diente como ausente o no erupcionado; no puede entrar en el denominador de O’Leary. Corrige primero el odontograma si ese estado es incorrecto.","The odontogram marks this tooth as missing or unerupted; it cannot enter the O’Leary denominator. Correct the odontogram first if that status is wrong."), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        } }
        item { SectionCard(tr(lang,"3 · Superficies del OD $selectedTooth","3 · Tooth $selectedTooth surfaces")) {
            if(selectedTooth !in present) Text(tr(lang,"Diente excluido del denominador.","Tooth excluded from denominator.")) else {
                DentalSurfaceDiagram(centerEnabled=false,surfaceColor={s->if(s in selectedSurfaces)Color(0xFFD64545) else MaterialTheme.colorScheme.surfaceVariant},onSurfaceTap={s->
                    if(s in surfaces){val set=selectedSurfaces.toMutableSet();if(!set.add(s))set.remove(s);setMarks(set)}
                },modifier=Modifier.fillMaxWidth())
                Text(tr(lang,"Selección directa por cara:","Direct surface selection:"),fontWeight=FontWeight.Bold)
                Row(horizontalArrangement=Arrangement.spacedBy(5.dp),modifier=Modifier.fillMaxWidth()) {
                    surfaces.forEach { s ->
                        val label=when(s){Surface.VESTIBULAR->"V";Surface.LINGUAL_PALATAL->"L/P";Surface.MESIAL->"M";Surface.DISTAL->"D";else->""}
                        FilterChip(s in selectedSurfaces,{val set=selectedSurfaces.toMutableSet();if(!set.add(s))set.remove(s);setMarks(set)},{Text(label)},modifier=Modifier.weight(1f))
                    }
                }
                Text(tr(lang,"Puedes dejar marcada 1, 2, 3 o 4 caras al mismo tiempo.","You can keep 1, 2, 3 or 4 surfaces selected at the same time."))
                val olearyRefs=listOf(
                    Surface.VESTIBULAR to Triple(R.drawable.uploaded80_063,"O’Leary · placa vestibular","O’Leary · buccal plaque"),
                    Surface.LINGUAL_PALATAL to Triple(R.drawable.uploaded80_061,"O’Leary · placa lingual/palatina","O’Leary · lingual/palatal plaque"),
                    Surface.MESIAL to Triple(R.drawable.uploaded80_062,"O’Leary · placa mesial","O’Leary · mesial plaque"),
                    Surface.DISTAL to Triple(R.drawable.uploaded80_060,"O’Leary · placa distal","O’Leary · distal plaque")
                )
                if(selectedSurfaces.isEmpty()) {
                    LocalClinicalInlineZoomImageV48(lang,tr(lang,"O’Leary · superficie sin placa","O’Leary · surface without plaque"),tr(lang,"O’Leary · superficie sin placa","O’Leary · surface without plaque"),R.drawable.uploaded80_065,tr(lang,"Referencia visual para una superficie sin placa revelada.","Visual reference for a surface without disclosed plaque."),tr(lang,"Referencia visual para una superficie sin placa revelada.","Visual reference for a surface without disclosed plaque."))
                } else {
                    olearyRefs.filter{it.first in selectedSurfaces}.forEach{(_,r)->
                        LocalClinicalInlineZoomImageV48(lang,if(lang=="en")r.third else r.second,if(lang=="en")r.third else r.second,r.first,tr(lang,"Referencia visual de la cara marcada con placa. Correlaciona con la tinción reveladora y la exploración.","Visual reference for the surface marked with plaque. Correlate with plaque disclosing and examination."),tr(lang,"Referencia visual de la cara marcada con placa. Correlaciona con la tinción reveladora y la exploración.","Visual reference for the surface marked with plaque. Correlate with plaque disclosing and examination."))
                    }
                }
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp),modifier=Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick={setMarks(surfaces.toSet())},modifier=Modifier.weight(1f)){Text(tr(lang,"Marcar 4 caras","Mark all 4"))}
                    OutlinedButton(onClick={setMarks(emptySet())},modifier=Modifier.weight(1f)){Text(tr(lang,"Limpiar","Clear"))}
                }
                Text(tr(lang,"Rojo = placa dentobacteriana. Puedes marcar tantas caras como correspondan.","Red = plaque. Mark as many surfaces as needed."),color=Color(0xFFD64545),fontWeight=FontWeight.Bold)
            }
        } }
        item { SectionCard(tr(lang,"4 · Cálculo automático","4 · Automatic calculation")) {
            Text(tr(lang,"Porcentaje = superficies con placa ÷ superficies evaluables × 100.","Percentage = plaque-positive surfaces ÷ evaluable surfaces × 100."),style=MaterialTheme.typography.bodySmall)
            when {
                present.isEmpty() -> Text(tr(lang,"O’Leary pendiente: marca explícitamente los dientes presentes que vas a evaluar.","O’Leary pending: explicitly mark the present teeth to be assessed."),style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)
                percentage == null -> {
                    Text(tr(lang,"O’Leary incompleto: ${recordedPresentCount}/${present.size} dientes presentes tienen registro de superficies.","O’Leary incomplete: ${recordedPresentCount}/${present.size} present teeth have a surface record."),style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)
                    Text(tr(lang,"Caras con placa registradas: $plaqueFaces. No se publica porcentaje hasta completar los dientes presentes.","Recorded plaque-positive surfaces: $plaqueFaces. No percentage is shown until all present teeth are assessed."))
                }
                else -> {
                    Text("$plaqueFaces / $totalFaces × 100",style=MaterialTheme.typography.titleMedium)
                    Text("$percentage %",style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold)
                    if (percentage == 0.0) Text(tr(lang,"0 % explícito: todas las superficies de los dientes presentes fueron evaluadas y ninguna se marcó con placa.","Explicit 0%: all surfaces on present teeth were assessed and none was marked with plaque."))
                    if (percentage == 100.0) Text(tr(lang,"100 %: todas las superficies evaluadas de los dientes presentes se marcaron con placa.","100%: every assessed surface on the present teeth was marked with plaque."))
                }
            }
            Text(tr(lang,"Caras evaluables = dientes presentes × 4. Los dientes ausentes quedan fuera del denominador.","Evaluable surfaces = present teeth × 4. Missing teeth are excluded from the denominator."))
        } }
    }
}

@Composable
fun IpcScreen(lang: String, session: EducationalSession, onSessionChanged: (EducationalSession) -> Unit, onBack: () -> Unit) {
    val sextants = listOf("17–14", "13–23", "24–27", "47–44", "43–33", "34–37")
    val codes = listOf("0", "1", "2", "3", "4", "X")
    val highest = ClinicalEngines.ipcHighest(session.ipcCodes)
    val summary = session.ipcCodes.take(6).mapIndexed { index, code -> "S${index + 1}=$code" }.joinToString(" · ")
    var selected by remember { mutableStateOf(0) }

    LazyColumn(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ScreenHeader(
                "IPC / CPI",
                onBack,
                tr(lang,
                    "El IPC se registra por sextantes. Toca uno de los seis sectores, examina sus dientes y conserva el peor hallazgo de ese sextante.",
                    "CPI is recorded by sextants. Tap one of the six areas, examine its teeth and retain the worst finding in that sextant.")
            )
        }
        item {
            SectionCard(tr(lang, "Guía visual IPC", "CPI visual guide")) {
                Image(
                    painter = painterResource(R.drawable.ipc_visual_guide),
                    contentDescription = tr(lang, "Infografías de sextantes, códigos y sonda OMS del IPC", "CPI sextant, code and WHO probe infographics"),
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.FillWidth
                )
                Text(tr(lang,
                    "La lámina resume: mapa de sextantes, códigos 0–4/X, sonda OMS/CPI y secuencia de registro. Debajo puedes practicar el índice de forma interactiva.",
                    "The guide summarizes the sextant map, codes 0–4/X, WHO/CPI probe and recording sequence. Practice interactively below."))
            }
        }
        item {
            SectionCard(tr(lang, "Mapa interactivo por sextantes", "Interactive sextant map")) {
                Row(horizontalArrangement=Arrangement.spacedBy(5.dp),modifier=Modifier.fillMaxWidth()) {
                    (0..2).forEach { i -> SextantTile(i,sextants[i],session.ipcCodes.getOrElse(i){"0"},selected==i){selected=i} }
                }
                Row(horizontalArrangement=Arrangement.spacedBy(5.dp),modifier=Modifier.fillMaxWidth()) {
                    (5 downTo 3).forEach { i -> SextantTile(i,sextants[i],session.ipcCodes.getOrElse(i){"0"},selected==i){selected=i} }
                }
            }
        }
        item {
            SectionCard("${tr(lang,"Sextante","Sextant")} ${selected+1} · ${sextants[selected]}") {
                Text(tr(lang,"Selecciona el código que corresponda al peor hallazgo observado en el sextante.","Select the code corresponding to the worst finding observed in the sextant."))
                codes.chunked(3).forEach { row ->
                    Row(horizontalArrangement=Arrangement.spacedBy(6.dp),modifier=Modifier.fillMaxWidth()) {
                        row.forEach { code ->
                            FilterChip(
                                session.ipcCodes.getOrElse(selected){"0"} == code,
                                {
                                    val list = session.ipcCodes.toMutableList()
                                    while (list.size < 6) list.add("0")
                                    list[selected] = code
                                    onSessionChanged(session.copy(ipcCodes=list))
                                },
                                { Text(code) },
                                modifier=Modifier.weight(1f)
                            )
                        }
                    }
                }
                Text(ClinicalEngines.ipcInterpretation(session.ipcCodes.getOrElse(selected){"0"},lang),fontWeight=FontWeight.SemiBold)
                val currentIpcCode=session.ipcCodes.getOrElse(selected){"0"}
                val ipcImage=when(currentIpcCode){
                    "0"->R.drawable.uploaded80_048
                    "1"->R.drawable.uploaded80_079
                    "2"->R.drawable.uploaded80_049
                    "3"->R.drawable.uploaded80_050
                    "4"->R.drawable.uploaded80_051
                    else->R.drawable.uploaded80_052
                }
                val ipcTitle=when(currentIpcCode){
                    "0"->tr(lang,"IPC 0 · sin hallazgo indexado","CPI 0 · no indexed finding")
                    "1"->tr(lang,"IPC 1 · sangrado después del sondaje","CPI 1 · bleeding after probing")
                    "2"->tr(lang,"IPC 2 · cálculo/factor retentivo","CPI 2 · calculus/retentive factor")
                    "3"->tr(lang,"IPC 3 · bolsa 4–5 mm","CPI 3 · 4–5 mm pocket")
                    "4"->tr(lang,"IPC 4 · bolsa ≥6 mm","CPI 4 · ≥6 mm pocket")
                    else->tr(lang,"IPC X · no evaluable","CPI X · not evaluable")
                }
                LocalClinicalInlineZoomImageV48(lang,ipcTitle,ipcTitle,ipcImage,tr(lang,"Imagen clínica correspondiente al código seleccionado en este sextante. Úsala junto con los criterios del IPC y el sondaje periodontal.","Clinical image corresponding to the selected code in this sextant. Use it together with CPI criteria and periodontal probing."),tr(lang,"Imagen clínica correspondiente al código seleccionado en este sextante. Úsala junto con los criterios del IPC y el sondaje periodontal.","Clinical image corresponding to the selected code in this sextant. Use it together with CPI criteria and periodontal probing."))
            }
        }
        item {
            SectionCard(tr(lang,"Cómo reconocer los códigos","How to recognize codes")) {
                Text("0 · ${tr(lang,"sano: sin los hallazgos codificados del índice","healthy: no indexed findings")}")
                Text("1 · ${tr(lang,"sangrado después del sondaje","bleeding after probing")}")
                Text("2 · ${tr(lang,"cálculo y/o factores retentivos de placa","calculus and/or plaque-retentive factors")}")
                Text("3 · ${tr(lang,"bolsa de 4–5 mm","4–5 mm pocket")}")
                Text("4 · ${tr(lang,"bolsa de 6 mm o más","pocket 6 mm or greater")}")
                Text("X · ${tr(lang,"sextante excluido según los criterios del método","sextant excluded according to method criteria")}")
            }
        }
        item {
            Card(modifier=Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(tr(lang,"Resumen para practicar la redacción","Summary for writing practice"),fontWeight=FontWeight.Bold)
                    Text(summary, style=MaterialTheme.typography.titleMedium, fontWeight=FontWeight.Bold)
                    Text("${tr(lang,"Código más alto","Highest code")}: $highest")
                    Text(ClinicalEngines.ipcInterpretation(highest,lang))
                    Text(tr(lang,
                        "Ejemplo: “IPC: $summary”. Después agrega en palabras los hallazgos relevantes y complétalos con la valoración periodontal cuando corresponda.",
                        "Example: “CPI: $summary”. Then describe relevant findings and complete them with periodontal assessment as appropriate."))
                }
            }
        }
    }
}

@Composable
private fun RowScope.SextantTile(index:Int,label:String,code:String,active:Boolean,onClick:()->Unit) {
    Card(modifier=Modifier.weight(1f),onClick=onClick,colors=CardDefaults.cardColors(containerColor=if(active)MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.fillMaxWidth().padding(9.dp),horizontalAlignment=Alignment.CenterHorizontally) {
            Text("S${index + 1}", fontWeight=FontWeight.Bold, color=MaterialTheme.colorScheme.primary)
            Text(label,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.bodySmall)
            Text(code,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
        }
    }
}

@Composable
fun IhosScreen(lang: String, session: EducationalSession, onSessionChanged: (EducationalSession) -> Unit, onBack: () -> Unit) {
    val teeth = listOf(16,11,26,36,31,46)
    val debrisAverage = teeth.map { session.ihosDebris[it] ?: 0 }.average()
    val calculusAverage = teeth.map { session.ihosCalculus[it] ?: 0 }.average()
    val result = ClinicalEngines.ihos(session)
    var selected by remember { mutableStateOf(16) }

    LazyColumn(Modifier.fillMaxSize().padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        item {
            ScreenHeader(
                "IHOS / OHI-S",
                onBack,
                tr(lang,
                    "Usa seis superficies índice: 16V, 11V, 26V, 36L, 31V y 46L. Toca cada diente, asigna detritos y cálculo de 0 a 3 y observa el cálculo automático.",
                    "Use six index surfaces: 16B, 11B, 26B, 36L, 31B and 46L. Tap each tooth, assign debris and calculus from 0 to 3 and view the automatic calculation.")
            )
        }
        item {
            SectionCard(tr(lang,"Guía visual IHOS","OHI-S visual guide")) {
                Image(
                    painter = painterResource(R.drawable.ihos_visual_guide),
                    contentDescription = tr(lang,"Dientes índice, escalas de detritos y cálculo y guía de cálculo del IHOS","Index teeth, debris/calculus scales and OHI-S calculation guide"),
                    modifier=Modifier.fillMaxWidth(),
                    contentScale=ContentScale.FillWidth
                )
                Text(tr(lang,
                    "La guía reúne los seis dientes índice, la escala de detritos 0–3, la escala de cálculo 0–3 y la fórmula. La captura de práctica sigue siendo interactiva debajo.",
                    "The guide combines the six index teeth, debris scale 0–3, calculus scale 0–3 and formula. Practice entry remains interactive below."))
            }
        }
        item {
            SectionCard(tr(lang,"Dientes y superficies índice","Index teeth and surfaces")) {
                Row(horizontalArrangement=Arrangement.spacedBy(5.dp),modifier=Modifier.fillMaxWidth()) {
                    teeth.take(3).forEach { tooth -> IhosToothChip(tooth,selected==tooth,tooth in listOf(36,46),{selected=tooth},Modifier.weight(1f)) }
                }
                Row(horizontalArrangement=Arrangement.spacedBy(5.dp),modifier=Modifier.fillMaxWidth()) {
                    teeth.drop(3).forEach { tooth -> IhosToothChip(tooth,selected==tooth,tooth in listOf(36,46),{selected=tooth},Modifier.weight(1f)) }
                }
            }
        }
        item {
            SectionCard("OD $selected · ${if(selected in listOf(36,46)) tr(lang,"Lingual","Lingual") else tr(lang,"Vestibular","Buccal")}") {
                Text(tr(lang,"Detritos / placa blanda","Debris / soft deposits"),fontWeight=FontWeight.Bold)
                Row(horizontalArrangement=Arrangement.spacedBy(5.dp),modifier=Modifier.fillMaxWidth()) {
                    (0..3).forEach { c ->
                        FilterChip(
                            (session.ihosDebris[selected] ?: 0) == c,
                            { onSessionChanged(session.copy(ihosDebris=session.ihosDebris+(selected to c))) },
                            { Text(c.toString()) },
                            modifier=Modifier.weight(1f)
                        )
                    }
                }
                val debrisCode=session.ihosDebris[selected] ?: 0
                val debrisImage=when(debrisCode){0->R.drawable.uploaded80_075;1->R.drawable.uploaded80_076;2->R.drawable.uploaded80_077;else->R.drawable.uploaded80_078}
                LocalClinicalInlineZoomImageV48(lang,tr(lang,"IHOS detritos · código $debrisCode","OHI-S debris · code $debrisCode"),tr(lang,"IHOS detritos · código $debrisCode","OHI-S debris · code $debrisCode"),debrisImage,tr(lang,"Referencia clínica del código de detritos seleccionado.","Clinical reference for the selected debris code."),tr(lang,"Referencia clínica del código de detritos seleccionado.","Clinical reference for the selected debris code."))
                Text(tr(lang,"Cálculo dental","Dental calculus"),fontWeight=FontWeight.Bold)
                Row(horizontalArrangement=Arrangement.spacedBy(5.dp),modifier=Modifier.fillMaxWidth()) {
                    (0..3).forEach { c ->
                        FilterChip(
                            (session.ihosCalculus[selected] ?: 0) == c,
                            { onSessionChanged(session.copy(ihosCalculus=session.ihosCalculus+(selected to c))) },
                            { Text(c.toString()) },
                            modifier=Modifier.weight(1f)
                        )
                    }
                }
            }
        }
        item {
            SectionCard(tr(lang,"Guía rápida de códigos","Quick code guide")) {
                Text(tr(lang,"Detritos: 0 ninguno · 1 <1/3 · 2 de 1/3 a 2/3 · 3 >2/3 de la superficie.","Debris: 0 none · 1 <1/3 · 2 from 1/3 to 2/3 · 3 >2/3 of surface."))
                Text(tr(lang,"Cálculo: 0 ninguno · 1 supragingival <1/3 · 2 de 1/3 a 2/3 y/o presencia ligera subgingival · 3 >2/3 y/o banda subgingival importante.","Calculus: 0 none · 1 supragingival <1/3 · 2 from 1/3 to 2/3 and/or light subgingival presence · 3 >2/3 and/or important subgingival band."))
                val calculusCode=session.ihosCalculus[selected] ?: 0
                val calculusImage=when(calculusCode){0->R.drawable.uploaded80_071;1->R.drawable.uploaded80_072;2->R.drawable.uploaded80_073;else->R.drawable.uploaded80_074}
                LocalClinicalInlineZoomImageV48(lang,tr(lang,"IHOS cálculo · código $calculusCode","OHI-S calculus · code $calculusCode"),tr(lang,"IHOS cálculo · código $calculusCode","OHI-S calculus · code $calculusCode"),calculusImage,tr(lang,"Referencia clínica del código de cálculo seleccionado.","Clinical reference for the selected calculus code."),tr(lang,"Referencia clínica del código de cálculo seleccionado.","Clinical reference for the selected calculus code."))
            }
        }
        item {
            Card(modifier=Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                    Text(tr(lang,"Cálculo automático","Automatic calculation"),fontWeight=FontWeight.Bold)
                    Text("ID-S = ${"%.2f".format(debrisAverage)}")
                    Text("IC-S = ${"%.2f".format(calculusAverage)}")
                    Text("IHOS = ${"%.2f".format(result)}",style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold)
                    Text(ClinicalEngines.ihosInterpretation(result,lang))
                    Text(tr(lang,"Referencia didáctica: 0.0–1.2 buena · 1.3–3.0 regular · 3.1–6.0 deficiente.","Teaching reference: 0.0–1.2 good · 1.3–3.0 fair · 3.1–6.0 poor."))
                    Text(tr(lang,
                        "Ejemplo de redacción: “IHOS ${"%.2f".format(result)} (ID-S ${"%.2f".format(debrisAverage)} + IC-S ${"%.2f".format(calculusAverage)}), ${ClinicalEngines.ihosInterpretation(result,lang)}”.",
                        "Writing example: “OHI-S ${"%.2f".format(result)} (DI-S ${"%.2f".format(debrisAverage)} + CI-S ${"%.2f".format(calculusAverage)}), ${ClinicalEngines.ihosInterpretation(result,lang)}”."))
                }
            }
        }
    }
}

@Composable
private fun IhosToothChip(tooth:Int,selected:Boolean,lingual:Boolean,onClick:()->Unit,modifier:Modifier=Modifier) {
    Card(modifier=modifier,onClick=onClick,colors=CardDefaults.cardColors(containerColor=if(selected)MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.fillMaxWidth().padding(8.dp),horizontalAlignment=Alignment.CenterHorizontally) {
            Text("🦷",textAlign=TextAlign.Center)
            Text("$tooth ${if(lingual)"L" else "V"}",fontWeight=FontWeight.Bold)
        }
    }
}
