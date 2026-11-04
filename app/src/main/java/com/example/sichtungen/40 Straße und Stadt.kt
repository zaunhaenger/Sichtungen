@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.sichtungen

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import com.example.sichtungen.DataClass.Bikes
import com.example.sichtungen.DataClass.Busse
import com.example.sichtungen.DataClass.Kleintransporter
import com.example.sichtungen.DataClass.Motorrad
import com.example.sichtungen.DataClass.Stadtverkehr
import com.example.sichtungen.DataClass.Strasse
import com.example.sichtungen.kuerzel.unnummern
import com.example.sichtungen.ui.theme.Amber
import com.example.sichtungen.ui.theme.ColorPalettePicker
import com.example.sichtungen.ui.theme.Green
import com.example.sichtungen.ui.theme.OliveDarker
import com.example.sichtungen.ui.theme.Olive
import com.example.sichtungen.ui.theme.OliveDark
import com.example.sichtungen.ui.theme.OliveLight
import com.example.sichtungen.ui.theme.Orange
import com.example.sichtungen.ui.theme.OrangeDarker
import com.example.sichtungen.ui.theme.Sand
import com.example.sichtungen.ui.theme.SandDark
import com.example.sichtungen.ui.theme.Violet
import com.example.sichtungen.ui.theme.White
import com.example.sichtungen.ui.theme.Yellow
import com.example.sichtungen.utils.BilderPicker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.collections.joinToString
import kotlin.math.roundToInt

data class SPNVEintrag(
    var fahrzeugnummer: String = "",
    var eigenname: String = "",
    var lackierung: String = ""
)

@Composable
fun StadtverkehrForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "spnv_${System.currentTimeMillis()}.jpg")
    }

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var zweirichtung by rememberSaveable { mutableStateOf(false) }
    var traktion by rememberSaveable { mutableStateOf(false) }
    var fahrwerk by rememberSaveable { mutableStateOf(false) }
    var doppeldecker by rememberSaveable { mutableStateOf(false) }
    var gespann by rememberSaveable { mutableStateOf(false) }
    var blinklicht by rememberSaveable { mutableStateOf(false) }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var modell by rememberSaveable { mutableStateOf("") }
    var liniennummer by rememberSaveable { mutableStateOf("") }
    var zielanzeiger by rememberSaveable { mutableStateOf("") }
    var einsatz by rememberSaveable { mutableStateOf("") }
    var fracht by rememberSaveable { mutableStateOf("") }
    var von by rememberSaveable { mutableStateOf("") }
    var nach by rememberSaveable { mutableStateOf("") }
    var kursnummer by rememberSaveable { mutableStateOf("") }
    var betreiber by rememberSaveable { mutableStateOf("") }
    var verbund by rememberSaveable { mutableStateOf("") }
    var stromsystem by rememberSaveable { mutableStateOf("") }
    var spurweite by rememberSaveable { mutableStateOf("") }
    var land by rememberSaveable {
        mutableStateOf(
            context.getSharedPreferences(
                "Einstellungen",
                Context.MODE_PRIVATE
            ).getString("standard_land", "") ?: ""
        )
    }
    var ort by rememberSaveable { mutableStateOf("") }
    var position by rememberSaveable { mutableStateOf("") }
    var gleis by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("") }
    var zustand by rememberSaveable { mutableStateOf("") }
    var bild by rememberSaveable { mutableStateOf(listOf<String>()) }
    var link by rememberSaveable { mutableStateOf("") }
    var vermerk by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf("#") }
    var quelle by rememberSaveable { mutableStateOf("") }
    var exfahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var exbetreiber by rememberSaveable { mutableStateOf("") }
    var unfertig by rememberSaveable { mutableStateOf(false) }
    var fremdeintrag by rememberSaveable { mutableStateOf(false) }
    var datetime by rememberSaveable { mutableStateOf(getCurrentDateTime()) }
    var mitgefahren by rememberSaveable { mutableStateOf(false) }
    var sitzplatz by rememberSaveable { mutableStateOf("") }
    var ohr by rememberSaveable { mutableStateOf(false) }
    var favorit by rememberSaveable { mutableStateOf(false) }

    var fahrzeuge by rememberSaveable(
        stateSaver = listSaver(
            save = { list -> list.map { listOf(it.fahrzeugnummer, it.eigenname, it.lackierung) } },
            restore = { restored ->
                restored.map {
                    SPNVEintrag(
                        fahrzeugnummer = it.getOrNull(0).orEmpty(),
                        eigenname = it.getOrNull(1).orEmpty(),
                        lackierung = it.getOrNull(2).orEmpty()
                    )
                }.toMutableList()
            }
        )
    ) { mutableStateOf(mutableListOf(SPNVEintrag())) }

    val liniennummerFromMenu = //Übernahme aus Durchgestrichene Linien
        navController.previousBackStackEntry
            ?.savedStateHandle
            ?.get<String>("liniennummer")

    LaunchedEffect(liniennummerFromMenu) {
        liniennummerFromMenu?.let {
            liniennummer = it
            navController.previousBackStackEntry
                ?.savedStateHandle
                ?.remove<String>("liniennummer")
        }
    }

    var hasUnsavedChanges by rememberSaveable { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var eintrag by remember { mutableStateOf<Stadtverkehr?>(null) }
    val isEdit = id != null

    val spurweitenMap = listOf(
        "Unbekannt",                     // links
        "Einschienenbahn",
        "Schmalspur (allg.)",
        "600 mm - Schmalspur",
        "750 mm - Dreiviertelmeterspur",
        "760 mm - Schmalspur",
        "800 mm - Schmalspur",
        "900 mm - Schmalspur",
        "914 mm - Schmalspur",
        "1000 mm - Meterspur",
        "1067 mm - Kapspur",
        "1100 mm - Schmalspur",
        "1372 mm - Schmalspur",
        "1435 mm - Normalspur",
        "1450 mm - Breitspur",
        "1458 mm - Breitspur",
        "1588/81 mm - Breitspur",
        "Breitspur (allg.)",
        "Sonstige"                        // rechts
    )

    var spurweiteIndex by rememberSaveable { mutableIntStateOf(13) } //Normalspur als Standard
    var vorherigeSpurweiteIndex by rememberSaveable { mutableIntStateOf(13) }

    val einschienenbahnGattungen = setOf(
        "Monorail",
        "Hängebahn",
        "Magnetschwebebahn",
        "Schwebefähre"
    )

    val einschienenbahnIndex = spurweitenMap.indexOf("Einschienenbahn")
    val sonstigeIndex = spurweitenMap.indexOf("Sonstige")

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.stadtverkehrDao().getById(id) }
        }
    }

    LaunchedEffect(spurweiteIndex) {
        spurweite = spurweitenMap[spurweiteIndex]
    }

    LaunchedEffect(gattung) {
        if (gattung in einschienenbahnGattungen) {
            fahrwerk = false
            spurweiteIndex = einschienenbahnIndex
        }
    }

    LaunchedEffect(eintrag) {
        eintrag?.let {
            gattung = it.gattung
            historisch = it.historisch
            autonom = it.autonom
            experimentell = it.experimentell
            zweirichtung = it.zweirichtung
            traktion = it.traktion
            fahrwerk = it.fahrwerk
            doppeldecker = it.doppeldecker
            gespann = it.gespann
            blinklicht = it.blinklicht
            hersteller = it.hersteller
            modell = it.modell
            liniennummer = it.liniennummer
            zielanzeiger = it.zielanzeiger
            einsatz = it.einsatz
            fracht = it.fracht
            von = it.von
            nach = it.nach
            kursnummer = it.kursnummer
            betreiber = it.betreiber
            verbund = it.verbund
            stromsystem = it.stromsystem
            spurweiteIndex = spurweitenMap.indexOf(it.spurweite).takeIf { it >= 0 } ?: 0
            spurweite = spurweitenMap[spurweiteIndex]
            land = it.land
            ort = it.ort
            position = it.position
            gleis = it.gleis
            status = it.status
            zustand = it.zustand
            link = it.link
            vermerk = it.vermerk
            quelle = it.quelle
            exfahrzeugnummer = it.exfahrzeugnummer
            exbetreiber = it.exbetreiber
            unfertig = it.unfertig
            fremdeintrag = it.fremdeintrag
            datetime = it.datetime
            mitgefahren = it.mitgefahren
            sitzplatz = it.sitzplatz
            favorit = it.favorit
            bild = it.bild
            tags = it.tags

            // tags in die Liste aufsplitten
            tagList = it.tags.split(" ")
                .map { t -> t.removePrefix("#") }
                .filter { it.isNotBlank() }

            val nummern = it.fahrzeugnummern.split(Regex(",\\s*")).map { s -> s.trim() }
            val namen = it.eigenname.split(Regex(",\\s*")).map { s -> s.trim() }
            val lacks = it.lackierung.split(Regex(",\\s*")).map { s -> s.trim() }

            // max ermitteln und positionell zuordnen
            val max = maxOf(nummern.size, namen.size, lacks.size)
            fahrzeuge = (0 until max).map { i ->
                SPNVEintrag(
                    fahrzeugnummer = nummern.getOrNull(i).orEmpty(),
                    eigenname = namen.getOrNull(i).orEmpty(),
                    lackierung = lacks.getOrNull(i).orEmpty()
                )
            }.toMutableList()
        }
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (id == null) "Städtischer SPNV" else "Bearbeiten: Städtischer SPNV",
                        color = Color.Black
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Zurück",
                            tint = Color.Black
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Sand
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            Text(
                "Straßenbahn, Monorail, Cargotram",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
            )

            Spacer(modifier = Modifier.height(8.dp))

            var offset by rememberSaveable { mutableIntStateOf(0) }
            var currentStadtverkehr by remember { mutableStateOf<Stadtverkehr?>(null) }

            LaunchedEffect(offset) {
                currentStadtverkehr = withContext(Dispatchers.IO) {
                    db.stadtverkehrDao().getPaged(1, offset).firstOrNull()
                }
            }

            if (id == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(offset) {
                            detectHorizontalDragGestures { change, dragAmount ->
                                change.consume()
                                val threshold = 20f
                                if (dragAmount > threshold) { // rechts -> älter
                                    offset++
                                } else if (dragAmount < -threshold && offset > 0) { // links -> neuer
                                    offset--
                                }
                            }
                        }
                ) {
                    Button(
                        onClick = {
                            currentStadtverkehr?.let {
                                gattung = it.gattung
                                autonom = it.autonom
                                zweirichtung = it.zweirichtung
                                traktion = it.traktion
                                fahrwerk = it.fahrwerk
                                doppeldecker = it.doppeldecker
                                gespann = it.gespann
                                blinklicht = it.blinklicht
                                hersteller = it.hersteller
                                modell = it.modell
                                liniennummer = it.liniennummer
                                betreiber = it.betreiber
                                einsatz = it.einsatz
                                verbund = it.verbund
                                stromsystem = it.stromsystem
                                spurweiteIndex =
                                    spurweitenMap.indexOf(it.spurweite).takeIf { it >= 0 } ?: 0
                                spurweite = spurweitenMap[spurweiteIndex]
                                land = it.land
                                ort = it.ort
                                position = it.position
                                gleis = it.gleis
                                status = it.status
                                zustand = it.zustand
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Sand,
                        ),
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                if (currentStadtverkehr == null) {
                                    append("Keine Vorlage vorhanden")
                                } else {
                                    when {
                                        !currentStadtverkehr!!.hersteller.isNullOrBlank() && !currentStadtverkehr!!.modell.isNullOrBlank() ->
                                            append("${currentStadtverkehr!!.hersteller} ${currentStadtverkehr!!.modell}")

                                        !currentStadtverkehr!!.hersteller.isNullOrBlank() ->
                                            append(currentStadtverkehr!!.hersteller)

                                        !currentStadtverkehr!!.modell.isNullOrBlank() ->
                                            append(currentStadtverkehr!!.modell)

                                        !currentStadtverkehr!!.gattung.isNullOrBlank() ->
                                            append(currentStadtverkehr!!.gattung)

                                        else ->
                                            append("Keine Vorlage vorhanden")
                                    }

                                    append(", ")

                                    when {
                                        !currentStadtverkehr!!.position.isNullOrBlank() ->
                                            append(currentStadtverkehr!!.position)

                                        !currentStadtverkehr!!.ort.isNullOrBlank() ->
                                            append(currentStadtverkehr!!.ort)

                                        !currentStadtverkehr!!.status.isNullOrBlank() ->
                                            append(currentStadtverkehr!!.status)
                                    }
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val gattungen = listOf(
                GattungsEintrag.TextEintrag("Bahn (allg.)"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Stadt- und Straßenbahnen"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Straßenbahn"),
                GattungsEintrag.TextEintrag("Stadtbahn"),
                GattungsEintrag.TextEintrag("U-Bahn"),
                GattungsEintrag.TextEintrag("TramTrain"),
                GattungsEintrag.TextEintrag("Monorail"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Arbeitsfahrzeuge"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Arbeitswagen"),
                GattungsEintrag.TextEintrag("Schleifwagen"),
                GattungsEintrag.TextEintrag("Güterstraßenbahn"),
                GattungsEintrag.TextEintrag("Turmlore"),
                GattungsEintrag.TextEintrag("Lore"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonderformen"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Standseilbahn"),
                GattungsEintrag.TextEintrag("Leitschienenbahn"),
                GattungsEintrag.TextEintrag("Translohr"),
                GattungsEintrag.TextEintrag("Hängebahn"),
                GattungsEintrag.TextEintrag("Magnetschwebebahn"),
                GattungsEintrag.TextEintrag("Schwebefähre"),
                GattungsEintrag.TextEintrag("Kabelstraßenbahn"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonstige"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Beiwagen (solo)"),
                GattungsEintrag.TextEintrag("Pferdebahn"),
                GattungsEintrag.TextEintrag("Sonstiges"),
            )

            var gattungExpanded by remember { mutableStateOf(false) }
            var expanded by remember { mutableStateOf(false) }
            var richtungManuell by remember { mutableStateOf(false) }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = Sand)
            Spacer(modifier = Modifier.height(8.dp))
            BilderPicker(
                bild = bild,
                onBildHinzufuegen =
                    { pfad ->
                        bild = bild + pfad
                        hasUnsavedChanges = true
                    },
                onBildEntfernen = { pfad ->
                    bild = bild - pfad
                    hasUnsavedChanges = true
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = Sand)
            Spacer(modifier = Modifier.height(8.dp))

            ExposedDropdownMenuBox(
                expanded = gattungExpanded,
                onExpandedChange = { gattungExpanded = !gattungExpanded }
            ) {
                OutlinedTextField(
                    value = gattung,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Gattung") },
                    trailingIcon = {
                        CompositionLocalProvider(
                            LocalContentColor provides Color.Gray
                        ) {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        }
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    textStyle = LocalTextStyle.current.copy(color = Color.White),
                    colors = StandardTextFieldColors
                )

                ExposedDropdownMenu(
                    expanded = gattungExpanded,
                    onDismissRequest = { gattungExpanded = false }
                ) {
                    gattungen.forEach { eintrag ->
                        when (eintrag) {
                            is GattungsEintrag.TextEintrag -> DropdownMenuItem(
                                text = { Text(eintrag.text) },
                                onClick = {
                                    gattung = eintrag.text

                                    hasUnsavedChanges = true
                                    gattungExpanded = false
                                }
                            )

                            is GattungsEintrag.HeaderEintrag -> Text(
                                text = eintrag.title,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(
                                    start = 12.dp,
                                    top = 8.dp,
                                    bottom = 4.dp
                                ),
                                color = Sand
                            )

                            is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                thickness = 2.dp,
                                color = Sand
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(8.dp)
            ) {
                FilterTag(
                    label = "🤖 Autonom",
                    selected = autonom,
                    onClick = { autonom = !autonom },
                    selectedColor = Sand,
                    selectedTextColor = Color.Black
                )

                FilterTag(
                    label = "🎩 Historisch",
                    selected = historisch,
                    onClick = { historisch = !historisch },
                    selectedColor = Sand,
                    selectedTextColor = Color.Black
                )

                FilterTag(
                    label = "📐 Prototyp",
                    selected = experimentell,
                    onClick = { experimentell = !experimentell },
                    selectedColor = Sand,
                    selectedTextColor = Color.Black
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(8.dp)
            ) {
                FilterTag(
                    label = "Zweirichtungszug",
                    selected = zweirichtung,
                    onClick = { zweirichtung = !zweirichtung },
                    selectedColor = Sand,
                    selectedTextColor = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = hersteller,
                    onValueChange = {
                        hersteller = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Hersteller") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = modell,
                    onValueChange = {
                        modell = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Modell") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val nichtLeereNummern = remember(fahrzeuge) {
                fahrzeuge.map { it.fahrzeugnummer }
                    .filter { it.isNotBlank() }
                    .filter { nummer ->
                        // Nummer ausschließen, wenn ? enthalten oder mehr als 2 X/x
                        val xCount = nummer.count { c -> c.equals('X', ignoreCase = true) }
                        !nummer.contains('?') && xCount <= 2
                    }
            }

            val duplikate = remember(nichtLeereNummern) {
                nichtLeereNummern.groupingBy { it }.eachCount().any { it.value > 1 }
            }

            val unterschiedlichLang = remember(nichtLeereNummern) {
                nichtLeereNummern.map { it.length }.distinct().size > 1
            }

            val tippfehler = remember(nichtLeereNummern) {
                val nurZiffernCount = nichtLeereNummern.count { it.all { c -> c.isDigit() } }
                val nurBuchstabenCount = nichtLeereNummern.count { it.all { c -> c.isLetter() } }
                nurZiffernCount > 0 &&
                        nichtLeereNummern.any { nummer -> nummer.any { !it.isDigit() } } &&
                        nurBuchstabenCount != nichtLeereNummern.size
            }

            Column {
                // ---- Warnungen über den Feldern mit leicht grauem Hintergrund ----
                if (duplikate || unterschiedlichLang || tippfehler) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Gray)
                            .padding(8.dp)
                    ) {
                        if (duplikate) {
                            Text(
                                text = "Hinweis: Duplikate gefunden",
                                color = Violet,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (unterschiedlichLang) {
                            Text(
                                text = "Hinweis: Nummern sind unterschiedlich lang",
                                color = Violet,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (tippfehler) {
                            Text(
                                text = "Hinweis: Mögliche Tippfehler in den Nummern",
                                color = Violet,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                val focusRequesters = remember(fahrzeuge.size) {
                    List(fahrzeuge.size) { FocusRequester() }
                }

                var focusNeuesFahrzeug by remember { mutableIntStateOf(-1) }

// ---- Dynamisch wachsende Fahrzeugnummern- und Eigennamen-Felder ----
                Column {
                    fahrzeuge.forEachIndexed { index, fahrzeug ->

                        LaunchedEffect(focusNeuesFahrzeug) {
                            if (focusNeuesFahrzeug == index) {
                                focusRequesters[index].requestFocus()
                                focusNeuesFahrzeug = -1
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(2.dp, Sand, RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomTextField(
                                    value = fahrzeug.fahrzeugnummer,
                                    onValueChange = { newValue ->
                                        fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                            list[index] =
                                                list[index].copy(fahrzeugnummer = newValue)
                                        }
                                        hasUnsavedChanges = true
                                    },
                                    label = { Text("${index + 1}. Fahrzeugnummer") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .focusRequester(focusRequesters[index])
                                )

                                CustomTextField(
                                    value = fahrzeug.eigenname,
                                    onValueChange = { newValue ->
                                        fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                            list[index] = list[index].copy(eigenname = newValue)
                                            if (index == list.lastIndex && newValue.isNotBlank()) list.add(
                                                SPNVEintrag()
                                            )
                                        }
                                        hasUnsavedChanges = true
                                    },
                                    label = { Text("\uD83D\uDD20 Eigenname") },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                CustomTextField(
                                    value = fahrzeug.lackierung,
                                    onValueChange = { newValue ->
                                        fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                            list[index] = list[index].copy(lackierung = newValue)
                                        }
                                        hasUnsavedChanges = true
                                    },
                                    label = { Text("💅 Lackierung/Werbung") },
                                    modifier = Modifier.weight(1f)
                                )

                                IconButton(
                                    onClick = {
                                        if (fahrzeuge.size > 1) {
                                            fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                                list.removeAt(index)
                                            }
                                            hasUnsavedChanges = true
                                        }
                                    },
                                    enabled = fahrzeuge.size > 1
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = "Fahrzeug entfernen",
                                        tint = if (fahrzeuge.size > 1) Color.White else Color.Gray
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        if (fahrzeuge.size < 8) {
                                            val neuerIndex = fahrzeuge.size

                                            fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                                list.add(SPNVEintrag())
                                            }

                                            focusNeuesFahrzeug = neuerIndex
                                            hasUnsavedChanges = true
                                        }
                                    },
                                    enabled = fahrzeuge.size < 12
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Fahrzeug hinzufügen",
                                        tint = if (fahrzeuge.size < 8) Color.White else Color.Gray
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (fahrzeuge.size > 1) {
                FilterTag(
                    label = "Gespann mit Beiwagen",
                    selected = gespann,
                    onClick = { gespann = !gespann },
                    selectedColor = Sand,
                    selectedTextColor = Color.Black
                )

                Spacer(modifier = Modifier.height(4.dp))
            }

            LaunchedEffect(fahrzeuge.size) {
                if (fahrzeuge.size <= 1) {
                    gespann = false
                }
            }

            Spacer(modifier = Modifier.width(8.dp))


            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = liniennummer,
                    onValueChange = { liniennummer = it; hasUnsavedChanges = true },
                    label = { Text("Linie") },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Amber.copy(alpha = 0.02f),
                        unfocusedContainerColor = Amber.copy(alpha = 0.02f),
                        focusedBorderColor = Amber,
                        unfocusedBorderColor = Amber.copy(alpha = 0.5f),
                        focusedTextColor = Amber,
                        unfocusedTextColor = Amber,
                        cursorColor = Amber,
                        focusedLabelColor = Amber,
                        unfocusedLabelColor = Amber.copy(alpha = 0.5f)
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = zielanzeiger,
                    onValueChange = { text ->
                        zielanzeiger = text

                        if (!richtungManuell) {
                            val hatUnerlaubteSonderzeichen =
                                Regex("[^\\p{L}\\p{N}\\s.()/\\-]").containsMatchIn(text)

                            val istIgnoriert =
                                zaIgnore.any { it.equals(text, ignoreCase = true) }

                            val enthaelt =
                                Regex(
                                    "\\b(endet|SEV|Schienenersatzverkehr|Ersatzverkehr|Replacement|Shuttle|Sonderzug|Reinigung)\\b",
                                    RegexOption.IGNORE_CASE
                                ).containsMatchIn(text)

                            if (!hatUnerlaubteSonderzeichen && !istIgnoriert && !enthaelt) {
                                nach = text
                            } else {
                                nach = ""
                            }
                        }
                        hasUnsavedChanges = true
                    },
                    label = { Text("Zielanzeiger") },
                    modifier = Modifier.weight(2f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Amber.copy(alpha = 0.02f),
                        unfocusedContainerColor = Amber.copy(alpha = 0.02f),
                        focusedBorderColor = Amber,
                        unfocusedBorderColor = Amber.copy(alpha = 0.5f),
                        focusedTextColor = Amber,
                        unfocusedTextColor = Amber,
                        cursorColor = Amber,
                        focusedLabelColor = Amber,
                        unfocusedLabelColor = Amber.copy(alpha = 0.5f)
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = kursnummer,
                    onValueChange = {
                        kursnummer = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Kurs") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            val einsatzOptionen = listOf(
                "Liniennahverkehr",
                "Touristikverkehr",
                "Shuttleverkehr",
                "Peoplemover",
                "Warenverkehr",
                "Arbeitsverkehr",
                "Fahrschule",
                "Ausstellungsstück",
                "Testbetrieb",
                "Kein Betrieb vorgesehen",
                "Sonstiges",
                "Unbekannt"
            )

            EinheitlichesDropdown(
                label = "Einsatzzweck",
                options = einsatzOptionen,
                selectedOption = einsatz,
                onOptionSelected = {
                    einsatz = it
                    hasUnsavedChanges = true
                }
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = betreiber,
                    onValueChange = {
                        betreiber = it
                        hasUnsavedChanges = true
                    },
                    label = {
                        Text("Betreiber/Marke")
                    },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = verbund,
                    onValueChange = {
                        verbund = it
                        hasUnsavedChanges = true
                    },
                    label = {
                        Text("Verbund")
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val stromsystemOptionen = listOf(
                "Diesel",
                "Oberleitung",
                "Stromschiene",
                "Batterie",
                "Wasserstoff",
                "Dampfkraft",
                "Muskelkraft",
                "Sonstige",
                "Kein eigenes Antriebssystem",
                "Unbekannt"
            )

            EinheitlichesDropdown(
                label = "Antriebsart",
                options = stromsystemOptionen,
                selectedOption = stromsystem,
                onOptionSelected = { stromsystem = it }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Spurweite: ${spurweitenMap[spurweiteIndex]}")

                Slider(
                    value = spurweiteIndex.toFloat(),
                    onValueChange = { index ->
                        if (!fahrwerk) {
                            spurweiteIndex = index.roundToInt()
                            hasUnsavedChanges = true
                        }
                    },
                    enabled = !fahrwerk && gattung !in einschienenbahnGattungen,
                    valueRange = 0f..(spurweitenMap.size - 1).toFloat(),
                    steps = spurweitenMap.size - 2,
                    colors = SliderDefaults.colors(
                        thumbColor = Sand,
                        activeTrackColor = Sand,
                        disabledThumbColor = Sand,
                        disabledActiveTrackColor = Sand,
                        disabledInactiveTrackColor = Sand.copy(alpha = 0.5f)
                    )
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (gattung !in einschienenbahnGattungen) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(8.dp)
                ) {
                    FilterTag(
                        label = "🛞 Luftbereifung",
                        selected = fahrwerk,
                        onClick = {
                            fahrwerk = !fahrwerk

                            if (fahrwerk) {
                                traktion = false

                                if (spurweiteIndex != sonstigeIndex) {
                                    vorherigeSpurweiteIndex = spurweiteIndex
                                }

                                spurweiteIndex = sonstigeIndex
                            } else {
                                spurweiteIndex = vorherigeSpurweiteIndex
                            }

                            hasUnsavedChanges = true
                        },
                        selectedColor = Sand,
                        selectedTextColor = Color.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = Sand)
            Spacer(modifier = Modifier.height(2.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = von,
                    onValueChange = {
                        von = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Fahrt von") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = nach,
                    onValueChange = { text ->
                        // Wenn das Feld noch nicht manuell editiert wurde, den alten Text komplett ersetzen
                        if (!richtungManuell) {
                            nach = text.lastOrNull()?.toString() ?: ""
                            richtungManuell = true
                        } else {
                            nach = text
                        }
                    },
                    label = { Text("Fahrt nach") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(
                value = land,
                onValueChange = {
                    land = it
                    hasUnsavedChanges = true
                },
                label = { Text("\uD83C\uDF0F Land") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = ort,
                    onValueChange = {
                        ort = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDDFA Ort") },
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                HaltMitPlusCode(
                    position = position,
                    onPositionChange = { position = it },
                    isEdit = isEdit,
                    gpsIconAnzeigen = gpsIconAnzeigen.value,
                    label = "\uD83D\uDCCD Position",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(gleis, {
                gleis = it
                hasUnsavedChanges = true
            }, { Text("\uD83D\uDEE4 Befahrenes Gleis") })

            Spacer(modifier = Modifier.height(8.dp))

            val statusOptionen = listOf(
                "Fährt",
                "Steht (aktiv)",
                "Fahrgastwechsel",
                "Im Arbeitseinsatz",
                "In Bereitschaft",
                "Wird geladen",
                "Inaktiv",
                "Wird gewaschen/gereinigt",
                "Abgestellt",
                "Ausgemustert",
                "Verunfallt",
                "Wird evakuiert",
                "Werkstattaufenthalt",
                "Entgleist",
                "Wird transportiert",
                "Sonstiges",
                "Unbekannt"
            )

            val zustandOptionen = listOf(
                "Neuwertig",
                "Normale Nutzung",
                "Beschädigt, fahrfähig",
                "Beschädigt",
                "Brennt",
                "Irreparabel beschädigt",
                "Sonstiges",
                "Unbekannt"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EinheitlichesDropdown(
                    modifier = Modifier.weight(1f),
                    label = "Status",
                    options = statusOptionen,
                    selectedOption = status,
                    onOptionSelected = {
                        status = it
                        hasUnsavedChanges = true
                    }
                )

                EinheitlichesDropdown(
                    modifier = Modifier.weight(1f),
                    label = "Zustand",
                    options = zustandOptionen,
                    selectedOption = zustand,
                    onOptionSelected = {
                        zustand = it
                        hasUnsavedChanges = true
                    }
                )
            }

            if (mitgefahren) {
                Spacer(modifier = Modifier.height(8.dp))

                CustomTextField(
                    value = sitzplatz,
                    onValueChange = {
                        sitzplatz = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDCBA Sitzplatz") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Green,
                        unfocusedBorderColor = Green.copy(alpha = 0.5f),
                        cursorColor = Green,
                        focusedLabelColor = Green,
                        unfocusedLabelColor = Green.copy(alpha = 0.5f),
                        focusedTextColor = White,
                        unfocusedTextColor = White,
                    )
                )
            }

            LaunchedEffect(mitgefahren) {
                if (!mitgefahren && sitzplatz.isNotEmpty()) {
                    sitzplatz = ""
                    hasUnsavedChanges = true
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            VermerkDatumUndOptionen(
                vermerk = vermerk,
                onVermerkChange = { vermerk = it },

                datetime = datetime,
                onDatetimeChange = { datetime = it },

                mitgefahren = mitgefahren,
                onMitgefahrenChange = { mitgefahren = it },

                favorit = favorit,
                onFavoritChange = { favorit = it },

                onMitgefahrenReset = {
                    fremdeintrag = false
                    ohr = false
                },

                weitereFelderImmer = weitereFelderImmer,
                weitereFelder = weitereFelder,
                onWeitereFelderChange = { weitereFelder = it },

                isEdit = isEdit,
                onUnsavedChanges = { hasUnsavedChanges = true }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Aufklappbarer Bereich
            AnimatedVisibility(visible = weitereFelder) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    var currentInput by rememberSaveable { mutableStateOf("") }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        tagList.forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .background(Color.Gray, RoundedCornerShape(8.dp))
                                    .clickable {
                                        tagList = tagList - tag
                                        tags = tagList.joinToString(" ", prefix = "#") { it }
                                        hasUnsavedChanges = true
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(text = "#$tag", color = Color.White)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = currentInput,
                        onValueChange = { input ->
                            currentInput = input.lowercase().filter { it.isLetterOrDigit() }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(color = Color.LightGray),
                        placeholder = { Text("#tags", color = Color.Gray) },
                        colors = StandardTextFieldColors,
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (currentInput.isNotBlank()) {
                                    tagList = tagList + currentInput
                                    currentInput = ""
                                    hasUnsavedChanges = true
                                    tags =
                                        tagList.joinToString(" ", prefix = "#", transform = { it })
                                }
                            }
                        )
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(8.dp)
                    ) {
                        FilterTag(
                            label = "Doppelstock",
                            selected = doppeldecker,
                            onClick = {
                                doppeldecker = !doppeldecker
                                hasUnsavedChanges = true
                            },
                            selectedColor = Sand,
                            selectedTextColor = Color.Black
                        )

                        FilterTag(
                            label = "⚙️ Zahnradantrieb",
                            selected = traktion,
                            onClick = {
                                traktion = !traktion

                                if (traktion) {
                                    fahrwerk = false
                                }

                                hasUnsavedChanges = true
                            },
                            selectedColor = Sand,
                            selectedTextColor = Color.Black
                        )
                    }

                    val blinkTransition = rememberInfiniteTransition(label = "Blinklicht")

                    val blinkColor by blinkTransition.animateColor(
                        initialValue = Orange,
                        targetValue = OrangeDarker,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 800),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "Blinkfarbe"
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(8.dp)
                    ) {
                        FilterTag(
                            label = "🚨 Rundumleuchte aktiv",
                            selected = blinklicht,
                            onClick = { blinklicht = !blinklicht },
                            selectedColor = if (blinklicht) blinkColor else Orange
                        )
                    }

                    CustomTextField(fracht, {
                        fracht = it
                        hasUnsavedChanges = true
                    }, { Text("\uD83D\uDCE6 Fracht") })

                    CustomTextField(
                        value = quelle,
                        onValueChange = {
                            quelle = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("👁 Quellenangabe") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    CustomTextField(link, {
                        link = it
                        hasUnsavedChanges = true
                    }, { Text("🌐 Webseite des Fahrzeugs") })

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CustomTextField(
                            value = exfahrzeugnummer,
                            onValueChange = {
                                exfahrzeugnummer = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("Ex-Fahrzeugnummer") },
                            modifier = Modifier.weight(1f)
                        )

                        CustomTextField(
                            value = exbetreiber,
                            onValueChange = {
                                exbetreiber = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("Ex-Betreiber") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    FremdeintragOhrTags(
                        fremdeintrag = fremdeintrag,
                        onFremdeintragChange = {
                            fremdeintrag = it
                            if (it) mitgefahren = false
                            hasUnsavedChanges = true
                        },
                        ohr = ohr,
                        onOhrChange = {
                            ohr = it
                            if (it) mitgefahren = false
                            hasUnsavedChanges = true
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Speichern-Button links
                fun speichern(unfertigWert: Boolean) {
                    scope.launch(Dispatchers.IO) {
                        val newId = eintrag?.id ?: IdGenerator.generateId(
                            "Städtischer SPNV",
                            db.stadtverkehrDao()
                        )

                        val trimmedFz = fahrzeuge.dropLastWhile {
                            it.fahrzeugnummer.isBlank() &&
                                    it.eigenname.isBlank() &&
                                    it.lackierung.isBlank()
                        }

                        val fahrzeugnummernStr = trimmedFz.joinToString(", ") { it.fahrzeugnummer }
                        val eigennamenStr = trimmedFz.joinToString(", ") { it.eigenname }
                        val lackierungenStr = trimmedFz.joinToString(", ") { it.lackierung }

                        val item = Stadtverkehr(
                            id = newId,
                            gattung = gattung,
                            historisch = historisch,
                            autonom = autonom,
                            traktion = traktion,
                            gespann = gespann,
                            blinklicht = blinklicht,
                            fahrwerk = fahrwerk,
                            doppeldecker = doppeldecker,
                            experimentell = experimentell,
                            zweirichtung = zweirichtung,
                            hersteller = hersteller,
                            modell = modell,
                            fahrzeugnummern = fahrzeugnummernStr,
                            eigenname = eigennamenStr,
                            liniennummer = liniennummer,
                            zielanzeiger = zielanzeiger,
                            einsatz = einsatz,
                            fracht = fracht,
                            von = von,
                            nach = nach,
                            kursnummer = kursnummer,
                            lackierung = lackierungenStr,
                            betreiber = betreiber,
                            verbund = verbund,
                            stromsystem = stromsystem,
                            spurweite = spurweite,
                            land = land,
                            ort = ort,
                            position = position,
                            gleis = gleis,
                            status = status,
                            zustand = zustand,
                            link = link,
                            vermerk = vermerk,
                            tags = tagList.joinToString(" ") { "#$it" },
                            quelle = quelle,
                            exfahrzeugnummer = exfahrzeugnummer,
                            exbetreiber = exbetreiber,
                            unfertig = unfertigWert,
                            fremdeintrag = fremdeintrag,
                            datetime = datetime,
                            mitgefahren = mitgefahren,
                            sitzplatz = sitzplatz,
                            ohr = ohr,
                            favorit = favorit,
                            bild = bild
                        )

                        db.stadtverkehrDao().upsert(item)

                        withContext(Dispatchers.Main) {
                            navController.popBackStack()
                        }
                    }
                }

                SaveSplitButton(
                    isEdit = isEdit,
                    unfertig = unfertig,
                    buttonColor = getSaveButtonColor(
                        mitgefahren = mitgefahren,
                        fremdeintrag = fremdeintrag,
                        defaultColor = Sand
                    ),
                    contentColor = Color.Black,
                    onSave = {
                        speichern(unfertigWert = false)
                    },
                    onSaveUnfinished = {
                        speichern(unfertigWert = true)
                    }
                )
            }
        }
    }

    UnsavedChangesHandler(
        hasUnsavedChanges = hasUnsavedChanges,
        onNavigate = { navController.popBackStack() }
    )
}

@Composable
fun KleintransporterForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "kleintransporter_${System.currentTimeMillis()}.jpg")
    }

    data class KennzeichenEintrag(
        val landkfz: String = "",
        val kennzeichen: String = ""
    )

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var militaer by rememberSaveable { mutableStateOf(false) }
    var blinklicht by rememberSaveable { mutableStateOf(false) }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var modell by rememberSaveable { mutableStateOf("") }
    var rechtslenker by rememberSaveable { mutableStateOf(false) }
    var bauform by rememberSaveable { mutableStateOf("") }
    var einsatz by rememberSaveable { mutableStateOf("") }
    var gespann by rememberSaveable { mutableStateOf(false) }
    var fahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var landkfz by rememberSaveable { mutableStateOf("") }
    var kfz by rememberSaveable { mutableStateOf("") }
    var vin by rememberSaveable { mutableStateOf("") }
    var eigenname by rememberSaveable { mutableStateOf("") }
    var kilometerstand by rememberSaveable { mutableStateOf("") }
    var betreiber by rememberSaveable { mutableStateOf("") }
    var ausruestung by rememberSaveable { mutableStateOf("") }
    var kennzeichnungen by rememberSaveable { mutableStateOf("") }
    var gefahrgut by rememberSaveable { mutableStateOf("") }
    var frachten by remember { mutableStateOf<Set<String>>(emptySet()) }
    var lackierung by rememberSaveable { mutableStateOf("") }
    var von by rememberSaveable { mutableStateOf("") }
    var nach by rememberSaveable { mutableStateOf("") }
    var land by rememberSaveable {
        mutableStateOf(
            context.getSharedPreferences(
                "Einstellungen",
                Context.MODE_PRIVATE
            ).getString("standard_land", "") ?: ""
        )
    }
    var ort by rememberSaveable { mutableStateOf("") }
    var position by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("") }
    var zustand by rememberSaveable { mutableStateOf("") }
    var bild by rememberSaveable { mutableStateOf(listOf<String>()) }
    var link by rememberSaveable { mutableStateOf("") }
    var vermerk by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf("#") }
    var quelle by rememberSaveable { mutableStateOf("") }
    var exfahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var exbetreiber by rememberSaveable { mutableStateOf("") }
    var unfertig by rememberSaveable { mutableStateOf(false) }
    var fremdeintrag by rememberSaveable { mutableStateOf(false) }
    var datetime by rememberSaveable { mutableStateOf(getCurrentDateTime()) }
    var mitgefahren by rememberSaveable { mutableStateOf(false) }
    var ohr by rememberSaveable { mutableStateOf(false) }
    var favorit by rememberSaveable { mutableStateOf(false) }

    var hasUnsavedChanges by rememberSaveable { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var eintrag by remember { mutableStateOf<Kleintransporter?>(null) }
    val isEdit = id != null

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.kleintransporterDao().getById(id) }
        }
    }

    LaunchedEffect(eintrag) {
        eintrag?.let {
            gattung = it.gattung
            autonom = it.autonom
            experimentell = it.experimentell
            historisch = it.historisch
            militaer = it.militaer
            blinklicht = it.blinklicht
            hersteller = it.hersteller
            modell = it.modell
            rechtslenker = it.rechtslenker
            bauform = it.bauform
            einsatz = it.einsatz
            gespann = it.gespann
            fahrzeugnummer = it.fahrzeugnummer
            landkfz = it.landkfz
            kfz = it.kfz
            vin = it.vin
            kilometerstand = it.kilometerstand
            eigenname = it.eigenname
            betreiber = it.betreiber
            ausruestung = it.ausruestung
            kennzeichnungen = it.kennzeichnungen
            frachten = it.fracht
                .split(",")
                .map { s -> s.trim() }
                .filter { s -> s.isNotBlank() }
                .toSet()
            gefahrgut = it.gefahrgut
            lackierung = it.lackierung
            von = it.von
            nach = it.nach
            land = it.land
            ort = it.ort
            position = it.position
            status = it.status
            zustand = it.zustand
            link = it.link
            vermerk = it.vermerk
            quelle = it.quelle
            exfahrzeugnummer = it.exfahrzeugnummer
            exbetreiber = it.exbetreiber
            unfertig = it.unfertig
            fremdeintrag = it.fremdeintrag
            datetime = it.datetime
            mitgefahren = it.mitgefahren
            ohr = it.ohr
            favorit = it.favorit
            bild = it.bild
            tags = it.tags

            // tags in die Liste aufsplitten
            tagList = it.tags.split(" ")
                .map { t -> t.removePrefix("#") }
                .filter { it.isNotBlank() }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (id == null) "Kleintransporter" else "Bearbeiten: Kleintransporter",
                        color = Color.Black
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Zurück",
                            tint = Color.Black
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OliveLight
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            Text(
                "Baustellen, Pakete, California",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
            )

            Spacer(modifier = Modifier.height(8.dp))

            var offset by rememberSaveable { mutableIntStateOf(0) }
            var currentKleintransporter by remember { mutableStateOf<Kleintransporter?>(null) }

            LaunchedEffect(offset) {
                currentKleintransporter = withContext(Dispatchers.IO) {
                    db.kleintransporterDao().getPaged(1, offset).firstOrNull()
                }
            }

            if (id == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(offset) {
                            detectHorizontalDragGestures { change, dragAmount ->
                                change.consume()
                                val threshold = 20f
                                if (dragAmount > threshold) offset++        // rechts -> älter
                                else if (dragAmount < -threshold && offset > 0) offset-- // links -> neuer
                            }
                        }
                ) {
                    Button(
                        onClick = {
                            currentKleintransporter?.let {
                                gattung = it.gattung
                                autonom = it.autonom
                                militaer = it.militaer
                                blinklicht = it.blinklicht
                                hersteller = it.hersteller
                                modell = it.modell
                                rechtslenker = it.rechtslenker
                                bauform = it.bauform
                                einsatz = it.einsatz
                                betreiber = it.betreiber
                                ausruestung = it.ausruestung
                                kennzeichnungen = it.kennzeichnungen
                                gefahrgut = it.gefahrgut
                                land = it.land
                                ort = it.ort
                                position = it.position
                                status = it.status
                                zustand = it.zustand
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OliveLight,
                            contentColor = Color.Black
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                val entry = currentKleintransporter
                                if (entry == null) {
                                    append("Keine Vorlage vorhanden")
                                } else {
                                    when {
                                        !entry.hersteller.isNullOrBlank() && !entry.modell.isNullOrBlank() ->
                                            append("${entry.hersteller} ${entry.modell}")

                                        !entry.hersteller.isNullOrBlank() -> append(
                                            entry.hersteller
                                        )

                                        !entry.modell.isNullOrBlank() -> append(entry.modell)
                                        !entry.gattung.isNullOrBlank() -> append(entry.gattung)
                                    }
                                    if (!entry.position.isNullOrBlank() || !entry.ort.isNullOrBlank() || !entry.status.isNullOrBlank()) {
                                        append(", ")
                                        when {
                                            !entry.position.isNullOrBlank() -> append(
                                                entry.position
                                            )

                                            !entry.ort.isNullOrBlank() -> append(entry.ort)
                                            !entry.status.isNullOrBlank() -> append(
                                                entry.status
                                            )
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val gattungen = listOf(
                GattungsEintrag.TextEintrag("Kleintransporter (allg.)"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Transport"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Kastenwagen"),
                GattungsEintrag.TextEintrag("Pritschenwagen"),
                GattungsEintrag.TextEintrag("Möbeltransporter"),
                GattungsEintrag.TextEintrag("Kühltransporter"),
                GattungsEintrag.TextEintrag("Geldtransporter"),
                GattungsEintrag.TextEintrag("Mobiles Studio"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Reisen"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Reisemobil"),
                GattungsEintrag.TextEintrag("Wohnmobil"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonstige"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Sonstiges")
            )
            var expanded by remember { mutableStateOf(false) }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = OliveLight)
            Spacer(modifier = Modifier.height(8.dp))
            BilderPicker(
                bild = bild,
                onBildHinzufuegen =
                    { pfad ->
                        bild = bild + pfad
                        hasUnsavedChanges = true
                    },
                onBildEntfernen = { pfad ->
                    bild = bild - pfad
                    hasUnsavedChanges = true
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = OliveLight)
            Spacer(modifier = Modifier.height(8.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = gattung,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Gattung") },
                    trailingIcon = {
                        CompositionLocalProvider(
                            LocalContentColor provides Color.Gray
                        ) {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        }
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    textStyle = LocalTextStyle.current.copy(color = Color.White),
                    colors = StandardTextFieldColors
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    gattungen.forEach { eintrag ->
                        when (eintrag) {
                            is GattungsEintrag.TextEintrag -> DropdownMenuItem(
                                text = { Text(eintrag.text) },
                                onClick = {
                                    gattung = eintrag.text
                                    hasUnsavedChanges = true
                                    expanded = false
                                }
                            )

                            is GattungsEintrag.HeaderEintrag -> Text(
                                text = eintrag.title,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(
                                    start = 12.dp,
                                    top = 8.dp,
                                    bottom = 4.dp
                                ),
                                color = OliveLight
                            )

                            is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                thickness = 2.dp,
                                color = OliveLight
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(8.dp)
            ) {
                FilterTag(
                    label = "🤖 Autonom",
                    selected = autonom,
                    onClick = { autonom = !autonom },
                    selectedColor = OliveLight,
                    selectedTextColor = Color.Black
                )

                FilterTag(
                    label = "🎩 Historisch",
                    selected = historisch,
                    onClick = { historisch = !historisch },
                    selectedColor = OliveLight,
                    selectedTextColor = Color.Black
                )

                FilterTag(
                    label = "📐 Prototyp",
                    selected = experimentell,
                    onClick = { experimentell = !experimentell },
                    selectedColor = OliveLight,
                    selectedTextColor = Color.Black
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(8.dp)
            ) {
                FilterTag(
                    label = "\uD83C\uDF96 Militär",
                    selected = militaer,
                    onClick = { militaer = !militaer },
                    selectedColor = OliveDark,
                )

                FilterTag(
                    label = "Rechtslenker",
                    selected = rechtslenker,
                    onClick = { rechtslenker = !rechtslenker },
                    selectedColor = OliveLight,
                    selectedTextColor = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = hersteller,
                    onValueChange = {
                        hersteller = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Hersteller") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = modell,
                    onValueChange = {
                        modell = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Modell") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    fahrzeugnummer,
                    {
                        fahrzeugnummer = it
                        hasUnsavedChanges = true
                    },
                    { Text("\uD83D\uDD22 Fahrzeugnummer") },
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                CustomTextField(
                    eigenname,
                    {
                        eigenname = it
                        hasUnsavedChanges = true
                    },
                    { Text("\uD83D\uDD20 Eigenname") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            KfzKennzeichenVorlage(
                landkfz = landkfz,
                kfz = kfz,
                onLandkfzChange = { landkfz = it },
                onKfzChange = { kfz = it },
                onChanged = { hasUnsavedChanges = true }
            )

            Spacer(modifier = Modifier.height(8.dp))

            val streckeOptionen = listOf(
                "Gewerblich",
                "Privat",
                "Ausstellungsstück",
                "Testbetrieb",
                "Kein Betrieb vorgesehen",
                "Sonstige",
                "Unbekannt"
            )

            EinheitlichesDropdown(
                label = "Einsatzzweck",
                options = streckeOptionen,
                selectedOption = einsatz,
                onOptionSelected = { einsatz = it }
            )

            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(betreiber, {
                betreiber = it
                hasUnsavedChanges = true
            }, { Text("Betreiber") })

            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(
                ausruestung, {
                    ausruestung = it
                    hasUnsavedChanges = true
                },
                { Text("\uD83E\uDDF0 Ausrüstung/Anbau") })

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(8.dp)
            ) {
                FilterTag(
                    label = "Anhänger",
                    selected = gespann,
                    onClick = { gespann = !gespann },
                    selectedColor = OliveLight,
                    selectedTextColor = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                CustomTextField(
                    value = kennzeichnungen,
                    onValueChange = {
                        kennzeichnungen = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Kennzeichnungen") },
                    modifier = Modifier.weight(1f)
                )

                CustomTextField(
                    value = gefahrgut,
                    onValueChange = { input ->
                        val filtered =
                            input.filter { it.isDigit() || it == ',' || it.isWhitespace() }
                        gefahrgut = filtered

                        val zugeordneteFracht = unnummern[filtered]
                        if (zugeordneteFracht != null) {
                            frachten = setOf(zugeordneteFracht)
                        }

                        hasUnsavedChanges = true
                    },
                    label = { Text("UN-Nummer") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Black,
                        unfocusedBorderColor = Color.Black,
                        unfocusedLabelColor = Color.Black,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedContainerColor = Orange,
                        unfocusedContainerColor = Orange
                    ),
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val frachtOptionen = listOf(
                "Container (allg.)",
                "Säcke (allg.)",
                "Stückgut (allg.)",
                "Briefe",
                "Pakete",
                "Bargeld",
                "Lebensmittel",
                "Getränke",
                "Baumaterialien",
                "Glas",
                "Kühlwaren",
                "Medizinische Güter",
                "Fahrzeuge (allg.)",
                "Fahrzeugteile",
                "E-Scooter",
                "Militärische Güter",
                "Holz",
                "Papier/Pappe",
                "Tiere (allg.)",
                "Schweine",
                "Rinder",
                "Hühner",
                "Schafe",
                "Pferde",
                "Tierprodukte",
                "Möbel",
                "TV-Equipment",
                "Bühnenequipment",
                "Schüttgut (allg.)",
                "Kohle",
                "Kies",
                "Steine",
                "Getreide",
                "Flüssigkeiten (allg.)",
                "Chemikalien (allg.)",
                "Gas (allg.)",
                "Abfall",
                "Altmetall",
                "Radioaktiver Abfall",
                "Schwerlast",
                "Verschiedenes",
                "Sonstige",
                "Unbeladen",
                "Unbekannt"
            )

            MultiDropdown(
                label = "\uD83D\uDCE6 Fracht",
                options = frachtOptionen,
                selectedOptions = frachten,
                onSelectionChange = {
                    frachten = it
                    hasUnsavedChanges = true
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            var farbpaletteGeoeffnet by remember { mutableStateOf(false) }
            val ausgewaehlteFarben = remember { mutableStateListOf<String>() }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                CustomTextField(
                    value = lackierung,
                    onValueChange = {
                        lackierung = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("💅 Lackierung/Werbung") },
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = { farbpaletteGeoeffnet = true }
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = "Lackfarbe auswählen"
                    )
                }
            }

            if (farbpaletteGeoeffnet) {
                ColorPalettePicker(
                    selectedColors = ausgewaehlteFarben,
                    hersteller = hersteller,
                    betreiber = betreiber,
                    onSelectionChanged = { farben ->
                        lackierung = farben.joinToString(", ")
                        hasUnsavedChanges = true
                    },
                    onDismiss = {
                        farbpaletteGeoeffnet = false
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = OliveLight)
            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = von,
                    onValueChange = {
                        von = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Fahrt von") },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = nach,
                    onValueChange = {
                        nach = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Fahrt nach") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(
                value = land,
                onValueChange = {
                    land = it
                    hasUnsavedChanges = true
                },
                label = { Text("\uD83C\uDF0F Land") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = ort,
                    onValueChange = {
                        ort = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDDFA Ort") },
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                HaltMitPlusCode(
                    position = position,
                    onPositionChange = { position = it },
                    isEdit = isEdit,
                    gpsIconAnzeigen = gpsIconAnzeigen.value,
                    label = "\uD83D\uDCCD Position",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val statusOptionen = listOf(
                "Fährt",
                "Steht (aktiv)",
                "Im Arbeitseinsatz",
                "In Bereitschaft",
                "Wird geladen/getankt",
                "Wird beladen",
                "Wird entladen",
                "Inaktiv",
                "Wird gewaschen/gereinigt",
                "Abgestellt",
                "Ausgemustert",
                "Verunfallt",
                "Werkstattaufenthalt",
                "Wird transportiert",
                "Sonstiges",
                "Unbekannt"
            )

            val zustandOptionen = listOf(
                "Neuwertig",
                "Normale Nutzung",
                "Beschädigt, fahrfähig",
                "Beschädigt",
                "Brennt",
                "Irreparabel beschädigt",
                "Sonstiges",
                "Unbekannt"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EinheitlichesDropdown(
                    modifier = Modifier.weight(1f),
                    label = "Status",
                    options = statusOptionen,
                    selectedOption = status,
                    onOptionSelected = {
                        status = it
                        hasUnsavedChanges = true
                    }
                )

                EinheitlichesDropdown(
                    modifier = Modifier.weight(1f),
                    label = "Zustand",
                    options = zustandOptionen,
                    selectedOption = zustand,
                    onOptionSelected = {
                        zustand = it
                        hasUnsavedChanges = true
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val blinkTransition = rememberInfiniteTransition(label = "Blinklicht")

            val blinkColor by blinkTransition.animateColor(
                initialValue = Orange,
                targetValue = OrangeDarker,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 800),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "Blinkfarbe"
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(8.dp)
            ) {
                FilterTag(
                    label = "🚨 Rundumleuchte aktiv",
                    selected = blinklicht,
                    onClick = { blinklicht = !blinklicht },
                    selectedColor = if (blinklicht) blinkColor else Orange
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            VermerkDatumUndOptionen(
                vermerk = vermerk,
                onVermerkChange = { vermerk = it },

                datetime = datetime,
                onDatetimeChange = { datetime = it },

                mitgefahren = mitgefahren,
                onMitgefahrenChange = { mitgefahren = it },

                favorit = favorit,
                onFavoritChange = { favorit = it },

                onMitgefahrenReset = {
                    fremdeintrag = false
                    ohr = false
                },

                weitereFelderImmer = weitereFelderImmer,
                weitereFelder = weitereFelder,
                onWeitereFelderChange = { weitereFelder = it },

                isEdit = isEdit,
                onUnsavedChanges = { hasUnsavedChanges = true }
            )

            Spacer(modifier = Modifier.height(8.dp))

// Aufklappbarer Bereich
            AnimatedVisibility(visible = weitereFelder) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val allowedVinChars = "0123456789ABCDEFGHJKLMNPRSTUVWXYZ"
                    val vinRegex = Regex("^[A-HJ-NPR-Z0-9]{17}$", RegexOption.IGNORE_CASE)
                    val vinError = vin.isNotEmpty() && !vinRegex.matches(vin)

                    var currentInput by rememberSaveable { mutableStateOf("") }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        tagList.forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .background(Color.Gray, RoundedCornerShape(8.dp))
                                    .clickable {
                                        tagList = tagList - tag
                                        tags = tagList.joinToString(" ", prefix = "#") { it }
                                        hasUnsavedChanges = true
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(text = "#$tag", color = Color.White)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = currentInput,
                        onValueChange = { input ->
                            currentInput = input.lowercase().filter { it.isLetterOrDigit() }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(color = Color.LightGray),
                        placeholder = { Text("#tags", color = Color.Gray) },
                        colors = StandardTextFieldColors,
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (currentInput.isNotBlank()) {
                                    tagList = tagList + currentInput
                                    currentInput = ""
                                    hasUnsavedChanges = true
                                    tags =
                                        tagList.joinToString(" ", prefix = "#", transform = { it })
                                }
                            }
                        )
                    )

                    CustomTextField(
                        value = quelle,
                        onValueChange = {
                            quelle = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("👁 Quellenangabe") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    CustomTextField(link, {
                        link = it
                        hasUnsavedChanges = true
                    }, { Text("🌐 Webseite des Fahrzeugs") })

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CustomTextField(
                            value = vin,
                            onValueChange = { input ->
                                val cleaned = input.uppercase().filter { it in allowedVinChars }
                                if (cleaned.length <= 17) vin = cleaned
                                hasUnsavedChanges = true
                            },
                            label = { Text("FIN") },
                            isError = vinError,
                            modifier = Modifier.weight(1f)
                        )

                        CustomTextField(
                            value = kilometerstand,
                            onValueChange = {
                                kilometerstand = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("Fahrleistung") },
                            placeholder = { Text("km/mi/h/...") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (vinError) {
                        Text(
                            text = "Muss 17 Zeichen enthalten",
                            color = Violet,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 2.dp, start = 4.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CustomTextField(
                            value = exfahrzeugnummer,
                            onValueChange = {
                                exfahrzeugnummer = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("Ex-Fahrzeugnummer") },
                            modifier = Modifier.weight(1f)
                        )

                        CustomTextField(
                            value = exbetreiber,
                            onValueChange = {
                                exbetreiber = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("Ex-Betreiber") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    FremdeintragOhrTags(
                        fremdeintrag = fremdeintrag,
                        onFremdeintragChange = {
                            fremdeintrag = it
                            if (it) mitgefahren = false
                            hasUnsavedChanges = true
                        },
                        ohr = ohr,
                        onOhrChange = {
                            ohr = it
                            if (it) mitgefahren = false
                            hasUnsavedChanges = true
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Speichern-Button links
                fun speichern(unfertigWert: Boolean) {
                    scope.launch(Dispatchers.IO) {
                        val newId = eintrag?.id
                            ?: IdGenerator.generateId(
                                "Lastkraftwagen",
                                db.kleintransporterDao()
                            )

                        val item = Kleintransporter(
                            id = newId,
                            gattung = gattung,
                            historisch = historisch,
                            autonom = autonom,
                            experimentell = experimentell,
                            militaer = militaer,
                            blinklicht = blinklicht,
                            hersteller = hersteller,
                            modell = modell,
                            rechtslenker = rechtslenker,
                            bauform = bauform,
                            einsatz = einsatz,
                            gespann = gespann,
                            fahrzeugnummer = fahrzeugnummer,
                            landkfz = landkfz,
                            kfz = kfz,
                            vin = vin,
                            eigenname = eigenname,
                            kilometerstand = kilometerstand,
                            betreiber = betreiber,
                            ausruestung = ausruestung,
                            kennzeichnungen = kennzeichnungen,
                            fracht = frachten.joinToString(", "),
                            gefahrgut = gefahrgut,
                            lackierung = lackierung,
                            von = von,
                            nach = nach,
                            land = land,
                            ort = ort,
                            position = position,
                            status = status,
                            zustand = zustand,
                            link = link,
                            vermerk = vermerk,
                            tags = tagList.joinToString(" ") { "#$it" },
                            quelle = quelle,
                            exfahrzeugnummer = exfahrzeugnummer,
                            exbetreiber = exbetreiber,
                            unfertig = unfertigWert,
                            fremdeintrag = fremdeintrag,
                            datetime = datetime,
                            bild = bild,
                            mitgefahren = mitgefahren,
                            ohr = ohr,
                            favorit = favorit
                        )
                        db.kleintransporterDao().upsert(item)

                        withContext(Dispatchers.Main) {
                            navController.popBackStack()
                        }
                    }
                }

                SaveSplitButton(
                    isEdit = isEdit,
                    unfertig = unfertig,
                    buttonColor = getSaveButtonColor(
                        mitgefahren = mitgefahren,
                        fremdeintrag = fremdeintrag,
                        defaultColor = OliveLight
                    ),
                    contentColor = Color.Black,
                    onSave = {
                        speichern(unfertigWert = false)
                    },
                    onSaveUnfinished = {
                        speichern(unfertigWert = true)
                    }
                )
            }

            UnsavedChangesHandler(
                hasUnsavedChanges = hasUnsavedChanges,
                onNavigate = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun StrasseForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "auto_${System.currentTimeMillis()}.jpg")
    }

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var militaer by rememberSaveable { mutableStateOf(false) }
    var blinklicht by rememberSaveable { mutableStateOf(false) }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var modell by rememberSaveable { mutableStateOf("") }
    var rechtslenker by rememberSaveable { mutableStateOf(false) }
    var bauform by rememberSaveable { mutableStateOf("") }
    var landkfz by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var kfz by rememberSaveable { mutableStateOf("") }
    var vin by rememberSaveable { mutableStateOf("") }
    var eigenname by rememberSaveable { mutableStateOf("") }
    var kilometerstand by rememberSaveable { mutableStateOf("") }
    var einsatz by rememberSaveable { mutableStateOf("") }
    var von by rememberSaveable { mutableStateOf("") }
    var nach by rememberSaveable { mutableStateOf("") }
    var lackierung by rememberSaveable { mutableStateOf("") }
    var ausruestung by rememberSaveable { mutableStateOf(setOf<String>()) }
    var gespann by rememberSaveable { mutableStateOf(false) }
    var betreiber by rememberSaveable { mutableStateOf("") }
    var land by rememberSaveable {
        mutableStateOf(
            context.getSharedPreferences(
                "Einstellungen",
                Context.MODE_PRIVATE
            ).getString("standard_land", "") ?: ""
        )
    }
    var ort by rememberSaveable { mutableStateOf("") }
    var position by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("") }
    var zustand by rememberSaveable { mutableStateOf("") }
    var bild by rememberSaveable { mutableStateOf(listOf<String>()) }
    var link by rememberSaveable { mutableStateOf("") }
    var vermerk by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf("#") }
    var quelle by rememberSaveable { mutableStateOf("") }
    var exfahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var exbetreiber by rememberSaveable { mutableStateOf("") }
    var unfertig by rememberSaveable { mutableStateOf(false) }
    var fremdeintrag by rememberSaveable { mutableStateOf(false) }
    var datetime by rememberSaveable { mutableStateOf(getCurrentDateTime()) }
    var mitgefahren by rememberSaveable { mutableStateOf(false) }
    var favorit by rememberSaveable { mutableStateOf(false) }
    var ohr by rememberSaveable { mutableStateOf(false) }


    var hasUnsavedChanges by rememberSaveable { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var eintrag by remember { mutableStateOf<Strasse?>(null) }
    val isEdit = id != null

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    val ausruestungString = ausruestung.joinToString(",")

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.strasseDao().getById(id) }
        }
    }

    LaunchedEffect(eintrag) {
        eintrag?.let {
            gattung = it.gattung
            autonom = it.autonom
            experimentell = it.experimentell
            historisch = it.historisch
            militaer = it.militaer
            blinklicht = it.blinklicht
            hersteller = it.hersteller
            modell = it.modell
            rechtslenker = it.rechtslenker
            bauform = it.bauform
            landkfz = it.landkfz
            fahrzeugnummer = it.fahrzeugnummer
            kfz = it.kfz
            einsatz = it.einsatz
            vin = it.vin
            kilometerstand = it.kilometerstand
            eigenname = it.eigenname
            von = it.von
            nach = it.nach
            lackierung = it.lackierung
            ausruestung = it.ausruestung
                .split(",")
                .map { s -> s.trim() }
                .filter { s -> s.isNotBlank() }
                .toSet()
            gespann = it.gespann
            betreiber = it.betreiber
            land = it.land
            ort = it.ort
            position = it.position
            status = it.status
            zustand = it.zustand
            link = it.link
            vermerk = it.vermerk
            quelle = it.quelle
            exfahrzeugnummer = it.exfahrzeugnummer
            exbetreiber = it.exbetreiber
            unfertig = it.unfertig
            fremdeintrag = it.fremdeintrag
            datetime = it.datetime
            mitgefahren = it.mitgefahren
            favorit = it.favorit
            ohr = it.ohr
            bild = it.bild
            // tags in die Liste aufsplitten
            tagList = it.tags.split(" ")
                .map { t -> t.removePrefix("#") }
                .filter { it.isNotBlank() }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (id == null) "Autos" else "Bearbeiten: Autos",
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Zurück",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Olive
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            Text(
                "Kleinwagen, Taxis, Benzinschleudern",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
            )

            Spacer(modifier = Modifier.height(8.dp))

            var offset by rememberSaveable { mutableIntStateOf(0) }
            var currentStrasse by remember { mutableStateOf<Strasse?>(null) }

            LaunchedEffect(offset) {
                currentStrasse = withContext(Dispatchers.IO) {
                    db.strasseDao().getPaged(1, offset).firstOrNull()
                }
            }

            if (id == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(offset) {
                            detectHorizontalDragGestures { change, dragAmount ->
                                change.consume()
                                val threshold = 20f
                                if (dragAmount > threshold) offset++        // rechts -> älter
                                else if (dragAmount < -threshold && offset > 0) offset-- // links -> neuer
                            }
                        }
                ) {
                    Button(
                        onClick = {
                            currentStrasse?.let {
                                gattung = it.gattung
                                autonom = it.autonom
                                militaer = it.militaer
                                blinklicht = it.blinklicht
                                hersteller = it.hersteller
                                modell = it.modell
                                rechtslenker = it.rechtslenker
                                bauform = it.bauform
                                gespann = it.gespann
                                einsatz = it.einsatz
                                landkfz = it.landkfz
                                betreiber = it.betreiber
                                land = it.land
                                ort = it.ort
                                position = it.position
                                status = it.status
                                zustand = it.zustand
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Olive,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                val entry = currentStrasse
                                if (entry == null) {
                                    append("Keine Vorlage vorhanden")
                                } else {
                                    when {
                                        !entry.hersteller.isNullOrBlank() && !entry.modell.isNullOrBlank() ->
                                            append("${entry.hersteller} ${entry.modell}")

                                        !entry.hersteller.isNullOrBlank() -> append(entry.hersteller)
                                        !entry.modell.isNullOrBlank() -> append(entry.modell)
                                        !entry.gattung.isNullOrBlank() -> append(entry.gattung)
                                        else -> append("Keine Vorlage vorhanden")
                                    }

                                    if (!entry.position.isNullOrBlank() || !entry.ort.isNullOrBlank() || !entry.status.isNullOrBlank()) {
                                        append(", ")
                                        when {
                                            !entry.position.isNullOrBlank() -> append(entry.position)
                                            !entry.ort.isNullOrBlank() -> append(entry.ort)
                                            !entry.status.isNullOrBlank() -> append(entry.status)
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val gattungen = listOf(

                GattungsEintrag.HeaderEintrag("Zweispurig"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Pick-up"),
                GattungsEintrag.TextEintrag("Pkw"),
                GattungsEintrag.TextEintrag("Taxi"),
                GattungsEintrag.TextEintrag("Fahrschulauto"),
                GattungsEintrag.TextEintrag("Leichenwagen"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonstige"),
                GattungsEintrag.TextEintrag("Rennwagen"),
                GattungsEintrag.TextEintrag("Monstertruck"),
                GattungsEintrag.TextEintrag("Stretch-Limousine"),
                GattungsEintrag.TextEintrag("Verkaufsmobil"),
                GattungsEintrag.TextEintrag("Wohnwagen (einzeln)"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Sonstiges"),
            )

            var expanded by remember { mutableStateOf(false) }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = Olive)
            Spacer(modifier = Modifier.height(8.dp))
            BilderPicker(
                bild = bild,
                onBildHinzufuegen =
                    { pfad ->
                        bild = bild + pfad
                        hasUnsavedChanges = true
                    },
                onBildEntfernen = { pfad ->
                    bild = bild - pfad
                    hasUnsavedChanges = true
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = Olive)
            Spacer(modifier = Modifier.height(8.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = gattung,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Gattung") },
                    trailingIcon = {
                        CompositionLocalProvider(
                            LocalContentColor provides Color.Gray
                        ) {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        }
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    textStyle = LocalTextStyle.current.copy(color = Color.White),
                    colors = StandardTextFieldColors
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    gattungen.forEach { eintrag ->
                        when (eintrag) {
                            is GattungsEintrag.TextEintrag -> DropdownMenuItem(
                                text = { Text(eintrag.text) },
                                onClick = {
                                    gattung = eintrag.text
                                    hasUnsavedChanges = true
                                    expanded = false
                                }
                            )

                            is GattungsEintrag.HeaderEintrag -> Text(
                                text = eintrag.title,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(
                                    start = 12.dp,
                                    top = 8.dp,
                                    bottom = 4.dp
                                ),
                                color = Olive
                            )

                            is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                thickness = 2.dp,
                                color = Olive
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(8.dp)
            ) {
                FilterTag(
                    label = "🤖 Autonom",
                    selected = autonom,
                    onClick = { autonom = !autonom },
                    selectedColor = Olive
                )

                FilterTag(
                    label = "🎩 Historisch",
                    selected = historisch,
                    onClick = { historisch = !historisch },
                    selectedColor = Olive
                )

                FilterTag(
                    label = "📐 Prototyp",
                    selected = experimentell,
                    onClick = { experimentell = !experimentell },
                    selectedColor = Olive
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(8.dp)
            ) {
                FilterTag(
                    label = "\uD83C\uDF96 Militär",
                    selected = militaer,
                    onClick = { militaer = !militaer },
                    selectedColor = OliveDark,
                )

                FilterTag(
                    label = "Rechtslenker",
                    selected = rechtslenker,
                    onClick = { rechtslenker = !rechtslenker },
                    selectedColor = Olive,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = hersteller,
                    onValueChange = {
                        hersteller = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Hersteller") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = modell,
                    onValueChange = {
                        modell = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Modell") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val bauformOptionen = listOf(
                "Leichtelektromobil",
                "Kleinstwagen",
                "Kleinwagen",
                "Limousine",
                "Kombi",
                "Hochdachkombi",
                "Coupé",
                "Cabrio",
                "SUV",
                "Geländewagen",
                "Roadster",
                "Van",
                "Sonstige",
                "Unbekannt"
            )

            EinheitlichesDropdown(
                label = "Bauform",
                options = bauformOptionen,
                selectedOption = bauform,
                onOptionSelected = { bauform = it }
            )

            Spacer(modifier = Modifier.height(8.dp))

            KfzKennzeichenVorlage(
                landkfz = landkfz,
                kfz = kfz,
                onLandkfzChange = { landkfz = it },
                onKfzChange = { kfz = it },
                onChanged = { hasUnsavedChanges = true }
            )

            Spacer(modifier = Modifier.height(8.dp))

            val einsatzOptionen = listOf(
                "Privatbetrieb",
                "Personentransport",
                "Gewerblicher Betrieb",
                "Fahrschule",
                "Ausstellungsstück",
                "Testbetrieb",
                "Kein Betrieb vorgesehen",
                "Sonstiges",
                "Unbekannt"
            )

            EinheitlichesDropdown(
                label = "Einsatzzweck",
                options = einsatzOptionen,
                selectedOption = einsatz,
                onOptionSelected = {
                    einsatz = it
                    hasUnsavedChanges = true
                }
            )
            Spacer(modifier = Modifier.height(8.dp))

            val ausruestungOptionen = listOf(
                "Anhänger",
                "Pferdeanhänger",
                "Bootstrailer",
                "Fahrradträger",
                "Schneeketten",
                "Behindertengerecht",
                "Tiefergelegt",
                "Spoiler",
                "Unterbodenbeleuchtung",
                "Panzerung",
                "Fahrschulausrüstung",
                "Sonstiges",
                "Keine Ausrüstung",
                "Unbekannt"
            )

            MultiDropdown(
                label = "\uD83E\uDDF0 Ausrüstung",
                options = ausruestungOptionen,
                selectedOptions = ausruestung,
                onSelectionChange = {
                    ausruestung = it
                    hasUnsavedChanges = true
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            FilterTag(
                label = "Wohnwagen",
                selected = gespann,
                onClick = { gespann = !gespann },
                selectedColor = Olive,
            )

            Spacer(modifier = Modifier.height(8.dp))

            var farbpaletteGeoeffnet by remember { mutableStateOf(false) }
            val ausgewaehlteFarben = remember { mutableStateListOf<String>() }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                CustomTextField(
                    value = lackierung,
                    onValueChange = {
                        lackierung = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("💅 Lackierung/Werbung") },
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = { farbpaletteGeoeffnet = true }
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = "Lackfarbe auswählen"
                    )
                }
            }

            if (farbpaletteGeoeffnet) {
                ColorPalettePicker(
                    selectedColors = ausgewaehlteFarben,
                    hersteller = hersteller,
                    betreiber = betreiber,
                    onSelectionChanged = { farben ->
                        lackierung = farben.joinToString(", ")
                        hasUnsavedChanges = true
                    },
                    onDismiss = {
                        farbpaletteGeoeffnet = false
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = Olive)
            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = von,
                    onValueChange = {
                        von = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Fahrt von") },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = nach,
                    onValueChange = {
                        nach = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Fahrt nach") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(
                value = land,
                onValueChange = {
                    land = it
                    hasUnsavedChanges = true
                },
                label = { Text("\uD83C\uDF0F Land") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = ort,
                    onValueChange = {
                        ort = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDDFA Ort") },
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                HaltMitPlusCode(
                    position = position,
                    onPositionChange = { position = it },
                    isEdit = isEdit,
                    gpsIconAnzeigen = gpsIconAnzeigen.value,
                    label = "\uD83D\uDCCD Halt/Position",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val statusOptionen = listOf(
                "Fährt",
                "Steht (aktiv)",
                "Wird geladen/getankt",
                "In Bereitschaft",
                "Wird beladen",
                "Wird entladen",
                "Inaktiv",
                "Wird gewaschen/gereinigt",
                "Abgestellt",
                "Ausgemustert",
                "Verunfallt",
                "Werkstattaufenthalt",
                "Wird transportiert",
                "Sonstiges",
                "Unbekannt"
            )

            val zustandOptionen = listOf(
                "Neuwertig",
                "Normale Nutzung",
                "Beschädigt, fahrfähig",
                "Beschädigt",
                "Brennt",
                "Irreparabel beschädigt",
                "Sonstiges",
                "Unbekannt"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EinheitlichesDropdown(
                    modifier = Modifier.weight(1f),
                    label = "Status",
                    options = statusOptionen,
                    selectedOption = status,
                    onOptionSelected = {
                        status = it
                        hasUnsavedChanges = true
                    }
                )

                EinheitlichesDropdown(
                    modifier = Modifier.weight(1f),
                    label = "Zustand",
                    options = zustandOptionen,
                    selectedOption = zustand,
                    onOptionSelected = {
                        zustand = it
                        hasUnsavedChanges = true
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            VermerkDatumUndOptionen(
                vermerk = vermerk,
                onVermerkChange = { vermerk = it },

                datetime = datetime,
                onDatetimeChange = { datetime = it },

                mitgefahren = mitgefahren,
                onMitgefahrenChange = { mitgefahren = it },

                favorit = favorit,
                onFavoritChange = { favorit = it },

                onMitgefahrenReset = {
                    fremdeintrag = false
                    ohr = false
                },

                weitereFelderImmer = weitereFelderImmer,
                weitereFelder = weitereFelder,
                onWeitereFelderChange = { weitereFelder = it },

                isEdit = isEdit,
                onUnsavedChanges = { hasUnsavedChanges = true }
            )

            Spacer(modifier = Modifier.height(8.dp))

// Erweiterte Felder von unten aufklappend
            AnimatedVisibility(visible = weitereFelder) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val allowedVinChars = "0123456789ABCDEFGHJKLMNPRSTUVWXYZ"
                    val vinRegex = Regex("^[A-HJ-NPR-Z0-9]{17}$", RegexOption.IGNORE_CASE)
                    val vinError = vin.isNotEmpty() && !vinRegex.matches(vin)

                    var currentInput by rememberSaveable { mutableStateOf("") }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        tagList.forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .background(Color.Gray, RoundedCornerShape(8.dp))
                                    .clickable {
                                        tagList = tagList - tag
                                        tags = tagList.joinToString(" ", prefix = "#") { it }
                                        hasUnsavedChanges = true
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(text = "#$tag", color = Color.White)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = currentInput,
                        onValueChange = { input ->
                            currentInput = input.lowercase().filter { it.isLetterOrDigit() }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(color = Color.LightGray),
                        placeholder = { Text("#tags", color = Color.Gray) },
                        colors = StandardTextFieldColors,
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (currentInput.isNotBlank()) {
                                    tagList = tagList + currentInput
                                    currentInput = ""
                                    hasUnsavedChanges = true
                                    tags =
                                        tagList.joinToString(" ", prefix = "#", transform = { it })
                                }
                            }
                        )
                    )

                    CustomTextField(
                        eigenname,
                        {
                            eigenname = it
                            hasUnsavedChanges = true
                        },
                        { Text("\uD83D\uDD20 Eigenname") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    val blinkTransition = rememberInfiniteTransition(label = "Blinklicht")

                    val blinkColor by blinkTransition.animateColor(
                        initialValue = Orange,
                        targetValue = OrangeDarker,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 800),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "Blinkfarbe"
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(8.dp)
                    ) {
                        FilterTag(
                            label = "🚨 Rundumleuchte aktiv",
                            selected = blinklicht,
                            onClick = { blinklicht = !blinklicht },
                            selectedColor = if (blinklicht) blinkColor else Orange
                        )
                    }

                    CustomTextField(
                        value = quelle,
                        onValueChange = {
                            quelle = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("👁 Quellenangabe") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    CustomTextField(link, {
                        link = it
                        hasUnsavedChanges = true
                    }, { Text("🌐 Webseite des Fahrzeugs") })

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CustomTextField(
                            value = vin,
                            onValueChange = { input ->
                                val cleaned = input.uppercase().filter { it in allowedVinChars }
                                if (cleaned.length <= 17) vin = cleaned
                                hasUnsavedChanges = true
                            },
                            label = { Text("FIN") },
                            isError = vinError,
                            modifier = Modifier.weight(1f)
                        )

                        CustomTextField(
                            value = kilometerstand,
                            onValueChange = {
                                kilometerstand = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("Fahrleistung") },
                            placeholder = { Text("km/mi/h/...") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (vinError) {
                        Text(
                            text = "Muss 17 Zeichen enthalten",
                            color = Violet,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 2.dp, start = 4.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CustomTextField(
                            value = fahrzeugnummer,
                            onValueChange = {
                                fahrzeugnummer = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("\uD83D\uDD22 Fahrzeugnummer") },
                            modifier = Modifier.weight(1f)
                        )

                        CustomTextField(
                            value = betreiber,
                            onValueChange = {
                                betreiber = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("Betreiber/Privat") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CustomTextField(
                            value = exfahrzeugnummer,
                            onValueChange = {
                                exfahrzeugnummer = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("Ex-Fahrzeugnummer") },
                            modifier = Modifier.weight(1f)
                        )

                        CustomTextField(
                            value = exbetreiber,
                            onValueChange = {
                                exbetreiber = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("Ex-Betreiber") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    FremdeintragOhrTags(
                        fremdeintrag = fremdeintrag,
                        onFremdeintragChange = {
                            fremdeintrag = it
                            if (it) mitgefahren = false
                            hasUnsavedChanges = true
                        },
                        ohr = ohr,
                        onOhrChange = {
                            ohr = it
                            if (it) mitgefahren = false
                            hasUnsavedChanges = true
                        }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Speicherbutton
                fun speichern(unfertigWert: Boolean) {
                    scope.launch(Dispatchers.IO) {
                        val newId = eintrag?.id
                            ?: IdGenerator.generateId("Autos", db.stadtverkehrDao())

                        val item = Strasse(
                            id = newId,
                            gattung = gattung,
                            historisch = historisch,
                            autonom = autonom,
                            experimentell = experimentell,
                            militaer = militaer,
                            blinklicht = blinklicht,
                            hersteller = hersteller,
                            modell = modell,
                            rechtslenker = rechtslenker,
                            bauform = bauform,
                            landkfz = landkfz,
                            fahrzeugnummer = fahrzeugnummer,
                            kfz = kfz,
                            vin = vin,
                            eigenname = eigenname,
                            kilometerstand = kilometerstand,
                            einsatz = einsatz,
                            von = von,
                            nach = nach,
                            lackierung = lackierung,
                            ausruestung = ausruestung.joinToString(", "),
                            gespann = gespann,
                            betreiber = betreiber,
                            land = land,
                            ort = ort,
                            position = position,
                            status = status,
                            zustand = zustand,
                            link = link,
                            vermerk = vermerk,
                            tags = tagList.joinToString(" ") { "#$it" },
                            quelle = quelle,
                            exfahrzeugnummer = exfahrzeugnummer,
                            exbetreiber = exbetreiber,
                            unfertig = unfertigWert,
                            fremdeintrag = fremdeintrag,
                            datetime = datetime,
                            mitgefahren = mitgefahren,
                            ohr = ohr,
                            favorit = favorit,
                            bild = bild
                        )
                        db.strasseDao().upsert(item)

                        withContext(Dispatchers.Main) {
                            navController.popBackStack()
                        }
                    }
                }

                SaveSplitButton(
                    isEdit = isEdit,
                    unfertig = unfertig,
                    buttonColor = getSaveButtonColor(
                        mitgefahren = mitgefahren,
                        fremdeintrag = fremdeintrag,
                        defaultColor = Olive
                    ),
                    contentColor = Color.White,
                    onSave = {
                        speichern(unfertigWert = false)
                    },
                    onSaveUnfinished = {
                        speichern(unfertigWert = true)
                    }
                )
            }

            UnsavedChangesHandler(
                hasUnsavedChanges = hasUnsavedChanges,
                onNavigate = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun MotorradForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "mrad_${System.currentTimeMillis()}.jpg")
    }

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var militaer by rememberSaveable { mutableStateOf(false) }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var modell by rememberSaveable { mutableStateOf("") }
    var bauform by rememberSaveable { mutableStateOf("") }
    var ausruestung by rememberSaveable { mutableStateOf(setOf<String>()) }
    var hubraum by rememberSaveable { mutableStateOf("") }
    var landkfz by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var kfz by rememberSaveable { mutableStateOf("") }
    var vin by rememberSaveable { mutableStateOf("") }
    var eigenname by rememberSaveable { mutableStateOf("") }
    var kilometerstand by rememberSaveable { mutableStateOf("") }
    var lackierung by rememberSaveable { mutableStateOf("") }
    var betreiber by rememberSaveable { mutableStateOf("") }
    var einsatz by rememberSaveable { mutableStateOf("") }
    var von by rememberSaveable { mutableStateOf("") }
    var nach by rememberSaveable { mutableStateOf("") }
    var land by rememberSaveable {
        mutableStateOf(
            context.getSharedPreferences(
                "Einstellungen",
                Context.MODE_PRIVATE
            ).getString("standard_land", "") ?: ""
        )
    }
    var ort by rememberSaveable { mutableStateOf("") }
    var position by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("") }
    var zustand by rememberSaveable { mutableStateOf("") }
    var bild by rememberSaveable { mutableStateOf(listOf<String>()) }
    var link by rememberSaveable { mutableStateOf("") }
    var vermerk by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf("#") }
    var quelle by rememberSaveable { mutableStateOf("") }
    var exfahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var exbetreiber by rememberSaveable { mutableStateOf("") }
    var unfertig by rememberSaveable { mutableStateOf(false) }
    var fremdeintrag by rememberSaveable { mutableStateOf(false) }
    var datetime by rememberSaveable { mutableStateOf(getCurrentDateTime()) }
    var mitgefahren by rememberSaveable { mutableStateOf(false) }
    var favorit by rememberSaveable { mutableStateOf(false) }
    var ohr by rememberSaveable { mutableStateOf(false) }

    var hasUnsavedChanges by rememberSaveable { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var eintrag by remember { mutableStateOf<Motorrad?>(null) }
    val isEdit = id != null

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    val ausruestungString = ausruestung.joinToString(",")

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.motorradDao().getById(id) }
        }
    }

    LaunchedEffect(eintrag) {
        eintrag?.let {
            gattung = it.gattung
            autonom = it.autonom
            experimentell = it.experimentell
            historisch = it.historisch
            militaer = it.militaer
            hersteller = it.hersteller
            modell = it.modell
            bauform = it.bauform
            landkfz = it.landkfz
            fahrzeugnummer = it.fahrzeugnummer
            kfz = it.kfz
            vin = it.vin
            kilometerstand = it.kilometerstand
            eigenname = it.eigenname
            von = it.von
            nach = it.nach
            lackierung = it.lackierung
            ausruestung = it.ausruestung
                .split(",")
                .map { s -> s.trim() }
                .filter { s -> s.isNotBlank() }
                .toSet()
            betreiber = it.betreiber
            land = it.land
            ort = it.ort
            position = it.position
            status = it.status
            zustand = it.zustand
            link = it.link
            vermerk = it.vermerk
            quelle = it.quelle
            exfahrzeugnummer = it.exfahrzeugnummer
            exbetreiber = it.exbetreiber
            unfertig = it.unfertig
            fremdeintrag = it.fremdeintrag
            datetime = it.datetime
            mitgefahren = it.mitgefahren
            favorit = it.favorit
            ohr = it.ohr
            bild = it.bild
            // tags in die Liste aufsplitten
            tagList = it.tags.split(" ")
                .map { t -> t.removePrefix("#") }
                .filter { it.isNotBlank() }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (id == null) "Motorräder" else "Bearbeiten: Motorräder",
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Zurück",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OliveDark
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            Text(
                "Roller, Enduros, Eisenschweine",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
            )

            Spacer(modifier = Modifier.height(8.dp))

            var offset by rememberSaveable { mutableIntStateOf(0) }
            var currentMotorrad by remember { mutableStateOf<Motorrad?>(null) }

            LaunchedEffect(offset) {
                currentMotorrad = withContext(Dispatchers.IO) {
                    db.motorradDao().getPaged(1, offset).firstOrNull()
                }
            }

            if (id == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(offset) {
                            detectHorizontalDragGestures { change, dragAmount ->
                                change.consume()
                                val threshold = 20f
                                if (dragAmount > threshold) { // rechts -> älter
                                    offset++
                                } else if (dragAmount < -threshold && offset > 0) { // links -> neuer
                                    offset--
                                }
                            }
                        }
                ) {
                    Button(
                        onClick = {
                            currentMotorrad?.let {
                                gattung = it.gattung
                                autonom = it.autonom
                                militaer = it.militaer
                                hersteller = it.hersteller
                                modell = it.modell
                                bauform = it.bauform
                                landkfz = it.landkfz
                                betreiber = it.betreiber
                                land = it.land
                                ort = it.ort
                                position = it.position
                                status = it.status
                                zustand = it.zustand
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OliveDark,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                append("")
                                if (currentMotorrad == null) {
                                    append("Keine Vorlage vorhanden")
                                } else {
                                    when {
                                        !currentMotorrad!!.hersteller.isNullOrBlank() && !currentMotorrad!!.modell.isNullOrBlank() ->
                                            append("${currentMotorrad!!.hersteller} ${currentMotorrad!!.modell}")

                                        !currentMotorrad!!.hersteller.isNullOrBlank() ->
                                            append(currentMotorrad!!.hersteller)

                                        !currentMotorrad!!.modell.isNullOrBlank() ->
                                            append(currentMotorrad!!.modell)

                                        !currentMotorrad!!.gattung.isNullOrBlank() ->
                                            append(currentMotorrad!!.gattung)

                                        else ->
                                            append("Keine Vorlage vorhanden")
                                    }
                                    append(", ")
                                    when {
                                        !currentMotorrad!!.position.isNullOrBlank() ->
                                            append(currentMotorrad!!.position)

                                        !currentMotorrad!!.ort.isNullOrBlank() ->
                                            append(currentMotorrad!!.ort)

                                        !currentMotorrad!!.status.isNullOrBlank() ->
                                            append(currentMotorrad!!.status)
                                    }
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val gattungen = listOf(
                GattungsEintrag.HeaderEintrag("Ein- und dreispurig"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Motorrad"),
                GattungsEintrag.TextEintrag("Moped"),
                GattungsEintrag.TextEintrag("Mofa"),
                GattungsEintrag.TextEintrag("Roller"),
                GattungsEintrag.TextEintrag("S-Pedelec"),
                GattungsEintrag.TextEintrag("E-Scooter"),
                GattungsEintrag.TextEintrag("Trike"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonstige"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Rollermobil"),
                GattungsEintrag.TextEintrag("Dachroller"),
                GattungsEintrag.TextEintrag("Sonstiges"),
            )

            var expanded by remember { mutableStateOf(false) }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = OliveDark)
            Spacer(modifier = Modifier.height(8.dp))
            BilderPicker(
                bild = bild,
                onBildHinzufuegen =
                    { pfad ->
                        bild = bild + pfad
                        hasUnsavedChanges = true
                    },
                onBildEntfernen = { pfad ->
                    bild = bild - pfad
                    hasUnsavedChanges = true
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = OliveDark)
            Spacer(modifier = Modifier.height(8.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = gattung,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Gattung") },
                    trailingIcon = {
                        CompositionLocalProvider(
                            LocalContentColor provides Color.Gray
                        ) {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        }
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    textStyle = LocalTextStyle.current.copy(color = Color.White),
                    colors = StandardTextFieldColors
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    gattungen.forEach { eintrag ->
                        when (eintrag) {
                            is GattungsEintrag.TextEintrag -> DropdownMenuItem(
                                text = { Text(eintrag.text) },
                                onClick = {
                                    gattung = eintrag.text
                                    hasUnsavedChanges = true
                                    expanded = false
                                }
                            )

                            is GattungsEintrag.HeaderEintrag -> Text(
                                text = eintrag.title,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(
                                    start = 12.dp,
                                    top = 8.dp,
                                    bottom = 4.dp
                                ),
                                color = OliveDark
                            )

                            is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                thickness = 2.dp,
                                color = OliveDark
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(8.dp)
            ) {
                FilterTag(
                    label = "🎩 Historisch",
                    selected = historisch,
                    onClick = { historisch = !historisch },
                    selectedColor = OliveDark,
                )

                FilterTag(
                    label = "📐 Prototyp",
                    selected = experimentell,
                    onClick = { experimentell = !experimentell },
                    selectedColor = OliveDark,
                )

                FilterTag(
                    label = "\uD83C\uDF96 Militär",
                    selected = militaer,
                    onClick = { militaer = !militaer },
                    selectedColor = OliveDark,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = hersteller,
                    onValueChange = {
                        hersteller = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Hersteller") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = modell,
                    onValueChange = {
                        modell = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Modell") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val bauformOptionen = listOf(
                "Straßenmotorrad (allg.)",
                "Naked Bike",
                "Chopper",
                "Cruiser",
                "Tourer",
                "Café Racer",
                "Sportler",
                "Geländemotorrad (allg.)",
                "Enduro",
                "Reiseenduro",
                "Motocross",
                "Supermoto",
                "Dreirad-Motorrad",
                "Dreirad-Roller",
                "Sonstige",
                "Unbekannt"
            )

            EinheitlichesDropdown(
                label = "Bauform",
                options = bauformOptionen,
                selectedOption = bauform,
                onOptionSelected = { bauform = it }
            )

            Spacer(modifier = Modifier.height(8.dp))

            KfzKennzeichenVorlage(
                landkfz = landkfz,
                kfz = kfz,
                onLandkfzChange = { landkfz = it },
                onKfzChange = { kfz = it },
                onChanged = { hasUnsavedChanges = true }
            )

            Spacer(modifier = Modifier.height(8.dp))

            val ausruestungOptionen = listOf(
                "Anhänger",
                "Beiwagen",
                "Schneeketten",
                "Sonstiges",
                "Keine Ausrüstung",
                "Unbekannt"
            )

            MultiDropdown(
                label = "\uD83E\uDDF0 Ausrüstung",
                options = ausruestungOptionen,
                selectedOptions = ausruestung,
                onSelectionChange = {
                    ausruestung = it
                    hasUnsavedChanges = true
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            var farbpaletteGeoeffnet by remember { mutableStateOf(false) }
            val ausgewaehlteFarben = remember { mutableStateListOf<String>() }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                CustomTextField(
                    value = lackierung,
                    onValueChange = {
                        lackierung = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("💅 Lackierung/Werbung") },
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = { farbpaletteGeoeffnet = true }
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = "Lackfarbe auswählen"
                    )
                }
            }

            if (farbpaletteGeoeffnet) {
                ColorPalettePicker(
                    selectedColors = ausgewaehlteFarben,
                    hersteller = hersteller,
                    betreiber = betreiber,
                    onSelectionChanged = { farben ->
                        lackierung = farben.joinToString(", ")
                        hasUnsavedChanges = true
                    },
                    onDismiss = {
                        farbpaletteGeoeffnet = false
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = OliveDark)
            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = von,
                    onValueChange = {
                        von = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Fahrt von") },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = nach,
                    onValueChange = {
                        nach = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Fahrt nach") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(
                value = land,
                onValueChange = {
                    land = it
                    hasUnsavedChanges = true
                },
                label = { Text("\uD83C\uDF0F Land") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = ort,
                    onValueChange = {
                        ort = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDDFA Ort") },
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                HaltMitPlusCode(
                    position = position,
                    onPositionChange = { position = it },
                    isEdit = isEdit,
                    gpsIconAnzeigen = gpsIconAnzeigen.value,
                    label = "\uD83D\uDCCD Halt/Position",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val statusOptionen = listOf(
                "Fährt",
                "Steht (aktiv)",
                "Wird geladen/getankt",
                "Wird geschoben",
                "Inaktiv",
                "Wird gewaschen/gereinigt",
                "Abgestellt",
                "Liegt",
                "Ausgemustert",
                "Verunfallt",
                "Werkstattaufenthalt",
                "Wird transportiert",
                "Sonstiges",
                "Unbekannt"
            )

            val zustandOptionen = listOf(
                "Neuwertig",
                "Normale Nutzung",
                "Beschädigt, fahrfähig",
                "Beschädigt",
                "Brennt",
                "Irreparabel beschädigt",
                "Sonstiges",
                "Unbekannt"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EinheitlichesDropdown(
                    modifier = Modifier.weight(1f),
                    label = "Status",
                    options = statusOptionen,
                    selectedOption = status,
                    onOptionSelected = {
                        status = it
                        hasUnsavedChanges = true
                    }
                )

                EinheitlichesDropdown(
                    modifier = Modifier.weight(1f),
                    label = "Zustand",
                    options = zustandOptionen,
                    selectedOption = zustand,
                    onOptionSelected = {
                        zustand = it
                        hasUnsavedChanges = true
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            VermerkDatumUndOptionen(
                vermerk = vermerk,
                onVermerkChange = { vermerk = it },

                datetime = datetime,
                onDatetimeChange = { datetime = it },

                mitgefahren = mitgefahren,
                onMitgefahrenChange = { mitgefahren = it },

                favorit = favorit,
                onFavoritChange = { favorit = it },

                onMitgefahrenReset = {
                    fremdeintrag = false
                    ohr = false
                },

                weitereFelderImmer = weitereFelderImmer,
                weitereFelder = weitereFelder,
                onWeitereFelderChange = { weitereFelder = it },

                isEdit = isEdit,
                onUnsavedChanges = { hasUnsavedChanges = true }
            )

            Spacer(modifier = Modifier.height(8.dp))

// Erweiterte Felder von unten aufklappend
            AnimatedVisibility(visible = weitereFelder) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val allowedVinChars = "0123456789ABCDEFGHJKLMNPRSTUVWXYZ"
                    val vinRegex = Regex("^[A-HJ-NPR-Z0-9]{17}$", RegexOption.IGNORE_CASE)
                    val vinError = vin.isNotEmpty() && !vinRegex.matches(vin)

                    var currentInput by rememberSaveable { mutableStateOf("") }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        tagList.forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .background(Color.Gray, RoundedCornerShape(8.dp))
                                    .clickable {
                                        tagList = tagList - tag
                                        tags = tagList.joinToString(" ", prefix = "#") { it }
                                        hasUnsavedChanges = true
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(text = "#$tag", color = Color.White)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = currentInput,
                        onValueChange = { input ->
                            currentInput = input.lowercase().filter { it.isLetterOrDigit() }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(color = Color.LightGray),
                        placeholder = { Text("#tags", color = Color.Gray) },
                        colors = StandardTextFieldColors,
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (currentInput.isNotBlank()) {
                                    tagList = tagList + currentInput
                                    currentInput = ""
                                    hasUnsavedChanges = true
                                    tags =
                                        tagList.joinToString(" ", prefix = "#", transform = { it })
                                }
                            }
                        )
                    )

                    CustomTextField(
                        eigenname,
                        {
                            eigenname = it
                            hasUnsavedChanges = true
                        },
                        { Text("\uD83D\uDD20 Eigenname") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(8.dp)
                    ) {
                        FilterTag(
                            label = "🤖 Autonom",
                            selected = autonom,
                            onClick = { autonom = !autonom },
                            selectedColor = OliveDark
                        )
                    }

                    CustomTextField(
                        value = quelle,
                        onValueChange = {
                            quelle = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("👁 Quellenangabe") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    CustomTextField(link, {
                        link = it
                        hasUnsavedChanges = true
                    }, { Text("🌐 Webseite des Fahrzeugs") })

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CustomTextField(
                            value = vin,
                            onValueChange = { input ->
                                val cleaned = input.uppercase().filter { it in allowedVinChars }
                                if (cleaned.length <= 17) vin = cleaned
                                hasUnsavedChanges = true
                            },
                            label = { Text("FIN") },
                            isError = vinError,
                            modifier = Modifier.weight(1f)
                        )

                        CustomTextField(
                            value = kilometerstand,
                            onValueChange = {
                                kilometerstand = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("Fahrleistung") },
                            placeholder = { Text("km/mi/h/...") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (vinError) {
                        Text(
                            text = "Muss 17 Zeichen enthalten",
                            color = Violet,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 2.dp, start = 4.dp)
                        )
                    }

                    CustomTextField(
                        value = hubraum,
                        onValueChange = {
                            hubraum = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("Hubraum") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CustomTextField(
                            value = fahrzeugnummer,
                            onValueChange = {
                                fahrzeugnummer = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("\uD83D\uDD22 Fahrzeugnummer") },
                            modifier = Modifier.weight(1f)
                        )

                        CustomTextField(
                            value = betreiber,
                            onValueChange = {
                                betreiber = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("Betreiber/Privat") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CustomTextField(
                            value = exfahrzeugnummer,
                            onValueChange = {
                                exfahrzeugnummer = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("Ex-Fahrzeugnummer") },
                            modifier = Modifier.weight(1f)
                        )

                        CustomTextField(
                            value = exbetreiber,
                            onValueChange = {
                                exbetreiber = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("Ex-Betreiber") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    FremdeintragOhrTags(
                        fremdeintrag = fremdeintrag,
                        onFremdeintragChange = {
                            fremdeintrag = it
                            if (it) mitgefahren = false
                            hasUnsavedChanges = true
                        },
                        ohr = ohr,
                        onOhrChange = {
                            ohr = it
                            if (it) mitgefahren = false
                            hasUnsavedChanges = true
                        }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Speicherbutton
                fun speichern(unfertigWert: Boolean) {
                    scope.launch(Dispatchers.IO) {
                        val newId = eintrag?.id
                            ?: IdGenerator.generateId(
                                "Motorräder",
                                db.stadtverkehrDao()
                            )

                        val item = Motorrad(
                            id = newId,
                            gattung = gattung,
                            historisch = historisch,
                            autonom = autonom,
                            experimentell = experimentell,
                            militaer = militaer,
                            hersteller = hersteller,
                            modell = modell,
                            bauform = bauform,
                            ausruestung = ausruestung.joinToString(", "),
                            hubraum = hubraum,
                            landkfz = landkfz,
                            fahrzeugnummer = fahrzeugnummer,
                            kfz = kfz,
                            vin = vin,
                            eigenname = eigenname,
                            kilometerstand = kilometerstand,
                            einsatz = einsatz,
                            von = von,
                            nach = nach,
                            lackierung = lackierung,
                            betreiber = betreiber,
                            land = land,
                            ort = ort,
                            position = position,
                            status = status,
                            zustand = zustand,
                            link = link,
                            vermerk = vermerk,
                            tags = tagList.joinToString(" ") { "#$it" },
                            quelle = quelle,
                            exfahrzeugnummer = exfahrzeugnummer,
                            exbetreiber = exbetreiber,
                            unfertig = unfertigWert,
                            fremdeintrag = fremdeintrag,
                            datetime = datetime,
                            mitgefahren = mitgefahren,
                            ohr = ohr,
                            favorit = favorit,
                            bild = bild
                        )
                        db.motorradDao().upsert(item)

                        withContext(Dispatchers.Main) {
                            navController.popBackStack()
                        }
                    }
                }

                SaveSplitButton(
                    isEdit = isEdit,
                    unfertig = unfertig,
                    buttonColor = getSaveButtonColor(
                        mitgefahren = mitgefahren,
                        fremdeintrag = fremdeintrag,
                        defaultColor = OliveDark
                    ),
                    contentColor = Color.White,
                    onSave = {
                        speichern(unfertigWert = false)
                    },
                    onSaveUnfinished = {
                        speichern(unfertigWert = true)
                    }
                )
            }

            UnsavedChangesHandler(
                hasUnsavedChanges = hasUnsavedChanges,
                onNavigate = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun BusseForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "bus_${System.currentTimeMillis()}.jpg")
    }

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var modell by rememberSaveable { mutableStateOf("") }
    var rechtslenker by rememberSaveable { mutableStateOf(false) }
    var gelenk by rememberSaveable { mutableStateOf(false) }
    var gespann by rememberSaveable { mutableStateOf(false) }
    var doppeldecker by rememberSaveable { mutableStateOf(false) }
    var landkfz by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var eigenname by rememberSaveable { mutableStateOf("") }
    var kfz by rememberSaveable { mutableStateOf("") }
    var vin by rememberSaveable { mutableStateOf("") }
    var kilometerstand by rememberSaveable { mutableStateOf("") }
    var liniennummer by rememberSaveable { mutableStateOf("") }
    var zielanzeiger by rememberSaveable { mutableStateOf("") }
    var kursnummer by rememberSaveable { mutableStateOf("") }
    var ausruestung by rememberSaveable { mutableStateOf(setOf<String>()) }
    var lackierung by rememberSaveable { mutableStateOf("") }
    var einsatz by rememberSaveable { mutableStateOf("") }
    var fracht by rememberSaveable { mutableStateOf("") }
    var betreiber by rememberSaveable { mutableStateOf("") }
    var verbund by rememberSaveable { mutableStateOf("") }
    var subunternehmer by rememberSaveable { mutableStateOf("") }
    var von by rememberSaveable { mutableStateOf("") }
    var nach by rememberSaveable { mutableStateOf("") }
    var land by rememberSaveable {
        mutableStateOf(
            context.getSharedPreferences(
                "Einstellungen",
                Context.MODE_PRIVATE
            ).getString("standard_land", "") ?: ""
        )
    }
    var ort by rememberSaveable { mutableStateOf("") }
    var position by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("") }
    var zustand by rememberSaveable { mutableStateOf("") }
    var bild by rememberSaveable { mutableStateOf(listOf<String>()) }
    var link by rememberSaveable { mutableStateOf("") }
    var vermerk by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf("#") }
    var quelle by rememberSaveable { mutableStateOf("") }
    var exfahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var exbetreiber by rememberSaveable { mutableStateOf("") }
    var unfertig by rememberSaveable { mutableStateOf(false) }
    var fremdeintrag by rememberSaveable { mutableStateOf(false) }
    var datetime by rememberSaveable { mutableStateOf(getCurrentDateTime()) }
    var mitgefahren by rememberSaveable { mutableStateOf(false) }
    var sitzplatz by rememberSaveable { mutableStateOf("") }
    var ohr by rememberSaveable { mutableStateOf(false) }
    var favorit by rememberSaveable { mutableStateOf(false) }

    val liniennummerFromMenu = //Übernahme aus Durchgestrichene Linien
        navController.previousBackStackEntry
            ?.savedStateHandle
            ?.get<String>("liniennummer")

    LaunchedEffect(liniennummerFromMenu) {
        liniennummerFromMenu?.let {
            liniennummer = it
            navController.previousBackStackEntry
                ?.savedStateHandle
                ?.remove<String>("liniennummer")
        }
    }

    var hasUnsavedChanges by rememberSaveable { mutableStateOf(false) }
    var richtung by rememberSaveable { mutableStateOf("") }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var eintrag by remember { mutableStateOf<Busse?>(null) }
    val isEdit = id != null

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    val ausruestungString = ausruestung.joinToString(",")

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.busseDao().getById(id) }
        }
    }

    LaunchedEffect(eintrag) {
        eintrag?.let {
            gattung = it.gattung
            autonom = it.autonom
            experimentell = it.experimentell
            historisch = it.historisch
            hersteller = it.hersteller
            modell = it.modell
            rechtslenker = it.rechtslenker
            gelenk = it.gelenk
            doppeldecker = it.doppeldecker
            gespann = it.gespann
            landkfz = it.landkfz
            fahrzeugnummer = it.fahrzeugnummer
            eigenname = it.eigenname
            kfz = it.kfz
            vin = it.vin
            kilometerstand = it.kilometerstand
            liniennummer = it.liniennummer
            zielanzeiger = it.zielanzeiger
            von = it.von
            nach = it.nach
            kursnummer = it.kursnummer
            ausruestung = it.ausruestung
                .split(",")
                .map { s -> s.trim() }
                .filter { s -> s.isNotBlank() }
                .toSet()
            lackierung = it.lackierung
            einsatz = it.einsatz
            fracht = it.fracht
            betreiber = it.betreiber
            verbund = it.verbund
            subunternehmer = it.subunternehmer
            land = it.land
            ort = it.ort
            position = it.position
            status = it.status
            zustand = it.zustand
            link = it.link
            vermerk = it.vermerk
            quelle = it.quelle
            exfahrzeugnummer = it.exfahrzeugnummer
            exbetreiber = it.exbetreiber
            unfertig = it.unfertig
            fremdeintrag = it.fremdeintrag
            datetime = it.datetime
            bild = it.bild
            mitgefahren = it.mitgefahren
            sitzplatz = it.sitzplatz
            ohr = it.ohr
            favorit = it.favorit
            bild = it.bild
            // tags in die Liste aufsplitten
            tagList = it.tags.split(" ")
                .map { t -> t.removePrefix("#") }
                .filter { it.isNotBlank() }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (id == null) "Busse" else "Bearbeiten: Busse",
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Zurück",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SandDark
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            Text(
                "Kleinbus, O-Bus, rund um den Globus",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
            )

            Spacer(modifier = Modifier.height(8.dp))
            var offset by rememberSaveable { mutableIntStateOf(0) }
            var currentBus by remember { mutableStateOf<Busse?>(null) }

            LaunchedEffect(offset) {
                currentBus = withContext(Dispatchers.IO) {
                    db.busseDao().getPaged(1, offset).firstOrNull()
                }
            }

            if (id == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(offset) {
                            detectHorizontalDragGestures(
                                onDragEnd = {
                                    // hier ggf. Snap-Logik ergänzen
                                }
                            ) { change, dragAmount ->
                                change.consume()

                                val threshold = 20f // Pixel-Schwelle
                                if (dragAmount > threshold) { // rechts -> älter
                                    offset++
                                } else if (dragAmount < -threshold && offset > 0) { // links -> neuer
                                    offset--
                                }
                            }
                        }
                ) {
                    Button(
                        onClick = {
                            currentBus?.let {
                                gattung = it.gattung
                                autonom = it.autonom
                                hersteller = it.hersteller
                                modell = it.modell
                                rechtslenker = it.rechtslenker
                                gespann = it.gespann
                                landkfz = it.landkfz
                                liniennummer = it.liniennummer
                                einsatz = it.einsatz
                                betreiber = it.betreiber
                                verbund = it.verbund
                                subunternehmer = it.subunternehmer
                                land = it.land
                                ort = it.ort
                                position = it.position
                                status = it.status
                                zustand = it.zustand
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SandDark,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                append("")
                                if (currentBus == null) {
                                    append("Keine Vorlage vorhanden")
                                } else {
                                    when {
                                        !currentBus!!.hersteller.isNullOrBlank() && !currentBus!!.modell.isNullOrBlank() ->
                                            append("${currentBus!!.hersteller} ${currentBus!!.modell}")

                                        !currentBus!!.hersteller.isNullOrBlank() ->
                                            append(currentBus!!.hersteller)

                                        !currentBus!!.modell.isNullOrBlank() ->
                                            append(currentBus!!.modell)

                                        !currentBus!!.gattung.isNullOrBlank() ->
                                            append(currentBus!!.gattung)

                                        else ->
                                            append("Keine Vorlage vorhanden")
                                    }

                                    append(", ")

                                    when {
                                        !currentBus!!.position.isNullOrBlank() ->
                                            append(currentBus!!.position)

                                        !currentBus!!.ort.isNullOrBlank() ->
                                            append(currentBus!!.ort)

                                        !currentBus!!.status.isNullOrBlank() ->
                                            append(currentBus!!.status)
                                    }
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val gattungen = listOf(
                GattungsEintrag.TextEintrag("Bus (allg.)"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Busse"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Linienbus (allg.)"),
                GattungsEintrag.TextEintrag("Stadtbus"),
                GattungsEintrag.TextEintrag("Überlandbus"),
                GattungsEintrag.TextEintrag("Schulbus"),
                GattungsEintrag.TextEintrag("O-Bus"),
                GattungsEintrag.TextEintrag("Spurbus"),
                GattungsEintrag.TextEintrag("Midibus"),
                GattungsEintrag.TextEintrag("Kleinbus"),
                GattungsEintrag.TextEintrag("Fernbus"),
                GattungsEintrag.TextEintrag("Reisebus"),
                GattungsEintrag.TextEintrag("Touristik-Bus"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonstige"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Vorfeldbus"),
                GattungsEintrag.TextEintrag("Nightliner"),
                GattungsEintrag.TextEintrag("Kombinationsbus"),
                GattungsEintrag.TextEintrag("Amphibienbus"),
                GattungsEintrag.TextEintrag("Busanhänger (solo)"),
                GattungsEintrag.TextEintrag("Sonstiges"),
            )

            var expanded by remember { mutableStateOf(false) }
            var richtungManuell by remember { mutableStateOf(false) }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = SandDark)
            Spacer(modifier = Modifier.height(8.dp))
            BilderPicker(
                bild = bild,
                onBildHinzufuegen =
                    { pfad ->
                        bild = bild + pfad
                        hasUnsavedChanges = true
                    },
                onBildEntfernen = { pfad ->
                    bild = bild - pfad
                    hasUnsavedChanges = true
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = SandDark)
            Spacer(modifier = Modifier.height(8.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = gattung,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Gattung") },
                    trailingIcon = {
                        CompositionLocalProvider(
                            LocalContentColor provides Color.Gray
                        ) {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        }
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    textStyle = LocalTextStyle.current.copy(color = Color.White),
                    colors = StandardTextFieldColors
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    gattungen.forEach { eintrag ->
                        when (eintrag) {
                            is GattungsEintrag.TextEintrag -> DropdownMenuItem(
                                text = { Text(eintrag.text) },
                                onClick = {
                                    gattung = eintrag.text
                                    hasUnsavedChanges = true
                                    expanded = false
                                }
                            )

                            is GattungsEintrag.HeaderEintrag -> Text(
                                text = eintrag.title,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(
                                    start = 12.dp,
                                    top = 8.dp,
                                    bottom = 4.dp
                                ),
                                color = SandDark
                            )

                            is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                thickness = 2.dp,
                                color = SandDark
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(8.dp)
            ) {
                FilterTag(
                    label = "🤖 Autonom",
                    selected = autonom,
                    onClick = { autonom = !autonom },
                    selectedColor = SandDark
                )

                FilterTag(
                    label = "🎩 Historisch",
                    selected = historisch,
                    onClick = { historisch = !historisch },
                    selectedColor = SandDark
                )

                FilterTag(
                    label = "📐 Prototyp",
                    selected = experimentell,
                    onClick = { experimentell = !experimentell },
                    selectedColor = SandDark
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(8.dp)
            ) {
                FilterTag(
                    label = "Gelenkbus",
                    selected = gelenk,
                    onClick = { gelenk = !gelenk },
                    selectedColor = SandDark
                )

                FilterTag(
                    label = "Doppeldecker",
                    selected = doppeldecker,
                    onClick = { doppeldecker = !doppeldecker },
                    selectedColor = SandDark
                )

                FilterTag(
                    label = "Rechtslenker",
                    selected = rechtslenker,
                    onClick = { rechtslenker = !rechtslenker },
                    selectedColor = SandDark,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = hersteller,
                    onValueChange = {
                        hersteller = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Hersteller") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = modell,
                    onValueChange = {
                        modell = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Modell") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, SandDark, RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {

                Row(modifier = Modifier.fillMaxWidth()) {
                    CustomTextField(
                        fahrzeugnummer,
                        {
                            fahrzeugnummer = it
                            hasUnsavedChanges = true
                        },
                        { Text("\uD83D\uDD22 Fahrzeugnummer") },
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    CustomTextField(
                        eigenname,
                        {
                            eigenname = it
                            hasUnsavedChanges = true
                        },
                        { Text("\uD83D\uDD20 Eigenname") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                KfzKennzeichenVorlage(
                    landkfz = landkfz,
                    kfz = kfz,
                    onLandkfzChange = { landkfz = it },
                    onKfzChange = { kfz = it },
                    onChanged = { hasUnsavedChanges = true }
                )

                Spacer(modifier = Modifier.height(8.dp))

                var farbpaletteGeoeffnet by remember { mutableStateOf(false) }
                val ausgewaehlteFarben = remember { mutableStateListOf<String>() }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CustomTextField(
                        value = lackierung,
                        onValueChange = {
                            lackierung = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("💅 Lackierung/Werbung") },
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = { farbpaletteGeoeffnet = true }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = "Lackfarbe auswählen"
                        )
                    }
                }

                if (farbpaletteGeoeffnet) {
                    ColorPalettePicker(
                        selectedColors = ausgewaehlteFarben,
                        hersteller = hersteller,
                        betreiber = betreiber,
                        onSelectionChanged = { farben ->
                            lackierung = farben.joinToString(", ")
                            hasUnsavedChanges = true
                        },
                        onDismiss = {
                            farbpaletteGeoeffnet = false
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, SandDark, RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {

                FilterTag(
                    label = "Personenanhänger",
                    selected = gespann,
                    onClick = { gespann = !gespann },
                    selectedColor = SandDark,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = liniennummer,
                    onValueChange = {
                        liniennummer = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Linie") },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Amber.copy(alpha = 0.02f),
                        unfocusedContainerColor = Amber.copy(alpha = 0.02f),
                        focusedBorderColor = Amber,
                        unfocusedBorderColor = Amber.copy(alpha = 0.5f),
                        focusedTextColor = Amber,
                        unfocusedTextColor = Amber,
                        cursorColor = Amber,
                        focusedLabelColor = Amber,
                        unfocusedLabelColor = Amber.copy(alpha = 0.5f)
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))

                CustomTextField(
                    value = zielanzeiger,
                    onValueChange = { text ->
                        zielanzeiger = text

                        if (!richtungManuell) {
                            val hatUnerlaubteSonderzeichen =
                                Regex("[^\\p{L}\\p{N}\\s.()/\\-]").containsMatchIn(text)

                            val istIgnoriert =
                                zaIgnore.any { it.equals(text, ignoreCase = true) }

                            val enthaelt =
                                Regex(
                                    "\\b(endet|SEV|Schienenersatzverkehr|Ersatzverkehr|Replacement|Shuttle|Sonderbus|Reinigung)\\b",
                                    RegexOption.IGNORE_CASE
                                ).containsMatchIn(text)

                            if (!hatUnerlaubteSonderzeichen && !istIgnoriert && !enthaelt) {
                                nach = text
                            } else {
                                nach = ""
                            }
                        }
                        hasUnsavedChanges = true
                    },
                    label = { Text("Zielanzeiger") },
                    modifier = Modifier.weight(2f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Amber.copy(alpha = 0.02f),
                        unfocusedContainerColor = Amber.copy(alpha = 0.02f),
                        focusedBorderColor = Amber,
                        unfocusedBorderColor = Amber.copy(alpha = 0.5f),
                        focusedTextColor = Amber,
                        unfocusedTextColor = Amber,
                        cursorColor = Amber,
                        focusedLabelColor = Amber,
                        unfocusedLabelColor = Amber.copy(alpha = 0.5f)
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = kursnummer,
                    onValueChange = {
                        kursnummer = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Kurs") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val einsatzOptionen = listOf(
                "Linienfernverkehr",
                "Liniennahverkehr",
                "On-Demand-Verkehr",
                "Schienenersatzverkehr",
                "Werksverkehr",
                "Shuttleverkehr",
                "Charterverkehr",
                "Tourbus",
                "Touristikverkehr",
                "Mobile Einrichtung",
                "Fahrschule",
                "Ausstellungsstück",
                "Testbetrieb",
                "Kein Betrieb vorgesehen",
                "Sonstiges",
                "Unbekannt"
            )

            EinheitlichesDropdown(
                label = "Einsatzzweck",
                options = einsatzOptionen,
                selectedOption = einsatz,
                onOptionSelected = {
                    einsatz = it
                    hasUnsavedChanges = true
                }
            )
            Spacer(modifier = Modifier.height(8.dp))

            val ausruestungOptionen = listOf(
                "Gepäckanhänger",
                "Fahrradanhänger",
                "Fahrradträger vorne",
                "Fahrradträger hinten",
                "Schneeketten",
                "Sonstiges",
                "Keine Ausrüstung",
                "Unbekannt"
            )

            MultiDropdown(
                label = "\uD83E\uDDF0 Ausrüstung",
                options = ausruestungOptionen,
                selectedOptions = ausruestung,
                onSelectionChange = {
                    ausruestung = it
                    hasUnsavedChanges = true
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = betreiber,
                    onValueChange = {
                        betreiber = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Betreiber/Marke") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = verbund,
                    onValueChange = {
                        verbund = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Verbund") },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = SandDark)
            Spacer(modifier = Modifier.height(2.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = von,
                    onValueChange = {
                        von = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Fahrt von") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = nach,
                    onValueChange = { text ->
                        // Wenn das Feld noch nicht manuell editiert wurde, den alten Text komplett ersetzen
                        if (!richtungManuell) {
                            nach = text.lastOrNull()?.toString() ?: ""
                            richtungManuell = true
                        } else {
                            nach = text
                        }
                    },
                    label = { Text("Fahrt nach") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(
                value = land,
                onValueChange = {
                    land = it
                    hasUnsavedChanges = true
                },
                label = { Text("\uD83C\uDF0F Land") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = ort,
                    onValueChange = {
                        ort = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDDFA Ort") },
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                HaltMitPlusCode(
                    position = position,
                    onPositionChange = { position = it },
                    isEdit = isEdit,
                    gpsIconAnzeigen = gpsIconAnzeigen.value,
                    label = "\uD83D\uDCCD Halt/Position",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            val statusOptionen = listOf(
                "Fährt",
                "Steht (aktiv)",
                "Fahrgastwechsel",
                "In Bereitschaft",
                "Wird geladen/getankt",
                "Inaktiv",
                "Wird gewaschen/gereinigt",
                "Abgestellt",
                "Ausgemustert",
                "Verunfallt",
                "Wird evakuiert",
                "Werkstattaufenthalt",
                "Wird transportiert",
                "Sonstiges",
                "Unbekannt"
            )

            val zustandOptionen = listOf(
                "Neuwertig",
                "Normale Nutzung",
                "Beschädigt, fahrfähig",
                "Beschädigt",
                "Brennt",
                "Irreparabel beschädigt",
                "Sonstiges",
                "Unbekannt"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EinheitlichesDropdown(
                    modifier = Modifier.weight(1f),
                    label = "Status",
                    options = statusOptionen,
                    selectedOption = status,
                    onOptionSelected = {
                        status = it
                        hasUnsavedChanges = true
                    }
                )

                EinheitlichesDropdown(
                    modifier = Modifier.weight(1f),
                    label = "Zustand",
                    options = zustandOptionen,
                    selectedOption = zustand,
                    onOptionSelected = {
                        zustand = it
                        hasUnsavedChanges = true
                    }
                )
            }

            if (mitgefahren) {
                Spacer(modifier = Modifier.height(8.dp))

                CustomTextField(
                    value = sitzplatz,
                    onValueChange = {
                        sitzplatz = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDCBA Sitzplatz") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Green,
                        unfocusedBorderColor = Green.copy(alpha = 0.5f),
                        cursorColor = Green,
                        focusedLabelColor = Green,
                        unfocusedLabelColor = Green.copy(alpha = 0.5f),
                        focusedTextColor = White,
                        unfocusedTextColor = White,
                    )
                )
            }

            LaunchedEffect(mitgefahren) {
                if (!mitgefahren && sitzplatz.isNotEmpty()) {
                    sitzplatz = ""
                    hasUnsavedChanges = true
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            VermerkDatumUndOptionen(
                vermerk = vermerk,
                onVermerkChange = { vermerk = it },

                datetime = datetime,
                onDatetimeChange = { datetime = it },

                mitgefahren = mitgefahren,
                onMitgefahrenChange = { mitgefahren = it },

                favorit = favorit,
                onFavoritChange = { favorit = it },

                onMitgefahrenReset = {
                    fremdeintrag = false
                    ohr = false
                },

                weitereFelderImmer = weitereFelderImmer,
                weitereFelder = weitereFelder,
                onWeitereFelderChange = { weitereFelder = it },

                isEdit = isEdit,
                onUnsavedChanges = { hasUnsavedChanges = true }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Aufklappbarer Bereich für selten genutzte Felder
            AnimatedVisibility(visible = weitereFelder) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val allowedVinChars = "0123456789ABCDEFGHJKLMNPRSTUVWXYZ"
                    val vinRegex = Regex("^[A-HJ-NPR-Z0-9]{17}$", RegexOption.IGNORE_CASE)
                    val vinError = vin.isNotEmpty() && !vinRegex.matches(vin)

                    var currentInput by rememberSaveable { mutableStateOf("") }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        tagList.forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .background(Color.Gray, RoundedCornerShape(8.dp))
                                    .clickable {
                                        tagList = tagList - tag
                                        tags = tagList.joinToString(" ", prefix = "#") { it }
                                        hasUnsavedChanges = true
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(text = "#$tag", color = Color.White)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = currentInput,
                        onValueChange = { input ->
                            currentInput = input.lowercase().filter { it.isLetterOrDigit() }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(color = Color.LightGray),
                        placeholder = { Text("#tags", color = Color.Gray) },
                        colors = StandardTextFieldColors,
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (currentInput.isNotBlank()) {
                                    tagList = tagList + currentInput
                                    currentInput = ""
                                    hasUnsavedChanges = true
                                    tags =
                                        tagList.joinToString(
                                            " ",
                                            prefix = "#",
                                            transform = { it })
                                }
                            }
                        )
                    )

                    CustomTextField(
                        value = quelle,
                        onValueChange = {
                            quelle = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("👁 Quellenangabe") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    CustomTextField(subunternehmer, {
                        subunternehmer = it
                        hasUnsavedChanges = true
                    }, { Text("Ausführendes Unternehmen") })

                    CustomTextField(fracht, {
                        fracht = it
                        hasUnsavedChanges = true
                    }, { Text("\uD83D\uDCE6 Fracht") })

                    CustomTextField(link, {
                        link = it
                        hasUnsavedChanges = true
                    }, { Text("🌐 Webseite des Fahrzeugs") })

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CustomTextField(
                            value = vin,
                            onValueChange = { input ->
                                val cleaned = input.uppercase().filter { it in allowedVinChars }
                                if (cleaned.length <= 17) vin = cleaned
                                hasUnsavedChanges = true
                            },
                            label = { Text("FIN") },
                            isError = vinError,
                            modifier = Modifier.weight(1f)
                        )

                        CustomTextField(
                            value = kilometerstand,
                            onValueChange = {
                                kilometerstand = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("Fahrleistung") },
                            placeholder = { Text("km/mi/h/...") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (vinError) {
                        Text(
                            text = "Muss 17 Zeichen enthalten",
                            color = Violet,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 2.dp, start = 4.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CustomTextField(
                            value = exfahrzeugnummer,
                            onValueChange = {
                                exfahrzeugnummer = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("Ex-Fahrzeugnummer") },
                            modifier = Modifier.weight(1f)
                        )

                        CustomTextField(
                            value = exbetreiber,
                            onValueChange = {
                                exbetreiber = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("Ex-Betreiber") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    FremdeintragOhrTags(
                        fremdeintrag = fremdeintrag,
                        onFremdeintragChange = {
                            fremdeintrag = it
                            if (it) mitgefahren = false
                            hasUnsavedChanges = true
                        },
                        ohr = ohr,
                        onOhrChange = {
                            ohr = it
                            if (it) mitgefahren = false
                            hasUnsavedChanges = true
                        }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Speicherbutton
                fun speichern(unfertigWert: Boolean) {
                    scope.launch(Dispatchers.IO) {
                        val newId = eintrag?.id
                            ?: IdGenerator.generateId("Busse", db.busseDao())

                        val item = Busse(
                            id = newId,
                            gattung = gattung,
                            autonom = autonom,
                            experimentell = experimentell,
                            historisch = historisch,
                            hersteller = hersteller,
                            modell = modell,
                            rechtslenker = rechtslenker,
                            gelenk = gelenk,
                            doppeldecker = doppeldecker,
                            gespann = gespann,
                            landkfz = landkfz,
                            fahrzeugnummer = fahrzeugnummer,
                            eigenname = eigenname,
                            kfz = kfz,
                            vin = vin,
                            kilometerstand = kilometerstand,
                            liniennummer = liniennummer,
                            zielanzeiger = zielanzeiger,
                            von = von,
                            nach = nach,
                            kursnummer = kursnummer,
                            ausruestung = ausruestung.joinToString(", "),
                            lackierung = lackierung,
                            einsatz = einsatz,
                            fracht = fracht,
                            betreiber = betreiber,
                            verbund = verbund,
                            subunternehmer = subunternehmer,
                            land = land,
                            ort = ort,
                            position = position,
                            status = status,
                            zustand = zustand,
                            link = link,
                            vermerk = vermerk,
                            tags = tagList.joinToString(" ") { "#$it" },
                            quelle = quelle,
                            exfahrzeugnummer = exfahrzeugnummer,
                            exbetreiber = exbetreiber,
                            unfertig = unfertigWert,
                            fremdeintrag = fremdeintrag,
                            mitgefahren = mitgefahren,
                            sitzplatz = sitzplatz,
                            ohr = ohr,
                            datetime = datetime,
                            favorit = favorit,
                            bild = bild
                        )
                        db.busseDao().upsert(item)

                        withContext(Dispatchers.Main) {
                            navController.popBackStack()
                        }
                    }
                }

                SaveSplitButton(
                    isEdit = isEdit,
                    unfertig = unfertig,
                    buttonColor = getSaveButtonColor(
                        mitgefahren = mitgefahren,
                        fremdeintrag = fremdeintrag,
                        defaultColor = SandDark
                    ),
                    contentColor = Color.White,
                    onSave = {
                        speichern(unfertigWert = false)
                    },
                    onSaveUnfinished = {
                        speichern(unfertigWert = true)
                    }
                )
            }
            UnsavedChangesHandler(
                hasUnsavedChanges = hasUnsavedChanges,
                onNavigate = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun BikesForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "bike_${System.currentTimeMillis()}.jpg")
    }

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var motor by rememberSaveable { mutableStateOf(true) }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var modell by rememberSaveable { mutableStateOf("") }
    var bauform by rememberSaveable { mutableStateOf("") }
    var tandem by rememberSaveable { mutableStateOf(false) }
    var fahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var ausruestung by rememberSaveable { mutableStateOf(setOf<String>()) }
    var eigenname by rememberSaveable { mutableStateOf("") }
    var seriennummer by rememberSaveable { mutableStateOf("") }
    var schaltung by rememberSaveable { mutableStateOf("") }
    var lackierung by rememberSaveable { mutableStateOf("") }
    var betreiber by rememberSaveable { mutableStateOf("") }
    var dealer by rememberSaveable { mutableStateOf("") }
    var frachten by remember { mutableStateOf<Set<String>>(emptySet()) }
    var einsatz by rememberSaveable { mutableStateOf("") }
    var von by rememberSaveable { mutableStateOf("") }
    var nach by rememberSaveable { mutableStateOf("") }
    var land by rememberSaveable {
        mutableStateOf(
            context.getSharedPreferences(
                "Einstellungen",
                Context.MODE_PRIVATE
            ).getString("standard_land", "") ?: ""
        )
    }
    var ort by rememberSaveable { mutableStateOf("") }
    var position by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("") }
    var zustand by rememberSaveable { mutableStateOf("") }
    var bild by rememberSaveable { mutableStateOf(listOf<String>()) }
    var link by rememberSaveable { mutableStateOf("") }
    var vermerk by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf("#") }
    var quelle by rememberSaveable { mutableStateOf("") }
    var exfahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var exbetreiber by rememberSaveable { mutableStateOf("") }
    var unfertig by rememberSaveable { mutableStateOf(false) }
    var fremdeintrag by rememberSaveable { mutableStateOf(false) }
    var datetime by rememberSaveable { mutableStateOf(getCurrentDateTime()) }
    var mitgefahren by rememberSaveable { mutableStateOf(false) }
    var ohr by rememberSaveable { mutableStateOf(false) }
    var favorit by rememberSaveable { mutableStateOf(false) }

    var hasUnsavedChanges by rememberSaveable { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var eintrag by remember { mutableStateOf<Bikes?>(null) }
    val isEdit = id != null

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    val ausruestungString = ausruestung.joinToString(",")

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.bikesDao().getById(id) }
        }
    }

    LaunchedEffect(eintrag) {
        eintrag?.let {
            gattung = it.gattung
            autonom = it.autonom
            experimentell = it.experimentell
            historisch = it.historisch
            motor = it.motor
            hersteller = it.hersteller
            modell = it.modell
            bauform = it.bauform
            tandem = it.tandem
            ausruestung = it.ausruestung
                .split(",")
                .map { s -> s.trim() }
                .filter { s -> s.isNotBlank() }
                .toSet()
            schaltung = it.schaltung
            fahrzeugnummer = it.fahrzeugnummer
            eigenname = it.eigenname
            seriennummer = it.seriennummer
            lackierung = it.lackierung
            frachten = it.fracht
                .split(",")
                .map { s -> s.trim() }
                .filter { s -> s.isNotBlank() }
                .toSet()
            seriennummer = it.seriennummer
            betreiber = it.betreiber
            dealer = it.dealer
            von = it.von
            nach = it.nach
            land = it.land
            ort = it.ort
            position = it.position
            status = it.status
            zustand = it.zustand
            link = it.link
            vermerk = it.vermerk
            quelle = it.quelle
            exfahrzeugnummer = it.exfahrzeugnummer
            exbetreiber = it.exbetreiber
            unfertig = it.unfertig
            fremdeintrag = it.fremdeintrag
            datetime = it.datetime
            mitgefahren = it.mitgefahren
            ohr = it.ohr
            favorit = it.favorit
            bild = it.bild
            // tags in die Liste aufsplitten
            tagList = it.tags.split(" ")
                .map { t -> t.removePrefix("#") }
                .filter { it.isNotBlank() }
        }
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (id == null) "Fahrräder" else "Bearbeiten: Fahrräder",
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Zurück",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OliveDarker
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            Text(
                "Renner, Holländer, Cargobikes",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
            )

            Spacer(modifier = Modifier.height(8.dp))

            var offset by rememberSaveable { mutableIntStateOf(0) }
            var currentBikes by remember { mutableStateOf<Bikes?>(null) }

            LaunchedEffect(offset) {
                currentBikes = withContext(Dispatchers.IO) {
                    db.bikesDao().getPaged(1, offset).firstOrNull()
                }
            }

            if (id == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(offset) {
                            detectHorizontalDragGestures { change, dragAmount ->
                                change.consume()
                                val threshold = 20f
                                if (dragAmount > threshold) offset++        // rechts -> älter
                                else if (dragAmount < -threshold && offset > 0) offset-- // links -> neuer
                            }
                        }
                ) {
                    Button(
                        onClick = {
                            currentBikes?.let {
                                gattung = it.gattung
                                motor = it.motor
                                hersteller = it.hersteller
                                modell = it.modell
                                bauform = it.bauform
                                tandem = it.tandem
                                schaltung = it.schaltung
                                betreiber = it.betreiber
                                von = it.von
                                nach = it.nach
                                land = it.land
                                ort = it.ort
                                position = it.position
                                status = it.status
                                zustand = it.zustand
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OliveDarker,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                val entry = currentBikes
                                if (entry == null) {
                                    append("Keine Vorlage vorhanden")
                                } else {
                                    when {
                                        !entry.hersteller.isNullOrBlank() && !entry.modell.isNullOrBlank() ->
                                            append("${entry.hersteller} ${entry.modell}")

                                        !entry.hersteller.isNullOrBlank() -> append(entry.hersteller)
                                        !entry.modell.isNullOrBlank() -> append(entry.modell)
                                        !entry.gattung.isNullOrBlank() -> append(entry.gattung)
                                    }
                                    if (!entry.position.isNullOrBlank() || !entry.ort.isNullOrBlank() || !entry.status.isNullOrBlank()) {
                                        append(", ")
                                        when {
                                            !entry.position.isNullOrBlank() -> append(entry.position)
                                            !entry.ort.isNullOrBlank() -> append(entry.ort)
                                            !entry.status.isNullOrBlank() -> append(entry.status)
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val gattungen = listOf(
                GattungsEintrag.TextEintrag("Fahrrad (allg.)"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Straßenräder"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Reiserad"),
                GattungsEintrag.TextEintrag("Cityrad"),
                GattungsEintrag.TextEintrag("Trekkingrad"),
                GattungsEintrag.TextEintrag("Hollandrad"),
                GattungsEintrag.TextEintrag("Kompaktrad"),
                GattungsEintrag.TextEintrag("Klapprad"),
                GattungsEintrag.TextEintrag("Liegerad"),
                GattungsEintrag.TextEintrag("Fixie"),
                GattungsEintrag.TextEintrag("Lastenrad"),
                GattungsEintrag.TextEintrag("Postfahrrad"),
                GattungsEintrag.TextEintrag("Bäckerrad"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sporträder"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Rennrad"),
                GattungsEintrag.TextEintrag("BMX"),
                GattungsEintrag.TextEintrag("Fully-Mountainbike"),
                GattungsEintrag.TextEintrag("Hardtail-Mountainbike"),
                GattungsEintrag.TextEintrag("Gravelbike"),
                GattungsEintrag.TextEintrag("Bahnrad"),
                GattungsEintrag.TextEintrag("Fatbike"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Drei- und Vierräder"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Dreirad (allg.)"),
                GattungsEintrag.TextEintrag("Rikscha"),
                GattungsEintrag.TextEintrag("Velomobil"),
                GattungsEintrag.TextEintrag("Vierrad (allg.)"),
                GattungsEintrag.TextEintrag("Velocar"),
                GattungsEintrag.TextEintrag("Handbike"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonstige"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("ConferenceBike"),
                GattungsEintrag.TextEintrag("Thekenfahrrad"),
                GattungsEintrag.TextEintrag("Hochfahrrad"),
                GattungsEintrag.TextEintrag("Draisine (Laufmaschine)"),
                GattungsEintrag.TextEintrag("Kinderrad"),
                GattungsEintrag.TextEintrag("Laufrad"),
                GattungsEintrag.TextEintrag("Stepperbike"),
                GattungsEintrag.TextEintrag("Sonstiges"),
            )

            var expanded by remember { mutableStateOf(false) }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = OliveDarker)
            Spacer(modifier = Modifier.height(8.dp))
            BilderPicker(
                bild = bild,
                onBildHinzufuegen =
                    { pfad ->
                        bild = bild + pfad
                        hasUnsavedChanges = true
                    },
                onBildEntfernen = { pfad ->
                    bild = bild - pfad
                    hasUnsavedChanges = true
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = OliveDarker)
            Spacer(modifier = Modifier.height(8.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = gattung,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Gattung") },
                    trailingIcon = {
                        CompositionLocalProvider(
                            LocalContentColor provides Color.Gray
                        ) {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        }
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    textStyle = LocalTextStyle.current.copy(color = Color.White),
                    colors = StandardTextFieldColors
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    gattungen.forEach { eintrag ->
                        when (eintrag) {
                            is GattungsEintrag.TextEintrag -> DropdownMenuItem(
                                text = { Text(eintrag.text) },
                                onClick = {
                                    gattung = eintrag.text
                                    hasUnsavedChanges = true
                                    expanded = false
                                }
                            )

                            is GattungsEintrag.HeaderEintrag -> Text(
                                text = eintrag.title,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(
                                    start = 12.dp,
                                    top = 8.dp,
                                    bottom = 4.dp
                                ),
                                color = OliveDarker
                            )

                            is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                thickness = 2.dp,
                                color = OliveDarker
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(8.dp)
            ) {
                FilterTag(
                    label = "🎩 Historisch",
                    selected = historisch,
                    onClick = { historisch = !historisch },
                    selectedColor = OliveDarker,
                )

                FilterTag(
                    label = "📐 Prototyp",
                    selected = experimentell,
                    onClick = { experimentell = !experimentell },
                    selectedColor = OliveDarker,
                )

                FilterTag(
                    label = "⚡\uFE0F E-Bike",
                    selected = motor,
                    onClick = { motor = !motor },
                    selectedColor = Yellow,
                    selectedTextColor = Color.Black
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(8.dp)
            ) {
                FilterTag(
                    label = "Tandem",
                    selected = tandem,
                    onClick = { tandem = !tandem },
                    selectedColor = OliveDarker
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = hersteller,
                    onValueChange = {
                        hersteller = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Hersteller") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = modell,
                    onValueChange = {
                        modell = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Modell") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                val bauformOptionen = listOf(
                    "Diamant",
                    "Trapez",
                    "Mixte",
                    "Wave",
                    "Schwanenhals",
                    "Tiefeinsteiger",
                    "Long John",
                    "Short John",
                    "Filibus",
                    "Long Diamond",
                    "Longtail",
                    "Pedersen",
                    "Delta Trike",
                    "Tadpole Trike",
                    "Quad",
                    "Sonstige",
                    "Unbekannt"
                )

                EinheitlichesDropdown(
                    label = "Rahmenform",
                    options = bauformOptionen,
                    selectedOption = bauform,
                    onOptionSelected = { bauform = it },
                    modifier = Modifier.weight(1f)
                )

                val schaltungOptionen = listOf(
                    "Nabenschaltung",
                    "Stufenlose Nabenschaltung",
                    "Kettenschaltung",
                    "Naben-/Kettenschaltung",
                    "Tretlagerschaltung",
                    "Singlespeed",
                    "Sonstige",
                    "Unbekannt"
                )

                EinheitlichesDropdown(
                    label = "Schaltung",
                    options = schaltungOptionen,
                    selectedOption = schaltung,
                    onOptionSelected = { schaltung = it },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val ausruestungOptionen = listOf(
                "Kindersitz",
                "Babyschale",
                "Hundekorb",
                "Anhängerkupplung Rahmen",
                "Anhängerkupplung Achse",
                "Anhängerkupplung Gepäckträger",
                "Anhänger Kindertransport",
                "Anhänger Hundetransport",
                "Anhänger Lastentransport",
                "Blinkeranlage",
                "Spikereifen",
                "Stützräder",
                "Sonstiges",
                "Keine spezielle Ausüstung",
                "Unbekannt"
            )

            MultiDropdown(
                label = "\uD83E\uDDF0 Ausrüstung",
                options = ausruestungOptionen,
                selectedOptions = ausruestung,
                onSelectionChange = {
                    ausruestung = it
                    hasUnsavedChanges = true
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            var farbpaletteGeoeffnet by remember { mutableStateOf(false) }
            val ausgewaehlteFarben = remember { mutableStateListOf<String>() }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                CustomTextField(
                    value = lackierung,
                    onValueChange = {
                        lackierung = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("💅 Lackierung/Werbung") },
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = { farbpaletteGeoeffnet = true }
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = "Lackfarbe auswählen"
                    )
                }
            }

            if (farbpaletteGeoeffnet) {
                ColorPalettePicker(
                    selectedColors = ausgewaehlteFarben,
                    hersteller = hersteller,
                    betreiber = betreiber,
                    onSelectionChanged = { farben ->
                        lackierung = farben.joinToString(", ")
                        hasUnsavedChanges = true
                    },
                    onDismiss = {
                        farbpaletteGeoeffnet = false
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = betreiber,
                    onValueChange = {
                        betreiber = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Betreiber") },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = dealer,
                    onValueChange = {
                        dealer = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Händler") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = OliveDarker)
            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = von,
                    onValueChange = {
                        von = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Fahrt von") },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = nach,
                    onValueChange = {
                        nach = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Fahrt nach") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(
                value = land,
                onValueChange = {
                    land = it
                    hasUnsavedChanges = true
                },
                label = { Text("\uD83C\uDF0F Land") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = ort,
                    onValueChange = {
                        ort = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDDFA Ort") },
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                HaltMitPlusCode(
                    position = position,
                    onPositionChange = { position = it },
                    isEdit = isEdit,
                    gpsIconAnzeigen = gpsIconAnzeigen.value,
                    label = "\uD83D\uDCCD Position",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val statusOptionen = listOf(
                "Fährt",
                "Steht (aktiv)",
                "Wird geladen",
                "Wird geschoben",
                "Wird beladen",
                "Wird entladen",
                "Wird gewaschen/gereinigt",
                "Abgestellt",
                "Liegt",
                "Ausgemustert",
                "Verunfallt",
                "Werkstattaufenthalt",
                "Wird transportiert",
                "Sonstiges",
                "Unbekannt"
            )

            val zustandOptionen = listOf(
                "Neuwertig",
                "Normale Nutzung",
                "Beschädigt, fahrfähig",
                "Beschädigt",
                "Brennt",
                "Irreparabel beschädigt",
                "Sonstiges",
                "Unbekannt"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EinheitlichesDropdown(
                    modifier = Modifier.weight(1f),
                    label = "Status",
                    options = statusOptionen,
                    selectedOption = status,
                    onOptionSelected = {
                        status = it
                        hasUnsavedChanges = true
                    }
                )

                EinheitlichesDropdown(
                    modifier = Modifier.weight(1f),
                    label = "Zustand",
                    options = zustandOptionen,
                    selectedOption = zustand,
                    onOptionSelected = {
                        zustand = it
                        hasUnsavedChanges = true
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            VermerkDatumUndOptionen(
                vermerk = vermerk,
                onVermerkChange = { vermerk = it },

                datetime = datetime,
                onDatetimeChange = { datetime = it },

                mitgefahren = mitgefahren,
                onMitgefahrenChange = { mitgefahren = it },

                favorit = favorit,
                onFavoritChange = { favorit = it },

                onMitgefahrenReset = {
                    fremdeintrag = false
                    ohr = false
                },

                weitereFelderImmer = weitereFelderImmer,
                weitereFelder = weitereFelder,
                onWeitereFelderChange = { weitereFelder = it },

                isEdit = isEdit,
                onUnsavedChanges = { hasUnsavedChanges = true }
            )

            Spacer(modifier = Modifier.height(8.dp))

// Aufklappbarer Bereich
            AnimatedVisibility(visible = weitereFelder) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    var currentInput by rememberSaveable { mutableStateOf("") }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        tagList.forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .background(Color.Gray, RoundedCornerShape(8.dp))
                                    .clickable {
                                        tagList = tagList - tag
                                        tags =
                                            tagList.joinToString(" ", prefix = "#") { it }
                                        hasUnsavedChanges = true
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(text = "#$tag", color = Color.White)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = currentInput,
                        onValueChange = { input ->
                            currentInput = input.lowercase().filter { it.isLetterOrDigit() }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(color = Color.LightGray),
                        placeholder = { Text("#tags", color = Color.Gray) },
                        colors = StandardTextFieldColors,
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (currentInput.isNotBlank()) {
                                    tagList = tagList + currentInput
                                    currentInput = ""
                                    hasUnsavedChanges = true
                                    tags =
                                        tagList.joinToString(
                                            " ",
                                            prefix = "#",
                                            transform = { it })
                                }
                            }
                        )
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(8.dp)
                    ) {
                        FilterTag(
                            label = "🤖 Autonom",
                            selected = autonom,
                            onClick = { autonom = !autonom },
                            selectedColor = OliveDarker
                        )
                    }

                    CustomTextField(
                        value = quelle,
                        onValueChange = {
                            quelle = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("👁 Quellenangabe") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    CustomTextField(link, {
                        link = it
                        hasUnsavedChanges = true
                    }, { Text("🌐 Webseite des Rades") })

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CustomTextField(
                            fahrzeugnummer, {
                                fahrzeugnummer = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("\uD83D\uDD22 Fahrzeugnummer") },
                            modifier = Modifier.weight(1f)
                        )

                        CustomTextField(
                            eigenname, {
                                eigenname = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("\uD83D\uDD20 Eigenname") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    val frachtOptionen = listOf(
                        "Kind(er)",
                        "Hund(e)",
                        "Lebensmittel",
                        "Briefe",
                        "Pakete",
                        "Baumaterialien",
                        "Medizinische Güter",
                        "Abfall",
                        "Schwerlast",
                        "Verschiedenes",
                        "Sonstige",
                        "Unbeladen",
                        "Keine Transportmöglichkeit",
                        "Unbekannt"
                    )

                    MultiDropdown(
                        label = "\uD83D\uDCE6 Fracht",
                        options = frachtOptionen,
                        selectedOptions = frachten,
                        onSelectionChange = {
                            frachten = it
                            hasUnsavedChanges = true
                        }
                    )

                    CustomTextField(
                        seriennummer,
                        onValueChange = {
                            seriennummer = it
                            hasUnsavedChanges = true
                        },
                        { Text("Seriennummer") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CustomTextField(
                            value = exfahrzeugnummer,
                            onValueChange = {
                                exfahrzeugnummer = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("Ex-Fahrzeugnummer") },
                            modifier = Modifier.weight(1f)
                        )

                        CustomTextField(
                            value = exbetreiber,
                            onValueChange = {
                                exbetreiber = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("Ex-Betreiber") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    FremdeintragOhrTags(
                        fremdeintrag = fremdeintrag,
                        onFremdeintragChange = {
                            fremdeintrag = it
                            if (it) mitgefahren = false
                            hasUnsavedChanges = true
                        },
                        ohr = ohr,
                        onOhrChange = {
                            ohr = it
                            if (it) mitgefahren = false
                            hasUnsavedChanges = true
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Speichern-Button links
                fun speichern(unfertigWert: Boolean) {
                    scope.launch(Dispatchers.IO) {
                        val newId = eintrag?.id
                            ?: IdGenerator.generateId("Fahrräder", db.bikesDao())

                        val item = Bikes(
                            id = newId,
                            gattung = gattung,
                            historisch = historisch,
                            autonom = autonom,
                            experimentell = experimentell,
                            motor = motor,
                            schaltung = schaltung,
                            hersteller = hersteller,
                            modell = modell,
                            bauform = bauform,
                            tandem = tandem,
                            ausruestung = ausruestung.joinToString(", "),
                            fahrzeugnummer = fahrzeugnummer,
                            eigenname = eigenname,
                            seriennummer = seriennummer,
                            lackierung = lackierung,
                            betreiber = betreiber,
                            dealer = dealer,
                            fracht = frachten.joinToString(", "),
                            einsatz = einsatz,
                            von = von,
                            nach = nach,
                            land = land,
                            ort = ort,
                            position = position,
                            status = status,
                            zustand = zustand,
                            link = link,
                            vermerk = vermerk,
                            tags = tagList.joinToString(" ") { "#$it" },
                            quelle = quelle,
                            exfahrzeugnummer = exfahrzeugnummer,
                            exbetreiber = exbetreiber,
                            unfertig = unfertigWert,
                            fremdeintrag = fremdeintrag,
                            datetime = datetime,
                            mitgefahren = mitgefahren,
                            ohr = ohr,
                            favorit = favorit,
                            bild = bild
                        )
                        db.bikesDao().upsert(item)

                        withContext(Dispatchers.Main) {
                            navController.popBackStack()
                        }
                    }
                }

                SaveSplitButton(
                    isEdit = isEdit,
                    unfertig = unfertig,
                    buttonColor = getSaveButtonColor(
                        mitgefahren = mitgefahren,
                        fremdeintrag = fremdeintrag,
                        defaultColor = OliveDarker
                    ),
                    contentColor = Color.White,
                    onSave = {
                        speichern(unfertigWert = false)
                    },
                    onSaveUnfinished = {
                        speichern(unfertigWert = true)
                    }
                )
            }

            UnsavedChangesHandler(
                hasUnsavedChanges = hasUnsavedChanges,
                onNavigate = { navController.popBackStack() }
            )
        }
    }
}