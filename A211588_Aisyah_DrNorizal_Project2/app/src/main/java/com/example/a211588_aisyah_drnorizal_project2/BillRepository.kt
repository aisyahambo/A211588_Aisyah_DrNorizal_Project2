package com.example.a211588_aisyah_drnorizal_project2

import kotlinx.coroutines.flow.Flow

/**
 * REPOSITORY (Lab 5, Part 2.4)
 * The middle layer: ViewModel <-> Repository <-> DAO <-> Room.
 * The ViewModel only talks to the repository, so it does not need to know
 * where the data comes from (Room today, maybe the internet later).
 */
class BillRepository(private val billDao: BillDao) {

    fun getAllBills(): Flow<List<Bill>> = billDao.getAll()

    suspend fun insertBill(bill: Bill): Long = billDao.insert(bill)

    suspend fun updateBill(bill: Bill) = billDao.update(bill)

    suspend fun deleteBill(bill: Bill) = billDao.delete(bill)
}
