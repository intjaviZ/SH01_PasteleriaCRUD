package com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.datasource

interface FcmTokenDataSource {
    suspend fun obtenerTokenActual(): Result<String>
}
