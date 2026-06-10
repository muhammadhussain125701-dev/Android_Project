package com.example.guestouse;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddRoomActivity extends AppCompatActivity {

    private EditText etRoomNumber, etRoomPrice;
    private AutoCompleteTextView etRoomType;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_room);

        dbHelper = new DatabaseHelper(this);

        etRoomNumber = findViewById(R.id.etRoomNumber);
        etRoomType = findViewById(R.id.etRoomType);
        etRoomPrice = findViewById(R.id.etRoomPrice);

        // Populate Room Types dropdown
        String[] roomTypes = new String[]{"Standard", "Deluxe", "Suite"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, roomTypes);
        etRoomType.setAdapter(adapter);

        Button btnSaveRoom = findViewById(R.id.btnSaveRoom);
        btnSaveRoom.setOnClickListener(v -> {
            String roomNum = etRoomNumber.getText().toString().trim();
            String roomType = etRoomType.getText().toString().trim();
            String priceStr = etRoomPrice.getText().toString().trim();

            if (roomNum.isEmpty() || roomType.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            double price;
            try {
                price = Double.parseDouble(priceStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid price format", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = dbHelper.addRoom(roomNum, roomType, price);
            if (success) {
                Toast.makeText(this, "Room Added Successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Room number already exists or failed to save", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
