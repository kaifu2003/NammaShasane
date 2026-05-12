package com.example.nammashasane

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [InscriptionEntity::class],
    version = 4
)

abstract class AppDatabase : RoomDatabase() {

    abstract fun inscriptionDao(): InscriptionDao
}