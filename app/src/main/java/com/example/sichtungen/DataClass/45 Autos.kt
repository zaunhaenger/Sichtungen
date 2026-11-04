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

@Entity(
    tableName = "strasse",
    indices = [
        Index(value = ["favorit"]),
        Index(value = ["mitgefahren"]),
        Index(value = ["autonom"]),
        Index(value = ["historisch"]),
        Index(value = ["militaer"]),
        Index(value = ["rechtslenker"]),
        Index(value = ["blinklicht"]),
        Index(value = ["gespann"]),
        Index(value = ["tags"]),
        Index(value = ["unfertig"]),
        Index(value = ["fremdeintrag"]),
        Index(value = ["ohr"])    ]
)

data class Strasse(
    @PrimaryKey val id: Long,
    val gattung: String,
    val autonom: Boolean,
    val historisch: Boolean,
    val militaer: Boolean,
    val blinklicht: Boolean,
    val hersteller: String,
    val modell: String,
    val rechtslenker: Boolean,
    val experimentell: Boolean,
    val bauform: String,
    val landkfz: String,
    val fahrzeugnummer: String,
    val kfz: String,
    val vin: String,
    val eigenname: String,
    val kilometerstand: String,
    val einsatz: String,
    val von: String,
    val nach: String,
    val lackierung: String,
    val ausruestung: String,
    val gespann: Boolean,
    var betreiber: String,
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
interface StrasseDao : IdDao {

    @Upsert
    suspend fun upsert(eintrag: Strasse)

    @Upsert
    suspend fun upsertAll(items: List<Strasse>)

    @Update
    suspend fun update(eintrag: Strasse)

    @Delete
    suspend fun delete(eintrag: Strasse)

    @Query("SELECT * FROM Strasse ORDER BY datetime DESC")
    suspend fun getAll(): List<Strasse>

    @Query("SELECT * FROM Strasse WHERE id = :id")
    suspend fun getById(id: Long): Strasse?

    @Query("SELECT * FROM strasse ORDER BY id DESC LIMIT :limit OFFSET :offset")
    fun getPaged(limit: Int, offset: Int): List<Strasse>

    @Query("SELECT CAST(id AS TEXT) FROM strasse WHERE CAST(id AS TEXT) LIKE :prefix || '%'") //Das ist der Query für eigene ID-Nummern
    override suspend fun getIdsWithPrefix(prefix: String): List<String>

    @Query("SELECT COUNT(*) FROM strasse")
    suspend fun count(): Int
}