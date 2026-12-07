package ie.setu.placemark.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class PlacemarkModel(
    var title: String = "",
    var description: String = "",
    var id: Long = 0,
    var pricePerHour: Double = 0.0,
    var latitude: Double? = null,
    var longitude: Double? = null
) : Parcelable