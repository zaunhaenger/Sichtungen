package com.example.sichtungen

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.booleanPreferencesKey
import kotlinx.coroutines.flow.first
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.navigation.NavController
import com.example.sichtungen.ui.theme.BrownButton
import com.example.sichtungen.ui.theme.CornflowerButton
import com.example.sichtungen.ui.theme.LavenderButton
import com.example.sichtungen.ui.theme.OliveButton
import com.example.sichtungen.ui.theme.OrangeButton
import com.example.sichtungen.ui.theme.SandButton
import com.example.sichtungen.ui.theme.SpacepurpleButton
import com.example.sichtungen.ui.theme.TealButton
import com.example.sichtungen.ui.theme.TrainRedButton

const val CATEGORY_KEY_PREFIX = "category_visible_"

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "category_prefs")

suspend fun saveCategoryVisibility(context: Context, category: String, visible: Boolean) {
    context.dataStore.edit { prefs ->
        prefs[booleanPreferencesKey(CATEGORY_KEY_PREFIX + category)] = visible
    }
}


suspend fun loadCategoryVisibility(context: Context): Map<String, Boolean> {
    val prefs = context.dataStore.data.first()

    val defaultAusgeblendet = setOf(
        "Aerostaten",
        "Trägerschiffe",
        "U-Boote",
        "Motorräder",
        "Fahrräder",
        "Panzer",
        "Raumfahrzeuge",
        "Achterbahnen",
        "Anderes"
        )

    return Kategorien.alle.associateWith { category ->
        prefs[booleanPreferencesKey(CATEGORY_KEY_PREFIX + category)]
            ?: (category !in defaultAusgeblendet)
    }
}

@Composable
fun VisibleCategories(
    navController: NavController,
    visibilityMap: Map<String, Boolean>,
    buttonColors: ButtonColors,
    goldButtonColors: ButtonColors,
    buttonHeight: Dp
) {
    val context = LocalContext.current

    val kategorieButtonColors = mapOf(
        "Passagierflüge" to ButtonDefaults.buttonColors(
            containerColor = CornflowerButton,
            contentColor = Color.Black
        ),
        "Frachtflüge" to ButtonDefaults.buttonColors(
            containerColor = CornflowerButton,
            contentColor = Color.Black
        ),
        "Arbeitsflüge" to ButtonDefaults.buttonColors(
            containerColor = CornflowerButton,
            contentColor = Color.Black
        ),
        "Drehflügler" to ButtonDefaults.buttonColors(
            containerColor = CornflowerButton,
            contentColor = Color.Black
        ),
        "Aerostaten" to ButtonDefaults.buttonColors(
            containerColor = CornflowerButton,
            contentColor = Color.Black
        ),
        "Passagierschiffe" to ButtonDefaults.buttonColors(
            containerColor = TealButton,
            contentColor = Color.Black
        ),
        "Frachtschiffe" to ButtonDefaults.buttonColors(
            containerColor = TealButton,
            contentColor = Color.Black
        ),
        "Arbeitsschiffe" to ButtonDefaults.buttonColors(
            containerColor = TealButton,
            contentColor = Color.Black
        ),
        "Trägerschiffe" to ButtonDefaults.buttonColors(
            containerColor = TealButton,
            contentColor = Color.Black
        ),
        "U-Boote" to ButtonDefaults.buttonColors(
            containerColor = TealButton,
            contentColor = Color.Black
        ),
        "Passagierzüge" to ButtonDefaults.buttonColors(
            containerColor = TrainRedButton,
            contentColor = Color.Black
        ),
        "Güterzüge" to ButtonDefaults.buttonColors(
            containerColor = TrainRedButton,
            contentColor = Color.Black
        ),
        "Arbeitszüge" to ButtonDefaults.buttonColors(
            containerColor = TrainRedButton,
            contentColor = Color.Black
        ),
        "Städtischer SPNV" to ButtonDefaults.buttonColors(
            containerColor = SandButton,
            contentColor = Color.Black
        ),
        "Busse" to ButtonDefaults.buttonColors(
            containerColor = SandButton,
            contentColor = Color.Black
        ),
        "Kleintransporter" to ButtonDefaults.buttonColors(
            containerColor = OliveButton,
            contentColor = Color.Black
        ),
        "Autos" to ButtonDefaults.buttonColors(
            containerColor = OliveButton,
            contentColor = Color.Black
        ),
        "Motorräder" to ButtonDefaults.buttonColors(
            containerColor = OliveButton,
            contentColor = Color.Black
        ),
        "Fahrräder" to ButtonDefaults.buttonColors(
            containerColor = OliveButton,
            contentColor = Color.Black
        ),
        "Lastkraftwagen" to ButtonDefaults.buttonColors(
            containerColor = BrownButton,
            contentColor = Color.Black
        ),
        "Spezialisten" to ButtonDefaults.buttonColors(
            containerColor = BrownButton,
            contentColor = Color.Black
        ),
        "Blaulicht" to ButtonDefaults.buttonColors(
            containerColor = OrangeButton,
            contentColor = Color.Black
        ),
        "Panzer" to ButtonDefaults.buttonColors(
            containerColor = OrangeButton,
            contentColor = Color.Black
        ),
        "Raumfahrzeuge" to ButtonDefaults.buttonColors(
            containerColor = SpacepurpleButton,
            contentColor = Color.Black
        ),
        "Achterbahnen" to ButtonDefaults.buttonColors(
            containerColor = LavenderButton,
            contentColor = Color.Black
        ),
        "Anderes" to ButtonDefaults.buttonColors(
            containerColor = LavenderButton,
            contentColor = Color.Black
        )
    )

    val visibleCategories = Kategorien.alle.filter { visibilityMap[it] != false }

    val horizontalSpacing = 12.dp
    val contentPadding = 8.dp

// Bildschirmbreite in dp
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp

// Maximal 4 Spalten: minSize = screenWidth / 4 minus Abstände
    val minSize = ((screenWidth - contentPadding * 2 - horizontalSpacing * 3) / 4)

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = minSize.coerceAtLeast(150.dp)), // Mindestens 150dp pro Button
        contentPadding = PaddingValues(contentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp)
    ) {
        // Kategorie-Buttons
        items(visibleCategories.size) { index ->
            val category = visibleCategories[index]

            val route = when (category) {
                "Passagierflüge" -> NavRoute.Menu.Luftverkehr.route
                "Frachtflüge" -> NavRoute.Menu.Luftcargo.route
                "Arbeitsflüge" -> NavRoute.Menu.Luftarbeit.route
                "Drehflügler" -> NavRoute.Menu.Drehfluegler.route
                "Aerostaten" -> NavRoute.Menu.Aerostaten.route
                "Passagierschiffe" -> NavRoute.Menu.Schiffe.route
                "Frachtschiffe" -> NavRoute.Menu.Frachtschiffe.route
                "Arbeitsschiffe" -> NavRoute.Menu.Arbeitsschiffe.route
                "Trägerschiffe" -> NavRoute.Menu.Traegerschiffe.route
                "U-Boote" -> NavRoute.Menu.Uboote.route
                "Passagierzüge" -> NavRoute.Menu.Eisenbahn.route
                "Güterzüge" -> NavRoute.Menu.Gueterzuege.route
                "Arbeitszüge" -> NavRoute.Menu.Arbeitszuege.route
                "Städtischer SPNV" -> NavRoute.Menu.Stadtverkehr.route
                "Busse" -> NavRoute.Menu.Busse.route
                "Kleintransporter" -> NavRoute.Menu.Kleintransporter.route
                "Autos" -> NavRoute.Menu.Strasse.route
                "Motorräder" -> NavRoute.Menu.Motorrad.route
                "Fahrräder" -> NavRoute.Menu.Bikes.route
                "Lastkraftwagen" -> NavRoute.Menu.Lkw.route
                "Spezialisten" -> NavRoute.Menu.Spezialisten.route
                "Blaulicht" -> NavRoute.Menu.Blaulicht.route
                "Panzer" -> NavRoute.Menu.Panzer.route
                "Raumfahrzeuge" -> NavRoute.Menu.Weltraum.route
                "Achterbahnen" -> NavRoute.Menu.Achterbahnen.route
                "Anderes" -> NavRoute.Menu.Anderes.route
                else -> return@items
            }

            val categoryColors = kategorieButtonColors[category] ?: buttonColors

            CategoryButton(
                label = category,
                navController = navController,
                route = route,
                colors = categoryColors,
                height = buttonHeight
            )
        }

        val buttonSpan = if (visibleCategories.size % 2 == 0) 2 else 1

        item(span = { GridItemSpan(buttonSpan) }) {
            val startseite = loadStartseiteAufruf(context)

            Button(
                onClick = {
                    if (startseite) navController.navigate("database")
                    else navController.navigate("katalog")
                },
                colors = goldButtonColors,
                modifier = Modifier
                    .fillMaxWidth(if (buttonSpan == 2) 1f else 0.5f)
                    .height(buttonHeight)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Datenbank",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Icon(
                        imageVector = if (startseite)
                            Icons.Default.Menu
                        else
                            Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null
                    )
                }
            }
        }
    }
}
