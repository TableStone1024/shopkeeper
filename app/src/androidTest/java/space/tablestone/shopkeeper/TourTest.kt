package space.tablestone.shopkeeper

import android.graphics.Bitmap
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * A guided tour against a real Tablestone store (demo4 on CI): sign in with an API key, read the
 * sales dashboard (SQL through Tablestone.query), open an order and change its status, and bump a
 * product's stock (functions through Tablestone.invoke). Screenshots land in the app's external
 * files dir for CI to collect.
 *   -e apiKey ts_...  -e adminPassword ...
 */
@RunWith(AndroidJUnit4::class)
class TourTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private val args = InstrumentationRegistry.getArguments()
    private val outDir by lazy { File(rule.activity.getExternalFilesDir(null), "tour").apply { mkdirs() } }
    private var shot = 0

    private fun snap(name: String) {
        rule.waitForIdle()
        Thread.sleep(700)                                       // let animations settle
        val bmp = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot() ?: return
        File(outDir, "%02d-%s.png".format(++shot, name)).outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun waitFor(tag: String, timeoutMs: Long = 60_000) =
        rule.waitUntil(timeoutMs) { rule.onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty() }

    @Test
    fun tour() {
        val apiKey = args.getString("apiKey") ?: error("pass -e apiKey")
        val password = args.getString("adminPassword") ?: error("pass -e adminPassword")
        rule.runOnUiThread { rule.activity.shopVm().signOut() }
        waitFor("apiKey")
        snap("sign-in")
        rule.onNodeWithTag("apiKey").performTextInput(apiKey)
        rule.onNodeWithTag("adminPassword").performTextInput(password)
        rule.onNodeWithTag("connect").performClick()

        waitFor("dashboard", 90_000)
        snap("sales-dashboard")

        rule.onNodeWithTag("tabOrders").performClick()
        waitFor("orders")
        rule.waitUntil(60_000) { rule.onAllNodes(hasTestTag("order-1")).fetchSemanticsNodes().isNotEmpty() || vm().orders.isNotEmpty() }
        snap("orders")
        val first = vm().orders.first()
        rule.onNodeWithTag("order-${first.id}").performClick()
        waitFor("orderSheet")
        snap("order-detail")
        val next = if (first.status == "paid") "shipped" else "paid"
        rule.onNodeWithTag("status-$next").performClick()
        rule.waitUntil(30_000) { vm().orders.first { it.id == first.id }.status == next }
        snap("order-marked-$next")
        rule.runOnUiThread { vm().openOrder = null }

        rule.onNodeWithTag("tabProducts").performClick()
        waitFor("products")
        rule.waitUntil(60_000) { vm().products.isNotEmpty() }
        snap("products")
        val p = vm().products.first()
        rule.onNodeWithTag("plus-${p.id}").performClick()
        rule.waitUntil(30_000) { vm().products.first { it.id == p.id }.stock == p.stock + 1 }
        snap("stock-updated")

        rule.onNodeWithTag("tabSales").performClick()
        rule.onNodeWithTag("refresh").performClick()
        waitFor("dashboard")
        snap("sales-after")
    }

    private fun vm(): ShopViewModel = rule.activity.shopVm()
}

private fun MainActivity.shopVm(): ShopViewModel =
    androidx.lifecycle.ViewModelProvider(this)[ShopViewModel::class.java]
