package com.example.guestouse;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class FeatureActivity extends AppCompatActivity {

    Button actionBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feature);

        actionBtn = findViewById(R.id.actionBtn);

        actionBtn.setOnClickListener(v ->
                Toast.makeText(this, "Feature Working", Toast.LENGTH_SHORT).show()
        );
    }
}
