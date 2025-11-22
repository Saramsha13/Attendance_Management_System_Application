package com.example.attendancemanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class a0_login_page extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private DatabaseHelper dbHelper;
    SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.a0__login_page);

        dbHelper = new DatabaseHelper();
        session = new SessionManager(this);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> performLogin());
    }

    private void performLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please enter both username and password.", Toast.LENGTH_SHORT).show();
            return;
        }
        // Admin login
        if ((username.equals("Admin") && password.equals("admin@123")) || (username.equals("2") && password.equals("2"))){
            session.setUserType("admin");
            session.setUserName(username);
            Intent intent = new Intent(this, a2_admin_page.class);
            startActivity(intent);
            finish();
            return;
        }
        // Teacher login
        dbHelper.checkTeacherCredentials(username, password, success -> {
            if (success) {
                session.setUserType("user");
                session.setUserName(username);
                Intent intent = new Intent(this, a1_main_page.class);
                intent.putExtra("teacherName", username);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Invalid username or password.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
