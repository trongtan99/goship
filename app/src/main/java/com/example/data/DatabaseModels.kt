package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "RIDE" (Chở người) or "DELIVERY" (Giao hàng)
    val pickupLocation: String,
    val destinationLocation: String,
    val vehicleType: String, // "BIKE" (Xe máy), "CAR" (Ô tô), "PREMIUM" (Xe cao cấp)
    val price: Double,
    val paymentMethod: String, // "WALLET" (Ví điện tử), "CARD" (Thẻ liên kết), "CASH" (Tiền mặt)
    val paymentStatus: String, // "PAID", "PENDING"
    val senderName: String? = null,
    val senderPhone: String? = null,
    val receiverName: String? = null,
    val receiverPhone: String? = null,
    val parcelType: String? = null,
    val parcelWeight: Double? = null,
    val status: String, // "SIMULATING" (Đang di chuyển), "COMPLETED" (Hoàn thành), "CANCELLED" (Đã hủy)
    val timestamp: Long = System.currentTimeMillis(),
    val driverName: String,
    val driverVehicleNo: String,
    var rating: Int? = null
)

@Entity(tableName = "transactions")
data class WalletTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Double,
    val type: String, // "DEPOSIT" (Nạp tiền), "PAYMENT_RIDE" (Thanh toán gọi xe), "PAYMENT_DELIVERY" (Thanh toán giao hàng)
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings ORDER BY timestamp DESC")
    fun getAllBookings(): Flow<List<BookingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity): Long

    @Query("UPDATE bookings SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Int, status: String)

    @Query("UPDATE bookings SET rating = :rating WHERE id = :id")
    suspend fun updateRating(id: Int, rating: Int)

    @Query("DELETE FROM bookings WHERE id = :id")
    suspend fun deleteBooking(id: Int)
}

@Dao
interface WalletDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<WalletTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: WalletTransactionEntity)

    @Query("DELETE FROM transactions")
    suspend fun clearTransactions()
}

@Database(entities = [BookingEntity::class, WalletTransactionEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookingDao(): BookingDao
    abstract fun walletDao(): WalletDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "goship_ride_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
