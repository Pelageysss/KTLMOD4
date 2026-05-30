package com.example.a4module.task11

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.a4module.R
import java.util.Calendar

/**
 * Задание 11: AlarmManager - Ежедневное напоминание о таблетке
 */

const val PILL_CHANNEL_ID = "pill_reminder_channel"
const val PILL_NOTIFICATION_ID = 200
const val REMINDER_HOUR = 20 // 20:00
const val REMINDER_MINUTE = 0

/**
 * BroadcastReceiver для напоминания о таблетке
 */
class PillReminderReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_BOOT_COMPLETED -> {
                // Восстанавливаем напоминание после перезагрузки
                if (isReminderEnabled(context)) {
                    scheduleReminder(context)
                }
            }
            ACTION_SHOW_REMINDER -> {
                showNotification(context)
                // Планируем следующее напоминание на завтра
                scheduleReminder(context)
            }
        }
    }
    
    private fun showNotification(context: Context) {
        createNotificationChannel(context)
        
        val notification = NotificationCompat.Builder(context, PILL_CHANNEL_ID)
            .setContentTitle("Время принять таблетку!")
            .setContentText("Не забудьте принять лекарство")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        
        val notificationManager = context.getSystemService(NotificationManager::class.java)
        notificationManager.notify(PILL_NOTIFICATION_ID, notification)
    }
    
    companion object {
        const val ACTION_SHOW_REMINDER = "com.example.a4module.ACTION_SHOW_REMINDER"
        private const val PREFS_NAME = "pill_reminder_prefs"
        private const val KEY_ENABLED = "reminder_enabled"
        
        fun createNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    PILL_CHANNEL_ID,
                    "Напоминание о таблетке",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Ежедневное напоминание о приёме лекарства"
                }
                
                val notificationManager = context.getSystemService(NotificationManager::class.java)
                notificationManager.createNotificationChannel(channel)
            }
        }
        
        fun scheduleReminder(context: Context) {
            val alarmManager = context.getSystemService(AlarmManager::class.java)
            
            val intent = Intent(context, PillReminderReceiver::class.java).apply {
                action = ACTION_SHOW_REMINDER
            }
            
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            // Вычисляем время следующего напоминания
            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, REMINDER_HOUR)
                set(Calendar.MINUTE, REMINDER_MINUTE)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                
                // Если время уже прошло сегодня, планируем на завтра
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            
            // Устанавливаем точный будильник
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
            
            // Сохраняем состояние
            setReminderEnabled(context, true)
        }
        
        fun cancelReminder(context: Context) {
            val alarmManager = context.getSystemService(AlarmManager::class.java)
            
            val intent = Intent(context, PillReminderReceiver::class.java).apply {
                action = ACTION_SHOW_REMINDER
            }
            
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            alarmManager.cancel(pendingIntent)
            setReminderEnabled(context, false)
        }
        
        fun isReminderEnabled(context: Context): Boolean {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return prefs.getBoolean(KEY_ENABLED, false)
        }
        
        private fun setReminderEnabled(context: Context, enabled: Boolean) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
        }
        
        fun getNextReminderTime(): String {
            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, REMINDER_HOUR)
                set(Calendar.MINUTE, REMINDER_MINUTE)
                set(Calendar.SECOND, 0)
                
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            
            val isToday = calendar.get(Calendar.DAY_OF_YEAR) == Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            val dayText = if (isToday) "сегодня" else "завтра"
            
            return "$dayText в %02d:%02d".format(REMINDER_HOUR, REMINDER_MINUTE)
        }
    }
}
