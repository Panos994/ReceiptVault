package com.example.receiptvault;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.receiptvault.viewmodel.ReceiptViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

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

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(KEY_DATE, purchaseDate);
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_add_receipt);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.addRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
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
        }
        showDate();
        etDate.setOnClickListener(v -> openDatePicker());

        MaterialButton btnSave = findViewById(R.id.btnSave);
        btnSave.setOnClickListener(v -> save());
    }

    private void showDate() {
        etDate.setText(DateFormat.getDateInstance().format(new Date(purchaseDate)));
    }

    private void openDatePicker() {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Purchase date")
                .setSelection(purchaseDate)
                .build();
        picker.addOnPositiveButtonClickListener(selection -> {
            purchaseDate = selection;
            showDate();
        });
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
}