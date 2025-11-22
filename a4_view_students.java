package com.example.attendancemanagementsystem;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class a4_view_students extends AppCompatActivity {

    Spinner spinnerClass;
    LinearLayout studentHeader;
    RecyclerView recyclerStudents;
    TextView tvNoData;

    DatabaseHelper dbHelper;
    StudentAdapter adapter;
    List<StudentItem> studentList = new ArrayList<>();

    String selectedClassName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.a4_view_students);

        // Initialize views
        spinnerClass = findViewById(R.id.spinnerClass);
        studentHeader = findViewById(R.id.studentHeader);
        recyclerStudents = findViewById(R.id.recyclerStudents);
        tvNoData = findViewById(R.id.tvNoData);

        dbHelper = new DatabaseHelper(); // No context needed for Firebase

        // ---------- Setup Class Spinner ----------
        loadAllClasses();
    }

    // ---------- Load all classes from Firebase ----------
    private void loadAllClasses() {
        dbHelper.getAllClasses(new DatabaseHelper.FirebaseListCallback<List<String>>() {
            @Override
            public void onComplete(List<String> result) {
                List<String> classes = new ArrayList<>();
                classes.add("Select Class");
                if (result != null && !result.isEmpty()) {
                    classes.addAll(result);
                } else {
                    classes.add("BCA"); // fallback in case no data
                }

                ArrayAdapter<String> adapterClasses = new ArrayAdapter<>(
                        a4_view_students.this,
                        android.R.layout.simple_spinner_item,
                        classes
                );
                adapterClasses.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerClass.setAdapter(adapterClasses);

                spinnerClass.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        if (position == 0) {
                            studentHeader.setVisibility(View.GONE);
                            recyclerStudents.setVisibility(View.GONE);
                            tvNoData.setVisibility(View.GONE);
                        } else {
                            selectedClassName = spinnerClass.getSelectedItem().toString();
                            loadStudents(selectedClassName);
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {}
                });
            }
        });
    }

    // ---------- Load Students from Firebase ----------
    private void loadStudents(String className) {
        dbHelper.getStudentsByClass(className, new DatabaseHelper.StudentsCallback() {
            @Override
            public void onStudentsLoaded(List<StudentItem> students) {
                if (students == null || students.isEmpty()) {
                    recyclerStudents.setVisibility(View.GONE);
                    studentHeader.setVisibility(View.GONE);
                    tvNoData.setVisibility(View.VISIBLE);
                    tvNoData.setText("No students found in this class.");
                } else {
                    tvNoData.setVisibility(View.GONE);
                    studentHeader.setVisibility(View.VISIBLE);
                    recyclerStudents.setVisibility(View.VISIBLE);

                    adapter = new StudentAdapter(a4_view_students.this, students, "view");
                    recyclerStudents.setLayoutManager(new LinearLayoutManager(a4_view_students.this));
                    recyclerStudents.setAdapter(adapter);
                }
            }
        });
    }
}
