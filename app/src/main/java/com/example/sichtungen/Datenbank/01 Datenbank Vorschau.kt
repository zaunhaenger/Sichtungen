package com.example.sichtungen.Datenbank

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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

fun flugzeugIcon(status: String): String = when (status) {
    "Startet",
    "Steigflug",
    "Touch-and-Go",
        -> "🛫"

    "Landet",
    "Sinkflug",
    "Im Go-Around"
        -> "🛬"

    else -> "✈️"
}

private val platzhalterRegex = Regex("^[-,\\s]+$")

private fun String.istGueltigerEintrag(): Boolean =
    isNotBlank() && !matches(platzhalterRegex)

private fun StringBuilder.appendBildHinweis(bild: List<String>) {
    if (bild.isNotEmpty()) {
        append("\u00A0📸\u00A0x${bild.size}")
    }
}

@Composable
fun ListItem(item: Any, onClick: (Any) -> Unit, onLongClick: (Any) -> Unit) {
    val displayText = when (item) {

        is Luftverkehr -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")
            append(flugzeugIcon(item.status))

            val gattungText = when {
                item.hersteller.isNotBlank() && item.modell.isNotBlank() -> "${item.hersteller} ${item.modell}"
                item.hersteller.isNotBlank() -> "${item.gattung} ${item.hersteller}"
                item.modell.isNotBlank() -> "${item.gattung} ${item.modell}"
                item.bauform.isNotBlank() -> "${item.gattung} | ${item.bauform}"
                else -> item.gattung
            }
            append(" $gattungText")

            when {
                item.kennzeichen.isNotBlank() -> {
                    append(" | ${item.kennzeichen}")
                }

                item.betreiber.isNotBlank() -> {
                    append(" | ${item.betreiber}")
                }
            }

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.experimentell) append(" 📐")
            if (item.autonom) append(" \uD83E\uDD16")
            if (item.fahrzeugnummer.isNotBlank()) {
                append(" | ${item.fahrzeugnummer}")
                if (item.eigenname.isNotBlank()) {
                    append(" '${item.eigenname}'")
                }
            } else if (item.eigenname.isNotBlank()) {
                append(" | '${item.eigenname}'")
            }

            when {
                item.iatanach.isNotBlank() -> {
                    append(" | → ${item.iatanach}")
                }

                item.flugnummer.isNotBlank() -> {
                    append(" | ${item.flugnummer}")
                }

                item.nach.isNotBlank() -> {
                    append(" | → ${item.nach}")
                }

                item.status.isNotBlank() -> {
                    append(" | ${item.status}")
                }
            }

            append(
                " | " + when {
                    item.ort.isNotBlank() -> item.ort
                    item.position.isNotBlank() -> item.position
                    item.land.isNotBlank() -> item.land
                    else -> "Ort unbekannt"
                }
            )
            if (item.lackierung.isNotBlank()) append(" \uD83D\uDC85")
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" 🔥")
        }

        is Luftcargo -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")
            append(flugzeugIcon(item.status))
            if (item.militaer) append(" \uD83C\uDF96")

            val gattungText = when {
                item.hersteller.isNotBlank() && item.modell.isNotBlank() -> "${item.hersteller} ${item.modell}"
                item.hersteller.isNotBlank() -> "${item.gattung} ${item.hersteller}"
                item.modell.isNotBlank() -> "${item.gattung} ${item.modell}"
                item.bauform.isNotBlank() -> "${item.gattung} | ${item.bauform}"
                else -> item.gattung
            }
            append(" $gattungText")

            when {
                item.kennzeichen.isNotBlank() -> {
                    append(" | ${item.kennzeichen}")
                }

                item.betreiber.isNotBlank() -> {
                    append(" | ${item.betreiber}")
                }
            }

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.experimentell) append(" 📐")
            if (item.autonom) append(" \uD83E\uDD16")
            if (item.fahrzeugnummer.isNotBlank()) {
                append(" | ${item.fahrzeugnummer}")
                if (item.eigenname.isNotBlank()) {
                    append(" '${item.eigenname}'")
                }
            } else if (item.eigenname.isNotBlank()) {
                append(" | '${item.eigenname}'")
            }

            when {
                item.iatanach.isNotBlank() -> {
                    append(" | → ${item.iatanach}")
                }

                item.flugnummer.isNotBlank() -> {
                    append(" | ${item.flugnummer}")
                }

                item.nach.isNotBlank() -> {
                    append(" | → ${item.nach}")
                }

                item.status.isNotBlank() -> {
                    append(" | ${item.status}")
                }
            }

            append(
                " | " + when {
                    item.ort.isNotBlank() -> item.ort
                    item.position.isNotBlank() -> item.position
                    item.land.isNotBlank() -> item.land
                    else -> "Ort unbekannt"
                }
            )
            if (item.lackierung.isNotBlank()) append(" \uD83D\uDC85")
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" 🔥")
        }

        is Luftarbeit -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")
            append(flugzeugIcon(item.status))
            if (item.militaer) append(" \uD83C\uDF96")

            val gattungText = when {
                item.hersteller.isNotBlank() && item.modell.isNotBlank() -> "${item.hersteller} ${item.modell}"
                item.hersteller.isNotBlank() -> "${item.gattung} ${item.hersteller}"
                item.modell.isNotBlank() -> "${item.gattung} ${item.modell}"
                item.bauform.isNotBlank() -> "${item.gattung} | ${item.bauform}"
                else -> item.gattung
            }
            append(" $gattungText")

            when {
                item.kennzeichen.isNotBlank() -> {
                    append(" | ${item.kennzeichen}")
                }

                item.betreiber.isNotBlank() -> {
                    append(" | ${item.betreiber}")
                }
            }

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.experimentell) append(" 📐")
            if (item.autonom) append(" \uD83E\uDD16")
            if (item.fahrzeugnummer.isNotBlank()) {
                append(" | ${item.fahrzeugnummer}")
                if (item.eigenname.isNotBlank()) {
                    append(" '${item.eigenname}'")
                }
            } else if (item.eigenname.isNotBlank()) {
                append(" | '${item.eigenname}'")
            }

            when {
                item.iatanach.isNotBlank() -> {
                    append(" | → ${item.iatanach}")
                }

                item.flugnummer.isNotBlank() -> {
                    append(" | ${item.flugnummer}")
                }

                item.nach.isNotBlank() -> {
                    append(" | → ${item.nach}")
                }

                item.status.isNotBlank() -> {
                    append(" | ${item.status}")
                }
            }

            append(
                " | " + when {
                    item.ort.isNotBlank() -> item.ort
                    item.position.isNotBlank() -> item.position
                    item.land.isNotBlank() -> item.land
                    else -> "Ort unbekannt"
                }
            )
            if (item.lackierung.isNotBlank()) append(" \uD83D\uDC85")
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" 🔥")
        }

        is Drehfluegler -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")
            append("\uD83D\uDE81")
            if (item.militaer) append(" \uD83C\uDF96")

            val gattungText = when {
                item.hersteller.isNotBlank() && item.modell.isNotBlank() -> "${item.hersteller} ${item.modell}"
                item.hersteller.isNotBlank() -> "${item.gattung} ${item.hersteller}"
                item.modell.isNotBlank() -> "${item.gattung} ${item.modell}"
                item.bauform.isNotBlank() -> "${item.gattung} | ${item.bauform}"
                else -> item.gattung
            }
            append(" $gattungText")

            when {
                item.kennzeichen.isNotBlank() -> {
                    append(" | ${item.kennzeichen}")
                }

                item.betreiber.isNotBlank() -> {
                    append(" | ${item.betreiber}")
                }
            }

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.experimentell) append(" 📐")

            if (item.autonom) append(" \uD83E\uDD16")

            if (item.fahrzeugnummer.isNotBlank()) {
                append(" | ${item.fahrzeugnummer}")
                if (item.eigenname.isNotBlank()) {
                    append(" '${item.eigenname}'")
                }
            } else if (item.eigenname.isNotBlank()) {
                append(" | '${item.eigenname}'")
            }

            when {
                item.iatanach.isNotBlank() -> {
                    append(" | → ${item.iatanach}")
                }

                item.flugnummer.isNotBlank() -> {
                    append(" | ${item.flugnummer}")
                }

                item.nach.isNotBlank() -> {
                    append(" | → ${item.nach}")
                }

                item.status.isNotBlank() -> {
                    append(" | ${item.status}")
                }
            }

            append(
                " | " + when {
                    item.ort.isNotBlank() -> item.ort
                    item.position.isNotBlank() -> item.position
                    item.land.isNotBlank() -> item.land
                    else -> "Ort unbekannt"
                }
            )

            if (item.lackierung.isNotBlank()) append(" \uD83D\uDC85")
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")

            appendBildHinweis(item.bild)

            if (item.favorit) append(" 🔥")
        }

        is Aerostaten -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")
            append("\uD83C\uDF88")
            if (item.militaer) append(" \uD83C\uDF96")

            val gattungText = when {
                item.hersteller.isNotBlank() && item.modell.isNotBlank() -> "${item.hersteller} ${item.modell}"
                item.hersteller.isNotBlank() -> "${item.gattung} ${item.hersteller}"
                item.modell.isNotBlank() -> "${item.gattung} ${item.modell}"
                item.bauform.isNotBlank() -> "${item.gattung} | ${item.bauform}"
                else -> item.gattung
            }
            append(" $gattungText")

            when {
                item.kennzeichen.isNotBlank() -> {
                    append(" | ${item.kennzeichen}")
                }

                item.betreiber.isNotBlank() -> {
                    append(" | ${item.betreiber}")
                }
            }

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.experimentell) append(" 📐")

            if (item.autonom) append(" \uD83E\uDD16")

            if (item.fahrzeugnummer.isNotBlank()) {
                append(" | ${item.fahrzeugnummer}")
                if (item.eigenname.isNotBlank()) {
                    append(" '${item.eigenname}'")
                }
            } else if (item.eigenname.isNotBlank()) {
                append(" | '${item.eigenname}'")
            }

            when {
                item.iatanach.isNotBlank() -> {
                    append(" | → ${item.iatanach}")
                }

                item.flugnummer.isNotBlank() -> {
                    append(" | ${item.flugnummer}")
                }

                item.nach.isNotBlank() -> {
                    append(" | → ${item.nach}")
                }

                item.status.isNotBlank() -> {
                    append(" | ${item.status}")
                }
            }

            append(
                " | " + when {
                    item.ort.isNotBlank() -> item.ort
                    item.position.isNotBlank() -> item.position
                    item.land.isNotBlank() -> item.land
                    else -> "Ort unbekannt"
                }
            )

            if (item.lackierung.isNotBlank()) append(" \uD83D\uDC85")
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")

            appendBildHinweis(item.bild)

            if (item.favorit) append(" 🔥")
        }

        is Schiffe -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")

            val m = item.masten.toIntOrNull()

            val emoji = when {
                m != null && m > 0 -> "⛵\uFE0F"
                item.gattung in listOf("Boot", "Motorboot", "Yacht") -> "\uD83D\uDEA4"
                item.gattung in listOf("Ruderboot", "Kanu", "Kayak") -> "\uD83D\uDEF6"
                else -> "\uD83D\uDEA2"
            }

            append("$emoji ${item.gattung}")

            if (item.liniennummer.isNotBlank()) {
                append(" Linie ${item.liniennummer} |")
            }

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.autonom) append(" \uD83E\uDD16")
            if (item.experimentell) append(" 📐")

            if (item.eigenname.isNotBlank()) {
                append(" '${item.eigenname}'")
            } else if (item.fahrzeugnummer.isNotBlank()) {
                append(" ${item.fahrzeugnummer}")
            }

            // Wenn keine Liniennummer, Betreiber an dieser Stelle ausgeben
            if (item.liniennummer.isNotBlank()) {
                if (item.betreiber.isNotBlank()) {
                    append(" | ${item.betreiber}")
                } else {
                    when {
                        item.nach.isNotBlank() -> append(" | → ${item.nach}")
                        item.von.isNotBlank() -> append(" | ${item.von} →")
                    }
                }
            } else if (item.betreiber.isNotBlank()) {
                append(" | ${item.betreiber}")
            } else {
                when {
                    item.nach.isNotBlank() -> append(" | → ${item.nach}")
                    item.von.isNotBlank() -> append(" | ${item.von} →")
                }
            }

            append(" | ")
            append(
                when {
                    item.ort.isNotBlank() && item.gewaesser.isNotBlank() ->
                        "${item.ort}/${item.gewaesser}"

                    item.ort.isNotBlank() ->
                        item.ort

                    item.gewaesser.isNotBlank() ->
                        item.gewaesser

                    item.position.isNotBlank() ->
                        item.position

                    item.land.isNotBlank() ->
                        item.land

                    else ->
                        "Ort unbekannt"
                }
            )

            if (item.lackierung.isNotBlank()) append(" \uD83D\uDC85")
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")

            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)

            if (item.favorit) append(" 🔥")
        }


        is Frachtschiffe -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")
            append("⛴")
            if (item.militaer) append(" \uD83C\uDF96")
            append(" ${item.gattung}")

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.autonom) append(" \uD83E\uDD16")
            if (item.experimentell) append(" 📐")
            if (item.eigenname.isNotBlank()) {
                append(" '${item.eigenname}'")
            } else if (item.fahrzeugnummer.isNotBlank()) {
                append(" ${item.fahrzeugnummer}")
            }
            if (item.fracht.isNotBlank()) append(" | \uD83D\uDCE6 ${item.fracht}")

            append(" | ")
            append(
                when {
                    item.ort.isNotBlank() && item.gewaesser.isNotBlank() ->
                        "${item.ort}/${item.gewaesser}"

                    item.ort.isNotBlank() ->
                        item.ort

                    item.gewaesser.isNotBlank() ->
                        item.gewaesser

                    item.position.isNotBlank() ->
                        item.position

                    item.land.isNotBlank() ->
                        item.land

                    else ->
                        "Ort unbekannt"
                }
            )

            if (item.lackierung.isNotBlank()) append(" \uD83D\uDC85")
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" 🔥")
        }

        is Arbeitsschiffe -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")
            append("\uD83D\uDEDF")
            if (item.militaer) append(" \uD83C\uDF96")
            append(" ${item.gattung}")

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.autonom) append(" \uD83E\uDD16")
            if (item.experimentell) append(" 📐")

            if (item.eigenname.isNotBlank()) {
                append(" '${item.eigenname}'")
            } else if (item.fahrzeugnummer.isNotBlank()) {
                append(" ${item.fahrzeugnummer}")
            }

            append(" | ")
            append(
                when {
                    item.ort.isNotBlank() && item.gewaesser.isNotBlank() ->
                        "${item.ort}/${item.gewaesser}"

                    item.ort.isNotBlank() ->
                        item.ort

                    item.gewaesser.isNotBlank() ->
                        item.gewaesser

                    item.position.isNotBlank() ->
                        item.position

                    item.land.isNotBlank() ->
                        item.land

                    else ->
                        "Ort unbekannt"
                }
            )

            if (item.lackierung.isNotBlank()) append(" \uD83D\uDC85")
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" 🔥")
        }

        is Traegerschiffe -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")
            append("\uD83D\uDEDF")
            if (item.militaer) append(" \uD83C\uDF96")
            append(" ${item.gattung}")

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.autonom) append(" \uD83E\uDD16")
            if (item.experimentell) append(" 📐")

            if (item.eigenname.isNotBlank()) {
                append(" '${item.eigenname}'")
            } else if (item.fahrzeugnummer.isNotBlank()) {
                append(" ${item.fahrzeugnummer}")
            }

            append(" | ")
            append(
                when {
                    item.ort.isNotBlank() && item.gewaesser.isNotBlank() ->
                        "${item.ort}/${item.gewaesser}"

                    item.ort.isNotBlank() ->
                        item.ort

                    item.gewaesser.isNotBlank() ->
                        item.gewaesser

                    item.position.isNotBlank() ->
                        item.position

                    item.land.isNotBlank() ->
                        item.land

                    else ->
                        "Ort unbekannt"
                }
            )

            if (item.lackierung.isNotBlank()) append(" \uD83D\uDC85")
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" 🔥")
        }

        is Uboote -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")
            append("\uD83C\uDF0A")
            if (item.militaer) append(" \uD83C\uDF96")
            append(" ${item.gattung}")

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.autonom) append(" \uD83E\uDD16")
            if (item.experimentell) append(" 📐")
            if (item.eigenname.isNotBlank()) {
                append(" '${item.eigenname}'")
            } else if (item.fahrzeugnummer.isNotBlank()) {
                append(" ${item.fahrzeugnummer}")
            }

            append(" | ")
            append(
                when {
                    item.ort.isNotBlank() && item.gewaesser.isNotBlank() ->
                        "${item.ort}/${item.gewaesser}"

                    item.ort.isNotBlank() ->
                        item.ort

                    item.gewaesser.isNotBlank() ->
                        item.gewaesser

                    item.position.isNotBlank() ->
                        item.position

                    item.land.isNotBlank() ->
                        item.land

                    else ->
                        "Ort unbekannt"
                }
            )

            if (item.lackierung.isNotBlank()) append(" \uD83D\uDC85")
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" 🔥")
        }


        is Eisenbahn -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")

            append(if (item.lokbespannt) "\uD83D\uDE82 " else "\uD83D\uDE89 ")

            val prefix = buildString {
                if (item.doppeldecker) append("Dosto-")
                if (item.traktion) append("Zahnrad-")
            }

            append("$prefix${item.produkt.ifBlank { item.gattung }}")

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.autonom) append(" \uD83E\uDD16")
            if (item.experimentell) append(" 📐")

            if (item.liniennummer.isNotBlank()) {
                append(" ${item.liniennummer}")
                if (item.zugnummer.isNotBlank()) append(" ${item.zugnummer}")
            } else if (item.zugnummer.isNotBlank()) {
                append(" ${item.zugnummer}")
            } else if (item.zielanzeiger.isNotBlank()) {
                append(" | ZA: ${item.zielanzeiger}")
            } else if (item.nach.isNotBlank()) {
                append(" | → ${item.nach}")
            } else if (item.von.isNotBlank()) {
                append(" | ${item.von} →")
            } else if (item.status.isNotBlank()) {
                append(" | ${item.status}")
            }

            val namenOderNummern = item.eigenname.split(",").map { it.trim() }
            val nummern = item.fahrzeugnummer.split(",").map { it.trim() }
            val uicList = item.uic.split(",").map { it.trim() }
            val lackierungen = item.lackierung.split(",").map { it.trim() }

            val max = maxOf(namenOderNummern.size, nummern.size, uicList.size, lackierungen.size)

            val anzeigen = mutableListOf<String>()
            var countOhneNameOderNummer = 0

            for (i in 0 until max) {
                val name = namenOderNummern.getOrNull(i).orEmpty()
                val nummer = nummern.getOrNull(i).orEmpty()
                val uic = uicList.getOrNull(i).orEmpty()
                val lack = lackierungen.getOrNull(i).orEmpty()

                val hatNameOderNummer =
                    name.istGueltigerEintrag() ||
                            nummer.istGueltigerEintrag()

                val hatUicOderLack = uic.isNotBlank() || lack.isNotBlank()

                when {
                    hatNameOderNummer -> {
                        if (name.isNotBlank() && !name.matches(Regex("^[-,\\s]+$"))) {
                            anzeigen.add("'$name'")
                        } else {
                            anzeigen.add(nummer)
                        }
                    }

                    hatUicOderLack -> countOhneNameOderNummer++
                }
            }

            if (anzeigen.isNotEmpty()) {
                val base = anzeigen.joinToString(", ")
                if (countOhneNameOderNummer > 0) append(" | $base, +$countOhneNameOderNummer")
                else append(" | $base")
            } else if (countOhneNameOderNummer > 1) {
                append(" | $countOhneNameOderNummer Fahrzeuge")
            } else if (item.modell.isNotBlank()) {
                append(" | ${item.modell}")
            }

            append(
                " | " + when {
                    item.ort.isNotBlank() -> item.ort
                    item.position.isNotBlank() -> item.position
                    item.land.isNotBlank() -> item.land
                    else -> "Ort unbekannt"
                }
            )
            if (item.lackierung.isNotBlank() && !item.lackierung.matches(Regex("^[-,\\s]+$"))) {
                append(" \uD83D\uDC85")
            }
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" 🔥")
        }

        is Gueterzuege -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")

            append(if (item.lokbespannt) "\uD83D\uDE82 " else "\uD83D\uDE86 ")
            if (item.militaer) append(" \uD83C\uDF96")

            val prefix = buildString {
                if (item.traktion) append("Zahnrad-")
            }

            append("$prefix${item.gattung}")

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.autonom) append(" \uD83E\uDD16")
            if (item.experimentell) append(" 📐")

            if (item.liniennummer.isNotBlank()) {
                append(" ${item.liniennummer}")
                if (item.nach.isNotBlank()) {
                    append(" → ${item.nach}")
                }
            } else if (item.nach.isNotBlank()) {
                append(" | → ${item.nach}")
            } else if (item.von.isNotBlank()) {
                append(" | ${item.von} →")
            } else if (item.status.isNotBlank()) {
                append(" | ${item.status}")
            }

            val namenOderNummern = item.eigenname.split(",").map { it.trim() }
            val nummern = item.fahrzeugnummer.split(",").map { it.trim() }
            val uicList = item.uic.split(",").map { it.trim() }
            val lackierungen = item.lackierung.split(",").map { it.trim() }

            val max = maxOf(namenOderNummern.size, nummern.size, uicList.size, lackierungen.size)

            val anzeigen = mutableListOf<String>()
            var countOhneNameOderNummer = 0

            for (i in 0 until max) {
                val name = namenOderNummern.getOrNull(i).orEmpty()
                val nummer = nummern.getOrNull(i).orEmpty()
                val uic = uicList.getOrNull(i).orEmpty()
                val lack = lackierungen.getOrNull(i).orEmpty()

                val hatNameOderNummer =
                    name.istGueltigerEintrag() ||
                            nummer.istGueltigerEintrag()

                val hatUicOderLack = uic.isNotBlank() || lack.isNotBlank()

                when {
                    hatNameOderNummer -> {
                        if (name.isNotBlank() && !name.matches(Regex("^[-,\\s]+$"))) {
                            anzeigen.add("'$name'")
                        } else {
                            anzeigen.add(nummer)
                        }
                    }

                    hatUicOderLack -> countOhneNameOderNummer++
                }
            }

            if (anzeigen.isNotEmpty()) {
                val base = anzeigen.joinToString(", ")
                if (countOhneNameOderNummer > 0) append(" | $base, +$countOhneNameOderNummer")
                else append(" | $base")
            } else if (countOhneNameOderNummer > 1) {
                append(" | $countOhneNameOderNummer Fahrzeuge")
            } else if (item.modell.isNotBlank()) {
                append(" | ${item.modell}")
            }

            if (item.fracht.isNotBlank()) append(" | \uD83D\uDCE6 ${item.fracht}")
            append(
                " | " + when {
                    item.ort.isNotBlank() -> item.ort
                    item.position.isNotBlank() -> item.position
                    item.land.isNotBlank() -> item.land
                    else -> "Ort unbekannt"
                }
            )
            if (item.lackierung.isNotBlank() && !item.lackierung.matches(Regex("^[-,\\s]+$"))) {
                append(" \uD83D\uDC85")
            }
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" 🔥")
        }


        is Arbeitszuege -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")

            val prefix = buildString {
                if (item.traktion) append("Zahnrad-")
            }

            if (item.militaer) append(" \uD83C\uDF96")

            append(
                if (item.lokbespannt) {
                    "\uD83D\uDE82 $prefix${item.gattung}"
                } else {
                    "\uD83D\uDE87 $prefix${item.gattung}"
                }
            )

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.autonom) append(" 🤖")
            if (item.experimentell) append(" 📐")

            if (item.nach.isNotBlank()) {
                append(" | → ${item.nach}")
            } else if (item.von.isNotBlank()) {
                append(" | ${item.von} →")
            } else if (item.status.isNotBlank()) {
                append(" | ${item.status}")
            }

            val namenOderNummern = item.eigenname.split(",").map { it.trim() }
            val nummern = item.fahrzeugnummer.split(",").map { it.trim() }
            val uicList = item.uic.split(",").map { it.trim() }
            val lackierungen = item.lackierung.split(",").map { it.trim() }

            val max = maxOf(namenOderNummern.size, nummern.size, uicList.size, lackierungen.size)

            val anzeigen = mutableListOf<String>()
            var countOhneNameOderNummer = 0

            for (i in 0 until max) {
                val name = namenOderNummern.getOrNull(i).orEmpty()
                val nummer = nummern.getOrNull(i).orEmpty()
                val uic = uicList.getOrNull(i).orEmpty()
                val lack = lackierungen.getOrNull(i).orEmpty()

                val hatNameOderNummer =
                    name.istGueltigerEintrag() ||
                            nummer.istGueltigerEintrag()

                val hatUicOderLack = uic.isNotBlank() || lack.isNotBlank()

                when {
                    hatNameOderNummer -> {
                        if (name.isNotBlank() && !name.matches(Regex("^[-,\\s]+$"))) {
                            anzeigen.add("'$name'")
                        } else {
                            anzeigen.add(nummer)
                        }
                    }

                    hatUicOderLack -> countOhneNameOderNummer++
                }
            }

            if (anzeigen.isNotEmpty()) {
                val base = anzeigen.joinToString(", ")
                if (countOhneNameOderNummer > 0) append(" | $base, +$countOhneNameOderNummer")
                else append(" | $base")
            } else if (countOhneNameOderNummer > 1) {
                append(" | $countOhneNameOderNummer Fahrzeuge")
            } else if (item.modell.isNotBlank()) {
                append(" | ${item.modell}")
            }

            append(
                " | " + when {
                    item.ort.isNotBlank() -> item.ort
                    item.position.isNotBlank() -> item.position
                    item.land.isNotBlank() -> item.land
                    else -> "Ort unbekannt"
                }
            )
            if (item.lackierung.isNotBlank() && !item.lackierung.matches(Regex("^[-,\\s]+$"))) {
                append(" \uD83D\uDC85")
            }
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" 🔥")
        }


        is Stadtverkehr -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")

            append(
                when (item.gattung) {
                    "U-Bahn", "Ubahn", "Subway", "Metro" -> "🚇 "
                    "Hängebahn", "Schwebebahn" -> "\uD83D\uDE9F "
                    "Monorail", "Einschienenbahn", "Magnetschwebebahn" -> "\uD83D\uDE9D "
                    else -> "\uD83D\uDE8B "
                }
            )

            val prefix = buildString {
                if (item.doppeldecker) append("Doppelstock-")
                if (item.traktion) append("Zahnrad-")
            }

            append("$prefix${item.gattung}")

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.autonom) append(" \uD83E\uDD16")
            if (item.experimentell) append(" 📐")

            if (item.liniennummer.isNotBlank()) {
                append(" Linie ${item.liniennummer}")
                if (item.kursnummer.isNotBlank()) append("/${item.kursnummer}")
            } else if (item.zielanzeiger.isNotBlank()) {
                append(" | ZA: ${item.zielanzeiger}")
            } else if (item.nach.isNotBlank()) {
                append(" | → ${item.nach}")
            } else if (item.von.isNotBlank()) {
                append(" | ${item.von} →")
            } else if (item.status.isNotBlank()) {
                append(" | ${item.status}")
            }

            val nummern = item.fahrzeugnummern.split(",").map { it.trim() }
            val namen = item.eigenname.split(",").map { it.trim() }
            val lackierungen = item.lackierung.split(",").map { it.trim() }

            val max = maxOf(nummern.size, namen.size, lackierungen.size)

            val anzeigen = mutableListOf<String>()
            var countOhneNameOderNummer = 0

            for (i in 0 until max) {
                val name = namen.getOrNull(i).orEmpty()
                val nummer = nummern.getOrNull(i).orEmpty()
                val lack = lackierungen.getOrNull(i).orEmpty()

                val hatNameOderNummer =
                    name.istGueltigerEintrag() ||
                            nummer.istGueltigerEintrag()

                val hatNurLack = lack.isNotBlank() && !hatNameOderNummer

                when {
                    hatNameOderNummer -> {
                        if (name.isNotBlank() && !name.matches(Regex("^[-,\\s]+$"))) {
                            anzeigen.add("'$name'")
                        } else {
                            anzeigen.add(nummer)
                        }
                    }

                    hatNurLack -> countOhneNameOderNummer++
                }
            }

            if (anzeigen.isNotEmpty()) {
                val base = anzeigen.joinToString(", ")
                if (countOhneNameOderNummer > 0) append(" | $base, +$countOhneNameOderNummer")
                else append(" | $base")
            } else if (countOhneNameOderNummer > 1) {
                append(" | $countOhneNameOderNummer Fahrzeuge")
            } else if (item.modell.isNotBlank()) {
                append(" | ${item.modell}")
            }

            if (item.fracht.isNotBlank()) append(" | \uD83D\uDCE6 ${item.fracht}")

            append(
                " | " + when {
                    item.ort.isNotBlank() -> item.ort
                    item.position.isNotBlank() -> item.position
                    item.land.isNotBlank() -> item.land
                    else -> "Ort unbekannt"
                }
            )

            if (item.lackierung.isNotBlank() && !item.lackierung.matches(Regex("^[-,\\s]+$"))) append(
                " \uD83D\uDC85"
            )
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" 🔥")
        }

        is Busse -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")

            val prefix = buildString {
                if (item.doppeldecker) append("Doppeldecker-")
            }

            append(
                when (item.gattung) {
                    "O-Bus", "Obus", "Oberleitungsbus", "Trolleybus" ->
                        "\uD83D\uDE8E $prefix${item.gattung}"

                    else ->
                        "\uD83D\uDE8C $prefix${item.gattung}"
                }
            )

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.experimentell) append(" 📐")
            if (item.autonom) append(" \uD83E\uDD16")

            if (item.liniennummer.isNotBlank()) {
                append(" Linie ${item.liniennummer}")
                if (item.kursnummer.isNotBlank()) append("/${item.kursnummer}")
            } else if (item.zielanzeiger.isNotBlank()) {
                append(" | ZA: ${item.zielanzeiger}")
            } else if (item.nach.isNotBlank()) {
                append(" | → ${item.nach}")
            } else if (item.von.isNotBlank()) {
                append(" | ${item.von} →")
            } else if (item.status.isNotBlank()) {
                append(" | ${item.status}")
            }

            if (item.hersteller.isNotBlank() && item.modell.isNotBlank()) {
                append(" | ${item.hersteller} ${item.modell}")
            } else if (item.hersteller.isNotBlank()) {
                append(" | ${item.hersteller}")
            } else if (item.modell.isNotBlank()) {
                append(" | ${item.modell}")
            }

            if (item.eigenname.isNotBlank()) {
                append(" | '${item.eigenname}'")
            } else if (item.fahrzeugnummer.isNotBlank()) {
                append(" | ${item.fahrzeugnummer}")
            } else if (item.kfz.isNotBlank()) {
                append(" | ${item.kfz}")
            }

            if (item.fracht.isNotBlank()) append(" | \uD83D\uDCE6 ${item.fracht}")

            append(
                " | " + when {
                    item.ort.isNotBlank() -> item.ort
                    item.position.isNotBlank() -> item.position
                    item.land.isNotBlank() -> item.land
                    else -> "Ort unbekannt"
                }
            )

            if (item.lackierung.isNotBlank()) append(" \uD83D\uDC85")
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" 🔥")
        }

        is Kleintransporter -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")
            append(if (item.blinklicht) "🚨" else "\uD83D\uDE90")
            if (item.militaer) append(" \uD83C\uDF96")

            val gattungText = when {
                item.hersteller.isNotBlank() && item.modell.isNotBlank() -> "${item.hersteller} ${item.modell}"
                item.hersteller.isNotBlank() -> "${item.gattung} ${item.hersteller}"
                item.modell.isNotBlank() -> "${item.gattung} ${item.modell}"
                item.einsatz.isNotBlank() -> "${item.gattung} ${item.einsatz}"
                else -> item.gattung
            }
            append(" $gattungText")

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.experimentell) append(" 📐")
            if (item.autonom) append(" \uD83E\uDD16")

            if (item.eigenname.isNotBlank()) {
                append(" | '${item.eigenname}'")
            } else if (item.fahrzeugnummer.isNotBlank()) {
                append(" | ${item.fahrzeugnummer}")
            } else if (item.kfz.isNotBlank()) {
                append(" | ${item.kfz}")
            }

            if (item.betreiber.isNotBlank()) append(" | ${item.betreiber}")

            if (item.fracht.isNotBlank()) {
                append(" | \uD83D\uDCE6 ${item.fracht}")
            } else if (item.status.isNotBlank()) {
                append(" | ${item.status}")
            }

            append(
                " | " + when {
                    item.ort.isNotBlank() -> item.ort
                    item.position.isNotBlank() -> item.position
                    item.land.isNotBlank() -> item.land
                    else -> "Ort unbekannt"
                }
            )
            if (item.lackierung.isNotBlank()) append(" \uD83D\uDC85")
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" 🔥")
        }

        is Strasse -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")
            append(
                when (item.gattung) {
                    "Taxi" -> "\uD83D\uDE96"
                    else -> "\uD83D\uDE97"
                }
            )

            if (item.militaer) append(" \uD83C\uDF96")

            val gattungText = when {
                item.hersteller.isNotBlank() && item.modell.isNotBlank() -> "${item.hersteller} ${item.modell}"
                item.hersteller.isNotBlank() && item.bauform.isNotBlank() -> "${item.hersteller} | ${item.bauform}"
                item.hersteller.isNotBlank() -> "${item.gattung} ${item.hersteller}"
                item.modell.isNotBlank() -> "${item.gattung} ${item.modell}"
                item.bauform.isNotBlank() -> "${item.gattung} | ${item.bauform}"
                else -> item.gattung
            }
            append(" $gattungText")

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.experimentell) append(" 📐")
            if (item.autonom) append(" \uD83E\uDD16")

            if (item.eigenname.isNotBlank()) {
                append(" | '${item.eigenname}'")
            } else if (item.fahrzeugnummer.isNotBlank()) {
                append(" | ${item.fahrzeugnummer}")
            } else if (item.kfz.isNotBlank()) {
                append(" | ${item.kfz}")
            }

            if (item.betreiber.isNotBlank()) append(" | ${item.betreiber}")
            if (item.status.isNotBlank()) append(" | ${item.status}")
            append(
                " | " + when {
                    item.ort.isNotBlank() -> item.ort
                    item.position.isNotBlank() -> item.position
                    item.land.isNotBlank() -> item.land
                    else -> "Ort unbekannt"
                }
            )
            if (item.lackierung.isNotBlank()) append(" \uD83D\uDC85")
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" 🔥")
        }

        is Motorrad -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")
            append(
                when (item.gattung) {
                    "S-Pedelec", "Roller", "Mofa", "Moped" -> "\uD83D\uDEF5"
                    else -> "\uD83C\uDFCD"
                }
            )

            if (item.militaer) append(" \uD83C\uDF96")

            val gattungText = when {
                item.hersteller.isNotBlank() && item.modell.isNotBlank() -> "${item.hersteller} ${item.modell}"
                item.hersteller.isNotBlank() && item.bauform.isNotBlank() -> "${item.hersteller} | ${item.bauform}"
                item.hersteller.isNotBlank() -> "${item.gattung} ${item.hersteller}"
                item.modell.isNotBlank() -> "${item.gattung} ${item.modell}"
                item.bauform.isNotBlank() -> "${item.gattung} | ${item.bauform}"
                else -> item.gattung
            }
            append(" $gattungText")

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.experimentell) append(" 📐")
            if (item.autonom) append(" \uD83E\uDD16")

            if (item.eigenname.isNotBlank()) {
                append(" | '${item.eigenname}'")
            } else if (item.fahrzeugnummer.isNotBlank()) {
                append(" | ${item.fahrzeugnummer}")
            } else if (item.kfz.isNotBlank()) {
                append(" | ${item.kfz}")
            }

            if (item.betreiber.isNotBlank()) append(" | ${item.betreiber}")
            if (item.status.isNotBlank()) append(" | ${item.status}")
            append(
                " | " + when {
                    item.ort.isNotBlank() -> item.ort
                    item.position.isNotBlank() -> item.position
                    item.land.isNotBlank() -> item.land
                    else -> "Ort unbekannt"
                }
            )
            if (item.lackierung.isNotBlank()) append(" \uD83D\uDC85")
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" 🔥")
        }

        is Bikes -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")

            append("🚲 ")

            val prefix = buildString {
                if (item.motor) append("E-")
                if (item.tandem) append("Tandem-")
            }

            append("$prefix${item.gattung}")

            val gattungText = when {
                item.hersteller.isNotBlank() && item.modell.isNotBlank() ->
                    "${item.hersteller} ${item.modell}"

                item.hersteller.isNotBlank() && item.bauform.isNotBlank() ->
                    "${item.hersteller} | ${item.bauform}"

                item.hersteller.isNotBlank() -> item.hersteller
                item.modell.isNotBlank() -> item.modell
                item.bauform.isNotBlank() -> item.bauform

                else -> ""
            }

            if (gattungText.isNotBlank()) {
                append(" $gattungText")
            }

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.experimentell) append(" 📐")

            if (item.eigenname.isNotBlank()) {
                append(" | '${item.eigenname}'")
            } else if (item.fahrzeugnummer.isNotBlank()) {
                append(" | ${item.fahrzeugnummer}")
            }
            if (item.betreiber.isNotBlank()) append(" | ${item.betreiber}")
            if (item.status.isNotBlank()) append(" | ${item.status}")
            append(
                " | " + when {
                    item.ort.isNotBlank() -> item.ort
                    item.position.isNotBlank() -> item.position
                    item.land.isNotBlank() -> item.land
                    else -> "Ort unbekannt"
                }
            )
            if (item.lackierung.isNotBlank()) append(" \uD83D\uDC85")
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" 🔥")
        }

        is Lkw -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")
            append(if (item.blinklicht) "🚨" else "\uD83D\uDE9B")
            if (item.militaer) append(" \uD83C\uDF96")

            val gattungText = when {
                item.hersteller.isNotBlank() && item.modell.isNotBlank() -> "${item.hersteller} ${item.modell}"
                item.hersteller.isNotBlank() -> "${item.gattung} ${item.hersteller}"
                item.modell.isNotBlank() -> "${item.gattung} ${item.modell}"
                item.einsatz.isNotBlank() -> "${item.gattung} ${item.einsatz}"
                else -> item.gattung
            }
            append(" $gattungText")

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.experimentell) append(" 📐")
            if (item.autonom) append(" \uD83E\uDD16")

            if (item.eigenname.isNotBlank()) {
                append(" | '${item.eigenname}'")
            } else if (item.fahrzeugnummer.isNotBlank()) {
                append(" | ${item.fahrzeugnummer}")
            } else if (item.kfz.isNotBlank()) {
                append(" | ${item.kfz}")
            }

            if (item.betreiber.isNotBlank()) append(" | ${item.betreiber}")

            if (item.fracht.isNotBlank()) {
                append(" | \uD83D\uDCE6 ${item.fracht}")
            } else if (item.status.isNotBlank()) {
                append(" | ${item.status}")
            }

            append(
                " | " + when {
                    item.ort.isNotBlank() -> item.ort
                    item.position.isNotBlank() -> item.position
                    item.land.isNotBlank() -> item.land
                    else -> "Ort unbekannt"
                }
            )
            if (item.lackierung.isNotBlank()) append(" \uD83D\uDC85")
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" 🔥")
        }

        is Spezialisten -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")

            append(
                if (item.blinklicht) {
                    "🚨${if (item.militaer) " 🎖" else ""} ${item.gattung}"
                } else {
                    when (item.gattung) {
                        "Trecker",
                        "Traktor",
                        "Tracschlepper",
                        "Knickschlepper",
                        "Raupenschlepper",
                        "Mähdrescher",
                        "Feldhäcksler",
                        "Forstmaschine" ->
                            "\uD83D\uDE9C${if (item.militaer) " 🎖" else ""} ${if (item.zweiwege) "Zweiwege-" else ""}${item.gattung}"

                        else ->
                            "\uD83D\uDEE0\uFE0F${if (item.militaer) " 🎖" else ""} ${if (item.zweiwege) "Zweiwege-" else ""}${item.gattung}"
                    }
                }
            )

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.experimentell) append(" 📐")

            if (item.hersteller.isNotBlank() && item.modell.isNotBlank()) {
                append(" | ${item.hersteller} ${item.modell}")
            } else if (item.hersteller.isNotBlank()) {
                append(" | ${item.hersteller}")
            } else if (item.modell.isNotBlank()) {
                append(" | ${item.modell}")
            }
            if (item.autonom) append(" \uD83E\uDD16")

            if (item.eigenname.isNotBlank()) {
                append(" | '${item.eigenname}'")
            } else if (item.fahrzeugnummer.isNotBlank()) {
                append(" | ${item.fahrzeugnummer}")
            } else if (item.kfz.isNotBlank()) {
                append(" | ${item.kfz}")
            } else if (item.betreiber.isNotBlank()) {
                append(" | ${item.betreiber}")
            }

            append(
                " | " + when {
                    item.ort.isNotBlank() -> item.ort
                    item.position.isNotBlank() -> item.position
                    item.land.isNotBlank() -> item.land
                    else -> "Ort unbekannt"
                }
            )
            if (item.lackierung.isNotBlank()) append(" \uD83D\uDC85")
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" 🔥")
        }

        is Blaulicht -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")

            val gattungPrefix = if (item.zweiwege) "Zweiwege-" else ""

            append(
                if (item.blinklicht) {
                    "🚨${if (item.militaer) " 🎖" else ""} $gattungPrefix${item.gattung}"
                } else {
                    "\uD83D\uDE93${if (item.militaer) " 🎖" else ""} $gattungPrefix${item.gattung}"
                }
            )

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.experimentell) append(" 📐")

            if (item.hersteller.isNotBlank() && item.modell.isNotBlank()) {
                append(" | ${item.hersteller} ${item.modell}")
            } else if (item.hersteller.isNotBlank()) {
                append(" | ${item.hersteller}")
            } else if (item.modell.isNotBlank()) {
                append(" | ${item.modell}")
            }
            if (item.autonom) append(" \uD83E\uDD16")

            if (item.eigenname.isNotBlank()) {
                append(" | '${item.eigenname}'")
            } else if (item.fahrzeugnummer.isNotBlank()) {
                append(" | ${item.fahrzeugnummer}")
            } else if (item.kfz.isNotBlank()) {
                append(" | ${item.kfz}")
            }

            append(
                " | " + when {
                    item.ort.isNotBlank() -> item.ort
                    item.position.isNotBlank() -> item.position
                    item.land.isNotBlank() -> item.land
                    else -> "Ort unbekannt"
                }
            )
            if (item.lackierung.isNotBlank()) append(" \uD83D\uDC85")
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" \uD83D\uDD25")
        }


        is Panzer -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")

            append(
                if (item.fahrwerk) {
                    "\uD83D\uDEDE${if (item.militaer) " 🎖" else ""} ${item.gattung}"
                } else {
                    "⛓\uFE0F${if (item.militaer) " 🎖" else ""} ${item.gattung}"
                }
            )

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.experimentell) append(" 📐")

            if (item.hersteller.isNotBlank() && item.modell.isNotBlank()) {
                append(" | ${item.hersteller} ${item.modell}")
            } else if (item.hersteller.isNotBlank()) {
                append(" | ${item.hersteller}")
            } else if (item.modell.isNotBlank()) {
                append(" | ${item.modell}")
            }
            if (item.autonom) append(" \uD83E\uDD16")

            if (item.eigenname.isNotBlank()) {
                append(" | '${item.eigenname}'")
            } else if (item.fahrzeugnummer.isNotBlank()) {
                append(" | ${item.fahrzeugnummer}")
            } else if (item.kfz.isNotBlank()) {
                append(" | ${item.kfz}")
            }

            append(
                " | " + when {
                    item.ort.isNotBlank() -> item.ort
                    item.position.isNotBlank() -> item.position
                    item.land.isNotBlank() -> item.land
                    else -> "Ort unbekannt"
                }
            )
            if (item.lackierung.isNotBlank()) append(" \uD83D\uDC85")
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" \uD83D\uDD25")
        }


        is Weltraum -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")
            append("\uD83D\uDE80")
            if (item.militaer) append(" \uD83C\uDF96")
            append(" ${item.gattung}")

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.experimentell) append(" 📐")

            if (item.hersteller.isNotBlank() && item.modell.isNotBlank()) {
                append(" | ${item.hersteller} ${item.modell}")
            } else if (item.hersteller.isNotBlank()) {
                append(" | ${item.hersteller}")
            } else if (item.modell.isNotBlank()) {
                append(" | ${item.modell}")
            }

            if (item.autonom) append(" \uD83E\uDD16")
            if (item.einsatz.isNotBlank()) append(" | ${item.einsatz}")
            append(
                " | " + when {
                    item.ort.isNotBlank() -> item.ort
                    item.position.isNotBlank() -> item.position
                    item.land.isNotBlank() -> item.land
                    else -> "Ort unbekannt"
                }
            )
            if (item.lackierung.isNotBlank()) append(" \uD83D\uDC85")
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" \uD83D\uDD25")
        }

        is Achterbahnen -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")

            append(
                when (item.gattung) {
                    "Riesenrad" -> "\uD83C\uDFA1"
                    "Karussell" -> "\uD83C\uDFA0"
                    else -> "\uD83C\uDFA2"
                }
            )

            val prefix = buildString {
                if (item.indoor) append("Indoor-")
            }

            append("$prefix${item.gattung}")

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.experimentell) append(" 📐")

            if (item.eigenname.isNotBlank()) {
                append(" | '${item.eigenname}'")
            } else if (item.fahrzeugnummer.isNotBlank()) {
                append(" | ${item.fahrzeugnummer}")
            }

            if (item.betreiber.isNotBlank()) append(" | ${item.betreiber}")
            append(
                " | " + when {
                    item.position.isNotBlank() -> item.position
                    item.ort.isNotBlank() -> item.ort
                    item.land.isNotBlank() -> item.land
                    else -> "Ort unbekannt"
                }
            )
            if (item.lackierung.isNotBlank()) append(" \uD83D\uDC85")
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" \uD83D\uDD25")
        }

        is Anderes -> buildString {
            if (item.unfertig) append("\uD83D\uDD1C ")
            append("\uD83D\uDEF9")
            if (item.militaer) append(" \uD83C\uDF96")
            append(" ${item.gattung}")

            if (item.historisch) append(" \uD83C\uDFA9")
            if (item.experimentell) append(" 📐")

            if (item.hersteller.isNotBlank() && item.modell.isNotBlank()) {
                append(" | ${item.hersteller} ${item.modell}")
            } else if (item.hersteller.isNotBlank()) {
                append(" | ${item.hersteller}")
            } else if (item.modell.isNotBlank()) {
                append(" | ${item.modell}")
            }
            if (item.autonom) append(" \uD83E\uDD16")

            if (item.eigenname.isNotBlank()) {
                append(" | '${item.eigenname}'")
            } else if (item.fahrzeugnummer.isNotBlank()) {
                append(" | ${item.fahrzeugnummer}")
            } else if (item.kfz.isNotBlank()) {
                append(" | ${item.kfz}")
            }

            if (item.betreiber.isNotBlank()) append(" | ${item.betreiber}")
            append(
                " | " + when {
                    item.ort.isNotBlank() -> item.ort
                    item.position.isNotBlank() -> item.position
                    item.land.isNotBlank() -> item.land
                    else -> "Ort unbekannt"
                }
            )
            if (item.lackierung.isNotBlank()) append(" \uD83D\uDC85")
            if (item.link.isNotBlank()) append(" \uD83C\uDF10")
            if (item.vermerk.isNotBlank()) append(" ❗")
            appendBildHinweis(item.bild)
            if (item.favorit) append(" \uD83D\uDD25")
        }

        else -> item.toString()
    }

    Column(
        modifier = Modifier
            .padding(bottom = 8.dp)
            .combinedClickable(onClick = { onClick(item) }, onLongClick = { onLongClick(item) })
    ) {
        val textColor = when {
            item.getBoolFeld("mitgefahren") -> Color(0xFF28A745)
            item.getBoolFeld("fremdeintrag") -> Color.Gray
            else -> Color.White
        }

        Row(
            modifier = Modifier
        ) {
            Text(
                text = displayText,
                color = textColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}