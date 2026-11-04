package com.example.sichtungen

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object IdGenerator {

    private val kategorienKuerzel = mapOf(
        "Passagierflüge" to "11", //später "Linienflüge"
        // "Freizeitflüge" to "12",
        "Frachtflüge" to "13",
        "Arbeitsflüge" to "14",
        "Drehflügler" to "16",
        "Aerostaten" to "18",
        "Passagierschiffe" to "21", //später "Linienschiffe"
        // "Freizeitschiffe" to "22",
        "Frachtschiffe" to "24",
        "Arbeitsschiffe" to "26",
        "Trägerschiffe" to "27",
        "U-Boote" to "28",
        "Passagierzüge" to "31",
        "Güterzüge" to "33",
        "Arbeitszüge" to "34",
        "Städtischer SPNV" to "41",
        "Busse" to "43",
        "Kleintransporter" to "44",
        "Autos" to "45",
        "Motorräder" to "47",
        "Fahrräder" to "48",
        // "Lastenräder" to "49"
        "Spezialisten" to "51",
        "Lastkraftwagen" to "52",
        // "Landwirtschaft" to "53"
        "Blaulicht" to "56",
        "Panzer" to "58",
        // "Formel Boot" to "61",
        // "Formel Motorrad" to "62",
        // "Formel Auto" to "63",
        "Raumfahrzeuge" to "71",
        // "Raumstationen" to "72",
        // "Satelliten" to "73",
        "Achterbahnen" to "86",
        "Anderes" to "88"
    )

    fun getKuerzel(kategorie: String): String {
        return kategorienKuerzel[kategorie]
            ?: throw IllegalArgumentException("Unbekannte Kategorie: $kategorie")
    }

    suspend fun generateId(
        kategorie: String,
        dao: IdDao
    ): Long {

        val kuerzel = getKuerzel(kategorie)

        val dayPart =
            SimpleDateFormat("yyMMdd", Locale.getDefault()).format(Date())

        val timePart =
            SimpleDateFormat("HHmmss", Locale.getDefault()).format(Date())

        // Alle IDs dieser Kategorie vom heutigen Tag
        val dayPrefix = kuerzel + dayPart

        val countToday = dao.getIdsWithPrefix(dayPrefix).size

        // 00–99, danach wieder 00
        val laufnummer = (countToday + 1) % 100

        return "$kuerzel$dayPart$timePart${"%02d".format(laufnummer)}".toLong()
    }
}

interface IdDao {
    suspend fun getIdsWithPrefix(prefix: String): List<String>
}