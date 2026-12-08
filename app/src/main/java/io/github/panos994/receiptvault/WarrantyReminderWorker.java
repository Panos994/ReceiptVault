package io.github.panos994.receiptvault;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.time.LocalDate;

public class WarrantyReminderWorker extends Worker {

    public static final String UNIQUE_NAME = "warranty_reminders";
    public static final int REMINDER_DAYS = 15;

    public WarrantyReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();

        // Χωρίς άδεια δεν επιχειρούμε τίποτα. Το flag μένει 0 και θα ξαναδοκιμάσουμε.
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            return Result.success();
        }

        ReceiptDao dao = AppDatabase.get(context).receiptDao();
        for (Receipt r : dao.getPendingReminders()) {
            LocalDate expiry = WarrantyUtils.expiryDay(r);
            if (expiry == null) continue;

            long days = WarrantyUtils.daysLeft(expiry);
            if (days >= 0 && days <= REMINDER_DAYS) {
                ReminderNotifier.notifyExpiring(context, r, days);
                dao.markReminderSent(r.id);
            }
        }
        return Result.success();
    }
}