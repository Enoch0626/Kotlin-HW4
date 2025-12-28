package com.example.lab13

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.lab13.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var isReceiverRegistered = false // 用來追蹤註冊狀態

    // 定義廣播接收器
    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            // 解析 Intent 取得訊息，若為 null 則不執行
            val msg = intent.getStringExtra("msg") ?: return
            binding.tvMsg.text = msg
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // 初始化 ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupWindowInsets()
        setupListeners()
    }

    override fun onDestroy() {
        super.onDestroy()
        // 確保有註冊才解除，避免崩潰
        if (isReceiverRegistered) {
            unregisterReceiver(receiver)
            isReceiverRegistered = false
        }
    }

    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
    }

    private fun setupListeners() {
        // 將重複的邏輯統一處理
        binding.btnMusic.setOnClickListener { updateChannel("music") }
        binding.btnNew.setOnClickListener { updateChannel("new") }
        binding.btnSport.setOnClickListener { updateChannel("sport") }
    }

    private fun updateChannel(channel: String) {
        // 1. 處理廣播註冊 (若已註冊，重複呼叫 registerReceiver 會更新 Filter)
        val intentFilter = IntentFilter(channel)
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiver, intentFilter, RECEIVER_EXPORTED)
        } else {
            registerReceiver(receiver, intentFilter)
        }
        isReceiverRegistered = true

        // 2. 啟動 Service 並傳遞頻道資訊
        val intent = Intent(this, MyService::class.java).apply {
            putExtra("channel", channel)
        }
        startService(intent)
    }
}