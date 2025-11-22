package com.example.attendancemanagementsystem;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class a6_manage_teachers extends AppCompatActivity {

    private RecyclerView recyclerTeachers;
    private CheckBox chkSelectAll;
    private Button btnAdd, btnDelete, btnUpdate;

    private DatabaseHelper dbHelper;
    private TeacherAdapter adapter;
    private List<TeacherItem> teacherList = new ArrayList<>();
    private List<TeacherItem> originalSnapshot = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.a6_manage_teachers);

        recyclerTeachers = findViewById(R.id.recyclerTeachers);
        chkSelectAll = findViewById(R.id.chkSelectAll);
        btnAdd = findViewById(R.id.btnAdd);
        btnDelete = findViewById(R.id.btnDelete);
        btnUpdate = findViewById(R.id.btnUpdate);

        dbHelper = new DatabaseHelper(); // Firebase version

        recyclerTeachers.setLayoutManager(new LinearLayoutManager(this));

        loadTeachers();

        // ---------------- ADD ----------------
        btnAdd.setOnClickListener(v -> showAddTeacherDialog());

        // ---------------- DELETE ----------------
        btnDelete.setOnClickListener(v -> confirmDeleteTeachers());

        // ---------------- UPDATE ----------------
        btnUpdate.setOnClickListener(v -> confirmUpdateTeachers());

        // ---------------- SELECT ALL ----------------
        chkSelectAll.setOnCheckedChangeListener((buttonView, isChecked) -> {
            for (TeacherItem t : teacherList) t.setSelected(isChecked);
            if (adapter != null) adapter.notifyDataSetChanged();
        });
    }

    private void loadTeachers() {
        dbHelper.getAllTeachers(new DatabaseHelper.TeachersCallback() {
            @Override
            public void onTeachersLoaded(List<TeacherItem> teachers) {
                teacherList.clear();
                if (teachers != null) {
                    teacherList.addAll(teachers);
                }

                // Create a snapshot for detecting updates later
                originalSnapshot.clear();
                for (TeacherItem t : teacherList) {
                    originalSnapshot.add(new TeacherItem(t.getId(), t.getName(), t.getPassword()));
                }

                adapter = new TeacherAdapter(a6_manage_teachers.this, teacherList);
                recyclerTeachers.setAdapter(adapter);
                chkSelectAll.setChecked(false);
            }
        });
    }

    private void showAddTeacherDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.b6_teacher_add_dialog, null);
        EditText etName = view.findViewById(R.id.etName);
        EditText etPassword = view.findViewById(R.id.etPassword);
        Button btnSubmit = view.findViewById(R.id.btnSubmit);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .setCancelable(true)
                .create();

        btnSubmit.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (name.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill both fields", Toast.LENGTH_SHORT).show();
                return;
            }

            dbHelper.addTeacher(name, password, success -> {
                if (success) {
                    Toast.makeText(this, "Teacher added", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    loadTeachers();
                } else {
                    Toast.makeText(this, "Failed to add teacher", Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private void confirmDeleteTeachers() {
        List<TeacherItem> toDelete = new ArrayList<>();
        for (TeacherItem t : teacherList) {
            if (t.isSelected()) toDelete.add(t);
        }

        if (toDelete.isEmpty()) {
            Toast.makeText(this, "Select at least one teacher to delete", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Confirm Delete")
                .setMessage("Are you sure you want to delete " + toDelete.size() + " teachers?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    for (TeacherItem t : toDelete) {
                        dbHelper.deleteTeacher(t.getId(), success -> {
                            if (success) loadTeachers();
                        });
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmUpdateTeachers() {
        List<TeacherItem> changed = new ArrayList<>();
        for (int i = 0; i < teacherList.size(); i++) {
            TeacherItem cur = teacherList.get(i);
            TeacherItem orig = originalSnapshot.get(i);
            if (!cur.getName().equals(orig.getName()) ||
                    !cur.getPassword().equals(orig.getPassword())) {
                changed.add(cur);
            }
        }

        if (changed.isEmpty()) {
            Toast.makeText(this, "No changes detected", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Confirm Update")
                .setMessage("Are you sure you want to update " + changed.size() + " teachers?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    for (TeacherItem t : changed) {
                        dbHelper.updateTeacher(t.getId(), t.getName(), t.getPassword(), success -> {
                            if (success) loadTeachers();
                        });
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }
}
