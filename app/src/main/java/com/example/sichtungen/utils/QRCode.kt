package com.example.sichtungen.utils

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.sichtungen.DataClass.*
import com.google.gson.Gson
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import androidx.core.graphics.createBitmap
import androidx.core.graphics.set
import com.example.sichtungen.AppDatabase
import com.google.gson.JsonElement

object QrCodeHelper {

    private val gson = Gson()

    data class QrExport(
        val version: Int = 1,
        val kategorie: String,
        val daten: JsonElement
    )

    /**
     * Erstellt den JSON-String für einen einzelnen Datensatz.
     */
    fun createJson(item: Any): String {

        val export = when (item) {

            is Luftverkehr -> QrExport(
                kategorie = "Passagierflüge",
                daten = gson.toJsonTree(item)
            )

            is Luftcargo -> QrExport(
                kategorie = "Frachtflüge",
                daten = gson.toJsonTree(item)
            )

            is Luftarbeit -> QrExport(
                kategorie = "Arbeitsflüge",
                daten = gson.toJsonTree(item)
            )

            is Drehfluegler -> QrExport(
                kategorie = "Drehflügler",
                daten = gson.toJsonTree(item)
            )

            is Aerostaten -> QrExport(
                kategorie = "Aerostaten",
                daten = gson.toJsonTree(item)
            )

            is Schiffe -> QrExport(
                kategorie = "Passagierschiffe",
                daten = gson.toJsonTree(item)
            )

            is Frachtschiffe -> QrExport(
                kategorie = "Frachtschiffe",
                daten = gson.toJsonTree(item)
            )

            is Arbeitsschiffe -> QrExport(
                kategorie = "Arbeitsschiffe",
                daten = gson.toJsonTree(item)
            )

            is Traegerschiffe -> QrExport(
                kategorie = "Trägerschiffe",
                daten = gson.toJsonTree(item)
            )

            is Uboote -> QrExport(
                kategorie = "U-Boote",
                daten = gson.toJsonTree(item)
            )

            is Eisenbahn -> QrExport(
                kategorie = "Passagierzüge",
                daten = gson.toJsonTree(item)
            )

            is Gueterzuege -> QrExport(
                kategorie = "Güterzüge",
                daten = gson.toJsonTree(item)
            )

            is Arbeitszuege -> QrExport(
                kategorie = "Arbeitszüge",
                daten = gson.toJsonTree(item)
            )

            is Stadtverkehr -> QrExport(
                kategorie = "Städtischer SPNV",
                daten = gson.toJsonTree(item)
            )

            is Busse -> QrExport(
                kategorie = "Busse",
                daten = gson.toJsonTree(item)
            )

            is Kleintransporter -> QrExport(
                kategorie = "Kleintransporter",
                daten = gson.toJsonTree(item)
            )

            is Strasse -> QrExport(
                kategorie = "Autos",
                daten = gson.toJsonTree(item)
            )

            is Motorrad -> QrExport(
                kategorie = "Motorräder",
                daten = gson.toJsonTree(item)
            )

            is Bikes -> QrExport(
                kategorie = "Fahrräder",
                daten = gson.toJsonTree(item)
            )

            is Lkw -> QrExport(
                kategorie = "Lastkraftwagen",
                daten = gson.toJsonTree(item)
            )

            is Spezialisten -> QrExport(
                kategorie = "Spezialisten",
                daten = gson.toJsonTree(item)
            )

            is Blaulicht -> QrExport(
                kategorie = "Blaulicht",
                daten = gson.toJsonTree(item)
            )

            is Panzer -> QrExport(
                kategorie = "Panzer",
                daten = gson.toJsonTree(item)
            )

            is Weltraum -> QrExport(
                kategorie = "Raumfahrzeuge",
                daten = gson.toJsonTree(item)
            )

            is Achterbahnen -> QrExport(
                kategorie = "Achterbahnen",
                daten = gson.toJsonTree(item)
            )

            is Anderes -> QrExport(
                kategorie = "Anderes",
                daten = gson.toJsonTree(item)
            )

            else -> throw IllegalArgumentException("Unbekannter Typ: ${item::class.java.simpleName}")
        }

        return gson.toJson(export)
    }

    /**
     * Erzeugt aus einem JSON-String einen QR-Code.
     */
    fun generateQrBitmap(
        text: String,
        size: Int = 700
    ): ImageBitmap {

        val matrix = QRCodeWriter().encode(
            text,
            BarcodeFormat.QR_CODE,
            size,
            size
        )

        val bitmap = createBitmap(size, size, Bitmap.Config.RGB_565)

        for (x in 0 until size) {
            for (y in 0 until size) {

                bitmap[x, y] = if (matrix[x, y])
                    android.graphics.Color.BLACK
                else
                    android.graphics.Color.WHITE
            }
        }

        return bitmap.asImageBitmap()
    }
    suspend fun importJson(
        json: String,
        db: AppDatabase
    ) {

        val root = gson.fromJson(json, QrExport::class.java)

        when (root.kategorie) {

            "Passagierflüge" -> {
                db.luftverkehrDao().upsert(
                    gson.fromJson(root.daten, Luftverkehr::class.java)
                )
            }

            "Frachtflüge" -> {
                db.luftcargoDao().upsert(
                    gson.fromJson(root.daten, Luftcargo::class.java)
                )
            }

            "Arbeitsflüge" -> {
                db.luftarbeitDao().upsert(
                    gson.fromJson(root.daten, Luftarbeit::class.java)
                )
            }

            "Drehflügler" -> {
                db.drehflueglerDao().upsert(
                    gson.fromJson(root.daten, Drehfluegler::class.java)
                )
            }

            "Aerostaten" -> {
                db.aerostatenDao().upsert(
                    gson.fromJson(root.daten, Aerostaten::class.java)
                )
            }

            "Passagierschiffe" -> {
                db.schiffeDao().upsert(
                    gson.fromJson(root.daten, Schiffe::class.java)
                )
            }

            "Frachtschiffe" -> {
                db.frachtschiffeDao().upsert(
                    gson.fromJson(root.daten, Frachtschiffe::class.java)
                )
            }

            "Arbeitsschiffe" -> {
                db.arbeitsschiffeDao().upsert(
                    gson.fromJson(root.daten, Arbeitsschiffe::class.java)
                )
            }

            "Trägerschiffe" -> {
                db.traegerschiffeDao().upsert(
                    gson.fromJson(root.daten, Traegerschiffe::class.java)
                )
            }

            "U-Boote" -> {
                db.ubooteDao().upsert(
                    gson.fromJson(root.daten, Uboote::class.java)
                )
            }

            "Passagierzüge" -> {
                db.eisenbahnDao().upsert(
                    gson.fromJson(root.daten, Eisenbahn::class.java)
                )
            }

            "Güterzüge" -> {
                db.gueterzuegeDao().upsert(
                    gson.fromJson(root.daten, Gueterzuege::class.java)
                )
            }

            "Arbeitszüge" -> {
                db.arbeitszuegeDao().upsert(
                    gson.fromJson(root.daten, Arbeitszuege::class.java)
                )
            }

            "Städtischer SPNV" -> {
                db.stadtverkehrDao().upsert(
                    gson.fromJson(root.daten, Stadtverkehr::class.java)
                )
            }

            "Busse" -> {
                db.busseDao().upsert(
                    gson.fromJson(root.daten, Busse::class.java)
                )
            }

            "Kleintransporter" -> {
                db.kleintransporterDao().upsert(
                    gson.fromJson(root.daten, Kleintransporter::class.java)
                )
            }

            "Autos" -> {
                db.strasseDao().upsert(
                    gson.fromJson(root.daten, Strasse::class.java)
                )
            }

            "Motorräder" -> {
                db.motorradDao().upsert(
                    gson.fromJson(root.daten, Motorrad::class.java)
                )
            }

            "Fahrräder" -> {
                db.bikesDao().upsert(
                    gson.fromJson(root.daten, Bikes::class.java)
                )
            }

            "Lastkraftwagen" -> {
                db.lkwDao().upsert(
                    gson.fromJson(root.daten, Lkw::class.java)
                )
            }

            "Spezialisten" -> {
                db.spezialistenDao().upsert(
                    gson.fromJson(root.daten, Spezialisten::class.java)
                )
            }

            "Blaulicht" -> {
                db.blaulichtDao().upsert(
                    gson.fromJson(root.daten, Blaulicht::class.java)
                )
            }

            "Panzer" -> {
                db.panzerDao().upsert(
                    gson.fromJson(root.daten, Panzer::class.java)
                )
            }

            "Raumfahrzeuge" -> {
                db.weltraumDao().upsert(
                    gson.fromJson(root.daten, Weltraum::class.java)
                )
            }

            "Achterbahnen" -> {
                db.achterbahnenDao().upsert(
                    gson.fromJson(root.daten, Achterbahnen::class.java)
                )
            }

            "Anderes" -> {
                db.anderesDao().upsert(
                    gson.fromJson(root.daten, Anderes::class.java)
                )
            }

            else -> {
                throw IllegalArgumentException(
                    "Unbekannte Kategorie: ${root.kategorie}"
                )
            }
        }
    }
}