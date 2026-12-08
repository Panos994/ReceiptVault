package io.github.panos994.receiptvault;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "receipts")
public class Receipt {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String storeName;
    public long amountCents;
    public String category;

    public long purchaseDate;
    public int warrantyMonths;
    public String imagePath;
    public String notes;

    @ColumnInfo(defaultValue = "0")
    public boolean reminderSent;

}
