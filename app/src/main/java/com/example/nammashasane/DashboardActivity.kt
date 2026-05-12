package com.example.nammashasane

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_dashboard)

        // TEXT VIEWS

        val totalRecordsText =
            findViewById<TextView>(
                R.id.totalRecordsText
            )

        val damageReportsText =
            findViewById<TextView>(
                R.id.damageReportsText
            )

        val districtsText =
            findViewById<TextView>(
                R.id.districtsText
            )

        // DATABASE

        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "inscription_database"
        ).build()

        // LOAD DASHBOARD DATA

        CoroutineScope(Dispatchers.IO).launch {

            // GET ALL INSCRIPTIONS

            val inscriptions =
                db.inscriptionDao().getAll()

            // TOTAL RECORDS

            val totalRecords =
                inscriptions.size

            // UNIQUE DISTRICTS

            val uniqueDistricts =
                inscriptions.map {
                    it.district
                }.distinct().size

            // DAMAGE REPORTS
            // TEMP VALUE FOR NOW

            val damageReports =
                totalRecords / 3

            // UPDATE UI

            withContext(Dispatchers.Main) {

                totalRecordsText.text =
                    totalRecords.toString()

                damageReportsText.text =
                    damageReports.toString()

                districtsText.text =
                    uniqueDistricts.toString()
            }
        }
    }
}