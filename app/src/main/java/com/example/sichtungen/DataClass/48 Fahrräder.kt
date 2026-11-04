package com.example.sichtungen.DataClass

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.example.sichtungen.Datenbank.MitDatum
import com.example.sichtungen.IdDao

@Entity(tableName = "bikes",
    indices = [
        Index(value = ["favorit"]),
        Index(value = ["mitgefahren"]),
        Index(value = ["autonom"]),
        Index(value = ["historisch"]),
        Index(value = ["tags"]),
        Index(value = ["unfertig"]),
        Index(value = ["fremdeintrag"])
    ]
)

data class Bikes(
    @PrimaryKey val id: Long,
    val gattung: String,
    val autonom: Boolean,
    val historisch: Boolean,
    val experimentell: Boolean,
    val motor: Boolean,
    val schaltung: String,
    val hersteller: String,
    val modell: String,
    val bauform: String,
    val tandem: Boolean,
    val ausruestung: String,
    val fahrzeugnummer: String,
    val eigenname: String,
    val seriennummer: String,
    val lackierung: String,
    val betreiber: String,
    val dealer: String,
    val fracht: String,
    val einsatz: String,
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
    val mitgefahren: Boolean,
    val ohr: Boolean,
    val favorit: Boolean,
    override val datetime: String
) : MitDatum

@Dao
interface BikesDao : IdDao {

    @Upsert
    suspend fun upsert(eintrag: Bikes)

    @Upsert
    suspend fun upsertAll(items: List<Bikes>)

    // Eintrag aktualisieren (muss bestehende ID haben!)
    @Update
    suspend fun update(bikes: Bikes)

    // Eintrag löschen
    @Delete
    suspend fun delete(bikes: Bikes)

    // Alle Einträge abrufen, neueste zuerst
    @Query("SELECT * FROM Bikes ORDER BY datetime DESC")
    suspend fun getAll(): List<Bikes>

    // Einzelnen Eintrag per ID abrufen
    @Query("SELECT * FROM Bikes WHERE id = :id")
    suspend fun getById(id: Long): Bikes?

    @Query("SELECT * FROM bikes ORDER BY id DESC LIMIT :limit OFFSET :offset")
    fun getPaged(limit: Int, offset: Int): List<Bikes>

    @Query("SELECT CAST(id AS TEXT) FROM bikes WHERE CAST(id AS TEXT) LIKE :prefix || '%'") //Das ist der Query für eigene ID-Nummern
    override suspend fun getIdsWithPrefix(prefix: String): List<String>

    @Query("SELECT COUNT(*) FROM bikes")
    suspend fun count(): Int
}