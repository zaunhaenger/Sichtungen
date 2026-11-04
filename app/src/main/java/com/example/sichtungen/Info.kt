@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.sichtungen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.sichtungen.ui.theme.Gold
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.sichtungen.ui.theme.CornflowerBlueDark
import com.example.sichtungen.ui.theme.GoldButton
import com.example.sichtungen.ui.theme.SandDark
import com.google.android.gms.common.util.CollectionUtils.listOf

@Composable
fun InfoScreen(navController: NavController) {
    val hintergrundFarbe = Color(0xFF2F2F2F)
    val uriHandler = LocalUriHandler.current

    var emojisExpanded by rememberSaveable { mutableStateOf(false) }
    var bugsExpanded by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Info", color = Color.White) },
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
            contentPadding = innerPadding,
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            item {
                // --- Über die App ---
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(hintergrundFarbe, RoundedCornerShape(8.dp))
                        .padding(16.dp)
                ) {
                    Text("Über Flottenkiek", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Flottenkiek dient der Notierung von allem, was Menschen, Tiere und Waren bewegt.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Vibe Coding-Projekt mit Daten von ChatGPT und Wikipedia.\n" +
                                "Entwickelt für eine Bildschirmauflösung von 1080 x 2340 Pixeln (6,3 Zoll).\n" +
                                "Die enthaltenen Informationen können unvollständig oder fehlerhaft sein.\n" +
                                "Nutzung auf eigene Gefahr!",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "2025 Zaunhänger\n" +
                                "Niedersächsisches Qualitätsprodukt",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = GoldButton
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(SandDark, RoundedCornerShape(8.dp))
                                .clickable { uriHandler.openUri("mailto:bauwagenkanal@web.de") }
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Default.Email,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Schreib mir",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(CornflowerBlueDark, RoundedCornerShape(8.dp))
                                .clickable { navController.navigate("glossar") }
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Default.LocalLibrary,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Glossar",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(hintergrundFarbe, RoundedCornerShape(8.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { emojisExpanded = !emojisExpanded },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Versteckte Funktionen und Emojis",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (emojisExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null
                        )
                    }

                    AnimatedVisibility(visible = emojisExpanded) {
                        Column {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Wische auf der Startseite nach rechts und du kommst zu den Notizen.\n" +
                                        "Wische nach links und du kannst die Statistiken einsehen.\n\n" +
                                        "Fahrzeugnummern mit mehr als 2 'X' hintereinander oder einem oder mehreren '?' werden im Katalog nicht als Fahrzeug angezeigt.\n\n" +
                                        "Tags sind in der normalen Suche nicht zu finden. Suchen mit # voran durchsuchen nur Tags.\n\n" +
                                        "Drücke das Ergebnis in der Prüfziffern-Berechnung oder der Kürzelsuche und kopiere die komplette Nummer bzw. Antwort.\n",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            val eintraege = listOf(
                                "🔥 = Favorit",
                                "✅ = Mitgefahren",
                                "📸 = Bild vorhanden",
                                "🤖 = Autonomes Fahrzeug",
                                "🎩 = Historisches Fahrzeug",
                                "📐 = Experimentell/Prototyp",
                                "\uD83C\uDF96 = Militärisches Fahrzeug",
                                "💅 = Lackierung",
                                "🌐 = Weblink",
                                "❗️= Vermerk",
                                "👁 = Quellenangabe/Sichtungen",
                                "\uD83D\uDD1C = Eintrag unvollständig",
                            )
                            eintraege.forEach {
                                Text(it, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            }


            item { Spacer(modifier = Modifier.height(16.dp)) }

            // --- Bekannte Bugs ---

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(hintergrundFarbe, RoundedCornerShape(8.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { bugsExpanded = !bugsExpanded },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Bekannte Bugs und Fehler",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (bugsExpanded)
                                Icons.Default.ExpandLess
                            else
                                Icons.Default.ExpandMore,
                            contentDescription = null
                        )
                    }

                    AnimatedVisibility(visible = bugsExpanded) {
                        Column {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "- Chronik sortiert innerhalb eines Tages Einträge nach Kategorie\n" +
                                        "- Datenbank wird bei großen Datenmengen spürbar langsamer\n\n" +

                                        "- Bilder werden nach dem erneuten Importieren der Datenbank nicht mehr angezeigt\n" +
                                        "- Fahrzeuge werden teilweise nicht (korrekt) mit nur Eigennamen im Katalog angezeigt\n" +
                                        "- Die Teilen-Funktion teilt noch keine Bilder\n\n" +

                                        "- Bei Zügen trennt ein Komma, z. B. in 'Lackierung/Werbung' das Feld in zwei Fahrzeuge auf\n" +
                                        " - Der Spurweitenregler spring im Bearbeitungsmodus auf 1435 mm\n" +
                                        "- Der Zurück-Pfeil im Header bricht neue Einträge ohne Vorwarnung ab\n" +
                                        "- Wenn die Android-Navigationsleiste genutzt wird, ist unten teilweise viel leerer Raum\n",

                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
            item {
                Text(
                    text = "Version 0.10.2",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}