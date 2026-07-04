package com.example.data

import kotlinx.coroutines.flow.Flow

class ProductRepository(
    private val productDao: ProductDao,
    private val googleUserDao: GoogleUserDao,
    private val addressDao: AddressDao,
    private val orderDao: OrderDao
) {
    // Product methods
    val allProducts: Flow<List<Product>> = productDao.getAllProducts()

    suspend fun insert(product: Product) {
        productDao.insertProduct(product)
    }

    suspend fun deleteById(id: Int) {
        productDao.deleteProductById(id)
    }

    suspend fun clearAll() {
        productDao.clearAllProducts()
    }

    // Google User methods
    val allUsers: Flow<List<GoogleUser>> = googleUserDao.getAllUsers()

    suspend fun getUserByEmail(email: String): GoogleUser? {
        return googleUserDao.getUserByEmail(email)
    }

    suspend fun insertUser(user: GoogleUser) {
        googleUserDao.insertUser(user)
    }

    suspend fun deleteUser(user: GoogleUser) {
        googleUserDao.deleteUser(user)
    }

    // Address methods
    fun getAddressesByEmail(userEmail: String): Flow<List<Address>> {
        return addressDao.getAddressesByEmail(userEmail)
    }

    suspend fun insertAddress(address: Address) {
        addressDao.insertAddress(address)
    }

    suspend fun deleteAddressById(id: Int) {
        addressDao.deleteAddressById(id)
    }

    // Order methods
    val allOrders: Flow<List<Order>> = orderDao.getAllOrders()

    fun getOrdersByBuyer(buyerEmail: String): Flow<List<Order>> {
        return orderDao.getOrdersByBuyer(buyerEmail)
    }

    suspend fun insertOrder(order: Order) {
        orderDao.insertOrder(order)
    }

    suspend fun updateOrder(order: Order) {
        orderDao.updateOrder(order)
    }

    suspend fun updateOrderStatusAndRider(id: Int, status: String, riderName: String, riderContact: String) {
        orderDao.updateOrderStatusAndRider(id, status, riderName, riderContact)
    }

    suspend fun deleteOrderById(id: Int) {
        orderDao.deleteOrderById(id)
    }

    suspend fun clearAllOrders() {
        orderDao.clearAllOrders()
    }
}
