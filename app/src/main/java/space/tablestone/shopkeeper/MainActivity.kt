package space.tablestone.shopkeeper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import space.tablestone.shopkeeper.ui.ShopkeeperApp
import space.tablestone.shopkeeper.ui.ShopkeeperTheme

class MainActivity : ComponentActivity() {
    private val vm: ShopViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { ShopkeeperTheme { ShopkeeperApp(vm) } }
    }
}
