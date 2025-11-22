package com.example.attendancemanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.PopupMenu;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class a2_admin_page extends AppCompatActivity implements View.OnClickListener {

    private Button btnStudents, btnTeachers, btnAttendance, btnReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.a2_admin_page);

        // Initialize buttons
        btnStudents = findViewById(R.id.btnStudents);
        btnTeachers = findViewById(R.id.btnTeachers);
        btnAttendance = findViewById(R.id.btnAttendance);
        btnReport = findViewById(R.id.btnReport);

        // Set click listeners
        btnStudents.setOnClickListener(this);
        btnTeachers.setOnClickListener(this);
        btnAttendance.setOnClickListener(this);
        btnReport.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.btnStudents) {
            showPopup(v, "Students");
        } else if (id == R.id.btnTeachers) {
            startActivity(new Intent(a2_admin_page.this, a6_manage_teachers.class));
        } else if (id == R.id.btnAttendance) {
            startActivity(new Intent(a2_admin_page.this, a7_manage_attendance.class));
        } else if (id == R.id.btnReport) {
            showPopup(v, "Report");
        }
    }

    private void showPopup(View anchor, String type) {
        PopupMenu popup = new PopupMenu(this, anchor);

        // Populate menu items dynamically
        if (type.equals("Students")) {
            popup.getMenu().add("View Students");
            popup.getMenu().add("Manage Students");
        } else if (type.equals("Report")) {
            popup.getMenu().add("Daily Report");
            popup.getMenu().add("Class Report");
        }

        popup.setOnMenuItemClickListener(item -> handleMenuSelection(item));
        popup.show();
    }

    private boolean handleMenuSelection(MenuItem item) {
        String title = item.getTitle().toString();

        switch (title) {
            case "View Students":
                startActivity(new Intent(this, a4_view_students.class));
                break;

            case "Manage Students":
                startActivity(new Intent(this, a5_manage_students.class));
                break;

            case "Daily Report":
                startActivity(new Intent(this, a8_daily_report.class));
                break;

            case "Class Report":
                startActivity(new Intent(this, a9_class_report.class));
                break;

            default:
                Toast.makeText(this, title + " clicked", Toast.LENGTH_SHORT).show();
                break;
        }
        return true;
    }
}
