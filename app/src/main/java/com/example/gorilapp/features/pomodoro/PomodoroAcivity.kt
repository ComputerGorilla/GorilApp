package com.example.gorilapp.features.pomodoro

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Shapes
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.gorilapp.R
import com.example.gorilapp.features.theme.GorilAppTheme
import kotlinx.coroutines.delay

class PomodoroActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GorilAppTheme {
                PomodoroScreen {
                    finish()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PomodoroScreen(onBackClick: () -> Unit) {
    val workDuration = 20 * 60
    val breakDuration = 5 * 60

    var isWorkMode by remember { mutableStateOf(true) }
    var currentTimerSeconds by remember { mutableStateOf(workDuration) }
    var isRunning by remember { mutableStateOf(false) }

    val context = LocalContext.current

    LaunchedEffect(key1 = isRunning) {
        while (isRunning && currentTimerSeconds > 0) {
            delay(1000L)
            currentTimerSeconds--
        }

        if (currentTimerSeconds <= 0 && isRunning) {
            isRunning = false
            if (isWorkMode) {
                playSound(context, R.raw.sound_pomodoro_end)
                isWorkMode = false
                currentTimerSeconds = breakDuration
            } else {
                playSound(context, R.raw.himno_espana)
                isWorkMode = true
                currentTimerSeconds = workDuration
            }
        }
    }

    fun updateTimer(seconds: Int) {
        currentTimerSeconds = (currentTimerSeconds + seconds).coerceAtLeast(0)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pomodoro 🍅") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver atrás"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.onSecondaryContainer,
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

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    modifier = Modifier.fillMaxWidth(0.5f),
                    onClick = {
                        isWorkMode = true
                        isRunning = false
                        currentTimerSeconds = workDuration
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isWorkMode) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = if (isWorkMode) MaterialTheme.colorScheme.secondaryContainer else Color.Black
                    ),
                    shape = RectangleShape
                ) {
                    Text("Modo Trabajo")
                }
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        isWorkMode = false
                        isRunning = false
                        currentTimerSeconds = breakDuration
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!isWorkMode) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = if (!isWorkMode) MaterialTheme.colorScheme.secondaryContainer else Color.Black
                    ),
                    shape = RectangleShape
                ) {
                    Text("Modo Descanso")
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = if (isWorkMode) "¡ Concentración !" else "¡ Descanso !",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            val minutes = currentTimerSeconds / 60
            val seconds = currentTimerSeconds % 60

            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { updateTimer(-60) },
                    colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.onSecondaryContainer),
                    shape = Shapes().medium
                )
                { Text("-1") }

                Text(
                    modifier = Modifier.padding(start = 8.dp, end = 8.dp),
                    text = String.format("%02d:%02d", minutes, seconds),
                    style = MaterialTheme.typography.displayLarge
                )

                Button(
                    onClick = { updateTimer(60) },
                    colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.onSecondaryContainer),
                    shape = Shapes().medium
                ) { Text("+1") }
            }

            Spacer(modifier = Modifier.height(64.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Button(
                    onClick = {
                        if (currentTimerSeconds <= 0) {
                            currentTimerSeconds = if (isWorkMode) workDuration else breakDuration
                            isRunning = true
                        } else {
                            isRunning = !isRunning
                        }
                    },
                    shape = Shapes().medium,
                    colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.onSecondaryContainer)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(8.dp)
                    )
                    {
                        if (isRunning) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_pause),
                                contentDescription = "Pausar",
                                Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Pausar", modifier = Modifier.padding(end = 8.dp))
                        } else {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_play),
                                contentDescription = "Iniciar",
                                Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Iniciar")
                        }
                    }
                }
                Button(
                    onClick = {
                        isRunning = false
                        currentTimerSeconds = if (isWorkMode) workDuration else breakDuration
                    },
                    shape = Shapes().medium,
                    colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.onSecondaryContainer)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_refresh),
                            contentDescription = "Reiniciar",
                            Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reiniciar")
                    }
                }
            }
        }
    }
}

fun playSound(context: android.content.Context, @androidx.annotation.RawRes soundResId: Int) {
    var mediaPlayer: MediaPlayer? = null
    try {
        mediaPlayer = MediaPlayer.create(context, soundResId)
        mediaPlayer?.start()
        mediaPlayer?.setOnCompletionListener { mp ->
            mp.release()
        }
    } catch (e: Exception) {
        e.printStackTrace()
        mediaPlayer?.release()
    }
}

@Preview(showBackground = true)
@Composable
fun PomodoroPreview() {
    GorilAppTheme {
        PomodoroScreen(onBackClick = {})
    }
}