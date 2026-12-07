package com.example.unifood.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = TealMarca,
    onPrimary = Color.White,
    primaryContainer = TealClaro,
    onPrimaryContainer = TealOscuro,
    secondary = DoradoMarca,
    onSecondary = TextoPrincipal,
    secondaryContainer = Color(0xFFFFE6B3),
    onSecondaryContainer = DoradoOscuro,
    tertiary = Color(0xFF3B6470),
    background = FondoPantalla,
    onBackground = TextoPrincipal,
    surface = Superficie,
    onSurface = TextoPrincipal,
    surfaceVariant = Color(0xFFE3EBEE),
    onSurfaceVariant = TextoSecundario,
    surfaceContainerLow = Color(0xFFF7FAFB),
    surfaceContainer = Color(0xFFEFF4F5),
    surfaceContainerHigh = Color(0xFFE9EFF1),
    outline = Color(0xFF7A8A91),
    outlineVariant = BordeSuave,
    error = RojoCerrada
)

/**
 * Tema único claro: se desactiva el color dinámico (Material You) para conservar
 * la identidad de marca y el contraste verificado de la paleta.
 */
@Composable
fun UnifoodTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
