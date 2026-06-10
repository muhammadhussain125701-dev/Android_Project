package com.example.guestouse;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    Button settingsBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        settingsBtn = findViewById(R.id.settingsBtn);

        settingsBtn.setOnClickListener(v ->
                Toast.makeText(this, "Settings Clicked", Toast.LENGTH_SHORT).show()
        );
    }
}
