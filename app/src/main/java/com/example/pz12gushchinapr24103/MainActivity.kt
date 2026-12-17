package com.example.pz12gushchinapr24103

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.pz12gushchinapr24103.ui.theme.CatalogTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { CatalogTheme { CatalogApp() } }
    }
}

@Composable
fun CatalogApp() {
    val navController = rememberNavController()
    var favorites by rememberSaveable { mutableStateOf(arrayListOf<Int>()) }
    var cart by rememberSaveable { mutableStateOf(arrayListOf<Int>()) }

    fun toggleFavorite(id: Int) {
        favorites = ArrayList(if (id in favorites) favorites.filter { it != id } else favorites + id)
    }
    fun addToCart(id: Int) { cart = ArrayList(cart + id) }
    fun removeOne(id: Int) {
        cart = ArrayList(cart).apply { remove(id) }
    }

    NavHost(navController = navController, startDestination = HomeRoute) {
        composable<HomeRoute> {
            CatalogScreen(
                items = products,
                title = "ФотоКниги",
                favorites = favorites,
                cartCount = cart.size,
                onFavorite = { toggleFavorite(it) },
                onAddToCart = { addToCart(it) },
                onProduct = { navController.navigate(DetailRoute(it)) },
                onFavorites = { navController.navigate(FavoritesRoute) },
                onCart = { navController.navigate(CartRoute) }
            )
        }
        composable<DetailRoute> { entry ->
            val route = entry.toRoute<DetailRoute>()
            val product = products.firstOrNull { it.id == route.productId }
            if (product != null) {
                DetailScreen(
                    product = product,
                    isFavorite = product.id in favorites,
                    onFavorite = { toggleFavorite(product.id) },
                    onAddToCart = { addToCart(product.id) },
                    onCart = { navController.navigate(CartRoute) },
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable<FavoritesRoute> {
            CatalogScreen(
                items = products.filter { it.id in favorites },
                title = "Избранное",
                favorites = favorites,
                cartCount = cart.size,
                onFavorite = { toggleFavorite(it) },
                onAddToCart = { addToCart(it) },
                onProduct = { navController.navigate(DetailRoute(it)) },
                onFavorites = null,
                onCart = { navController.navigate(CartRoute) },
                onBack = { navController.popBackStack() }
            )
        }
        composable<CartRoute> {
            CartScreen(
                cart = cart,
                onAdd = { addToCart(it) },
                onMinus = { removeOne(it) },
                onRemove = { id -> cart = ArrayList(cart.filter { it != id }) },
                onBack = { navController.popBackStack() },
                onOrder = { cart = arrayListOf() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    items: List<Product>,
    title: String,
    favorites: List<Int>,
    cartCount: Int,
    onFavorite: (Int) -> Unit,
    onAddToCart: (Int) -> Unit,
    onProduct: (Int) -> Unit,
    onFavorites: (() -> Unit)?,
    onCart: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    var search by rememberSaveable { mutableStateOf("") }
    var sorting by rememberSaveable { mutableIntStateOf(0) }
    var grid by rememberSaveable { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val sortOptions = listOf("По названию", "Сначала дешевле", "Сначала дороже")
    val matches = items.filter { it.name.contains(search.trim(), ignoreCase = true) }
    val filtered = when (sorting) {
        1 -> matches.sortedBy { it.price }
        2 -> matches.sortedByDescending { it.price }
        else -> matches.sortedBy { it.name }
    }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text(title, fontWeight = FontWeight.SemiBold) },
            navigationIcon = {
                if (onBack != null) IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                }
            },
            actions = {
                if (onFavorites != null) IconButton(onClick = onFavorites) {
                    Icon(Icons.Default.Favorite, "Избранное")
                }
                IconButton(onClick = onCart) {
                    BadgedBox(badge = { if (cartCount > 0) Badge { Text(cartCount.toString()) } }) {
                        Icon(Icons.Default.ShoppingCart, "Корзина")
                    }
                }
            }
        )
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = search, onValueChange = { search = it },
                label = { Text("Поиск по названию") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box {
                    TextButton(onClick = { menu = true }) { Text(sortOptions[sorting] + " ▾") }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        sortOptions.forEachIndexed { index, option ->
                            DropdownMenuItem(text = { Text(option) }, onClick = { sorting = index; menu = false })
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { grid = !grid }) { Text(if (grid) "Список" else "Сетка") }
            }
            if (filtered.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(if (items.isEmpty()) "В избранном пока ничего нет" else "Ничего не найдено")
                }
            } else if (grid) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { product ->
                        ProductCard(product, product.id in favorites, true,
                            { onProduct(product.id) }, { onFavorite(product.id) }, { onAddToCart(product.id) })
                    }
                }
            } else {
                LazyColumn(
                    state = listState, modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { product ->
                        ProductCard(product, product.id in favorites, false,
                            { onProduct(product.id) }, { onFavorite(product.id) }, { onAddToCart(product.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun ProductCard(product: Product, favorite: Boolean, grid: Boolean,
    onClick: () -> Unit, onFavorite: () -> Unit, onCart: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        if (grid) {
            Column(Modifier.padding(10.dp)) {
                Cover(product, Modifier.fillMaxWidth().height(150.dp))
                Text(product.name, style = MaterialTheme.typography.titleMedium, minLines = 2)
                Text("${product.price} ₽", fontWeight = FontWeight.Bold)
                ProductActions(favorite, onFavorite, onCart)
            }
        } else {
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Cover(product, Modifier.width(88.dp).height(126.dp))
                Column(Modifier.weight(1f).padding(start = 16.dp)) {
                    Text(product.name, style = MaterialTheme.typography.titleMedium)
                    Text("${product.price} ₽", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                    ProductActions(favorite, onFavorite, onCart)
                }
            }
        }
    }
}

@Composable
fun Cover(product: Product, modifier: Modifier) {
    Image(painterResource(product.imageRes), contentDescription = product.name,
        contentScale = ContentScale.Fit, modifier = modifier.clip(RoundedCornerShape(6.dp)))
}

@Composable
fun ProductActions(favorite: Boolean, onFavorite: () -> Unit, onCart: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        IconButton(onClick = onFavorite) {
            Icon(if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                if (favorite) "Удалить из избранного" else "В избранное")
        }
        IconButton(onClick = onCart) {
            Icon(Icons.Default.ShoppingCart, "Добавить в корзину")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(product: Product, isFavorite: Boolean, onFavorite: () -> Unit,
    onAddToCart: () -> Unit, onCart: () -> Unit, onBack: () -> Unit) {
    var added by remember { mutableStateOf(false) }
    Scaffold(topBar = {
        TopAppBar(title = { Text("О книге") }, navigationIcon = {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад") }
        }, actions = {
            IconButton(onClick = onCart) { Icon(Icons.Default.ShoppingCart, "Корзина") }
        })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Cover(product, Modifier.fillMaxWidth().height(280.dp))
            Text(product.name, style = MaterialTheme.typography.headlineMedium)
            Text("${product.price} ₽", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(product.description, style = MaterialTheme.typography.bodyLarge)
            OutlinedButton(onClick = onFavorite, modifier = Modifier.fillMaxWidth()) {
                Text(if (isFavorite) "Убрать из избранного" else "В избранное")
            }
            Button(onClick = { onAddToCart(); added = true }, modifier = Modifier.fillMaxWidth()) {
                Text(if (added) "Добавить ещё" else "Добавить в корзину")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(cart: List<Int>, onAdd: (Int) -> Unit, onMinus: (Int) -> Unit,
    onRemove: (Int) -> Unit, onBack: () -> Unit, onOrder: () -> Unit) {
    val selectedProducts = products.filter { it.id in cart }
    val total = selectedProducts.sumOf { product -> product.price * cart.count { it == product.id } }
    var ordered by remember { mutableStateOf(false) }
    Scaffold(topBar = {
        TopAppBar(title = { Text("Корзина") }, navigationIcon = {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад") }
        })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (cart.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(if (ordered) "Заказ оформлен" else "Корзина пуста")
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(selectedProducts, key = { it.id }) { product ->
                        val count = cart.count { it == product.id }
                        Card {
                            Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Cover(product, Modifier.width(58.dp).height(85.dp))
                                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                    Text(product.name, fontWeight = FontWeight.Medium)
                                    Text("${product.price} ₽ × $count = ${product.price * count} ₽")
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(onClick = { onMinus(product.id) }) { Text("−") }
                                        Text(count.toString())
                                        TextButton(onClick = { onAdd(product.id) }) { Text("+") }
                                        TextButton(onClick = { onRemove(product.id) }) { Text("Удалить") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Text("Товаров: ${cart.size}")
            Text("Итого: $total ₽", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Button(onClick = { onOrder(); ordered = true }, enabled = cart.isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
                Text("Оформить заказ")
            }
        }
    }
}
