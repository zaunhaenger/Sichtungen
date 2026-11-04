package com.example.sichtungen.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

data class FarbOption(
    val name: String,
    val color: Color? = null,
    val brush: Brush? = null,
)

object Lackfarben {

    val alle = listOf(
        FarbOption("Weiß", Color.White),
        FarbOption("Hellgrau", Color(0xFFD3D3D3)),
        FarbOption("Grau", Color.Gray),
        FarbOption("Dunkelgrau", Color(0xFF424242)),
        FarbOption("Schwarz", Color.Black),

        FarbOption("Hellrot", Color(0xFFFF8A80)),
        FarbOption("Rot", Color.Red),
        FarbOption("Dunkelrot", Color(0xFF8B0000)),

        FarbOption("Hellrosa", Color(0xFFFFCDD2)),
        FarbOption("Rosa", Color(0xFFFFC0CB)),
        FarbOption("Pink", Color(0xFFE91E63)),
        FarbOption("Magenta", Color(0xFFD500F9)),

        FarbOption("Hellorange", Color(0xFFFFCC80)),
        FarbOption("Orange", Color(0xFFFF9800)),
        FarbOption("Dunkelorange", Color(0xFFE65100)),

        FarbOption("Hellgelb", Color(0xFFFFF59D)),
        FarbOption("Gelb", Yellow),
        FarbOption("Dunkelgelb", Color(0xFFF9A825)),

        FarbOption("Hellgrün", Color(0xFFA5D6A7)),
        FarbOption("Grün", Color(0xFF4CAF50)),
        FarbOption("Dunkelgrün", Color(0xFF1B5E20)),

        FarbOption("Helltürkis", Color(0xFF80DEEA)),
        FarbOption("Türkis", Color(0xFF00BCD4)),
        FarbOption("Dunkeltürkis", Color(0xFF006064)),

        FarbOption("Hellblau", Color(0xFF81D4FA)),
        FarbOption("Blau", Color.Blue),
        FarbOption("Dunkelblau", Color(0xFF0D47A1)),
        FarbOption("Marineblau", Color(0xFF001F54)),

        FarbOption("Helllila", Color(0xFFE1BEE7)),
        FarbOption("Lila", Color(0xFF9C27B0)),
        FarbOption("Dunkellila", Color(0xFF4A148C)),

        FarbOption("Hellbraun", Color(0xFFBC8F6F)),
        FarbOption("Braun", Brown),
        FarbOption("Dunkelbraun", Color(0xFF4E342E)),

        FarbOption("Creme", Color(0xFFFFFDD0)),
        FarbOption("Beige", Color(0xFFF5F5DC)),
        FarbOption("Sand", Color(0xFFF4A460)),
        FarbOption("Ocker", Color(0xFFCC9900)),

        FarbOption(
            "Gold",
            brush = Brush.linearGradient(
                listOf(
                    Color(0xFF7A5C00),
                    Color(0xFFFFE082),
                    Color(0xFFC2A400),
                    Color(0xFFFFF59D)
                )
            )
        ),

        FarbOption(
            "Silber",
            brush = Brush.linearGradient(
                listOf(
                    Color(0xFF7F7F7F),
                    Color(0xFFF5F5F5),
                    Color(0xFFC0C0C0),
                    Color(0xFFE0E0E0)
                )
            )
        ),

        FarbOption(
            "Unlackiert",
            brush = Brush.linearGradient(
                listOf(
                    Color(0xFF8C8C8C),
                    Color(0xFFB0B0B0),
                    Color(0xFFD0D0D0)
                )
            )
        ),

        FarbOption(
            "Rost",
            brush = Brush.linearGradient(
                listOf(
                    Color(0xFF4E342E),
                    Color(0xFF8D4B20),
                    Color(0xFFB65A1C),
                    Color(0xFF6D3B24)
                )
            )
        )
    )
}

@Composable
fun ColorPalettePicker(
    selectedColors: SnapshotStateList<String>,
    hersteller: String,
    betreiber: String,
    onSelectionChanged: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var farbeDialog by remember { mutableStateOf<FarbOption?>(null) }
    var ausgewaehlteVariante by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Lackierung") },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fertig", color = Color.Black)
            }
        },

        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Text(
                    "Farben",
                    style = MaterialTheme.typography.titleMedium
                )

                LazyVerticalGrid(
                    modifier = Modifier.height(240.dp),
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    items(Lackfarben.alle) { farbe ->

                        val ausgewählt = farbe.name in selectedColors

                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .then(
                                    if (farbe.color != null)
                                        Modifier.background(farbe.color)
                                    else
                                        Modifier.background(brush = farbe.brush!!)
                                )
                                .border(
                                    if (ausgewählt) 3.dp else 1.dp,
                                    if (ausgewählt)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        Color.Gray,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {

                                    if (ausgewählt) {
                                        selectedColors.remove(farbe.name)
                                        selectedColors.remove("${farbe.name} Matt")
                                        selectedColors.remove("${farbe.name} Hochglanz")
                                        onSelectionChanged(selectedColors)
                                        return@clickable
                                    }

                                    if (farbe.name == "Rost" || farbe.name == "Unlackiert") {
                                        selectedColors.add(farbe.name)
                                        onSelectionChanged(selectedColors)
                                    } else {
                                        farbeDialog = farbe
                                        ausgewaehlteVariante = farbe.name
                                    }
                                },

                            contentAlignment = Alignment.Center
                        ) {
                            if (ausgewählt) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = if (farbe.color?.luminance() ?: 0f < 0.5f)
                                        Color.White
                                    else
                                        Color.Black
                                )
                            }
                        }
                    }
                }

                Text(
                    "Lackierungsart",
                    style = MaterialTheme.typography.titleMedium
                )

                val betreiberPrefix = if (betreiber.isNotBlank()) "$betreiber-" else ""
                val herstellerPrefix = if (hersteller.isNotBlank()) "$hersteller-" else ""

                val lackierungen = listOf(
                    "${herstellerPrefix}Werkslackierung",
                    "${betreiberPrefix}Standardlackierung",
                    "${betreiberPrefix}Sonderlackierung",
                    "${betreiberPrefix}Retrolackierung",
                    "Erlkönig"
                )

                lackierungen.forEach { name ->

                    val ausgewählt = name in selectedColors

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {

                                selectedColors.removeAll(lackierungen.toSet())

                                if (!ausgewählt) {
                                    selectedColors.add(name)
                                }

                                onSelectionChanged(selectedColors)
                            }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (ausgewählt) "✓" else "",
                            modifier = Modifier.width(20.dp),
                            color = Color.Black
                        )

                        Text(
                            text = name,
                            color = Color.Black
                        )
                    }
                }
            }
        }
    )
    farbeDialog?.let { farbe ->

        AlertDialog(
            onDismissRequest = { farbeDialog = null },

            title = {
                Text(farbe.name)
            },

            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    listOf(
                        farbe.name,
                        "${farbe.name} Matt",
                        "${farbe.name} Hochglanz"
                    ).forEach { variante ->

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    ausgewaehlteVariante = variante
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            val radioColor = when (farbe.name) {
                                "Gold" -> Color(0xFFC9A227)
                                "Silber" -> Color(0xFFC0C0C0)
                                "Rost" -> Color(0xFF8D4B20)
                                "Unlackiert" -> Color(0xFF9E9E9E)
                                else -> farbe.color ?: Color.Black
                            }

                            RadioButton(
                                selected = ausgewaehlteVariante == variante,
                                onClick = { ausgewaehlteVariante = variante },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = radioColor,
                                    unselectedColor = Color.Gray
                                )
                            )
                            Text(variante)
                        }
                    }
                }
            },

            confirmButton = {
                TextButton(
                    onClick = {

                        selectedColors.remove(farbe.name)
                        selectedColors.remove("${farbe.name} Matt")
                        selectedColors.remove("${farbe.name} Hochglanz")

                        selectedColors.add(ausgewaehlteVariante)

                        onSelectionChanged(selectedColors)

                        farbeDialog = null
                    }
                ) {
                    Text("OK", color = Color.Black)
                }
            },

            dismissButton = {
                TextButton(
                    onClick = { farbeDialog = null }
                ) {
                    Text("Abbrechen", color = Color.Black)
                }
            }
        )
    }
}