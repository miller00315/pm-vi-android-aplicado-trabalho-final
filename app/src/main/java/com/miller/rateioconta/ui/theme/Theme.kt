package com.miller.rateioconta.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Noite = Color(0xFF120B1E)
val NoiteClara = Color(0xFF1E1430)
val NoiteRoxa = Color(0xFF2A1D42)
val Chope = Color(0xFFFFB627)
val NeonRosa = Color(0xFFFF4F8B)
val NeonVerde = Color(0xFF2EE6C9)
val TextoClaro = Color(0xFFF5EEFF)
val TextoSuave = Color(0xFFB9A9D6)
val TextoEscuro = Color(0xFF1A1026)

private val CoresDaNoite = darkColorScheme(
    primary = Chope,
    onPrimary = TextoEscuro,
    primaryContainer = Color(0xFF4A3300),
    onPrimaryContainer = Color(0xFFFFDFA0),
    secondary = NeonRosa,
    onSecondary = TextoEscuro,
    tertiary = NeonVerde,
    onTertiary = TextoEscuro,
    background = Noite,
    onBackground = TextoClaro,
    surface = NoiteClara,
    onSurface = TextoClaro,
    surfaceVariant = NoiteRoxa,
    onSurfaceVariant = TextoSuave,
    surfaceContainer = NoiteClara,
    surfaceContainerHigh = NoiteRoxa,
    surfaceContainerHighest = Color(0xFF33244F),
    outline = Color(0xFF6A5890),
    outlineVariant = Color(0xFF3A2C52),
    error = Color(0xFFFF6B6B),
    onError = TextoEscuro
)

private val base = Typography()

private val Tipografia = Typography(
    displaySmall = base.displaySmall.copy(fontWeight = FontWeight.Black),
    headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Bold),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
)

private val Formas = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

/** Tema escuro de bar à noite: fundo roxo profundo com destaques neon. */
@Composable
fun RateioContaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CoresDaNoite,
        typography = Tipografia,
        shapes = Formas,
        content = content
    )
}
