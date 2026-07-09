package com.senac.travelapp.ui.screen.login.newtrip

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.senac.travelapp.ui.theme.Gold
import java.text.SimpleDateFormat
import java.util.*

// Exibe o formulario de criacao de nova viagem.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewTripScreen(
    navController: NavController,
    viewModel: NewTripViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    if (uiState.success) {
        LaunchedEffect(Unit) { navController.popBackStack() }
    }

    if (showStartDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        viewModel.onStartDateChange(dateFormatter.format(Date(it)))
                    }
                    showStartDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showStartDatePicker = false }) { Text("Cancelar") }
            }
        ) { DatePicker(state = datePickerState) }
    }

    if (showEndDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        viewModel.onEndDateChange(dateFormatter.format(Date(it)))
                    }
                    showEndDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showEndDatePicker = false }) { Text("Cancelar") }
            }
        ) { DatePicker(state = datePickerState) }
    }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF050509),
                    Color(0xFF10101A),
                    Color(0xFF181828)
                )))) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Nova Viagem", fontWeight = FontWeight.SemiBold, color = Color.White) },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar", tint = Gold)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(4.dp))

                Text(text = "", fontSize = 48.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                Text(
                    text = "Vambora pra onde chefe??",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f)),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.destination,
                            onValueChange = { viewModel.onDestinationChange(it) },
                            label = { Text("Destino", color = Color.White.copy(alpha = 0.8f)) },
                            singleLine = true,
                            colors = fieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Tipo de Viagem", fontSize = 14.sp, color = Color.White.copy(alpha = 0.8f))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            listOf("Lazer" to "🏖️", "Negócios" to "💼").forEach { (tipo, emoji) ->
                                FilterChip(
                                    selected = uiState.type == tipo,
                                    onClick = { viewModel.onTypeChange(tipo) },
                                    label = { Text("$emoji $tipo") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Gold,
                                        selectedLabelColor = Color(0xFF050509)
                                    )
                                )
                            }
                        }

                        OutlinedTextField(
                            value = uiState.startDate,
                            onValueChange = {},
                            label = { Text("Data de Início", color = Color.White.copy(alpha = 0.8f)) },
                            readOnly = true,
                            trailingIcon = {
                                IconButton(onClick = { showStartDatePicker = true }) {
                                    Icon(Icons.Filled.DateRange, contentDescription = null, tint = Gold)
                                }
                            },
                            colors = fieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = uiState.endDate,
                            onValueChange = {},
                            label = { Text("Data de Fim", color = Color.White.copy(alpha = 0.8f)) },
                            readOnly = true,
                            trailingIcon = {
                                IconButton(onClick = { showEndDatePicker = true }) {
                                    Icon(Icons.Filled.DateRange, contentDescription = null, tint = Gold)
                                }
                            },
                            colors = fieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = uiState.budget,
                            onValueChange = { viewModel.onBudgetChange(it) },
                            label = { Text("Orçamento (R$)", color = Color.White.copy(alpha = 0.8f)) },
                            placeholder = { Text("Ex: 1500 ou 1500,50", color = Color.White.copy(alpha = 0.35f)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = fieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (uiState.errorMessage.isNotEmpty()) {
                            Text(text = uiState.errorMessage, color = Color(0xFFFF6B6B), fontSize = 13.sp)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(Gold, Color(0xFF7C6DF2)))),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = { viewModel.save() },
                        modifier = Modifier.fillMaxSize(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        elevation = ButtonDefaults.buttonElevation(0.dp)
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color(0xFF050509))
                        } else {
                            Text("Salvar Viagem", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF050509))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

// Retorna as cores padrao dos campos de texto.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = Gold,
    unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
    cursorColor = Gold
)
