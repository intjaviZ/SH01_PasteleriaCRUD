package com.javiviz.sh01_pasteleriacrud.features.catalogo.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pasteles")
data class PastelEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    @ColumnInfo(name = "permite_relleno") val permiteRelleno: Boolean,
    @ColumnInfo(name = "precio_base_porcion") val precioBasePorcion: String,
    val activo: Boolean
)
