package io.github.panos994.receiptvault;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import io.github.panos994.receiptvault.adapter.ReceiptAdapter;
import io.github.panos994.receiptvault.viewmodel.ReceiptViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.time.LocalDate;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    private final ExecutorService io = Executors.newSingleThreadExecutor();

    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    ReceiptVaultApp.checkRemindersNow(this);
                }
            });

    private final ActivityResultLauncher<String> exportLauncher =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("application/zip"),
                    uri -> { if (uri != null) runExport(uri); });

    private final ActivityResultLauncher<String[]> importLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(),
                    uri -> { if (uri != null) runImport(uri); });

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

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_export) {
                exportLauncher.launch("ReceiptVault-backup-" + LocalDate.now() + ".zip");
                return true;
            } else if (item.getItemId() == R.id.action_import) {
                // Some file pickers report ZIPs with a generic type, so accept both
                importLauncher.launch(new String[]{"application/zip", "application/octet-stream"});
                return true;
            }
            return false;
        });

        RecyclerView recycler = findViewById(R.id.recyclerReceipts);
        ReceiptAdapter adapter = new ReceiptAdapter(receipt -> {
            Intent intent = new Intent(this, ReceiptDetailActivity.class);
            intent.putExtra(ReceiptDetailActivity.EXTRA_ID, receipt.id);
            startActivity(intent);
        });
        recycler.setAdapter(adapter);

        ReceiptViewModel viewModel = new ViewModelProvider(this).get(ReceiptViewModel.class);
        viewModel.getReceipts().observe(this, adapter::submitList);

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v ->
                startActivity(new Intent(this, AddReceiptActivity.class)));

        if (savedInstanceState == null
                && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private void runExport(Uri uri) {
        io.execute(() -> {
            String message;
            try {
                int count = BackupArchive.export(getApplicationContext(), uri);
                message = getResources().getQuantityString(R.plurals.export_done, count, count);
            } catch (Exception e) {
                Log.w(TAG, "Export failed", e);
                message = getString(R.string.export_failed);
            }
            showToast(message);
        });
    }

    private void runImport(Uri uri) {
        io.execute(() -> {
            String message;
            try {
                BackupArchive.ImportResult result =
                        BackupArchive.importFrom(getApplicationContext(), uri);
                message = getString(R.string.import_summary,
                        getResources().getQuantityString(
                                R.plurals.import_done, result.imported, result.imported),
                        getResources().getQuantityString(
                                R.plurals.import_skipped, result.skipped, result.skipped));
                ReceiptVaultApp.checkRemindersNow(getApplicationContext());
            } catch (Exception e) {
                Log.w(TAG, "Import failed", e);
                message = getString(R.string.import_failed);
            }
            showToast(message);
        });
    }

    private void showToast(String message) {
        runOnUiThread(() ->
                Toast.makeText(getApplicationContext(), message, Toast.LENGTH_LONG).show());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Let a running export/import finish, but accept no new work
        io.shutdown();
    }
}
