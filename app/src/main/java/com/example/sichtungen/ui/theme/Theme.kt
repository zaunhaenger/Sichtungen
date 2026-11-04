package com.example.sichtungen.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

// Farbdefinitionen
val DarkGray = Color(0xFF212121)
val Kasten = Color(0xFF2F2F2F)
val White = Color(0xFFFFFFFF)
val LightGray = Color(0xFFD3D3D3)
val Gold = Color(0xFF8B7500)
val Black = Color(0xFF000000)
val Violet = Color(0xFF7D008B)
val Blue = Color(0xFF00768B)

val CornflowerBlueLight   = Color(0xFF8AB7F4)
val CornflowerBlue        = Color(0xFF6495ED) // Base
val CornflowerBlueDark    = Color(0xFF4776CE)
val CornflowerBlueDarker  = Color(0xFF345CA8)
val CornflowerBlueDarkest = Color(0xFF243F78)

val TealLight   = Color(0xFF00B3B3)
val Teal        = Color(0xFF008080) // Base
val TealDark    = Color(0xFF004D4D)
val TealDarker  = Color(0xFF003737)
val TealDarkest = Color(0xFF002626)

val OliveLight = Color(0xFF6B8139)
val Olive      = Color(0xFF556B2F) // Base
val OliveDark  = Color(0xFF3E4B1C)
val OliveDarker = Color(0xFF293512)

val TrainRedLight = Color(0xFFD07060)
val TrainRed      = Color(0xFFC04830) // Base
val TrainRedDark  = Color(0xFF992E1E)

val BrownLight = Color(0xFFA3806E)
val Brown      = Color(0xFF8B5C49) // Base
val DarkBrown  = Color(0xFF64473A)

val SandLight = Color(0xFFDAB47A)
val Sand      = Color(0xFFC8A165) // Base
val SandDark  = Color(0xFFA67E3F)

val Orange = Color(0xFFF75E25)
val OrangeDark = Color(0xFFC04A1C)
val OrangeDarker = Color(0xFF8A3214)

val Spacepurple = Color(0xE06B5079)

val LavenderLight  = Color(0xFFA79BE0)
val Lavender       = Color(0xFF8A7CCF) // Base
val LavenderDark   = Color(0xFF6C5FB0)
val LavenderDarker = Color(0xFF51468A)
val GoldButton         = Color(0xFFF2E3C8)
val CornflowerButton   = Color(0xFFE3EDFA)
val TealButton         = Color(0xFFDCF2F2)
val OliveButton        = Color(0xFFE6EDDB)
val TrainRedButton     = Color(0xFFEEC7BF)
val SandButton         = Color(0xFFF3E6D6)
val BrownButton        = Color(0xFFEFE1DC)
val OrangeButton       = Color(0xFFFDD4BE)
val SpacepurpleButton  = Color(0xFFEAE5EF)
val LavenderButton     = Color(0xFFE6E0F4)
val Amber = Color(0xFFFFC000)
val Green = Color(0xFF28A745)

val Yellow = Color(0xFFFFE100)

val customColorScheme: ColorScheme = lightColorScheme(
    primary = LightGray,
    onPrimary = Color.Black,
    background = DarkGray,
    onBackground = White,
    surface = DarkGray,
    onSurface = Color.Black,
    secondary = Gold,
    onSecondary = Black
)

// Typografie
val AppTypography = Typography(
    displayLarge = Typography().displayLarge.copy(fontFamily = FontFamily.Serif),
    displayMedium = Typography().displayMedium.copy(fontFamily = FontFamily.Serif),
    displaySmall = Typography().displaySmall.copy(fontFamily = FontFamily.Serif),
    headlineLarge = Typography().headlineLarge.copy(fontFamily = FontFamily.Serif),
    headlineMedium = Typography().headlineMedium.copy(fontFamily = FontFamily.Serif),
    headlineSmall = Typography().headlineSmall.copy(fontFamily = FontFamily.Serif),
    titleLarge = Typography().titleLarge.copy(fontFamily = FontFamily.Serif),
    titleMedium = Typography().titleMedium.copy(fontFamily = FontFamily.Serif),
    titleSmall = Typography().titleSmall.copy(fontFamily = FontFamily.Serif),
    bodyLarge = Typography().bodyLarge.copy(fontFamily = FontFamily.SansSerif),
    bodyMedium = Typography().bodyMedium.copy(fontFamily = FontFamily.SansSerif),
    bodySmall = Typography().bodySmall.copy(fontFamily = FontFamily.SansSerif),
    labelLarge = Typography().labelLarge.copy(fontFamily = FontFamily.SansSerif),
    labelMedium = Typography().labelMedium.copy(fontFamily = FontFamily.SansSerif),
    labelSmall = Typography().labelSmall.copy(fontFamily = FontFamily.SansSerif)
)

@Composable
fun MyAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = customColorScheme,  // Benutzerdefiniertes Farbschema
        typography = AppTypography,       // Benutzerdefinierte Typografie
        content = content
    )
}

