package io.github.panos994.receiptvault;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ShareCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import io.github.panos994.receiptvault.viewmodel.ReceiptViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.time.LocalDate;
import java.util.Locale;

public class ReceiptDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "receipt_id";

    private ReceiptViewModel viewModel;
    private Receipt current;
    private AlertDialog dialog;

    private ImageView imgDetail;
    private TextView txtStore, txtAmount, txtCategory, txtDate, txtWarranty;
    private MaterialButton btnShare, btnDelete;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_receipt_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detailRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        long id = getIntent().getLongExtra(EXTRA_ID, -1);
        if (id == -1) {
            finish();
            return;
        }

        imgDetail = findViewById(R.id.imgDetail);
        txtStore = findViewById(R.id.txtStore);
        txtAmount = findViewById(R.id.txtAmount);
        txtCategory = findViewById(R.id.txtCategory);
        txtDate = findViewById(R.id.txtDate);
        txtWarranty = findViewById(R.id.txtWarranty);
        btnShare = findViewById(R.id.btnShare);
        btnDelete = findViewById(R.id.btnDelete);

        viewModel = new ViewModelProvider(this).get(ReceiptViewModel.class);
        viewModel.getReceipt(id).observe(this, this::bind);

        imgDetail.setOnClickListener(v -> openPhoto());
        btnShare.setOnClickListener(v -> sharePhoto());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void bind(Receipt r) {
        if (r == null) {      // η απόδειξη διαγράφηκε
            finish();
            return;
        }
        current = r;

        txtStore.setText(r.storeName);
        txtAmount.setText(String.format(Locale.getDefault(), "%.2f €", r.amountCents / 100.0));
        txtCategory.setText(Categories.label(this, r.category));
        txtDate.setText(getString(R.string.purchased_on, WarrantyUtils.formatDate(r.purchaseDate)));

        LocalDate expiry = WarrantyUtils.expiryDay(r);
        if (expiry == null) {
            txtWarranty.setText(R.string.no_warranty);
        } else {
            long days = WarrantyUtils.daysLeft(expiry);
            String until = WarrantyUtils.formatDay(expiry);
            if (days < 0) {
                txtWarranty.setText(getString(R.string.warranty_expired, until));
            } else {
                txtWarranty.setText(getString(R.string.warranty_until, until,
                        getResources().getQuantityString(R.plurals.days_left, (int) days, days)));
            }
        }

        if (r.imagePath != null) {
            imgDetail.setVisibility(View.VISIBLE);
            btnShare.setEnabled(true);
            Glide.with(this).load(ReceiptImages.file(this, r.imagePath)).into(imgDetail);
        } else {
            imgDetail.setVisibility(View.GONE);
            btnShare.setEnabled(false);
        }
    }

    private Uri photoUri() {
        if (current == null || current.imagePath == null) return null;
        return FileProvider.getUriForFile(this, getPackageName() + ".fileprovider",
                ReceiptImages.file(this, current.imagePath));
    }

    private void openPhoto() {
        Uri uri = photoUri();
        if (uri == null) return;
        Intent view = new Intent(Intent.ACTION_VIEW);
        view.setDataAndType(uri, "image/jpeg");
        view.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(view);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.no_viewer, Toast.LENGTH_LONG).show();
        }
    }

    private void sharePhoto() {
        Uri uri = photoUri();
        if (uri == null) return;
        String text = current.storeName + " · "
                + String.format(Locale.getDefault(), "%.2f €", current.amountCents / 100.0)
                + " · " + WarrantyUtils.formatDate(current.purchaseDate);
        new ShareCompat.IntentBuilder(this)
                .setType("image/jpeg")
                .setStream(uri)
                .setText(text)
                .setChooserTitle(R.string.share_receipt)
                .startChooser();
    }

    private void confirmDelete() {
        if (current == null) return;
        dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_receipt_title)
                .setMessage(R.string.delete_receipt_message)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, which) -> viewModel.delete(current))
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dialog != null) {
            dialog.dismiss();
        }
    }
}