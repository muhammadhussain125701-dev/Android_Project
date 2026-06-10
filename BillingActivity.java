package com.example.guestouse;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;

public class BillingActivity extends AppCompatActivity {

    private LinearLayout billingContainer;
    private DatabaseHelper dbHelper;
    private boolean isGuestMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_billing);

        billingContainer = findViewById(R.id.billingContainer);
        dbHelper = new DatabaseHelper(this);

        isGuestMode = getIntent().getBooleanExtra("isGuestMode", false);
        if (isGuestMode) {
            com.google.android.material.appbar.MaterialToolbar toolbar = findViewById(R.id.toolbar);
            if (toolbar != null) {
                toolbar.setTitle("Money Transfer System");
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadInvoices();
    }

    private void loadInvoices() {
        billingContainer.removeAllViews();
        Cursor cursor = dbHelper.getAllInvoices();

        if (cursor != null) {
            LayoutInflater inflater = LayoutInflater.from(this);
            while (cursor.moveToNext()) {
                int invoiceId = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                double total = cursor.getDouble(cursor.getColumnIndexOrThrow("total_amount"));
                String status = cursor.getString(cursor.getColumnIndexOrThrow("status"));
                String guestName = cursor.getString(cursor.getColumnIndexOrThrow("guest_name"));

                View itemView = inflater.inflate(R.layout.item_billing, billingContainer, false);
                TextView tvInvoiceNum = itemView.findViewById(R.id.tvInvoiceNum);
                TextView tvInvoiceGuest = itemView.findViewById(R.id.tvInvoiceGuest);
                TextView tvInvoiceTotal = itemView.findViewById(R.id.tvInvoiceTotal);
                Chip chipInvoiceStatus = itemView.findViewById(R.id.chipInvoiceStatus);
                Button btnProcessPayment = itemView.findViewById(R.id.btnProcessPayment);

                tvInvoiceNum.setText("Invoice #INV-" + (1000 + invoiceId));
                tvInvoiceGuest.setText("Guest: " + guestName);
                tvInvoiceTotal.setText("Total: $" + String.format("%.2f", total));
                chipInvoiceStatus.setText(status);

                if ("Paid".equalsIgnoreCase(status)) {
                    chipInvoiceStatus.setChipBackgroundColorResource(R.color.status_available);
                    btnProcessPayment.setVisibility(View.GONE);
                } else {
                    chipInvoiceStatus.setChipBackgroundColorResource(R.color.status_occupied);
                    btnProcessPayment.setVisibility(View.VISIBLE);
                    if (isGuestMode) {
                        btnProcessPayment.setText("Transfer Money");
                    }
                    btnProcessPayment.setOnClickListener(v -> {
                        dbHelper.markInvoicePaid(invoiceId);
                        String msg = isGuestMode ? "Money Transferred successfully for Invoice #INV-" + (1000 + invoiceId)
                                                 : "Payment Processed for Invoice #INV-" + (1000 + invoiceId);
                        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                        loadInvoices();
                    });
                }

                billingContainer.addView(itemView);
            }
            cursor.close();
        }
    }
}
