package com.example.sichtungen

import android.content.res.Configuration
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.sichtungen.ui.theme.Gold
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun StartPage(navController: NavController, db: AppDatabase) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val buttonColors = ButtonDefaults.buttonColors(
        containerColor = Color.LightGray,
        contentColor = Color.Black
    )

    val goldButtonColors = ButtonDefaults.buttonColors(
        containerColor = Gold,
        contentColor = Color.White
    )

    var totalResults by remember { mutableIntStateOf(0) }
    var last7DaysEntries by remember { mutableIntStateOf(0) }
    var visibilityMap by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }

    LaunchedEffect(Unit) {
        scope.launch {
            visibilityMap = loadCategoryVisibility(context)
        }

        scope.launch(Dispatchers.IO) {
            val all = mutableListOf<String>()
            all += db.luftverkehrDao().getAll().map { it.datetime }
            all += db.luftcargoDao().getAll().map { it.datetime }
            all += db.luftarbeitDao().getAll().map { it.datetime }
            all += db.drehflueglerDao().getAll().map { it.datetime }
            all += db.aerostatenDao().getAll().map { it.datetime }
            all += db.schiffeDao().getAll().map { it.datetime }
            all += db.frachtschiffeDao().getAll().map { it.datetime }
            all += db.arbeitsschiffeDao().getAll().map { it.datetime }
            all += db.traegerschiffeDao().getAll().map { it.datetime }
            all += db.ubooteDao().getAll().map { it.datetime }
            all += db.eisenbahnDao().getAll().map { it.datetime }
            all += db.gueterzuegeDao().getAll().map { it.datetime }
            all += db.arbeitszuegeDao().getAll().map { it.datetime }
            all += db.stadtverkehrDao().getAll().map { it.datetime }
            all += db.busseDao().getAll().map { it.datetime }
            all += db.kleintransporterDao().getAll().map { it.datetime }
            all += db.strasseDao().getAll().map { it.datetime }
            all += db.motorradDao().getAll().map { it.datetime }
            all += db.bikesDao().getAll().map { it.datetime }
            all += db.lkwDao().getAll().map { it.datetime }
            all += db.spezialistenDao().getAll().map { it.datetime }
            all += db.blaulichtDao().getAll().map { it.datetime }
            all += db.panzerDao().getAll().map { it.datetime }
            all += db.weltraumDao().getAll().map { it.datetime }
            all += db.achterbahnenDao().getAll().map { it.datetime }
            all += db.anderesDao().getAll().map { it.datetime }

            val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            val now = LocalDateTime.now()
            val oneWeekAgo = now.minusDays(7)

            totalResults = all.size
            last7DaysEntries = all.mapNotNull {
                try {
                    LocalDateTime.parse(it, formatter)
                } catch (_: Exception) {
                    null
                }
            }.count { it.isAfter(oneWeekAgo) }
        }
    }

    var offsetX by remember { mutableFloatStateOf(0f) }
    val swipeThreshold = 100f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, dragAmount -> offsetX += dragAmount },
                    onDragEnd = {
                        when {
                            offsetX > swipeThreshold -> navController.navigate("notizen")
                            offsetX < -swipeThreshold -> navController.navigate("statistik")
                        }
                        offsetX = 0f
                    }
                )
            }
            .padding(top = 24.dp)
    ) {

        val configuration = LocalConfiguration.current
        val isPortrait = configuration.orientation == Configuration.ORIENTATION_PORTRAIT

        val heute = remember {
            java.time.LocalDate.now()
        }

        val isSunday = heute.dayOfWeek == java.time.DayOfWeek.SUNDAY

        val titleText = when {
            heute.monthValue == 9 && heute.dayOfMonth == 8 ->
                "Sternenflottenkiek"

            isSunday ->
                "Sonntagskiek"

            else ->
                "Flottenkiek"
        }

        val titleSymbol = when {
            heute.monthValue == 6 && heute.dayOfMonth == 3 ->
                "🚲"

            heute.monthValue == 7 && heute.dayOfMonth == 20 ->
                "\uD83D\uDE80"

            else ->
                "-"
        }

        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            if (isPortrait) {
                Row(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        titleSymbol,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            color = Gold,
                            fontSize = 40.sp
                        )
                    )

                    Text(
                        " $titleText ",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            color = Gold,
                            fontSize = 40.sp
                        )
                    )

                    Text(
                        titleSymbol,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            color = Gold,
                            fontSize = 40.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))
            }

            val visibleCount = Kategorien.alle.count { visibilityMap[it] != false }
            val buttonHeight = if (visibleCount + 1 <= 12) 85.dp else 65.dp //Höhe der Buttons

            VisibleCategories(
                navController = navController,
                visibilityMap = visibilityMap,
                buttonColors = buttonColors,
                goldButtonColors = goldButtonColors,
                buttonHeight = buttonHeight            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .height(IntrinsicSize.Min)
                .align(Alignment.BottomCenter)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        "Einträge letzte Woche: $last7DaysEntries",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                    Text(
                        "Einträge insgesamt: $totalResults",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                IconButton(onClick = { navController.navigate("tools") }) {
                    Icon(
                        Icons.Default.Construction,
                        contentDescription = "Tools",
                        tint = Color.White
                    )
                }
                IconButton(onClick = { navController.navigate("einstellungen") }) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = "Einstellungen",
                        tint = Color.White
                    )
                }
                IconButton(onClick = { navController.navigate("info") }) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "Info",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryButton(
    label: String,
    navController: NavController,
    route: String,
    colors: ButtonColors,
    height: Dp
) {
    val textMeasurer = rememberTextMeasurer()
    val largeTextStyle = MaterialTheme.typography.titleLarge
    val smallTextStyle = MaterialTheme.typography.titleMedium

    Button(
        onClick = {
            try {
                navController.navigate(route)
            } catch (e: IllegalArgumentException) {
                Log.e("Navigation", "Fehlerhafte Route: $route", e)
            }
        },
        colors = colors,
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth()
        ) {
            val maxWidthPx = with(LocalDensity.current) { maxWidth.toPx() }

            val measuredLarge = textMeasurer.measure(
                text = AnnotatedString(label),
                style = largeTextStyle
            )

            val finalStyle = if (measuredLarge.size.width > maxWidthPx) {
                smallTextStyle
            } else {
                largeTextStyle
            }

            Text(
                text = label,
                style = finalStyle,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}