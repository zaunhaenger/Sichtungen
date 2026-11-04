package com.example.sichtungen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sichtungen.ui.theme.TealLight
import kotlin.collections.plus

enum class SegelArt {
    RAH,        // quer (rechteckig)
    SCHRAT      // längs (dreieckig / trapez)
}

data class MastConfig(
    val hoeheIndex: Int = 0,
    val segel: Set<SegelArt> = emptySet(),
    val istHoechster: Boolean = false
)

val segelButtons = listOf(
    SegelArt.RAH to "Rahsegel",
    SegelArt.SCHRAT to "Schratsegel"
)

data class GrossseglerConfig(
    val masts: List<MastConfig> = listOf(MastConfig()),
    val rumpfBeschreibung: String = ""
)

fun bestimmeSchiffstyp(
    config: GrossseglerConfig,
    nurBoot: Boolean
): List<String> {

    if (config.masts.none { it.istHoechster }) {
        return config.masts.indices.flatMap { index ->
            val testConfig = config.copy(
                masts = config.masts.mapIndexed { i, mast ->
                    mast.copy(istHoechster = i == index)
                }
            )
            bestimmeSchiffstyp(testConfig, nurBoot)
        }.distinct().sorted()
    }

    val mastCount = config.masts.size

    fun MastConfig.hatRah() =
        segel.isEmpty() || segel.contains(SegelArt.RAH)

    fun MastConfig.hatSchrat() =
        segel.isEmpty() || segel.contains(SegelArt.SCHRAT)

    fun MastConfig.hatNurRah() =
        (segel.isEmpty() || segel.contains(SegelArt.RAH)) &&
                !segel.contains(SegelArt.SCHRAT)

    fun MastConfig.hatNurSchrat() =
        (segel.isEmpty() || segel.contains(SegelArt.SCHRAT)) &&
                !segel.contains(SegelArt.RAH)

    val erster = config.masts.getOrNull(0)
    val zweiter = config.masts.getOrNull(1)
    val letzter = config.masts.lastOrNull()

    val genauEinHoechster =
        config.masts.count { it.istHoechster } == 1

    val typen = buildList {

        if (!nurBoot &&
            mastCount >= 2 &&
            config.masts.all { it.hatNurSchrat() } &&
            genauEinHoechster &&
            config.masts.last().istHoechster
        ) add("Schoner")

        if (!nurBoot &&
            mastCount >= 2 &&
            config.masts.all { it.hatSchrat() } &&
            config.masts.any { it.segel.contains(SegelArt.RAH) } &&
            genauEinHoechster &&
            config.masts.last().istHoechster
        ) add("Rahschoner")

        if (!nurBoot &&
            mastCount == 2 &&
            genauEinHoechster &&
            zweiter?.istHoechster == true &&
            erster?.hatNurRah() == true &&
            zweiter.hatRah() &&
            zweiter.hatSchrat()
        ) {
            add("Brigg")
            add("Schnau")
        }

        if (!nurBoot &&
            mastCount == 2 &&
            genauEinHoechster &&
            zweiter?.istHoechster == true &&
            erster?.hatNurRah() == true &&
            zweiter.hatNurSchrat()
        ) add("Brigantine")

        if (!nurBoot &&
            mastCount >= 3 &&
            config.masts.all { it.hatNurRah() }
        ) add("Vollschiff")

        if (!nurBoot &&
            mastCount >= 3 &&
            config.masts.dropLast(1).all { it.hatRah() } &&
            letzter?.hatNurSchrat() == true
        ) add("Bark")

        if (!nurBoot &&
            mastCount >= 3 &&
            erster?.hatRah() == true &&
            config.masts.drop(1).all { it.hatNurSchrat() }
        ) add("Barkentine")

        if (nurBoot &&
            mastCount == 1 &&
            config.masts.all { it.hatNurSchrat() }
        ) add("Slup")

        if (nurBoot &&
            mastCount == 2 &&
            genauEinHoechster &&
            erster?.istHoechster == true &&
            config.masts.all { it.hatNurSchrat() }
        ) {
            add("Ketsch")
            add("Yawl")
        }
    }

    return typen
}

fun findeGlossarBegriff(name: String): GlossaryTerm? {
    return glossaryTerms.find { it.title.equals(name, ignoreCase = true) }
}

@Composable
fun GrossseglerKonfigurator() {
    var config by remember {
        mutableStateOf(
            GrossseglerConfig(
                masts = listOf(
                    MastConfig(),          // Mast 1
                    MastConfig()           // Mast 2
                )
            )
        )
    }

    var bugsprietAktiv by remember { mutableStateOf(false) }
    var selectedGlossaryTerm by remember { mutableStateOf<GlossaryTerm?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0x10FFFFFF), RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Text("Großsegler-Konfigurator", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))

        // Bugspriet Toggle
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = bugsprietAktiv,
                onCheckedChange = { bugsprietAktiv = it },
                colors = CheckboxDefaults.colors(
                    uncheckedColor = Color.Gray
                )
            )
            Text("Nur ein Segelboot")
        }

        Spacer(Modifier.height(12.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            itemsIndexed(config.masts) { index, mast ->
                val mastName = "Mast ${index + 1}"

                Column(
                    modifier = Modifier
                        .widthIn(max = 140.dp)
                        .background(Color(0x20FFFFFF), RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = mastName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(4.dp))

                    // Checkbox und Segelbuttons bleiben hier wie gehabt
                    Checkbox(
                        checked = mast.istHoechster,
                        onCheckedChange = { checked ->
                            config = config.copy(
                                masts = config.masts.mapIndexed { i, m ->
                                    when {
                                        i == index && checked -> m.copy(istHoechster = true)
                                        checked -> m.copy(istHoechster = false)
                                        i == index -> m.copy(istHoechster = false)
                                        else -> m
                                    }
                                }
                            )
                        },
                        colors = CheckboxDefaults.colors(
                            uncheckedColor = Color.Gray,
                        )
                    )
                    Text("Höchster Mast")

                    Spacer(Modifier.height(8.dp))

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        segelButtons.forEach { (art, label) ->
                            val isSelected = art in mast.segel
                            Button(
                                onClick = {
                                    config = config.copy(
                                        masts = config.masts.mapIndexed { i, m ->
                                            if (i == index) {
                                                if (isSelected)
                                                    m.copy(segel = m.segel - art)
                                                else
                                                    m.copy(segel = m.segel + art)
                                            } else m
                                        }
                                    )
                                },
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) TealLight
                                    else MaterialTheme.colorScheme.primary
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(label)
                            }
                        }
                    }
                }
            }
        }

// Buttons zum Hinzufügen/Entfernen der Masten unterhalb der LazyRow
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            IconButton(
                onClick = {
                    config = config.copy(
                        masts = config.masts.dropLast(1)
                    )
                },
                enabled = config.masts.size > 1
            ) {
                Icon(
                    Icons.Default.Remove,
                    contentDescription = "Mast entfernen",
                    tint = if (config.masts.size > 1) Color.White else Color.Gray
                )
            }

            IconButton(
                onClick = {
                    config = config.copy(
                        masts = config.masts + MastConfig()
                    )
                },
                enabled = config.masts.size < 7
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Mast hinzufügen",
                    tint = if (config.masts.size < 7) Color.White else Color.Gray
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Schiffstypen berechnen: Bugspriet zählt nicht
        val mastCount = config.masts.size

        // Schiffstypen berechnen: Bugspriet zählt nicht
        val typen = bestimmeSchiffstyp(
            GrossseglerConfig(
                masts = config.masts,
                rumpfBeschreibung = config.rumpfBeschreibung
            ),
            bugsprietAktiv
        )

// Mast-Bezeichnung
        val mastBezeichnung = when (mastCount) {
            1 -> "Einmaster"
            2 -> "Zweimaster"
            3 -> "Dreimaster"
            4 -> "Viermaster"
            5 -> "Fünfmaster"
            6 -> "Sechsmaster"
            7 -> "Siebenmaster"
            else -> "${mastCount}-Master"
        }

        Text("Mögliche $mastBezeichnung:", fontWeight = FontWeight.Bold)

        if (typen.isEmpty()) {
            Text("Keine Schiffstypen gefunden")
        } else {
            typen.forEach { typ ->

                Text(
                    text = "• $typ",
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedGlossaryTerm = findeGlossarBegriff(typ)
                        }
                        .padding(vertical = 2.dp)
                )
                 selectedGlossaryTerm?.let { term ->

                    androidx.compose.material3.AlertDialog(
                        onDismissRequest = { selectedGlossaryTerm = null },
                        confirmButton = {
                            IconButton(
                                onClick = { selectedGlossaryTerm = null }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Schließen",
                                    tint = Color.Black
                                )
                            }
                        },
                        title = {
                            Text(term.title)
                        },
                        text = {
                            Text(term.definition)
                        }
                    )
                }
            }
        }
    }
}