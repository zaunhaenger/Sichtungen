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

@Entity(tableName = "stadtverkehr",
    indices = [
        Index(value = ["favorit"]),
        Index(value = ["mitgefahren"]),
        Index(value = ["autonom"]),
        Index(value = ["historisch"]),
        Index(value = ["tags"]),
        Index(value = ["unfertig"]),
        Index(value = ["gespann"]),
        Index(value = ["blinklicht"]),
        Index(value = ["fremdeintrag"]),
        Index(value = ["ohr"])
    ]
)

data class Stadtverkehr(
    @PrimaryKey val id: Long,
    val gattung: String,
    val autonom: Boolean,
    val historisch: Boolean,
    val traktion: Boolean,
    val fahrwerk: Boolean,
    val doppeldecker: Boolean,
    val gespann: Boolean,
    val blinklicht: Boolean,
    val hersteller: String,
    val modell: String,
    val experimentell: Boolean,
    val zweirichtung: Boolean,
    val fahrzeugnummern: String,
    val eigenname: String,
    val liniennummer: String,
    val zielanzeiger: String,
    val einsatz: String,
    val von: String,
    val nach: String,
    val fracht: String,
    val kursnummer: String,
    val lackierung: String,
    val betreiber: String,
    val verbund: String,
    val stromsystem: String,
    val spurweite: String,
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
    val mitgefahren: Boolean,
    val sitzplatz: String,
    val ohr: Boolean,
    val favorit: Boolean,
    override val datetime: String
) : MitDatum

@Dao
interface StadtverkehrDao : IdDao {

    @Upsert
    suspend fun upsert(eintrag: Stadtverkehr)

    @Upsert
    suspend fun upsertAll(items: List<Stadtverkehr>)

    @Update
    suspend fun update(eintrag: Stadtverkehr)

    @Delete
    suspend fun delete(eintrag: Stadtverkehr)

    @Query("SELECT * FROM Stadtverkehr ORDER BY datetime DESC")
    suspend fun getAll(): List<Stadtverkehr>

    @Query("SELECT * FROM Stadtverkehr WHERE id = :id")
    suspend fun getById(id: Long): Stadtverkehr?

    @Query("SELECT * FROM stadtverkehr ORDER BY id DESC LIMIT :limit OFFSET :offset")
    suspend fun getPaged(limit: Int, offset: Int): List<Stadtverkehr>

    @Query("SELECT CAST(id AS TEXT) FROM stadtverkehr WHERE CAST(id AS TEXT) LIKE :prefix || '%'") //Das ist der Query für eigene ID-Nummern
    override suspend fun getIdsWithPrefix(prefix: String): List<String>

    @Query("SELECT COUNT(*) FROM stadtverkehr")
    suspend fun count(): Int
}