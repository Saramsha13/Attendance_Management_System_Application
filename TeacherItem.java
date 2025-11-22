package com.example.attendancemanagementsystem;

public class TeacherItem {
    private int id;
    private String name;
    private String password;
    private boolean selected;
    private String firebaseKey; // NEW

    public TeacherItem(int id, String name, String password) {
        this.id = id;
        this.name = name;
        this.password = password;
    }

    // getters and setters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getPassword() { return password; }
    public boolean isSelected() { return selected; }
    public void setSelected(boolean selected) { this.selected = selected; }
    public void setPassword(String password) { this.password = password; }
    public void setName(String name) { this.name = name; }
    public String getFirebaseKey() { return firebaseKey; }
    public void setFirebaseKey(String firebaseKey) { this.firebaseKey = firebaseKey; }
}


