package com.example.guestouse;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class GuestListActivity extends AppCompatActivity {

    private LinearLayout guestContainer;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guest_list);

        guestContainer = findViewById(R.id.guestContainer);
        dbHelper = new DatabaseHelper(this);

        FloatingActionButton fabAddGuest = findViewById(R.id.fabAddGuest);
        fabAddGuest.setOnClickListener(v -> {
            startActivity(new Intent(this, AddGuestActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadGuests();
    }

    private void loadGuests() {
        guestContainer.removeAllViews();
        Cursor cursor = dbHelper.getAllGuests();

        if (cursor != null) {
            LayoutInflater inflater = LayoutInflater.from(this);
            while (cursor.moveToNext()) {
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String cnic = cursor.getString(cursor.getColumnIndexOrThrow("cnic"));
                String phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"));
                String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));

                View itemView = inflater.inflate(R.layout.item_guest, guestContainer, false);
                TextView tvName = itemView.findViewById(R.id.tvName);
                TextView tvDetails = itemView.findViewById(R.id.tvDetails);

                tvName.setText(name);
                tvDetails.setText(email + " | " + phone + " | CNIC: " + cnic);

                guestContainer.addView(itemView);
            }
            cursor.close();
        }
    }
}
