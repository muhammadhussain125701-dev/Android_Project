package com.example.guestouse;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class CreateBookingActivity extends AppCompatActivity {

    private AutoCompleteTextView actvSelectGuest, actvSelectRoom;
    private EditText etCheckInDate, etCheckOutDate;
    private DatabaseHelper dbHelper;

    private ArrayList<Integer> guestIds = new ArrayList<>();
    private ArrayList<String> guestNames = new ArrayList<>();

    private ArrayList<Integer> roomIds = new ArrayList<>();
    private ArrayList<String> roomLabels = new ArrayList<>();
    private ArrayList<Double> roomPrices = new ArrayList<>();

    private int selectedGuestId = -1;
    private int selectedRoomId = -1;
    private double selectedRoomPrice = 0.0;
    private boolean isGuestMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_booking);

        dbHelper = new DatabaseHelper(this);

        actvSelectGuest = findViewById(R.id.actvSelectGuest);
        actvSelectRoom = findViewById(R.id.actvSelectRoom);
        etCheckInDate = findViewById(R.id.etCheckInDate);
        etCheckOutDate = findViewById(R.id.etCheckOutDate);

        setupGuestsDropdown();
        setupRoomsDropdown();

        isGuestMode = getIntent().getBooleanExtra("isGuestMode", false);
        if (isGuestMode) {
            String loggedInEmail = getSharedPreferences("UserSession", MODE_PRIVATE).getString("email", "");
            if (!loggedInEmail.isEmpty()) {
                Cursor cursor = dbHelper.getGuestByEmail(loggedInEmail);
                if (cursor != null) {
                    if (cursor.moveToFirst()) {
                        selectedGuestId = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                        String guestName = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                        actvSelectGuest.setText(guestName, false);
                        actvSelectGuest.setEnabled(false);
                    }
                    cursor.close();
                }
            }

            String preRoom = getIntent().getStringExtra("preselectedRoomNumber");
            if (preRoom != null && !preRoom.isEmpty()) {
                // Find matching room in roomLabels
                for (int i = 0; i < roomLabels.size(); i++) {
                    String label = roomLabels.get(i);
                    if (label.contains("Room " + preRoom + " ")) {
                        actvSelectRoom.setText(label, false);
                        selectedRoomId = roomIds.get(i);
                        selectedRoomPrice = roomPrices.get(i);
                        break;
                    }
                }
            }
        }

        etCheckInDate.setOnClickListener(v -> showDatePickerDialog(etCheckInDate));
        etCheckOutDate.setOnClickListener(v -> showDatePickerDialog(etCheckOutDate));

        Button btnSaveBooking = findViewById(R.id.btnSaveBooking);
        btnSaveBooking.setOnClickListener(v -> {
            String guestText = actvSelectGuest.getText().toString().trim();
            String roomText = actvSelectRoom.getText().toString().trim();
            String checkIn = etCheckInDate.getText().toString().trim();
            String checkOut = etCheckOutDate.getText().toString().trim();

            if (guestText.isEmpty() || roomText.isEmpty() || checkIn.isEmpty() || checkOut.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!isGuestMode) {
                int guestIdx = guestNames.indexOf(guestText);
                if (guestIdx == -1) {
                    Toast.makeText(this, "Please select a valid guest", Toast.LENGTH_SHORT).show();
                    return;
                }
                selectedGuestId = guestIds.get(guestIdx);
            }

            int roomIdx = roomLabels.indexOf(roomText);
            if (roomIdx == -1) {
                Toast.makeText(this, "Please select a valid room", Toast.LENGTH_SHORT).show();
                return;
            }
            selectedRoomId = roomIds.get(roomIdx);
            selectedRoomPrice = roomPrices.get(roomIdx);

            long nights = calculateNights(checkIn, checkOut);
            if (nights <= 0) {
                Toast.makeText(this, "Check-out date must be after Check-in date", Toast.LENGTH_SHORT).show();
                return;
            }

            long bookingId = dbHelper.createBooking(selectedGuestId, selectedRoomId, checkIn, checkOut);
            if (bookingId != -1) {
                double totalBill = nights * selectedRoomPrice;
                dbHelper.createInvoice(bookingId, totalBill);
                dbHelper.updateRoomStatus(selectedRoomId, "Occupied");
                Toast.makeText(this, "Booking Confirmed. Invoice Total: $" + totalBill, Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to create booking", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupGuestsDropdown() {
        Cursor cursor = dbHelper.getAllGuests();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                guestIds.add(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                guestNames.add(cursor.getString(cursor.getColumnIndexOrThrow("name")));
            }
            cursor.close();
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, guestNames);
        actvSelectGuest.setAdapter(adapter);
    }

    private void setupRoomsDropdown() {
        Cursor cursor = dbHelper.getAvailableRooms();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                roomIds.add(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow("price"));
                String num = cursor.getString(cursor.getColumnIndexOrThrow("room_number"));
                String type = cursor.getString(cursor.getColumnIndexOrThrow("room_type"));
                roomPrices.add(price);
                roomLabels.add("Room " + num + " - " + type + " ($" + price + "/night)");
            }
            cursor.close();
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, roomLabels);
        actvSelectRoom.setAdapter(adapter);
    }

    private void showDatePickerDialog(EditText editText) {
        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);

        android.app.DatePickerDialog datePickerDialog = new android.app.DatePickerDialog(
                this,
                (view, year1, monthOfYear, dayOfMonth) -> {
                    String dateString = String.format(Locale.US, "%d-%02d-%02d", year1, monthOfYear + 1, dayOfMonth);
                    editText.setText(dateString);
                },
                year, month, day
        );
        datePickerDialog.show();
    }

    private long calculateNights(String checkInStr, String checkOutStr) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        try {
            Date checkIn = sdf.parse(checkInStr);
            Date checkOut = sdf.parse(checkOutStr);
            if (checkIn != null && checkOut != null) {
                long diff = checkOut.getTime() - checkIn.getTime();
                return diff / (24 * 60 * 60 * 1000);
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
