package com.example.a211588_aisyah_drnorizal_project2

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BillDao {

    // Add a new bill. Returns the new row id that Room generated.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(bill: Bill): Long

    // Change an existing bill (used for "Mark as Paid")
    @Update
    suspend fun update(bill: Bill)

    // Remove a bill
    @Delete
    suspend fun delete(bill: Bill)

    // Get every bill, newest first.
    // Flow = Room sends a NEW list automatically every time the table changes.
    @Query("SELECT * FROM bills ORDER BY id DESC")
    fun getAll(): Flow<List<Bill>>
}
