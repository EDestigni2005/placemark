package ie.setu.placemark.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import ie.setu.placemark.R
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import android.content.Intent
import android.widget.Button
import ie.setu.placemark.main.MainApp
import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.activity.result.contract.ActivityResultContracts
import android.location.LocationManager
import android.os.CancellationSignal
import ie.setu.placemark.models.CarParkCatalogue

class MapPickerActivity : AppCompatActivity() {

    private lateinit var map: MapView
    private var selectedPoint: GeoPoint? = null
    private var marker: Marker? = null
    private var locationRequest: CancellationSignal? = null
    private val carParkMarkers = ArrayList<Marker>()

    private fun showExistingMarkers() {
        val app = application as MainApp

        for (parking in app.placemarks.findAll()) {
            val latitude = parking.latitude ?: continue
            val longitude = parking.longitude ?: continue

            val savedMarker = Marker(map)
            savedMarker.position = GeoPoint(latitude, longitude)
            savedMarker.title = parking.title
            savedMarker.snippet = getString(
                R.string.parking_price_display,
                parking.pricePerHour
            )
            savedMarker.setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
            )

            map.overlays.add(savedMarker)
        }

        map.invalidate()
    }

    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted =
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted =
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (fineGranted || coarseGranted) {
            useCurrentLocation()
        } else {
            Toast.makeText(
                this,
                "Location permission denied. You can still select a point manually.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().userAgentValue = packageName
        setContentView(R.layout.activity_map_picker)

        map = findViewById(R.id.map)
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)
        map.overlays.add(CopyrightOverlay(this))

        val latitude = intent.getDoubleExtra("latitude", 52.2570)
        val longitude = intent.getDoubleExtra("longitude", -7.1080)

        val start = GeoPoint(latitude, longitude)
        map.controller.setZoom(16.0)
        map.controller.setCenter(start)

        if (intent.hasExtra("latitude") && intent.hasExtra("longitude")) {
            setSelectedPoint(start)
        }

        val receiver = object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(point: GeoPoint): Boolean {
                setSelectedPoint(point)
                return true
            }

            override fun longPressHelper(point: GeoPoint): Boolean {
                setSelectedPoint(point)
                return true
            }
        }

        map.overlays.add(MapEventsOverlay(receiver))
        showExistingMarkers()
        showCarParkMarkers(start)

        findViewById<Button>(R.id.myLocationButton).setOnClickListener {
            useCurrentLocation()
        }

        findViewById<Button>(R.id.confirmLocationButton)
            .setOnClickListener {
                val point = selectedPoint ?: return@setOnClickListener

                val result = Intent()
                result.putExtra("latitude", point.latitude)
                result.putExtra("longitude", point.longitude)

                setResult(RESULT_OK, result)
                finish()
            }
    }

    private fun showCarParkMarkers(centre: GeoPoint) {
        for (oldMarker in carParkMarkers) {
            oldMarker.closeInfoWindow()
            map.overlays.remove(oldMarker)
        }
        carParkMarkers.clear()

        for (carPark in CarParkCatalogue.carParks) {
            val point = GeoPoint(
                carPark.latitude,
                carPark.longitude
            )

            val distance = centre.distanceToAsDouble(point)

            if (distance <= 2000.0) {
                val carParkMarker = Marker(map)

                carParkMarker.position = point
                carParkMarker.title = "Car park: ${carPark.name}"
                carParkMarker.snippet =
                    "${distance.toInt()} m away\n${carPark.priceInfo}"

                carParkMarker.setAnchor(
                    Marker.ANCHOR_CENTER,
                    Marker.ANCHOR_BOTTOM
                )

                map.overlays.add(carParkMarker)
                carParkMarkers.add(carParkMarker)
            }
        }

        map.invalidate()

        Toast.makeText(
            this,
            "${carParkMarkers.size} catalogue car parks within 2 km",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onResume() {
        super.onResume()
        map.onResume()
    }

    override fun onPause() {
        locationRequest?.cancel()
        locationRequest = null
        map.onPause()
        super.onPause()
    }

    private fun setSelectedPoint(point: GeoPoint) {
        selectedPoint = point

        if (marker == null) {
            val newMarker = Marker(map)
            newMarker.setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
            )

            map.overlays.add(newMarker)
            marker = newMarker
        }

        marker?.position = point
        marker?.title = "Selected parking location"
        map.invalidate()

        findViewById<Button>(R.id.confirmLocationButton).isEnabled = true
        showCarParkMarkers(point)
    }

    private fun useCurrentLocation() {
        val fineGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted && !coarseGranted) {
            locationPermissionRequest.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
            return
        }

        val locationManager = getSystemService(LocationManager::class.java)
        val providers = locationManager.getProviders(true)

        val provider = when {
            fineGranted && providers.contains(LocationManager.GPS_PROVIDER) ->
                LocationManager.GPS_PROVIDER

            providers.contains(LocationManager.NETWORK_PROVIDER) ->
                LocationManager.NETWORK_PROVIDER

            else -> {
                Toast.makeText(
                    this,
                    "No suitable location provider is enabled. Check device location settings or select a point manually.",
                    Toast.LENGTH_LONG
                ).show()
                return
            }
        }

        locationRequest?.cancel()
        val cancellation = CancellationSignal()
        locationRequest = cancellation

        Toast.makeText(this, "Finding your location…", Toast.LENGTH_SHORT).show()

        locationManager.getCurrentLocation(
            provider,
            cancellation,
            mainExecutor
        ) { location ->
            if (location == null) {
                Toast.makeText(
                    this,
                    "Could not find your location. Try again or select a point manually.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                val point = GeoPoint(location.latitude, location.longitude)
                setSelectedPoint(point)
                map.controller.setZoom(18.0)
                map.controller.animateTo(point)
            }
        }
    }
}