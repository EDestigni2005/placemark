package ie.setu.placemark.main

import android.app.Application
import ie.setu.placemark.models.PlacemarkJSONStore
import ie.setu.placemark.models.PlacemarkStore
import timber.log.Timber
import timber.log.Timber.i
import java.io.File

class MainApp : Application() {

    lateinit var placemarks: PlacemarkStore

    override fun onCreate() {
        super.onCreate()
        Timber.plant(Timber.DebugTree())
        val file = File(filesDir, "parking.json")
        placemarks = PlacemarkJSONStore(file)
        i("Placemark started")
    }
}
