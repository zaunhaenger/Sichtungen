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

@Entity(tableName = "frachtschiffe",
    indices = [
        Index(value = ["favorit"]),
        Index(value = ["autonom"]),
        Index(value = ["historisch"]),
        Index(value = ["militaer"]),
        Index(value = ["tags"]),
        Index(value = ["unfertig"]),
        Index(value = ["fremdeintrag"])
    ]
)

data class Frachtschiffe(
    @PrimaryKey val id: Long,
    val gattung: String,
    val autonom: Boolean,
    val historisch: Boolean,
    val experimentell: Boolean,
    val militaer: Boolean,
    val hersteller: String,
    val klasse: String,
    val bauform: String,
    val masten: String,
    val eisklasse: String,
    val fahrzeugnummer: String,
    val mmsi: String,
    val callsign: String,
    val eigenname: String,
    val antrieb: String,
    val fracht: String,
    val lackierung: String,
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
    val einsatz: String,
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
interface FrachtschiffeDao : IdDao {

    @Upsert
    suspend fun upsert(eintrag: Frachtschiffe)

    @Upsert
    suspend fun upsertAll(items: List<Frachtschiffe>)

    @Update
    suspend fun update(schiff: Frachtschiffe)

    @Delete
    suspend fun delete(schiff: Frachtschiffe)

    @Query("SELECT * FROM Frachtschiffe ORDER BY datetime DESC")
    suspend fun getAll(): List<Frachtschiffe>

    @Query("SELECT * FROM Frachtschiffe WHERE id = :id")
    suspend fun getById(id: Long): Frachtschiffe?

    @Query("SELECT * FROM frachtschiffe ORDER BY id DESC LIMIT :limit OFFSET :offset")
    fun getPaged(limit: Int, offset: Int): List<Frachtschiffe>

    @Query("SELECT CAST(id AS TEXT) FROM frachtschiffe WHERE CAST(id AS TEXT) LIKE :prefix || '%'") //Das ist der Query für eigene ID-Nummern
    override suspend fun getIdsWithPrefix(prefix: String): List<String>

    @Query("SELECT COUNT(*) FROM frachtschiffe")
    suspend fun count(): Int
}