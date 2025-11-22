package com.example.attendancemanagementsystem;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DatabaseHelper {

    private final DatabaseReference dbRef;

    public DatabaseHelper() {
        String databaseUrl = "https://attendance-management-sy-937d2-default-rtdb.asia-southeast1.firebasedatabase.app/";
        dbRef = FirebaseDatabase.getInstance(databaseUrl).getReference();
    }

    // ==========================================================
    //                      TEACHERS SECTION
    // ==========================================================
    public void addTeacher(String name, String password, FirebaseCallback callback) {
        String key = dbRef.child("teachers").push().getKey();
        if (key == null) {
            callback.onResult(false);
            return;
        }

        Map<String, Object> teacher = new HashMap<>();
        teacher.put("name", name);
        teacher.put("password", password);

        dbRef.child("teachers").child(key).setValue(teacher)
                .addOnCompleteListener(task -> callback.onResult(task.isSuccessful()));
    }

    public void updateTeacher(int id, String name, String password, FirebaseCallback callback) {
        // Firebase keys are Strings, not int. We need to map id -> key
        getAllTeachers(new TeachersCallback() {
            @Override
            public void onTeachersLoaded(List<TeacherItem> teachers) {
                for (TeacherItem t : teachers) {
                    if (t.getId() == id) {
                        Map<String, Object> updates = new HashMap<>();
                        updates.put("name", name);
                        updates.put("password", password);
                        dbRef.child("teachers").child(t.getFirebaseKey()).updateChildren(updates)
                                .addOnCompleteListener(task -> callback.onResult(task.isSuccessful()));
                        return;
                    }
                }
                callback.onResult(false); // teacher not found
            }
        });
    }

    public void deleteTeacher(int id, FirebaseCallback callback) {
        getAllTeachers(new TeachersCallback() {
            @Override
            public void onTeachersLoaded(List<TeacherItem> teachers) {
                for (TeacherItem t : teachers) {
                    if (t.getId() == id) {
                        dbRef.child("teachers").child(t.getFirebaseKey()).removeValue()
                                .addOnCompleteListener(task -> callback.onResult(task.isSuccessful()));
                        return;
                    }
                }
                callback.onResult(false); // teacher not found
            }
        });
    }

    public interface TeachersCallback {
        void onTeachersLoaded(List<TeacherItem> teachers);
    }

    public void getAllTeachers(TeachersCallback callback) {
        dbRef.child("teachers").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<TeacherItem> list = new ArrayList<>();
                for (DataSnapshot s : snapshot.getChildren()) {
                    String key = s.getKey(); // Firebase key
                    String name = s.child("name").getValue(String.class);
                    String password = s.child("password").getValue(String.class);
                    if (name != null && password != null) {
                        TeacherItem t = new TeacherItem(name.hashCode(), name, password);
                        t.setFirebaseKey(key); // store the key to use for update/delete
                        list.add(t);
                    }
                }
                callback.onTeachersLoaded(list);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onTeachersLoaded(new ArrayList<>()); // return empty on error
            }
        });
    }


    public void checkTeacherCredentials(String username, String password, FirebaseCallback callback) {
        dbRef.child("teachers").get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                boolean found = false;
                for (DataSnapshot snap : task.getResult().getChildren()) {
                    String name = snap.child("name").getValue(String.class);
                    String pass = snap.child("password").getValue(String.class);
                    if (username.equals(name) && password.equals(pass)) {
                        found = true;
                        break;
                    }
                }
                callback.onResult(found);
            } else {
                callback.onResult(false);
            }
        });
    }

    // ==========================================================
    //                      STUDENTS SECTION
    // ==========================================================
    // ADD STUDENT
    public void addStudent(String name, String roll, String className, FirebaseCallback callback) {
        String key = dbRef.child("students").child(className).push().getKey();
        if (key == null) { callback.onResult(false); return; }
        Map<String,Object> student = new HashMap<>();
        student.put("name", name);
        student.put("roll_no", roll);
        student.put("class_name", className);
        dbRef.child("students").child(className).child(key).setValue(student)
                .addOnCompleteListener(task -> callback.onResult(task.isSuccessful()));
    }

    // DELETE STUDENT
    public void deleteStudent(String className, String id, FirebaseCallback callback) {
        dbRef.child("students").child(className).child(id).removeValue()
                .addOnCompleteListener(task -> callback.onResult(task.isSuccessful()));
    }

    // UPDATE STUDENT
    public void updateStudent(String firebaseKey, String name, String roll, String newClass, FirebaseCallback callback) {
        dbRef.child("students").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String oldClass = null;
                Map<String, Object> studentData = new HashMap<>();

                // Step 1: Find which class currently holds this student
                for (DataSnapshot classSnap : snapshot.getChildren()) {
                    if (classSnap.hasChild(firebaseKey)) {
                        oldClass = classSnap.getKey();
                        DataSnapshot studentSnap = classSnap.child(firebaseKey);
                        studentData.put("name", studentSnap.child("name").getValue(String.class));
                        studentData.put("roll_no", studentSnap.child("roll_no").getValue(String.class));
                        studentData.put("class_name", studentSnap.child("class_name").getValue(String.class));
                        break;
                    }
                }

                if (oldClass == null) {
                    callback.onResult(false);
                    return;
                }

                // Step 2: Prepare the updated data
                Map<String, Object> updates = new HashMap<>();
                updates.put("name", name);
                updates.put("roll_no", roll);
                updates.put("class_name", newClass);

                // Step 3: Update in the same class or move to new class
                if (oldClass.equals(newClass)) {
                    dbRef.child("students").child(newClass).child(firebaseKey).updateChildren(updates)
                            .addOnCompleteListener(task -> callback.onResult(task.isSuccessful()));
                } else {
                    // Move student to new class node
                    String finalOldClass = oldClass;
                    dbRef.child("students").child(newClass).child(firebaseKey).setValue(updates)
                            .addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    dbRef.child("students").child(finalOldClass).child(firebaseKey).removeValue()
                                            .addOnCompleteListener(del -> callback.onResult(del.isSuccessful()));
                                } else {
                                    callback.onResult(false);
                                }
                            });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onResult(false);
            }
        });
    }

    public void getStudentsByClass(String className, StudentsCallback callback) {
        dbRef.child("students").child(className).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<StudentItem> list = new ArrayList<>();
                for (DataSnapshot s : snapshot.getChildren()) {
                    String id = s.getKey();
                    String roll = s.child("roll_no").getValue(String.class);
                    String name = s.child("name").getValue(String.class);
                    if (roll == null || name == null) continue;

                    StudentItem item = new StudentItem(id.hashCode(), roll.trim(), name.trim(), className);
                    item.setFirebaseKey(id);
                    list.add(item);
                }

                // ✅ Sort alphanumerically by roll number (10 after 9, not after 1)
                list.sort((a, b) -> compareAlphaNumeric(a.getRoll(), b.getRoll()));

                callback.onStudentsLoaded(list);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Error fetching students: " + error.getMessage());
                callback.onStudentsLoaded(new ArrayList<>());
            }
        });
    }


    public void getAllClasses(FirebaseListCallback<List<String>> callback) {
        dbRef.child("students").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<String> classes = new ArrayList<>();
                for (DataSnapshot s : snapshot.getChildren()) {
                    classes.add(s.getKey());
                }
                callback.onComplete(classes);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onComplete(new ArrayList<>());
            }
        });
    }

    // ==========================================================
    //                      ATTENDANCE SECTION
    // ==========================================================
// ==================== ATTENDANCE ====================

    // Mark or update attendance for a student
    public void markAttendance(String className, String studentFirebaseKey, String date, String status, FirebaseCallback callback) {
        dbRef.child("attendance").child(className)
                .child(studentFirebaseKey)
                .child(date)
                .setValue(status)
                .addOnCompleteListener(task -> callback.onResult(task.isSuccessful()));
    }

    // Get attendance for a class and date
    public void getAttendanceByClassAndDate(String className, String date, StudentsCallback callback) {
        getStudentsByClass(className, new StudentsCallback() {
            @Override
            public void onStudentsLoaded(List<StudentItem> students) {
                dbRef.child("attendance").child(className)
                        .addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                for (StudentItem s : students) {
                                    boolean present = false;
                                    if (snapshot.hasChild(s.getFirebaseKey()) &&
                                            snapshot.child(s.getFirebaseKey()).hasChild(date)) {
                                        String status = snapshot.child(s.getFirebaseKey())
                                                .child(date).getValue(String.class);
                                        present = "Present".equalsIgnoreCase(status);
                                    }
                                    s.setPresent(present);
                                }
                                callback.onStudentsLoaded(students);
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                                callback.onStudentsLoaded(students);
                            }
                        });
            }
        });
    }

    // Get all attendance dates for a class
    public void getAttendanceDatesForClass(String className, FirebaseListCallback<List<String>> callback) {
        dbRef.child("attendance").child(className)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Set<String> dates = new HashSet<>();
                        for (DataSnapshot studentSnap : snapshot.getChildren()) {
                            for (DataSnapshot dateSnap : studentSnap.getChildren()) {
                                String key = dateSnap.getKey();
                                if (!"initialized".equals(key)) { // ignore placeholder
                                    dates.add(key);
                                }
                            }
                        }
                        callback.onComplete(new ArrayList<>(dates));
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onComplete(new ArrayList<>());
                    }
                });
    }

    // Check if attendance is done for all students for a specific date
    public void isAttendanceDone(String className, String date, FirebaseCallback callback) {
        getStudentsByClass(className, new StudentsCallback() {
            @Override
            public void onStudentsLoaded(List<StudentItem> students) {
                if (students == null || students.isEmpty()) {
                    callback.onResult(false);
                    return;
                }

                dbRef.child("attendance").child(className)
                        .addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                boolean allDone = true;
                                for (StudentItem s : students) {
                                    if (!snapshot.hasChild(s.getFirebaseKey()) ||
                                            !snapshot.child(s.getFirebaseKey()).hasChild(date)) {
                                        allDone = false;
                                        break;
                                    }
                                }
                                callback.onResult(allDone);
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                                callback.onResult(false);
                            }
                        });
            }
        });
    }

    // Update multiple attendance records for a date
    public void updateAttendanceForDate(String className, String date, List<StudentItem> updatedList, FirebaseCallback callback) {
        if (updatedList == null || updatedList.isEmpty()) {
            callback.onResult(false);
            return;
        }

        final int total = updatedList.size();
        final int[] completed = {0};

        for (StudentItem s : updatedList) {
            String status = s.isPresent() ? "Present" : "Absent";
            markAttendance(className, s.getFirebaseKey(), date, status, success -> {
                completed[0]++;
                if (completed[0] == total) {
                    callback.onResult(true);
                }
            });
        }
    }

    public void getClassReport(String className, String startDate, String endDate, FirebaseListCallback<List<ClassReportItem>> callback) {
        getStudentsByClass(className, students -> {
            if (students == null) students = new ArrayList<>();
            Map<String, ClassReportItem> studentMap = new HashMap<>();
            for (StudentItem s : students) {
                studentMap.put(s.getFirebaseKey(), new ClassReportItem(s.getRoll(), s.getName()));
            }

            dbRef.child("attendance").child(className)
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            Set<String> workingDates = new HashSet<>();
                            for (DataSnapshot studentSnap : snapshot.getChildren()) {
                                String studentId = studentSnap.getKey();
                                ClassReportItem item = studentMap.get(studentId);
                                if (item == null) continue; // skip unknown students

                                for (DataSnapshot dateSnap : studentSnap.getChildren()) {
                                    String date = dateSnap.getKey();
                                    if (date.compareTo(startDate) < 0 || date.compareTo(endDate) > 0) continue;
                                    workingDates.add(date);
                                    String status = dateSnap.getValue(String.class);
                                    if ("Present".equalsIgnoreCase(status)) item.incrementPresent();
                                    else item.incrementAbsent();
                                }
                            }

                            int totalDays = workingDates.size();
                            for (ClassReportItem item : studentMap.values()) {
                                item.setPercentage(totalDays > 0 ? (item.getPresentDays() * 100.0) / totalDays : 0);
                            }

                            // Convert map to list and sort by roll number by default
                            List<ClassReportItem> report = new ArrayList<>(studentMap.values());
                            report.sort((a, b) -> compareAlphaNumeric(a.getRollNo(), b.getRollNo()));

                            callback.onComplete(report);
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            callback.onComplete(new ArrayList<>());
                        }
                    });
        });
    }

    // Helper for alphanumeric roll comparison
    private int compareAlphaNumeric(String s1, String s2) {
        if (s1 == null) return -1;
        if (s2 == null) return 1;
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("(\\d+)|(\\D+)");
        java.util.regex.Matcher m1 = pattern.matcher(s1);
        java.util.regex.Matcher m2 = pattern.matcher(s2);

        while (m1.find() && m2.find()) {
            String part1 = m1.group();
            String part2 = m2.group();
            if (Character.isDigit(part1.charAt(0)) && Character.isDigit(part2.charAt(0))) {
                int diff = Integer.compare(Integer.parseInt(part1), Integer.parseInt(part2));
                if (diff != 0) return diff;
            } else {
                int diff = part1.compareToIgnoreCase(part2);
                if (diff != 0) return diff;
            }
        }
        return s1.length() - s2.length();
    }

    // Optional helper to get total working days
    public void getWorkingDaysForClass(String className, String startDate, String endDate, FirebaseListCallback<Integer> callback) {
        dbRef.child("attendance").child(className)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Set<String> workingDates = new HashSet<>();
                        for (DataSnapshot studentSnap : snapshot.getChildren()) {
                            for (DataSnapshot dateSnap : studentSnap.getChildren()) {
                                String date = dateSnap.getKey();
                                if (date.compareTo(startDate) >= 0 && date.compareTo(endDate) <= 0) {
                                    workingDates.add(date);
                                }
                            }
                        }
                        callback.onComplete(workingDates.size());
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callback.onComplete(0);
                    }
                });
    }

    // ==========================================================
//                      CALLBACK INTERFACES
// ==========================================================
    public interface FirebaseCallback {
        void onResult(boolean result);
    }

    public interface FirebaseListCallback<T> {
        void onComplete(T result);
    }

    public interface StudentsCallback {
        void onStudentsLoaded(List<StudentItem> students);
    }
}