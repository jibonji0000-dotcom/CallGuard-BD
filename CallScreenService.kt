package com.example.callguard

import android.telecom.Call
import android.telecom.CallScreeningService
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat

class CallScreenService : CallScreeningService() {
    override fun onScreenCall(details: Call.Details) {
        NumberStore.init(this)
        val number = details.handle?.schemeSpecificPart.orEmpty()
        val entry = NumberStore.find(number)
        if (entry?.spam == true) {
            val response = CallResponse.Builder()
                .setDisallowCall(true)
                .setRejectCall(true)
                .setSkipCallLog(false)
                .setSkipNotification(false)
                .build()
            respondToCall(details, response)
        } else {
            respondToCall(details, CallResponse.Builder().build())
            if (entry != null) notifyCaller(entry.label, number)
        }
    }

    private fun notifyCaller(label: String, number: String) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "caller_id"
        if (Build.VERSION.SDK_INT >= 26)
            manager.createNotificationChannel(NotificationChannel(channelId, "Caller ID", NotificationManager.IMPORTANCE_HIGH))
        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.sym_call_incoming)
            .setContentTitle(label)
            .setContentText(number)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        manager.notify(number.hashCode(), notification)
    }
}
