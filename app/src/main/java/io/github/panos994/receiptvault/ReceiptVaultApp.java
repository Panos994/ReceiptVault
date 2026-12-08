package io.github.panos994.receiptvault;

import android.app.Application;
import android.content.Context;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

public class ReceiptVaultApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        ReminderNotifier.createChannel(this);
        scheduleDailyCheck(this);
        checkRemindersNow(this);
    }

    public static void scheduleDailyCheck(Context context) {
        PeriodicWorkRequest daily = new PeriodicWorkRequest.Builder(
                WarrantyReminderWorker.class, 1, TimeUnit.DAYS).build();
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WarrantyReminderWorker.UNIQUE_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                daily);
    }

    public static void checkRemindersNow(Context context) {
        WorkManager.getInstance(context)
                .enqueue(OneTimeWorkRequest.from(WarrantyReminderWorker.class));
    }
}