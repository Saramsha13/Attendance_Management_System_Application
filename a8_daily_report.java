package com.example.attendancemanagementsystem;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.datepicker.CalendarConstraints;

import java.text.SimpleDateFormat;
import java.util.*;

public class a8_daily_report extends AppCompatActivity {

    Spinner spinnerClass;
    RecyclerView recyclerAttendance;
    LinearLayout attendanceHeader, layoutSummary;
    Button btnGenerate;
    TextView tvTotal, tvPresent, tvAbsent, txtSelectDate;
    DatabaseHelper dbHelper;
    StudentAdapter adapter;
    LinearLayout layoutPieChart;
    PieChartView pieChartView;

    List<StudentItem> attendanceList = new ArrayList<>();
    String selectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.a8_daily_report);

        // ---------- Initialize Views ----------
        spinnerClass = findViewById(R.id.spinnerClass);
        recyclerAttendance = findViewById(R.id.recyclerAttendance);
        attendanceHeader = findViewById(R.id.attendanceHeader);
        btnGenerate = findViewById(R.id.btnGenerate);
        layoutSummary = findViewById(R.id.layoutSummary);
        tvTotal = findViewById(R.id.tv_total);
        tvPresent = findViewById(R.id.tv_present);
        tvAbsent = findViewById(R.id.tv_absent);
        layoutPieChart = findViewById(R.id.layoutPieChart);
        txtSelectDate = findViewById(R.id.txtSelectDate);
        txtSelectDate.setVisibility(View.GONE);

        dbHelper = new DatabaseHelper();

        loadClasses();

        // ---------- Class selection ----------
        spinnerClass.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    hideAllViews();
                } else {
                    txtSelectDate.setText("Tap to select");
                    txtSelectDate.setVisibility(View.VISIBLE);
                    selectedDate = "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // ---------- Date picker ----------
        txtSelectDate.setOnClickListener(v -> showDatePicker());

        // ---------- Generate Button ----------
        btnGenerate.setOnClickListener(v -> {
            if (spinnerClass.getSelectedItemPosition() == 0 || selectedDate.isEmpty()) {
                Toast.makeText(this, "Please select both Class and Date first.", Toast.LENGTH_SHORT).show();
                return;
            }
            loadAttendance(spinnerClass.getSelectedItem().toString(), selectedDate);
        });
    }

    private void hideAllViews() {
        recyclerAttendance.setVisibility(View.GONE);
        attendanceHeader.setVisibility(View.GONE);
        txtSelectDate.setVisibility(View.GONE);
        layoutSummary.setVisibility(View.GONE);
        layoutPieChart.setVisibility(View.GONE);
    }

    private void loadClasses() {
        dbHelper.getAllClasses(classes -> {
            List<String> classList = new ArrayList<>();
            classList.add("Select Class");
            if (classes != null) classList.addAll(classes);

            ArrayAdapter<String> classAdapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_spinner_item,
                    classList
            );
            classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerClass.setAdapter(classAdapter);
            spinnerClass.setSelection(0);
        });
    }

    private void showDatePicker() {
        String selectedClassName = spinnerClass.getSelectedItem().toString();
        dbHelper.getAttendanceDatesForClass(selectedClassName, dates -> {
            if (dates == null || dates.isEmpty()) {
                Toast.makeText(this, "No attendance dates found for this class.", Toast.LENGTH_SHORT).show();
                return;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

            CalendarConstraints.DateValidator validator = new CalendarConstraints.DateValidator() {
                @Override
                public boolean isValid(long date) {
                    Calendar cal = Calendar.getInstance();
                    cal.setTimeInMillis(date);
                    String dateStr = sdf.format(cal.getTime());
                    return dates.contains(dateStr);
                }
                @Override public int describeContents() { return 0; }
                @Override public void writeToParcel(android.os.Parcel dest, int flags) {}
            };

            Calendar start = Calendar.getInstance();
            start.set(Calendar.MONTH, Calendar.JANUARY);
            start.set(Calendar.DAY_OF_MONTH, 1);
            start.set(Calendar.HOUR_OF_DAY, 0); start.set(Calendar.MINUTE, 0);
            start.set(Calendar.SECOND, 0); start.set(Calendar.MILLISECOND, 0);

            Calendar today = Calendar.getInstance();
            today.set(Calendar.HOUR_OF_DAY, 23); today.set(Calendar.MINUTE, 59);
            today.set(Calendar.SECOND, 59); today.set(Calendar.MILLISECOND, 999);

            CalendarConstraints constraints = new CalendarConstraints.Builder()
                    .setValidator(validator)
                    .setStart(start.getTimeInMillis())
                    .setEnd(today.getTimeInMillis())
                    .build();

            MaterialDatePicker<Long> datePicker =
                    MaterialDatePicker.Builder.datePicker()
                            .setTitleText("Select Attendance Date")
                            .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                            .setCalendarConstraints(constraints)
                            .build();

            datePicker.addOnPositiveButtonClickListener(selection -> {
                selectedDate = sdf.format(new Date(selection));
                txtSelectDate.setText(selectedDate);
            });

            datePicker.show(getSupportFragmentManager(), "DATE_PICKER");
        });
    }

    private void loadAttendance(String className, String dateStr) {
        dbHelper.getAttendanceByClassAndDate(className, dateStr, students -> {
            attendanceList = students != null ? students : new ArrayList<>();
            if (attendanceList.isEmpty()) {
                Toast.makeText(this, "No attendance records found.", Toast.LENGTH_SHORT).show();
                hideAllViews();
                return;
            }

            adapter = new StudentAdapter(this, attendanceList, "attendance_view");
            recyclerAttendance.setLayoutManager(new LinearLayoutManager(this));
            recyclerAttendance.setAdapter(adapter);

            recyclerAttendance.setVisibility(View.VISIBLE);
            attendanceHeader.setVisibility(View.VISIBLE);
            updateSummary();
        });
    }

    private void updateSummary() {
        if (attendanceList == null || attendanceList.isEmpty()) {
            layoutSummary.setVisibility(View.GONE);
            layoutPieChart.setVisibility(View.GONE);
            return;
        }

        int total = attendanceList.size();
        int presentCount = 0;
        for (StudentItem s : attendanceList) {
            if (s.isPresent()) presentCount++;
        }
        int absentCount = total - presentCount;

        tvTotal.setText("Total: " + total);
        tvPresent.setText("Present: " + presentCount);
        tvAbsent.setText("Absent: " + absentCount);
        layoutSummary.setVisibility(View.VISIBLE);

        // ---------- Pie Chart ----------
        layoutPieChart.removeAllViews();
        pieChartView = new PieChartView(this);
        pieChartView.setData(presentCount, total);
        layoutPieChart.addView(pieChartView.getView());
        layoutPieChart.setVisibility(View.VISIBLE);
    }
}
