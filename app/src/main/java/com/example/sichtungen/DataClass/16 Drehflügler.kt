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

@Entity(tableName = "drehfluegler",
    indices = [
        Index(value = ["favorit"]),
        Index(value = ["mitgefahren"]),
        Index(value = ["autonom"]),
        Index(value = ["militaer"]),
        Index(value = ["historisch"]),
        Index(value = ["tags"]),
        Index(value = ["unfertig"]),
        Index(value = ["fremdeintrag"])
    ]
)

data class Drehfluegler(
    @PrimaryKey val id: Long,
    val gattung: String,
    val autonom: Boolean,
    val historisch: Boolean,
    val experimentell: Boolean,
    val militaer: Boolean,
    val hersteller: String,
    val modell: String,
    val iatacode: String,
    val kennzeichen: String,
    val fahrzeugnummer: String,
    val eigenname: String,
    val bauform: String,
    val callsign: String,
    val lackierung: String,
    val einsatz: String,
    val betreiber: String,
    val flugnummer: String,
    val von: String,
    val iatavon: String,
    val nach: String,
    val iatanach: String,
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
interface DrehflueglerDao : IdDao {

    @Upsert
    suspend fun upsert(eintrag: Drehfluegler)

    @Upsert
    suspend fun upsertAll(items: List<Drehfluegler>)

    @Update
    suspend fun update(eintrag: Drehfluegler)

    @Delete
    suspend fun delete(eintrag: Drehfluegler)

    @Query("SELECT * FROM Drehfluegler ORDER BY datetime DESC")
    suspend fun getAll(): List<Drehfluegler>

    @Query("SELECT * FROM Drehfluegler WHERE id = :id")
    suspend fun getById(id: Long): Drehfluegler?

    @Query("SELECT * FROM drehfluegler ORDER BY id DESC LIMIT :limit OFFSET :offset")
    fun getPaged(limit: Int, offset: Int): List<Drehfluegler>

    @Query("SELECT CAST(id AS TEXT) FROM drehfluegler WHERE CAST(id AS TEXT) LIKE :prefix || '%'") //Das ist der Query für eigene ID-Nummern
    override suspend fun getIdsWithPrefix(prefix: String): List<String>

    @Query("SELECT COUNT(*) FROM drehfluegler")
    suspend fun count(): Int
}