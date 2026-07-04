package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MarketplaceViewModel(private val repository: ProductRepository) : ViewModel() {

    // All available products
    val allProducts: StateFlow<List<Product>> = repository.allProducts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current Google User state (null means not logged in)
    private val _currentUser = MutableStateFlow<GoogleUser?>(null)
    val currentUser: StateFlow<GoogleUser?> = _currentUser.asStateFlow()

    // Registered Google accounts in the app
    val googleUsers: StateFlow<List<GoogleUser>> = repository.allUsers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Active User's Addresses (updates reactively when user changes)
    @OptIn(ExperimentalCoroutinesApi::class)
    val userAddresses: StateFlow<List<Address>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) {
                repository.getAddressesByEmail(user.email)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Orders Flow:
    // If the logged in user is a SELLER, they see ALL orders so they can manage status and assign riders.
    // If BUYER, they see only their own orders.
    @OptIn(ExperimentalCoroutinesApi::class)
    val orders: StateFlow<List<Order>> = combine(_currentUser, repository.allOrders) { user, allOrdersList ->
        if (user == null) {
            emptyList()
        } else if (user.role == "SELLER") {
            allOrdersList // Sellers see everything
        } else {
            allOrdersList.filter { it.buyerEmail == user.email } // Buyers see only their orders
        }
    }
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun loginWithGoogle(email: String, name: String, photoUrl: String, role: String) {
        viewModelScope.launch {
            val user = GoogleUser(
                email = email,
                displayName = name,
                photoUrl = photoUrl,
                role = role
            )
            repository.insertUser(user)
            _currentUser.value = user
        }
    }

    fun switchUserRole(newRole: String) {
        val current = _currentUser.value ?: return
        viewModelScope.launch {
            val updated = current.copy(role = newRole)
            repository.insertUser(updated)
            _currentUser.value = updated
        }
    }

    fun logout() {
        _currentUser.value = null
    }

    fun publishProduct(name: String, price: Double, imageUrl: String, description: String) {
        viewModelScope.launch {
            val finalImg = if (imageUrl.isBlank()) {
                "https://images.unsplash.com/photo-1531403009284-440f080d1e12?w=500"
            } else {
                imageUrl
            }
            val product = Product(
                name = name,
                price = price,
                imageUrl = finalImg,
                description = description
            )
            repository.insert(product)
        }
    }

    fun deleteProduct(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    // Address Management
    fun addAddress(fullName: String, phone: String, streetAddress: String, city: String, state: String, postalCode: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val address = Address(
                userEmail = user.email,
                fullName = fullName,
                phone = phone,
                streetAddress = streetAddress,
                city = city,
                state = state,
                postalCode = postalCode
            )
            repository.insertAddress(address)
        }
    }

    fun removeAddress(addressId: Int) {
        viewModelScope.launch {
            repository.deleteAddressById(addressId)
        }
    }

    // Order Management
    fun placeOrder(product: Product, address: String, paymentMethod: String, isPaid: Boolean) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val order = Order(
                buyerEmail = user.email,
                productId = product.id,
                productName = product.name,
                productPrice = product.price,
                productImageUrl = product.imageUrl,
                status = "Pending",
                paymentMethod = paymentMethod,
                paymentStatus = if (isPaid) "Paid" else "Pending",
                deliveryAddress = address
            )
            repository.insertOrder(order)
        }
    }

    fun updateOrderStatusAndRider(orderId: Int, status: String, riderName: String, riderContact: String) {
        viewModelScope.launch {
            repository.updateOrderStatusAndRider(orderId, status, riderName, riderContact)
        }
    }

    fun clearAllOrders() {
        viewModelScope.launch {
            repository.clearAllOrders()
        }
    }
}

class MarketplaceViewModelFactory(private val repository: ProductRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MarketplaceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MarketplaceViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
