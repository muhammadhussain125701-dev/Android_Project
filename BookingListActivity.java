package com.example.guestouse;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class BookingListActivity extends AppCompatActivity {

    private LinearLayout bookingContainer;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_list);

        bookingContainer = findViewById(R.id.bookingContainer);
        dbHelper = new DatabaseHelper(this);

        FloatingActionButton fabCreateBooking = findViewById(R.id.fabCreateBooking);
        fabCreateBooking.setOnClickListener(v -> {
            startActivity(new Intent(this, CreateBookingActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookings();
    }

    private void loadBookings() {
        bookingContainer.removeAllViews();
        Cursor cursor = dbHelper.getAllBookings();

        if (cursor != null) {
            LayoutInflater inflater = LayoutInflater.from(this);
            while (cursor.moveToNext()) {
                String guestName = cursor.getString(cursor.getColumnIndexOrThrow("guest_name"));
                String roomNum = cursor.getString(cursor.getColumnIndexOrThrow("room_number"));
                String checkIn = cursor.getString(cursor.getColumnIndexOrThrow("check_in"));
                String checkOut = cursor.getString(cursor.getColumnIndexOrThrow("check_out"));
                String status = cursor.getString(cursor.getColumnIndexOrThrow("status"));

                View itemView = inflater.inflate(R.layout.item_booking, bookingContainer, false);
                TextView tvGuestRoom = itemView.findViewById(R.id.tvGuestRoom);
                TextView tvBookingDates = itemView.findViewById(R.id.tvBookingDates);
                Chip chipBookingStatus = itemView.findViewById(R.id.chipBookingStatus);

                tvGuestRoom.setText(guestName + " - Room " + roomNum);
                tvBookingDates.setText("Check-in: " + checkIn + " | Check-out: " + checkOut);
                chipBookingStatus.setText(status);

                if ("Confirmed".equalsIgnoreCase(status)) {
                    chipBookingStatus.setChipBackgroundColorResource(R.color.status_available);
                } else if ("Checked In".equalsIgnoreCase(status)) {
                    chipBookingStatus.setChipBackgroundColorResource(R.color.status_maintenance);
                } else {
                    chipBookingStatus.setChipBackgroundColorResource(R.color.textSecondary);
                }

                bookingContainer.addView(itemView);
            }
            cursor.close();
        }
    }
}
