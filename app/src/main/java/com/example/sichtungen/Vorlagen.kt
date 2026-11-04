package com.example.sichtungen

import android.content.Context
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.sichtungen.ui.theme.BrownButton
import com.example.sichtungen.ui.theme.CornflowerButton
import com.example.sichtungen.ui.theme.LavenderButton
import com.example.sichtungen.ui.theme.OliveButton
import com.example.sichtungen.ui.theme.OrangeButton
import com.example.sichtungen.ui.theme.SandButton
import com.example.sichtungen.ui.theme.SpacepurpleButton
import com.example.sichtungen.ui.theme.TealButton
import com.example.sichtungen.ui.theme.TrainRedButton
import com.google.android.gms.location.LocationServices
import com.google.openlocationcode.OpenLocationCode
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import com.example.sichtungen.ui.theme.Lavender
import com.example.sichtungen.ui.theme.OliveLight
import com.example.sichtungen.ui.theme.Orange
import com.example.sichtungen.ui.theme.OrangeDark
import com.example.sichtungen.ui.theme.Sand
import com.example.sichtungen.ui.theme.SandDark
import com.example.sichtungen.ui.theme.Spacepurple
import com.example.sichtungen.ui.theme.Teal
import com.example.sichtungen.ui.theme.TealDark
import com.example.sichtungen.ui.theme.TealDarker
import com.example.sichtungen.ui.theme.TealLight
import com.example.sichtungen.ui.theme.TrainRed
import com.example.sichtungen.ui.theme.TrainRedDark
import com.example.sichtungen.ui.theme.TrainRedLight
import com.example.sichtungen.ui.theme.CornflowerBlueLight
import com.example.sichtungen.ui.theme.CornflowerBlue
import com.example.sichtungen.ui.theme.CornflowerBlueDark
import com.example.sichtungen.ui.theme.CornflowerBlueDarker
import com.example.sichtungen.ui.theme.Brown
import com.example.sichtungen.ui.theme.CornflowerBlueDarkest
import com.example.sichtungen.ui.theme.DarkBrown
import com.example.sichtungen.ui.theme.Olive
import com.example.sichtungen.ui.theme.Green
import com.example.sichtungen.ui.theme.LavenderDark
import com.example.sichtungen.ui.theme.OliveDark
import com.example.sichtungen.ui.theme.OliveDarker
import com.example.sichtungen.ui.theme.TealDarkest

@Composable
fun FilterTag(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    selectedColor: Color = Color.White,
    unselectedColor: Color = Color.Transparent,
    borderColor: Color = Color.Gray,
    textColor: Color = Color.White,
    selectedTextColor: Color = Color.White
) {
    Box(
        modifier = Modifier
            .border(
                width = 1.dp,
                color = if (selected) selectedColor else borderColor,
                shape = RoundedCornerShape(8.dp)
            )
            .background(
                color = if (selected) selectedColor else unselectedColor,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = if (selected) selectedTextColor else textColor,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

object Kategorien {
    val alle = listOf(
        "Passagierflüge",
        "Frachtflüge",
        "Arbeitsflüge",
        "Drehflügler",
        "Aerostaten",
        "Passagierschiffe",
        "Frachtschiffe",
        "Arbeitsschiffe",
        "Trägerschiffe",
        "U-Boote",
        "Passagierzüge",
        "Güterzüge",
        "Arbeitszüge",
        "Städtischer SPNV",
        "Busse",
        "Kleintransporter",
        "Autos",
        "Motorräder",
        "Fahrräder",
        "Lastkraftwagen",
        "Spezialisten",
        "Blaulicht",
        "Panzer",
        "Raumfahrzeuge",
        "Achterbahnen",
        "Anderes"
    )
}

val buttonFarben: Map<String, Color> = mapOf(
    "Passagierflüge" to CornflowerButton,
    "Frachtflüge" to CornflowerButton,
    "Arbeitsflüge" to CornflowerButton,
    "Drehflügler" to CornflowerButton,
    "Aerostaten" to CornflowerButton,
    "Passagierschiffe" to TealButton,
    "Frachtschiffe" to TealButton,
    "Arbeitsschiffe" to TealButton,
    "Trägerschiffe" to TealButton,
    "U-Boote" to TealButton,
    "Passagierzüge" to TrainRedButton,
    "Güterzüge" to TrainRedButton,
    "Arbeitszüge" to TrainRedButton,
    "Städtischer SPNV" to SandButton,
    "Busse" to SandButton,
    "Kleintransporter" to OliveButton,
    "Autos" to OliveButton,
    "Motorräder" to OliveButton,
    "Fahrräder" to OliveButton,
    "Lastkraftwagen" to BrownButton,
    "Spezialisten" to BrownButton,
    "Blaulicht" to OrangeButton,
    "Panzer" to OrangeButton,
    "Raumfahrzeuge" to SpacepurpleButton,
    "Achterbahnen" to LavenderButton,
    "Anderes" to LavenderButton
)

val kategorienFarben = mapOf(
    "Passagierflüge" to CornflowerBlueLight,
    "Frachtflüge" to CornflowerBlue,
    "Arbeitsflüge" to CornflowerBlueDark,
    "Drehflügler" to CornflowerBlueDarker,
    "Aerostaten" to CornflowerBlueDarkest,
    "Passagierschiffe" to TealLight,
    "Frachtschiffe" to Teal,
    "Arbeitsschiffe" to TealDark,
    "Trägerschiffe" to TealDarker,
    "U-Boote" to TealDarkest,
    "Passagierzüge" to TrainRedLight,
    "Güterzüge" to TrainRed,
    "Arbeitszüge" to TrainRedDark,
    "Städtischer SPNV" to Sand,
    "Busse" to SandDark,
    "Kleintransporter" to OliveLight,
    "Autos" to Olive,
    "Motorräder" to OliveDark,
    "Fahrräder" to OliveDarker,
    "Lkw" to Brown,
    "Spezialisten" to DarkBrown,
    "Raumfahrzeuge" to Spacepurple,
    "Blaulicht" to Orange,
    "Panzer" to OrangeDark,
    "Achterbahnen" to Lavender,
    "Anderes" to LavenderDark,

    "Luft- und Raumverkehr" to CornflowerBlue,
    "Schiffe" to Teal,
    "Eisenbahn" to TrainRed,
    "Städtischer ÖPNV" to Sand,
    "Straße Individual" to Olive,
    "Nutzfahrzeuge" to Brown
)

val kategorienFarbenDB = mapOf(
    "Passagierflüge" to CornflowerBlue,
    "Frachtflüge" to CornflowerBlue,
    "Arbeitsflüge" to CornflowerBlue,
    "Drehflügler" to CornflowerBlue,
    "Aerostaten" to CornflowerBlue,
    "Passagierschiffe" to Teal,
    "Frachtschiffe" to Teal,
    "Arbeitsschiffe" to Teal,
    "Trägerschiffe" to Teal,
    "U-Boote" to Teal,
    "Passagierzüge" to TrainRed,
    "Güterzüge" to TrainRed,
    "Arbeitszüge" to TrainRed,
    "Städtischer SPNV" to Sand,
    "Busse" to Sand,
    "Kleintransporter" to Olive,
    "Autos" to Olive,
    "Motorräder" to Olive,
    "Fahrräder" to Olive,
    "Lastkraftwagen" to Brown,
    "Spezialisten" to Brown,
    "Raumfahrzeuge" to CornflowerBlue,
    "Blaulicht" to Brown,
    "Panzer" to Brown,
    "Achterbahnen" to Lavender,
    "Anderes" to Lavender,

    "Luft- und Raumverkehr" to CornflowerBlue,
    "Schiffe" to Teal,
    "Eisenbahn" to TrainRed,
    "Städtischer ÖPNV" to Sand,
    "Straße Individual" to Olive,
    "Nutzfahrzeuge" to Brown
)

val zaIgnore = listOf(
    "Fahrschule",
    "Schulung",
    "Schulbus",
    "Dienstwagen",
    "Dienstfahrt",
    "Betriebsfahrt",
    "Leerfahrt",
    "Sonderfahrt",
    "Kein Einstieg",
    "Fahrtende",
    "Pause",
    "Werkstattfahrt",
    "Testfahrt",
    "Außer Betrieb",
    "Defekt",

    "School bus",
    "Out of Service",
    "Not in Service"
)

fun isGpsEnabled(context: Context): Boolean {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    return lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
}

@Composable
fun HaltMitPlusCode(
    position: String,
    onPositionChange: (String) -> Unit,
    isEdit: Boolean,
    gpsIconAnzeigen: Boolean,
    label: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val fusedClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                try {
                    fusedClient.lastLocation.addOnSuccessListener { loc ->
                        loc?.let {
                            val plusCode = OpenLocationCode.encode(it.latitude, it.longitude)
                            onPositionChange(plusCode)
                        }
                    }
                } catch (_: SecurityException) {}
            }
        }

    val gpsEnabled = isGpsEnabled(context)

    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        CustomTextField(
            value = position,
            onValueChange = onPositionChange,
            label = { Text(label) },
            modifier = Modifier.weight(1f)
        )

        if (!isEdit && gpsIconAnzeigen) {
            Spacer(Modifier.width(4.dp))
            IconButton(
                onClick = {
                    if (!gpsEnabled) {
                        Toast.makeText(context, "Für Plus-Code Standort aktivieren", Toast.LENGTH_SHORT).show()
                        return@IconButton
                    }

                    val hasPermission =
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED

                    if (hasPermission) {
                        try {
                            fusedClient.lastLocation.addOnSuccessListener { loc ->
                                loc?.let {
                                    val plusCode = OpenLocationCode.encode(it.latitude, it.longitude)
                                    onPositionChange(plusCode)
                                }
                            }
                        } catch (_: SecurityException) {}
                    } else {
                        permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = "GPS → Plus-Code",
                    tint = if (gpsEnabled) LocalContentColor.current else Color.Gray
                )
            }
        }
    }
}

fun getSaveButtonColor(
    mitgefahren: Boolean,
    fremdeintrag: Boolean,
    defaultColor: Color
): Color {
    return when {
        mitgefahren -> Green
        fremdeintrag -> Color.Gray
        else -> defaultColor
    }
}

// Vorlage Speicherbutton
@Composable
fun SaveSplitButton(
    isEdit: Boolean,
    unfertig: Boolean,
    buttonColor: Color,
    contentColor: Color,
    onSave: () -> Unit,
    onSaveUnfinished: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val buttonHeight = 48.dp

    val saveText = when {
        isEdit && unfertig -> "Eintrag abgeschlossen"
        isEdit -> "Änderung speichern"
        else -> "Speichern"
    }

    Row(verticalAlignment = Alignment.CenterVertically) {

        Button(
            onClick = onSave,
            modifier = Modifier.height(buttonHeight),
            shape = RoundedCornerShape(
                topStart = 8.dp,
                bottomStart = 8.dp
            ),
            colors = ButtonDefaults.buttonColors(
                containerColor = buttonColor,
                contentColor = contentColor
            )
        ) {
            Icon(
                if (isEdit) Icons.Default.Update else Icons.Default.Save,
                contentDescription = null,
                tint = contentColor
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(saveText)
        }

        Surface(
            modifier = Modifier
                .height(buttonHeight)
                .width(buttonHeight),
            shape = RoundedCornerShape(
                topEnd = 8.dp,
                bottomEnd = 8.dp
            ),
            color = buttonColor,
            tonalElevation = 0.dp,
            onClick = { menuExpanded = true }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = contentColor
                )
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            modifier = Modifier.background(buttonColor)
        ) {
            DropdownMenuItem(
                leadingIcon = {
                    Icon(
                        if (isEdit) Icons.Default.Update else Icons.Default.Save,
                        contentDescription = null,
                        tint = contentColor
                    )
                },
                text = { Text("Eintrag unvollständig", color = contentColor) },
                onClick = {
                    menuExpanded = false
                    onSaveUnfinished()
                }
            )
        }
    }
}
