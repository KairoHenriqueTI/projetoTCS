package com.senac.travelapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.preference.PreferenceManager
import com.senac.travelapp.ui.navigation.AppNavigation
import com.senac.travelapp.ui.theme.TravelAppTheme
import org.osmdroid.config.Configuration
import java.io.File

// Inicializa a activity principal e carrega a interface Compose.
class MainActivity : ComponentActivity() {
    // Prepara a tela inicial quando a activity e criada.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Configuração oficial do osmdroid
        val osmConfig = Configuration.getInstance()
        
        // 1. Carrega preferências (necessário para o funcionamento estável)
        osmConfig.load(this, PreferenceManager.getDefaultSharedPreferences(this))
        
        // 2. User-Agent único (Evita que o servidor do OpenStreetMap bloqueie o download)
        osmConfig.userAgentValue = "TravelApp_Senac_Project/1.0"
        
        // 3. Forçar caminhos internos de cache para evitar erros de I/O
        val basePath = File(cacheDir, "osmdroid")
        osmConfig.osmdroidBasePath = basePath
        osmConfig.osmdroidTileCache = File(basePath, "tiles")

        enableEdgeToEdge()

        setContent {
            TravelAppTheme {
                AppNavigation()
            }
        }
    }
}
