package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Product::class, GoogleUser::class, Address::class, Order::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun googleUserDao(): GoogleUserDao
    abstract fun addressDao(): AddressDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "marketplace_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    val productDao = database.productDao()
                    val userDao = database.googleUserDao()
                    val addressDao = database.addressDao()

                    // Pre-populate database with default items
                    productDao.insertProduct(
                        Product(
                            name = "Mechanical Keyboard",
                            price = 89.00,
                            imageUrl = "https://images.unsplash.com/photo-1618384887929-16ec33fab9ef?w=500",
                            description = "RGB Backlit mechanical keyboard with blue switches."
                        )
                    )
                    productDao.insertProduct(
                        Product(
                            name = "Wireless Headphones",
                            price = 129.99,
                            imageUrl = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=500",
                            description = "Active noise cancelling over-ear headphones with 40h battery life."
                        )
                    )
                    productDao.insertProduct(
                        Product(
                            name = "Minimalist Watch",
                            price = 199.00,
                            imageUrl = "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=500",
                            description = "Sleek automatic timepiece with genuine leather strap."
                        )
                    )

                    // Pre-populate with default users for smooth immediate testing
                    userDao.insertUser(
                        GoogleUser(
                            email = "santossh650@gmail.com",
                            displayName = "Santossh Kumar",
                            photoUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
                            role = "BUYER"
                        )
                    )
                    userDao.insertUser(
                        GoogleUser(
                            email = "merchant@gmail.com",
                            displayName = "Sophiya Shrestha",
                            photoUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150",
                            role = "SELLER"
                        )
                    )

                    // Pre-populate with an address for Santossh
                    addressDao.insertAddress(
                        Address(
                            userEmail = "santossh650@gmail.com",
                            fullName = "Santossh Kumar",
                            phone = "+977-9841234567",
                            streetAddress = "Patan Durbar Square, House 42",
                            city = "Lalitpur",
                            state = "Bagmati Province",
                            postalCode = "44700"
                        )
                    )
                }
            }
        }
    }
}
