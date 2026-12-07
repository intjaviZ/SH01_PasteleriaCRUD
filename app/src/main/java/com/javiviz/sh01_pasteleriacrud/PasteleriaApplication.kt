package com.javiviz.sh01_pasteleriacrud

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import com.javiviz.sh01_pasteleriacrud.features.notificaciones.data.fcm.NotificacionSistemaHelper
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class PasteleriaApplication : Application(), SingletonImageLoader.Factory {

    @Inject
    lateinit var imageLoader: ImageLoader

    override fun onCreate() {
        super.onCreate()
        NotificacionSistemaHelper.crearCanal(this)
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader = imageLoader
}
