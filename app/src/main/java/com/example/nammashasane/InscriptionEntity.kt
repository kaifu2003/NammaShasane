package com.example.nammashasane

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity

data class InscriptionEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,

    val story: String,

    val kannadaTranslation: String,

    val district: String,

    val timePeriod: String,

    val imageUri: String,

    val latitude: Double,

    val longitude: Double
)