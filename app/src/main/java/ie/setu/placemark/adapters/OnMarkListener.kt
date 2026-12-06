package ie.setu.placemark.adapters

import ie.setu.placemark.models.PlacemarkModel

interface OnMarkListener {
    fun onMarkClick(mark: PlacemarkModel)
    fun onMarkLongClick(mark: PlacemarkModel): Boolean
}