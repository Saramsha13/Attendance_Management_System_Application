package com.example.attendancemanagementsystem;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class a1_main_page extends AppCompatActivity implements View.OnClickListener {

    Button btnAttendance, btnReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.a1_main_page);

        btnAttendance = findViewById(R.id.btnAttendance);
        btnReport = findViewById(R.id.btnReport);

        btnAttendance.setOnClickListener(this);
        btnReport.setOnClickListener(this);
    }
    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.btnAttendance) {
            startActivity(new Intent(a1_main_page.this, a3_mark_attendance.class));
        } else if (id == R.id.btnReport) {
            showPopup(v, "Report");
        }
    }
    private void showPopup(View anchor, String type) {
        PopupMenu popup = new PopupMenu(this, anchor);

        // Populate menu items dynamically
        if (type.equals("Report")) {
            popup.getMenu().add("Daily Report");
            popup.getMenu().add("Class Report");
        }

        popup.setOnMenuItemClickListener(item -> handleMenuSelection(item));
        popup.show();
    }
    private boolean handleMenuSelection(MenuItem item) {
        String title = item.getTitle().toString();

        switch (title) {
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
