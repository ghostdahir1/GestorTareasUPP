package com.upp.gestortareas.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = AzulInstitucional,
    onPrimary = Color.White,
    primaryContainer = AzulContenedor,
    onPrimaryContainer = AzulContenedorOscuro,
    secondary = TurquesaSecundario,
    onSecondary = Color.White,
    secondaryContainer = TurquesaContenedor,
    onSecondaryContainer = Color(0xFF0B4F4A),
    tertiary = AmbarTerciario,
    onTertiary = Color.White,
    tertiaryContainer = AmbarContenedor,
    onTertiaryContainer = Color(0xFF78350F),
    background = FondoClaro,
    onBackground = Color(0xFF0F172A),
    surface = SuperficieClara,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = VarianteSuperficieClara,
    onSurfaceVariant = Color(0xFF475569),
    error = PrioridadAltaColor,
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF93B8F8),
    onPrimary = Color(0xFF0B2246),
    primaryContainer = AzulInstitucional,
    onPrimaryContainer = AzulContenedor,
    secondary = Color(0xFF5EEAD4),
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = Color(0xFF115E59),
    onSecondaryContainer = TurquesaContenedor,
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = Color(0xFF92400E),
    onTertiaryContainer = AmbarContenedor,
    background = FondoOscuro,
    onBackground = Color(0xFFF1F5F9),
    surface = SuperficieOscura,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = VarianteSuperficieOscura,
    onSurfaceVariant = Color(0xFFCBD5E1),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A)
)

@Composable
fun GestorTareasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
