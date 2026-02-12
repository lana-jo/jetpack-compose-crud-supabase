package com.lanajauhar.coba

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lanajauhar.coba.di.Products
import com.lanajauhar.coba.di.SupabaseModule
import com.lanajauhar.coba.ui.theme.CobaTheme
import kotlinx.coroutines.launch
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CobaTheme {
                var productList by remember {
                    mutableStateOf<List<Products>>(emptyList())
                }
                var refreshData by remember {
                    mutableStateOf(true)
                }

                val client by remember {
                    mutableStateOf(SupabaseModule())
                }

                LaunchedEffect(key1 = refreshData) {
                    productList = client.listProduct()
                }
                CobaApp(
                    productList = productList,
                    supabaseClient = client,
                    onProductAdded = {
                        refreshData = !refreshData
                    }
                )
            }

        }
    }
}

//@PreviewScreenSizes
@Composable
fun CobaApp(
    productList: List<Products> = emptyList(),
    supabaseClient: SupabaseModule,
    onProductAdded: () -> Unit
) {
    var name by rememberSaveable {
        mutableStateOf("")
    }
    var price by rememberSaveable {
        mutableStateOf("")
    }
    val coroutineScope = rememberCoroutineScope()

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val buttonColor = if (isPressed) Color(0xFF006400) else Color.Green

    Column {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                TextField(
                    label = { Text("Name") },
                    value = name,
                    onValueChange = {
                        name = it
                    }, modifier = Modifier.fillMaxWidth()
                )
                TextField(
                    label = { Text("Price") },
                    value = price,
                    onValueChange = {
                        price = it
                    },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Button(
                    onClick = {
                        coroutineScope.launch {
                            supabaseClient.insertProduct(
                                Products(
                                    id = UUID.randomUUID().toString(),
                                    name = name,
                                    price = price.toDouble()
                                )
                            )
                            onProductAdded()
                            name = ""
                            price = ""
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    enabled = name.isNotBlank() && price.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonColor,
                        disabledContainerColor = Color.Black
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 8.dp,
                        pressedElevation = 0.dp
                    ),
                    interactionSource = interactionSource
                ) {
                    Text("Tambah Data")
                }
            }
        }

        LazyColumn(modifier = Modifier.padding(horizontal = 8.dp)) {
            item {
                Text("Product List", modifier = Modifier.padding(vertical = 8.dp))
            }

            items(productList) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Text(it.name)
                    Text(it.price.toString())
                }
            }
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: ImageVector,
) {
    HOME("Home", Icons.Default.Home), FAVORITES(
        "Favorites",
        Icons.Default.Favorite
    ),
    PROFILE("Profile", Icons.Default.AccountBox),
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!", modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CobaTheme {
        Greeting("Android")
    }
}
