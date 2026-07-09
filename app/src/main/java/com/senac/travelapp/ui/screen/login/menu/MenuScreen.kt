package com.senac.travelapp.ui.screen.login.menu

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.senac.travelapp.UserSession
import com.senac.travelapp.currencyMask
import com.senac.travelapp.ui.navigation.Screen
import com.senac.travelapp.ui.theme.Gold
import kotlinx.coroutines.launch
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

// Exibe a tela principal com viagem corrente e atalhos.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    navController: NavController,
    viewModel: MenuViewModel = viewModel()
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()
    
    var showTripMap by remember { mutableStateOf(true) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) viewModel.loadLocationAndTrip()
    }

    LaunchedEffect(Unit) {
        val fineGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            viewModel.loadLocationAndTrip()
        } else {
            permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }

    BackHandler(enabled = !drawerState.isOpen) { (context as? androidx.activity.ComponentActivity)?.finish() }
    BackHandler(enabled = drawerState.isOpen) { scope.launch { drawerState.close() } }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = Color(0xFF101018)) {
                Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                    Text(text = "🌍", fontSize = 30.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Olá, ${UserSession.userName}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                Spacer(modifier = Modifier.height(12.dp))
                NavigationDrawerItem(
                    icon = { Icon(Icons.Filled.Flight, null, tint = Gold) },
                    label = { Text("Nova Viagem", color = Color.White) },
                    selected = false,
                    onClick = { scope.launch { drawerState.close() }; navController.navigate(Screen.NewTrip.route) },
                    colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent),
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Filled.Luggage, null, tint = Gold) },
                    label = { Text("Minhas Viagens", color = Color.White) },
                    selected = false,
                    onClick = { scope.launch { drawerState.close() }; navController.navigate(Screen.MyTrips.route) },
                    colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent),
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Filled.Logout, null, tint = Color(0xFFFF6B6B)) },
                    label = { Text("Sair", color = Color(0xFFFF6B6B)) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        UserSession.userId = 0
                        navController.navigate(Screen.Login.route) { popUpTo(Screen.Menu.route) { inclusive = true } }
                    },
                    colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent),
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Menu Principal") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) { Icon(Icons.Filled.Menu, null) }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF101018), titleContentColor = Color.White, navigationIconContentColor = Gold)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF101018)) {
                    NavigationBarItem(
                        selected = false,
                        onClick = { navController.navigate(Screen.Itinerary.route) },
                        icon = { Icon(Icons.Filled.Map, null) },
                        label = { Text("Roteiro") },
                        colors = NavigationBarItemDefaults.colors(unselectedIconColor = Color.White.copy(alpha = 0.6f), unselectedTextColor = Color.White.copy(alpha = 0.6f), indicatorColor = Color.Transparent)
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = {
                            uiState.currentTrip?.let { navController.navigate(Screen.Photos.createRoute(it.id)) }
                                ?: scope.launch { snackbarHostState.showSnackbar("Nenhuma viagem ativa") }
                        },
                        icon = { Icon(Icons.Filled.PhotoLibrary, null) },
                        label = { Text("Fotos") },
                        colors = NavigationBarItemDefaults.colors(unselectedIconColor = Color.White.copy(alpha = 0.6f), unselectedTextColor = Color.White.copy(alpha = 0.6f), indicatorColor = Color.Transparent)
                    )
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = Color(0xFF050509)
        ) { innerPadding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding).verticalScroll(scrollState).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (uiState.currentTrip != null) {
                    val trip = uiState.currentTrip!!
                    Text(if (trip.type == "Lazer") "🏖️" else "💼", fontSize = 56.sp)
                    Text("Você está em ${uiState.currentCity}!", fontSize = 18.sp, color = Gold, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(20.dp))
                    Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color(0xFF101018)).padding(20.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            TripInfoRow("📍 Destino", trip.destination)
                            TripInfoRow("🗓️ Início", trip.startDate)
                            TripInfoRow("🗓️ Fim", trip.endDate)
                            TripInfoRow("💰 Orçamento", currencyMask((trip.budget * 100).toLong().toString()))
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    if (uiState.latitude != null && uiState.longitude != null) {
                        Button(
                            onClick = { showTripMap = !showTripMap },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB4B4FF)),
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Filled.Map, null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (showTripMap) "Ocultar mapa" else "Ver mapa", color = Color.Black, fontWeight = FontWeight.Bold)
                        }

                        if (showTripMap) {
                            Spacer(modifier = Modifier.height(16.dp))
                            TripMap(
                                latitude = uiState.latitude!!,
                                longitude = uiState.longitude!!,
                                modifier = Modifier.fillMaxWidth().height(500.dp).clip(RoundedCornerShape(20.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}

// Renderiza o mapa da viagem usando OpenStreetMap.
@Composable
fun TripMap(latitude: Double, longitude: Double, modifier: Modifier = Modifier) {
    val point = remember(latitude, longitude) { GeoPoint(latitude, longitude) }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            MapView(ctx).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                // Desabilita os botões de zoom nativos para não poluir o Compose
                setBuiltInZoomControls(false)
                
                controller.setZoom(17.0)
                controller.setCenter(point)
                
                val marker = Marker(this)
                marker.position = point
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                marker.title = "Sua localização"
                overlays.add(marker)
                
                // Força o mapa a entender que ele foi criado agora
                onResume()
            }
        },
        update = { view ->
            // Sincroniza a posição caso mude
            view.controller.setCenter(point)
            view.overlays.filterIsInstance<Marker>().firstOrNull()?.position = point
            view.invalidate()
        },
        onRelease = { view ->
            view.onPause()
            view.onDetach()
        }
    )
}

// Mostra uma linha simples de informacao da viagem.
@Composable
fun TripInfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 14.sp, color = Color.White.copy(alpha = 0.7f))
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
    }
}
