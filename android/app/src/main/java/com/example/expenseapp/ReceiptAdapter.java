package com.example.expenseapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReceiptAdapter extends RecyclerView.Adapter<ReceiptAdapter.ReceiptViewHolder> {

    private List<Receipt> receiptList;
    private OnReceiptActionListener listener;

    public interface OnReceiptActionListener {
        void onEditReceipt(int position, Receipt receipt);
        void onDeleteReceipt(int position, Receipt receipt);
    }

    public ReceiptAdapter(List<Receipt> receiptList, OnReceiptActionListener listener) {
        this.receiptList = receiptList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ReceiptViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_receipt, parent, false);
        return new ReceiptViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReceiptViewHolder holder, int position) {
        Receipt receipt = receiptList.get(position);
        holder.bind(receipt, position, listener);
    }

    @Override
    public int getItemCount() {
        return receiptList.size();
    }

    static class ReceiptViewHolder extends RecyclerView.ViewHolder {
        private ImageView ivReceiptPhoto;
        private TextView tvTimestamp;
        private TextView tvAmount;
        private ImageButton btnEdit;
        private ImageButton btnDelete;

        public ReceiptViewHolder(@NonNull View itemView) {
            super(itemView);
            ivReceiptPhoto = itemView.findViewById(R.id.ivReceiptPhoto);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }

        public void bind(Receipt receipt, int position, OnReceiptActionListener listener) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.UK);
            tvTimestamp.setText(sdf.format(new Date(receipt.getTimestamp())));
            tvAmount.setText(String.format(Locale.UK, "£%.2f", receipt.getAmount()));

            Glide.with(itemView.getContext())
                    .load(receipt.getPhotoPath())
                    .centerCrop()
                    .into(ivReceiptPhoto);

            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditReceipt(position, receipt);
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteReceipt(position, receipt);
                }
            });
        }
    }
}