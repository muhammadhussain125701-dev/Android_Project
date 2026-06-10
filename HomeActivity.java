package com.example.guestouse;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    Button featureBtn, profileBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        findViewById(R.id.cardGuests).setOnClickListener(v -> 
            startActivity(new Intent(this, GuestListActivity.class))
        );

        findViewById(R.id.cardRooms).setOnClickListener(v -> 
            startActivity(new Intent(this, RoomListActivity.class))
        );

        findViewById(R.id.cardBookings).setOnClickListener(v -> 
            startActivity(new Intent(this, BookingListActivity.class))
        );

        findViewById(R.id.cardCheckInOut).setOnClickListener(v -> 
            startActivity(new Intent(this, CheckInOutActivity.class))
        );

        findViewById(R.id.cardBilling).setOnClickListener(v -> 
            startActivity(new Intent(this, BillingActivity.class))
        );

        findViewById(R.id.cardServices).setOnClickListener(v -> 
            startActivity(new Intent(this, ServicesActivity.class))
        );

        findViewById(R.id.cardReports).setOnClickListener(v -> 
            startActivity(new Intent(this, ReportsActivity.class))
        );
    }
}
