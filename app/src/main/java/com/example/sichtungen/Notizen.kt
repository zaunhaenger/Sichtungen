package com.example.sichtungen

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.sichtungen.Kategorien.alle
import com.example.sichtungen.ui.theme.Gold
import com.example.sichtungen.ui.theme.GoldButton
import com.example.sichtungen.ui.theme.Yellow
import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class Notiz(
    val id: Long,
    val title: String,
    val text: String,
    val tags: String,
    val timestamp: String,
    val lastEdited: String? = null,
    val kategorie: String? = null,
    val favorit: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotizenScreen(navController: NavController) {
    val context = LocalContext.current
    var newTitle by rememberSaveable { mutableStateOf("") }
    var newText by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf("") }
    var isFavorit by rememberSaveable { mutableStateOf(false) }
    var newKategorie by rememberSaveable { mutableStateOf<String?>(null) }
    var notizen by remember { mutableStateOf(listOf<Notiz>()) }
    var editId by remember { mutableStateOf<Long?>(null) }
    var showDialog by remember { mutableStateOf<Pair<Long, Boolean>?>(null) }
    val focusManager = LocalFocusManager.current

    var inputsExpanded by rememberSaveable { mutableStateOf(false) }

    var hasUnsavedChanges by rememberSaveable { mutableStateOf(false) }

    val fileName = "flottenkiek_notizen.json"
    val gson = remember { Gson() }

    var expanded by remember { mutableStateOf(false) }

    // Notizen laden
    LaunchedEffect(Unit) {
        val file = File(context.filesDir, fileName)
        if (file.exists()) {
            val json = file.readText()
            val type = object : TypeToken<List<Notiz>>() {}.type
            notizen = gson.fromJson(json, type)
        }

        // Eingabefelder öffnen, wenn keine Notizen vorhanden sind
        if (notizen.isEmpty()) {
            inputsExpanded = true
        }
    }

    fun speichernOderAktualisieren() {
        if (newText.isBlank()) {
            Toast.makeText(context, "Notiz darf nicht leer sein", Toast.LENGTH_SHORT).show()
            return
        }

        inputsExpanded = false

        val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale.getDefault())
        val time = LocalDateTime.now().format(formatter)

        notizen = if (editId == null) {
            val neueNotiz = Notiz(
                id = System.currentTimeMillis(),
                title = newTitle,
                text = newText,
                tags = tags,
                timestamp = time,
                lastEdited = null,
                kategorie = newKategorie,
                favorit = isFavorit
            )
            notizen + neueNotiz
        } else {
            notizen.map {
                if (it.id == editId) it.copy(
                    title = newTitle,
                    text = newText,
                    tags = tags,
                    lastEdited = time,
                    kategorie = newKategorie
                ) else it
            }.also { editId = null }
        }

        File(context.filesDir, fileName).writeText(gson.toJson(notizen))
        newTitle = ""
        newText = ""
        tags = ""
        newKategorie = null
        hasUnsavedChanges = false
    }

    fun loeschen(id: Long) {
        notizen = notizen.filter { it.id != id }
        File(context.filesDir, fileName).writeText(gson.toJson(notizen))
        if (editId == id) {
            editId = null
            newTitle = ""
            newText = ""
            tags = ""
            newKategorie = null
        }
    }

    fun bearbeiten(notiz: Notiz) {
        newTitle = notiz.title
        newText = notiz.text
        tags = notiz.tags
        newKategorie = notiz.kategorie
        editId = notiz.id
        inputsExpanded = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notizen", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Zurück",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    Row(
                        modifier = Modifier
                            .clickable { inputsExpanded = !inputsExpanded }
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Notiz schreiben",
                            color = Color.White
                        )

                        Icon(
                            imageVector = if (inputsExpanded)
                                Icons.Default.ExpandLess
                            else
                                Icons.Default.ExpandMore,
                            contentDescription = "Eingabefelder ein-/ausklappen",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Gold
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            AnimatedVisibility(visible = inputsExpanded) {
                Column {
                    // Kategorie Dropdown
                    Box {
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded }
                        ) {
                            OutlinedTextField(
                                value = newKategorie ?: "",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Kategorie") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    disabledContainerColor = Color.Transparent,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    cursorColor = Color.White,
                                    focusedLabelColor = Color.White,
                                    unfocusedLabelColor = Color.White,
                                    disabledTextColor = Color.White
                                )
                            )

                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                alle.forEach { k ->
                                    DropdownMenuItem(
                                        text = { Text(k) },
                                        onClick = {
                                            newKategorie = k
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = {
                            newTitle = it
                            hasUnsavedChanges = true
                        },
                        label = { Text("Überschrift") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        keyboardOptions = KeyboardOptions.Default.copy(
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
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

                    OutlinedTextField(
                        value = newText,
                        onValueChange = { text ->
                            val lines = text.lines()
                            if (lines.size <= 25) {
                                newText = text
                                hasUnsavedChanges = true
                            }
                        },
                        label = { Text("Notiz") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 10,
                        shape = RoundedCornerShape(8.dp),
                        keyboardOptions = KeyboardOptions.Default,
                        keyboardActions = KeyboardActions(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            cursorColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    if (false) { //if false entfernen, sobald Code gebraucht wird
                        OutlinedTextField(
                            value = tags,
                            onValueChange = {
                                tags = it
                                hasUnsavedChanges = true
                            },
                            label = { Text("#tags") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 1,
                            minLines = 1,
                            shape = RoundedCornerShape(8.dp),
                            keyboardOptions = KeyboardOptions.Default.copy(
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() }
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(
                                    alpha = 0.5f
                                ),
                                cursorColor = MaterialTheme.colorScheme.primary,
                                focusedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { isFavorit = !isFavorit },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldButton,
                                contentColor = Color.Black,
                                disabledContainerColor = GoldButton,
                                disabledContentColor = Color.Black
                            )
                        ) {
                            Icon(
                                imageVector = if (isFavorit) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "Favorit"
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isFavorit) "Favorit" else "Favorit")
                        }

                        Button(
                            onClick = { speichernOderAktualisieren() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldButton,
                                contentColor = Color.Black,
                                disabledContainerColor = GoldButton,
                                disabledContentColor = Color.Black
                            )
                        ) {
                            if (editId == null) {
                                Icon(Icons.Default.Save, contentDescription = "Speichern")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Speichern")
                            } else {
                                Icon(Icons.Default.Update, contentDescription = "Aktualisieren")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Aktualisieren")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text("Gespeicherte Notizen", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            val sortedNotizen = notizen.sortedWith(compareByDescending<Notiz> { it.favorit }.thenByDescending { it.timestamp })
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(items = sortedNotizen, key = { it.id }) { notiz ->
                    NotizItem(
                        notiz = notiz,
                        onBearbeiten = { bearbeiten(notiz) },
                        onLoeschen = { showDialog = Pair(notiz.id, true) },
                        onToggleFavorit = { n ->
                            notizen = notizen.map {
                                if (it.id == n.id) it.copy(favorit = !it.favorit) else it
                            }
                            File(context.filesDir, fileName).writeText(gson.toJson(notizen))
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        // Lösch-Dialog
        showDialog?.let { (id, show) ->
            if (show) {
                AlertDialog(
                    onDismissRequest = { showDialog = null },
                    title = { Text("Löschen bestätigen") },
                    text = { Text("Bist du sicher, dass du diese Notiz wirklich löschen möchtest?") },
                    confirmButton = {
                        TextButton(onClick = {
                            loeschen(id)
                            showDialog = null
                        }) {
                            Text("Ja, löschen", color = Color.Black)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDialog = null }) {
                            Text("Abbrechen", color = Color.Black)
                        }
                    }
                )
            }
        }
    }

    UnsavedChangesHandler(
        hasUnsavedChanges = hasUnsavedChanges,
        onNavigate = { navController.popBackStack() }
    )
}


@Composable
fun NotizItem(
    notiz: Notiz,
    onBearbeiten: (Notiz) -> Unit,
    onLoeschen: (Notiz) -> Unit,
    onToggleFavorit: (Notiz) -> Unit
) {
    val context = LocalContext.current
    val kastenFarbe = Color(0xFF2C2C2C)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(kastenFarbe, RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        if (notiz.title.isNotBlank()) {
            Text(notiz.title, style = MaterialTheme.typography.titleLarge, color = Color.White)
        }
        notiz.kategorie?.let { k ->
            Text(
                "Kategorie: $k",
                style = MaterialTheme.typography.labelMedium,
                color = Color.Gray
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(notiz.text, style = MaterialTheme.typography.bodyLarge, color = Color.White)
        Spacer(Modifier.height(8.dp))
        Text("Erstellt: ${notiz.timestamp}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        notiz.lastEdited?.let {
            Text("Zuletzt bearbeitet: $it", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(onClick = { onToggleFavorit(notiz) }) {
                Icon(
                    imageVector = if (notiz.favorit) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = "Favorit",
                    tint = if (notiz.favorit) Yellow else Color.Gray
                )
            }

            TextButton(onClick = { onBearbeiten(notiz) }) {
                Icon(Icons.Default.Edit, contentDescription = "Bearbeiten", tint = Color.White)
                Spacer(Modifier.width(4.dp))
            }

            TextButton(onClick = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText(
                    "Notiz",
                    "Kategorie: ${notiz.kategorie}\nÜberschrift: ${notiz.title}\nNotiz: ${notiz.text}\n\nErstellt: ${notiz.timestamp}\nZuletzt bearbeitet: ${notiz.lastEdited}"
                )
                clipboard.setPrimaryClip(clip)
                Toast.makeText(context, "Notiz kopiert", Toast.LENGTH_SHORT).show()
            }) {
                Icon(Icons.Default.ContentCopy, contentDescription = "Kopieren", tint = Color.White)
                Spacer(Modifier.width(4.dp))
            }

            TextButton(onClick = { onLoeschen(notiz) }) {
                Icon(Icons.Default.Delete, contentDescription = "Löschen", tint = Color.White)
                Spacer(Modifier.width(4.dp))
            }
        }
    }
}

object NotizRepository {
    private const val FILE_NAME = "flottenkiek_notizen.json"
    private val gson = Gson()

    private fun ladeAlle(context: Context): List<Notiz> {
        val file = File(context.filesDir, FILE_NAME)
        if (!file.exists()) return emptyList()
        val json = file.readText()
        val type = object : TypeToken<List<Notiz>>() {}.type
        return gson.fromJson(json, type)
    }

    fun ladeFuerKategorie(context: Context, kategorie: String): List<Notiz> {
        return ladeAlle(context).filter { it.kategorie == kategorie }
    }

    fun speichereAlle(context: Context, notizen: List<Notiz>) {
        val file = File(context.filesDir, FILE_NAME)
        file.writeText(gson.toJson(notizen))
    }
}