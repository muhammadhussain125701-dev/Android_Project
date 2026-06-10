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

public class RoomListActivity extends AppCompatActivity {

    private LinearLayout roomContainer;
    private DatabaseHelper dbHelper;
    private boolean isGuestMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_list);

        roomContainer = findViewById(R.id.roomContainer);
        dbHelper = new DatabaseHelper(this);

        isGuestMode = getIntent().getBooleanExtra("isGuestMode", false);

        FloatingActionButton fabAddRoom = findViewById(R.id.fabAddRoom);
        if (isGuestMode) {
            fabAddRoom.setVisibility(View.GONE);
        } else {
            fabAddRoom.setOnClickListener(v -> {
                startActivity(new Intent(this, AddRoomActivity.class));
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRooms();
    }

    private void loadRooms() {
        roomContainer.removeAllViews();
        Cursor cursor = isGuestMode ? dbHelper.getAllRoomsWithFreeDate() : dbHelper.getAllRooms();

        if (cursor != null) {
            LayoutInflater inflater = LayoutInflater.from(this);
            while (cursor.moveToNext()) {
                String roomNum = cursor.getString(cursor.getColumnIndexOrThrow("room_number"));
                String roomType = cursor.getString(cursor.getColumnIndexOrThrow("room_type"));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow("price"));
                String status = cursor.getString(cursor.getColumnIndexOrThrow("status"));

                View itemView = inflater.inflate(R.layout.item_room, roomContainer, false);
                TextView tvRoomNumberType = itemView.findViewById(R.id.tvRoomNumberType);
                TextView tvRoomPrice = itemView.findViewById(R.id.tvRoomPrice);
                Chip chipRoomStatus = itemView.findViewById(R.id.chipRoomStatus);
                TextView tvFreeDate = itemView.findViewById(R.id.tvFreeDate);
                TextView tvRoomServices = itemView.findViewById(R.id.tvRoomServices);

                tvRoomNumberType.setText("Room " + roomNum + " - " + roomType);
                tvRoomPrice.setText("$" + String.format("%.2f", price) + " / night");
                chipRoomStatus.setText(status);

                // Load and display services for this room
                Cursor servicesCursor = dbHelper.getServicesForRoom(roomNum);
                if (servicesCursor != null) {
                    StringBuilder servicesStr = new StringBuilder();
                    while (servicesCursor.moveToNext()) {
                        String sName = servicesCursor.getString(servicesCursor.getColumnIndexOrThrow("service_name"));
                        double sCost = servicesCursor.getDouble(servicesCursor.getColumnIndexOrThrow("cost"));
                        if (servicesStr.length() > 0) {
                            servicesStr.append(", ");
                        }
                        servicesStr.append(sName).append(" ($").append(String.format("%.2f", sCost)).append(")");
                    }
                    servicesCursor.close();
                    if (servicesStr.length() > 0) {
                        tvRoomServices.setText("Services: " + servicesStr.toString());
                    } else {
                        tvRoomServices.setText("Services: None");
                    }
                    tvRoomServices.setVisibility(View.VISIBLE);
                } else {
                    tvRoomServices.setText("Services: None");
                    tvRoomServices.setVisibility(View.VISIBLE);
                }

                int freeDateCol = cursor.getColumnIndex("free_date");
                String freeDate = null;
                if (freeDateCol != -1 && !cursor.isNull(freeDateCol)) {
                    freeDate = cursor.getString(freeDateCol);
                }

                if ("Available".equalsIgnoreCase(status)) {
                    chipRoomStatus.setChipBackgroundColorResource(R.color.status_available);
                    tvFreeDate.setVisibility(View.GONE);
                } else {
                    chipRoomStatus.setChipBackgroundColorResource(R.color.status_occupied);
                    if (freeDate != null) {
                        tvFreeDate.setText("Free on: " + freeDate);
                        tvFreeDate.setVisibility(View.VISIBLE);
                    } else {
                        tvFreeDate.setVisibility(View.GONE);
                    }
                }

                if (isGuestMode) {
                    final String fDate = freeDate;
                    if ("Available".equalsIgnoreCase(status)) {
                        itemView.setOnClickListener(v -> {
                            Intent intent = new Intent(this, CreateBookingActivity.class);
                            intent.putExtra("isGuestMode", true);
                            intent.putExtra("preselectedRoomNumber", roomNum);
                            startActivity(intent);
                        });
                    } else {
                        itemView.setOnClickListener(v -> {
                            android.widget.Toast.makeText(this, "Room is booked. Free on: " + (fDate != null ? fDate : "N/A"), android.widget.Toast.LENGTH_SHORT).show();
                        });
                    }
                }

                roomContainer.addView(itemView);
            }
            cursor.close();
        }
    }
}
