package com.example.receiptvault;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        //test
        new Thread(() -> {
            Receipt r = new Receipt();
            r.storeName = "Test Store";
            r.amountCents = 1999;
            r.category = "Electronics";
            r.purchaseDate = System.currentTimeMillis();
            r.warrantyMonths = 24;

            ReceiptDao dao = AppDatabase.get(this).receiptDao();
            dao.insert(r);

            int count = dao.getAll().size();
            android.util.Log.d("ReceiptVault", "Receipts in DB: " + count);
        }).start();
    }
}