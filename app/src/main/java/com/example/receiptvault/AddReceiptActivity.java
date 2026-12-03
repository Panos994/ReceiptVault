package com.example.receiptvault;

import android.content.ActivityNotFoundException;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.receiptvault.viewmodel.ReceiptViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.datepicker.MaterialPickerOnPositiveButtonClickListener;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DateFormat;
import java.util.Date;

public class AddReceiptActivity extends AppCompatActivity {

    private static final String[] CATEGORIES =
            {"Electronics", "Home", "Clothing", "Food", "Other"};

    private long purchaseDate = System.currentTimeMillis();

    private TextInputLayout layoutStore, layoutAmount, layoutCategory;
    private TextInputEditText etStore, etAmount, etDate, etWarranty;
    private AutoCompleteTextView actCategory;
    private ReceiptViewModel viewModel;
    private static final String KEY_DATE = "purchaseDate";

    private static final String KEY_PHOTO = "photoName";
    private static final String KEY_PENDING = "pendingPhoto";

    private String photoName;      // επιβεβαιωμένη φωτογραφία (όνομα αρχείου)
    private String pendingPhoto;   // φωτογραφία που βγαίνει αυτή τη στιγμή
    private boolean saved = false;

    private ImageView imgReceipt;
    private MaterialButton btnPhoto;
    private ActivityResultLauncher<Uri> takePicture;

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(KEY_DATE, purchaseDate);
        outState.putString(KEY_PHOTO, photoName);
        outState.putString(KEY_PENDING, pendingPhoto);
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_add_receipt);
        Fragment existing = getSupportFragmentManager().findFragmentByTag("datePicker");
        if (existing instanceof MaterialDatePicker) {
            @SuppressWarnings("unchecked")
            MaterialDatePicker<Long> p = (MaterialDatePicker<Long>) existing;
            p.addOnPositiveButtonClickListener(dateListener);
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.addRoot), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        viewModel = new ViewModelProvider(this).get(ReceiptViewModel.class);

        layoutStore = findViewById(R.id.layoutStore);
        layoutAmount = findViewById(R.id.layoutAmount);
        layoutCategory = findViewById(R.id.layoutCategory);
        etStore = findViewById(R.id.etStore);
        etAmount = findViewById(R.id.etAmount);
        etDate = findViewById(R.id.etDate);
        etWarranty = findViewById(R.id.etWarranty);
        actCategory = findViewById(R.id.actCategory);

        actCategory.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, CATEGORIES));
        if (savedInstanceState != null) {
            purchaseDate = savedInstanceState.getLong(KEY_DATE, purchaseDate);
            photoName = savedInstanceState.getString(KEY_PHOTO);
            pendingPhoto = savedInstanceState.getString(KEY_PENDING);
        }
        showDate();
        etDate.setOnClickListener(v -> openDatePicker());

        MaterialButton btnSave = findViewById(R.id.btnSave);
        btnSave.setOnClickListener(v -> save());

        imgReceipt = findViewById(R.id.imgReceipt);
        btnPhoto = findViewById(R.id.btnPhoto);

        takePicture = registerForActivityResult(
                new ActivityResultContracts.TakePicture(), this::onPhotoResult);
        btnPhoto.setOnClickListener(v -> launchCamera());
        showPhoto();
    }

    private void showDate() {
        etDate.setText(DateFormat.getDateInstance().format(new Date(purchaseDate)));
    }

    private void openDatePicker() {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Purchase date")
                .setSelection(purchaseDate)
                .build();
//        picker.addOnPositiveButtonClickListener(selection -> {
//            purchaseDate = selection;
//            showDate();
//        });
        picker.addOnPositiveButtonClickListener(dateListener);
        picker.show(getSupportFragmentManager(), "datePicker");
    }

    private void save() {
        layoutStore.setError(null);
        layoutAmount.setError(null);
        layoutCategory.setError(null);

        String store = textOf(etStore);
        String category = actCategory.getText().toString().trim();
        boolean valid = true;

        if (store.isEmpty()) {
            layoutStore.setError("Enter the store name");
            valid = false;
        }

        long amountCents = parseCents(textOf(etAmount));
        if (amountCents <= 0) {
            layoutAmount.setError("Enter a valid amount");
            valid = false;
        }

        if (category.isEmpty()) {
            layoutCategory.setError("Choose a category");
            valid = false;
        }

        if (!valid) return;

        int warranty = 0;
        try {
            warranty = Integer.parseInt(textOf(etWarranty));
        } catch (NumberFormatException ignored) {
            // empty or invalid field means no warranty
        }

        Receipt r = new Receipt();
        r.storeName = store;
        r.amountCents = amountCents;
        r.category = category;
        r.purchaseDate = purchaseDate;
        r.warrantyMonths = Math.max(0, warranty);

        r.imagePath = photoName;
        saved = true;
        viewModel.insert(r);
        finish();
    }

    private static String textOf(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    private static long parseCents(String input) {
        try {
            return new BigDecimal(input.replace(',', '.'))
                    .movePointRight(2)
                    .setScale(0, RoundingMode.HALF_UP)
                    .longValueExact();
        } catch (NumberFormatException | ArithmeticException e) {
            return -1;
        }
    }
    private final MaterialPickerOnPositiveButtonClickListener<Long> dateListener = selection -> {
        purchaseDate = selection;
        showDate();
    };


    private void launchCamera() {
        pendingPhoto = "receipt_" + System.currentTimeMillis() + ".jpg";
        File file = ReceiptImages.file(this, pendingPhoto);
        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
        try {
            takePicture.launch(uri);
        } catch (ActivityNotFoundException e) {
            pendingPhoto = null;
            Toast.makeText(this, "No camera app found", Toast.LENGTH_LONG).show();
        }
    }

    private void onPhotoResult(boolean success) {
        if (success && pendingPhoto != null) {
            ReceiptImages.delete(this, photoName);   // αντικατάσταση παλιάς φωτογραφίας
            photoName = pendingPhoto;
        } else {
            ReceiptImages.delete(this, pendingPhoto); // ακύρωση: καθάρισε το κενό αρχείο
        }
        pendingPhoto = null;
        showPhoto();
    }

    private void showPhoto() {
        if (photoName == null) {
            imgReceipt.setVisibility(View.GONE);
            btnPhoto.setText(R.string.take_photo);
            return;
        }
        imgReceipt.setVisibility(View.VISIBLE);
        btnPhoto.setText(R.string.retake_photo);
        Glide.with(this)
                .load(ReceiptImages.file(this, photoName))
                .centerCrop()
                .into(imgReceipt);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isFinishing() && !saved) {
            ReceiptImages.delete(this, photoName);
            ReceiptImages.delete(this, pendingPhoto);
        }
    }
}