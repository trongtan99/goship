package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class AppRepository(
    private val bookingDao: BookingDao,
    private val walletDao: WalletDao
) {
    val allBookings: Flow<List<BookingEntity>> = bookingDao.getAllBookings()
    
    val allTransactions: Flow<List<WalletTransactionEntity>> = walletDao.getAllTransactions()

    // Calculate current wallet balance reactively by summing deposits and subtracting payments
    val walletBalance: Flow<Double> = walletDao.getAllTransactions().map { transactions ->
        transactions.sumOf { 
            if (it.type == "DEPOSIT") it.amount else -it.amount 
        }
    }

    suspend fun insertBooking(booking: BookingEntity): Long {
        return bookingDao.insertBooking(booking)
    }

    suspend fun updateBookingStatus(id: Int, status: String) {
        bookingDao.updateStatus(id, status)
    }

    suspend fun updateBookingRating(id: Int, rating: Int) {
        bookingDao.updateRating(id, rating)
    }

    suspend fun deleteBooking(id: Int) {
        bookingDao.deleteBooking(id)
    }

    suspend fun insertTransaction(transaction: WalletTransactionEntity) {
        walletDao.insertTransaction(transaction)
    }

    suspend fun seedInitialDeposit() {
        val transactions = allTransactions.first()
        if (transactions.isEmpty()) {
            walletDao.insertTransaction(
                WalletTransactionEntity(
                    amount = 500000.0,
                    type = "DEPOSIT",
                    description = "Quà tặng trải nghiệm GoShip & Ride chào mừng!"
                )
            )
        }
    }
}
