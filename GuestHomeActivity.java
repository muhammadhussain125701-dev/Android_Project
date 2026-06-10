package com.example.guestouse;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class GuestHomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guest_home);

        findViewById(R.id.cardRooms).setOnClickListener(v -> {
            Intent intent = new Intent(this, RoomListActivity.class);
            intent.putExtra("isGuestMode", true);
            startActivity(intent);
        });

        findViewById(R.id.cardBilling).setOnClickListener(v -> {
            Intent intent = new Intent(this, BillingActivity.class);
            intent.putExtra("isGuestMode", true);
            startActivity(intent);
        });

        findViewById(R.id.cardServices).setOnClickListener(v -> {
            Intent intent = new Intent(this, ServicesActivity.class);
            intent.putExtra("isGuestMode", true);
            startActivity(intent);
        });

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}
