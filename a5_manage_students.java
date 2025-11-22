package com.example.attendancemanagementsystem;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.*;

public class a5_manage_students extends AppCompatActivity {

    Spinner spinnerClass;
    CheckBox chkSelectAll;
    RecyclerView recyclerStudents;
    Button btnAdd, btnDelete, btnUpdate;

    DatabaseHelper dbHelper;
    StudentAdapter adapter;
    List<StudentItem> studentList = new ArrayList<>();
    List<StudentItem> originalSnapshot = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.a5_manage_students);

        spinnerClass = findViewById(R.id.spinnerClass);
        chkSelectAll = findViewById(R.id.chkSelectAll);
        recyclerStudents = findViewById(R.id.recyclerStudents);
        btnAdd = findViewById(R.id.btnAdd);
        btnDelete = findViewById(R.id.btnDelete);
        btnUpdate = findViewById(R.id.btnUpdate);

        dbHelper = new DatabaseHelper(); // Firebase version doesn't need context

        setupClassSpinner();
        setupRecycler();
        setupButtons();
    }

    // ---------- CLASS SPINNER ----------
    private void setupClassSpinner() {
        dbHelper.getAllClasses(new DatabaseHelper.FirebaseListCallback<List<String>>() {
            @Override
            public void onComplete(List<String> result) {
                List<String> classes = new ArrayList<>();
                classes.add("Select Class");
                if (result != null && !result.isEmpty()) {
                    classes.addAll(result);
                } else {
                    classes.add("BCA"); // fallback
                }

                ArrayAdapter<String> adapterSpinner = new ArrayAdapter<>(a5_manage_students.this,
                        android.R.layout.simple_spinner_item, classes);
                adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerClass.setAdapter(adapterSpinner);

                spinnerClass.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        if (position == 0) {
                            studentList.clear();
                            originalSnapshot.clear();
                            adapter.notifyDataSetChanged();
                            chkSelectAll.setChecked(false);
                            chkSelectAll.setEnabled(false);
                        } else {
                            loadStudentsForClass(classes.get(position));
                            chkSelectAll.setEnabled(true);
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) { }
                });
            }
        });
    }

    // ---------- RECYCLER ----------
    private void setupRecycler() {
        adapter = new StudentAdapter(this, studentList, "update");
        recyclerStudents.setLayoutManager(new LinearLayoutManager(this));
        recyclerStudents.setAdapter(adapter);

        chkSelectAll.setOnCheckedChangeListener((buttonView, isChecked) -> {
            adapter.toggleAllSelect(isChecked);
        });
    }

    // ---------- BUTTONS ----------
    private void setupButtons() {
        btnAdd.setOnClickListener(v -> showAddDialog());
        btnDelete.setOnClickListener(v -> confirmDelete());
        btnUpdate.setOnClickListener(v -> confirmUpdate());
    }

    // ---------- LOAD STUDENTS ----------
    private void loadStudentsForClass(String className) {
        dbHelper.getStudentsByClass(className, new DatabaseHelper.StudentsCallback() {
            @Override
            public void onStudentsLoaded(List<StudentItem> students) {
                if (students == null) students = new ArrayList<>();

                studentList.clear();
                studentList.addAll(students);

                // ✅ Deep copy originalSnapshot (include firebaseKey)
                originalSnapshot.clear();
                for (StudentItem s : studentList) {
                    StudentItem copy = new StudentItem(s.getId(), s.getRoll(), s.getName(), s.getClassName());
                    copy.setFirebaseKey(s.getFirebaseKey());
                    originalSnapshot.add(copy);
                }

                adapter = new StudentAdapter(a5_manage_students.this, studentList, "update");
                recyclerStudents.setAdapter(adapter);
                chkSelectAll.setChecked(false);
            }
        });
    }
    // ---------- ADD STUDENT ----------
    private void showAddDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.b5_student_add_dialog, null);
        EditText etRoll = dialogView.findViewById(R.id.etRoll);
        EditText etName = dialogView.findViewById(R.id.etName);
        EditText etClass = dialogView.findViewById(R.id.etClass);
        Button btnSubmit = dialogView.findViewById(R.id.btnSubmit);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(true)
                .create();

        if (spinnerClass.getSelectedItemPosition() != 0) {
            etClass.setText(spinnerClass.getSelectedItem().toString());
        }

        btnSubmit.setOnClickListener(v -> {
            String roll = etRoll.getText().toString().trim();
            String name = etName.getText().toString().trim();
            String cls = etClass.getText().toString().trim();

            if (roll.isEmpty() || name.isEmpty() || cls.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            dbHelper.addStudent(name, roll, cls, success -> {
                if (success) {
                    Toast.makeText(this, "Student added", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    if (spinnerClass.getSelectedItemPosition() != 0 &&
                            spinnerClass.getSelectedItem().toString().equals(cls)) {
                        loadStudentsForClass(cls);
                    } else {
                        refreshClassSpinnerKeepSelection(cls);
                        spinnerClass.setSelection(((ArrayAdapter<String>) spinnerClass.getAdapter()).getPosition(cls));
                    }
                } else {
                    Toast.makeText(this, "Student already exists or error adding", Toast.LENGTH_LONG).show();
                }
            });
        });

        dialog.show();
    }

    // ---------- REFRESH SPINNER ----------
    private void refreshClassSpinnerKeepSelection(String selectClass) {
        dbHelper.getAllClasses(new DatabaseHelper.FirebaseListCallback<List<String>>() {
            @Override
            public void onComplete(List<String> result) {
                List<String> classes = new ArrayList<>();
                classes.add("Select Class");
                if (result != null && !result.isEmpty()) classes.addAll(result);
                ArrayAdapter<String> a = new ArrayAdapter<>(a5_manage_students.this,
                        android.R.layout.simple_spinner_item, classes);
                a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerClass.setAdapter(a);
                int newPos = classes.indexOf(selectClass);
                spinnerClass.setSelection(newPos >= 0 ? newPos : 0);
            }
        });
    }

    // ---------- DELETE STUDENTS ----------
    private void confirmDelete() {
        List<StudentItem> toDelete = new ArrayList<>();
        for (StudentItem s : studentList) if (s.isSelected()) toDelete.add(s);

        if (toDelete.isEmpty()) {
            Toast.makeText(this, "No students selected to delete", Toast.LENGTH_SHORT).show();
            return;
        }

        int count = toDelete.size();
        new AlertDialog.Builder(this)
                .setTitle("Confirm delete")
                .setMessage("Are you sure you want to delete " + count + " students?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    for (StudentItem s : toDelete) {
                        dbHelper.deleteStudent(s.getClassName(), s.getFirebaseKey(), success -> {
                            if (success) loadStudentsForClass(spinnerClass.getSelectedItem().toString());
                        });
                    }
                    Toast.makeText(this, "Deleted selected students", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", null)
                .show();
    }

    // ---------- UPDATE STUDENTS ----------
    private void confirmUpdate() {
        List<StudentItem> changed = new ArrayList<>();
        Map<String, StudentItem> origMap = new HashMap<>();

        for (StudentItem o : originalSnapshot) {
            origMap.put(o.getFirebaseKey(), o);
        }

        for (StudentItem cur : studentList) {
            StudentItem orig = origMap.get(cur.getFirebaseKey());
            if (orig == null) continue;

            boolean changedName = !cur.getName().trim().equals(orig.getName().trim());
            boolean changedRoll = !cur.getRoll().trim().equals(orig.getRoll().trim());
            boolean changedClass = !cur.getClassName().trim().equals(orig.getClassName().trim());

            if (changedName || changedRoll || changedClass) {
                changed.add(cur);
            }
        }

        if (changed.isEmpty()) {
            Toast.makeText(this, "No changes detected", Toast.LENGTH_SHORT).show();
            return;
        }

        int count = changed.size();
        new AlertDialog.Builder(this)
                .setTitle("Confirm update")
                .setMessage("Are you sure you want to update " + count + " students?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    for (StudentItem s : changed) {
                        dbHelper.updateStudent(
                                s.getFirebaseKey(),
                                s.getName(),
                                s.getRoll(),
                                s.getClassName(),
                                success -> {
                                    if (success) {
                                        loadStudentsForClass(spinnerClass.getSelectedItem().toString());
                                    }
                                });
                    }
                    Toast.makeText(this, "Students updated", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", null)
                .show();
    }
}
