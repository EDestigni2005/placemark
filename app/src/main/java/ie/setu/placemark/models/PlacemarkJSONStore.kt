package ie.setu.placemark.models

import java.io.File
import kotlin.random.Random
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken



class PlacemarkJSONStore(private val file: File) : PlacemarkStore {

    private val placemarks = ArrayList<PlacemarkModel>()
    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()
    init {
        load()
    }

    private fun load() {
        if (!file.exists()) return

        val type = object : TypeToken<ArrayList<PlacemarkModel>>() {}.type

        val loaded: ArrayList<PlacemarkModel> =
            gson.fromJson(file.readText(), type) ?: arrayListOf()

        placemarks.clear()
        placemarks.addAll(loaded)
    }

    override fun findAll(): List<PlacemarkModel> {
        return placemarks
    }

    override fun create(placemark: PlacemarkModel){
        placemark.id = Random.nextLong()
        placemarks.add(placemark.copy())
        save()
    }

    override fun update(placemark: PlacemarkModel) {
        val existingMark = placemarks.find {
            it.id == placemark.id
        }

        if (existingMark != null) {
            existingMark.title = placemark.title
            existingMark.description = placemark.description
            existingMark.pricePerHour = placemark.pricePerHour
            existingMark.latitude = placemark.latitude
            existingMark.longitude = placemark.longitude
            save()

        }
    }

    override fun delete(placemark: PlacemarkModel){
        placemarks.removeAll {
            it.id == placemark.id
        }
        save()
    }

    override fun deleteAll() {
        placemarks.clear()
        save()
    }

    private fun save() {
        file.parentFile?.mkdirs()
        file.writeText(gson.toJson(placemarks))
    }



}