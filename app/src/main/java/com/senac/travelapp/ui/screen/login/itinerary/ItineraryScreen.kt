package com.senac.travelapp.ui.screen.login.itinerary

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.senac.travelapp.currencyMask
import com.senac.travelapp.data.local.entity.TripEntity
import com.senac.travelapp.ui.screen.login.newtrip.fieldColors
import com.senac.travelapp.ui.theme.Gold
import com.senac.travelapp.ui.theme.GradientEnd
import com.senac.travelapp.ui.theme.GradientMid
import com.senac.travelapp.ui.theme.GradientStart

// Exibe a tela de geracao e leitura de roteiros.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItineraryScreen(
    navController: NavController,
    viewModel: ItineraryViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadTrips()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(GradientStart, GradientMid, GradientEnd)))
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Roteiro com IA", fontWeight = FontWeight.SemiBold, color = Color.White) },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar", tint = Gold)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { innerPadding ->
            if (uiState.isReadingItinerary && !uiState.itineraryResult.isNullOrBlank()) {
                ItineraryReader(
                    title = if (uiState.selectedTripTitle.isBlank()) "Seu roteiro" else "Roteiro - ${uiState.selectedTripTitle}",
                    itinerary = uiState.itineraryResult.orEmpty(),
                    onBack = { viewModel.closeItineraryReader() },
                    onSave = { viewModel.saveCurrentItinerary() },
                    modifier = Modifier.padding(innerPadding)
                )
                return@Scaffold
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                item {
                    Text(
                        text = "Escolha uma viagem salva",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Ao tocar em uma viagem, a IA gera o roteiro usando destino, datas, tipo e orçamento cadastrados.",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }

                item {
                    OutlinedTextField(
                        value = uiState.interests,
                        onValueChange = { viewModel.onInterestsChange(it) },
                        label = { Text("Interesses opcionais", color = Color.White.copy(alpha = 0.8f)) },
                        colors = fieldColors(),
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (uiState.trips.isEmpty()) {
                    item {
                        EmptyTripsCard()
                    }
                } else {
                    items(uiState.trips, key = { it.id }) { trip ->
                        TripItineraryCard(
                            trip = trip,
                            hasSavedItinerary = uiState.savedItineraries.containsKey(trip.id),
                            isLoading = uiState.isLoading && uiState.selectedTripId == trip.id,
                            enabled = !uiState.isLoading,
                            onGenerate = { viewModel.generateItinerary(trip) },
                            onOpenSaved = { viewModel.openSavedItinerary(trip) }
                        )
                    }
                }

                if (uiState.errorMessage.isNotEmpty()) {
                    item {
                        Text(
                            text = uiState.errorMessage,
                            color = Color(0xFFFFB4AB),
                            fontSize = 14.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                uiState.itineraryResult?.let { itinerary ->
                    item {
                        ItineraryResultCard(
                            title = if (uiState.selectedTripTitle.isBlank()) "Seu roteiro" else "Roteiro - ${uiState.selectedTripTitle}",
                            itinerary = itinerary,
                            onSave = { viewModel.saveCurrentItinerary() }
                        )
                    }
                }
            }
        }
    }
}

// Executa a acao principal de ItineraryReader.
@Composable
private fun ItineraryReader(
    title: String,
    itinerary: String,
    onBack: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(bottom = 16.dp)
    ) {
        Button(
            onClick = onBack,
            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.12f))
        ) {
            Icon(Icons.Filled.ArrowBack, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Voltar para viagens", color = Color.White, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f)),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Gold)
                Spacer(modifier = Modifier.height(12.dp))
                Text(itinerary, fontSize = 15.sp, lineHeight = 22.sp, color = Color.White.copy(alpha = 0.94f))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Gold)
        ) {
            Icon(Icons.Filled.Save, contentDescription = null, tint = Color(0xFF050509), modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Salvar roteiro", color = Color(0xFF050509), fontWeight = FontWeight.Bold)
        }
    }
}

// Executa a acao principal de EmptyTripsCard.
@Composable
private fun EmptyTripsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.Luggage, contentDescription = null, tint = Gold, modifier = Modifier.size(42.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text("Nenhuma viagem cadastrada", color = Color.White, fontWeight = FontWeight.Bold)
            Text("Crie uma nova viagem antes de gerar o roteiro.", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
        }
    }
}

// Executa a acao principal de TripItineraryCard.
@Composable
private fun TripItineraryCard(
    trip: TripEntity,
    hasSavedItinerary: Boolean,
    isLoading: Boolean,
    enabled: Boolean,
    onGenerate: () -> Unit,
    onOpenSaved: () -> Unit
) {
    val gradient = if (trip.type == "Lazer") {
        Brush.horizontalGradient(listOf(Color(0xFF181824), Color(0xFF27243A)))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFF151F1B), Color(0xFF24352E)))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = enabled, onClick = onGenerate),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier
                .background(gradient)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (trip.type == "Lazer") "Praia" else "Trabalho",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(trip.type, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
            }

            Text(
                text = trip.destination,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.DateRange, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("${trip.startDate} - ${trip.endDate}", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
            }

            Text(
                text = "Orçamento: ${currencyMask((trip.budget * 100).toLong().toString())}",
                color = Gold,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )

            Button(
                onClick = onGenerate,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Gold, disabledContainerColor = Gold.copy(alpha = 0.55f))
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color(0xFF050509))
                } else {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color(0xFF050509), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Gerar roteiro", color = Color(0xFF050509), fontWeight = FontWeight.Bold)
                }
            }

            if (hasSavedItinerary) {
                Button(
                    onClick = onOpenSaved,
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.14f))
                ) {
                    Icon(Icons.Filled.Visibility, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ver roteiro salvo", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// Executa a acao principal de ItineraryResultCard.
@Composable
private fun ItineraryResultCard(
    title: String,
    itinerary: String,
    onSave: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier
                .height(520.dp)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Gold)
            Spacer(modifier = Modifier.height(10.dp))
            Text(itinerary, fontSize = 15.sp, lineHeight = 22.sp, color = Color.White.copy(alpha = 0.92f))
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Gold)
            ) {
                Icon(Icons.Filled.Save, contentDescription = null, tint = Color(0xFF050509), modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Salvar roteiro", color = Color(0xFF050509), fontWeight = FontWeight.Bold)
            }
        }
    }
}
