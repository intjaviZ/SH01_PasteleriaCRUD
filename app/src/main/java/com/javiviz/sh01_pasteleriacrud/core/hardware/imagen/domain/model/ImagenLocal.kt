package com.javiviz.sh01_pasteleriacrud.core.hardware.imagen.domain.model

data class ImagenLocal(
    val bytes: ByteArray,
    val nombreArchivo: String,
    val tipoMime: String,
    val tamanoBytes: Long = bytes.size.toLong()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ImagenLocal) return false
        return bytes.contentEquals(other.bytes) &&
            nombreArchivo == other.nombreArchivo &&
            tipoMime == other.tipoMime &&
            tamanoBytes == other.tamanoBytes
    }

    override fun hashCode(): Int {
        var result = bytes.contentHashCode()
        result = 31 * result + nombreArchivo.hashCode()
        result = 31 * result + tipoMime.hashCode()
        result = 31 * result + tamanoBytes.hashCode()
        return result
    }
}
