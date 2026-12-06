package ie.setu.placemark.main

import android.app.Application
import ie.setu.placemark.models.PlacemarkMemStore
import ie.setu.placemark.models.PlacemarkStore
import timber.log.Timber
import timber.log.Timber.i

class MainApp : Application() {

    val placemarks: PlacemarkStore = PlacemarkMemStore()

    override fun onCreate() {
        super.onCreate()
        Timber.plant(Timber.DebugTree())
        i("Placemark started")
    }
}
