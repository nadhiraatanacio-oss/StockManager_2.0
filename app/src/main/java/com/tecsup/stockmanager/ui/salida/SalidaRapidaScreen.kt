package com.tecsup.stockmanager.ui.salida

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tecsup.stockmanager.StockManagerApp
import com.tecsup.stockmanager.data.local.ProductEntity
import com.tecsup.stockmanager.notification.NotificationHelper
import com.tecsup.stockmanager.ui.theme.CoralLight
import com.tecsup.stockmanager.ui.theme.CoralPrimary
import com.tecsup.stockmanager.ui.theme.CoralSurface
import com.tecsup.stockmanager.ui.theme.StockCritico
import com.tecsup.stockmanager.ui.theme.TextDark
import com.tecsup.stockmanager.ui.theme.TextMutedWarm
import com.tecsup.stockmanager.ui.theme.WarmBg
import com.tecsup.stockmanager.ui.theme.WarmWhite
import com.tecsup.stockmanager.viewmodel.CATEGORIAS
import com.tecsup.stockmanager.viewmodel.SalidaRapidaViewModel
import com.tecsup.stockmanager.viewmodel.ViewModelFactory

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor      = CoralPrimary,
    unfocusedBorderColor    = Color(0xFFFFD4C2),
    focusedLabelColor       = CoralPrimary,
    unfocusedLabelColor     = TextMutedWarm,
    focusedTextColor        = TextDark,
    unfocusedTextColor      = TextDark,
    cursorColor             = CoralPrimary,
    unfocusedContainerColor = WarmWhite,
    focusedContainerColor   = WarmWhite
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalidaRapidaScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as StockManagerApp
    val viewModel: SalidaRapidaViewModel = viewModel(factory = ViewModelFactory(app.repository, app.authRepository))
    val uiState by viewModel.uiState.collectAsState()

    var expandedCategoria by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.salidaConfirmada) {
        if (uiState.salidaConfirmada) {
            uiState.productosCriticos.forEach { producto ->
                NotificationHelper.notificarStockCritico(context, producto.nombre, producto.cantidad)
            }
            viewModel.salidaProcesada()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier.fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(CoralPrimary, CoralLight)))
            ) {
                TopAppBar(
                    title = {
                        Column {
                            Text("Salida rápida", color = WarmWhite, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                            Text("Registra lo que se llevaron", color = WarmWhite.copy(alpha = 0.75f), fontSize = 11.sp)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = WarmWhite)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .background(WarmWhite)
                    .padding(16.dp)
            ) {
                uiState.error?.let { error ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ErrorOutline, null, tint = StockCritico, modifier = Modifier.height(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(error, color = StockCritico, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Spacer(Modifier.height(8.dp))
                }
                Button(
                    onClick = { viewModel.confirmarSalida() },
                    enabled = !uiState.isGuardando,
                    modifier = Modifier.fillMaxWidth().height(54.dp).shadow(8.dp, RoundedCornerShape(28.dp)),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoralPrimary,
                        contentColor = WarmWhite,
                        disabledContainerColor = CoralPrimary.copy(alpha = 0.4f)
                    )
                ) {
                    if (uiState.isGuardando) {
                        CircularProgressIndicator(modifier = Modifier.height(22.dp), strokeWidth = 2.5.dp, color = WarmWhite)
                    } else {
                        Text("Confirmar salida", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        },
        containerColor = WarmBg
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = uiState.busqueda,
                    onValueChange = viewModel::onBusquedaChange,
                    label = { Text("Buscar producto") },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = CoralPrimary) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors()
                )

                Spacer(Modifier.height(12.dp))

                ExposedDropdownMenuBox(expanded = expandedCategoria, onExpandedChange = { expandedCategoria = it }) {
                    OutlinedTextField(
                        value = uiState.categoriaSeleccionada ?: "Todas las categorías",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Categoría") },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, null, tint = CoralPrimary) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedCategoria,
                        onDismissRequest = { expandedCategoria = false },
                        containerColor = WarmWhite
                    ) {
                        DropdownMenuItem(
                            text = { Text("Todas las categorías", color = TextDark, fontWeight = FontWeight.Medium) },
                            onClick = { viewModel.onCategoriaChange(null); expandedCategoria = false }
                        )
                        CATEGORIAS.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat, color = TextDark, fontWeight = FontWeight.Medium) },
                                onClick = { viewModel.onCategoriaChange(cat); expandedCategoria = false }
                            )
                        }
                    }
                }
            }

            val productos = viewModel.productosFiltrados()

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    uiState.isLoading -> CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = CoralPrimary
                    )
                    productos.isEmpty() -> Text(
                        "No se encontraron productos",
                        modifier = Modifier.align(Alignment.Center).padding(32.dp),
                        color = TextMutedWarm,
                        fontSize = 13.sp
                    )
                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        items(productos) { producto ->
                            ProductoSalidaCard(
                                producto = producto,
                                cantidad = uiState.cantidadesSalida[producto.id] ?: "",
                                onCantidadChange = { viewModel.onCantidadSalidaChange(producto.id, it) }
                            )
                            Spacer(Modifier.height(10.dp))
                        }
                        item { Spacer(Modifier.height(8.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductoSalidaCard(
    producto: ProductEntity,
    cantidad: String,
    onCantidadChange: (String) -> Unit
) {
    val modificado = cantidad.toIntOrNull()?.let { it > 0 } ?: false

    Card(
        modifier = Modifier.fillMaxWidth().shadow(6.dp, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = WarmWhite),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(producto.nombre, fontWeight = FontWeight.ExtraBold, color = TextDark, fontSize = 14.sp)
                Spacer(Modifier.height(2.dp))
                Text(producto.categoria, color = CoralPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Surface(shape = RoundedCornerShape(20.dp), color = CoralSurface) {
                    Text(
                        "Stock: ${producto.cantidad}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CoralPrimary
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            OutlinedTextField(
                value = cantidad,
                onValueChange = onCantidadChange,
                label = { Text("Salida") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.widthIn(max = 100.dp),
                shape = RoundedCornerShape(12.dp),
                colors = if (modificado) OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CoralPrimary,
                    unfocusedBorderColor = CoralPrimary,
                    focusedLabelColor = CoralPrimary,
                    unfocusedLabelColor = CoralPrimary,
                    focusedTextColor = CoralPrimary,
                    unfocusedTextColor = CoralPrimary,
                    cursorColor = CoralPrimary,
                    unfocusedContainerColor = CoralSurface,
                    focusedContainerColor = CoralSurface
                ) else fieldColors()
            )
        }
    }
}
