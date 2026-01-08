package com.example.myapplication.ui.compose

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Water
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.viewmodel.WaterViewModel
import kotlinx.coroutines.delay

// Rutas
sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Home : Screen("home", "Registro", Icons.Default.Home)
    object Stats : Screen("stats", "Estadísticas", Icons.Default.Star)
    object Tips : Screen("tips", "Consejos", Icons.Default.Info)
}

private const val ROUTE_SPLASH = "splash"

val bottomBarItems = listOf(
    Screen.Home,
    Screen.Stats,
    Screen.Tips,
)

@Composable
fun WaterApp(viewModel: WaterViewModel) {
    val navController = rememberNavController()
    val showDialog by viewModel.showThresholdAlert.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val bottomBarRoutes = remember { bottomBarItems.map { it.route } }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissAlert() },
            title = { Text("¡Alerta de consumo!") },
            text = {
                Column {
                    Text(
                        text = "Has superado el umbral diario recomendado de 150 litros. ¡Considera reducir tu consumo!",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Alerta",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.dismissAlert() }) {
                    Text("Entendido")
                }
            }
        )
    }



    Scaffold(
        bottomBar = {
            if (currentDestination?.route in bottomBarRoutes) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    bottomBarItems.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = null) },
                            label = { Text(screen.label) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = ROUTE_SPLASH
            ) {
                composable(ROUTE_SPLASH) {
                    SplashScreen(
                        onTimeout = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(ROUTE_SPLASH) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Screen.Home.route) { HomeScreen(viewModel) }
                composable(Screen.Stats.route) { StatsScreen(viewModel) }
                composable(Screen.Tips.route) { TipsScreen() }
            }
        }
    }
}

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    // Animación de gota cayendo
    val dropOffset = remember { Animatable(-120f) } // empieza arriba
    LaunchedEffect(Unit) {
        dropOffset.animateTo(
            targetValue = 0f,
            animationSpec = tween(
                durationMillis = 1200,
                easing = FastOutSlowInEasing
            )
        )
        // pequeño rebote
        dropOffset.animateTo(
            targetValue = -10f,
            animationSpec = tween(durationMillis = 200)
        )
        dropOffset.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 200)
        )

        delay(500) // se queda un momento
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.primaryContainer
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Filled.Water,
                contentDescription = "Gota de agua",
                tint = Color.White,
                modifier = Modifier
                    .size(96.dp)
                    .offset(y = dropOffset.value.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Water Tracker",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Cuidemos cada gota",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}
