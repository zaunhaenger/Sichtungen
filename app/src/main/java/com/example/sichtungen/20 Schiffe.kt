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
import androidx.compose.material.icons.filled.ContentCopy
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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.sichtungen.DataClass.Arbeitsschiffe
import com.example.sichtungen.DataClass.Frachtschiffe
import com.example.sichtungen.DataClass.Schiffe
import com.example.sichtungen.DataClass.Traegerschiffe
import com.example.sichtungen.DataClass.Uboote
import com.example.sichtungen.kuerzel.eisklassen
import com.example.sichtungen.ui.theme.Amber
import com.example.sichtungen.ui.theme.Blue
import com.example.sichtungen.ui.theme.Green
import com.example.sichtungen.ui.theme.TealLight
import com.example.sichtungen.ui.theme.Teal
import com.example.sichtungen.ui.theme.TealDark
import com.example.sichtungen.ui.theme.TealDarker
import com.example.sichtungen.ui.theme.TealDarkest
import com.example.sichtungen.ui.theme.Violet
import com.example.sichtungen.ui.theme.OliveDark
import com.example.sichtungen.ui.theme.Orange
import com.example.sichtungen.ui.theme.OrangeDarker
import com.example.sichtungen.ui.theme.White
import com.example.sichtungen.utils.BilderPicker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

val gewaesserartOptionen = listOf( //Ohne U-Boote und Trägerschiffe
    "Meer",
    "Seehafen",
    "Fluss",
    "Fluss aufwärts",
    "Fluss abwärts",
    "Fluss quer",
    "Kanal",
    "Förde",
    "See",
    "Binnenhafen",
    "Bach",
    "Kolk",
    "Sonstiges",
    "Unbekannt"
)

@Composable
fun SchiffeForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "schp_${System.currentTimeMillis()}.jpg")
    }

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var zweirichtung by rememberSaveable { mutableStateOf(false) }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var klasse by rememberSaveable { mutableStateOf("") }
    var bauform by rememberSaveable { mutableStateOf("") }
    var masten by rememberSaveable { mutableStateOf("") }
    var eisklasse by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var eigenname by rememberSaveable { mutableStateOf("") }
    var antriebe by remember { mutableStateOf<Set<String>>(emptySet()) }
    var mmsi by rememberSaveable { mutableStateOf("") }
    var callsign by rememberSaveable { mutableStateOf("") }
    var lackierung by rememberSaveable { mutableStateOf("") }
    var liniennummer by rememberSaveable { mutableStateOf("") }
    var zielanzeiger by rememberSaveable { mutableStateOf("") }
    var einsatz by rememberSaveable { mutableStateOf("") }
    var betreiber by rememberSaveable { mutableStateOf("") }
    var verbund by rememberSaveable { mutableStateOf("") }
    var flagge by rememberSaveable { mutableStateOf("") }
    var heimathafen by rememberSaveable { mutableStateOf("") }
    var land by rememberSaveable {
        mutableStateOf(
            context.getSharedPreferences(
                "Einstellungen",
                Context.MODE_PRIVATE
            ).getString("standard_land", "") ?: ""
        )
    }
    var ort by rememberSaveable { mutableStateOf("") }
    var von by rememberSaveable { mutableStateOf("") }
    var nach by rememberSaveable { mutableStateOf("") }
    var gewaesserart by rememberSaveable { mutableStateOf("") }
    var gewaesser by rememberSaveable { mutableStateOf("") }
    var position by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("") }
    var zustand by rememberSaveable { mutableStateOf("") }
    var bild by rememberSaveable { mutableStateOf(listOf<String>()) }
    var vermerk by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf("#") }
    var quelle by rememberSaveable { mutableStateOf("") }
    var exfahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var exbetreiber by rememberSaveable { mutableStateOf("") }
    var unfertig by rememberSaveable { mutableStateOf(false) }
    var fremdeintrag by rememberSaveable { mutableStateOf(false) }
    var link by rememberSaveable { mutableStateOf("") }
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
    var richtungManuell by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var eintrag by remember { mutableStateOf<Schiffe?>(null) }
    val isEdit = id != null

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.schiffeDao().getById(id) }
        }
    }

    LaunchedEffect(eintrag) {
        eintrag?.let {
            gattung = it.gattung
            autonom = it.autonom
            historisch = it.historisch
            experimentell = it.experimentell
            zweirichtung = it.zweirichtung
            hersteller = it.hersteller
            klasse = it.klasse
            bauform = it.bauform
            masten = it.masten
            eisklasse = it.eisklasse
            fahrzeugnummer = it.fahrzeugnummer
            eigenname = it.eigenname
            antriebe = it.antrieb
                .split(",")
                .map { s -> s.trim() }
                .filter { s -> s.isNotBlank() }
                .toSet()
            liniennummer = it.liniennummer
            zielanzeiger = it.zielanzeiger
            einsatz = it.einsatz
            mmsi = it.mmsi
            callsign = it.callsign
            lackierung = it.lackierung
            betreiber = it.betreiber
            verbund = it.verbund
            flagge = it.flagge
            heimathafen = it.heimathafen
            von = it.von
            nach = it.nach
            gewaesserart = it.gewaesserart
            gewaesser = it.gewaesser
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
            link = it.link
            datetime = it.datetime
            mitgefahren = it.mitgefahren
            sitzplatz = it.sitzplatz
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
                        if (id == null) "Passagierschiffe" else "Bearbeiten: Passagierschiffe",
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
                    containerColor = TealLight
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
                "Boote, Katamarane, Schiffe mit Gesicht",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
            )

            Spacer(modifier = Modifier.height(8.dp))

            var offset by rememberSaveable { mutableIntStateOf(0) }
            var currentSchiff by remember { mutableStateOf<Schiffe?>(null) }

            LaunchedEffect(offset) {
                currentSchiff = withContext(Dispatchers.IO) {
                    db.schiffeDao().getPaged(1, offset).firstOrNull()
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
                            currentSchiff?.let {
                                gattung = it.gattung
                                autonom = it.autonom
                                zweirichtung = it.zweirichtung
                                hersteller = it.hersteller
                                klasse = it.klasse
                                bauform = it.bauform
                                masten = it.masten
                                eisklasse = it.eisklasse
                                antriebe = it.antrieb
                                    .split(",")
                                    .map { s -> s.trim() }
                                    .filter { s -> s.isNotBlank() }
                                    .toSet()
                                einsatz = it.einsatz
                                betreiber = it.betreiber
                                verbund = it.verbund
                                flagge = it.flagge
                                heimathafen = it.heimathafen
                                von = it.von
                                nach = it.nach
                                gewaesserart = it.gewaesserart
                                gewaesser = it.gewaesser
                                land = it.land
                                ort = it.ort
                                position = it.position
                                status = it.status
                                zustand = it.zustand
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TealLight,
                            contentColor = Color.Black
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                val entry = currentSchiff
                                if (entry == null) {
                                    append("Keine Vorlage vorhanden")
                                } else {
                                    append(entry.gattung)
                                    if (!entry.betreiber.isNullOrBlank()) append(" ${entry.betreiber}")
                                    if (!entry.ort.isNullOrBlank() || !entry.position.isNullOrBlank() || !entry.status.isNullOrBlank()) {
                                        append(", ")
                                        when {
                                            !entry.position.isNullOrBlank() -> append(entry.position)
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
                GattungsEintrag.TextEintrag("Passagierschiff (allg.)"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Passagier- & Fährschiffe"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Kreuzfahrtschiff"),
                GattungsEintrag.TextEintrag("Eisenbahn-/RoPax-Fähre"),
                GattungsEintrag.TextEintrag("Eisenbahn-/RoRo-Fähre"),
                GattungsEintrag.TextEintrag("RoPax-Fähre"),
                GattungsEintrag.TextEintrag("RoRo-Fähre"),
                GattungsEintrag.TextEintrag("Personenfähre"),
                GattungsEintrag.TextEintrag("Ausflugsschiff"),
                GattungsEintrag.TextEintrag("Kabinenfahrgastschiff"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Freizeit & Sport"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Megayacht"),
                GattungsEintrag.TextEintrag("Yacht"),
                GattungsEintrag.TextEintrag("Rennboot"),
                GattungsEintrag.TextEintrag("Speedboot"),
                GattungsEintrag.TextEintrag("Motorboot"),
                GattungsEintrag.TextEintrag("Segelboot"),
                GattungsEintrag.TextEintrag("Ruderboot"),
                GattungsEintrag.TextEintrag("Tretboot"),
                GattungsEintrag.TextEintrag("Schlauchboot"),
                GattungsEintrag.TextEintrag("Kanu"),
                GattungsEintrag.TextEintrag("Kajak"),
                GattungsEintrag.TextEintrag("Drachenboot"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonstige"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Hausboot"),
                GattungsEintrag.TextEintrag("Oberleitungs-Personenfähre"),
                GattungsEintrag.TextEintrag("Proa"),
                GattungsEintrag.TextEintrag("Auslegerkanu"),
                GattungsEintrag.TextEintrag("Luftkissenboot"),
                GattungsEintrag.TextEintrag("Floß"),
                GattungsEintrag.TextEintrag("Sonstiges"),
            )

            var expanded by remember { mutableStateOf(false) }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = TealLight)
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
            HorizontalDivider(thickness = 2.dp, color = TealLight)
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
                                color = TealLight
                            )

                            is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                thickness = 2.dp,
                                color = TealLight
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
                    selectedColor = TealLight,
                    selectedTextColor = Color.Black
                )

                FilterTag(
                    label = "🎩 Historisch",
                    selected = historisch,
                    onClick = { historisch = !historisch },
                    selectedColor = TealLight,
                    selectedTextColor = Color.Black
                )

                FilterTag(
                    label = "📐 Prototyp",
                    selected = experimentell,
                    onClick = { experimentell = !experimentell },
                    selectedColor = TealLight,
                    selectedTextColor = Color.Black
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(8.dp)
            ) {
                FilterTag(
                    label = "Doppelendschiff",
                    selected = zweirichtung,
                    onClick = { zweirichtung = !zweirichtung },
                    selectedColor = TealLight,
                    selectedTextColor = Color.Black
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
                    label = { Text("Hersteller/Werft") },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = klasse,
                    onValueChange = {
                        klasse = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Klasse") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val bauformOptionen = listOf(
                "Einrumpf",
                "Eisbrecher",
                "Katamaran",
                "SWATH",
                "Trimaran",
                "Halbtaucher",
                "Tragflügel",
                "Sonstiges",
                "Unbekannt"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EinheitlichesDropdown(
                    label = "Rumpfbauform",
                    options = bauformOptionen,
                    selectedOption = bauform,
                    onOptionSelected = {
                        bauform = it

                        if (it != "Eisbrecher") {
                            eisklasse = ""
                        }

                        hasUnsavedChanges = true
                    },
                    onLongPress = { option ->
                        glossaryTerms
                            .firstOrNull {
                                it.title.equals(
                                    option,
                                    ignoreCase = true
                                )
                            }
                            ?.definition
                    },
                    modifier = Modifier.weight(3f)
                )

                CustomTextField(
                    value = masten,
                    onValueChange = {
                        masten = it.filter { c -> c.isDigit() }.take(2)
                        antriebe = SchiffHelper.bereinigeAntriebe(masten, antriebe)
                        hasUnsavedChanges = true
                    },
                    label = { Text("Masten") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            if (bauform == "Eisbrecher") {
                Spacer(modifier = Modifier.height(8.dp))

                EinheitlichesDropdown(
                    label = "Eisklasse",
                    options = eisklassen.keys.toList() + listOf("Sonstiges", "Unbekannt"),
                    selectedOption = eisklasse,
                    onOptionSelected = {
                        eisklasse = it
                        hasUnsavedChanges = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    onLongPress = { auswahl ->
                        eisklassen[auswahl]
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            MultiDropdown(
                label = "Antrieb",
                options = SchiffHelper.filterAntriebe(masten),
                selectedOptions = antriebe,
                onSelectionChange = {
                    antriebe = it
                    hasUnsavedChanges = true
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            val digits = fahrzeugnummer.filter { it.isDigit() }
            val hasLetters = fahrzeugnummer.any { it.isLetter() }

            val valid = !hasLetters && digits.length == 7 && run {
                val nums = digits.map { it - '0' }
                val sum = (0 until 6).sumOf { i -> nums[i] * (7 - i) }
                sum % 10 == nums[6]
            }

            val errorText = when {
                hasLetters -> null
                digits.length in 1..6 -> "IMO muss 7 Ziffern enthalten"
                digits.length == 7 && !valid -> "Ungültige IMO-Prüfziffer"
                digits.length == 7 && valid -> "IMO validiert"
                else -> null
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Column(modifier = Modifier.weight(1f)) {

                    CustomTextField(
                        value = fahrzeugnummer,
                        onValueChange = { input ->
                            fahrzeugnummer = input
                            hasUnsavedChanges = true
                        },
                        label = { Text("Schiffsnummer") },
                        placeholder = { Text("IMO/ENI/HIN/...") },
                        modifier = Modifier.fillMaxWidth(),
                        isError = !hasLetters && digits.length == 7 && !valid,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            errorTextColor = Color.White,
                            focusedLabelColor = Color.White,
                            unfocusedLabelColor = Color.Gray,
                            errorLabelColor = Color.White,
                            disabledLabelColor = Color.Gray,
                            focusedBorderColor = if (valid) Blue else Color.White,
                            unfocusedBorderColor = if (valid) Blue else Color.Gray,
                            errorBorderColor = Violet,
                            cursorColor = Color.White,
                            errorCursorColor = Color.White
                        )
                    )

                    errorText?.let {
                        Text(
                            text = it,
                            color = if (valid) Blue else Violet,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 2.dp, start = 4.dp)
                        )
                    }
                }

                CustomTextField(
                    value = eigenname,
                    onValueChange = {
                        eigenname = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDD20 Name") },
                    modifier = Modifier.weight(1f)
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
                                    "\\b(endet|SEV|Schienenersatzverkehr|Ersatzverkehr|Replacement|Shuttle|Reinigung)\\b",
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
            }

            Spacer(modifier = Modifier.height(8.dp))
            val einsatzOptionen = listOf(
                "Linienfernverkehr",
                "Liniennahverkehr",
                "On-Demand-Verkehr",
                "Shuttleverkehr",
                "Charterverkehr",
                "Touristikverkehr",
                "Privatbetrieb",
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

// MMSI-Validierung
            val mmsiDigits = remember(mmsi) { mmsi.filter { it.isDigit() } }
            val mmsiValid by remember(mmsi) { derivedStateOf { mmsiDigits.length in 9..10 } }

            val mmsiErrorText = when {
                mmsiDigits.isNotEmpty() && mmsiDigits.length !in 9..10 ->
                    "Muss 9 oder 10 Ziffern enthalten"

                else -> null
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = mmsi,
                    onValueChange = { input ->
                        val filtered = input.filter { c -> c.isDigit() || c == ' ' }
                        val digitsOnly = filtered.filter { c -> c.isDigit() }
                        if (digitsOnly.length <= 10) {
                            mmsi = filtered
                            hasUnsavedChanges = true
                        }
                    },
                    label = { Text("\uD83D\uDD22 MMSI") },
                    isError = mmsiDigits.isNotEmpty() && !mmsiValid,
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = if (mmsiErrorText != null) {
                        { Text(mmsiErrorText, color = if (mmsiValid) Blue else Violet) }
                    } else null
                )

                CustomTextField(
                    value = callsign,
                    onValueChange = {
                        callsign = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDCDE Callsign") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            CustomTextField(lackierung, {
                lackierung = it
                hasUnsavedChanges = true
            }, { Text("💅 Lackierung/Werbung") })
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = betreiber,
                    onValueChange = {
                        betreiber = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Reederei/Betreiber") },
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = flagge,
                    onValueChange = {
                        flagge = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Flagge") },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = heimathafen,
                    onValueChange = {
                        heimathafen = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("⚓\uFE0F Heimathafen") },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = TealLight)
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EinheitlichesDropdown(
                    label = "Gewässerart",
                    options = gewaesserartOptionen,
                    selectedOption = gewaesserart,
                    onOptionSelected = {
                        gewaesserart = it
                        hasUnsavedChanges = true
                    },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = gewaesser,
                    onValueChange = {
                        gewaesser = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Gewässer") },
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
                    label = "\uD83D\uDCCDPos./Flusskm",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val statusOptionen = listOf(
                "Fährt",
                "Fahrgastwechsel",
                "Onboarding",
                "Offboarding",
                "Wird hochgeschleust",
                "Wird runtergeschleust",
                "Angelegt (aktiv)",
                "Angelegt (Inaktiv)",
                "Vor Anker",
                "In Bereitschaft",
                "Aufgelegt",
                "Ausgemustert",
                "Wird gewaschen/gereinigt",
                "Werftaufenthalt",
                "Havariert",
                "Wird evakuiert",
                "Gesunken",
                "Wird transportiert",
                "Sonstiges",
                "Unbekannt"
            )

            val zustandOptionen = listOf(
                "Neuwertig",
                "Normale Nutzung",
                "Beschädigt, schwimmfähig",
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

            CustomTextField(link, {
                link = it
                hasUnsavedChanges = true
            }, { Text("🌐 Webseite des Schiffs") })

            if (mitgefahren) {
                Spacer(modifier = Modifier.height(8.dp))

                CustomTextField(
                    value = sitzplatz,
                    onValueChange = {
                        sitzplatz = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDCBA Sitzplatz/Kabine") },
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

                    CustomTextField(
                        value = quelle,
                        onValueChange = {
                            quelle = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("👁 Quellenangabe") },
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
                                "Passagierschiffe",
                                db.schiffeDao()
                            )

                        val item = Schiffe(
                            id = newId,
                            gattung = gattung,
                            historisch = historisch,
                            autonom = autonom,
                            experimentell = experimentell,
                            zweirichtung = zweirichtung,
                            klasse = klasse,
                            hersteller = hersteller,
                            bauform = bauform,
                            masten = masten,
                            eisklasse = eisklasse,
                            fahrzeugnummer = fahrzeugnummer,
                            eigenname = eigenname,
                            antrieb = antriebe.joinToString(", "),
                            liniennummer = liniennummer,
                            zielanzeiger = zielanzeiger,
                            einsatz = einsatz,
                            mmsi = mmsi,
                            callsign = callsign,
                            lackierung = lackierung,
                            betreiber = betreiber,
                            verbund = verbund,
                            flagge = flagge,
                            heimathafen = heimathafen,
                            von = von,
                            nach = nach,
                            gewaesserart = gewaesserart,
                            gewaesser = gewaesser,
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
                            sitzplatz = sitzplatz,
                            ohr = ohr,
                            favorit = favorit
                        )
                        db.schiffeDao().upsert(item)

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
                        defaultColor = TealLight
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
fun FrachtschiffeForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "schc_${System.currentTimeMillis()}.jpg")
    }

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var militaer by rememberSaveable { mutableStateOf(false) }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var klasse by rememberSaveable { mutableStateOf("") }
    var bauform by rememberSaveable { mutableStateOf("") }
    var masten by rememberSaveable { mutableStateOf("") }
    var eisklasse by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var eigenname by rememberSaveable { mutableStateOf("") }
    var antriebe by remember { mutableStateOf<Set<String>>(emptySet()) }
    var frachten by remember { mutableStateOf<Set<String>>(emptySet()) }
    var mmsi by rememberSaveable { mutableStateOf("") }
    var callsign by rememberSaveable { mutableStateOf("") }
    var lackierung by rememberSaveable { mutableStateOf("") }
    var betreiber by rememberSaveable { mutableStateOf("") }
    var flagge by rememberSaveable { mutableStateOf("") }
    var heimathafen by rememberSaveable { mutableStateOf("") }
    var land by rememberSaveable {
        mutableStateOf(
            context.getSharedPreferences(
                "Einstellungen",
                Context.MODE_PRIVATE
            ).getString("standard_land", "") ?: ""
        )
    }
    var ort by rememberSaveable { mutableStateOf("") }
    var einsatz by rememberSaveable { mutableStateOf("") }
    var von by rememberSaveable { mutableStateOf("") }
    var nach by rememberSaveable { mutableStateOf("") }
    var gewaesserart by rememberSaveable { mutableStateOf("") }
    var gewaesser by rememberSaveable { mutableStateOf("") }
    var position by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("") }
    var zustand by rememberSaveable { mutableStateOf("") }
    var bild by rememberSaveable { mutableStateOf(listOf<String>()) }
    var vermerk by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf("#") }
    var quelle by rememberSaveable { mutableStateOf("") }
    var exfahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var exbetreiber by rememberSaveable { mutableStateOf("") }
    var unfertig by rememberSaveable { mutableStateOf(false) }
    var fremdeintrag by rememberSaveable { mutableStateOf(false) }
    var link by rememberSaveable { mutableStateOf("") }
    var datetime by rememberSaveable { mutableStateOf(getCurrentDateTime()) }
    var mitgefahren by rememberSaveable { mutableStateOf(false) }
    var ohr by rememberSaveable { mutableStateOf(false) }
    var favorit by rememberSaveable { mutableStateOf(false) }

    var hasUnsavedChanges by rememberSaveable { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var eintrag by remember { mutableStateOf<Frachtschiffe?>(null) }
    val isEdit = id != null

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.frachtschiffeDao().getById(id) }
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
            klasse = it.klasse
            bauform = it.bauform
            masten = it.masten
            eisklasse = it.eisklasse
            fahrzeugnummer = it.fahrzeugnummer
            eigenname = it.eigenname
            antriebe = it.antrieb
                .split(",")
                .map { s -> s.trim() }
                .filter { s -> s.isNotBlank() }
                .toSet()
            frachten = it.fracht
                .split(",")
                .map { s -> s.trim() }
                .filter { s -> s.isNotBlank() }
                .toSet()
            mmsi = it.mmsi
            callsign = it.callsign
            lackierung = it.lackierung
            betreiber = it.betreiber
            flagge = it.flagge
            heimathafen = it.heimathafen
            von = it.von
            nach = it.nach
            gewaesserart = it.gewaesserart
            gewaesser = it.gewaesser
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
            link = it.link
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
                        if (id == null) "Frachtschiffe" else "Bearbeiten: Frachtschiffe",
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
                    containerColor = Teal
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
                "Sand, Rohöl, dicke Pötte",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
            )

            Spacer(modifier = Modifier.height(8.dp))

            var offset by rememberSaveable { mutableStateOf(0) }
            var currentFrachtschiffe by remember { mutableStateOf<Frachtschiffe?>(null) }

            LaunchedEffect(offset) {
                currentFrachtschiffe = withContext(Dispatchers.IO) {
                    db.frachtschiffeDao().getPaged(1, offset).firstOrNull()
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
                            currentFrachtschiffe?.let {
                                gattung = it.gattung
                                autonom = it.autonom
                                militaer = it.militaer
                                hersteller = it.hersteller
                                klasse = it.klasse
                                bauform = it.bauform
                                masten = it.masten
                                eisklasse = it.eisklasse
                                antriebe = it.antrieb
                                    .split(",")
                                    .map { s -> s.trim() }
                                    .filter { s -> s.isNotBlank() }
                                    .toSet()
                                betreiber = it.betreiber
                                flagge = it.flagge
                                heimathafen = it.heimathafen
                                von = it.von
                                nach = it.nach
                                gewaesserart = it.gewaesserart
                                gewaesser = it.gewaesser
                                land = it.land
                                ort = it.ort
                                position = it.position
                                status = it.status
                                zustand = it.zustand
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Teal,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                val entry = currentFrachtschiffe
                                if (entry == null) {
                                    append("Keine Vorlage vorhanden")
                                } else {
                                    append(entry.gattung)
                                    if (!entry.betreiber.isNullOrBlank()) append(" ${entry.betreiber}")
                                    if (!entry.ort.isNullOrBlank() || !entry.position.isNullOrBlank() || !entry.status.isNullOrBlank()) {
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
                GattungsEintrag.TextEintrag("Frachtschiff (allg.)"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Meer"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("LoLo-Frachtschiff (allg.)"),
                GattungsEintrag.TextEintrag("Containerschiff"),
                GattungsEintrag.TextEintrag("Massengutschiff"),
                GattungsEintrag.TextEintrag("RoRo-Frachtschiff"),
                GattungsEintrag.TextEintrag("ConRo-Frachtschiff"),
                GattungsEintrag.TextEintrag("Tanker"),
                GattungsEintrag.TextEintrag("Tiertransporter"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Binnengewässer"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Gütermotorschiff"),
                GattungsEintrag.TextEintrag("Schubboot"),
                GattungsEintrag.TextEintrag("Leichter"),
                GattungsEintrag.TextEintrag("Schubverband"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonstige"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Luftkissenboot"),
                GattungsEintrag.TextEintrag("Floß"),
                GattungsEintrag.TextEintrag("Sonstiges"),
            )

            var expanded by remember { mutableStateOf(false) }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = Teal)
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
            HorizontalDivider(thickness = 2.dp, color = Teal)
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
                                color = Teal
                            )

                            is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                thickness = 2.dp,
                                color = Teal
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
                    selectedColor = Teal,
                )

                FilterTag(
                    label = "🎩 Historisch",
                    selected = historisch,
                    onClick = { historisch = !historisch },
                    selectedColor = Teal,
                )

                FilterTag(
                    label = "📐 Prototyp",
                    selected = experimentell,
                    onClick = { experimentell = !experimentell },
                    selectedColor = Teal,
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
                    label = { Text("Hersteller/Werft") },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = klasse,
                    onValueChange = {
                        klasse = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Klasse") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val bauformOptionen = listOf(
                "Einrumpf",
                "Eisbrecher",
                "Katamaran",
                "SWATH",
                "Trimaran",
                "Halbtaucher",
                "Tragflügel",
                "Sonstiges",
                "Unbekannt"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EinheitlichesDropdown(
                    label = "Rumpfbauform",
                    options = bauformOptionen,
                    selectedOption = bauform,
                    onOptionSelected = {
                        bauform = it

                        if (it != "Eisbrecher") {
                            eisklasse = ""
                        }

                        hasUnsavedChanges = true
                    },
                    onLongPress = { option ->
                        glossaryTerms
                            .firstOrNull {
                                it.title.equals(
                                    option,
                                    ignoreCase = true
                                )
                            }
                            ?.definition
                    },
                    modifier = Modifier.weight(3f)
                )

                CustomTextField(
                    value = masten,
                    onValueChange = {
                        masten = it.filter { c -> c.isDigit() }.take(2)
                        antriebe = SchiffHelper.bereinigeAntriebe(masten, antriebe)
                        hasUnsavedChanges = true
                    },
                    label = { Text("Masten") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            if (bauform == "Eisbrecher") {
                Spacer(modifier = Modifier.height(8.dp))

                EinheitlichesDropdown(
                    label = "Eisklasse",
                    options = eisklassen.keys.toList() + listOf("Sonstiges", "Unbekannt"),
                    selectedOption = eisklasse,
                    onOptionSelected = {
                        eisklasse = it
                        hasUnsavedChanges = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    onLongPress = { auswahl ->
                        eisklassen[auswahl]
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            MultiDropdown(
                label = "Antrieb",
                options = SchiffHelper.filterAntriebe(masten),
                selectedOptions = antriebe,
                onSelectionChange = {
                    antriebe = it
                    hasUnsavedChanges = true
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            val digits = fahrzeugnummer.filter { it.isDigit() }
            val hasLetters = fahrzeugnummer.any { it.isLetter() }

            val valid = !hasLetters && digits.length == 7 && run {
                val nums = digits.map { it - '0' }
                val sum = (0 until 6).sumOf { i -> nums[i] * (7 - i) }
                sum % 10 == nums[6]
            }

            val errorText = when {
                hasLetters -> null
                digits.length in 1..6 -> "IMO muss 7 Ziffern enthalten"
                digits.length == 7 && !valid -> "Ungültige IMO-Prüfziffer"
                digits.length == 7 && valid -> "IMO validiert"
                else -> null
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Column(modifier = Modifier.weight(1f)) {

                    CustomTextField(
                        value = fahrzeugnummer,
                        onValueChange = { input ->
                            fahrzeugnummer = input
                            hasUnsavedChanges = true
                        },
                        label = { Text("Schiffsnummer") },
                        placeholder = { Text("IMO/ENI/HIN/...") },
                        modifier = Modifier.fillMaxWidth(),
                        isError = !hasLetters && digits.length == 7 && !valid,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            errorTextColor = Color.White,
                            focusedLabelColor = Color.White,
                            unfocusedLabelColor = Color.Gray,
                            errorLabelColor = Color.White,
                            disabledLabelColor = Color.Gray,
                            focusedBorderColor = if (valid) Blue else Color.White,
                            unfocusedBorderColor = if (valid) Blue else Color.Gray,
                            errorBorderColor = Violet,
                            cursorColor = Color.White,
                            errorCursorColor = Color.White
                        )
                    )

                    errorText?.let {
                        Text(
                            text = it,
                            color = if (valid) Blue else Violet,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 2.dp, start = 4.dp)
                        )
                    }
                }

                CustomTextField(
                    value = eigenname,
                    onValueChange = {
                        eigenname = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDD20 Name") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val frachtOptionen = listOf(
                "Container (allg.)",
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
                "Militärische Güter",
                "Holz",
                "Papier/Pappe",
                "Tiere (allg.)",
                "Schweine",
                "Rinder",
                "Hühner",
                "Schafe",
                "Tierprodukte",
                "Möbel",
                "Schüttgut (allg.)",
                "Kohle",
                "Kies",
                "Steine",
                "Getreide",
                "Flüssigkeiten (allg.)",
                "Rohöl",
                "Kraftstoff",
                "Chemikalien",
                "Gas (allg.)",
                "Erdgas",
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
                }
            )

            Spacer(modifier = Modifier.height(8.dp))


// MMSI-Validierung
            val mmsiDigits = remember(mmsi) { mmsi.filter { it.isDigit() } }
            val mmsiValid by remember(mmsi) { derivedStateOf { mmsiDigits.length in 9..10 } }

            val mmsiErrorText = when {
                mmsiDigits.isNotEmpty() && mmsiDigits.length !in 9..10 ->
                    "Muss 9 oder 10 Ziffern enthalten"

                else -> null
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = mmsi,
                    onValueChange = { input ->
                        val filtered = input.filter { c -> c.isDigit() || c == ' ' }
                        val digitsOnly = filtered.filter { c -> c.isDigit() }
                        if (digitsOnly.length <= 10) {
                            mmsi = filtered
                            hasUnsavedChanges = true
                        }
                    },
                    label = { Text("\uD83D\uDD22 MMSI") },
                    isError = mmsiDigits.isNotEmpty() && !mmsiValid,
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = if (mmsiErrorText != null) {
                        { Text(mmsiErrorText, color = if (mmsiValid) Blue else Violet) }
                    } else null
                )

                CustomTextField(
                    value = callsign,
                    onValueChange = {
                        callsign = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDCDE Callsign") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            CustomTextField(lackierung, {
                lackierung = it
                hasUnsavedChanges = true
            }, { Text("💅 Lackierung/Werbung") })
            Spacer(modifier = Modifier.height(8.dp))
            CustomTextField(betreiber, {
                betreiber = it
                hasUnsavedChanges = true
            }, { Text("Reederei/Betreiber") })
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = flagge,
                    onValueChange = {
                        flagge = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Flagge") },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = heimathafen,
                    onValueChange = {
                        heimathafen = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("⚓\uFE0F Heimathafen") },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = Teal)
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EinheitlichesDropdown(
                    label = "Gewässerart",
                    options = gewaesserartOptionen,
                    selectedOption = gewaesserart,
                    onOptionSelected = {
                        gewaesserart = it
                        hasUnsavedChanges = true
                    },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = gewaesser,
                    onValueChange = {
                        gewaesser = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Gewässer") },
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
                    label = "\uD83D\uDCCDPos./Flusskm",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val statusOptionen = listOf(
                "Fährt",
                "Wird hochgeschleust",
                "Wird runtergeschleust",
                "Wird beladen",
                "Wird entladen",
                "Angelegt (aktiv)",
                "Angelegt (Inaktiv)",
                "Vor Anker",
                "Aufgelegt",
                "Ausgemustert",
                "Wird gewaschen/gereinigt",
                "Werftaufenthalt",
                "Havariert",
                "Wird evakuiert",
                "Gesunken",
                "Wird transportiert",
                "Sonstiges",
                "Unbekannt"
            )

            val zustandOptionen = listOf(
                "Neuwertig",
                "Normale Nutzung",
                "Beschädigt, schwimmfähig",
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
            CustomTextField(link, {
                link = it
                hasUnsavedChanges = true
            }, { Text("🌐 Webseite des Schiffs") })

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

                    CustomTextField(
                        value = quelle,
                        onValueChange = {
                            quelle = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("👁 Quellenangabe") },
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
                                "Frachtschiffe",
                                db.frachtschiffeDao()
                            )

                        val item = Frachtschiffe(
                            id = newId,
                            gattung = gattung,
                            historisch = historisch,
                            autonom = autonom,
                            experimentell = experimentell,
                            militaer = militaer,
                            klasse = klasse,
                            hersteller = hersteller,
                            bauform = bauform,
                            masten = masten,
                            eisklasse = eisklasse,
                            fahrzeugnummer = fahrzeugnummer,
                            eigenname = eigenname,
                            antrieb = antriebe.joinToString(", "),
                            mmsi = mmsi,
                            callsign = callsign,
                            fracht = frachten.joinToString(", "),
                            lackierung = lackierung,
                            betreiber = betreiber,
                            flagge = flagge,
                            heimathafen = heimathafen,
                            einsatz = einsatz,
                            von = von,
                            nach = nach,
                            gewaesserart = gewaesserart,
                            gewaesser = gewaesser,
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
                        db.frachtschiffeDao().upsert(item)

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
                        defaultColor = Teal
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
fun ArbeitsschiffeForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "scha_${System.currentTimeMillis()}.jpg")
    }

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var militaer by rememberSaveable { mutableStateOf(false) }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var klasse by rememberSaveable { mutableStateOf("") }
    var bauform by rememberSaveable { mutableStateOf("") }
    var masten by rememberSaveable { mutableStateOf("") }
    var eisklasse by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var eigenname by rememberSaveable { mutableStateOf("") }
    var antriebe by remember { mutableStateOf<Set<String>>(emptySet()) }
    var mmsi by rememberSaveable { mutableStateOf("") }
    var callsign by rememberSaveable { mutableStateOf("") }
    var lackierung by rememberSaveable { mutableStateOf("") }
    var einsatz by rememberSaveable { mutableStateOf("") }
    var blinklicht by rememberSaveable { mutableStateOf(false) }
    var betreiber by rememberSaveable { mutableStateOf("") }
    var dienststelle by rememberSaveable { mutableStateOf("") }
    var flagge by rememberSaveable { mutableStateOf("") }
    var heimathafen by rememberSaveable { mutableStateOf("") }
    var land by rememberSaveable {
        mutableStateOf(
            context.getSharedPreferences(
                "Einstellungen",
                Context.MODE_PRIVATE
            ).getString("standard_land", "") ?: ""
        )
    }
    var ort by rememberSaveable { mutableStateOf("") }
    var von by rememberSaveable { mutableStateOf("") }
    var nach by rememberSaveable { mutableStateOf("") }
    var gewaesserart by rememberSaveable { mutableStateOf("") }
    var gewaesser by rememberSaveable { mutableStateOf("") }
    var position by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("") }
    var zustand by rememberSaveable { mutableStateOf("") }
    var bild by rememberSaveable { mutableStateOf(listOf<String>()) }
    var vermerk by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf("#") }
    var quelle by rememberSaveable { mutableStateOf("") }
    var exfahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var exbetreiber by rememberSaveable { mutableStateOf("") }
    var unfertig by rememberSaveable { mutableStateOf(false) }
    var fremdeintrag by rememberSaveable { mutableStateOf(false) }
    var link by rememberSaveable { mutableStateOf("") }
    var datetime by rememberSaveable { mutableStateOf(getCurrentDateTime()) }
    var mitgefahren by rememberSaveable { mutableStateOf(false) }
    var ohr by rememberSaveable { mutableStateOf(false) }
    var favorit by rememberSaveable { mutableStateOf(false) }

    var hasUnsavedChanges by rememberSaveable { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var eintrag by remember { mutableStateOf<Arbeitsschiffe?>(null) }
    val isEdit = id != null

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.arbeitsschiffeDao().getById(id) }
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
            klasse = it.klasse
            bauform = it.bauform
            masten = it.masten
            eisklasse = it.eisklasse
            fahrzeugnummer = it.fahrzeugnummer
            eigenname = it.eigenname
            antriebe = it.antrieb
                .split(",")
                .map { s -> s.trim() }
                .filter { s -> s.isNotBlank() }
                .toSet()
            mmsi = it.mmsi
            callsign = it.callsign
            lackierung = it.lackierung
            einsatz = it.einsatz
            blinklicht = it.blinklicht
            betreiber = it.betreiber
            dienststelle = it.dienststelle
            flagge = it.flagge
            heimathafen = it.heimathafen
            von = it.von
            nach = it.nach
            gewaesserart = it.gewaesserart
            gewaesser = it.gewaesser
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
            link = it.link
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
                        if (id == null) "Arbeitsschiffe" else "Bearbeiten: Arbeitsschiffe",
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
                    containerColor = TealDark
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
                "Boote, Katamarane, dicke Pötte",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
            )

            Spacer(modifier = Modifier.height(8.dp))

            var offset by rememberSaveable { mutableStateOf(0) }
            var currentArbeitsschiffe by remember { mutableStateOf<Arbeitsschiffe?>(null) }

            LaunchedEffect(offset) {
                currentArbeitsschiffe = withContext(Dispatchers.IO) {
                    db.arbeitsschiffeDao().getPaged(1, offset).firstOrNull()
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
                            currentArbeitsschiffe?.let {
                                gattung = it.gattung
                                autonom = it.autonom
                                militaer = it.militaer
                                hersteller = it.hersteller
                                klasse = it.klasse
                                bauform = it.bauform
                                masten = it.masten
                                eisklasse = it.eisklasse
                                antriebe = it.antrieb
                                    .split(",")
                                    .map { s -> s.trim() }
                                    .filter { s -> s.isNotBlank() }
                                    .toSet()
                                einsatz = it.einsatz
                                blinklicht = it.blinklicht
                                betreiber = it.betreiber
                                dienststelle = it.dienststelle
                                flagge = it.flagge
                                heimathafen = it.heimathafen
                                von = it.von
                                nach = it.nach
                                gewaesserart = it.gewaesserart
                                gewaesser = it.gewaesser
                                land = it.land
                                ort = it.ort
                                position = it.position
                                status = it.status
                                zustand = it.zustand
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TealDark,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                val entry = currentArbeitsschiffe
                                if (entry == null) {
                                    append("Keine Vorlage vorhanden")
                                } else {
                                    append(entry.gattung)
                                    if (!entry.betreiber.isNullOrBlank()) append(" ${entry.betreiber}")
                                    if (!entry.ort.isNullOrBlank() || !entry.position.isNullOrBlank() || !entry.status.isNullOrBlank()) {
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
                GattungsEintrag.TextEintrag("Arbeitsschiff (allg.)"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Nahrung"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Fischerboot"),
                GattungsEintrag.TextEintrag("Aalfänger"),
                GattungsEintrag.TextEintrag("Krabbenkutter"),
                GattungsEintrag.TextEintrag("Seiner"),
                GattungsEintrag.TextEintrag("Trawler"),
                GattungsEintrag.TextEintrag("Walfänger"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Spezial- & Behördenschiffe"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Schlepper"),
                GattungsEintrag.TextEintrag("Versorgungsschiff"),
                GattungsEintrag.TextEintrag("Feuerschiff"),
                GattungsEintrag.TextEintrag("Vermessungsschiff"),
                GattungsEintrag.TextEintrag("Forschungsschiff"),
                GattungsEintrag.TextEintrag("Eisbrecher"),
                GattungsEintrag.TextEintrag("Feuerlöschboot"),
                GattungsEintrag.TextEintrag("Schwimmkran"),
                GattungsEintrag.TextEintrag("Bohrschiff"),
                GattungsEintrag.TextEintrag("Cutterbagger"),
                GattungsEintrag.TextEintrag("Hopperbagger"),
                GattungsEintrag.TextEintrag("Schwimmende Landeplattform"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Leger"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Rohrleger"),
                GattungsEintrag.TextEintrag("Kabelleger"),
                GattungsEintrag.TextEintrag("Tonnenleger"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Küstenwache/Militär"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Patroullienboot"),
                GattungsEintrag.TextEintrag("Wasserschutzpolizei (Schiff)"),
                GattungsEintrag.TextEintrag("Wasserschutzpolizei (Boot)"),
                GattungsEintrag.TextEintrag("Behördenschiff"),
                GattungsEintrag.TextEintrag("Seenotretter"),
                GattungsEintrag.TextEintrag("Kriegsschiff (allg.)"),
                GattungsEintrag.TextEintrag("Fregatte"),
                GattungsEintrag.TextEintrag("Kreuzer"),
                GattungsEintrag.TextEintrag("Tender"),
                GattungsEintrag.TextEintrag("Hospitalschiff"),

                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonstige"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Schulschiff"),
                GattungsEintrag.TextEintrag("Hilfskreuzer"),
                GattungsEintrag.TextEintrag("Rettungsboot"),
                GattungsEintrag.TextEintrag("Floß"),
                GattungsEintrag.TextEintrag("Sonstiges"),
            )

            var expanded by remember { mutableStateOf(false) }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = TealDark)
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
            HorizontalDivider(thickness = 2.dp, color = TealDark)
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

                                    if (eintrag.text == "Eisbrecher") {
                                        bauform = "Eisbrecher"
                                    }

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
                                color = TealDark
                            )

                            is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                thickness = 2.dp,
                                color = TealDark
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
                    selectedColor = TealDark,
                )

                FilterTag(
                    label = "🎩 Historisch",
                    selected = historisch,
                    onClick = { historisch = !historisch },
                    selectedColor = TealDark,
                )

                FilterTag(
                    label = "📐 Prototyp",
                    selected = experimentell,
                    onClick = { experimentell = !experimentell },
                    selectedColor = TealDark,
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
                    label = { Text("Hersteller/Werft") },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = klasse,
                    onValueChange = {
                        klasse = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Klasse") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val bauformOptionen = listOf(
                "Einrumpf",
                "Eisbrecher",
                "Katamaran",
                "SWATH",
                "Trimaran",
                "Halbtaucher",
                "Tragflügel",
                "Sonstiges",
                "Unbekannt"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EinheitlichesDropdown(
                    label = "Rumpfbauform",
                    options = bauformOptionen,
                    selectedOption = bauform,
                    onOptionSelected = {
                        bauform = it

                        if (it != "Eisbrecher") {
                            eisklasse = ""
                        }

                        hasUnsavedChanges = true
                    },
                    onLongPress = { option ->
                        glossaryTerms
                            .firstOrNull {
                                it.title.equals(
                                    option,
                                    ignoreCase = true
                                )
                            }
                            ?.definition
                    },
                    modifier = Modifier.weight(3f)
                )

                CustomTextField(
                    value = masten,
                    onValueChange = {
                        masten = it.filter { c -> c.isDigit() }.take(2)
                        antriebe = SchiffHelper.bereinigeAntriebe(masten, antriebe)
                        hasUnsavedChanges = true
                    },
                    label = { Text("Masten") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            if (bauform == "Eisbrecher") {
                Spacer(modifier = Modifier.height(8.dp))

                EinheitlichesDropdown(
                    label = "Eisklasse",
                    options = eisklassen.keys.toList() + listOf("Sonstiges", "Unbekannt"),
                    selectedOption = eisklasse,
                    onOptionSelected = {
                        eisklasse = it
                        hasUnsavedChanges = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    onLongPress = { auswahl ->
                        eisklassen[auswahl]
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            MultiDropdown(
                label = "Antrieb",
                options = SchiffHelper.filterAntriebe(masten),
                selectedOptions = antriebe,
                onSelectionChange = {
                    antriebe = it
                    hasUnsavedChanges = true
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            val digits = fahrzeugnummer.filter { it.isDigit() }
            val hasLetters = fahrzeugnummer.any { it.isLetter() }

            val valid = !hasLetters && digits.length == 7 && run {
                val nums = digits.map { it - '0' }
                val sum = (0 until 6).sumOf { i -> nums[i] * (7 - i) }
                sum % 10 == nums[6]
            }

            val errorText = when {
                hasLetters -> null
                digits.length in 1..6 -> "IMO muss 7 Ziffern enthalten"
                digits.length == 7 && !valid -> "Ungültige IMO-Prüfziffer"
                digits.length == 7 && valid -> "IMO validiert"
                else -> null
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Column(modifier = Modifier.weight(1f)) {

                    CustomTextField(
                        value = fahrzeugnummer,
                        onValueChange = { input ->
                            fahrzeugnummer = input
                            hasUnsavedChanges = true
                        },
                        label = { Text("Schiffsnummer") },
                        placeholder = { Text("IMO/ENI/HIN/...") },
                        modifier = Modifier.fillMaxWidth(),
                        isError = !hasLetters && digits.length == 7 && !valid,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            errorTextColor = Color.White,
                            focusedLabelColor = Color.White,
                            unfocusedLabelColor = Color.Gray,
                            errorLabelColor = Color.White,
                            disabledLabelColor = Color.Gray,
                            focusedBorderColor = if (valid) Blue else Color.White,
                            unfocusedBorderColor = if (valid) Blue else Color.Gray,
                            errorBorderColor = Violet,
                            cursorColor = Color.White,
                            errorCursorColor = Color.White
                        )
                    )

                    errorText?.let {
                        Text(
                            text = it,
                            color = if (valid) Blue else Violet,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 2.dp, start = 4.dp)
                        )
                    }
                }

                CustomTextField(
                    value = eigenname,
                    onValueChange = {
                        eigenname = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDD20 Name") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

// MMSI-Validierung
            val mmsiDigits = remember(mmsi) { mmsi.filter { it.isDigit() } }
            val mmsiValid by remember(mmsi) { derivedStateOf { mmsiDigits.length in 9..10 } }

            val mmsiErrorText = when {
                mmsiDigits.isNotEmpty() && mmsiDigits.length !in 9..10 ->
                    "Muss 9 oder 10 Ziffern enthalten"

                else -> null
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = mmsi,
                    onValueChange = { input ->
                        val filtered = input.filter { c -> c.isDigit() || c == ' ' }
                        val digitsOnly = filtered.filter { c -> c.isDigit() }
                        if (digitsOnly.length <= 10) {
                            mmsi = filtered
                            hasUnsavedChanges = true
                        }
                    },
                    label = { Text("\uD83D\uDD22 MMSI") },
                    isError = mmsiDigits.isNotEmpty() && !mmsiValid,
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = if (mmsiErrorText != null) {
                        { Text(mmsiErrorText, color = if (mmsiValid) Blue else Violet) }
                    } else null
                )

                CustomTextField(
                    value = callsign,
                    onValueChange = {
                        callsign = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDCDE Callsign") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(lackierung, {
                lackierung = it
                hasUnsavedChanges = true
            }, { Text("💅 Lackierung/Werbung") })

            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(einsatz, {
                einsatz = it
                hasUnsavedChanges = true
            }, { Text("Einsatzzweck") })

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
                    label = { Text("Reederei/Betreiber") },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = dienststelle,
                    onValueChange = {
                        dienststelle = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Dienststelle") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = flagge,
                    onValueChange = {
                        flagge = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Flagge") },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = heimathafen,
                    onValueChange = {
                        heimathafen = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("⚓\uFE0F Heimathafen") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = TealDark)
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EinheitlichesDropdown(
                    label = "Gewässerart",
                    options = gewaesserartOptionen,
                    selectedOption = gewaesserart,
                    onOptionSelected = {
                        gewaesserart = it
                        hasUnsavedChanges = true
                    },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = gewaesser,
                    onValueChange = {
                        gewaesser = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Gewässer") },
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
                    label = "\uD83D\uDCCDPos./Flusskm",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val statusOptionen = listOf(
                "Fährt",
                "Im Arbeitseinsatz",
                "In Bereitschaft",
                "Wird hochgeschleust",
                "Wird runtergeschleust",
                "Angelegt (aktiv)",
                "Angelegt (Inaktiv)",
                "Vor Anker",
                "Aufgelegt",
                "Ausgemustert",
                "Wird gewaschen/gereinigt",
                "Werftaufenthalt",
                "Havariert",
                "Wird evakuiert",
                "Gesunken",
                "Wird transportiert",
                "Sonstiges",
                "Unbekannt"
            )

            val zustandOptionen = listOf(
                "Neuwertig",
                "Normale Nutzung",
                "Beschädigt, schwimmfähig",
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

            CustomTextField(link, {
                link = it
                hasUnsavedChanges = true
            }, { Text("🌐 Webseite des Schiffs") })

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

                    CustomTextField(
                        value = quelle,
                        onValueChange = {
                            quelle = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("👁 Quellenangabe") },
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
                                "Arbeitsschiffe",
                                db.arbeitsschiffeDao()
                            )

                        val item = Arbeitsschiffe(
                            id = newId,
                            gattung = gattung,
                            historisch = historisch,
                            autonom = autonom,
                            experimentell = experimentell,
                            militaer = militaer,
                            klasse = klasse,
                            hersteller = hersteller,
                            bauform = bauform,
                            masten = masten,
                            eisklasse = eisklasse,
                            fahrzeugnummer = fahrzeugnummer,
                            eigenname = eigenname,
                            antrieb = antriebe.joinToString(", "),
                            mmsi = mmsi,
                            callsign = callsign,
                            lackierung = lackierung,
                            einsatz = einsatz,
                            blinklicht = blinklicht,
                            betreiber = betreiber,
                            dienststelle = dienststelle,
                            flagge = flagge,
                            heimathafen = heimathafen,
                            von = von,
                            nach = nach,
                            gewaesserart = gewaesserart,
                            gewaesser = gewaesser,
                            land = land,
                            ort = ort,
                            position = position,
                            status = status,
                            zustand = zustand,
                            link = link,
                            quelle = quelle,
                            exfahrzeugnummer = exfahrzeugnummer,
                            exbetreiber = exbetreiber,
                            unfertig = unfertigWert,
                            fremdeintrag = fremdeintrag,
                            vermerk = vermerk,
                            tags = tagList.joinToString(" ") { "#$it" },
                            datetime = datetime,
                            bild = bild,
                            mitgefahren = mitgefahren,
                            ohr = ohr,
                            favorit = favorit
                        )
                        db.arbeitsschiffeDao().upsert(item)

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
                        defaultColor = TealDark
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
fun TraegerschiffeForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "scha_${System.currentTimeMillis()}.jpg")
    }

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var militaer by rememberSaveable { mutableStateOf(true) }
    var skijump by rememberSaveable { mutableStateOf(false) }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var klasse by rememberSaveable { mutableStateOf("") }
    var bauform by rememberSaveable { mutableStateOf("Einrumpf") }
    var eisklasse by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var eigenname by rememberSaveable { mutableStateOf("") }
    var antrieb by remember { mutableStateOf("Schiffspropeller") }
    var mmsi by rememberSaveable { mutableStateOf("") }
    var callsign by rememberSaveable { mutableStateOf("") }
    var lackierung by rememberSaveable { mutableStateOf("") }
    var flotte by rememberSaveable { mutableStateOf("") }
    var flottenzahl by rememberSaveable { mutableStateOf("") }
    var einsatz by rememberSaveable { mutableStateOf("") }
    var blinklicht by rememberSaveable { mutableStateOf(false) }
    var betreiber by rememberSaveable { mutableStateOf("") }
    var dienststelle by rememberSaveable { mutableStateOf("") }
    var flagge by rememberSaveable { mutableStateOf("") }
    var heimathafen by rememberSaveable { mutableStateOf("") }
    var land by rememberSaveable {
        mutableStateOf(
            context.getSharedPreferences(
                "Einstellungen",
                Context.MODE_PRIVATE
            ).getString("standard_land", "") ?: ""
        )
    }
    var ort by rememberSaveable { mutableStateOf("") }
    var von by rememberSaveable { mutableStateOf("") }
    var nach by rememberSaveable { mutableStateOf("") }
    var gewaesserart by rememberSaveable { mutableStateOf("") }
    var gewaesser by rememberSaveable { mutableStateOf("") }
    var position by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("") }
    var zustand by rememberSaveable { mutableStateOf("") }
    var bild by rememberSaveable { mutableStateOf(listOf<String>()) }
    var vermerk by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf("#") }
    var quelle by rememberSaveable { mutableStateOf("") }
    var exfahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var exbetreiber by rememberSaveable { mutableStateOf("") }
    var unfertig by rememberSaveable { mutableStateOf(false) }
    var fremdeintrag by rememberSaveable { mutableStateOf(false) }
    var link by rememberSaveable { mutableStateOf("") }
    var datetime by rememberSaveable { mutableStateOf(getCurrentDateTime()) }
    var mitgefahren by rememberSaveable { mutableStateOf(false) }
    var ohr by rememberSaveable { mutableStateOf(false) }
    var favorit by rememberSaveable { mutableStateOf(false) }

    var hasUnsavedChanges by rememberSaveable { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var eintrag by remember { mutableStateOf<Traegerschiffe?>(null) }
    val isEdit = id != null

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.traegerschiffeDao().getById(id) }
        }
    }

    LaunchedEffect(eintrag) {
        eintrag?.let {
            gattung = it.gattung
            autonom = it.autonom
            experimentell = it.experimentell
            historisch = it.historisch
            militaer = it.militaer
            skijump = it.skijump
            hersteller = it.hersteller
            klasse = it.klasse
            bauform = it.bauform
            eisklasse = it.eisklasse
            fahrzeugnummer = it.fahrzeugnummer
            eigenname = it.eigenname
            antrieb = it.antrieb
            mmsi = it.mmsi
            callsign = it.callsign
            lackierung = it.lackierung
            einsatz = it.einsatz
            flotte = it.flotte
            flottenzahl = it.flottenzahl
            blinklicht = it.blinklicht
            betreiber = it.betreiber
            dienststelle = it.dienststelle
            flagge = it.flagge
            heimathafen = it.heimathafen
            von = it.von
            nach = it.nach
            gewaesserart = it.gewaesserart
            gewaesser = it.gewaesser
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
            link = it.link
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
                        if (id == null) "Trägerschiffe" else "Bearbeiten: Trägerschiffe",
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
                    containerColor = TealDarker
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
                "Hubschrauber, Flugzeuge, Kampfschiffe",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
            )

            Spacer(modifier = Modifier.height(8.dp))

            var offset by rememberSaveable { mutableStateOf(0) }
            var currentTraegerschiffe by remember { mutableStateOf<Traegerschiffe?>(null) }

            LaunchedEffect(offset) {
                currentTraegerschiffe = withContext(Dispatchers.IO) {
                    db.traegerschiffeDao().getPaged(1, offset).firstOrNull()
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
                            currentTraegerschiffe?.let {
                                gattung = it.gattung
                                autonom = it.autonom
                                militaer = it.militaer
                                hersteller = it.hersteller
                                klasse = it.klasse
                                bauform = it.bauform
                                eisklasse = it.eisklasse
                                antrieb = it.antrieb
                                einsatz = it.einsatz
                                blinklicht = it.blinklicht
                                betreiber = it.betreiber
                                dienststelle = it.dienststelle
                                flagge = it.flagge
                                heimathafen = it.heimathafen
                                von = it.von
                                nach = it.nach
                                gewaesserart = it.gewaesserart
                                gewaesser = it.gewaesser
                                land = it.land
                                ort = it.ort
                                position = it.position
                                status = it.status
                                zustand = it.zustand
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TealDarker,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                val entry = currentTraegerschiffe
                                if (entry == null) {
                                    append("Keine Vorlage vorhanden")
                                } else {
                                    append(entry.gattung)
                                    if (!entry.betreiber.isNullOrBlank()) append(" ${entry.betreiber}")
                                    if (!entry.ort.isNullOrBlank() || !entry.position.isNullOrBlank() || !entry.status.isNullOrBlank()) {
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
                GattungsEintrag.TextEintrag("Trägerschiff (allg.)"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Trägerschiffe"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Leichter Flugzeugträger"),
                GattungsEintrag.TextEintrag("Flugzeugträger"),
                GattungsEintrag.TextEintrag("Hubschrauberträger"),
                GattungsEintrag.TextEintrag("Amphibisches Angriffsschiff "),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonstige"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Sonstiges"),
            )

            var expanded by remember { mutableStateOf(false) }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = TealDarker)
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
            HorizontalDivider(thickness = 2.dp, color = TealDarker)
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
                                color = TealDarker
                            )

                            is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                thickness = 2.dp,
                                color = TealDarker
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
                    selectedColor = TealDarker,
                )

                FilterTag(
                    label = "🎩 Historisch",
                    selected = historisch,
                    onClick = { historisch = !historisch },
                    selectedColor = TealDarker,
                )

                FilterTag(
                    label = "📐 Prototyp",
                    selected = experimentell,
                    onClick = { experimentell = !experimentell },
                    selectedColor = TealDarker,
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
                    label = "Ski-Jump",
                    selected = skijump,
                    onClick = { skijump = !skijump },
                    selectedColor = TealDarker,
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
                    label = { Text("Hersteller/Werft") },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = klasse,
                    onValueChange = {
                        klasse = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Klasse") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val digits = fahrzeugnummer.filter { it.isDigit() }
            val hasLetters = fahrzeugnummer.any { it.isLetter() }

            val valid = !hasLetters && digits.length == 7 && run {
                val nums = digits.map { it - '0' }
                val sum = (0 until 6).sumOf { i -> nums[i] * (7 - i) }
                sum % 10 == nums[6]
            }

            val errorText = when {
                hasLetters -> null
                digits.length in 1..6 -> "IMO muss 7 Ziffern enthalten"
                digits.length == 7 && !valid -> "Ungültige IMO-Prüfziffer"
                digits.length == 7 && valid -> "IMO validiert"
                else -> null
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Column(modifier = Modifier.weight(1f)) {

                    CustomTextField(
                        value = fahrzeugnummer,
                        onValueChange = { input ->
                            fahrzeugnummer = input
                            hasUnsavedChanges = true
                        },
                        label = { Text("Schiffsnummer") },
                        placeholder = { Text("IMO/Kennung/...") },
                        modifier = Modifier.fillMaxWidth(),
                        isError = !hasLetters && digits.length == 7 && !valid,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            errorTextColor = Color.White,
                            focusedLabelColor = Color.White,
                            unfocusedLabelColor = Color.Gray,
                            errorLabelColor = Color.White,
                            disabledLabelColor = Color.Gray,
                            focusedBorderColor = if (valid) Blue else Color.White,
                            unfocusedBorderColor = if (valid) Blue else Color.Gray,
                            errorBorderColor = Violet,
                            cursorColor = Color.White,
                            errorCursorColor = Color.White
                        )
                    )

                    errorText?.let {
                        Text(
                            text = it,
                            color = if (valid) Blue else Violet,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 2.dp, start = 4.dp)
                        )
                    }
                }

                CustomTextField(
                    value = eigenname,
                    onValueChange = {
                        eigenname = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDD20 Name") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

// MMSI-Validierung
            val mmsiDigits = remember(mmsi) { mmsi.filter { it.isDigit() } }
            val mmsiValid by remember(mmsi) { derivedStateOf { mmsiDigits.length in 9..10 } }

            val mmsiErrorText = when {
                mmsiDigits.isNotEmpty() && mmsiDigits.length !in 9..10 ->
                    "Muss 9 oder 10 Ziffern enthalten"

                else -> null
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = mmsi,
                    onValueChange = { input ->
                        val filtered = input.filter { c -> c.isDigit() || c == ' ' }
                        val digitsOnly = filtered.filter { c -> c.isDigit() }
                        if (digitsOnly.length <= 10) {
                            mmsi = filtered
                            hasUnsavedChanges = true
                        }
                    },
                    label = { Text("\uD83D\uDD22 MMSI") },
                    isError = mmsiDigits.isNotEmpty() && !mmsiValid,
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = if (mmsiErrorText != null) {
                        { Text(mmsiErrorText, color = if (mmsiValid) Blue else Violet) }
                    } else null
                )

                CustomTextField(
                    value = callsign,
                    onValueChange = {
                        callsign = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDCDE Callsign") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(lackierung, {
                lackierung = it
                hasUnsavedChanges = true
            }, { Text("💅 Lackierung/Werbung") })

            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(einsatz, {
                einsatz = it
                hasUnsavedChanges = true
            }, { Text("Einsatzzweck") })

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = flotte,
                    onValueChange = {
                        flotte = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Flotte") },
                    modifier = Modifier.weight(3f)
                )
                CustomTextField(
                    value = flottenzahl,
                    onValueChange = { input ->
                        flottenzahl = input
                            .filter { it.isDigit() || it == '-' || it == '+' }
                            .take(7)
                        hasUnsavedChanges = true
                    },
                    label = { Text("Anzahl") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            EinheitlichesDropdown(
                label = "Eisklasse",
                options = eisklassen.keys.toList() + listOf("Sonstiges", "Unbekannt"),
                selectedOption = eisklasse,
                onOptionSelected = {
                    eisklasse = it
                    hasUnsavedChanges = true
                },
                modifier = Modifier.fillMaxWidth(),
                onLongPress = { auswahl ->
                    eisklassen[auswahl]
                }
            )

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
                    label = { Text("Reederei/Betreiber") },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = dienststelle,
                    onValueChange = {
                        dienststelle = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Dienststelle") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = flagge,
                    onValueChange = {
                        flagge = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Flagge") },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = heimathafen,
                    onValueChange = {
                        heimathafen = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("⚓\uFE0F Heimathafen") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = TealDarker)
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val gewaesserartOptionen = listOf(
                    "Meer",
                    "Seehafen",
                    "Sonstiges",
                    "Unbekannt"
                )

                EinheitlichesDropdown(
                    label = "Gewässerart",
                    options = gewaesserartOptionen,
                    selectedOption = gewaesserart,
                    onOptionSelected = {
                        gewaesserart = it
                        hasUnsavedChanges = true
                    },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = gewaesser,
                    onValueChange = {
                        gewaesser = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Gewässer") },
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
                    label = "\uD83D\uDCCDPos./Flusskm",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val statusOptionen = listOf(
                "Fährt",
                "Im Arbeitseinsatz",
                "In Bereitschaft",
                "Angelegt (aktiv)",
                "Angelegt (Inaktiv)",
                "Vor Anker",
                "Aufgelegt",
                "Ausgemustert",
                "Wird gewaschen/gereinigt",
                "Werftaufenthalt",
                "Havariert",
                "Wird evakuiert",
                "Gesunken",
                "Wird transportiert",
                "Sonstiges",
                "Unbekannt"
            )

            val zustandOptionen = listOf(
                "Neuwertig",
                "Normale Nutzung",
                "Beschädigt, schwimmfähig",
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
            CustomTextField(link, {
                link = it
                hasUnsavedChanges = true
            }, { Text("🌐 Webseite des Schiffs") })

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

                    CustomTextField(
                        value = quelle,
                        onValueChange = {
                            quelle = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("👁 Quellenangabe") },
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
                                "Trägerschiffe",
                                db.traegerschiffeDao()
                            )

                        val item = Traegerschiffe(
                            id = newId,
                            gattung = gattung,
                            historisch = historisch,
                            autonom = autonom,
                            experimentell = experimentell,
                            militaer = militaer,
                            skijump = skijump,
                            klasse = klasse,
                            hersteller = hersteller,
                            bauform = bauform,
                            eisklasse = eisklasse,
                            fahrzeugnummer = fahrzeugnummer,
                            eigenname = eigenname,
                            antrieb = antrieb,
                            mmsi = mmsi,
                            callsign = callsign,
                            lackierung = lackierung,
                            einsatz = einsatz,
                            flotte = flotte,
                            flottenzahl = flottenzahl,
                            blinklicht = blinklicht,
                            betreiber = betreiber,
                            dienststelle = dienststelle,
                            flagge = flagge,
                            heimathafen = heimathafen,
                            von = von,
                            nach = nach,
                            gewaesserart = gewaesserart,
                            gewaesser = gewaesser,
                            land = land,
                            ort = ort,
                            position = position,
                            status = status,
                            zustand = zustand,
                            link = link,
                            quelle = quelle,
                            exfahrzeugnummer = exfahrzeugnummer,
                            exbetreiber = exbetreiber,
                            unfertig = unfertigWert,
                            fremdeintrag = fremdeintrag,
                            vermerk = vermerk,
                            tags = tagList.joinToString(" ") { "#$it" },
                            datetime = datetime,
                            bild = bild,
                            mitgefahren = mitgefahren,
                            ohr = ohr,
                            favorit = favorit
                        )
                        db.traegerschiffeDao().upsert(item)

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
                        defaultColor = TealDarker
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
fun UbooteForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "uboot_${System.currentTimeMillis()}.jpg")
    }

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var militaer by rememberSaveable { mutableStateOf(false) }
    var sichtbar by rememberSaveable { mutableStateOf(false) }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var klasse by rememberSaveable { mutableStateOf("") }
    var bauform by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var eigenname by rememberSaveable { mutableStateOf("") }
    var antrieb by rememberSaveable { mutableStateOf("") }
    var mmsi by rememberSaveable { mutableStateOf("") }
    var callsign by rememberSaveable { mutableStateOf("") }
    var lackierung by rememberSaveable { mutableStateOf("") }
    var einsatz by rememberSaveable { mutableStateOf("") }
    var betreiber by rememberSaveable { mutableStateOf("") }
    var flagge by rememberSaveable { mutableStateOf("") }
    var heimathafen by rememberSaveable { mutableStateOf("") }
    var land by rememberSaveable {
        mutableStateOf(
            context.getSharedPreferences(
                "Einstellungen",
                Context.MODE_PRIVATE
            ).getString("standard_land", "") ?: ""
        )
    }
    var ort by rememberSaveable { mutableStateOf("") }
    var von by rememberSaveable { mutableStateOf("") }
    var nach by rememberSaveable { mutableStateOf("") }
    var gewaesserart by rememberSaveable { mutableStateOf("") }
    var gewaesser by rememberSaveable { mutableStateOf("") }
    var position by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("") }
    var zustand by rememberSaveable { mutableStateOf("") }
    var bild by rememberSaveable { mutableStateOf(listOf<String>()) }
    var vermerk by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf("#") }
    var quelle by rememberSaveable { mutableStateOf("") }
    var exfahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var exbetreiber by rememberSaveable { mutableStateOf("") }
    var unfertig by rememberSaveable { mutableStateOf(false) }
    var fremdeintrag by rememberSaveable { mutableStateOf(false) }
    var link by rememberSaveable { mutableStateOf("") }
    var datetime by rememberSaveable { mutableStateOf(getCurrentDateTime()) }
    var mitgefahren by rememberSaveable { mutableStateOf(false) }
    var ohr by rememberSaveable { mutableStateOf(false) }
    var favorit by rememberSaveable { mutableStateOf(false) }

    var hasUnsavedChanges by rememberSaveable { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var eintrag by remember { mutableStateOf<Uboote?>(null) }
    val isEdit = id != null

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.ubooteDao().getById(id) }
        }
    }

    LaunchedEffect(eintrag) {
        eintrag?.let {
            gattung = it.gattung
            autonom = it.autonom
            experimentell = it.experimentell
            historisch = it.historisch
            militaer = it.militaer
            sichtbar = it.sichtbar
            hersteller = it.hersteller
            klasse = it.klasse
            bauform = it.bauform
            fahrzeugnummer = it.fahrzeugnummer
            eigenname = it.eigenname
            antrieb = it.antrieb
            mmsi = it.mmsi
            callsign = it.callsign
            lackierung = it.lackierung
            einsatz = it.einsatz
            betreiber = it.betreiber
            flagge = it.flagge
            heimathafen = it.heimathafen
            von = it.von
            nach = it.nach
            gewaesserart = it.gewaesserart
            gewaesser = it.gewaesser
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
            link = it.link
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
                        if (id == null) "U-Boote" else "Bearbeiten: U-Boote",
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
                    containerColor = TealDarkest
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
                "Forschung, Krieg, rote Oktober",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
            )

            Spacer(modifier = Modifier.height(8.dp))

            var offset by rememberSaveable { mutableStateOf(0) }
            var currentUboote by remember { mutableStateOf<Uboote?>(null) }

            LaunchedEffect(offset) {
                currentUboote = withContext(Dispatchers.IO) {
                    db.ubooteDao().getPaged(1, offset).firstOrNull()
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
                            currentUboote?.let {
                                gattung = it.gattung
                                autonom = it.autonom
                                militaer = it.militaer
                                hersteller = it.hersteller
                                klasse = it.klasse
                                bauform = it.bauform
                                antrieb = it.antrieb
                                einsatz = it.einsatz
                                betreiber = it.betreiber
                                flagge = it.flagge
                                heimathafen = it.heimathafen
                                von = it.von
                                nach = it.nach
                                gewaesserart = it.gewaesserart
                                gewaesser = it.gewaesser
                                land = it.land
                                ort = it.ort
                                position = it.position
                                status = it.status
                                zustand = it.zustand
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TealDarkest,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                val entry = currentUboote
                                if (entry == null) {
                                    append("Keine Vorlage vorhanden")
                                } else {
                                    append(entry.gattung)
                                    if (!entry.betreiber.isNullOrBlank()) append(" ${entry.betreiber}")
                                    if (!entry.ort.isNullOrBlank() || !entry.position.isNullOrBlank() || !entry.status.isNullOrBlank()) {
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
                GattungsEintrag.TextEintrag("U-Boot (allg.)"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Spezial- & Behördenschiffe"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Forschungs-U-Boot"),
                GattungsEintrag.TextEintrag("U-Boot für Wartung/Reparatur"),
                GattungsEintrag.TextEintrag("Rettungs-U-Boot"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Küstenwache/Militär"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Jagd-U-Boot"),
                GattungsEintrag.TextEintrag("Unterwasserdrohne"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonstige"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Touristik-U-Boot"),
                GattungsEintrag.TextEintrag("Sonstiges"),
            )

            var expanded by remember { mutableStateOf(false) }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = TealDarkest)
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
            HorizontalDivider(thickness = 2.dp, color = TealDarkest)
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
                                color = TealDarkest
                            )

                            is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                thickness = 2.dp,
                                color = TealDarkest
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
                    selectedColor = TealDarkest,
                )

                FilterTag(
                    label = "🎩 Historisch",
                    selected = historisch,
                    onClick = { historisch = !historisch },
                    selectedColor = TealDarkest,
                )

                FilterTag(
                    label = "📐 Prototyp",
                    selected = experimentell,
                    onClick = { experimentell = !experimentell },
                    selectedColor = TealDarkest,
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
                    label = "\uD83C\uDF0A Unter Wasser",
                    selected = sichtbar,
                    onClick = { sichtbar = !sichtbar },
                    selectedColor = TealDarkest,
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
                    label = { Text("Hersteller/Werft") },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = klasse,
                    onValueChange = {
                        klasse = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Klasse") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val bauformOptionen = listOf(
                "Konventionell",
                "Turmlose Bauart",
                "Sonstiges",
                "Unbekannt"
            )

            EinheitlichesDropdown(
                label = "Bauform",
                options = bauformOptionen,
                selectedOption = bauform,
                onOptionSelected = {
                    bauform = it
                    hasUnsavedChanges = true
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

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
                    label = { Text("\uD83D\uDD22 Kennung") },
                    modifier = Modifier.weight(1f)
                )

                CustomTextField(
                    value = eigenname,
                    onValueChange = {
                        eigenname = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDD20 Name") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

// MMSI-Validierung
            val mmsiDigits = remember(mmsi) { mmsi.filter { it.isDigit() } }
            val mmsiValid by remember(mmsi) { derivedStateOf { mmsiDigits.length in 9..10 } }

            val mmsiErrorText = when {
                mmsiDigits.isNotEmpty() && mmsiDigits.length !in 9..10 ->
                    "Muss 9 oder 10 Ziffern enthalten"

                else -> null
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = mmsi,
                    onValueChange = { input ->
                        val filtered = input.filter { c -> c.isDigit() || c == ' ' }
                        val digitsOnly = filtered.filter { c -> c.isDigit() }
                        if (digitsOnly.length <= 10) {
                            mmsi = filtered
                            hasUnsavedChanges = true
                        }
                    },
                    label = { Text("\uD83D\uDD22 MMSI") },
                    isError = mmsiDigits.isNotEmpty() && !mmsiValid,
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = if (mmsiErrorText != null) {
                        { Text(mmsiErrorText, color = if (mmsiValid) Blue else Violet) }
                    } else null
                )

                CustomTextField(
                    value = callsign,
                    onValueChange = {
                        callsign = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDCDE Callsign") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            CustomTextField(lackierung, {
                lackierung = it
                hasUnsavedChanges = true
            }, { Text("💅 Lackierung") })
            Spacer(modifier = Modifier.height(8.dp))
            CustomTextField(einsatz, {
                einsatz = it
                hasUnsavedChanges = true
            }, { Text("Einsatzzweck") })
            Spacer(modifier = Modifier.height(8.dp))
            CustomTextField(betreiber, {
                betreiber = it
                hasUnsavedChanges = true
            }, { Text("Reederei/Betreiber") })
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = flagge,
                    onValueChange = {
                        flagge = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Flagge") },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = heimathafen,
                    onValueChange = {
                        heimathafen = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("⚓\uFE0F Heimathafen") },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = TealDarkest)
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val gewaesserartOptionen = listOf(
                    "Meer",
                    "Seehafen",
                    "Fluss",
                    "Fluss aufwärts",
                    "Fluss abwärts",
                    "Kanal",
                    "Förde",
                    "See",
                    "Binnenhafen",
                    "Sonstiges",
                    "Unbekannt"
                )

                EinheitlichesDropdown(
                    label = "Gewässerart",
                    options = gewaesserartOptionen,
                    selectedOption = gewaesserart,
                    onOptionSelected = {
                        gewaesserart = it
                        hasUnsavedChanges = true
                    },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = gewaesser,
                    onValueChange = {
                        gewaesser = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Gewässer") },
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
                    label = "\uD83D\uDCCDPos./Flusskm",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val statusOptionen = listOf(
                "Fährt",
                "Im Arbeitseinsatz",
                "In Bereitschaft",
                "Taucht auf",
                "Taucht ab",
                "Angelegt (aktiv)",
                "Angelegt (Inaktiv)",
                "Aufgelegt",
                "Ausgemustert",
                "Wird gewaschen/gereinigt",
                "Werftaufenthalt",
                "Havariert",
                "Wird evakuiert",
                "Gesunken",
                "Wird transportiert",
                "Sonstiges",
                "Unbekannt"
            )

            val zustandOptionen = listOf(
                "Neuwertig",
                "Normale Nutzung",
                "Beschädigt, schwimmfähig",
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
            CustomTextField(link, {
                link = it
                hasUnsavedChanges = true
            }, { Text("🌐 Webseite des U-Boots") })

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
                            ?: IdGenerator.generateId("U-Boote", db.ubooteDao())

                        val item = Uboote(
                            id = newId,
                            gattung = gattung,
                            historisch = historisch,
                            autonom = autonom,
                            experimentell = experimentell,
                            militaer = militaer,
                            sichtbar = sichtbar,
                            klasse = klasse,
                            hersteller = hersteller,
                            bauform = bauform,
                            fahrzeugnummer = fahrzeugnummer,
                            eigenname = eigenname,
                            antrieb = antrieb,
                            mmsi = mmsi,
                            callsign = callsign,
                            lackierung = lackierung,
                            einsatz = einsatz,
                            betreiber = betreiber,
                            flagge = flagge,
                            heimathafen = heimathafen,
                            von = von,
                            nach = nach,
                            gewaesserart = gewaesserart,
                            gewaesser = gewaesser,
                            land = land,
                            ort = ort,
                            position = position,
                            status = status,
                            zustand = zustand,
                            link = link,
                            quelle = quelle,
                            exfahrzeugnummer = exfahrzeugnummer,
                            exbetreiber = exbetreiber,
                            unfertig = unfertigWert,
                            fremdeintrag = fremdeintrag,
                            vermerk = vermerk,
                            tags = tagList.joinToString(" ") { "#$it" },
                            datetime = datetime,
                            bild = bild,
                            mitgefahren = mitgefahren,
                            ohr = ohr,
                            favorit = favorit
                        )
                        db.ubooteDao().upsert(item)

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
                        defaultColor = TealDarkest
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