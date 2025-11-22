package com.example.attendancemanagementsystem;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class SQLiteDatabaseHelper extends SQLiteOpenHelper {

    // -------------------- DATABASE INFO --------------------
    private static final String DATABASE_NAME = "attendance.db";
    private static final int DATABASE_VERSION = 1;

    // -------------------- TABLE NAMES --------------------
    public static final String TABLE_TEACHERS = "teachers";
    public static final String TABLE_STUDENTS = "students";
    public static final String TABLE_ATTENDANCE = "attendance";

    // -------------------- COMMON COLUMNS --------------------
    public static final String COL_ID = "id";

    // -------------------- TEACHERS TABLE COLUMNS --------------------
    public static final String COL_TEACHER_NAME = "name";
    public static final String COL_TEACHER_PASSWORD = "password";

    // -------------------- STUDENTS TABLE COLUMNS --------------------
    public static final String COL_STUDENT_NAME = "name";
    public static final String COL_STUDENT_ROLL = "roll_no";
    public static final String COL_STUDENT_CLASS = "class_name";

    // -------------------- ATTENDANCE TABLE COLUMNS --------------------
    public static final String COL_STUDENT_ID = "student_id";
    public static final String COL_DATE = "date";     // format: YYYY-MM-DD
    public static final String COL_STATUS = "status"; // Present / Absent

    // -------------------- CONSTRUCTOR --------------------
    public SQLiteDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // -------------------- CREATE TABLES --------------------
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Teachers Table
        db.execSQL("CREATE TABLE " + TABLE_TEACHERS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TEACHER_NAME + " TEXT, " +
                COL_TEACHER_PASSWORD + " TEXT)");

        // Students Table
        db.execSQL("CREATE TABLE " + TABLE_STUDENTS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_STUDENT_NAME + " TEXT, " +
                COL_STUDENT_ROLL + " TEXT, " +
                COL_STUDENT_CLASS + " TEXT)");

        // Attendance Table
        db.execSQL("CREATE TABLE " + TABLE_ATTENDANCE + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_STUDENT_ID + " INTEGER, " +
                COL_DATE + " TEXT, " +
                COL_STATUS + " TEXT, " +
                "FOREIGN KEY(" + COL_STUDENT_ID + ") REFERENCES " +
                TABLE_STUDENTS + "(" + COL_ID + "))");

        // ---------- Insert Default Teachers ----------
        db.execSQL("INSERT INTO " + TABLE_TEACHERS + " (" + COL_TEACHER_NAME + ", " + COL_TEACHER_PASSWORD + ") VALUES ('Teacher1', '1111')");
        db.execSQL("INSERT INTO " + TABLE_TEACHERS + " (" + COL_TEACHER_NAME + ", " + COL_TEACHER_PASSWORD + ") VALUES ('Teacher2', '2222')");
        db.execSQL("INSERT INTO " + TABLE_TEACHERS + " (" + COL_TEACHER_NAME + ", " + COL_TEACHER_PASSWORD + ") VALUES ('Teacher3', '3333')");
        db.execSQL("INSERT INTO " + TABLE_TEACHERS + " (" + COL_TEACHER_NAME + ", " + COL_TEACHER_PASSWORD + ") VALUES ('Teacher4', '4444')");
        db.execSQL("INSERT INTO " + TABLE_TEACHERS + " (" + COL_TEACHER_NAME + ", " + COL_TEACHER_PASSWORD + ") VALUES ('Teacher5', '5555')");
        db.execSQL("INSERT INTO " + TABLE_TEACHERS + " (" + COL_TEACHER_NAME + ", " + COL_TEACHER_PASSWORD + ") VALUES ('1', '1')");

// ---------- Insert Default Students (5 classes, 10 students each) ----------
        for (int cls = 1; cls <= 5; cls++) {
            for (int roll = 1; roll <= 10; roll++) {
                String studentName = "Student " + roll;
                db.execSQL("INSERT INTO " + TABLE_STUDENTS + " (" + COL_STUDENT_NAME + ", " + COL_STUDENT_ROLL + ", " + COL_STUDENT_CLASS + ") " +
                        "VALUES ('" + studentName + "', '" + roll + "', '" + cls + "')");
            }
        }

    }

    // -------------------- UPGRADE DATABASE --------------------
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TEACHERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ATTENDANCE);
        onCreate(db);
    }

    // ==========================================================
    //                      TEACHERS SECTION
    // ==========================================================
    public long addTeacher(String name, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TEACHER_NAME, name);
        values.put(COL_TEACHER_PASSWORD, password);
        return db.insert(TABLE_TEACHERS, null, values);
    }

    public int updateTeacher(int id, String name, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TEACHER_NAME, name);
        values.put(COL_TEACHER_PASSWORD, password);
        return db.update(TABLE_TEACHERS, values, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public int deleteTeacher(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_TEACHERS, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public Cursor getAllTeachers() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_TEACHERS, null);
    }

    // ==========================================================
    //                      STUDENTS SECTION
    // ==========================================================
    public boolean isStudentExists(String roll, String className) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_STUDENTS +
                        " WHERE " + COL_STUDENT_ROLL + "=? AND " + COL_STUDENT_CLASS + "=?",
                new String[]{roll, className});
        boolean exists = false;
        if (c.moveToFirst()) exists = c.getInt(0) > 0;
        c.close();
        return exists;
    }

    public long addStudent(String name, String roll, String className) {
        if (isStudentExists(roll, className)) return -1;
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STUDENT_NAME, name);
        values.put(COL_STUDENT_ROLL, roll);
        values.put(COL_STUDENT_CLASS, className);
        return db.insert(TABLE_STUDENTS, null, values);
    }

    public int updateStudent(int id, String name, String roll, String className) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STUDENT_NAME, name);
        values.put(COL_STUDENT_ROLL, roll);
        values.put(COL_STUDENT_CLASS, className);
        return db.update(TABLE_STUDENTS, values, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public int deleteStudent(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_STUDENTS, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public List<StudentItem> getStudentsByClass(String className) {
        List<StudentItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT id, roll_no, name, class_name FROM " + TABLE_STUDENTS +
                        " WHERE class_name=? ORDER BY CAST(TRIM(roll_no) AS INTEGER) ASC",
                new String[]{className});
        while (c.moveToNext()) {
            int id = c.getInt(0);
            String roll = c.getString(1);
            String name = c.getString(2);
            String cls = c.getString(3);
            list.add(new StudentItem(id, roll, name, cls));
        }
        c.close();
        return list;
    }

    public List<String> getAllClasses() {
        List<String> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT DISTINCT " + COL_STUDENT_CLASS + " FROM " + TABLE_STUDENTS, null);
        while (c.moveToNext()) list.add(c.getString(0));
        c.close();
        return list;
    }

    // ==========================================================
    //                      ATTENDANCE SECTION
    // ==========================================================
    public long addAttendance(int studentId, String date, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STUDENT_ID, studentId);
        values.put(COL_DATE, date);
        values.put(COL_STATUS, status);
        return db.insert(TABLE_ATTENDANCE, null, values);
    }

    public boolean markAttendance(int studentId, String date, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor c = db.rawQuery("SELECT id FROM " + TABLE_ATTENDANCE +
                        " WHERE student_id=? AND date=?",
                new String[]{String.valueOf(studentId), date});

        boolean updated = false;
        if (c.moveToFirst()) {
            int id = c.getInt(0);
            ContentValues values = new ContentValues();
            values.put(COL_STATUS, status);
            db.update(TABLE_ATTENDANCE, values, "id=?", new String[]{String.valueOf(id)});
            updated = true;
        } else {
            addAttendance(studentId, date, status);
        }
        c.close();
        return updated;
    }

    public boolean isAttendanceDone(String className, String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_ATTENDANCE + " a " +
                        "JOIN " + TABLE_STUDENTS + " s ON a.student_id=s.id " +
                        "WHERE s.class_name=? AND a.date=?", new String[]{className, date});
        boolean done = false;
        if (c.moveToFirst()) done = c.getInt(0) > 0;
        c.close();
        return done;
    }

    public List<StudentItem> getAttendanceByClassAndDate(String className, String date) {
        List<StudentItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT s.id, s.roll_no, s.name, s.class_name, a.status " +
                        "FROM " + TABLE_STUDENTS + " s " +
                        "LEFT JOIN " + TABLE_ATTENDANCE + " a ON s.id = a.student_id AND a.date=? " +
                        "WHERE s.class_name=?",
                new String[]{date, className});
        while (c.moveToNext()) {
            int id = c.getInt(0);
            String roll = c.getString(1);
            String name = c.getString(2);
            String cls = c.getString(3);
            String status = c.getString(4);
            StudentItem s = new StudentItem(id, roll, name, cls);
            s.setPresent("Present".equalsIgnoreCase(status));
            list.add(s);
        }
        c.close();
        return list;
    }

    public List<String> getAttendanceDatesForClass(String className) {
        List<String> dates = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT DISTINCT date FROM " + TABLE_ATTENDANCE + " a " +
                        "JOIN " + TABLE_STUDENTS + " s ON a.student_id=s.id " +
                        "WHERE s.class_name=?", new String[]{className});
        while (c.moveToNext()) dates.add(c.getString(0));
        c.close();
        return dates;
    }

    // ==========================================================
    //                      UTILITY
    // ==========================================================

    public List<TeacherItem> getAllTeachersAsList() {
        List<TeacherItem> list = new ArrayList<>();
        Cursor c = getAllTeachers();
        while (c.moveToNext()) {
            int id = c.getInt(c.getColumnIndexOrThrow(COL_ID));
            String name = c.getString(c.getColumnIndexOrThrow(COL_TEACHER_NAME));
            String pass = c.getString(c.getColumnIndexOrThrow(COL_TEACHER_PASSWORD));
            list.add(new TeacherItem(id, name, pass));
        }
        c.close();
        return list;
    }

    // Returns true if teacher credentials match
    public boolean checkTeacherCredentials(String name, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_TEACHERS + " WHERE " +
                        COL_TEACHER_NAME + "=? AND " + COL_TEACHER_PASSWORD + "=?",
                new String[]{name, password});
        boolean valid = false;
        if (c.moveToFirst()) valid = c.getInt(0) > 0;
        c.close();
        return valid;
    }
// ==========================================================
//                CLASS REPORT GENERATION SECTION
// ==========================================================
    public List<ClassReportItem> getClassReport(String className, String startDate, String endDate) {
        List<ClassReportItem> reportList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // 1️⃣ Fetch total attendance dates in the range (working days)
        List<String> attendanceDates = new ArrayList<>();
        Cursor dCursor = db.rawQuery(
                "SELECT DISTINCT a.date FROM " + TABLE_ATTENDANCE + " a " +
                        "JOIN " + TABLE_STUDENTS + " s ON a.student_id = s.id " +
                        "WHERE s.class_name = ? AND a.date BETWEEN ? AND ? " +
                        "ORDER BY a.date ASC",
                new String[]{className, startDate, endDate}
        );
        while (dCursor.moveToNext()) attendanceDates.add(dCursor.getString(0));
        dCursor.close();
        int totalDays = attendanceDates.size();

        // 2️⃣ For each student, count Present/Absent days
        Cursor c = db.rawQuery(
                "SELECT s.roll_no, s.name, " +
                        "SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END) AS presentDays, " +
                        "SUM(CASE WHEN a.status = 'Absent' THEN 1 ELSE 0 END) AS absentDays " +
                        "FROM " + TABLE_STUDENTS + " s " +
                        "LEFT JOIN " + TABLE_ATTENDANCE + " a ON s.id = a.student_id " +
                        "AND a.date BETWEEN ? AND ? " +
                        "WHERE s.class_name = ? " +
                        "GROUP BY s.roll_no, s.name " +
                        "ORDER BY CAST(TRIM(s.roll_no) AS INTEGER) ASC",
                new String[]{startDate, endDate, className}
        );

        while (c.moveToNext()) {
            String rollNo = c.getString(0);
            String name = c.getString(1);
            int presentDays = c.getInt(2);
            int absentDays = c.getInt(3);

            double percentage = 0.0;
            if (totalDays > 0) {
                percentage = (presentDays * 100.0) / totalDays;
            }

            reportList.add(new ClassReportItem(rollNo, name, presentDays, absentDays, percentage));
        }
        c.close();

        return reportList;
    }

    // Returns total working days (used for displaying in UI)
    public int getWorkingDaysForClass(String className, String startDate, String endDate) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT COUNT(DISTINCT a.date) FROM " + TABLE_ATTENDANCE + " a " +
                        "JOIN " + TABLE_STUDENTS + " s ON a.student_id = s.id " +
                        "WHERE s.class_name = ? AND a.date BETWEEN ? AND ?",
                new String[]{className, startDate, endDate}
        );
        int totalDays = 0;
        if (c.moveToFirst()) totalDays = c.getInt(0);
        c.close();
        return totalDays;
    }
}
