package com.example.guestouse;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class ServicesActivity extends AppCompatActivity {

    private LinearLayout servicesContainer;
    private DatabaseHelper dbHelper;
    private boolean isGuestMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_services);

        servicesContainer = findViewById(R.id.servicesContainer);
        dbHelper = new DatabaseHelper(this);
        isGuestMode = getIntent().getBooleanExtra("isGuestMode", false);

        FloatingActionButton fabAddServiceRequest = findViewById(R.id.fabAddServiceRequest);
        if (isGuestMode) {
            fabAddServiceRequest.setVisibility(View.VISIBLE);
            fabAddServiceRequest.setOnClickListener(v -> showAddServiceDialog());
        } else {
            fabAddServiceRequest.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadServices();
    }

    private void loadServices() {
        servicesContainer.removeAllViews();
        Cursor cursor;
        if (isGuestMode) {
            String email = getSharedPreferences("UserSession", MODE_PRIVATE).getString("email", "");
            cursor = dbHelper.getServicesForGuest(email);
        } else {
            cursor = dbHelper.getAllServices();
        }

        if (cursor != null) {
            LayoutInflater inflater = LayoutInflater.from(this);
            while (cursor.moveToNext()) {
                int serviceId = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String roomNum = cursor.getString(cursor.getColumnIndexOrThrow("room_number"));
                String serviceName = cursor.getString(cursor.getColumnIndexOrThrow("service_name"));
                String status = cursor.getString(cursor.getColumnIndexOrThrow("status"));
                double cost = cursor.getDouble(cursor.getColumnIndexOrThrow("cost"));

                View itemView = inflater.inflate(R.layout.item_service, servicesContainer, false);
                TextView tvServiceName = itemView.findViewById(R.id.tvServiceName);
                TextView tvServiceRoom = itemView.findViewById(R.id.tvServiceRoom);
                Chip chipServiceStatus = itemView.findViewById(R.id.chipServiceStatus);
                Button btnCompleteService = itemView.findViewById(R.id.btnCompleteService);

                tvServiceName.setText(serviceName + " ($" + String.format("%.2f", cost) + ")");
                tvServiceRoom.setText("Requested by Room " + roomNum);
                chipServiceStatus.setText(status);

                if ("Completed".equalsIgnoreCase(status)) {
                    chipServiceStatus.setChipBackgroundColorResource(R.color.status_available);
                    btnCompleteService.setVisibility(View.GONE);
                } else {
                    chipServiceStatus.setChipBackgroundColorResource(R.color.status_maintenance);
                    if (isGuestMode) {
                        btnCompleteService.setVisibility(View.GONE);
                    } else {
                        btnCompleteService.setVisibility(View.VISIBLE);
                        btnCompleteService.setOnClickListener(v -> {
                            dbHelper.completeService(serviceId);
                            Toast.makeText(this, "Service Completed Successfully", Toast.LENGTH_SHORT).show();
                            loadServices();
                        });
                    }
                }

                servicesContainer.addView(itemView);
            }
            cursor.close();
        }
    }

    private void showAddServiceDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_service, null);
        builder.setView(dialogView);

        AutoCompleteTextView dialogSelectRoom = dialogView.findViewById(R.id.dialogSelectRoom);
        AutoCompleteTextView dialogSelectService = dialogView.findViewById(R.id.dialogSelectService);

        // Populate Rooms
        ArrayList<String> roomNumbers;
        if (isGuestMode) {
            String email = getSharedPreferences("UserSession", MODE_PRIVATE).getString("email", "");
            roomNumbers = dbHelper.getRoomNumbersBookedByGuest(email);
            if (roomNumbers.isEmpty()) {
                Toast.makeText(this, "You have no active room bookings to request services.", Toast.LENGTH_LONG).show();
                return;
            }
        } else {
            roomNumbers = new ArrayList<>();
            Cursor cursor = dbHelper.getAllRooms();
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    roomNumbers.add(cursor.getString(cursor.getColumnIndexOrThrow("room_number")));
                }
                cursor.close();
            }
        }
        ArrayAdapter<String> roomAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, roomNumbers);
        dialogSelectRoom.setAdapter(roomAdapter);

        // Dynamic Services population based on room selection
        dialogSelectRoom.setOnItemClickListener((parent, view, position, id) -> {
            String selectedRoom = (String) parent.getItemAtPosition(position);
            String roomType = dbHelper.getRoomTypeByNumber(selectedRoom);
            String[] services;
            if ("Deluxe".equalsIgnoreCase(roomType)) {
                services = new String[]{"Room Cleaning", "Room Service"};
            } else if ("Suite".equalsIgnoreCase(roomType) || "Suit".equalsIgnoreCase(roomType)) {
                services = new String[]{"Room Cleaning", "Laundry", "Room Service", "Maintenance"};
            } else {
                services = new String[]{"Room Cleaning"};
            }
            ArrayAdapter<String> serviceAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, services);
            dialogSelectService.setAdapter(serviceAdapter);
            dialogSelectService.setText("", false); // clear previous selection
        });

        builder.setPositiveButton("Save", (dialog, which) -> {
            String room = dialogSelectRoom.getText().toString().trim();
            String service = dialogSelectService.getText().toString().trim();

            if (room.isEmpty() || service.isEmpty()) {
                Toast.makeText(this, "Please select both Room and Service", Toast.LENGTH_SHORT).show();
                return;
            }

            double cost = 0.0;
            if ("Laundry".equalsIgnoreCase(service)) {
                cost = 15.0;
            } else if ("Room Service".equalsIgnoreCase(service)) {
                cost = 20.0;
            }

            boolean success = dbHelper.addService(room, service, cost);
            if (success) {
                Toast.makeText(this, "Service Request Saved", Toast.LENGTH_SHORT).show();
                loadServices();
            } else {
                Toast.makeText(this, "Failed to save request", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        builder.create().show();
    }
}
