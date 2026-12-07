package ie.setu.placemark.models

import kotlin.random.Random

class PlacemarkMemStore : PlacemarkStore {

    private val placemarks = ArrayList<PlacemarkModel>()

    override fun findAll(): List<PlacemarkModel> {
        return placemarks
    }

    override fun create(placemark: PlacemarkModel){
        placemark.id = Random.nextLong()
        placemarks.add(placemark.copy())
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
        }
    }

    override fun delete(placemark: PlacemarkModel){
        placemarks.removeAll {
            it.id == placemark.id
        }
    }

    override fun deleteAll() {
        placemarks.clear()
    }



}