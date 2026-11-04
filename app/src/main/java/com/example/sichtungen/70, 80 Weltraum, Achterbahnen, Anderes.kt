@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.sichtungen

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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Palette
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import com.example.sichtungen.DataClass.Achterbahnen
import com.example.sichtungen.DataClass.Anderes
import com.example.sichtungen.DataClass.Weltraum
import com.example.sichtungen.ui.theme.Amber
import com.example.sichtungen.ui.theme.ColorPalettePicker
import com.example.sichtungen.ui.theme.Green
import com.example.sichtungen.ui.theme.OliveDark
import com.example.sichtungen.ui.theme.Lavender
import com.example.sichtungen.ui.theme.LavenderDark
import com.example.sichtungen.ui.theme.Spacepurple
import com.example.sichtungen.ui.theme.Violet
import com.example.sichtungen.ui.theme.White
import com.example.sichtungen.utils.BilderPicker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun WeltraumForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "space_${System.currentTimeMillis()}.jpg")
    }

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var wiederverwendbar by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var militaer by rememberSaveable { mutableStateOf(false) }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var modell by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var eigenname by rememberSaveable { mutableStateOf("") }
    var bauform by rememberSaveable { mutableStateOf("") }
    var lackierung by rememberSaveable { mutableStateOf("") }
    var antrieb by rememberSaveable { mutableStateOf("") }
    var tol by rememberSaveable { mutableStateOf("") }
    var betreiber by rememberSaveable { mutableStateOf("") }
    var einsatz by rememberSaveable { mutableStateOf("") }
    var flugnummer by rememberSaveable { mutableStateOf("") }
    var besatzung by rememberSaveable { mutableStateOf("") }
    var nutzlast by rememberSaveable { mutableStateOf("") }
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
    var eintrag by remember { mutableStateOf<Weltraum?>(null) }
    val isEdit = id != null

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.weltraumDao().getById(id) }
        }
    }

    LaunchedEffect(eintrag) {
        eintrag?.let {
            gattung = it.gattung
            autonom = it.autonom
            experimentell = it.experimentell
            wiederverwendbar = it.wiederverwendbar
            historisch = it.historisch
            militaer = it.militaer
            hersteller = it.hersteller
            modell = it.modell
            fahrzeugnummer = it.fahrzeugnummer
            eigenname = it.eigenname
            bauform = it.bauform
            lackierung = it.lackierung
            antrieb = it.antrieb
            tol = it.tol
            betreiber = it.betreiber
            flugnummer = it.flugnummer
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
                        if (id == null) "Raumfahrzeuge" else "Bearbeiten: Raumfahrzeuge",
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
                    containerColor = Spacepurple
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
                "Oberstufen, Unterstufen, Raketen",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
            )

            Spacer(modifier = Modifier.height(8.dp))

            var offset by rememberSaveable { mutableIntStateOf(0) }
            var currentWeltraum by remember { mutableStateOf<Weltraum?>(null) }

            LaunchedEffect(offset) {
                currentWeltraum = withContext(Dispatchers.IO) {
                    db.weltraumDao().getPaged(1, offset).firstOrNull()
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
                            currentWeltraum?.let {
                                gattung = it.gattung
                                autonom = it.autonom
                                militaer = it.militaer
                                hersteller = it.hersteller
                                modell = it.modell
                                bauform = it.bauform
                                antrieb = it.antrieb
                                tol = it.tol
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
                            containerColor = Spacepurple,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                val entry = currentWeltraum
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
                GattungsEintrag.TextEintrag("Raumschiff (allg.)"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Fluggeräte"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Raumgleiter"),
                GattungsEintrag.TextEintrag("Rakete"),
                GattungsEintrag.TextEintrag("Booster"),
                GattungsEintrag.TextEintrag("Suborbitales Raumfahrzeug"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonstige"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Landekapsel"),
                GattungsEintrag.TextEintrag("Sonstiges"),
            )

            var expanded by remember { mutableStateOf(false) }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = Spacepurple)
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
            HorizontalDivider(thickness = 2.dp, color = Spacepurple)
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
                                color = Spacepurple
                            )

                            is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                thickness = 2.dp,
                                color = Spacepurple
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
                    selectedColor = Spacepurple,
                )

                FilterTag(
                    label = "🎩 Historisch",
                    selected = historisch,
                    onClick = { historisch = !historisch },
                    selectedColor = Spacepurple,
                )

                FilterTag(
                    label = "📐 Prototyp",
                    selected = experimentell,
                    onClick = { experimentell = !experimentell },
                    selectedColor = Spacepurple,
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
                    label = "♻\uFE0F Wiederverwendbar",
                    selected = wiederverwendbar,
                    onClick = { wiederverwendbar = !wiederverwendbar },
                    selectedColor = Spacepurple,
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

            Spacer(modifier = Modifier.height(4.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomTextField(
                    value = einsatz,
                    onValueChange = {
                        einsatz = it
                        hasUnsavedChanges = true
                    },
                    label = {
                        Text("Mission/Einsatzzweck")
                    },
                    modifier = Modifier.weight(2f)
                )

                CustomTextField(
                    value = besatzung,
                    onValueChange = { input ->
                        besatzung = input
                            .filter { it.isDigit() || it == '-' || it == '+' }
                            .take(7)
                        hasUnsavedChanges = true
                    },
                    label = { Text("Besatzung") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            CustomTextField(nutzlast, {
                nutzlast = it
                hasUnsavedChanges = true
            }, { Text("Nutzlast") })
            Spacer(modifier = Modifier.height(8.dp))
            CustomTextField(lackierung, {
                lackierung = it
                hasUnsavedChanges = true
            }, { Text("💅 Lackierung") })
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
                    label = {
                        Text("Betreiber")
                    },
                    modifier = Modifier.weight(1f)
                )

                CustomTextField(
                    value = flugnummer,
                    onValueChange = { input ->
                        flugnummer = input.uppercase()
                            .filter { it.isLetterOrDigit() || it == ' ' }
                        hasUnsavedChanges = true
                    },
                    label = { Text("Flugnummer") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = Spacepurple)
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
                    label = { Text("Flug von") },
                    modifier = Modifier.weight(1f)
                )
                CustomTextField(
                    value = nach,
                    onValueChange = {
                        nach = it
                        hasUnsavedChanges = true
                    },
                    label = { Text("Flug nach") },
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
                "Wird betankt",
                "Im Orbit",
                "Im Arbeitseinsatz (Boden)",
                "Im Arbeitseinsatz (Weltraum)",
                "In Vorbereitung",
                "Wird gewaschen/gereinigt",
                "Abgestellt",
                "Ausgemustert",
                "Verunfallt",
                "Wird evakuiert",
                "Werkstattaufenthalt",
                "Gesunken",
                "Wird transportiert",
                "Sonstiges",
                "Unbekannt"
            )

            val zustandOptionen = listOf(
                "Neuwertig",
                "Normale Nutzung",
                "Beschädigt, flugfähig",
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
                        value = quelle,
                        onValueChange = {
                            quelle = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("👁 Quellenangabe") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    CustomTextField(
                        link,
                        {
                            link = it
                            hasUnsavedChanges = true
                        },
                        { Text("🌐 Webseite des Raumfahrzeugs") })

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
                                "Raumfahrzeuge", db.weltraumDao()
                            )

                        val item = Weltraum(
                            id = newId,
                            gattung = gattung,
                            autonom = autonom,
                            historisch = historisch,
                            militaer = militaer,
                            wiederverwendbar = wiederverwendbar,
                            experimentell = experimentell,
                            hersteller = hersteller,
                            modell = modell,
                            fahrzeugnummer = fahrzeugnummer,
                            eigenname = eigenname,
                            bauform = bauform,
                            lackierung = lackierung,
                            betreiber = betreiber,
                            antrieb = antrieb,
                            tol = tol,
                            einsatz = einsatz,
                            flugnummer = flugnummer,
                            besatzung = besatzung,
                            nutzlast = nutzlast,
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
                            favorit = favorit,
                            mitgefahren = mitgefahren,
                            datetime = datetime,
                            bild = bild
                        )
                        db.weltraumDao().upsert(item)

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
                        defaultColor = Spacepurple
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
fun AchterbahnenForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "div_${System.currentTimeMillis()}.jpg")
    }

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var indoor by rememberSaveable { mutableStateOf(false) }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var modell by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var eigenname by rememberSaveable { mutableStateOf("") }
    var vin by rememberSaveable { mutableStateOf("") }
    var lackierung by rememberSaveable { mutableStateOf("") }
    var bauform by rememberSaveable { mutableStateOf("") }
    var antrieb by rememberSaveable { mutableStateOf("") }
    var betreiber by rememberSaveable { mutableStateOf("") }
    var einsatz by rememberSaveable { mutableStateOf("") }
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
    var vermerk by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf("#") }
    var quelle by rememberSaveable { mutableStateOf("") }
    var exbetreiber by rememberSaveable { mutableStateOf("") }
    var unfertig by rememberSaveable { mutableStateOf(false) }
    var fremdeintrag by rememberSaveable { mutableStateOf(false) }
    var link by rememberSaveable { mutableStateOf("") }
    var datetime by rememberSaveable { mutableStateOf(getCurrentDateTime()) }
    var mitgefahren by rememberSaveable { mutableStateOf(true) }
    var sitzplatz by rememberSaveable { mutableStateOf("") }
    var ohr by rememberSaveable { mutableStateOf(false) }
    var favorit by rememberSaveable { mutableStateOf(false) }

    var hasUnsavedChanges by rememberSaveable { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var eintrag by remember { mutableStateOf<Achterbahnen?>(null) }
    val isEdit = id != null

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.achterbahnenDao().getById(id) }
        }
    }

    LaunchedEffect(eintrag) {
        eintrag?.let {
            gattung = it.gattung
            autonom = it.autonom
            experimentell = it.experimentell
            historisch = it.historisch
            indoor = it.indoor
            hersteller = it.hersteller
            modell = it.modell
            fahrzeugnummer = it.fahrzeugnummer
            eigenname = it.eigenname
            vin = it.vin
            lackierung = it.lackierung
            bauform = it.bauform
            antrieb = it.antrieb
            betreiber = it.betreiber
            land = it.land
            ort = it.ort
            position = it.position
            status = it.status
            zustand = it.zustand
            link = it.link
            vermerk = it.vermerk
            tags = it.tags
            quelle = it.quelle
            exbetreiber = it.exbetreiber
            unfertig = it.unfertig
            fremdeintrag = it.fremdeintrag
            datetime = it.datetime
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
                        if (id == null) "Achterbahnen" else "Bearbeiten: Achterbahnen",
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
                    containerColor = Lavender,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            Text(
                "Lifthill, Loopings, Wildwasser",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
            )

            Spacer(modifier = Modifier.height(8.dp))

            var offset by rememberSaveable { mutableIntStateOf(0) }
            var currentAchterbahnen by remember { mutableStateOf<Achterbahnen?>(null) }

            LaunchedEffect(offset) {
                currentAchterbahnen = withContext(Dispatchers.IO) {
                    db.achterbahnenDao().getPaged(1, offset).firstOrNull()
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
                            currentAchterbahnen?.let {
                                gattung = it.gattung
                                autonom = it.autonom
                                indoor = it.indoor
                                hersteller = it.hersteller
                                modell = it.modell
                                bauform = it.bauform
                                antrieb = it.antrieb
                                betreiber = it.betreiber
                                land = it.land
                                ort = it.ort
                                position = it.position
                                status = it.status
                                zustand = it.zustand
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Lavender,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                val entry = currentAchterbahnen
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
            HorizontalDivider(thickness = 2.dp, color = Lavender)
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
            HorizontalDivider(thickness = 2.dp, color = Lavender)
            Spacer(modifier = Modifier.height(8.dp))

            val gattungen = listOf(
                GattungsEintrag.TextEintrag("Fahrgeschäft (allg.)"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Achterbahnen"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Achterbahn"),
                GattungsEintrag.TextEintrag("Wasserachterbahn"),
                GattungsEintrag.TextEintrag("Bobbahn"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Andere Fahrgeschäfte"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Wildwasserbahn"),
                GattungsEintrag.TextEintrag("Top Spin"),
                GattungsEintrag.TextEintrag("Schiffsschaukel"),
                GattungsEintrag.TextEintrag("Rundumschaukel"),
                GattungsEintrag.TextEintrag("Freifallturm"),
                GattungsEintrag.TextEintrag("Gyro-Tower"),
                GattungsEintrag.TextEintrag("Riesenrad"),
                GattungsEintrag.TextEintrag("Karussell"),
                GattungsEintrag.TextEintrag("Autoscooter"),

                GattungsEintrag.DividerEintrag,
                GattungsEintrag.HeaderEintrag("Sonstige"),
                GattungsEintrag.DividerEintrag,
                GattungsEintrag.TextEintrag("Achterbahn-Wagen (solo)"),
                GattungsEintrag.TextEintrag("Sonstiges")
            )
            var expanded by remember { mutableStateOf(false) }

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
                                color = Lavender
                            )

                            is GattungsEintrag.DividerEintrag -> HorizontalDivider(
                                thickness = 2.dp,
                                color = Lavender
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
                    label = "Indoor",
                    selected = indoor,
                    onClick = { indoor = !indoor },
                    selectedColor = Lavender,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = hersteller,
                    onValueChange = { hersteller = it },
                    label = { Text("Hersteller") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = modell,
                    onValueChange = { modell = it },
                    label = { Text("Modell") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(eigenname,
                { eigenname = it },
                { Text("\uD83D\uDD20 Eigenname") })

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
                    label = { Text("💅 Lackierung/Thema") },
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
            HorizontalDivider(thickness = 2.dp, color = Lavender)
            Spacer(modifier = Modifier.height(2.dp))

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
                    label = "\uD83D\uDCCD Park/Veranstaltung",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            val statusOptionen = listOf(
                "Fährt",
                "Steht (aktiv)",
                "Fahrgastwechsel",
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
                    }, { Text("🌐 Webseite der Achterbahn") })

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
                                "Achterbahnen", db.achterbahnenDao()
                            )

                        val item = Achterbahnen(
                            id = newId,
                            gattung = gattung,
                            historisch = historisch,
                            autonom = autonom,
                            experimentell = experimentell,
                            indoor = indoor,
                            hersteller = hersteller,
                            modell = modell,
                            fahrzeugnummer = fahrzeugnummer,
                            eigenname = eigenname,
                            vin = vin,
                            lackierung = lackierung,
                            bauform = bauform,
                            antrieb = antrieb,
                            betreiber = betreiber,
                            einsatz = einsatz,
                            land = land,
                            ort = ort,
                            position = position,
                            status = status,
                            zustand = zustand,
                            link = link,
                            vermerk = vermerk,
                            tags = tagList.joinToString(" ") { "#$it" },
                            quelle = quelle,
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

                        db.achterbahnenDao().upsert(item)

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
                        defaultColor = Lavender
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
fun AnderesForm(navController: NavController, db: AppDatabase, id: Long?) {
    val context = LocalContext.current

    val gpsIconAnzeigen = rememberSaveable { mutableStateOf<Boolean>(loadGpsIcon(context)) }

    val authority = "${context.packageName}.provider"

    val file = remember {
        val dir = File(context.filesDir, "Flottenkiek")
        if (!dir.exists()) dir.mkdirs()

        File(dir, "div_${System.currentTimeMillis()}.jpg")
    }

    val uri = FileProvider.getUriForFile(context, authority, file)

    var gattung by rememberSaveable { mutableStateOf("") }
    var historisch by rememberSaveable { mutableStateOf(false) }
    var autonom by rememberSaveable { mutableStateOf(false) }
    var experimentell by rememberSaveable { mutableStateOf(false) }
    var militaer by rememberSaveable { mutableStateOf(false) }
    var hersteller by rememberSaveable { mutableStateOf("") }
    var modell by rememberSaveable { mutableStateOf("") }
    var rechtslenker by rememberSaveable { mutableStateOf(false) }
    var landkfz by rememberSaveable { mutableStateOf("") }
    var fahrzeugnummer by rememberSaveable { mutableStateOf("") }
    var kfz by rememberSaveable { mutableStateOf("") }
    var eigenname by rememberSaveable { mutableStateOf("") }
    var vin by rememberSaveable { mutableStateOf("") }
    var kilometerstand by rememberSaveable { mutableStateOf("") }
    var seriennummer by rememberSaveable { mutableStateOf("") }
    var lackierung by rememberSaveable { mutableStateOf("") }
    var antrieb by rememberSaveable { mutableStateOf("") }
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
    var eintrag by remember { mutableStateOf<Anderes?>(null) }
    val isEdit = id != null

    val weitereFelderImmer = loadWeitereFelderImmer(context)

    var weitereFelder by rememberSaveable {
        mutableStateOf(weitereFelderImmer)
    }
    var tagList by rememberSaveable { mutableStateOf(listOf<String>()) }

    LaunchedEffect(id) {
        if (id != null) {
            eintrag = withContext(Dispatchers.IO) { db.anderesDao().getById(id) }
        }
    }

    LaunchedEffect(eintrag) {
        eintrag?.let {
            gattung = it.gattung
            autonom = it.autonom
            experimentell = it.experimentell
            militaer = it.militaer
            historisch = it.historisch
            hersteller = it.hersteller
            modell = it.modell
            rechtslenker = it.rechtslenker
            landkfz = it.landkfz
            fahrzeugnummer = it.fahrzeugnummer
            kfz = it.kfz
            eigenname = it.eigenname
            vin = it.vin
            kilometerstand = it.kilometerstand
            seriennummer = it.seriennummer
            lackierung = it.lackierung
            antrieb = it.antrieb
            betreiber = it.betreiber
            von = it.von
            nach = it.nach
            land = it.land
            ort = it.ort
            position = it.position
            status = it.status
            zustand = it.zustand
            link = it.link
            vermerk = it.vermerk
            tags = it.tags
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
                        if (id == null) "Anderes" else "Bearbeiten: Anderes",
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
                    containerColor = LavenderDark,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            Text(
                "Segways, Hyperloops, Raumstationen",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic)
            )

            Spacer(modifier = Modifier.height(8.dp))

            var offset by rememberSaveable { mutableIntStateOf(0) }
            var currentAnderes by remember { mutableStateOf<Anderes?>(null) }

            LaunchedEffect(offset) {
                currentAnderes = withContext(Dispatchers.IO) {
                    db.anderesDao().getPaged(1, offset).firstOrNull()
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
                            currentAnderes?.let {
                                gattung = it.gattung
                                autonom = it.autonom
                                militaer = it.militaer
                                hersteller = it.hersteller
                                modell = it.modell
                                rechtslenker = it.rechtslenker
                                landkfz = it.landkfz
                                antrieb = it.antrieb
                                betreiber = it.betreiber
                                land = it.land
                                ort = it.ort
                                position = it.position
                                status = it.status
                                zustand = it.zustand
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LavenderDark,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = buildString {
                                val entry = currentAnderes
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
                                    if (!entry.ort.isNullOrBlank() || !entry.position.isNullOrBlank() || !entry.status.isNullOrBlank()) {
                                        append(", ")
                                        when {
                                            !entry.ort.isNullOrBlank() -> append(entry.ort)
                                            !entry.position.isNullOrBlank() -> append(entry.position)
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
            HorizontalDivider(thickness = 2.dp, color = LavenderDark)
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
            HorizontalDivider(thickness = 2.dp, color = LavenderDark)
            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(gattung, {
                gattung = it
                hasUnsavedChanges = true
            }, { Text("Gattung") })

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
                    selectedColor = LavenderDark,
                )

                FilterTag(
                    label = "🎩 Historisch",
                    selected = historisch,
                    onClick = { historisch = !historisch },
                    selectedColor = LavenderDark,
                )

                FilterTag(
                    label = "📐 Prototyp",
                    selected = experimentell,
                    onClick = { experimentell = !experimentell },
                    selectedColor = LavenderDark,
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
                    selectedColor = LavenderDark,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                CustomTextField(
                    value = hersteller,
                    onValueChange = { hersteller = it },
                    label = { Text("Hersteller") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CustomTextField(
                    value = modell,
                    onValueChange = { modell = it },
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
                betreiber,
                {
                    betreiber = it
                    hasUnsavedChanges = true
                },
                { Text("Betreiber/Privat") })

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 2.dp, color = LavenderDark)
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
                "Fliegt",
                "Steht (aktiv)",
                "Wird geladen/getankt",
                "Im Arbeitseinsatz",
                "In Bereitschaft",
                "Inaktiv",
                "Wird gewaschen/gereinigt",
                "Abgestellt",
                "Ausgemustert",
                "Verunfallt",
                "Wird evakuiert",
                "Werkstattaufenthalt",
                "Gesunken",
                "Wird transportiert",
                "Sonstiges",
                "Unbekannt"
            )

            val zustandOptionen = listOf(
                "Neuwertig",
                "Normale Nutzung",
                "Beschädigt, fahrfähig",
                "Beschädigt, flugfähig",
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

                    val allowedVinChars = "0123456789ABCDEFGHJKLMNPRSTUVWXYZ"
                    val vinRegex = Regex("^[A-HJ-NPR-Z0-9]{17}$", RegexOption.IGNORE_CASE)
                    val vinError = vin.isNotEmpty() && !vinRegex.matches(vin)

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
                            value = seriennummer,
                            onValueChange = {
                                seriennummer = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("Seriennummer") },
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
                        value = kilometerstand,
                        onValueChange = {
                            kilometerstand = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("Fahrleistung") },
                        placeholder = { Text("km/mi/h/...") },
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
                                "Anderes", db.anderesDao()
                            )

                        val item = Anderes(
                            id = newId,
                            gattung = gattung,
                            historisch = historisch,
                            autonom = autonom,
                            experimentell = experimentell,
                            militaer = militaer,
                            hersteller = hersteller,
                            modell = modell,
                            rechtslenker = rechtslenker,
                            landkfz = landkfz,
                            fahrzeugnummer = fahrzeugnummer,
                            kfz = kfz,
                            eigenname = eigenname,
                            vin = vin,
                            kilometerstand = kilometerstand,
                            seriennummer = seriennummer,
                            lackierung = lackierung,
                            antrieb = antrieb,
                            betreiber = betreiber,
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

                        db.anderesDao().upsert(item)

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
                        defaultColor = LavenderDark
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