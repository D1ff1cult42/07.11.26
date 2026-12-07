package ru.d1ff.bratuha42

import android.app.Application
import androidx.room.Room
import ru.d1ff.bratuha42.data.ShelfDatabase

class JournalApp : Application() {

    val database: ShelfDatabase by lazy {
        Room.databaseBuilder(this, ShelfDatabase::class.java, ShelfDatabase.FILE_NAME).build()
    }
}
