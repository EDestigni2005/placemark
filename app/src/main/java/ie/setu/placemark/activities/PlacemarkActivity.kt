package ie.setu.placemark.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import ie.setu.placemark.databinding.ActivityPlacemarkBinding
import ie.setu.placemark.main.MainApp
import ie.setu.placemark.models.PlacemarkModel
import timber.log.Timber
import timber.log.Timber.i
import android.view.Menu
import android.view.MenuItem
import ie.setu.placemark.R
import androidx.core.content.IntentCompat
import kotlin.random.Random
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts

class PlacemarkActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPlacemarkBinding
    var placemark = PlacemarkModel()
    var editMode = false
    lateinit var app : MainApp

    private val mapPicker = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data ?: return@registerForActivityResult

            placemark.latitude = data.getDoubleExtra("latitude", 0.0)
            placemark.longitude = data.getDoubleExtra("longitude", 0.0)

            binding.chooseLocation.setText(R.string.location_selected)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlacemarkBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbarAdd)

        app = application as MainApp
        i("Placemark activity started")

        val markToEdit = IntentCompat.getParcelableExtra(
            intent,
            "placemark_edit",
            PlacemarkModel::class.java
        )

        if (markToEdit != null) {
            placemark = markToEdit

            binding.placemarkTitle.setText(placemark.title)
            binding.placemarkDescription.setText(placemark.description)
            binding.parkingPrice.setText(placemark.pricePerHour.toString())

            if (placemark.latitude != null && placemark.longitude != null) {
                binding.chooseLocation.setText(R.string.location_selected)
            }

            editMode = true
            binding.btnAdd.setText(R.string.button_updateParking)
        }

        binding.chooseLocation.setOnClickListener {
            val mapIntent = Intent(this, MapPickerActivity::class.java)

            val latitude = placemark.latitude
            val longitude = placemark.longitude

            if (latitude != null && longitude != null) {
                mapIntent.putExtra("latitude", latitude)
                mapIntent.putExtra("longitude", longitude)
            }

            mapPicker.launch(mapIntent)
        }

        binding.btnAdd.setOnClickListener{
            placemark.title = binding.placemarkTitle.text.toString()
            placemark.description = binding.placemarkDescription.text.toString()
            val price = binding.parkingPrice.text.toString()
                .trim()
                .replace(',', '.')
                .toDoubleOrNull()

            if (price == null || !price.isFinite() || price < 0) {
                binding.parkingPrice.error = getString(R.string.error_parking_price)
                return@setOnClickListener
            }

            placemark.pricePerHour = price

            if (placemark.title.isNotEmpty() && placemark.description.isNotEmpty()){
                if(editMode) {
                    app.placemarks.update(placemark)
                } else {
                    app.placemarks.create(placemark)
                }

                i("Saved placemark: $placemark")
                setResult(RESULT_OK)
                finish()
            }
            else{
                Toast.makeText(
                    this,
                    R.string.error_parking_details,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_placemark, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.item_cancel -> {
                setResult(RESULT_CANCELED)
                finish()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }
}