package com.example.guestouse;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class ReportsActivity extends AppCompatActivity {

    private TextView tvTotalRevenue, tvOccupancyRate, tvNewBookings;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        tvTotalRevenue = findViewById(R.id.tvTotalRevenue);
        tvOccupancyRate = findViewById(R.id.tvOccupancyRate);
        tvNewBookings = findViewById(R.id.tvNewBookings);

        dbHelper = new DatabaseHelper(this);

        loadReportStats();
    }

    private void loadReportStats() {
        double revenue = dbHelper.getTotalRevenue();
        int occupied = dbHelper.getOccupiedRoomsCount();
        int totalRooms = dbHelper.getTotalRoomsCount();
        int bookings = dbHelper.getNewBookingsCount();

        tvTotalRevenue.setText(String.format(Locale.US, "$%,.2f", revenue));
        tvNewBookings.setText(String.valueOf(bookings));

        int occupancyPercent = 0;
        if (totalRooms > 0) {
            occupancyPercent = (occupied * 100) / totalRooms;
        }
        tvOccupancyRate.setText(occupancyPercent + "%");
    }
}
