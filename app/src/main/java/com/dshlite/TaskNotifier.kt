package com.dshlite

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** 记录主界面是否可见；只有切到后台时才发任务结果通知，避免和屏幕内容重复。 */
object AppVisibility {
    @Volatile
    var isForeground: Boolean = false
}

/** 任务结果/等待确认的系统通知。运行中的持续通知仍由 KeepAliveService 负责。 */
object TaskNotifier {
    const val EXTRA_OPEN_SESSION = "com.dshlite.OPEN_SESSION"
    private const val CHANNEL_RESULT = "agent_result"
    private const val CHANNEL_APPROVAL = "agent_approval"
    private const val ID_APPROVAL = 2001

    private fun canNotify(ctx: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    private fun ensureChannels(ctx: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val nm = ctx.getSystemService(NotificationManager::class.java) ?: return
        nm.createNotificationChannel(NotificationChannel(CHANNEL_RESULT, "任务结果", NotificationManager.IMPORTANCE_DEFAULT))
        nm.createNotificationChannel(NotificationChannel(CHANNEL_APPROVAL, "工具确认", NotificationManager.IMPORTANCE_HIGH))
    }

    private fun resultId(sessionId: String): Int = 3000 + (sessionId.hashCode() and 0x0FFF)

    private fun pendingIntent(ctx: Context, sessionId: String, requestCode: Int): PendingIntent {
        val intent = Intent(ctx, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_SESSION, sessionId)
        }
        return PendingIntent.getActivity(
            ctx, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    fun result(ctx: Context, sessionId: String, sessionTitle: String, success: Boolean, detail: String = "") {
        if (!canNotify(ctx)) return
        runCatching {
            ensureChannels(ctx)
            val name = sessionTitle.ifBlank { "会话" }
            val title = if (success) "回答已完成" else "任务失败"
            val body = buildString {
                append("「").append(name.take(20)).append("」")
                if (detail.isNotBlank()) append("：").append(detail.take(100))
            }
            val n = NotificationCompat.Builder(ctx, CHANNEL_RESULT)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setAutoCancel(true)
                .setCategory(NotificationCompat.CATEGORY_STATUS)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent(ctx, sessionId, resultId(sessionId)))
                .build()
            NotificationManagerCompat.from(ctx).notify(resultId(sessionId), n)
        }.onFailure { Logx.log("notify", "result failed: " + (it.message ?: it.javaClass.simpleName)) }
    }

    fun approval(ctx: Context, sessionId: String, sessionTitle: String, toolName: String) {
        if (!canNotify(ctx)) return
        runCatching {
            ensureChannels(ctx)
            val name = sessionTitle.ifBlank { "会话" }
            val body = "「" + name.take(20) + "」等待你确认工具调用：" + toolName
            val n = NotificationCompat.Builder(ctx, CHANNEL_APPROVAL)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("工具调用需要确认")
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setAutoCancel(true)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent(ctx, sessionId, ID_APPROVAL))
                .build()
            NotificationManagerCompat.from(ctx).notify(ID_APPROVAL, n)
        }.onFailure { Logx.log("notify", "approval failed: " + (it.message ?: it.javaClass.simpleName)) }
    }

    fun cancelApproval(ctx: Context) {
        runCatching { NotificationManagerCompat.from(ctx).cancel(ID_APPROVAL) }
    }

    fun cancelResult(ctx: Context, sessionId: String) {
        runCatching { NotificationManagerCompat.from(ctx).cancel(resultId(sessionId)) }
    }
}
