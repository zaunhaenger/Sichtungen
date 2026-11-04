package com.example.sichtungen.DataClass

import androidx.room.Entity
import androidx.room.PrimaryKey

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Upsert
import androidx.room.Query
import androidx.room.*
import com.example.sichtungen.Datenbank.MitDatum
import com.example.sichtungen.IdDao

@Entity(tableName = "aerostaten",
    indices = [
        Index(value = ["favorit"]),
        Index(value = ["mitgefahren"]),
        Index(value = ["autonom"]),
        Index(value = ["historisch"]),
        Index(value = ["militaer"]),
        Index(value = ["tags"]),
        Index(value = ["unfertig"]),
        Index(value = ["fremdeintrag"]),
        Index(value = ["ohr"]),
    ]
)

data class Aerostaten(
    @PrimaryKey val id: Long,
    val gattung: String,
    val autonom: Boolean,
    val historisch: Boolean,
    val militaer: Boolean,
    val hersteller: String,
    val modell: String,
    val bauform: String,
    val experimentell: Boolean,
    val iatacode: String,
    val kennzeichen: String,
    val fahrzeugnummer: String,
    val eigenname: String,
    val callsign: String,
    val einsatz: String,
    val fracht: String,
    val lackierung: String,
    val betreiber: String,
    val flugnummer: String,
    val iatavon: String,
    val von: String,
    val iatanach: String,
    val nach: String,
    val land: String,
    val ort: String,
    var position: String,
    val status: String,
    val zustand: String,
    val bild: List<String> = emptyList(),
    val link: String,
    val vermerk: String,
    val tags: String,
    val quelle: String,
    val exfahrzeugnummer: String,
    val exbetreiber: String,
    val unfertig: Boolean,
    val fremdeintrag: Boolean,
    val mitgefahren: Boolean,
    val ohr: Boolean,
    val favorit: Boolean,
    override val datetime: String
) : MitDatum

@Dao
interface AerostatenDao : IdDao {

    @Upsert
    suspend fun upsert(eintrag: Aerostaten)

    @Upsert
    suspend fun upsertAll(items: List<Aerostaten>)

    // Eintrag aktualisieren (muss bestehende ID haben!)
    @Update
    suspend fun update(aerostaten: Aerostaten)

    // Eintrag löschen
    @Delete
    suspend fun delete(aerostaten: Aerostaten)

    // Alle Einträge abrufen, neueste zuerst
    @Query("SELECT * FROM Aerostaten ORDER BY datetime DESC")
    suspend fun getAll(): List<Aerostaten>

    // Einzelnen Eintrag per ID abrufen
    @Query("SELECT * FROM Aerostaten WHERE id = :id")
    suspend fun getById(id: Long): Aerostaten?

    @Query("SELECT * FROM aerostaten ORDER BY id DESC LIMIT :limit OFFSET :offset")
    fun getPaged(limit: Int, offset: Int): List<Aerostaten>

    @Query("SELECT CAST(id AS TEXT) FROM aerostaten WHERE CAST(id AS TEXT) LIKE :prefix || '%'") //Das ist der Query für eigene ID-Nummern
    override suspend fun getIdsWithPrefix(prefix: String): List<String>

    @Query("SELECT COUNT(*) FROM aerostaten")
    suspend fun count(): Int
}