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

@Entity(tableName = "blaulicht",
    indices = [
        Index(value = ["favorit"]),
        Index(value = ["mitgefahren"]),
        Index(value = ["autonom"]),
        Index(value = ["historisch"]),
        Index(value = ["rechtslenker"]),
        Index(value = ["tags"]),
        Index(value = ["unfertig"]),
        Index(value = ["fremdeintrag"])
    ]
)

data class Blaulicht(
    @PrimaryKey val id: Long,
    val gattung: String,
    val autonom: Boolean,
    val historisch: Boolean,
    val experimentell: Boolean,
    val militaer: Boolean,
    val zweiwege: Boolean,
    val blinklicht: Boolean,
    val hersteller: String,
    val modell: String,
    val rechtslenker: Boolean,
    val landkfz: String,
    val fahrzeugnummer: String,
    val kfz: String,
    val vin: String,
    val eigenname: String,
    val kilometerstand: String,
    val funkrufname: String,
    val fahrzeugkennung: String,
    val lackierung: String,
    val einsatz: String,
    val bundesland: String,
    val betreiber: String,
    val dienststelle: String,
    val von: String,
    val nach: String,
    val land: String,
    val ort: String,
    val position: String,
    val gleis: String,
    val status: String,
    val zustand: String,
    val bild: List<String> = emptyList(),
    val link: String,
    val tags: String,
    val quelle: String,
    val vermerk: String,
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
interface BlaulichtDao : IdDao {

    @Upsert
    suspend fun upsert(eintrag: Blaulicht)

    @Upsert
    suspend fun upsertAll(items: List<Blaulicht>)

    @Update
    suspend fun update(eintrag: Blaulicht)

    @Delete
    suspend fun delete(eintrag: Blaulicht)

    @Query("SELECT * FROM Blaulicht ORDER BY datetime DESC")
    suspend fun getAll(): List<Blaulicht>

    @Query("SELECT * FROM Blaulicht WHERE id = :id")
    suspend fun getById(id: Long): Blaulicht?

    @Query("SELECT * FROM blaulicht ORDER BY id DESC LIMIT :limit OFFSET :offset")
    fun getPaged(limit: Int, offset: Int): List<Blaulicht>

    @Query("SELECT CAST(id AS TEXT) FROM blaulicht WHERE CAST(id AS TEXT) LIKE :prefix || '%'") //Das ist der Query für eigene ID-Nummern
    override suspend fun getIdsWithPrefix(prefix: String): List<String>

    @Query("SELECT COUNT(*) FROM blaulicht")
    suspend fun count(): Int
}