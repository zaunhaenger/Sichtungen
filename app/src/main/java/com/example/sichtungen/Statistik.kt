@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.sichtungen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalConfiguration
import java.util.Locale
import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.sp
import com.example.sichtungen.ui.theme.DarkGray
import com.example.sichtungen.ui.theme.GoldButton
import com.example.sichtungen.ui.theme.Green

// Datenklasse für Statistik
data class KategorieStatistik(
    val name: String,
    val anzahl: Int,
    val prozentGesamt: Float,
    val mitgefahren: Int,
    val favorit: Int,
    val mitgefahrenProzent: Float?,
    val favoritProzent: Float?,
    val autonom: Int = 0,
    val experimentell: Int = 0,
    val historisch: Int = 0,
    val gattungen: Map<String, Int> = emptyMap(),
    val mitgefahrenFavorit: Int = 0,
    val mitgefahrenExperimentell: Int = 0,
    val mitgefahrenHistorisch: Int = 0,
    val mitgefahrenGattungen: Map<String, Int> = emptyMap()
)

fun formatValue(part: Int, total: Int, showPercent: Boolean): String {
    if (!showPercent) return "$part"

    if (part == 0 || total == 0) {
        return "0 %"
    }

    val percent = part.toFloat() * 100f / total.toFloat()
    val isInt = percent % 1f == 0f

    return if (isInt) {
        "${percent.toInt()} %"
    } else {
        String.format("%.1f %%", percent).replace('.', ',')
    }
}

private fun <T> berechneKuppelDurchschnitt(
    liste: List<T>,
    istLokbespannt: (T) -> Boolean,
    fahrzeugnummern: (T) -> String?
): Float {

    val einheitenProZug = liste
        .filter(istLokbespannt)
        .mapNotNull { eintrag ->
            fahrzeugnummern(eintrag)
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.size
                ?.takeIf { it > 0 }
        }

    if (einheitenProZug.isEmpty()) return 0f

    return einheitenProZug.average().toFloat()
}

@Composable
fun StatistikScreen(
    db: AppDatabase,
    navController: NavController
) {
    var statistik by remember { mutableStateOf<List<KategorieStatistik>>(emptyList()) }
    val gesamtEintraege = remember { mutableIntStateOf(0) }
    var kuppelDurchschnitt by remember { mutableFloatStateOf(0f) }
    var passagierDurchschnitt by remember { mutableFloatStateOf(0f) }
    var arbeitszugDurchschnitt by remember { mutableFloatStateOf(0f) }


    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val luftverkehr = db.luftverkehrDao().getAll()
            val luftcargo = db.luftcargoDao().getAll()
            val luftarbeit = db.luftarbeitDao().getAll()
            val drehfluegler = db.drehflueglerDao().getAll()
            val aerostaten = db.aerostatenDao().getAll()
            val schiffe = db.schiffeDao().getAll()
            val frachtschiffe = db.frachtschiffeDao().getAll()
            val arbeitsschiffe = db.arbeitsschiffeDao().getAll()
            val traegerschiffe = db.traegerschiffeDao().getAll()
            val uboote = db.ubooteDao().getAll()
            val eisenbahn = db.eisenbahnDao().getAll()
            val gueterzuege = db.gueterzuegeDao().getAll()
            val arbeitszuege = db.arbeitszuegeDao().getAll()
            val stadtverkehr = db.stadtverkehrDao().getAll()
            val busse = db.busseDao().getAll()
            val kleintransporter = db.kleintransporterDao().getAll()
            val strasse = db.strasseDao().getAll()
            val motorrad = db.motorradDao().getAll()
            val bikes = db.bikesDao().getAll()
            val lkw = db.lkwDao().getAll()
            val spezialisten = db.spezialistenDao().getAll()
            val blaulicht = db.blaulichtDao().getAll()
            val panzer = db.panzerDao().getAll()
            val weltraum = db.weltraumDao().getAll()
            val achterbahnen = db.achterbahnenDao().getAll()
            val anderes = db.anderesDao().getAll()

            val spnvKuppel = berechneKuppelDurchschnitt(
                stadtverkehr,
                { true }, // immer berücksichtigen
                { it.fahrzeugnummern }
            )

            val passagierKuppel = berechneKuppelDurchschnitt(
                eisenbahn,
                { !it.lokbespannt },
                { it.fahrzeugnummer }
            )

            val arbeitsKuppel = berechneKuppelDurchschnitt(
                arbeitszuege,
                { !it.lokbespannt },
                { it.fahrzeugnummer }
            )

            val daten = listOf(

                "Passagierflüge" to Pair(
                    luftverkehr.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    luftverkehr.map { it.gattung }
                ),
                "Frachtflüge" to Pair(
                    luftcargo.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    luftcargo.map { it.gattung }
                ),
                "Arbeitsflüge" to Pair(
                    luftarbeit.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    luftarbeit.map { it.gattung }
                ),
                "Drehflügler" to Pair(
                    drehfluegler.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    drehfluegler.map { it.gattung }
                ),
                "Aerostaten" to Pair(
                    aerostaten.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    aerostaten.map { it.gattung }
                ),
                "Passagierschiffe" to Pair(
                    schiffe.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    schiffe.map { it.gattung }
                ),
                "Frachtschiffe" to Pair(
                    frachtschiffe.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    frachtschiffe.map { it.gattung }
                ),
                "Arbeitsschiffe" to Pair(
                    arbeitsschiffe.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    arbeitsschiffe.map { it.gattung }
                ),
                "Trägerschiffe" to Pair(
                    traegerschiffe.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    traegerschiffe.map { it.gattung }
                ),
                "U-Boote" to Pair(
                    uboote.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    uboote.map { it.gattung }
                ),
                "Passagierzüge" to Pair(
                    eisenbahn.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    eisenbahn.map { it.gattung }
                ),
                "Güterzüge" to Pair(
                    gueterzuege.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    gueterzuege.map { it.gattung }
                ),
                "Arbeitszüge" to Pair(
                    arbeitszuege.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    arbeitszuege.map {
                            it.gattung
                    }
                ),
                "Städtischer SPNV" to Pair(
                    stadtverkehr.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    stadtverkehr.map { it.gattung }
                ),
                "Busse" to Pair(
                    busse.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    busse.map { it.gattung }
                ),
                "Kleintransporter" to Pair(
                    kleintransporter.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    kleintransporter.map { it.gattung }
                ),
                "Autos" to Pair(
                    strasse.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    strasse.map { it.gattung }
                ),
                "Motorräder" to Pair(
                    motorrad.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    motorrad.map { it.gattung }
                ),
                "Fahrräder" to Pair(
                    bikes.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    bikes.map {
                        if (it.motor) {
                            "E-${it.gattung}"
                        } else {
                            it.gattung
                        }
                    }
                ),
                "Lkw" to Pair(
                    lkw.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    lkw.map { it.gattung }
                ),
                "Spezialisten" to Pair(
                    spezialisten.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    spezialisten.map {
                        if (it.zweiwege) {
                            "Zweiwege-${it.gattung}"
                        } else {
                            it.gattung
                        }
                    }
                ),
                "Blaulicht" to Pair(
                    blaulicht.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    blaulicht.map {
                        if (it.zweiwege) {
                            "Zweiwege-${it.gattung}"
                        } else {
                            it.gattung
                        }
                    }
                ),
                "Panzer" to Pair(
                    panzer.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    panzer.map { it.gattung }
                ),
                "Raumfahrzeuge" to Pair(
                    weltraum.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    weltraum.map { it.gattung }
                ),
                "Achterbahnen" to Pair(
                    achterbahnen.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    achterbahnen.map { it.gattung }
                ),
                "Anderes" to Pair(
                    anderes.map {
                        Triple(
                            it.mitgefahren,
                            it.favorit,
                            Pair(it.experimentell, it.historisch),
                        )
                    },
                    anderes.map { it.gattung }
                )
            )

            val gesamt = daten.sumOf { it.second.second.size }

            val ergebnis = daten.map { (name, tripleAndGattung) ->
                val tripel = tripleAndGattung.first
                val gattungsListe = tripleAndGattung.second

                val gattungen = gattungsListe.groupingBy { it }.eachCount()

                val mitgefahrenGattungen = gattungsListe
                    .filterIndexed { index, _ -> tripel[index].first }
                    .groupingBy { it }
                    .eachCount()

                val anzahl = tripel.size

                val mitgefahren = tripel.count { it.first }
                val favorit = tripel.count { it.second }
                val experimentell = tripel.count { it.third.first }
                val historisch = tripel.count { it.third.second }

                KategorieStatistik(
                    name = name,
                    anzahl = anzahl,
                    prozentGesamt = anzahl * 100f / gesamt,
                    mitgefahren = mitgefahren,
                    favorit = favorit,
                    mitgefahrenProzent = if (anzahl > 0) mitgefahren * 100f / anzahl else null,
                    favoritProzent = if (anzahl > 0) favorit * 100f / anzahl else null,
                    experimentell = experimentell,
                    historisch = historisch,
                    gattungen = gattungen,
                    mitgefahrenFavorit = tripel.count { it.first && it.second },
                    mitgefahrenExperimentell = tripel.count { it.first && it.third.first },
                    mitgefahrenHistorisch = tripel.count { it.first && it.third.second },
                    mitgefahrenGattungen = mitgefahrenGattungen
                )
            }

            withContext(Dispatchers.Main) {
                kuppelDurchschnitt = spnvKuppel        // für Städtischer SPNV
                passagierDurchschnitt = passagierKuppel // für Passagierzüge
                arbeitszugDurchschnitt = arbeitsKuppel  // für Arbeitszüge

                statistik = ergebnis
                gesamtEintraege.intValue = gesamt
            }
        }
    }

    if (statistik.isEmpty()) {
        Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        StatistikScreenMitDonut(
            statistik = statistik,
            navController = navController,
            gesamtEintraege = gesamtEintraege.intValue,
            kuppelDurchschnitt = kuppelDurchschnitt,
            passagierDurchschnitt = passagierDurchschnitt,
            arbeitszugDurchschnitt = arbeitszugDurchschnitt
        )
    }
}

@Composable
private fun KuppelInfoText(
    durchschnitt: Float,
    bezeichnung: String = "Wagen"
) {
    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = if (durchschnitt > 1f) {
            "Durchschnittlich wurden ${
                String.format(Locale.GERMANY, "%.1f", durchschnitt)
            } $bezeichnung aneinandergekuppelt"
        } else {
            "Es wurden keine $bezeichnung gekuppelt"
        },
        fontStyle = FontStyle.Italic,
        color = Color.Gray,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
fun GattungsBalkenChart(
    gattungen: Map<String, Int>,
    farbe: Color
) {
    val density = LocalDensity.current

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val max = gattungen.values.maxOrNull()?.takeIf { it > 0 } ?: 1
        val total = gattungen.values.sum().takeIf { it > 0 } ?: 1

        Column(modifier = Modifier.fillMaxWidth()) {
            gattungen.entries
                .sortedByDescending { it.value }
                .take(40)
                .forEach { (gattungRaw, count) ->
                    val gattung = gattungRaw.takeIf { it.isNotBlank() } ?: "Ohne Gattung"
                    val percent = count * 100f / total
                    val barFraction = count.toFloat() / max
                    val percentText =
                        if (percent % 1f == 0f)
                            "${percent.toInt()} %"
                        else
                            String.format(Locale.GERMANY, "%.1f %%", percent)

                    val label = "$count / $percentText"

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                    ) {
                        // Linke Spalte: Gattungsname
                        Text(
                            gattung,
                            modifier = Modifier.width(180.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        // Rechte Spalte: Balken + Label
                        BoxWithConstraints(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            val availableWidthPx = constraints.maxWidth.toFloat()
                            val maxBarWidthPx = availableWidthPx * 1f
                            val barWidthPx = maxBarWidthPx * barFraction
                            val barWidthDp = with(density) { barWidthPx.toDp() }

                            SubcomposeLayout { innerConstraints ->
                                val textPlaceable = subcompose("label") {
                                    Text(label)
                                }[0].measure(innerConstraints)

                                val labelWidthPx = textPlaceable.width.toFloat()
                                val fitsOutside = barWidthPx + labelWidthPx + 16 < availableWidthPx

                                val barPlaceable = subcompose("bar") {
                                    Box(
                                        modifier = Modifier
                                            .height(18.dp)
                                            .width(barWidthDp)
                                            .background(
                                                farbe,
                                                shape = RoundedCornerShape(4.dp)
                                            ),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        if (!fitsOutside) {
                                            Text(
                                                text = label,
                                                color = Color.White,
                                                textAlign = TextAlign.End,
                                                modifier = Modifier
                                                    .padding(end = 4.dp)
                                                    .fillMaxWidth(),
                                                maxLines = 1,
                                                overflow = TextOverflow.Clip
                                            )
                                        }
                                    }
                                }[0].measure(innerConstraints)

                                val outsidePlaceables = if (fitsOutside) {
                                    subcompose("outside") {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(label)
                                    }.map { it.measure(innerConstraints) }
                                } else emptyList()

                                val height = maxOf(
                                    barPlaceable.height,
                                    textPlaceable.height
                                )

                                layout(availableWidthPx.toInt(), height) {
                                    var x = 0
                                    barPlaceable.placeRelative(x, 0)
                                    x += barPlaceable.width
                                    outsidePlaceables.forEach { p ->
                                        p.placeRelative(x, 0)
                                        x += p.width
                                    }
                                }
                            }
                        }
                    }
                }
        }
    }
}

@Composable
fun StatistikScreenMitDonut(
    statistik: List<KategorieStatistik>,
    navController: NavController,
    gesamtEintraege: Int,
    kuppelDurchschnitt: Float,
    passagierDurchschnitt: Float,
    arbeitszugDurchschnitt: Float
) {
    var nachSektor by remember { mutableStateOf(true) }
    var nurFahrzeuge by remember { mutableStateOf(false) }
    var nurMitfahrten by remember { mutableStateOf(false) }

    // Filterfunktion für Fahrzeuge
    val statistikGefiltert =
        if (nurFahrzeuge) statistik.filter { it.name in Kategorien.alle }
        else statistik

    val statistikBasis = statistikGefiltert.map { item ->
        if (nurMitfahrten) {
            item.copy(
                anzahl = item.mitgefahren,
                favorit = item.mitgefahrenFavorit,
                experimentell = item.mitgefahrenExperimentell,
                historisch = item.mitgefahrenHistorisch,
                gattungen = item.mitgefahrenGattungen
            )
        } else {
            item
        }
    }

    val gesamtAngezeigt = statistikBasis.sumOf { it.anzahl }

    val statistikMitProzent = statistikBasis.map { item ->
        item.copy(
            prozentGesamt = if (gesamtAngezeigt > 0)
                item.anzahl * 100f / gesamtAngezeigt
            else 0f
        )
    }

    // Safe combine-Funktion
    fun combine(
        name: String,
        daten: List<KategorieStatistik>,
        keys: List<String>
    ): KategorieStatistik? {
        val entries = daten.filter { it.name in keys }
        if (entries.isEmpty()) return null
        val anzahl = entries.sumOf { it.anzahl }
        return KategorieStatistik(
            name = name,
            anzahl = anzahl,
            prozentGesamt = anzahl * 100f / daten.sumOf { it.anzahl }.coerceAtLeast(1),
            mitgefahren = entries.sumOf { it.mitgefahren },
            favorit = entries.sumOf { it.favorit },
            mitgefahrenProzent = if (anzahl > 0) entries.sumOf { it.mitgefahren } * 100f / anzahl else null,
            favoritProzent = if (anzahl > 0) entries.sumOf { it.favorit } * 100f / anzahl else null,
            autonom = entries.sumOf { it.autonom },
            experimentell = entries.sumOf { it.experimentell },
            historisch = entries.sumOf { it.historisch },
            gattungen = entries.flatMap { it.gattungen.entries }.groupingBy { it.key }
                .fold(0) { acc, e -> acc + e.value }
        )
    }

    val statistikAngezeigt = if (nachSektor) {
        listOfNotNull(
            combine(
                "Luft- und Raumverkehr",
                statistikMitProzent,
                listOf("Passagierflüge", "Frachtflüge", "Arbeitsflüge", "Drehflügler", "Aerostaten", "Raumfahrzeuge")
            ),
            combine(
                "Schiffe",
                statistikMitProzent,
                listOf("Passagierschiffe", "Frachtschiffe", "Arbeitsschiffe", "Trägerschiffe", "U-Boote")
            ),
            combine(
                "Eisenbahn",
                statistikMitProzent,
                listOf("Passagierzüge", "Güterzüge", "Arbeitszüge")
            ),
            combine("Städtischer ÖPNV",
                statistikMitProzent,
                listOf("Städtischer SPNV", "Busse")),
            combine(
                "Straße Individual",
                statistikMitProzent,
                listOf("Kleintransporter", "Autos", "Motorräder", "Fahrräder")
            ),
            combine(
                "Nutzfahrzeuge",
                statistikMitProzent,
                listOf("Spezialisten", "Lkw", "Blaulicht", "Panzer")
            ),
            combine("Anderes",
                statistikMitProzent,
                listOf("Achterbahnen", "Anderes"))
        )
    }
    else statistikMitProzent

    val colors = statistikAngezeigt.map { kategorienFarben[it.name] ?: Color.LightGray }

    val totalFavorit = statistikAngezeigt.sumOf { it.favorit }
    val totalMitgefahren = statistikAngezeigt.sumOf { it.mitgefahren }
    val totalAutonom = statistikAngezeigt.sumOf { it.autonom }
    val totalExperimentell = statistikAngezeigt.sumOf { it.experimentell }
    val totalHistorisch = statistikAngezeigt.sumOf { it.historisch }

    val autonomCount = totalAutonom
    val data = statistikAngezeigt.map { it.anzahl.toFloat() }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    var showPercent by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            if (!isLandscape) {
                TopAppBar(
                    title = { Text("Statistik", color = Color.White) },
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
                        containerColor = Color(0xFF8B7500),
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White
                    )
                )
            }
        },
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Verteilung nach ${if (nachSektor) "Sektoren" else "Kategorien"}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                DonutChart(
                    data = data,
                    colors = colors,
                    favoritCount = totalFavorit,
                    mitgefahrenCount = totalMitgefahren,
                    gesamtEintraege = statistikAngezeigt.sumOf { it.anzahl },
                    experimentellCount = totalExperimentell,
                    historischCount = totalHistorisch,
                    showPercent = showPercent
                )

                Spacer(modifier = Modifier.height(24.dp))

                val buttonFarbe = if (nurMitfahrten) Green else GoldButton
                val textFarbe = if (nurMitfahrten) Color.White else DarkGray

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 8.dp)
                ) {
                    // Prozent / Zahlen – jetzt ganz links
                    Button(
                        onClick = { showPercent = !showPercent },
                        modifier = Modifier
                            .weight(0.9f)
                            .height(48.dp),
                        shape = RoundedCornerShape(
                            topStart = 50.dp,
                            bottomStart = 50.dp
                        ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = buttonFarbe
                        )
                    ) {
                        Text(
                            if (showPercent) "In Zahlen" else "In Prozent",
                            color = textFarbe,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }

                    // Kategorie / Sektor
                    Button(
                        onClick = { nachSektor = !nachSektor },
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp),
                        shape = RoundedCornerShape(0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = buttonFarbe
                        )
                    ) {
                        Text(
                            if (nachSektor) "Details nach Kategorie"
                            else "Details nach Sektor",
                            color = textFarbe,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }

                    // Alles / Mitgereist – jetzt ganz rechts
                    Button(
                        onClick = { nurMitfahrten = !nurMitfahrten },
                        modifier = Modifier
                            .weight(0.8f)
                            .height(48.dp),
                        shape = RoundedCornerShape(
                            topEnd = 50.dp,
                            bottomEnd = 50.dp
                        ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = buttonFarbe
                        )
                    ) {
                        Text(
                            if (nurMitfahrten) "Alles" else "Mitgereist",
                            color = textFarbe,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                }

                statistikAngezeigt.forEachIndexed { index, item ->
                    var expanded by remember { mutableStateOf(false) }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .background(Color(0x10FFFFFF), shape = RoundedCornerShape(8.dp))
                            .clickable(
                                enabled = item.anzahl > 0,
                                onClick = { expanded = !expanded }
                            )
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Linke Seite: Name + Gesamtanzahl / Prozent (zweizeilig)
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                // Name oben fett
                                Text(
                                    text = item.name,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                // Zahl / Prozent unten
                                val prozentText =
                                    if (item.prozentGesamt % 1.0 == 0.0)
                                        String.format(Locale.GERMANY, "%.0f", item.prozentGesamt)
                                    else
                                        String.format(Locale.GERMANY, "%.1f", item.prozentGesamt)

                                Text(
                                    text = if (item.anzahl == 0)
                                        "Keine Einträge"
                                    else
                                        "${item.anzahl} Einträge / $prozentText%",
                                    fontWeight = FontWeight.Normal,
                                    color = if (item.anzahl == 0) Color.Gray else Color.White
                                )
                            }

                            // Rechte Seite: Zwei Spalten für Emojis und Werte
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                // Erste Spalte: Mitgefahren + Experimentell
                                Column(
                                    horizontalAlignment = Alignment.Start,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        "✅ ${
                                            formatValue(
                                                item.mitgefahren,
                                                item.anzahl,
                                                showPercent
                                            )
                                        }",
                                        color = if (item.mitgefahren == 0) Color.Gray else Color.Unspecified
                                    )
                                    Text(
                                        "📐 ${
                                            formatValue(
                                                item.experimentell,
                                                item.anzahl,
                                                showPercent
                                            )
                                        }",
                                        color = if (item.experimentell == 0) Color.Gray else Color.Unspecified
                                    )
                                }

                                // Zweite Spalte: Favorit + Historisch
                                Column(
                                    horizontalAlignment = Alignment.Start,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        "🔥 ${formatValue(item.favorit, item.anzahl, showPercent)}",
                                        color = if (item.favorit == 0) Color.Gray else Color.Unspecified
                                    )
                                    Text(
                                        "🎩 ${
                                            formatValue(
                                                item.historisch,
                                                item.anzahl,
                                                showPercent
                                            )
                                        }",
                                        color = if (item.historisch == 0) Color.Gray else Color.Unspecified
                                    )
                                }
                            }
                        }

                        // Eingeklappter Zustand: nur Details
                        AnimatedVisibility(visible = expanded) {
                            Column {
                                Spacer(modifier = Modifier.height(8.dp))

                                GattungsBalkenChart(
                                    gattungen = item.gattungen,
                                    farbe = colors[index]
                                )

                                when (item.name) {
                                    "Städtischer SPNV" -> KuppelInfoText(kuppelDurchschnitt) // bleibt Wagen
                                    "Passagierzüge" -> KuppelInfoText(passagierDurchschnitt, "Triebzüge")
                                    "Arbeitszüge" -> KuppelInfoText(arbeitszugDurchschnitt, "Triebzüge")
                                }
                            }
                        }
                    }
                }
            }
        })
}


@Composable
fun DonutChart(
    data: List<Float>,
    colors: List<Color>,
    modifier: Modifier = Modifier.size(250.dp),
    strokeWidth: Float = 60f,
    favoritCount: Int,
    mitgefahrenCount: Int,
    gesamtEintraege: Int,
    experimentellCount: Int,
    historischCount: Int,
    showPercent: Boolean
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val rawTotal = data.sum()
            val totalForCalc = if (rawTotal == 0f) 1f else rawTotal
            val center = Offset(size.width / 2, size.height / 2)
            val radius = size.minDimension / 2 - strokeWidth / 2

            var startAngle = -90f
            data.forEachIndexed { index, value ->
                val sweepAngle = (value / totalForCalc) * 360f
                drawArc(
                    color = colors.getOrNull(index) ?: Color.DarkGray,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )
                startAngle += sweepAngle
            }

            drawContext.canvas.nativeCanvas.apply {
                val paint = android.graphics.Paint().apply {
                    color = android.graphics.Color.WHITE
                    textAlign = android.graphics.Paint.Align.CENTER
                    textSize = size.minDimension / 12
                    isFakeBoldText = true
                    alpha = 255
                }

                val centerY = center.y
                val lineHeight = 90f

                val lines = listOf(
                    "🔥 ${formatValue(favoritCount, gesamtEintraege, showPercent)}",
                    "✅ ${formatValue(mitgefahrenCount, gesamtEintraege, showPercent)}",
                    when (gesamtEintraege) {
                        0 -> "0 Einträge"
                        1 -> "1 Eintrag"
                        else -> "$gesamtEintraege Einträge"
                    },
                    "\uD83D\uDCD0 ${
                        formatValue(
                            experimentellCount,
                            gesamtEintraege,
                            showPercent
                        )
                    }",
                    "\uD83C\uDFA9 ${
                        formatValue(
                            historischCount,
                            gesamtEintraege,
                            showPercent
                        )
                    }"
                )

                val totalHeight = lines.size * lineHeight
                var yPos = centerY - totalHeight / 2 + lineHeight / 2

                for (line in lines) {
                    drawText(line, center.x, yPos, paint)
                    yPos += lineHeight
                }
            }
        }
    }
}