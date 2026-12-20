package space.tablestone.shopkeeper

import android.content.Context
import com.tablestone.Tablestone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/*
 * Everything Shopkeeper knows about a store comes through the Tablestone Android library:
 *   - Tablestone.loginApiKey()  signs in with an API key from the dashboard (cached on the device)
 *   - Tablestone.query()        runs SQL on the store's MySQL database (the dashboard numbers)
 *   - Tablestone.invoke()       calls the store's serverless functions, /fn/shop-orders and
 *                               /fn/shop-products, straight on the store's own site
 * The store is the "Online store" template from tablestone.fluxionlabs.org/templates.
 */

const val SERVER = "https://tablestone.fluxionlabs.org/api"

class ShopException(message: String) : Exception(message)

data class Order(
    val id: Int, val customer: String, val email: String, val address: String, val note: String,
    val totalCents: Int, val status: String, val createdAt: String, val items: List<OrderItem>,
)
data class OrderItem(val name: String, val qty: Int, val priceCents: Int)
data class Product(
    val id: Int, val name: String, val priceCents: Int, val description: String, val emoji: String,
    val image: String, val stock: Int, val active: Boolean,
)
data class DayTotal(val day: String, val cents: Long, val orders: Int)
data class BestSeller(val name: String, val sold: Int, val cents: Long)
data class Dashboard(
    val revenueCents: Long, val orders: Int, val newOrders: Int, val shipped: Int,
    val days: List<DayTotal>, val bestSellers: List<BestSeller>, val lowStock: List<Pair<String, Int>>,
)

class Shop(context: Context) {
    private val prefs = context.getSharedPreferences("shopkeeper", Context.MODE_PRIVATE)
    private val ts = Tablestone(SERVER, File(context.filesDir, "tablestone-credentials.json").absolutePath)

    var site: String = prefs.getString("site", "") ?: ""; private set
    var database: String = prefs.getString("database", "") ?: ""; private set
    private var adminPassword: String = prefs.getString("admin", "") ?: ""
    val signedIn get() = database.isNotEmpty() && adminPassword.isNotEmpty()

    /** Sign in with an API key and remember which database the store uses. */
    suspend fun connect(apiKey: String, password: String, shortDb: String = "shop"): String = io {
        val login = check(ts.loginApiKey(apiKey.trim()))
        val user = login.getString("mysql_user")
        val dbs = login.optJSONArray("databases") ?: JSONArray()
        val full = "${user}_$shortDb"
        val found = (0 until dbs.length()).any { dbs.getJSONObject(it).getString("name") == full }
        if (!found) throw ShopException("This account has no database called \"$shortDb\". Create it on your dashboard and deploy the Online store template.")
        // the library cached the account (site address, database host); invoke() goes to that site
        adminPassword = password.trim()
        database = full
        site = user
        // a first call to make sure the password is right
        invokeJson("shop-orders", "GET", null)
        prefs.edit().putString("site", site).putString("database", database).putString("admin", adminPassword).apply()
        site
    }

    fun signOut() {
        runCatching { ts.logout() }
        prefs.edit().clear().apply()
        site = ""; database = ""; adminPassword = ""
    }

    /** Dashboard numbers: one query() call with four statements (one request, one credit). */
    suspend fun dashboard(): Dashboard = io {
        val res = check(ts.query(database, """
            SELECT COUNT(*) AS orders, COALESCE(SUM(total_cents), 0) AS revenue,
                   COALESCE(SUM(status = 'new'), 0) AS new_orders, COALESCE(SUM(status = 'shipped'), 0) AS shipped
              FROM orders WHERE status <> 'cancelled';
            SELECT DATE_FORMAT(DATE(created_at), '%Y-%m-%d') AS day, SUM(total_cents) AS cents, COUNT(*) AS n
              FROM orders WHERE status <> 'cancelled' AND created_at >= CURDATE() - INTERVAL 13 DAY
              GROUP BY DATE(created_at) ORDER BY day;
            SELECT i.name, SUM(i.qty) AS sold, SUM(i.qty * i.price_cents) AS cents
              FROM order_items i JOIN orders o ON o.id = i.order_id WHERE o.status <> 'cancelled'
              GROUP BY i.name ORDER BY sold DESC LIMIT 5;
            SELECT name, stock FROM products WHERE active = 1 AND stock < 10 ORDER BY stock LIMIT 5;
        """.trimIndent()))
        val st = res.getJSONArray("statements")
        fun rows(i: Int) = st.getJSONObject(i).optJSONArray("rows") ?: JSONArray()
        val totals = rows(0).optJSONObject(0) ?: JSONObject()
        val byDay = rows(1).objects().associate { it.getString("day") to DayTotal(it.getString("day"), it.num("cents").toLong(), it.num("n").toInt()) }
        val today = java.time.LocalDate.now()
        val days = (13 downTo 0).map { back ->
            val d = today.minusDays(back.toLong()).toString()
            byDay[d] ?: DayTotal(d, 0, 0)
        }
        Dashboard(
            revenueCents = totals.num("revenue").toLong(), orders = totals.num("orders").toInt(),
            newOrders = totals.num("new_orders").toInt(), shipped = totals.num("shipped").toInt(),
            days = days,
            bestSellers = rows(2).objects().map { BestSeller(it.getString("name"), it.num("sold").toInt(), it.num("cents").toLong()) },
            lowStock = rows(3).objects().map { it.getString("name") to it.num("stock").toInt() },
        )
    }

    suspend fun orders(): List<Order> = io {
        val data = invokeJson("shop-orders", "GET", null)
        data.getJSONArray("orders").objects().map { o ->
            Order(
                id = o.getInt("id"), customer = o.getString("customer_name"), email = o.getString("email"),
                address = o.getString("address"), note = o.optString("note", ""), totalCents = o.getInt("total_cents"),
                status = o.getString("status"), createdAt = o.getString("created_at"),
                items = o.getJSONArray("items").objects().map { OrderItem(it.getString("name"), it.getInt("qty"), it.getInt("price_cents")) },
            )
        }
    }

    suspend fun setStatus(orderId: Int, status: String) = io {
        invokeJson("shop-orders", "PATCH", JSONObject().put("id", orderId).put("status", status))
        Unit
    }

    suspend fun products(): List<Product> = io {
        invokeJson("shop-products", "GET", null).getJSONArray("products").objects().map { p ->
            Product(
                id = p.getInt("id"), name = p.getString("name"), priceCents = p.getInt("price_cents"),
                description = p.optString("description", ""), emoji = p.optString("emoji", ""),
                image = p.optString("image", ""), stock = p.optInt("stock", 0), active = p.optInt("active", 1) == 1,
            )
        }
    }

    suspend fun saveProduct(p: Product) = io {
        invokeJson("shop-products", "POST", JSONObject()
            .put("id", p.id).put("name", p.name).put("price", p.priceCents / 100.0).put("description", p.description)
            .put("emoji", p.emoji).put("image", p.image).put("stock", p.stock).put("active", p.active))
        Unit
    }

    // ------------------------------------------------------------------ library plumbing

    /** Call /fn/<name> on the store's site through Tablestone.invoke() and return the function's JSON. */
    private fun invokeJson(name: String, method: String, body: JSONObject?): JSONObject {
        val headers = JSONObject().put("X-Admin-Password", adminPassword)
        if (body != null) headers.put("Content-Type", "application/json")
        val reply = check(ts.invoke(name, method, body?.toString(), headers.toString()))
        val status = reply.optInt("status", 0)
        val json = reply.optJSONObject("json")
        if (status == 401) throw ShopException("The store's admin password was not accepted.")
        if (status !in 200..299) {
            val msg = json?.optJSONObject("error")?.optString("message") ?: "The store answered $status."
            throw ShopException(msg)
        }
        return json ?: throw ShopException("The store sent something unexpected.")
    }

    /** Every library call returns {"ok": true, ...} or {"ok": false, "error": {"message": ...}}. */
    private fun check(raw: String): JSONObject {
        val o = JSONObject(raw)
        if (!o.optBoolean("ok", false)) {
            throw ShopException(o.optJSONObject("error")?.optString("message") ?: "Something went wrong.")
        }
        return o
    }

    private suspend fun <T> io(block: () -> T): T = withContext(Dispatchers.IO) {
        try { block() } catch (e: ShopException) { throw e } catch (e: Exception) { throw ShopException(e.message ?: e.toString()) }
    }
}

fun JSONArray.objects(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }

/** Numbers from SQL can arrive as numbers or as strings (SUM gives decimals): read either. */
fun JSONObject.num(key: String): Double = when (val v = opt(key)) {
    is Number -> v.toDouble()
    is String -> v.toDoubleOrNull() ?: 0.0
    else -> 0.0
}

fun money(cents: Long): String = "%,.2f".format(cents / 100.0)
fun money(cents: Int): String = money(cents.toLong())
