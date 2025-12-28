package com.example.lab12

import android.app.Service
import android.content.Intent
import android.os.IBinder
import kotlin.concurrent.thread // 引入這個強大的擴充函式

class MyService : Service() {

    override fun onCreate() {
        super.onCreate()
        
        // 優化點 1: 使用 Kotlin 的 thread 語法糖，自動處理 start()
        thread {
            try {
                Thread.sleep(3000) // 延遲三秒
                
                // 執行跳轉邏輯
                navigateToSecActivity()
                
            } catch (e: InterruptedException) {
                e.printStackTrace()
            }
        }
    }

    // 優化點 2: 將跳轉邏輯抽離成獨立函式，讓 onCreate 保持乾淨
    private fun navigateToSecActivity() {
        val intent = Intent(this, SecActivity::class.java).apply {
            // 使用 apply 區塊來設定 flag，語意更連貫
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(intent)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent): IBinder? = null
}