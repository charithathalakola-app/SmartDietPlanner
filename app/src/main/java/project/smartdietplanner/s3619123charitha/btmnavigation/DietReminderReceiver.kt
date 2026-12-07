package project.smartdietplanner.s3619123charitha.btmnavigation


import android.Manifest
import android.R
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class DietReminderReceiver : BroadcastReceiver() {
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "Healthy habit reminder"
        val notification = NotificationCompat.Builder(context, "diet_reminders")
            .setSmallIcon(R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(if (title.contains("water", true)) "Take a moment to drink some water." else "Your planned meal time is coming up.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(intent.getIntExtra("id", title.hashCode()), notification)
        } catch (_: SecurityException) {
            // Android 13+ requires notification permission before posting.
        }
    }
}
