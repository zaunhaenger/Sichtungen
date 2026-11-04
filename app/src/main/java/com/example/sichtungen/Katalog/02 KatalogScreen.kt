package com.example.sichtungen.Katalog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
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
import com.example.sichtungen.NavRoute
import kotlin.collections.orEmpty
import kotlin.text.isNotBlank

private fun String?.norm(): String =
    this.orEmpty().trim().lowercase()

private fun Any.gattungKatalog(): String = when (this) {
    is Luftverkehr -> gattung
    is Luftcargo -> gattung
    is Luftarbeit -> gattung
    is Drehfluegler -> gattung
    is Aerostaten -> gattung
    is Schiffe -> gattung
    is Frachtschiffe -> gattung
    is Arbeitsschiffe -> gattung
    is Traegerschiffe -> gattung
    is Uboote -> gattung
    is Eisenbahn -> gattung
    is Gueterzuege -> gattung
    is Arbeitszuege -> gattung
    is Stadtverkehr -> gattung
    is Busse -> gattung
    is Kleintransporter -> gattung
    is Strasse -> gattung
    is Motorrad -> gattung
    is Bikes -> gattung
    is Lkw -> gattung
    is Spezialisten -> gattung
    is Blaulicht -> gattung
    is Panzer -> gattung
    is Weltraum -> gattung
    is Achterbahnen -> gattung
    is Anderes -> gattung
    else -> "?"
}

private fun Any.betreiberKatalog(): String? = when (this) {
    is Luftverkehr -> betreiber
    is Luftcargo -> betreiber
    is Luftarbeit -> betreiber
    is Drehfluegler -> betreiber
    is Aerostaten -> betreiber
    is Schiffe -> betreiber
    is Frachtschiffe -> betreiber
    is Arbeitsschiffe -> betreiber
    is Traegerschiffe -> betreiber
    is Uboote -> betreiber
    is Eisenbahn -> betreiber
    is Gueterzuege -> betreiber
    is Arbeitszuege -> betreiber
    is Stadtverkehr -> betreiber
    is Busse -> betreiber
    is Kleintransporter -> betreiber
    is Strasse -> betreiber
    is Motorrad -> betreiber
    is Bikes -> betreiber
    is Lkw -> betreiber
    is Spezialisten -> betreiber
    is Blaulicht -> betreiber
    is Panzer -> betreiber
    is Weltraum -> betreiber
    is Achterbahnen -> betreiber
    is Anderes -> betreiber
    else -> null
}

private fun Any.exFahrzeugnummerKatalog(): String? = when (this) {
    is Luftverkehr -> exfahrzeugnummer
    is Luftcargo -> exfahrzeugnummer
    is Luftarbeit -> exfahrzeugnummer
    is Drehfluegler -> exfahrzeugnummer
    is Aerostaten -> exfahrzeugnummer
    is Schiffe -> exfahrzeugnummer
    is Frachtschiffe -> exfahrzeugnummer
    is Arbeitsschiffe -> exfahrzeugnummer
    is Traegerschiffe -> exfahrzeugnummer
    is Uboote -> exfahrzeugnummer
    is Eisenbahn -> exfahrzeugnummer
    is Gueterzuege -> exfahrzeugnummer
    is Arbeitszuege -> exfahrzeugnummer
    is Stadtverkehr -> exfahrzeugnummer
    is Busse -> exfahrzeugnummer
    is Kleintransporter -> exfahrzeugnummer
    is Strasse -> exfahrzeugnummer
    is Motorrad -> exfahrzeugnummer
    is Bikes -> exfahrzeugnummer
    is Lkw -> exfahrzeugnummer
    is Spezialisten -> exfahrzeugnummer
    is Blaulicht -> exfahrzeugnummer
    is Panzer -> exfahrzeugnummer
    is Weltraum -> exfahrzeugnummer
    is Anderes -> exfahrzeugnummer
    else -> null
}

private fun Any.exBetreiberKatalog(): String? = when (this) {
    is Luftverkehr -> exbetreiber
    is Luftcargo -> exbetreiber
    is Luftarbeit -> exbetreiber
    is Drehfluegler -> exbetreiber
    is Aerostaten -> exbetreiber
    is Schiffe -> exbetreiber
    is Frachtschiffe -> exbetreiber
    is Arbeitsschiffe -> exbetreiber
    is Traegerschiffe -> exbetreiber
    is Uboote -> exbetreiber
    is Eisenbahn -> exbetreiber
    is Gueterzuege -> exbetreiber
    is Arbeitszuege -> exbetreiber
    is Stadtverkehr -> exbetreiber
    is Busse -> exbetreiber
    is Kleintransporter -> exbetreiber
    is Strasse -> exbetreiber
    is Motorrad -> exbetreiber
    is Bikes -> exbetreiber
    is Lkw -> exbetreiber
    is Spezialisten -> exbetreiber
    is Blaulicht -> exbetreiber
    is Panzer -> exbetreiber
    is Weltraum -> exbetreiber
    is Achterbahnen -> exbetreiber
    is Anderes -> exbetreiber
    else -> null
}

private fun Any.istMitgefahrenKatalog(): Boolean = when (this) {
    is Luftverkehr -> mitgefahren
    is Luftcargo -> mitgefahren
    is Luftarbeit -> mitgefahren
    is Drehfluegler -> mitgefahren
    is Aerostaten -> mitgefahren
    is Schiffe -> mitgefahren
    is Frachtschiffe -> mitgefahren
    is Arbeitsschiffe -> mitgefahren
    is Traegerschiffe -> mitgefahren
    is Uboote -> mitgefahren
    is Eisenbahn -> mitgefahren
    is Gueterzuege -> mitgefahren
    is Arbeitszuege -> mitgefahren
    is Stadtverkehr -> mitgefahren
    is Busse -> mitgefahren
    is Kleintransporter -> mitgefahren
    is Strasse -> mitgefahren
    is Motorrad -> mitgefahren
    is Bikes -> mitgefahren
    is Lkw -> mitgefahren
    is Spezialisten -> mitgefahren
    is Blaulicht -> mitgefahren
    is Panzer -> mitgefahren
    is Weltraum -> mitgefahren
    is Achterbahnen -> mitgefahren
    is Anderes -> mitgefahren
    else -> false
}

@Composable
fun KatalogScreen(
    db: AppDatabase,
    navController: NavController
) {

    var selectedId by remember { mutableStateOf<String?>(null) }
    var selectedCategory by remember { mutableStateOf<Any?>(null) }
    var selectedOperator by remember { mutableStateOf<String?>(null) }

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

    var searchQuery by remember { mutableStateOf("") }
    var nurMitgereist by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
            luftverkehre = db.luftverkehrDao().getAll()
            luftcargo = db.luftcargoDao().getAll()
            luftarbeit = db.luftarbeitDao().getAll()
            drehfluegler = db.drehflueglerDao().getAll()
            aerostaten = db.aerostatenDao().getAll()
            schiffe = db.schiffeDao().getAll()
            frachtschiffe = db.frachtschiffeDao().getAll()
            arbeitsschiffe = db.arbeitsschiffeDao().getAll()
            traegerschiffe = db.traegerschiffeDao().getAll()
            uboote = db.ubooteDao().getAll()
            eisenbahnen = db.eisenbahnDao().getAll()
            gueterzuege = db.gueterzuegeDao().getAll()
            arbeitszuege = db.arbeitszuegeDao().getAll()
            stadtverkehr = db.stadtverkehrDao().getAll()
            busse = db.busseDao().getAll()
            kleintransporter = db.kleintransporterDao().getAll()
            strasse = db.strasseDao().getAll()
            motorrad = db.motorradDao().getAll()
            bikes = db.bikesDao().getAll()
            lkw = db.lkwDao().getAll()
            spezialisten = db.spezialistenDao().getAll()
            blaulicht = db.blaulichtDao().getAll()
            panzer = db.panzerDao().getAll()
            weltraum = db.weltraumDao().getAll()
            achterbahnen = db.achterbahnenDao().getAll()
            anderes = db.anderesDao().getAll()
    }

    val fahrzeuge = remember(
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
        searchQuery,
        nurMitgereist
    ) {
        val gruppiert = mutableListOf<Pair<String, Any>>()

        fun getUniqueKey(sample: Any, id: String): String {
            val currentId = id.trim()
            val currentOp = sample.betreiberKatalog().orEmpty().trim()
            val exId = sample.exFahrzeugnummerKatalog().orEmpty().trim()
            val exOp = sample.exBetreiberKatalog().orEmpty().trim()

            val keyId = currentId.ifBlank { exId }
            val keyOp = currentOp.ifBlank { exOp }

            return "$keyId@$keyOp"
        }

        fun <T : Any> addIfValid(list: List<T>, fields: (T) -> List<String?>) {
            list.forEach { item ->
                if (nurMitgereist && !item.istMitgefahrenKatalog()) return@forEach

                val values = fields(item).filterNotNull()
                val match = values.any { it.contains(searchQuery, ignoreCase = true) }
                if (match) {
                    // ID(s) wie bisher extrahieren
                    val ids = values.firstOrNull()
                        ?.split(",")
                        ?.map { it.trim() }
                        ?.filter { it.isNotBlank() }

                    if (!searchQuery.isBlank() && ids != null) {

                        // Prüfen: ist die Suche eine reine Nummer?
                        val idMatch = ids.filter {
                            it.equals(searchQuery.trim(), ignoreCase = true)
                        }

                        if (idMatch.isNotEmpty()) {
                            // Nur passende ID übernehmen
                            idMatch.forEach { gruppiert.add(it to item as Any) }
                        } else {
                            // Suche war z.B. Gattung oder Ort → alle IDs anzeigen
                            ids.forEach { gruppiert.add(it to item as Any) }
                        }

                    } else {
                        ids?.forEach { gruppiert.add(it to item as Any) }
                    }
                }
            }
        }

        addIfValid(luftverkehre) {
            val id = it.kennzeichen
                .takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                it.gattung,
                it.hersteller,
                it.modell,
                it.flugnummer,
                it.ort,
                it.position,
                it.betreiber,
                it.eigenname,
                it.bauform,
                it.vermerk
            )
        }

        addIfValid(luftcargo) {
            val id = it.kennzeichen
                .takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                it.gattung,
                it.hersteller,
                it.modell,
                it.flugnummer,
                it.ort,
                it.position,
                it.betreiber,
                it.eigenname,
                it.bauform,
                it.fracht,
                it.vermerk
            )
        }

        addIfValid(luftarbeit) {
            val id = it.kennzeichen
                .takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                it.gattung,
                it.hersteller,
                it.modell,
                it.flugnummer,
                it.ort,
                it.position,
                it.betreiber,
                it.eigenname,
                it.bauform,
                it.vermerk
            )
        }

        addIfValid(drehfluegler) {
            val id = it.kennzeichen
                .takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                it.gattung,
                it.hersteller,
                it.modell,
                it.ort,
                it.flugnummer,
                it.position,
                it.betreiber,
                it.eigenname,
                it.bauform,
                it.vermerk
            )
        }

        addIfValid(aerostaten) {
            val id = it.kennzeichen
                .takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                it.gattung,
                it.hersteller,
                it.modell,
                it.ort,
                it.flugnummer,
                it.position,
                it.betreiber,
                it.eigenname,
                it.bauform,
                it.vermerk
            )
        }

        addIfValid(schiffe) {
            val id = it.fahrzeugnummer
                .takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                id,
                it.gattung,
                it.hersteller,
                it.ort,
                it.position,
                it.klasse,
                it.betreiber,
                it.verbund,
                it.eigenname,
                it.bauform,
                it.vermerk
            )
        }

        addIfValid(frachtschiffe) {
            val id = it.fahrzeugnummer
                .takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                id,
                it.gattung,
                it.hersteller,
                it.ort,
                it.position,
                it.klasse,
                it.betreiber,
                it.eigenname,
                it.bauform,
                it.fracht,
                it.vermerk
            )
        }

        addIfValid(arbeitsschiffe) {
            val id = it.fahrzeugnummer
                .takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                id,
                it.gattung,
                it.hersteller,
                it.ort,
                it.position,
                it.klasse,
                it.betreiber,
                it.eigenname,
                it.bauform,
                it.vermerk
            )
        }

        addIfValid(traegerschiffe) {
            val id = it.fahrzeugnummer
                .takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                id,
                it.gattung,
                it.hersteller,
                it.ort,
                it.position,
                it.klasse,
                it.betreiber,
                it.eigenname,
                it.bauform,
                it.vermerk
            )
        }

        addIfValid(uboote) {
            val id = it.fahrzeugnummer
                .takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                id,
                it.gattung,
                it.hersteller,
                it.ort,
                it.position,
                it.klasse,
                it.betreiber,
                it.eigenname,
                it.bauform,
                it.vermerk
            )
        }

        addIfValid(eisenbahnen) {
            val id = it.fahrzeugnummer
                .takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                id,
                it.gattung,
                it.hersteller,
                it.modell,
                it.ort,
                it.position,
                it.zugnummer,
                it.betreiber,
                it.fahrzeughalter,
                it.verbund,
                it.eigenname,
                it.stromsystem,
                it.vermerk
            )
        }

        addIfValid(gueterzuege) {
            val id = it.fahrzeugnummer
                .takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                it.gattung,
                it.hersteller,
                it.modell,
                it.ort,
                it.position,
                it.zugnummer,
                it.betreiber,
                it.fahrzeughalter,
                it.eigenname,
                it.stromsystem,
                it.vermerk
            )
        }

        addIfValid(arbeitszuege) {
            val id = it.fahrzeugnummer
                .takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                it.gattung,
                it.hersteller,
                it.modell,
                it.ort,
                it.position,
                it.betreiber,
                it.fahrzeughalter,
                it.eigenname,
                it.stromsystem,
                it.vermerk
            )
        }

        addIfValid(stadtverkehr) {
            val id = it.fahrzeugnummern
                .takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                it.gattung,
                it.hersteller,
                it.modell,
                it.ort,
                it.position,
                it.betreiber,
                it.verbund,
                it.eigenname,
                it.stromsystem,
                it.vermerk
            )
        }


        addIfValid(busse) {
            val id = it.fahrzeugnummer
                .takeIf(String::isNotBlank)
                ?: it.kfz.takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                it.gattung,
                it.hersteller,
                it.modell,
                it.ort,
                it.position,
                it.betreiber,
                it.verbund,
                it.eigenname,
                it.vermerk
            )
        }

        addIfValid(kleintransporter) {
            val id = it.fahrzeugnummer
                .takeIf(String::isNotBlank)
                ?: it.kfz.takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                it.gattung,
                it.hersteller,
                it.modell,
                it.fracht,
                it.ort,
                it.position,
                it.betreiber,
                it.vermerk
            )
        }

        addIfValid(strasse) {
            val id = it.fahrzeugnummer
                .takeIf(String::isNotBlank)
                ?: it.kfz.takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                it.gattung,
                it.hersteller,
                it.modell,
                it.ort,
                it.position,
                it.betreiber,
                it.vermerk
            )
        }

        addIfValid(bikes) {
            val id = it.fahrzeugnummer
                .takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                it.gattung,
                it.hersteller,
                it.seriennummer,
                it.modell,
                it.ort,
                it.position,
                it.betreiber,
                it.eigenname,
                it.bauform,
                it.fracht,
                it.vermerk
            )
        }

        addIfValid(lkw) {
            val id = it.fahrzeugnummer
                .takeIf(String::isNotBlank)
                ?: it.kfz.takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                it.modell,
                it.gattung,
                it.hersteller,
                it.fracht,
                it.ort,
                it.position,
                it.betreiber,
                it.vermerk
            )
        }

        addIfValid(spezialisten) {
            val id = it.fahrzeugnummer
                .takeIf(String::isNotBlank)
                ?: it.kfz.takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                it.modell,
                it.gattung,
                it.hersteller,
                it.ort,
                it.position,
                it.betreiber,
                it.vermerk
            )
        }

        addIfValid(blaulicht) {
            val id = it.fahrzeugnummer
                .takeIf(String::isNotBlank)
                ?: it.kfz.takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                it.modell,
                it.gattung,
                it.hersteller,
                it.ort,
                it.position,
                it.betreiber,
                it.vermerk
            )
        }

        addIfValid(panzer) {
            val id = it.fahrzeugnummer
                .takeIf(String::isNotBlank)
                ?: it.kfz.takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                it.gattung,
                it.hersteller,
                it.modell,
                it.ort,
                it.position,
                it.betreiber,
                it.vermerk
            )
        }

        addIfValid(weltraum) {
            val id = it.fahrzeugnummer
                .takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                it.gattung,
                it.hersteller,
                it.modell,
                it.ort,
                it.position,
                it.betreiber,
                it.eigenname,
                it.vermerk
            )
        }

        addIfValid(achterbahnen) {
            val id = it.fahrzeugnummer
                .takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                it.eigenname,
                it.gattung,
                it.hersteller,
                it.modell,
                it.ort,
                it.position,
                it.betreiber,
                it.vermerk
            )
        }

        addIfValid(anderes) {
            val id = it.fahrzeugnummer
                .takeIf(String::isNotBlank)
                ?: it.kfz.takeIf(String::isNotBlank)
                ?: it.eigenname

            listOfNotNull(
                id,
                it.gattung,
                it.hersteller,
                it.modell,
                it.ort,
                it.position,
                it.betreiber,
                it.eigenname,
                it.seriennummer,
                it.vermerk
            )
        }

        gruppiert
            .groupBy { (id, sample) -> getUniqueKey(sample, id) }
            .map { (key, list) ->
                val id = key.substringBefore("@").split("|").last() // letzte ist aktuelle Nummer
                id to list.first().second
            }
            .filterNot { (id, _) ->
                val clean = id.replace(" ", "").uppercase()
                clean.contains(Regex("\\?+")) || clean.contains(Regex("X{3,}"))
            }
            .sortedWith(
                compareBy(
                    { (_, sample) -> sample::class.simpleName },
                    { (id, _) -> id.toIntOrNull() ?: Int.MAX_VALUE },
                    { (id, _) -> id }
                )
            )
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(top = 42.dp, start = 8.dp, end = 8.dp)
    ) {
        SearchField(
            suchtext = searchQuery,
            onSuchtextChange = { searchQuery = it },
            nurMitgereist = nurMitgereist,
            onNurMitgereistChange = { nurMitgereist = it }
        )

        Spacer(Modifier.height(12.dp))
        Text("Gefundene Fahrzeuge: ${fahrzeuge.size}", Modifier.padding(4.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 180.dp),
            contentPadding = PaddingValues(4.dp)
        ) {
            items(fahrzeuge) { (id, sample) ->
                val gattung = sample.gattungKatalog()

                val mitgefahrenCount = when (sample) {
                    is Luftverkehr -> luftverkehre.count { (it.kennzeichen == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.mitgefahren }
                    is Luftcargo -> luftcargo.count { (it.kennzeichen == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.mitgefahren }
                    is Luftarbeit -> luftarbeit.count { (it.kennzeichen == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.mitgefahren }
                    is Drehfluegler -> drehfluegler.count { (it.kennzeichen == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.mitgefahren }
                    is Aerostaten -> aerostaten.count { (it.kennzeichen == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.mitgefahren }
                    is Schiffe -> schiffe.count { (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.mitgefahren }
                    is Frachtschiffe -> frachtschiffe.count { (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.mitgefahren }
                    is Arbeitsschiffe -> arbeitsschiffe.count { (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.mitgefahren }
                    is Traegerschiffe -> traegerschiffe.count { (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.mitgefahren }
                    is Uboote -> uboote.count { (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.mitgefahren }
                    is Eisenbahn -> eisenbahnen.count {
                        (
                                it.fahrzeugnummer
                                    .split(",")
                                    .any { n -> n.norm() == id.norm() }
                                        || it.eigenname.trim().lowercase() == id.trim()
                                    .lowercase()
                                )
                                && it.betreiber == sample.betreiber
                                && it.mitgefahren
                    }

                    is Gueterzuege -> gueterzuege.count {
                        it.fahrzeugnummer.split(",").map(String::trim)
                            .contains(id) && it.betreiber == sample.betreiber && it.mitgefahren
                    }

                    is Arbeitszuege -> arbeitszuege.count {
                        it.fahrzeugnummer.split(",").map(String::trim)
                            .contains(id) && it.betreiber == sample.betreiber && it.mitgefahren
                    }

                    is Stadtverkehr -> stadtverkehr.count {
                        val ids = it.fahrzeugnummern
                            .split(",")
                            .map { n -> n.norm() }

                        ids.contains(id.norm())
                                && it.betreiber == sample.betreiber
                                && it.mitgefahren
                    }

                    is Busse -> busse.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.mitgefahren }
                    is Kleintransporter -> kleintransporter.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.mitgefahren }
                    is Strasse -> strasse.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.mitgefahren }
                    is Motorrad -> motorrad.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.mitgefahren }
                    is Bikes -> bikes.count { it.fahrzeugnummer == id && it.betreiber == sample.betreiber && it.mitgefahren }
                    is Lkw -> lkw.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.mitgefahren }
                    is Spezialisten -> spezialisten.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.mitgefahren }
                    is Blaulicht -> blaulicht.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.mitgefahren }
                    is Panzer -> panzer.count { it.fahrzeugnummer == id && it.betreiber == sample.betreiber && it.mitgefahren }
                    is Weltraum -> weltraum.count { it.fahrzeugnummer == id && it.betreiber == sample.betreiber && it.mitgefahren }
                    is Achterbahnen -> achterbahnen.count { (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.mitgefahren }
                    is Anderes -> anderes.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.mitgefahren }
                    else -> 0
                }

                val favoritCount = when (sample) {
                    is Luftverkehr -> luftverkehre.count { (it.kennzeichen == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.favorit }
                    is Luftcargo -> luftcargo.count { (it.kennzeichen == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.favorit }
                    is Luftarbeit -> luftarbeit.count { (it.kennzeichen == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.favorit }
                    is Drehfluegler -> drehfluegler.count { (it.kennzeichen == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.favorit }
                    is Aerostaten -> aerostaten.count { (it.kennzeichen == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.favorit }
                    is Schiffe -> schiffe.count { (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.favorit }
                    is Frachtschiffe -> frachtschiffe.count { (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.favorit }
                    is Traegerschiffe -> traegerschiffe.count { (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.favorit }
                    is Arbeitsschiffe -> arbeitsschiffe.count { (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.favorit }
                    is Uboote -> uboote.count { (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.favorit }
                    is Eisenbahn -> eisenbahnen.count {
                        (
                                it.fahrzeugnummer
                                    .split(",")
                                    .any { n -> n.norm() == id.norm() }
                                        || it.eigenname.trim().lowercase() == id.trim()
                                    .lowercase()
                                )
                                && it.betreiber == sample.betreiber
                                && it.favorit
                    }

                    is Gueterzuege -> gueterzuege.count {
                        it.fahrzeugnummer.split(",").map(String::trim)
                            .contains(id) && it.betreiber == sample.betreiber && it.favorit
                    }

                    is Arbeitszuege -> arbeitszuege.count {
                        it.fahrzeugnummer.split(",").map(String::trim)
                            .contains(id) && it.betreiber == sample.betreiber && it.favorit
                    }

                    is Stadtverkehr -> stadtverkehr.count {
                        val ids = it.fahrzeugnummern
                            .split(",")
                            .map { n -> n.norm() }

                        ids.contains(id.norm())
                                && it.betreiber == sample.betreiber
                                && it.favorit
                    }

                    is Busse -> busse.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.favorit }
                    is Kleintransporter -> kleintransporter.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.favorit }
                    is Strasse -> strasse.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.favorit }
                    is Motorrad -> motorrad.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.favorit }
                    is Bikes -> bikes.count { it.fahrzeugnummer == id && it.betreiber == sample.betreiber && it.favorit }
                    is Lkw -> lkw.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.favorit }
                    is Spezialisten -> spezialisten.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.favorit }
                    is Blaulicht -> blaulicht.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.favorit }
                    is Panzer -> panzer.count { it.fahrzeugnummer == id && it.betreiber == sample.betreiber && it.favorit }
                    is Weltraum -> weltraum.count { it.fahrzeugnummer == id && it.betreiber == sample.betreiber && it.favorit }
                    is Achterbahnen -> achterbahnen.count { (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.favorit }
                    is Anderes -> anderes.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.favorit }
                    else -> 0
                }

                val vermerkCount = when (sample) {
                    is Luftverkehr -> luftverkehre.count { (it.kennzeichen == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.vermerk.isNotBlank() }
                    is Luftcargo -> luftcargo.count { (it.kennzeichen == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.vermerk.isNotBlank() }
                    is Luftarbeit -> luftarbeit.count { (it.kennzeichen == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.vermerk.isNotBlank() }
                    is Drehfluegler -> drehfluegler.count { (it.kennzeichen == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.vermerk.isNotBlank() }
                    is Aerostaten -> aerostaten.count { (it.kennzeichen == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.vermerk.isNotBlank() }
                    is Schiffe -> schiffe.count { (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.vermerk.isNotBlank() }
                    is Frachtschiffe -> frachtschiffe.count { (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.vermerk.isNotBlank() }
                    is Arbeitsschiffe -> arbeitsschiffe.count { (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.vermerk.isNotBlank() }
                    is Traegerschiffe -> traegerschiffe.count { (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.vermerk.isNotBlank() }
                    is Uboote -> uboote.count { (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.vermerk.isNotBlank() }
                    is Eisenbahn -> eisenbahnen.count {
                        (
                                it.fahrzeugnummer
                                    .split(",")
                                    .any { n -> n.norm() == id.norm() }
                                        || it.eigenname.trim().lowercase() == id.trim()
                                    .lowercase()
                                )
                                && it.betreiber == sample.betreiber
                                && it.vermerk.isNotBlank()
                    }

                    is Gueterzuege -> gueterzuege.count {
                        it.fahrzeugnummer.split(",").map(String::trim)
                            .contains(id) && it.betreiber == sample.betreiber && it.vermerk.isNotBlank()
                    }

                    is Arbeitszuege -> arbeitszuege.count {
                        it.fahrzeugnummer.split(",").map(String::trim)
                            .contains(id) && it.betreiber == sample.betreiber && it.vermerk.isNotBlank()
                    }

                    is Stadtverkehr -> stadtverkehr.count {
                        val ids = it.fahrzeugnummern
                            .split(",")
                            .map { n -> n.norm() }

                        ids.contains(id.norm())
                                && it.betreiber == sample.betreiber
                                && it.vermerk.isNotBlank()
                    }

                    is Busse -> busse.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.vermerk.isNotBlank() }
                    is Kleintransporter -> kleintransporter.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.vermerk.isNotBlank() }
                    is Strasse -> strasse.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.vermerk.isNotBlank() }
                    is Motorrad -> motorrad.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.vermerk.isNotBlank() }
                    is Bikes -> bikes.count { it.fahrzeugnummer == id && it.betreiber == sample.betreiber && it.vermerk.isNotBlank() }
                    is Lkw -> lkw.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.vermerk.isNotBlank() }
                    is Spezialisten -> spezialisten.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.vermerk.isNotBlank() }
                    is Blaulicht -> blaulicht.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.vermerk.isNotBlank() }
                    is Panzer -> panzer.count { it.fahrzeugnummer == id && it.betreiber == sample.betreiber && it.vermerk.isNotBlank() }
                    is Weltraum -> weltraum.count { it.fahrzeugnummer == id && it.betreiber == sample.betreiber && it.vermerk.isNotBlank() }
                    is Achterbahnen -> achterbahnen.count { (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber && it.vermerk.isNotBlank() }
                    is Anderes -> anderes.count { ((it.kfz == id || it.fahrzeugnummer == id)) && it.betreiber == sample.betreiber && it.vermerk.isNotBlank() }
                    else -> 0
                }

                val displayName = when (sample) {
                    is Busse -> sample.eigenname.ifBlank { id }
                    is Schiffe -> sample.eigenname.ifBlank { id }
                    is Frachtschiffe -> sample.eigenname.ifBlank { id }
                    is Traegerschiffe -> sample.eigenname.ifBlank { id }
                    is Arbeitsschiffe -> sample.eigenname.ifBlank { id }
                    is Uboote -> sample.eigenname.ifBlank { id }
                    is Eisenbahn, is Gueterzuege, is Arbeitszuege, is Stadtverkehr -> {
                        val (nummern, namen) = when (sample) {
                            is Eisenbahn -> sample.fahrzeugnummer to sample.eigenname
                            is Gueterzuege -> sample.fahrzeugnummer to sample.eigenname
                            is Arbeitszuege -> sample.fahrzeugnummer to sample.eigenname
                            is Stadtverkehr -> sample.fahrzeugnummern to sample.eigenname
                            else -> "" to ""
                        }
                        val nummerList =
                            nummern.split(",").map { it.trim() }.filter { it.isNotBlank() }
                        val namenList = namen.split(",").map { it.trim() }
                        when {
                            nummerList.isEmpty() && namenList.isNotEmpty() -> namenList.first()
                            nummerList.contains(id) -> namenList.getOrNull(nummerList.indexOf(id))
                                .takeIf { !it.isNullOrBlank() } ?: id

                            else -> id
                        }
                    }

                    is Motorrad -> sample.eigenname.ifBlank { id }
                    is Lkw -> sample.eigenname.ifBlank { id }
                    is Spezialisten -> sample.eigenname.ifBlank { id }
                    is Blaulicht -> sample.eigenname.ifBlank { id }
                    is Panzer -> sample.eigenname.ifBlank { id }
                    is Weltraum -> sample.eigenname.ifBlank { id }
                    is Achterbahnen -> sample.eigenname.ifBlank { id }
                    is Anderes -> sample.eigenname.ifBlank { id }
                    is Bikes -> sample.eigenname.ifBlank { id }
                    else -> id
                }

                val categoryName = sample::class.simpleName ?: "Anderes"
                val cardColor = kachelColors[categoryName] ?: Color.LightGray

                val bild: List<String> = when (sample) {

                    is Luftverkehr -> luftverkehre
                        .filter {
                            it.kennzeichen.norm() == id.norm() &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Luftcargo -> luftcargo
                        .filter {
                            it.kennzeichen.norm() == id.norm() &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Luftarbeit -> luftarbeit
                        .filter {
                            it.kennzeichen.norm() == id.norm() &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Drehfluegler -> drehfluegler
                        .filter {
                            it.kennzeichen.norm() == id.norm() &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Aerostaten -> aerostaten
                        .filter {
                            it.kennzeichen.norm() == id.norm() &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Schiffe -> schiffe
                        .filter {
                            it.fahrzeugnummer.norm() == id.norm() &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Frachtschiffe -> frachtschiffe
                        .filter {
                            it.fahrzeugnummer.norm() == id.norm() &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Arbeitsschiffe -> arbeitsschiffe
                        .filter {
                            it.fahrzeugnummer.norm() == id.norm() &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Traegerschiffe -> traegerschiffe
                        .filter {
                            it.fahrzeugnummer.norm() == id.norm() &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Uboote -> uboote
                        .filter {
                            it.fahrzeugnummer.norm() == id.norm() &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Eisenbahn -> eisenbahnen
                        .filter {
                            it.fahrzeugnummer.split(",")
                                .map { n -> n.norm() }
                                .contains(id.norm()) &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Gueterzuege -> gueterzuege
                        .filter {
                            it.fahrzeugnummer.split(",")
                                .map { n -> n.norm() }
                                .contains(id.norm()) &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Arbeitszuege -> arbeitszuege
                        .filter {
                            it.fahrzeugnummer.split(",")
                                .map { n -> n.norm() }
                                .contains(id.norm()) &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Stadtverkehr -> stadtverkehr
                        .filter {
                            val ids = it.fahrzeugnummern
                                .split(",")
                                .map { n -> n.norm() }

                            (ids.contains(id.norm()) ||
                                    it.eigenname.norm() == id.norm()) &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Busse -> busse
                        .filter {
                            it.fahrzeugnummer.norm() == id.norm() &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Kleintransporter -> kleintransporter
                        .filter {
                            it.fahrzeugnummer.norm() == id.norm() &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Strasse -> strasse
                        .filter {
                            it.fahrzeugnummer.norm() == id.norm() &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Motorrad -> motorrad
                        .filter {
                            it.fahrzeugnummer.norm() == id.norm() &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Bikes -> bikes
                        .filter {
                            it.fahrzeugnummer.norm() == id.norm() &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Lkw -> lkw
                        .filter {
                            it.fahrzeugnummer.norm() == id.norm() &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Spezialisten -> spezialisten
                        .filter {
                            it.fahrzeugnummer.norm() == id.norm() &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Blaulicht -> blaulicht
                        .filter {
                            it.fahrzeugnummer.norm() == id.norm() &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Panzer -> panzer
                        .filter {
                            it.fahrzeugnummer.norm() == id.norm() &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Weltraum -> weltraum
                        .filter {
                            it.fahrzeugnummer.norm() == id.norm() &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Achterbahnen -> achterbahnen
                        .filter {
                            it.fahrzeugnummer.norm() == id.norm() &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    is Anderes -> anderes
                        .filter {
                            it.fahrzeugnummer.norm() == id.norm() &&
                                    it.betreiber.norm() == sample.betreiber.norm()
                        }
                        .maxByOrNull { it.datetime }
                        ?.bild
                        .orEmpty()

                    else -> emptyList()
                }

                val eintraege = when (sample) {
                    is Luftverkehr -> luftverkehre.filter {
                        (it.kennzeichen == id || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    is Luftcargo -> luftcargo.filter {
                        (it.kennzeichen == id || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    is Luftarbeit -> luftarbeit.filter {
                        (it.kennzeichen == id || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    is Drehfluegler -> drehfluegler.filter {
                        (it.kennzeichen == id || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    is Aerostaten -> aerostaten.filter {
                        (it.kennzeichen == id || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    is Schiffe -> schiffe.filter {
                        (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    is Frachtschiffe -> frachtschiffe.filter {
                        (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    is Arbeitsschiffe -> arbeitsschiffe.filter {
                        (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    is Traegerschiffe -> traegerschiffe.filter {
                        (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    is Uboote -> uboote.filter {
                        (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    is Eisenbahn -> eisenbahnen.filter {
                        (it.fahrzeugnummer.split(",").any { n -> n.trim().norm() == id.norm() } || it.eigenname == id) &&
                                it.betreiber == sample.betreiber
                    }
                    is Gueterzuege -> gueterzuege.filter {
                        it.fahrzeugnummer.split(",").map(String::trim).contains(id) ||
                                it.eigenname == id
                        it.betreiber == sample.betreiber
                    }
                    is Arbeitszuege -> arbeitszuege.filter {
                        it.fahrzeugnummer.split(",").map(String::trim).contains(id) ||
                                it.eigenname == id
                        it.betreiber == sample.betreiber
                    }
                    is Stadtverkehr -> stadtverkehr.filter {
                        val ids = it.fahrzeugnummern.split(",").map { n -> n.trim().norm() }
                        (ids.contains(id.norm()) || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    is Busse -> busse.filter {
                        (it.kfz == id || it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    is Kleintransporter -> kleintransporter.filter {
                        (it.kfz == id || it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    is Strasse -> strasse.filter {
                        (it.kfz == id || it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    is Motorrad -> motorrad.filter {
                        (it.kfz == id || it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    is Bikes -> bikes.filter {
                        (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    is Lkw -> lkw.filter {
                        (it.kfz == id || it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    is Spezialisten -> spezialisten.filter {
                        (it.kfz == id || it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    is Blaulicht -> blaulicht.filter {
                        (it.kfz == id || it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    is Panzer -> panzer.filter {
                        (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    is Weltraum -> weltraum.filter {
                        (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    is Achterbahnen -> achterbahnen.filter {
                        (it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    is Anderes -> anderes.filter {
                        (it.kfz == id || it.fahrzeugnummer == id || it.eigenname == id) && it.betreiber == sample.betreiber
                    }
                    else -> emptyList()
                }

                val jahre = eintraege
                    .mapNotNull { eintrag ->
                        val datetime = eintrag.datetime
                        if (datetime.any { it.isLetter() }) {
                            null
                        } else {
                            parseDatumToDate(datetime)
                        }
                    }
                    .map { it.year + 1900 }
                    .distinct()
                    .sorted()

                val jahreText = when {
                    jahre.isEmpty() -> ""
                    jahre.size == 1 -> jahre.first().toString()
                    else -> "${jahre.first()}\n-${jahre.last()}"
                }

                val eintragCount = eintraege.size

                FahrzeugKachel(
                    nummer = displayName,
                    gattung = gattung,

                    betreiber = sample.betreiberKatalog()
                        ?.takeIf { it.isNotBlank() }
                        ?: sample.exBetreiberKatalog(),

                    eintragCount = eintragCount,
                    mitgefahrenCount = mitgefahrenCount,
                    favoritCount = favoritCount,
                    vermerkCount = vermerkCount,
                    bild = bild,
                    jahre = jahreText,
                    cardColor = cardColor,
                    onClick = {
                        selectedId = id
                        selectedCategory = sample
                        selectedOperator = sample.betreiberKatalog()
                    }
                )
            }
        }
    }

    if (selectedId != null && selectedCategory != null) {
        DetailDialogKatalog(
            id = selectedId!!,
            sample = selectedCategory!!,
            operator = selectedOperator,
            onDismiss = {
                selectedId = null
                selectedCategory = null
                selectedOperator = null
            },
            nurMitgereist = nurMitgereist,
            luftverkehre = luftverkehre,
            luftcargo = luftcargo,
            luftarbeit = luftarbeit,
            drehfluegler = drehfluegler,
            aerostaten = aerostaten,
            schiffe = schiffe,
            frachtschiffe = frachtschiffe,
            arbeitsschiffe = arbeitsschiffe,
            traegerschiffe = traegerschiffe,
            uboote = uboote,
            eisenbahnen = eisenbahnen,
            gueterzuege = gueterzuege,
            arbeitszuege = arbeitszuege,
            stadtverkehr = stadtverkehr,
            busse = busse,
            kleintransporter = kleintransporter,
            strasse = strasse,
            bikes = bikes,
            motorrad = motorrad,
            lkw = lkw,
            spezialisten = spezialisten,
            blaulicht = blaulicht,
            panzer = panzer,
            weltraum = weltraum,
            achterbahnen = achterbahnen,
            anderes = anderes
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {

        Button(
            onClick = { navController.navigate(NavRoute.Database.route) },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF8B7500),
                contentColor = Color.White
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = "Einträge"
            )
        }
    }
}