package com.example.sichtungen

object SchiffHelper {

    val antriebSchiffe = listOf(
        "Schiffspropeller",
        "Segel (allg.)",
        "Rahsegel",
        "Schratsegel",
        "Flügelsegel",
        "Heckrad",
        "Seitenrad",
        "Flettner-Rotor",
        "Zugdrachen",
        "Ruder",
        "Paddel",
        "Sonstiges",
        "Kein eigenes Antriebssystem",
        "Unbekannt"
    )

    private val segelTypen = setOf(
        "Segel (allg.)",
        "Rahsegel",
        "Schratsegel",
        "Flügelsegel"
    )

    fun filterAntriebe(
        masten: String,
        optionen: List<String> = antriebSchiffe
    ): List<String> =
        if (masten.isNotBlank() && (masten.toIntOrNull() ?: 0) == 0)
            optionen.filterNot { it in segelTypen }
        else
            optionen

    fun bereinigeAntriebe(
        masten: String,
        antriebe: Set<String>
    ): Set<String> =
        if (masten.isNotBlank() && (masten.toIntOrNull() ?: 0) == 0)
            antriebe.filterNot { it in segelTypen }.toSet()
        else
            antriebe
}