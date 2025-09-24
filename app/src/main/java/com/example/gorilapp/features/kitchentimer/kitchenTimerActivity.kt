package com.example.gorilapp.features.kitchentimer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.example.gorilapp.R
import com.example.gorilapp.features.kitchentimer.service.TimerService
import com.example.gorilapp.features.kitchentimer.service.TimerService.Companion.TIMER_ACTION_PAUSE
import com.example.gorilapp.features.kitchentimer.service.TimerService.Companion.TIMER_ACTION_START
import com.example.gorilapp.features.kitchentimer.service.TimerService.Companion.TIMER_ACTION_STOP
import com.example.gorilapp.features.kitchentimer.service.TimerService.Companion.TIMER_UPDATE
import com.example.gorilapp.features.theme.GorilAppTheme
import java.util.concurrent.TimeUnit

class KitchenTimerActivity : ComponentActivity() {

    private var timeLeft by mutableStateOf(0L)
    private var isRunning by mutableStateOf(false)
    private var showAlarmNotification by mutableStateOf(false)

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            intent?.let {
                timeLeft = it.getLongExtra("timeLeft", 0L)
                isRunning = it.getBooleanExtra("isRunning", false)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GorilAppTheme {
                DisposableEffect(Unit) {
                    LocalBroadcastManager.getInstance(this@KitchenTimerActivity)
                        .registerReceiver(receiver, IntentFilter(TIMER_UPDATE))

                    onDispose {
                        LocalBroadcastManager.getInstance(this@KitchenTimerActivity)
                            .unregisterReceiver(receiver)
                    }
                }

                TimerScreen(
                    timeLeft = timeLeft,
                    isRunning = isRunning,
                    onStartTimer = { duration ->
                        val intent = Intent(this, TimerService::class.java).apply {
                            action = TIMER_ACTION_START
                            putExtra("duration", duration)
                        }
                        startService(intent)
                    },
                    onPauseTimer = {
                        val intent = Intent(this, TimerService::class.java).apply {
                            action = TIMER_ACTION_PAUSE
                        }
                        startService(intent)
                    },
                    onStopTimer = {
                        val intent = Intent(this, TimerService::class.java).apply {
                            action = TIMER_ACTION_STOP
                        }
                        stopService(intent)
                    },
                    onBackClick = { finish() },
                    onTimeSelected = { newTime ->
                        timeLeft = newTime
                    },
                    onAddTime = {
                        timeLeft += TimeUnit.MINUTES.toMillis(1)
                    },
                    onSubtractTime = {
                        if (timeLeft >= TimeUnit.MINUTES.toMillis(1)) {
                            timeLeft -= TimeUnit.MINUTES.toMillis(1)
                        } else {
                            timeLeft = 0
                        }
                    },
                    showAlarmDialog = showAlarmNotification,
                    onDismissAlarm = { showAlarmNotification = false }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerScreen(
    timeLeft: Long,
    isRunning: Boolean,
    onStartTimer: (Long) -> Unit,
    onPauseTimer: () -> Unit,
    onStopTimer: () -> Unit,
    showAlarmDialog: Boolean,
    onBackClick: () -> Unit,
    onTimeSelected: (Long) -> Unit,
    onAddTime: () -> Unit,
    onSubtractTime: () -> Unit,
    onDismissAlarm: () -> Unit
) {
    val formattedTime = remember(timeLeft) {
        String.format(
            "%02d:%02d:%02d",
            TimeUnit.MILLISECONDS.toHours(timeLeft),
            TimeUnit.MILLISECONDS.toMinutes(timeLeft) % TimeUnit.HOURS.toMinutes(1),
            TimeUnit.MILLISECONDS.toSeconds(timeLeft) % TimeUnit.MINUTES.toSeconds(1)
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Temporizador de alimentos") },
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
            FoodSelectionRow(
                onDurationSelected = { duration ->
                    onTimeSelected(duration)
                }
            )
            Spacer(modifier = Modifier.height(32.dp))
            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onSubtractTime, enabled = !isRunning) {
                    Text(text = "-", fontSize = 32.sp)
                }

                Text(
                    text = formattedTime,
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                IconButton(onClick = onAddTime, enabled = !isRunning) {
                    Text(text = "+", fontSize = 32.sp)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(
                    modifier = Modifier.size(56.dp),
                    onClick = { onStartTimer(timeLeft) },
                    enabled = !isRunning && timeLeft > 0
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_play),
                        contentDescription = "Iniciar",
                        modifier = Modifier.size(48.dp)
                    )
                }
                IconButton(
                    onClick = { onPauseTimer() },
                    enabled = isRunning,
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_pause),
                        contentDescription = "Pausar",
                        modifier = Modifier.size(48.dp)
                    )
                }

                IconButton(
                    onClick = { onStopTimer() },
                    enabled = isRunning,
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_refresh),
                        contentDescription = "Reiniciar",
                        modifier = Modifier.size(48.dp)
                    )
                }
                if (showAlarmDialog) {
                    AlarmDialog(onDismiss = onDismissAlarm)
                }
            }
        }
    }
}

@Composable
fun AlarmDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = { },
        title = {
            Text(text = "¡Temporizador finalizado!")
        },
        text = {
            Text(text = "El tiempo de cocción ha terminado.")
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("OK")
            }
        }
    )
}
@Composable
fun FoodSelectionRow(onDurationSelected: (Long) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        FoodIconItem(
            drawableResId = R.drawable.ic_pasta,
            contentDescription = "Pasta",
            onClick = {
                onDurationSelected(TimeUnit.MINUTES.toMillis(10))
            }
        )
        FoodIconItem(
            drawableResId = R.drawable.ic_rice,
            contentDescription = "Arroz",
            onClick = {
                onDurationSelected(TimeUnit.MINUTES.toMillis(15))
            }
        )
    }
}

@Composable
fun FoodIconItem(
    @DrawableRes drawableResId: Int,
    contentDescription: String,
    onClick: () -> Unit
) {
    Image(
        painter = painterResource(id = drawableResId),
        contentDescription = contentDescription,
        modifier = Modifier
            .size(72.dp)
            .clickable(onClick = onClick)
    )
}

@Preview(showBackground = true)
@Composable
fun TimerScreenPreview() {
    GorilAppTheme {
        TimerScreen(
            timeLeft = 600000L,
            isRunning = true,
            onStartTimer = {},
            onPauseTimer = {},
            onStopTimer = {},
            onBackClick = {},
            onTimeSelected = {},
            onAddTime = {},
            onSubtractTime = {},
            showAlarmDialog = false,
            onDismissAlarm = {}
        )
    }
}
