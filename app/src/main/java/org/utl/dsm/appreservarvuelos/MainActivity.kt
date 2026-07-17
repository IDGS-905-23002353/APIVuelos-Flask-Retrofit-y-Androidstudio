package org.utl.dsm.appreservarvuelos

import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import org.utl.dsm.appreservarvuelos.controlador.ReservaViewModel
import Reserva
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState

import androidx.compose.foundation.Canvas

import androidx.compose.ui.graphics.PathEffect

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.shape.RoundedCornerShape

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                val viewModel: ReservaViewModel = viewModel()
                NavHost(navController = navController, startDestination = "lista") {
                    composable("lista") { ListaScreen(navController, viewModel) }
                    composable("alta") { AltaScreen(navController, viewModel) }
                    composable("edicion/{reservaId}") { backStackEntry ->
                        EdicionScreen(navController, viewModel, backStackEntry.arguments?.getString("reservaId"))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaScreen(navController: NavController, viewModel: ReservaViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val qrState by viewModel.qrState.collectAsState()
    var reservaIdParaEliminar by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) { viewModel.cargarReservas() }

    // Usamos un color de fondo gris claro para que los boletos blancos resalten
    Scaffold(
        containerColor = Color(0xFFF2F2F7),
        topBar = {
            TopAppBar(
                title = { Text("Listado de Reservas") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate("alta") }) {
                Icon(Icons.Default.Add, null)
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val state = uiState) {
                is ReservaViewModel.UiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is ReservaViewModel.UiState.Success -> {
                    LazyColumn(modifier = Modifier.padding(16.dp)) {
                        items(state.data) { reserva ->
                            // --- DISEÑO TIPO BOLETO ---
                            // ... dentro del items(state.data)
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                shape = RoundedCornerShape(12.dp) // Bordes redondeados para estilo moderno
                            ) {
                                Column {
                                    // --- ENCABEZADO COLOREADO ---
                                    Surface(
                                        color = Color(0xFF0056D2), // Azul tipo aerolínea
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = reserva.aerolinea.uppercase(),
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    // --- CUERPO PRINCIPAL ---
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        // Pasajero
                                        Text("PASAJERO", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                        Text(reserva.pasajero, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                                        Spacer(Modifier.height(12.dp))

                                        // Ruta
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column {
                                                Text("ORIGEN", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                                Text(reserva.origen, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            }
                                            Icon(Icons.Default.Flight, null, modifier = Modifier.size(24.dp), tint = Color(0xFF0056D2))
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text("DESTINO", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                                Text(reserva.destino, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        Spacer(Modifier.height(12.dp))

                                        // Fecha y Hora
                                        Text("FECHA Y HORA", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                        Text("${reserva.fecha} | ${reserva.hora}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                    }

                                    // Línea punteada decorativa
                                    TicketSeparator()

                                    // --- PIE DE BOLETO ---
                                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("ASIENTO", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                            Text(reserva.asiento, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("COSTO", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                            Text("$${reserva.costo}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                                        }

                                        // Acciones
                                        IconButton(onClick = { viewModel.obtenerQr(reserva.id!!) }) { Icon(Icons.Default.QrCode, "QR", tint = Color.DarkGray) }
                                        IconButton(onClick = { navController.navigate("edicion/${reserva.id}") }) { Icon(Icons.Default.Edit, "Editar", tint = Color.DarkGray) }
                                        IconButton(onClick = { reservaIdParaEliminar = reserva.id }) { Icon(Icons.Default.Delete, "Eliminar", tint = Color.Red) }
                                    }


                                }
                            }
                        }
                    }
                }
                else -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Error",
                            tint = Color(0xFFFF9800), // Color naranja para advertencia
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Error en la red",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "No se pudo conectar al servidor. Verifica que tengas conexión a internet y que el servidor Flask esté corriendo.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { viewModel.cargarReservas() }, // Reintenta la conexión llamando nuevamente al método
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7)) // Ajusta al color de tu app
                        ) {
                            Text("Reintentar conexión")
                        }
                    }
                }
            }
        }

        // 1. DIÁLOGO DE ELIMINACIÓN
        if (reservaIdParaEliminar != null) {
            AlertDialog(
                onDismissRequest = { reservaIdParaEliminar = null },
                title = { Text("Eliminar Reserva") },
                text = { Text("¿Deseas eliminar este boleto?") },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.eliminarReserva(reservaIdParaEliminar!!)
                        reservaIdParaEliminar = null
                    }) { Text("Eliminar", color = Color.Red) }
                },
                dismissButton = {
                    TextButton(onClick = { reservaIdParaEliminar = null }) { Text("Cancelar") }
                }
            )
        }

        // 2. MODAL QR
        if (qrState is ReservaViewModel.QrState.Success) {
            AlertDialog(
                onDismissRequest = { viewModel.resetQrState() },
                title = { Text("Código QR") },
                text = {
                    Image(
                        bitmap = (qrState as ReservaViewModel.QrState.Success).bitmap.asImageBitmap(),
                        contentDescription = "QR"
                    )
                },
                confirmButton = {
                    TextButton(onClick = { viewModel.resetQrState() }) { Text("Cerrar") }
                }
            )
        }
    }
}

// Separador con estilo de cupón
@Composable
fun TicketSeparator() {
    Row(modifier = Modifier.fillMaxWidth().height(20.dp), verticalAlignment = Alignment.CenterVertically) {
        Canvas(modifier = Modifier.size(20.dp).offset(x = (-10).dp)) {
            drawCircle(color = Color(0xFFF2F2F7)) // Mismo color que el fondo del Scaffold
        }
        Canvas(modifier = Modifier.fillMaxWidth().height(1.dp).weight(1f).padding(horizontal = 10.dp)) {
            val pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
            drawLine(color = Color.LightGray, start = Offset(0f, 0f), end = Offset(size.width, 0f), pathEffect = pathEffect)
        }
        Canvas(modifier = Modifier.size(20.dp).offset(x = 10.dp)) {
            drawCircle(color = Color(0xFFF2F2F7)) // Mismo color que el fondo del Scaffold
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AltaScreen(navController: NavController, viewModel: ReservaViewModel) {
    var p by remember { mutableStateOf("") }; var e by remember { mutableStateOf("") }
    var o by remember { mutableStateOf("") }; var d by remember { mutableStateOf("") }
    var ae by remember { mutableStateOf("") }; var asie by remember { mutableStateOf("") }

    var errores by remember { mutableStateOf(mapOf<String, String?>()) }
    fun setErr(campo: String, msg: String?) { errores = errores.toMutableMap().apply { put(campo, msg) } }

    val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
    val stf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
    val now = java.util.Date()

    var f by remember { mutableStateOf(sdf.format(now)) }
    var h by remember { mutableStateOf(stf.format(now)) }

    val aerolineas = listOf("Volaris", "Viva Aerobus", "Aeroméxico")
    val ciudades = listOf("Leon", "Ciudad de México", "Cancún", "Monterrey", "Guadalajara")

    var showDatePicker by remember { mutableStateOf(false) }
    var expAe by remember { mutableStateOf(false) }; var expO by remember { mutableStateOf(false) }; var expD by remember { mutableStateOf(false) }
    val dateState = rememberDatePickerState()
    val costoCalculado = if (o.isNotEmpty() && d.isNotEmpty()) 1500.0 + (o.length * 10) + (d.length * 10) else 0.0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva Reserva", color = Color.White) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0056D2))
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(value = p, onValueChange = { p = it; setErr("p", null) }, label = { Text("Pasajero") },
                isError = errores["p"] != null, supportingText = { errores["p"]?.let { Text(it, color = MaterialTheme.colorScheme.error) } }, modifier = Modifier.fillMaxWidth())

            OutlinedTextField(value = e, onValueChange = { e = it; setErr("e", null) }, label = { Text("Email") },
                isError = errores["e"] != null, supportingText = { errores["e"]?.let { Text(it, color = MaterialTheme.colorScheme.error) } }, modifier = Modifier.fillMaxWidth())

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DropdownSelector("Origen", ciudades, o, expO, { expO = it }, { o = it; setErr("o", null) }, Modifier.weight(1f))
                DropdownSelector("Destino", ciudades, d, expD, { expD = it }, { d = it; setErr("d", null) }, Modifier.weight(1f))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = f, onValueChange = {}, readOnly = true, label = { Text("Fecha") }, trailingIcon = { IconButton(onClick = { showDatePicker = true }) { Icon(Icons.Default.DateRange, null) } }, modifier = Modifier.weight(1.5f))
                OutlinedTextField(value = h, onValueChange = { h = it }, label = { Text("Hora") }, modifier = Modifier.weight(1f))
            }

            DropdownSelector("Aerolínea", aerolineas, ae, expAe, { expAe = it }, { ae = it; setErr("ae", null) }, Modifier.fillMaxWidth())

            OutlinedTextField(value = asie, onValueChange = { asie = it; setErr("asie", null) }, label = { Text("Asiento") },
                isError = errores["asie"] != null, supportingText = { errores["asie"]?.let { Text(it, color = MaterialTheme.colorScheme.error) } }, modifier = Modifier.fillMaxWidth())

            Text("Costo total: $${costoCalculado}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)

            Button(
                onClick = {
                    if (viewModel.validarDatos(p, e, o, d, ae, asie) { campo, msg -> setErr(campo, msg) }) {
                        viewModel.agregarReserva(Reserva(pasajero = p, email = e, origen = o, destino = d, fecha = f, hora = h, aerolinea = ae, clase = "Turista", asiento = asie, estatus = "Confirmado", costo = costoCalculado)) { navController.popBackStack() }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0056D2))
            ) { Text("Guardar") }
        }

        // --- EL DIÁLOGO DEBE ESTAR DENTRO DEL SCOPE DE ALTA SCREEN ---
        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        dateState.selectedDateMillis?.let { millis ->
                            val formatter = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                            f = formatter.format(java.util.Date(millis))
                        }
                        showDatePicker = false
                    }) { Text("OK") }
                }
            ) { DatePicker(state = dateState) }
        }
    }
}

// Componente profesional y reutilizable
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownSelector(
    label: String,
    options: List<String>,
    selected: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { onExpandedChange(false) }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = { onSelected(option); onExpandedChange(false) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EdicionScreen(navController: NavController, viewModel: ReservaViewModel, id: String?) {
    // Estados locales para los campos del formulario
    var p by remember { mutableStateOf("") }; var e by remember { mutableStateOf("") }
    var o by remember { mutableStateOf("") }; var d by remember { mutableStateOf("") }
    var f by remember { mutableStateOf("") }; var h by remember { mutableStateOf("") }
    var ae by remember { mutableStateOf("") }; var asie by remember { mutableStateOf("") }

    var expAe by remember { mutableStateOf(false) }; var expO by remember { mutableStateOf(false) }; var expD by remember { mutableStateOf(false) }

    // 1. Carga inicial: Buscamos la reserva en el estado actual del ViewModel
    LaunchedEffect(key1 = id) {
        val idInt = id?.toIntOrNull() ?: 0
        val uiState = viewModel.uiState.value

        if (uiState is ReservaViewModel.UiState.Success) {
            val res = uiState.data.find { it.id == idInt }
            res?.let {
                p = it.pasajero; e = it.email; o = it.origen; d = it.destino
                f = it.fecha; h = it.hora; ae = it.aerolinea; asie = it.asiento
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Editar Reserva") }, navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(value = p, onValueChange = { p = it }, label = { Text("Pasajero") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = e, onValueChange = { e = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DropdownSelector("Origen", listOf("Leon", "Ciudad de México", "Cancún", "Monterrey"), o, expO, { expO = it }, { o = it }, Modifier.weight(1f))
                DropdownSelector("Destino", listOf("Leon", "Ciudad de México", "Cancún", "Monterrey"), d, expD, { expD = it }, { d = it }, Modifier.weight(1f))
            }

            OutlinedTextField(value = f, onValueChange = { f = it }, label = { Text("Fecha") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = h, onValueChange = { h = it }, label = { Text("Hora") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = asie, onValueChange = { asie = it }, label = { Text("Asiento") }, modifier = Modifier.fillMaxWidth())

            Button(
                onClick = {
                    // Creamos el objeto actualizado tal como lo espera tu ViewModel
                    val reservaActualizada = Reserva(
                        id = id?.toInt(), pasajero = p, email = e, origen = o, destino = d,
                        fecha = f, hora = h, aerolinea = ae, clase = "Turista",
                        asiento = asie, estatus = "Confirmado", costo = 1500.0
                    )

                    // Llamada al método PUT de tu ViewModel
                    viewModel.actualizarReserva(id?.toInt() ?: 0, reservaActualizada) {
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Actualizar Reserva") }
        }
    }
}