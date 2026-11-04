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

@Entity(tableName = "uboote",
    indices = [
        Index(value = ["favorit"]),
        Index(value = ["autonom"]),
        Index(value = ["historisch"]),
        Index(value = ["tags"]),
        Index(value = ["unfertig"]),
        Index(value = ["fremdeintrag"])
    ]
)

data class Uboote(
    @PrimaryKey val id: Long,
    val gattung: String,
    val autonom: Boolean,
    val historisch: Boolean,
    val experimentell: Boolean,
    val militaer: Boolean,
    val sichtbar: Boolean,
    val hersteller: String,
    val klasse: String,
    val bauform: String,
    val fahrzeugnummer: String,
    val mmsi: String,
    val callsign: String,
    val eigenname: String,
    val lackierung: String,
    val einsatz: String,
    val antrieb: String,
    val betreiber: String,
    val flagge: String,
    val heimathafen: String,
    val von: String,
    val nach: String,
    val gewaesserart: String,
    val gewaesser: String,
    val land: String,
    val ort: String,
    val position: String,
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
interface UbooteDao : IdDao {

    @Upsert
    suspend fun upsert(eintrag: Uboote)

    @Upsert
    suspend fun upsertAll(items: List<Uboote>)

    @Update
    suspend fun update(schiff: Uboote)

    @Delete
    suspend fun delete(schiff: Uboote)

    @Query("SELECT * FROM Uboote ORDER BY datetime DESC")
    suspend fun getAll(): List<Uboote>

    @Query("SELECT * FROM Uboote WHERE id = :id")
    suspend fun getById(id: Long): Uboote?

    @Query("SELECT * FROM uboote ORDER BY id DESC LIMIT :limit OFFSET :offset")
    fun getPaged(limit: Int, offset: Int): List<Uboote>

    @Query("SELECT CAST(id AS TEXT) FROM uboote WHERE CAST(id AS TEXT) LIKE :prefix || '%'") //Das ist der Query für eigene ID-Nummern
    override suspend fun getIdsWithPrefix(prefix: String): List<String>

    @Query("SELECT COUNT(*) FROM uboote")
    suspend fun count(): Int
}