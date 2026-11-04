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

@Entity(tableName = "busse",
    indices = [
        Index(value = ["favorit"]),
        Index(value = ["mitgefahren"]),
        Index(value = ["autonom"]),
        Index(value = ["historisch"]),
        Index(value = ["rechtslenker"]),
        Index(value = ["gespann"]),
        Index(value = ["tags"]),
        Index(value = ["unfertig"]),
        Index(value = ["fremdeintrag"])
    ]
)

data class Busse(
    @PrimaryKey val id: Long,
    val gattung: String,
    val autonom: Boolean,
    val historisch: Boolean,
    val hersteller: String,
    val modell: String,
    val rechtslenker: Boolean,
    val experimentell: Boolean,
    val gelenk: Boolean,
    val doppeldecker: Boolean,
    val gespann: Boolean,
    val landkfz: String,
    val fahrzeugnummer: String,
    val eigenname: String,
    val kfz: String,
    val vin: String,
    val kilometerstand: String,
    val liniennummer: String,
    val zielanzeiger: String,
    val von: String,
    val nach: String,
    val kursnummer: String,
    val ausruestung: String,
    val lackierung: String,
    val einsatz: String,
    val fracht: String,
    var betreiber: String,
    val verbund: String,
    val subunternehmer: String,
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
    val sitzplatz: String,
    val ohr: Boolean,
    val favorit: Boolean,
    override val datetime: String
) : MitDatum

@Dao
interface BusseDao : IdDao {

    @Upsert
    suspend fun upsert(eintrag: Busse)

    @Upsert
    suspend fun upsertAll(items: List<Busse>)

    @Update
    suspend fun update(eintrag: Busse)

    @Delete
    suspend fun delete(eintrag: Busse)

    @Query("SELECT * FROM Busse ORDER BY datetime DESC")
    suspend fun getAll(): List<Busse>

    @Query("SELECT * FROM Busse WHERE id = :id")
    suspend fun getById(id: Long): Busse?

    @Query("SELECT * FROM busse ORDER BY id DESC LIMIT :limit OFFSET :offset")
    suspend fun getPaged(limit: Int, offset: Int): List<Busse>

    @Query("SELECT CAST(id AS TEXT) FROM busse WHERE CAST(id AS TEXT) LIKE :prefix || '%'") //Das ist der Query für eigene ID-Nummern
    override suspend fun getIdsWithPrefix(prefix: String): List<String>

    @Query("SELECT COUNT(*) FROM busse")
    suspend fun count(): Int
}