package com.example.sichtungen

import android.content.Context
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.sichtungen.DataClass.Achterbahnen
import com.example.sichtungen.DataClass.AchterbahnenDao
import com.example.sichtungen.DataClass.Aerostaten
import com.example.sichtungen.DataClass.AerostatenDao
import com.example.sichtungen.DataClass.Anderes
import com.example.sichtungen.DataClass.AnderesDao
import com.example.sichtungen.DataClass.Arbeitsschiffe
import com.example.sichtungen.DataClass.ArbeitsschiffeDao
import com.example.sichtungen.DataClass.Arbeitszuege
import com.example.sichtungen.DataClass.ArbeitszuegeDao
import com.example.sichtungen.DataClass.Bikes
import com.example.sichtungen.DataClass.BikesDao
import com.example.sichtungen.DataClass.Blaulicht
import com.example.sichtungen.DataClass.BlaulichtDao
import com.example.sichtungen.DataClass.Busse
import com.example.sichtungen.DataClass.BusseDao
import com.example.sichtungen.DataClass.Drehfluegler
import com.example.sichtungen.DataClass.DrehflueglerDao
import com.example.sichtungen.DataClass.Eisenbahn
import com.example.sichtungen.DataClass.EisenbahnDao
import com.example.sichtungen.DataClass.Frachtschiffe
import com.example.sichtungen.DataClass.FrachtschiffeDao
import com.example.sichtungen.DataClass.Gueterzuege
import com.example.sichtungen.DataClass.GueterzuegeDao
import com.example.sichtungen.DataClass.Kleintransporter
import com.example.sichtungen.DataClass.KleintransporterDao
import com.example.sichtungen.DataClass.Lkw
import com.example.sichtungen.DataClass.LkwDao
import com.example.sichtungen.DataClass.Luftarbeit
import com.example.sichtungen.DataClass.LuftarbeitDao
import com.example.sichtungen.DataClass.Luftcargo
import com.example.sichtungen.DataClass.LuftcargoDao
import com.example.sichtungen.DataClass.Luftverkehr
import com.example.sichtungen.DataClass.LuftverkehrDao
import com.example.sichtungen.DataClass.Motorrad
import com.example.sichtungen.DataClass.MotorradDao
import com.example.sichtungen.DataClass.Panzer
import com.example.sichtungen.DataClass.PanzerDao
import com.example.sichtungen.DataClass.Schiffe
import com.example.sichtungen.DataClass.SchiffeDao
import com.example.sichtungen.DataClass.Spezialisten
import com.example.sichtungen.DataClass.SpezialistenDao
import com.example.sichtungen.DataClass.Stadtverkehr
import com.example.sichtungen.DataClass.StadtverkehrDao
import com.example.sichtungen.DataClass.Strasse
import com.example.sichtungen.DataClass.StrasseDao
import com.example.sichtungen.DataClass.Traegerschiffe
import com.example.sichtungen.DataClass.TraegerschiffeDao
import com.example.sichtungen.DataClass.Uboote
import com.example.sichtungen.DataClass.UbooteDao
import com.example.sichtungen.DataClass.Weltraum
import com.example.sichtungen.DataClass.WeltraumDao
import com.example.sichtungen.utils.DatabaseProvider

@Database(
    entities = [
        Luftverkehr::class,
        Luftcargo::class,
        Luftarbeit::class,
        Drehfluegler::class,
        Aerostaten::class,
        Eisenbahn::class,
        Gueterzuege::class,
        Arbeitszuege::class,
        Schiffe::class,
        Frachtschiffe::class,
        Arbeitsschiffe::class,
        Traegerschiffe::class,
        Uboote::class,
        Stadtverkehr::class,
        Busse::class,
        Kleintransporter::class,
        Strasse::class,
        Motorrad::class,
        Bikes::class,
        Lkw::class,
        Spezialisten::class,
        Blaulicht::class,
        Panzer::class,
        Weltraum::class,
        Achterbahnen::class,
        Anderes::class,
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun luftverkehrDao(): LuftverkehrDao
    abstract fun luftcargoDao(): LuftcargoDao
    abstract fun luftarbeitDao(): LuftarbeitDao
    abstract fun drehflueglerDao(): DrehflueglerDao
    abstract fun aerostatenDao(): AerostatenDao
    abstract fun eisenbahnDao(): EisenbahnDao
    abstract fun gueterzuegeDao(): GueterzuegeDao
    abstract fun arbeitszuegeDao(): ArbeitszuegeDao
    abstract fun schiffeDao(): SchiffeDao
    abstract fun frachtschiffeDao(): FrachtschiffeDao
    abstract fun arbeitsschiffeDao(): ArbeitsschiffeDao
    abstract fun traegerschiffeDao(): TraegerschiffeDao
    abstract fun ubooteDao(): UbooteDao
    abstract fun stadtverkehrDao(): StadtverkehrDao
    abstract fun busseDao(): BusseDao
    abstract fun kleintransporterDao(): KleintransporterDao
    abstract fun strasseDao(): StrasseDao
    abstract fun motorradDao(): MotorradDao
    abstract fun bikesDao(): BikesDao
    abstract fun lkwDao(): LkwDao
    abstract fun spezialistenDao(): SpezialistenDao
    abstract fun blaulichtDao(): BlaulichtDao
    abstract fun panzerDao(): PanzerDao
    abstract fun weltraumDao(): WeltraumDao
    abstract fun achterbahnenDao(): AchterbahnenDao
    abstract fun anderesDao(): AnderesDao

    companion object {
        fun getInstance(context: Context): AppDatabase {
            return DatabaseProvider.getInstance(context)
        }

        fun closeInstance() {
            DatabaseProvider.closeInstance()
        }
    }
}
