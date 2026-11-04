package com.example.sichtungen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.sichtungen.ui.theme.Gold
import com.example.sichtungen.ui.theme.GoldButton
import kotlin.collections.component1
import kotlin.collections.component2

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlossarScreen(navController: NavController) {

    var searchQuery by remember { mutableStateOf("") }

    val filteredTerms = remember(searchQuery) {
        glossaryTerms
            .filter {
                it.title.contains(searchQuery, true) ||
                        it.definition.contains(searchQuery, true)
            }
            .groupBy { it.category }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Glossar", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Zurück",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Gold,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentPadding = innerPadding
        ) {

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Begriff suchen") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null)
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        cursorColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            if (filteredTerms.isEmpty()) {
                item {
                    Text(
                        "Keine Begriffe gefunden.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
            }

            filteredTerms.forEach { (category, terms) ->
                item {
                    GlossaryCategory(
                        category = category,
                        terms = terms,
                        color = kategorienFarben[category] ?: Color.Gray
                    )
                }
            }
        }
    }
}

data class GlossaryTerm(
    val category: String,
    val title: String,
    val definition: String
)

val glossaryTerms = listOf(
    // Luftverkehr
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "IATA/ICAO",
        "IATA- und ICAO-Codes kennzeichnen Flughäfen, Flugzeugtypen und Fluggesellschaften. Sie werden genutzt, um Herkunft und Betreiber eines Flugzeugs zu identifizieren (z. B. HAJ = Hannover, DLH = Lufthansa als IATA-Codes)."
    ),
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "Luftfahrzeugkennzeichen",
        "Das amtliche Kennzeichen eines Flugzeugs, vergleichbar mit einem Autokennzeichen (z.B. D-ALXV). Es ist meist am Rumpf sichtbar und identifiziert das einzelne Luftfahrzeug eindeutig."
    ),
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "Callsign (Lufverkehr)",
        "Das Funkrufzeichen eines Fluges, das Piloten im Funkverkehr nutzen (z.\u00A0B. Lufthansa 582 = DLH582). Es ist wichtig, um Flugbewegungen über Funk oder Tracking-Apps zu verfolgen."
    ),
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "Flugnummer",
        "Öffentliche Nummer eines Fluges, bestehend aus Airline-Code und Nummer (z.\u00A0B. LH169). Erlaubt die Zuordnung zu Flugplan, Route und Typ."
    ),
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "Boxwing",
        "Zwei übereinanderliegende Tragflächen, die an den Flügelenden zu einer Kastenform verbunden werden."
    ),
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "CTOL",
        "Conventional Take-Off and Landing: Konventioneller Start und Landung auf einer normalen Start-/Landebahn ohne spezielle Kurzstart- oder Vertikalfähigkeiten."
    ),
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "STOL",
        "Short Take-Off and Landing: Start und Landung auf sehr kurzen Start- und Landestrecken, ermöglicht durch spezielle aerodynamische Maßnahmen."
    ),
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "STOVL",
        "Short Take-Off and Vertical Landing: Kurzstart mit anschließender senkrechter Landung. Findet im militärischen Bereich Anwendung."
    ),
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "CATOBAR",
        "Catapult Assisted Take Off Barrier Arrested Recovery: Start mittels Katapult und Landung über Fangseile auf Flugzeugträgern."
    ),
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "STOBAR",
        "Short Take Off But Arrested Recovery: Start ohne Katapult (oft über Sprungschanze) und Landung über Fangseile auf Flugzeugträgern."
    ),
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "JATO/RATO",
        "Jet/Rocket Assisted Take Off: Startunterstützung durch zusätzliche Triebwerke bzw. Raketen zur Verkürzung der Startstrecke."
    ),

    GlossaryTerm(
        "Luft- und Raumverkehr",
        "Rotorkonfiguration Heckrotor (konventionell)",
        "Ein seitlich am Heck angebrachter Rotor, der das Drehmoment des Hauptrotors ausgleicht. Weit verbreitet bei konventionellen Hubschraubern."
    ),
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "Rotorkonfiguration Fenestron",
        "Ein im Leitwerk integrierter, verkleideter Heckrotor mit mehreren kleinen Rotorblättern. Reduziert Lärm und ist sicherer bei Bodennähe (z.\u00A0B. Airbus H145)."
    ),
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "Rotorkonfiguration NOTAR",
        "Steht für NO TAil Rotor – ein heckrotorloses System, das das Drehmoment durch austretende Luftstrahlen aus einem Leitwerk ausgleicht."
    ),
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "Rotorkonfiguration Koaxial",
        "Zwei gegenläufige Hauptrotoren übereinander auf derselben Achse. Verzichtet auf Heckrotor und erhöht die Wendigkeit."
    ),
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "Rotorkonfiguration Tandem",
        "Zwei Hauptrotoren auf getrennten Rotorwellen – einer vorne, einer hinten – die gegenläufig rotieren (z.\u00A0B. Boeing CH-47 Chinook). Man spricht umgangssprachlich auch vom \"Bananenhubschrauber\".",
    ),
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "Rotorkonfiguration Transversal",
        "Zwei seitlich angebrachte Hauptrotoren auf Flügeln oder Auslegern, die gegenläufig laufen. Es ist kein Heckrotor nötig."
    ),
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "Rotorkonfiguration Flettner-Doppelrotor",
        "Zwei nebeneinanderliegende, gegenläufig drehende Rotoren auf leicht geneigten Achsen. Es ist kein Heckrotor nötig."
    ),
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "Rotorkonfiguration Dreifachrotor",
        "Drei gegenläufige Hauptrotoren in symmetrischer Anordnung (z.\u00A0B. in Dreiecksanordnung). Extrem selten, v.a. bei Prototypen oder Konzepten."
    ),
    //Kippflügel fehlt
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "Multicopter",
        "Fluggeräte mit mehreren gleich großen Rotoren (z.\u00A0B. Quadrocopter, Hexacopter). Rotoren übernehmen Auftrieb und Steuerung."
    ),
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "Blattspitzenantrieb",
        "Antriebssystem, bei dem die Rotorblätter durch Düsen an den Spitzen bewegt werden – oft mit Druckluft oder Verbrennungsgas. Konzeptuell, kaum verbreitet."
    ),
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "Flugschrauber",
        "Flugschrauber sind senkrecht start- und landefähige hybride Luftfahrzeuge, die konstruktive Elemente von Tragschraubern und Hubschraubern kombiniert."
    ),
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "Kombinationsflugschrauber",
        "Ein Flugschrauber mit zusätzlichen Tragflächen, wie bei einem Flugzeug."
    ),

    // Schiffe
    GlossaryTerm(
        "Schiffe",
        "IMO",
        "Die IMO-Nummer ist eine dauerhafte Identifikationsnummer für Schiffe. Sie bleibt auch bei Namens- oder Flaggenwechsel erhalten und ist oft am Rumpf sichtbar. Sie wurden von der Internationalen Seeschifffahrts-Organisation (IMO) eingeführt"
    ),
    GlossaryTerm(
        "Schiffe",
        "ENI",
        "Die European Number of Identification (ENI) ist eine achtstellige Nummer zur Identifizierung eines Binnenschiffs. Die Nummer ist meist am Heck zu finden."
    ),
    GlossaryTerm(
        "Schiffe",
        "HIN",
        "Die Hull Identification Number ist bei kleineren Wasserfahrzeugen (z.\u00A0B. Sportboote) relevant. Sie ist meist am Heck zu finden und erlaubt die Identifikation des Bootes."
    ),
    GlossaryTerm(
        "Schiffe",
        "MMSI",
        "Die Maritime Mobile Service Identity ist eine eindeutige neun- oder zehnstellige Nummer für Funkgeräte an Bord von Schiffen. Man findet sie auf AIS-Trackingdiensten wie MarineTraffic."
    ),
    GlossaryTerm(
        "Schiffe",
        "Callsign (Schiff)",
        "Eindeutiges Funkrufzeichen eines Schiffs, meist bestehend aus Buchstaben (z.\u00A0B. DFHZ). Wird im Seefunk genutzt und dient zur Identifikation, z.\u00A0B. in AIS-Systemen."
    ),
    GlossaryTerm(
        "Schiffe",
        "AIS",
        "Das Automatic Identification System (AIS) dient zur Positionsübermittlung von Schiffen. Es sendet u. a. Name, Position, Kurs und Geschwindigkeit. Die wichtigste Quelle zur Schiffsverfolgung in Echtzeit."
    ),
    GlossaryTerm(
        "Schiffe",
        "Halbtaucher",
        "Halbtaucher sind Schiffe, die wie Dockschiffe durch Fluten von Ballasttanks so absinken können, dass die Ladefläche unter der Wasseroberfläche ist und schwimmende Güter aufnehmen kann, oder Schiffe und Plattformen, die so gestaltet sind, dass der Großteil des Auftriebskörpers weit unter der Wasserlinie liegt."
    ),
    GlossaryTerm(
        "Schiffe",
        "Tragflügel",
        "Tragflügel erzeugen bei Wasserfahrzeugen einen dynamischen Auftrieb, was dafür sorgt, dass der Rumpf aus dem Wasser gehoben wird, was zu weniger Reibungswiderstand führt. Das Wasserfahrzeug scheint über der Wasseroberfläche zu schweben."
    ),
    GlossaryTerm(
        "Schiffe",
        "Kabinenfahrgastschiff",
        "Ein Kabinenfahrgastschiff ist ein Binnenschiff für den Passagierverkehr mit geschlossener, wettergeschützter Kabine – oft auf Flüssen oder Seen eingesetzt."
    ),
    GlossaryTerm(
        "Schiffe",
        "LoLo-Schiff",
        "Ein LoLo-Schiff (Lift-on/Lift-off) lädt Container mit bordeigenen oder fremden Kränen – z.\u00A0B. klassische Containerschiffe ohne RoRo-Rampen."
    ),
    GlossaryTerm(
        "Schiffe",
        "RoRo-Schiff",
        "Ein RoRo-Schiff (Roll-on/Roll-off) hat Rampen, über die Fahrzeuge direkt aufs Schiff fahren können. Häufig bei Autotransportern oder Fährschiffen im Einsatz."
    ),
    GlossaryTerm(
        "Schiffe",
        "ConRo-Schiff",
        "Ein ConRo-Schiff vereint die Funktionen eines RoRo- und eines Containerschiffs. Es kann sowohl Container laden (Con) als auch Fahrzeuge (Ro)."
    ),
    GlossaryTerm(
        "Schiffe",
        "RoPax-Schiff",
        "Ein RoPax-Schiff (Roll-on/Roll-off Passenger) ist ein Fährschiff, das sowohl Fahrzeuge als auch Passagiere transportieren kann – typische Beispiele sind Ostseefähren."
    ),
    GlossaryTerm(
        "Schiffe",
        "Hopperbagger",
        "Hopperbagger sind seetüchtige Schiffe, die zum Vertiefen von Fahrrinnen und für Unterhaltungsbaggerungen in Gewässern eingesetzt werden."
    ),
    GlossaryTerm(
        "Schiffe",
        "Gütermotorschiff",
        "Ein Gütermotorschiff (GMS) ist ein Binnenschiff mit eigenem Antrieb, das für den Transport von Massengut, Containern oder Stückgut auf Flüssen und Kanälen eingesetzt wird."
    ),
    GlossaryTerm(
        "Schiffe",
        "Schubverband",
        "Ein Schubverband besteht aus einem Schubboot und aus einem oder mehreren motorlosen Leichtern. Sie sind auf Flüssen anzutreffen."
    ),
    GlossaryTerm(
        "Schiffe",
        "Seiner",
        "Ein Seiner ist ein Fischereifahrzeug, das mit Ringwaden fischt. Es umkreist Fischschwärme mit einem Netz, das dann von unten zugezogen wird – verbreitet in Hochseefischerei."
    ),
    GlossaryTerm(
        "Schiffe",
        "Trawler",
        "Ein Trawler ist ein Fischereifahrzeug, das mit Schleppnetzen arbeitet. Diese Netze werden hinter dem Schiff durch das Wasser gezogen – typisch für industrielle Fischerei."
    ),
    GlossaryTerm(
        "Schiffe",
        "Proa",
        "Eine Proa ist ein asymmetrisches Segelboot mit einem Ausleger auf einer Seite. Sie stammt aus dem pazifischen Raum und ist für ihre hohe Geschwindigkeit bekannt."
    ),
    GlossaryTerm(
        "Schiffe",
        "SWATH",
        "Die Small Waterplane Area Twin Hull ist eine Sonderform des Kamaran, die besonders unempindlich gegen Seegang ist. Der Rumpf ragt dabei höher aus dem Wasser als bei gewöhnlichen Katamaranen."
    ),
    GlossaryTerm(
        "Schiffe",
        "Flettner-Rotor",
        "Ein oder mehrere große, rotierende Zylinder auf einem Schiff, die den Magnus-Effekt nutzen, um Vortrieb zu erzeugen."
    ),
    GlossaryTerm(
        "Schiffe",
        "Schoner",
        "Ein Segelschiff mit mindestens zwei Masten, bei dem alle Masten ausschließlich Schratsegel (längs zur Fahrtrichtung gesetzte Segel) tragen. Der hintere Mast ist dabei meist der höchste."
    ),
    GlossaryTerm(
        "Schiffe",
        "Rahschoner",
        "Ein Schoner, bei dem zusätzlich zu den Schratsegeln auf mindestens einem Mast Rahsegel (quer zur Fahrtrichtung) gesetzt sind. Meist trägt der vordere Mast Rahsegel."
    ),
    GlossaryTerm(
        "Schiffe",
        "Brigg",
        "Ein zweimastiges Segelschiff, bei dem beide Masten Rahsegel tragen. Der hintere Mast ist der höhere und führt zusätzlich ein Schratsegel."
    ),
    GlossaryTerm(
        "Schiffe",
        "Schnau",
        "Eine Sonderform der Brigg mit einem zusätzlichen kleinen Mast (Schnaumast) hinter dem Großmast, an dem ein Schratsegel geführt wird."
    ),
    GlossaryTerm(
        "Schiffe",
        "Brigantine",
        "Ein zweimastiges Segelschiff, bei dem der vordere Mast Rahsegel trägt und der hintere Mast ausschließlich Schratsegel führt."
    ),
    GlossaryTerm(
        "Schiffe",
        "Vollschiff",
        "Ein Segelschiff mit mindestens drei Masten, bei dem alle Masten vollständig mit Rahsegeln ausgerüstet sind."
    ),
    GlossaryTerm(
        "Schiffe",
        "Bark",
        "Ein Segelschiff mit mindestens drei Masten, bei dem alle vorderen Masten Rahsegel tragen und nur der hintere Mast ausschließlich mit Schratsegeln ausgerüstet ist."
    ),
    GlossaryTerm(
        "Schiffe",
        "Barkentine",
        "Ein Segelschiff mit mindestens drei Masten, bei dem nur der vordere Mast Rahsegel trägt und alle übrigen Masten ausschließlich Schratsegel führen."
    ),
    GlossaryTerm(
        "Schiffe",
        "Slup",
        "Ein einmastiges Segelboot mit ausschließlich Schratsegeln, typischerweise mit einem Vorsegel und einem Großsegel."
    ),
    GlossaryTerm(
        "Schiffe",
        "Ketsch",
        "Ein zweimastiges Segelboot, bei dem der vordere Mast (Großmast) höher ist als der hintere (Besanmast). Beide führen in der Regel Schratsegel."
    ),
    GlossaryTerm(
        "Schiffe",
        "Yawl",
        "Ein zweimastiges Segelboot ähnlich der Ketsch, bei dem der hintere Mast (Besanmast) deutlich kleiner ist und hinter dem Ruder angeordnet ist."
    ),

    // Eisenbahn
    GlossaryTerm(
        "Eisenbahn",
        "UIC",
        "Die UIC-Nummer ist eine europaweit standardisierte Fahrzeugnummer bei Schienenfahrzeugen. Sie erlaubt es, genaue Infos zu Typ, Eigentümer und Zulassung abzulesen."
    ),
    GlossaryTerm(
        "Eisenbahn",
        "Fahrzeughalterkennzeichnung",
        "Die Fahrzeughalterkennzeichnung (Vehicle Keeper Marking, VKM) ist ein international standardisiertes Kürzel, das den Halter eines Schienenfahrzeugs angibt. Sie steht meist neben der UIC-Nummer und ist ein wichtiges Erkennungsmerkmal für Eigentümer oder Betreiber."
    ),
    GlossaryTerm(
        "Eisenbahn",
        "Zugnummer",
        "Die Zugnummer wird verwendet, um Zugfahrten, die planmäßig an einem Tag stattfinden, zu unterscheiden."
    ),
    GlossaryTerm(
        "Eisenbahn",
        "Hilfszug",
        "Ein Hilfszug ist ein speziell ausgerüsteter Zug für den Notfalleinsatz bei Unfällen oder Entgleisungen im Bahnverkehr."
    ),
    GlossaryTerm(
        "Eisenbahn",
        "RIC",
        "Das Regolamento Internazionale delle Carrozze (RIC) ist ein Abkommen europäischer Bahnen über den grenzüberschreitenden Einsatz von Reisezugwagen. RIC-Codes zeigen, ob ein Wagen internationalen Vorschriften entspricht."
    ),
    GlossaryTerm(
        "Eisenbahn",
        "Turmtriebwagen",
        "Fahrzeug zur Kontrolle und Reparatur von Oberleitungen."
    ),

    // Stadtverkehr
    GlossaryTerm(
        "Städtischer ÖPNV",
        "Leitschienenbahn",
        "Eine Leitschienenbahn ist ein durch eine mittig im Fahrweg angebrachte Führungsschiene gelenkter Triebwagen. Heutzuztage verkehren sie meist auf Gummireifen."
    ),
    GlossaryTerm(
        "Städtischer ÖPNV",
        "Tramway sur pneumatiques/Translohr",
        "Eine Tramway sur pneumatiques ist eine Art Straßenbahn mit einer mittleren, ungefähr ebenerdigen Führungsschiene und Gummireifen. Eine Unterart ist das System Translohr."
    ),

    // Straße
    GlossaryTerm(
        "Straße Individual",
        "Fahrzeug-Identifizierungsnummer",
        "Die Fahrzeug-Identifizierungsnummer (FIN), umgangssprachlich auch Fahrgestellnummer, ist 17 Stellen lang und einmalig. Sie ist selten offen sichtbar."
    ),

    GlossaryTerm(
        "Nutzfahrzeuge",
        "Tauntliner",
        "Ein Tauntliner, auf deutsch Schiebeplanenauflieger, ist eine Aufbau-Form von Lkw, Sattelauflieger oder Anhänger mit einer seitlichen Plane."
    ),
    GlossaryTerm(
        "Nutzfahrzeuge",
        "Ladebordwand",
        "Als Ladebordwand (Synonym: Hubladebühne) wird eine Bordwand eines Lkw (oder Anhängers) bezeichnet, die sich für ein leichteres Be- und Entladen von Frachtgut auf das Fahrbahnniveau absenken lässt."
    ),
    GlossaryTerm(
        "Nutzfahrzeuge",
        "TIR",
        "TIR steht für \"Transports Internationaux Routiers\" – ein Abkommen zur Zollvereinfachung im internationalen Straßengüterverkehr. Oft auf Lkw zu sehen."
    ),

    // Spezialisten
    GlossaryTerm(
        "Nutzfahrzeuge",
        "Utility Task Vehicle",
        "Ein Utility Task Vehicle (UTV) ist ein geländegängiges Nutzfahrzeug mit zwei oder mehr Sitzen nebeneinander, meist mit Ladefläche."
    ),
    GlossaryTerm(
        "Nutzfahrzeuge",
        "All-Terrain Vehicle",
        "Ein All-Terrain Vehicle (ATV) ist ein geländetaugliches Fahrzeug für eine Person, auch als Quad bekannt."
    ),
    GlossaryTerm(
        "Nutzfahrzeuge",
        "SxS",
        "SxS (Side-by-Side) bezeichnet kleine, meist geländegängige Fahrzeuge mit zwei Sitzen nebeneinander, oft als Freizeit- oder Nutzfahrzeuge verwendet."
    ),
    GlossaryTerm(
        "Nutzfahrzeuge",
        "Schreitbagger",
        "Auch Spinnenbagger genannt. Der Unterwagen besteht aus 4 unabhängig bewegbaren Beinen oder Abstützfüße. Arbeitet häufig im Stand."
    ),
    GlossaryTerm(
        "Nutzfahrzeuge",
        "Turmwagen",
        "(Zweiwege-)Fahrzeug zur Kontrolle und Reparatur von Oberleitungen."
    ),

    // Blaulicht
    GlossaryTerm(
        "Nutzfahrzeuge",
        "Rüstwagen",
        "Ein Rüstwagen (RW) ist ein Einsatzfahrzeug der Feuerwehr, das mit technischem Gerät für Hilfeleistungen wie Unfallrettung ausgestattet ist."
    ),
    GlossaryTerm(
        "Nutzfahrzeuge",
        "Technical",
        "Ein einfacher umgebauter Wagen, auf dem eine Waffe, z.\u00A0B. ein MG oder eine Flak montiert ist."
    ),

    // Weltraum
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "Satellite Catalog Number",
        "Die Satellite Catalog Number (SATCAT, auch NORAD Catalog Number, NORAD ID, USSPACECOM object number) ist eine eindeutige Identifikationsnummer für künstliche Erdsatelliten."
    ),
    GlossaryTerm(
        "Luft- und Raumverkehr",
        "COSPAR-Bezeichnung",
        "Die COSPAR ID ist die Katalognummer jedes Raumflugkörpers auf einer Umlaufbahn, welcher der COSPAR gemeldet wird. Das Bezeichnungsschema ist \"Jahr-lfd.Nummer (zwei bzw. dreistellig) alphabetischer Index\" (Bsp. 2000-001A). "
    ),

    GlossaryTerm(
        "Nutzfahrzeuge",
        "BIC-Code",
        "Der BIC-Code (Bureau International des Containers) ist häufig an Containern zu finden. Sie besteht aus 4 Buchstaben und 7 Ziffern. Die ersten 3 Buchstaben geben Auskunft über den Eigentümer."
    ),
    // Gefahrgut
    GlossaryTerm(
        "Nutzfahrzeuge",
        "Nummer zur Kennzeichnung der Gefahr",
        "Die Gefahrnummer, ehemals auch Kemler-Zahl, ist auf orangen Warntafeln an Lkw und Güterzügen zu finden. Es sind die oberen zwei Ziffern und sie beschreiben die Gefahr, die von dem gerade transportierten Gut ausgeht."
    ),
    GlossaryTerm(
        "Nutzfahrzeuge",
        "UN-Nummer",
        "Die UN-Nummer, auch Stoffnummer, ist auf orangen Warntafeln an Lkw und Güterzügen zu finden. Es sind die unteren vier Ziffern und sie geben das gerade transportierte Gefahrgut an."
    ),
)

@Composable
fun GlossaryCategory(
    category: String,
    terms: List<GlossaryTerm>,
    color: Color
) {
    var expanded by remember { mutableStateOf(false) }

    Column {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(color)
                .clickable { expanded = !expanded }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = category,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = terms.size.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = buttonFarben[category] ?: GoldButton
            )

            Spacer(modifier = Modifier.width(6.dp))

            Icon(
                imageVector = if (expanded)
                    Icons.Default.KeyboardArrowUp
                else
                    Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = Color.White
            )
        }

        if (expanded) {
            terms.forEach {
                GlossaryItem(it, color)
            }
        }
    }
}

@Composable
fun GlossaryItem(term: GlossaryTerm, color: Color) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            term.title,
            style = MaterialTheme.typography.titleMedium,
            color = color
        )
        Text(term.definition)
    }
}