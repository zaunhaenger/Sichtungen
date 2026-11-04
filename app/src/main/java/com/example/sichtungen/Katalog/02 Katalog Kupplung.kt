package com.example.sichtungen.Katalog

import com.example.sichtungen.DataClass.Arbeitszuege
import com.example.sichtungen.DataClass.Eisenbahn
import com.example.sichtungen.DataClass.Gueterzuege
import com.example.sichtungen.DataClass.Stadtverkehr

data class StadtverkehrKuppelInfo(
    val wagenAnzahl: Int,
    val wagenListe: Map<String, Int>
)

fun getStadtverkehrKuppelInfo(
    stadtverkehr: List<Stadtverkehr>,
    id: String,
    betreiber: String?
): StadtverkehrKuppelInfo {

    fun String.norm() = trim().lowercase()
    val idNorm = id.norm()

    val treffer = stadtverkehr
        .filter { eintrag ->
            val wagenIds = eintrag.fahrzeugnummern
                .split(",")
                .map { it.norm() }

            wagenIds.contains(idNorm)
        }
        .filter { eintrag ->
            betreiber == null ||
                    eintrag.betreiber.norm() == betreiber.norm() ||
                    eintrag.exbetreiber.norm() == betreiber.norm()
        }

    val andereWagen = treffer.flatMap { eintrag ->
        eintrag.fahrzeugnummern
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() && it.norm() != idNorm }
    }

    val wagenListe = andereWagen
        .groupingBy { it }
        .eachCount()

    return StadtverkehrKuppelInfo(
        wagenListe = wagenListe,
        wagenAnzahl = wagenListe.values.sum()
    )
}

fun getZugKuppelInfo(
    liste: List<Eisenbahn>,
    id: String,
    betreiber: String?
): StadtverkehrKuppelInfo {

    fun String.norm() = trim().lowercase()
    val idNorm = id.norm()

    val treffer = liste
        .filter { eintrag ->
            val wagenIds = eintrag.fahrzeugnummer
                .split(",")
                .map { it.norm() }

            wagenIds.contains(idNorm)
        }
        .filter { eintrag ->
            betreiber == null ||
                    eintrag.betreiber.norm() == betreiber.norm()
        }

    val andereWagen = treffer.flatMap { eintrag ->
        eintrag.fahrzeugnummer
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() && it.norm() != idNorm }
    }

    val wagenListe = andereWagen
        .groupingBy { it }
        .eachCount()

    return StadtverkehrKuppelInfo(
        wagenListe = wagenListe,
        wagenAnzahl = wagenListe.values.sum()
    )
}

fun getGueterzugKuppelInfo(
    liste: List<Gueterzuege>,
    id: String,
    betreiber: String?
): StadtverkehrKuppelInfo {

    fun String.norm() = trim().lowercase()
    val idNorm = id.norm()

    val treffer = liste
        .filter { eintrag ->
            val wagenIds = eintrag.fahrzeugnummer
                .split(",")
                .map { it.norm() }

            wagenIds.contains(idNorm)
        }
        .filter { eintrag ->
            betreiber == null ||
                    eintrag.betreiber.norm() == betreiber.norm()
        }

    val andereWagen = treffer.flatMap { eintrag ->
        eintrag.fahrzeugnummer
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() && it.norm() != idNorm }
    }

    val wagenListe = andereWagen
        .groupingBy { it }
        .eachCount()

    return StadtverkehrKuppelInfo(
        wagenListe = wagenListe,
        wagenAnzahl = wagenListe.values.sum()
    )
}

fun getArbeitszugKuppelInfo(
    liste: List<Arbeitszuege>,
    id: String,
    betreiber: String?
): StadtverkehrKuppelInfo {

    fun String.norm() = trim().lowercase()
    val idNorm = id.norm()

    val treffer = liste
        .filter { eintrag ->
            val wagenIds = eintrag.fahrzeugnummer
                .split(",")
                .map { it.norm() }

            wagenIds.contains(idNorm)
        }
        .filter { eintrag ->
            betreiber == null ||
                    eintrag.betreiber.norm() == betreiber.norm()
        }

    val andereWagen = treffer.flatMap { eintrag ->
        eintrag.fahrzeugnummer
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() && it.norm() != idNorm }
    }

    val wagenListe = andereWagen
        .groupingBy { it }
        .eachCount()

    return StadtverkehrKuppelInfo(
        wagenListe = wagenListe,
        wagenAnzahl = wagenListe.values.sum()
    )
}

data class KuppelInfo(
    val wagenListe: List<String>
)
