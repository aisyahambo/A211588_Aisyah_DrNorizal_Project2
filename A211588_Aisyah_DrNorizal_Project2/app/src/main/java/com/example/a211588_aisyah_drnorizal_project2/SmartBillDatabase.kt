package com.example.a211588_aisyah_drnorizal_project2

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * ROOM DATABASE (Lab 5, Part 2.3)
 * entities = the tables in this database. version = change this if you change the table.
 */
@Database(entities = [Bill::class], version = 1, exportSchema = false)
abstract class SmartBillDatabase : RoomDatabase() {

    // Room creates the code for this DAO
    abstract fun billDao(): BillDao

    companion object {
        // SINGLETON: only ONE database object for the whole app.
        // @Volatile = every thread always sees the latest value.
        @Volatile
        private var Instance: SmartBillDatabase? = null

        fun getDatabase(context: Context): SmartBillDatabase {
            // If it already exists, return it. If not, create it.
            // synchronized = only one thread can create it at a time.
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(context, SmartBillDatabase::class.java, "smartbill_database")
                    .fallbackToDestructiveMigration(true)  // if version changes, rebuild the DB
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
