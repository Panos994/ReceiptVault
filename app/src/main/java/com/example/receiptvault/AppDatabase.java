package com.example.receiptvault;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Receipt.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
        public abstract ReceiptDao receiptDao();
        private static volatile AppDatabase INSTANCE;

        public static AppDatabase get(Context context){
            if(INSTANCE == null){
                synchronized (AppDatabase.class){
                    if(INSTANCE == null){
                        INSTANCE = Room.databaseBuilder(
                                context.getApplicationContext(),
                                AppDatabase.class,
                                "receipt_vault.db"
                        ).build();
                    }
                }
            }
            return INSTANCE;
        }
}
