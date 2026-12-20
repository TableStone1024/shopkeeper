package space.tablestone.shopkeeper

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

enum class Tab { Dashboard, Orders, Products }

class ShopViewModel(app: Application) : AndroidViewModel(app) {
    val shop = Shop(app)

    var signedIn by mutableStateOf(shop.signedIn); private set
    var tab by mutableStateOf(Tab.Dashboard)
    var loading by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null)
    var message by mutableStateOf<String?>(null)

    var dashboard by mutableStateOf<Dashboard?>(null); private set
    var orders by mutableStateOf<List<Order>>(emptyList()); private set
    var products by mutableStateOf<List<Product>>(emptyList()); private set
    var statusFilter by mutableStateOf<String?>(null)
    var openOrder by mutableStateOf<Order?>(null)
    var editProduct by mutableStateOf<Product?>(null)

    init { if (signedIn) refresh() }

    fun connect(apiKey: String, password: String, done: (Boolean) -> Unit = {}) = viewModelScope.launch {
        loading = true; error = null
        try {
            shop.connect(apiKey, password)
            signedIn = true
            refresh()
            done(true)
        } catch (e: ShopException) {
            error = e.message
            done(false)
        } finally { loading = false }
    }

    fun signOut() {
        shop.signOut(); signedIn = false
        dashboard = null; orders = emptyList(); products = emptyList(); tab = Tab.Dashboard
    }

    fun refresh() = viewModelScope.launch {
        loading = true; error = null
        try {
            when (tab) {
                Tab.Dashboard -> dashboard = shop.dashboard()
                Tab.Orders -> orders = shop.orders()
                Tab.Products -> products = shop.products()
            }
        } catch (e: ShopException) { error = e.message } finally { loading = false }
    }

    fun select(t: Tab) {
        tab = t
        val empty = when (t) { Tab.Dashboard -> dashboard == null; Tab.Orders -> orders.isEmpty(); Tab.Products -> products.isEmpty() }
        if (empty) refresh()
    }

    fun setStatus(order: Order, status: String) = viewModelScope.launch {
        try {
            shop.setStatus(order.id, status)
            orders = orders.map { if (it.id == order.id) it.copy(status = status) else it }
            openOrder = openOrder?.let { if (it.id == order.id) it.copy(status = status) else it }
            dashboard = null
            message = "Order #${order.id} marked $status"
        } catch (e: ShopException) { error = e.message }
    }

    fun save(p: Product) = viewModelScope.launch {
        try {
            shop.saveProduct(p)
            products = products.map { if (it.id == p.id) p else it }
            dashboard = null
            message = "${p.name} saved"
        } catch (e: ShopException) { error = e.message }
    }

    fun visibleOrders(): List<Order> = statusFilter?.let { s -> orders.filter { it.status == s } } ?: orders
}
