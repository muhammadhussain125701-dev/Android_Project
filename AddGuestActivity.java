package com.example.guestouse;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddGuestActivity extends AppCompatActivity {

    private EditText etGuestName, etGuestCnic, etGuestPhone, etGuestEmail;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_guest);

        dbHelper = new DatabaseHelper(this);

        etGuestName = findViewById(R.id.etGuestName);
        etGuestCnic = findViewById(R.id.etGuestCnic);
        etGuestPhone = findViewById(R.id.etGuestPhone);
        etGuestEmail = findViewById(R.id.etGuestEmail);

        Button btnSaveGuest = findViewById(R.id.btnSaveGuest);
        btnSaveGuest.setOnClickListener(v -> {
            String name = etGuestName.getText().toString().trim();
            String cnic = etGuestCnic.getText().toString().trim();
            String phone = etGuestPhone.getText().toString().trim();
            String email = etGuestEmail.getText().toString().trim();

            if (name.isEmpty() || cnic.isEmpty() || phone.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = dbHelper.addGuest(name, cnic, phone, email);
            if (success) {
                Toast.makeText(this, "Guest Saved Successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to save guest", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
