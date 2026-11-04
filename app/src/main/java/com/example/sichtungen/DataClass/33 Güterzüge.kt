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

@Entity(tableName = "gueterzuege",
    indices = [
        Index(value = ["favorit"]),
        Index(value = ["autonom"]),
        Index(value = ["historisch"]),
        Index(value = ["tags"]),
        Index(value = ["unfertig"]),
        Index(value = ["fremdeintrag"]),
        Index(value = ["ohr"])    ]
)

data class Gueterzuege(
    @PrimaryKey val id: Long,
    val gattung: String,
    val autonom: Boolean,
    val historisch: Boolean,
    val traktion: Boolean,
    val hersteller: String,
    val modell: String,
    val experimentell: Boolean,
    val lokbespannt: Boolean,
    val militaer: Boolean,
    val wagenzahl: String,
    val fahrzeugnummer: String,
    val uic: String,
    val fahrzeughalter: String,
    val fahrzeugnummerintern: String,
    val eigenname: String,
    val fracht: String,
    val gefahrgut: String,
    val lackierung: String,
    val zugnummer: String,
    val liniennummer: String,
    val einsatz: String,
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
interface GueterzuegeDao : IdDao {

    @Upsert
    suspend fun upsert(eintrag: Gueterzuege)

    @Upsert
    suspend fun upsertAll(items: List<Gueterzuege>)

    @Update
    suspend fun update(gueterzuege: Gueterzuege)

    @Delete
    suspend fun delete(gueterzuege: Gueterzuege)

    @Query("SELECT * FROM Gueterzuege ORDER BY datetime DESC")
    suspend fun getAll(): List<Gueterzuege>

    @Query("SELECT * FROM Gueterzuege WHERE id = :id")
    suspend fun getById(id: Long): Gueterzuege?

    @Query("SELECT * FROM gueterzuege ORDER BY id DESC LIMIT :limit OFFSET :offset")
    suspend fun getPaged(limit: Int, offset: Int): List<Gueterzuege>

    @Query("SELECT CAST(id AS TEXT) FROM gueterzuege WHERE CAST(id AS TEXT) LIKE :prefix || '%'") //Das ist der Query für eigene ID-Nummern
    override suspend fun getIdsWithPrefix(prefix: String): List<String>

    @Query("SELECT COUNT(*) FROM gueterzuege")
    suspend fun count(): Int
}