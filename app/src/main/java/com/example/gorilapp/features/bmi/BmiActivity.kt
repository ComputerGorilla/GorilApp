package com.example.gorilapp.features.bmi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.gorilapp.features.theme.GorilAppTheme

class BmiActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GorilAppTheme {
                BmiCalculatorScreen {
                    finish()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BmiCalculatorScreen(onBackClick: () -> Unit) {
    var weightInput by remember { mutableStateOf("") }
    var heightInput by remember { mutableStateOf("") }
    var bmiResult by remember { mutableStateOf<Double?>(null) }
    var bmiCategory by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calculadora de IMC ⚖\uFE0F") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver atrás"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Calcula tu Índice de Masa Corporal",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = weightInput,
                onValueChange = { newValue ->
                    if (newValue.matches(Regex("^\\d*\\.?\\d*\$"))) {
                        weightInput = newValue
                        showError = false
                    }
                },
                label = { Text("Peso (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                isError = showError && weightInput.isEmpty()
            )
            if (showError && weightInput.isEmpty()) {
                Text(
                    text = "Por favor, introduce tu peso.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.align(Alignment.Start)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = heightInput,
                onValueChange = { newValue ->
                    if (newValue.matches(Regex("^\\d*\\.?\\d*\$"))) {
                        heightInput = newValue
                        showError = false
                    }
                },
                label = { Text("Altura (cm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                isError = showError && heightInput.isEmpty()
            )
            if (showError && heightInput.isEmpty()) {
                Text(
                    text = "Por favor, introduce tu altura.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.align(Alignment.Start)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val weight = weightInput.toDoubleOrNull()
                    val heightCm = heightInput.toDoubleOrNull()

                    if (weight != null && heightCm != null && heightCm > 0) {
                        val heightMeters = heightCm / 100.0

                        val bmi = weight / (heightMeters * heightMeters)
                        bmiResult = bmi
                        bmiCategory = getBmiCategory(bmi)
                        showError = false

                    } else {
                        bmiResult = null
                        bmiCategory = ""
                        showError = true
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Calcular IMC")
            }

            bmiResult?.let { bmi ->
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Tu IMC es: %.2f".format(bmi),
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Categoría: $bmiCategory",
                    style = MaterialTheme.typography.bodyLarge,
                    color = getCategoryColor(bmiCategory),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

fun getBmiCategory(bmi: Double): String {
    return when {
        bmi < 18.5 -> "Bajo peso"
        bmi < 24.9 -> "Peso normal"
        bmi < 29.9 -> "Sobrepeso"
        else -> "Obesidad"
    }
}

@Composable
fun getCategoryColor(category: String): Color {
    return when (category) {
        "Bajo peso" -> MaterialTheme.colorScheme.error
        "Peso normal" -> MaterialTheme.colorScheme.primary
        "Sobrepeso" -> MaterialTheme.colorScheme.tertiary
        "Obesidad" -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurface
    }
}

@Preview(showBackground = true)
@Composable
fun BmiCalculatorScreenPreview() {
    GorilAppTheme {
        BmiCalculatorScreen(onBackClick = {})
    }
}