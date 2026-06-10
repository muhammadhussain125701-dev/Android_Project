package com.example.guestouse;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SignupActivity extends AppCompatActivity {

    EditText name, email, password;
    RadioGroup rgRole;
    Button signupBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        name = findViewById(R.id.name);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        rgRole = findViewById(R.id.rgRole);
        signupBtn = findViewById(R.id.signupBtn);

        DatabaseHelper dbHelper = new DatabaseHelper(this);

        signupBtn.setOnClickListener(v -> {
            String nameStr = name.getText().toString().trim();
            String emailStr = email.getText().toString().trim();
            String passwordStr = password.getText().toString().trim();
            
            String roleStr = "Guest";
            if (rgRole.getCheckedRadioButtonId() == R.id.rbAdmin) {
                roleStr = "Admin";
            }

            if (nameStr.isEmpty() || emailStr.isEmpty() || passwordStr.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean registered = dbHelper.registerUser(nameStr, emailStr, passwordStr, roleStr);
            if (registered) {
                Toast.makeText(this, "Signup Successful as " + roleStr, Toast.LENGTH_SHORT).show();
                if ("Guest".equalsIgnoreCase(roleStr)) {
                    dbHelper.addGuest(nameStr, "", "", emailStr);
                    // Auto-login session creation
                    getSharedPreferences("UserSession", MODE_PRIVATE)
                            .edit()
                            .putString("email", emailStr)
                            .apply();
                    // Direct redirect to available rooms
                    Intent intent = new Intent(this, RoomListActivity.class);
                    intent.putExtra("isGuestMode", true);
                    startActivity(intent);
                }
                finish();
            } else {
                Toast.makeText(this, "Email already exists or signup failed", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
