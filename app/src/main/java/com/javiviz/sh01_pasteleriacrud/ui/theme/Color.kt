package com.javiviz.sh01_pasteleriacrud.ui.theme

import androidx.compose.ui.graphics.Color

/*
 * Paleta "Ciruela & Vainilla" para Pastelería.
 *
 * 1. Marca y Acento:
 *    - 600-Ciruela (#6D3B8E)       -> primary (CTA, header activo, card principal)
 *    - 700-Ciruela-Oscuro (#522A6E)-> secondary / énfasis fuerte / onPrimaryContainer
 *    - 100-Lavanda-Suave (#F3ECF8) -> primaryContainer / secondaryContainer (chips activos, badges)
 *    - Frambuesa (#D96B8A)         -> tertiary (acento dulce, detalles, indicadores)
 *    - Crema-Vainilla (#FFF6EC)    -> tertiaryContainer / secciones cálidas y destacados
 *
 * 2. Superficies, Bordes y Tipografía:
 *    - Porcelana (#FAF7F5)         -> background / surface
 *    - Blanco (#FFFFFF)            -> cards, inputs y modales
 *    - Subtle (#EAE2DC)            -> outlineVariant (bordes de cards e inputs)
 *    - Cacao (#241C24)             -> onBackground / onSurface (títulos y texto principal)
 *    - Secondary (#6E626C)         -> onSurfaceVariant (subtítulos, fechas y descripciones)
 *
 * 3. Estados de Pedido (Semánticos WCAG AA):
 *    - Ordenado:  #FEF3C7 / #92400E
 *    - Pagado:    #E0F2FE / #075985
 *    - Entregado: #DCFCE7 / #166534
 *    - Cancelado: #FEE2E2 / #991B1B
 */

// ───────────────── TOKENS BASE "CIRUELA & VAINILLA" ─────────────────

// 1. Colores de Marca y Acento
val Ciruela600 = Color(0xFF6D3B8E)
val CiruelaOscuro700 = Color(0xFF522A6E)
val LavandaSuave100 = Color(0xFFF3ECF8)
val Frambuesa = Color(0xFFD96B8A)
val CremaVainilla = Color(0xFFFFF6EC)

// 2. Superficies, Bordes y Tipografía
val PorcelanaBackground = Color(0xFFFAF7F5)
val CardWhite = Color(0xFFFFFFFF)
val SubtleBorder = Color(0xFFEAE2DC)
val CacaoPrimaryText = Color(0xFF241C24)
val SecondaryText = Color(0xFF6E626C)

// 3. Estados de Pedido (Semánticos - Modo Claro)
val OrderedBg = Color(0xFFFEF3C7)
val OrderedText = Color(0xFF92400E)
val PaidBg = Color(0xFFE0F2FE)
val PaidText = Color(0xFF075985)
val DeliveredBg = Color(0xFFDCFCE7)
val DeliveredText = Color(0xFF166534)
val CancelledBg = Color(0xFFFEE2E2)
val CancelledText = Color(0xFF991B1B)
val PendingQuoteBg = Color(0xFFF3ECE7)
val PendingQuoteText = Color(0xFF5C505A)

// Estados de Pedido (Semánticos - Modo Oscuro, alto contraste WCAG AA)
val DarkOrderedBg = Color(0xFF422808)
val DarkOrderedText = Color(0xFFFDE68A)
val DarkPaidBg = Color(0xFF0C2D48)
val DarkPaidText = Color(0xFFBAE6FD)
val DarkDeliveredBg = Color(0xFF0E331D)
val DarkDeliveredText = Color(0xFFBBF7D0)
val DarkCancelledBg = Color(0xFF451212)
val DarkCancelledText = Color(0xFFFECACA)
val DarkPendingQuoteBg = Color(0xFF332B33)
val DarkPendingQuoteText = Color(0xFFD4C8D2)

// ───────────────────────── MODO CLARO ─────────────────────────

// Ciruela (Marca principal)
val LightPrimary = Ciruela600
val LightOnPrimary = CardWhite
val LightPrimaryContainer = LavandaSuave100
val LightOnPrimaryContainer = CiruelaOscuro700

// Ciruela oscuro + Lavanda suave (Chips activos, navegación seleccionada, énfasis)
val LightSecondary = CiruelaOscuro700
val LightOnSecondary = CardWhite
val LightSecondaryContainer = LavandaSuave100
val LightOnSecondaryContainer = CiruelaOscuro700

// Frambuesa + Crema Vainilla (Acento dulce y secciones cálidas destacadas)
val LightTertiary = Frambuesa
val LightOnTertiary = CacaoPrimaryText
val LightTertiaryContainer = CremaVainilla
val LightOnTertiaryContainer = CacaoPrimaryText

// Error / Cancelado
val LightError = CancelledText
val LightOnError = CardWhite
val LightErrorContainer = CancelledBg
val LightOnErrorContainer = CancelledText

// Fondos y superficies (Porcelana cálido + tarjetas blancas)
val LightBackground = PorcelanaBackground
val LightOnBackground = CacaoPrimaryText
val LightSurface = PorcelanaBackground
val LightOnSurface = CacaoPrimaryText
val LightSurfaceVariant = Color(0xFFF3ECE7)
val LightOnSurfaceVariant = SecondaryText
val LightSurfaceDim = SubtleBorder
val LightSurfaceBright = CardWhite
val LightSurfaceContainerLowest = CardWhite
val LightSurfaceContainerLow = CardWhite
val LightSurfaceContainer = CremaVainilla
val LightSurfaceContainerHigh = CardWhite
val LightSurfaceContainerHighest = CardWhite

val LightOutline = Color(0xFF9C8F98)
val LightOutlineVariant = SubtleBorder
val LightInverseSurface = CacaoPrimaryText
val LightInverseOnSurface = PorcelanaBackground
val LightInversePrimary = Color(0xFFD5B3F0)

// ───────────────────────── MODO OSCURO ─────────────────────────

// Ciruela luminosa sobre cacao oscuro
val DarkPrimary = Color(0xFFD5B3F0)
val DarkOnPrimary = Color(0xFF3A1654)
val DarkPrimaryContainer = CiruelaOscuro700
val DarkOnPrimaryContainer = LavandaSuave100

// Lavanda suave en modo oscuro
val DarkSecondary = Color(0xFFD8C2E8)
val DarkOnSecondary = Color(0xFF392349)
val DarkSecondaryContainer = Color(0xFF422854)
val DarkOnSecondaryContainer = LavandaSuave100

// Frambuesa + Crema Vainilla adaptadas a modo oscuro
val DarkTertiary = Color(0xFFF29BB3)
val DarkOnTertiary = Color(0xFF4D1528)
val DarkTertiaryContainer = Color(0xFF3A2C25)
val DarkOnTertiaryContainer = CremaVainilla

// Error / Cancelado oscuro
val DarkError = Color(0xFFFCA5A5)
val DarkOnError = Color(0xFF5C1010)
val DarkErrorContainer = DarkCancelledBg
val DarkOnErrorContainer = DarkCancelledText

// Fondos y superficies (Cacao profundo basado en #241C24)
val DarkBackground = Color(0xFF171217)
val DarkOnBackground = Color(0xFFF5EFF2)
val DarkSurface = Color(0xFF171217)
val DarkOnSurface = Color(0xFFF5EFF2)
val DarkSurfaceVariant = Color(0xFF2E262E)
val DarkOnSurfaceVariant = Color(0xFFC9BDC6)
val DarkSurfaceDim = Color(0xFF120E12)
val DarkSurfaceBright = Color(0xFF3B323B)
val DarkSurfaceContainerLowest = Color(0xFF110D11)
val DarkSurfaceContainerLow = Color(0xFF1F181F)
val DarkSurfaceContainer = CacaoPrimaryText
val DarkSurfaceContainerHigh = Color(0xFF2B222B)
val DarkSurfaceContainerHighest = CacaoPrimaryText

val DarkOutline = Color(0xFF938690)
val DarkOutlineVariant = Color(0xFF3D343C)
val DarkInverseSurface = PorcelanaBackground
val DarkInverseOnSurface = CacaoPrimaryText
val DarkInversePrimary = Ciruela600
