package com.example.sichtungen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sichtungen.kuerzel.laenderKfzEmoji
import com.example.sichtungen.ui.theme.Gold
import com.example.sichtungen.ui.theme.Green
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun KfzKennzeichenVorlage( //Außer für LKW
    landkfz: String,
    kfz: String,
    onLandkfzChange: (String) -> Unit,
    onKfzChange: (String) -> Unit,
    onChanged: () -> Unit
) {
    val feSchrift = FontFamily(
        Font(R.font.fe_font)
    )

    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        CustomTextField(
            value = landkfz,
            onValueChange = {
                onLandkfzChange(
                    it.uppercase()
                        .filter { char -> char.isLetter() || char == '?' }
                        .take(3)
                )
                onChanged()
            },
            label = { Text("Land") },
            placeholder = { Text("Kürzel") },
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(8.dp))

        CustomTextField(
            value = kfz,
            onValueChange = {
                onKfzChange(
                    it.uppercase()
                        .filter { char ->
                            char.isLetterOrDigit() ||
                                    char == '-' ||
                                    char == '?' ||
                                    char == ' '
                        }
                )
                onChanged()
            },
            textStyle = LocalTextStyle.current.copy(
                fontFamily = feSchrift
            ),
            label = { Text("Kfz-Kennzeichen") },
            trailingIcon = {
                laenderKfzEmoji[landkfz]?.let { flagge ->
                    Text(
                        text = flagge,
                        fontSize = 22.sp
                    )
                }
            },
            modifier = Modifier.weight(3f)
        )
    }
}

@Composable
fun VermerkDatumUndOptionen(
    vermerk: String,
    onVermerkChange: (String) -> Unit,
    datetime: String,
    onDatetimeChange: (String) -> Unit,
    mitgefahren: Boolean,
    onMitgefahrenChange: (Boolean) -> Unit,
    favorit: Boolean,
    onFavoritChange: (Boolean) -> Unit,
    onMitgefahrenReset: () -> Unit,
    weitereFelderImmer: Boolean,
    weitereFelder: Boolean,
    onWeitereFelderChange: (Boolean) -> Unit,
    isEdit: Boolean,
    onUnsavedChanges: () -> Unit
) {
    CustomTextField(
        vermerk,
        {
            onVermerkChange(it)
            onUnsavedChanges()
        },
        { Text("❗ Vermerk") }
    )

    Spacer(modifier = Modifier.height(8.dp))

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        CustomTextField(
            value = datetime,
            onValueChange = onDatetimeChange,
            label = { Text("Datum & Uhrzeit") },
            modifier = Modifier.weight(1f)
        )

        if (!isEdit) {
            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    onDatetimeChange(
                        SimpleDateFormat(
                            "dd.MM.yyyy HH:mm",
                            Locale.getDefault()
                        ).format(Date())
                    )
                }
            ) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "Aktualisieren"
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterTag(
                label = "✅ Mitgereist",
                selected = mitgefahren,
                onClick = {
                    val neu = !mitgefahren
                    onMitgefahrenChange(neu)

                    if (neu) {
                        onMitgefahrenReset()
                    }

                    onUnsavedChanges()
                },
                selectedColor = Green
            )

            FilterTag(
                label = "\uD83D\uDD25 Favorit",
                selected = favorit,
                onClick = {
                    onFavoritChange(!favorit)
                    onUnsavedChanges()
                },
                selectedColor = Gold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (!weitereFelderImmer) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable {
                        onWeitereFelderChange(!weitereFelder)
                    }
                    .padding(start = 8.dp)
            ) {
                Icon(
                    imageVector = if (weitereFelder)
                        Icons.Default.ExpandLess
                    else
                        Icons.Default.ExpandMore,
                    contentDescription = null
                )
            }
        }
    }
}

@Composable
fun FremdeintragOhrTags(
    fremdeintrag: Boolean,
    onFremdeintragChange: (Boolean) -> Unit,
    ohr: Boolean,
    onOhrChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.padding(8.dp)
    ) {
        FilterTag(
            label = "Fremdeintrag",
            selected = fremdeintrag,
            onClick = { onFremdeintragChange(!fremdeintrag) },
            selectedColor = Color.Gray,
            selectedTextColor = Color.Black
        )

        FilterTag(
            label = "👂 Nur gehört",
            selected = ohr,
            onClick = { onOhrChange(!ohr) },
            selectedColor = Color.Gray,
            selectedTextColor = Color.Black
        )
    }
}