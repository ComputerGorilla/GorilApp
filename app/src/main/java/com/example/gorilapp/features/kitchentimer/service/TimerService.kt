package com.example.gorilapp.features.kitchentimer.service

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.MediaPlayer
import android.os.Build
import android.os.CountDownTimer
import android.os.IBinder
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.example.gorilapp.R
import com.example.gorilapp.features.kitchentimer.KitchenTimerActivity
import java.util.concurrent.TimeUnit

class TimerService : Service() {

    private lateinit var countDownTimer: CountDownTimer
    private var timeLeftInMillis: Long = 0L
    private var isRunning: Boolean = false
    private lateinit var notificationManager: NotificationManager
    private var mediaPlayer: MediaPlayer? = null

    companion object {
        const val CHANNEL_ID = "TimerServiceChannel"
        const val NOTIFICATION_ID = 1
        const val TIMER_UPDATE = "com.example.gorilapp.TIMER_UPDATE"

        const val TIMER_ACTION_START = "com.example.gorilapp.TIMER_ACTION_START"
        const val TIMER_ACTION_PAUSE = "com.example.gorilapp.TIMER_ACTION_PAUSE"
        const val TIMER_ACTION_STOP = "com.example.gorilapp.TIMER_ACTION_STOP"
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createNotificationChannel()
    }

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.action?.let { action ->
            when (action) {
                TIMER_ACTION_START -> {
                    val duration = intent.getLongExtra("duration", 0)
                    if (!isRunning) {
                        if (duration > 0) {
                            timeLeftInMillis = duration
                        }
                        startTimer()
                    }
                }
                TIMER_ACTION_PAUSE -> {
                    pauseTimer()
                }
                TIMER_ACTION_STOP -> {
                    stopTimer()
                }
            }
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isRunning) {
            countDownTimer.cancel()
        }
        stopForeground(true)
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    private fun startTimer() {
        countDownTimer = object : CountDownTimer(timeLeftInMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeftInMillis = millisUntilFinished
                updateNotification()
                sendBroadcastUpdate()
            }

            override fun onFinish() {
                timeLeftInMillis = 0
                isRunning = false
                updateNotification()
                sendBroadcastUpdate()
                startAlarm()
            }
        }.start()
        isRunning = true

        startForeground(NOTIFICATION_ID, buildNotification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE)

        sendBroadcastUpdate()
    }

    private fun pauseTimer() {
        if (isRunning) {
            countDownTimer.cancel()
            isRunning = false
            updateNotification()
            sendBroadcastUpdate()
        }
    }

    private fun stopTimer() {
        if (isRunning) {
            countDownTimer.cancel()
            isRunning = false
        }
        timeLeftInMillis = 0
        updateNotification()
        sendBroadcastUpdate()
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        stopForeground(true)
        stopSelf()
    }

    private fun startAlarm() {
        if (mediaPlayer == null) {
            mediaPlayer = MediaPlayer.create(this, R.raw.alarm_rooster)
        }
        mediaPlayer?.start()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Timer Notifications",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Channel for Kitchen Timer notifications"
        }
        notificationManager.createNotificationChannel(channel)
    }

    @SuppressLint("DefaultLocale")
    private fun buildNotification(): android.app.Notification {
        val formattedTime = String.format(
            "%02d:%02d:%02d",
            TimeUnit.MILLISECONDS.toHours(timeLeftInMillis),
            TimeUnit.MILLISECONDS.toMinutes(timeLeftInMillis) % TimeUnit.HOURS.toMinutes(1),
            TimeUnit.MILLISECONDS.toSeconds(timeLeftInMillis) % TimeUnit.MINUTES.toSeconds(1)
        )

        val intent = Intent(this, KitchenTimerActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val pauseIntent = Intent(this, TimerService::class.java).apply {
            action = TIMER_ACTION_PAUSE
        }
        val pausePendingIntent = PendingIntent.getService(
            this,
            0,
            pauseIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val stopIntent = Intent(this, TimerService::class.java).apply {
            action = TIMER_ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            0,
            stopIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Temporizador de cocina")
            .setContentText(formattedTime)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .addAction(0, "Pausar", pausePendingIntent)
            .addAction(0, "Detener", stopPendingIntent)
            .build()
    }

    private fun updateNotification() {
        notificationManager.notify(NOTIFICATION_ID, buildNotification())
    }

    private fun sendBroadcastUpdate() {
        val intent = Intent(TIMER_UPDATE).apply {
            putExtra("timeLeft", timeLeftInMillis)
            putExtra("isRunning", isRunning)
        }
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent)
    }
}