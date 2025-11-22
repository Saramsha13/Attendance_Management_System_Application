package com.example.attendancemanagementsystem;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.MaterialDatePicker;
import java.text.SimpleDateFormat;
import java.util.*;

public class a3_mark_attendance extends AppCompatActivity {

    Spinner spinnerClass;
    CheckBox chkAllPresent;
    RecyclerView recyclerAttendance;
    Button btnSubmitAttendance;
    LinearLayout attendanceHeader;
    TextView tvSelectedDate;

    DatabaseHelper dbHelper;
    StudentAdapter adapter;
    List<StudentItem> studentList = new ArrayList<>();
    Calendar selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.a3_mark_attendance);

        spinnerClass = findViewById(R.id.spinnerClass);
        chkAllPresent = findViewById(R.id.chkAllPresent);
        recyclerAttendance = findViewById(R.id.recyclerAttendance);
        btnSubmitAttendance = findViewById(R.id.btnSubmitAttendance);
        attendanceHeader = findViewById(R.id.attendanceHeader);
        tvSelectedDate = findViewById(R.id.txtSelectDate);

        dbHelper = new DatabaseHelper();

        // ---------- Populate class spinner ----------
        loadAllClasses();

        // ---------- Initialize selectedDate ----------
        selectedDate = Calendar.getInstance();


        // ---------- Date picker click ----------
        tvSelectedDate.setOnClickListener(v -> showDatePicker());

        // ---------- Spinner listener ----------
        spinnerClass.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    // No class selected
                    recyclerAttendance.setVisibility(View.GONE);
                    attendanceHeader.setVisibility(View.GONE);
                    btnSubmitAttendance.setVisibility(View.GONE);
                    tvSelectedDate.setText("Tap to select");  // reset date
                    selectedDate = Calendar.getInstance();     // optional: reset internal calendar
                } else {
                    // Class selected
                    String className = getSelectedClass();

                    // Reset date TextView first
                    tvSelectedDate.setText("Tap to select");

                    // Check if today is valid for this class
                    dbHelper.getAttendanceDatesForClass(className, new DatabaseHelper.FirebaseListCallback<List<String>>() {
                        @Override
                        public void onComplete(List<String> allDatesDone) {
                            Set<String> doneDates = new HashSet<>();
                            if (allDatesDone != null) doneDates.addAll(allDatesDone);

                            Calendar today = Calendar.getInstance();
                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                            String todayStr = sdf.format(today.getTime());

                            if (!doneDates.contains(todayStr)) {
                                tvSelectedDate.setText(todayStr);
                                selectedDate.setTime(today.getTime());
                            }

                            checkAndLoadAttendance();
                        }
                    });
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // ---------- "All Present" Checkbox ----------
        chkAllPresent.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (adapter != null) {
                for (StudentItem s : studentList) s.setPresent(isChecked);
                adapter.notifyDataSetChanged();
            }
        });

        // ---------- Submit Attendance ----------
        btnSubmitAttendance.setOnClickListener(v -> submitAttendance());
    }

    // ------------------ Unified Date Picker ------------------
    private void showDatePicker() {
        String className = getSelectedClass();
        if (className.equals("Select Class")) {
            Toast.makeText(this, "Please select a class first", Toast.LENGTH_SHORT).show();
            return;
        }

        // Fetch dates already done
        dbHelper.getAttendanceDatesForClass(className, new DatabaseHelper.FirebaseListCallback<List<String>>() {
            @Override
            public void onComplete(List<String> allDatesDone) {
                Set<String> doneDates = new HashSet<>();
                if (allDatesDone != null) doneDates.addAll(allDatesDone);
                openDatePicker(doneDates); // new helper method below
            }
        });
    }

    private void openDatePicker(Set<String> doneDates) {
        Calendar today = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        CalendarConstraints.DateValidator validator = new CalendarConstraints.DateValidator() {
            @Override
            public boolean isValid(long date) {
                Calendar c = Calendar.getInstance();
                c.setTimeInMillis(date);
                String dateStr = sdf.format(c.getTime());
                return !doneDates.contains(dateStr) && !c.after(today);
            }

            @Override
            public int describeContents() { return 0; }
            @Override
            public void writeToParcel(android.os.Parcel dest, int flags) {}
        };

        Calendar startYear = Calendar.getInstance();
        startYear.set(today.get(Calendar.YEAR), 0, 1, 0, 0, 0);
        startYear.set(Calendar.MILLISECOND, 0);

        CalendarConstraints constraints = new CalendarConstraints.Builder()
                .setValidator(validator)
                .setStart(startYear.getTimeInMillis())
                .setEnd(today.getTimeInMillis())
                .build();

        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Select Attendance Date")
                .setCalendarConstraints(constraints)
                .build();

        datePicker.addOnPositiveButtonClickListener(selection -> {
            selectedDate.setTimeInMillis(selection);
            String dateStr = sdf.format(selectedDate.getTime());
            tvSelectedDate.setText(dateStr);
            checkAndLoadAttendance();
        });

        datePicker.show(getSupportFragmentManager(), "DATE_PICKER");
    }

    private String getSelectedDateString() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(selectedDate.getTime());
    }

    private String getSelectedClass() {
        return spinnerClass.getSelectedItem().toString();
    }

    private void checkAndLoadAttendance() {
        if (spinnerClass.getSelectedItem() == null) return;

        String className = getSelectedClass();
        String dateStr = getSelectedDateString();

        dbHelper.isAttendanceDone(className, dateStr, new DatabaseHelper.FirebaseCallback() {
            @Override
            public void onResult(boolean alreadyDone) {
                if (alreadyDone) {
                    Toast.makeText(a3_mark_attendance.this, "Attendance already recorded for this day", Toast.LENGTH_LONG).show();
                    recyclerAttendance.setVisibility(View.GONE);
                    attendanceHeader.setVisibility(View.GONE);
                    btnSubmitAttendance.setVisibility(View.GONE);
                } else {
                    dbHelper.getStudentsByClass(className, new DatabaseHelper.StudentsCallback() {
                        @Override
                        public void onStudentsLoaded(List<StudentItem> students) {
                            studentList = students;
                            if (studentList == null || studentList.isEmpty()) {
                                Toast.makeText(a3_mark_attendance.this, "No students found for " + className, Toast.LENGTH_SHORT).show();
                                return;
                            }

                            adapter = new StudentAdapter(a3_mark_attendance.this, studentList, "take_attendance");
                            recyclerAttendance.setLayoutManager(new LinearLayoutManager(a3_mark_attendance.this));
                            recyclerAttendance.setAdapter(adapter);

                            recyclerAttendance.setVisibility(View.VISIBLE);
                            attendanceHeader.setVisibility(View.VISIBLE);
                            btnSubmitAttendance.setVisibility(View.VISIBLE);
                        }
                    });
                }
            }
        });
    }

    private int getPresentCount() {
        int count = 0;
        for (StudentItem s : studentList) if (s.isPresent()) count++;
        return count;
    }

    private void submitAttendance() {
        String dateStr = getSelectedDateString();
        String className = getSelectedClass();
        for (StudentItem s : studentList) {
            String status = s.isPresent() ? "Present" : "Absent";

            dbHelper.markAttendance(className, s.getFirebaseKey(), dateStr, status, result -> {
                // Optional: handle success/failure per student
            });
        }
        Toast.makeText(this, "Attendance Submitted", Toast.LENGTH_SHORT).show();
        showAttendancePopup(studentList.size(), getPresentCount());
    }


    private void loadAllClasses() {
        dbHelper.getAllClasses(new DatabaseHelper.FirebaseListCallback<List<String>>() {
            @Override
            public void onComplete(List<String> result) {
                List<String> classes = new ArrayList<>();
                classes.add("Select Class");
                classes.addAll(result);
                if (result.isEmpty()) classes.add("BCA"); // fallback

                ArrayAdapter<String> classAdapter = new ArrayAdapter<>(
                        a3_mark_attendance.this,
                        android.R.layout.simple_spinner_item,
                        classes
                );
                classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerClass.setAdapter(classAdapter);
            }
        });
    }

    private void showAttendancePopup(int total, int present) {
        final Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.b3_submition_popup);
        dialog.setCancelable(false);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        TextView tvTotal = dialog.findViewById(R.id.tvPopupTotal);
        TextView tvPresent = dialog.findViewById(R.id.tvPopupPresent);
        TextView tvAbsent = dialog.findViewById(R.id.tvPopupAbsent);
        FrameLayout pieContainer = dialog.findViewById(R.id.layoutPopupPieChart);

        int absent = total - present;
        tvTotal.setText("Total: " + total);
        tvPresent.setText("Present: " + present);
        tvAbsent.setText("Absent: " + absent);

        PieChartView pieChartView = new PieChartView(this);
        pieChartView.setData(present, total);
        pieContainer.addView(pieChartView.getView());

        dialog.show();

        ImageButton btnClose = dialog.findViewById(R.id.btnPopupClose);
        btnClose.setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(a3_mark_attendance.this, a1_main_page.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        });
    }
}
