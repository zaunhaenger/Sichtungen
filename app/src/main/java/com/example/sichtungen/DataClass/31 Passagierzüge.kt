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

@Entity(tableName = "eisenbahn",
    indices = [
        Index(value = ["favorit"]),
        Index(value = ["mitgefahren"]),
        Index(value = ["autonom"]),
        Index(value = ["historisch"]),
        Index(value = ["lokbespannt"]),
        Index(value = ["tags"]),
        Index(value = ["unfertig"]),
        Index(value = ["fremdeintrag"]),
        Index(value = ["ohr"]),    ]
)

data class Eisenbahn(
    @PrimaryKey val id: Long,
    val gattung: String,
    val produkt: String,
    val autonom: Boolean,
    val historisch: Boolean,
    val hersteller: String,
    val modell: String,
    val experimentell: Boolean,
    val lokbespannt: Boolean,
    val wagenzahl: String,
    val doppeldecker: Boolean,
    val traktion: Boolean,
    val fahrzeugnummer: String,
    val uic: String,
    val fahrzeughalter: String,
    val eigenname: String,
    val lackierung: String,
    val zugnummer: String,
    val liniennummer: String,
    val zielanzeiger: String,
    val einsatz: String,
    val von: String,
    val nach: String,
    val betreiber: String,
    val verbund: String,
    val subunternehmer: String,
    val land: String,
    val ort: String,
    val position: String,
    val gleis: String,
    val stromsystem: String,
    val spurweite: String,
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
interface EisenbahnDao : IdDao {

    @Upsert
    suspend fun upsert(eintrag: Eisenbahn)

    @Upsert
    suspend fun upsertAll(items: List<Eisenbahn>)

    @Update
    suspend fun update(eisenbahn: Eisenbahn)

    @Delete
    suspend fun delete(eisenbahn: Eisenbahn)

    @Query("SELECT * FROM Eisenbahn ORDER BY datetime DESC")
    suspend fun getAll(): List<Eisenbahn>

    @Query("SELECT * FROM Eisenbahn WHERE id = :id")
    suspend fun getById(id: Long): Eisenbahn?

    @Query("SELECT * FROM eisenbahn ORDER BY id DESC LIMIT :limit OFFSET :offset")
    suspend fun getPaged(limit: Int, offset: Int): List<Eisenbahn>

    @Query("SELECT CAST(id AS TEXT) FROM eisenbahn WHERE CAST(id AS TEXT) LIKE :prefix || '%'") //Das ist der Query für eigene ID-Nummern
    override suspend fun getIdsWithPrefix(prefix: String): List<String>

    @Query("SELECT COUNT(*) FROM eisenbahn")
    suspend fun count(): Int
}