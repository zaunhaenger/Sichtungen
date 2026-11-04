package com.example.sichtungen.Datenbank

fun StringBuilder.appendLinienInfo( //Nicht für Eisenbahn
    liniennummer: String,
    zielanzeiger: String
) {
    appendLine(
        when {
            liniennummer.isNotBlank() && zielanzeiger.isNotBlank() ->
                "Linie $liniennummer $zielanzeiger"
            liniennummer.isNotBlank() ->
                "Linie $liniennummer"
            zielanzeiger.isNotBlank() ->
                "Zielanzeiger: $zielanzeiger"
            else ->
                "Keine Linienangabe"
        }
    )
}

fun StringBuilder.appendBetreiber(
    betreiber: String,
    exbetreiber: String
) {
    appendLine(
        when {
            betreiber.isNotBlank() && exbetreiber.isNotBlank() ->
                "Betreiber: $betreiber (ex-$exbetreiber)"

            betreiber.isNotBlank() ->
                "Betreiber: $betreiber"

            exbetreiber.isNotBlank() ->
                "Ex-Betreiber: $exbetreiber"

            else ->
                "Kein Betreiber angegeben"
        }
    )
}

fun StringBuilder.appendRoute(
    von: String,
    nach: String,
    iatavon: String = "",
    iatanach: String = ""
) {
    appendLine(
        when {
            iatavon.isNotBlank() && von.isNotBlank() ->
                "Von: ${iatavon.substringBefore('\n')} ${von.substringBefore('\n')}"

            iatavon.isNotBlank() ->
                "Von: ${iatavon.substringBefore('\n')}"

            von.isNotBlank() ->
                "Von: ${von.substringBefore('\n')}"

            else ->
                "Startpunkt unbekannt"
        }
    )

    appendLine(
        when {
            iatanach.isNotBlank() && nach.isNotBlank() ->
                "Nach: ${iatanach.substringBefore('\n')} ${nach.substringBefore('\n')}"

            iatanach.isNotBlank() ->
                "Nach: ${iatanach.substringBefore('\n')}"

            nach.isNotBlank() ->
                "Nach: ${nach.substringBefore('\n')}"

            else ->
                "Zielpunkt unbekannt"
        }
    )
}

fun StringBuilder.appendHeimathafen(
    heimathafen: String,
    flagge: String,
    gewaesser: String,
    gewaesserart: String
) {
    appendLine(
        when {
            heimathafen.isNotBlank() && flagge.isNotBlank() ->
                "Heimathafen: $heimathafen, $flagge"

            heimathafen.isNotBlank() ->
                "Heimathafen: $heimathafen"

            flagge.isNotBlank() ->
                "Heimatland: $flagge"

            else ->
                "Kein Heimathafen angegeben"
        }
    )

    appendLine(
        when {
            gewaesser.isNotBlank() ->
                "Gewässer: $gewaesser"

            gewaesserart.isNotBlank() ->
                "Gewässer: $gewaesserart"

            else ->
                "Kein Gewässer angegeben"
        }
    )
}

fun StringBuilder.appendOrt(
    land: String,
    ort: String,
    position: String
) {
    if (land.isNotBlank()) appendLine("Land: $land")
    appendLine(
        when {
            ort.isNotBlank() && position.isNotBlank() ->
                "Ort: $ort, $position"

            ort.isNotBlank() ->
                "Ort: $ort"

            position.isNotBlank() ->
                "Ort: $position"

            else ->
                "Keine Ortsangabe"
        }
    )
}

fun StringBuilder.appendStatus(
    status: String,
    zustand: String
) {
    appendLine("Status: $status")
    appendLine("Zustand: $zustand")
}