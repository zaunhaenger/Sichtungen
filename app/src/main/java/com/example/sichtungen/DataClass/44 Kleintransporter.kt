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

@Entity(tableName = "kleintransporter",
    indices = [
        Index(value = ["favorit"]),
        Index(value = ["mitgefahren"]),
        Index(value = ["autonom"]),
        Index(value = ["historisch"]),
        Index(value = ["militaer"]),
        Index(value = ["rechtslenker"]),
        Index(value = ["tags"]),
        Index(value = ["unfertig"]),
        Index(value = ["fremdeintrag"])
    ]
)

data class Kleintransporter(
    @PrimaryKey val id: Long,
    val gattung: String,
    val autonom: Boolean,
    val historisch: Boolean,
    val experimentell: Boolean,
    val militaer: Boolean,
    val hersteller: String,
    val modell: String,
    val rechtslenker: Boolean,
    val bauform: String,
    val einsatz: String,
    val blinklicht: Boolean,
    val landkfz: String,
    val fahrzeugnummer: String,
    val kfz: String,
    val vin: String,
    val eigenname: String,
    val kilometerstand: String,
    val ausruestung: String,
    val gespann: Boolean,
    val kennzeichnungen: String,
    val fracht: String,
    val gefahrgut: String,
    val lackierung: String,
    val betreiber: String,
    val von: String,
    val nach: String,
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
interface KleintransporterDao : IdDao {

    @Upsert
    suspend fun upsert(eintrag: Kleintransporter)

    @Upsert
    suspend fun upsertAll(items: List<Kleintransporter>)

    @Update
    suspend fun update(eintrag: Kleintransporter)

    @Delete
    suspend fun delete(eintrag: Kleintransporter)

    @Query("SELECT * FROM Kleintransporter ORDER BY datetime DESC")
    suspend fun getAll(): List<Kleintransporter>

    @Query("SELECT * FROM Kleintransporter WHERE id = :id")
    suspend fun getById(id: Long): Kleintransporter?

    @Query("SELECT * FROM kleintransporter ORDER BY id DESC LIMIT :limit OFFSET :offset")
    fun getPaged(limit: Int, offset: Int): List<Kleintransporter>
    @Query("SELECT CAST(id AS TEXT) FROM kleintransporter WHERE CAST(id AS TEXT) LIKE :prefix || '%'") //Das ist der Query für eigene ID-Nummern
    override suspend fun getIdsWithPrefix(prefix: String): List<String>

    @Query("SELECT COUNT(*) FROM kleintransporter")
    suspend fun count(): Int
}