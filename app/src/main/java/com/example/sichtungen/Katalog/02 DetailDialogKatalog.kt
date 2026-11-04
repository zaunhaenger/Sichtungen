package com.example.sichtungen.Katalog

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.sichtungen.ui.theme.LavenderButton
import com.example.sichtungen.ui.theme.Orange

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
fun DetailDialogKatalog(
    id: String,
    sample: Any,
    operator: String?,
    onDismiss: () -> Unit,
    nurMitgereist: Boolean = false,
    luftverkehre: List<Luftverkehr>,
    luftcargo: List<Luftcargo>,
    luftarbeit: List<Luftarbeit>,
    drehfluegler: List<Drehfluegler>,
    aerostaten: List<Aerostaten>,
    eisenbahnen: List<Eisenbahn>,
    stadtverkehr: List<Stadtverkehr>,
    schiffe: List<Schiffe>,
    frachtschiffe: List<Frachtschiffe>,
    arbeitsschiffe: List<Arbeitsschiffe>,
    traegerschiffe: List<Traegerschiffe>,
    uboote: List<Uboote>,
    gueterzuege: List<Gueterzuege>,
    arbeitszuege: List<Arbeitszuege>,
    busse: List<Busse>,
    kleintransporter: List<Kleintransporter>,
    strasse: List<Strasse>,
    motorrad: List<Motorrad>,
    bikes: List<Bikes>,
    lkw: List<Lkw>,
    spezialisten: List<Spezialisten>,
    blaulicht: List<Blaulicht>,
    panzer: List<Panzer>,
    weltraum: List<Weltraum>,
    achterbahnen: List<Achterbahnen>,
    anderes: List<Anderes>,
) {

    val context = LocalContext.current

    val gattung = when (sample) {
        is Luftverkehr -> sample.gattung
        is Luftcargo -> sample.gattung
        is Luftarbeit -> sample.gattung
        is Drehfluegler -> sample.gattung
        is Aerostaten -> sample.gattung
        is Schiffe -> sample.gattung
        is Frachtschiffe -> sample.gattung
        is Arbeitsschiffe -> sample.gattung
        is Traegerschiffe -> sample.gattung
        is Uboote -> sample.gattung
        is Eisenbahn -> sample.gattung
        is Gueterzuege -> sample.gattung
        is Arbeitszuege -> sample.gattung
        is Stadtverkehr -> sample.gattung
        is Busse -> sample.gattung
        is Kleintransporter -> sample.gattung
        is Strasse -> sample.gattung
        is Bikes -> sample.gattung
        is Lkw -> sample.gattung
        is Spezialisten -> sample.gattung
        is Blaulicht -> sample.gattung
        is Panzer -> sample.gattung
        is Weltraum -> sample.gattung
        is Achterbahnen -> sample.gattung
        is Anderes -> sample.gattung
        else -> "?"
    }

// Alle Details sammeln & sortieren
    val eintraege: List<Any> = remember(
        id, sample, operator, nurMitgereist
    ) {

        val list: List<Any> = when (sample) {
            is Luftverkehr -> luftverkehre.filter {
                (it.kennzeichen == id || it.eigenname == id || it.exfahrzeugnummer == id) &&
                        matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Luftcargo -> luftcargo.filter {
                (it.kennzeichen == id || it.eigenname == id || it.exfahrzeugnummer == id) &&
                        matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Luftarbeit -> luftarbeit.filter {
                (it.kennzeichen == id || it.eigenname == id || it.exfahrzeugnummer == id) &&
                        matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Drehfluegler -> drehfluegler.filter {
                (it.kennzeichen == id || it.eigenname == id || it.exfahrzeugnummer == id) &&
                        matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Aerostaten -> aerostaten.filter {
                (it.kennzeichen == id || it.eigenname == id || it.exfahrzeugnummer == id) &&
                        matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Schiffe -> schiffe.filter {
                ((it.fahrzeugnummer == id || it.eigenname == id || it.exfahrzeugnummer == id)) &&
                        matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Frachtschiffe -> frachtschiffe.filter {
                ((it.fahrzeugnummer == id || it.eigenname == id || it.exfahrzeugnummer == id)) &&
                        matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Arbeitsschiffe -> arbeitsschiffe.filter {
                ((it.fahrzeugnummer == id || it.eigenname == id || it.exfahrzeugnummer == id)) &&
                        matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Traegerschiffe -> traegerschiffe.filter {
                ((it.fahrzeugnummer == id || it.eigenname == id || it.exfahrzeugnummer == id)) &&
                        matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Uboote -> uboote.filter {
                ((it.fahrzeugnummer == id || it.eigenname == id || it.exfahrzeugnummer == id)) &&
                        matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Eisenbahn -> eisenbahnen.filter {
                (
                        matchNummern(it.fahrzeugnummer, it.exfahrzeugnummer, id) ||
                                it.eigenname == id
                        ) && matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Gueterzuege -> gueterzuege.filter {
                (
                        matchNummern(it.fahrzeugnummer, it.exfahrzeugnummer, id) ||
                                it.eigenname == id
                        ) && matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Arbeitszuege -> arbeitszuege.filter {
                (
                        matchNummern(it.fahrzeugnummer, it.exfahrzeugnummer, id) ||
                                it.eigenname == id
                        ) && matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Stadtverkehr -> stadtverkehr.filter {
                (
                        matchNummern(it.fahrzeugnummern, it.exfahrzeugnummer, id) ||
                                it.eigenname == id
                        ) && matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Busse -> busse.filter {
                (it.kfz == id || it.fahrzeugnummer == id || it.eigenname == id || it.exfahrzeugnummer == id) &&
                        matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Kleintransporter -> kleintransporter.filter {
                (it.kfz == id || it.fahrzeugnummer == id || it.eigenname == id || it.exfahrzeugnummer == id) &&
                        matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Strasse -> strasse.filter {
                (it.kfz == id || it.fahrzeugnummer == id || it.eigenname == id || it.exfahrzeugnummer == id) &&
                        matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Motorrad -> motorrad.filter {
                (it.kfz == id || it.fahrzeugnummer == id || it.eigenname == id || it.exfahrzeugnummer == id) &&
                        matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Bikes -> bikes.filter {
                (it.fahrzeugnummer == id || it.eigenname == id || it.exfahrzeugnummer == id) &&
                        matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Lkw -> lkw.filter {
                (it.kfz == id || it.fahrzeugnummer == id || it.eigenname == id || it.exfahrzeugnummer == id) &&
                        matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Spezialisten -> spezialisten.filter {
                (it.kfz == id || it.fahrzeugnummer == id || it.eigenname == id || it.exfahrzeugnummer == id) &&
                        matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Blaulicht -> blaulicht.filter {
                (it.kfz == id || it.fahrzeugnummer == id || it.eigenname == id || it.exfahrzeugnummer == id) &&
                        matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Panzer -> panzer.filter {
                (it.fahrzeugnummer == id || it.eigenname == id || it.exfahrzeugnummer == id) &&
                        matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Weltraum -> weltraum.filter {
                (it.fahrzeugnummer == id || it.eigenname == id || it.exfahrzeugnummer == id) &&
                        matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Achterbahnen -> achterbahnen.filter {
                (it.fahrzeugnummer == id || it.eigenname == id) &&
                        matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            is Anderes -> anderes.filter {
                (it.kfz == id || it.fahrzeugnummer == id || it.eigenname == id || it.exfahrzeugnummer == id) &&
                        matchBetreiber(it.betreiber, it.exbetreiber, operator)
            }

            else -> emptyList()
        }

        // Sortieren nach Datum (neueste zuerst)
        list.sortedByDescending { eintrag ->
            when (eintrag) {
                is Luftverkehr -> parseDatumToDate(eintrag.datetime)
                is Luftcargo -> parseDatumToDate(eintrag.datetime)
                is Luftarbeit -> parseDatumToDate(eintrag.datetime)
                is Drehfluegler -> parseDatumToDate(eintrag.datetime)
                is Aerostaten -> parseDatumToDate(eintrag.datetime)
                is Schiffe -> parseDatumToDate(eintrag.datetime)
                is Frachtschiffe -> parseDatumToDate(eintrag.datetime)
                is Arbeitsschiffe -> parseDatumToDate(eintrag.datetime)
                is Traegerschiffe -> parseDatumToDate(eintrag.datetime)
                is Uboote -> parseDatumToDate(eintrag.datetime)
                is Eisenbahn -> parseDatumToDate(eintrag.datetime)
                is Gueterzuege -> parseDatumToDate(eintrag.datetime)
                is Arbeitszuege -> parseDatumToDate(eintrag.datetime)
                is Stadtverkehr -> parseDatumToDate(eintrag.datetime)
                is Busse -> parseDatumToDate(eintrag.datetime)
                is Kleintransporter -> parseDatumToDate(eintrag.datetime)
                is Strasse -> parseDatumToDate(eintrag.datetime)
                is Bikes -> parseDatumToDate(eintrag.datetime)
                is Lkw -> parseDatumToDate(eintrag.datetime)
                is Spezialisten -> parseDatumToDate(eintrag.datetime)
                is Blaulicht -> parseDatumToDate(eintrag.datetime)
                is Panzer -> parseDatumToDate(eintrag.datetime)
                is Weltraum -> parseDatumToDate(eintrag.datetime)
                is Achterbahnen -> parseDatumToDate(eintrag.datetime)
                is Anderes -> parseDatumToDate(eintrag.datetime)
                else -> null
            }
        }.let { sortierteListe ->
            if (nurMitgereist) {
                sortierteListe.filter { it.istMitgefahrenKatalog() }
            } else {
                sortierteListe
            }
        }
    }

    val flugListe = remember(
        id, operator, luftverkehre, luftcargo, luftarbeit,
        drehfluegler, aerostaten
    ) {
        flugundliniennummern(
            when (sample) {
                is Luftverkehr -> luftverkehre
                    .filter {
                        matchNummern(it.kennzeichen, it.exfahrzeugnummer, id) &&
                                matchBetreiber(it.betreiber, it.exbetreiber, operator)
                    }
                    .mapNotNull { it.flugnummer.takeIf(String::isNotBlank) }

                is Luftcargo -> luftcargo
                    .filter {
                        matchNummern(it.kennzeichen, it.exfahrzeugnummer, id) &&
                                matchBetreiber(it.betreiber, it.exbetreiber, operator)
                    }
                    .mapNotNull { it.flugnummer.takeIf(String::isNotBlank) }

                is Luftarbeit -> luftarbeit
                    .filter {
                        matchNummern(it.kennzeichen, it.exfahrzeugnummer, id) &&
                                matchBetreiber(it.betreiber, it.exbetreiber, operator)
                    }
                    .mapNotNull { it.flugnummer.takeIf(String::isNotBlank) }

                is Drehfluegler -> drehfluegler
                    .filter {
                        matchNummern(it.kennzeichen, it.exfahrzeugnummer, id) &&
                                matchBetreiber(it.betreiber, it.exbetreiber, operator)
                    }
                    .mapNotNull { it.flugnummer.takeIf(String::isNotBlank) }

                is Aerostaten -> aerostaten
                    .filter {
                        matchNummern(it.kennzeichen, it.exfahrzeugnummer, id) &&
                                matchBetreiber(it.betreiber, it.exbetreiber, operator)
                    }
                    .mapNotNull { it.flugnummer.takeIf(String::isNotBlank) }

                else -> emptyList()
            }
        )
    }

    val linienListe = remember(
        id, operator, eisenbahnen, gueterzuege,
        stadtverkehr, busse, schiffe
    ) {
        flugundliniennummern(
            when (sample) {
                is Eisenbahn -> eisenbahnen
                    .filter {
                        matchNummern(it.fahrzeugnummer, it.exfahrzeugnummer, id) &&
                                matchBetreiber(it.betreiber, it.exbetreiber, operator)
                    }
                    .mapNotNull { it.liniennummer.takeIf(String::isNotBlank) }

                is Gueterzuege -> gueterzuege
                    .filter {
                        matchNummern(it.fahrzeugnummer, it.exfahrzeugnummer, id) &&
                                matchBetreiber(it.betreiber, it.exbetreiber, operator)
                    }
                    .mapNotNull { it.liniennummer.takeIf(String::isNotBlank) }

                is Stadtverkehr -> stadtverkehr
                    .filter {
                        matchNummern(it.fahrzeugnummern, it.exfahrzeugnummer, id) &&
                                matchBetreiber(it.betreiber, it.exbetreiber, operator)
                    }
                    .mapNotNull { it.liniennummer.takeIf(String::isNotBlank) }

                is Busse -> busse
                    .filter {
                        matchNummern(it.fahrzeugnummer, it.exfahrzeugnummer, id) &&
                                matchBetreiber(it.betreiber, it.exbetreiber, operator)
                    }
                    .mapNotNull { it.liniennummer.takeIf(String::isNotBlank) }

                is Schiffe -> schiffe
                    .filter {
                        matchNummern(it.fahrzeugnummer, it.exfahrzeugnummer, id) &&
                                matchBetreiber(it.betreiber, it.exbetreiber, operator)
                    }
                    .mapNotNull { it.liniennummer.takeIf(String::isNotBlank) }

                else -> emptyList()
            }
        )
    }

    val stadtverkehrKuppelInfo = remember(id, operator, stadtverkehr) {
        if (sample is Stadtverkehr) {
            getStadtverkehrKuppelInfo(
                stadtverkehr = stadtverkehr,
                id = id,
                betreiber = operator
            )
        } else null
    }

    val zugKuppelInfo = remember(id, operator, eisenbahnen, gueterzuege, arbeitszuege) {
        when (sample) {
            is Eisenbahn ->
                if (!sample.lokbespannt)
                    getZugKuppelInfo(eisenbahnen, id, operator)
                else null

            is Gueterzuege ->
                if (!sample.lokbespannt)
                    getGueterzugKuppelInfo(gueterzuege, id, operator)
                else null

            is Arbeitszuege ->
                if (!sample.lokbespannt)
                    getArbeitszugKuppelInfo(arbeitszuege, id, operator)
                else null

            else -> null
        }
    }

    var zeitabstaendeSichtbar by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                // Obere Zeile: Gattung + ID
                Text(
                    text = "$gattung $id",
                    style = MaterialTheme.typography.titleLarge,
                    softWrap = true,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Untere Zeile: Betreiber in kleiner Schrift
                if (!operator.isNullOrBlank()) {
                    Text(
                        text = operator,
                        style = MaterialTheme.typography.titleMedium,
                        softWrap = true,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },

        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp) // begrenzt Fensterhöhe
                    .verticalScroll(rememberScrollState())
            ) {
                if (eintraege.isEmpty()) {
                    Text("Keine Details gefunden")
                } else {
                    eintraege.forEachIndexed { index, eintrag ->

                        val backgroundColor =
                            if (index % 2 == 0) Color.Transparent else LavenderButton

                        val reversedIndex = (eintraege.size - 1) - index
                        val showMarker = eintraege.size >= 6 && ((reversedIndex + 1) % 5 == 0)

                        val istFremd = eintrag.istFremdeintrag()

                        val istMitgefahren = when (eintrag) {
                            is Luftverkehr -> eintrag.mitgefahren
                            is Luftcargo -> eintrag.mitgefahren
                            is Luftarbeit -> eintrag.mitgefahren
                            is Drehfluegler -> eintrag.mitgefahren
                            is Aerostaten -> eintrag.mitgefahren
                            is Schiffe -> eintrag.mitgefahren
                            is Frachtschiffe -> eintrag.mitgefahren
                            is Arbeitsschiffe -> eintrag.mitgefahren
                            is Traegerschiffe -> eintrag.mitgefahren
                            is Uboote -> eintrag.mitgefahren
                            is Eisenbahn -> eintrag.mitgefahren
                            is Gueterzuege -> eintrag.mitgefahren
                            is Arbeitszuege -> eintrag.mitgefahren
                            is Stadtverkehr -> eintrag.mitgefahren
                            is Busse -> eintrag.mitgefahren
                            is Kleintransporter -> eintrag.mitgefahren
                            is Strasse -> eintrag.mitgefahren
                            is Motorrad -> eintrag.mitgefahren
                            is Bikes -> eintrag.mitgefahren
                            is Lkw -> eintrag.mitgefahren
                            is Spezialisten -> eintrag.mitgefahren
                            is Blaulicht -> eintrag.mitgefahren
                            is Panzer -> eintrag.mitgefahren
                            is Weltraum -> eintrag.mitgefahren
                            is Achterbahnen -> eintrag.mitgefahren
                            is Anderes -> eintrag.mitgefahren
                            else -> false
                        }

                        val textColor = when {
                            istMitgefahren -> Color(0xFF28A745) // ✅-Grün
                            istFremd -> Color.Gray
                            else -> Color.Unspecified
                        }

                        val datum = eintrag.datumKatalog()
                        val ort = eintrag.ortKatalog()

                        val linie = when (eintrag) {

                            is Luftverkehr -> when {
                                eintrag.flugnummer.isNotBlank() && eintrag.iatanach.isNotBlank() -> "Flug ${eintrag.flugnummer} → ${eintrag.iatanach}"
                                eintrag.flugnummer.isNotBlank() && eintrag.nach.isNotBlank() -> "Flug ${eintrag.flugnummer} → ${eintrag.nach}"
                                eintrag.flugnummer.isNotBlank() -> "Flug ${eintrag.flugnummer}"
                                eintrag.iatavon.isNotBlank() && eintrag.iatanach.isNotBlank() -> "${eintrag.iatavon} → ${eintrag.iatanach}"
                                eintrag.iatanach.isNotBlank() -> "→ ${eintrag.iatanach}"
                                eintrag.nach.isNotBlank() -> "→ ${
                                    eintrag.nach.substringBefore(
                                        '\n'
                                    )
                                }"

                                eintrag.iatavon.isNotBlank() -> "${eintrag.iatavon} → ?"
                                eintrag.von.isNotBlank() -> "${eintrag.von.substringBefore('\n')} → ?"
                                eintrag.status.isNotBlank() -> eintrag.status
                                else -> ""
                            }

                            is Luftcargo -> when {
                                eintrag.fracht.isNotBlank() && eintrag.iatanach.isNotBlank() -> "${eintrag.fracht} → ${eintrag.iatanach}"
                                eintrag.fracht.isNotBlank() && eintrag.nach.isNotBlank() -> "📦 ${eintrag.fracht} → ${eintrag.nach}"
                                eintrag.fracht.isNotBlank() -> "📦 ${eintrag.fracht}"
                                eintrag.flugnummer.isNotBlank() && eintrag.iatanach.isNotBlank() -> "Flug ${eintrag.flugnummer} → ${eintrag.iatanach}"
                                eintrag.flugnummer.isNotBlank() && eintrag.nach.isNotBlank() -> "Flug ${eintrag.flugnummer} → ${eintrag.nach}"
                                eintrag.flugnummer.isNotBlank() -> "Flug ${eintrag.flugnummer}"
                                eintrag.iatavon.isNotBlank() && eintrag.iatanach.isNotBlank() -> "${eintrag.iatavon} → ${eintrag.iatanach}"
                                eintrag.iatanach.isNotBlank() -> "→ ${eintrag.iatanach}"
                                eintrag.nach.isNotBlank() -> "→ ${
                                    eintrag.nach.substringBefore(
                                        '\n'
                                    )
                                }"

                                eintrag.iatavon.isNotBlank() -> "${eintrag.iatavon} → ?"
                                eintrag.von.isNotBlank() -> "${eintrag.von.substringBefore('\n')} → ?"
                                eintrag.status.isNotBlank() -> eintrag.status
                                else -> ""
                            }

                            is Luftarbeit -> when {
                                eintrag.flugnummer.isNotBlank() && eintrag.iatanach.isNotBlank() -> "Flug ${eintrag.flugnummer} → ${eintrag.iatanach}"
                                eintrag.flugnummer.isNotBlank() && eintrag.nach.isNotBlank() -> "Flug ${eintrag.flugnummer} → ${eintrag.nach}"
                                eintrag.flugnummer.isNotBlank() -> "Flug ${eintrag.flugnummer}"
                                eintrag.iatavon.isNotBlank() && eintrag.iatanach.isNotBlank() -> "${eintrag.iatavon} → ${eintrag.iatanach}"
                                eintrag.iatanach.isNotBlank() -> "→ ${eintrag.iatanach}"
                                eintrag.nach.isNotBlank() -> "→ ${
                                    eintrag.nach.substringBefore(
                                        '\n'
                                    )
                                }"

                                eintrag.iatavon.isNotBlank() -> "${eintrag.iatavon} → ?"
                                eintrag.von.isNotBlank() -> "${eintrag.von.substringBefore('\n')} → ?"
                                eintrag.status.isNotBlank() -> eintrag.status
                                else -> ""
                            }

                            is Drehfluegler -> when {
                                eintrag.flugnummer.isNotBlank() && eintrag.nach.isNotBlank() -> "Flug ${eintrag.flugnummer} → ${eintrag.nach}"
                                eintrag.flugnummer.isNotBlank() -> "Flug ${eintrag.flugnummer}"

                                eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                eintrag.status.isNotBlank() -> eintrag.status
                                else -> ""
                            }

                            is Aerostaten -> when {
                                eintrag.flugnummer.isNotBlank() && eintrag.nach.isNotBlank() -> "Flug ${eintrag.flugnummer} → ${eintrag.nach}"
                                eintrag.flugnummer.isNotBlank() -> "Flug ${eintrag.flugnummer}"

                                eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                eintrag.status.isNotBlank() -> eintrag.status
                                else -> ""
                            }

                            is Schiffe -> when {
                                eintrag.liniennummer.isNotBlank() -> "Linie ${eintrag.liniennummer}"
                                eintrag.zielanzeiger.isNotBlank() -> "ZA: ${eintrag.zielanzeiger}"

                                eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                eintrag.status.isNotBlank() -> eintrag.status
                                else -> ""
                            }

                            is Frachtschiffe -> when {
                                eintrag.fracht.isNotBlank() && eintrag.nach.isNotBlank() -> "📦 ${eintrag.fracht} → ${eintrag.nach}"
                                eintrag.fracht.isNotBlank() -> "📦 ${eintrag.fracht}"

                                eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                eintrag.status.isNotBlank() -> eintrag.status
                                else -> ""
                            }

                            is Arbeitsschiffe -> when {

                                eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                eintrag.status.isNotBlank() -> eintrag.status
                                else -> ""
                            }

                            is Traegerschiffe -> when {

                                eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                eintrag.status.isNotBlank() -> eintrag.status
                                else -> ""
                            }

                            is Uboote -> when {

                                eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                eintrag.status.isNotBlank() -> eintrag.status
                                else -> ""
                            }

                            is Eisenbahn -> {
                                val basis = when {
                                    eintrag.liniennummer.isNotBlank() -> "Linie ${eintrag.liniennummer}"
                                    eintrag.zielanzeiger.isNotBlank() -> "ZA: ${eintrag.zielanzeiger}"

                                    eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                    eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                if (!eintrag.lokbespannt) {
                                    val wagenCount = eintrag.fahrzeugnummer
                                        .split(",")
                                        .map { it.trim() }
                                        .count { it.isNotBlank() }

                                    if (basis.isNotBlank()) "$basis | ${wagenCount}W"
                                    else "| ${wagenCount}W"
                                } else {
                                    basis
                                }
                            }

                            is Gueterzuege -> when {
                                eintrag.fracht.isNotBlank() && eintrag.nach.isNotBlank() -> "📦 ${eintrag.fracht} → ${eintrag.nach}"
                                eintrag.fracht.isNotBlank() -> "📦 ${eintrag.fracht}"

                                eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                eintrag.status.isNotBlank() -> eintrag.status
                                else -> ""
                            }

                            is Arbeitszuege -> {
                                val basis = when {

                                    eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                    eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                if (!eintrag.lokbespannt) {
                                    val wagenCount = eintrag.fahrzeugnummer
                                        .split(",")
                                        .map { it.trim() }
                                        .count { it.isNotBlank() }

                                    if (basis.isNotBlank()) "$basis | ${wagenCount}W"
                                    else "| ${wagenCount}W"
                                } else {
                                    basis
                                }
                            }

                            is Stadtverkehr -> run {
                                val basis = when {
                                    eintrag.liniennummer.isNotBlank() -> "Linie ${eintrag.liniennummer}"
                                    eintrag.zielanzeiger.isNotBlank() -> "ZA: ${eintrag.zielanzeiger}"

                                    eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                    eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                val wagenCount =
                                    eintrag.fahrzeugnummern
                                        .split(",")
                                        .map { it.trim() }
                                        .count { it.isNotBlank() }

                                if (basis.isNotBlank()) "$basis | ${wagenCount}W" else "| ${wagenCount}W"
                            }

                            is Busse -> when {
                                eintrag.liniennummer.isNotBlank() -> "Linie ${eintrag.liniennummer}"
                                eintrag.zielanzeiger.isNotBlank() -> "ZA: ${eintrag.zielanzeiger}"

                                eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                eintrag.status.isNotBlank() -> eintrag.status
                                else -> ""
                            }

                            is Kleintransporter -> when {
                                eintrag.fracht.isNotBlank() && eintrag.nach.isNotBlank() -> "📦 ${eintrag.fracht} → ${eintrag.nach}"
                                eintrag.fracht.isNotBlank() -> "📦 ${eintrag.fracht}"

                                eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                eintrag.status.isNotBlank() -> eintrag.status
                                else -> ""
                            }

                            is Strasse -> when {

                                eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                eintrag.status.isNotBlank() -> eintrag.status
                                else -> ""
                            }

                            is Bikes -> when {

                                eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                eintrag.status.isNotBlank() -> eintrag.status
                                else -> ""
                            }

                            is Lkw -> when {
                                eintrag.fracht.isNotBlank() && eintrag.nach.isNotBlank() -> "📦 ${eintrag.fracht} → ${eintrag.nach}"
                                eintrag.fracht.isNotBlank() -> "📦 ${eintrag.fracht}"

                                eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                eintrag.status.isNotBlank() -> eintrag.status
                                else -> ""
                            }

                            is Spezialisten -> when {

                                eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                eintrag.status.isNotBlank() -> eintrag.status
                                else -> ""
                            }

                            is Blaulicht -> when {

                                eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                eintrag.status.isNotBlank() -> eintrag.status
                                else -> ""
                            }

                            is Panzer -> when {

                                eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                eintrag.status.isNotBlank() -> eintrag.status
                                else -> ""
                            }

                            is Weltraum -> when {
                                eintrag.flugnummer.isNotBlank() && eintrag.nach.isNotBlank() -> "Flug ${eintrag.flugnummer} → ${eintrag.nach}"
                                eintrag.flugnummer.isNotBlank() -> "Flug ${eintrag.flugnummer}"

                                eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                eintrag.status.isNotBlank() -> eintrag.status
                                else -> ""
                            }

                            is Achterbahnen -> when {
                                eintrag.status.isNotBlank() -> eintrag.status
                                else -> ""
                            }

                            is Anderes -> when {

                                eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                eintrag.status.isNotBlank() -> eintrag.status
                                else -> ""
                            }

                            else -> ""
                        }

                        val vermerk = eintrag.vermerkKatalog()

                        val lackierung = when (eintrag) {
                            is Eisenbahn -> {
                                val nummern = eintrag.fahrzeugnummer.split(",").map { it.trim() }
                                val lackierungen = eintrag.lackierung.split(",").map { it.trim() }
                                val index = nummern.indexOf(id)
                                when {
                                    index >= 0 && index < lackierungen.size && lackierungen[index].isNotBlank() -> lackierungen[index]
                                    else -> ""
                                }
                            }

                            is Stadtverkehr -> {
                                val nummern = eintrag.fahrzeugnummern.split(",").map { it.trim() }
                                val lackierungen = eintrag.lackierung.split(",").map { it.trim() }
                                val index = nummern.indexOf(id)
                                when {
                                    index >= 0 && index < lackierungen.size && lackierungen[index].isNotBlank() -> lackierungen[index]
                                    else -> ""
                                }
                            }

                            else -> when (eintrag) {
                                is Luftverkehr -> eintrag.lackierung
                                is Luftcargo -> eintrag.lackierung
                                is Luftarbeit -> eintrag.lackierung
                                is Drehfluegler -> eintrag.lackierung
                                is Aerostaten -> eintrag.lackierung
                                is Schiffe -> eintrag.lackierung
                                is Frachtschiffe -> eintrag.lackierung
                                is Arbeitsschiffe -> eintrag.lackierung
                                is Traegerschiffe -> eintrag.lackierung
                                is Uboote -> eintrag.lackierung
                                is Gueterzuege -> eintrag.lackierung
                                is Arbeitszuege -> eintrag.lackierung
                                is Busse -> eintrag.lackierung
                                is Kleintransporter -> eintrag.lackierung
                                is Strasse -> eintrag.lackierung
                                is Bikes -> eintrag.lackierung
                                is Lkw -> eintrag.lackierung
                                is Spezialisten -> eintrag.lackierung
                                is Blaulicht -> eintrag.lackierung
                                is Panzer -> eintrag.lackierung
                                is Weltraum -> eintrag.lackierung
                                is Achterbahnen -> eintrag.lackierung
                                is Anderes -> eintrag.lackierung
                                else -> ""
                            }
                        }

                        val einsatz = when (eintrag) {
                            is Luftarbeit -> eintrag.einsatz
                            is Drehfluegler -> eintrag.einsatz
                            is Aerostaten -> eintrag.einsatz
                            is Arbeitsschiffe -> eintrag.einsatz
                            is Traegerschiffe -> eintrag.einsatz
                            is Uboote -> eintrag.einsatz
                            is Strasse -> eintrag.einsatz
                            is Kleintransporter -> eintrag.einsatz
                            is Spezialisten -> eintrag.einsatz
                            is Blaulicht -> eintrag.einsatz
                            is Panzer -> eintrag.einsatz
                            is Weltraum -> eintrag.einsatz
                            is Anderes -> eintrag.einsatz
                            else -> ""
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(backgroundColor)
                                .padding(8.dp)
                        ) {

                            Row {

                                Box(
                                    modifier = Modifier.width(12.dp),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    if (showMarker) {
                                        Text(
                                            text = "•",
                                            color = Orange,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                }

                                Column(Modifier.weight(1f)) {

                                    Text(
                                        "${datum.ifBlank { "Datum unbekannt" }} | ${linie.ifBlank { "–" }} | ${ort.ifBlank { "Keine Ortsangabe" }}",
                                        color = textColor
                                    )

                                    if (vermerk.isNotBlank()) {
                                        Row(Modifier.padding(start = 16.dp, top = 2.dp)) {
                                            Text("↳❗ ", style = MaterialTheme.typography.bodySmall)
                                            Text(
                                                vermerk,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }

                                    if (lackierung.isNotBlank()) {
                                        Row(Modifier.padding(start = 16.dp, top = 2.dp)) {
                                            Text("↳💅 ", style = MaterialTheme.typography.bodySmall)
                                            Text(
                                                lackierung,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }

                                    if (einsatz.isNotBlank()) {
                                        Row(Modifier.padding(start = 16.dp, top = 2.dp)) {
                                            Text(
                                                "↳ Einsatz: ",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            Text(
                                                einsatz,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (zeitabstaendeSichtbar && index < eintraege.lastIndex) {
                            val abstand = zeitabstandKatalog(
                                eintraege[index + 1].datetimeKatalog(),
                                eintrag.datetimeKatalog()
                            )

                            if (abstand.isNotBlank()) {
                                Text(
                                    text = abstand,
                                    color = Color.Gray,
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 1.dp)
                                )
                            }
                        }
                    }
                }

                var linienExpanded by remember { mutableStateOf(false) }
                var wagenExpanded by remember { mutableStateOf(false) }

                if (flugListe.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { linienExpanded = !linienExpanded }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (flugListe.size == 1)
                                "Wurde auf einer Verbindung gesehen"
                            else
                                "Wurde auf ${flugListe.size} verschiedenen Verbindungen gesehen:",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )

                        Icon(
                            imageVector = if (linienExpanded)
                                Icons.Default.ExpandLess
                            else
                                Icons.Default.ExpandMore,
                            contentDescription = null
                        )
                    }

                    if (linienExpanded) {
                        flugListe.forEach { (linie, anzahl) ->
                            Text("• Flug $linie x$anzahl")
                        }
                    }
                }

                if (linienListe.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { linienExpanded = !linienExpanded }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (linienListe.size == 1)
                                "Wurde auf einer Linie gesehen"
                            else
                                "Wurde auf ${linienListe.size} verschiedenen Linien gesehen:",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )

                        Icon(
                            imageVector = if (linienExpanded)
                                Icons.Default.ExpandLess
                            else
                                Icons.Default.ExpandMore,
                            contentDescription = null
                        )
                    }

                    if (linienExpanded) {
                        linienListe.forEach { (linie, anzahl) ->
                            Text("• Linie $linie x$anzahl")
                        }
                    }
                }

                val kuppelInfo = stadtverkehrKuppelInfo ?: zugKuppelInfo

                if (kuppelInfo != null && kuppelInfo.wagenListe.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))

                    val anzahlWagen = kuppelInfo.wagenListe.size

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { wagenExpanded = !wagenExpanded }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Wurde mit ${
                                if (anzahlWagen == 1) "einem weiteren"
                                else "insgesamt $anzahlWagen"
                            } Wagen gesichtet:",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )

                        Icon(
                            imageVector = if (wagenExpanded)
                                Icons.Default.ExpandLess
                            else
                                Icons.Default.ExpandMore,
                            contentDescription = null
                        )
                    }

                    if (wagenExpanded) {
                        val sortierteListe =
                            kuppelInfo.wagenListe
                                .toList()
                                .sortedWith(
                                    compareByDescending<Pair<String, Int>> { it.second }
                                        .thenBy { it.first }
                                )

                        sortierteListe.forEach { (wagen, anzahl) ->
                            Text("• $wagen x$anzahl")
                        }
                    }
                }
            }
        },

        confirmButton = {

            IconButton(
                onClick = {
                    val fullText = buildString {
                        appendLine("$gattung $id")
                        if (!operator.isNullOrBlank()) appendLine(operator)
                        appendLine()

                        eintraege.forEach { eintrag ->

                            val datum = eintrag.datumKatalog()
                            val ort = eintrag.ortKatalog()

                            val linie = when (eintrag) {

                                is Luftverkehr -> when {
                                    eintrag.flugnummer.isNotBlank() && eintrag.iatanach.isNotBlank() -> "Flug ${eintrag.flugnummer} → ${eintrag.iatanach}"
                                    eintrag.flugnummer.isNotBlank() && eintrag.nach.isNotBlank() -> "Flug ${eintrag.flugnummer} → ${eintrag.nach}"
                                    eintrag.flugnummer.isNotBlank() -> "Flug ${eintrag.flugnummer}"
                                    eintrag.iatavon.isNotBlank() && eintrag.iatanach.isNotBlank() -> "${eintrag.iatavon} → ${eintrag.iatanach}"
                                    eintrag.iatanach.isNotBlank() -> "→ ${eintrag.iatanach}"
                                    eintrag.nach.isNotBlank() -> "→ ${
                                        eintrag.nach.substringBefore(
                                            '\n'
                                        )
                                    }"

                                    eintrag.iatavon.isNotBlank() -> "${eintrag.iatavon} → ?"
                                    eintrag.von.isNotBlank() -> "${eintrag.von.substringBefore('\n')} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                is Luftcargo -> when {
                                    eintrag.fracht.isNotBlank() && eintrag.iatanach.isNotBlank() -> "${eintrag.fracht} → ${eintrag.iatanach}"
                                    eintrag.fracht.isNotBlank() && eintrag.nach.isNotBlank() -> "📦 ${eintrag.fracht} → ${eintrag.nach}"
                                    eintrag.fracht.isNotBlank() -> "📦 ${eintrag.fracht}"
                                    eintrag.flugnummer.isNotBlank() && eintrag.iatanach.isNotBlank() -> "Flug ${eintrag.flugnummer} → ${eintrag.iatanach}"
                                    eintrag.flugnummer.isNotBlank() && eintrag.nach.isNotBlank() -> "Flug ${eintrag.flugnummer} → ${eintrag.nach}"
                                    eintrag.flugnummer.isNotBlank() -> "Flug ${eintrag.flugnummer}"
                                    eintrag.iatavon.isNotBlank() && eintrag.iatanach.isNotBlank() -> "${eintrag.iatavon} → ${eintrag.iatanach}"
                                    eintrag.iatanach.isNotBlank() -> "→ ${eintrag.iatanach}"
                                    eintrag.nach.isNotBlank() -> "→ ${
                                        eintrag.nach.substringBefore(
                                            '\n'
                                        )
                                    }"

                                    eintrag.iatavon.isNotBlank() -> "${eintrag.iatavon} → ?"
                                    eintrag.von.isNotBlank() -> "${eintrag.von.substringBefore('\n')} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                is Luftarbeit -> when {
                                    eintrag.flugnummer.isNotBlank() && eintrag.iatanach.isNotBlank() -> "Flug ${eintrag.flugnummer} → ${eintrag.iatanach}"
                                    eintrag.flugnummer.isNotBlank() && eintrag.nach.isNotBlank() -> "Flug ${eintrag.flugnummer} → ${eintrag.nach}"
                                    eintrag.flugnummer.isNotBlank() -> "Flug ${eintrag.flugnummer}"
                                    eintrag.iatavon.isNotBlank() && eintrag.iatanach.isNotBlank() -> "${eintrag.iatavon} → ${eintrag.iatanach}"
                                    eintrag.iatanach.isNotBlank() -> "→ ${eintrag.iatanach}"
                                    eintrag.nach.isNotBlank() -> "→ ${
                                        eintrag.nach.substringBefore(
                                            '\n'
                                        )
                                    }"

                                    eintrag.iatavon.isNotBlank() -> "${eintrag.iatavon} → ?"
                                    eintrag.von.isNotBlank() -> "${eintrag.von.substringBefore('\n')} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                is Drehfluegler -> when {
                                    eintrag.flugnummer.isNotBlank() && eintrag.nach.isNotBlank() -> "Flug ${eintrag.flugnummer} → ${eintrag.nach}"
                                    eintrag.flugnummer.isNotBlank() -> "Flug ${eintrag.flugnummer}"

                                    eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                    eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                is Aerostaten -> when {
                                    eintrag.flugnummer.isNotBlank() && eintrag.nach.isNotBlank() -> "Flug ${eintrag.flugnummer} → ${eintrag.nach}"
                                    eintrag.flugnummer.isNotBlank() -> "Flug ${eintrag.flugnummer}"

                                    eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                    eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                is Schiffe -> when {
                                    eintrag.liniennummer.isNotBlank() -> "Linie ${eintrag.liniennummer}"
                                    eintrag.zielanzeiger.isNotBlank() -> "ZA: ${eintrag.zielanzeiger}"

                                    eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                    eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                is Frachtschiffe -> when {
                                    eintrag.fracht.isNotBlank() && eintrag.nach.isNotBlank() -> "📦 ${eintrag.fracht} → ${eintrag.nach}"
                                    eintrag.fracht.isNotBlank() -> "📦 ${eintrag.fracht}"

                                    eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                    eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                is Arbeitsschiffe -> when {

                                    eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                    eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                is Traegerschiffe -> when {

                                    eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                    eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                is Uboote -> when {

                                    eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                    eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                is Eisenbahn -> {
                                    val basis = when {
                                        eintrag.liniennummer.isNotBlank() -> "Linie ${eintrag.liniennummer}"
                                        eintrag.zielanzeiger.isNotBlank() -> "ZA: ${eintrag.zielanzeiger}"

                                        eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                        eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                        eintrag.status.isNotBlank() -> eintrag.status
                                        else -> ""
                                    }

                                    if (!eintrag.lokbespannt) {
                                        val wagenCount = eintrag.fahrzeugnummer
                                            .split(",")
                                            .map { it.trim() }
                                            .count { it.isNotBlank() }

                                        if (basis.isNotBlank()) "$basis | ${wagenCount}W"
                                        else "| ${wagenCount}W"
                                    } else {
                                        basis
                                    }
                                }

                                is Gueterzuege -> when {
                                    eintrag.fracht.isNotBlank() && eintrag.nach.isNotBlank() -> "📦 ${eintrag.fracht} → ${eintrag.nach}"
                                    eintrag.fracht.isNotBlank() -> "📦 ${eintrag.fracht}"

                                    eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                    eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                is Arbeitszuege -> {
                                    val basis = when {

                                        eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                        eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                        eintrag.status.isNotBlank() -> eintrag.status
                                        else -> ""
                                    }

                                    if (!eintrag.lokbespannt) {
                                        val wagenCount = eintrag.fahrzeugnummer
                                            .split(",")
                                            .map { it.trim() }
                                            .count { it.isNotBlank() }

                                        if (basis.isNotBlank()) "$basis | ${wagenCount}W"
                                        else "| ${wagenCount}W"
                                    } else {
                                        basis
                                    }
                                }

                                is Stadtverkehr -> run {
                                    val basis = when {
                                        eintrag.liniennummer.isNotBlank() -> "Linie ${eintrag.liniennummer}"
                                        eintrag.zielanzeiger.isNotBlank() -> "ZA: ${eintrag.zielanzeiger}"

                                        eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                        eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                        eintrag.status.isNotBlank() -> eintrag.status
                                        else -> ""
                                    }

                                    val wagenCount =
                                        eintrag.fahrzeugnummern
                                            .split(",")
                                            .map { it.trim() }
                                            .count { it.isNotBlank() }

                                    if (basis.isNotBlank()) "$basis | ${wagenCount}W" else "| ${wagenCount}W"
                                }

                                is Busse -> when {
                                    eintrag.liniennummer.isNotBlank() -> "Linie ${eintrag.liniennummer}"
                                    eintrag.zielanzeiger.isNotBlank() -> "ZA: ${eintrag.zielanzeiger}"

                                    eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                    eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                is Kleintransporter -> when {
                                    eintrag.fracht.isNotBlank() && eintrag.nach.isNotBlank() -> "📦 ${eintrag.fracht} → ${eintrag.nach}"
                                    eintrag.fracht.isNotBlank() -> "📦 ${eintrag.fracht}"

                                    eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                    eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                is Strasse -> when {

                                    eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                    eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                is Bikes -> when {

                                    eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                    eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                is Lkw -> when {
                                    eintrag.fracht.isNotBlank() && eintrag.nach.isNotBlank() -> "📦 ${eintrag.fracht} → ${eintrag.nach}"
                                    eintrag.fracht.isNotBlank() -> "📦 ${eintrag.fracht}"

                                    eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                    eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                is Spezialisten -> when {

                                    eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                    eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                is Blaulicht -> when {

                                    eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                    eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                is Panzer -> when {

                                    eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                    eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                is Weltraum -> when {
                                    eintrag.flugnummer.isNotBlank() && eintrag.nach.isNotBlank() -> "Flug ${eintrag.flugnummer} → ${eintrag.nach}"
                                    eintrag.flugnummer.isNotBlank() -> "Flug ${eintrag.flugnummer}"

                                    eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                    eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                is Achterbahnen -> when {
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                is Anderes -> when {

                                    eintrag.nach.isNotBlank() -> "→ ${eintrag.nach}"
                                    eintrag.von.isNotBlank() -> "${eintrag.von} → ?"
                                    eintrag.status.isNotBlank() -> eintrag.status
                                    else -> ""
                                }

                                else -> ""
                            }

                            appendLine(
                                "${datum.ifBlank { "Datum unbekannt" }} | " +
                                        "${linie.ifBlank { "–" }} | " +
                                        ort.ifBlank { "Keine Ortsangabe" }
                            )

                            val vermerk = eintrag.vermerkKatalog()

                            if (vermerk.isNotBlank()) {
                                appendLine("  ! $vermerk")
                            }

                            val lackierung = when (eintrag) {
                                is Luftverkehr -> eintrag.lackierung
                                is Luftcargo -> eintrag.lackierung
                                is Luftarbeit -> eintrag.lackierung
                                is Drehfluegler -> eintrag.lackierung
                                is Aerostaten -> eintrag.lackierung
                                is Schiffe -> eintrag.lackierung
                                is Frachtschiffe -> eintrag.lackierung
                                is Arbeitsschiffe -> eintrag.lackierung
                                is Traegerschiffe -> eintrag.lackierung
                                is Uboote -> eintrag.lackierung
                                is Gueterzuege -> eintrag.lackierung
                                is Arbeitszuege -> eintrag.lackierung
                                is Busse -> eintrag.lackierung
                                is Kleintransporter -> eintrag.lackierung
                                is Strasse -> eintrag.lackierung
                                is Bikes -> eintrag.lackierung
                                is Lkw -> eintrag.lackierung
                                is Spezialisten -> eintrag.lackierung
                                is Blaulicht -> eintrag.lackierung
                                is Panzer -> eintrag.lackierung
                                is Weltraum -> eintrag.lackierung
                                is Achterbahnen -> eintrag.lackierung
                                is Anderes -> eintrag.lackierung
                                else -> ""
                            }

                            if (lackierung.isNotBlank()) {
                                appendLine("  Lackierung: $lackierung")
                            }

                            val einsatz = when (eintrag) {
                                is Luftarbeit -> eintrag.einsatz
                                is Drehfluegler -> eintrag.einsatz
                                is Aerostaten -> eintrag.einsatz
                                is Arbeitsschiffe -> eintrag.einsatz
                                is Traegerschiffe -> eintrag.einsatz
                                is Uboote -> eintrag.einsatz
                                is Strasse -> eintrag.einsatz
                                is Kleintransporter -> eintrag.einsatz
                                is Spezialisten -> eintrag.einsatz
                                is Blaulicht -> eintrag.einsatz
                                is Panzer -> eintrag.einsatz
                                is Weltraum -> eintrag.einsatz
                                is Anderes -> eintrag.einsatz
                                else -> ""
                            }

                            if (einsatz.isNotBlank()) {
                                appendLine("  Einsatz: $einsatz")
                            }

                            if (
                                (eintrag is Stadtverkehr && eintrag.mitgefahren) ||
                                (eintrag is Busse && eintrag.mitgefahren)
                            ) {
                                appendLine("  ✓ Mitgefahren")
                            }

                            if (
                                (eintrag is Stadtverkehr && eintrag.fremdeintrag) ||
                                (eintrag is Busse && eintrag.fremdeintrag)
                            ) {
                                appendLine("  ↳ Fremdeintrag")
                            }

                            appendLine()
                        }

                        val kuppelInfoShare = stadtverkehrKuppelInfo ?: zugKuppelInfo

                        if (kuppelInfoShare != null && kuppelInfoShare.wagenListe.isNotEmpty()) {

                            val anzahlWagen = kuppelInfoShare.wagenListe.size

                            appendLine()
                            appendLine(
                                "Wurde mit ${
                                    if (anzahlWagen == 1) "einem weiteren" else "insgesamt $anzahlWagen"
                                } Wagen gesichtet:"
                            )

                            val sortierteListe =
                                kuppelInfoShare.wagenListe
                                    .toList()
                                    .sortedWith(
                                        compareByDescending<Pair<String, Int>> { it.second }
                                            .thenBy { it.first }
                                    )

                            sortierteListe.forEach { (wagen, anzahl) ->
                                appendLine("• $wagen x$anzahl")
                            }
                        }
                    }

                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, fullText)
                        type = "text/plain"
                    }

                    val shareIntent = Intent.createChooser(sendIntent, "Teilen über")
                    context.startActivity(shareIntent)
                }

            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { zeitabstaendeSichtbar = !zeitabstaendeSichtbar }
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = "Zeitabstände ein-/ausblenden",
                            tint = Color.Black
                        )
                    }

                    Spacer(Modifier.weight(1f))

                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Teilen",
                        tint = Color.Black
                    )

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Schließen",
                            tint = Color.Black
                        )
                    }
                }
            }
        }
    )
}
