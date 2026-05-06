package com.komal.beautystore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items as lazyItems
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BeautyStoreApp()
        }
    }
}

data class BeautyProduct(
    val name: String,
    val category: String,
    val price: Double,
    val image: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BeautyStoreApp() {
    val products = listOf(
        BeautyProduct("Lipstick", "Makeup", 29.99, R.drawable.beauty1),
        BeautyProduct("Face Serum", "Skincare", 39.99, R.drawable.beauty2),
        BeautyProduct("Perfume", "Luxury", 89.99, R.drawable.beauty3),
        BeautyProduct("Foundation", "Makeup", 44.99, R.drawable.beauty4),
        BeautyProduct("Face Cream", "Skincare", 24.99, R.drawable.beauty5),
        BeautyProduct("Beauty Kit", "Luxury", 99.99, R.drawable.beauty6)
    )

    var currentScreen by remember { mutableStateOf("welcome") }
    var previousScreen by remember { mutableStateOf("home") }
    var selectedProduct by remember { mutableStateOf(products[0]) }
    var selectedCategory by remember { mutableStateOf("All") }
    var cart by remember { mutableStateOf(listOf<BeautyProduct>()) }
    var saved by remember { mutableStateOf(listOf<BeautyProduct>()) }

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    fun showMessage(message: String) {
        scope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    fun goTo(screen: String) {
        previousScreen = currentScreen
        currentScreen = screen
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DrawerMenu(
                onNavigate = { screen ->
                    goTo(screen)
                    scope.launch { drawerState.close() }
                }
            )
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (currentScreen != "welcome" && currentScreen != "detail") {
                    BottomBar(
                        currentScreen = currentScreen,
                        cartCount = cart.size,
                        onNavigate = { goTo(it) }
                    )
                }
            }
        ) { padding ->
            when (currentScreen) {
                "welcome" -> WelcomeScreen(
                    onStart = { currentScreen = "home" }
                )

                "home" -> HomeScreen(
                    padding = padding,
                    products = products,
                    cartCount = cart.size,
                    savedItems = saved,
                    selectedCategory = selectedCategory,
                    onCategorySelected = { selectedCategory = it },
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onProductClick = {
                        selectedProduct = it
                        previousScreen = "home"
                        currentScreen = "detail"
                    },
                    onAddToBag = {
                        cart = cart + it
                        showMessage("${it.name} added to bag")
                    },
                    onSave = {
                        if (saved.contains(it)) {
                            saved = saved - it
                            showMessage("${it.name} removed from saved")
                        } else {
                            saved = saved + it
                            showMessage("${it.name} saved")
                        }
                    },
                    onNavigate = { goTo(it) }
                )

                "detail" -> DetailScreen(
                    padding = padding,
                    product = selectedProduct,
                    cartCount = cart.size,
                    isSaved = saved.contains(selectedProduct),
                    onBack = {
                        currentScreen = previousScreen
                    },
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onBagClick = { goTo("bag") },
                    onSave = {
                        if (saved.contains(selectedProduct)) {
                            saved = saved - selectedProduct
                            showMessage("${selectedProduct.name} removed from saved")
                        } else {
                            saved = saved + selectedProduct
                            showMessage("${selectedProduct.name} saved")
                        }
                    },
                    onAddToBag = {
                        cart = cart + selectedProduct
                        showMessage("${selectedProduct.name} added to bag")
                    }
                )

                "saved" -> SavedScreen(
                    padding = padding,
                    saved = saved,
                    cartCount = cart.size,
                    onBack = { currentScreen = "home" },
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onBagClick = { goTo("bag") },
                    onOpen = {
                        selectedProduct = it
                        previousScreen = "saved"
                        currentScreen = "detail"
                    },
                    onRemove = {
                        saved = saved - it
                        showMessage("${it.name} removed from saved")
                    },
                    onAddToBag = {
                        cart = cart + it
                        showMessage("${it.name} added to bag")
                    }
                )

                "bag" -> BagScreen(
                    padding = padding,
                    cart = cart,
                    cartCount = cart.size,
                    onBack = { currentScreen = "home" },
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onOpen = {
                        selectedProduct = it
                        previousScreen = "bag"
                        currentScreen = "detail"
                    },
                    onRemove = {
                        cart = cart - it
                        showMessage("${it.name} removed from bag")
                    },
                    onClearBag = {
                        cart = emptyList()
                        showMessage("Shopping bag cleared")
                    }
                )

                "profile" -> ProfileScreen(
                    padding = padding,
                    cartCount = cart.size,
                    onBack = { currentScreen = "home" },
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onNavigate = { goTo(it) }
                )
            }
        }
    }
}

@Composable
fun WelcomeScreen(onStart: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFFFFE4EC),
                        Color(0xFFFFC1D6),
                        Color(0xFFE91E63)
                    )
                )
            )
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "KOMAL",
                fontSize = 58.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White.copy(0.25f)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                "Glow &",
                color = Color.White,
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Beauty",
                color = Color.White,
                fontSize = 52.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                "Luxury skincare & makeup collection",
                color = Color.White,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(40.dp))

            Text("💄 ✨ 🧴", fontSize = 70.sp)
        }

        Button(
            onClick = onStart,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White)
        ) {
            Text(
                "Explore Beauty",
                color = Color(0xFFE91E63),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }
    }
}

@Composable
fun HomeScreen(
    padding: PaddingValues,
    products: List<BeautyProduct>,
    cartCount: Int,
    savedItems: List<BeautyProduct>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    onMenuClick: () -> Unit,
    onProductClick: (BeautyProduct) -> Unit,
    onAddToBag: (BeautyProduct) -> Unit,
    onSave: (BeautyProduct) -> Unit,
    onNavigate: (String) -> Unit
) {
    val filteredProducts = if (selectedCategory == "All") {
        products
    } else {
        products.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBFC))
            .padding(padding)
            .padding(horizontal = 16.dp)
            .padding(top = 18.dp)
    ) {
        TopBar(
            title = "Komal Beauty",
            cartCount = cartCount,
            onMenuClick = onMenuClick,
            onBack = null,
            onBagClick = { onNavigate("bag") }
        )

        Spacer(modifier = Modifier.height(16.dp))

        HeroCard()

        Spacer(modifier = Modifier.height(18.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CategoryChip("All", selectedCategory == "All") { onCategorySelected("All") }
            CategoryChip("Makeup", selectedCategory == "Makeup") { onCategorySelected("Makeup") }
            CategoryChip("Skincare", selectedCategory == "Skincare") { onCategorySelected("Skincare") }
            CategoryChip("Luxury", selectedCategory == "Luxury") { onCategorySelected("Luxury") }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            "$selectedCategory Products ✨",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 27.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(filteredProducts) { item ->
                ProductCard(
                    product = item,
                    isSaved = savedItems.contains(item),
                    onOpen = { onProductClick(item) },
                    onSave = { onSave(item) },
                    onAddToBag = { onAddToBag(item) }
                )
            }
        }
    }
}

@Composable
fun DetailScreen(
    padding: PaddingValues,
    product: BeautyProduct,
    cartCount: Int,
    isSaved: Boolean,
    onBack: () -> Unit,
    onMenuClick: () -> Unit,
    onBagClick: () -> Unit,
    onSave: () -> Unit,
    onAddToBag: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(padding)
            .padding(horizontal = 16.dp)
            .padding(top = 18.dp)
    ) {
        TopBar(
            title = product.name,
            cartCount = cartCount,
            onMenuClick = onMenuClick,
            onBack = onBack,
            onBagClick = onBagClick
        )

        Spacer(modifier = Modifier.height(18.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(330.dp)
                .background(Color(0xFFFFF5F8), RoundedCornerShape(32.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(product.image),
                contentDescription = product.name,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
                    .clip(RoundedCornerShape(28.dp)),
                contentScale = ContentScale.Crop
            )

            Text(
                text = if (isSaved) "❤️" else "🤍",
                fontSize = 32.sp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(18.dp)
                    .clickable { onSave() }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(product.name, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
        Text(product.category, color = Color(0xFFE91E63), fontSize = 18.sp)

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            "Premium beauty product designed for luxury self-care, glowing skin, and a modern lifestyle experience.",
            color = Color.Gray,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.weight(1f))

        Card(
            shape = RoundedCornerShape(30.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE91E63)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Price", color = Color.White.copy(0.75f))
                    Text(
                        "$${"%.2f".format(product.price)}",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Button(
                    onClick = onAddToBag,
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                ) {
                    Text("Add To Bag", color = Color(0xFFE91E63), fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun SavedScreen(
    padding: PaddingValues,
    saved: List<BeautyProduct>,
    cartCount: Int,
    onBack: () -> Unit,
    onMenuClick: () -> Unit,
    onBagClick: () -> Unit,
    onOpen: (BeautyProduct) -> Unit,
    onRemove: (BeautyProduct) -> Unit,
    onAddToBag: (BeautyProduct) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBFC))
            .padding(padding)
            .padding(horizontal = 16.dp)
            .padding(top = 18.dp)
    ) {
        TopBar(
            title = "Saved Beauty",
            cartCount = cartCount,
            onMenuClick = onMenuClick,
            onBack = onBack,
            onBagClick = onBagClick
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (saved.isEmpty()) {
            EmptyState("No Saved Products", "Tap the heart icon to save your favourites.")
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                lazyItems(saved) { item ->
                    SavedItemCard(
                        item = item,
                        onOpen = { onOpen(item) },
                        onAddToBag = { onAddToBag(item) },
                        onRemove = { onRemove(item) }
                    )
                }
            }
        }
    }
}

@Composable
fun BagScreen(
    padding: PaddingValues,
    cart: List<BeautyProduct>,
    cartCount: Int,
    onBack: () -> Unit,
    onMenuClick: () -> Unit,
    onOpen: (BeautyProduct) -> Unit,
    onRemove: (BeautyProduct) -> Unit,
    onClearBag: () -> Unit
) {
    val total = cart.sumOf { it.price }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBFC))
            .padding(padding)
            .padding(horizontal = 16.dp)
            .padding(top = 18.dp)
    ) {
        TopBar(
            title = "Shopping Bag",
            cartCount = cartCount,
            onMenuClick = onMenuClick,
            onBack = onBack,
            onBagClick = {}
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (cart.isEmpty()) {
            EmptyState("Your Bag Is Empty", "Add products to see your shopping total.")
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                lazyItems(cart) { item ->
                    BagItemCard(
                        item = item,
                        onOpen = { onOpen(item) },
                        onRemove = { onRemove(item) }
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE91E63)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Shopping Bag Total", color = Color.White.copy(0.8f))
                    Text(
                        "$${"%.2f".format(total)}",
                        color = Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = onClearBag,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                    ) {
                        Text("Clear Bag", color = Color(0xFFE91E63), fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun ProfileScreen(
    padding: PaddingValues,
    cartCount: Int,
    onBack: () -> Unit,
    onMenuClick: () -> Unit,
    onNavigate: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBFC))
            .padding(padding)
            .padding(horizontal = 16.dp)
            .padding(top = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TopBar(
            title = "Profile",
            cartCount = cartCount,
            onMenuClick = onMenuClick,
            onBack = onBack,
            onBagClick = { onNavigate("bag") }
        )

        Spacer(modifier = Modifier.height(28.dp))

        Box(
            modifier = Modifier
                .size(130.dp)
                .background(Color(0xFFE91E63), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("K", color = Color.White, fontSize = 60.sp, fontWeight = FontWeight.ExtraBold)
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text("Komal Babbar", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        Text("Beauty Store Owner", color = Color.Gray, fontSize = 18.sp)

        Spacer(modifier = Modifier.height(28.dp))

        ProfileCard("📧", "Email", "komal@email.com")
        ProfileCard("📱", "Phone", "+1 807 XXX XXXX")
        ProfileCard("📍", "Location", "Thunder Bay, Canada")
        ProfileCard("🛍️", "Orders", "12 Completed Orders")

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { onNavigate("home") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63))
        ) {
            Text("Continue Shopping")
        }
    }
}

@Composable
fun TopBar(
    title: String,
    cartCount: Int,
    onMenuClick: () -> Unit,
    onBack: (() -> Unit)?,
    onBagClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (onBack == null) "☰" else "←",
            fontSize = 30.sp,
            modifier = Modifier.clickable {
                if (onBack == null) onMenuClick() else onBack()
            }
        )

        Text(
            title,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            color = Color(0xFFE91E63)
        )

        Text(
            "🛍️ $cartCount",
            fontSize = 19.sp,
            modifier = Modifier.clickable { onBagClick() }
        )
    }
}

@Composable
fun HeroCard() {
    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFFE91E63),
                            Color(0xFFFF80AB)
                        )
                    )
                )
                .padding(22.dp)
        ) {
            Column {
                Text("Beauty Sale", color = Color.White.copy(0.85f))
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Glow Like\nNever Before",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Text("✨", modifier = Modifier.align(Alignment.CenterEnd), fontSize = 80.sp)
        }
    }
}

@Composable
fun ProductCard(
    product: BeautyProduct,
    isSaved: Boolean,
    onOpen: () -> Unit,
    onSave: () -> Unit,
    onAddToBag: () -> Unit
) {
    Card(
        modifier = Modifier
            .padding(2.dp)
            .clickable { onOpen() },
        shape = RoundedCornerShape(26.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF5F8))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box {
                Image(
                    painter = painterResource(product.image),
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop
                )

                Text(
                    if (isSaved) "❤️" else "🤍",
                    fontSize = 26.sp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clickable { onSave() }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(product.category, color = Color(0xFFE91E63), fontSize = 12.sp)
            Text(product.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("$${"%.2f".format(product.price)}", fontWeight = FontWeight.ExtraBold)

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(Color(0xFFE91E63), CircleShape)
                    .clickable { onAddToBag() },
                contentAlignment = Alignment.Center
            ) {
                Text("+", color = Color.White, fontSize = 20.sp)
            }
        }
    }
}

@Composable
fun SavedItemCard(
    item: BeautyProduct,
    onOpen: () -> Unit,
    onAddToBag: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
            .clickable { onOpen() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF4EEF5))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(item.image),
                    contentDescription = item.name,
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(18.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(item.name, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    Text(item.category, color = Color.Gray)
                    Text(
                        "$${"%.2f".format(item.price)}",
                        color = Color(0xFFE91E63),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onAddToBag,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63))
                ) {
                    Text("Add To Bag")
                }

                OutlinedButton(
                    onClick = onRemove,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text("Remove")
                }
            }
        }
    }
}

@Composable
fun BagItemCard(
    item: BeautyProduct,
    onOpen: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
            .clickable { onOpen() },
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(item.image),
                    contentDescription = item.name,
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(18.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(item.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text(item.category, color = Color.Gray)
                    Text(
                        "$${"%.2f".format(item.price)}",
                        color = Color(0xFFE91E63),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onRemove,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
            ) {
                Text("Remove Item")
            }
        }
    }
}

@Composable
fun CategoryChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(
                if (selected) Color(0xFFE91E63) else Color(0xFFF4EEF5),
                RoundedCornerShape(30.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(text, color = if (selected) Color.White else Color.Black, fontSize = 13.sp)
    }
}

@Composable
fun EmptyState(title: String, subtitle: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            Text(subtitle, fontSize = 15.sp, color = Color.Gray)
        }
    }
}

@Composable
fun ProfileCard(
    icon: String,
    title: String,
    value: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        shape = RoundedCornerShape(22.dp)
    ) {
        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 28.sp)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, color = Color.Gray)
                Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        }
    }
}

@Composable
fun DrawerMenu(onNavigate: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(300.dp)
            .background(Color.White)
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Text(
            "Komal Beauty",
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFFE91E63)
        )

        Spacer(modifier = Modifier.height(30.dp))

        DrawerItem("🏠 Home") { onNavigate("home") }
        DrawerItem("❤️ Saved") { onNavigate("saved") }
        DrawerItem("🛍️ Shopping Bag") { onNavigate("bag") }
        DrawerItem("👤 Profile") { onNavigate("profile") }
    }
}

@Composable
fun DrawerItem(text: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp)
    ) {
        Text(
            text,
            modifier = Modifier.padding(20.dp),
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun BottomBar(
    currentScreen: String,
    cartCount: Int,
    onNavigate: (String) -> Unit
) {
    NavigationBar(containerColor = Color.White) {
        NavigationBarItem(
            selected = currentScreen == "home",
            onClick = { onNavigate("home") },
            icon = { Text("🏠") },
            label = { Text("Home") }
        )

        NavigationBarItem(
            selected = currentScreen == "saved",
            onClick = { onNavigate("saved") },
            icon = { Text("❤️") },
            label = { Text("Saved") }
        )

        NavigationBarItem(
            selected = currentScreen == "bag",
            onClick = { onNavigate("bag") },
            icon = { Text("🛍️") },
            label = { Text("Bag $cartCount") }
        )

        NavigationBarItem(
            selected = currentScreen == "profile",
            onClick = { onNavigate("profile") },
            icon = { Text("👤") },
            label = { Text("Profile") }
        )
    }
}