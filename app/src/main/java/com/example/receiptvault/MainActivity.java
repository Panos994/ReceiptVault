package com.example.receiptvault;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.example.receiptvault.Adapter.ReceiptAdapter;
import com.example.receiptvault.ViewModel.ReceiptViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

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

        RecyclerView recycler = findViewById(R.id.recyclerReceipts);
        ReceiptAdapter adapter = new ReceiptAdapter();
        recycler.setAdapter(adapter);

        ReceiptViewModel viewModel = new ViewModelProvider(this).get(ReceiptViewModel.class);
        viewModel.getReceipts().observe(this, adapter::submitList);

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> {
            Receipt r = new Receipt();
            r.storeName = "Test Store";
            r.amountCents = 500 + new java.util.Random().nextInt(20000);
            r.category = "Electronics";
            r.purchaseDate = System.currentTimeMillis();
            r.warrantyMonths = 24;
            viewModel.insert(r);
        });
    }
}