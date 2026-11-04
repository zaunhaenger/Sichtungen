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

@Entity(tableName = "achterbahnen",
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

data class Achterbahnen(
    @PrimaryKey val id: Long,
    val gattung: String,
    val autonom: Boolean,
    val historisch: Boolean,
    val experimentell: Boolean,
    val indoor: Boolean,
    val hersteller: String,
    val modell: String,
    val fahrzeugnummer: String,
    val vin: String,
    val eigenname: String,
    val lackierung: String,
    val bauform: String,
    val antrieb: String,
    val betreiber: String,
    val einsatz: String,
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
    val exbetreiber: String,
    val unfertig: Boolean,
    val fremdeintrag: Boolean,
    val mitgefahren: Boolean,
    val sitzplatz: String,
    val ohr: Boolean,
    val favorit: Boolean,
    override val datetime: String
) : MitDatum

@Dao
interface AchterbahnenDao : IdDao {
    @Upsert
    suspend fun upsert(eintrag: Achterbahnen)

    @Upsert
    suspend fun upsertAll(items: List<Achterbahnen>)

    @Delete
    suspend fun delete(eintrag: Achterbahnen)

    @Query("SELECT * FROM Achterbahnen ORDER BY datetime DESC")
    suspend fun getAll(): List<Achterbahnen>

    @Query("SELECT * FROM Achterbahnen WHERE id = :id")
    suspend fun getById(id: Long): Achterbahnen?

    @Query("SELECT * FROM achterbahnen ORDER BY id DESC LIMIT :limit OFFSET :offset")
    fun getPaged(limit: Int, offset: Int): List<Achterbahnen>

    @Query("SELECT CAST(id AS TEXT) FROM achterbahnen WHERE CAST(id AS TEXT) LIKE :prefix || '%'") //Das ist der Query für eigene ID-Nummern
    override suspend fun getIdsWithPrefix(prefix: String): List<String>

    @Query("SELECT COUNT(*) FROM achterbahnen")
    suspend fun count(): Int
}
