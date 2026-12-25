package com.dshlite

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat

/** Agent 运行期间的前台服务：允许用户切到别的 App 后任务继续，结束后自动停止。 */
class KeepAliveService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val nm = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(NotificationChannel("agent_run", "Agent 运行", NotificationManager.IMPORTANCE_LOW))
        }
        val n = NotificationCompat.Builder(this, "agent_run")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("DSH Lite 正在处理任务")
            .setContentText("切到其他应用时任务会继续")
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            ServiceCompat.startForeground(this, 1001, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1001, n)
        }
        return START_NOT_STICKY
    }
    override fun onDestroy() {
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }
    object Control {
        fun start(ctx: Context) {
            runCatching { ContextCompat.startForegroundService(ctx, Intent(ctx, KeepAliveService::class.java)) }
                .onFailure { Logx.log("keepalive", "start failed: " + (it.message ?: it.javaClass.simpleName)) }
        }
        fun stop(ctx: Context) {
            runCatching { ctx.stopService(Intent(ctx, KeepAliveService::class.java)) }
                .onFailure { Logx.log("keepalive", "stop failed: " + (it.message ?: it.javaClass.simpleName)) }
        }
    }
}
