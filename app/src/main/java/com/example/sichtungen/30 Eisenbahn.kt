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
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import com.example.sichtungen.DataClass.Arbeitszuege
import com.example.sichtungen.DataClass.Eisenbahn
import com.example.sichtungen.DataClass.Gueterzuege
import com.example.sichtungen.kuerzel.laenderKfzEmoji
import com.example.sichtungen.kuerzel.uicBauart
import com.example.sichtungen.kuerzel.unnummern
import com.example.sichtungen.ui.theme.Amber
import com.example.sichtungen.ui.theme.Blue
import com.example.sichtungen.ui.theme.CornflowerBlueDarkest
import com.example.sichtungen.ui.theme.Green
import com.example.sichtungen.ui.theme.OliveDark
import com.example.sichtungen.ui.theme.Orange
import com.example.sichtungen.ui.theme.OrangeDarker
import com.example.sichtungen.ui.theme.TrainRed
import com.example.sichtungen.ui.theme.TrainRedDark
import com.example.sichtungen.ui.theme.TrainRedLight
import com.example.sichtungen.ui.theme.Violet
import com.example.sichtungen.ui.theme.White
import com.example.sichtungen.utils.BilderPicker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

data class EisenbahnEintrag(
    var fahrzeugnummer: String = "",
    var fahrzeugnummerIntern: String = "",
    var eigenname: String = "",
    var uics: MutableList<String> = mutableListOf(""),
    var lackierungen: MutableList<String> = mutableListOf("")
)

data class UicValidation(
    val digits: String,
    val isValid: Boolean,
    val message: String?
)

fun validateUic(uic: String, uicBauart: Map<String, String>): UicValidation {
    val digits = uic.filter { it.isDigit() }
    val valid = digits.length == 12 && isValidLuhn(digits)

    val message = when {
        digits.length in 1..11 -> "Muss 12 Ziffern enthalten"

        digits.length == 12 && !valid -> "Ungültige Prüfziffer"

        digits.length == 12 && valid -> {
            val bauartKey = digits.substring(0, 2)
            val bauartText = uicBauart[bauartKey]?.substringBefore("\n")

            bauartText?.let { "$it validiert" }
                ?: "UIC-Kennzeichnung validiert"
        }

        else -> null
    }

    return UicValidation(digits, valid, message)
}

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

val spurweitenMap = listOf(
    "Unbekannt",
    "Einschienenbahn",
    "Schmalspur (allg.)",
    "600 mm - Schmalspur",
    "610 mm - Schmalspur",
    "750 mm - Dreiviertelmeterspur",
    "762 mm - Schmalspur",
    "800 mm - Schmalspur",
    "900 mm - Schmalspur",
    "914 mm - Schmalspur",
    "950 mm - Schmalspur",
    "1000 mm - Meterspur",
    "1050 mm - Schmalspur",
    "1067 mm - Kapspur",
    "1372 mm - Schottische Spur",
    "1435 mm - Normalspur",
    "1520 mm - Russische Breitspur",
    "1600 mm - Irische Breitspur",
    "1668 mm - Iberische Breitspur",
    "1676 mm - Indische Breitspur",
    "Breitspur (allg.)",
    "Sonstige"
)

@Composable
fun EisenbahnForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "zugp_${System.currentTimeMillis()}.jpg")
    }

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var produkt by rememberSaveable { mutableStateOf("") }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var lokbespannt by rememberSaveable { mutableStateOf(false) }
    var doppeldecker by rememberSaveable { mutableStateOf(false) }
    var traktion by rememberSaveable { mutableStateOf(false) }
    var wagenzahl by rememberSaveable { mutableStateOf("") }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var modell by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummern by rememberSaveable { mutableStateOf(listOf("")) }
    var uicNummern by rememberSaveable { mutableStateOf(listOf("")) }
    var fahrzeughalter by rememberSaveable { mutableStateOf("") }
    var zugnummer by rememberSaveable { mutableStateOf("") }
    var liniennummer by rememberSaveable { mutableStateOf("") }
    var zielanzeiger by rememberSaveable { mutableStateOf("") }
    var einsatz by rememberSaveable { mutableStateOf("") }
    var von by rememberSaveable { mutableStateOf("") }
    var nach by rememberSaveable { mutableStateOf("") }
    var betreiber by rememberSaveable { mutableStateOf("") }
    var verbund by rememberSaveable { mutableStateOf("") }
    var subunternehmer by rememberSaveable { mutableStateOf("") }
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
    var eintrag by remember { mutableStateOf<Eisenbahn?>(null) }
    val isEdit = id != null
    if (!isEdit && fahrzeugnummern.isEmpty()) fahrzeugnummern = listOf("")
    if (!isEdit && uicNummern.isEmpty()) uicNummern = listOf("")

    var spurweiteIndex by rememberSaveable { mutableStateOf(15) } // Normalspur als Standard

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.eisenbahnDao().getById(id) }
        }
    }

    var fahrzeuge by rememberSaveable(
        stateSaver = listSaver(
            save = { list ->
                list.flatMap { listOf(it.fahrzeugnummer, it.eigenname) + it.uics + it.lackierungen }
            },
            restore = { restored ->
                restored.chunked(4).map {
                    EisenbahnEintrag(
                        fahrzeugnummer = it.getOrNull(0) ?: "",
                        eigenname = it.getOrNull(1) ?: "",
                        uics = mutableListOf(it.getOrNull(2) ?: ""),
                        lackierungen = mutableListOf(it.getOrNull(3) ?: "")
                    )
                }
            }
        )
    ) { mutableStateOf(listOf(EisenbahnEintrag())) }

    LaunchedEffect(spurweiteIndex) {
        spurweite = spurweitenMap[spurweiteIndex]
    }

    LaunchedEffect(eintrag) {
        eintrag?.let { it ->
            gattung = it.gattung
            produkt = it.produkt
            historisch = it.historisch
            autonom = it.autonom
            experimentell = it.experimentell
            lokbespannt = it.lokbespannt
            doppeldecker = it.doppeldecker
            traktion = it.traktion
            wagenzahl = it.wagenzahl
            hersteller = it.hersteller
            modell = it.modell
            fahrzeughalter = it.fahrzeughalter
            zugnummer = it.zugnummer
            liniennummer = it.liniennummer
            zielanzeiger = it.zielanzeiger
            einsatz = it.einsatz
            von = it.von
            nach = it.nach
            betreiber = it.betreiber
            verbund = it.verbund
            subunternehmer = it.subunternehmer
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
            ohr = it.ohr
            favorit = it.favorit
            bild = it.bild
            tags = it.tags

            val nummern = it.fahrzeugnummer.split(",").map(String::trim)
            val namen = it.eigenname.split(",").map(String::trim)
            val uics = it.uic.split(",").map(String::trim)
            val lackierungen = it.lackierung.split(",").map(String::trim)
            val max = maxOf(nummern.size, namen.size, uics.size, lackierungen.size)

            fahrzeuge = (0 until max).map { i ->
                EisenbahnEintrag(
                    fahrzeugnummer = nummern.getOrNull(i).orEmpty(),
                    eigenname = namen.getOrNull(i).orEmpty(),
                    uics = mutableListOf(uics.getOrNull(i).orEmpty()),
                    lackierungen = mutableListOf(lackierungen.getOrNull(i).orEmpty())
                )
            }

            if (
                !isEdit &&
                (
                        fahrzeuge.isEmpty() ||
                                fahrzeuge.last().fahrzeugnummer.isNotBlank() ||
                                fahrzeuge.last().eigenname.isNotBlank() ||
                                fahrzeuge.last().uics.any { it.isNotBlank() } ||
                                fahrzeuge.last().lackierungen.any { it.isNotBlank() }
                        )
            ) {
                fahrzeuge = fahrzeuge + EisenbahnEintrag()
            }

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
                        if (id == null) "Passagierzüge" else "Bearbeiten: Passagierzüge",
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TrainRedLight)
            )
        },
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(scrollState)
            ) {
                Text(
                    "Bimmelbahnen, Dostos, Shinkansen",
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
                )

                Spacer(modifier = Modifier.height(8.dp))

                var offset by rememberSaveable { mutableStateOf(0) }
                var currentEisenbahn by remember { mutableStateOf<Eisenbahn?>(null) }

                LaunchedEffect(offset) {
                    currentEisenbahn = withContext(Dispatchers.IO) {
                        db.eisenbahnDao().getPaged(1, offset).firstOrNull()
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
                                currentEisenbahn?.let {
                                    gattung = it.gattung
                                    produkt = it.produkt
                                    autonom = it.autonom
                                    lokbespannt = it.lokbespannt
                                    doppeldecker = it.doppeldecker
                                    traktion = it.traktion
                                    hersteller = it.hersteller
                                    modell = it.modell
                                    liniennummer = it.liniennummer
                                    einsatz = it.einsatz
                                    betreiber = it.betreiber
                                    verbund = it.verbund
                                    fahrzeughalter = it.fahrzeughalter
                                    subunternehmer = it.subunternehmer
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
                                containerColor = TrainRedLight,
                                contentColor = Color.Black
                            ),
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = buildString {
                                    append("")
                                    if (currentEisenbahn == null) {
                                        append("Keine Vorlage vorhanden")
                                    } else {
                                        when {
                                            !currentEisenbahn!!.produkt.isNullOrBlank() ->
                                                append(currentEisenbahn!!.produkt)

                                            !currentEisenbahn!!.hersteller.isNullOrBlank() && !currentEisenbahn!!.modell.isNullOrBlank() ->
                                                append("${currentEisenbahn!!.hersteller} ${currentEisenbahn!!.modell}")

                                            !currentEisenbahn!!.hersteller.isNullOrBlank() ->
                                                append(currentEisenbahn!!.hersteller)

                                            !currentEisenbahn!!.modell.isNullOrBlank() ->
                                                append(currentEisenbahn!!.modell)

                                            !currentEisenbahn!!.gattung.isNullOrBlank() ->
                                                append(currentEisenbahn!!.gattung)

                                            else ->
                                                append("Keine Vorlage vorhanden")
                                        }

                                        if (!currentEisenbahn!!.liniennummer.isNullOrBlank()) {
                                            append(" ${currentEisenbahn!!.liniennummer}")
                                        }

                                        append(", ")

                                        when {
                                            !currentEisenbahn!!.position.isNullOrBlank() ->
                                                append(currentEisenbahn!!.position)

                                            !currentEisenbahn!!.ort.isNullOrBlank() ->
                                                append(currentEisenbahn!!.ort)

                                            !currentEisenbahn!!.status.isNullOrBlank() ->
                                                append(currentEisenbahn!!.status)
                                        }
                                    }
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                val gattungen = listOf(
                    GattungsEintrag.TextEintrag("Personenzug (allg.)"),
                    GattungsEintrag.DividerEintrag,
                    GattungsEintrag.HeaderEintrag("Personenverkehr"),
                    GattungsEintrag.DividerEintrag,
                    GattungsEintrag.TextEintrag("Hochgeschwindigkeitszug"),
                    GattungsEintrag.TextEintrag("Intercity"),
                    GattungsEintrag.TextEintrag("Regionalzug"),
                    GattungsEintrag.TextEintrag("Regionalbahn"),
                    GattungsEintrag.TextEintrag("Vorortbahn"),
                    GattungsEintrag.TextEintrag("S-Bahn"),
                    GattungsEintrag.TextEintrag("Nachtzug"),
                    GattungsEintrag.TextEintrag("Autoreisezug"),
                    GattungsEintrag.TextEintrag("Touristikzug"),
                    GattungsEintrag.DividerEintrag,
                    GattungsEintrag.HeaderEintrag("Lokomotiven & Wagen"),
                    GattungsEintrag.DividerEintrag,
                    GattungsEintrag.TextEintrag("Lok (solo)"),
                    GattungsEintrag.TextEintrag("Reisezugwagen (solo)"),
                    GattungsEintrag.DividerEintrag,
                    GattungsEintrag.HeaderEintrag("Sonstige"),
                    GattungsEintrag.DividerEintrag,
                    GattungsEintrag.TextEintrag("Draisine"),
                    GattungsEintrag.TextEintrag("Sonstiges"),
                )

                var expanded by remember { mutableStateOf(false) }
                var richtungManuell by remember { mutableStateOf(false) }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(thickness = 2.dp, color = TrainRedLight)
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
                HorizontalDivider(thickness = 2.dp, color = TrainRedLight)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded },
                        modifier = Modifier.weight(2f)
                    ) {
                        OutlinedTextField(
                            value = gattung,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Gattung") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                            },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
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
                                        color = TrainRedLight
                                    )

                                    is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                        thickness = 2.dp,
                                        color = TrainRedLight
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = produkt,
                        onValueChange = {
                            produkt = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("Produkt") },
                        placeholder = { Text("TGV, ICE, ...") },
                        modifier = Modifier.weight(1f),
                        colors = StandardTextFieldColors
                    )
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
                        selectedColor = TrainRedLight,
                        selectedTextColor = Color.Black
                    )

                    FilterTag(
                        label = "🎩 Historisch",
                        selected = historisch,
                        onClick = { historisch = !historisch },
                        selectedColor = TrainRedLight,
                        selectedTextColor = Color.Black
                    )

                    FilterTag(
                        label = "📐 Prototyp",
                        selected = experimentell,
                        onClick = { experimentell = !experimentell },
                        selectedColor = TrainRedLight,
                        selectedTextColor = Color.Black
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(8.dp)
                ) {
                    FilterTag(
                        label = "\uD83D\uDE82 Lokbespannt",
                        selected = lokbespannt,
                        onClick = { lokbespannt = !lokbespannt },
                        selectedColor = TrainRedLight,
                        selectedTextColor = Color.Black
                    )

                    FilterTag(
                        label = "Doppelstock",
                        selected = doppeldecker,
                        onClick = { doppeldecker = !doppeldecker },
                        selectedColor = TrainRedLight,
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
                        label = {
                            Text("Modell")
                        },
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
                    val nurBuchstabenCount =
                        nichtLeereNummern.count { it.all { c -> c.isLetter() } }
                    nurZiffernCount > 0 &&
                            nichtLeereNummern.any { nummer -> nummer.any { !it.isDigit() } } &&
                            nurBuchstabenCount != nichtLeereNummern.size
                }

                if (duplikate || unterschiedlichLang || tippfehler) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Gray)
                            .padding(8.dp)
                    ) {
                        if (duplikate) {
                            Text(
                                "Hinweis: Duplikate gefunden",
                                color = Violet,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (unterschiedlichLang) {
                            Text(
                                "Hinweis: Nummern sind unterschiedlich lang",
                                color = Violet,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (tippfehler) {
                            Text(
                                "Hinweis: Mögliche Tippfehler in den Nummern",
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
                                .border(2.dp, TrainRedLight, RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CustomTextField(
                                    value = fahrzeug.fahrzeugnummer,
                                    onValueChange = { newValue ->
                                        fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                            list[index] =
                                                list[index].copy(fahrzeugnummer = newValue)
                                        }
                                        hasUnsavedChanges = true
                                    },
                                    label = {
                                        Text(
                                            if (lokbespannt)
                                                "${index + 1}. Lok-Nummer"
                                            else
                                                "${index + 1}. Fahrzeugnummer"
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .focusRequester(focusRequesters[index])
                                )

                                CustomTextField(
                                    value = fahrzeug.eigenname,
                                    onValueChange = { newValue ->
                                        fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                            list[index] = list[index].copy(eigenname = newValue)
                                        }
                                        hasUnsavedChanges = true
                                    },
                                    label = { Text("\uD83D\uDD20 Eigenname") },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Eines oder mehrere UIC-Felder pro Fahrzeug

                            val uicsToShow = if (lokbespannt) {
                                fahrzeug.uics.take(1)
                            } else {
                                fahrzeug.uics
                            }

                            Column {
                                uicsToShow.forEachIndexed { uicIndex, uic ->

                                    val validation = validateUic(uic, uicBauart)

                                    CustomTextField(
                                        value = uic,
                                        onValueChange = { newValue ->
                                            val filtered =
                                                newValue.filter { it.isDigit() || it == ' ' || it == '-' }
                                            val digitsOnly = filtered.filter { it.isDigit() }

                                            if (digitsOnly.length <= 12) {
                                                fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                                    val newUics = list[index].uics.toMutableList()
                                                    newUics[uicIndex] = filtered

                                                    if (
                                                        uicIndex == newUics.lastIndex &&
                                                        filtered.isNotBlank() &&
                                                        newUics.size < 24
                                                    ) {
                                                        newUics.add("")
                                                    }

                                                    list[index] = list[index].copy(uics = newUics)
                                                }
                                            }
                                            hasUnsavedChanges = true
                                        },
                                        label = { Text("UIC-Kennzeichen") },
                                        modifier = Modifier.fillMaxWidth(),
                                        isError = validation.digits.length == 12 && !validation.isValid,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White,
                                            errorTextColor = Color.White,
                                            focusedLabelColor = Color.White,
                                            unfocusedLabelColor = Color.Gray,
                                            errorLabelColor = Color.White,
                                            disabledLabelColor = Color.Gray,
                                            focusedBorderColor = if (validation.isValid) Blue else MaterialTheme.colorScheme.outline,
                                            unfocusedBorderColor = if (validation.isValid) Blue else MaterialTheme.colorScheme.outline,
                                            errorBorderColor = Violet,
                                            cursorColor = Color.White,
                                            errorCursorColor = Color.White
                                        ),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                    )

                                    validation.message?.let {
                                        Text(
                                            text = it,
                                            color = if (validation.isValid) Blue else Violet,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(top = 2.dp, start = 4.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Column(modifier = Modifier.weight(1f)) {
                                    fahrzeug.lackierungen.forEachIndexed { lackIndex, lack ->
                                        CustomTextField(
                                            value = lack,
                                            onValueChange = { newValue ->
                                                fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                                    val newLacks =
                                                        list[index].lackierungen.toMutableList()
                                                    newLacks[lackIndex] = newValue
                                                    list[index] =
                                                        list[index].copy(lackierungen = newLacks)
                                                }
                                                hasUnsavedChanges = true
                                            },
                                            label = { Text("Lackierung/Werbung") },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Spacer(Modifier.height(8.dp))
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        if (fahrzeuge.size > 1) {
                                            fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                                list.removeAt(index)
                                            }
                                            hasUnsavedChanges = true
                                        }
                                    },
                                    enabled = fahrzeuge.size > 1 // Button deaktivieren, wenn nur 1 Fahrzeug
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = "Fahrzeug entfernen",
                                        tint = Color.White.takeIf { fahrzeuge.size > 1 }
                                            ?: Color.Gray
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        if (fahrzeuge.size < 12) {
                                            val neuerIndex = fahrzeuge.size

                                            fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                                list.add(EisenbahnEintrag())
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
                                        tint = if (fahrzeuge.size < 12) Color.White else Color.Gray
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }

                if (lokbespannt) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, TrainRedLight, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            CustomTextField(
                                value = wagenzahl,
                                onValueChange = {
                                    val filtered = it.filter { c -> c.isDigit() }.take(2)
                                    wagenzahl = filtered
                                    hasUnsavedChanges = true
                                },
                                label = { Text("Anz. Waggons") },
                                modifier = Modifier.weight(0.4f),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number
                                )
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            val anzahl = wagenzahl.toIntOrNull()?.coerceIn(0, 10) ?: 0

                            val lokAnzahl = fahrzeuge.count {
                                it.fahrzeugnummer.isNotBlank() ||
                                        it.eigenname.isNotBlank() ||
                                        it.fahrzeugnummerIntern.isNotBlank() ||
                                        it.uics.any { uic -> uic.isNotBlank() } ||
                                        it.lackierungen.any { lack -> lack.isNotBlank() }
                            }

                            var sandwichModus by rememberSaveable { mutableStateOf(false) }

                            Text(
                                text = buildString {
                                    if (wagenzahl.isBlank()) {
                                        repeat(lokAnzahl) { append("🚂") }
                                        append("❓")
                                    } else {
                                        if (sandwichModus && lokAnzahl >= 2) {
                                            val vorne = (lokAnzahl + 1) / 2   // Aufrunden
                                            val hinten = lokAnzahl / 2        // Abrunden

                                            repeat(vorne) { append("🚂") }
                                            repeat(anzahl) { append("🚃") }
                                            repeat(hinten) { append("🚂") }
                                        } else {
                                            repeat(lokAnzahl) { append("🚂") }
                                            repeat(anzahl) { append("🚃") }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(0.6f)
                                    .clickable(enabled = lokAnzahl >= 2) {
                                        sandwichModus = !sandwichModus
                                    }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }

                LaunchedEffect(lokbespannt) {
                    if (!lokbespannt && wagenzahl.isNotEmpty()) {
                        wagenzahl = ""
                        hasUnsavedChanges = true
                    }
                }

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
                                        "\\b(endet|SEV|Schienenersatzverkehr|Ersatzverkehr|Replacement|Shuttle|Sonderzug|nicht Einsteigen|Reinigung)\\b",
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
                        zugnummer,
                        {
                            zugnummer = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("Zugnr.") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                val einsatzOptionen = listOf(
                    "Linienfernverkehr",
                    "Liniennahverkehr",
                    "Charterverkehr",
                    "Touristikverkehr",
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
                        label = { Text("Betreiber/Marke") },
                        modifier = Modifier.weight(3f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    val landAusKennzeichen = fahrzeughalter
                        .substringBefore("-")
                        .trim()
                        .uppercase()
                        .takeIf {
                            fahrzeughalter.contains("-") &&
                                    laenderKfzEmoji.containsKey(it)
                        }

                    CustomTextField(
                        value = fahrzeughalter,
                        onValueChange = {
                            fahrzeughalter = it.uppercase()
                            hasUnsavedChanges = true
                        },
                        label = { Text("Fzghalter") },
                        trailingIcon = {
                            landAusKennzeichen?.let { land ->
                                Text(
                                    text = laenderKfzEmoji[land]!!,
                                    fontSize = 22.sp
                                )
                            }
                        },
                        modifier = Modifier.weight(2f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    CustomTextField(
                        subunternehmer, {
                            subunternehmer = it
                            hasUnsavedChanges = true
                        }, { Text("Ausf. Unternehmen") },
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
                            val i = index.roundToInt()
                            spurweiteIndex = i
                            hasUnsavedChanges = true
                        },
                        valueRange = 0f..(spurweitenMap.size - 1).toFloat(),
                        steps = spurweitenMap.size - 2,
                        colors = SliderDefaults.colors(
                            thumbColor = TrainRedLight,
                            activeTrackColor = TrainRedLight
                        )
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(8.dp)
                ) {
                    FilterTag(
                        label = "⚙\uFE0F Zahnradantrieb",
                        selected = traktion,
                        onClick = { traktion = !traktion },
                        selectedColor = TrainRedLight,
                        selectedTextColor = Color.Black
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(thickness = 2.dp, color = TrainRedLight)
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
                        label = { Text("\uD83D\uDDFA Ort/Strecke") },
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

                CustomTextField(gleis, {
                    gleis = it
                    hasUnsavedChanges = true
                }, { Text("\uD83D\uDEE4 Befahrenes Gleis") })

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

                        CustomTextField(link, {
                            link = it
                            hasUnsavedChanges = true
                        }, { Text("🌐 Webseite des Zugs") })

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
                                    "Passagierzüge",
                                    db.eisenbahnDao()
                                )

                            val gueltigeFahrzeuge = fahrzeuge
                                .dropLastWhile { f ->
                                    f.fahrzeugnummer.isBlank() &&
                                            f.eigenname.isBlank() &&
                                            f.uics.all { it.isBlank() } &&
                                            f.lackierungen.all { it.isBlank() }
                                }

                            val gespeicherteFahrzeugnummern = gueltigeFahrzeuge
                                .joinToString(", ") {
                                    it.fahrzeugnummer.trim()
                                }

                            val gespeicherteEigennamen = gueltigeFahrzeuge
                                .joinToString(", ") {
                                    it.eigenname.trim()
                                }

                            val gespeicherteUICs = gueltigeFahrzeuge
                                .joinToString(", ") {
                                    it.uics.filter { u -> u.isNotBlank() }.joinToString(", ")
                                }

                            val gespeicherteLackierungen = gueltigeFahrzeuge
                                .joinToString(", ") {
                                    it.lackierungen.filter { l -> l.isNotBlank() }
                                        .joinToString(", ")
                                }

                            val item = Eisenbahn(
                                id = newId,
                                gattung = gattung,
                                produkt = produkt,
                                historisch = historisch,
                                autonom = autonom,
                                experimentell = experimentell,
                                lokbespannt = lokbespannt,
                                wagenzahl = wagenzahl,
                                doppeldecker = doppeldecker,
                                traktion = traktion,
                                hersteller = hersteller,
                                modell = modell,
                                fahrzeugnummer = gespeicherteFahrzeugnummern,
                                uic = gespeicherteUICs,
                                fahrzeughalter = fahrzeughalter,
                                eigenname = gespeicherteEigennamen,
                                lackierung = gespeicherteLackierungen,
                                zugnummer = zugnummer,
                                liniennummer = liniennummer,
                                zielanzeiger = zielanzeiger,
                                einsatz = einsatz,
                                von = von,
                                nach = nach,
                                betreiber = betreiber,
                                verbund = verbund,
                                subunternehmer = subunternehmer,
                                stromsystem = stromsystem,
                                spurweite = spurweite,
                                land = land,
                                ort = ort,
                                position = position,
                                gleis = gleis,
                                status = status,
                                zustand = zustand,
                                quelle = quelle,
                                exfahrzeugnummer = exfahrzeugnummer,
                                exbetreiber = exbetreiber,
                                unfertig = unfertigWert,
                                fremdeintrag = fremdeintrag,
                                link = link,
                                vermerk = vermerk,
                                tags = tagList.joinToString(" ") { "#$it" },
                                datetime = datetime,
                                bild = bild,
                                mitgefahren = mitgefahren,
                                sitzplatz = sitzplatz,
                                ohr = ohr,
                                favorit = favorit
                            )

                            db.eisenbahnDao().upsert(item)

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
                            defaultColor = TrainRedLight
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
        })
}

@Composable
fun GueterzuegeForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "zugc_${System.currentTimeMillis()}.jpg")
    }

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var traktion by rememberSaveable { mutableStateOf(false) }
    var lokbespannt by rememberSaveable { mutableStateOf(true) }
    var militaer by rememberSaveable { mutableStateOf(false) }
    var wagenzahl by rememberSaveable { mutableStateOf("") }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var modell by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummern by rememberSaveable { mutableStateOf(listOf("")) }
    var uicNummern by rememberSaveable { mutableStateOf(listOf("")) }
    var fahrzeughalter by rememberSaveable { mutableStateOf("") }
    var frachten by remember { mutableStateOf<Set<String>>(emptySet()) }
    var gefahrgut by rememberSaveable { mutableStateOf("") }
    var zugnummer by rememberSaveable { mutableStateOf("") }
    var liniennummer by rememberSaveable { mutableStateOf("") }
    var einsatz by rememberSaveable { mutableStateOf("") }
    var von by rememberSaveable { mutableStateOf("") }
    var nach by rememberSaveable { mutableStateOf("") }
    var betreiber by rememberSaveable { mutableStateOf("") }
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
    var ohr by rememberSaveable { mutableStateOf(false) }
    var favorit by rememberSaveable { mutableStateOf(false) }

    var hasUnsavedChanges by rememberSaveable { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var eintrag by remember { mutableStateOf<Gueterzuege?>(null) }
    val isEdit = id != null
    if (!isEdit && fahrzeugnummern.isEmpty()) fahrzeugnummern = listOf("")
    if (!isEdit && uicNummern.isEmpty()) uicNummern = listOf("")

    var spurweiteIndex by rememberSaveable { mutableStateOf(15) } // Normalspur als Standard

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.gueterzuegeDao().getById(id) }
        }
    }

    var fahrzeuge by rememberSaveable(
        stateSaver = listSaver(
            save = { list ->
                list.flatMap {
                    listOf(
                        it.fahrzeugnummer,
                        it.fahrzeugnummerIntern,
                        it.eigenname,
                        it.uics.firstOrNull().orEmpty(),
                        it.lackierungen.firstOrNull().orEmpty()
                    )
                }
            },
            restore = { restored ->
                restored.chunked(5).map {
                    EisenbahnEintrag(
                        fahrzeugnummer = it.getOrNull(0).orEmpty(),
                        fahrzeugnummerIntern = it.getOrNull(1).orEmpty(),
                        eigenname = it.getOrNull(2).orEmpty(),
                        uics = mutableListOf(it.getOrNull(3).orEmpty()),
                        lackierungen = mutableListOf(it.getOrNull(4).orEmpty())
                    )
                }
            }
        )
    ) {
        mutableStateOf(listOf(EisenbahnEintrag()))
    }

    LaunchedEffect(spurweiteIndex) {
        spurweite = spurweitenMap[spurweiteIndex]
    }

    LaunchedEffect(eintrag) {
        eintrag?.let {
            gattung = it.gattung
            autonom = it.autonom
            experimentell = it.experimentell
            historisch = it.historisch
            traktion = it.traktion
            lokbespannt = it.lokbespannt
            militaer = it.militaer
            wagenzahl = it.wagenzahl
            hersteller = it.hersteller
            modell = it.modell
            fahrzeughalter = it.fahrzeughalter
            frachten = it.fracht
                .split(",")
                .map { s -> s.trim() }
                .filter { s -> s.isNotBlank() }
                .toSet()
            gefahrgut = it.gefahrgut
            zugnummer = it.zugnummer
            liniennummer = it.liniennummer
            von = it.von
            nach = it.nach
            betreiber = it.betreiber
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
            ohr = it.ohr
            favorit = it.favorit
            bild = it.bild
            tags = it.tags

            val nummern = it.fahrzeugnummer.split(",").map(String::trim)
            val interneNummern = it.fahrzeugnummerintern.split(",").map(String::trim)
            val namen = it.eigenname.split(",").map(String::trim)
            val uics = it.uic.split(",").map(String::trim)
            val lackierungen = it.lackierung.split(",").map(String::trim)

            val max = maxOf(
                nummern.size,
                interneNummern.size,
                namen.size,
                uics.size,
                lackierungen.size
            )

            fahrzeuge = (0 until max).map { i ->
                EisenbahnEintrag(
                    fahrzeugnummer = nummern.getOrNull(i).orEmpty(),
                    fahrzeugnummerIntern = interneNummern.getOrNull(i).orEmpty(),
                    eigenname = namen.getOrNull(i).orEmpty(),
                    uics = mutableListOf(uics.getOrNull(i).orEmpty()),
                    lackierungen = mutableListOf(lackierungen.getOrNull(i).orEmpty())
                )
            }

            if (
                !isEdit &&
                (
                        fahrzeuge.isEmpty() ||
                                fahrzeuge.last().fahrzeugnummer.isNotBlank() ||
                                fahrzeuge.last().fahrzeugnummerIntern.isNotBlank() ||
                                fahrzeuge.last().eigenname.isNotBlank() ||
                                fahrzeuge.last().uics.any { it.isNotBlank() } ||
                                fahrzeuge.last().lackierungen.any { it.isNotBlank() }
                        )
            ) {
                fahrzeuge = fahrzeuge + EisenbahnEintrag()
            }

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
                        if (id == null) "Güterzüge" else "Bearbeiten: Güterzüge",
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TrainRed)
            )
        },
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(scrollState)
            ) {
                Text(
                    "Kies, Container, Kesselwagen",
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
                )

                Spacer(modifier = Modifier.height(8.dp))

                var offset by rememberSaveable { mutableStateOf(0) }
                var currentGueterzuege by remember { mutableStateOf<Gueterzuege?>(null) }

                LaunchedEffect(offset) {
                    currentGueterzuege = withContext(Dispatchers.IO) {
                        db.gueterzuegeDao().getPaged(1, offset).firstOrNull()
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
                                currentGueterzuege?.let {
                                    gattung = it.gattung
                                    autonom = it.autonom
                                    traktion = it.traktion
                                    lokbespannt = it.lokbespannt
                                    militaer = it.militaer
                                    hersteller = it.hersteller
                                    modell = it.modell
                                    liniennummer = it.liniennummer
                                    betreiber = it.betreiber
                                    fahrzeughalter = it.fahrzeughalter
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
                                containerColor = TrainRed,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = buildString {
                                    val entry = currentGueterzuege
                                    if (entry == null) {
                                        append("Keine Vorlage vorhanden")
                                    } else {
                                        append("")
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
                    GattungsEintrag.TextEintrag("Güterzug (allg.)"),
                    GattungsEintrag.TextEintrag("Ganzgüterzug (allg.)"),
                    GattungsEintrag.TextEintrag("Gemischter Güterzug (allg.)"),
                    GattungsEintrag.DividerEintrag,
                    GattungsEintrag.HeaderEintrag("Güterverkehr"),
                    GattungsEintrag.DividerEintrag,
                    GattungsEintrag.TextEintrag("Containerzug"),
                    GattungsEintrag.TextEintrag("Kesselwagenzug"),
                    GattungsEintrag.TextEintrag("Schüttgutzug"),
                    GattungsEintrag.TextEintrag("Autotransportzug"),
                    GattungsEintrag.TextEintrag("Holztransportzug"),
                    GattungsEintrag.TextEintrag("Schwerlastzug"),
                    GattungsEintrag.TextEintrag("Rollende Landstraße"),
                    GattungsEintrag.TextEintrag("Militärtransportzug"),
                    GattungsEintrag.TextEintrag("Castor-Güterzug"),
                    GattungsEintrag.TextEintrag("Feld-, Waldbahn"),
                    GattungsEintrag.DividerEintrag,
                    GattungsEintrag.HeaderEintrag("Lokomotiven & Wagen"),
                    GattungsEintrag.DividerEintrag,
                    GattungsEintrag.TextEintrag("Lok (solo)"),
                    GattungsEintrag.TextEintrag("Güterwagen (allg., solo)"),
                    GattungsEintrag.TextEintrag("Containerwagen (solo)"),
                    GattungsEintrag.TextEintrag("Kesselwagenwagen (solo)"),
                    GattungsEintrag.TextEintrag("Schüttgutwagen (solo)"),
                    GattungsEintrag.TextEintrag("Autotransportwagen (solo)"),
                    GattungsEintrag.TextEintrag("Holztransportwagen (solo)"),
                    GattungsEintrag.TextEintrag("Schwerlastwagen (solo)"),
                    GattungsEintrag.TextEintrag("Militärtransportwagen (solo)"),
                    GattungsEintrag.TextEintrag("Tragschnabelwagen (solo)"),
                    GattungsEintrag.TextEintrag("Castorwagen (solo)"),
                    GattungsEintrag.TextEintrag("Feld-, Waldbahnlok (solo)"),
                    GattungsEintrag.TextEintrag("Lore(n) (solo)"),
                    GattungsEintrag.DividerEintrag,
                    GattungsEintrag.HeaderEintrag("Sonstige"),
                    GattungsEintrag.DividerEintrag,
                    GattungsEintrag.TextEintrag("Grubenbahn"),
                    GattungsEintrag.TextEintrag("Sonstiges"),
                )

                var expanded by remember { mutableStateOf(false) }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(thickness = 2.dp, color = TrainRed)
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
                HorizontalDivider(thickness = 2.dp, color = TrainRed)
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
                                    color = TrainRed
                                )

                                is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                    thickness = 2.dp,
                                    color = TrainRed
                                )
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(8.dp)
                ) {
                    FilterTag(
                        label = "🤖 Autonom",
                        selected = autonom,
                        onClick = { autonom = !autonom },
                        selectedColor = TrainRed,
                    )

                    FilterTag(
                        label = "🎩 Historisch",
                        selected = historisch,
                        onClick = { historisch = !historisch },
                        selectedColor = TrainRed,
                    )

                    FilterTag(
                        label = "📐 Prototyp",
                        selected = experimentell,
                        onClick = { experimentell = !experimentell },
                        selectedColor = TrainRed,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(8.dp)
                ) {
                    FilterTag(
                        label = "\uD83D\uDE82 Lokbespannt",
                        selected = lokbespannt,
                        onClick = { lokbespannt = !lokbespannt },
                        selectedColor = TrainRed,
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

                val focusRequesters = remember(fahrzeuge.size) {
                    List(fahrzeuge.size) { FocusRequester() }
                }

                var focusNeuesFahrzeug by remember { mutableIntStateOf(-1) }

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
                                .border(2.dp, TrainRed, RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {

                            // Fahrzeugnummer + Eigenname
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CustomTextField(
                                    value = fahrzeug.fahrzeugnummer,
                                    onValueChange = { newValue ->
                                        fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                            list[index] =
                                                list[index].copy(fahrzeugnummer = newValue)
                                        }
                                        hasUnsavedChanges = true
                                    },
                                    label = {
                                        Text(
                                            if (lokbespannt)
                                                "${index + 1}. Lok-Nummer"
                                            else
                                                "${index + 1}. Fahrzeugnummer"
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .focusRequester(focusRequesters[index])
                                )

                                CustomTextField(
                                    value = fahrzeug.eigenname,
                                    onValueChange = { newValue ->
                                        fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                            list[index] =
                                                list[index].copy(eigenname = newValue)
                                        }
                                        hasUnsavedChanges = true
                                    },
                                    label = { Text("\uD83D\uDD20 Eigenname") },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            val uic = fahrzeug.uics.firstOrNull().orEmpty()

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    val validation = validateUic(uic, uicBauart)

                                    CustomTextField(
                                        value = uic,
                                        onValueChange = { newValue ->
                                            val filtered =
                                                newValue.filter { it.isDigit() || it == ' ' || it == '-' }

                                            val digitsOnly = filtered.filter { it.isDigit() }

                                            if (digitsOnly.length <= 12) {

                                                val newUics = fahrzeug.uics.toMutableList()
                                                if (newUics.isEmpty()) newUics.add("")
                                                newUics[0] = filtered

                                                fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                                    list[index] =
                                                        list[index].copy(uics = newUics)
                                                }

                                                hasUnsavedChanges = true
                                            }
                                        },
                                        label = { Text("UIC-Kennzeichen") },
                                        modifier = Modifier.fillMaxWidth(),
                                        isError = validation.digits.length == 12 && !validation.isValid,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White,
                                            errorTextColor = Color.White,
                                            focusedLabelColor = Color.White,
                                            unfocusedLabelColor = Color.Gray,
                                            errorLabelColor = Color.White,
                                            disabledLabelColor = Color.Gray,
                                            focusedBorderColor = if (validation.isValid) Blue else MaterialTheme.colorScheme.outline,
                                            unfocusedBorderColor = if (validation.isValid) Blue else MaterialTheme.colorScheme.outline,
                                            errorBorderColor = Violet,
                                            cursorColor = Color.White,
                                            errorCursorColor = Color.White
                                        ),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                    )

                                    validation.message?.let {
                                        Text(
                                            text = it,
                                            color = if (validation.isValid) Blue else Violet,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(top = 2.dp, start = 4.dp)
                                        )
                                    }
                                }

                                CustomTextField(
                                    value = fahrzeug.fahrzeugnummerIntern,
                                    onValueChange = { newValue ->
                                        fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                            list[index] =
                                                list[index].copy(
                                                    fahrzeugnummerIntern = newValue
                                                )
                                        }
                                        hasUnsavedChanges = true
                                    },
                                    label = { Text("Weitere Fahrzgnr.") },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Column(modifier = Modifier.weight(1f)) {
                                    fahrzeug.lackierungen.forEachIndexed { lackIndex, lack ->
                                        CustomTextField(
                                            value = lack,
                                            onValueChange = { newValue ->
                                                fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                                    val newLacks =
                                                        list[index].lackierungen.toMutableList()
                                                    newLacks[lackIndex] = newValue
                                                    list[index] =
                                                        list[index].copy(lackierungen = newLacks)
                                                }
                                                hasUnsavedChanges = true
                                            },
                                            label = { Text("Lackierung/Werbung") },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Spacer(Modifier.height(8.dp))
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        if (fahrzeuge.size > 1) {
                                            fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                                list.removeAt(index)
                                            }
                                            hasUnsavedChanges = true
                                        }
                                    },
                                    enabled = fahrzeuge.size > 1 // Button deaktivieren, wenn nur 1 Fahrzeug
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = "Fahrzeug entfernen",
                                        tint = Color.White.takeIf { fahrzeuge.size > 1 }
                                            ?: Color.Gray
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        if (fahrzeuge.size < 12) {
                                            val neuerIndex = fahrzeuge.size

                                            fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                                list.add(EisenbahnEintrag())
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
                                        tint = if (fahrzeuge.size < 12) Color.White else Color.Gray
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }

                if (lokbespannt) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, TrainRed, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            CustomTextField(
                                value = wagenzahl,
                                onValueChange = {
                                    val filtered = it.filter { c -> c.isDigit() }.take(3)
                                    wagenzahl = filtered
                                    hasUnsavedChanges = true
                                },
                                label = { Text("Anz. Waggons") },
                                modifier = Modifier.weight(0.4f),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number
                                )
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            val anzahl = wagenzahl.toIntOrNull()?.coerceIn(0, 10) ?: 0
                            val lokAnzahl = fahrzeuge.count {
                                it.fahrzeugnummer.isNotBlank() ||
                                        it.eigenname.isNotBlank() ||
                                        it.fahrzeugnummerIntern.isNotBlank() ||
                                        it.uics.any { uic -> uic.isNotBlank() } ||
                                        it.lackierungen.any { lack -> lack.isNotBlank() }
                            }

                            var sandwichModus by rememberSaveable { mutableStateOf(false) }

                            Text(
                                text = buildString {
                                    if (wagenzahl.isBlank()) {
                                        repeat(lokAnzahl) { append("🚂") }
                                        append("❓")
                                    } else {
                                        if (sandwichModus && lokAnzahl >= 2) {
                                            val vorne = (lokAnzahl + 1) / 2   // Aufrunden
                                            val hinten = lokAnzahl / 2        // Abrunden

                                            repeat(vorne) { append("🚂") }
                                            repeat(anzahl) { append("🚃") }
                                            repeat(hinten) { append("🚂") }
                                        } else {
                                            repeat(lokAnzahl) { append("🚂") }
                                            repeat(anzahl) { append("🚃") }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(0.6f)
                                    .clickable(enabled = lokAnzahl >= 2) {
                                        sandwichModus = !sandwichModus
                                    }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }

                LaunchedEffect(lokbespannt) {
                    if (!lokbespannt && wagenzahl.isNotEmpty()) {
                        wagenzahl = ""
                        hasUnsavedChanges = true
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CustomTextField(
                        zugnummer,
                        {
                            zugnummer = it
                            hasUnsavedChanges = true
                        }, { Text("Zugnummer") },
                        modifier = Modifier.weight(1f)
                    )
                    CustomTextField(
                        value = gefahrgut,
                        onValueChange = { input ->
                            val filtered =
                                input.filter { it.isDigit() || it == ',' || it.isWhitespace() }

                            gefahrgut = filtered

                            // Automatisch Fracht setzen, wenn UN-Nummer bekannt
                            val zugeordneteFracht = unnummern[filtered]
                            if (zugeordneteFracht != null) {
                                frachten = setOf(zugeordneteFracht)
                            }

                            hasUnsavedChanges = true
                        },
                        label = { Text("UN-Nummer") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Black,
                            unfocusedBorderColor = Color.Black,
                            unfocusedLabelColor = Color.Black,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedContainerColor = Orange,
                            unfocusedContainerColor = Orange
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        )
                    )
                }

                LaunchedEffect(lokbespannt) {
                    if (!lokbespannt && wagenzahl.isNotEmpty()) {
                        wagenzahl = ""
                        hasUnsavedChanges = true
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                val frachtOptionen = listOf(
                    "Container (allg.)",
                    "Lkw-Auflieger (allg.)",
                    "Säcke (allg.)",
                    "Stückgut (allg.)",
                    "Briefe",
                    "Pakete",
                    "Lebensmittel",
                    "Baumaterialien",
                    "Glas",
                    "Kühlwaren",
                    "Medizinische Güter",
                    "Fahrzeuge (allg.)",
                    "Autos",
                    "Lastkraftwagen",
                    "Militärfahrzeuge",
                    "Schienenfahrzeug(e)",
                    "Militärische Güter",
                    "Holz",
                    "Papier/Pappe",
                    "Tiere (allg.)",
                    "Schweine",
                    "Rinder",
                    "Hühner",
                    "Schafe",
                    "Pferde",
                    "Zootiere",
                    "Tierprodukte",
                    "Möbel",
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

                val zeigeFracht = wagenzahl.isBlank() || (wagenzahl.toIntOrNull() ?: 0) > 0

                LaunchedEffect(wagenzahl) {
                    if (wagenzahl == "0" && frachten.isNotEmpty()) {
                        frachten = emptySet()
                        hasUnsavedChanges = true
                    }
                }

                if (zeigeFracht) {
                    MultiDropdown(
                        label = "\uD83D\uDCE6 Fracht",
                        options = frachtOptionen,
                        selectedOptions = frachten,
                        onSelectionChange = {
                            frachten = it
                            hasUnsavedChanges = true
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Row(modifier = Modifier.fillMaxWidth()) {
                    CustomTextField(
                        value = betreiber,
                        onValueChange = {
                            betreiber = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("Betreiber") },
                        modifier = Modifier.weight(3f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    val landAusKennzeichen = fahrzeughalter
                        .substringBefore("-")
                        .trim()
                        .uppercase()
                        .takeIf {
                            fahrzeughalter.contains("-") &&
                                    laenderKfzEmoji.containsKey(it)
                        }

                    CustomTextField(
                        value = fahrzeughalter,
                        onValueChange = {
                            fahrzeughalter = it.uppercase()
                            hasUnsavedChanges = true
                        },
                        label = { Text("Fzghalter") },
                        trailingIcon = {
                            landAusKennzeichen?.let { land ->
                                Text(
                                    text = laenderKfzEmoji[land]!!,
                                    fontSize = 22.sp
                                )
                            }
                        },
                        modifier = Modifier.weight(2f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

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
                            val i = index.roundToInt()
                            spurweiteIndex = i
                            hasUnsavedChanges = true
                        },
                        valueRange = 0f..(spurweitenMap.size - 1).toFloat(),
                        steps = spurweitenMap.size - 2,
                        colors = SliderDefaults.colors(
                            thumbColor = TrainRed,
                            activeTrackColor = TrainRed
                        )
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(8.dp)
                ) {
                    FilterTag(
                        label = "⚙\uFE0F Zahnradantrieb",
                        selected = traktion,
                        onClick = { traktion = !traktion },
                        selectedColor = TrainRed,
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(thickness = 2.dp, color = TrainRed)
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
                        label = { Text("\uD83D\uDDFA Ort/Strecke") },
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

                CustomTextField(gleis, {
                    gleis = it
                    hasUnsavedChanges = true
                }, { Text("\uD83D\uDEE4 Befahrenes Gleis") })

                Spacer(modifier = Modifier.height(8.dp))

                val statusOptionen = listOf(
                    "Fährt",
                    "Steht (aktiv)",
                    "Wird beladen",
                    "Wird entladen",
                    "Wird geladen/getankt",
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

                        CustomTextField(link, {
                            link = it
                            hasUnsavedChanges = true
                        }, { Text("🌐 Webseite des Zugs") })

                        CustomTextField(
                            value = liniennummer,
                            onValueChange = {
                                liniennummer = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("Linie") },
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
                                ?: IdGenerator.generateId(
                                    "Güterzüge",
                                    db.gueterzuegeDao()
                                )

                            val gueltigeFahrzeuge = fahrzeuge
                                .dropLastWhile { f ->
                                    f.fahrzeugnummer.isBlank() &&
                                            f.fahrzeugnummerIntern.isBlank() &&
                                            f.eigenname.isBlank() &&
                                            f.uics.all { it.isBlank() } &&
                                            f.lackierungen.all { it.isBlank() }
                                }

                            val gespeicherteFahrzeugnummern = gueltigeFahrzeuge
                                .joinToString(", ") {
                                    it.fahrzeugnummer.trim()
                                }

                            val gespeicherteFahrzeugnummernIntern = gueltigeFahrzeuge
                                .joinToString(", ") {
                                    it.fahrzeugnummerIntern.trim()
                                }

                            val gespeicherteEigennamen = gueltigeFahrzeuge
                                .joinToString(", ") {
                                    it.eigenname.trim()
                                }

                            val gespeicherteUICs = gueltigeFahrzeuge
                                .joinToString(", ") {
                                    it.uics.filter { u -> u.isNotBlank() }.joinToString("|")
                                }

                            val gespeicherteLackierungen = gueltigeFahrzeuge
                                .joinToString(", ") {
                                    it.lackierungen.filter { l -> l.isNotBlank() }.joinToString("|")
                                }

                            val item = Gueterzuege(
                                id = newId,
                                gattung = gattung,
                                historisch = historisch,
                                autonom = autonom,
                                experimentell = experimentell,
                                lokbespannt = lokbespannt,
                                militaer = militaer,
                                wagenzahl = wagenzahl,
                                traktion = traktion,
                                hersteller = hersteller,
                                modell = modell,
                                fahrzeugnummer = gespeicherteFahrzeugnummern,
                                uic = gespeicherteUICs,
                                fahrzeugnummerintern = gespeicherteFahrzeugnummernIntern,
                                eigenname = gespeicherteEigennamen,
                                fahrzeughalter = fahrzeughalter,
                                fracht = frachten.joinToString(", "),
                                gefahrgut = gefahrgut,
                                lackierung = gespeicherteLackierungen,
                                zugnummer = zugnummer,
                                liniennummer = liniennummer,
                                einsatz = einsatz,
                                von = von,
                                nach = nach,
                                betreiber = betreiber,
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
                                bild = bild,
                                mitgefahren = mitgefahren,
                                ohr = ohr,
                                favorit = favorit
                            )
                            db.gueterzuegeDao().upsert(item)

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
                            defaultColor = TrainRed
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
        })
}

@Composable
fun ArbeitszuegeForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "zuga_${System.currentTimeMillis()}.jpg")
    }

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var lokbespannt by rememberSaveable { mutableStateOf(false) }
    var traktion by rememberSaveable { mutableStateOf(false) }
    var militaer by rememberSaveable { mutableStateOf(false) }
    var wagenzahl by rememberSaveable { mutableStateOf("") }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var modell by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummern by rememberSaveable { mutableStateOf(listOf("")) }
    var uicNummern by rememberSaveable { mutableStateOf(listOf("")) }
    var fahrzeughalter by rememberSaveable { mutableStateOf("") }
    var einsatz by rememberSaveable { mutableStateOf("") }
    var blinklicht by rememberSaveable { mutableStateOf(false) }
    var von by rememberSaveable { mutableStateOf("") }
    var nach by rememberSaveable { mutableStateOf("") }
    var betreiber by rememberSaveable { mutableStateOf("") }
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
    var favorit by rememberSaveable { mutableStateOf(false) }
    var mitgefahren by rememberSaveable { mutableStateOf(false) }
    var ohr by rememberSaveable { mutableStateOf(false) }

    var hasUnsavedChanges by rememberSaveable { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var eintrag by remember { mutableStateOf<Arbeitszuege?>(null) }
    val isEdit = id != null
    if (!isEdit && fahrzeugnummern.isEmpty()) fahrzeugnummern = listOf("")
    if (!isEdit && uicNummern.isEmpty()) uicNummern = listOf("")

    var spurweiteIndex by rememberSaveable { mutableStateOf(15) } // Normalspur als Standard

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.arbeitszuegeDao().getById(id) }
        }
    }

    var fahrzeuge by rememberSaveable(
        stateSaver = listSaver(
            save = { list ->
                list.flatMap {
                    listOf(
                        it.fahrzeugnummer,
                        it.fahrzeugnummerIntern,
                        it.eigenname,
                        it.uics.firstOrNull().orEmpty(),
                        it.lackierungen.firstOrNull().orEmpty()
                    )
                }
            },
            restore = { restored ->
                restored.chunked(5).map {
                    EisenbahnEintrag(
                        fahrzeugnummer = it.getOrNull(0).orEmpty(),
                        fahrzeugnummerIntern = it.getOrNull(1).orEmpty(),
                        eigenname = it.getOrNull(2).orEmpty(),
                        uics = mutableListOf(it.getOrNull(3).orEmpty()),
                        lackierungen = mutableListOf(it.getOrNull(4).orEmpty())
                    )
                }
            }
        )
    ) {
        mutableStateOf(listOf(EisenbahnEintrag()))
    }

    LaunchedEffect(spurweiteIndex) {
        spurweite = spurweitenMap[spurweiteIndex]
    }

    LaunchedEffect(eintrag) {
        eintrag?.let {
            gattung = it.gattung
            autonom = it.autonom
            experimentell = it.experimentell
            historisch = it.historisch
            lokbespannt = it.lokbespannt
            traktion = it.traktion
            militaer = it.militaer
            wagenzahl = it.wagenzahl
            hersteller = it.hersteller
            modell = it.modell
            fahrzeughalter = it.fahrzeughalter
            einsatz = it.einsatz
            blinklicht = it.blinklicht
            von = it.von
            nach = it.nach
            betreiber = it.betreiber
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
            ohr = it.ohr
            favorit = it.favorit
            bild = it.bild
            tags = it.tags

            val nummern = it.fahrzeugnummer.split(",").map(String::trim)
            val interneNummern = it.fahrzeugnummerintern.split(",").map(String::trim)
            val namen = it.eigenname.split(",").map(String::trim)
            val uics = it.uic.split(",").map(String::trim)
            val lackierungen = it.lackierung.split(",").map(String::trim)

            val max = maxOf(
                nummern.size,
                interneNummern.size,
                namen.size,
                uics.size,
                lackierungen.size
            )

            fahrzeuge = (0 until max).map { i ->
                EisenbahnEintrag(
                    fahrzeugnummer = nummern.getOrNull(i).orEmpty(),
                    fahrzeugnummerIntern = interneNummern.getOrNull(i).orEmpty(),
                    eigenname = namen.getOrNull(i).orEmpty(),
                    uics = mutableListOf(uics.getOrNull(i).orEmpty()),
                    lackierungen = mutableListOf(lackierungen.getOrNull(i).orEmpty())
                )
            }

            if (
                !isEdit &&
                (
                        fahrzeuge.isEmpty() ||
                                fahrzeuge.last().fahrzeugnummer.isNotBlank() ||
                                fahrzeuge.last().fahrzeugnummerIntern.isNotBlank() ||
                                fahrzeuge.last().eigenname.isNotBlank() ||
                                fahrzeuge.last().uics.any { it.isNotBlank() } ||
                                fahrzeuge.last().lackierungen.any { it.isNotBlank() }
                        )
            ) {
                fahrzeuge = fahrzeuge + EisenbahnEintrag()
            }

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
                        if (id == null) "Arbeitszüge" else "Bearbeiten: Arbeitszüge",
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TrainRedDark)
            )
        },
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(scrollState)
            ) {
                Text(
                    "Unterbau, Oberleitung, Netzinstandhaltung",
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
                )

                Spacer(modifier = Modifier.height(8.dp))
                var offset by rememberSaveable { mutableStateOf(0) }
                var currentArbeitszug by remember { mutableStateOf<Arbeitszuege?>(null) }

                LaunchedEffect(offset) {
                    currentArbeitszug = withContext(Dispatchers.IO) {
                        db.arbeitszuegeDao().getPaged(1, offset).firstOrNull()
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
                                currentArbeitszug?.let {
                                    gattung = it.gattung
                                    autonom = it.autonom
                                    lokbespannt = it.lokbespannt
                                    traktion = it.traktion
                                    militaer = it.militaer
                                    hersteller = it.hersteller
                                    modell = it.modell
                                    betreiber = it.betreiber
                                    einsatz = it.einsatz
                                    blinklicht = it.blinklicht
                                    fahrzeughalter = it.fahrzeughalter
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
                                containerColor = TrainRedDark,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = buildString {
                                    val entry = currentArbeitszug
                                    if (entry == null) {
                                        append("Keine Vorlage vorhanden")
                                    } else {
                                        append("")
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
                    GattungsEintrag.TextEintrag("Arbeitszug (allg.)"),
                    GattungsEintrag.DividerEintrag,
                    GattungsEintrag.HeaderEintrag("Bau & Instandhaltung"),
                    GattungsEintrag.DividerEintrag,
                    GattungsEintrag.TextEintrag("Bau-/Instandhaltungszug (allg.)"),
                    GattungsEintrag.TextEintrag("Gleisstopfmaschine"),
                    GattungsEintrag.TextEintrag("Schotterplaniermaschine"),
                    GattungsEintrag.TextEintrag("Schleifwagen"),
                    GattungsEintrag.TextEintrag("Turmtriebwagen"),
                    GattungsEintrag.TextEintrag("Mess-/Diagnosezug"),
                    GattungsEintrag.TextEintrag("Schienendrehkran"),
                    GattungsEintrag.TextEintrag("Schneeschleuder"),
                    GattungsEintrag.TextEintrag("Hilfszug"),
                    GattungsEintrag.DividerEintrag,
                    GattungsEintrag.HeaderEintrag("Lokomotiven & Wagen"),
                    GattungsEintrag.DividerEintrag,
                    GattungsEintrag.TextEintrag("Lok (solo)"),
                    GattungsEintrag.TextEintrag("Rangierlok"),
                    GattungsEintrag.TextEintrag("Treidellok"),
                    GattungsEintrag.TextEintrag("Arbeitszugwagen (solo)"),
                    GattungsEintrag.TextEintrag("Weichentransportwagen"),
                    GattungsEintrag.DividerEintrag,
                    GattungsEintrag.HeaderEintrag("Sonstige"),
                    GattungsEintrag.DividerEintrag,
                    GattungsEintrag.TextEintrag("Grubenbahn"),
                    GattungsEintrag.TextEintrag("Draisine"),
                    GattungsEintrag.TextEintrag("Sonstiges"),
                )

                var expanded by remember { mutableStateOf(false) }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(thickness = 2.dp, color = TrainRedDark)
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
                HorizontalDivider(thickness = 2.dp, color = TrainRedDark)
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
                                    color = TrainRedDark
                                )

                                is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                    thickness = 2.dp,
                                    color = TrainRedDark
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
                        selectedColor = TrainRedDark,
                    )

                    FilterTag(
                        label = "🎩 Historisch",
                        selected = historisch,
                        onClick = { historisch = !historisch },
                        selectedColor = TrainRedDark,
                    )

                    FilterTag(
                        label = "📐 Prototyp",
                        selected = experimentell,
                        onClick = { experimentell = !experimentell },
                        selectedColor = TrainRedDark,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(8.dp)
                ) {
                    FilterTag(
                        label = "\uD83D\uDE82 Lokbespannt",
                        selected = lokbespannt,
                        onClick = { lokbespannt = !lokbespannt },
                        selectedColor = TrainRedDark,
                    )

                    FilterTag(
                        label = "\uD83C\uDF96 Militär",
                        selected = militaer,
                        onClick = { militaer = !militaer },
                        selectedColor = OliveDark,
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CustomTextField(
                        value = hersteller,
                        onValueChange = {
                            hersteller = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("Hersteller") },
                        modifier = Modifier.weight(1f)
                    )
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

                val focusRequesters = remember(fahrzeuge.size) {
                    List(fahrzeuge.size) { FocusRequester() }
                }

                var focusNeuesFahrzeug by remember { mutableIntStateOf(-1) }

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
                                .border(2.dp, TrainRedDark, RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {

                            // Fahrzeugnummer + Eigenname
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CustomTextField(
                                    value = fahrzeug.fahrzeugnummer,
                                    onValueChange = { newValue ->
                                        fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                            list[index] =
                                                list[index].copy(fahrzeugnummer = newValue)
                                        }
                                        hasUnsavedChanges = true
                                    },
                                    label = {
                                        Text(
                                            if (lokbespannt)
                                                "${index + 1}. Lok-Nummer"
                                            else
                                                "${index + 1}. Fahrzeugnummer"
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .focusRequester(focusRequesters[index])
                                )

                                CustomTextField(
                                    value = fahrzeug.eigenname,
                                    onValueChange = { newValue ->
                                        fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                            list[index] =
                                                list[index].copy(eigenname = newValue)
                                        }
                                        hasUnsavedChanges = true
                                    },
                                    label = { Text("\uD83D\uDD20 Eigenname") },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            val uic = fahrzeug.uics.firstOrNull().orEmpty()

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    val validation = validateUic(uic, uicBauart)

                                    CustomTextField(
                                        value = uic,
                                        onValueChange = { newValue ->
                                            val filtered =
                                                newValue.filter { it.isDigit() || it == ' ' || it == '-' }

                                            val digitsOnly = filtered.filter { it.isDigit() }

                                            if (digitsOnly.length <= 12) {

                                                val newUics = fahrzeug.uics.toMutableList()
                                                if (newUics.isEmpty()) newUics.add("")
                                                newUics[0] = filtered

                                                fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                                    list[index] =
                                                        list[index].copy(uics = newUics)
                                                }

                                                hasUnsavedChanges = true
                                            }
                                        },
                                        label = { Text("UIC-Kennzeichen") },
                                        modifier = Modifier.fillMaxWidth(),
                                        isError = validation.digits.length == 12 && !validation.isValid,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White,
                                            errorTextColor = Color.White,
                                            focusedLabelColor = Color.White,
                                            unfocusedLabelColor = Color.Gray,
                                            errorLabelColor = Color.White,
                                            disabledLabelColor = Color.Gray,
                                            focusedBorderColor = if (validation.isValid) Blue else MaterialTheme.colorScheme.outline,
                                            unfocusedBorderColor = if (validation.isValid) Blue else MaterialTheme.colorScheme.outline,
                                            errorBorderColor = Violet,
                                            cursorColor = Color.White,
                                            errorCursorColor = Color.White
                                        ),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                    )

                                    validation.message?.let {
                                        Text(
                                            text = it,
                                            color = if (validation.isValid) Blue else Violet,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(top = 2.dp, start = 4.dp)
                                        )
                                    }
                                }

                                CustomTextField(
                                    value = fahrzeug.fahrzeugnummerIntern,
                                    onValueChange = { newValue ->
                                        fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                            list[index] =
                                                list[index].copy(
                                                    fahrzeugnummerIntern = newValue
                                                )
                                        }
                                        hasUnsavedChanges = true
                                    },
                                    label = { Text("Weitere Fahrzgnr.") },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Column(modifier = Modifier.weight(1f)) {
                                    fahrzeug.lackierungen.forEachIndexed { lackIndex, lack ->
                                        CustomTextField(
                                            value = lack,
                                            onValueChange = { newValue ->
                                                fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                                    val newLacks =
                                                        list[index].lackierungen.toMutableList()
                                                    newLacks[lackIndex] = newValue
                                                    list[index] =
                                                        list[index].copy(lackierungen = newLacks)
                                                }
                                                hasUnsavedChanges = true
                                            },
                                            label = { Text("Lackierung/Werbung") },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Spacer(Modifier.height(8.dp))
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        if (fahrzeuge.size > 1) {
                                            fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                                list.removeAt(index)
                                            }
                                            hasUnsavedChanges = true
                                        }
                                    },
                                    enabled = fahrzeuge.size > 1 // Button deaktivieren, wenn nur 1 Fahrzeug
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = "Fahrzeug entfernen",
                                        tint = Color.White.takeIf { fahrzeuge.size > 1 }
                                            ?: Color.Gray
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        if (fahrzeuge.size < 12) {
                                            val neuerIndex = fahrzeuge.size

                                            fahrzeuge = fahrzeuge.toMutableList().also { list ->
                                                list.add(EisenbahnEintrag())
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
                                        tint = if (fahrzeuge.size < 12) Color.White else Color.Gray
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }

                if (lokbespannt) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, TrainRedDark, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            CustomTextField(
                                value = wagenzahl,
                                onValueChange = {
                                    val filtered = it.filter { c -> c.isDigit() }.take(2)
                                    wagenzahl = filtered
                                    hasUnsavedChanges = true
                                },
                                label = { Text("Anz. Waggons") },
                                modifier = Modifier.weight(0.4f),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number
                                )
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            val anzahl = wagenzahl.toIntOrNull()?.coerceIn(0, 10) ?: 0
                            val lokAnzahl = fahrzeuge.count {
                                it.fahrzeugnummer.isNotBlank() ||
                                        it.eigenname.isNotBlank() ||
                                        it.fahrzeugnummerIntern.isNotBlank() ||
                                        it.uics.any { uic -> uic.isNotBlank() } ||
                                        it.lackierungen.any { lack -> lack.isNotBlank() }
                            }

                            var sandwichModus by rememberSaveable { mutableStateOf(false) }

                            Text(
                                text = buildString {
                                    if (wagenzahl.isBlank()) {
                                        repeat(lokAnzahl) { append("🚂") }
                                        append("❓")
                                    } else {
                                        if (sandwichModus && lokAnzahl >= 2) {
                                            val vorne = (lokAnzahl + 1) / 2   // Aufrunden
                                            val hinten = lokAnzahl / 2        // Abrunden

                                            repeat(vorne) { append("🚂") }
                                            repeat(anzahl) { append("🚃") }
                                            repeat(hinten) { append("🚂") }
                                        } else {
                                            repeat(lokAnzahl) { append("🚂") }
                                            repeat(anzahl) { append("🚃") }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(0.6f)
                                    .clickable(enabled = lokAnzahl >= 2) {
                                        sandwichModus = !sandwichModus
                                    }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }

                LaunchedEffect(lokbespannt) {
                    if (!lokbespannt && wagenzahl.isNotEmpty()) {
                        wagenzahl = ""
                        hasUnsavedChanges = true
                    }
                }

                CustomTextField(
                    einsatz,
                    { einsatz = it },
                    {
                        Text(
                            "Einsatzzweck"
                        )
                    })
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    CustomTextField(
                        value = betreiber,
                        onValueChange = {
                            betreiber = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("Betreiber") },
                        modifier = Modifier.weight(3f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    val landAusKennzeichen = fahrzeughalter
                        .substringBefore("-")
                        .trim()
                        .uppercase()
                        .takeIf {
                            fahrzeughalter.contains("-") &&
                                    laenderKfzEmoji.containsKey(it)
                        }

                    CustomTextField(
                        value = fahrzeughalter,
                        onValueChange = {
                            fahrzeughalter = it.uppercase()
                            hasUnsavedChanges = true
                        },
                        label = { Text("Fzghalter") },
                        trailingIcon = {
                            landAusKennzeichen?.let { land ->
                                Text(
                                    text = laenderKfzEmoji[land]!!,
                                    fontSize = 22.sp
                                )
                            }
                        },
                        modifier = Modifier.weight(2f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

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
                            val i = index.roundToInt()
                            spurweiteIndex = i
                            hasUnsavedChanges = true
                        },
                        valueRange = 0f..(spurweitenMap.size - 1).toFloat(),
                        steps = spurweitenMap.size - 2,
                        colors = SliderDefaults.colors(
                            thumbColor = TrainRedDark,
                            activeTrackColor = TrainRedDark
                        )
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(8.dp)
                ) {
                    FilterTag(
                        label = "⚙\uFE0F Zahnradantrieb",
                        selected = traktion,
                        onClick = { traktion = !traktion },
                        selectedColor = TrainRedDark,
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(thickness = 2.dp, color = TrainRedDark)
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
                        label = { Text("\uD83D\uDDFA Ort/Strecke") },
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

                CustomTextField(gleis, {
                    gleis = it
                    hasUnsavedChanges = true
                }, { Text("\uD83D\uDEE4 Befahrenes Gleis") })

                Spacer(modifier = Modifier.height(8.dp))

                val statusOptionen = listOf(
                    "Fährt",
                    "Steht (aktiv)",
                    "Im Arbeitseinsatz",
                    "In Bereitschaft",
                    "Wird geladen/getankt",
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

                        CustomTextField(link, {
                            link = it
                            hasUnsavedChanges = true
                        }, { Text("🌐 Webseite des Zugs") })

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
                                    "Arbeitszüge",
                                    db.arbeitszuegeDao()
                                )

                            val gueltigeFahrzeuge = fahrzeuge
                                .dropLastWhile { f ->
                                    f.fahrzeugnummer.isBlank() &&
                                            f.fahrzeugnummerIntern.isBlank() &&
                                            f.eigenname.isBlank() &&
                                            f.uics.all { it.isBlank() } &&
                                            f.lackierungen.all { it.isBlank() }
                                }

                            val gespeicherteFahrzeugnummern = gueltigeFahrzeuge
                                .joinToString(", ") {
                                    it.fahrzeugnummer.trim()
                                }

                            val gespeicherteFahrzeugnummernIntern = gueltigeFahrzeuge
                                .joinToString(", ") {
                                    it.fahrzeugnummerIntern.trim()
                                }

                            val gespeicherteEigennamen = gueltigeFahrzeuge
                                .joinToString(", ") {
                                    it.eigenname.trim()
                                }

                            val gespeicherteUICs = gueltigeFahrzeuge
                                .joinToString(", ") {
                                    it.uics.filter { u -> u.isNotBlank() }.joinToString("|")
                                }

                            val gespeicherteLackierungen = gueltigeFahrzeuge
                                .joinToString(", ") {
                                    it.lackierungen.filter { l -> l.isNotBlank() }.joinToString("|")
                                }

                            val item = Arbeitszuege(
                                id = newId,
                                gattung = gattung,
                                historisch = historisch,
                                autonom = autonom,
                                experimentell = experimentell,
                                lokbespannt = lokbespannt,
                                wagenzahl = wagenzahl,
                                traktion = traktion,
                                militaer = militaer,
                                hersteller = hersteller,
                                modell = modell,
                                fahrzeugnummer = gespeicherteFahrzeugnummern,
                                uic = gespeicherteUICs,
                                fahrzeugnummerintern = gespeicherteFahrzeugnummernIntern,
                                fahrzeughalter = fahrzeughalter,
                                eigenname = gespeicherteEigennamen,
                                lackierung = gespeicherteLackierungen,
                                einsatz = einsatz,
                                blinklicht = blinklicht,
                                von = von,
                                nach = nach,
                                betreiber = betreiber,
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
                                bild = bild,
                                mitgefahren = mitgefahren,
                                ohr = ohr,
                                favorit = favorit
                            )
                            db.arbeitszuegeDao().upsert(item)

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
                            defaultColor = TrainRedDark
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
        })
}