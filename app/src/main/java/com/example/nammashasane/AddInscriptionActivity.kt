package com.example.nammashasane

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.room.Room
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale

class AddInscriptionActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase

    private var imageUri: Uri? = null

    private val imagePicker =
        registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri: Uri? ->

            if (uri != null) {

                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

                imageUri = uri

                val previewImage =
                    findViewById<ImageView>(
                        R.id.previewImage
                    )

                previewImage.setImageURI(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(
            R.layout.activity_add_inscription
        )

        db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "inscription_database"
        ).build()

        val titleInput =
            findViewById<EditText>(
                R.id.titleInput
            )

        val storyInput =
            findViewById<EditText>(
                R.id.storyInput
            )

        val kannadaInput =
            findViewById<EditText>(
                R.id.kannadaInput
            )

        val districtInput =
            findViewById<EditText>(
                R.id.districtInput
            )

        val timePeriodInput =
            findViewById<EditText>(
                R.id.timePeriodInput
            )

        val locationNameInput =
            findViewById<EditText>(
                R.id.locationNameInput
            )

        val latitudeInput =
            findViewById<EditText>(
                R.id.latitudeInput
            )

        val longitudeInput =
            findViewById<EditText>(
                R.id.longitudeInput
            )

        val findCoordinatesButton =
            findViewById<Button>(
                R.id.findCoordinatesButton
            )

        val getLocationButton =
            findViewById<Button>(
                R.id.getLocationButton
            )

        val selectImageButton =
            findViewById<Button>(
                R.id.selectImageButton
            )

        val saveButton =
            findViewById<Button>(
                R.id.saveButton
            )

        // FIND COORDINATES

        findCoordinatesButton.setOnClickListener {

            try {

                val geocoder =
                    Geocoder(
                        this,
                        Locale.getDefault()
                    )

                val locationName =
                    locationNameInput.text.toString()

                val addressList =
                    geocoder.getFromLocationName(
                        locationName,
                        1
                    )

                if (
                    addressList != null &&
                    addressList.isNotEmpty()
                ) {

                    val address =
                        addressList[0]

                    latitudeInput.setText(
                        address.latitude.toString()
                    )

                    longitudeInput.setText(
                        address.longitude.toString()
                    )

                    Toast.makeText(
                        this,
                        "Coordinates Found",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    Toast.makeText(
                        this,
                        "Location Not Found",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {

                Toast.makeText(
                    this,
                    "Error Finding Location",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // CURRENT LOCATION

        getLocationButton.setOnClickListener {

            val fusedLocationClient =
                LocationServices
                    .getFusedLocationProviderClient(this)

            if (
                ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {

                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ),
                    100
                )

                return@setOnClickListener
            }

            fusedLocationClient.lastLocation
                .addOnSuccessListener { location ->

                    if (location != null) {

                        latitudeInput.setText(
                            location.latitude.toString()
                        )

                        longitudeInput.setText(
                            location.longitude.toString()
                        )

                        Toast.makeText(
                            this,
                            "Current Location Added",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
        }

        // IMAGE

        selectImageButton.setOnClickListener {

            imagePicker.launch("image/*")
        }

        // SAVE

        saveButton.setOnClickListener {

            CoroutineScope(Dispatchers.IO).launch {

                db.inscriptionDao().insert(

                    InscriptionEntity(

                        title =
                            titleInput.text.toString(),

                        story =
                            storyInput.text.toString(),

                        kannadaTranslation =
                            kannadaInput.text.toString(),

                        district =
                            districtInput.text.toString(),

                        timePeriod =
                            timePeriodInput.text.toString(),

                        imageUri =
                            imageUri.toString(),

                        latitude =
                            latitudeInput.text
                                .toString()
                                .toDouble(),

                        longitude =
                            longitudeInput.text
                                .toString()
                                .toDouble()
                    )
                )

                runOnUiThread {

                    Toast.makeText(
                        this@AddInscriptionActivity,
                        "Saved Successfully",
                        Toast.LENGTH_LONG
                    ).show()

                    finish()
                }
            }
        }
    }
}