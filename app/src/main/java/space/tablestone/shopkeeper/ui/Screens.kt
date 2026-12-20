@file:OptIn(ExperimentalMaterial3Api::class)

package space.tablestone.shopkeeper.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import space.tablestone.shopkeeper.BestSeller
import space.tablestone.shopkeeper.Dashboard
import space.tablestone.shopkeeper.Order
import space.tablestone.shopkeeper.Product
import space.tablestone.shopkeeper.ShopViewModel
import space.tablestone.shopkeeper.Tab
import space.tablestone.shopkeeper.money

val STATUSES = listOf("new", "paid", "shipped", "cancelled")

@Composable
fun ShopkeeperApp(vm: ShopViewModel) {
    if (!vm.signedIn) SetupScreen(vm) else MainScreen(vm)
}

/* ====================================================================== sign in */

@Composable
fun SetupScreen(vm: ShopViewModel) {
    var key by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).imePadding()
    ) {
        Box(
            Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Terracotta, Color(0xFFD9774B))))
                .statusBarsPadding().padding(horizontal = 28.dp, vertical = 40.dp)
        ) {
            Column {
                Surface(shape = RoundedCornerShape(18.dp), color = Color.White.copy(alpha = 0.18f)) {
                    Icon(Icons.Filled.Storefront, null, tint = Color.White, modifier = Modifier.padding(14.dp).size(34.dp))
                }
                Spacer(Modifier.height(20.dp))
                Text("Shopkeeper", style = MaterialTheme.typography.displaySmall, color = Color.White)
                Text("Run your Tablestone store from your pocket: sales, orders and stock, live.",
                    style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.9f))
            }
        }
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Connect your store", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = key, onValueChange = { key = it }, label = { Text("API key") }, singleLine = true,
                placeholder = { Text("ts_…") }, leadingIcon = { Icon(Icons.Filled.Key, null) },
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace),
                modifier = Modifier.fillMaxWidth().testTag("apiKey"),
            )
            OutlinedTextField(
                value = password, onValueChange = { password = it }, label = { Text("Store admin password") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(), leadingIcon = { Icon(Icons.Filled.Lock, null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth().testTag("adminPassword"),
            )
            vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
            Button(
                onClick = { vm.connect(key, password) }, enabled = !vm.loading && key.isNotBlank() && password.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("connect"), shape = RoundedCornerShape(14.dp),
            ) {
                if (vm.loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                else Text("Connect")
            }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Where these come from", style = MaterialTheme.typography.titleMedium)
                    Text("• API key: your Tablestone dashboard → API keys.", style = MaterialTheme.typography.bodyMedium)
                    Text("• Store admin password: the README of the Online store template you deployed.", style = MaterialTheme.typography.bodyMedium)
                    Text("Shopkeeper talks to your store through the Tablestone Android library: SQL for the numbers, your store's functions for orders and products.",
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

/* ====================================================================== main */

@Composable
fun MainScreen(vm: ShopViewModel) {
    val snack = remember { SnackbarHostState() }
    LaunchedEffect(vm.message) { vm.message?.let { snack.showSnackbar(it); vm.message = null } }
    LaunchedEffect(vm.error) { vm.error?.let { snack.showSnackbar(it); vm.error = null } }
    var menu by remember { mutableStateOf(false) }
    val newCount = vm.orders.count { it.status == "new" }.takeIf { vm.orders.isNotEmpty() } ?: vm.dashboard?.newOrders ?: 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(when (vm.tab) { Tab.Dashboard -> "Today at the shop"; Tab.Orders -> "Orders"; Tab.Products -> "Products" },
                            style = MaterialTheme.typography.titleLarge)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFF2FA36B)))
                            Spacer(Modifier.width(6.dp))
                            Text("Live · ${vm.shop.database}", style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { vm.refresh() }, modifier = Modifier.testTag("refresh")) { Icon(Icons.Filled.Refresh, "Refresh") }
                    Box {
                        IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, "More") }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(text = { Text("Sign out") }, leadingIcon = { Icon(Icons.AutoMirrored.Filled.Logout, null) },
                                onClick = { menu = false; vm.signOut() })
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                NavigationBarItem(selected = vm.tab == Tab.Dashboard, onClick = { vm.select(Tab.Dashboard) },
                    icon = { Icon(Icons.Filled.Insights, null) }, label = { Text("Sales") }, modifier = Modifier.testTag("tabSales"))
                NavigationBarItem(selected = vm.tab == Tab.Orders, onClick = { vm.select(Tab.Orders) },
                    icon = { BadgedBox(badge = { if (newCount > 0) Badge { Text("$newCount") } }) { Icon(Icons.Filled.Receipt, null) } },
                    label = { Text("Orders") }, modifier = Modifier.testTag("tabOrders"))
                NavigationBarItem(selected = vm.tab == Tab.Products, onClick = { vm.select(Tab.Products) },
                    icon = { Icon(Icons.Filled.Inventory2, null) }, label = { Text("Products") }, modifier = Modifier.testTag("tabProducts"))
            }
        },
        snackbarHost = { SnackbarHost(snack) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { pad ->
        PullToRefreshBox(isRefreshing = vm.loading, onRefresh = { vm.refresh() }, modifier = Modifier.padding(pad).fillMaxSize()) {
            when (vm.tab) {
                Tab.Dashboard -> DashboardScreen(vm.dashboard)
                Tab.Orders -> OrdersScreen(vm)
                Tab.Products -> ProductsScreen(vm)
            }
        }
    }
    vm.openOrder?.let { OrderSheet(vm, it) }
    vm.editProduct?.let { EditProductDialog(vm, it) }
}

/* ====================================================================== dashboard */

@Composable
fun DashboardScreen(d: Dashboard?) {
    if (d == null) { Box(Modifier.fillMaxSize()) {}; return }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.testTag("dashboard")) {
        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.Transparent)) {
                Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Terracotta, Color(0xFFE08A5C)))).padding(22.dp)) {
                    Column {
                        Text("Revenue", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelLarge)
                        Text(money(d.revenueCents), color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp)
                        Text("from ${d.orders} order${if (d.orders == 1) "" else "s"}" +
                            (if (d.orders > 0) " · ${money(d.revenueCents / d.orders)} on average" else ""),
                            color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Stat("To pack", "${d.newOrders}", "new orders", Modifier.weight(1f), highlight = d.newOrders > 0)
                Stat("Shipped", "${d.shipped}", "orders", Modifier.weight(1f))
                Stat("Low stock", "${d.lowStock.size}", "products", Modifier.weight(1f), warn = d.lowStock.isNotEmpty())
            }
        }
        item { SalesChart(d) }
        item { BestSellers(d.bestSellers) }
        if (d.lowStock.isNotEmpty()) item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF4E0))) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Warning, null, tint = Color(0xFFB7791F))
                        Spacer(Modifier.width(8.dp))
                        Text("Running low", style = MaterialTheme.typography.titleMedium, color = Color(0xFF6B4A0E))
                    }
                    d.lowStock.forEach { (name, stock) ->
                        Row { Text(name, Modifier.weight(1f), color = Color(0xFF6B4A0E)); Text("$stock left", fontWeight = FontWeight.SemiBold, color = Color(0xFF6B4A0E)) }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
fun Stat(label: String, value: String, sub: String, modifier: Modifier, highlight: Boolean = false, warn: Boolean = false) {
    val bg = when { highlight -> MaterialTheme.colorScheme.primaryContainer; warn -> Color(0xFFFFF4E0); else -> MaterialTheme.colorScheme.surfaceContainerLowest }
    Card(modifier, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = bg)) {
        Column(Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(sub, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun SalesChart(d: Dashboard) {
    val max = (d.days.maxOfOrNull { it.cents } ?: 0L).coerceAtLeast(1L)
    val grow by animateFloatAsState(1f, label = "bars")
    val barColor = MaterialTheme.colorScheme.primary
    val emptyColor = MaterialTheme.colorScheme.outlineVariant
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text("Last 14 days", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text("${money(d.days.sumOf { it.cents })} · ${d.days.sumOf { it.orders }} orders",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(14.dp))
            Canvas(Modifier.fillMaxWidth().height(130.dp)) {
                val n = d.days.size
                val gap = 6.dp.toPx()
                val w = (size.width - gap * (n - 1)) / n
                d.days.forEachIndexed { i, day ->
                    val h = if (day.cents > 0) (day.cents.toFloat() / max * (size.height - 4.dp.toPx())).coerceAtLeast(4.dp.toPx()) * grow else 3.dp.toPx()
                    drawRoundRect(
                        color = if (day.cents > 0) barColor else emptyColor,
                        topLeft = Offset(i * (w + gap), size.height - h), size = Size(w, h),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row {
                Text(shortDay(d.days.first().day), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                Text("today", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun BestSellers(items: List<BestSeller>) {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Best sellers", style = MaterialTheme.typography.titleMedium)
            if (items.isEmpty()) Text("No sales yet — share your shop's link!", color = MaterialTheme.colorScheme.onSurfaceVariant)
            val top = (items.maxOfOrNull { it.sold } ?: 1).coerceAtLeast(1)
            items.forEachIndexed { i, b ->
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${i + 1}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(22.dp))
                        Text(b.name, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${b.sold} sold", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(10.dp))
                        Text(money(b.cents), fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(progress = { b.sold.toFloat() / top }, modifier = Modifier.fillMaxWidth().padding(start = 22.dp).height(6.dp).clip(RoundedCornerShape(3.dp)),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant)
                }
            }
        }
    }
}

/* ====================================================================== orders */

@Composable
fun OrdersScreen(vm: ShopViewModel) {
    Column(Modifier.fillMaxSize()) {
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { FilterChip(selected = vm.statusFilter == null, onClick = { vm.statusFilter = null }, label = { Text("All ${vm.orders.size}") }) }
            items(STATUSES) { s ->
                val n = vm.orders.count { it.status == s }
                FilterChip(selected = vm.statusFilter == s, onClick = { vm.statusFilter = if (vm.statusFilter == s) null else s },
                    label = { Text("${s.replaceFirstChar { it.uppercase() }} $n") })
            }
        }
        val list = vm.visibleOrders()
        if (list.isEmpty() && !vm.loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(if (vm.orders.isEmpty()) "No orders yet." else "Nothing here.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.testTag("orders")) {
            items(list, key = { it.id }) { o -> OrderCard(o) { vm.openOrder = o } }
        }
    }
}

@Composable
fun OrderCard(o: Order, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick).testTag("order-${o.id}"), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                Text(o.customer.take(1).uppercase(), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer, fontSize = 18.sp)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(o.customer, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    Spacer(Modifier.width(8.dp))
                    Text("#${o.id}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(o.items.joinToString { "${it.qty}× ${it.name}" }, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(prettyTime(o.createdAt), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(money(o.totalCents), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                StatusPill(o.status)
            }
        }
    }
}

@Composable
fun StatusPill(status: String) {
    val (bg, fg) = when (status) {
        "new" -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        "paid" -> Color(0xFFDDE8FB) to Color(0xFF1D4E9E)
        "shipped" -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(shape = RoundedCornerShape(50), color = bg) {
        Text(status, color = fg, style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
    }
}

@Composable
fun OrderSheet(vm: ShopViewModel, o: Order) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = { vm.openOrder = null }, sheetState = state, containerColor = MaterialTheme.colorScheme.background) {
        Column(Modifier.padding(horizontal = 22.dp).padding(bottom = 32.dp).testTag("orderSheet"), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Order #${o.id}", style = MaterialTheme.typography.headlineSmall)
                    Text(prettyTime(o.createdAt), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                StatusPill(o.status)
            }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    o.items.forEach { it ->
                        Row { Text("${it.qty} × ${it.name}", Modifier.weight(1f)); Text(money(it.priceCents * it.qty)) }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row { Text("Total", Modifier.weight(1f), fontWeight = FontWeight.SemiBold); Text(money(o.totalCents), fontWeight = FontWeight.Bold) }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Ship to", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(o.customer, fontWeight = FontWeight.SemiBold)
                Text(o.address)
                Text(o.email, color = MaterialTheme.colorScheme.primary)
                if (o.note.isNotBlank()) Text("“${o.note}”", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("Status", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                STATUSES.forEachIndexed { i, s ->
                    SegmentedButton(
                        selected = o.status == s, onClick = { if (o.status != s) vm.setStatus(o, s) },
                        shape = SegmentedButtonDefaults.itemShape(i, STATUSES.size), modifier = Modifier.testTag("status-$s"),
                        label = { Text(s.replaceFirstChar { it.uppercase() }, maxLines = 1, fontSize = 13.sp) },
                    )
                }
            }
            AnimatedVisibility(o.status == "shipped") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, null, tint = MaterialTheme.colorScheme.tertiary)
                    Spacer(Modifier.width(8.dp))
                    Text("On its way to ${o.customer.substringBefore(' ')}.", color = MaterialTheme.colorScheme.tertiary)
                }
            }
        }
    }
}

/* ====================================================================== products */

@Composable
fun ProductsScreen(vm: ShopViewModel) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.testTag("products")) {
        items(vm.products, key = { it.id }) { p -> ProductRow(p, vm) }
    }
}

@Composable
fun ProductRow(p: Product, vm: ShopViewModel) {
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = Modifier.testTag("product-${p.id}")) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(54.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFFF3E3CF)), contentAlignment = Alignment.Center) {
                Text(p.emoji.ifEmpty { "🛍️" }, fontSize = 28.sp)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f).clickable { vm.editProduct = p }) {
                Text(p.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(money(p.priceCents) + if (!p.active) " · hidden" else "", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(if (p.stock == 0) "Sold out" else "${p.stock} in stock", style = MaterialTheme.typography.bodyMedium,
                    color = when { p.stock == 0 -> MaterialTheme.colorScheme.error; p.stock < 10 -> Color(0xFFB7791F); else -> MaterialTheme.colorScheme.tertiary })
            }
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(onClick = { if (p.stock > 0) vm.save(p.copy(stock = p.stock - 1)) }, modifier = Modifier.size(34.dp).testTag("minus-${p.id}")) {
                        Icon(Icons.Filled.Remove, "One less")
                    }
                    Text("${p.stock}", Modifier.width(36.dp), fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    FilledTonalIconButton(onClick = { vm.save(p.copy(stock = p.stock + 1)) }, modifier = Modifier.size(34.dp).testTag("plus-${p.id}")) {
                        Icon(Icons.Filled.Add, "One more")
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("On sale", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(6.dp))
                    Switch(checked = p.active, onCheckedChange = { vm.save(p.copy(active = it)) })
                }
            }
        }
    }
}

@Composable
fun EditProductDialog(vm: ShopViewModel, p: Product) {
    var price by remember(p.id) { mutableStateOf("%.2f".format(p.priceCents / 100.0)) }
    var stock by remember(p.id) { mutableStateOf(p.stock.toString()) }
    var desc by remember(p.id) { mutableStateOf(p.description) }
    AlertDialog(
        onDismissRequest = { vm.editProduct = null },
        title = { Text("${p.emoji} ${p.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(price, { price = it }, label = { Text("Price") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(stock, { stock = it }, label = { Text("Stock") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(desc, { desc = it }, label = { Text("Description") }, minLines = 2)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val cents = ((price.replace(',', '.').toDoubleOrNull() ?: (p.priceCents / 100.0)) * 100).toInt()
                vm.save(p.copy(priceCents = cents, stock = stock.toIntOrNull() ?: p.stock, description = desc))
                vm.editProduct = null
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = { vm.editProduct = null }) { Text("Cancel") } },
    )
}

/* ====================================================================== little helpers */

private val MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

fun shortDay(iso: String): String = runCatching {
    val (_, m, d) = iso.take(10).split("-")
    "${MONTHS[m.toInt() - 1]} ${d.toInt()}"
}.getOrDefault(iso)

fun prettyTime(ts: String): String = runCatching { "${shortDay(ts)}, ${ts.substring(11, 16)}" }.getOrDefault(ts)
