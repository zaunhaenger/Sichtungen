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

@Entity(tableName = "motorrad",
    indices = [
        Index(value = ["autonom"]),
        Index(value = ["historisch"]),
        Index(value = ["militaer"]),
        Index(value = ["mitgefahren"]),
        Index(value = ["favorit"]),
        Index(value = ["tags"]),
        Index(value = ["unfertig"]),
        Index(value = ["fremdeintrag"]),
        Index(value = ["ohr"])    ]
)

data class Motorrad(
    @PrimaryKey val id: Long,
    val gattung: String,
    val autonom: Boolean,
    val historisch: Boolean,
    val militaer: Boolean,
    val hersteller: String,
    val modell: String,
    val experimentell: Boolean,
    val bauform: String,
    val ausruestung: String,
    val hubraum: String,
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
interface MotorradDao : IdDao {

    @Upsert
    suspend fun upsert(eintrag: Motorrad)

    @Upsert
    suspend fun upsertAll(items: List<Motorrad>)

    @Update
    suspend fun update(eintrag: Motorrad)

    @Delete
    suspend fun delete(eintrag: Motorrad)

    @Query("SELECT * FROM Motorrad ORDER BY datetime DESC")
    suspend fun getAll(): List<Motorrad>

    @Query("SELECT * FROM Motorrad WHERE id = :id")
    suspend fun getById(id: Long): Motorrad?

    @Query("SELECT * FROM motorrad ORDER BY id DESC LIMIT :limit OFFSET :offset")
    suspend fun getPaged(limit: Int, offset: Int): List<Motorrad>

    @Query("SELECT CAST(id AS TEXT) FROM motorrad WHERE CAST(id AS TEXT) LIKE :prefix || '%'") //Das ist der Query für eigene ID-Nummern
    override suspend fun getIdsWithPrefix(prefix: String): List<String>

    @Query("SELECT COUNT(*) FROM motorrad")
    suspend fun count(): Int
}