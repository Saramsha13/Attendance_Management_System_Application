package com.example.attendancemanagementsystem;

import android.app.AlertDialog;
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

public class a7_manage_attendance extends AppCompatActivity {

    private Spinner spClass;
    private TextView txtSelectDate;
    private RecyclerView recyclerView;
    private CheckBox chkSelectAll;
    private Button btnUpdate;

    private DatabaseHelper dbHelper;
    private StudentAdapter adapter;
    private List<StudentItem> studentList = new ArrayList<>();
    private List<String> availableDates = new ArrayList<>();

    private String selectedClass = "";
    private String selectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.a7_manage_attendance);

        dbHelper = new DatabaseHelper();

        spClass = findViewById(R.id.spClass);
        txtSelectDate = findViewById(R.id.txtSelectDate);
        recyclerView = findViewById(R.id.recyclerUpdateAttendance);
        chkSelectAll = findViewById(R.id.chkAllUpdate);
        btnUpdate = findViewById(R.id.btnUpdateAttendance);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadClasses();

        // CLASS selection
        spClass.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedClass = spClass.getSelectedItem().toString();
                if (position == 0) {
                    hideAttendanceViews();
                    return;
                }
                loadDatesForClass(selectedClass);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // DATE selection
        txtSelectDate.setOnClickListener(v -> showDatePicker());

        // SELECT ALL checkbox
        chkSelectAll.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (studentList != null && !studentList.isEmpty()) {
                for (StudentItem s : studentList) s.setPresent(isChecked);
                if (adapter != null) adapter.notifyDataSetChanged();
            }
        });

        // UPDATE button
        btnUpdate.setOnClickListener(v -> confirmUpdate());
    }

    private void hideAttendanceViews() {
        txtSelectDate.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);
        findViewById(R.id.attendanceHeaderUpdate).setVisibility(View.GONE);
        btnUpdate.setVisibility(View.GONE);
    }

    private void loadClasses() {
        dbHelper.getAllClasses(result -> {
            List<String> classList = new ArrayList<>();
            classList.add("Select Class");
            if (result != null) classList.addAll(result);
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_item, classList);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spClass.setAdapter(adapter);
            spClass.setSelection(0);
        });
    }

    private void loadDatesForClass(String className) {
        dbHelper.getAttendanceDatesForClass(className, result -> {
            availableDates = result != null ? result : new ArrayList<>();
            txtSelectDate.setText("Tap to select");
            txtSelectDate.setVisibility(View.VISIBLE);
            hideStudentRecycler();
        });
    }

    private void hideStudentRecycler() {
        recyclerView.setVisibility(View.GONE);
        findViewById(R.id.attendanceHeaderUpdate).setVisibility(View.GONE);
        btnUpdate.setVisibility(View.GONE);
    }

    private void showDatePicker() {
        if (availableDates.isEmpty()) {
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
                return availableDates.contains(dateStr);
            }
            @Override public int describeContents() { return 0; }
            @Override public void writeToParcel(android.os.Parcel dest, int flags) {}
        };

        CalendarConstraints.Builder constraintsBuilder = new CalendarConstraints.Builder()
                .setValidator(validator);

        Calendar start = Calendar.getInstance();
        start.set(Calendar.MONTH, Calendar.JANUARY);
        start.set(Calendar.DAY_OF_MONTH, 1);
        start.set(Calendar.HOUR_OF_DAY, 0); start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0); start.set(Calendar.MILLISECOND, 0);
        constraintsBuilder.setStart(start.getTimeInMillis());

        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 23); today.set(Calendar.MINUTE, 59);
        today.set(Calendar.SECOND, 59); today.set(Calendar.MILLISECOND, 999);
        constraintsBuilder.setEnd(today.getTimeInMillis());

        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Select Attendance Date")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .setCalendarConstraints(constraintsBuilder.build())
                .build();

        datePicker.addOnPositiveButtonClickListener(selection -> {
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(selection);
            String dateStr = sdf.format(cal.getTime());
            if (!availableDates.contains(dateStr)) {
                Toast.makeText(this, "No attendance recorded for this date.", Toast.LENGTH_SHORT).show();
                return;
            }
            selectedDate = dateStr;
            txtSelectDate.setText(selectedDate);
            loadStudentsForUpdate(selectedClass, selectedDate);
        });

        datePicker.show(getSupportFragmentManager(), "DATE_PICKER");
    }

    private void loadStudentsForUpdate(String className, String date) {
        dbHelper.getStudentsByClass(className, students -> {
            List<StudentItem> allStudents = students != null ? students : new ArrayList<>();

            dbHelper.getAttendanceByClassAndDate(className, date, attendanceList -> {
                // Map attendance by firebaseKey
                Map<String, Boolean> attendanceMap = new HashMap<>();
                for (StudentItem a : attendanceList) {
                    attendanceMap.put(a.getFirebaseKey(), a.isPresent());
                }

                // Apply attendance to actual students
                for (StudentItem s : allStudents) {
                    Boolean present = attendanceMap.get(s.getFirebaseKey());
                    s.setPresent(present != null && present); // checkbox now reflects actual attendance
                }

                studentList = allStudents;
                adapter = new StudentAdapter(this, studentList, "update_attendance");
                recyclerView.setAdapter(adapter);
                recyclerView.setVisibility(View.VISIBLE);
                findViewById(R.id.attendanceHeaderUpdate).setVisibility(View.VISIBLE);
                btnUpdate.setVisibility(View.VISIBLE);
                chkSelectAll.setChecked(false);
            });
        });
    }

    // CONFIRM UPDATE BUTTON LOGIC
    private void confirmUpdate() {
        if (studentList.isEmpty()) return;

        dbHelper.getAttendanceByClassAndDate(selectedClass, selectedDate, currentDBList -> {
            List<StudentItem> changedList = new ArrayList<>();

            for (StudentItem s : studentList) {
                boolean currentStatus = currentDBList.stream()
                        .filter(x -> x.getId() == s.getId())
                        .findFirst()
                        .map(StudentItem::isPresent)
                        .orElse(false);
                if (s.isPresent() != currentStatus) {
                    changedList.add(s);
                }
            }

            if (changedList.isEmpty()) {
                Toast.makeText(this, "No changes detected.", Toast.LENGTH_SHORT).show();
                return;
            }

            new AlertDialog.Builder(this)
                    .setTitle("Confirm Update")
                    .setMessage("You have changed " + changedList.size() + " attendance records.\nDo you want to save the changes?")
                    .setPositiveButton("Confirm", (dialog, which) -> updateAttendance(changedList))
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    // UPDATE ATTENDANCE USING REFACTORED DATABASE HELPER FUNCTION
    private void updateAttendance(List<StudentItem> changedList) {
        dbHelper.updateAttendanceForDate(selectedClass, selectedDate, changedList, success -> {
            if (success) {
                Toast.makeText(a7_manage_attendance.this,
                        "Updated " + changedList.size() + " records.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(a7_manage_attendance.this,
                        "Failed to update attendance.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
