package com.example.sichtungen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cached
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.sichtungen.kuerzel.aKfz
import com.example.sichtungen.kuerzel.bgKfz
import com.example.sichtungen.kuerzel.brKfz
import com.example.sichtungen.kuerzel.byKfz
import com.example.sichtungen.kuerzel.chKfz
import com.example.sichtungen.kuerzel.clKfz
import com.example.sichtungen.kuerzel.czKfz
import com.example.sichtungen.kuerzel.dBoot
import com.example.sichtungen.kuerzel.dKfz
import com.example.sichtungen.kuerzel.ecKfz
import com.example.sichtungen.kuerzel.eisklassen
import com.example.sichtungen.kuerzel.fKfz
import com.example.sichtungen.kuerzel.gbKfz
import com.example.sichtungen.kuerzel.gefahrgutnummern
import com.example.sichtungen.kuerzel.ghKfz
import com.example.sichtungen.kuerzel.hrBoot
import com.example.sichtungen.kuerzel.hrKfz
import com.example.sichtungen.kuerzel.iCDKfz
import com.example.sichtungen.kuerzel.iKfz
import com.example.sichtungen.kuerzel.iataKz
import com.example.sichtungen.kuerzel.irlKfz
import com.example.sichtungen.kuerzel.laenderKfz
import com.example.sichtungen.kuerzel.laenderKfzEmoji
import com.example.sichtungen.kuerzel.luftfzKz
import com.example.sichtungen.kuerzel.luftfzKzEmoji
import com.example.sichtungen.kuerzel.mneKfz
import com.example.sichtungen.kuerzel.myaKfz
import com.example.sichtungen.kuerzel.nKfz
import com.example.sichtungen.kuerzel.namKfz
import com.example.sichtungen.kuerzel.nirKfz
import com.example.sichtungen.kuerzel.nmkKfz
import com.example.sichtungen.kuerzel.peKfz
import com.example.sichtungen.kuerzel.plKfz
import com.example.sichtungen.kuerzel.prefixShipmarine
import com.example.sichtungen.kuerzel.prefixShipzivil
import com.example.sichtungen.kuerzel.rksKfz
import com.example.sichtungen.kuerzel.rmKfz
import com.example.sichtungen.kuerzel.rnKfz
import com.example.sichtungen.kuerzel.rusKfz
import com.example.sichtungen.kuerzel.skKfz
import com.example.sichtungen.kuerzel.sloKfz
import com.example.sichtungen.kuerzel.srbKfz
import com.example.sichtungen.kuerzel.tmKfz
import com.example.sichtungen.kuerzel.trKfz
import com.example.sichtungen.kuerzel.uaKfz
import com.example.sichtungen.kuerzel.uicBauart
import com.example.sichtungen.kuerzel.uicLand
import com.example.sichtungen.kuerzel.unnummern
import com.example.sichtungen.kuerzel.usaIdahoKfz
import com.example.sichtungen.kuerzel.usaIndianaKfz
import com.example.sichtungen.kuerzel.usaKansasKfz
import com.example.sichtungen.kuerzel.usaMontanaKfz
import com.example.sichtungen.kuerzel.usaNebraskaKfz
import com.example.sichtungen.kuerzel.usaSouthDakotaKfz
import com.example.sichtungen.kuerzel.usaWyomingKfz
import com.example.sichtungen.kuerzel.uzKfz
import com.example.sichtungen.kuerzel.zaKfz
import com.example.sichtungen.kuerzel.zweiwegeKz
import com.example.sichtungen.ui.theme.Brown
import com.example.sichtungen.ui.theme.Gold
import com.example.sichtungen.ui.theme.GoldButton
import com.example.sichtungen.ui.theme.Teal
import kotlin.math.pow

sealed class KuerzelEintrag {
    data class Option(val text: String) : KuerzelEintrag()
    data class Header(val title: String) : KuerzelEintrag()
    data object Divider : KuerzelEintrag()
}

enum class CheckMode { UIC, IMO, BIC }

fun calculateImoCheckDigit(number: String): Int? {
    val digits = number.filter { it.isDigit() }
    if (digits.length != 6) return null

    val factors = listOf(7, 6, 5, 4, 3, 2)
    val sum = digits.map { it.digitToInt() }
        .zip(factors)
        .sumOf { (d, f) -> d * f }

    return sum % 10
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsScreen(navController: NavController) {
    val verkehrsrot = Color(0xFFC1121C)
    val scrollState = rememberScrollState()

    var number by remember { mutableStateOf("") }
    var checkDigit by remember { mutableStateOf<Int?>(null) }

    var suchbegriff by rememberSaveable { mutableStateOf("") }
    var suchergebnis by remember { mutableStateOf<String?>(null) }
    var suchbegriffGesucht by rememberSaveable { mutableStateOf(false) }

    val kuerzelEintraege = listOf(
        KuerzelEintrag.Option("\uD83C\uDF0F Länderkürzel Kfz/Ländercode Bahn"),
        KuerzelEintrag.Divider,
        KuerzelEintrag.Header("Kfz-Kennzeichen"),
        KuerzelEintrag.Divider,
        KuerzelEintrag.Header("Europa"),
        KuerzelEintrag.Option("🇩🇪 D Deutschland"),
        KuerzelEintrag.Option("🇦🇹 A Österreich"),
        KuerzelEintrag.Option("🇨🇭 CH Schweiz"),
        KuerzelEintrag.Option("🇫🇷 F Frankreich"),
        KuerzelEintrag.Option("\uD83C\uDDEE\uD83C\uDDF9 I Italien"),
        KuerzelEintrag.Option("\uD83C\uDDEE\uD83C\uDDF9 I Italien (nur Diplomaten)"),
        KuerzelEintrag.Option("🇵🇱 PL Polen"),
        KuerzelEintrag.Option("🇨🇿 CZ Tschechien"),
        KuerzelEintrag.Option("🇸🇰 SK Slowakei (bis 2022)"),
        KuerzelEintrag.Option("🇸🇮 SLO Slowenien"),
        KuerzelEintrag.Option("🇭🇷 HR Kroatien"),
        KuerzelEintrag.Option("🇧🇬 BG Bulgarien"),
        KuerzelEintrag.Option("\uD83C\uDDF7\uD83C\uDDF8 SRB Serbien"),
        KuerzelEintrag.Option("🇽🇰 RKS Kosovo"),
        KuerzelEintrag.Option("\uD83C\uDDF2\uD83C\uDDEA MNE Montenegro"),
        KuerzelEintrag.Option("🇺🇦 UA Ukraine"),
        KuerzelEintrag.Option("🇧🇾 BY Belarus"),
        KuerzelEintrag.Option("\uD83C\uDDF2\uD83C\uDDF0 NMK Nordmazedonien"),
        KuerzelEintrag.Option("🇬🇧 GB Großbritannien"),
        KuerzelEintrag.Option("🇬🇧 NI Nordirland"),
        KuerzelEintrag.Option("\uD83C\uDDEE\uD83C\uDDEA IRL Irland"),
        KuerzelEintrag.Option("🇳🇴 N Norwegen"),

        KuerzelEintrag.Header("Asien"),
        KuerzelEintrag.Option("🇷🇺 RUS Russland"),
        KuerzelEintrag.Option("🇹🇷 TR Türkei"),
        KuerzelEintrag.Option("\uD83C\uDDFA\uD83C\uDDFF UZ Usbekistan"),
        KuerzelEintrag.Option("\uD83C\uDDF9\uD83C\uDDF2 TM Turkmenistan"),
        KuerzelEintrag.Option("\uD83C\uDDF2\uD83C\uDDF2 MYA Myanmar"),
        KuerzelEintrag.Option("\uD83C\uDDF1\uD83C\uDDF0 CL Sri Lanka"),

        KuerzelEintrag.Header("Afrika"),
        KuerzelEintrag.Option("\uD83C\uDDEC\uD83C\uDDED GH Ghana"),
        KuerzelEintrag.Option("\uD83C\uDDF3\uD83C\uDDE6 NAM Namibia"),
        KuerzelEintrag.Option("\uD83C\uDDF3\uD83C\uDDEA RN Niger"),
        KuerzelEintrag.Option("\uD83C\uDDF2\uD83C\uDDEC RM Madagaskar"),
        KuerzelEintrag.Option("\uD83C\uDDFF\uD83C\uDDE6 ZA Südafrika"),

        KuerzelEintrag.Header("Vereinigte Staaten von Amerika"),

        KuerzelEintrag.Option("\uD83C\uDDFA\uD83C\uDDF8 USA Idaho"),
        KuerzelEintrag.Option("\uD83C\uDDFA\uD83C\uDDF8 USA Indiana (bis 2012)"),
        KuerzelEintrag.Option("\uD83C\uDDFA\uD83C\uDDF8 USA Kansas"),
        KuerzelEintrag.Option("\uD83C\uDDFA\uD83C\uDDF8 USA Montana"),
        KuerzelEintrag.Option("\uD83C\uDDFA\uD83C\uDDF8 USA Nebraska"),
        KuerzelEintrag.Option("\uD83C\uDDFA\uD83C\uDDF8 USA South Dakota"),
        KuerzelEintrag.Option("\uD83C\uDDFA\uD83C\uDDF8 USA Wyoming"),

        KuerzelEintrag.Header("Südamerika"),
        KuerzelEintrag.Option("\uD83C\uDDEA\uD83C\uDDE8 EC Ecuador"),
        KuerzelEintrag.Option("\uD83C\uDDF5\uD83C\uDDEA PE Peru"),
        KuerzelEintrag.Option("\uD83C\uDDE7\uD83C\uDDF7 BR Brasilien"),

        KuerzelEintrag.Divider,
        KuerzelEintrag.Header("Weitere"),
        KuerzelEintrag.Divider,
        KuerzelEintrag.Option("✈\uFE0F Luftfahrzeugkz. Länderkürzel"),
        KuerzelEintrag.Option("✈\uFE0F IATA-Flughafencodes (unvollständig)"),
        KuerzelEintrag.Option("⛵\uFE0F Präfixe ziviler Schifffahrt"),
        KuerzelEintrag.Option("⛵\uFE0F Präfixe milit./hoheitl. Schifffahrt"),
        KuerzelEintrag.Option("⛵\uFE0F Schiffskennzeichen Deutschland"),
        KuerzelEintrag.Option("⛵\uFE0F Bootskennzeichen Kroatien"),
        KuerzelEintrag.Option("⛵\uFE0F Eisklassen für Eisbrecher"),
        KuerzelEintrag.Option("\uD83D\uDE89 Code Austauschverfahren"),
        KuerzelEintrag.Option("\uD83D\uDE89 UIC-Ländercode"),
        KuerzelEintrag.Option("\uD83D\uDEE0\uFE0F Zweiwege-Kategorien"),
        KuerzelEintrag.Option("⚠\uFE0F Gefahrgutnummern"),
        KuerzelEintrag.Option("⚠\uFE0F UN-Nummern")
    )


    val ersteOption =
        kuerzelEintraege.first { it is KuerzelEintrag.Option } as KuerzelEintrag.Option
    var ausgewaehlt by rememberSaveable { mutableStateOf(ersteOption.text) }
    var expanded by remember { mutableStateOf(false) }

    val hintergrundFarbe = Color(0x10FFFFFF) // helles Grau wie bei Statistik
    val focusManager = LocalFocusManager.current
    val clipboardManager = LocalClipboardManager.current

    var mode by rememberSaveable { mutableStateOf(CheckMode.UIC) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tools", color = Color.White) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            // ---------------------------
            // Berechnung der UIC/IMO/BIC-Prüfziffer
            // ---------------------------
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(hintergrundFarbe, RoundedCornerShape(8.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            mode = when (mode) {
                                CheckMode.UIC -> CheckMode.IMO
                                CheckMode.IMO -> CheckMode.BIC
                                CheckMode.BIC -> CheckMode.UIC
                            }
                            number = ""
                            checkDigit = null
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (mode) {
                            CheckMode.UIC -> "Berechnung der UIC-Prüfziffer"
                            CheckMode.IMO -> "Berechnung der IMO-Prüfziffer"
                            CheckMode.BIC -> "Berechnung der BIC-Prüfziffer"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.Cached,
                        contentDescription = "Modus wechseln"
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                val maxDigits = when (mode) {
                    CheckMode.UIC -> 11
                    CheckMode.IMO -> 6
                    CheckMode.BIC -> 6
                }

                val fieldColor = when (mode) {
                    CheckMode.UIC -> verkehrsrot
                    CheckMode.IMO -> Teal
                    CheckMode.BIC -> Brown
                }

                Row(
                    modifier = Modifier
                        .wrapContentWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = number,
                        onValueChange = { input ->
                            if (mode == CheckMode.BIC) {

                                val raw = input.uppercase().filter { it.isLetterOrDigit() }

                                val builder = StringBuilder()

                                raw.forEachIndexed { index, c ->
                                    when (index) {
                                        0, 1, 2 -> if (c.isLetter()) builder.append(c)
                                        3 -> if (c == 'J' || c == 'U' || c == 'Z') builder.append(c)
                                        in 4..9 -> if (c.isDigit()) builder.append(c)
                                    }
                                }

                                number = builder.toString().take(10)

                            } else {

                                val filtered = input.filter { it.isDigit() || it == ' ' }
                                val digitCount = filtered.count { it.isDigit() }

                                if (digitCount <= maxDigits) {
                                    number = filtered
                                }
                            }
                        },
                        label = { Text("Nummer", color = Color.White) },
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        textStyle = LocalTextStyle.current.copy(fontSize = 20.sp, color = Color.White),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (mode == CheckMode.BIC) KeyboardType.Ascii else KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                val cleaned = number.filter { it.isLetterOrDigit() }
                                checkDigit = when (mode) {
                                    CheckMode.UIC ->
                                        if (cleaned.isNotBlank()) calculateCheckDigit(cleaned) else null
                                    CheckMode.IMO -> calculateImoCheckDigit(cleaned)
                                    CheckMode.BIC -> calculateBicCheckDigit(cleaned)
                                }
                                focusManager.clearFocus()
                            }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = fieldColor,
                            unfocusedContainerColor = fieldColor,
                            disabledContainerColor = fieldColor,
                            focusedLabelColor = Color.White,
                            focusedBorderColor = Color.White,
                            cursorColor = Color.White
                        )
                    )

                    OutlinedTextField(
                        value = checkDigit?.toString() ?: "",
                        onValueChange = {},
                        label = { Text("Prüfziffer", color = Color.White) },
                        enabled = false,
                        modifier = Modifier
                            .width(100.dp)
                            .clickable {
                                val textToCopy = when (mode) {
                                    CheckMode.UIC -> "${number.trim()}-${checkDigit ?: ""}"
                                    CheckMode.IMO -> "IMO ${number.filter { it.isDigit() }}${checkDigit ?: ""}"
                                    CheckMode.BIC -> {
                                        val raw = number.filter { it.isLetterOrDigit() }.uppercase()
                                        val formatted =
                                            if (raw.length > 4) raw.substring(0, 4) + " " + raw.substring(4)
                                            else raw

                                        "$formatted${checkDigit ?: ""}"
                                    }                                }
                                clipboardManager.setText(AnnotatedString(textToCopy))
                            },
                        textStyle = LocalTextStyle.current.copy(color = Color.White, fontSize = 20.sp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = fieldColor,
                            unfocusedContainerColor = fieldColor,
                            disabledContainerColor = fieldColor,
                            focusedBorderColor = Color.White,
                            focusedLabelColor = Color.White,
                            cursorColor = Color.White
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        val cleaned = number.filter { it.isLetterOrDigit() }
                        checkDigit = when (mode) {
                            CheckMode.UIC ->
                                if (cleaned.isNotBlank()) calculateCheckDigit(cleaned) else null
                            CheckMode.IMO -> calculateImoCheckDigit(cleaned)
                            CheckMode.BIC -> calculateBicCheckDigit(cleaned)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldButton,
                        contentColor = Color.Black
                    )
                ) {
                    Text("Prüfziffer berechnen")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // -----------
            // Kürzel aller Art
            // -----------
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(hintergrundFarbe, RoundedCornerShape(8.dp))
                    .padding(16.dp)
            ) {
                Text("Kürzel aller Art", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = ausgewaehlt,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Art des Kürzels", color = Color.White) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = Color.White,
                            unfocusedLabelColor = Color.White,
                            focusedTrailingIconColor = Color.White,
                            unfocusedTrailingIconColor = Color.White,
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color.White,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        kuerzelEintraege.forEach { eintrag ->
                            when (eintrag) {
                                is KuerzelEintrag.Option -> DropdownMenuItem(
                                    text = { Text(eintrag.text) },
                                    onClick = {
                                        ausgewaehlt = eintrag.text
                                        expanded = false
                                    }
                                )

                                is KuerzelEintrag.Header -> Text(
                                    text = eintrag.title,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(
                                        start = 12.dp,
                                        top = 8.dp,
                                        bottom = 4.dp
                                    ),
                                    color = Color.Gray
                                )

                                is KuerzelEintrag.Divider -> HorizontalDivider(
                                    thickness = 2.dp,
                                    color = Color.DarkGray
                                )
                            }
                        }
                    }
                }

                Text(
                    text = mapOf(
                        "\uD83C\uDF0F Länderkürzel Kfz/Ländercode Bahn" to "1 bis 3 Buchstaben",
                        "🇩🇪 D Deutschland" to "Ersten 1 bis 3 Buchstaben (oder Zahlen bei Diplomaten)",
                        "🇦🇹 A Österreich" to "Ersten 1 bis 2 Buchstaben auf dem Kennzeichen",
                        "🇨🇭 CH Schweiz" to "Ersten beiden Buchstaben auf dem Kennzeichen",
                        "🇫🇷 F Frankreich" to "Zwei Zahlen, rechts am Kennzeichen",
                        "\uD83C\uDDEE\uD83C\uDDF9 I Italien" to "2 Buchstaben im Kreis ganz rechts (nur freiwillige Angabe)",
                        "\uD83C\uDDEE\uD83C\uDDF9 I Italien (nur Diplomaten)" to "Letzten 2 Buchstaben",
                        "🇵🇱 PL Polen" to "Ersten 2 bis 3 Buchstaben auf dem Kennzeichen",
                        "🇨🇿 CZ Tschechien" to "Erster Buchstabe auf dem Kennzeichen (davor steht eine Zahl)",
                        "🇸🇰 SK Slowakei (bis 2022)" to "Ersten beiden Buchstaben auf dem Kennzeichen",
                        "🇸🇮 SLO Slowenien" to "Ersten beiden Buchstb. auf dem Kennz. (2 Zahlen beim Militär)",
                        "🇭🇷 HR Kroatien" to "Ersten beiden Buchstaben auf dem Kennzeichen",
                        "🇧🇬 BG Bulgarien" to "Ersten 1 bis 2 Buchstb. auf dem Kennz. (2 Zahlen für Diplomaten)",
                        "\uD83C\uDDF7\uD83C\uDDF8 SRB Serbien" to "Ersten beiden Buchstaben dem Kennz. (2-3 Zahlen für Diplomaten)",
                        "🇽🇰 RKS Kosovo" to "Ersten beiden Zahlen auf dem Kennzeichen (01-07)",
                        "\uD83C\uDDF2\uD83C\uDDEA MNE Montenegro" to "Ersten beiden Buchstaben auf dem Kennzeichen",
                        "🇺🇦 UA Ukraine" to "Ersten beiden Buchstb. auf dem Kennz. (3 Zahlen für Diplomaten)",
                        "🇧🇾 BY Belarus" to "Eine Zahl von 0 bis 7, letzte Ziffer auf dem Kennzeichen",
                        "\uD83C\uDDF2\uD83C\uDDF0 NMK Nordmazedonien" to "Ersten beiden Buchstaben auf dem Kennzeichen",
                        "🇬🇧 GB Großbritannien" to "Ersten beiden Buchstaben auf dem Kennzeichen",
                        "🇬🇧 NI Nordirland" to "Ersten beiden Buchstaben auf dem Kennzeichen",
                        "\uD83C\uDDEE\uD83C\uDDEA IRL Irland" to "1-2 Buchstaben zwischen zwei Zahlenpaaren",
                        "🇳🇴 N Norwegen" to "Ersten beiden Buchstaben auf dem Kennz. (selten 1 Buchstb.)",

                        "🇷🇺 RUS Russland" to "1 bis 3 Zahlen, rechts am Kennzeichen",
                        "🇹🇷 TR Türkei" to "Ersten beiden Zahlen auf dem Kennzeichen",
                        "\uD83C\uDDFA\uD83C\uDDFF UZ Usbekistan" to "2 Zahlen (01-99) getrennt vom Rest",
                        "\uD83C\uDDF9\uD83C\uDDF2 TM Turkmenistan" to "Letzten 2 Buchstaben auf dem Kennzeichen",
                        "\uD83C\uDDF2\uD83C\uDDF2 MYA Myanmar" to "Oberen 3 Buchstaben auf dem Kennzeichen",
                        "\uD83C\uDDF1\uD83C\uDDF0 CL Sri Lanka" to "Zwei verkleinerte Buchstaben",

                        "\uD83C\uDDEC\uD83C\uDDED GH Ghana" to "Ersten beiden Buchstaben auf dem Kennzeichen",
                        "\uD83C\uDDF3\uD83C\uDDE6 NAM Namibia" to "Letzten 1-2 Buchstaben auf dem Kennzeichen",
                        "\uD83C\uDDF3\uD83C\uDDEA RN Niger" to "Erste Zahl auf dem Kennzeichen (1-8)",
                        "\uD83C\uDDF2\uD83C\uDDEC RM Madagaskar" to "Erster Buchstabe nach den 4 Zahlen",
                        "\uD83C\uDDFF\uD83C\uDDE6 ZA Südafrika" to "Letzten 1-2 Buchstaben",

                        "\uD83C\uDDFA\uD83C\uDDF8 USA Idaho" to "Ersten 1-3 alphanumerischen Zeichen auf dem Kennzeichen",
                        "\uD83C\uDDFA\uD83C\uDDF8 USA Indiana (bis 2012)" to "Ersten 1-2 Zahlen auf dem Kennzeichen",
                        "\uD83C\uDDFA\uD83C\uDDF8 USA Kansas" to "2 Buchstaben oben links",
                        "\uD83C\uDDFA\uD83C\uDDF8 USA Montana" to "Ersten 1-2 Zahlen auf dem Kennzeichen",
                        "\uD83C\uDDFA\uD83C\uDDF8 USA Nebraska" to "Ersten 1-2 Zahlen auf dem Kennzeichen",
                        "\uD83C\uDDFA\uD83C\uDDF8 USA South Dakota" to "Ersten 1-2 Zahlen auf dem Kennzeichen",
                        "\uD83C\uDDFA\uD83C\uDDF8 USA Wyoming" to "Ersten 1-2 Zahlen auf dem Kennzeichen",

                        "\uD83C\uDDEA\uD83C\uDDE8 EC Ecuador" to "Erster Buchstabe auf dem Kennzeichen",
                        "\uD83C\uDDF5\uD83C\uDDEA PE Peru" to "Erster Buchstabe auf dem Kennzeichen",
                        "\uD83C\uDDE7\uD83C\uDDF7 BR Brasilien" to "2 Buchstaben für den Bundesstaat in klein ganz oben",

                        "✈\uFE0F Luftfahrzeugkz. Länderkürzel" to "Ersten 1 bis 4 alphanumerischen Zeichen",
                        "✈\uFE0F IATA-Flughafencodes (unvollständig)" to "Kürzel des Flughafens mit 3 Buchstaben",
                        "⛵\uFE0F Präfixe ziviler Schifffahrt" to "2-3 Buchstaben vor dem Schiffsnamen",
                        "⛵\uFE0F Präfixe milit./hoheitl. Schifffahrt" to "2-6 Buchstaben vor dem Schiffsnamen",
                        "⛵\uFE0F Schiffskennzeichen Deutschland" to "1 bis 3 Buchstaben",
                        "⛵\uFE0F Bootskennzeichen Kroatien" to "2 Buchstaben",
                        "⛵\uFE0F Eisklassen für Eisbrecher" to "Unterschiedlich Lang, u. A. PC 1-PC 7",
                        "\uD83D\uDE89 Code Austauschverfahren" to "Erstes Zahlenpaar im UIC-Code",
                        "\uD83D\uDE89 UIC-Ländercode" to "Zweites Zahlenpaar im UIC-Code",
                        "\uD83D\uDEE0\uFE0F Zweiwege-Kategorien" to "Kategorien 1-3, 8-9C",
                        "⚠\uFE0F Gefahrgutnummern" to "Oberen 2-3 Zahlen (teils ein X vorangestellt) oranger Warntafeln",
                        "⚠\uFE0F UN-Nummern" to "Unteren 4 Zahlen der orangen Warntafel"
                    )[ausgewaehlt] ?: "",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 4.dp)
                )

                fun findeErgebnis(ausgewaehlt: String, suchbegriff: String): String {
                    val ergebnis = when (ausgewaehlt) {
                        "\uD83C\uDF0F Länderkürzel Kfz/Ländercode Bahn" -> {
                            val text = laenderKfz[suchbegriff]
                            val emoji = laenderKfzEmoji[suchbegriff]

                            if (text != null) {
                                if (emoji != null) "$text $emoji" else text
                            } else null
                        }
                        "🇩🇪 D Deutschland" -> dKfz[suchbegriff]
                        "🇦🇹 A Österreich" -> aKfz[suchbegriff]
                        "🇨🇭 CH Schweiz" -> chKfz[suchbegriff]
                        "🇫🇷 F Frankreich" -> fKfz[suchbegriff]
                        "\uD83C\uDDEE\uD83C\uDDF9 I Italien" -> iKfz[suchbegriff]
                        "\uD83C\uDDEE\uD83C\uDDF9 I Italien (nur Diplomaten)" -> iCDKfz[suchbegriff]
                        "🇵🇱 PL Polen" -> plKfz[suchbegriff]
                        "🇨🇿 CZ Tschechien" -> czKfz[suchbegriff]
                        "🇸🇰 SK Slowakei (bis 2022)" -> skKfz[suchbegriff]
                        "🇸🇮 SLO Slowenien" -> sloKfz[suchbegriff]
                        "🇭🇷 HR Kroatien" -> hrKfz[suchbegriff]
                        "🇧🇬 BG Bulgarien" -> bgKfz[suchbegriff]
                        "\uD83C\uDDF7\uD83C\uDDF8 SRB Serbien" -> srbKfz[suchbegriff]
                        "🇽🇰 RKS Kosovo" -> rksKfz[suchbegriff]
                        "\uD83C\uDDF2\uD83C\uDDEA MNE Montenegro" -> mneKfz[suchbegriff]
                        "🇺🇦 UA Ukraine" -> uaKfz[suchbegriff]
                        "🇧🇾 BY Belarus" -> byKfz[suchbegriff]
                        "\uD83C\uDDF2\uD83C\uDDF0 NMK Nordmazedonien" -> nmkKfz[suchbegriff]
                        "🇬🇧 GB Großbritannien" -> gbKfz[suchbegriff]
                        "🇬🇧 NI Nordirland" -> nirKfz[suchbegriff]
                        "\uD83C\uDDEE\uD83C\uDDEA IRL Irland" -> irlKfz[suchbegriff]
                        "🇳🇴 N Norwegen" -> nKfz[suchbegriff]

                        "🇷🇺 RUS Russland" -> rusKfz[suchbegriff]
                        "🇹🇷 TR Türkei" -> trKfz[suchbegriff]
                        "\uD83C\uDDFA\uD83C\uDDFF UZ Usbekistan" -> uzKfz[suchbegriff]
                        "\uD83C\uDDF9\uD83C\uDDF2 TM Turkmenistan" -> tmKfz[suchbegriff]
                        "\uD83C\uDDF2\uD83C\uDDF2 MYA Myanmar" -> myaKfz[suchbegriff]
                        "\uD83C\uDDF1\uD83C\uDDF0 CL Sri Lanka" -> clKfz[suchbegriff]

                        "\uD83C\uDDEC\uD83C\uDDED GH Ghana" -> ghKfz[suchbegriff]
                        "\uD83C\uDDF3\uD83C\uDDE6 NAM Namibia" -> namKfz[suchbegriff]
                        "\uD83C\uDDF3\uD83C\uDDEA RN Niger" -> rnKfz[suchbegriff]
                        "\uD83C\uDDF2\uD83C\uDDEC RM Madagaskar" -> rmKfz[suchbegriff]
                        "\uD83C\uDDFF\uD83C\uDDE6 ZA Südafrika" -> zaKfz[suchbegriff]

                        "\uD83C\uDDFA\uD83C\uDDF8 USA Idaho" -> usaIdahoKfz[suchbegriff]
                        "\uD83C\uDDFA\uD83C\uDDF8 USA Indiana (bis 2012)" -> usaIndianaKfz[suchbegriff]
                        "\uD83C\uDDFA\uD83C\uDDF8 USA Kansas" -> usaKansasKfz[suchbegriff]
                        "\uD83C\uDDFA\uD83C\uDDF8 USA Montana" -> usaMontanaKfz[suchbegriff]
                        "\uD83C\uDDFA\uD83C\uDDF8 USA Nebraska" -> usaNebraskaKfz[suchbegriff]
                        "\uD83C\uDDFA\uD83C\uDDF8 USA South Dakota" -> usaSouthDakotaKfz[suchbegriff]
                        "\uD83C\uDDFA\uD83C\uDDF8 USA Wyoming" -> usaWyomingKfz[suchbegriff]

                        "\uD83C\uDDEA\uD83C\uDDE8 EC Ecuador" -> ecKfz[suchbegriff]
                        "\uD83C\uDDF5\uD83C\uDDEA PE Peru" -> peKfz[suchbegriff]
                        "\uD83C\uDDE7\uD83C\uDDF7 BR Brasilien" -> brKfz[suchbegriff]

                        "✈\uFE0F Luftfahrzeugkz. Länderkürzel" -> {
                            val text = luftfzKz[suchbegriff]
                            val emoji = luftfzKzEmoji[suchbegriff]

                            if (text != null) {
                                if (emoji != null) "$text $emoji" else text
                            } else null
                        }
                        "✈\uFE0F IATA-Flughafencodes (unvollständig)" -> iataKz[suchbegriff]
                        "⛵\uFE0F Präfixe ziviler Schifffahrt" -> prefixShipzivil[suchbegriff]
                        "⛵\uFE0F Präfixe milit./hoheitl. Schifffahrt" -> prefixShipmarine[suchbegriff]
                        "⛵\uFE0F Schiffskennzeichen Deutschland" -> dBoot[suchbegriff]
                        "⛵\uFE0F Bootskennzeichen Kroatien" -> hrBoot[suchbegriff]
                        "⛵️ Eisklassen für Eisbrecher" ->
                            eisklassen.entries.firstOrNull {
                                it.key.equals(suchbegriff, ignoreCase = true)
                            }?.value
                        "\uD83D\uDE89 Code Austauschverfahren" -> uicBauart[suchbegriff]
                        "\uD83D\uDE89 UIC-Ländercode" -> uicLand[suchbegriff]
                        "\uD83D\uDEE0\uFE0F Zweiwege-Kategorien" -> zweiwegeKz[suchbegriff]
                        "⚠\uFE0F Gefahrgutnummern" -> gefahrgutnummern[suchbegriff]
                        "⚠\uFE0F UN-Nummern" -> unnummern[suchbegriff]
                        else -> null
                    }
                    return ergebnis ?: "Nichts gefunden"
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = suchbegriff,
                        onValueChange = { neuerWert ->
                            suchbegriff = if (suchbegriffGesucht) {
                                suchbegriffGesucht = false
                                neuerWert.takeLast(1).uppercase()
                            } else {
                                neuerWert.uppercase()
                            }
                        },
                        label = { Text("Kürzel") },
                        modifier = Modifier.weight(3f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions.Default.copy(
                            imeAction = ImeAction.Search
                        ),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                suchergebnis = findeErgebnis(ausgewaehlt, suchbegriff)
                                suchbegriffGesucht = true
                                focusManager.clearFocus()
                            }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = Color.White,
                            focusedLabelColor = Color.LightGray,
                            unfocusedLabelColor = Color.Gray,
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color.Gray,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )

                    Button(
                        onClick = {
                            suchergebnis = findeErgebnis(ausgewaehlt, suchbegriff)
                            suchbegriffGesucht = true
                            focusManager.clearFocus()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldButton,
                            contentColor = Color.Black,
                            disabledContainerColor = GoldButton,
                            disabledContentColor = Color.Black
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Suchen"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                val context = LocalContext.current
                val clipboardManager = LocalClipboardManager.current

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(4.dp))
                        .border(1.dp, Color.White, RoundedCornerShape(4.dp))
                        .padding(16.dp)
                        .horizontalScroll(rememberScrollState())
                        .clickable {
                            suchergebnis?.let {
                                clipboardManager.setText(
                                    AnnotatedString("$suchbegriff = $it")
                                )
                            }
                        }
                ) {
                    Text(
                        text = suchergebnis ?: "",
                        color = Color.Black,
                        maxLines = 2,
                        minLines = 2
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val clipboardManager = LocalClipboardManager.current
            var input by rememberSaveable { mutableStateOf("") }

            fun strikethrough(text: String): String =
                text.map { "$it\u0336" }.joinToString("")

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(hintergrundFarbe, RoundedCornerShape(8.dp))
                    .padding(16.dp)
            ) {
                Text("Durchgestrichene Linien", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it.filter { c -> c.isDigit() }.take(6) },
                        label = { Text("Zahl eingeben") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = Color.White,
                            focusedLabelColor = Color.LightGray,
                            unfocusedLabelColor = Color.Gray,
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color.Gray,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(enabled = input.isNotBlank()) {
                                clipboardManager.setText(AnnotatedString(strikethrough(input)))
                            }
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (input.isNotBlank()) {
                            Text(
                                text = strikethrough(input),
                                fontSize = 24.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                if (input.isNotBlank()) {

                    val lineValue = strikethrough(input)

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Durchgestrichene Liniennummer einfügen in:")
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {

                        fun navigateWithLine(route: String) {
                            navController.currentBackStackEntry
                                ?.savedStateHandle
                                ?.set("liniennummer", lineValue)

                            navController.navigate(route)
                        }

                        Column {

                            Text(
                                text = "• Passagierschiffe",
                                modifier = Modifier
                                    .clickable { navigateWithLine(NavRoute.Menu.Schiffe.route) }
                            )

                            Text(
                                text = "• Passagierzüge",
                                modifier = Modifier
                                    .clickable { navigateWithLine(NavRoute.Menu.Eisenbahn.route) }
                            )

                            Text(
                                text = "• Städtischer SPNV",
                                modifier = Modifier
                                    .clickable { navigateWithLine(NavRoute.Menu.Stadtverkehr.route) }
                            )

                            Text(
                                text = "• Busse",
                                modifier = Modifier
                                    .clickable { navigateWithLine(NavRoute.Menu.Busse.route) }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))

            GrossseglerKonfigurator()
        }
    }
}

// BIC-Prüfzifferberechnung
fun calculateBicCheckDigit(input: String): Int {
    if (input.length < 10) return -1

    val letters = input.substring(0, 4) // 3 Buchstaben Owner + 1 Buchstabe Typ
    val digits = input.substring(4, 10) // 6 Ziffern

    // Buchstabenwerte nach ISO 6346: A=10 … Z=38
    fun charToBicValue(c: Char): Int = when (c.uppercaseChar()) {
        'A' -> 10; 'B' -> 12; 'C' -> 13; 'D' -> 14; 'E' -> 15
        'F' -> 16; 'G' -> 17; 'H' -> 18; 'I' -> 19; 'J' -> 20
        'K' -> 21; 'L' -> 23; 'M' -> 24; 'N' -> 25; 'O' -> 26
        'P' -> 27; 'Q' -> 28; 'R' -> 29; 'S' -> 30; 'T' -> 31
        'U' -> 32; 'V' -> 34; 'W' -> 35; 'X' -> 36; 'Y' -> 37; 'Z' -> 38
        else -> c.digitToIntOrNull() ?: 0
    }

    // Alle Zeichen in Werte umwandeln
    val values = letters.map { charToBicValue(it) } + digits.map { it.digitToInt() }

    // Gewichtung: 2^0, 2^1, 2^2 … 2^9
    val weighted = values.mapIndexed { index, v -> v * (2.0.pow(index.toDouble())).toInt() }

    val sum = weighted.sum()
    val remainder = sum % 11

    // Prüfziffer = Rest, 10 wird zu 0
    return if (remainder == 10) 0 else remainder
}