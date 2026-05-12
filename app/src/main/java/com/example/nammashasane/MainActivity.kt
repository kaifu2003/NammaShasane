package com.example.nammashasane

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.room.Room
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.infowindow.InfoWindow

class MainActivity : AppCompatActivity() {

    private lateinit var map: MapView

    private lateinit var db: AppDatabase

    private var selectedInscription:
            InscriptionEntity? = null

    // CUSTOM POPUP

    inner class CustomInfoWindow(
        mapView: MapView
    ) : InfoWindow(
        R.layout.custom_info_window,
        mapView
    ) {

        override fun onOpen(item: Any?) {

            val marker = item as Marker

            val data =
                marker.relatedObject
                        as InscriptionEntity

            val imageView =
                mView.findViewById<ImageView>(
                    R.id.popupImage
                )

            val titleView =
                mView.findViewById<TextView>(
                    R.id.popupTitle
                )

            val storyView =
                mView.findViewById<TextView>(
                    R.id.popupStory
                )

            val kannadaView =
                mView.findViewById<TextView>(
                    R.id.popupKannada
                )

            // IMAGE

            try {

                imageView.setImageURI(
                    Uri.parse(data.imageUri)
                )

            } catch (e: Exception) {

                imageView.setImageResource(
                    android.R.drawable.ic_menu_gallery
                )
            }

            // TEXT

            titleView.text =
                data.title

            storyView.text =
                data.story

            kannadaView.text =
                "Kannada:\n${data.kannadaTranslation}"
        }

        override fun onClose() {
        }
    }

    // LOAD MARKERS

    private fun loadMarkers() {

        map.overlays.clear()

        CoroutineScope(Dispatchers.IO).launch {

            val inscriptionList =
                db.inscriptionDao().getAll()

            runOnUiThread {

                for (item in inscriptionList) {

                    val marker = Marker(map)

                    marker.position = GeoPoint(
                        item.latitude,
                        item.longitude
                    )

                    marker.title =
                        item.title

                    marker.relatedObject =
                        item

                    marker.infoWindow =
                        CustomInfoWindow(map)

                    marker.setOnMarkerClickListener { clickedMarker, _ ->

                        // CLOSE SAME POPUP

                        if (
                            clickedMarker.isInfoWindowShown
                        ) {

                            clickedMarker.closeInfoWindow()

                            return@setOnMarkerClickListener true
                        }

                        // CLOSE OTHER POPUPS

                        map.overlays.forEach {

                            if (
                                it is Marker &&
                                it != clickedMarker
                            ) {

                                it.closeInfoWindow()
                            }
                        }

                        selectedInscription = item

                        clickedMarker.showInfoWindow()

                        true
                    }

                    map.overlays.add(marker)
                }

                map.invalidate()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        Configuration.getInstance().load(
            applicationContext,
            getSharedPreferences(
                "osmdroid",
                MODE_PRIVATE
            )
        )

        setContentView(
            R.layout.activity_main
        )

        // DATABASE

        db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "inscription_database"
        ).build()

        // MAP

        map = findViewById(R.id.map)

        map.setTileSource(
            TileSourceFactory.MAPNIK
        )

        map.setMultiTouchControls(true)

        // CLOSE POPUPS ON ZOOM / MOVE

        map.addMapListener(object :
            MapListener {

            override fun onScroll(
                event: ScrollEvent?
            ): Boolean {

                map.overlays.forEach {

                    if (it is Marker) {

                        it.closeInfoWindow()
                    }
                }

                return true
            }

            override fun onZoom(
                event: ZoomEvent?
            ): Boolean {

                map.overlays.forEach {

                    if (it is Marker) {

                        it.closeInfoWindow()
                    }
                }

                return true
            }
        })

        val startPoint =
            GeoPoint(
                20.5937,
                78.9629
            )

        val mapController =
            map.controller

        mapController.setZoom(5.0)

        mapController.setCenter(startPoint)

        // CLICK MAP TO CLOSE POPUPS

        map.setOnClickListener {

            map.overlays.forEach {

                if (it is Marker) {

                    it.closeInfoWindow()
                }
            }
        }

        // ADD BUTTON

        val addButton =
            findViewById<FloatingActionButton>(
                R.id.addButton
            )

        addButton.setOnClickListener {

            startActivity(

                Intent(
                    this,
                    AddInscriptionActivity::class.java
                )
            )
        }

        // DASHBOARD BUTTON

        val dashboardButton =
            findViewById<Button>(
                R.id.dashboardButton
            )

        dashboardButton.setOnClickListener {

            startActivity(

                Intent(
                    this,
                    DashboardActivity::class.java
                )
            )
        }

        // REPORT BUTTON

        val reportButton =
            findViewById<Button>(
                R.id.reportButton
            )

        reportButton.setOnClickListener {

            if (selectedInscription != null) {

                Toast.makeText(
                    this,
                    "Damage reported for: ${
                        selectedInscription!!.title
                    }",
                    Toast.LENGTH_LONG
                ).show()

            } else {

                Toast.makeText(
                    this,
                    "Select a heritage location first.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        // SEARCH BAR

        val searchBar =
            findViewById<EditText>(
                R.id.searchBar
            )

        searchBar.addTextChangedListener(

            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {

                    val query =
                        s.toString()
                            .lowercase()

                    map.overlays.clear()

                    CoroutineScope(
                        Dispatchers.IO
                    ).launch {

                        val inscriptionList =
                            db.inscriptionDao()
                                .getAll()

                        runOnUiThread {

                            for (item in inscriptionList) {

                                if (
                                    item.title
                                        .lowercase()
                                        .contains(query)
                                ) {

                                    val marker =
                                        Marker(map)

                                    marker.position =
                                        GeoPoint(
                                            item.latitude,
                                            item.longitude
                                        )

                                    marker.title =
                                        item.title

                                    marker.relatedObject =
                                        item

                                    marker.infoWindow =
                                        CustomInfoWindow(map)

                                    marker.setOnMarkerClickListener { clickedMarker, _ ->

                                        if (
                                            clickedMarker.isInfoWindowShown
                                        ) {

                                            clickedMarker.closeInfoWindow()

                                            return@setOnMarkerClickListener true
                                        }

                                        map.overlays.forEach {

                                            if (
                                                it is Marker &&
                                                it != clickedMarker
                                            ) {

                                                it.closeInfoWindow()
                                            }
                                        }

                                        selectedInscription =
                                            item

                                        clickedMarker.showInfoWindow()

                                        true
                                    }

                                    map.overlays.add(marker)
                                }
                            }

                            map.invalidate()
                        }
                    }
                }

                override fun afterTextChanged(
                    s: Editable?
                ) {
                }
            }
        )

        // INITIAL LOAD

        loadMarkers()
    }

    override fun onResume() {

        super.onResume()

        loadMarkers()
    }
}