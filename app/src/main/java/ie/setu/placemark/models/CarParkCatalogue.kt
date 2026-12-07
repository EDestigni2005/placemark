package ie.setu.placemark.models

object CarParkCatalogue {

    val carParks = listOf(
        CarParkModel(
            name = "Bolton Street Car Park",
            latitude = 52.258789,
            longitude = -7.105626,
            priceInfo = "€1.00/hour; check signs for free periods"
        ),
        CarParkModel(
            name = "Waterside Car Park",
            latitude = 52.256597,
            longitude = -7.108974,
            priceInfo = "€1.00/hour; €3.60 daily cap"
        ),
        CarParkModel(
            name = "Millars Marsh Car Park",
            latitude = 52.255261,
            longitude = -7.110586,
            priceInfo = "€1.00/hour; €3.60 daily cap"
        )
    )
}