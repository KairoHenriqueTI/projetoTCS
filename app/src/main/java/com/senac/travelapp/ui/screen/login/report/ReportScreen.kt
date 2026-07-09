package com.senac.travelapp.ui.screen.login.report

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.senac.travelapp.currencyMask
import com.senac.travelapp.data.local.entity.TripEntity
import com.senac.travelapp.ui.theme.Gold
import com.senac.travelapp.ui.theme.GradientEnd
import com.senac.travelapp.ui.theme.GradientMid
import com.senac.travelapp.ui.theme.GradientStart

// Exibe o relatorio consolidado das viagens.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    navController: NavController,
    viewModel: ReportViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadReport()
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
                    title = { Text("Relatório", fontWeight = FontWeight.SemiBold, color = Color.White) },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar", tint = Gold)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { innerPadding ->
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Gold)
                    }
                }
                uiState.trips.isEmpty() -> {
                    EmptyReport(modifier = Modifier.padding(innerPadding))
                }
                else -> {
                    ReportContent(
                        trips = uiState.trips,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

// Executa a acao principal de ReportContent.
@Composable
private fun ReportContent(trips: List<TripEntity>, modifier: Modifier = Modifier) {
    val totalBudget = trips.sumOf { it.budget }
    val leisureCount = trips.count { it.type == "Lazer" }
    val businessCount = trips.count { it.type == "Negócios" }
    val averageBudget = totalBudget / trips.size
    val mostExpensive = trips.maxByOrNull { it.budget }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Text(
                text = "Resumo das viagens",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Relatório gerado com base nas viagens cadastradas.",
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 14.sp
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ReportMetricCard(
                    title = "Viagens",
                    value = trips.size.toString(),
                    modifier = Modifier.weight(1f)
                )
                ReportMetricCard(
                    title = "Orçamento",
                    value = currencyMask((totalBudget * 100).toLong().toString()),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            ReportCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PieChart, contentDescription = null, tint = Gold)
                    Spacer(modifier = Modifier.padding(horizontal = 6.dp))
                    Text("Distribuição", color = Gold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("Lazer: $leisureCount viagem(ns)", color = Color.White.copy(alpha = 0.88f))
                Text("Negócios: $businessCount viagem(ns)", color = Color.White.copy(alpha = 0.88f))
                Text(
                    "Média por viagem: ${currencyMask((averageBudget * 100).toLong().toString())}",
                    color = Color.White.copy(alpha = 0.88f)
                )
                mostExpensive?.let {
                    Text(
                        "Maior orçamento: ${it.destination} (${currencyMask((it.budget * 100).toLong().toString())})",
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }
        }

        item {
            Text("Viagens cadastradas", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }

        items(trips, key = { it.id }) { trip ->
            TripReportCard(trip = trip)
        }
    }
}

// Executa a acao principal de ReportMetricCard.
@Composable
private fun ReportMetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    ReportCard(modifier = modifier) {
        Icon(Icons.Filled.Assessment, contentDescription = null, tint = Gold)
        Spacer(modifier = Modifier.height(10.dp))
        Text(title, color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
    }
}

// Executa a acao principal de TripReportCard.
@Composable
private fun TripReportCard(trip: TripEntity) {
    ReportCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Luggage, contentDescription = null, tint = Gold)
            Spacer(modifier = Modifier.padding(horizontal = 6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(trip.destination, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("${trip.startDate} - ${trip.endDate}", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text("Tipo: ${trip.type}", color = Color.White.copy(alpha = 0.86f))
        Text("Orçamento: ${currencyMask((trip.budget * 100).toLong().toString())}", color = Gold, fontWeight = FontWeight.SemiBold)
    }
}

// Executa a acao principal de ReportCard.
@Composable
private fun ReportCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}

// Executa a acao principal de EmptyReport.
@Composable
private fun EmptyReport(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.Assessment, contentDescription = null, tint = Gold)
            Spacer(modifier = Modifier.height(12.dp))
            Text("Sem dados para relatório", color = Color.White, fontWeight = FontWeight.Bold)
            Text("Cadastre uma viagem primeiro.", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
        }
    }
}
