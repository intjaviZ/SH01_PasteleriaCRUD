package com.javiviz.sh01_pasteleriacrud.features.catalogo.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "configuracion_tamanos")
data class ConfiguracionTamanosEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    @ColumnInfo(name = "porciones_minimas") val porcionesMinimas: Int,
    @ColumnInfo(name = "porciones_maximas") val porcionesMaximas: Int,
    val multiplo: Int,
    @ColumnInfo(name = "opciones_porciones") val opcionesPorciones: List<Int>,
    @ColumnInfo(name = "umbral_distribucion") val umbralDistribucion: Int,
    @ColumnInfo(name = "dedicatoria_max_caracteres") val dedicatoriaMaxCaracteres: Int,
    @ColumnInfo(name = "margen_minimo_entrega_horas") val margenMinimoEntregaHoras: Int,
    @ColumnInfo(name = "metodos_pago") val metodosPago: List<String>,
    @ColumnInfo(name = "tipos_entrega") val tiposEntrega: List<String>,
    @ColumnInfo(name = "formatos_imagen_permitidos") val formatosImagenPermitidos: List<String>,
    @ColumnInfo(name = "tamano_maximo_imagen_bytes") val tamanoMaximoImagenBytes: Long,
    @ColumnInfo(name = "actualizado_en_epoch_millis") val actualizadoEnEpochMillis: Long
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}
