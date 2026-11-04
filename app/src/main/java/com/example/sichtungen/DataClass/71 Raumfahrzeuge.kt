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

@Entity(tableName = "weltraum",
    indices = [
        Index(value = ["favorit"]),
        Index(value = ["autonom"]),
        Index(value = ["historisch"]),
        Index(value = ["militaer"]),
        Index(value = ["wiederverwendbar"]),
        Index(value = ["tags"]),
        Index(value = ["unfertig"]),
        Index(value = ["fremdeintrag"])
    ]
)

data class Weltraum(
    @PrimaryKey val id: Long,
    val gattung: String,
    val autonom: Boolean,
    val historisch: Boolean,
    val experimentell: Boolean,
    val militaer: Boolean,
    val wiederverwendbar: Boolean,
    val hersteller: String,
    val modell: String,
    val fahrzeugnummer: String,
    val eigenname: String,
    val bauform: String,
    val lackierung: String,
    val antrieb: String,
    val tol: String, //Take of and Landing
    val betreiber: String,
    val einsatz: String,
    val flugnummer: String,
    val besatzung: String,
    val nutzlast: String,
    val von: String,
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
interface WeltraumDao : IdDao {

    @Upsert
    suspend fun upsert(eintrag: Weltraum)

    @Upsert
    suspend fun upsertAll(items: List<Weltraum>)

    // Eintrag aktualisieren (muss bestehende ID haben!)
    @Update
    suspend fun update(eintrag: Weltraum)

    // Eintrag löschen
    @Delete
    suspend fun delete(eintrag: Weltraum)

    // Alle Einträge abrufen, neueste zuerst
    @Query("SELECT * FROM Weltraum ORDER BY datetime DESC")
    suspend fun getAll(): List<Weltraum>

    // Einzelnen Eintrag per ID abrufen
    @Query("SELECT * FROM Weltraum WHERE id = :id")
    suspend fun getById(id: Long): Weltraum?

    @Query("SELECT * FROM weltraum ORDER BY id DESC LIMIT :limit OFFSET :offset")
    fun getPaged(limit: Int, offset: Int): List<Weltraum>

    @Query("SELECT CAST(id AS TEXT) FROM weltraum WHERE CAST(id AS TEXT) LIKE :prefix || '%'") //Das ist der Query für eigene ID-Nummern
    override suspend fun getIdsWithPrefix(prefix: String): List<String>

    @Query("SELECT COUNT(*) FROM weltraum")
    suspend fun count(): Int
}