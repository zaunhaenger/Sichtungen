package com.example.sichtungen.utils

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.sichtungen.*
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
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStreamReader
import java.io.OutputStreamWriter

object DatabaseBackupHelper {

    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    // =========================
    // Export
    // =========================
    suspend fun exportToUri(
        context: Context,
        uri: Uri,
        onDone: (Boolean, String?) -> Unit
    ) {
        try {
            val db = DatabaseProvider.getInstance(context)

            val exportData = mapOf( //Achtung: Zwei weitere Listen unter "Einstellungen"
                "Passagierflüge" to db.luftverkehrDao().getAll(),
                "Frachtflüge" to db.luftcargoDao().getAll(),
                "Arbeitsflüge" to db.luftarbeitDao().getAll(),
                "Drehflügler" to db.drehflueglerDao().getAll(),
                "Aerostaten" to db.aerostatenDao().getAll(),
                "Passagierschiffe" to db.schiffeDao().getAll(),
                "Frachtschiffe" to db.frachtschiffeDao().getAll(),
                "Arbeitsschiffe" to db.arbeitsschiffeDao().getAll(),
                "Trägerschiffe" to db.traegerschiffeDao().getAll(),
                "U-Boote" to db.ubooteDao().getAll(),
                "Passagierzüge" to db.eisenbahnDao().getAll(),
                "Güterzüge" to db.gueterzuegeDao().getAll(),
                "Arbeitszüge" to db.arbeitszuegeDao().getAll(),
                "Städtischer SPNV" to db.stadtverkehrDao().getAll(),
                "Busse" to db.busseDao().getAll(),
                "Kleintransporter" to db.kleintransporterDao().getAll(),
                "Autos" to db.strasseDao().getAll(),
                "Motorräder" to db.motorradDao().getAll(),
                "Fahrräder" to db.bikesDao().getAll(),
                "Lastkraftwagen" to db.lkwDao().getAll(),
                "Spezialisten" to db.spezialistenDao().getAll(),
                "Blaulicht" to db.blaulichtDao().getAll(),
                "Panzer" to db.panzerDao().getAll(),
                "Raumfahrzeuge" to db.weltraumDao().getAll(),
                "Achterbahnen" to db.achterbahnenDao().getAll(),
                "Anderes" to db.anderesDao().getAll()
            )

            val jsonString = gson.toJson(exportData)

            context.contentResolver.openOutputStream(uri, "w")?.use { outputStream ->
                OutputStreamWriter(outputStream).use { writer ->
                    writer.write(jsonString)
                    writer.flush()
                }
            } ?: throw Exception("Fehler beim Zugriff auf den Ausgabestream")

            onDone(true, null)
        } catch (e: Exception) {
            Log.e("DatabaseBackupHelper", "Fehler beim Export", e)
            onDone(false, e.localizedMessage ?: "Unbekannter Fehler beim Export")
        }
    }

    // =========================
    // Import Result
    // =========================
    sealed class ImportResult {
        object NothingImported : ImportResult()
        object PartialImport : ImportResult()
        object FullImport : ImportResult()
        data class Error(val message: String) : ImportResult()
    }

    // =========================
    // Import
    // =========================
    suspend fun importFromUri(
        context: Context,
        uri: Uri,
        importMode: ImportMode,
        onDone: (ImportResult) -> Unit
    ) {
        withContext(Dispatchers.IO) {
            try {
                val db = DatabaseProvider.getInstance(context)

                val json = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    InputStreamReader(inputStream).use { it.readText() }
                } ?: throw Exception("Fehler beim Zugriff auf den Eingabestream")

                @Suppress("UNCHECKED_CAST")
                val parsed = gson.fromJson(json, Map::class.java) as Map<String, Any>

                if (importMode == ImportMode.REPLACE) {
                    db.clearAllTables()
                }

                var kategorienMitDaten = 0
                var erfolgreichImportiert = 0

                suspend fun <T> handleImport(
                    key: String,
                    clazz: Class<Array<T>>,
                    upsert: suspend (List<T>) -> Unit
                ) {
                    parsed[key]?.let {
                        val list = gson.fromJson(gson.toJson(it), clazz).toList()

                        if (list.isNotEmpty()) {
                            kategorienMitDaten++
                            upsert(list)
                            erfolgreichImportiert++
                        }
                    }
                }

                handleImport("Passagierflüge", Array<Luftverkehr>::class.java) { db.luftverkehrDao().upsertAll(it) }
                handleImport("Frachtflüge", Array<Luftcargo>::class.java) { db.luftcargoDao().upsertAll(it) }
                handleImport("Arbeitsflüge", Array<Luftarbeit>::class.java) { db.luftarbeitDao().upsertAll(it) }
                handleImport("Drehflügler", Array<Drehfluegler>::class.java) { db.drehflueglerDao().upsertAll(it) }
                handleImport("Aerostaten", Array<Aerostaten>::class.java) { db.aerostatenDao().upsertAll(it) }
                handleImport("Passagierschiffe", Array<Schiffe>::class.java) { db.schiffeDao().upsertAll(it) }
                handleImport("Frachtschiffe", Array<Frachtschiffe>::class.java) { db.frachtschiffeDao().upsertAll(it) }
                handleImport("Arbeitsschiffe", Array<Arbeitsschiffe>::class.java) { db.arbeitsschiffeDao().upsertAll(it) }
                handleImport("Trägerschiffe", Array<Traegerschiffe>::class.java) { db.traegerschiffeDao().upsertAll(it) }
                handleImport("U-Boote", Array<Uboote>::class.java) { db.ubooteDao().upsertAll(it) }
                handleImport("Passagierzüge", Array<Eisenbahn>::class.java) { db.eisenbahnDao().upsertAll(it) }
                handleImport("Güterzüge", Array<Gueterzuege>::class.java) { db.gueterzuegeDao().upsertAll(it) }
                handleImport("Arbeitszüge", Array<Arbeitszuege>::class.java) { db.arbeitszuegeDao().upsertAll(it) }
                handleImport("Städtischer SPNV", Array<Stadtverkehr>::class.java) { db.stadtverkehrDao().upsertAll(it) }
                handleImport("Busse", Array<Busse>::class.java) { db.busseDao().upsertAll(it) }
                handleImport("Kleintransporter", Array<Kleintransporter>::class.java) { db.kleintransporterDao().upsertAll(it) }
                handleImport("Autos", Array<Strasse>::class.java) { db.strasseDao().upsertAll(it) }
                handleImport("Motorräder", Array<Motorrad>::class.java) { db.motorradDao().upsertAll(it) }
                handleImport("Fahrräder", Array<Bikes>::class.java) { db.bikesDao().upsertAll(it) }
                handleImport("Lastkraftwagen", Array<Lkw>::class.java) { db.lkwDao().upsertAll(it) }
                handleImport("Spezialisten", Array<Spezialisten>::class.java) { db.spezialistenDao().upsertAll(it) }
                handleImport("Blaulicht", Array<Blaulicht>::class.java) { db.blaulichtDao().upsertAll(it) }
                handleImport("Panzer", Array<Panzer>::class.java) { db.panzerDao().upsertAll(it) }
                handleImport("Raumfahrzeuge", Array<Weltraum>::class.java) { db.weltraumDao().upsertAll(it) }
                handleImport("Achterbahnen", Array<Achterbahnen>::class.java) { db.achterbahnenDao().upsertAll(it) }
                handleImport("Anderes", Array<Anderes>::class.java) { db.anderesDao().upsertAll(it) }

                val result = when {
                    erfolgreichImportiert == 0 -> ImportResult.NothingImported
                    erfolgreichImportiert < kategorienMitDaten -> ImportResult.PartialImport
                    else -> ImportResult.FullImport
                }

                withContext(Dispatchers.Main) {
                    onDone(result)
                }

            } catch (e: Exception) {
                Log.e("DatabaseBackupHelper", "Fehler beim Import", e)
                withContext(Dispatchers.Main) {
                    onDone(
                        ImportResult.Error(
                            e.localizedMessage ?: "Unbekannter Fehler beim Import"
                        )
                    )
                }
            }
        }
    }
}