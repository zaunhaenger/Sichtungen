package com.example.sichtungen.Katalog

import com.example.sichtungen.ui.theme.BrownButton
import com.example.sichtungen.ui.theme.CornflowerButton
import com.example.sichtungen.ui.theme.LavenderButton
import com.example.sichtungen.ui.theme.OliveButton
import com.example.sichtungen.ui.theme.OrangeButton
import com.example.sichtungen.ui.theme.SandButton
import com.example.sichtungen.ui.theme.SpacepurpleButton
import com.example.sichtungen.ui.theme.TealButton
import com.example.sichtungen.ui.theme.TrainRedButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val kachelColors = mapOf(
    "Luftverkehr" to CornflowerButton,
    "Luftcargo" to CornflowerButton,
    "Luftarbeit" to CornflowerButton,
    "Drehfluegler" to CornflowerButton,
    "Aerostaten" to CornflowerButton,
    "Schiffe" to TealButton,
    "Frachtschiffe" to TealButton,
    "Arbeitsschiffe" to TealButton,
    "Traegerschiffe" to TealButton,
    "Uboote" to TealButton,
    "Eisenbahn" to TrainRedButton,
    "Gueterzuege" to TrainRedButton,
    "Arbeitszuege" to TrainRedButton,
    "Stadtverkehr" to SandButton,
    "Busse" to SandButton,
    "Kleintransporter" to OliveButton,
    "Strasse" to OliveButton,
    "Motorrad" to OliveButton,
    "Bikes" to OliveButton,
    "Lkw" to BrownButton,
    "Spezialisten" to BrownButton,
    "Blaulicht" to OrangeButton,
    "Panzer" to OrangeButton,
    "Raumfahrzeuge" to SpacepurpleButton,
    "Achterbahnen" to LavenderButton,
    "Anderes" to LavenderButton
)

fun parseDatumToDate(datetime: String?): Date? {
    if (datetime.isNullOrBlank()) return null
    val formats = listOf(
        // Datum + Uhrzeit
        "dd.MM.yyyy HH:mm",
        "dd.MM.yyyy HH:mm:ss",
        "yyyy-MM-dd HH:mm",
        "yyyy-MM-dd HH:mm:ss",
        "yyyy.MM.dd HH:mm",
        "yyyy/MM/dd HH:mm",

        // Reines Datum
        "dd.MM.yyyy",
        "yyyy-MM-dd",
        "yyyy.MM.dd",
        "yyyy/MM/dd",

        // Monat + Jahr
        "MM.yyyy",
        "yyyy-MM",
        "yyyy.MM",
        "MM/yyyy",
        "yyyy/MM",

        // Nur Jahr
        "yyyy"
    )

    for (format in formats) {
        try {
            return SimpleDateFormat(format, Locale.getDefault()).parse(datetime)
        } catch (_: Exception) {
        }
    }
    return null
}

fun formatDatum(datetime: String?): String {
    val input = datetime?.trim() ?: return "–"

    if (input.isBlank() || input.any { it.isLetter() }) {
        return "–"
    }

    val date = parseDatumToDate(input) ?: return "Datum unbekannt"

    return when {
        Regex("""^\d{4}$""").matches(input) ->
            SimpleDateFormat("yyyy", Locale.getDefault()).format(date)

        Regex("""^(\d{2}[./-]\d{4}|\d{4}[./-]\d{2})$""")
            .matches(input) ->
            SimpleDateFormat("MM.yyyy", Locale.getDefault()).format(date)

        else ->
            SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(date)
    }
}