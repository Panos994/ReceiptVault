package io.github.panos994.receiptvault;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.app.TaskStackBuilder;

public final class ReminderNotifier {

    public static final String CHANNEL_ID = "warranty_reminders";

    private ReminderNotifier() {}

    public static void createChannel(Context context) {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.channel_warranty_name),
                NotificationManager.IMPORTANCE_DEFAULT);
        channel.setDescription(context.getString(R.string.channel_warranty_desc));
        context.getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }

    // Ο έλεγχος άδειας γίνεται στο worker, με areNotificationsEnabled()
    @SuppressLint("MissingPermission")
    public static void notifyExpiring(Context context, Receipt r, long daysLeft) {
        Intent detail = new Intent(context, ReceiptDetailActivity.class);
        detail.putExtra(ReceiptDetailActivity.EXTRA_ID, r.id);

        PendingIntent pending = TaskStackBuilder.create(context)
                .addNextIntentWithParentStack(detail)
                .getPendingIntent((int) r.id,
                        PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        String until = WarrantyUtils.formatDay(WarrantyUtils.expiryDay(r));

        Notification notification = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle(r.storeName)
                .setContentText(context.getString(R.string.warranty_until, until,
                        context.getResources().getQuantityString(
                                R.plurals.days_left, (int) daysLeft, daysLeft)))
                .setContentIntent(pending)
                .setAutoCancel(true)
                .build();

        NotificationManagerCompat.from(context).notify((int) r.id, notification);
    }
}