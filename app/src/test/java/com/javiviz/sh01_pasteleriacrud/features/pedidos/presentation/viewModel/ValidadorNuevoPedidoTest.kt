package com.javiviz.sh01_pasteleriacrud.features.pedidos.presentation.viewModel

import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.ConfiguracionTamanos
import com.javiviz.sh01_pasteleriacrud.features.catalogo.domain.model.PastelCatalogo
import com.javiviz.sh01_pasteleriacrud.features.pedidos.domain.model.TipoEntrega
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class ValidadorNuevoPedidoTest {

    private val config = ConfiguracionTamanos(
        porcionesMinimas = 10,
        porcionesMaximas = 100,
        multiplo = 10,
        opcionesPorciones = listOf(10, 20, 30, 40, 50),
        umbralDistribucion = 50,
        dedicatoriaMaxCaracteres = 50,
        margenMinimoEntregaHoras = 48
    )

    private val pastelConRelleno = PastelCatalogo(1, "Chocolate", true, BigDecimal("45"), true)

    @Test
    fun itemConImagenReferencia_haceColoresOpcionales() {
        val item = ItemFormUi(
            uid = 0,
            pastelId = 1,
            rellenoId = 2,
            porciones = 20,
            colorPrimario = "",
            colorSecundario = "",
            imagenReferenciaUriLocal = "content://media/picker/1"
        )

        val errores = ValidadorNuevoPedido.item(item, pastelConRelleno, config)

        assertFalse(errores.hayErrores())
        assertNull(errores.colorPrimario)
        assertNull(errores.colorSecundario)
    }

    @Test
    fun itemConPublicacionEImagenReferencia_reportaErrorDeOrigen() {
        val item = ItemFormUi(
            uid = 0,
            pastelId = 1,
            rellenoId = 2,
            porciones = 20,
            publicacionId = 5,
            imagenReferenciaUriLocal = "content://media/picker/1"
        )

        val errores = ValidadorNuevoPedido.item(item, pastelConRelleno, config)

        assertTrue(errores.hayErrores())
        assertNotNull(errores.origen)
    }

    @Test
    fun domicilioConUnaSolaCoordenada_reportaErrorUbicacion() {
        val errores = ValidadorNuevoPedido.direccionEntrega(
            tipoEntrega = TipoEntrega.DOMICILIO,
            direccion = "Av. Central 123",
            referencias = "",
            latitud = 16.7531,
            longitud = null
        )

        assertTrue(errores.hayErrores())
        assertNotNull(errores.ubicacion)
    }

    @Test
    fun recogerEnLocal_noValidaNiConstruyeDireccion() {
        val errores = ValidadorNuevoPedido.direccionEntrega(
            tipoEntrega = TipoEntrega.RECOGER_EN_LOCAL,
            direccion = "",
            referencias = "",
            latitud = null,
            longitud = null
        )
        val construida = ValidadorNuevoPedido.construirDireccionEntrega(
            tipoEntrega = TipoEntrega.RECOGER_EN_LOCAL,
            direccion = "Algo",
            referencias = "",
            latitud = 16.0,
            longitud = -93.0
        )

        assertFalse(errores.hayErrores())
        assertNull(construida)
    }
}
