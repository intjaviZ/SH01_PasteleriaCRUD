package com.javiviz.sh01_pasteleriacrud.features.catalogo.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rellenos")
data class RellenoEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val activo: Boolean
)
