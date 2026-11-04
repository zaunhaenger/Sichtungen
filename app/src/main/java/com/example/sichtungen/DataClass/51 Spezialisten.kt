package com.example.sichtungen.DataClass

import androidx.room.Entity
import androidx.room.PrimaryKey

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Upsert
import androidx.room.Query
import androidx.room.*
import androidx.room.Index
import com.example.sichtungen.Datenbank.MitDatum
import com.example.sichtungen.IdDao

@Entity(
    tableName = "spezialisten",
    indices = [
        Index(value = ["favorit"]),
        Index(value = ["mitgefahren"]),
        Index(value = ["autonom"]),
        Index(value = ["militaer"]),
        Index(value = ["zweiwege"]),
        Index(value = ["historisch"]),
        Index(value = ["rechtslenker"]),
        Index(value = ["tags"]),
        Index(value = ["unfertig"]),
        Index(value = ["fremdeintrag"]),
        Index(value = ["ohr"])

    ]
)

data class Spezialisten(
    @PrimaryKey val id: Long,
    val gattung: String,
    val autonom: Boolean,
    val historisch: Boolean,
    val experimentell: Boolean,
    val blinklicht: Boolean,
    val militaer: Boolean,
    val zweiwege: Boolean,
    val hersteller: String,
    val modell: String,
    val rechtslenker: Boolean,
    val landkfz: String,
    val fahrzeugnummer: String,
    val kfz: String,
    val vin: String,
    val eigenname: String,
    val kilometerstand: String,
    val ausruestung: String,
    val gefahrgut: String,
    val lackierung: String,
    val einsatz: String,
    val betreiber: String,
    val dealer: String,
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
    val vermerk: String,
    val tags: String,
    val quelle: String,
    val exfahrzeugnummer: String,
    val exbetreiber: String,
    val unfertig: Boolean,
    val fremdeintrag: Boolean,
    val favorit: Boolean,
    val mitgefahren: Boolean,
    val ohr: Boolean,
    override val datetime: String
) : MitDatum

@Dao
interface SpezialistenDao : IdDao {

    @Upsert
    suspend fun upsert(eintrag: Spezialisten)

    @Upsert
    suspend fun upsertAll(items: List<Spezialisten>)

    @Update
    suspend fun update(eintrag: Spezialisten)

    @Delete
    suspend fun delete(eintrag: Spezialisten)

    @Query("SELECT * FROM Spezialisten ORDER BY datetime DESC")
    suspend fun getAll(): List<Spezialisten>

    @Query("SELECT * FROM Spezialisten WHERE id = :id")
    suspend fun getById(id: Long): Spezialisten?

    @Query("SELECT * FROM spezialisten ORDER BY id DESC LIMIT :limit OFFSET :offset")
    fun getPaged(limit: Int, offset: Int): List<Spezialisten>

    @Query("SELECT CAST(id AS TEXT) FROM spezialisten WHERE CAST(id AS TEXT) LIKE :prefix || '%'") //Das ist der Query für eigene ID-Nummern
    override suspend fun getIdsWithPrefix(prefix: String): List<String>

    @Query("SELECT COUNT(*) FROM spezialisten")
    suspend fun count(): Int
}