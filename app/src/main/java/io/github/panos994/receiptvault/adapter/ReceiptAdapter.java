package io.github.panos994.receiptvault.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import io.github.panos994.receiptvault.Categories;
import io.github.panos994.receiptvault.R;
import io.github.panos994.receiptvault.Receipt;
import io.github.panos994.receiptvault.ReceiptImages;
import io.github.panos994.receiptvault.WarrantyUtils;

import java.text.DateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

public class ReceiptAdapter extends ListAdapter<Receipt, ReceiptAdapter.ReceiptViewHolder> {
    private final OnReceiptClick listener;
    private static final DiffUtil.ItemCallback<Receipt> DIFF = new DiffUtil.ItemCallback<Receipt>() {
        @Override
        public boolean areItemsTheSame(@NonNull Receipt a, @NonNull Receipt b) {
            return a.id == b.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull Receipt a, @NonNull Receipt b) {
            return Objects.equals(a.storeName, b.storeName)
                    && a.amountCents == b.amountCents
                    && Objects.equals(a.category, b.category)
                    && a.purchaseDate == b.purchaseDate
                    && Objects.equals(a.imagePath, b.imagePath);
        }
    };

    public ReceiptAdapter(OnReceiptClick listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ReceiptViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_receipt, parent, false);
        return new ReceiptViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReceiptViewHolder holder, int position) {
        Receipt receipt = getItem(position);
        holder.bind(receipt);
        holder.itemView.setOnClickListener(v -> listener.onClick(receipt));
    }

    static class ReceiptViewHolder extends RecyclerView.ViewHolder {
        private final TextView txtStore;
        private final TextView txtMeta;
        private final TextView txtAmount;

        private final ImageView imgThumb;

        ReceiptViewHolder(@NonNull View itemView) {
            super(itemView);
            txtStore = itemView.findViewById(R.id.txtStore);
            txtMeta = itemView.findViewById(R.id.txtMeta);
            txtAmount = itemView.findViewById(R.id.txtAmount);
            imgThumb = itemView.findViewById(R.id.imgThumb);
        }

        void bind(Receipt r) {
            txtStore.setText(r.storeName);
            txtMeta.setText(Categories.label(txtMeta.getContext(), r.category) + " · " + WarrantyUtils.formatDate(r.purchaseDate));
            txtAmount.setText(String.format(Locale.getDefault(), "%.2f €", r.amountCents / 100.0));
            if (r.imagePath != null) {
                Glide.with(imgThumb)
                        .load(ReceiptImages.file(imgThumb.getContext(), r.imagePath))
                        .centerCrop()
                        .into(imgThumb);
            } else {
                Glide.with(imgThumb).clear(imgThumb);
                imgThumb.setImageResource(android.R.drawable.ic_menu_camera);
            }

        }
    }





}