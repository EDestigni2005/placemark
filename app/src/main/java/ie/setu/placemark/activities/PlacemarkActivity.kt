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

class PlacemarkActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPlacemarkBinding
    var placemark = PlacemarkModel()
    var editMode = false
    lateinit var app : MainApp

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

        if(markToEdit != null) {
            placemark = markToEdit
            binding.placemarkTitle.setText(placemark.title)
            binding.placemarkDescription.setText(placemark.description)

            editMode = true
            binding.btnAdd.text = "Update Parking"
        }

        binding.btnAdd.setOnClickListener{
            placemark.title = binding.placemarkTitle.text.toString()
            placemark.description = binding.placemarkDescription.text.toString()

            if (placemark.title.isNotEmpty() && placemark.description.isNotEmpty()){
                if(editMode) {
                    val existingMark = app.placemarks.find {
                        it.id == placemark.id
                    }

                    if (existingMark == null) {
                        Toast.makeText(this, "Parking entry not found", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }

                    existingMark.title = placemark.title
                    existingMark.description = placemark.description
                } else {
                    placemark.id = Random.nextLong()
                    app.placemarks.add(placemark.copy())
                }

                i("Saved placemark: $placemark")

                for (i in app.placemarks.indices){
                    i("Placemark[$i}:${this.app.placemarks[i]}")
                }
                setResult(RESULT_OK)
                finish()
            }
            else{
                Toast.makeText(applicationContext, "Please Enter a Title", Toast.LENGTH_LONG).show()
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