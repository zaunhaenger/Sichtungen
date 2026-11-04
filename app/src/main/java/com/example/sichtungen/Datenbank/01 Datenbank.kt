package com.example.sichtungen.Datenbank

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.sichtungen.AppDatabase
import com.example.sichtungen.DataClass.Achterbahnen
import com.example.sichtungen.DataClass.Aerostaten
import com.example.sichtungen.DataClass.Anderes
import com.example.sichtungen.DataClass.Arbeitsschiffe
import com.example.sichtungen.DataClass.Arbeitszuege
import com.example.sichtungen.DataClass.Bikes
import com.example.sichtungen.DataClass.Blaulicht
import com.example.sichtungen.DataClass.Busse
import com.example.sichtungen.DataClass.Drehfluegler
import com.example.sichtungen.DataClass.Eisenbahn
import com.example.sichtungen.DataClass.Frachtschiffe
import com.example.sichtungen.DataClass.Gueterzuege
import com.example.sichtungen.DataClass.Kleintransporter
import com.example.sichtungen.DataClass.Lkw
import com.example.sichtungen.DataClass.Luftarbeit
import com.example.sichtungen.DataClass.Luftcargo
import com.example.sichtungen.DataClass.Luftverkehr
import com.example.sichtungen.DataClass.Motorrad
import com.example.sichtungen.DataClass.Panzer
import com.example.sichtungen.DataClass.Schiffe
import com.example.sichtungen.DataClass.Spezialisten
import com.example.sichtungen.DataClass.Stadtverkehr
import com.example.sichtungen.DataClass.Strasse
import com.example.sichtungen.DataClass.Traegerschiffe
import com.example.sichtungen.DataClass.Uboote
import com.example.sichtungen.DataClass.Weltraum
import com.example.sichtungen.Kategorien
import com.example.sichtungen.NavRoute
import com.example.sichtungen.buttonFarben
import com.example.sichtungen.kategorienFarbenDB
import com.example.sichtungen.loadEintraegeGruppieren
import com.example.sichtungen.loadOhneFremd
import com.example.sichtungen.ui.theme.Gold
import com.example.sichtungen.ui.theme.GoldButton
import com.example.sichtungen.ui.theme.Violet
import com.example.sichtungen.ui.theme.Yellow
import com.example.sichtungen.utils.QrCodeHelper
import com.example.sichtungen.utils.findImageUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.reflect.KProperty1
import kotlin.reflect.full.memberProperties

val Any.fremdeintrag: Boolean
    get() = when (this) {
        is Luftverkehr -> this.fremdeintrag
        is Luftcargo -> this.fremdeintrag
        is Luftarbeit -> this.fremdeintrag
        is Drehfluegler -> this.fremdeintrag
        is Aerostaten -> this.fremdeintrag
        is Schiffe -> this.fremdeintrag
        is Frachtschiffe -> this.fremdeintrag
        is Arbeitsschiffe -> this.fremdeintrag
        is Traegerschiffe -> this.fremdeintrag
        is Uboote -> this.fremdeintrag
        is Eisenbahn -> this.fremdeintrag
        is Gueterzuege -> this.fremdeintrag
        is Arbeitszuege -> this.fremdeintrag
        is Stadtverkehr -> this.fremdeintrag
        is Busse -> this.fremdeintrag
        is Kleintransporter -> this.fremdeintrag
        is Strasse -> this.fremdeintrag
        is Motorrad -> this.fremdeintrag
        is Bikes -> this.fremdeintrag
        is Lkw -> this.fremdeintrag
        is Spezialisten -> this.fremdeintrag
        is Blaulicht -> this.fremdeintrag
        is Panzer -> this.fremdeintrag
        is Weltraum -> this.fremdeintrag
        is Achterbahnen -> this.fremdeintrag
        is Anderes -> this.fremdeintrag
        else -> false
    }

fun String.toWeekdayPrefix(): String {
    val s = trim()

    return try {
        val formatter = when {
            Regex("""\d{2}\.\d{2}\.\d{4}""").matches(s) ->
                DateTimeFormatter.ofPattern("dd.MM.yyyy")

            Regex("""\d{4}-\d{2}-\d{2}""").matches(s) ->
                DateTimeFormatter.ISO_LOCAL_DATE

            else -> return ""
        }

        val date = LocalDate.parse(s, formatter)

        val locale = Locale.getDefault()

        val day = date.dayOfWeek.getDisplayName(
            java.time.format.TextStyle.SHORT,
            locale
        )

        // Punkt nur ersetzen, wenn vorhanden (z. B. Deutsch)
        if (day.contains(".")) {
            day.replace(".", ".,")
        } else {
            "$day,"
        }
    } catch (_: Exception) {
        ""
    }
}

@Composable
fun DatenbankPasswort(
    db: AppDatabase,
    navController: NavController
) {
    val context = LocalContext.current
    var eingegebenesPasswort by rememberSaveable { mutableStateOf("") }
    var zugelassen by rememberSaveable { mutableStateOf(false) }
    var fehler by remember { mutableStateOf(false) }
    val passwortGesetzt = isPasswortGesetzt(context)

    fun pruefePasswort() {
        if (istPasswortKorrekt(context, eingegebenesPasswort)) {
            zugelassen = true
        } else {
            fehler = true
        }
    }

    if (passwortGesetzt && !zugelassen) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Willkommen in der DB.", style = MaterialTheme.typography.headlineMedium)
            Text("Dieser Zugang ist geschützt.", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = eingegebenesPasswort,
                onValueChange = {
                    eingegebenesPasswort = it
                    fehler = false
                },
                label = { Text("Passwort") },
                visualTransformation = PasswordVisualTransformation(),
                isError = fehler,
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color.White,
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.Gray
                ),
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = { pruefePasswort() }
                )
            )

            Spacer(Modifier.height(16.dp))

            Button(onClick = { pruefePasswort() }) {
                Text("Entsperren")
            }

            if (fehler) {
                Spacer(Modifier.height(8.dp))
                Text("Falsches Passwort", color = Violet)
            }
        }
    } else {
        Box(modifier = Modifier.fillMaxSize()) {

            var zeigeChronologisch by rememberSaveable { mutableStateOf(false) }

            DatabaseScreen(
                db = db,
                navController = navController,
                zeigeChronologisch = zeigeChronologisch
            ) { item ->
                navigateToEdit(navController, item)
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .background(
                        color = GoldButton,
                        shape = RoundedCornerShape(50)
                    )
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = { zeigeChronologisch = !zeigeChronologisch },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (zeigeChronologisch)
                            Icons.Default.Menu
                        else
                            Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = Color.Black
                    )
                }

                IconButton(
                    onClick = { navController.navigate("katalog") },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = "Katalog",
                        tint = Color.Black
                    )
                }
            }
        }
    }
}

fun isPasswortGesetzt(context: Context): Boolean {
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    return prefs.getString("app_passwort", null) != null
}

fun istPasswortKorrekt(context: Context, eingabe: String): Boolean {
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    return prefs.getString("app_passwort", null) == eingabe
}

fun navigateToEdit(navController: NavController, item: Any) {
    when (item) {
        is Luftverkehr -> navController.navigate("edit/luftverkehr/${item.id}")
        is Luftcargo -> navController.navigate("edit/luftcargo/${item.id}")
        is Luftarbeit -> navController.navigate("edit/luftarbeit/${item.id}")
        is Drehfluegler -> navController.navigate("edit/drehfluegler/${item.id}")
        is Aerostaten -> navController.navigate("edit/aerostaten/${item.id}")
        is Schiffe -> navController.navigate("edit/schiffe/${item.id}")
        is Frachtschiffe -> navController.navigate("edit/frachtschiffe/${item.id}")
        is Arbeitsschiffe -> navController.navigate("edit/arbeitsschiffe/${item.id}")
        is Traegerschiffe -> navController.navigate("edit/traegerschiffe/${item.id}")
        is Uboote -> navController.navigate("edit/uboote/${item.id}")
        is Eisenbahn -> navController.navigate("edit/eisenbahn/${item.id}")
        is Gueterzuege -> navController.navigate("edit/gueterzuege/${item.id}")
        is Arbeitszuege -> navController.navigate("edit/arbeitszuege/${item.id}")
        is Stadtverkehr -> navController.navigate("edit/stadtverkehr/${item.id}")
        is Busse -> navController.navigate("edit/busse/${item.id}")
        is Kleintransporter -> navController.navigate("edit/kleintransporter/${item.id}")
        is Strasse -> navController.navigate("edit/strasse/${item.id}")
        is Motorrad -> navController.navigate("edit/motorrad/${item.id}")
        is Bikes -> navController.navigate("edit/bikes/${item.id}")
        is Lkw -> navController.navigate("edit/lkw/${item.id}")
        is Spezialisten -> navController.navigate("edit/spezialisten/${item.id}")
        is Blaulicht -> navController.navigate("edit/blaulicht/${item.id}")
        is Panzer -> navController.navigate("edit/panzer/${item.id}")
        is Weltraum -> navController.navigate("edit/weltraum/${item.id}")
        is Achterbahnen -> navController.navigate("edit/achterbahnen/${item.id}")
        is Anderes -> navController.navigate("edit/anderes/${item.id}")
    }
}

private fun Any.getStringFeld(feldname: String): String? {
    return try {
        val property = this::class.memberProperties
            .firstOrNull { it.name == feldname }
                as? KProperty1<Any, *>

        property?.get(this) as? String
    } catch (_: Exception) {
        null
    }
}

fun isEigennamen(item: Any): Boolean =
    item.getStringFeld("eigenname")
        ?.split(",")
        ?.any { it.trim().let { s -> s.isNotBlank() && s != "-" } }
        ?: false

fun isLackierung(item: Any): Boolean =
    item.getStringFeld("lackierung")
        ?.split(",")
        ?.any { it.trim().let { s -> s.isNotBlank() && s != "-" } }
        ?: false

fun isLink(item: Any): Boolean =
    !item.getStringFeld("link").isNullOrBlank()

fun isVermerk(item: Any): Boolean =
    !item.getStringFeld("vermerk").isNullOrBlank()

interface MitDatum {
    val datetime: String
}

// Gibt nur das Datumsstück vor Uhrzeit oder Text zurück
fun MitDatum.getDateFast(): String {
    val raw = datetime.substringBefore(" ").trim()
    return raw.ifBlank { "Unbekannt" }
}

// Wandelt alle bekannten Formate in sortierbare YYYYMMDD-Zeichenketten um
fun String.toSortableDateKey(): String {
    val s = trim()

    return when {
        // dd.MM.yyyy
        Regex("""\d{2}\.\d{2}\.\d{4}""").matches(s) -> {
            val (d, m, y) = s.split(".")
            "$y$m$d"
        }

        // yyyy.MM.dd
        Regex("""\d{4}\.\d{2}\.\d{2}""").matches(s) -> {
            val (y, m, d) = s.split(".")
            "$y$m$d"
        }

        // yyyy/MM/dd
        Regex("""\d{4}/\d{2}/\d{2}""").matches(s) -> {
            val (y, m, d) = s.split("/")
            "$y$m$d"
        }

        // yyyy-MM-dd
        Regex("""\d{4}-\d{2}-\d{2}""").matches(s) -> {
            val (y, m, d) = s.split("-")
            "$y$m$d"
        }

        // MM.yyyy
        Regex("""\d{2}\.\d{4}""").matches(s) -> {
            val (m, y) = s.split(".")
            "$y$m" + "00"
        }

        // yyyy.MM
        Regex("""\d{4}\.\d{2}""").matches(s) -> {
            val (y, m) = s.split(".")
            "$y$m" + "00"
        }

        // yyyy/MM
        Regex("""\d{4}/\d{2}""").matches(s) -> {
            val (y, m) = s.split("/")
            "$y$m" + "00"
        }

        // yyyy
        Regex("""\d{4}""").matches(s) ->
            s + "0000"

        else -> "00000000"
    }
}

@Composable
fun DatabaseScreen(
    db: AppDatabase,
    navController: NavController,
    zeigeChronologisch: Boolean,
    modifier: Modifier = Modifier,
    onEditItem: (Any) -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var suchtext by rememberSaveable { mutableStateOf("") }
    var aktiveSuche by rememberSaveable { mutableStateOf("") }

    var luftverkehre by remember { mutableStateOf(emptyList<Luftverkehr>()) }
    var luftcargo by remember { mutableStateOf(emptyList<Luftcargo>()) }
    var luftarbeit by remember { mutableStateOf(emptyList<Luftarbeit>()) }
    var drehfluegler by remember { mutableStateOf(emptyList<Drehfluegler>()) }
    var aerostaten by remember { mutableStateOf(emptyList<Aerostaten>()) }
    var schiffe by remember { mutableStateOf(emptyList<Schiffe>()) }
    var frachtschiffe by remember { mutableStateOf(emptyList<Frachtschiffe>()) }
    var arbeitsschiffe by remember { mutableStateOf(emptyList<Arbeitsschiffe>()) }
    var traegerschiffe by remember { mutableStateOf(emptyList<Traegerschiffe>()) }
    var uboote by remember { mutableStateOf(emptyList<Uboote>()) }
    var eisenbahnen by remember { mutableStateOf(emptyList<Eisenbahn>()) }
    var gueterzuege by remember { mutableStateOf(emptyList<Gueterzuege>()) }
    var arbeitszuege by remember { mutableStateOf(emptyList<Arbeitszuege>()) }
    var stadtverkehr by remember { mutableStateOf(emptyList<Stadtverkehr>()) }
    var busse by remember { mutableStateOf(emptyList<Busse>()) }
    var kleintransporter by remember { mutableStateOf(emptyList<Kleintransporter>()) }
    var strasse by remember { mutableStateOf(emptyList<Strasse>()) }
    var motorrad by remember { mutableStateOf(emptyList<Motorrad>()) }
    var bikes by remember { mutableStateOf(emptyList<Bikes>()) }
    var lkw by remember { mutableStateOf(emptyList<Lkw>()) }
    var spezialisten by remember { mutableStateOf(emptyList<Spezialisten>()) }
    var blaulicht by remember { mutableStateOf(emptyList<Blaulicht>()) }
    var panzer by remember { mutableStateOf(emptyList<Panzer>()) }
    var weltraum by remember { mutableStateOf(emptyList<Weltraum>()) }
    var achterbahnen by remember { mutableStateOf(emptyList<Achterbahnen>()) }
    var anderes by remember { mutableStateOf(emptyList<Anderes>()) }
    var notizen by remember { mutableStateOf(emptyList<NavRoute.Notizen>()) }

    var selectedItem by remember { mutableStateOf<Any?>(null) }
    var showMenu by rememberSaveable { mutableStateOf(false) }
    var detailItem by remember { mutableStateOf<Any?>(null) }

    var nurFavoriten by rememberSaveable { mutableStateOf(false) }
    var nurMitgefahren by rememberSaveable { mutableStateOf(false) }
    var nurMitBild by rememberSaveable { mutableStateOf(false) }
    var nurMitEigennamen by rememberSaveable { mutableStateOf(false) }
    var nurAutonom by rememberSaveable { mutableStateOf(false) }
    var nurHistorisch by rememberSaveable { mutableStateOf(false) }
    var nurExperimentell by rememberSaveable { mutableStateOf(false) }
    var nurMilitaer by rememberSaveable { mutableStateOf(false) }
    var nurLackierung by rememberSaveable { mutableStateOf(false) }
    var nurLink by rememberSaveable { mutableStateOf(false) }
    var nurVermerk by rememberSaveable { mutableStateOf(false) }
    var nurUnfertig by rememberSaveable { mutableStateOf(false) }
    var ohneFremd by rememberSaveable { mutableStateOf(loadOhneFremd(context)) }

    val gruppen = listOf(
        "Luft- und Raumverkehr" to listOf(
            "Passagierflüge",
            "Frachtflüge",
            "Arbeitsflüge",
            "Drehflügler",
            "Aerostaten",
            "Raumfahrzeuge"
        ),
        "Schiffe" to listOf(
            "Passagierschiffe",
            "Frachtschiffe",
            "Arbeitsschiffe",
            "Trägerschiffe",
            "U-Boote"
        ),
        "Eisenbahn" to listOf(
            "Passagierzüge",
            "Güterzüge",
            "Arbeitszüge"
        ),
        "Städtischer ÖPNV" to listOf(
            "Städtischer SPNV",
            "Busse"
        ),
        "Straße Individual" to listOf(
            "Kleintransporter",
            "Autos",
            "Motorräder",
            "Fahrräder"
        ),
        "Nutzfahrzeuge" to listOf(
            "Spezialisten",
            "Lastkraftwagen",
            "Blaulicht",
            "Panzer"
        ),
        "Anderes" to listOf(
            "Achterbahnen",
            "Anderes"
        )
    )

    val expandedSections = remember {
        mutableStateMapOf<String, Boolean>().apply {
            Kategorien.alle.forEach { this[it] = false }
            gruppen.forEach { (titel, _) -> this[titel] = false }
        }
    }

    var isLoading by remember { mutableStateOf(true) }

    fun reloadAllData() {
        scope.launch {
            isLoading = true // Ladeanzeige starten
            withContext(Dispatchers.IO) {
                val jobs = listOf(
                    async { runCatching { luftverkehre = db.luftverkehrDao().getAll() } },
                    async { runCatching { luftcargo = db.luftcargoDao().getAll() } },
                    async { runCatching { luftarbeit = db.luftarbeitDao().getAll() } },
                    async { runCatching { drehfluegler = db.drehflueglerDao().getAll() } },
                    async { runCatching { aerostaten = db.aerostatenDao().getAll() } },
                    async { runCatching { schiffe = db.schiffeDao().getAll() } },
                    async { runCatching { frachtschiffe = db.frachtschiffeDao().getAll() } },
                    async { runCatching { arbeitsschiffe = db.arbeitsschiffeDao().getAll() } },
                    async { runCatching { traegerschiffe = db.traegerschiffeDao().getAll() } },
                    async { runCatching { uboote = db.ubooteDao().getAll() } },
                    async { runCatching { eisenbahnen = db.eisenbahnDao().getAll() } },
                    async { runCatching { gueterzuege = db.gueterzuegeDao().getAll() } },
                    async { runCatching { arbeitszuege = db.arbeitszuegeDao().getAll() } },
                    async { runCatching { stadtverkehr = db.stadtverkehrDao().getAll() } },
                    async { runCatching { busse = db.busseDao().getAll() } },
                    async { runCatching { kleintransporter = db.kleintransporterDao().getAll() } },
                    async { runCatching { strasse = db.strasseDao().getAll() } },
                    async { runCatching { motorrad = db.motorradDao().getAll() } },
                    async { runCatching { bikes = db.bikesDao().getAll() } },
                    async { runCatching { lkw = db.lkwDao().getAll() } },
                    async { runCatching { spezialisten = db.spezialistenDao().getAll() } },
                    async { runCatching { blaulicht = db.blaulichtDao().getAll() } },
                    async { runCatching { panzer = db.panzerDao().getAll() } },
                    async { runCatching { weltraum = db.weltraumDao().getAll() } },
                    async { runCatching { achterbahnen = db.achterbahnenDao().getAll() } },
                    async { runCatching { anderes = db.anderesDao().getAll() } }
                )
                jobs.awaitAll().forEach { result ->
                    result.exceptionOrNull()
                        ?.let { e -> println("Fehler beim Laden: ${e.message}") }
                }
            }
            isLoading = false // Ladeanzeige stoppen
        }
    }

    var ohneFremdTemp by rememberSaveable { mutableStateOf(loadOhneFremd(context)) }
    var eintraegeGruppieren by rememberSaveable {
        mutableStateOf(loadEintraegeGruppieren(context))
    }

    LaunchedEffect(Unit) { reloadAllData() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(WindowInsets.systemBars.asPaddingValues())
            .padding(16.dp)
    ) {
        Column {
            SearchField(
                suchtext = suchtext,
                onSuchtextChange = {
                    aktiveSuche = it
                    suchtext = it
                },
                nurFavoriten = nurFavoriten,
                onNurFavoritenChange = { nurFavoriten = it },
                nurMitgefahren = nurMitgefahren,
                onNurMitgefahrenChange = { nurMitgefahren = it },
                nurMitBild = nurMitBild,
                onNurMitBildChange = { nurMitBild = it },
                nurMitEigennamen = nurMitEigennamen,
                onNurMitEigennamenChange = { nurMitEigennamen = it },
                nurHistorisch = nurHistorisch,
                onNurHistorischChange = { nurHistorisch = it },
                nurAutonom = nurAutonom,
                onNurAutonomChange = { nurAutonom = it },
                nurExperimentell = nurExperimentell,
                onNurExperimentellChange = { nurExperimentell = it },
                nurMilitaer = nurMilitaer,
                onNurMilitaerChange = { nurMilitaer = it },
                nurLackierung = nurLackierung,
                onNurLackierungChange = { nurLackierung = it },
                nurLink = nurLink,
                onNurLinkChange = { nurLink = it },
                nurVermerk = nurVermerk,
                onNurVermerkChange = { nurVermerk = it },
                nurUnfertig = nurUnfertig,
                onnurUnfertigChange = { nurUnfertig = it },
                ohneFremd = ohneFremdTemp,
                onOhneFremdChange = { neu ->
                    ohneFremdTemp = neu
                }
            )

            Spacer(modifier = Modifier.height(4.dp))

            val allItems = listOf(
                luftverkehre,
                luftcargo,
                luftarbeit,
                drehfluegler,
                aerostaten,
                schiffe,
                frachtschiffe,
                arbeitsschiffe,
                traegerschiffe,
                uboote,
                eisenbahnen,
                gueterzuege,
                arbeitszuege,
                stadtverkehr,
                busse,
                kleintransporter,
                strasse,
                motorrad,
                bikes,
                lkw,
                spezialisten,
                blaulicht,
                panzer,
                weltraum,
                achterbahnen,
                anderes,
                notizen
            )

            val kategorien = listOf(
                "Passagierflüge" to luftverkehre,
                "Frachtflüge" to luftcargo,
                "Arbeitsflüge" to luftarbeit,
                "Drehflügler" to drehfluegler,
                "Aerostaten" to aerostaten,
                "Passagierschiffe" to schiffe,
                "Frachtschiffe" to frachtschiffe,
                "Arbeitsschiffe" to arbeitsschiffe,
                "Trägerschiffe" to traegerschiffe,
                "U-Boote" to uboote,
                "Passagierzüge" to eisenbahnen,
                "Güterzüge" to gueterzuege,
                "Arbeitszüge" to arbeitszuege,
                "Städtischer SPNV" to stadtverkehr,
                "Busse" to busse,
                "Kleintransporter" to kleintransporter,
                "Autos" to strasse,
                "Motorräder" to motorrad,
                "Fahrräder" to bikes,
                "Lastkraftwagen" to lkw,
                "Spezialisten" to spezialisten,
                "Blaulicht" to blaulicht,
                "Panzer" to panzer,
                "Raumfahrzeuge" to weltraum,
                "Achterbahnen" to achterbahnen,
                "Anderes" to anderes,
                "Weitere Notizen" to notizen
            )

            val filteredItems = allItems.flatten().filter { eintrag ->
                eintrag.passtZurSuche(
                    suchtext = aktiveSuche,
                    nurFavoriten = nurFavoriten,
                    nurMitgefahren = nurMitgefahren,
                    nurMitBild = nurMitBild,
                    nurMitEigennamen = nurMitEigennamen,
                    nurAutonom = nurAutonom,
                    nurHistorisch = nurHistorisch,
                    nurExperimentell = nurExperimentell,
                    nurMilitaer = nurMilitaer,
                    nurLackierung = nurLackierung,
                    nurLink = nurLink,
                    nurVermerk = nurVermerk,
                    nurUnfertig = nurUnfertig,
                    ohneFremd = ohneFremdTemp
                )
            }

            val totalResults = filteredItems.size
            val fremdeintragCount = filteredItems.count { it.fremdeintrag }

            val displayText = if (fremdeintragCount > 0) {
                "Gefundene Einträge: $totalResults, davon Fremd: $fremdeintragCount"
            } else {
                "Gefundene Einträge: $totalResults"
            }

            var allExpanded by rememberSaveable { mutableStateOf(false) }
            val listState = rememberLazyListState()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = displayText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                if (!zeigeChronologisch) {
                    IconButton(
                        onClick = {
                            allExpanded = !allExpanded
                            expandedSections.keys.forEach { key ->
                                expandedSections[key] = allExpanded
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (allExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (allExpanded) "Alle schließen" else "Alle öffnen"
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.width(96.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = {
                            scope.launch {
                                listState.animateScrollToItem(0)
                            }
                        }) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = "Nach oben")
                        }

                        IconButton(onClick = {
                            scope.launch {
                                listState.animateScrollToItem(listState.layoutInfo.totalItemsCount - 1)
                            }
                        }) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = "Nach unten")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            val filter = { item: Any ->
                item.passtZurSuche(
                    suchtext = aktiveSuche,
                    nurFavoriten = nurFavoriten,
                    nurMitgefahren = nurMitgefahren,
                    nurMitBild = nurMitBild,
                    nurMitEigennamen = nurMitEigennamen,
                    nurAutonom = nurAutonom,
                    nurHistorisch = nurHistorisch,
                    nurExperimentell = nurExperimentell,
                    nurMilitaer = nurMilitaer,
                    nurLackierung = nurLackierung,
                    nurLink = nurLink,
                    nurVermerk = nurVermerk,
                    nurUnfertig = nurUnfertig,
                    ohneFremd = ohneFremdTemp,
                )
            }

            if (zeigeChronologisch) {

                fun isValidDateFormat(s: String): Boolean =
                    Regex("""^(\d{2}\.\d{2}\.\d{4}|\d{2}\.\d{4}|\d{4})$""").matches(s)

                fun groupKey(item: Any): String =
                    if (item is MitDatum) {
                        val d = item.getDateFast()
                        if (isValidDateFormat(d)) d else "Undatiert"
                    } else {
                        "Undatiert"
                    }

                // Y: alle Einträge pro Datum (ohne Suche)
                val totalPerDate = remember(allItems) {
                    allItems
                        .flatten()
                        .groupBy { groupKey(it) }
                        .mapValues { it.value.size }
                }

                // X: gefilterte Einträge pro Datum (mit Suche)
                val groupedByDateFiltered = remember(
                    allItems,
                    aktiveSuche,
                    nurFavoriten,
                    nurMitgefahren,
                    nurMitEigennamen,
                    nurAutonom,
                    nurHistorisch,
                    nurExperimentell,
                    nurMilitaer,
                    nurLackierung,
                    nurLink,
                    nurVermerk,
                    nurUnfertig,
                    ohneFremd
                ) {
                    allItems
                        .flatten()
                        .filter(filter)
                        .groupBy { groupKey(it) }
                        .toSortedMap(
                            compareByDescending<String> { key ->
                                if (key == "Undatiert") "00000000" else key.toSortableDateKey()
                            }
                        )
                }


                LazyColumn(state = listState) {
                    var letztesJahr: String? = null

                    groupedByDateFiltered.forEach { (datum, eintraegeGefiltert) ->
                        val total = totalPerDate[datum] ?: 0

                        val countText =
                            if (eintraegeGefiltert.size == total) {
                                "$total ${if (total == 1) "Eintrag" else "Einträge"}"
                            } else {
                                "${eintraegeGefiltert.size} von $total Einträgen"
                            }

                        val weekday =
                            if (datum != "Undatiert") datum.toWeekdayPrefix() else ""

                        val displayDatum =
                            if (weekday.isNotBlank()) "$weekday $datum" else datum

                        val jahr = Regex("""\d{4}""")
                            .find(datum)?.value

                        if (jahr != null && jahr != letztesJahr) {
                            item {
                                Text(
                                    text = jahr,
                                    style = MaterialTheme.typography.displayMedium,
                                    color = Gold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            top = 24.dp,
                                            bottom = 4.dp
                                        )
                                )
                                HorizontalDivider(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 2.dp),
                                    thickness = 1.dp,
                                    color = Gold
                                )
                            }
                            letztesJahr = jahr
                        }

                        item {
                            Text(
                                text = "$displayDatum ($countText)",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = Color.Gray
                                ),
                                modifier = Modifier.padding(
                                    top = 12.dp,
                                    bottom = 4.dp
                                )
                            )
                        }

                        items(eintraegeGefiltert) { item ->
                            ListItem(
                                item = item,
                                onClick = { detailItem = item },
                                onLongClick = {
                                    selectedItem = item
                                    showMenu = true
                                }
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 16.dp)
                ) {
                    if (eintraegeGruppieren) {

                        gruppen.forEach { (gruppenTitel, kategorienDerGruppe) ->

                            val gruppenItems = kategorienDerGruppe.flatMap { kategorieTitel ->
                                kategorien
                                    .firstOrNull { it.first == kategorieTitel }
                                    ?.second
                                    ?: emptyList()
                            }

                            val gefiltert = gruppenItems.filter(filter)

                            renderSection(
                                title = gruppenTitel,
                                allItems = gruppenItems,
                                filteredItems = gefiltert,
                                expandedMap = expandedSections,
                                onClick = { detailItem = it },
                                onLongClick = {
                                    selectedItem = it
                                    showMenu = true
                                }
                            )
                        }

                    } else {

                        kategorien.forEach { (titel, liste) ->
                            val gefiltert = liste.filter(filter)

                            renderSection(
                                title = titel,
                                allItems = liste,
                                filteredItems = gefiltert,
                                expandedMap = expandedSections,
                                onClick = { detailItem = it },
                                onLongClick = {
                                    selectedItem = it
                                    showMenu = true
                                }
                            )
                        }
                    }
                }
            }
        }

        ContextMenu(
            showMenu = showMenu,
            selectedItem = selectedItem,
            db = db,
            setShowMenu = { showMenu = it },
            setSelectedItem = { selectedItem = it },
            reloadData = { reloadAllData() }
        )

        detailItem?.let { item ->
            DetailDialog(
                detailText = item.toDisplayText(),
                detailItem = item,
                onDismiss = { detailItem = null },
                onEdit = {
                    onEditItem(it)
                    detailItem = null
                }
            )
        }

        // --- Ladeanzeige immer über allem ---
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = Yellow
                )
            }
        }
    }
}

@Composable
fun ExpandableFilterGroup(
    title: String,
    filters: List<Triple<String, Boolean, () -> Unit>>, // Label, checked, onClick
    expandedInitially: Boolean = false
) {
    var expanded by remember { mutableStateOf(expandedInitially) }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = if (expanded) "Einklappen" else "Ausklappen"
            )
        }

        if (expanded) {
            filters.forEach { (label, checked, onClick) ->
                FilterCheckbox(label = label, checked = checked, onClick = onClick)
            }
            HorizontalDivider()
        }
    }
}

@Composable
fun SearchField(
    suchtext: String,
    onSuchtextChange: (String) -> Unit,
    nurFavoriten: Boolean,
    onNurFavoritenChange: (Boolean) -> Unit,
    nurMitgefahren: Boolean,
    onNurMitgefahrenChange: (Boolean) -> Unit,
    nurMitBild: Boolean,
    onNurMitBildChange: (Boolean) -> Unit,
    onNurMitEigennamenChange: (Boolean) -> Unit,
    nurMitEigennamen: Boolean,
    nurAutonom: Boolean,
    onNurAutonomChange: (Boolean) -> Unit,
    nurHistorisch: Boolean,
    onNurHistorischChange: (Boolean) -> Unit,
    nurExperimentell: Boolean,
    onNurExperimentellChange: (Boolean) -> Unit,
    nurMilitaer: Boolean,
    onNurMilitaerChange: (Boolean) -> Unit,
    nurLackierung: Boolean,
    onNurLackierungChange: (Boolean) -> Unit,
    nurLink: Boolean,
    onNurLinkChange: (Boolean) -> Unit,
    nurVermerk: Boolean,
    onNurVermerkChange: (Boolean) -> Unit,
    nurUnfertig: Boolean,
    onnurUnfertigChange: (Boolean) -> Unit,
    ohneFremd: Boolean,
    onOhneFremdChange: (Boolean) -> Unit
) {
    var dropdownOffen by remember { mutableStateOf(false) }
    var eingabe by rememberSaveable { mutableStateOf(suchtext) }

    val anzahlFilter = listOf(
        nurFavoriten,
        nurMitgefahren,
        nurMitBild,
        nurMitEigennamen,
        nurAutonom,
        nurHistorisch,
        nurExperimentell,
        nurMilitaer,
        nurLackierung,
        nurLink,
        nurVermerk,
        nurUnfertig
    ).count { it }

    val filterAktiv = anzahlFilter > 0

    OutlinedTextField(
        value = eingabe,
        onValueChange = { eingabe = it }, // nur Texteingabe, keine Sofortsuche
        label = { Text("Suche") },
        placeholder = { Text("; = und || , = oder || ! = nicht") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        leadingIcon = {
            IconButton(onClick = { onSuchtextChange(eingabe) }) {
                Icon(Icons.Default.Search, contentDescription = "Suchen")
            }
        },
        trailingIcon = {
            Row {
                if (eingabe.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            eingabe = ""
                            onSuchtextChange("")
                        }
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Zurücksetzen")
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { dropdownOffen = true }
                    ) {
                        Icon(
                            Icons.Default.FilterList,
                            contentDescription = "Filter",
                            tint = if (filterAktiv) Violet else LocalContentColor.current
                        )
                    }

                    if (anzahlFilter > 0) {
                        Text(
                            text = anzahlFilter.toString(),
                            color = Violet,
                            modifier = Modifier
                                .clickable {
                                    onNurFavoritenChange(false)
                                    onNurMitgefahrenChange(false)
                                    onNurMitBildChange(false)
                                    onNurMitEigennamenChange(false)
                                    onNurAutonomChange(false)
                                    onNurHistorischChange(false)
                                    onNurExperimentellChange(false)
                                    onNurMilitaerChange(false)
                                    onNurLackierungChange(false)
                                    onNurLinkChange(false)
                                    onNurVermerkChange(false)
                                    onnurUnfertigChange(false)
                                }
                                .padding(end = 8.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = dropdownOffen,
                        onDismissRequest = { dropdownOffen = false },
                    ) {
                        ExpandableFilterGroup(
                            "Allgemein",
                            listOf(
                                Triple(
                                    "\uD83D\uDD25 Favoriten",
                                    nurFavoriten
                                ) { onNurFavoritenChange(!nurFavoriten) },
                                Triple(
                                    "✅ Mitgereist",
                                    nurMitgefahren
                                ) { onNurMitgefahrenChange(!nurMitgefahren) },
                                Triple(
                                    "\u00A0\uD83D\uDCF8\u00A0 Mit Bildern",
                                    nurMitBild
                                ) { onNurMitBildChange(!nurMitBild) }
                            )
                        )

                        ExpandableFilterGroup(
                            "Fahrzeugeigenschaften",
                            listOf(
                                Triple(
                                    "\uD83D\uDD20 Hat Eigennamen",
                                    nurMitEigennamen
                                ) {
                                    onNurMitEigennamenChange(
                                        !nurMitEigennamen
                                    )
                                },
                                Triple("\uD83C\uDFA9 Historisch", nurHistorisch) {
                                    onNurHistorischChange(
                                        !nurHistorisch
                                    )
                                },
                                Triple(
                                    "📐 Experimentell",
                                    nurExperimentell
                                ) { onNurExperimentellChange(!nurExperimentell) },
                                Triple(
                                    "\uD83C\uDF96 Militär",
                                    nurMilitaer
                                ) { onNurMilitaerChange(!nurMilitaer) },
                                Triple(
                                    "\uD83E\uDD16 Autonom",
                                    nurAutonom
                                ) { onNurAutonomChange(!nurAutonom) },
                                Triple(
                                    "\uD83D\uDC85 Lackierung/Werbung",
                                    nurLackierung
                                ) { onNurLackierungChange(!nurLackierung) }
                            )
                        )

                        ExpandableFilterGroup(
                            "Weitere Infos",
                            listOf(
                                Triple(
                                    "\uD83C\uDF10 Weblink",
                                    nurLink
                                ) { onNurLinkChange(!nurLink) },
                                Triple(
                                    "❗ Vermerk",
                                    nurVermerk
                                ) { onNurVermerkChange(!nurVermerk) },
                                Triple(
                                    "\uD83D\uDD1C Unvollständige Einträge",
                                    nurUnfertig
                                ) { onnurUnfertigChange(!nurUnfertig) },
                                Triple("Ohne Fremdeinträge", ohneFremd) {
                                    onOhneFremdChange(
                                        !ohneFremd
                                    )
                                }
                            )
                        )
                    }
                }
            }
        },
        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
            onSearch = { onSuchtextChange(eingabe) } // Suche erst bei Enter
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            cursorColor = MaterialTheme.colorScheme.primary,
            focusedLabelColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
fun FilterCheckbox(
    label: String,
    checked: Boolean,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        onClick = { onClick() },
        text = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = { onClick() }
                )
                Spacer(Modifier.width(8.dp))
                Text(label)
            }
        }
    )
}


fun Any.passtZurSuche(
    suchtext: String,
    nurFavoriten: Boolean,
    nurMitgefahren: Boolean,
    nurMitBild: Boolean,
    nurMitEigennamen: Boolean,
    nurAutonom: Boolean,
    nurHistorisch: Boolean,
    nurExperimentell: Boolean,
    nurMilitaer: Boolean,
    nurLackierung: Boolean,
    nurLink: Boolean,
    nurVermerk: Boolean,
    nurUnfertig: Boolean,
    ohneFremd: Boolean
): Boolean {

    val textOhneIdTags = this.toString()
        .replace(Regex("""id=\d+"""), "")
        .replace(Regex("""tags=.*?([,)])"""), "")
        .lowercase()

    fun passt(begriff: String): Boolean {
        return if (begriff.startsWith("#")) {
            val tagSuche = begriff.removePrefix("#").trim().lowercase()
            val tagsFeld = try {
                val property = this::class.memberProperties
                    .firstOrNull { it.name == "tags" } as? KProperty1<Any, *>
                property?.get(this)?.toString()?.lowercase() ?: ""
            } catch (_: Exception) {
                ""
            }
            tagsFeld.contains(tagSuche)
        } else {
            textOhneIdTags.contains(begriff.lowercase())
        }
    }

    val gruppen = suchtext
        .split(";")
        .map { gruppe ->
            gruppe.split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
        }
        .filter { it.isNotEmpty() }

    val textPasst = gruppen.all { gruppe ->
        gruppe.any { begriff ->
            when {
                begriff.startsWith("!") ->
                    !passt(begriff.removePrefix("!").trim())

                else ->
                    passt(begriff)
            }
        }
    }

    val favoritPasst = !nurFavoriten || this.getBoolFeld("favorit")
    val mitgefahrenPasst = !nurMitgefahren || this.getBoolFeld("mitgefahren")
    val bildPasst = !nurMitBild || this.getBildListe().isNotEmpty()
    val eigennamenPasst = !nurMitEigennamen || isEigennamen(this)
    val autonomPasst = !nurAutonom || this.getBoolFeld("autonom")
    val historischPasst = !nurHistorisch || this.getBoolFeld("historisch")
    val experimentellPasst = !nurExperimentell || this.getBoolFeld("experimentell")
    val militaerPasst = !nurMilitaer || this.getBoolFeld("militaer")
    val lackierungPasst = !nurLackierung || isLackierung(this)
    val linkPasst = !nurLink || isLink(this)
    val vermerkPasst = !nurVermerk || isVermerk(this)
    val unfertigPasst = !nurUnfertig || this.getBoolFeld("unfertig")
    val fremdPasst = !ohneFremd || !this.fremdeintrag

    return textPasst &&
            favoritPasst &&
            mitgefahrenPasst &&
            bildPasst &&
            eigennamenPasst &&
            historischPasst &&
            experimentellPasst &&
            militaerPasst &&
            autonomPasst &&
            lackierungPasst &&
            linkPasst &&
            vermerkPasst &&
            unfertigPasst &&
            fremdPasst
}

fun Any.getBoolFeld(feldname: String): Boolean {
    return try {
        val property =
            this::class.memberProperties.firstOrNull { it.name == feldname } as? KProperty1<Any, *>
        property?.get(this) as? Boolean ?: false
    } catch (_: Exception) {
        false
    }
}

fun LazyListScope.renderSection(
    title: String,
    allItems: List<Any>,
    filteredItems: List<Any>,
    expandedMap: MutableMap<String, Boolean>,
    onClick: (Any) -> Unit,
    onLongClick: (Any) -> Unit
) {
    if (filteredItems.isEmpty()) return

    val isExpanded = expandedMap[title] ?: true

    item {
        SectionHeader(
            title = title,
            count = filteredItems.size,
            expanded = isExpanded,
            onToggle = { expandedMap[title] = !isExpanded }
        )
    }

    if (!isExpanded) return

    fun isValidDateFormat(s: String): Boolean =
        Regex("""^(\d{2}\.\d{2}\.\d{4}|\d{2}\.\d{4}|\d{4})$""").matches(s)

    fun groupKey(item: Any): String =
        if (item is MitDatum) {
            val d = item.getDateFast()
            if (isValidDateFormat(d)) d else "Undatiert"
        } else {
            "Undatiert"
        }

    // Y: alle Einträge pro Datum (ohne Suche)
    val totalPerDate = allItems
        .groupBy { groupKey(it) }
        .mapValues { it.value.size }

    // X: gefilterte Einträge pro Datum (mit Suche)
    val groupedByDateFiltered = filteredItems
        .groupBy { groupKey(it) }
        .toSortedMap(
            compareByDescending<String> { key ->
                if (key == "Undatiert") "00000000" else key.toSortableDateKey()
            }
        )

    groupedByDateFiltered.forEach { (datum, eintraegeGefiltert) ->
        val total = totalPerDate[datum] ?: 0

        val countText =
            if (eintraegeGefiltert.size == total) {
                "$total ${if (total == 1) "Eintrag" else "Einträge"}"
            } else {
                "${eintraegeGefiltert.size} von $total Einträgen"
            }

        val weekday = if (datum != "Undatiert") datum.toWeekdayPrefix() else ""
        val displayDatum = if (weekday.isNotBlank()) "$weekday $datum" else datum

        item {
            Text(
                text = "$displayDatum ($countText)",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                ),
                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
            )
        }

        items(eintraegeGefiltert) { item ->
            ListItem(
                item = item,
                onClick = onClick,
                onLongClick = onLongClick
            )
        }
    }
}

fun Any.getLink(): String? = when (this) {
    is Luftverkehr -> this.link
    is Luftcargo -> this.link
    is Luftarbeit -> this.link
    is Drehfluegler -> this.link
    is Aerostaten -> this.link

    is Schiffe -> this.link
    is Frachtschiffe -> this.link
    is Arbeitsschiffe -> this.link
    is Traegerschiffe -> this.link
    is Uboote -> this.link

    is Eisenbahn -> this.link
    is Gueterzuege -> this.link
    is Arbeitszuege -> this.link

    is Stadtverkehr -> this.link
    is Busse -> this.link

    is Kleintransporter -> this.link
    is Strasse -> this.link
    is Motorrad -> this.link
    is Bikes -> this.link

    is Lkw -> this.link
    is Spezialisten -> this.link
    is Blaulicht -> this.link
    is Panzer -> this.link
    is Weltraum -> this.link

    is Achterbahnen -> this.link
    is Anderes -> this.link

    else -> null
}

@Composable
fun DetailDialog(
    detailText: String,
    detailItem: Any?,
    onDismiss: () -> Unit,
    onEdit: (Any) -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    val uriHandler = LocalUriHandler.current
    val link = detailItem?.getLink()
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 🌐 Weblink-Icon ganz links
                if (!link.isNullOrBlank()) {
                    val displayLink = link
                        .removePrefix("https://")
                        .removePrefix("http://")
                        .removePrefix("www.")
                    Box(
                        modifier = Modifier
                            .combinedClickable(
                                onClick = { uriHandler.openUri(link) },
                                onLongClick = {
                                    Toast.makeText(
                                        context,
                                        displayLink,
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            )
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Public,
                            contentDescription = "Weblink öffnen",
                            tint = Color(0xFF1122CC)
                        )
                    }
                }

                // Editieren
                if (detailItem != null) {
                    IconButton(
                        onClick = {
                            onEdit(detailItem)
                            onDismiss()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Bearbeiten",
                            tint = Color.Black
                        )
                    }
                }

                val scope = rememberCoroutineScope()

// Teilen
                IconButton(onClick = {
                    scope.launch {
                        val title = detailItem?.getGattung().orEmpty()
                        val fullText = buildString {
                            if (title.isNotBlank()) {
                                appendLine(title)
                                appendLine()
                            }
                            append(detailText)
                        }

                        // Bilder aus detailItem holen
                        val bilderUris = detailItem?.getBildListe()?.mapNotNull { bildEintrag ->

                            if (bildEintrag.startsWith("content://")) {
                                bildEintrag.toUri()
                            } else {
                                findImageUri(context, bildEintrag)
                            }

                        } ?: emptyList()

                        // Share-Intent erstellen
                        val shareIntent = Intent().apply {
                            action =
                                if (bilderUris.isNotEmpty()) Intent.ACTION_SEND_MULTIPLE else Intent.ACTION_SEND
                            type = if (bilderUris.isNotEmpty()) "image/*" else "text/plain"
                            putExtra(Intent.EXTRA_TEXT, fullText)
                            if (bilderUris.isNotEmpty()) {
                                putParcelableArrayListExtra(
                                    Intent.EXTRA_STREAM,
                                    ArrayList(bilderUris)
                                )
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                        }

                        context.startActivity(
                            Intent.createChooser(shareIntent, "Eintrag teilen")
                        )
                    }
                }) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Eintrag teilen",
                        tint = Color.Black
                    )
                }

                // Schließen
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Schließen",
                        tint = Color.Black
                    )
                }
            }
        },
        title = {
            Text(
                text = detailItem?.getGattung() ?: "",
                color = Color.Black
            )
        },
        text = {
            val scrollState = rememberScrollState()
            val uriHandler = LocalUriHandler.current
            Column(
                modifier = Modifier
                    .heightIn(max = 500.dp)
                    .verticalScroll(scrollState)
            ) {
                // 🖼️ Bilder
                val bilder = detailItem?.getBildListe() ?: emptyList()

                bilder.forEach { bildEintrag ->

                    val imageUri =
                        if (bildEintrag.startsWith("content://")) {
                            bildEintrag.toUri()
                        } else {
                            findImageUri(context, bildEintrag)
                        }

                    AsyncImage(
                        model = imageUri,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                }

                // 🌐 Links
                val annotatedText = buildAnnotatedString {
                    val regex = Regex("""https?://\S+""")
                    var lastIndex = 0
                    for (match in regex.findAll(detailText)) {
                        val start = match.range.first
                        val end = match.range.last + 1
                        append(detailText.substring(lastIndex, start))
                        val url = match.value
                        pushStringAnnotation(tag = "URL", annotation = url)
                        withStyle(
                            style = SpanStyle(
                                color = Color.Blue,
                                textDecoration = TextDecoration.Underline
                            )
                        ) {
                            val displayUrl = url
                                .removePrefix("https://")
                                .removePrefix("http://")
                                .removePrefix("www.")
                            append(displayUrl)
                        }
                        pop()
                        lastIndex = end
                    }
                    if (lastIndex < detailText.length) {
                        append(detailText.substring(lastIndex))
                    }
                }

                ClickableText(
                    text = annotatedText,
                    style = TextStyle(color = Color.Black),
                    onClick = { offset ->
                        annotatedText.getStringAnnotations("URL", offset, offset)
                            .firstOrNull()?.let { uriHandler.openUri(it.item) }
                    }
                )
            }
        },
        containerColor = Color.LightGray
    )
}


fun Any.getBildListe(): List<String> {
    return try {
        val prop = this::class.memberProperties.firstOrNull { it.name == "bild" }
        @Suppress("UNCHECKED_CAST")
        prop?.getter?.call(this) as? List<String> ?: emptyList()
    } catch (_: Exception) {
        emptyList()
    }
}


private fun modellTitel(
    hersteller: String,
    modell: String,
    gattung: String
): List<String> = when {
    hersteller.isNotBlank() && modell.isNotBlank() ->
        listOf(hersteller, modell)

    gattung.isNotBlank() && hersteller.isNotBlank() ->
        listOf(gattung, hersteller)

    gattung.isNotBlank() && modell.isNotBlank() ->
        listOf(gattung, modell)

    hersteller.isNotBlank() -> listOf(hersteller)
    modell.isNotBlank() -> listOf(modell)
    gattung.isNotBlank() -> listOf(gattung)
    else -> emptyList()
}


fun Any.getModellOrGattung(): String { // Titel für Lösch-Dialog
    val gattungMitPraefix = getGattung()

    val modell = when (this) {

        is Luftverkehr -> modellTitel(hersteller, modell, gattungMitPraefix)
        is Luftcargo -> modellTitel(hersteller, modell, gattungMitPraefix)
        is Luftarbeit -> modellTitel(hersteller, modell, gattungMitPraefix)
        is Drehfluegler -> modellTitel(hersteller, modell, gattungMitPraefix)

        is Aerostaten ->
            listOf(gattung, fahrzeugnummer)

        is Schiffe ->
            listOf(gattungMitPraefix, eigenname.ifBlank { fahrzeugnummer })

        is Frachtschiffe ->
            listOf(gattungMitPraefix, eigenname.ifBlank { fahrzeugnummer })

        is Arbeitsschiffe ->
            listOf(gattungMitPraefix, eigenname.ifBlank { fahrzeugnummer })

        is Traegerschiffe ->
            listOf(gattungMitPraefix, eigenname.ifBlank { fahrzeugnummer })

        is Uboote ->
            listOf(gattungMitPraefix, eigenname.ifBlank { fahrzeugnummer })

        is Eisenbahn ->
            listOf(hersteller, modell)

        is Gueterzuege ->
            listOf(hersteller, modell)

        is Arbeitszuege ->
            listOf(hersteller, modell)

        is Stadtverkehr -> when {
            hersteller.isNotBlank() && modell.isNotBlank() ->
                listOf(hersteller, modell)

            gattungMitPraefix.isNotBlank() && hersteller.isNotBlank() ->
                listOf(gattungMitPraefix, hersteller)

            gattungMitPraefix.isNotBlank() && modell.isNotBlank() ->
                listOf(gattungMitPraefix, modell)

            hersteller.isNotBlank() ->
                listOf(hersteller)

            modell.isNotBlank() ->
                listOf(modell)

            gattungMitPraefix.isNotBlank() ->
                listOf(gattungMitPraefix)

            else -> emptyList()
        }

        is Kleintransporter -> when {
            hersteller.isNotBlank() && modell.isNotBlank() ->
                listOf(hersteller, modell)

            gattungMitPraefix.isNotBlank() && hersteller.isNotBlank() ->
                listOf(gattungMitPraefix, hersteller)

            gattungMitPraefix.isNotBlank() && modell.isNotBlank() ->
                listOf(gattungMitPraefix, modell)

            hersteller.isNotBlank() ->
                listOf(hersteller)

            modell.isNotBlank() ->
                listOf(modell)

            gattungMitPraefix.isNotBlank() ->
                listOf(gattungMitPraefix)

            else -> emptyList()
        }

        is Strasse -> when {
            hersteller.isNotBlank() && modell.isNotBlank() ->
                listOf(hersteller, modell)

            gattungMitPraefix.isNotBlank() && hersteller.isNotBlank() ->
                listOf(gattungMitPraefix, hersteller)

            gattungMitPraefix.isNotBlank() && modell.isNotBlank() ->
                listOf(gattungMitPraefix, modell)

            hersteller.isNotBlank() ->
                listOf(hersteller)

            modell.isNotBlank() ->
                listOf(modell)

            gattungMitPraefix.isNotBlank() ->
                listOf(gattungMitPraefix)

            else -> emptyList()
        }

        is Motorrad -> when {
            hersteller.isNotBlank() && modell.isNotBlank() ->
                listOf(hersteller, modell)

            gattungMitPraefix.isNotBlank() && hersteller.isNotBlank() ->
                listOf(gattungMitPraefix, hersteller)

            gattungMitPraefix.isNotBlank() && modell.isNotBlank() ->
                listOf(gattungMitPraefix, modell)

            hersteller.isNotBlank() ->
                listOf(hersteller)

            modell.isNotBlank() ->
                listOf(modell)

            gattungMitPraefix.isNotBlank() ->
                listOf(gattungMitPraefix)

            else -> emptyList()
        }

        is Busse -> when {
            hersteller.isNotBlank() && modell.isNotBlank() ->
                listOf(hersteller, modell)

            gattungMitPraefix.isNotBlank() && hersteller.isNotBlank() ->
                listOf(gattungMitPraefix, hersteller)

            gattungMitPraefix.isNotBlank() && modell.isNotBlank() ->
                listOf(gattungMitPraefix, modell)

            hersteller.isNotBlank() ->
                listOf(hersteller)

            modell.isNotBlank() ->
                listOf(modell)

            gattungMitPraefix.isNotBlank() ->
                listOf(gattungMitPraefix)

            else -> emptyList()
        }

        is Bikes -> when {
            hersteller.isNotBlank() && modell.isNotBlank() ->
                listOf(hersteller, modell)

            gattungMitPraefix.isNotBlank() && hersteller.isNotBlank() ->
                listOf(gattungMitPraefix, hersteller)

            gattungMitPraefix.isNotBlank() && modell.isNotBlank() ->
                listOf(gattungMitPraefix, modell)

            hersteller.isNotBlank() ->
                listOf(hersteller)

            modell.isNotBlank() ->
                listOf(modell)

            gattungMitPraefix.isNotBlank() ->
                listOf(gattungMitPraefix)

            else -> emptyList()
        }

        is Lkw -> when {
            hersteller.isNotBlank() && modell.isNotBlank() ->
                listOf(hersteller, modell)

            gattungMitPraefix.isNotBlank() && hersteller.isNotBlank() ->
                listOf(gattungMitPraefix, hersteller)

            gattungMitPraefix.isNotBlank() && modell.isNotBlank() ->
                listOf(gattungMitPraefix, modell)

            hersteller.isNotBlank() ->
                listOf(hersteller)

            modell.isNotBlank() ->
                listOf(modell)

            gattungMitPraefix.isNotBlank() ->
                listOf(gattungMitPraefix)

            else -> emptyList()
        }

        is Spezialisten ->
            listOf(gattungMitPraefix, fahrzeugnummer.ifBlank { kfz })

        is Blaulicht ->
            listOf(gattungMitPraefix, fahrzeugnummer.ifBlank { kfz })

        is Panzer ->
            listOf(hersteller, modell)

        is Weltraum ->
            listOf(hersteller, modell)

        is Achterbahnen ->
            listOf(gattung, eigenname)

        is Anderes ->
            listOf(hersteller, modell)

        else -> emptyList()
    }
        .filter { it.isNotBlank() }
        .joinToString(" ")

    return modell.takeIf { it.isNotBlank() }
        ?: gattungMitPraefix.takeIf { it.isNotBlank() }
        ?: "Unbekannt"
}

@Composable
fun ContextMenu(
    showMenu: Boolean,
    selectedItem: Any?,
    db: AppDatabase,
    setShowMenu: (Boolean) -> Unit,
    setSelectedItem: (Any?) -> Unit,
    reloadData: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    var showQrDialog by remember { mutableStateOf(false) }
    var showConfirmDeleteDialog by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<Any?>(null) }

    // Bestätigungsdialog für das Löschen
    if (showConfirmDeleteDialog && itemToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                showConfirmDeleteDialog = false
                itemToDelete = null
            },
            confirmButton = {
                TextButton(onClick = {
                    showConfirmDeleteDialog = false
                    val item = itemToDelete
                    itemToDelete = null
                    setSelectedItem(null)

                    scope.launch(Dispatchers.IO) {
                        when (item) {
                            is Luftverkehr -> db.luftverkehrDao().delete(item)
                            is Luftcargo -> db.luftcargoDao().delete(item)
                            is Luftarbeit -> db.luftarbeitDao().delete(item)
                            is Drehfluegler -> db.drehflueglerDao().delete(item)
                            is Aerostaten -> db.aerostatenDao().delete(item)
                            is Schiffe -> db.schiffeDao().delete(item)
                            is Frachtschiffe -> db.frachtschiffeDao().delete(item)
                            is Arbeitsschiffe -> db.arbeitsschiffeDao().delete(item)
                            is Traegerschiffe -> db.traegerschiffeDao().delete(item)
                            is Uboote -> db.ubooteDao().delete(item)
                            is Eisenbahn -> db.eisenbahnDao().delete(item)
                            is Gueterzuege -> db.gueterzuegeDao().delete(item)
                            is Arbeitszuege -> db.arbeitszuegeDao().delete(item)
                            is Stadtverkehr -> db.stadtverkehrDao().delete(item)
                            is Busse -> db.busseDao().delete(item)
                            is Kleintransporter -> db.kleintransporterDao().delete(item)
                            is Strasse -> db.strasseDao().delete(item)
                            is Motorrad -> db.motorradDao().delete(item)
                            is Bikes -> db.bikesDao().delete(item)
                            is Lkw -> db.lkwDao().delete(item)
                            is Spezialisten -> db.spezialistenDao().delete(item)
                            is Blaulicht -> db.blaulichtDao().delete(item)
                            is Panzer -> db.panzerDao().delete(item)
                            is Weltraum -> db.weltraumDao().delete(item)
                            is Achterbahnen -> db.achterbahnenDao().delete(item)
                            is Anderes -> db.anderesDao().delete(item)
                        }
                        reloadData()
                    }
                }) {
                    Text("Ja, löschen", color = Color.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showConfirmDeleteDialog = false
                    itemToDelete = null
                }) {
                    Text("Abbrechen", color = Color.Black)
                }
            },
            title = {
                Text("Löschen bestätigen", color = Color.Black)
            },
            text = {
                Text(
                    text = run {
                        val name = itemToDelete?.getModellOrGattung()
                        if (name.isNullOrBlank() || name == "Aktion wählen") {
                            "Bist du sicher, dass du den Eintrag löschen möchtest?"
                        } else {
                            "Bist du sicher, dass du den Eintrag $name löschen möchtest?"
                        }
                    },
                    color = Color.Black
                )
            },
            containerColor = Color(0xFFD3D3D3)
        )
    }

    // Kontextmenü-Dialog
// QR-Code-Dialog
    if (showQrDialog && selectedItem != null) {

        val qrBitmap = remember(selectedItem) {
            val json = QrCodeHelper.createJson(selectedItem)
            QrCodeHelper.generateQrBitmap(json)
        }

        val name = selectedItem.getModellOrGattung()

        AlertDialog(
            onDismissRequest = {
                showQrDialog = false
            },
            confirmButton = {
                IconButton(
                    onClick = {
                        showQrDialog = false
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Schließen",
                        tint = Color.Black
                    )
                }
            },
            text = {
                Image(
                    bitmap = qrBitmap,
                    contentDescription = "QR-Code",
                    modifier = Modifier.size(280.dp)
                )
            },
            containerColor = Color.LightGray
        )
    }

// Kontextmenü-Dialog
    if (showMenu && selectedItem != null) {

        AlertDialog(
            onDismissRequest = {
                setShowMenu(false)
                setSelectedItem(null)
            },
            confirmButton = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // 1. QR-Code
                    IconButton(onClick = {
                        setShowMenu(false)
                        showQrDialog = true
                    }) {
                        Icon(
                            imageVector = Icons.Default.QrCode,
                            contentDescription = "QR-Code anzeigen",
                            tint = Color.Black
                        )
                    }

                    // 2. Kopieren
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            val clip = ClipData.newPlainText(
                                "label",
                                selectedItem.toString()
                            )
                            clipboard.setPrimaryClip(clip)
                            setShowMenu(false)
                        }) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Code kopieren",
                                tint = Color.Black
                            )
                        }

                        Text(
                            text = "(Code)",
                            color = Color.Black
                        )
                    }

                    // 3. Löschen
                    IconButton(onClick = {
                        itemToDelete = selectedItem
                        showConfirmDeleteDialog = true
                        setShowMenu(false)
                    }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Löschen",
                            tint = Color.Black
                        )
                    }

                    // 4. Schließen
                    IconButton(onClick = {
                        setShowMenu(false)
                        setSelectedItem(null)
                    }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Schließen",
                            tint = Color.Black
                        )
                    }
                }
            },
            dismissButton = {},
            title = {
                Text(
                    selectedItem.getModellOrGattung(),
                    color = Color.Black
                )
            },
            text = {
                Text(
                    "Wähle eine Aktion für den Eintrag aus",
                    color = Color.Black
                )
            },
            containerColor = Color.LightGray
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    count: Int,
    expanded: Boolean,
    onToggle: () -> Unit
) {

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(kategorienFarbenDB[title] ?: Gold)
                .clickable { onToggle() }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = buttonFarben[title] ?: GoldButton
            )

            Spacer(modifier = Modifier.width(6.dp))

            Icon(
                imageVector = if (expanded)
                    Icons.Default.ExpandLess
                else
                    Icons.Default.ExpandMore,
                contentDescription = if (expanded)
                    "Weniger anzeigen"
                else
                    "Mehr anzeigen",
                tint = Color.White
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}