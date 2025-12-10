package com.example.expenseapp;

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvReceipts;
    private ReceiptAdapter adapter;
    private List<Receipt> receiptList;
    private TextView tvTotalAmount;
    private String currentPhotoPath;
    private int editingPosition = -1; // -1 means not editing, >= 0 means editing that position

    private final ActivityResultLauncher<Intent> takePictureLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    showAmountDialog();
                } else {
                    // Delete the file if cancelled
                    if (currentPhotoPath != null) {
                        new File(currentPhotoPath).delete();
                        currentPhotoPath = null;
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        rvReceipts = findViewById(R.id.rvReceipts);
        FloatingActionButton fabAddReceipt = findViewById(R.id.fabAddReceipt);

        receiptList = loadReceipts();
        adapter = new ReceiptAdapter(receiptList, new ReceiptAdapter.OnReceiptActionListener() {
            @Override
            public void onEditReceipt(int position, Receipt receipt) {
                editReceipt(position, receipt);
            }

            @Override
            public void onDeleteReceipt(int position, Receipt receipt) {
                deleteReceipt(position, receipt);
            }
        });
        rvReceipts.setLayoutManager(new LinearLayoutManager(this));
        rvReceipts.setAdapter(adapter);

        updateTotal();

        fabAddReceipt.setOnClickListener(v -> dispatchTakePictureIntent());
    }

    private void dispatchTakePictureIntent() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException ex) {
                Toast.makeText(this, "Error creating file", Toast.LENGTH_SHORT).show();
            }
            if (photoFile != null) {
                Uri photoURI = FileProvider.getUriForFile(this,
                        "com.example.expenseapp.fileprovider",
                        photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                takePictureLauncher.launch(takePictureIntent);
            }
        } else {
            Toast.makeText(this, "No camera app found", Toast.LENGTH_SHORT).show();
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(
                imageFileName,  /* prefix */
                ".jpg",         /* suffix */
                storageDir      /* directory */
        );
        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    private void showAmountDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(editingPosition >= 0 ? "Edit Amount (£)" : "Enter Amount (£)");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("0.00");
        
        // If editing, pre-fill with current amount
        if (editingPosition >= 0) {
            input.setText(String.valueOf(receiptList.get(editingPosition).getAmount()));
            input.selectAll();
        }
        
        builder.setView(input);

        builder.setPositiveButton("OK", (dialog, which) -> {
            String amountStr = input.getText().toString();
            if (!amountStr.isEmpty()) {
                double amount = Double.parseDouble(amountStr);
                
                if (editingPosition >= 0) {
                    // Update existing receipt
                    receiptList.get(editingPosition).setAmount(amount);
                    adapter.notifyItemChanged(editingPosition);
                    editingPosition = -1;
                } else {
                    // Add new receipt
                    Receipt receipt = new Receipt(currentPhotoPath, System.currentTimeMillis(), amount);
                    receiptList.add(receipt);
                    adapter.notifyItemInserted(receiptList.size() - 1);
                }
                
                updateTotal();
                saveReceipts();
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> {
            if (currentPhotoPath != null && editingPosition < 0) {
                new File(currentPhotoPath).delete();
            }
            editingPosition = -1;
            dialog.cancel();
        });

        builder.show();
    }

    private void updateTotal() {
        double total = 0;
        for (Receipt receipt : receiptList) {
            total += receipt.getAmount();
        }
        tvTotalAmount.setText(String.format(Locale.UK, "£%.2f", total));
    }

    private void saveReceipts() {
        Gson gson = new Gson();
        String json = gson.toJson(receiptList);
        try (FileWriter writer = new FileWriter(new File(getFilesDir(), "receipts.json"))) {
            writer.write(json);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private List<Receipt> loadReceipts() {
        File file = new File(getFilesDir(), "receipts.json");
        if (!file.exists()) return new ArrayList<>();

        try (FileReader reader = new FileReader(file)) {
            Type listType = new TypeToken<ArrayList<Receipt>>() {
            }.getType();
            List<Receipt> list = new Gson().fromJson(reader, listType);
            if (list == null) return new ArrayList<>();
            return list;
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private void editReceipt(int position, Receipt receipt) {
        editingPosition = position;
        showAmountDialog();
    }

    private void deleteReceipt(int position, Receipt receipt) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Receipt")
                .setMessage("Are you sure you want to delete this receipt?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    // Delete the photo file
                    if (receipt.getPhotoPath() != null) {
                        new File(receipt.getPhotoPath()).delete();
                    }
                    
                    receiptList.remove(position);
                    adapter.notifyItemRemoved(position);
                    updateTotal();
                    saveReceipts();
                    Toast.makeText(this, "Receipt deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}