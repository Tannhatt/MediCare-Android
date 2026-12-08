package com.example.medicare.Alarm;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;

import com.example.medicare.R;

public class AlarmReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "medicare_reminder_channel";

    public AlarmReceiver() {
        super();
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        
        String medName = intent.getStringExtra("med_name");
        String dosage = intent.getStringExtra("dosage");

        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Nhắc Nhở Uống Thuốc",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Kênh gửi thông báo lịch uống thuốc MediCare");
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }

        
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher) 
                .setContentTitle("💊 Đã đến giờ uống thuốc!")
                .setContentText(medName + " - " + dosage)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true); 

        if (notificationManager != null) {
            
            notificationManager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }
}