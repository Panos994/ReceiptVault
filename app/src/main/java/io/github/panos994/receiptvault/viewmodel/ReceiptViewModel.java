package io.github.panos994.receiptvault.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import io.github.panos994.receiptvault.AppDatabase;
import io.github.panos994.receiptvault.Receipt;
import io.github.panos994.receiptvault.ReceiptDao;
import io.github.panos994.receiptvault.ReceiptImages;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ReceiptViewModel extends AndroidViewModel {

    private final ReceiptDao dao;
    private final LiveData<List<Receipt>> receipts;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public ReceiptViewModel(@NonNull Application application) {
        super(application);
        dao = AppDatabase.get(application).receiptDao();
        receipts = dao.observeAll();
    }

    public LiveData<List<Receipt>> getReceipts() {
        return receipts;
    }

    public void insert(Receipt receipt) {
        executor.execute(() -> dao.insert(receipt));
    }

    @Override
    protected void onCleared() {
        executor.shutdown();
    }

    public LiveData<Receipt> getReceipt(long id) {
        return dao.observeById(id);
    }

    public void delete(Receipt receipt) {
        Application app = getApplication();
        executor.execute(() -> {
            dao.delete(receipt);
            ReceiptImages.delete(app, receipt.imagePath);
        });
    }
}
