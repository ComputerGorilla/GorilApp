package com.example.gorilapp.features.home

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.gorilapp.R
import com.example.gorilapp.features.bmi.BmiActivity
import com.example.gorilapp.features.kitchentimer.KitchenTimerActivity
import com.example.gorilapp.features.passwordmanager.PasswordManagerActivity
import com.example.gorilapp.features.pomodoro.PomodoroActivity
import com.example.gorilapp.features.theme.GorilAppTheme

sealed class Screen(val route: String) {
    object Home : Screen("home")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GorilAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    HomeScreen()
                }
            }
        }
    }
}

data class FeatureItem(
    val id: String,
    val title: String,
    val description: String,
    @DrawableRes val iconRes: Int? = null,
    val destinationActivity: Class<out ComponentActivity>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    val features = listOf(
        FeatureItem(
            id = "calculator_imc",
            title = "Calculadora de IMC",
            description = "Calcula tu Índice de Masa Corporal para evaluar tu peso.",
            iconRes = R.drawable.icon_weight_scale,
            destinationActivity = BmiActivity::class.java
        ),
        FeatureItem(
            id = "pomodoro",
            title = "Pomodoro",
            description = "Mantén el foco en tu actividad con el método Pomodoro",
            iconRes = R.drawable.icon_pomodoro,
            destinationActivity = PomodoroActivity::class.java
        ),
        FeatureItem(
            id = "passwords_manager",
            title = "Gestor de contraseñas",
            description = "Genera contraseñas seguras y gestiona tus cuentas.",
            iconRes = R.drawable.ic_padlock,
            destinationActivity = PasswordManagerActivity::class.java
        ),
        FeatureItem(
            id = "kitchen_timer",
            title = "Temporizador de cocina",
            description = "Temporiza el tiempo de cocción de tu comida.",
            iconRes = R.drawable.ic_kitchen_timer,
            destinationActivity = KitchenTimerActivity::class.java
        )
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("GorilApp - Menú Principal") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            items(features) { feature ->
                FeatureCard(feature = feature) {
                    val intent = Intent(context, feature.destinationActivity)
                    context.startActivity(intent)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun FeatureCard(feature: FeatureItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            feature.iconRes?.let { iconRes ->
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(48.dp)
                )
            } ?: run {
                val iconVector: ImageVector = when (feature.id) {
                    "calculadora_imc" -> Icons.Default.Info
                    "pomodoro" -> Icons.Default.PlayArrow
                    "galeria_fotos" -> Icons.Default.Settings
                    else -> Icons.Default.Info
                }
                Icon(
                    imageVector = iconVector,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = feature.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = feature.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainPreview() {
    GorilAppTheme {
        HomeScreen()
    }
}