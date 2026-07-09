package com.senac.travelapp.ui.screen.login.mytrips

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.senac.travelapp.currencyMask
import com.senac.travelapp.decimalInput
import com.senac.travelapp.decimalTextToDouble
import com.senac.travelapp.data.local.entity.TripEntity
import com.senac.travelapp.ui.theme.Gold
import java.text.SimpleDateFormat
import java.util.Locale

// Exibe a lista de viagens cadastradas pelo usuario.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTripsScreen(
    navController: NavController,
    viewModel: MyTripsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var tripToEdit by remember { mutableStateOf<TripEntity?>(null) }
    var tripToDelete by remember { mutableStateOf<TripEntity?>(null) }

    LaunchedEffect(Unit) { viewModel.loadTrips() }

    tripToEdit?.let { trip ->
        EditTripDialog(
            trip = trip,
            onDismiss = { tripToEdit = null },
            onConfirm = { updated -> viewModel.update(updated); tripToEdit = null }
        )
    }

    tripToDelete?.let { trip ->
        AlertDialog(
            onDismissRequest = { tripToDelete = null },
            title = { Text("Excluir viagem") },
            text = { Text("Deseja excluir a viagem para ${trip.destination}?") },
            confirmButton = {
                TextButton(onClick = { viewModel.delete(trip); tripToDelete = null }) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { tripToDelete = null }) { Text("Cancelar") }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF050509),
                    Color(0xFF10101A),
                    Color(0xFF181828)
                )
            )
            )
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Minhas Viagens", fontWeight = FontWeight.SemiBold, color = Color.White) },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar", tint = Gold)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { innerPadding ->
            if (uiState.trips.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🧳", fontSize = 64.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Nenhuma viagem ainda!", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Crie sua primeira aventura.", fontSize = 14.sp, color = Color.White.copy(alpha = 0.6f))
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    items(uiState.trips, key = { it.id }) { trip ->
                        SwipeableTripCard(
                            trip = trip,
                            onLongClick = { tripToEdit = trip },
                            onSwipe = { tripToDelete = trip }
                        )
                    }
                }
            }
        }
    }
}

// Mostra um card de viagem com gesto de arrastar.
@Composable
fun SwipeableTripCard(trip: TripEntity, onLongClick: () -> Unit, onSwipe: () -> Unit) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    val swipeThreshold = 200f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (kotlin.math.abs(offsetX) > swipeThreshold) onSwipe()
                        offsetX = 0f
                    },
                    onHorizontalDrag = { _, dragAmount -> offsetX += dragAmount }
                )
            }
    ) {
        if (kotlin.math.abs(offsetX) > 50f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFB71C1C)),
                contentAlignment = if (offsetX > 0) Alignment.CenterStart else Alignment.CenterEnd
            ) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Excluir",
                    tint = Color.White,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
        TripCard(trip = trip, onLongClick = onLongClick)
    }
}

// Mostra os dados principais de uma viagem.
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TripCard(trip: TripEntity, onLongClick: () -> Unit) {
    val isLeisure = trip.type == "Lazer"
    val cardGradient = if (isLeisure)
        Brush.horizontalGradient(listOf(Color(0xFF181824), Color(0xFF27243A)))
    else
        Brush.horizontalGradient(listOf(Color(0xFF151F1B), Color(0xFF24352E)))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(cardGradient)
            .combinedClickable(onClick = {}, onLongClick = onLongClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(if (isLeisure) "🏖️" else "💼", fontSize = 26.sp)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(trip.destination, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(trip.type, fontSize = 12.sp, color = Color.White.copy(alpha = 0.75f))
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.DateRange, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${trip.startDate} → ${trip.endDate}", fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(currencyMask((trip.budget * 100).toLong().toString()), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Gold)
            }
        }
    }
}

// Exibe o dialogo para editar uma viagem existente.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTripDialog(trip: TripEntity, onDismiss: () -> Unit, onConfirm: (TripEntity) -> Unit) {
    var destination by remember { mutableStateOf(trip.destination) }
    var type by remember { mutableStateOf(trip.type) }
    var startDate by remember { mutableStateOf(trip.startDate) }
    var endDate by remember { mutableStateOf(trip.endDate) }
    var budget by remember { mutableStateOf("%.2f".format(Locale.US, trip.budget).replace(".", ",")) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    val fmt = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    if (showStartPicker) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { startDate = fmt.format(java.util.Date(it)) }
                    showStartPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showStartPicker = false }) { Text("Cancelar") } }
        ) { DatePicker(state = state) }
    }

    if (showEndPicker) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { endDate = fmt.format(java.util.Date(it)) }
                    showEndPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showEndPicker = false }) { Text("Cancelar") } }
        ) { DatePicker(state = state) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF101018),
        title = { Text("️ Editar Viagem", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = destination,
                    onValueChange = { destination = it },
                    label = { Text("Destino", color = Color.White.copy(alpha = 0.7f)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedBorderColor = Gold, unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Lazer" to "🏖️", "Negócios" to "💼").forEach { (t, emoji) ->
                        FilterChip(
                            selected = type == t,
                            onClick = { type = t },
                            label = { Text("$emoji $t", color = if (type == t) Color(0xFF050509) else Color.White) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Gold,
                                containerColor = Color.White.copy(alpha = 0.1f)
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = startDate, onValueChange = {}, readOnly = true,
                    label = { Text("Data Início", color = Color.White.copy(alpha = 0.7f)) },
                    trailingIcon = { IconButton(onClick = { showStartPicker = true }) { Icon(Icons.Filled.DateRange, null, tint = Gold) } },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedBorderColor = Gold, unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = endDate, onValueChange = {}, readOnly = true,
                    label = { Text("Data Fim", color = Color.White.copy(alpha = 0.7f)) },
                    trailingIcon = { IconButton(onClick = { showEndPicker = true }) { Icon(Icons.Filled.DateRange, null, tint = Gold) } },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedBorderColor = Gold, unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = budget,
                    onValueChange = { budget = decimalInput(it) },
                    label = { Text("Orçamento (R$)", color = Color.White.copy(alpha = 0.7f)) },
                    placeholder = { Text("Ex: 1500 ou 1500,50", color = Color.White.copy(alpha = 0.35f)) },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedBorderColor = Gold, unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val b = decimalTextToDouble(budget)
                onConfirm(trip.copy(destination = destination, type = type, startDate = startDate, endDate = endDate, budget = b))
            }) { Text("Salvar", color = Gold, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = Color.White.copy(alpha = 0.7f)) }
        }
    )
}
