package com.example.sichtungen

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import com.example.sichtungen.ui.theme.Gold
import com.example.sichtungen.ui.theme.GoldButton
import com.example.sichtungen.ui.theme.Green
import com.example.sichtungen.ui.theme.Violet
import com.example.sichtungen.utils.DatabaseBackupHelper
import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import com.jakewharton.processphoenix.ProcessPhoenix
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

fun saveGpsIcon(context: Context, sichtbar: Boolean) {
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    prefs.edit { putBoolean("gps_icon", sichtbar) }
}

fun loadGpsIcon(context: Context): Boolean {
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    return prefs.getBoolean("gps_icon", false)
}

private const val PREFS = "settings"
private const val KEY_WEITERE_FELDER_IMMER = "weitere_felder_immer"

fun loadWeitereFelderImmer(context: Context): Boolean =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getBoolean(KEY_WEITERE_FELDER_IMMER, false)

fun saveWeitereFelderImmer(context: Context, value: Boolean) {
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit {
            putBoolean(KEY_WEITERE_FELDER_IMMER, value)
        }
}

fun saveEintraegeGruppieren(context: Context, wert: Boolean) {
    context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        .edit()
        .putBoolean("eintraege_gruppieren", wert)
        .apply()
}

fun loadEintraegeGruppieren(context: Context): Boolean {
    return context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        .getBoolean("eintraege_gruppieren", true)
}

fun saveOhneFremd(context: Context, wert: Boolean) {
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    prefs.edit { putBoolean("ohne_fremd", wert) }
}

fun loadOhneFremd(context: Context): Boolean {
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    return prefs.getBoolean(
        "ohne_fremd",
        false
    ) // default: false -> Fremdeinträge sichtbar
}

@Composable
fun PasswortDialog(
    viewModel: PasswortViewModel, onPass: () -> Unit, onDismiss: () -> Unit
) {
    var eingabePasswort by remember { mutableStateOf("") }
    var fehler by remember { mutableStateOf("") }

    fun pruefePasswort() {
        if (eingabePasswort == viewModel.gespeichertesPasswort) {
            onPass()
            onDismiss()
        } else {
            fehler = "Falsches Passwort"
        }
    }

    AlertDialog(onDismissRequest = onDismiss, title = { Text("Passwort eingeben") }, text = {
        Column {
            OutlinedTextField(
                value = eingabePasswort,
                onValueChange = { eingabePasswort = it },
                visualTransformation = PasswordVisualTransformation(),
                label = { Text("Passwort") },
                singleLine = true,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password, imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { pruefePasswort() })
            )
            if (fehler.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(fehler, color = Violet)
            }
        }
    }, confirmButton = {
        TextButton(onClick = { pruefePasswort() }) {
            Text("OK", color = Color.Black)
        }
    }, dismissButton = {
        TextButton(onClick = onDismiss) {
            Text("Abbrechen", color = Color.Black)
        }
    })
}

enum class ImportMode {
    REPLACE,
    MERGE
}

suspend fun getEintragAnzahl(context: Context): Int {
    val db = AppDatabase.getInstance(context)
    return db.luftverkehrDao().count() +
            db.luftcargoDao().count() +
            db.luftarbeitDao().count() +
            db.drehflueglerDao().count() +
            db.schiffeDao().count() +
            db.frachtschiffeDao().count() +
            db.arbeitsschiffeDao().count() +
            db.ubooteDao().count() +
            db.eisenbahnDao().count() +
            db.gueterzuegeDao().count() +
            db.arbeitszuegeDao().count() +
            db.stadtverkehrDao().count() +
            db.busseDao().count() +
            db.strasseDao().count() +
            db.motorradDao().count() +
            db.bikesDao().count() +
            db.lkwDao().count() +
            db.anderesDao().count() +
            db.spezialistenDao().count() +
            db.blaulichtDao().count() +
            db.panzerDao().count() +
            db.weltraumDao().count()
}

fun deleteDatabase(context: Context) {
    context.deleteDatabase("sichtungen-db")
}

suspend fun getKategorieDaten(kategorie: String, db: AppDatabase): List<Any> {
    return when (kategorie) {
        "Passagierflüge" -> db.luftverkehrDao().getAll()
        "Frachtflüge" -> db.luftcargoDao().getAll()
        "Arbeitsflüge" -> db.luftarbeitDao().getAll()
        "Drehflügler" -> db.drehflueglerDao().getAll()
        "Aerostaten" -> db.aerostatenDao().getAll()
        "Passagierschiffe" -> db.schiffeDao().getAll()
        "Frachtschiffe" -> db.frachtschiffeDao().getAll()
        "Arbeitsschiffe" -> db.arbeitsschiffeDao().getAll()
        "Trägerschiffe" -> db.traegerschiffeDao().getAll()
        "U-Boote" -> db.ubooteDao().getAll()
        "Passagierzüge" -> db.eisenbahnDao().getAll()
        "Güterzüge" -> db.gueterzuegeDao().getAll()
        "Arbeitszüge" -> db.arbeitszuegeDao().getAll()
        "Städtischer SPNV" -> db.stadtverkehrDao().getAll()
        "Busse" -> db.busseDao().getAll()
        "Kleintransporter" -> db.kleintransporterDao().getAll()
        "Autos" -> db.strasseDao().getAll()
        "Motorräder" -> db.motorradDao().getAll()
        "Fahrräder" -> db.bikesDao().getAll()
        "Lastkraftwagen" -> db.lkwDao().getAll()
        "Spezialisten" -> db.spezialistenDao().getAll()
        "Blaulicht" -> db.blaulichtDao().getAll()
        "Panzer" -> db.panzerDao().getAll()
        "Raumfahrzeuge" -> db.weltraumDao().getAll()
        "Achterbahnen" -> db.achterbahnenDao().getAll()
        "Anderes" -> db.anderesDao().getAll()
        else -> emptyList()
    }
}

suspend fun exportAllData(db: AppDatabase): Map<String, List<Any>> {
    return mapOf(
        "Passagierflüge" to db.luftverkehrDao().getAll(),
        "Frachtflüge" to db.luftcargoDao().getAll(),
        "Arbeitsflüge" to db.luftarbeitDao().getAll(),
        "Drehflügler" to db.drehflueglerDao().getAll(),
        "Aerostaten" to db.aerostatenDao().getAll(),
        "Passagierschiffe" to db.schiffeDao().getAll(),
        "Frachtschiffe" to db.frachtschiffeDao().getAll(),
        "Arbeitsschiffe" to db.arbeitsschiffeDao().getAll(),
        "Trägerschiffe" to db.traegerschiffeDao().getAll(),
        "U-Boote" to db.ubooteDao().getAll(),
        "Passagierzüge" to db.eisenbahnDao().getAll(),
        "Güterzüge" to db.gueterzuegeDao().getAll(),
        "Arbeitszüge" to db.arbeitszuegeDao().getAll(),
        "Städtischer SPNV" to db.stadtverkehrDao().getAll(),
        "Busse" to db.busseDao().getAll(),
        "Kleintransporter" to db.kleintransporterDao().getAll(),
        "Autos" to db.strasseDao().getAll(),
        "Motorräder" to db.motorradDao().getAll(),
        "Fahrräder" to db.bikesDao().getAll(),
        "Lastkraftwagen" to db.lkwDao().getAll(),
        "Spezialisten" to db.spezialistenDao().getAll(),
        "Blaulicht" to db.blaulichtDao().getAll(),
        "Panzer" to db.panzerDao().getAll(),
        "Raumfahrzeuge" to db.weltraumDao().getAll(),
        "Achterbahnen" to db.achterbahnenDao().getAll(),
        "Anderes" to db.anderesDao().getAll()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EinstellungenScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var shouldRestart by remember { mutableStateOf(false) }

    val initialVisibilityMap = remember { mutableStateOf<Map<String, Boolean>?>(null) }
    var importMode by rememberSaveable { mutableStateOf(ImportMode.REPLACE) }

    var exportKategorie by remember { mutableStateOf<String?>(null) }
    var exportNurFavoriten by remember { mutableStateOf(false) }
    var exportNurMitgefahren by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        initialVisibilityMap.value = loadCategoryVisibility(context)
    }

    fun showToast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    val dbExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream"),
        onResult = { uri ->
            uri?.let {
                scope.launch {
                    val success = exportDatabaseToUri(context, it)
                    showToast(if (success) "Datenbank-Export erfolgreich" else "Datenbank-Export fehlgeschlagen")
                }
            }
        })

    val db = remember { AppDatabase.getInstance(context) }
    val jsonExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let {
            scope.launch {

                val daten = if (exportKategorie != null) {
                    getKategorieDaten(exportKategorie!!, db)
                } else {
                    exportAllData(db)
                }

                val gefilterteDaten = when (daten) {

                    is List<*> -> {
                        daten.filter { eintrag ->
                            val favorit = try {
                                eintrag?.javaClass
                                    ?.getDeclaredField("favorit")
                                    ?.apply { isAccessible = true }
                                    ?.getBoolean(eintrag) ?: false
                            } catch (_: Exception) {
                                false
                            }

                            val mitgefahren = try {
                                eintrag?.javaClass
                                    ?.getDeclaredField("mitgefahren")
                                    ?.apply { isAccessible = true }
                                    ?.getBoolean(eintrag) ?: false
                            } catch (_: Exception) {
                                false
                            }

                            (!exportNurFavoriten || favorit) &&
                                    (!exportNurMitgefahren || mitgefahren)
                        }
                    }

                    is Map<*, *> -> {
                        daten.mapValues { (_, liste) ->
                            (liste as List<*>).filter { eintrag ->
                                val favorit = try {
                                    eintrag?.javaClass
                                        ?.getDeclaredField("favorit")
                                        ?.apply { isAccessible = true }
                                        ?.getBoolean(eintrag) ?: false
                                } catch (_: Exception) {
                                    false
                                }

                                val mitgefahren = try {
                                    eintrag?.javaClass
                                        ?.getDeclaredField("mitgefahren")
                                        ?.apply { isAccessible = true }
                                        ?.getBoolean(eintrag) ?: false
                                } catch (_: Exception) {
                                    false
                                }

                                (!exportNurFavoriten || favorit) &&
                                        (!exportNurMitgefahren || mitgefahren)
                            }
                        }
                    }

                    else -> daten
                }

                val json = Gson().toJson(gefilterteDaten)

                context.contentResolver.openOutputStream(uri)?.use { output ->
                    output.write(json.toByteArray(Charsets.UTF_8))
                }

                exportKategorie = null
                exportNurFavoriten = false
                exportNurMitgefahren = false
            }
        }
    }

    val jsonImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            uri?.let {
                scope.launch {
                    DatabaseBackupHelper.importFromUri(
                        context = context,
                        uri = it,
                        importMode = importMode
                    ) { result ->
                        when (result) {
                            is DatabaseBackupHelper.ImportResult.FullImport -> {
                                showToast("JSON-Import erfolgreich – App wird neu gestartet.")
                                shouldRestart = true
                            }

                            is DatabaseBackupHelper.ImportResult.PartialImport -> {
                                showToast("JSON-Import teilweise erfolgreich")
                                shouldRestart = true
                            }

                            is DatabaseBackupHelper.ImportResult.NothingImported -> {
                                showToast("Nichts importiert")
                            }

                            is DatabaseBackupHelper.ImportResult.Error -> {
                                showToast("Import fehlgeschlagen: ${result.message}")
                            }
                        }
                    }
                }
            }
        }
    )

    val notizenExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"), onResult = { uri ->
            uri?.let {
                try {
                    val file = File(context.filesDir, "flottenkiek_notizen.json")
                    val json = file.readText()
                    context.contentResolver.openOutputStream(it)?.use { stream ->
                        stream.write(json.toByteArray())
                        showToast("Notizen exportiert")
                    }
                } catch (e: Exception) {
                    showToast("Export fehlgeschlagen: ${e.message}")
                }
            }
        })

    val notizenImportLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let {
                val input = context.contentResolver.openInputStream(it)?.bufferedReader()
                    ?.use { r -> r.readText() }
                if (!input.isNullOrBlank()) {
                    val type = object : TypeToken<List<Notiz>>() {}.type
                    val importierte = Gson().fromJson<List<Notiz>>(input, type)

                    // existierende laden und zusammenführen
                    val aktuelle =
                        NotizRepository.ladeFuerKategorie(context, "") // oder ladeAlle(context)
                    val zusammen = (aktuelle + importierte)
                        .distinctBy { it.id } // Duplikate vermeiden

                    NotizRepository.speichereAlle(context, zusammen)
                    Toast.makeText(context, "Notizen importiert", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Fehler beim Lesen der Datei", Toast.LENGTH_SHORT)
                        .show()
                }
            }
        }

    if (shouldRestart) {
        LaunchedEffect(Unit) {
            delay(1500)
            ProcessPhoenix.triggerRebirth(context)
        }
    }

    val viewModel = remember { PasswortViewModel(context) }

    var languageExpanded by rememberSaveable { mutableStateOf(false) }
    var selectedLanguage by rememberSaveable { mutableStateOf("🇩🇪 Deutsch") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.settings), color = Color.White)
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
                actions = {

                    Box {
                        TextButton(
                            onClick = { languageExpanded = true }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = selectedLanguage,
                                    color = Color.White
                                )

                                Icon(
                                    imageVector = if (languageExpanded)
                                        Icons.Default.ExpandLess
                                    else
                                        Icons.Default.ExpandMore,
                                    contentDescription = "Sprache auswählen",
                                    tint = Color.White
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = languageExpanded,
                            onDismissRequest = { languageExpanded = false }
                        ) {

                            DropdownMenuItem(
                                text = { Text("🇩🇪 Deutsch") },
                                onClick = {
                                    selectedLanguage = "🇩🇪 Deutsch"

                                    AppCompatDelegate.setApplicationLocales(
                                        LocaleListCompat.forLanguageTags("de")
                                    )

                                    languageExpanded = false
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("🇬🇧 English (ohne Funktion)") },
                                onClick = {
                                    selectedLanguage = "🇬🇧 English (ohne Funktion)"

                                    AppCompatDelegate.setApplicationLocales(
                                        LocaleListCompat.forLanguageTags("en")
                                    )

                                    languageExpanded = false
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("🇯🇵 日本語 (ohne Funktion)") },
                                onClick = {
                                    selectedLanguage = "🇯🇵 日本語 (ohne Funktion)"

                                    AppCompatDelegate.setApplicationLocales(
                                        LocaleListCompat.forLanguageTags("ja")
                                    )

                                    languageExpanded = false
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Gold
                )
            )
        }) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {

// Sichtbare Kategorien (oben)
// Sichtbare Kategorien einklappbar
            var expanded by rememberSaveable { mutableStateOf(false) }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2F2F2F), RoundedCornerShape(8.dp))
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = !expanded } // ganze Reihe klickbar
                        .padding(vertical = 4.dp)
                ) {
                    Text(
                        "Kategorien Startseite",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Einklappen" else "Aufklappen",
                        tint = Color.White
                    )
                }

                AnimatedVisibility(visible = expanded) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        initialVisibilityMap.value?.let { visibilityMap ->
                            Kategorien.alle.chunked(2).forEach { rowItems ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    rowItems.forEach { category ->
                                        val isVisible = visibilityMap[category] ?: true
                                        var checked by remember { mutableStateOf(isVisible) }
                                        val bgColor = buttonFarben[category] ?: Color.Gray

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .background(
                                                    if (checked) bgColor.copy(alpha = 1f) else Color.DarkGray,
                                                    RoundedCornerShape(50.dp)
                                                )
                                                .clickable {
                                                    checked = !checked
                                                    scope.launch {
                                                        saveCategoryVisibility(
                                                            context,
                                                            category,
                                                            checked
                                                        )
                                                    }
                                                }
                                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Checkbox(
                                                    checked = checked,
                                                    onCheckedChange = { newChecked ->
                                                        checked = newChecked
                                                        scope.launch {
                                                            saveCategoryVisibility(
                                                                context,
                                                                category,
                                                                newChecked
                                                            )
                                                        }
                                                    },
                                                    colors = CheckboxDefaults.colors(
                                                        checkedColor = bgColor,
                                                        uncheckedColor = Color.Gray
                                                    )
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = category,
                                                    color = if (checked) Color.Black else Color.LightGray,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }
                                    }

                                    if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            // --- Abschnitt: Einstellungen Kategorien ---

            val context = LocalContext.current

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2F2F2F), RoundedCornerShape(8.dp))
                    .padding(16.dp)
            ) {
                Text(
                    "Einstellungen Kategorien",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )

                Spacer(Modifier.height(12.dp))

                val context = LocalContext.current
                var gpsIconAnzeigen by rememberSaveable { mutableStateOf(loadGpsIcon(context)) }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = gpsIconAnzeigen,
                        onCheckedChange = {
                            gpsIconAnzeigen = it
                            saveGpsIcon(context, it)
                        },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color.White,
                            uncheckedColor = Color.Gray,
                            disabledCheckedColor = Color.Gray,
                            disabledUncheckedColor = Color.DarkGray
                        )
                    )
                    Text(
                        text = "Standort-Icon in Formularen anzeigen",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                var weitereFelderImmer by rememberSaveable {
                    mutableStateOf(loadWeitereFelderImmer(context))
                }

                var standardLand by rememberSaveable {
                    mutableStateOf(
                        context.getSharedPreferences(
                            "Einstellungen",
                            Context.MODE_PRIVATE
                        ).getString("standard_land", "") ?: ""
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = weitereFelderImmer,
                        onCheckedChange = {
                            weitereFelderImmer = it
                            saveWeitereFelderImmer(context, it)
                        },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color.White,
                            uncheckedColor = Color.Gray,
                            disabledCheckedColor = Color.Gray,
                            disabledUncheckedColor = Color.DarkGray
                        )
                    )
                    Text(
                        text = "Eingeklappte Felder immer anzeigen",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                CustomTextField(
                    value = standardLand,
                    onValueChange = {
                        standardLand = it
                        context.getSharedPreferences(
                            "Einstellungen",
                            Context.MODE_PRIVATE
                        ).edit {
                            putString("standard_land", it)
                        }
                    },
                    label = { Text("Land vordefinieren") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            var startseiteAufruf by remember { mutableStateOf(loadStartseiteAufruf(context)) }
            var ohneFremd by rememberSaveable { mutableStateOf(loadOhneFremd(context)) }
            var eintraegeGruppieren by rememberSaveable {
                mutableStateOf(loadEintraegeGruppieren(context))
            }
            var ohneNotizen by rememberSaveable { mutableStateOf(false) }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2F2F2F), RoundedCornerShape(8.dp))
                    .padding(16.dp)
            ) {
                Text(
                    "Einstellungen Datenbank",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    "Startseite",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
                Spacer(Modifier.height(6.dp))

                SingleChoiceSegmentedButtonRow {
                    SegmentedButton(
                        selected = startseiteAufruf,
                        onClick = {
                            startseiteAufruf = true
                            saveStartseiteAufruf(context, true)
                        },
                        shape = RoundedCornerShape(
                            topStart = 50.dp,
                            bottomStart = 50.dp,
                            topEnd = 0.dp,
                            bottomEnd = 0.dp
                        ),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = Gold,
                            inactiveContainerColor = GoldButton,
                            activeContentColor = Color.White,
                            inactiveContentColor = Color.White
                        )
                    ) {
                        Text(
                            "Einträge",
                            color = if (startseiteAufruf) Color.White else Color.DarkGray
                        )
                    }

                    SegmentedButton(
                        selected = !startseiteAufruf,
                        onClick = {
                            startseiteAufruf = false
                            saveStartseiteAufruf(context, false)
                        },
                        shape = RoundedCornerShape(
                            topStart = 0.dp,
                            bottomStart = 0.dp,
                            topEnd = 50.dp,
                            bottomEnd = 50.dp
                        ),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = Gold,
                            inactiveContainerColor = GoldButton,
                            activeContentColor = Color.White,
                            inactiveContentColor = Color.White
                        )
                    ) {
                        Text(
                            "Fahrzeuge",
                            color = if (!startseiteAufruf) Color.White else Color.DarkGray
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = eintraegeGruppieren,
                        onCheckedChange = {
                            eintraegeGruppieren = it
                            saveEintraegeGruppieren(context, it)
                        },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color.White,
                            uncheckedColor = Color.Gray,
                            disabledCheckedColor = Color.Gray,
                            disabledUncheckedColor = Color.DarkGray
                        )
                    )

                    Text(
                        text = "Kategorien gruppieren",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

// Schalter: true = Fremdeinträge ausblenden
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = ohneFremd,
                        onCheckedChange = {
                            ohneFremd = it
                            saveOhneFremd(context, it)
                        },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color.Gray,
                            checkmarkColor = Color.White,
                            uncheckedColor = Color.Gray,
                            disabledCheckedColor = Color.Gray,
                            disabledUncheckedColor = Color.DarkGray
                        )
                    )

                    Text(
                        text = "Fremdeinträge ausblenden",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                val showNotizenOption = false //Entfernen, wenn es geht

                if (showNotizenOption) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = ohneNotizen,
                            onCheckedChange = { ohneNotizen = it },
                            enabled = false,
                            colors = CheckboxDefaults.colors(
                                checkedColor = Color.White,
                                uncheckedColor = Color.Gray,
                                disabledCheckedColor = Color.Gray,
                                disabledUncheckedColor = Color.DarkGray
                            )
                        )
                        Text(
                            text = "Notizen ausblenden",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Passwortschutz (Mitte)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2F2F2F), RoundedCornerShape(8.dp))
                    .padding(16.dp)
            ) {
                var showResetDialog by remember { mutableStateOf(false) }
                var eingabeAltesPasswort by remember { mutableStateOf("") }
                var fehlerReset by remember { mutableStateOf("") }
                var passwortWiederholen by remember { mutableStateOf("") }
                var passwortFehler by remember { mutableStateOf("") }

                Text(
                    "Passwortschutz für sensible Funktionen",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Spacer(Modifier.height(8.dp))

                if (viewModel.passwortGesetzt) {
                    CustomTextField(
                        value = viewModel.passwortAlt,
                        onValueChange = { viewModel.passwortAlt = it },
                        label = { Text("Altes Passwort") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(
                            onNext = { /* Fokus automatisch auf neues Passwortfeld */ }
                        ),
                        isLast = false
                    )
                    Spacer(Modifier.height(8.dp))
                }

                CustomTextField(
                    value = viewModel.passwortNeu,
                    onValueChange = { viewModel.passwortNeu = it },
                    label = {
                        Text(
                            if (viewModel.passwortGesetzt)
                                "Neues Passwort"
                            else
                                "Passwort festlegen"
                        )
                    },
                    isLast = true,
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (!viewModel.passwortGesetzt) {
                                if (
                                    viewModel.passwortNeu.isBlank() ||
                                    passwortWiederholen.isBlank()
                                ) return@KeyboardActions

                                if (viewModel.passwortNeu != passwortWiederholen) {
                                    passwortFehler = "Passwörter stimmen nicht überein"
                                    return@KeyboardActions
                                }
                            }

                            if (
                                viewModel.passwortNeu.isNotBlank() &&
                                (
                                        !viewModel.passwortGesetzt ||
                                                viewModel.passwortAlt.isNotBlank()
                                        )
                            ) {
                                viewModel.aktualisierePasswort()
                                passwortWiederholen = ""
                                passwortFehler = ""
                            }
                        }
                    ),
                    visualTransformation = PasswordVisualTransformation()
                )

                if (!viewModel.passwortGesetzt) {
                    Spacer(Modifier.height(8.dp))

                    CustomTextField(
                        value = passwortWiederholen,
                        onValueChange = {
                            passwortWiederholen = it
                            passwortFehler = ""
                        },
                        label = { Text("Passwort wiederholen") },
                        visualTransformation = PasswordVisualTransformation(),
                        isError = passwortFehler.isNotEmpty(),
                        supportingText = {
                            if (passwortFehler.isNotEmpty()) {
                                Text(passwortFehler)
                            }
                        },
                        isLast = true
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (
                                !viewModel.passwortGesetzt &&
                                viewModel.passwortNeu != passwortWiederholen
                            ) {
                                passwortFehler = "Passwörter stimmen nicht überein"
                                return@Button
                            }

                            viewModel.aktualisierePasswort()

                            passwortWiederholen = ""
                            passwortFehler = ""
                        }, shape = RoundedCornerShape(8.dp),
                        enabled =
                            viewModel.passwortNeu.isNotBlank() &&
                                    (
                                            viewModel.passwortGesetzt ||
                                                    passwortWiederholen.isNotBlank()
                                            ) &&
                                    (
                                            !viewModel.passwortGesetzt ||
                                                    viewModel.passwortAlt.isNotBlank()
                                            ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldButton,
                            contentColor = Color.Black,
                            disabledContainerColor = GoldButton,
                            disabledContentColor = Color.Black
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (viewModel.passwortGesetzt) {
                            Icon(Icons.Default.Edit, contentDescription = "Ändern")
                            Spacer(Modifier.width(4.dp))
                            Text("Ändern")
                        } else {
                            Icon(Icons.Default.Save, contentDescription = "Speichern")
                            Spacer(Modifier.width(4.dp))
                            Text("Speichern")
                        }
                    }

                    if (viewModel.passwortGesetzt) {
                        OutlinedButton(
                            onClick = {
                                eingabeAltesPasswort = ""
                                fehlerReset = ""
                                showResetDialog = true
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = "Zurücksetzen")
                            Spacer(Modifier.width(4.dp))
                            Text("Zurücksetzen")
                        }
                    }
                }


                if (viewModel.infoText.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(viewModel.infoText, color = Color.White)
                }

                if (showResetDialog) {
                    AlertDialog(
                        onDismissRequest = { showResetDialog = false },
                        title = { Text("Passwort bestätigen") },
                        text = {
                            Column {
                                Text(
                                    "Bitte Passwort eingeben, um zurückzusetzen",
                                    color = Color.Black
                                )
                                OutlinedTextField(
                                    value = eingabeAltesPasswort,
                                    onValueChange = { eingabeAltesPasswort = it },
                                    visualTransformation = PasswordVisualTransformation(),
                                    label = { Text("Passwort") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.Black,
                                        unfocusedTextColor = Color.Black,
                                        cursorColor = Color.Black,
                                        focusedBorderColor = Color.Black,
                                        unfocusedBorderColor = Color.Gray,
                                        focusedPlaceholderColor = Color.LightGray,
                                        unfocusedPlaceholderColor = Color.LightGray
                                    ),
                                    keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            if (eingabeAltesPasswort == viewModel.gespeichertesPasswort) {
                                                viewModel.zuruecksetzen()
                                                showResetDialog = false
                                            } else {
                                                fehlerReset = "Falsches Passwort"
                                            }
                                        })
                                )
                                if (fehlerReset.isNotEmpty()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        fehlerReset,
                                        color = Violet,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    if (eingabeAltesPasswort == viewModel.gespeichertesPasswort) {
                                        viewModel.zuruecksetzen()
                                        showResetDialog = false
                                    } else {
                                        fehlerReset = "Falsches Passwort"
                                    }
                                },
                                colors = ButtonDefaults.textButtonColors(contentColor = Color.Black)
                            ) {
                                Text("Bestätigen")
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = { showResetDialog = false },
                                colors = ButtonDefaults.textButtonColors(contentColor = Color.Black)
                            ) {
                                Text("Abbrechen")
                            }
                        })
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

// State für Dialogsteuerung
            var showPasswortDialog by remember { mutableStateOf(false) }
            var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

            var showExportDialog by remember { mutableStateOf(false) }
            var selectedKategorie by remember { mutableStateOf<String?>(null) }

            // Hilfsfunktion zum Starten mit Passwortprüfung
            fun starteMitPasswort(action: () -> Unit) {
                if (viewModel.passwortGesetzt) {
                    pendingAction = action
                    showPasswortDialog = true
                } else {
                    action()
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2F2F2F), RoundedCornerShape(8.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Ex- und Importe",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Linke Spalte: DB Ex-/Import
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                starteMitPasswort {
                                    showExportDialog = true
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldButton,
                                contentColor = Color.Black
                            )
                        ) {
                            Text("Datenbank exportieren .json")
                        }

                        Button(
                            onClick = {
                                starteMitPasswort {
                                    val date = LocalDate.now()
                                        .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                                    val fileName = "flottenkiek_$date.db"
                                    dbExportLauncher.launch(fileName)
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldButton,
                                contentColor = Color.Black
                            )
                        ) { Text("Datenbank exportieren .db") }

                        Button(
                            onClick = {
                                starteMitPasswort {
                                    val date = LocalDate.now()
                                        .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                                    val fileName = "flottenkiek_notizen_$date.json"
                                    notizenExportLauncher.launch(fileName)
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldButton,
                                contentColor = Color.Black
                            )
                        ) {
                            Text("Notizen exportieren .json")
                        }
                    }

                    // Rechte Spalte: Notizen + Zählungen
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                starteMitPasswort {
                                    importMode = ImportMode.REPLACE
                                    jsonImportLauncher.launch(arrayOf("application/json", "*/*"))
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Violet,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Db importieren und ersetzen .json")
                        }

                        Button(
                            onClick = {
                                starteMitPasswort {
                                    importMode = ImportMode.MERGE
                                    jsonImportLauncher.launch(arrayOf("application/json", "*/*"))
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Violet,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Db importieren und vereinen .json")
                        }

                        Button(
                            onClick = {
                                starteMitPasswort {
                                    notizenImportLauncher.launch(arrayOf("application/json", "*/*"))
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Violet,
                                contentColor = Color.White
                            )
                        ) { Text("Notizen importieren und ersetzen .json") }
                    }
                }
            }

            var nurFavoriten by remember { mutableStateOf(false) }
            var nurMitgefahren by remember { mutableStateOf(false) }

            if (showExportDialog) {
                AlertDialog(
                    onDismissRequest = { showExportDialog = false },
                    title = { Text("Export auswählen") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

                            // Alle exportieren
                            Button(
                                onClick = {
                                    val date = LocalDate.now()
                                        .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))

                                    val fileName = "flottenkiek_$date.json"

                                    exportKategorie = null
                                    exportNurFavoriten = nurFavoriten
                                    exportNurMitgefahren = nurMitgefahren

                                    jsonExportLauncher.launch(fileName)
                                    showExportDialog = false
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Gold,
                                    contentColor = Color.White
                                )
                            ) {
                                Text(
                                    when {
                                        nurFavoriten && nurMitgefahren -> "Favorisierte Mitreisen exportieren ✅🔥"
                                        nurFavoriten -> "Favoriten exportieren 🔥"
                                        nurMitgefahren -> "Mitgereisen exportieren ✅"
                                        else -> "Alle exportieren"
                                    }
                                )
                            }

                            // Kategorie wählen + Anzeige als ein Button
                            var expanded by remember { mutableStateOf(false) }

                            Box {
                                Button(
                                    onClick = { expanded = true },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text("Kategorie wählen")
                                }

                                DropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false }
                                ) {
                                    Kategorien.alle.forEach { kat ->
                                        DropdownMenuItem(
                                            text = { Text(kat) },
                                            onClick = {
                                                selectedKategorie = kat
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(24.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = nurMitgefahren,
                                        onCheckedChange = { nurMitgefahren = it },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = Green,
                                            checkmarkColor = Color.White
                                        )
                                    )
                                    Text("Mitgereist")
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = nurFavoriten,
                                        onCheckedChange = { nurFavoriten = it },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = Gold,
                                            checkmarkColor = Color.White
                                        )
                                    )
                                    Text("Favoriten")
                                }
                            }

                            if (selectedKategorie != null) {
                                Button(
                                    onClick = {
                                        val date = LocalDate.now()
                                            .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                                        val fileName = "flottenkiek_${selectedKategorie}_$date.json"
                                        exportKategorie = selectedKategorie
                                        exportNurFavoriten = nurFavoriten
                                        exportNurMitgefahren = nurMitgefahren
                                        jsonExportLauncher.launch(fileName)
                                        showExportDialog = false
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Gold,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text(
                                        when {
                                            nurFavoriten && nurMitgefahren -> "Nur $selectedKategorie ✅🔥 exportieren"
                                            nurFavoriten -> "Nur $selectedKategorie 🔥 exportieren"
                                            nurMitgefahren -> "Nur $selectedKategorie ✅ exportieren"
                                            else -> "Nur $selectedKategorie exportieren"
                                        }
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {},
                    dismissButton = {
                        TextButton(onClick = { showExportDialog = false }) {
                            Text("Abbrechen", color = Color.Black)
                        }
                    }
                )
            }

            Spacer(Modifier.height(16.dp))

            //Db löschen

            var showDeleteDialog by remember { mutableStateOf(false) }
            var eintragAnzahl by remember { mutableIntStateOf(0) }
            var deleteExpanded by rememberSaveable { mutableStateOf(false) }

            fun loeschText(anzahl: Int): String =
                when (anzahl) {
                    1 -> "Es wird 1 Eintrag gelöscht"
                    2 -> "Es werden beide Einträge gelöscht"
                    else -> "Es werden alle $anzahl Einträge gelöscht"
                }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2F2F2F), RoundedCornerShape(8.dp))
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { deleteExpanded = !deleteExpanded }
                        .padding(vertical = 4.dp)
                ) {
                    Text(
                        "Datenbank löschen",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Icon(
                        imageVector = if (deleteExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = Color.White
                    )
                }

                AnimatedVisibility(visible = deleteExpanded) {
                    Column {
                        Spacer(Modifier.height(12.dp))

                        Button(
                            onClick = {
                                starteMitPasswort {
                                    scope.launch {
                                        eintragAnzahl = getEintragAnzahl(context)
                                        showDeleteDialog = true
                                    }
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Violet,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Datenbank löschen")
                        }
                    }
                }
            }

            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("Datenbank löschen") },
                    text = {
                        Text(
                            if (eintragAnzahl == 0)
                                "Keine Daten zu löschen"
                            else
                                loeschText(eintragAnzahl),
                            color = if (eintragAnzahl == 0) Color.Black else Violet
                        )
                    },
                    confirmButton = {
                        if (eintragAnzahl > 0) {
                            TextButton(
                                onClick = {
                                    scope.launch {
                                        deleteDatabase(context)
                                        showDeleteDialog = false
                                        ProcessPhoenix.triggerRebirth(context)
                                    }
                                }
                            ) {
                                Text("Löschen", color = Violet)
                            }
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showDeleteDialog = false }
                        ) {
                            Text(
                                "Abbrechen",
                                color = Color.Black
                            )
                        }
                    }
                )
            }

// Dialoganzeige
            if (showPasswortDialog) {
                PasswortDialog(
                    viewModel = viewModel,
                    onPass = { pendingAction?.invoke() },
                    onDismiss = { showPasswortDialog = false })
            }
        }
    }
}

class PasswortViewModel(context: Context) : ViewModel() {
    private val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    var gespeichertesPasswort: String? = prefs.getString("app_passwort", null)

    var passwortAlt by mutableStateOf("")
    var passwortNeu by mutableStateOf("")
    var infoText by mutableStateOf("")

    val passwortGesetzt: Boolean
        get() = gespeichertesPasswort != null

    fun aktualisierePasswort() {
        if (passwortGesetzt) {
            if (passwortAlt == gespeichertesPasswort) {
                prefs.edit { putString("app_passwort", passwortNeu) }
                gespeichertesPasswort = passwortNeu
                passwortAlt = ""
                passwortNeu = ""
                infoText = "Passwort geändert"
            } else {
                infoText = "Altes Passwort ist falsch"
            }
        } else {
            prefs.edit { putString("app_passwort", passwortNeu) }
            gespeichertesPasswort = passwortNeu
            passwortNeu = ""
            infoText = "Passwort gespeichert"
        }
    }

    fun zuruecksetzen() {
        prefs.edit { remove("app_passwort") }
        gespeichertesPasswort = null
        passwortAlt = ""
        passwortNeu = ""
        infoText = "Passwort gelöscht"
    }
}

// Prüfziffer berechnen
fun calculateCheckDigit(number: String): Int {
    val extended = number + "0"
    var sum = 0
    var shouldDouble = (extended.length % 2 == 0)

    for (digitChar in extended) {
        var digit = digitChar.digitToInt()
        if (shouldDouble) {
            digit *= 2
            if (digit > 9) digit -= 9
        }
        sum += digit
        shouldDouble = !shouldDouble
    }

    return (10 - (sum % 10)) % 10
}

private const val PREFS_NAME = "einstellungen"
private const val KEY_STARTSEITE_AUFRUF = "startseite_aufruf"

// Lade die Einstellung (Standard: true → Datenbank)
fun loadStartseiteAufruf(context: Context): Boolean {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return prefs.getBoolean(KEY_STARTSEITE_AUFRUF, true)
}

// Speichere die Einstellung
fun saveStartseiteAufruf(context: Context, value: Boolean) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit { putBoolean(KEY_STARTSEITE_AUFRUF, value) }
}
