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

class MapPickerActivity : AppCompatActivity() {

    private lateinit var map: MapView
    private var selectedPoint: GeoPoint? = null
    private var marker: Marker? = null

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().userAgentValue = packageName
        setContentView(R.layout.activity_map_picker)

        map = findViewById(R.id.map)
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)
        map.overlays.add(CopyrightOverlay(this))

        val latitude = intent.getDoubleExtra("latitude", 52.245954)
        val longitude = intent.getDoubleExtra("longitude", -7.139539)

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

    override fun onResume() {
        super.onResume()
        map.onResume()
    }

    override fun onPause() {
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
    }
}