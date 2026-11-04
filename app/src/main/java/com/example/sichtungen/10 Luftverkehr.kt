@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.sichtungen

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import com.example.sichtungen.DataClass.Aerostaten
import com.example.sichtungen.DataClass.Drehfluegler
import com.example.sichtungen.DataClass.Luftarbeit
import com.example.sichtungen.DataClass.Luftcargo
import com.example.sichtungen.DataClass.Luftverkehr
import com.example.sichtungen.kuerzel.iataKz
import com.example.sichtungen.kuerzel.luftfzKzEmoji
import com.example.sichtungen.ui.theme.ColorPalettePicker
import com.example.sichtungen.ui.theme.CornflowerBlue
import com.example.sichtungen.ui.theme.CornflowerBlueDark
import com.example.sichtungen.ui.theme.CornflowerBlueDarker
import com.example.sichtungen.ui.theme.CornflowerBlueDarkest
import com.example.sichtungen.ui.theme.CornflowerBlueLight
import com.example.sichtungen.ui.theme.Green
import com.example.sichtungen.ui.theme.Lavender
import com.example.sichtungen.ui.theme.OliveDark
import com.example.sichtungen.ui.theme.White
import com.example.sichtungen.utils.BilderPicker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

val bauformOptionen = listOf(
    "Konventionell",
    "Nurflügler",
    "Canard",
    "Blended Wing Body",
    "Überschall",
    "Doppeldecker",
    "Boxwing",
    "Dreidecker",
    "Vierdecker",
    "Sonstiges",
    "Unbekannt"
)

val zustandOptionen = listOf(
    "Neuwertig",
    "Normale Nutzung",
    "Beschädigt, flugfähig",
    "Beschädigt, flugunfähig",
    "Beschädigt",
    "Brennt",
    "Irreparabel beschädigt",
    "Sonstiges",
    "Unbekannt"
)

@SuppressLint("AutoboxingStateCreation")
@Composable
fun LuftverkehrForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "flugp_${System.currentTimeMillis()}.jpg")
    }

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var modell by rememberSaveable { mutableStateOf("") }
    var bauform by rememberSaveable { mutableStateOf("") }
    var iatacode by rememberSaveable { mutableStateOf("") }
    var kennzeichen by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var eigenname by rememberSaveable { mutableStateOf("") }
    var callsign by rememberSaveable { mutableStateOf("") }
    var einsatz by rememberSaveable { mutableStateOf("") }
    var lackierung by rememberSaveable { mutableStateOf("") }
    var betreiber by rememberSaveable { mutableStateOf("") }
    var flugnummern by remember { mutableStateOf(listOf("")) }
    var iatavon by rememberSaveable { mutableStateOf("") }
    var von by rememberSaveable { mutableStateOf("") }
    var iatanach by rememberSaveable { mutableStateOf("") }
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
    var sitzplatz by rememberSaveable { mutableStateOf("") }
    var favorit by rememberSaveable { mutableStateOf(false) }

    var hasUnsavedChanges by rememberSaveable { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var eintrag by remember { mutableStateOf<Luftverkehr?>(null) }
    val isEdit = id != null

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.luftverkehrDao().getById(id) }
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
            bauform = it.bauform
            iatacode = it.iatacode
            kennzeichen = it.kennzeichen
            fahrzeugnummer = it.fahrzeugnummer
            eigenname = it.eigenname
            callsign = it.callsign
            einsatz = it.einsatz
            lackierung = it.lackierung
            betreiber = it.betreiber
            flugnummern = it.flugnummer
                .split(",")
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .ifEmpty { listOf("") }
            iatavon = it.iatavon
            von = it.von
            iatanach = it.iatanach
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
            sitzplatz = it.sitzplatz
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
                        if (id == null) "Passagierflüge" else "Bearbeiten: Passagierflüge",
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
                    containerColor = CornflowerBlueLight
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
                "Einsitzer, Businessjets, Airliner",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
            )
            Spacer(modifier = Modifier.height(8.dp))

            var offset by rememberSaveable { mutableIntStateOf(0) }
            var currentLuftverkehr by remember { mutableStateOf<Luftverkehr?>(null) }

            LaunchedEffect(offset) {
                currentLuftverkehr = withContext(Dispatchers.IO) {
                    db.luftverkehrDao().getPaged(1, offset).firstOrNull()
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
                            currentLuftverkehr?.let {
                                gattung = it.gattung
                                autonom = it.autonom
                                hersteller = it.hersteller
                                modell = it.modell
                                bauform = it.bauform
                                iatacode = it.iatacode
                                einsatz = it.einsatz
                                betreiber = it.betreiber
                                iatavon = it.iatavon
                                von = it.von
                                iatanach = it.iatanach
                                nach = it.nach
                                land = it.land
                                ort = it.ort
                                position = it.position
                                status = it.status
                                zustand = it.zustand
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CornflowerBlueLight,
                            contentColor = Color.Black
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                val entry = currentLuftverkehr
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
                                    if (!entry.ort.isNullOrBlank() || !entry.status.isNullOrBlank()) {
                                        append(", ")
                                        when {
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
                GattungsEintrag.TextEintrag("Passagierflugzeug (allg.)"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Zivile Flugzeuge"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Langstreckenflugzeug"),
                GattungsEintrag.TextEintrag("Mitteltreckenflugzeug"),
                GattungsEintrag.TextEintrag("Kurzstreckenflugzeug"),
                GattungsEintrag.TextEintrag("Regionalflugzeug"),
                GattungsEintrag.TextEintrag("Businessjet"),
                GattungsEintrag.TextEintrag("Leichtflugzeug"),
                GattungsEintrag.TextEintrag("Ultraleichtflugzeug"),
                GattungsEintrag.TextEintrag("Sportflugzeug"),
                GattungsEintrag.TextEintrag("Segelflugzeug"),
                GattungsEintrag.TextEintrag("Wasserflugzeug"),
                GattungsEintrag.TextEintrag("Flugboot"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonstige"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Sonstiges"),
            )

            var expanded by remember { mutableStateOf(false) }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = CornflowerBlueLight)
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
            HorizontalDivider(thickness = 2.dp, color = CornflowerBlueLight)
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
                                color = CornflowerBlueLight
                            )

                            is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                thickness = 2.dp,
                                color = CornflowerBlueLight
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
                    selectedColor = CornflowerBlueLight,
                    selectedTextColor = Color.Black
                )

                FilterTag(
                    label = "🎩 Historisch",
                    selected = historisch,
                    onClick = { historisch = !historisch },
                    selectedColor = CornflowerBlueLight,
                    selectedTextColor = Color.Black
                )

                FilterTag(
                    label = "📐 Prototyp",
                    selected = experimentell,
                    onClick = { experimentell = !experimentell },
                    selectedColor = CornflowerBlueLight,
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
                    modifier = Modifier.weight(2f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = modell,
                    onValueChange = {
                        modell = it
                        hasUnsavedChanges = true
                    }, label = { Text("Modell") },
                    modifier = Modifier.weight(2f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = iatacode,
                    onValueChange = {
                        iatacode = it.uppercase().filter { ch -> ch.isLetterOrDigit() }
                    },
                    label = { Text("Code") },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            EinheitlichesDropdown(
                label = "\uD83E\uDEBD Bauform",
                options = bauformOptionen,
                selectedOption = bauform,
                onOptionSelected = {
                    bauform = it
                    hasUnsavedChanges = true
                }
            )
            Spacer(modifier = Modifier.height(8.dp))

            val landAusKennzeichen = kennzeichen
                .trim()
                .uppercase()
                .let { clean ->
                    when {
                        // USA: N + mindestens eine Zahl
                        clean.matches(Regex("""N\d.*""")) &&
                                luftfzKzEmoji.containsKey("N") -> {
                            "N"
                        }

                        // Normale Länderkennzeichen
                        clean.contains("-") -> {
                            clean.substringBefore("-")
                                .trim()
                                .takeIf { luftfzKzEmoji.containsKey(it) }
                        }

                        else -> null
                    }
                }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = kennzeichen,
                    onValueChange = { input ->
                        kennzeichen = input.uppercase()
                            .filter { it.isLetterOrDigit() || it == '-' || it == '+' || it == '?' }
                        hasUnsavedChanges = true
                    },
                    label = { Text("Luftfahrzeugkz") },
                    trailingIcon = {
                        landAusKennzeichen?.let { land ->
                            luftfzKzEmoji[land]?.let { emoji ->
                                Text(
                                    text = emoji,
                                    fontSize = 22.sp
                                )
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                CustomTextField(
                    value = callsign,
                    onValueChange = { input ->
                        callsign = input.uppercase()
                            .filter { it.isLetterOrDigit() || it == ' ' || it == '-' || it == '+' }
                    },
                    label = { Text("\uD83D\uDCDE Callsign") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = fahrzeugnummer,
                    onValueChange = { input ->
                        fahrzeugnummer = input.uppercase()
                    },
                    label = { Text("Weitere Fahrzeugnr.") },
                    modifier = Modifier.weight(1f)
                )

                CustomTextField(
                    value = eigenname,
                    onValueChange = {
                        eigenname = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDD20 Eigenname") },
                    modifier = Modifier.weight(1f)
                )
            }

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

            CustomTextField(
                value = betreiber,
                onValueChange = {
                    betreiber = it
                    hasUnsavedChanges = true
                },
                label = { Text("Betreiber/Airline") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            flugnummern.forEachIndexed { index, nummer ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CustomTextField(
                        value = nummer,
                        onValueChange = { input ->
                            flugnummern = flugnummern.toMutableList().also {
                                it[index] = input
                                    .uppercase()
                                    .filter { char -> char.isLetterOrDigit() || char == ' ' }
                            }
                            hasUnsavedChanges = true
                        },
                        label = {
                            Text(if (index == 0) "🎫 Flugnummer" else "🎫 ${index - 1 + 1}. Codeshare")
                        },
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = {
                            if (flugnummern.size > 1) {
                                flugnummern = flugnummern.dropLast(1)
                                hasUnsavedChanges = true
                            }
                        },
                        enabled = flugnummern.size > 1
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Codeshare entfernen"
                        )
                    }

                    IconButton(
                        onClick = {
                            if (flugnummern.size < 12) {
                                flugnummern = flugnummern + ""
                                hasUnsavedChanges = true
                            }
                        },
                        enabled = flugnummern.size < 12
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Codeshare hinzufügen"
                        )
                    }
                }

                if (index < flugnummern.lastIndex) {
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            val einsatzOptionen = listOf(
                "Linienfernverkehr",
                "Liniennahverkehr",
                "Linieninlandsflug",
                "On-Demand-Verkehr",
                "Charterverkehr",
                "Touristikverkehr",
                "Privatbetrieb",
                "Ausstellungsstück",
                "Flugschau",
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
            HorizontalDivider(thickness = 2.dp, color = CornflowerBlueLight)
            Spacer(modifier = Modifier.height(2.dp))

            // Automatische Aktualisierung bei Code-Eingabe
            LaunchedEffect(iatavon) {
                iataKz[iatavon.uppercase()]?.let { von = it }
            }
            LaunchedEffect(iatanach) {
                iataKz[iatanach.uppercase()]?.let { nach = it }
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CustomTextField(
                        value = iatavon.substringBefore('\n'),
                        onValueChange = { input ->
                            val filtered = input
                                .uppercase()
                                .filter { it.isLetter() }
                                .take(4)
                            iatavon = filtered
                            hasUnsavedChanges = true
                        },
                        label = { Text("IATA") },
                        placeholder = { Text("von") },
                        modifier = Modifier.weight(1f)
                    )
                    CustomTextField(
                        value = von,
                        onValueChange = {
                            von = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("\uD83D\uDEEB Flug von") },
                        modifier = Modifier.weight(3f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CustomTextField(
                        value = iatanach.substringBefore('\n'),
                        onValueChange = { input ->
                            val filtered = input
                                .uppercase()
                                .filter { it.isLetter() }
                                .take(4)
                            iatanach = filtered
                            hasUnsavedChanges = true
                        },
                        label = { Text("IATA") },
                        placeholder = { Text("nach") },
                        modifier = Modifier.weight(1f)
                    )
                    CustomTextField(
                        value = nach,
                        onValueChange = {
                            nach = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("\uD83D\uDEEC Flug nach") },
                        modifier = Modifier.weight(3f)
                    )
                }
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
                    label = { Text("\uD83D\uDDFA Ort/Gesichtet von") },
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
                "Startet",
                "Steigflug",
                "Fliegt",
                "Sinkflug",
                "Landet",
                "Touch-and-Go",
                "Im Go-Around",
                "Low Approach",
                "Steht (aktiv)",
                "Onboarding",
                "Offboarding",
                "In Bereitschaft",
                "In Vorbereitung",
                "Wird enteist",
                "Fährt",
                "Wird geschoben",
                "Wird gezogen",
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
            }, { Text("🌐 Webseite des Luftfahrzeugs") })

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
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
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
                            ?: IdGenerator.generateId("Passagierflüge", db.luftverkehrDao())

                        val item = Luftverkehr(
                            id = newId,
                            gattung = gattung,
                            historisch = historisch,
                            autonom = autonom,
                            experimentell = experimentell,
                            hersteller = hersteller,
                            modell = modell,
                            bauform = bauform,
                            iatacode = iatacode,
                            kennzeichen = kennzeichen,
                            fahrzeugnummer = fahrzeugnummer,
                            eigenname = eigenname,
                            callsign = callsign,
                            einsatz = einsatz,
                            lackierung = lackierung,
                            betreiber = betreiber,
                            flugnummer = flugnummern
                                .filter { it.isNotBlank() }
                                .joinToString(", "),
                            iatavon = iatavon,
                            von = von,
                            iatanach = iatanach,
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
                            sitzplatz = sitzplatz,
                            favorit = favorit
                        )

                        db.luftverkehrDao().upsert(item)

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
                        defaultColor = CornflowerBlueLight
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

        UnsavedChangesHandler(
            hasUnsavedChanges = hasUnsavedChanges,
            onNavigate = { navController.popBackStack() }
        )
    }
}

@Composable
fun LuftcargoForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "flugc_${System.currentTimeMillis()}.jpg")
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
    var iatacode by rememberSaveable { mutableStateOf("") }
    var kennzeichen by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var eigenname by rememberSaveable { mutableStateOf("") }
    var callsign by rememberSaveable { mutableStateOf("") }
    var lackierung by rememberSaveable { mutableStateOf("") }
    var frachten by remember { mutableStateOf<Set<String>>(emptySet()) }
    var betreiber by rememberSaveable { mutableStateOf("") }
    var flugnummer by rememberSaveable { mutableStateOf("") }
    var einsatz by rememberSaveable { mutableStateOf("") }
    var iatavon by rememberSaveable { mutableStateOf("") }
    var von by rememberSaveable { mutableStateOf("") }
    var iatanach by rememberSaveable { mutableStateOf("") }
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
    var eintrag by remember { mutableStateOf<Luftcargo?>(null) }
    val isEdit = id != null

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.luftcargoDao().getById(id) }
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
            iatacode = it.iatacode
            kennzeichen = it.kennzeichen
            fahrzeugnummer = it.fahrzeugnummer
            eigenname = it.eigenname
            callsign = it.callsign
            lackierung = it.lackierung
            frachten = it.fracht
                .split(",")
                .map { s -> s.trim() }
                .filter { s -> s.isNotBlank() }
                .toSet()
            betreiber = it.betreiber
            flugnummer = it.flugnummer
            iatavon = it.iatavon
            von = it.von
            iatanach = it.iatanach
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
                        if (id == null) "Frachtflüge" else "Bearbeiten: Frachtflüge",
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
                    containerColor = CornflowerBlue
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
                "Post, Pakete, Flugzeugteile",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
            )

            Spacer(modifier = Modifier.height(8.dp))

            var offset by rememberSaveable { androidx.compose.runtime.mutableIntStateOf(0) }
            var currentLuftcargo by remember { mutableStateOf<Luftcargo?>(null) }

            LaunchedEffect(offset) {
                currentLuftcargo = withContext(Dispatchers.IO) {
                    db.luftcargoDao().getPaged(1, offset).firstOrNull()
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
                            currentLuftcargo?.let {
                                gattung = it.gattung
                                autonom = it.autonom
                                militaer = it.militaer
                                hersteller = it.hersteller
                                modell = it.modell
                                bauform = it.bauform
                                iatacode = it.iatacode
                                betreiber = it.betreiber
                                iatavon = it.iatavon
                                von = it.von
                                iatanach = it.iatanach
                                nach = it.nach
                                land = it.land
                                ort = it.ort
                                position = it.position
                                status = it.status
                                zustand = it.zustand
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CornflowerBlue,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                val entry = currentLuftcargo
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
                                    if (!entry.ort.isNullOrBlank() || !entry.status.isNullOrBlank()) {
                                        append(", ")
                                        when {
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
                GattungsEintrag.TextEintrag("Frachtflugzeug (allg.)"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Transportflugzeuge"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Kurzstreckentransportflugzeug"),
                GattungsEintrag.TextEintrag("Langstreckentransportflugzeug"),
                GattungsEintrag.TextEintrag("Schwertransportflugzeug"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonstige"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Sonstiges"),
            )

            var expanded by remember { mutableStateOf(false) }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = CornflowerBlue)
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
            HorizontalDivider(thickness = 2.dp, color = CornflowerBlue)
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
                                color = CornflowerBlue
                            )

                            is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                thickness = 2.dp,
                                color = CornflowerBlue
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
                    selectedColor = CornflowerBlue,
                )

                FilterTag(
                    label = "🎩 Historisch",
                    selected = historisch,
                    onClick = { historisch = !historisch },
                    selectedColor = CornflowerBlue,
                )

                FilterTag(
                    label = "📐 Prototyp",
                    selected = experimentell,
                    onClick = { experimentell = !experimentell },
                    selectedColor = CornflowerBlue,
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

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = hersteller,
                    onValueChange = {
                        hersteller = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Hersteller") },
                    modifier = Modifier.weight(2f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = modell,
                    onValueChange = {
                        modell = it
                        hasUnsavedChanges = true
                    }, label = { Text("Modell") },
                    modifier = Modifier.weight(2f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = iatacode,
                    onValueChange = {
                        iatacode = it.uppercase().filter { ch -> ch.isLetterOrDigit() }
                    },
                    label = { Text("Code") },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            EinheitlichesDropdown(
                label = "\uD83E\uDEBD Bauform",
                options = bauformOptionen,
                selectedOption = bauform,
                onOptionSelected = {
                    bauform = it
                    hasUnsavedChanges = true
                }
            )
            Spacer(modifier = Modifier.height(8.dp))

            val landAusKennzeichen = kennzeichen
                .trim()
                .uppercase()
                .let { clean ->
                    when {
                        // USA: N + mindestens eine Zahl
                        clean.matches(Regex("""N\d.*""")) &&
                                luftfzKzEmoji.containsKey("N") -> {
                            "N"
                        }

                        // Normale Länderkennzeichen
                        clean.contains("-") -> {
                            clean.substringBefore("-")
                                .trim()
                                .takeIf { luftfzKzEmoji.containsKey(it) }
                        }

                        else -> null
                    }
                }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = kennzeichen,
                    onValueChange = { input ->
                        kennzeichen = input.uppercase()
                            .filter { it.isLetterOrDigit() || it == '-' || it == '+' || it == '?' }
                        hasUnsavedChanges = true
                    },
                    label = { Text("Luftfahrzeugkz") },
                    trailingIcon = {
                        landAusKennzeichen?.let { land ->
                            luftfzKzEmoji[land]?.let { emoji ->
                                Text(
                                    text = emoji,
                                    fontSize = 22.sp
                                )
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                CustomTextField(
                    value = callsign,
                    onValueChange = { input ->
                        callsign = input.uppercase()
                            .filter { it.isLetterOrDigit() || it == ' ' || it == '-' || it == '+' }
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDCDE Callsign") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = fahrzeugnummer,
                    onValueChange = { input ->
                        fahrzeugnummer = input.uppercase()
                        hasUnsavedChanges = true
                    },
                    label = { Text("Weitere Fahrzeugnr.") },
                    modifier = Modifier.weight(1f)
                )

                CustomTextField(
                    value = eigenname,
                    onValueChange = {
                        eigenname = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDD20 Eigenname") },
                    modifier = Modifier.weight(1f)
                )
            }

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

            val frachtOptionen = listOf(
                "Briefe",
                "Pakete",
                "Lebensmittel",
                "Medizinische Güter",
                "Militärische Ausrüstung",
                "Schwerlast",
                "Fahrzeuge (allg.)",
                "Flugzeugteile",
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
                    label = { Text("Betreiber/Airline") },
                    modifier = Modifier.weight(1f)
                )

                CustomTextField(
                    value = flugnummer,
                    onValueChange = { input ->
                        flugnummer = input.uppercase().filter { it.isLetterOrDigit() || it == ' ' }
                        hasUnsavedChanges = true
                    },
                    label = { Text("Flugnummer") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = CornflowerBlue)
            Spacer(modifier = Modifier.height(2.dp))

            // Automatische Aktualisierung bei Code-Eingabe
            LaunchedEffect(iatavon) {
                iataKz[iatavon.uppercase()]?.let { von = it }
            }
            LaunchedEffect(iatanach) {
                iataKz[iatanach.uppercase()]?.let { nach = it }
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CustomTextField(
                        value = iatavon.substringBefore('\n'),
                        onValueChange = { input ->
                            val filtered = input
                                .uppercase()
                                .filter { it.isLetter() }
                                .take(4)
                            iatavon = filtered
                            hasUnsavedChanges = true
                        },
                        label = { Text("IATA") },
                        placeholder = { Text("von") },
                        modifier = Modifier.weight(1f)
                    )
                    CustomTextField(
                        value = von,
                        onValueChange = {
                            von = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("\uD83D\uDEEB Flug von") },
                        modifier = Modifier.weight(3f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CustomTextField(
                        value = iatanach.substringBefore('\n'),
                        onValueChange = { input ->
                            val filtered = input
                                .uppercase()
                                .filter { it.isLetter() }
                                .take(4)
                            iatanach = filtered
                            hasUnsavedChanges = true
                        },
                        label = { Text("IATA") },
                        placeholder = { Text("nach") },
                        modifier = Modifier.weight(1f)
                    )
                    CustomTextField(
                        value = nach,
                        onValueChange = {
                            nach = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("\uD83D\uDEEC Flug nach") },
                        modifier = Modifier.weight(3f)
                    )
                }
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
                    label = { Text("\uD83D\uDDFA Ort/Gesichtet von") },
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
                "Startet",
                "Steigflug",
                "Fliegt",
                "Sinkflug",
                "Landet",
                "Touch-and-Go",
                "Im Go-Around",
                "Low Approach",
                "Steht (aktiv)",
                "Wird beladen",
                "Wird entladen",
                "In Bereitschaft",
                "In Vorbereitung",
                "Wird enteist",
                "Fährt",
                "Wird geschoben",
                "Wird gezogen",
                "Wird gewaschen/gereinigt",
                "Abgestellt",
                "Ausgemustert",
                "Ausstellungsstück",
                "Verunfallt",
                "Wird evakuiert",
                "Werkstattaufenthalt",
                "Wird transportiert",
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
            }, { Text("🌐 Webseite des Luftfahrzeugs") })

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
                                "Frachtflüge",
                                db.luftcargoDao()
                            )

                        val item = Luftcargo(
                            id = newId,
                            gattung = gattung,
                            historisch = historisch,
                            autonom = autonom,
                            experimentell = experimentell,
                            militaer = militaer,
                            hersteller = hersteller,
                            modell = modell,
                            bauform = bauform,
                            iatacode = iatacode,
                            kennzeichen = kennzeichen,
                            fahrzeugnummer = fahrzeugnummer,
                            eigenname = eigenname,
                            callsign = callsign,
                            lackierung = lackierung,
                            fracht = frachten.joinToString(", "),
                            betreiber = betreiber,
                            flugnummer = flugnummer,
                            einsatz = einsatz,
                            iatavon = iatavon,
                            von = von,
                            iatanach = iatanach,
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
                        db.luftcargoDao().upsert(item)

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
                        defaultColor = CornflowerBlue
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
        }

        UnsavedChangesHandler(
            hasUnsavedChanges = hasUnsavedChanges,
            onNavigate = { navController.popBackStack() }
        )
    }
}

@Composable
fun LuftarbeitForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "fluga_${System.currentTimeMillis()}.jpg")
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
    var iatacode by rememberSaveable { mutableStateOf("") }
    var kennzeichen by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var eigenname by rememberSaveable { mutableStateOf("") }
    var callsign by rememberSaveable { mutableStateOf("") }
    var tol by rememberSaveable { mutableStateOf("") }
    var lackierung by rememberSaveable { mutableStateOf("") }
    var betreiber by rememberSaveable { mutableStateOf("") }
    var flugnummer by rememberSaveable { mutableStateOf("") }
    var einsatz by rememberSaveable { mutableStateOf("") }
    var iatavon by rememberSaveable { mutableStateOf("") }
    var von by rememberSaveable { mutableStateOf("") }
    var iatanach by rememberSaveable { mutableStateOf("") }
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
    var eintrag by remember { mutableStateOf<Luftarbeit?>(null) }
    val isEdit = id != null

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.luftarbeitDao().getById(id) }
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
            iatacode = it.iatacode
            kennzeichen = it.kennzeichen
            fahrzeugnummer = it.fahrzeugnummer
            eigenname = it.eigenname
            callsign = it.callsign
            tol = it.tol
            lackierung = it.lackierung
            betreiber = it.betreiber
            flugnummer = it.flugnummer
            einsatz = it.einsatz
            iatavon = it.iatavon
            von = it.von
            iatanach = it.iatanach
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
                        if (id == null) "Arbeitsflüge" else "Bearbeiten: Arbeitsflüge",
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
                    containerColor = CornflowerBlueDark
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
                "Aufklärer, Tarnkappen, Löschflugzeuge",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
            )

            Spacer(modifier = Modifier.height(8.dp))

            var offset by rememberSaveable { mutableIntStateOf(0) }
            var currentLuftarbeit by remember { mutableStateOf<Luftarbeit?>(null) }

            LaunchedEffect(offset) {
                currentLuftarbeit = withContext(Dispatchers.IO) {
                    db.luftarbeitDao().getPaged(1, offset).firstOrNull()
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
                            currentLuftarbeit?.let {
                                gattung = it.gattung
                                autonom = it.autonom
                                militaer = it.militaer
                                hersteller = it.hersteller
                                modell = it.modell
                                bauform = it.bauform
                                iatacode = it.iatacode
                                tol = it.tol
                                betreiber = it.betreiber
                                einsatz = it.einsatz
                                iatavon = it.iatavon
                                von = it.von
                                iatanach = it.iatanach
                                nach = it.nach
                                land = it.land
                                ort = it.ort
                                position = it.position
                                status = it.status
                                zustand = it.zustand
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CornflowerBlueDark,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                val entry = currentLuftarbeit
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
                                    if (!entry.ort.isNullOrBlank() || !entry.status.isNullOrBlank()) {
                                        append(", ")
                                        when {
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

                GattungsEintrag.TextEintrag("Arbeitsflugzeug (allg.)"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Zivile Flugzeuge"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Mehrzweckflugzeug"),
                GattungsEintrag.TextEintrag("Rettungsflugzeug"),
                GattungsEintrag.TextEintrag("Löschflugzeug"),
                GattungsEintrag.TextEintrag("Kunstflugzeug"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Militärische Flugzeuge"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Militärflugzeug (konventionell)"),
                GattungsEintrag.TextEintrag("Kampfflugzeug"),
                GattungsEintrag.TextEintrag("Jagdflugzeug"),
                GattungsEintrag.TextEintrag("Tarnkappenflugzeug"),
                GattungsEintrag.TextEintrag("Aufklärungs-/Überwachungsflugzeug"),
                GattungsEintrag.TextEintrag("Luftbetankungsflugzeug"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Unbemannte Luftfahrzeuge"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Drohne (Starrflügler)"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonstige"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Schleppflugzeug"),
                GattungsEintrag.TextEintrag("Luftschiff"),
                GattungsEintrag.TextEintrag("Bodeneffektfahrzeug"),
                GattungsEintrag.TextEintrag("Sonstiges"),
            )

            var expanded by remember { mutableStateOf(false) }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = CornflowerBlueDark)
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
            HorizontalDivider(thickness = 2.dp, color = CornflowerBlueDark)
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
                                color = CornflowerBlueDark
                            )

                            is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                thickness = 2.dp,
                                color = CornflowerBlueDark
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
                    selectedColor = CornflowerBlueDark,
                )

                FilterTag(
                    label = "🎩 Historisch",
                    selected = historisch,
                    onClick = { historisch = !historisch },
                    selectedColor = CornflowerBlueDark,
                )

                FilterTag(
                    label = "📐 Prototyp",
                    selected = experimentell,
                    onClick = { experimentell = !experimentell },
                    selectedColor = CornflowerBlueDark,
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

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = hersteller,
                    onValueChange = {
                        hersteller = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Hersteller") },
                    modifier = Modifier.weight(2f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = modell,
                    onValueChange = {
                        modell = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Modell") },
                    modifier = Modifier.weight(2f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = iatacode,
                    onValueChange = {
                        iatacode = it.uppercase().filter { ch -> ch.isLetterOrDigit() }
                    },
                    label = { Text("Code") },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            EinheitlichesDropdown(
                label = "\uD83E\uDEBD Bauform",
                options = bauformOptionen,
                selectedOption = bauform,
                onOptionSelected = {
                    bauform = it
                    hasUnsavedChanges = true
                }
            )
            Spacer(modifier = Modifier.height(8.dp))

            val landAusKennzeichen = kennzeichen
                .trim()
                .uppercase()
                .let { clean ->
                    when {
                        // USA: N + mindestens eine Zahl
                        clean.matches(Regex("""N\d.*""")) &&
                                luftfzKzEmoji.containsKey("N") -> {
                            "N"
                        }

                        // Normale Länderkennzeichen
                        clean.contains("-") -> {
                            clean.substringBefore("-")
                                .trim()
                                .takeIf { luftfzKzEmoji.containsKey(it) }
                        }

                        else -> null
                    }
                }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = kennzeichen,
                    onValueChange = { input ->
                        kennzeichen = input.uppercase()
                            .filter { it.isLetterOrDigit() || it == '-' || it == '+' || it == '?' }
                        hasUnsavedChanges = true
                    },
                    label = { Text("Luftfahrzeugkz") },
                    trailingIcon = {
                        landAusKennzeichen?.let { land ->
                            luftfzKzEmoji[land]?.let { emoji ->
                                Text(
                                    text = emoji,
                                    fontSize = 22.sp
                                )
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                CustomTextField(
                    value = callsign,
                    onValueChange = { input ->
                        callsign = input.uppercase()
                            .filter { it.isLetterOrDigit() || it == ' ' || it == '-' || it == '+' }
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDCDE Callsign") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = fahrzeugnummer,
                    onValueChange = { input ->
                        fahrzeugnummer = input.uppercase()
                        hasUnsavedChanges = true
                    },
                    label = { Text("Weitere Fahrzeugnr.") },
                    modifier = Modifier.weight(1f)
                )

                CustomTextField(
                    value = eigenname,
                    onValueChange = {
                        eigenname = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDD20 Eigenname") },
                    modifier = Modifier.weight(1f)
                )
            }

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
                    value = flugnummer,
                    onValueChange = { input ->
                        flugnummer = input.uppercase().filter { it.isLetterOrDigit() || it == ' ' }
                        hasUnsavedChanges = true
                    },
                    label = { Text("Flugnummer") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            CustomTextField(einsatz, { einsatz = it }, { Text("Einsatzzweck") })
            Spacer(modifier = Modifier.height(8.dp))

            val tolOptionen = listOf(
                "CTOL",
                "STOL",
                "STOVL",
                "CATOBAR",
                "STOBAR",
                "JATO/RATO",
                "Sonstiges",
                "Unbekannt"
            )

            EinheitlichesDropdown(
                label = "Take off/Landing",
                options = tolOptionen,
                selectedOption = tol,
                onOptionSelected = { tol = it },
                onLongPress = { option ->
                    glossaryTerms
                        .firstOrNull {
                            it.title.equals(option, ignoreCase = true)
                        }
                        ?.definition
                }
            )

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = CornflowerBlueDark)
            Spacer(modifier = Modifier.height(2.dp))

            // Automatische Aktualisierung bei Code-Eingabe
            LaunchedEffect(iatavon) {
                iataKz[iatavon.uppercase()]?.let { von = it }
            }
            LaunchedEffect(iatanach) {
                iataKz[iatanach.uppercase()]?.let { nach = it }
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CustomTextField(
                        value = iatavon.substringBefore('\n'),
                        onValueChange = { input ->
                            val filtered = input
                                .uppercase()
                                .filter { it.isLetter() }
                                .take(4)
                            iatavon = filtered
                            hasUnsavedChanges = true
                        },
                        label = { Text("IATA") },
                        placeholder = { Text("von") },
                        modifier = Modifier.weight(1f)
                    )
                    CustomTextField(
                        value = von,
                        onValueChange = {
                            von = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("\uD83D\uDEEB Flug von") },
                        modifier = Modifier.weight(3f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CustomTextField(
                        value = iatanach.substringBefore('\n'),
                        onValueChange = { input ->
                            val filtered = input
                                .uppercase()
                                .filter { it.isLetter() }
                                .take(4)
                            iatanach = filtered
                            hasUnsavedChanges = true
                        },
                        label = { Text("IATA") },
                        placeholder = { Text("nach") },
                        modifier = Modifier.weight(1f)
                    )
                    CustomTextField(
                        value = nach,
                        onValueChange = {
                            nach = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("\uD83D\uDEEC Flug nach") },
                        modifier = Modifier.weight(3f)
                    )
                }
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
                    label = { Text("\uD83D\uDDFA Ort/Gesichtet von") },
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
                "Startet",
                "Steigflug",
                "Fliegt",
                "Sinkflug",
                "Landet",
                "Touch-and-Go",
                "Im Go-Around",
                "Low Approach",
                "Steht (aktiv)",
                "Im Arbeitseinsatz (Boden)",
                "Im Arbeitseinsatz (Luft)",
                "In Bereitschaft",
                "In Vorbereitung",
                "Wird enteist",
                "Fährt",
                "Wird geschoben",
                "Wird gezogen",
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
            }, { Text("🌐 Webseite des Luftfahrzeugs") })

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
                                "Arbeitsflüge",
                                db.luftarbeitDao()
                            )

                        val item = Luftarbeit(
                            id = newId,
                            gattung = gattung,
                            historisch = historisch,
                            autonom = autonom,
                            experimentell = experimentell,
                            militaer = militaer,
                            hersteller = hersteller,
                            modell = modell,
                            bauform = bauform,
                            iatacode = iatacode,
                            kennzeichen = kennzeichen,
                            fahrzeugnummer = fahrzeugnummer,
                            eigenname = eigenname,
                            callsign = callsign,
                            tol = tol,
                            lackierung = lackierung,
                            betreiber = betreiber,
                            flugnummer = flugnummer,
                            einsatz = einsatz,
                            iatavon = iatavon,
                            von = von,
                            iatanach = iatanach,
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
                        db.luftarbeitDao().upsert(item)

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
                        defaultColor = CornflowerBlueDark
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
fun DrehflueglerForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "heli_${System.currentTimeMillis()}.jpg")
    }

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var militaer by rememberSaveable { mutableStateOf(false) }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var modell by rememberSaveable { mutableStateOf("") }
    var iatacode by rememberSaveable { mutableStateOf("") }
    var kennzeichen by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var eigenname by rememberSaveable { mutableStateOf("") }
    var bauform by rememberSaveable { mutableStateOf("") }
    var callsign by rememberSaveable { mutableStateOf("") }
    var lackierung by rememberSaveable { mutableStateOf("") }
    var einsatz by rememberSaveable { mutableStateOf("") }
    var betreiber by rememberSaveable { mutableStateOf("") }
    var flugnummer by rememberSaveable { mutableStateOf("") }
    var iatavon by rememberSaveable { mutableStateOf("") }
    var von by rememberSaveable { mutableStateOf("") }
    var iatanach by rememberSaveable { mutableStateOf("") }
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
    var eintrag by remember { mutableStateOf<Drehfluegler?>(null) }
    val isEdit = id != null

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.drehflueglerDao().getById(id) }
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
            iatacode = it.iatacode
            kennzeichen = it.kennzeichen
            fahrzeugnummer = it.fahrzeugnummer
            eigenname = it.eigenname
            bauform = it.bauform
            callsign = it.callsign
            lackierung = it.lackierung
            einsatz = it.einsatz
            betreiber = it.betreiber
            flugnummer = it.flugnummer
            von = it.von
            iatavon = it.iatavon
            nach = it.nach
            iatanach = it.iatanach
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
                        if (id == null) "Drehflügler" else "Bearbeiten: Drehflügler",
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
                    containerColor = CornflowerBlueDarker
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
                "Flugtaxis, Christophs, Tandemhubschrauber",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
            )

            Spacer(modifier = Modifier.height(8.dp))

            var offset by rememberSaveable { mutableIntStateOf(0) }
            var currentDrehfluegler by remember { mutableStateOf<Drehfluegler?>(null) }

            LaunchedEffect(offset) {
                currentDrehfluegler = withContext(Dispatchers.IO) {
                    db.drehflueglerDao().getPaged(1, offset).firstOrNull()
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
                            currentDrehfluegler?.let {
                                gattung = it.gattung
                                autonom = it.autonom
                                militaer = it.militaer
                                hersteller = it.hersteller
                                modell = it.modell
                                iatacode = it.iatacode
                                bauform = it.bauform
                                einsatz = it.einsatz
                                betreiber = it.betreiber
                                von = it.von
                                iatavon = it.iatavon
                                nach = it.nach
                                iatanach = it.iatanach
                                land = it.land
                                ort = it.ort
                                position = it.position
                                status = it.status
                                zustand = it.zustand
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CornflowerBlueDarker,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                val entry = currentDrehfluegler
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
                GattungsEintrag.TextEintrag("Hubschrauber (allg.)"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Hubschrauber"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Zivilhubschrauber"),
                GattungsEintrag.TextEintrag("Multifunktionshubschrauber"),
                GattungsEintrag.TextEintrag("Polizeihubschrauber"),
                GattungsEintrag.TextEintrag("Rettungshubschrauber"),
                GattungsEintrag.TextEintrag("Intensivtransporthubschrauber"),
                GattungsEintrag.TextEintrag("Kampfhubschrauber"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Mischformen"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Flugschrauber"),
                GattungsEintrag.TextEintrag("Kombinationsflugschrauber"),
                GattungsEintrag.TextEintrag("Wandelflugzeug"),
                GattungsEintrag.TextEintrag("Gyrocopter"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Unbemannte Luftfahrzeuge"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Drohne (Drehflügler)"),
                GattungsEintrag.TextEintrag("Lieferdrohne"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonstige"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Flugtaxi"),
                GattungsEintrag.TextEintrag("Sonstiges"),
            )

            var expanded by remember { mutableStateOf(false) }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = CornflowerBlueDarker)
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
            HorizontalDivider(thickness = 2.dp, color = CornflowerBlueDarker)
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
                                color = CornflowerBlueDarker
                            )

                            is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                thickness = 2.dp,
                                color = CornflowerBlueDarker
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
                    selectedColor = CornflowerBlueDarker,
                )

                FilterTag(
                    label = "🎩 Historisch",
                    selected = historisch,
                    onClick = { historisch = !historisch },
                    selectedColor = CornflowerBlueDarker,
                )

                FilterTag(
                    label = "📐 Prototyp",
                    selected = experimentell,
                    onClick = { experimentell = !experimentell },
                    selectedColor = CornflowerBlueDarker,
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

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = hersteller,
                    onValueChange = {
                        hersteller = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Hersteller") },
                    modifier = Modifier.weight(2f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = modell,
                    onValueChange = {
                        modell = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Modell") },
                    modifier = Modifier.weight(2f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = iatacode,
                    onValueChange = {
                        iatacode = it.uppercase().filter { ch -> ch.isLetterOrDigit() }
                    },
                    label = { Text("Code") },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            val bauformDrehOptionen = listOf(
                "Heckrotor (konventionell)",
                "Fenestron",
                "NOTAR",
                "Koaxial",
                "Tandem",
                "Transversal",
                "Flettner-Doppelrotor",
                "Dreifachrotor",
                "Multicopter",
                "Blattspitzenantrieb",
                "Kippflügel",
                "Sonstiges",
                "Kein eigenes Antriebssystem",
                "Unbekannt"
            )

            EinheitlichesDropdown(
                label = "\uD83E\uDEBD Rotoranordnung",
                options = bauformDrehOptionen,
                selectedOption = bauform,
                onOptionSelected = { bauform = it },
                onLongPress = { option ->
                    glossaryTerms
                        .firstOrNull {
                            it.title.equals(
                                "Rotorkonfiguration $option",
                                ignoreCase = true
                            )
                        }
                        ?.definition
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            val landAusKennzeichen = kennzeichen
                .trim()
                .uppercase()
                .let { clean ->
                    when {
                        // USA: N + mindestens eine Zahl
                        clean.matches(Regex("""N\d.*""")) &&
                                luftfzKzEmoji.containsKey("N") -> {
                            "N"
                        }

                        // Normale Länderkennzeichen
                        clean.contains("-") -> {
                            clean.substringBefore("-")
                                .trim()
                                .takeIf { luftfzKzEmoji.containsKey(it) }
                        }

                        else -> null
                    }
                }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = kennzeichen,
                    onValueChange = { input ->
                        kennzeichen = input.uppercase()
                            .filter { it.isLetterOrDigit() || it == '-' || it == '+' || it == '?' }
                        hasUnsavedChanges = true
                    },
                    label = { Text("Luftfahrzeugkz") },
                    trailingIcon = {
                        landAusKennzeichen?.let { land ->
                            luftfzKzEmoji[land]?.let { emoji ->
                                Text(
                                    text = emoji,
                                    fontSize = 22.sp
                                )
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                CustomTextField(
                    value = callsign,
                    onValueChange = { input ->
                        callsign = input.uppercase()
                            .filter { it.isLetterOrDigit() || it == ' ' || it == '-' || it == '+' }
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDCDE Callsign") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = fahrzeugnummer,
                    onValueChange = { input ->
                        fahrzeugnummer = input.uppercase()
                    },
                    label = { Text("Weitere Fahrzeugnr.") },
                    modifier = Modifier.weight(1f)
                )

                CustomTextField(
                    value = eigenname,
                    onValueChange = {
                        eigenname = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDD20 Eigenname") },
                    modifier = Modifier.weight(1f)
                )
            }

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
                    value = flugnummer,
                    onValueChange = { input ->
                        flugnummer =
                            input.uppercase().filter { it.isLetterOrDigit() || it == ' ' }
                        hasUnsavedChanges = true
                    },
                    label = { Text("Flugnummer") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = CornflowerBlueDarker)
            Spacer(modifier = Modifier.height(2.dp))

            // Automatische Aktualisierung bei Code-Eingabe
            LaunchedEffect(iatavon) {
                iataKz[iatavon.uppercase()]?.let { von = it }
            }
            LaunchedEffect(iatanach) {
                iataKz[iatanach.uppercase()]?.let { nach = it }
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CustomTextField(
                        value = iatavon.substringBefore('\n'),
                        onValueChange = { input ->
                            val filtered = input
                                .uppercase()
                                .filter { it.isLetter() }
                                .take(4)
                            iatavon = filtered
                            hasUnsavedChanges = true
                        },
                        label = { Text("IATA") },
                        placeholder = { Text("von") },
                        modifier = Modifier.weight(1f)
                    )
                    CustomTextField(
                        value = von,
                        onValueChange = {
                            von = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("⬆\uFE0F Flug von") },
                        modifier = Modifier.weight(3f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CustomTextField(
                        value = iatanach.substringBefore('\n'),
                        onValueChange = { input ->
                            val filtered = input
                                .uppercase()
                                .filter { it.isLetter() }
                                .take(4)
                            iatanach = filtered
                            hasUnsavedChanges = true
                        },
                        label = { Text("IATA") },
                        placeholder = { Text("nach") },
                        modifier = Modifier.weight(1f)
                    )
                    CustomTextField(
                        value = nach,
                        onValueChange = {
                            nach = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("⬇\uFE0F Flug nach") },
                        modifier = Modifier.weight(3f)
                    )
                }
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
                    label = { Text("\uD83D\uDDFA Ort/Gesichtet von") },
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
                "Startet",
                "Landet",
                "Fliegt",
                "Steht (aktiv)",
                "Steht in der Luft",
                "Im Arbeitseinsatz (Boden)",
                "Im Arbeitseinsatz (Luft)",
                "In Bereitschaft",
                "In Vorbereitung",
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
            }, { Text("🌐 Webseite des Luftfahrzeugs") })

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
                                "Drehflügler",
                                db.drehflueglerDao()
                            )

                        val item = Drehfluegler(
                            id = newId,
                            gattung = gattung,
                            historisch = historisch,
                            autonom = autonom,
                            experimentell = experimentell,
                            militaer = militaer,
                            hersteller = hersteller,
                            modell = modell,
                            iatacode = iatacode,
                            kennzeichen = kennzeichen,
                            fahrzeugnummer = fahrzeugnummer,
                            eigenname = eigenname,
                            bauform = bauform,
                            callsign = callsign,
                            lackierung = lackierung,
                            einsatz = einsatz,
                            betreiber = betreiber,
                            flugnummer = flugnummer,
                            iatavon = iatavon,
                            von = von,
                            iatanach = iatanach,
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
                        db.drehflueglerDao().upsert(item)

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
                        defaultColor = CornflowerBlueDarker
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
fun AerostatenForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "heli_${System.currentTimeMillis()}.jpg")
    }

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var militaer by rememberSaveable { mutableStateOf(false) }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var modell by rememberSaveable { mutableStateOf("") }
    var iatacode by rememberSaveable { mutableStateOf("") }
    var kennzeichen by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var eigenname by rememberSaveable { mutableStateOf("") }
    var bauform by rememberSaveable { mutableStateOf("") }
    var fracht by rememberSaveable { mutableStateOf("") }
    var callsign by rememberSaveable { mutableStateOf("") }
    var lackierung by rememberSaveable { mutableStateOf("") }
    var einsatz by rememberSaveable { mutableStateOf("") }
    var betreiber by rememberSaveable { mutableStateOf("") }
    var flugnummer by rememberSaveable { mutableStateOf("") }
    var iatavon by rememberSaveable { mutableStateOf("") }
    var von by rememberSaveable { mutableStateOf("") }
    var iatanach by rememberSaveable { mutableStateOf("") }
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
    var eintrag by remember { mutableStateOf<Aerostaten?>(null) }
    val isEdit = id != null

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.aerostatenDao().getById(id) }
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
            fracht = it.fracht
            iatacode = it.iatacode
            kennzeichen = it.kennzeichen
            fahrzeugnummer = it.fahrzeugnummer
            eigenname = it.eigenname
            bauform = it.bauform
            callsign = it.callsign
            lackierung = it.lackierung
            einsatz = it.einsatz
            betreiber = it.betreiber
            flugnummer = it.flugnummer
            von = it.von
            iatavon = it.iatavon
            nach = it.nach
            iatanach = it.iatanach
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
                        if (id == null) "Aerostaten" else "Bearbeiten: Aerostaten",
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
                    containerColor = CornflowerBlueDarkest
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
                "Zeppeline, Ballons, heiße Luft",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
            )

            Spacer(modifier = Modifier.height(8.dp))

            var offset by rememberSaveable { mutableIntStateOf(0) }
            var currentAerostaten by remember { mutableStateOf<Aerostaten?>(null) }

            LaunchedEffect(offset) {
                currentAerostaten = withContext(Dispatchers.IO) {
                    db.aerostatenDao().getPaged(1, offset).firstOrNull()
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
                            currentAerostaten?.let {
                                gattung = it.gattung
                                autonom = it.autonom
                                militaer = it.militaer
                                hersteller = it.hersteller
                                modell = it.modell
                                iatacode = it.iatacode
                                bauform = it.bauform
                                einsatz = it.einsatz
                                betreiber = it.betreiber
                                von = it.von
                                iatavon = it.iatavon
                                nach = it.nach
                                iatanach = it.iatanach
                                land = it.land
                                ort = it.ort
                                position = it.position
                                status = it.status
                                zustand = it.zustand
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CornflowerBlueDarkest,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                val entry = currentAerostaten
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
                GattungsEintrag.TextEintrag("Aerostat (allg.)"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Luftschiffe"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Luftschiff (allg.)"),
                GattungsEintrag.TextEintrag("Starrluftschiff"),
                GattungsEintrag.TextEintrag("Halbstarres Luftschiff"),
                GattungsEintrag.TextEintrag("Heißluft-Luftschiff"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Ballons"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Heißluftballon"),
                GattungsEintrag.TextEintrag("Gasballon"),
                GattungsEintrag.TextEintrag("Fesselballon"),
                GattungsEintrag.TextEintrag("Wetterballon"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonstige"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Sonstiges"),
            )

            var expanded by remember { mutableStateOf(false) }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = CornflowerBlueDarkest)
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
            HorizontalDivider(thickness = 2.dp, color = CornflowerBlueDarkest)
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
                                color = CornflowerBlueDarkest
                            )

                            is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                thickness = 2.dp,
                                color = CornflowerBlueDarkest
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
                    selectedColor = CornflowerBlueDarkest,
                )

                FilterTag(
                    label = "🎩 Historisch",
                    selected = historisch,
                    onClick = { historisch = !historisch },
                    selectedColor = CornflowerBlueDarkest,
                )

                FilterTag(
                    label = "📐 Prototyp",
                    selected = experimentell,
                    onClick = { experimentell = !experimentell },
                    selectedColor = CornflowerBlueDarkest,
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

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = hersteller,
                    onValueChange = {
                        hersteller = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Hersteller") },
                    modifier = Modifier.weight(2f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                CustomTextField(
                    value = modell,
                    onValueChange = {
                        modell = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Modell") },
                    modifier = Modifier.weight(2f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                CustomTextField(
                    value = iatacode,
                    onValueChange = {
                        iatacode = it.uppercase().filter { ch -> ch.isLetterOrDigit() }
                    },
                    label = { Text("Code") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val landAusKennzeichen = kennzeichen
                .trim()
                .uppercase()
                .let { clean ->
                    when {
                        // USA: N + mindestens eine Zahl
                        clean.matches(Regex("""N\d.*""")) &&
                                luftfzKzEmoji.containsKey("N") -> {
                            "N"
                        }

                        // Normale Länderkennzeichen
                        clean.contains("-") -> {
                            clean.substringBefore("-")
                                .trim()
                                .takeIf { luftfzKzEmoji.containsKey(it) }
                        }

                        else -> null
                    }
                }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = kennzeichen,
                    onValueChange = { input ->
                        kennzeichen = input.uppercase()
                            .filter { it.isLetterOrDigit() || it == '-' || it == '+' || it == '?' }
                        hasUnsavedChanges = true
                    },
                    label = { Text("Luftfahrzeugkz") },
                    trailingIcon = {
                        landAusKennzeichen?.let { land ->
                            luftfzKzEmoji[land]?.let { emoji ->
                                Text(
                                    text = emoji,
                                    fontSize = 22.sp
                                )
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                CustomTextField(
                    value = callsign,
                    onValueChange = { input ->
                        callsign = input.uppercase()
                            .filter { it.isLetterOrDigit() || it == ' ' || it == '-' || it == '+' }
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDCDE Callsign") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = fahrzeugnummer,
                    onValueChange = { input ->
                        fahrzeugnummer = input.uppercase()
                    },
                    label = { Text("Weitere Fahrzeugnr.") },
                    modifier = Modifier.weight(1f)
                )

                CustomTextField(
                    value = eigenname,
                    onValueChange = {
                        eigenname = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83D\uDD20 Eigenname") },
                    modifier = Modifier.weight(1f)
                )
            }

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

            val einsatzOptionen = listOf(
                "Touristikverkehr",
                "Forschung",
                "Überwachung",
                "Warentransport",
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
                    value = flugnummer,
                    onValueChange = { input ->
                        flugnummer =
                            input.uppercase().filter { it.isLetterOrDigit() || it == ' ' }
                        hasUnsavedChanges = true
                    },
                    label = { Text("\uD83C\uDFAB Flugnummer") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = CornflowerBlueDarkest)
            Spacer(modifier = Modifier.height(2.dp))

            // Automatische Aktualisierung bei Code-Eingabe
            LaunchedEffect(iatavon) {
                iataKz[iatavon.uppercase()]?.let { von = it }
            }
            LaunchedEffect(iatanach) {
                iataKz[iatanach.uppercase()]?.let { nach = it }
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CustomTextField(
                        value = iatavon.substringBefore('\n'),
                        onValueChange = { input ->
                            val filtered = input
                                .uppercase()
                                .filter { it.isLetter() }
                                .take(4)
                            iatavon = filtered
                            hasUnsavedChanges = true
                        },
                        label = { Text("IATA") },
                        placeholder = { Text("von") },
                        modifier = Modifier.weight(1f)
                    )
                    CustomTextField(
                        value = von,
                        onValueChange = {
                            von = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("⬆\uFE0F Flug von") },
                        modifier = Modifier.weight(3f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CustomTextField(
                        value = iatanach.substringBefore('\n'),
                        onValueChange = { input ->
                            val filtered = input
                                .uppercase()
                                .filter { it.isLetter() }
                                .take(4)
                            iatanach = filtered
                            hasUnsavedChanges = true
                        },
                        label = { Text("IATA") },
                        placeholder = { Text("nach") },
                        modifier = Modifier.weight(1f)
                    )
                    CustomTextField(
                        value = nach,
                        onValueChange = {
                            nach = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("⬇\uFE0F Flug nach") },
                        modifier = Modifier.weight(3f)
                    )
                }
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
                    label = { Text("\uD83D\uDDFA Ort/Gesichtet von") },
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
                "Startet",
                "Landet",
                "Fliegt",
                "Steht (aktiv)",
                "Steht in der Luft",
                "Im Arbeitseinsatz (Boden)",
                "Im Arbeitseinsatz (Luft)",
                "In Bereitschaft",
                "In Vorbereitung",
                "Abgestellt",
                "Ausgemustert",
                "Verunfallt",
                "Wird evakuiert",
                "Werkstattaufenthalt",
                "Wird transportiert",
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
            }, { Text("🌐 Webseite des Luftfahrzeugs") })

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
                                "Aerostaten",
                                db.aerostatenDao()
                            )

                        val item = Aerostaten(
                            id = newId,
                            gattung = gattung,
                            historisch = historisch,
                            autonom = autonom,
                            experimentell = experimentell,
                            militaer = militaer,
                            hersteller = hersteller,
                            modell = modell,
                            iatacode = iatacode,
                            kennzeichen = kennzeichen,
                            fahrzeugnummer = fahrzeugnummer,
                            eigenname = eigenname,
                            bauform = bauform,
                            fracht = fracht,
                            callsign = callsign,
                            lackierung = lackierung,
                            einsatz = einsatz,
                            betreiber = betreiber,
                            flugnummer = flugnummer,
                            iatavon = iatavon,
                            von = von,
                            iatanach = iatanach,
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
                        db.aerostatenDao().upsert(item)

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
                        defaultColor = CornflowerBlueDarkest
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