package com.example.eventservice.ui

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.eventservice.databinding.ActivityMainBinding
import java.util.Timer
import kotlin.concurrent.timerTask

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var isShiftActive = false
    private var startTimeMillis: Long = 0L
    private var elapsedTimeMillis: Long = 0L
    private var timer: Timer? = null
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        updateUI()
    }

    private fun setupListeners() {
        binding.btnStartShift.setOnClickListener { showStartDialog() }
        binding.btnEndShift.setOnClickListener { showEndDialog() }
        binding.btnSafetyCheck.setOnClickListener { /* Здесь будет логика проверки безопасности */ }
        binding.btnLogout.setOnClickListener { finish() }
    }

    private fun showStartDialog() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Подтверждение")
            .setMessage("Вы действительно хотите начать смену?")
            .setPositiveButton("Да") { _, _ ->
                startShift()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showEndDialog() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Подтверждение")
            .setMessage("Вы действительно хотите закончить смену?")
            .setPositiveButton("Да") { _, _ ->
                endShift()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun startShift() {
        if (!isShiftActive) {
            isShiftActive = true
            startTimeMillis = System.currentTimeMillis() - elapsedTimeMillis
            startTimer()
            updateUI()
        }
    }

    private fun endShift() {
        if (isShiftActive) {
            isShiftActive = false
            stopTimer()
            elapsedTimeMillis = System.currentTimeMillis() - startTimeMillis
            updateUI()
        }
    }

    private fun startTimer() {
        timer?.cancel()
        timer = Timer().apply {
            scheduleAtFixedRate(timerTask {
                handler.post {
                    elapsedTimeMillis = System.currentTimeMillis() - startTimeMillis
                    updateUI()
                }
            }, 0, 1000)
        }
    }

    private fun stopTimer() {
        timer?.cancel()
        timer = null
    }

    private fun updateUI() {
        if (isShiftActive) {
            binding.textStatus.text = getString(R.string.status_active)
            binding.btnStartShift.isEnabled = false
            binding.btnEndShift.isEnabled = true
            val seconds = (elapsedTimeMillis / 1000).toInt()
            val h = seconds / 3600
            val m = (seconds % 3600) / 60
            val s = seconds % 60
            binding.textTime.text = String.format("%02d:%02d:%02d", h, m, s)
        } else {
            binding.textStatus.text = getString(R.string.status_idle)
            binding.btnStartShift.isEnabled = true
            binding.btnEndShift.isEnabled = false
            val seconds = (elapsedTimeMillis / 1000).toInt()
            val h = seconds / 3600
            val m = (seconds % 3600) / 60
            val s = seconds % 60
            binding.textTime.text = String.format("%02d:%02d:%02d", h, m, s)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopTimer()
    }
}
