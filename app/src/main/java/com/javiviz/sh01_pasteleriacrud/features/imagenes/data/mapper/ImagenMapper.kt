package com.javiviz.sh01_pasteleriacrud.features.imagenes.data.mapper

import com.javiviz.sh01_pasteleriacrud.core.network.UrlImagenesHelper
import com.javiviz.sh01_pasteleriacrud.core.network.mapper.toEnumOrThrow
import com.javiviz.sh01_pasteleriacrud.core.network.mapper.toInstantOrThrow
import com.javiviz.sh01_pasteleriacrud.features.imagenes.data.dto.ImagenSubidaDto
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.model.ImagenSubida
import com.javiviz.sh01_pasteleriacrud.features.imagenes.domain.model.PropositoImagen

fun ImagenSubidaDto.toImagenSubida(): ImagenSubida = ImagenSubida(
    id = id,
    proposito = proposito.toEnumOrThrow<PropositoImagen>("proposito"),
    url = UrlImagenesHelper.resolverUrl(url) ?: UrlImagenesHelper.urlPorId(id),
    tipoMime = tipoMime,
    tamanoBytes = tamanoBytes,
    fechaSubida = fechaSubida.toInstantOrThrow()
)
