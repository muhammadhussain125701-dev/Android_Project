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

public class CheckInOutActivity extends AppCompatActivity {

    private LinearLayout containerArrivals, containerDepartures;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_check_in_out);

        containerArrivals = findViewById(R.id.containerArrivals);
        containerDepartures = findViewById(R.id.containerDepartures);
        dbHelper = new DatabaseHelper(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadArrivals();
        loadDepartures();
    }

    private void loadArrivals() {
        containerArrivals.removeAllViews();
        Cursor cursor = dbHelper.getBookingsByStatus("Confirmed");

        if (cursor != null) {
            LayoutInflater inflater = LayoutInflater.from(this);
            while (cursor.moveToNext()) {
                int bookingId = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                int roomId = cursor.getInt(cursor.getColumnIndexOrThrow("room_id"));
                String guestName = cursor.getString(cursor.getColumnIndexOrThrow("guest_name"));
                String roomNum = cursor.getString(cursor.getColumnIndexOrThrow("room_number"));
                String roomType = cursor.getString(cursor.getColumnIndexOrThrow("room_type"));

                View itemView = inflater.inflate(R.layout.item_check_in_out, containerArrivals, false);
                TextView tvGuestName = itemView.findViewById(R.id.tvGuestName);
                TextView tvRoomDetails = itemView.findViewById(R.id.tvRoomDetails);
                Button btnCheckAction = itemView.findViewById(R.id.btnCheckAction);

                tvGuestName.setText(guestName);
                tvRoomDetails.setText("Room " + roomNum + " - " + roomType);
                btnCheckAction.setText("Check In");

                btnCheckAction.setOnClickListener(v -> {
                    dbHelper.updateBookingStatus(bookingId, "Checked In");
                    dbHelper.updateRoomStatus(roomId, "Occupied");
                    Toast.makeText(this, guestName + " Checked In Successfully", Toast.LENGTH_SHORT).show();
                    loadArrivals();
                    loadDepartures();
                });

                containerArrivals.addView(itemView);
            }
            cursor.close();
        }
    }

    private void loadDepartures() {
        containerDepartures.removeAllViews();
        Cursor cursor = dbHelper.getBookingsByStatus("Checked In");

        if (cursor != null) {
            LayoutInflater inflater = LayoutInflater.from(this);
            while (cursor.moveToNext()) {
                int bookingId = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                int roomId = cursor.getInt(cursor.getColumnIndexOrThrow("room_id"));
                String guestName = cursor.getString(cursor.getColumnIndexOrThrow("guest_name"));
                String roomNum = cursor.getString(cursor.getColumnIndexOrThrow("room_number"));
                String roomType = cursor.getString(cursor.getColumnIndexOrThrow("room_type"));

                View itemView = inflater.inflate(R.layout.item_check_in_out, containerDepartures, false);
                TextView tvGuestName = itemView.findViewById(R.id.tvGuestName);
                TextView tvRoomDetails = itemView.findViewById(R.id.tvRoomDetails);
                Button btnCheckAction = itemView.findViewById(R.id.btnCheckAction);

                tvGuestName.setText(guestName);
                tvRoomDetails.setText("Room " + roomNum + " - " + roomType);
                btnCheckAction.setText("Check Out");
                btnCheckAction.setBackgroundColor(getResources().getColor(R.color.colorSecondary));

                btnCheckAction.setOnClickListener(v -> {
                    dbHelper.updateBookingStatus(bookingId, "Checked Out");
                    dbHelper.updateRoomStatus(roomId, "Available");
                    Toast.makeText(this, guestName + " Checked Out Successfully", Toast.LENGTH_SHORT).show();
                    loadArrivals();
                    loadDepartures();
                });

                containerDepartures.addView(itemView);
            }
            cursor.close();
        }
    }
}
