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

@Entity(tableName = "arbeitszuege",
    indices = [
        Index(value = ["favorit"]),
        Index(value = ["autonom"]),
        Index(value = ["historisch"]),
        Index(value = ["lokbespannt"]),
        Index(value = ["militaer"]),
        Index(value = ["traktion"]),
        Index(value = ["tags"]),
        Index(value = ["unfertig"]),
        Index(value = ["fremdeintrag"]),
        Index(value = ["ohr"])
    ]
)

data class Arbeitszuege(
    @PrimaryKey val id: Long,
    val gattung: String,
    val autonom: Boolean,
    val historisch: Boolean,
    val traktion: Boolean,
    val militaer: Boolean,
    val hersteller: String,
    val modell: String,
    val experimentell: Boolean,
    val lokbespannt: Boolean,
    val wagenzahl: String,
    val fahrzeugnummer: String,
    val uic: String,
    val fahrzeughalter: String,
    val fahrzeugnummerintern: String,
    val eigenname: String,
    val lackierung: String,
    val einsatz: String,
    val blinklicht: Boolean,
    val von: String,
    val nach: String,
    val betreiber: String,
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
    val ohr: Boolean,
    val favorit: Boolean,
    override val datetime: String
) : MitDatum

@Dao
interface ArbeitszuegeDao : IdDao {

    @Upsert
    suspend fun upsert(eintrag: Arbeitszuege)

    @Upsert
    suspend fun upsertAll(items: List<Arbeitszuege>)

    @Update
    suspend fun update(arbeitszuege: Arbeitszuege)

    @Delete
    suspend fun delete(arbeitszuege: Arbeitszuege)

    @Query("SELECT * FROM Arbeitszuege ORDER BY datetime DESC")
    suspend fun getAll(): List<Arbeitszuege>

    @Query("SELECT * FROM Arbeitszuege WHERE id = :id")
    suspend fun getById(id: Long): Arbeitszuege?

    @Query("SELECT * FROM arbeitszuege ORDER BY id DESC LIMIT :limit OFFSET :offset")
    suspend fun getPaged(limit: Int, offset: Int): List<Arbeitszuege>

    @Query("SELECT CAST(id AS TEXT) FROM arbeitszuege WHERE CAST(id AS TEXT) LIKE :prefix || '%'") //Das ist der Query für eigene ID-Nummern
    override suspend fun getIdsWithPrefix(prefix: String): List<String>

    @Query("SELECT COUNT(*) FROM arbeitszuege")
    suspend fun count(): Int
}