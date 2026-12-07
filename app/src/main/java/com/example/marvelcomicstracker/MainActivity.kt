package com.example.marvelcomicstracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.marvelcomicstracker.ui.auth.LoginScreen
import com.example.marvelcomicstracker.ui.auth.RegistroScreen
import com.example.marvelcomicstracker.ui.catalogo.CatalogoScreen
import com.example.marvelcomicstracker.ui.coleccion.ColeccionScreen
import com.example.marvelcomicstracker.ui.configuracion.ConfiguracionScreen
import com.example.marvelcomicstracker.ui.detalle.DetalleScreen
import com.example.marvelcomicstracker.ui.theme.MarvelComicsTrackerTheme
import com.example.marvelcomicstracker.viewmodel.EstadoSesion
import com.example.marvelcomicstracker.viewmodel.SesionViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MarvelComicsTrackerTheme { MarvelApp() }
        }
    }
}

@Composable
private fun MarvelApp(sesion: SesionViewModel = viewModel()) {
    val estado by sesion.estado.collectAsState()
    when (val actual = estado) {
        EstadoSesion.Cargando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        EstadoSesion.SinSesion -> {
            val nav = rememberNavController()
            Scaffold { padding ->
                NavHost(nav, "login", Modifier.padding(padding)) {
                    composable("login") { LoginScreen(onIrARegistro = { nav.navigate("registro") }) }
                    composable("registro") { RegistroScreen(onVolverALogin = { nav.popBackStack() }) }
                }
            }
        }
        is EstadoSesion.Activa -> key(actual.usuarioId) { PantallasUsuario(actual.usuarioId) }
    }
}

@Composable
private fun PantallasUsuario(usuarioId: Long) {
    val nav = rememberNavController()
    val destino by nav.currentBackStackEntryAsState()
    val secciones = listOf(
        "catalogo" to "Catálogo",
        "coleccion" to "Mi colección",
        "configuracion" to "Recordatorios",
    )
    Scaffold(bottomBar = {
        if (secciones.any { it.first == destino?.destination?.route }) {
            NavigationBar {
                secciones.forEach { (ruta, titulo) ->
                    NavigationBarItem(
                        selected = ruta == destino?.destination?.route,
                        onClick = {
                            nav.navigate(ruta) {
                                popUpTo("catalogo") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Text(titulo) },
                    )
                }
            }
        }
    }) { padding ->
        NavHost(nav, "catalogo", Modifier.padding(padding)) {
            composable("catalogo") {
                CatalogoScreen(onAbrirDetalle = { nav.navigate("detalle/$it") })
            }
            composable(
                "detalle/{comicId}",
                arguments = listOf(navArgument("comicId") { type = NavType.IntType }),
            ) { entrada ->
                DetalleScreen(
                    usuarioId = usuarioId,
                    comicId = requireNotNull(entrada.arguments).getInt("comicId"),
                    onVolver = { nav.popBackStack() },
                )
            }
            composable("coleccion") { ColeccionScreen(usuarioId) }
            composable("configuracion") { ConfiguracionScreen(usuarioId) }
        }
    }
}
