package ie.setu.placemark.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import ie.setu.placemark.R
import ie.setu.placemark.adapters.PlacemarkAdapter
import ie.setu.placemark.databinding.ActivityPlacemarkListBinding
import ie.setu.placemark.main.MainApp
import ie.setu.placemark.adapters.OnMarkListener
import ie.setu.placemark.models.PlacemarkModel
import timber.log.Timber
import androidx.appcompat.app.AlertDialog

class PlacemarkListActivity : AppCompatActivity() {

    lateinit var app: MainApp
    private lateinit var binding : ActivityPlacemarkListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlacemarkListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.toolbar.title = getString(R.string.title_parking_list)
        setSupportActionBar(binding.toolbar)

        app = application as MainApp

        val layoutManager = LinearLayoutManager(this)
        binding.recyclerView.layoutManager = layoutManager
        binding.recyclerView.adapter = PlacemarkAdapter(
            app.placemarks.findAll(),
            object : OnMarkListener {
                override fun onMarkClick(mark: PlacemarkModel) {
                    val launcherIntent =
                        Intent(this@PlacemarkListActivity, PlacemarkActivity::class.java)

                    launcherIntent.putExtra("placemark_edit", mark)
                    getResult.launch(launcherIntent)
                }

                override fun onMarkLongClick(mark: PlacemarkModel): Boolean {
                    AlertDialog.Builder(this@PlacemarkListActivity)
                        .setTitle("Delete Parking")
                        .setMessage("Are you sure you want to delete ${mark.title}?")
                        .setPositiveButton("Delete") { _, _ ->
                            val index = app.placemarks.findAll().indexOfFirst {
                                it.id == mark.id
                            }

                            if (index != -1) {
                                app.placemarks.delete(mark)
                                binding.recyclerView.adapter?.notifyItemRemoved(index)
                            }
                        }
                        .setNegativeButton("Cancel", null)
                        .show()

                    return true
                }
            }
        )

    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean{
        menuInflater.inflate(R.menu.menu_main, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.item_add -> {
                val launcherIntent =
                    Intent(this, PlacemarkActivity::class.java)
                getResult.launch(launcherIntent)
                return true
            }

            R.id.item_delete_all -> {
                AlertDialog.Builder(this)
                    .setTitle("Delete all saved parking?")
                    .setMessage("This will remove all your saved parking entries.")
                    .setPositiveButton("Delete All") { _, _ ->
                        app.placemarks.deleteAll()
                        binding.recyclerView.adapter?.notifyDataSetChanged()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()

                return true
            }
        }

        return super.onOptionsItemSelected(item)
    }

    private val getResult =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            if (it.resultCode == Activity.RESULT_OK) {
                binding.recyclerView.adapter?.notifyDataSetChanged()
            }
        }
}