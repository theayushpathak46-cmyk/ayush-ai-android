package com.ayushai.studycoach;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import java.util.Random;

public class HourlyMotivationReceiver extends BroadcastReceiver {
    private static final String CHANNEL_ID = "hourly_motivation";
    private static final int REQUEST_CODE = 721;
    private static final long HOUR_MILLIS = 60L * 60L * 1000L;
    private static final String[] SHAYARI = {
        "Har ghanta ek nayi shuruaat, mehnat se roshan ho har raat. 📚",
        "Chhota kadam bhi manzil tak le jaata hai, lagan se har sapna sach ho jaata hai. ✨",
        "Kitabon se dosti, hauslon ki udaan; aaj ki mehnat, kal ki pehchaan. 💪",
        "Rukna nahi, bas seekhte jaana; apni manzil khud banaana. 🌟",
        "Ek sawaal aur, ek kadam aur; mehnat khole safalta ka har dar. 📝"
    };

    @Override public void onReceive(Context context, Intent intent) {
        if (intent != null && Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            if (context.getSharedPreferences("MainActivity", Context.MODE_PRIVATE).getBoolean("hourly_reminders", false)) {
                schedule(context);
            }
            return;
        }

        if (!context.getSharedPreferences("MainActivity", Context.MODE_PRIVATE).getBoolean("hourly_reminders", false)) return;
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Hourly motivation", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Hourly study motivation and shayari");
            manager.createNotificationChannel(channel);
        }
        Intent openApp = new Intent(context, MainActivity.class);
        PendingIntent contentIntent = PendingIntent.getActivity(context, REQUEST_CODE, openApp, pendingIntentFlags());
        android.app.Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
            ? new android.app.Notification.Builder(context, CHANNEL_ID)
            : new android.app.Notification.Builder(context);
        String reminder = "Lushi, padhai ka waqt ho gaya! " + SHAYARI[new Random().nextInt(SHAYARI.length)];
        builder.setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Lushi • Padhai ka reminder")
            .setContentText(reminder)
            .setStyle(new android.app.Notification.BigTextStyle().bigText(reminder))
            .setContentIntent(contentIntent)
            .setAutoCancel(true);
        manager.notify(REQUEST_CODE, builder.build());
    }

    static void schedule(Context context) {
        AlarmManager manager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (manager == null) return;
        Intent intent = new Intent(context, HourlyMotivationReceiver.class);
        PendingIntent pending = PendingIntent.getBroadcast(context, REQUEST_CODE, intent, pendingIntentFlags());
        manager.setInexactRepeating(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + HOUR_MILLIS, HOUR_MILLIS, pending);
    }

    static void cancel(Context context) {
        AlarmManager manager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (manager == null) return;
        Intent intent = new Intent(context, HourlyMotivationReceiver.class);
        PendingIntent pending = PendingIntent.getBroadcast(context, REQUEST_CODE, intent, pendingIntentFlags());
        manager.cancel(pending);
        pending.cancel();
    }

    private static int pendingIntentFlags() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
            ? PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            : PendingIntent.FLAG_UPDATE_CURRENT;
    }
}
