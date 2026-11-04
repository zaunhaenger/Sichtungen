package com.example.sichtungen.utils

import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.room.TypeConverter
import android.content.ContentValues
import android.content.Intent
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.core.net.toUri

class Converters {
    @TypeConverter
    fun fromString(value: String): List<String> =
        if (value.isEmpty()) emptyList() else value.split(";")

    @TypeConverter
    fun listToString(list: List<String>): String =
        list.joinToString(";")
}

@Composable
fun BilderPicker(
    bild: List<String>,
    onBildHinzufuegen: (String) -> Unit,
    onBildEntfernen: (String) -> Unit
) {

    val context = LocalContext.current
    val cameraUriState = remember { mutableStateOf<Uri?>(null) }

    val chooserLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->

        val data = result.data

        // Mehrfachauswahl Galerie
        data?.clipData?.let { clip ->
            for (i in 0 until clip.itemCount) {
                val uri = clip.getItemAt(i).uri
                copyAndAddUri(context, uri, onBildHinzufuegen)
            }
            cameraUriState.value = null
            return@rememberLauncherForActivityResult
        }

        // Einzelbild Galerie
        data?.data?.let { uri ->
            copyAndAddUri(context, uri, onBildHinzufuegen)
            cameraUriState.value = null
            return@rememberLauncherForActivityResult
        }

        // Kamera
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            cameraUriState.value?.let { uri ->
                val dateiname = getDisplayName(context, uri)

                if (dateiname != null) {
                    onBildHinzufuegen(dateiname)
                }
            }
        } else {
            cameraUriState.value?.let { uri ->
                context.contentResolver.delete(uri, null, null)
            }
        }
        cameraUriState.value = null
    }

    fun openChooser() {

        val cameraUri = createMediaStoreImage(context)
        cameraUriState.value = cameraUri

        val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, cameraUri)
        }

        val galleryIntent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            addCategory(Intent.CATEGORY_OPENABLE)
        }

        val chooser = Intent.createChooser(galleryIntent, "Bild auswählen").apply {
            putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(cameraIntent))
        }

        chooserLauncher.launch(chooser)
    }

    val hasImages = bild.isNotEmpty()
    val itemSize = if (hasImages) 116.dp else 56.dp

    Column {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            bild.forEach { pfad ->

                Box(
                    modifier = Modifier.size(itemSize)
                ) {

                    val imageUri = findImageUri(context, pfad)

                    AsyncImage(
                        model = imageUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(8.dp)),
                        onSuccess = {
                            android.util.Log.d(
                                "BildLaden",
                                "Erfolg: $imageUri"
                            )
                        },
                        onError = {
                            android.util.Log.e(
                                "BildLaden",
                                "Fehler: $imageUri"
                            )
                        }
                    )

                    IconButton(
                        onClick = { onBildEntfernen(pfad) },
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Löschen",
                            tint = Color.White
                        )
                    }
                }
            }

            // Add Button
            IconButton(
                onClick = { openChooser() },
                modifier = Modifier
                    .size(itemSize)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.LightGray.copy(alpha = 0.3f))
            ) {
                Icon(
                    Icons.Default.PhotoCamera,
                    contentDescription = "Bild hinzufügen"
                )
            }
        }
    }
}

fun findImageUri(
    context: Context,
    fileName: String
): Uri? {

    val projection = arrayOf(
        MediaStore.Images.Media._ID
    )

    val selection =
        "${MediaStore.Images.Media.DISPLAY_NAME}=?"

    context.contentResolver.query(
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        projection,
        selection,
        arrayOf(fileName),
        null
    )?.use { cursor ->

        if (cursor.moveToFirst()) {

            val id = cursor.getLong(
                cursor.getColumnIndexOrThrow(
                    MediaStore.Images.Media._ID
                )
            )

            return Uri.withAppendedPath(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                id.toString()
            )
        }
    }

    return null
}

// --- Hilfsfunktionen ---

private fun createMediaStoreImage(context: Context): Uri? {

    val values = ContentValues().apply {
        put(
            MediaStore.Images.Media.DISPLAY_NAME,
            "flottenkiek_${System.currentTimeMillis()}.jpg"
        )
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Flottenkiek")
    }

    return context.contentResolver.insert(
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        values
    )
}

private fun getDisplayName(
    context: Context,
    uri: Uri
): String? {

    val projection = arrayOf(
        MediaStore.Images.Media.DISPLAY_NAME
    )

    context.contentResolver.query(
        uri,
        projection,
        null,
        null,
        null
    )?.use { cursor ->

        if (cursor.moveToFirst()) {
            return cursor.getString(0)
        }
    }

    return null
}

private fun copyAndAddUri(
    context: Context,
    sourceUri: Uri,
    onAdd: (String) -> Unit
) {

    val resolver = context.contentResolver
    val targetUri = createMediaStoreImage(context) ?: return

    resolver.openOutputStream(targetUri)?.use { output ->
        resolver.openInputStream(sourceUri)?.use { input ->
            input.copyTo(output)
        }
    }

    val dateiname = getDisplayName(context, targetUri)

    if (dateiname != null) {
        onAdd(dateiname)
    }
}