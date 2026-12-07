package com.javiviz.sh01_pasteleriacrud.features.main.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.javiviz.sh01_pasteleriacrud.core.model.Rol
import com.javiviz.sh01_pasteleriacrud.core.model.Usuario
import com.javiviz.sh01_pasteleriacrud.core.navigation.Destino
import com.javiviz.sh01_pasteleriacrud.core.navigation.Destinos
import com.javiviz.sh01_pasteleriacrud.core.navigation.Rutas
import com.javiviz.sh01_pasteleriacrud.ui.theme.SH01_PasteleriaCRUDTheme

@Composable
fun DrawerContenido(
    usuario: Usuario,
    destinos: List<Destino>,
    rutaActual: String?,
    onDestinoClick: (Destino) -> Unit,
    onCerrarSesion: () -> Unit
) {
    val colores = MaterialTheme.colorScheme
    val itemShape = MaterialTheme.shapes.small

    ModalDrawerSheet(
        drawerContainerColor = colores.surfaceContainerLow,
        drawerContentColor = colores.onSurface
    ) {
        Spacer(Modifier.height(12.dp))

        EncabezadoUsuarioCard(
            usuario = usuario,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            destinos.forEach { destino ->
                val seleccionado = destino.coincideCon(rutaActual)
                val esNuevoPedido = destino.ruta == Rutas.NUEVO_PEDIDO
                val etiqueta = if (esNuevoPedido) "+ ${destino.titulo}" else destino.titulo

                NavigationDrawerItem(
                    label = {
                        Text(
                            text = etiqueta,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (seleccionado || esNuevoPedido) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Medium
                            }
                        )
                    },
                    selected = seleccionado,
                    onClick = { onDestinoClick(destino) },
                    shape = itemShape,
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = colores.primaryContainer,
                        selectedTextColor = colores.onPrimaryContainer,
                        unselectedContainerColor = Color.Transparent,
                        unselectedTextColor = if (esNuevoPedido) {
                            colores.primary
                        } else {
                            colores.onSurface
                        }
                    )
                )
            }
        }

        Spacer(Modifier.weight(1f))

        Surface(
            onClick = onCerrarSesion,
            shape = itemShape,
            color = colores.errorContainer,
            contentColor = colores.onErrorContainer,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Cerrar sesión",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
            )
        }
    }
}

@Composable
private fun EncabezadoUsuarioCard(
    usuario: Usuario,
    modifier: Modifier = Modifier
) {
    val colores = MaterialTheme.colorScheme
    val inicial = usuario.nombre.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = colores.tertiaryContainer,
        border = BorderStroke(1.dp, colores.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(colores.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = inicial,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colores.onPrimary
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = usuario.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colores.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = usuario.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = colores.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = colores.primaryContainer,
                    contentColor = colores.onPrimaryContainer
                ) {
                    Text(
                        text = etiquetaRol(usuario.rol),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                if (usuario.rol == Rol.REPOSTERA && !usuario.pasteleriaNombre.isNullOrBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Storefront,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = colores.onSurfaceVariant
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = usuario.pasteleriaNombre,
                            style = MaterialTheme.typography.labelMedium,
                            color = colores.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private fun etiquetaRol(rol: Rol): String = when (rol) {
    Rol.CLIENTE -> "Cliente"
    Rol.REPOSTERA -> "Repostera"
}

@Preview(showBackground = true)
@Composable
private fun DrawerContenidoPreview() {
    SH01_PasteleriaCRUDTheme(darkTheme = false) {
        DrawerContenido(
            usuario = Usuario(
                id = 1,
                nombre = "Majito",
                telefono = null,
                email = "majobara@gmail.com",
                rol = Rol.CLIENTE
            ),
            destinos = Destinos.paraDrawer(Rol.CLIENTE),
            rutaActual = Rutas.NUEVO_PEDIDO,
            onDestinoClick = {},
            onCerrarSesion = {}
        )
    }
}
