package com.example.myapplication.ui.compose

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Shower
import androidx.compose.material.icons.filled.Water
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class TipItem(
    val title: String,
    val description: String,
    val icon: @Composable () -> Unit
)

@Composable
fun TipsScreen() {
    val tips = listOf(
        TipItem(
            title = "Duchas más cortas",
            description = "Reducir tu ducha a 5 minutos puede ahorrar hasta 50 litros de agua al día.",
            icon = { Icon(Icons.Default.Shower, contentDescription = null) }
        ),
        TipItem(
            title = "Cierra la llave",
            description = "Mientras te cepillas los dientes o enjabonas los platos, mantén la llave cerrada.",
            icon = { Icon(Icons.Default.Water, contentDescription = null) }
        ),
        TipItem(
            title = "Reutiliza el agua",
            description = "El agua que usas para lavar frutas o verduras puede servir para regar plantas.",
            icon = { Icon(Icons.Default.Eco, contentDescription = null) }
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Consejos para ahorrar agua", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(tips) { tip ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            tip.icon()
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = tip.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = tip.description,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}
