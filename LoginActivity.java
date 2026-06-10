package com.example.guestouse;
//package com.example.myapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText email, password;
    Button loginBtn, signupBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        loginBtn = findViewById(R.id.loginBtn);
        signupBtn = findViewById(R.id.signupBtn);

        DatabaseHelper dbHelper = new DatabaseHelper(this);

        loginBtn.setOnClickListener(v -> {
            String emailStr = email.getText().toString().trim();
            String passwordStr = password.getText().toString().trim();

            if (emailStr.isEmpty() || passwordStr.isEmpty()) {
                Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            if (dbHelper.checkUser(emailStr, passwordStr)) {
                String role = dbHelper.getUserRole(emailStr, passwordStr);
                getSharedPreferences("UserSession", MODE_PRIVATE)
                        .edit()
                        .putString("email", emailStr)
                        .apply();
                Toast.makeText(this, "Login Successful as " + role, Toast.LENGTH_SHORT).show();
                if ("Admin".equalsIgnoreCase(role)) {
                    startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                } else {
                    startActivity(new Intent(LoginActivity.this, GuestHomeActivity.class));
                }
                finish();
            } else {
                Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show();
            }
        });

        signupBtn.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, SignupActivity.class));
        });
    }
}
