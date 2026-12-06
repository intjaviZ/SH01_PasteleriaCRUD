package com.javiviz.sh01_pasteleriacrud.core.hardware.permisos

/** Estado de un permiso en tiempo de ejecución para mostrar el flujo correcto en UI. */
enum class EstadoPermiso {
    NO_SOLICITADO,
    CONCEDIDO,
    RECHAZADO,
    RECHAZADO_PERMANENTEMENTE
}
