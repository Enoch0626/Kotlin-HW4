package com.example.lab13

import android.app.Service
import android.content.Intent
import android.os.IBinder

class MyService : Service() {
    
    private var channel = ""
    // 將 thread 改為可空類型，比 lateinit 更容易判斷是否正在運行
    private var thread: Thread? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // 1. 解析頻道資料，若為 null 則預設為空字串
        channel = intent?.getStringExtra("channel") ?: ""

        // 2. 發送歡迎廣播
        sendBroadcastMessage(getWelcomeMessage())

        // 3. 若有舊的執行緒在跑，先中斷它
        thread?.interrupt()

        // 4. 建立並啟動新執行緒處理延遲廣播
        thread = Thread {
            try {
                Thread.sleep(3000) // 延遲三秒
                sendBroadcastMessage(getNextMessage())
            } catch (e: InterruptedException) {
                // 執行緒被中斷屬正常現象，不需印出堆疊錯誤
            }
        }.apply { start() }

        return START_STICKY
    }

    // 將繁瑣的 "歡迎訊息" 邏輯抽離
    private fun getWelcomeMessage(): String {
        return when (channel) {
            "music" -> "歡迎來到音樂頻道"
            "new"   -> "歡迎來到新聞頻道"
            "sport" -> "歡迎來到體育頻道"
            else    -> "頻道錯誤"
        }
    }

    // 將繁瑣的 "預告訊息" 邏輯抽離
    private fun getNextMessage(): String {
        return when (channel) {
            "music" -> "即將播放本月TOP10音樂"
            "new"   -> "即將為您提供獨家新聞"
            "sport" -> "即將播報本週NBA賽事"
            else    -> "頻道錯誤"
        }
    }

    // 統一發送廣播的入口
    private fun sendBroadcastMessage(msg: String) {
        val intent = Intent(channel).putExtra("msg", msg)
        sendBroadcast(intent)
    }

    override fun onBind(intent: Intent): IBinder? = null
}