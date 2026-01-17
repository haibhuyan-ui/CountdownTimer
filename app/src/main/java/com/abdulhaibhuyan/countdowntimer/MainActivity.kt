package com.abdulhaibhuyan.countdowntimer

import android.graphics.Color
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
// This line below ensures the 'R' error goes away
import com.abdulhaibhuyan.countdowntimer.R

class MainActivity : AppCompatActivity() {

    private lateinit var timerLabel: TextView
    private lateinit var totalTimeInput: EditText
    private lateinit var intervalInput: EditText

    private var handler = Handler(Looper.getMainLooper())
    private var remainingTime: Int = 0
    private var intervalSeconds: Int = 0
    private var currentIntervalTracker: Int = 0
    private var isCounting = false
    private var mediaPlayer: MediaPlayer? = null

    private val runnable = object : Runnable {
        override fun run() {
            if (remainingTime > 0) {
                remainingTime--
                currentIntervalTracker++

                // Check for interval beep
                if (intervalSeconds > 0 && currentIntervalTracker >= intervalSeconds) {
                    playBeep()
                    currentIntervalTracker = 0
                }

                updateDisplay()
                handler.postDelayed(this, 1000)
            } else {
                isCounting = false
                playBeep()
                timerLabel.text = "00:00:00"
                timerLabel.setTextColor(Color.parseColor("#CEFF00"))
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        timerLabel = findViewById(R.id.timerLabel)
        totalTimeInput = findViewById(R.id.totalTimeInput)
        intervalInput = findViewById(R.id.intervalInput)

        val startBtn: Button = findViewById(R.id.startBtn)
        val pauseBtn: Button = findViewById(R.id.pauseBtn)
        val stopBtn: Button = findViewById(R.id.stopBtn)

        startBtn.setOnClickListener {
            if (!isCounting) {
                val timeStr = totalTimeInput.text.toString()
                val intervalStr = intervalInput.text.toString()

                try {
                    if (remainingTime <= 0) {
                        val parts = timeStr.split(":")
                        if (parts.size == 3) {
                            val hours = parts[0].toInt()
                            val minutes = parts[1].toInt()
                            val seconds = parts[2].toInt()
                            remainingTime = (hours * 3600) + (minutes * 60) + seconds
                        } else {
                            throw Exception("Invalid format")
                        }
                    }

                    intervalSeconds = if (intervalStr.isNotEmpty()) intervalStr.toInt() else 0

                    if (remainingTime > 0) {
                        isCounting = true
                        handler.post(runnable)
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Format: HH:MM:SS", Toast.LENGTH_SHORT).show()
                }
            }
        }

        pauseBtn.setOnClickListener {
            isCounting = false
            handler.removeCallbacks(runnable)
        }

        stopBtn.setOnClickListener {
            isCounting = false
            handler.removeCallbacks(runnable)
            remainingTime = 0
            currentIntervalTracker = 0
            timerLabel.text = "00:00:00"
            timerLabel.setTextColor(Color.parseColor("#CEFF00"))
        }
    }

    private fun playBeep() {
        try {
            if (mediaPlayer == null) {
                mediaPlayer = MediaPlayer.create(this, R.raw.beep_sound)
            }
            mediaPlayer?.start()
        } catch (e: Exception) {
            // Check if beep_sound.mp3 exists in res/raw/
        }
    }

    private fun updateDisplay() {
        val hrs = remainingTime / 3600
        val mins = (remainingTime % 3600) / 60
        val secs = remainingTime % 60

        if (remainingTime <= 180 && remainingTime > 0) {
            timerLabel.setTextColor(Color.parseColor("#FF0000"))
        } else {
            timerLabel.setTextColor(Color.parseColor("#CEFF00"))
        }

        timerLabel.text = String.format("%02d:%02d:%02d", hrs, mins, secs)
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}