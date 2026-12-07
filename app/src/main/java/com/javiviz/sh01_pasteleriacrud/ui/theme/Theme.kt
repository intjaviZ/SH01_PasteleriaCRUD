package com.javiviz.sh01_pasteleriacrud.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/** Par fondo/texto con alto contraste WCAG AA para chips y badges semánticos. */
@Immutable
data class EstadoBadgeColors(
    val fondo: Color,
    val texto: Color
)

/** Colores extendidos de la paleta "Ciruela & Vainilla" (acentos y estados de pedido). */
@Immutable
data class PasteleriaColors(
    val ciruelaOscuro: Color,
    val lavandaSuave: Color,
    val frambuesa: Color,
    val cremaVainilla: Color,
    val bordeSutil: Color,
    val porCotizar: EstadoBadgeColors,
    val cotizado: EstadoBadgeColors,
    val ordenado: EstadoBadgeColors,
    val pagado: EstadoBadgeColors,
    val entregado: EstadoBadgeColors,
    val cancelado: EstadoBadgeColors
)

private val LightPasteleriaColors = PasteleriaColors(
    ciruelaOscuro = CiruelaOscuro700,
    lavandaSuave = LavandaSuave100,
    frambuesa = Frambuesa,
    cremaVainilla = CremaVainilla,
    bordeSutil = SubtleBorder,
    porCotizar = EstadoBadgeColors(fondo = PendingQuoteBg, texto = PendingQuoteText),
    cotizado = EstadoBadgeColors(fondo = LavandaSuave100, texto = CiruelaOscuro700),
    ordenado = EstadoBadgeColors(fondo = OrderedBg, texto = OrderedText),
    pagado = EstadoBadgeColors(fondo = PaidBg, texto = PaidText),
    entregado = EstadoBadgeColors(fondo = DeliveredBg, texto = DeliveredText),
    cancelado = EstadoBadgeColors(fondo = CancelledBg, texto = CancelledText)
)

private val DarkPasteleriaColors = PasteleriaColors(
    ciruelaOscuro = DarkPrimary,
    lavandaSuave = DarkSecondaryContainer,
    frambuesa = DarkTertiary,
    cremaVainilla = DarkTertiaryContainer,
    bordeSutil = DarkOutlineVariant,
    porCotizar = EstadoBadgeColors(fondo = DarkPendingQuoteBg, texto = DarkPendingQuoteText),
    cotizado = EstadoBadgeColors(fondo = CiruelaOscuro700, texto = LavandaSuave100),
    ordenado = EstadoBadgeColors(fondo = DarkOrderedBg, texto = DarkOrderedText),
    pagado = EstadoBadgeColors(fondo = DarkPaidBg, texto = DarkPaidText),
    entregado = EstadoBadgeColors(fondo = DarkDeliveredBg, texto = DarkDeliveredText),
    cancelado = EstadoBadgeColors(fondo = DarkCancelledBg, texto = DarkCancelledText)
)

val LocalPasteleriaColors = staticCompositionLocalOf { LightPasteleriaColors }

@Suppress("UnusedReceiverParameter")
val MaterialTheme.pasteleriaColors: PasteleriaColors
    @Composable
    @ReadOnlyComposable
    get() = LocalPasteleriaColors.current

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    inversePrimary = LightInversePrimary,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceTint = LightPrimary,
    inverseSurface = LightInverseSurface,
    inverseOnSurface = LightInverseOnSurface,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    surfaceDim = LightSurfaceDim,
    surfaceBright = LightSurfaceBright,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    inversePrimary = DarkInversePrimary,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceTint = DarkPrimary,
    inverseSurface = DarkInverseSurface,
    inverseOnSurface = DarkInverseOnSurface,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    surfaceDim = DarkSurfaceDim,
    surfaceBright = DarkSurfaceBright,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest
)

/** Esquinas más redondeadas en todos los componentes, para un aire más suave. */
private val PasteleriaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

/**
 * Tema "Ciruela & Vainilla" de la pastelería. Sigue el modo claro/oscuro del sistema.
 * dynamicColor está apagado a propósito: con Android 12+ reemplazaría la paleta de la pastelería
 * por los colores del fondo de pantalla del usuario.
 */
@Composable
fun SH01_PasteleriaCRUDTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val pasteleriaColors = if (darkTheme) DarkPasteleriaColors else LightPasteleriaColors

    CompositionLocalProvider(LocalPasteleriaColors provides pasteleriaColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = PasteleriaShapes,
            content = content
        )
    }
}
