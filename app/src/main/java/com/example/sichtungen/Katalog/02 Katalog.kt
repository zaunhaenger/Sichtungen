package com.example.sichtungen.Katalog

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.sichtungen.AppDatabase
import com.example.sichtungen.DataClass.Achterbahnen
import com.example.sichtungen.DataClass.Aerostaten
import com.example.sichtungen.DataClass.Anderes
import com.example.sichtungen.DataClass.Arbeitsschiffe
import com.example.sichtungen.DataClass.Arbeitszuege
import com.example.sichtungen.DataClass.Bikes
import com.example.sichtungen.DataClass.Blaulicht
import com.example.sichtungen.DataClass.Busse
import com.example.sichtungen.DataClass.Drehfluegler
import com.example.sichtungen.DataClass.Eisenbahn
import com.example.sichtungen.DataClass.Frachtschiffe
import com.example.sichtungen.DataClass.Gueterzuege
import com.example.sichtungen.DataClass.Kleintransporter
import com.example.sichtungen.DataClass.Lkw
import com.example.sichtungen.DataClass.Luftarbeit
import com.example.sichtungen.DataClass.Luftcargo
import com.example.sichtungen.DataClass.Luftverkehr
import com.example.sichtungen.DataClass.Motorrad
import com.example.sichtungen.DataClass.Panzer
import com.example.sichtungen.DataClass.Schiffe
import com.example.sichtungen.DataClass.Spezialisten
import com.example.sichtungen.DataClass.Stadtverkehr
import com.example.sichtungen.DataClass.Strasse
import com.example.sichtungen.DataClass.Traegerschiffe
import com.example.sichtungen.DataClass.Uboote
import com.example.sichtungen.DataClass.Weltraum
import com.example.sichtungen.Datenbank.isPasswortGesetzt
import com.example.sichtungen.Datenbank.istPasswortKorrekt
import com.example.sichtungen.ui.theme.Violet
import com.example.sichtungen.utils.findImageUri
import java.time.ZoneId
import java.time.temporal.ChronoUnit

@Composable
fun KatalogPasswort(
    db: AppDatabase,
    navController: NavController
) {
    val context = LocalContext.current
    var eingegebenesPasswort by rememberSaveable { mutableStateOf("") }
    var zugelassen by rememberSaveable { mutableStateOf(false) }
    var fehler by remember { mutableStateOf(false) }
    val passwortGesetzt = isPasswortGesetzt(context)

    fun pruefePasswort() {
        if (istPasswortKorrekt(context, eingegebenesPasswort)) {
            zugelassen = true
        } else {
            fehler = true
        }
    }

    if (passwortGesetzt && !zugelassen) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Willkommen in der DB.", style = MaterialTheme.typography.headlineMedium)
            Text("Dieser Bereich ist geschützt.", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = eingegebenesPasswort,
                onValueChange = {
                    eingegebenesPasswort = it
                    fehler = false
                },
                label = { Text("Passwort") },
                visualTransformation = PasswordVisualTransformation(),
                isError = fehler,
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color.White,
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.Gray
                ),
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { pruefePasswort() })
            )

            Spacer(Modifier.height(16.dp))

            Button(onClick = { pruefePasswort() }) {
                Text("Entsperren")
            }

            if (fehler) {
                Spacer(Modifier.height(8.dp))
                Text("Falsches Passwort", color = Violet)
            }
        }
    } else {
        // Kein Passwort gesetzt oder korrekt entsperrt
        KatalogScreen(db = db, navController = navController)
    }
}

@Composable
fun SearchField(
    suchtext: String,
    onSuchtextChange: (String) -> Unit,
    nurMitgereist: Boolean,
    onNurMitgereistChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = suchtext,
            onValueChange = onSuchtextChange,
            label = { Text("Suche") },
            modifier = Modifier.weight(1f),
            singleLine = true,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Suchen"
                )
            },
            trailingIcon = {
                if (suchtext.isNotEmpty()) {
                    IconButton(onClick = { onSuchtextChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Zurücksetzen"
                        )
                    }
                }
            },
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Search
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                cursorColor = MaterialTheme.colorScheme.primary,
                focusedLabelColor = MaterialTheme.colorScheme.primary
            )
        )

        Button(
            onClick = {
                onNurMitgereistChange(!nurMitgereist)
            }
        ) {
            Text(if (nurMitgereist) "Mitgereist" else "Alle")
        }
    }
}

// Hilfsfunktion: prüft, ob ID in Feld vorkommt (split bei mehreren IDs)

private fun matchId(field: String?, id: String): Boolean =
    field?.split(",")?.any { it.trim() == id } == true

fun matchNummern(
    current: String?,
    ex: String?,
    id: String
): Boolean =
    matchId(current, id) || matchId(ex, id)

fun matchBetreiber(
    current: String?,
    ex: String?,
    operator: String?
): Boolean =
    current == operator || ex == operator

fun flugundliniennummern(werte: List<String>): List<Pair<String, Int>> =
    werte
        .map(String::trim)
        .filter(String::isNotBlank)
        .groupingBy { it }
        .eachCount()
        .toList()
        .sortedWith(
            compareByDescending<Pair<String, Int>> { it.second }
                .thenBy { it.first }
        )

fun Any.ortKatalog(): String = when (this) {
    is Luftverkehr -> ort
    is Luftcargo -> ort
    is Luftarbeit -> ort
    is Drehfluegler -> ort
    is Aerostaten -> ort
    is Schiffe -> ort
    is Frachtschiffe -> ort
    is Arbeitsschiffe -> ort
    is Traegerschiffe -> ort
    is Uboote -> ort
    is Eisenbahn -> ort
    is Gueterzuege -> ort
    is Arbeitszuege -> ort
    is Stadtverkehr -> ort
    is Busse -> ort
    is Kleintransporter -> ort
    is Strasse -> ort
    is Motorrad -> ort
    is Bikes -> ort
    is Lkw -> ort
    is Spezialisten -> ort
    is Blaulicht -> ort
    is Panzer -> ort
    is Weltraum -> ort
    is Achterbahnen -> ort
    is Anderes -> ort
    else -> ""
}

fun Any.istFremdeintrag(): Boolean = when (this) {
    is Luftverkehr -> fremdeintrag
    is Luftcargo -> fremdeintrag
    is Luftarbeit -> fremdeintrag
    is Drehfluegler -> fremdeintrag
    is Aerostaten -> fremdeintrag
    is Schiffe -> fremdeintrag
    is Frachtschiffe -> fremdeintrag
    is Arbeitsschiffe -> fremdeintrag
    is Traegerschiffe -> fremdeintrag
    is Uboote -> fremdeintrag
    is Eisenbahn -> fremdeintrag
    is Gueterzuege -> fremdeintrag
    is Arbeitszuege -> fremdeintrag
    is Stadtverkehr -> fremdeintrag
    is Busse -> fremdeintrag
    is Kleintransporter -> fremdeintrag
    is Strasse -> fremdeintrag
    is Motorrad -> fremdeintrag
    is Bikes -> fremdeintrag
    is Lkw -> fremdeintrag
    is Spezialisten -> fremdeintrag
    is Blaulicht -> fremdeintrag
    is Panzer -> fremdeintrag
    is Weltraum -> fremdeintrag
    is Achterbahnen -> fremdeintrag
    is Anderes -> fremdeintrag
    else -> false
}

fun Any.vermerkKatalog(): String = when (this) {
    is Luftverkehr -> vermerk
    is Luftcargo -> vermerk
    is Luftarbeit -> vermerk
    is Drehfluegler -> vermerk
    is Aerostaten -> vermerk
    is Schiffe -> vermerk
    is Frachtschiffe -> vermerk
    is Arbeitsschiffe -> vermerk
    is Traegerschiffe -> vermerk
    is Uboote -> vermerk
    is Eisenbahn -> vermerk
    is Gueterzuege -> vermerk
    is Arbeitszuege -> vermerk
    is Stadtverkehr -> vermerk
    is Busse -> vermerk
    is Kleintransporter -> vermerk
    is Strasse -> vermerk
    is Bikes -> vermerk
    is Lkw -> vermerk
    is Spezialisten -> vermerk
    is Blaulicht -> vermerk
    is Panzer -> vermerk
    is Weltraum -> vermerk
    is Achterbahnen -> vermerk
    is Anderes -> vermerk
    else -> ""
}

fun Any.datetimeKatalog(): String = when (this) {
    is Luftverkehr -> datetime
    is Luftcargo -> datetime
    is Luftarbeit -> datetime
    is Drehfluegler -> datetime
    is Aerostaten -> datetime
    is Schiffe -> datetime
    is Frachtschiffe -> datetime
    is Arbeitsschiffe -> datetime
    is Traegerschiffe -> datetime
    is Uboote -> datetime
    is Eisenbahn -> datetime
    is Gueterzuege -> datetime
    is Arbeitszuege -> datetime
    is Stadtverkehr -> datetime
    is Busse -> datetime
    is Kleintransporter -> datetime
    is Strasse -> datetime
    is Bikes -> datetime
    is Lkw -> datetime
    is Spezialisten -> datetime
    is Blaulicht -> datetime
    is Panzer -> datetime
    is Weltraum -> datetime
    is Achterbahnen -> datetime
    is Anderes -> datetime
    else -> ""
}

fun Any.datumKatalog(): String =
    formatDatum(datetimeKatalog())

fun zeitabstandKatalog(von: String, bis: String): String {
    val start = parseDatumToDate(von)
        ?.toInstant()
        ?.atZone(ZoneId.systemDefault())
        ?.toLocalDateTime() ?: return ""

    val ende = parseDatumToDate(bis)
        ?.toInstant()
        ?.atZone(ZoneId.systemDefault())
        ?.toLocalDateTime() ?: return ""

    if (ende.isBefore(start)) return ""

    var rest = start

    val jahre = ChronoUnit.YEARS.between(rest, ende)
    rest = rest.plusYears(jahre)

    val monate = ChronoUnit.MONTHS.between(rest, ende)
    rest = rest.plusMonths(monate)

    val tage = ChronoUnit.DAYS.between(rest, ende)
    rest = rest.plusDays(tage)

    val stunden = ChronoUnit.HOURS.between(rest, ende)

    val minuten = ChronoUnit.MINUTES.between(rest, ende)

    return "↑" + buildList {
        if (jahre > 0) add("$jahre J")
        if (monate > 0) add("$monate M")
        if (tage > 0) add("$tage T")
        if (stunden > 0) add("$stunden h")
        if (minuten > 0) add("$minuten min")
    }.ifEmpty {
        listOf("<1 min")
    }.joinToString(" ") + "↑"
}

@Composable
fun FahrzeugKachel(
    nummer: String,
    gattung: String,
    betreiber: String?,
    eintragCount: Int,
    mitgefahrenCount: Int,
    favoritCount: Int,
    vermerkCount: Int,
    bild: List<String>,
    jahre: String,
    cardColor: Color,
    onClick: () -> Unit
) {
    Log.d("BildDebug", "bild = $bild")

    Card(
        modifier = Modifier
            .padding(4.dp)
            .aspectRatio(1f)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = cardColor
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Titel
            Text(
                text = nummer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                color = Color.Black
            )

            // Bildbereich
            val context = LocalContext.current
            var bildFehler by remember(bild) { mutableStateOf(false) }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.White.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                val uri = remember(bild, context) {
                    bild.firstOrNull()?.let { findImageUri(context, it) }
                }

                if (!bildFehler && uri != null) {
                    AsyncImage(
                        model = uri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        onError = {
                            bildFehler = true
                        }
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = gattung,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (!betreiber.isNullOrBlank()) {
                            Text(
                                text = betreiber,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.DarkGray,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Statistiken
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        "👁 $eintragCount | ✅ $mitgefahrenCount",
                        color = Color.Black,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "🔥 $favoritCount | ❗ $vermerkCount",
                        color = Color.Black,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Text(
                    text = jahre,
                    color = Color.Black,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}