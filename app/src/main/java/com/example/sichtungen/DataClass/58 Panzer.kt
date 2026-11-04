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

@Entity(tableName = "panzer",
    indices = [
        Index(value = ["favorit"]),
        Index(value = ["autonom"]),
        Index(value = ["historisch"]),
        Index(value = ["militaer"]),
        Index(value = ["fahrwerk"]),
        Index(value = ["tags"]),
        Index(value = ["unfertig"]),
        Index(value = ["fremdeintrag"])
    ]
)

data class Panzer(
    @PrimaryKey val id: Long,
    val gattung: String,
    val autonom: Boolean,
    val historisch: Boolean,
    val experimentell: Boolean,
    val militaer: Boolean,
    val fahrwerk: Boolean,
    val hersteller: String,
    val modell: String,
    val bauform: String,
    val landkfz: String,
    val kfz: String,
    val fahrzeugnummer: String,
    val funkrufname: String,
    val fahrzeugkennung: String,
    val eigenname: String,
    val lackierung: String,
    val einsatz: String,
    val betreiber: String,
    val dienststelle: String,
    val von: String,
    val nach: String,
    val land: String,
    val ort: String,
    val position: String,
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
interface PanzerDao : IdDao {

    @Upsert
    suspend fun upsert(eintrag: Panzer)

    @Upsert
    suspend fun upsertAll(items: List<Panzer>)

    @Update
    suspend fun update(eintrag: Panzer)

    @Delete
    suspend fun delete(eintrag: Panzer)

    @Query("SELECT * FROM Panzer ORDER BY datetime DESC")
    suspend fun getAll(): List<Panzer>

    @Query("SELECT * FROM Panzer WHERE id = :id")
    suspend fun getById(id: Long): Panzer?

    @Query("SELECT * FROM panzer ORDER BY id DESC LIMIT :limit OFFSET :offset")
    fun getPaged(limit: Int, offset: Int): List<Panzer>

    @Query("SELECT CAST(id AS TEXT) FROM panzer WHERE CAST(id AS TEXT) LIKE :prefix || '%'") //Das ist der Query für eigene ID-Nummern
    override suspend fun getIdsWithPrefix(prefix: String): List<String>

    @Query("SELECT COUNT(*) FROM panzer")
    suspend fun count(): Int
}