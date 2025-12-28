package com.example.lab12

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.lab12.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    // 使用 ViewBinding 取代 findViewById，提高效能與型別安全
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // 初始化 ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupWindowInsets()
        setupListeners()
    }

    // 將系統視窗邊距的設定邏輯獨立出來
    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // 將按鈕監聽邏輯獨立出來
    private fun setupListeners() {
        binding.btnStart.setOnClickListener {
            performStartService()
        }
    }

    // 處理業務邏輯：啟動 Service 並結束 Activity
    private fun performStartService() {
        val intent = Intent(this, MyService::class.java)
        startService(intent)
        
        Toast.makeText(this, "啟動Service", Toast.LENGTH_SHORT).show()
        
        finish()
    }
}