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

@Entity(tableName = "lkw",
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

data class Lkw(
    @PrimaryKey val id: Long,
    val gattung: String,
    val autonom: Boolean,
    val historisch: Boolean,
    val experimentell: Boolean,
    val militaer: Boolean,
    val hersteller: String,
    val modell: String,
    val rechtslenker: Boolean,
    val einsatz: String,
    val blinklicht: Boolean,
    val landkfz: String,
    val fahrzeugnummer: String,
    val kfz: String,
    val vin: String,
    val eigenname: String,
    val kilometerstand: String,
    val ausruestung: String,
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
interface LkwDao : IdDao {

    @Upsert
    suspend fun upsert(eintrag: Lkw)

    @Upsert
    suspend fun upsertAll(items: List<Lkw>)

    @Update
    suspend fun update(eintrag: Lkw)

    @Delete
    suspend fun delete(eintrag: Lkw)

    @Query("SELECT * FROM Lkw ORDER BY datetime DESC")
    suspend fun getAll(): List<Lkw>

    @Query("SELECT * FROM Lkw WHERE id = :id")
    suspend fun getById(id: Long): Lkw?

    @Query("SELECT * FROM lkw ORDER BY id DESC LIMIT :limit OFFSET :offset")
    fun getPaged(limit: Int, offset: Int): List<Lkw>
    @Query("SELECT CAST(id AS TEXT) FROM lkw WHERE CAST(id AS TEXT) LIKE :prefix || '%'") //Das ist der Query für eigene ID-Nummern
    override suspend fun getIdsWithPrefix(prefix: String): List<String>

    @Query("SELECT COUNT(*) FROM lkw")
    suspend fun count(): Int
}