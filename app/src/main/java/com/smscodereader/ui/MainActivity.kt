package com.smscodereader.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.smscodereader.R
import com.smscodereader.data.CodeHistory
import com.smscodereader.data.CodeHistoryDatabase
import com.smscodereader.databinding.ActivityMainBinding
import com.smscodereader.receiver.SmsReceiver
import com.smscodereader.service.SmsMonitorService
import com.smscodereader.util.ClipboardHelper
import com.smscodereader.util.Prefs
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var historyAdapter: CodeHistoryAdapter
    private var isServiceRunning = false

    companion object {
        private const val REQUEST_SMS_PERMISSION = 1001
        private const val REQUEST_NOTIFICATION_PERMISSION = 1002
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupToggle()
        setupRecyclerView()
        setupButtons()
        checkPermissionsOnStart()
    }

    override fun onResume() {
        super.onResume()
        updateToggleState()
        loadHistory()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.app_name)
    }

    private fun setupToggle() {
        isServiceRunning = Prefs.isServiceEnabled(this)
        updateToggleState()

        binding.switchService.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                if (checkSmsPermission()) {
                    startMonitorService()
                } else {
                    binding.switchService.isChecked = false
                }
            } else {
                stopMonitorService()
            }
        }
    }

    private fun updateToggleState() {
        isServiceRunning = Prefs.isServiceEnabled(this)
        binding.switchService.isChecked = isServiceRunning
        binding.tvServiceStatus.text = if (isServiceRunning) {
            getString(R.string.service_status_on)
        } else {
            getString(R.string.service_status_off)
        }
    }

    private fun setupRecyclerView() {
        historyAdapter = CodeHistoryAdapter(
            onClick = { history -> copyCode(history) },
            onDelete = { history -> deleteHistory(history) }
        )
        binding.recyclerHistory.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = historyAdapter
        }
    }

    private fun setupButtons() {
        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.btnPermissionGuide.setOnClickListener {
            startActivity(Intent(this, PermissionGuideActivity::class.java))
        }

        binding.btnClearHistory.setOnClickListener {
            clearAllHistory()
        }
    }

    private fun checkPermissionsOnStart() {
        if (!hasSmsPermission()) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_SMS),
                REQUEST_SMS_PERMISSION
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (!hasNotificationPermission()) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    REQUEST_NOTIFICATION_PERMISSION
                )
            }
        }
    }

    private fun checkSmsPermission(): Boolean {
        if (!hasSmsPermission()) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_SMS),
                REQUEST_SMS_PERMISSION
            )
            return false
        }
        return true
    }

    private fun hasSmsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED
    }

    private fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun startMonitorService() {
        val intent = Intent(this, SmsMonitorService::class.java).apply {
            action = SmsMonitorService.ACTION_START
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        Prefs.setServiceEnabled(this, true)
        updateToggleState()
        Toast.makeText(this, R.string.service_status_on, Toast.LENGTH_SHORT).show()
    }

    private fun stopMonitorService() {
        val intent = Intent(this, SmsMonitorService::class.java).apply {
            action = SmsMonitorService.ACTION_STOP
        }
        startService(intent)
        Prefs.setServiceEnabled(this, false)
        updateToggleState()
        Toast.makeText(this, R.string.service_status_off, Toast.LENGTH_SHORT).show()
    }

    private fun loadHistory() {
        lifecycleScope.launch {
            val db = CodeHistoryDatabase.getInstance(this@MainActivity)
            val history = db.codeHistoryDao().getAllSync()
            historyAdapter.submitList(history)
            binding.tvEmptyHistory.visibility = if (history.isEmpty()) {
                android.view.View.VISIBLE
            } else {
                android.view.View.GONE
            }
        }
    }

    private fun copyCode(history: CodeHistory) {
        ClipboardHelper.copyCode(this, history.code)
    }

    private fun deleteHistory(history: CodeHistory) {
        lifecycleScope.launch {
            CodeHistoryDatabase.getInstance(this@MainActivity)
                .codeHistoryDao()
                .delete(history)
            loadHistory()
        }
    }

    private fun clearAllHistory() {
        lifecycleScope.launch {
            CodeHistoryDatabase.getInstance(this@MainActivity)
                .codeHistoryDao()
                .deleteAll()
            loadHistory()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            REQUEST_SMS_PERMISSION -> {
                if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                    // Permission granted
                } else {
                    Toast.makeText(this, "需要短信权限才能使用验证码监控功能", Toast.LENGTH_LONG).show()
                    binding.switchService.isChecked = false
                }
            }
            REQUEST_NOTIFICATION_PERMISSION -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // Permission granted
                } else {
                    Toast.makeText(this, "需要通知权限以显示验证码", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
