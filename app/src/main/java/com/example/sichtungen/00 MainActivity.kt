@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.sichtungen

// Android und System
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.core.view.WindowCompat

// Java/IO & Zeit
import java.io.FileInputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// Jetpack Compose Basics
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Navigation
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavGraphBuilder

// Room & Datenbank
import androidx.room.Room
import com.example.sichtungen.Datenbank.DatenbankPasswort
import com.example.sichtungen.Katalog.KatalogPasswort

// Theme & Farben
import com.example.sichtungen.ui.theme.Violet
import com.example.sichtungen.ui.theme.MyAppTheme

// Coroutines
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Accompanist System UI
import com.google.accompanist.systemuicontroller.rememberSystemUiController

fun getCurrentDateTime(): String {
    val current = LocalDateTime.now()
    val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
    return current.format(formatter)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Deaktiviert automatische Insets (wir nutzen Compose dafür)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // Initialisiere Room-Datenbank
        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "sichtungen-db"
        ).build()

        setContent {
            MyAppTheme {
                TransparentSystemBars()
                MyApp(db)
            }
        }
    }
}

@Composable
fun TransparentSystemBars() {
    val systemUiController = rememberSystemUiController()
    SideEffect {
        systemUiController.setSystemBarsColor(
            color = Color.Transparent,
            darkIcons = true
        )
    }
}

@Composable
fun MyApp(db: AppDatabase) {
    val navController = rememberNavController()
    val systemUiController = rememberSystemUiController()
    val useDarkIcons = false

    SideEffect {
        systemUiController.setSystemBarsColor(Color.Transparent, darkIcons = useDarkIcons)
    }

    MyAppTheme {
        // Scaffold als globaler Layout-Container
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.navigationBars
        ) { paddingValues ->

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
            {
                NavHost(navController = navController, startDestination = NavRoute.Home.route) {
                    composable(NavRoute.Home.route) { StartPage(navController, db) }
                    composable(NavRoute.Database.route) {
                        DatenbankPasswort(db, navController)
                    }
                    composable(NavRoute.Katalog.route) {
                        KatalogPasswort(db, navController)
                    }
                    composable(NavRoute.Notizen.route) { NotizenScreen(navController) }
                    composable(NavRoute.Tools.route) { ToolsScreen(navController) }
                    composable(NavRoute.Einstellungen.route) { EinstellungenScreen(navController) }
                    composable(NavRoute.Info.route) { InfoScreen(navController) }
                    composable(NavRoute.Glossar.route) { GlossarScreen(navController) }
                    composable(NavRoute.Statistik.route) { StatistikScreen(db, navController) }

                    // Menü-Routen: Neue Einträge ohne ID

                    composable(NavRoute.Menu.Luftverkehr.route) {
                        LuftverkehrForm(
                            navController,
                            db,
                            null
                        )
                    }
                    composable(NavRoute.Menu.Luftcargo.route) {
                        LuftcargoForm(
                            navController,
                            db,
                            null
                        )
                    }
                    composable(NavRoute.Menu.Luftarbeit.route) {
                        LuftarbeitForm(
                            navController,
                            db,
                            null
                        )
                    }
                    composable(NavRoute.Menu.Drehfluegler.route) {
                        DrehflueglerForm(
                            navController,
                            db,
                            null
                        )
                    }
                    composable(NavRoute.Menu.Aerostaten.route) {
                        AerostatenForm(
                            navController,
                            db,
                            null
                        )
                    }
                    composable(NavRoute.Menu.Schiffe.route) { SchiffeForm(navController, db, null) }
                    composable(NavRoute.Menu.Frachtschiffe.route) {
                        FrachtschiffeForm(
                            navController,
                            db,
                            null
                        )
                    }
                    composable(NavRoute.Menu.Arbeitsschiffe.route) {
                        ArbeitsschiffeForm(
                            navController,
                            db,
                            null
                        )
                    }
                    composable(NavRoute.Menu.Traegerschiffe.route) {
                        TraegerschiffeForm(
                            navController,
                            db,
                            null
                        )
                    }
                    composable(NavRoute.Menu.Uboote.route) {
                        UbooteForm(
                            navController,
                            db,
                            null
                        )
                    }
                    composable(NavRoute.Menu.Eisenbahn.route) {
                        EisenbahnForm(
                            navController,
                            db,
                            null
                        )
                    }
                    composable(NavRoute.Menu.Gueterzuege.route) {
                        GueterzuegeForm(
                            navController,
                            db,
                            null
                        )
                    }
                    composable(NavRoute.Menu.Arbeitszuege.route) {
                        ArbeitszuegeForm(
                            navController,
                            db,
                            null
                        )
                    }
                    composable(NavRoute.Menu.Stadtverkehr.route) {
                        StadtverkehrForm(
                            navController,
                            db,
                            null
                        )
                    }
                    composable(NavRoute.Menu.Busse.route) { BusseForm(navController, db, null) }
                    composable(NavRoute.Menu.Kleintransporter.route) {
                        KleintransporterForm(
                            navController,
                            db,
                            null
                        )
                    }
                    composable(NavRoute.Menu.Strasse.route) { StrasseForm(navController, db, null) }
                    composable(NavRoute.Menu.Motorrad.route) {
                        MotorradForm(
                            navController,
                            db,
                            null
                        )
                    }
                    composable(NavRoute.Menu.Bikes.route) { BikesForm(navController, db, null) }
                    composable(NavRoute.Menu.Lkw.route) { LkwForm(navController, db, null) }
                    composable(NavRoute.Menu.Spezialisten.route) {
                        SpezialistenForm(
                            navController,
                            db,
                            null
                        )
                    }
                    composable(NavRoute.Menu.Blaulicht.route) {
                        BlaulichtForm(
                            navController,
                            db,
                            null
                        )
                    }
                    composable(NavRoute.Menu.Panzer.route) { PanzerForm(navController, db, null) }
                    composable(NavRoute.Menu.Weltraum.route) {
                        WeltraumForm(
                            navController,
                            db,
                            null
                        )
                    }
                    composable(NavRoute.Menu.Achterbahnen.route) {
                        AchterbahnenForm(
                            navController,
                            db,
                            null
                        )
                    }
                    composable(NavRoute.Menu.Anderes.route) { AnderesForm(navController, db, null) }

                    // Editierbare Routen mit ID
                    editComposable(NavRoute.Edit.Luftverkehr) { id ->
                        LuftverkehrForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Luftcargo) { id ->
                        LuftcargoForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Luftarbeit) { id ->
                        LuftarbeitForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Drehfluegler) { id ->
                        DrehflueglerForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Aerostaten) { id ->
                        AerostatenForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Schiffe) { id ->
                        SchiffeForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Frachtschiffe) { id ->
                        FrachtschiffeForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Arbeitsschiffe) { id ->
                        ArbeitsschiffeForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Traegerschiffe) { id ->
                        TraegerschiffeForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Uboote) { id ->
                        UbooteForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Eisenbahn) { id ->
                        EisenbahnForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Gueterzuege) { id ->
                        GueterzuegeForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Arbeitszuege) { id ->
                        ArbeitszuegeForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Stadtverkehr) { id ->
                        StadtverkehrForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Busse) { id ->
                        BusseForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Kleintransporter) { id ->
                        KleintransporterForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Strasse) { id ->
                        StrasseForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Motorrad) { id ->
                        MotorradForm(
                            navController,
                            db,
                            id
                        )
                    }

                    editComposable(NavRoute.Edit.Bikes) { id ->
                        BikesForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Lkw) { id -> LkwForm(navController, db, id) }
                    editComposable(NavRoute.Edit.Spezialisten) { id ->
                        SpezialistenForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Blaulicht) { id ->
                        BlaulichtForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Panzer) { id ->
                        PanzerForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Weltraum) { id ->
                        WeltraumForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Achterbahnen) { id ->
                        AchterbahnenForm(
                            navController,
                            db,
                            id
                        )
                    }
                    editComposable(NavRoute.Edit.Anderes) { id ->
                        AnderesForm(
                            navController,
                            db,
                            id
                        )
                    }
                }
            }
        }
    }
}


fun NavGraphBuilder.editComposable(
    route: NavRoute.Edit,
    content: @Composable (Long) -> Unit
) {
    composable(route.route) { backStackEntry ->
        val id = backStackEntry.arguments?.getString("id")?.toLongOrNull()
        if (id != null) {
            content(id)
        } else {
            // Fallback bei fehlerhafter ID
            Log.w("Navigation", "Ungültige ID in Route: ${route.route}")
        }
    }
}

val StandardTextFieldColors
    @Composable
    get() = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Color.White,
        unfocusedBorderColor = Color.Gray,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        unfocusedLabelColor = Color.Gray,
        disabledLabelColor = Color.Gray,
        cursorColor = Color.White,
        errorBorderColor = Violet,
        errorTextColor = Violet,
        errorCursorColor = Color.White,
        errorLabelColor = Color.White
    )

@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    trailingIcon: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    supportingText: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    isLast: Boolean = false,
    enabled: Boolean = true,
    colors: TextFieldColors = StandardTextFieldColors,
    textStyle: TextStyle? = null
) {
    val focusManager = LocalFocusManager.current

    OutlinedTextField(
        value = value,
        onValueChange = { newValue ->
            onValueChange(newValue.trimStart())
        },
        label = label,
        placeholder = placeholder,
        modifier = modifier.fillMaxWidth(),
        isError = isError,
        supportingText = supportingText,
        keyboardOptions = keyboardOptions.copy(
            imeAction = if (isLast) ImeAction.Done else ImeAction.Next
        ),
        keyboardActions = keyboardActions,
        singleLine = true,
        visualTransformation = visualTransformation,
        enabled = enabled,
        textStyle = (textStyle ?: LocalTextStyle.current).copy(
            color = if (value.isBlank()) Color.LightGray else Color.Unspecified
        ),
        colors = colors,
        trailingIcon = trailingIcon
    )
}

@Composable
fun EinheitlichesDropdown(
    label: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    dropdownWidth: Dp = Dp.Unspecified,
    colors: TextFieldColors = StandardTextFieldColors,
    onLongPress: ((String) -> String?)? = null
) {
    var expanded by remember { mutableStateOf(false) }
    var textFieldWidth by remember { mutableIntStateOf(0) }

    var longPressedOption by remember { mutableStateOf<String?>(null) }
    var longPressedExplanation by remember { mutableStateOf<String?>(null) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedOption,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            maxLines = 1,
            label = {
                Text(
                    text = label,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            },
            trailingIcon = {
                CompositionLocalProvider(
                    LocalContentColor provides Color.Gray
                ) {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = expanded
                    )
                }
            },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
                .onGloballyPositioned { coordinates ->
                    textFieldWidth = coordinates.size.width
                },
            textStyle = LocalTextStyle.current.copy(),
            colors = colors
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            },
            modifier = if (dropdownWidth != Dp.Unspecified) {
                Modifier.width(dropdownWidth)
            } else {
                Modifier.width(
                    with(LocalDensity.current) {
                        textFieldWidth.toDp()
                    }
                )
            }
        ) {
            options.forEach { option ->

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = {
                                onOptionSelected(option)
                                expanded = false
                            },
                            onLongClick = {
                                val explanation = onLongPress?.invoke(option)

                                if (explanation != null) {
                                    longPressedOption = option
                                    longPressedExplanation = explanation
                                }
                            }
                        )
                        .padding(
                            horizontal = 12.dp,
                            vertical = 12.dp
                        )
                ) {
                    Text(
                        text = option,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (longPressedOption != null && longPressedExplanation != null) {
        AlertDialog(
            onDismissRequest = {
                longPressedOption = null
                longPressedExplanation = null
            },
            title = {
                Text(longPressedOption!!)
            },
            text = {
                Text(longPressedExplanation!!)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        longPressedOption = null
                        longPressedExplanation = null
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Schließen",
                        tint = Color.Black
                    )
                }
            }
        )
    }
}

@Composable
fun MultiDropdown(
    label: String,
    options: List<String>,
    selectedOptions: Set<String>,
    onSelectionChange: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
    dropdownWidth: Dp = Dp.Unspecified,
    colors: TextFieldColors = StandardTextFieldColors,
    onLongPress: ((String) -> String?)? = null
) {
    var expanded by remember { mutableStateOf(false) }
    var textFieldWidth by remember { mutableIntStateOf(0) }

    var longPressedOption by remember { mutableStateOf<String?>(null) }
    var longPressedExplanation by remember { mutableStateOf<String?>(null) }

    val displayText = selectedOptions.joinToString(", ")

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = displayText,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            maxLines = 1,
            label = {
                Text(
                    text = label,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            },
            trailingIcon = {
                CompositionLocalProvider(
                    LocalContentColor provides Color.Gray
                ) {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = expanded
                    )
                }
            },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
                .onGloballyPositioned { coordinates ->
                    textFieldWidth = coordinates.size.width
                },
            textStyle = LocalTextStyle.current.copy(),
            colors = colors
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier =
                if (dropdownWidth != Dp.Unspecified) {
                    Modifier.width(dropdownWidth)
                } else {
                    Modifier.width(
                        with(LocalDensity.current) {
                            textFieldWidth.toDp()
                        }
                    )
                }
        ) {
            options.forEach { option ->

                val isChecked = option in selectedOptions

                DropdownMenuItem(
                    text = {
                        Text(option)
                    },
                    trailingIcon = {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = null
                        )
                    },
                    onClick = {
                        val new = selectedOptions.toMutableSet()

                        if (isChecked) {
                            new.remove(option)
                        } else {
                            new.add(option)
                        }

                        onSelectionChange(new)
                    },
                    modifier = Modifier.combinedClickable(
                        onClick = {
                            val new = selectedOptions.toMutableSet()

                            if (isChecked) {
                                new.remove(option)
                            } else {
                                new.add(option)
                            }

                            onSelectionChange(new)
                        },
                        onLongClick = {
                            val explanation = onLongPress?.invoke(option)

                            if (explanation != null) {
                                longPressedOption = option
                                longPressedExplanation = explanation
                            }
                        }
                    )
                )
            }
        }
    }

    if (longPressedOption != null && longPressedExplanation != null) {
        AlertDialog(
            onDismissRequest = {
                longPressedOption = null
                longPressedExplanation = null
            },
            title = {
                Text(longPressedOption!!)
            },
            text = {
                Text(longPressedExplanation!!)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        longPressedOption = null
                        longPressedExplanation = null
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Schließen",
                        tint = Color.Black
                    )
                }
            }
        )
    }
}

sealed class GattungsEintrag {
    data class TextEintrag(val text: String) : GattungsEintrag()
    data class HeaderEintrag(val title: String) : GattungsEintrag()
    data object DividerEintrag : GattungsEintrag()
}

@Composable
fun UnsavedChangesHandler(
    hasUnsavedChanges: Boolean,
    onNavigate: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = hasUnsavedChanges && !showDialog) {
        showDialog = true
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Ungespeicherte Änderungen") },
            text = { Text("Willst du die Seite wirklich verlassen?") },
            confirmButton = {
                TextButton(onClick = {
                    showDialog = false
                    onNavigate()
                }) {
                    Text("Verlassen", color = Color.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDialog = false
                }) {
                    Text("Abbrechen", color = Color.Black)
                }
            }
        )
    }
}

suspend fun exportDatabaseToUri(context: Context, uri: Uri): Boolean =
    withContext(Dispatchers.IO) {
        try {
            val dbFile = context.getDatabasePath("sichtungen-db")

            if (!dbFile.exists()) {
                Log.e("DatabaseTransfer", "Datenbankdatei existiert nicht")
                return@withContext false
            }

            context.contentResolver.openOutputStream(uri)?.use { output ->
                FileInputStream(dbFile).use { input ->
                    input.copyTo(output)
                }
            } ?: run {
                Log.e("DatabaseTransfer", "Konnte Ausgabestream nicht öffnen")
                return@withContext false
            }

            Log.i("DatabaseTransfer", "Export erfolgreich")
            true
        } catch (e: Exception) {
            Log.e("DatabaseTransfer", "Fehler beim Exportieren", e)
            false
        }
    }

fun isValidLuhn(number: String): Boolean {
    if (number.length != 12) return false

    val digits = number.map { it.digitToInt() }
    val withoutCheckDigit = digits.dropLast(1)
    val checkDigit = digits.last()

    val sum = withoutCheckDigit
        .mapIndexed { index, d ->
            val multiplied = if (index % 2 == 0) d * 2 else d
            if (multiplied > 9) multiplied - 9 else multiplied
        }
        .sum()

    val calculatedCheckDigit = (10 - (sum % 10)) % 10
    return checkDigit == calculatedCheckDigit
}
