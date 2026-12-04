package com.example.receiptvault;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.lifecycle.LiveData;

import java.util.List;

@Dao
public interface ReceiptDao {

    @Insert
    long insert(Receipt receipt);

    @Update
    void update(Receipt receipt);

    @Delete
    void delete(Receipt receipt);

    @Query("SELECT * FROM receipts ORDER BY purchaseDate DESC")
    List<Receipt> getAll();

    @Query("SELECT category, SUM(amountCents) AS total FROM receipts GROUP BY category")
    List<CategoryTotal> totalsByCategory();

    @Query("SELECT * FROM receipts ORDER BY purchaseDate DESC")
    LiveData<List<Receipt>> observeAll();
    @Query("SELECT * FROM receipts WHERE id = :id")
    LiveData<Receipt> observeById(long id);
}
