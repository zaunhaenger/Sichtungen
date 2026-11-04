package com.example.sichtungen.Datenbank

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
import com.example.sichtungen.NavRoute
import com.example.sichtungen.DataClass.Panzer
import com.example.sichtungen.DataClass.Schiffe
import com.example.sichtungen.DataClass.Spezialisten
import com.example.sichtungen.DataClass.Stadtverkehr
import com.example.sichtungen.DataClass.Strasse
import com.example.sichtungen.DataClass.Traegerschiffe
import com.example.sichtungen.DataClass.Uboote
import com.example.sichtungen.DataClass.Weltraum
import com.example.sichtungen.kuerzel.laenderKfzEmoji
import com.example.sichtungen.kuerzel.luftfzKzEmoji

fun Any.getGattung(): String {
    val raw = when (this) {
        is Luftverkehr -> gattung
        is Luftcargo -> gattung
        is Luftarbeit -> gattung
        is Drehfluegler -> gattung
        is Aerostaten -> gattung

        is Schiffe -> buildString {
            val m = masten.toIntOrNull()
            if (m != null && m > 1) append("${m}-Mast-")
            append(gattung)
        }

        is Frachtschiffe -> buildString {
            val m = masten.toIntOrNull()
            if (m != null && m > 1) append("${m}-Mast-")
            append(gattung)
        }

        is Arbeitsschiffe -> buildString {
            val m = masten.toIntOrNull()
            if (m != null && m > 1) append("${m}-Mast-")
            append(gattung)
        }

        is Traegerschiffe -> gattung

        is Uboote -> gattung

        is Eisenbahn -> buildString {
            if (traktion) append("Zahnrad-")
            if (doppeldecker) append("Dosto-")
            append(produkt.ifBlank { gattung })
        }

        is Gueterzuege -> if (traktion) "Zahnrad-$gattung" else gattung

        is Arbeitszuege -> buildString {
            if (traktion) append("Zahnrad-")
            append(gattung)
        }

        is Stadtverkehr -> buildString {
            if (doppeldecker) append("Doppelstock-")
            if (traktion) append("Zahnrad-")
            append(gattung)
        }

        is Kleintransporter -> gattung
        is Strasse -> gattung
        is Motorrad -> gattung
        is Busse -> if (doppeldecker) "Doppeldecker-$gattung" else gattung

        is Bikes -> buildString {
            if (motor) append("E-")
            if (tandem) append("Tandem-")
            append(gattung)
        }

        is Lkw -> gattung
        is Spezialisten -> if (zweiwege) "Zweiwege-$gattung" else gattung
        is Blaulicht -> if (zweiwege) "Zweiwege-$gattung" else gattung
        is Panzer -> gattung
        is Weltraum -> gattung
        is Achterbahnen -> if (indoor) "Indoor-$gattung" else gattung
        is Anderes -> gattung
        else -> "Details"
    }

    val cleaned = when {
        raw.isBlank() -> ""

        raw.endsWith("-") -> when {
            raw.startsWith("E-") -> "E-Bike"
            raw.contains("-Mast-") -> raw.replace("-Mast-", "-Master")
            else -> raw.dropLast(1)
        }

        raw.contains("-Mast-") && raw.endsWith("-") ->
            raw.replace("-Mast-", "-Master")

        else -> raw
    }

    return if (this.fremdeintrag) {
        "Fremdeintrag: $cleaned"
    } else {
        cleaned
    }
}

fun Any.toDisplayText(): String = when (this) {
    is Luftverkehr -> this.toDisplayText()
    is Luftcargo -> this.toDisplayText()
    is Luftarbeit -> this.toDisplayText()
    is Drehfluegler -> this.toDisplayText()
    is Aerostaten -> this.toDisplayText()
    is Schiffe -> this.toDisplayText()
    is Frachtschiffe -> this.toDisplayText()
    is Arbeitsschiffe -> this.toDisplayText()
    is Traegerschiffe -> this.toDisplayText()
    is Uboote -> this.toDisplayText()
    is Eisenbahn -> this.toDisplayText()
    is Gueterzuege -> this.toDisplayText()
    is Arbeitszuege -> this.toDisplayText()
    is Stadtverkehr -> this.toDisplayText()
    is Busse -> this.toDisplayText()
    is Kleintransporter -> this.toDisplayText()
    is Strasse -> this.toDisplayText()
    is Motorrad -> this.toDisplayText()
    is Bikes -> this.toDisplayText()
    is Lkw -> this.toDisplayText()
    is Blaulicht -> this.toDisplayText()
    is Spezialisten -> this.toDisplayText()
    is Panzer -> this.toDisplayText()
    is Weltraum -> this.toDisplayText()
    is Achterbahnen -> this.toDisplayText()
    is Anderes -> this.toDisplayText()
    is NavRoute.Notizen -> this.toDisplayText()
    else -> this.toString()
}

fun String.toDateWithWeekday(): String {
    if (isBlank()) return "Nicht datiert"

    val parts = split(" ")
    val rawDate = parts.getOrNull(0)?.trim().orEmpty()
    val time = parts.getOrNull(1)?.trim().orEmpty()

    val weekday = rawDate.toWeekdayPrefix()

    return listOf(weekday, rawDate, time)
        .filter { it.isNotBlank() }
        .joinToString(" ")
}

fun extractPrefix(kennzeichen: String): String? {
    val clean = kennzeichen.trim().uppercase()

    // USA: N + mindestens eine Ziffer
    if (clean.matches(Regex("""N\d.*""")) && luftfzKzEmoji.containsKey("N")) {
        return "N"
    }

    // Normale Präfixe: längstes zuerst
    return luftfzKzEmoji.keys
        .sortedByDescending { it.length }
        .firstOrNull { prefix ->
            clean.startsWith("$prefix-")
        }
}

fun getFlagForKennzeichen(kennzeichen: String): String? {
    val prefix = extractPrefix(kennzeichen) ?: return null
    return luftfzKzEmoji[prefix]
}

fun Luftverkehr.toDisplayText(): String = buildString {

    // Hersteller / Modell / historisch
    appendLine(
        when {
            hersteller.isBlank() && modell.isBlank() && historisch ->
                "Historisches Luftfahrzeug"

            hersteller.isNotBlank() || modell.isNotBlank() ->
                listOfNotNull(
                    hersteller.takeIf { it.isNotBlank() },
                    modell.takeIf { it.isNotBlank() }
                ).joinToString(" ") + if (historisch) " (historisch)" else ""

            else -> "Bezeichnung nicht vorhanden"
        }
    )

    if (experimentell) appendLine("Experimentelles Luftfahrzeug")
    if (autonom) appendLine("Autonomes Luftfahrzeug")
    appendLine()
    appendLine("Bauform: $bauform")
    if (iatacode.isNotBlank()) appendLine("IATA-/ICAO-Code: $iatacode")
    val flag = getFlagForKennzeichen(kennzeichen)

    appendLine(
        when {
            kennzeichen.isNotBlank() && exfahrzeugnummer.isNotBlank() ->
                "Luftfahrzeugkennzeichen: $kennzeichen${flag?.let { " $it" } ?: ""} (ex-$exfahrzeugnummer)"

            kennzeichen.isNotBlank() ->
                "Luftfahrzeugkennzeichen: $kennzeichen${flag?.let { " $it" } ?: ""}"

            exfahrzeugnummer.isNotBlank() ->
                "Ex-Luftfahrzeugkennzeichen: $exfahrzeugnummer"

            else -> "Kein Luftfahrzeugkennzeichen angegeben"
        }
    )

    if (fahrzeugnummer.isNotBlank()) appendLine("Fahrzeugnummer: $fahrzeugnummer")
    if (eigenname.isNotBlank()) appendLine("Eigenname: $eigenname")
    appendLine("Callsign: $callsign")
    appendLine("Lackierung/Werbung: $lackierung")
    appendLine()
    appendBetreiber(betreiber, exbetreiber)

    val flugnummernListe = flugnummer
        .split(",")
        .map { it.trim() }
        .filter { it.isNotBlank() }

    if (flugnummernListe.size <= 1) {
        appendLine("Flugnummer: ${flugnummernListe.firstOrNull().orEmpty()}")
    } else {
        appendLine("Flugnummern:")
        flugnummernListe.forEach {
            appendLine("• $it")
        }
    }

    appendLine("Einsatzzweck: $einsatz")
    appendRoute(von, nach, iatavon, iatanach)
    appendLine()
    appendOrt(land, ort, position)

    appendStatus(status, zustand)
    appendLine()
    appendLine(vermerk.ifBlank { "Kein Vermerk" })
    if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
    appendLine()
    appendLine(
        when {
            ohr -> "Nur gehört 👂"
            mitgefahren -> "Mitgeflogen ✅"
            else -> "Nicht mitgeflogen"
        }
    )
    if (sitzplatz.isNotBlank()) appendLine("Sitzplatz $sitzplatz")
    appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
    appendLine()
    appendLine(datetime.toDateWithWeekday())
}


fun Luftcargo.toDisplayText(): String = buildString {

    appendLine(
        when {
            hersteller.isBlank() && modell.isBlank() && historisch ->
                "Historisches Luftfahrzeug"

            hersteller.isNotBlank() || modell.isNotBlank() ->
                listOfNotNull(
                    hersteller.takeIf { it.isNotBlank() },
                    modell.takeIf { it.isNotBlank() }
                ).joinToString(" ") + if (historisch) " (historisch)" else ""

            else -> "Bezeichnung nicht vorhanden"
        }
    )

    if (experimentell) appendLine("Experimentelles Luftfahrzeug")
    if (autonom) appendLine("Autonomes Luftfahrzeug")
    appendLine()
    appendLine("Bauform: $bauform")
    if (iatacode.isNotBlank()) appendLine("IATA-/ICAO-Code: $iatacode")
    val flag = getFlagForKennzeichen(kennzeichen)

    appendLine(
        when {
            kennzeichen.isNotBlank() && exfahrzeugnummer.isNotBlank() ->
                "Luftfahrzeugkennzeichen: $kennzeichen${flag?.let { " $it" } ?: ""} (ex-$exfahrzeugnummer)"

            kennzeichen.isNotBlank() ->
                "Luftfahrzeugkennzeichen: $kennzeichen${flag?.let { " $it" } ?: ""}"

            exfahrzeugnummer.isNotBlank() ->
                "Ex-Luftfahrzeugkennzeichen: $exfahrzeugnummer"

            else -> "Kein Luftfahrzeugkennzeichen angegeben"
        }
    )

    appendLine("Fahrzeugnummer: $fahrzeugnummer")
    if (eigenname.isNotBlank()) appendLine("Eigenname: $eigenname")
    appendLine("Callsign: $callsign")
    appendLine("Lackierung/Werbung: $lackierung")
    appendLine(
        if (fracht.isBlank()) "Keine Fracht angegeben" else "Fracht: $fracht"
    )
    appendLine()
    appendBetreiber(betreiber, exbetreiber)

    appendLine("Flugnummer: $flugnummer")
    appendRoute(von, nach, iatavon, iatanach)
    appendLine()
    appendOrt(land, ort, position)

    appendStatus(status, zustand)
    appendLine()
    appendLine(vermerk.ifBlank { "Kein Vermerk" })
    if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
    appendLine()
    when {
        ohr -> appendLine("Nur gehört \uD83D\uDC42")
        mitgefahren -> appendLine("Mitgeflogen ✅")
    }
    appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
    appendLine()
    appendLine(datetime.toDateWithWeekday())
}

fun Luftarbeit.toDisplayText(): String = buildString {

    appendLine(
        when {
            hersteller.isBlank() && modell.isBlank() && historisch ->
                "Historisches Luftfahrzeug"

            hersteller.isNotBlank() || modell.isNotBlank() ->
                listOfNotNull(
                    hersteller.takeIf { it.isNotBlank() },
                    modell.takeIf { it.isNotBlank() }
                ).joinToString(" ") + if (historisch) " (historisch)" else ""

            else -> "Bezeichnung nicht vorhanden"
        }
    )

    if (experimentell) appendLine("Experimentelles Luftfahrzeug")
    if (autonom) appendLine("Autonomes Luftfahrzeug")
    appendLine()

    when {
        bauform.isNotBlank() && tol.isNotBlank() ->
            appendLine("Bauform: $bauform, $tol")
        bauform.isNotBlank() ->
            appendLine("Bauform: $bauform")
        tol.isNotBlank() ->
            appendLine("TOL: $tol")
        else ->
            appendLine("Keine Bauform angegeben")
    }

    if (iatacode.isNotBlank()) appendLine("IATA-/ICAO-Code: $iatacode")
    val flag = getFlagForKennzeichen(kennzeichen)

    appendLine(
        when {
            kennzeichen.isNotBlank() && exfahrzeugnummer.isNotBlank() ->
                "Luftfahrzeugkennzeichen: $kennzeichen${flag?.let { " $it" } ?: ""} (ex-$exfahrzeugnummer)"

            kennzeichen.isNotBlank() ->
                "Luftfahrzeugkennzeichen: $kennzeichen${flag?.let { " $it" } ?: ""}"

            exfahrzeugnummer.isNotBlank() ->
                "Ex-Luftfahrzeugkennzeichen: $exfahrzeugnummer"

            else -> "Kein Luftfahrzeugkennzeichen angegeben"
        }
    )

    appendLine("Fahrzeugnummer: $fahrzeugnummer")
    if (eigenname.isNotBlank()) appendLine("Eigenname: $eigenname")
    appendLine("Callsign: $callsign")
    appendLine("Lackierung/Werbung: $lackierung")
    appendLine()
    appendBetreiber(betreiber, exbetreiber)

    appendLine("Flugnummer: $flugnummer")
    appendLine("Einsatzzweck: $einsatz")
    appendRoute(von, nach, iatavon, iatanach)
    appendLine()
    appendOrt(land, ort, position)
    appendStatus(status, zustand)
    appendLine()
    appendLine(vermerk.ifBlank { "Kein Vermerk" })
    if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
    appendLine()
    when {
        ohr -> appendLine("Nur gehört \uD83D\uDC42")
        mitgefahren -> appendLine("Mitgeflogen ✅")
    }
    appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
    appendLine()
    appendLine(datetime.toDateWithWeekday())
}

fun Drehfluegler.toDisplayText(): String = buildString {

    appendLine(
        when {
            hersteller.isBlank() && modell.isBlank() && historisch ->
                "Historisches Luftfahrzeug"

            hersteller.isNotBlank() || modell.isNotBlank() ->
                listOfNotNull(
                    hersteller.takeIf { it.isNotBlank() },
                    modell.takeIf { it.isNotBlank() }
                ).joinToString(" ") + if (historisch) " (historisch)" else ""

            else -> "Bezeichnung nicht vorhanden"
        }
    )

    if (experimentell) appendLine("Experimentelles Luftfahrzeug")
    if (autonom) appendLine("Autonomes Luftfahrzeug")
    appendLine()

    if (iatacode.isNotBlank()) appendLine("IATA-/ICAO-Code: $iatacode")
    val flag = getFlagForKennzeichen(kennzeichen)

    appendLine(
        when {
            kennzeichen.isNotBlank() && exfahrzeugnummer.isNotBlank() ->
                "Luftfahrzeugkennzeichen: $kennzeichen${flag?.let { " $it" } ?: ""} (ex-$exfahrzeugnummer)"

            kennzeichen.isNotBlank() ->
                "Luftfahrzeugkennzeichen: $kennzeichen${flag?.let { " $it" } ?: ""}"

            exfahrzeugnummer.isNotBlank() ->
                "Ex-Luftfahrzeugkennzeichen: $exfahrzeugnummer"

            else -> "Kein Luftfahrzeugkennzeichen angegeben"
        }
    )

    appendLine("Fahrzeugnummer: $fahrzeugnummer")
    if (eigenname.isNotBlank()) appendLine("Eigenname: $eigenname")
    appendLine("Rotoranordnung: $bauform")
    appendLine("Callsign: $callsign")
    appendLine("Lackierung/Werbung: $lackierung")
    appendLine()
    appendLine("Einsatzzweck: $einsatz")
    appendBetreiber(betreiber, exbetreiber)

    appendLine("Flugnummer: $flugnummer")
    appendRoute(von, nach, iatavon, iatanach)
    appendLine()
    appendOrt(land, ort, position)

    appendStatus(status, zustand)
    appendLine()
    appendLine(vermerk.ifBlank { "Kein Vermerk" })
    if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
    appendLine()
    when {
        ohr -> appendLine("Nur gehört \uD83D\uDC42")
        mitgefahren -> appendLine("Mitgeflogen ✅")
    }
    appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
    appendLine()
    appendLine(datetime.toDateWithWeekday())
}

fun Aerostaten.toDisplayText(): String = buildString {

    appendLine(
        when {
            hersteller.isBlank() && modell.isBlank() && historisch ->
                "Historisches Luftfahrzeug"

            hersteller.isNotBlank() || modell.isNotBlank() ->
                listOfNotNull(
                    hersteller.takeIf { it.isNotBlank() },
                    modell.takeIf { it.isNotBlank() }
                ).joinToString(" ") + if (historisch) " (historisch)" else ""

            else -> "Bezeichnung nicht vorhanden"
        }
    )

    if (experimentell) appendLine("Experimentelles Luftfahrzeug")
    if (autonom) appendLine("Autonomes Luftfahrzeug")
    appendLine()

    if (iatacode.isNotBlank()) appendLine("IATA-/ICAO-Code: $iatacode")
    val flag = getFlagForKennzeichen(kennzeichen)

    appendLine(
        when {
            kennzeichen.isNotBlank() && exfahrzeugnummer.isNotBlank() ->
                "Luftfahrzeugkennzeichen: $kennzeichen${flag?.let { " $it" } ?: ""} (ex-$exfahrzeugnummer)"

            kennzeichen.isNotBlank() ->
                "Luftfahrzeugkennzeichen: $kennzeichen${flag?.let { " $it" } ?: ""}"

            exfahrzeugnummer.isNotBlank() ->
                "Ex-Luftfahrzeugkennzeichen: $exfahrzeugnummer"

            else -> "Kein Luftfahrzeugkennzeichen angegeben"
        }
    )

    appendLine("Fahrzeugnummer: $fahrzeugnummer")
    if (eigenname.isNotBlank()) appendLine("Eigenname: $eigenname")
    appendLine("Callsign: $callsign")
    appendLine("Lackierung/Werbung: $lackierung")
    appendLine()
    appendLine("Einsatzzweck: $einsatz")
    appendBetreiber(betreiber, exbetreiber)

    appendLine("Flugnummer: $flugnummer")
    appendRoute(von, nach, iatavon, iatanach)
    appendLine()
    appendOrt(land, ort, position)

    appendStatus(status, zustand)
    appendLine()
    appendLine(vermerk.ifBlank { "Kein Vermerk" })
    if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
    appendLine()
    appendLine(
        when {
            ohr -> "Nur gehört 👂"
            mitgefahren -> "Mitgeflogen ✅"
            else -> "Nicht mitgeflogen"
        }
    )
    appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
    appendLine()
    appendLine(datetime.toDateWithWeekday())
}

fun Schiffe.toDisplayText(): String = buildString {

    appendLine(
        if (hersteller.isNotBlank()) "Hersteller/Werft: $hersteller"
        else "Hersteller/Werft nicht vorhanden"
    )

    appendLine(
        when {
            klasse.isBlank() && historisch -> "Historisches Fahrzeug"
            klasse.isNotBlank() && historisch -> "Klasse: $klasse (historisch)"
            klasse.isNotBlank() -> "Klasse: $klasse"
            else -> "Klasse nicht vorhanden"
        }
    )

    if (experimentell) appendLine("Experimentelles Schiff")
    if (autonom) appendLine("Autonomes Schiff")
    if (zweirichtung) appendLine("Doppelendfähre")
    appendLine()

    appendLine(
        if (eisklasse.isNotBlank())
            "Bauform: $bauform, Eisklasse $eisklasse"
        else
            "Bauform: $bauform"
    )
    appendLine("Antrieb: $antrieb")
    appendLine("Kennung: $fahrzeugnummer")
    appendLine("Name: $eigenname")
    appendLine("MMSI: $mmsi")
    appendLine("Callsign: $callsign")
    appendLine("Lackierung/Werbung: $lackierung")
    appendLine()
    appendLinienInfo(liniennummer, zielanzeiger)
    appendLine("Einsatzzweck: $einsatz")
    appendLine()
    appendBetreiber(betreiber, exbetreiber)

    if (verbund.isNotBlank()) appendLine("Verbund: $verbund")

    appendHeimathafen(
        heimathafen,
        flagge,
        gewaesser,
        gewaesserart
    )
    appendRoute(von, nach)
    appendOrt(land, ort, position)
    appendStatus(status, zustand)
    appendLine()

    appendLine(vermerk.ifBlank { "Kein Vermerk" })
    if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
    appendLine()

    appendLine(
        when {
            ohr -> "Nur gehört 👂"
            mitgefahren -> "Mitgefahren ✅"
            else -> "Nicht mitgefahren"
        }
    )
    if (sitzplatz.isNotBlank()) appendLine("Sitzplatz $sitzplatz")
    appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
    appendLine()
    appendLine(datetime.toDateWithWeekday())
}

fun Frachtschiffe.toDisplayText(): String = buildString {

    appendLine(
        if (hersteller.isNotBlank()) "Hersteller/Werft: $hersteller"
        else "Hersteller/Werft nicht vorhanden"
    )

    appendLine(
        when {
            klasse.isBlank() && historisch -> "Historisches Fahrzeug"
            klasse.isNotBlank() && historisch -> "Klasse: $klasse (historisch)"
            klasse.isNotBlank() -> "Klasse: $klasse"
            else -> "Klasse nicht vorhanden"
        }
    )

    if (experimentell) appendLine("Experimentelles Schiff")
    if (autonom) appendLine("Autonomes Schiff")
    appendLine()
    appendLine(
        if (eisklasse.isNotBlank())
            "Bauform: $bauform, Eisklasse $eisklasse"
        else
            "Bauform: $bauform"
    )
    appendLine("Antrieb: $antrieb")
    appendLine("Kennung: $fahrzeugnummer")
    appendLine("Name: $eigenname")
    appendLine("MMSI: $mmsi")
    appendLine("Callsign: $callsign")
    appendLine(
        if (fracht.isBlank()) "Keine Fracht angegeben" else "Fracht: $fracht"
    )
    appendLine("Lackierung/Werbung: $lackierung")
    appendLine()
    appendBetreiber(betreiber, exbetreiber)

    appendHeimathafen(
        heimathafen,
        flagge,
        gewaesser,
        gewaesserart
    )
    appendRoute(von, nach)
    appendOrt(land, ort, position)

    appendStatus(status, zustand)
    appendLine()
    appendLine(vermerk.ifBlank { "Kein Vermerk" })
    if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
    appendLine()
    when {
        ohr -> appendLine("Nur gehört \uD83D\uDC42")
        mitgefahren -> appendLine("Mitgefahren ✅")
    }
    appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
    appendLine()
    appendLine(datetime.toDateWithWeekday())
}


fun Arbeitsschiffe.toDisplayText(): String = buildString {

    appendLine(
        if (hersteller.isNotBlank()) "Hersteller/Werft: $hersteller"
        else "Hersteller/Werft nicht vorhanden"
    )

    appendLine(
        when {
            klasse.isBlank() && historisch -> "Historisches Fahrzeug"
            klasse.isNotBlank() && historisch -> "Klasse: $klasse (historisch)"
            klasse.isNotBlank() -> "Klasse: $klasse"
            else -> "Klasse nicht vorhanden"
        }
    )

    if (experimentell) appendLine("Experimentelles Schiff")
    if (autonom) appendLine("Autonomes Schiff")
    appendLine()
    appendLine(
        if (eisklasse.isNotBlank())
            "Bauform: $bauform, Eisklasse $eisklasse"
        else
            "Bauform: $bauform"
    )
    appendLine("Antrieb: $antrieb")
    appendLine("Kennung: $fahrzeugnummer")
    appendLine("Name: $eigenname")
    appendLine("MMSI: $mmsi")
    appendLine("Callsign: $callsign")
    appendLine("Lackierung/Werbung: $lackierung")
    appendLine()
    appendLine("Einsatzzweck: $einsatz")
    appendBetreiber(betreiber, exbetreiber)
    if (dienststelle.isNotBlank()) appendLine("Dienststelle: $dienststelle")

    appendHeimathafen(
        heimathafen,
        flagge,
        gewaesser,
        gewaesserart
    )
    appendRoute(von, nach)
    appendLine()
    appendOrt(land, ort, position)

    appendStatus(status, zustand)
    if (blinklicht) appendLine("Rundumleuchte aktiv 🚨")
    appendLine()
    appendLine(vermerk.ifBlank { "Kein Vermerk" })
    if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
    appendLine()
    when {
        ohr -> appendLine("Nur gehört \uD83D\uDC42")
        mitgefahren -> appendLine("Mitgefahren ✅")
    }
    appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
    appendLine()
    appendLine(datetime.toDateWithWeekday())
}

fun Traegerschiffe.toDisplayText(): String = buildString {

    appendLine(
        if (hersteller.isNotBlank()) "Hersteller/Werft: $hersteller"
        else "Hersteller/Werft nicht vorhanden"
    )

    appendLine(
        when {
            klasse.isBlank() && historisch -> "Historisches Fahrzeug"
            klasse.isNotBlank() && historisch -> "Klasse: $klasse (historisch)"
            klasse.isNotBlank() -> "Klasse: $klasse"
            else -> "Klasse nicht vorhanden"
        }
    )

    if (experimentell) appendLine("Experimentelles Schiff")
    if (autonom) appendLine("Autonomes Schiff")
    appendLine()
    appendLine(
        "Bauform: $bauform ${if (skijump) "mit Ski-Jump" else "ohne Ski-Jump"}" +
                if (eisklasse.isNotBlank()) ", Eisklasse $eisklasse" else ""
    )
    appendLine("Antrieb: $antrieb")
    appendLine("Kennung: $fahrzeugnummer")
    appendLine("Name: $eigenname")
    appendLine("MMSI: $mmsi")
    appendLine("Callsign: $callsign")
    appendLine("Lackierung/Werbung: $lackierung")
    appendLine()
    appendLine("Einsatzzweck: $einsatz")
    appendBetreiber(betreiber, exbetreiber)
    if (dienststelle.isNotBlank()) appendLine("Dienststelle: $dienststelle")

    appendHeimathafen(
        heimathafen,
        flagge,
        gewaesser,
        gewaesserart
    )
    appendRoute(von, nach)
    appendLine()
    appendOrt(land, ort, position)

    appendStatus(status, zustand)
    if (blinklicht) appendLine("Rundumleuchte aktiv 🚨")
    appendLine()
    appendLine(vermerk.ifBlank { "Kein Vermerk" })
    if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
    appendLine()
    when {
        ohr -> appendLine("Nur gehört \uD83D\uDC42")
        mitgefahren -> appendLine("Mitgefahren ✅")
    }
    appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
    appendLine()
    appendLine(datetime.toDateWithWeekday())
}

fun Uboote.toDisplayText(): String = buildString {

    appendLine(
        if (hersteller.isNotBlank()) "Hersteller/Werft: $hersteller"
        else "Hersteller/Werft nicht vorhanden"
    )

    appendLine(
        when {
            klasse.isBlank() && historisch -> "Historisches Fahrzeug"
            klasse.isNotBlank() && historisch -> "Klasse: $klasse (historisch)"
            klasse.isNotBlank() -> "Klasse: $klasse"
            else -> "Klasse nicht vorhanden"
        }
    )

    if (experimentell) appendLine("U-Boot ist unter Wasser")
    if (experimentell) appendLine("Experimentelles U-Boot")
    if (autonom) appendLine("Autonomes U-Boot")
    appendLine()
    appendLine("Bauform: $bauform")
    appendLine("Kennung: $fahrzeugnummer")
    appendLine("Name: $eigenname")
    appendLine("MMSI: $mmsi")
    appendLine("Callsign: $callsign")
    appendLine("Lackierung/Werbung: $lackierung")
    appendLine()
    appendLine("Einsatzzweck: $einsatz")
    appendBetreiber(betreiber, exbetreiber)

    appendHeimathafen(
        heimathafen,
        flagge,
        gewaesser,
        gewaesserart
    )
    appendRoute(von, nach)
    appendLine()
    appendOrt(land, ort, position)

    appendStatus(status, zustand)
    appendLine()
    appendLine(vermerk.ifBlank { "Kein Vermerk" })
    if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
    appendLine()
    when {
        ohr -> appendLine("Nur gehört \uD83D\uDC42")
        mitgefahren -> appendLine("Mitgefahren ✅")
    }
    appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
    appendLine()
    appendLine(datetime.toDateWithWeekday())
}

private data class DatenEisenbahn(
    val nummer: String,
    val name: String,
    val uics: List<String>,
    val lackierung: String
)

private data class DatenGueterUndArbeitszuege(
    val nummer: String,
    val name: String,
    val interneNummer: String,
    val uics: List<String>,
    val lackierung: String
)

fun Eisenbahn.toDisplayText(): String {
    val nummern = fahrzeugnummer.split(",").map { it.trim() }
    val namen = eigenname.split(",").map { it.trim() }
    val uicsList = uic.split(",").map { it.trim() }
    val lackierungen = lackierung.split(",").map { it.trim() }

    val max = maxOf(nummern.size, namen.size, uicsList.size, lackierungen.size)
    val fahrzeuge = (0 until max).map { i ->
        DatenEisenbahn(
            nummern.getOrNull(i)?.takeIf { it != "-" } ?: "",
            namen.getOrNull(i)?.takeIf { it != "-" } ?: "",
            uicsList.getOrNull(i)?.takeIf { it != "-" }?.split("|") ?: emptyList(),
            lackierungen.getOrNull(i)?.takeIf { it != "-" } ?: ""
        )
    }

    return buildString {
        appendLine(
            when {
                hersteller.isBlank() && modell.isBlank() && historisch -> "Historisches Schienenfahrzeug"
                hersteller.isNotBlank() || modell.isNotBlank() -> listOfNotNull(
                    hersteller.takeIf { it.isNotBlank() },
                    modell.takeIf { it.isNotBlank() }
                ).joinToString(" ") + if (historisch) " (historisch)" else ""

                else -> "Bezeichnung nicht vorhanden"
            }
        )

        val fahrzeugart = if (lokbespannt) {
            "lokbespannter Zug"
        } else {
            "Triebwagen"
        }
        appendLine(
            if (autonom) "Autonomer $fahrzeugart" else fahrzeugart.replaceFirstChar { it.uppercase() }
        )

        if (experimentell) appendLine("Experimentelles Schienenfahrzeug")
        appendLine()

        if (fahrzeuge.isEmpty()) {
            appendLine("Keine Fahrzeuge angegeben")
        } else {
            appendLine(if (fahrzeuge.size == 1) "Fahrzeug:" else "Fahrzeuge:")

            fahrzeuge.forEach { (nr, name, uics, lack) ->
                append("• ")
                if (nr.isNotBlank()) {
                    append(nr)
                    if (name.isNotBlank()) append(" | '$name'")
                } else if (name.isNotBlank()) {
                    append("'$name'")
                } else {
                    append("Keine Bezeichnungen vorhanden")
                }

                if (uics.any { it.isNotBlank() }) append(
                    "\n ↳ UIC: ${
                        uics.filter { it.isNotBlank() }.joinToString("/")
                    }"
                )
                if (lack.isNotBlank()) append("\n ↳ Lackierung: $lack")
                appendLine()
            }
        }

        if (lokbespannt) {
            appendLine()
            appendLine(
                if (wagenzahl.isNotBlank()) {
                    "Anzahl Waggons: $wagenzahl"
                } else {
                    "Keine Waggonanzahl angegeben"
                }
            )
        }
        appendLine()
        appendLine("${if (zugnummer.contains(",")) "Zugnummern" else "Zugnummer"}: $zugnummer")

        val linien = liniennummer.split(",").map { it.trim() }.filter { it.isNotBlank() }
        val ziele = zielanzeiger.split(",").map { it.trim() }

        if (linien.size == 1) {
            appendLine(
                when {
                    liniennummer.isNotBlank() && zielanzeiger.isNotBlank() ->
                        "Linie ${linien[0]} ${ziele.getOrNull(0).orEmpty()}"

                    liniennummer.isNotBlank() ->
                        "Linie ${linien[0]}"

                    zielanzeiger.isNotBlank() ->
                        "Zielanzeiger: $zielanzeiger"

                    else ->
                        "Keine Linienangabe"
                }
            )
        } else if (linien.isNotEmpty()) {
            appendLine("Linien:")

            linien.forEachIndexed { index, linie ->
                append("• $linie")

                val ziel = ziele.getOrNull(index).orEmpty()
                if (ziel.isNotBlank()) {
                    append(" $ziel")
                }

                appendLine()
            }
        } else if (zielanzeiger.isNotBlank()) {
            appendLine("Zielanzeiger: $zielanzeiger")
        } else {
            appendLine("Keine Linienangabe")
        }

        appendLine("Einsatzzweck: $einsatz")

        appendLine()
        appendBetreiber(betreiber, exbetreiber)

        val landkfzCode = fahrzeughalter
            .substringBefore("-", missingDelimiterValue = "")
            .takeIf { it.isNotBlank() }

        val uicflag = landkfzCode
            ?.uppercase()
            ?.let { laenderKfzEmoji[it] }
            .orEmpty()

        val fahrzeughalterText = when {
            fahrzeughalter.isBlank() -> "Kein Fahrzeughalterkennzeichen angegeben"
            uicflag.isNotEmpty() -> "Fahrzeughalterkennz.: $fahrzeughalter $uicflag"
            else -> "Fahrzeughalterkennz.: $fahrzeughalter"
        }

        appendLine(fahrzeughalterText)
        if (verbund.isNotBlank())
            appendLine()
        if (verbund.isNotBlank()) appendLine("Verbund: $verbund")
        if (subunternehmer.isNotBlank()) {
            appendLine("Ausf. Unternehmen: $subunternehmer")
        }
        appendLine()
        appendLine("Antriebsart: $stromsystem")
        appendLine("Spurweite: $spurweite")
        appendLine()
        appendRoute(von, nach)
        appendOrt(land, ort, position)
        appendLine("Gleis: $gleis")
        appendStatus(status, zustand)
        appendLine()
        appendLine(vermerk.ifBlank { "Kein Vermerk" })
        if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
        appendLine()
        appendLine(
            when {
                ohr -> "Nur gehört 👂"
                mitgefahren -> "Mitgefahren ✅"
                else -> "Nicht mitgefahren"
            }
        )
        if (sitzplatz.isNotBlank()) appendLine("Sitzplatz $sitzplatz")
        appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
        appendLine()
        appendLine(datetime.toDateWithWeekday())
    }
}

fun Gueterzuege.toDisplayText(): String {

    val nummern = fahrzeugnummer.split(",").map { it.trim() }
    val namen = eigenname.split(",").map { it.trim() }
    val interneNummern = fahrzeugnummerintern.split(",").map { it.trim() }
    val uicsList = uic.split(",").map { it.trim() }
    val lackierungen = lackierung.split(",").map { it.trim() }

    val max = maxOf(
        nummern.size,
        namen.size,
        interneNummern.size,
        uicsList.size,
        lackierungen.size
    )

    val fahrzeuge = (0 until max).map { i ->
        DatenGueterUndArbeitszuege(
            nummern.getOrNull(i)?.takeIf { it != "-" } ?: "",
            namen.getOrNull(i)?.takeIf { it != "-" } ?: "",
            interneNummern.getOrNull(i)?.takeIf { it != "-" } ?: "",
            uicsList.getOrNull(i)?.takeIf { it != "-" }?.split("|") ?: emptyList(),
            lackierungen.getOrNull(i)?.takeIf { it != "-" } ?: ""
        )
    }

    return buildString {

        appendLine(
            when {
                hersteller.isBlank() && modell.isBlank() && historisch ->
                    "Historisches Schienenfahrzeug"

                hersteller.isNotBlank() || modell.isNotBlank() ->
                    listOfNotNull(
                        hersteller.takeIf { it.isNotBlank() },
                        modell.takeIf { it.isNotBlank() }
                    ).joinToString(" ") +
                            if (historisch) " (historisch)" else ""

                else -> "Bezeichnung nicht vorhanden"
            }
        )

        val fahrzeugart = if (lokbespannt) {
            "lokbespannter Zug"
        } else {
            "Triebwagen"
        }

        appendLine(
            if (autonom)
                "Autonomer $fahrzeugart"
            else
                fahrzeugart.replaceFirstChar { it.uppercase() }
        )

        if (experimentell)
            appendLine("Experimentelles Schienenfahrzeug")

        appendLine()

        if (fahrzeuge.isEmpty()) {
            appendLine("Keine Fahrzeuge angegeben")
        } else {
            appendLine(
                if (fahrzeuge.size == 1)
                    "Fahrzeug:"
                else
                    "Fahrzeuge:"
            )

            fahrzeuge.forEach { (nr, name, intern, uics, lack) ->
                append("• ")
                if (nr.isNotBlank()) {
                    append(nr)
                    if (name.isNotBlank()) append(" | '$name'")
                } else if (name.isNotBlank()) {
                    append("'$name'")
                } else {
                    append("Keine Bezeichnungen vorhanden")
                }

                if (intern.isNotBlank())
                    append("\n ↳ Weitere Nr.: $intern")

                if (uics.any { it.isNotBlank() }) {
                    append(
                        "\n ↳ UIC: ${
                            uics.filter { it.isNotBlank() }.joinToString("/")
                        }"
                    )
                }

                if (lack.isNotBlank())
                    append("\n ↳ Lackierung: $lack")

                appendLine()
            }
        }

        if (lokbespannt) {
            appendLine()
            appendLine(
                if (wagenzahl.isNotBlank())
                    "Anzahl Waggons: $wagenzahl"
                else
                    "Keine Waggonanzahl angegeben"
            )
        }

        if (wagenzahl != "0") {
            appendLine()
            if (fracht.isNotBlank()) {
                appendLine("Fracht: $fracht")
            } else {
                appendLine("Keine Fracht angegeben")
            }
        }

        if (gefahrgut.isNotBlank()) {
            appendLine(
                if (gefahrgut.contains(","))
                    "UN-Nummern: $gefahrgut"
                else
                    "UN-Nummer: $gefahrgut"
            )
        }

        appendLine()

        appendLine("Zugnummer: $zugnummer")

        if (liniennummer.isNotBlank()) {
            appendLine(
                if (liniennummer.contains(","))
                    "Linien: $liniennummer"
                else
                    "Linie: $liniennummer"
            )
        }

        appendRoute(von, nach)
        appendLine()
        appendBetreiber(betreiber, exbetreiber)

        val landkfzCode = fahrzeughalter
            .substringBefore("-", "")
            .takeIf { it.isNotBlank() }

        val uicflag = landkfzCode
            ?.uppercase()
            ?.let { laenderKfzEmoji[it] }
            .orEmpty()

        appendLine(
            when {
                fahrzeughalter.isBlank() ->
                    "Kein Fahrzeughalterkennzeichen angegeben"

                uicflag.isNotEmpty() ->
                    "Fahrzeughalterkennz.: $fahrzeughalter $uicflag"

                else ->
                    "Fahrzeughalterkennz.: $fahrzeughalter"
            }
        )

        appendLine()

        appendLine("Antriebsart: $stromsystem")
        appendLine("Spurweite: $spurweite")
        appendOrt(land, ort, position)
        appendLine("Gleis: $gleis")
        appendStatus(status, zustand)

        appendLine()

        appendLine(
            vermerk.ifBlank { "Kein Vermerk" }
        )

        if (quelle.isNotBlank())
            appendLine("Quelle: $quelle")

        appendLine()

        when {
            ohr -> appendLine("Nur gehört \uD83D\uDC42")
            mitgefahren -> appendLine("Mitgefahren ✅")
        }

        appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")

        appendLine()
        appendLine(datetime.toDateWithWeekday())
    }
}

fun Arbeitszuege.toDisplayText(): String {

    val nummern = fahrzeugnummer.split(",").map { it.trim() }
    val namen = eigenname.split(",").map { it.trim() }
    val interneNummern = fahrzeugnummerintern.split(",").map { it.trim() }
    val uicsList = uic.split(",").map { it.trim() }
    val lackierungen = lackierung.split(",").map { it.trim() }

    val max = maxOf(
        nummern.size,
        namen.size,
        interneNummern.size,
        uicsList.size,
        lackierungen.size
    )

    val fahrzeuge = (0 until max).map { i ->
        DatenGueterUndArbeitszuege(
            nummern.getOrNull(i)?.takeIf { it != "-" } ?: "",
            namen.getOrNull(i)?.takeIf { it != "-" } ?: "",
            interneNummern.getOrNull(i)?.takeIf { it != "-" } ?: "",
            uicsList.getOrNull(i)?.takeIf { it != "-" }?.split("|") ?: emptyList(),
            lackierungen.getOrNull(i)?.takeIf { it != "-" } ?: ""
        )
    }

    return buildString {

        appendLine(
            when {
                hersteller.isBlank() && modell.isBlank() && historisch ->
                    "Historisches Schienenfahrzeug"

                hersteller.isNotBlank() || modell.isNotBlank() ->
                    listOfNotNull(
                        hersteller.takeIf { it.isNotBlank() },
                        modell.takeIf { it.isNotBlank() }
                    ).joinToString(" ") +
                            if (historisch) " (historisch)" else ""

                else -> "Bezeichnung nicht vorhanden"
            }
        )

        val fahrzeugart = if (lokbespannt) {
            "lokbespannter Zug"
        } else {
            "Triebwagen"
        }

        appendLine(
            if (autonom)
                "Autonomer $fahrzeugart"
            else
                fahrzeugart.replaceFirstChar { it.uppercase() }
        )

        if (experimentell)
            appendLine("Experimentelles Schienenfahrzeug")

        appendLine()

        if (fahrzeuge.isEmpty()) {
            appendLine("Keine Fahrzeuge angegeben")
        } else {
            appendLine(
                if (fahrzeuge.size == 1)
                    "Fahrzeug:"
                else
                    "Fahrzeuge:"
            )

            fahrzeuge.forEach { (nr, name, intern, uics, lack) ->
                append("• ")
                if (nr.isNotBlank()) {
                    append(nr)
                    if (name.isNotBlank()) append(" | '$name'")
                } else if (name.isNotBlank()) {
                    append("'$name'")
                } else {
                    append("Keine Bezeichnungen vorhanden")
                }

                if (intern.isNotBlank())
                    append("\n ↳ Weitere Nr.: $intern")

                if (uics.any { it.isNotBlank() }) {
                    append(
                        "\n ↳ UIC: ${
                            uics.filter { it.isNotBlank() }.joinToString("/")
                        }"
                    )
                }

                if (lack.isNotBlank())
                    append("\n ↳ Lackierung: $lack")

                appendLine()
            }
        }

        if (lokbespannt) {
            appendLine()
            appendLine(
                if (wagenzahl.isNotBlank())
                    "Anzahl Waggons: $wagenzahl"
                else
                    "Keine Waggonanzahl angegeben"
            )
        }
        appendLine()
        appendRoute(von, nach)
        appendLine()
        appendLine("Einsatzzweck: $einsatz")
        appendLine()
        appendBetreiber(betreiber, exbetreiber)

        val landkfzCode = fahrzeughalter
            .substringBefore("-", "")
            .takeIf { it.isNotBlank() }

        val uicflag = landkfzCode
            ?.uppercase()
            ?.let { laenderKfzEmoji[it] }
            .orEmpty()

        appendLine(
            when {
                fahrzeughalter.isBlank() ->
                    "Kein Fahrzeughalterkennzeichen angegeben"

                uicflag.isNotEmpty() ->
                    "Fahrzeughalterkennz.: $fahrzeughalter $uicflag"

                else ->
                    "Fahrzeughalterkennz.: $fahrzeughalter"
            }
        )
        appendLine()
        appendLine("Antriebsart: $stromsystem")
        appendLine("Spurweite: $spurweite")
        appendOrt(land, ort, position)
        appendLine("Gleis: $gleis")
        appendStatus(status, zustand)
        if (blinklicht) appendLine("Rundumleuchte aktiv 🚨")
        appendLine()
        appendLine(
            vermerk.ifBlank { "Kein Vermerk" }
        )
        if (quelle.isNotBlank())
            appendLine("Quelle: $quelle")
        appendLine()
        when {
            ohr -> appendLine("Nur gehört \uD83D\uDC42")
            mitgefahren -> appendLine("Mitgefahren ✅")
        }
        appendLine(
            if (favorit)
                "Favorit 🔥"
            else
                "Kein Favorit"
        )
        appendLine()
        appendLine(datetime.toDateWithWeekday())
    }
}

fun Stadtverkehr.toDisplayText(): String = buildString {
    // Kommagetrennte Strings in Listen aufsplitten
    val nummern = fahrzeugnummern.split(",").map { it.trim() }
    val namen = eigenname.split(",").map { it.trim() }
    val lacks = lackierung.split(",").map { it.trim() }

    val max = maxOf(nummern.size, namen.size, lacks.size)
    val fahrzeuge = (0 until max).map { i ->
        Triple(
            nummern.getOrNull(i).orEmpty(),
            namen.getOrNull(i).orEmpty(),
            lacks.getOrNull(i).orEmpty()
        )
    }

    appendLine(
        when {
            hersteller.isBlank() && modell.isBlank() && historisch -> "Historisches Schienenfahrzeug"
            hersteller.isNotBlank() || modell.isNotBlank() -> listOfNotNull(
                hersteller.takeIf { it.isNotBlank() },
                modell.takeIf { it.isNotBlank() }
            ).joinToString(" ") + if (historisch) " (historisch)" else ""

            else -> "Bezeichnung nicht vorhanden"
        }
    )
    val richtung = if (zweirichtung) "Zweirichtungsfahrzeug" else "Einrichtungsfahrzeug"

    val fahrzeugText = buildString {
        if (autonom) append("Autonomes ")
        append(richtung)
        if (gespann) append(" mit Beiwagen")
    }

    appendLine(fahrzeugText)
    if (experimentell) appendLine("Experimentelles Schienenfahrzeug")
    appendLine()

    if (fahrzeuge.isEmpty()) {
        appendLine("Keine Fahrzeuge angegeben")
    } else {
        appendLine(if (fahrzeuge.size == 1) "Fahrzeug:" else "Fahrzeuge:")

        fahrzeuge.forEach { (nr, name, lack) ->
            append("• ")
            if (nr.isNotBlank()) {
                append(nr)
                if (name.isNotBlank()) append(" | '$name'")
            } else if (name.isNotBlank()) {
                append("'$name'")
            }
            if (lack.isNotBlank()) appendLine("\n ↳ Lackierung: $lack") else appendLine()
        }
    }

    appendLine()
    appendLinienInfo(liniennummer, zielanzeiger)
    appendLine("Kursnummer: $kursnummer")
    appendLine("Einsatzzweck: $einsatz")
    if (fracht.isNotBlank()) appendLine("Fracht: $fracht")
    appendLine()
    appendBetreiber(betreiber, exbetreiber)
    if (verbund.isNotBlank()) appendLine("Verbund: $verbund")
    appendLine("Antriebsart: $stromsystem")
    appendLine(
        buildString {
            append("Spurweite: $spurweite")
            if (fahrwerk) append(", Luftbereifung")
        }
    )
    appendLine()
    appendRoute(von, nach)
    appendOrt(land, ort, position)
    if (gleis.isNotBlank()) {
        appendLine("Gleis: $gleis")
    }
    appendStatus(status, zustand)
    if (blinklicht) appendLine("Rundumleuchte aktiv 🚨")
    appendLine()
    appendLine(vermerk.ifBlank { "Kein Vermerk" })
    if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
    appendLine()
    appendLine(
        when {
            ohr -> "Nur gehört 👂"
            mitgefahren -> "Mitgefahren ✅"
            else -> "Nicht mitgefahren"
        }
    )
    if (sitzplatz.isNotBlank()) appendLine("Sitzplatz $sitzplatz")
    appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
    appendLine()
    appendLine(datetime.toDateWithWeekday())
}

fun Kleintransporter.toDisplayText(): String = buildString {
    val landkfzLangform = laenderKfzEmoji[landkfz.uppercase()] ?: landkfz

    appendLine(
        when {
            hersteller.isBlank() && modell.isBlank() && historisch -> "Historisches Fahrzeug"
            hersteller.isNotBlank() || modell.isNotBlank() -> listOfNotNull(
                hersteller.takeIf { it.isNotBlank() },
                modell.takeIf { it.isNotBlank() }
            ).joinToString(" ") + if (historisch) " (historisch)" else ""

            else -> "Bezeichnung nicht vorhanden"
        }
    )

    if (rechtslenker) appendLine("Rechtslenker")
    if (experimentell) appendLine("Experimentelles Fahrzeug")
    if (autonom) appendLine("Autonomes Fahrzeug")
    appendLine()
    if (fahrzeugnummer.isNotBlank()) appendLine("Fahrzeugnummer: $fahrzeugnummer")
    if (eigenname.isNotBlank()) appendLine("Eigenname: $eigenname")
    val text = when {
        kfz.isBlank() && landkfzLangform.isBlank() -> "Kein Kennzeichen angegeben"
        kfz.isBlank() -> "Kein Kennzeichen angegeben $landkfzLangform"
        landkfzLangform.isBlank() -> "Kfz-Kennzeichen: $kfz"
        else -> "Kfz-Kennzeichen: $kfz $landkfzLangform"
    }
    appendLine(text)
    if (vin.isNotBlank()) appendLine("FIN: $vin")
    if (einsatz.isNotBlank()) appendLine("Einsatzzweck: $einsatz")

    appendLine("Ausrüstung: $ausruestung")
    if (gespann) appendLine("Anhänger angehangen")
    appendLine("Lackierung/Werbung: $lackierung")
    appendLine()
    appendBetreiber(betreiber, exbetreiber)
    appendLine()
    appendOrt(land, ort, position)

    appendRoute(von, nach)
    appendStatus(status, zustand)
    if (blinklicht) appendLine("Rundumleuchte aktiv 🚨")
    if (kilometerstand.isNotBlank()) appendLine("Fahrleistung: $kilometerstand")
    appendLine()
    appendLine(vermerk.ifBlank { "Kein Vermerk" })
    if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
    appendLine()
    appendLine(
        when {
            ohr -> "Nur gehört 👂"
            mitgefahren -> "(Mit)gefahren ✅"
            else -> "Nicht (mit)gefahren"
        }
    )
    appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
    appendLine()
    appendLine(datetime.toDateWithWeekday())
}

fun Strasse.toDisplayText(): String = buildString {
    val landkfzLangform = laenderKfzEmoji[landkfz.uppercase()] ?: landkfz

    appendLine(
        when {
            hersteller.isBlank() && modell.isBlank() && historisch -> "Historisches Fahrzeug"
            hersteller.isNotBlank() || modell.isNotBlank() -> listOfNotNull(
                hersteller.takeIf { it.isNotBlank() },
                modell.takeIf { it.isNotBlank() }
            ).joinToString(" ") + if (historisch) " (historisch)" else ""

            else -> "Bezeichnung nicht vorhanden"
        }
    )

    if (rechtslenker) appendLine("Rechtslenker")
    if (experimentell) appendLine("Experimentelles Fahrzeug")
    if (autonom) appendLine("Autonomes Fahrzeug")
    appendLine()
    appendLine("Bauform: $bauform")
    if (fahrzeugnummer.isNotBlank()) appendLine("Fahrzeugnummer: $fahrzeugnummer")
    if (eigenname.isNotBlank()) appendLine("Eigenname: $eigenname")
    val text = when {
        kfz.isBlank() && landkfzLangform.isBlank() -> "Kein Kennzeichen angegeben"
        kfz.isBlank() -> "Kein Kennzeichen angegeben $landkfzLangform"
        landkfzLangform.isBlank() -> "Kfz-Kennzeichen: $kfz"
        else -> "Kfz-Kennzeichen: $kfz $landkfzLangform"
    }
    appendLine(text)
    if (vin.isNotBlank()) appendLine("FIN: $vin")
    if (einsatz.isNotBlank()) appendLine("Einsatzzweck: $einsatz")

    appendLine("Ausrüstung: $ausruestung")
    if (gespann) appendLine("Wohnwagen angehangen")
    appendLine("Lackierung/Werbung: $lackierung")
    appendLine()
    appendBetreiber(betreiber, exbetreiber)
    appendLine()
    appendOrt(land, ort, position)

    appendRoute(von, nach)
    appendStatus(status, zustand)
    if (blinklicht) appendLine("Rundumleuchte aktiv 🚨")
    if (kilometerstand.isNotBlank()) appendLine("Fahrleistung: $kilometerstand")
    appendLine()
    appendLine(vermerk.ifBlank { "Kein Vermerk" })
    if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
    appendLine()
    appendLine(
        when {
            ohr -> "Nur gehört 👂"
            mitgefahren -> "(Mit)gefahren ✅"
            else -> "Nicht (mit)gefahren"
        }
    )
    appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
    appendLine()
    appendLine(datetime.toDateWithWeekday())
}

fun Motorrad.toDisplayText(): String {
    val landkfzLangform = laenderKfzEmoji[landkfz.uppercase()] ?: landkfz
    return buildString {
        appendLine(
            when {
                hersteller.isBlank() && modell.isBlank() && historisch -> "Historisches Fahrzeug"
                hersteller.isNotBlank() || modell.isNotBlank() -> listOfNotNull(
                    hersteller.takeIf { it.isNotBlank() },
                    modell.takeIf { it.isNotBlank() }
                ).joinToString(" ") + if (historisch) " (historisch)" else ""

                else -> "Bezeichnung nicht vorhanden"
            }
        )

        if (experimentell) appendLine("Experimentelles Fahrzeug")

        appendLine("Bauform: $bauform")
        if (fahrzeugnummer.isNotBlank()) appendLine("Fahrzeugnummer: $fahrzeugnummer")
        if (eigenname.isNotBlank()) appendLine("Eigenname: $eigenname")
        val text = when {
            kfz.isBlank() && landkfzLangform.isBlank() -> "Kein Kennzeichen angegeben"
            kfz.isBlank() -> "Kein Kennzeichen angegeben $landkfzLangform"
            landkfzLangform.isBlank() -> "Kfz-Kennzeichen: $kfz"
            else -> "Kfz-Kennzeichen: $kfz $landkfzLangform"
        }
        appendLine(text)
        if (vin.isNotBlank()) appendLine("FIN: $vin")

        appendLine("Ausrüstung: $ausruestung")
        appendLine("Lackierung/Werbung: $lackierung")
        appendLine()
        appendBetreiber(betreiber, exbetreiber)
        appendLine()
        appendOrt(land, ort, position)
        appendRoute(von, nach)
        appendStatus(status, zustand)
        if (kilometerstand.isNotBlank()) appendLine("Fahrleistung: $kilometerstand")
        appendLine()
        appendLine(vermerk.ifBlank { "Kein Vermerk" })
        if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
        appendLine()
        appendLine(
            when {
                ohr -> "Nur gehört 👂"
                mitgefahren -> "(Mit)gefahren ✅"
                else -> "Nicht (mit)gefahren"
            }
        )
        appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
        appendLine()
        appendLine(datetime.toDateWithWeekday())
    }
}

fun Busse.toDisplayText(): String {
    val landkfzLangform = laenderKfzEmoji[landkfz.uppercase()] ?: landkfz
    return buildString {
        appendLine(
            when {
                hersteller.isBlank() && modell.isBlank() && historisch -> "Historischer Bus"
                hersteller.isNotBlank() || modell.isNotBlank() -> listOfNotNull(
                    hersteller.takeIf { it.isNotBlank() },
                    modell.takeIf { it.isNotBlank() }
                ).joinToString(" ") + if (historisch) " (historisch)" else ""

                else -> "Bezeichnung nicht vorhanden"
            }
        )

        if (rechtslenker) appendLine("Rechtslenker")
        if (experimentell) appendLine("Experimentelles Fahrzeug")

        val richtung = if (gelenk) "Gelenkbus" else "Solobus"
        appendLine(
            if (autonom) "Autonomer $richtung" else richtung
        )


        appendLine()
        appendLine(
            when {
                fahrzeugnummer.isNotBlank() && exfahrzeugnummer.isNotBlank() -> "Fahrzeugnummer: $fahrzeugnummer (ex-$exfahrzeugnummer)"
                fahrzeugnummer.isNotBlank() -> "Fahrzeugnummer: $fahrzeugnummer"
                exfahrzeugnummer.isNotBlank() -> "Ex-Fahrzeugnummer: $exfahrzeugnummer"
                else -> "Keine Fahrzeugnummer angegeben"
            }
        )

        if (eigenname.isNotBlank()) appendLine("Eigenname: $eigenname")
        val text = when {
            kfz.isBlank() && landkfzLangform.isBlank() -> "Kein Kennzeichen angegeben"
            kfz.isBlank() -> "Kein Kennzeichen angegeben $landkfzLangform"
            landkfzLangform.isBlank() -> "Kfz-Kennzeichen: $kfz"
            else -> "Kfz-Kennzeichen: $kfz $landkfzLangform"
        }
        appendLine(text)
        if (vin.isNotBlank()) appendLine("FIN: $vin")
        appendLinienInfo(liniennummer, zielanzeiger)
        if (kursnummer.isNotBlank()) appendLine("Kursnummer: $kursnummer")
        appendLine("Einsatzzweck: $einsatz")
        appendLine("Ausrüstung: $ausruestung")
        if (gespann) appendLine("Personenanhänger angehangen")
        if (fracht.isNotBlank()) appendLine("Fracht: $fracht")
        appendLine("Lackierung/Werbung: $lackierung")
        appendLine()
        appendBetreiber(betreiber, exbetreiber)

        if (verbund.isNotBlank()) appendLine("Verbund: $verbund")
        if (subunternehmer.isNotBlank()) {
            appendLine("Ausf. Unternehmen: $subunternehmer")
        }
        appendLine()
        appendRoute(von, nach)
        appendOrt(land, ort, position)
        appendStatus(status, zustand)
        if (kilometerstand.isNotBlank()) appendLine("Fahrleistung: $kilometerstand")
        appendLine()
        appendLine(vermerk.ifBlank { "Kein Vermerk" })
        if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
        appendLine()
        appendLine(
            when {
                ohr -> "Nur gehört 👂"
                mitgefahren -> "Mitgefahren ✅"
                else -> "Nicht mitgefahren"
            }
        )
        if (sitzplatz.isNotBlank()) appendLine("Sitzplatz $sitzplatz")
        appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
        appendLine()
        appendLine(datetime.toDateWithWeekday())
    }
}

fun Bikes.toDisplayText(): String {
    return buildString {
        appendLine(
            when {
                hersteller.isBlank() && modell.isBlank() && historisch -> "Historisches Fahrzeug"
                hersteller.isNotBlank() || modell.isNotBlank() -> listOfNotNull(
                    hersteller.takeIf { it.isNotBlank() },
                    modell.takeIf { it.isNotBlank() }
                ).joinToString(" ") + if (historisch) " (historisch)" else ""

                else -> "Bezeichnung nicht vorhanden"
            }
        )

        if (experimentell) appendLine("Experimentelles Fahrzeug")
        appendLine()
        appendLine("Rahmenform: $bauform")
        appendLine("Schaltung: $schaltung")
        appendLine("Ausrüstung: $ausruestung")
        appendLine("Lackierung/Werbung: $lackierung")
        if (fracht.isNotBlank()) appendLine("Fracht: $fracht")
        appendLine()
        if (fahrzeugnummer.isNotBlank()) appendLine("Fahrzeugnummer: $fahrzeugnummer")
        if (eigenname.isNotBlank()) appendLine("Eigenname: $eigenname")

        appendBetreiber(betreiber, exbetreiber)
        appendLine("Händler: $dealer")
        appendLine()
        appendRoute(von, nach)
        appendLine()
        appendOrt(land, ort, position)
        appendStatus(status, zustand)
        appendLine()
        appendLine(vermerk.ifBlank { "Kein Vermerk" })
        if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
        appendLine()
        appendLine(
            when {
                ohr -> "Nur gehört 👂"
                mitgefahren -> "(Mit)gefahren ✅"
                else -> "Nicht (mit)gefahren"
            }
        )
        appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
        appendLine()
        appendLine(datetime.toDateWithWeekday())
    }
}


fun Lkw.toDisplayText(): String = buildString {

    appendLine(
        when {
            hersteller.isBlank() && modell.isBlank() && historisch ->
                "Historischer Lkw"

            hersteller.isNotBlank() || modell.isNotBlank() ->
                listOfNotNull(
                    hersteller.takeIf { it.isNotBlank() },
                    modell.takeIf { it.isNotBlank() }
                ).joinToString(" ") + if (historisch) " (historisch)" else ""

            else -> "Bezeichnung nicht vorhanden"
        }
    )

    if (rechtslenker) appendLine("Rechtslenker")
    if (experimentell) appendLine("Experimentelles Fahrzeug")
    if (autonom) appendLine("Autonomer Lkw")
    appendLine()
    appendLine("Fahrzeugnummer: $fahrzeugnummer")
    if (eigenname.isNotBlank()) appendLine("Eigenname: $eigenname")

    val laender = landkfz.split(",").map { it.trim() }
    val kennzeichen = kfz.split(",").map { it.trim() }

    val max = maxOf(laender.size, kennzeichen.size)
    val kennzeichenListe = (0 until max).map { i ->
        laender.getOrNull(i).orEmpty() to kennzeichen.getOrNull(i).orEmpty()
    }

    if (kennzeichenListe.all { it.first.isBlank() && it.second.isBlank() }) {
        appendLine("Keine Kennzeichen angegeben")
    } else {
        appendLine("Kennzeichen:")
        kennzeichenListe.forEach { (landkfz, kfz) ->
            val flagge = laenderKfzEmoji[landkfz.uppercase()].orEmpty()

            append("• ")
            append(kfz.ifBlank { "-" })

            if (flagge.isNotBlank()) {
                append(" $flagge")
            } else if (landkfz.isNotBlank()) {
                append(" $landkfz")
            }

            appendLine()
        }
    }

    if (vin.isNotBlank()) appendLine("FIN: $vin")
    appendLine()
    appendLine("Einsatzzweck: $einsatz")
    appendLine("Ausrüstung: $ausruestung")
    appendLine("Kennzeichnungen: $kennzeichnungen")
    appendLine(
        if (fracht.isBlank()) "Keine Fracht angegeben" else "Fracht: $fracht"
    )
    if (gefahrgut.isNotBlank()) {
        appendLine(
            if (gefahrgut.contains(","))
                "UN-Nummern: $gefahrgut"
            else
                "UN-Nummer: $gefahrgut"
        )
    }
    appendLine("Lackierung/Werbung: $lackierung")
    appendLine()
    appendBetreiber(betreiber, exbetreiber)
    appendLine()
    appendRoute(von, nach)
    appendLine()
    appendOrt(land, ort, position)

    appendStatus(status, zustand)
    if (blinklicht) appendLine("Rundumleuchte aktiv 🚨")
    if (kilometerstand.isNotBlank()) appendLine("Fahrleistung: $kilometerstand")
    appendLine()
    appendLine(vermerk.ifBlank { "Kein Vermerk" })
    if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
    appendLine()
    when {
        ohr -> appendLine("Nur gehört \uD83D\uDC42")
        mitgefahren -> appendLine("Mitgefahren ✅")
    }
    appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
    appendLine()
    appendLine(datetime.toDateWithWeekday())
}


fun Spezialisten.toDisplayText(): String = buildString {
    val landkfzLangform = laenderKfzEmoji[landkfz.uppercase()] ?: landkfz

    appendLine(
        when {
            hersteller.isBlank() && modell.isBlank() && historisch -> "Historisches Fahrzeug"
            hersteller.isNotBlank() || modell.isNotBlank() -> listOfNotNull(
                hersteller.takeIf { it.isNotBlank() },
                modell.takeIf { it.isNotBlank() }
            ).joinToString(" ") + if (historisch) " (historisch)" else ""

            else -> "Bezeichnung nicht vorhanden"
        }
    )

    if (rechtslenker) appendLine("Rechtslenker")
    if (experimentell) appendLine("Experimentelles Fahrzeug")
    if (autonom) appendLine("Autonomes Fahrzeug")
    appendLine()
    appendLine("Fahrzeugnummer: $fahrzeugnummer")
    if (eigenname.isNotBlank()) appendLine("Eigenname: $eigenname")
    val text = when {
        kfz.isBlank() && landkfzLangform.isBlank() -> "Kein Kennzeichen angegeben"
        kfz.isBlank() -> "Kein Kennzeichen angegeben $landkfzLangform"
        landkfzLangform.isBlank() -> "Kfz-Kennzeichen: $kfz"
        else -> "Kfz-Kennzeichen: $kfz $landkfzLangform"
    }
    appendLine(text)
    if (vin.isNotBlank()) appendLine("FIN: $vin")

    appendLine("Ausrüstung: $ausruestung")
    if (gefahrgut.isNotBlank()) appendLine("Hinweisschild/Gefahrgut: $gefahrgut")
    appendLine("Lackierung/Werbung: $lackierung")
    appendLine()
    appendLine("Einsatzzweck: $einsatz")
    appendBetreiber(betreiber, exbetreiber)
    appendLine("Händler: $dealer")
    appendLine()
    appendRoute(von, nach)
    appendOrt(land, ort, position)
    if (gleis.isNotBlank()) appendLine("Gleis: $gleis")
    appendStatus(status, zustand)
    if (blinklicht) appendLine("Rundumleuchte aktiv 🚨")
    if (kilometerstand.isNotBlank()) appendLine("Fahrleistung: $kilometerstand")
    appendLine()
    appendLine(vermerk.ifBlank { "Kein Vermerk" })
    if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
    appendLine()
    when {
        ohr -> appendLine("Nur gehört \uD83D\uDC42")
        mitgefahren -> appendLine("Mitgefahren ✅")
    }
    appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
    appendLine()
    appendLine(datetime.toDateWithWeekday())
}

fun Blaulicht.toDisplayText(): String = buildString {
    val landkfzLangform = laenderKfzEmoji[landkfz.uppercase()] ?: landkfz

    appendLine(
        when {
            hersteller.isBlank() && modell.isBlank() && historisch -> "Historisches Fahrzeug"
            hersteller.isNotBlank() || modell.isNotBlank() -> listOfNotNull(
                hersteller.takeIf { it.isNotBlank() },
                modell.takeIf { it.isNotBlank() }
            ).joinToString(" ") + if (historisch) " (historisch)" else ""

            else -> "Bezeichnung nicht vorhanden"
        }
    )

    if (rechtslenker) appendLine("Rechtslenker")
    if (experimentell) appendLine("Experimentelles Fahrzeug")
    if (autonom) appendLine("Autonomes Fahrzeug")
    appendLine()
    appendLine("Fahrzeugnummer: $fahrzeugnummer")
    if (eigenname.isNotBlank()) appendLine("Eigenname: $eigenname")
    val text = when {
        kfz.isBlank() && landkfzLangform.isBlank() -> "Kein Kennzeichen angegeben"
        kfz.isBlank() -> "Kein Kennzeichen angegeben $landkfzLangform"
        landkfzLangform.isBlank() -> "Kfz-Kennzeichen: $kfz"
        else -> "Kfz-Kennzeichen: $kfz $landkfzLangform"
    }
    appendLine(text)
    if (vin.isNotBlank()) appendLine("FIN: $vin")

    appendLine("Funkrufname: $funkrufname")
    if (fahrzeugkennung.isNotBlank()) appendLine("Militärisches Symbol: $fahrzeugkennung")
    appendLine("Lackierung/Werbung: $lackierung")
    appendLine()
    appendLine("Einsatzzweck: $einsatz")
    appendLine("Region/Bundesland: $bundesland")
    appendBetreiber(betreiber, exbetreiber)
    appendLine("Dienststelle: $dienststelle")
    appendLine()
    appendRoute(von, nach)
    appendOrt(land, ort, position)
    if (gleis.isNotBlank()) appendLine("Gleis: $gleis")
    appendStatus(status, zustand)
    if (blinklicht) appendLine("Blaulicht aktiv 🚨")
    if (kilometerstand.isNotBlank()) appendLine("Fahrleistung: $kilometerstand")
    appendLine()
    appendLine(vermerk.ifBlank { "Kein Vermerk" })
    if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
    appendLine()
    when {
        ohr -> appendLine("Nur gehört \uD83D\uDC42")
        mitgefahren -> appendLine("Mitgefahren ✅")
    }
    appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
    appendLine()
    appendLine(datetime.toDateWithWeekday())
}


fun Panzer.toDisplayText(): String = buildString {
    val landkfzLangform = laenderKfzEmoji[landkfz.uppercase()] ?: landkfz

    appendLine(
        when {
            hersteller.isBlank() && modell.isBlank() && historisch -> "Historischer Panzer"
            hersteller.isNotBlank() || modell.isNotBlank() -> listOfNotNull(
                hersteller.takeIf { it.isNotBlank() },
                modell.takeIf { it.isNotBlank() }
            ).joinToString(" ") + if (historisch) " (historisch)" else ""

            else -> "Bezeichnung nicht vorhanden"
        }
    )

    if (experimentell) appendLine("Experimenteller Panzer")
    appendLine(
        buildString {
            if (autonom) append("Autonomer ")
            append(if (fahrwerk) "Radpanzer" else "Kettenpanzer")
        }
    )
    val text = when {
        kfz.isBlank() && landkfzLangform.isBlank() -> "Kein Kennzeichen angegeben"
        kfz.isBlank() -> "Kein Kennzeichen angegeben $landkfzLangform"
        landkfzLangform.isBlank() -> "Kfz-Kennzeichen: $kfz"
        else -> "Kfz-Kennzeichen: $kfz $landkfzLangform"
    }
    appendLine(text)
    appendLine()
    appendLine("Fahrzeugnummer: $fahrzeugnummer")
    if (eigenname.isNotBlank()) appendLine("Eigenname: $eigenname")
    if (fahrzeugkennung.isNotBlank()) appendLine("Militärisches Symbol: $fahrzeugkennung")
    appendLine("Lackierung/Werbung: $lackierung")
    appendLine()
    appendLine("Einsatzzweck: $einsatz")
    appendBetreiber(betreiber, exbetreiber)
    appendLine()
    appendRoute(von, nach)
    appendOrt(land, ort, position)
    appendStatus(status, zustand)
    appendLine()
    appendLine(vermerk.ifBlank { "Kein Vermerk" })
    if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
    appendLine()
    when {
        ohr -> appendLine("Nur gehört \uD83D\uDC42")
        mitgefahren -> appendLine("Mitgefahren ✅")
    }
    appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
    appendLine()
    appendLine(datetime.toDateWithWeekday())
}


fun Weltraum.toDisplayText(): String = buildString {

    appendLine(
        when {
            hersteller.isBlank() && modell.isBlank() && historisch -> "Historisches Raumfahrzeug"
            hersteller.isNotBlank() || modell.isNotBlank() -> listOfNotNull(
                hersteller.takeIf { it.isNotBlank() },
                modell.takeIf { it.isNotBlank() }
            ).joinToString(" ") + if (historisch) " (historisch)" else ""

            else -> "Bezeichnung nicht vorhanden"
        }
    )

    if (experimentell) appendLine("Experimentelles Fahrzeug")
    if (autonom) appendLine("Autonomes Raumahrzeug")
    appendLine(if (wiederverwendbar) "Wiederverwendbar" else "Nicht wiederverwendbar")
    appendLine()
    appendLine("Fahrzeugnummer: $fahrzeugnummer")
    if (eigenname.isNotBlank()) appendLine("Eigenname: $eigenname")
    appendLine()
    appendLine("Mission/Einsatzzweck: $einsatz")
    appendLine("Besatzungsstärke: $besatzung")
    appendLine("Lackierung/Werbung: $lackierung")
    appendLine()

    appendBetreiber(betreiber, exbetreiber)
    appendLine("Flugnummer: $flugnummer")
    appendRoute(von, nach)
    appendLine()
    appendOrt(land, ort, position)
    appendStatus(status, zustand)
    appendLine()
    appendLine(vermerk.ifBlank { "Kein Vermerk" })
    if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
    appendLine()
    when {
        ohr -> appendLine("Nur gehört \uD83D\uDC42")
        mitgefahren -> appendLine("Mitgeflogen ✅")
    }
    appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
    appendLine()
    appendLine(datetime.toDateWithWeekday())
}

fun Achterbahnen.toDisplayText(): String = buildString {

    appendLine(
        when {
            hersteller.isBlank() && modell.isBlank() && historisch -> "Historisches Fahrzeug"
            hersteller.isNotBlank() || modell.isNotBlank() -> listOfNotNull(
                hersteller.takeIf { it.isNotBlank() },
                modell.takeIf { it.isNotBlank() }
            ).joinToString(" ") + if (historisch) " (historisch)" else ""

            else -> "Bezeichnung nicht vorhanden"
        }
    )

    if (experimentell) appendLine("Experimentelles Fahrzeug")
    if (autonom) appendLine("Autonomes Fahrzeug")
    appendLine()
    if (fahrzeugnummer.isNotBlank()) appendLine("Fahrzeugnummer: $fahrzeugnummer")
    if (eigenname.isNotBlank()) appendLine("Eigenname: $eigenname")

    appendLine("Lackierung/Thema: $lackierung")
    appendLine()
    if (betreiber.isNotBlank() || exbetreiber.isNotBlank()) {
        appendLine(
            when {
                betreiber.isNotBlank() && exbetreiber.isNotBlank() ->
                    "Betreiber: $betreiber (ex-$exbetreiber)"
                betreiber.isNotBlank() ->
                    "Betreiber: $betreiber"
                else ->
                    "Ex-Betreiber: $exbetreiber"
            }
        )
    }

    appendOrt(land, ort, position)
    appendStatus(status, zustand)
    appendLine()
    appendLine(vermerk.ifBlank { "Kein Vermerk" })
    if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
    appendLine()
    appendLine(
        when {
            ohr -> "Nur gehört 👂"
            mitgefahren -> "Mitgefahren ✅"
            else -> "Nicht mitgefahren"
        }
    )
    if (sitzplatz.isNotBlank()) appendLine("Sitzplatz $sitzplatz")
    appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
    appendLine()
    appendLine(datetime.toDateWithWeekday())
}

fun Anderes.toDisplayText(): String = buildString {
    val landkfzLangform = laenderKfzEmoji[landkfz.uppercase()] ?: landkfz

    appendLine(
        when {
            hersteller.isBlank() && modell.isBlank() && historisch -> "Historisches Fahrzeug"
            hersteller.isNotBlank() || modell.isNotBlank() -> listOfNotNull(
                hersteller.takeIf { it.isNotBlank() },
                modell.takeIf { it.isNotBlank() }
            ).joinToString(" ") + if (historisch) " (historisch)" else ""

            else -> "Bezeichnung nicht vorhanden"
        }
    )

    if (rechtslenker) appendLine("Rechtslenker")
    if (experimentell) appendLine("Experimentelles Fahrzeug")
    if (autonom) appendLine("Autonomes Fahrzeug")
    appendLine()
    appendLine("Fahrzeugnummer: $fahrzeugnummer")
    if (eigenname.isNotBlank()) appendLine("Eigenname: $eigenname")
    val text = when {
        kfz.isBlank() && landkfzLangform.isBlank() -> "Kein Kennzeichen angegeben"
        kfz.isBlank() -> "Kein Kennzeichen angegeben $landkfzLangform"
        landkfzLangform.isBlank() -> "Kfz-Kennzeichen: $kfz"
        else -> "Kfz-Kennzeichen: $kfz $landkfzLangform"
    }
    appendLine(text)
    if (vin.isNotBlank()) appendLine("FIN: $vin")

    appendLine("Seriennummer: $seriennummer")
    appendLine("Lackierung/Werbung: $lackierung")
    appendLine()
    appendBetreiber(betreiber, exbetreiber)
    appendLine()
    appendRoute(von, nach)
    appendOrt(land, ort, position)
    appendStatus(status, zustand)
    if (kilometerstand.isNotBlank()) appendLine("Fahrleistung: $kilometerstand")
    appendLine()
    appendLine(vermerk.ifBlank { "Kein Vermerk" })
    if (quelle.isNotBlank()) appendLine("Quelle: $quelle")
    appendLine()
    appendLine(
        when {
            ohr -> "Nur gehört 👂"
            mitgefahren -> "Mitgefahren ✅"
            else -> "Nicht mitgefahren"
        }
    )
    appendLine(if (favorit) "Favorit 🔥" else "Kein Favorit")
    appendLine()
    appendLine(datetime.toDateWithWeekday())
}