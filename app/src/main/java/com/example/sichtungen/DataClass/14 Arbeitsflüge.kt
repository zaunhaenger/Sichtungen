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

@Entity(tableName = "luftarbeit",
    indices = [
        Index(value = ["favorit"]),
        Index(value = ["autonom"]),
        Index(value = ["historisch"]),
        Index(value = ["militaer"]),
        Index(value = ["tags"]),
        Index(value = ["unfertig"]),
        Index(value = ["fremdeintrag"]),
        Index(value = ["ohr"]),
    ]
)

data class Luftarbeit(
    @PrimaryKey val id: Long,
    val gattung: String,
    val autonom: Boolean,
    val historisch: Boolean,
    val experimentell: Boolean,
    val militaer: Boolean,
    val hersteller: String,
    val modell: String,
    val bauform: String,
    val iatacode: String,
    val kennzeichen: String,
    val fahrzeugnummer: String,
    val eigenname: String,
    val callsign: String,
    val lackierung: String,
    val tol: String,
    val betreiber: String,
    val flugnummer: String,
    val einsatz: String,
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
    val ohr: Boolean,
    val mitgefahren: Boolean,
    val favorit: Boolean,
    override val datetime: String
) : MitDatum

@Dao
interface LuftarbeitDao : IdDao {

    @Upsert
    suspend fun upsert(eintrag: Luftarbeit)

    @Upsert
    suspend fun upsertAll(items: List<Luftarbeit>)

    // Eintrag aktualisieren (muss bestehende ID haben!)
    @Update
    suspend fun update(luftarbeit: Luftarbeit)

    // Eintrag löschen
    @Delete
    suspend fun delete(luftarbeit: Luftarbeit)

    // Alle Einträge abrufen, neueste zuerst
    @Query("SELECT * FROM Luftarbeit ORDER BY datetime DESC")
    suspend fun getAll(): List<Luftarbeit>

    // Einzelnen Eintrag per ID abrufen
    @Query("SELECT * FROM Luftarbeit WHERE id = :id")
    suspend fun getById(id: Long): Luftarbeit?

    @Query("SELECT * FROM luftarbeit ORDER BY id DESC LIMIT :limit OFFSET :offset")
    fun getPaged(limit: Int, offset: Int): List<Luftarbeit>

    @Query("SELECT CAST(id AS TEXT) FROM luftarbeit WHERE CAST(id AS TEXT) LIKE :prefix || '%'") //Das ist der Query für eigene ID-Nummern
    override suspend fun getIdsWithPrefix(prefix: String): List<String>

    @Query("SELECT COUNT(*) FROM luftarbeit")
    suspend fun count(): Int
}