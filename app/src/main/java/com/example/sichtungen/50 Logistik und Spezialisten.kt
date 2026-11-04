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
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import com.example.sichtungen.DataClass.Blaulicht
import com.example.sichtungen.DataClass.Lkw
import com.example.sichtungen.DataClass.Panzer
import com.example.sichtungen.DataClass.Spezialisten
import com.example.sichtungen.kuerzel.laenderKfzEmoji
import com.example.sichtungen.kuerzel.unnummern
import com.example.sichtungen.ui.theme.Brown
import com.example.sichtungen.ui.theme.ColorPalettePicker
import com.example.sichtungen.ui.theme.CornflowerBlueDarkest
import com.example.sichtungen.ui.theme.DarkBrown
import com.example.sichtungen.ui.theme.LavenderDark
import com.example.sichtungen.ui.theme.OliveDark
import com.example.sichtungen.ui.theme.Orange
import com.example.sichtungen.ui.theme.OrangeDark
import com.example.sichtungen.ui.theme.OrangeDarker
import com.example.sichtungen.ui.theme.Violet
import com.example.sichtungen.utils.BilderPicker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun LkwForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "lkw_${System.currentTimeMillis()}.jpg")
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
    var einsatz by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummer by rememberSaveable { mutableStateOf("") }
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
    var eintrag by remember { mutableStateOf<Lkw?>(null) }
    val isEdit = id != null

    var kennzeichen by rememberSaveable(
        stateSaver = listSaver(
            save = { list -> list.map { listOf(it.landkfz, it.kennzeichen) } },
            restore = { restored ->
                restored.map {
                    KennzeichenEintrag(
                        landkfz = it.getOrNull(0).orEmpty(),
                        kennzeichen = it.getOrNull(1).orEmpty()
                    )
                }.toMutableList()
            }
        )
    ) {
        mutableStateOf(mutableListOf(KennzeichenEintrag()))
    }

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.lkwDao().getById(id) }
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
            einsatz = it.einsatz
            fahrzeugnummer = it.fahrzeugnummer
            val laender = it.landkfz.split(Regex(",\\s*"))
            val kennzeichenListe = it.kfz.split(Regex(",\\s*"))

            val max = maxOf(laender.size, kennzeichenListe.size)

            kennzeichen = (0 until max).map { i ->
                KennzeichenEintrag(
                    landkfz = laender.getOrNull(i).orEmpty(),
                    kennzeichen = kennzeichenListe.getOrNull(i).orEmpty()
                )
            }.toMutableList()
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
                        if (id == null) "Lastkraftwagen" else "Bearbeiten: Lastkraftwagen",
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
                    containerColor = Brown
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
                "Kurzstrecke, Fernverkehr, Windradflügel",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
            )

            Spacer(modifier = Modifier.height(8.dp))

            var offset by rememberSaveable { mutableIntStateOf(0) }
            var currentLkw by remember { mutableStateOf<Lkw?>(null) }

            LaunchedEffect(offset) {
                currentLkw = withContext(Dispatchers.IO) {
                    db.lkwDao().getPaged(1, offset).firstOrNull()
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
                            currentLkw?.let {
                                gattung = it.gattung
                                autonom = it.autonom
                                militaer = it.militaer
                                blinklicht = it.blinklicht
                                hersteller = it.hersteller
                                modell = it.modell
                                rechtslenker = it.rechtslenker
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
                            containerColor = Brown,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                val entry = currentLkw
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
                GattungsEintrag.TextEintrag("Lkw (allg.)"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Lkw & Transport"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Pritschenwagen"),
                GattungsEintrag.TextEintrag("Lkw mit Kofferaufbau"),
                GattungsEintrag.TextEintrag("Tautliner"),
                GattungsEintrag.TextEintrag("Containertransporter"),
                GattungsEintrag.TextEintrag("Tankwagen"),
                GattungsEintrag.TextEintrag("Holztransporter"),
                GattungsEintrag.TextEintrag("Fahrzeugtransporter"),
                GattungsEintrag.TextEintrag("Viehtransporter"),
                GattungsEintrag.TextEintrag("Silowagen"),
                GattungsEintrag.TextEintrag("Kipper"),
                GattungsEintrag.TextEintrag("Tiertransporter"),
                GattungsEintrag.TextEintrag("Schwerlasttransporter"),
                GattungsEintrag.TextEintrag("Mobiles Studio"),
                GattungsEintrag.TextEintrag("O-Lkw"),
                GattungsEintrag.TextEintrag("Road Train"),
                GattungsEintrag.TextEintrag("Lkw mit Waffensystem"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonstige"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Zugmaschine (solo)"),
                GattungsEintrag.TextEintrag("Auflieger (solo)"),
                GattungsEintrag.TextEintrag("Anhänger (solo)"),
                GattungsEintrag.TextEintrag("Sonstiges")
            )
            var expanded by remember { mutableStateOf(false) }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = Brown)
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
            HorizontalDivider(thickness = 2.dp, color = Brown)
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
                                color = Brown
                            )

                            is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                thickness = 2.dp,
                                color = Brown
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
                    selectedColor = Brown,
                )

                FilterTag(
                    label = "🎩 Historisch",
                    selected = historisch,
                    onClick = { historisch = !historisch },
                    selectedColor = Brown,
                )

                FilterTag(
                    label = "📐 Prototyp",
                    selected = experimentell,
                    onClick = { experimentell = !experimentell },
                    selectedColor = Brown,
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
                    selectedColor = Brown,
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

            val focusRequesters = remember(kennzeichen.size) {
                List(kennzeichen.size) { FocusRequester() }
            }

            var focusNeuesKennzeichen by remember { mutableIntStateOf(-1) }

            kennzeichen.forEachIndexed { index, eintrag ->

                LaunchedEffect(focusNeuesKennzeichen) {
                    if (focusNeuesKennzeichen == index) {
                        focusRequesters[index].requestFocus()
                        focusNeuesKennzeichen = -1
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    CustomTextField(
                        value = eintrag.landkfz,
                        onValueChange = { text ->
                            kennzeichen = kennzeichen.toMutableList().also {
                                it[index] = it[index].copy(
                                    landkfz = text.uppercase()
                                        .filter { it.isLetter() || it == '?' }
                                        .take(3)
                                )
                            }
                            hasUnsavedChanges = true
                        },
                        label = { Text("Land") },
                        placeholder = { Text("Kz") },
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focusRequesters[index])
                    )

                    Spacer(Modifier.width(8.dp))

                    val FeSchrift = FontFamily(
                        Font(R.font.fe_font)
                    )

                    CustomTextField(
                        value = eintrag.kennzeichen,
                        onValueChange = { text ->
                            kennzeichen = kennzeichen.toMutableList().also {
                                it[index] = it[index].copy(
                                    kennzeichen = text.uppercase().filter { c ->
                                        c.isLetterOrDigit() ||
                                                c == '-' ||
                                                c == '?' ||
                                                c == ' '
                                    }
                                )
                            }
                            hasUnsavedChanges = true
                        },
                        textStyle = LocalTextStyle.current.copy(
                            fontFamily = FeSchrift
                        ),
                        label = { Text("Kfz-Kennzeichen") },
                        trailingIcon = {
                            laenderKfzEmoji[eintrag.landkfz]?.let {
                                Text(it, fontSize = 22.sp)
                            }
                        },
                        modifier = Modifier.weight(3f)
                    )

                    IconButton(
                        onClick = {
                            if (kennzeichen.size > 1) {
                                kennzeichen = kennzeichen.toMutableList().also {
                                    it.removeAt(index)
                                }
                            }
                        },
                        enabled = kennzeichen.size > 1
                    ) {
                        Icon(Icons.Default.Remove, null)
                    }

                    IconButton(
                        onClick = {
                            if (kennzeichen.size < 12) {
                                val neuerIndex = kennzeichen.size

                                kennzeichen = kennzeichen.toMutableList().also {
                                    it.add(KennzeichenEintrag())
                                }

                                focusNeuesKennzeichen = neuerIndex
                                hasUnsavedChanges = true
                            }
                        },
                        enabled = kennzeichen.size < 12
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Kennzeichen hinzufügen")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            val streckeOptionen = listOf(
                "Fernverkehr",
                "Nahverkehr",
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
                "Autos",
                "Lastkraftwagen",
                "Militärfahrzeuge",
                "Schienenfahrzeug",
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
                "Eisenbahnwaggon",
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
            HorizontalDivider(thickness = 2.dp, color = Brown)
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
                                db.lkwDao()
                            )

                        val item = Lkw(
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
                            einsatz = einsatz,
                            fahrzeugnummer = fahrzeugnummer,
                            landkfz = kennzeichen.joinToString(", ") { it.landkfz },
                            kfz = kennzeichen.joinToString(", ") { it.kennzeichen },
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
                        db.lkwDao().upsert(item)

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
                        defaultColor = Brown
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
fun SpezialistenForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "spez_${System.currentTimeMillis()}.jpg")
    }

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var blinklicht by rememberSaveable { mutableStateOf(false) }
    var militaer by rememberSaveable { mutableStateOf(false) }
    var zweiwege by rememberSaveable { mutableStateOf(false) }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var modell by rememberSaveable { mutableStateOf("") }
    var rechtslenker by rememberSaveable { mutableStateOf(false) }
    var landkfz by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var kfz by rememberSaveable { mutableStateOf("") }
    var vin by rememberSaveable { mutableStateOf("") }
    var eigenname by rememberSaveable { mutableStateOf("") }
    var kilometerstand by rememberSaveable { mutableStateOf("") }
    var betreiber by rememberSaveable { mutableStateOf("") }
    var dealer by rememberSaveable { mutableStateOf("") }
    var ausruestung by rememberSaveable { mutableStateOf("") }
    var gefahrgut by rememberSaveable { mutableStateOf("") }
    var lackierung by rememberSaveable { mutableStateOf("") }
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
    var favorit by rememberSaveable { mutableStateOf(false) }
    var ohr by rememberSaveable { mutableStateOf(false) }

    var hasUnsavedChanges by rememberSaveable { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var eintrag by remember { mutableStateOf<Spezialisten?>(null) }
    val isEdit = id != null

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    LaunchedEffect(id) {
        if (id != null) {
            eintrag =
                withContext(Dispatchers.IO) { db.spezialistenDao().getById(id) }
        }
    }

    LaunchedEffect(eintrag) {
        eintrag?.let {
            gattung = it.gattung
            autonom = it.autonom
            experimentell = it.experimentell
            historisch = it.historisch
            blinklicht = it.blinklicht
            militaer = it.militaer
            zweiwege = it.zweiwege
            hersteller = it.hersteller
            modell = it.modell
            rechtslenker = it.rechtslenker
            landkfz = it.landkfz
            fahrzeugnummer = it.fahrzeugnummer
            kfz = it.kfz
            vin = it.vin
            kilometerstand = it.kilometerstand
            eigenname = it.eigenname
            betreiber = it.betreiber
            dealer = it.dealer
            ausruestung = it.ausruestung
            gefahrgut = it.gefahrgut
            lackierung = it.lackierung
            einsatz = it.einsatz
            von = it.von
            nach = it.nach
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
            favorit = it.favorit
            ohr = it.ohr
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
                        if (id == null) "Spezialisten" else "Bearbeiten: Spezialisten",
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
                    containerColor = DarkBrown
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
                "Traktoren, Betonmischer, Zweiwegefahrzeuge",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
            )

            Spacer(modifier = Modifier.height(8.dp))

            var offset by rememberSaveable { mutableIntStateOf(0) }
            var currentSpezialist by remember { mutableStateOf<Spezialisten?>(null) }

            LaunchedEffect(offset) {
                currentSpezialist = withContext(Dispatchers.IO) {
                    db.spezialistenDao().getPaged(1, offset).firstOrNull()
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
                            currentSpezialist?.let {
                                gattung = it.gattung
                                autonom = it.autonom
                                blinklicht = it.blinklicht
                                militaer = it.militaer
                                zweiwege = it.zweiwege
                                hersteller = it.hersteller
                                modell = it.modell
                                rechtslenker = it.rechtslenker
                                landkfz = it.landkfz
                                einsatz = it.einsatz
                                betreiber = it.betreiber
                                ausruestung = it.ausruestung
                                gefahrgut = it.gefahrgut
                                land = it.land
                                ort = it.ort
                                position = it.position
                                gleis = it.gleis
                                status = it.status
                                zustand = it.zustand
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DarkBrown,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                val entry = currentSpezialist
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
                GattungsEintrag.TextEintrag("Mulitfunktionsfahrzeug"),
                GattungsEintrag.TextEintrag("Mulitfunktions-Kettenfahrzeug"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Landwirtschaft & Forst"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Traktor"),
                GattungsEintrag.TextEintrag("Tracschlepper"),
                GattungsEintrag.TextEintrag("Knickschlepper"),
                GattungsEintrag.TextEintrag("Raupenschlepper"),
                GattungsEintrag.TextEintrag("Mähdrescher"),
                GattungsEintrag.TextEintrag("Feldhäcksler"),
                GattungsEintrag.TextEintrag("Forstmaschine"),
                GattungsEintrag.TextEintrag("ATV/Quad"),
                GattungsEintrag.TextEintrag("Utility-ATV"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Stadt"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Postwagen"),
                GattungsEintrag.TextEintrag("Paketwagen"),
                GattungsEintrag.TextEintrag("Reinigungsfahrzeug"),
                GattungsEintrag.TextEintrag("Müllwagen"),
                GattungsEintrag.TextEintrag("Saugwagen"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Baustelle & Straße"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Pannenhilfe"),
                GattungsEintrag.TextEintrag("Abschleppfahrzeug"),
                GattungsEintrag.TextEintrag("Pritschenwagen"),
                GattungsEintrag.TextEintrag("Pick-up"),
                GattungsEintrag.TextEintrag("Schneepflug"),
                GattungsEintrag.TextEintrag("Bau-/Instandhaltungsfahrzeug"),
                GattungsEintrag.TextEintrag("Kipper"),
                GattungsEintrag.TextEintrag("Radlader"),
                GattungsEintrag.TextEintrag("Betonmischer"),
                GattungsEintrag.TextEintrag("Grader"),
                GattungsEintrag.TextEintrag("Planierraupe"),
                GattungsEintrag.TextEintrag("Steiger"),
                GattungsEintrag.TextEintrag("Kranfahrzeug"),
                GattungsEintrag.TextEintrag("Raupenkran"),
                GattungsEintrag.TextEintrag("Turmwagen"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Bagger"),
                GattungsEintrag.TextEintrag("Saugbagger"),
                GattungsEintrag.TextEintrag("Baggerlader"),
                GattungsEintrag.TextEintrag("Schreitbagger"),
                GattungsEintrag.TextEintrag("Eimerkettenbagger"),
                GattungsEintrag.TextEintrag("Schaufelradbagger"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Flughafen"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Flughafenfahrzeug (allg.)"),
                GattungsEintrag.TextEintrag("Flugzeugschlepper"),
                GattungsEintrag.TextEintrag("Follow-Me-Car"),
                GattungsEintrag.TextEintrag("Flugzeug-Tankwagen"),
                GattungsEintrag.TextEintrag("Fahrbare Fluggasttreppe"),
                GattungsEintrag.TextEintrag("Fahrbares Gepäckförderband"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonstige"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Elektrokarre"),
                GattungsEintrag.TextEintrag("Amphibienfahrzeug"),
                GattungsEintrag.TextEintrag("Schneemobil"),
                GattungsEintrag.TextEintrag("Pistenraupe"),
                GattungsEintrag.TextEintrag("Toilettenwagen"),
                GattungsEintrag.TextEintrag("Sonstiges")
            )
            var expanded by remember { mutableStateOf(false) }

            val zweiwegeNichtZulaessig = setOf(
                "Mulitfunktions-Kettenfahrzeug",
                "Knickschlepper",
                "Raupenschlepper",
                "Mähdrescher",
                "Feldhäcksler",
                "Schaufelradbagger",
                "Flugzeugschlepper",
                "Flugzeug-Tankwagen",
                "Fahrbare Fluggasttreppe",
                "Fahrbares Gepäckförderband",
                "Pistenraupe",
                "Toilettenwagen"
            )

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = DarkBrown)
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
            HorizontalDivider(thickness = 2.dp, color = DarkBrown)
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

                                    if (gattung in zweiwegeNichtZulaessig) {
                                        zweiwege = false
                                        gleis = ""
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
                                color = DarkBrown
                            )

                            is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                thickness = 2.dp,
                                color = DarkBrown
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
                    selectedColor = DarkBrown,
                )

                FilterTag(
                    label = "🎩 Historisch",
                    selected = historisch,
                    onClick = { historisch = !historisch },
                    selectedColor = DarkBrown,
                )

                FilterTag(
                    label = "📐 Prototyp",
                    selected = experimentell,
                    onClick = { experimentell = !experimentell },
                    selectedColor = DarkBrown,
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
                    selectedColor = DarkBrown,
                )

                if (gattung !in zweiwegeNichtZulaessig) {

                    FilterTag(
                        label = "Zweiwege",
                        selected = zweiwege,
                        onClick = { zweiwege = !zweiwege },
                        selectedColor = DarkBrown,
                    )
                }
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    ausruestung,
                    {
                        ausruestung = it
                        hasUnsavedChanges = true
                    },
                    { Text("\uD83E\uDDF0 Ausrüstung/Anbau") },
                    modifier = Modifier.weight(1f)
                )

                CustomTextField(
                    gefahrgut,
                    {
                        gefahrgut = it
                        hasUnsavedChanges = true
                    },
                    { Text("Hinweisschild(er)") },
                    placeholder = { Text("A-Tafel, Gefahrgut, ...") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            CustomTextField(
                lackierung,
                {
                    lackierung = it
                    hasUnsavedChanges = true
                },
                { Text("💅 Lackierung/Werbung") })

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

            CustomTextField(einsatz, {
                einsatz = it
                hasUnsavedChanges = true
            }, { Text("Einsatzzweck") })

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = DarkBrown)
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

            if (zweiwege) {

                Spacer(modifier = Modifier.height(8.dp))

                CustomTextField(
                    gleis,
                    {
                        gleis = it
                        hasUnsavedChanges = true
                    },
                    { Text("\uD83D\uDEE4 Befahrenes Gleis") }
                )
            }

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

                    // Tags über dem Textfeld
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
                                "Spezialisten",
                                db.spezialistenDao()
                            )

                        val item = Spezialisten(
                            id = newId,
                            gattung = gattung,
                            historisch = historisch,
                            autonom = autonom,
                            experimentell = experimentell,
                            militaer = militaer,
                            zweiwege = zweiwege,
                            blinklicht = blinklicht,
                            hersteller = hersteller,
                            modell = modell,
                            rechtslenker = rechtslenker,
                            landkfz = landkfz,
                            fahrzeugnummer = fahrzeugnummer,
                            kfz = kfz,
                            vin = vin,
                            eigenname = eigenname,
                            kilometerstand = kilometerstand,
                            betreiber = betreiber,
                            dealer = dealer,
                            ausruestung = ausruestung,
                            gefahrgut = gefahrgut,
                            lackierung = lackierung,
                            einsatz = einsatz,
                            von = von,
                            nach = nach,
                            land = land,
                            ort = ort,
                            position = position,
                            gleis = gleis,
                            status = status,
                            zustand = zustand,
                            link = link,
                            vermerk = vermerk,
                            tags = tagList.joinToString(" ") { "#$it" },
                            datetime = datetime,
                            quelle = quelle,
                            exfahrzeugnummer = exfahrzeugnummer,
                            exbetreiber = exbetreiber,
                            unfertig = unfertigWert,
                            fremdeintrag = fremdeintrag,
                            bild = bild,
                            mitgefahren = mitgefahren,
                            ohr = ohr,
                            favorit = favorit
                        )
                        db.spezialistenDao().upsert(item)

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
                        defaultColor = DarkBrown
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
fun BlaulichtForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "blau_${System.currentTimeMillis()}.jpg")
    }

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var blinklicht by rememberSaveable { mutableStateOf(false) }
    var militaer by rememberSaveable { mutableStateOf(false) }
    var zweiwege by rememberSaveable { mutableStateOf(false) }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var modell by rememberSaveable { mutableStateOf("") }
    var rechtslenker by rememberSaveable { mutableStateOf(false) }
    var landkfz by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var kfz by rememberSaveable { mutableStateOf("") }
    var vin by rememberSaveable { mutableStateOf("") }
    var eigenname by rememberSaveable { mutableStateOf("") }
    var kilometerstand by rememberSaveable { mutableStateOf("") }
    var funkrufname by rememberSaveable { mutableStateOf("") }
    var fahrzeugkennung by rememberSaveable { mutableStateOf("") }
    var lackierung by rememberSaveable { mutableStateOf("") }
    var einsatz by rememberSaveable { mutableStateOf("") }
    var bundesland by rememberSaveable { mutableStateOf("") }
    var betreiber by rememberSaveable { mutableStateOf("") }
    var dienststelle by rememberSaveable { mutableStateOf("") }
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
    var ohr by rememberSaveable { mutableStateOf(false) }
    var datetime by rememberSaveable { mutableStateOf(getCurrentDateTime()) }
    var mitgefahren by rememberSaveable { mutableStateOf(false) }
    var favorit by rememberSaveable { mutableStateOf(false) }

    var hasUnsavedChanges by rememberSaveable { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var eintrag by remember { mutableStateOf<Blaulicht?>(null) }
    val isEdit = id != null

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.blaulichtDao().getById(id) }
        }
    }

    LaunchedEffect(eintrag) {
        eintrag?.let {
            gattung = it.gattung
            autonom = it.autonom
            experimentell = it.experimentell
            historisch = it.historisch
            militaer = it.militaer
            zweiwege = it.zweiwege
            blinklicht = it.blinklicht
            hersteller = it.hersteller
            modell = it.modell
            rechtslenker = it.rechtslenker
            landkfz = it.landkfz
            fahrzeugnummer = it.fahrzeugnummer
            kfz = it.kfz
            vin = it.vin
            kilometerstand = it.kilometerstand
            eigenname = it.eigenname
            funkrufname = it.funkrufname
            fahrzeugkennung = it.fahrzeugkennung
            lackierung = it.lackierung
            einsatz = it.einsatz
            bundesland = it.bundesland
            betreiber = it.betreiber
            dienststelle = it.dienststelle
            von = it.von
            nach = it.nach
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
            ohr = it.ohr
            datetime = it.datetime
            mitgefahren = it.mitgefahren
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
                        if (id == null) "Blaulicht" else "Bearbeiten: Blaulicht",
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
                    containerColor = Orange,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            Text(
                "Polizei, Rettungswagen, Feuerwehr",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontStyle = FontStyle.Italic,
                    color = Color.White
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            var offset by rememberSaveable { mutableIntStateOf(0) }
            var currentBlaulicht by remember { mutableStateOf<Blaulicht?>(null) }

            LaunchedEffect(offset) {
                currentBlaulicht = withContext(Dispatchers.IO) {
                    db.blaulichtDao().getPaged(1, offset).firstOrNull()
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
                            currentBlaulicht?.let {
                                gattung = it.gattung
                                autonom = it.autonom
                                militaer = it.militaer
                                zweiwege = it.zweiwege
                                hersteller = it.hersteller
                                blinklicht = it.blinklicht
                                modell = it.modell
                                rechtslenker = it.rechtslenker
                                landkfz = it.landkfz
                                einsatz = it.einsatz
                                bundesland = it.bundesland
                                betreiber = it.betreiber
                                dienststelle = it.dienststelle
                                land = it.land
                                ort = it.ort
                                position = it.position
                                gleis = it.gleis
                                status = it.status
                                zustand = it.zustand
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Orange,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                val entry = currentBlaulicht
                                if (entry == null) {
                                    append("Keine Vorlage vorhanden")
                                } else {
                                    when {
                                        !entry.gattung.isNullOrBlank() && !entry.hersteller.isNullOrBlank() ->
                                            append("${entry.gattung} ${entry.hersteller}")

                                        !entry.gattung.isNullOrBlank() -> append(entry.gattung)
                                        !entry.hersteller.isNullOrBlank() -> append(entry.hersteller)
                                        !entry.modell.isNullOrBlank() -> append(entry.modell)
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
                GattungsEintrag.HeaderEintrag("Polizei"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Polizei (allg.)"),
                GattungsEintrag.TextEintrag("Polizeibus"),
                GattungsEintrag.TextEintrag("Polizeibulli"),
                GattungsEintrag.TextEintrag("Polizeibulli (zivil)"),
                GattungsEintrag.TextEintrag("Polizeiauto"),
                GattungsEintrag.TextEintrag("Polizeiauto (zivil)"),
                GattungsEintrag.TextEintrag("Polizeimotorrad"),
                GattungsEintrag.TextEintrag("Polizei-S-Pedelec"),
                GattungsEintrag.TextEintrag("Polizeipedelec"),
                GattungsEintrag.TextEintrag("Wasserwerfer"),
                GattungsEintrag.TextEintrag("Gefangenentransporter"),
                GattungsEintrag.TextEintrag("Mobile Wache"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Feuerwehr & Rettung"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Einsatzfahrzeug (allg.)"),
                GattungsEintrag.TextEintrag("Rettungswagen"),
                GattungsEintrag.TextEintrag("Notarztwagen"),
                GattungsEintrag.TextEintrag("Notarzteinsatzfahrzeug"),
                GattungsEintrag.TextEintrag("Intensivtransportwagen"),
                GattungsEintrag.TextEintrag("Feuerwehrwagen"),
                GattungsEintrag.TextEintrag("Gerätewagen"),
                GattungsEintrag.TextEintrag("Rüstwagen"),
                GattungsEintrag.TextEintrag("Messfahrzeug (Feuerwehr)"),
                GattungsEintrag.TextEintrag("Flugfeldlöschfahrzeug"),
                GattungsEintrag.TextEintrag("Mannschaftstransportwagen"),
                GattungsEintrag.TextEintrag("Gerätekraftwagen"),
                GattungsEintrag.TextEintrag("Unfallhilfsfahrzeug"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Militär"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Führungs- und Funktionsfahrzeug"),
                GattungsEintrag.TextEintrag("Transportfahrzeug"),
                GattungsEintrag.TextEintrag("Sanitätsfahrzeug"),
                GattungsEintrag.TextEintrag("Sonderfahrzeug"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonstige"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Technical"),
                GattungsEintrag.TextEintrag("Sonstiges")
            )

            var gattungExpanded by remember { mutableStateOf(false) }
            var expanded by remember { mutableStateOf(false) }

            val zweiwegeNichtZulaessig = setOf(
                "Polizeimotorrad",
                "Polizei-S-Pedelec",
                "Mobile Wache",
                "Flugfeldlöschfahrzeug",
                "Technical"
            )

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = Orange)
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
            HorizontalDivider(thickness = 2.dp, color = Orange)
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

                                    if (gattung in zweiwegeNichtZulaessig) {
                                        zweiwege = false
                                        gleis = ""
                                    }

                                    hasUnsavedChanges = true
                                    expanded = false
                                }
                            )

                            is GattungsEintrag.HeaderEintrag -> Text(
                                text = eintrag.title,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(
                                        start = 12.dp,
                                        top = 8.dp,
                                        bottom = 4.dp
                                    ),
                                color = Orange
                            )

                            is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                thickness = 2.dp,
                                color = Orange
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
                    selectedColor = Orange,
                )

                FilterTag(
                    label = "🎩 Historisch",
                    selected = historisch,
                    onClick = { historisch = !historisch },
                    selectedColor = Orange,
                )

                FilterTag(
                    label = "📐 Prototyp",
                    selected = experimentell,
                    onClick = { experimentell = !experimentell },
                    selectedColor = Orange,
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

                if (gattung !in zweiwegeNichtZulaessig) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(8.dp)
                    ) {
                        FilterTag(
                            label = "Zweiwege",
                            selected = zweiwege,
                            onClick = { zweiwege = !zweiwege },
                            selectedColor = Orange,
                        )
                    }
                    FilterTag(
                        label = "Rechtslenker",
                        selected = rechtslenker,
                        onClick = { rechtslenker = !rechtslenker },
                        selectedColor = LavenderDark,
                    )
                }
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

            KfzKennzeichenVorlage(
                landkfz = landkfz,
                kfz = kfz,
                onLandkfzChange = { landkfz = it },
                onKfzChange = { kfz = it },
                onChanged = { hasUnsavedChanges = true }
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    fahrzeugnummer,
                    { fahrzeugnummer = it },
                    { Text("\uD83D\uDD22 Fahrzeugnummer") },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    funkrufname,
                    { funkrufname = it },
                    { Text("\uD83D\uDCDE Funkrufname") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            CustomTextField(
                lackierung,
                {
                    lackierung = it
                    hasUnsavedChanges = true
                },
                { Text("💅 Lackierung/Werbung") })

            Spacer(modifier = Modifier.height(8.dp))

            if (militaer) {
                CustomTextField(
                    value = fahrzeugkennung,
                    onValueChange = {
                        fahrzeugkennung = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Militärisches Symbol") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))
            }

            LaunchedEffect(militaer) {
                if (!militaer && fahrzeugkennung.isNotEmpty()) {
                    fahrzeugkennung = ""
                    hasUnsavedChanges = true
                }
            }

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
                    label = { Text("Betreiber") },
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
            HorizontalDivider(thickness = 2.dp, color = Orange)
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

            if (zweiwege) {

                Spacer(modifier = Modifier.height(8.dp))

                CustomTextField(
                    gleis,
                    {
                        gleis = it
                        hasUnsavedChanges = true
                    },
                    { Text("\uD83D\uDEE4 Befahrenes Gleis") }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val statusOptionen = listOf(
                "Fährt",
                "Steht (aktiv)",
                "Im Einsatz",
                "In Bereitschaft",
                "Wird geladen/getankt",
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
                    label = "🚨 Blaulicht/Rundumleuchte aktiv",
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
                                        tagList.joinToString(" ", prefix = "#", transform = { it })
                                }
                            }
                        )
                    )

                    CustomTextField(
                        bundesland,
                        {
                            bundesland = it
                            hasUnsavedChanges = true
                        },
                        { Text("Region/Bundesland") })

                    CustomTextField(
                        eigenname,
                        {
                            eigenname = it
                            hasUnsavedChanges = true
                        },
                        { Text("\uD83D\uDD20 Eigenname") },
                        modifier = Modifier.fillMaxWidth()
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
                                "Blaulicht",
                                db.blaulichtDao()
                            )

                        val item = Blaulicht(
                            id = newId,
                            gattung = gattung,
                            historisch = historisch,
                            autonom = autonom,
                            experimentell = experimentell,
                            militaer = militaer,
                            zweiwege = zweiwege,
                            blinklicht = blinklicht,
                            hersteller = hersteller,
                            modell = modell,
                            rechtslenker = rechtslenker,
                            landkfz = landkfz,
                            fahrzeugnummer = fahrzeugnummer,
                            kfz = kfz,
                            vin = vin,
                            eigenname = eigenname,
                            kilometerstand = kilometerstand,
                            funkrufname = funkrufname,
                            fahrzeugkennung = fahrzeugkennung,
                            lackierung = lackierung,
                            einsatz = einsatz,
                            bundesland = bundesland,
                            betreiber = betreiber,
                            dienststelle = dienststelle,
                            von = von,
                            nach = nach,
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
                            ohr = ohr,
                            datetime = datetime,
                            bild = bild,
                            mitgefahren = mitgefahren,
                            favorit = favorit
                        )
                        db.blaulichtDao().upsert(item)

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
                        defaultColor = Orange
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
fun PanzerForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "tank_${System.currentTimeMillis()}.jpg")
    }

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var militaer by rememberSaveable { mutableStateOf(true) }
    var fahrwerk by rememberSaveable { mutableStateOf(false) }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var modell by rememberSaveable { mutableStateOf("") }
    var bauform by rememberSaveable { mutableStateOf("") }
    var landkfz by rememberSaveable { mutableStateOf("") }
    var kfz by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var funkrufname by rememberSaveable { mutableStateOf("") }
    var eigenname by rememberSaveable { mutableStateOf("") }
    var fahrzeugkennung by rememberSaveable { mutableStateOf("") }
    var lackierung by rememberSaveable { mutableStateOf("") }
    var einsatz by rememberSaveable { mutableStateOf("") }
    var betreiber by rememberSaveable { mutableStateOf("") }
    var dienststelle by rememberSaveable { mutableStateOf("") }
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
    var ohr by rememberSaveable { mutableStateOf(false) }
    var datetime by rememberSaveable { mutableStateOf(getCurrentDateTime()) }
    var mitgefahren by rememberSaveable { mutableStateOf(false) }
    var favorit by rememberSaveable { mutableStateOf(false) }

    var hasUnsavedChanges by rememberSaveable { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var eintrag by remember { mutableStateOf<Panzer?>(null) }
    val isEdit = id != null

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.panzerDao().getById(id) }
        }
    }

    LaunchedEffect(eintrag) {
        eintrag?.let {
            gattung = it.gattung
            autonom = it.autonom
            experimentell = it.experimentell
            historisch = it.historisch
            militaer = it.militaer
            fahrwerk = it.fahrwerk
            hersteller = it.hersteller
            modell = it.modell
            gattung = it.gattung
            landkfz = it.landkfz
            kfz = it.kfz
            fahrzeugnummer = it.fahrzeugnummer
            funkrufname = it.funkrufname
            fahrzeugkennung = it.fahrzeugkennung
            eigenname = it.eigenname
            lackierung = it.lackierung
            einsatz = it.einsatz
            betreiber = it.betreiber
            dienststelle = it.dienststelle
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
            ohr = it.ohr
            datetime = it.datetime
            mitgefahren = it.mitgefahren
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
                        if (id == null) "Panzer" else "Bearbeiten: Panzer",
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
                    containerColor = OrangeDark,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            Text(
                "Räder, Ketten, Flecktarn",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontStyle = FontStyle.Italic,
                    color = Color.White
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            var offset by rememberSaveable { mutableIntStateOf(0) }
            var currentPanzer by remember { mutableStateOf<Panzer?>(null) }

            LaunchedEffect(offset) {
                currentPanzer = withContext(Dispatchers.IO) {
                    db.panzerDao().getPaged(1, offset).firstOrNull()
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
                            currentPanzer?.let {
                                gattung = it.gattung
                                autonom = it.autonom
                                militaer = it.militaer
                                hersteller = it.hersteller
                                modell = it.modell
                                landkfz = it.landkfz
                                einsatz = it.einsatz
                                betreiber = it.betreiber
                                dienststelle = it.dienststelle
                                land = it.land
                                ort = it.ort
                                position = it.position
                                status = it.status
                                zustand = it.zustand
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OrangeDark,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                val entry = currentPanzer
                                if (entry == null) {
                                    append("Keine Vorlage vorhanden")
                                } else {
                                    when {
                                        !entry.gattung.isNullOrBlank() && !entry.hersteller.isNullOrBlank() ->
                                            append("${entry.gattung} ${entry.hersteller}")

                                        !entry.gattung.isNullOrBlank() -> append(entry.gattung)
                                        !entry.hersteller.isNullOrBlank() -> append(entry.hersteller)
                                        !entry.modell.isNullOrBlank() -> append(entry.modell)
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
                GattungsEintrag.TextEintrag("Panzer (allg.)"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Kampfpanzer"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Kampfpanzer (allg.)"),
                GattungsEintrag.TextEintrag("Leichter Kampfpanzer"),
                GattungsEintrag.TextEintrag("Mittlerer Kampfpanzer"),
                GattungsEintrag.TextEintrag("Schwerer Kampfpanzer"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Unterstützungspanzer"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Pionierpanzer"),
                GattungsEintrag.TextEintrag("Transportpanzer"),
                GattungsEintrag.TextEintrag("Infanterieunterstützungspanzer"),
                GattungsEintrag.TextEintrag("Schützenpanzer"),
                GattungsEintrag.TextEintrag("Kampfunterstützungspanzer"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Aufklärung & Spähpanzer"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Aufklärungspanzer"),
                GattungsEintrag.TextEintrag("Spähpanzer"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Spezialpanzer"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Flakpanzer"),
                GattungsEintrag.TextEintrag("Brückenlegerpanzer"),
                GattungsEintrag.TextEintrag("Bergepanzer"),
                GattungsEintrag.TextEintrag("Mienenverlegepanzer"),
                GattungsEintrag.TextEintrag("Gepanzertes Sanitätsfahrzeug"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonstige"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Sonstiges")
            )

            var gattungExpanded by remember { mutableStateOf(false) }
            var expanded by remember { mutableStateOf(false) }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = OrangeDark)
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
            HorizontalDivider(thickness = 2.dp, color = OrangeDark)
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
                                modifier = Modifier
                                    .padding(
                                        start = 12.dp,
                                        top = 8.dp,
                                        bottom = 4.dp
                                    ),
                                color = OrangeDark
                            )

                            is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                thickness = 2.dp,
                                color = OrangeDark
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
                    selectedColor = OrangeDark,
                )

                FilterTag(
                    label = "🎩 Historisch",
                    selected = historisch,
                    onClick = { historisch = !historisch },
                    selectedColor = OrangeDark,
                )

                FilterTag(
                    label = "📐 Prototyp",
                    selected = experimentell,
                    onClick = { experimentell = !experimentell },
                    selectedColor = OrangeDark,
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
                    label = "Radpanzer",
                    selected = fahrwerk,
                    onClick = { fahrwerk = !fahrwerk },
                    selectedColor = OrangeDark,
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

            KfzKennzeichenVorlage(
                landkfz = landkfz,
                kfz = kfz,
                onLandkfzChange = { landkfz = it },
                onKfzChange = { kfz = it },
                onChanged = { hasUnsavedChanges = true }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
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

                Spacer(modifier = Modifier.width(8.dp))

                CustomTextField(
                    value = fahrzeugkennung,
                    onValueChange = {
                        fahrzeugkennung = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Militärisches Symbol") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            CustomTextField(
                lackierung,
                {
                    lackierung = it
                    hasUnsavedChanges = true
                },
                { Text("💅 Lackierung") })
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
                    label = { Text("Betreiber") },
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
            HorizontalDivider(thickness = 2.dp, color = OrangeDark)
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
                "Im Einsatz",
                "Im Übungseinsatz",
                "In Bereitschaft",
                "Wird getankt",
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
                        value = eigenname,
                        onValueChange = {
                            eigenname = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("\uD83D\uDD20 Eigenname") },
                        modifier = Modifier.fillMaxWidth()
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
                                "Panzer",
                                db.panzerDao()
                            )

                        val item = Panzer(
                            id = newId,
                            gattung = gattung,
                            historisch = historisch,
                            autonom = autonom,
                            experimentell = experimentell,
                            militaer = militaer,
                            fahrwerk = fahrwerk,
                            hersteller = hersteller,
                            modell = modell,
                            bauform = bauform,
                            landkfz = landkfz,
                            kfz = kfz,
                            fahrzeugnummer = fahrzeugnummer,
                            funkrufname = funkrufname,
                            fahrzeugkennung = fahrzeugkennung,
                            eigenname = eigenname,
                            lackierung = lackierung,
                            einsatz = einsatz,
                            betreiber = betreiber,
                            dienststelle = dienststelle,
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
                            ohr = ohr,
                            datetime = datetime,
                            bild = bild,
                            mitgefahren = mitgefahren,
                            favorit = favorit
                        )
                        db.panzerDao().upsert(item)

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
                        defaultColor = OrangeDark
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