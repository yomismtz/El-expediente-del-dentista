package com.yomismtz.expedientedeldentista.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yomismtz.expedientedeldentista.clinical.EducationalSession
import com.yomismtz.expedientedeldentista.clinical.SavedRecord
import com.yomismtz.expedientedeldentista.clinical.PatientProfile
import com.yomismtz.expedientedeldentista.settings.AppPreferences
import com.yomismtz.expedientedeldentista.settings.BirdPaletteStyle
import com.yomismtz.expedientedeldentista.settings.ClinicianTitle
import com.yomismtz.expedientedeldentista.settings.CardShapeStyle
import com.yomismtz.expedientedeldentista.settings.ColorVisionMode
import com.yomismtz.expedientedeldentista.settings.FontStyle
import com.yomismtz.expedientedeldentista.settings.TextSizeStyle
import com.yomismtz.expedientedeldentista.settings.TouchTargetStyle
import com.yomismtz.expedientedeldentista.ui.theme.BirdPaletteChoices
import com.yomismtz.expedientedeldentista.ui.theme.fontDisplayName
import com.yomismtz.expedientedeldentista.ui.theme.paletteDisplayName
import com.yomismtz.expedientedeldentista.ui.theme.paletteSwatches
import com.yomismtz.expedientedeldentista.ui.theme.textSizeDisplayName

@Composable
fun AppRootV19(
    preferences: AppPreferences,
    onPreferencesChanged: (AppPreferences) -> Unit,
    onLanguageChanged: (String) -> Unit,
    session: EducationalSession,
    onSessionChanged: (EducationalSession) -> Unit,
    savedRecords: List<SavedRecord>,
    activeRecordId: String?,
    onNewRecord: (PatientProfile) -> Unit,
    onLoadRecord: (SavedRecord) -> Unit,
    onDeleteRecord: (String) -> Unit,
    onExportRecord: (String) -> String?,
    onImportRecord: (String) -> SavedRecord?
) {
    var settingsOpen by rememberSaveable { mutableStateOf(false) }
    var recordMenuOpen by rememberSaveable { mutableStateOf(activeRecordId == null) }
    var quickToolsOpen by rememberSaveable { mutableStateOf(false) }
    var guideOpen by rememberSaveable { mutableStateOf(false) }
    val recordFieldStore = LocalRecordFieldStore.current
    val unreadableSecureFields = remember(activeRecordId, savedRecords, recordFieldStore) {
        activeRecordId?.let { recordFieldStore?.hasUnreadableSecureData(it) } ?: false
    }
    Box(Modifier.fillMaxSize()) {
        if (!quickToolsOpen && !guideOpen && !recordMenuOpen && activeRecordId != null) AppRootV7(
            preferences = preferences,
            onPreferencesChanged = onPreferencesChanged,
            onLanguageChanged = onLanguageChanged,
            session = session,
            onSessionChanged = onSessionChanged,
            onOpenSettings = { settingsOpen = true }
        )
        if (recordMenuOpen && !quickToolsOpen && !guideOpen) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                RecordMenuV19(savedRecords, activeRecordId, { profile ->
                    onNewRecord(profile); recordMenuOpen = false
                }, { r -> onLoadRecord(r); recordMenuOpen = false }, onDeleteRecord, onExportRecord, { raw -> onImportRecord(raw)?.also { saved -> onLoadRecord(saved); recordMenuOpen=false } }, {
                    quickToolsOpen = true
                    recordMenuOpen = false
                }, {
                    guideOpen = true
                    recordMenuOpen = false
                })
            }
        }
        if (quickToolsOpen) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                QuickClinicalToolsScreen(preferences.languageTag) {
                    quickToolsOpen = false
                    recordMenuOpen = true
                }
            }
        }
        if (guideOpen) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                ExpedienteGuideV1(preferences.languageTag) {
                    guideOpen = false
                    recordMenuOpen = true
                }
            }
        }
        if (settingsOpen) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                SettingsV19Screen(preferences, onPreferencesChanged) { settingsOpen = false }
            }
        }
        if (unreadableSecureFields) {
            Card(
                modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Text(
                    tr(
                        preferences.languageTag,
                        "Algunos datos guardados no se pudieron descifrar. No sobrescribas ni elimines esta práctica; conserva el dispositivo y revisa el respaldo.",
                        "Some saved fields could not be decrypted. Do not overwrite or delete this record; keep this device and check your backup."
                    ),
                    modifier = Modifier.padding(14.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
    BackHandler(enabled = settingsOpen) { settingsOpen = false }
}

@Composable
private fun SettingsV19Screen(
    preferences: AppPreferences,
    onPreferencesChanged: (AppPreferences) -> Unit,
    onBack: () -> Unit
) {
    val lang = preferences.languageTag
    val systemScale = LocalDensity.current.fontScale
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val widthDp = maxWidth.value.toInt()
        val compact = maxWidth < 380.dp || systemScale >= 1.20f
        val paletteColumns = when {
            maxWidth < 600.dp -> 3
            maxWidth < 900.dp -> 4
            maxWidth < 1200.dp -> 5
            else -> 6
        }
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onBack) { Text("‹") }
                Column(Modifier.weight(1f)) {
                    Text(tr(lang,"Apariencia y accesibilidad","Appearance & accessibility"),style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Black)
                    Text(tr(lang,"Los cambios se guardan automáticamente y permanecen al cerrar la app.","Changes save automatically and remain after closing the app."),style=MaterialTheme.typography.bodyMedium)
                }
            }

            SettingCardV19(tr(lang,"Idioma y tratamiento","Language and title")) {
                AdaptiveGridV17(2,if(compact)1 else 2) { i ->
                    val tag=if(i==0)"es" else "en"
                    FilterChip(preferences.languageTag==tag,{onPreferencesChanged(preferences.copy(languageTag=tag))},{Text(if(i==0)"Español" else "English")},modifier=Modifier.fillMaxWidth())
                }
                AdaptiveGridV17(2,if(compact)1 else 2) { i ->
                    val title=if(i==0)ClinicianTitle.DOCTOR else ClinicianTitle.DOCTORA
                    FilterChip(preferences.clinicianTitle==title,{onPreferencesChanged(preferences.copy(clinicianTitle=title))},{Text(if(i==0)"Doctor" else "Doctora")},modifier=Modifier.fillMaxWidth())
                }
            }

            SettingCardV19(tr(lang,"Elige tu mascota y su paleta","Choose your mascot and palette")) {
                BirdPaletteChoices.chunked(paletteColumns).forEach { group ->
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        group.forEach { style ->
                            PaletteCardV19(style,lang,preferences.birdPaletteStyle==style,{onPreferencesChanged(preferences.copy(birdPaletteStyle=style))},Modifier.weight(1f))
                        }
                        repeat(paletteColumns-group.size){Spacer(Modifier.weight(1f))}
                    }
                }
            }

            SettingCardV19(tr(lang,"Tipo de letra","Typeface")) {
                FontStyle.entries.forEach { style ->
                    FilterChip(preferences.fontStyle==style,{onPreferencesChanged(preferences.copy(fontStyle=style))},{Text(fontDisplayName(style,lang))},modifier=Modifier.fillMaxWidth())
                }
            }

            SettingCardV19(tr(lang,"Tamaño de letra","Text size")) {
                TextSizeStyle.entries.forEach { style ->
                    FilterChip(preferences.textSizeStyle==style,{onPreferencesChanged(preferences.copy(textSizeStyle=style))},{Text(textSizeDisplayName(style,lang))},modifier=Modifier.fillMaxWidth())
                }
                Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.primaryContainer),modifier=Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                        Text(tr(lang,"Vista previa","Preview"),fontWeight=FontWeight.Black)
                        Text(tr(lang,"Exploración odontológica · OD 36 · Hallazgos clínicos","Dental examination · Tooth 36 · Clinical findings"),style=MaterialTheme.typography.bodyLarge)
                        Text(tr(lang,"También respeta la escala de letra configurada en Android.","Android system font scaling is also respected."),style=MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            SettingCardV19(tr(lang,"Tamaño de las zonas táctiles","Touch target size")) {
                Text(
                    tr(
                        lang,
                        "Aumenta el área que responde al toque sin depender del tamaño o la textura de los dedos. Elige un tamaño cómodo; los controles conservan separación para reducir pulsaciones accidentales.",
                        "Increase the area that responds to touch regardless of finger size or skin texture. Choose a comfortable size; controls retain spacing to reduce accidental taps."
                    ),
                    style = MaterialTheme.typography.bodySmall
                )
                val touchOptions = listOf(
                    TouchTargetStyle.STANDARD_48 to tr(lang,"Estándar · 48 dp","Standard · 48 dp"),
                    TouchTargetStyle.COMFORT_56 to tr(lang,"Cómodo · 56 dp","Comfort · 56 dp"),
                    TouchTargetStyle.LARGE_64 to tr(lang,"Grande · 64 dp","Large · 64 dp"),
                    TouchTargetStyle.EXTRA_LARGE_72 to tr(lang,"Muy grande · 72 dp","Extra large · 72 dp")
                )
                touchOptions.forEach { (style, label) ->
                    FilterChip(
                        selected = preferences.touchTargetStyle == style,
                        onClick = { onPreferencesChanged(preferences.copy(touchTargetStyle = style)) },
                        label = { Text(label) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            SettingCardV19(tr(lang,"Forma de tarjetas","Card shape")) {
                AdaptiveGridV17(CardShapeStyle.entries.size, if(compact)1 else 3) { i ->
                    val style=CardShapeStyle.entries[i]
                    val label=when(style){ CardShapeStyle.SOFT->tr(lang,"Suave","Soft"); CardShapeStyle.ROUNDED->tr(lang,"Redondeada","Rounded"); CardShapeStyle.SQUARE->tr(lang,"Recta","Square") }
                    FilterChip(preferences.cardShapeStyle==style,{onPreferencesChanged(preferences.copy(cardShapeStyle=style))},{Text(label)},modifier=Modifier.fillMaxWidth())
                }
            }

            SettingCardV19(tr(lang,"Modo daltónico y accesibilidad del color","Color vision accessibility")) {
                Text(
                    tr(
                        lang,
                        "Cambia la combinación de colores de toda la interfaz. Los estados importantes también conservan símbolos y texto para no depender únicamente del color.",
                        "Changes the color combination across the interface. Important statuses also keep symbols and text labels so meaning does not depend on color alone."
                    ),
                    style = MaterialTheme.typography.bodySmall
                )
                AdaptiveGridV17(ColorVisionMode.entries.size, if(compact)1 else 2) { i ->
                    val mode = ColorVisionMode.entries[i]
                    val label = when(mode) {
                        ColorVisionMode.STANDARD -> tr(lang,"Estándar","Standard")
                        ColorVisionMode.RED_GREEN -> tr(lang,"Rojo-verde","Red-green")
                        ColorVisionMode.BLUE_YELLOW -> tr(lang,"Azul-amarillo","Blue-yellow")
                        ColorVisionMode.MONOCHROME -> tr(lang,"Escala de grises","Grayscale")
                    }
                    FilterChip(
                        selected = preferences.colorVisionMode == mode,
                        onClick = { onPreferencesChanged(preferences.copy(colorVisionMode = mode)) },
                        label = { Text(label) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("✓ ${tr(lang,"Completado","Completed")}",Modifier.padding(9.dp),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("● ${tr(lang,"En proceso","In progress")}",Modifier.padding(9.dp),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("○ ${tr(lang,"Pendiente","Pending")}",Modifier.padding(9.dp),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            SettingCardV19(tr(lang,"Estados visuales","Visual status")) {
                AdaptiveGridV17(3, if(compact)1 else 3) { i ->
                    val label=when(i){0->"✓ ${tr(lang,"Completado","Completed")}";1->"● ${tr(lang,"En progreso","In progress")}";else->"○ ${tr(lang,"Pendiente","Pending")}" }
                    Surface(color=when(i){0->MaterialTheme.colorScheme.secondaryContainer;1->MaterialTheme.colorScheme.primaryContainer;else->MaterialTheme.colorScheme.surfaceVariant},shape=MaterialTheme.shapes.medium){Text(label,Modifier.padding(10.dp),fontWeight=FontWeight.Bold)}
                }
            }

            SettingCardV19(tr(lang,"Adaptación a pantalla","Screen adaptation")) {
                Text("📱 ${tr(lang,"Ancho disponible","Available width")}: $widthDp dp")
                Text("🔤 ${tr(lang,"Escala Android","Android scale")}: ${"%.0f".format(systemScale*100)}%")
                Text(if(compact)tr(lang,"Modo compacto activo: se prioriza una columna para evitar recortes.","Compact mode active: one column is prioritized to prevent clipping.") else tr(lang,"Modo estándar/ampliado: se aprovecha el ancho disponible.","Standard/expanded mode: available width is used."))
            }

            Button(onClick=onBack,modifier=Modifier.fillMaxWidth()) { Text(tr(lang,"Guardar y volver","Save and return"),fontWeight=FontWeight.Black) }
            Text(tr(lang,"El guardado ya fue automático; este botón solo cierra Configuración.","Saving was already automatic; this button only closes Settings."),modifier=Modifier.fillMaxWidth(),textAlign=TextAlign.Center,style=MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SettingCardV19(title:String,content:@Composable ()->Unit) {
    Card(modifier=Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),border=BorderStroke(1.dp,MaterialTheme.colorScheme.outline.copy(alpha=.4f)),shape=RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(9.dp)) {
            Text(title,fontWeight=FontWeight.Black,style=MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun PaletteCardV19(style: BirdPaletteStyle, lang: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var reaction by remember { mutableStateOf(0) }
    val motion = remember { Animatable(0f) }
    val icon = remember(style) {
        runCatching {
            context.assets.open(birdIconAssetV19(style)).use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
        }.getOrNull()
    }
    LaunchedEffect(reaction) {
        if (reaction > 0) {
            motion.snapTo(0f)
            motion.animateTo(1f, tween(180))
            motion.animateTo(0f, tween(300))
        }
    }
    Card(
        onClick = { reaction++; onClick() },
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = .4f)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Image(
                    bitmap = icon,
                    contentDescription = paletteDisplayName(style, lang),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(58.dp).graphicsLayer {
                        val k = motion.value
                        translationY = -8f * k
                        scaleX = 1f + .08f * k
                        scaleY = 1f + .08f * k
                        rotationZ = 5f * k
                    }
                )
            } else {
                Text(paletteDisplayName(style, lang), style = MaterialTheme.typography.titleSmall)
            }
            Text(
                paletteDisplayName(style, lang),
                fontWeight = if (selected) FontWeight.Black else FontWeight.Medium,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                paletteSwatches(style).forEach { color ->
                    Box(Modifier.size(7.dp).background(color, CircleShape))
                }
            }
        }
    }
}

private fun birdIconAssetV19(style: BirdPaletteStyle): String {
    val file = when (style) {
        BirdPaletteStyle.AGAPORNI -> "Agapornis colorido en rama (1).png"
        BirdPaletteStyle.AVESTRUZ -> "Avestruz.png"
        BirdPaletteStyle.BUHO_REAL -> "Búho real sobre rama con hojas.png"
        BirdPaletteStyle.BUITRE -> "Buitre.png"
        BirdPaletteStyle.CARDENAL -> "Cardenal rojo sobre rama verde.png"
        BirdPaletteStyle.CISNE -> "Cisne blanco.png"
        BirdPaletteStyle.COLIBRI -> "Colibrí vectorial de colores vibrantes.png"
        BirdPaletteStyle.COLORIN -> "Colorín Siete Colores en Rama.png"
        BirdPaletteStyle.CONDOR -> "Cóndor Andino.png"
        BirdPaletteStyle.CUERVO -> "Cuervo caricaturesco en rama.png"
        BirdPaletteStyle.FAISAN -> "Faisán colorido de estilo caricaturesco.png"
        BirdPaletteStyle.FLAMENCO -> "Flamenco rosa de estilo adhesivo.png"
        BirdPaletteStyle.GALLO -> "Gallo caricaturesco multicolor con cola majestuosa.png"
        BirdPaletteStyle.GUACAMAYA_ROJA -> "Guacamaya roja colorida en vuelo (1).png"
        BirdPaletteStyle.GUACAMAYO_AZUL -> "Guacamayo azul y amarillo caricaturesco.png"
        BirdPaletteStyle.LORO_CABEZA_AMARILLA -> "Loro cabeza amarilla.png"
        BirdPaletteStyle.NINFA -> "Cacatúa Ninfa Adorable en Perfil.png"
        BirdPaletteStyle.PAJARO_CARPINTERO -> "Pájaro Carpintero en el Tronco.png"
        BirdPaletteStyle.PALOMA -> "Paloma lavanda sobre rama verde.png"
        BirdPaletteStyle.PATO_ANADE -> "Pato ánade.png"
        BirdPaletteStyle.PAVO_REAL -> "Pavo caricaturesco con cola vibrante.png"
        BirdPaletteStyle.PELICANO -> "Pelícano.png"
        BirdPaletteStyle.QUETZAL -> "Quetzal Adorable de Plumas Esmeralda.png"
        BirdPaletteStyle.TANGARA -> "Tángara del paraíso sobre una rama.png"
        BirdPaletteStyle.TUCAN -> "Tucán colorido de estilo mascotín.png"
    }
    return "paletas_aves/iconos/$file"
}

@Composable
private fun RecordMenuV19(
    records: List<SavedRecord>,
    activeId: String?,
    onNew: (PatientProfile) -> Unit,
    onLoad: (SavedRecord) -> Unit,
    onDelete: (String) -> Unit,
    onExport: (String) -> String?,
    onImport: (String) -> SavedRecord?,
    onQuickTools: () -> Unit,
    onGuide: () -> Unit
) {
    val context=LocalContext.current
    var exportPayload by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf("") }
    val exportLauncher=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if(uri!=null) runCatching {
            context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(exportPayload.orEmpty()) }
        }.onSuccess { status="Respaldo exportado en el archivo seleccionado." }.onFailure { status="No se pudo exportar el respaldo." }
        exportPayload=null
    }
    val importLauncher=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if(uri!=null) runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
        }.mapCatching { raw -> onImport(raw) ?: error("Respaldo no compatible") }
         .onSuccess { status="Respaldo restaurado como un expediente nuevo." }
         .onFailure { status="No se pudo restaurar: archivo inválido o incompatible." }
    }
    var mode by rememberSaveable { mutableStateOf("home") }
    var initials by rememberSaveable { mutableStateOf("") }
    var age by rememberSaveable { mutableStateOf("") }
    var sex by rememberSaveable { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<SavedRecord?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("🦷 YSM Expediente", style=MaterialTheme.typography.headlineMedium, fontWeight=FontWeight.Black)
        Text("Simulador didáctico · los datos se conservan localmente para continuar prácticas previas.", style=MaterialTheme.typography.bodyMedium)

        if(mode=="home") {
            Text("Selecciona cómo quieres comenzar.", style=MaterialTheme.typography.titleMedium)
            Card(onClick={mode="new"}, modifier=Modifier.fillMaxWidth(), colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(22.dp), verticalArrangement=Arrangement.spacedBy(5.dp)) {
                    Text("✨ NUEVO EXPEDIENTE", style=MaterialTheme.typography.titleLarge, fontWeight=FontWeight.Black)
                    Text("Inicia una práctica nueva.")
                }
            }
            Card(onClick={mode="load"}, modifier=Modifier.fillMaxWidth(), colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.secondaryContainer)) {
                Column(Modifier.padding(22.dp), verticalArrangement=Arrangement.spacedBy(5.dp)) {
                    Text("📚 CARGAR EXPEDIENTE", style=MaterialTheme.typography.titleLarge, fontWeight=FontWeight.Black)
                    Text("Consulta y continúa una práctica guardada anteriormente.")
                }
            }
            Card(onClick=onQuickTools, modifier=Modifier.fillMaxWidth(), colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.tertiaryContainer)) {
                Column(Modifier.padding(22.dp), verticalArrangement=Arrangement.spacedBy(5.dp)) {
                    Text("🧰 HERRAMIENTAS CLÍNICAS", style=MaterialTheme.typography.titleLarge, fontWeight=FontWeight.Black)
                    Text("Usa calculadoras, índices y herramientas clínicas sin crear un expediente.")
                }
            }
            Card(onClick=onGuide, modifier=Modifier.fillMaxWidth(), colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.secondaryContainer)) {
                Column(Modifier.padding(22.dp), verticalArrangement=Arrangement.spacedBy(5.dp)) {
                    Text("📖 GUÍA PARA LLENAR EL EXPEDIENTE", style=MaterialTheme.typography.titleLarge, fontWeight=FontWeight.Black)
                    Text("Aprende todos los apartados, qué se registra, por qué y qué debes considerar, sin crear ni guardar un expediente.")
                }
            }
            Card(onClick={mode="backup"}, modifier=Modifier.fillMaxWidth()) {
                Column(Modifier.padding(22.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
                    Text("💾 EXPORTAR / RESTAURAR",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Black)
                    Text("Crea o abre un respaldo local. La app no lo envía a internet.")
                }
            }
            NoticeCard("Uso exclusivamente didáctico. Esta función organiza ejercicios y permite consultar datos de prácticas previas; no sustituye un expediente clínico institucional.")
        }

        if(mode=="backup") {
            OutlinedButton(onClick={mode="home"}) { Text("‹ Volver") }
            Text("💾 Respaldo local",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Black)
            NoticeCard("Privacidad: el archivo puede contener información clínica del expediente. Guárdalo sólo en una ubicación segura y compártelo únicamente cuando corresponda. La exportación y restauración funcionan sin internet.")
            Text("Exportar un expediente",fontWeight=FontWeight.Bold)
            if(records.isEmpty()) Text("No hay expedientes para exportar.") else records.forEach { record ->
                OutlinedButton(onClick={
                    val raw: String? = runCatching { onExport(record.id) }.getOrElse { error ->
                        status = error.message ?: "No se pudo preparar el respaldo."
                        null
                    }
                    if(raw!=null){
                        exportPayload=raw
                        val label=record.session.profile.patientInitials.ifBlank { "respaldo" }
                        exportLauncher.launch("expediente-"+label+".json")
                    } else if(status.isBlank()) {
                        status="No se pudo preparar el respaldo."
                    }
                },modifier=Modifier.fillMaxWidth()){Text("💾 "+record.session.profile.patientInitials.ifBlank { record.title })}
            }
            Button(onClick={importLauncher.launch(arrayOf("application/json","text/plain"))},modifier=Modifier.fillMaxWidth()){Text("📂 Restaurar desde archivo")}
            Text("Al restaurar se crea un expediente nuevo para evitar sobrescribir accidentalmente uno existente.",style=MaterialTheme.typography.bodySmall)
            if(status.isNotBlank()) Text(status,fontWeight=FontWeight.Bold)
        }

        if(mode=="new") {
            OutlinedButton(onClick={mode="home"}) { Text("‹ Volver") }
            Text("✨ Nuevo expediente didáctico", style=MaterialTheme.typography.titleLarge, fontWeight=FontWeight.Black)
            Text("Identifica la práctica sin registrar el nombre completo de una persona.")
            OutlinedTextField(initials,{initials=it.uppercase().filter{ch->ch.isLetter()}.take(5)},label={Text("Iniciales")},singleLine=true,modifier=Modifier.fillMaxWidth())
            OutlinedTextField(age,{age=it.filter(Char::isDigit).take(3)},label={Text("Edad")},singleLine=true,modifier=Modifier.fillMaxWidth())
            Text("Sexo", fontWeight=FontWeight.Bold)
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val compactSex = maxWidth < 520.dp || LocalDensity.current.fontScale >= 1.20f
                if (compactSex) {
                    Column(Modifier.fillMaxWidth(), verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        listOf("Femenino","Masculino","Otro / no especificado").forEach { option ->
                            FilterChip(selected=sex==option,onClick={sex=option},label={Text(option)},modifier=Modifier.fillMaxWidth())
                        }
                    }
                } else {
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        listOf("Femenino","Masculino","Otro / no especificado").forEach { option ->
                            FilterChip(selected=sex==option,onClick={sex=option},label={Text(option)},modifier=Modifier.weight(1f))
                        }
                    }
                }
            }
            val valid=initials.isNotBlank() && age.toIntOrNull() in 0..120 && sex.isNotBlank()
            Button(onClick={onNew(PatientProfile(patientInitials=initials,age=age,sex=sex))},enabled=valid,modifier=Modifier.fillMaxWidth()) {
                Text("Crear y abrir expediente")
            }
            if(!valid) Text("Completa iniciales, una edad válida y sexo para comenzar.",style=MaterialTheme.typography.bodySmall)
        }

        if(mode=="load") {
            OutlinedButton(onClick={mode="home"}) { Text("‹ Volver") }
            Text("📚 Expedientes guardados", style=MaterialTheme.typography.titleLarge, fontWeight=FontWeight.Black)
            OutlinedTextField(
                value=searchQuery,
                onValueChange={searchQuery=it},
                label={Text("Buscar expediente")},
                placeholder={Text("Iniciales, ejercicio, fecha, motivo o identificador local")},
                singleLine=true,
                modifier=Modifier.fillMaxWidth()
            )
            if(searchQuery.isNotBlank()) {
                OutlinedButton(onClick={searchQuery=""},modifier=Modifier.fillMaxWidth()){Text("Limpiar búsqueda")}
            }
            val normalizedSearch=searchQuery.trim().lowercase(java.util.Locale.getDefault())
            val filteredRecords=records.filter { record ->
                if(normalizedSearch.isBlank()) true else {
                    val p=record.session.profile
                    val date=java.text.SimpleDateFormat("dd/MM/yyyy HH:mm",java.util.Locale.getDefault()).format(java.util.Date(record.updatedAt))
                    listOf(record.id,record.title,p.patientInitials,p.exerciseName,p.reasonForVisit,date).any {
                        it.trim().lowercase(java.util.Locale.getDefault()).contains(normalizedSearch)
                    }
                }
            }
            if(records.isEmpty()) {
                Card(Modifier.fillMaxWidth()) { Text("Todavía no hay prácticas guardadas.", Modifier.padding(18.dp)) }
            } else if(filteredRecords.isEmpty()) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        Text("No se encontraron expedientes",fontWeight=FontWeight.Black)
                        Text("Prueba con iniciales, nombre de ejercicio, fecha, motivo de consulta o identificador local.")
                    }
                }
            } else {
                Text(filteredRecords.size.toString()+" expediente(s) encontrado(s)",style=MaterialTheme.typography.bodySmall,fontWeight=FontWeight.Bold)
                filteredRecords.forEach { record ->
                    Card(onClick={onLoad(record)}, modifier=Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement=Arrangement.spacedBy(6.dp)) {
                            val p=record.session.profile
                            Text((if(record.id==activeId)"▶ " else "")+(p.patientInitials.ifBlank{record.title}),fontWeight=FontWeight.Black,style=MaterialTheme.typography.titleMedium)
                            Text("Edad: "+p.age.ifBlank{"—"}+" · Sexo: "+p.sex.ifBlank{"—"})
                            val date=remember(record.updatedAt){java.text.SimpleDateFormat("dd/MM/yyyy · HH:mm",java.util.Locale.getDefault()).format(java.util.Date(record.updatedAt))}
                            Text("Última consulta: $date", style=MaterialTheme.typography.bodySmall)
                            if(p.exerciseName.isNotBlank()) Text("Ejercicio: "+p.exerciseName,style=MaterialTheme.typography.bodySmall)
                            if(p.reasonForVisit.isNotBlank()) Text("Motivo: "+p.reasonForVisit,style=MaterialTheme.typography.bodySmall)
                            Text("ID local: "+record.id.take(12)+"…",style=MaterialTheme.typography.bodySmall)
                            OutlinedButton(onClick={deleteTarget=record}) { Text("Eliminar práctica") }
                        }
                    }
                }
            }
            NoticeCard("Los ejercicios se guardan únicamente en este dispositivo para poder consultarlos y continuarlos después.")
        }
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest={deleteTarget=null},
            title={Text("¿Eliminar esta práctica?")},
            text={Text("Se eliminará del dispositivo y no podrá recuperarse.")},
            confirmButton={Button(onClick={onDelete(target.id);deleteTarget=null}){Text("Eliminar")}},
            dismissButton={OutlinedButton(onClick={deleteTarget=null}){Text("Cancelar")}}
        )
    }
}
